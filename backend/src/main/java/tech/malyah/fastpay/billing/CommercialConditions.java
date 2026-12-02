package tech.malyah.fastpay.billing;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import tech.malyah.fastpay.billing.domain.ConditionRules;
import tech.malyah.fastpay.billing.domain.ConditionRules.Dated;
import tech.malyah.fastpay.billing.domain.ConditionRules.Problem;
import tech.malyah.fastpay.billing.domain.ConditionRules.Status;
import tech.malyah.fastpay.billing.domain.ConditionRules.Timeline;
import tech.malyah.fastpay.billing.infrastructure.JdbcBillingStore;
import tech.malyah.fastpay.billing.infrastructure.JdbcBillingStore.ContractRow;
import tech.malyah.fastpay.billing.infrastructure.JdbcBillingStore.PlanVersionRow;
import tech.malyah.fastpay.establishments.UnitProfiles;
import tech.malyah.fastpay.identity.Memberships;
import tech.malyah.fastpay.identity.Permission;
import tech.malyah.fastpay.identity.PlatformAccess;

/**
 * Planos e condições comerciais com vigência (H38, FR-49, FR-50, FR-53; T-03 da H38 aprovada por Diego em
 * 02/12/2026).
 *
 * <ul>
 * <li>Admin fastPay: publica versões da tabela de um plano com início futuro e cancela a que ainda não começou;
 * define a condição de cada unidade (plano com os valores da tabela vigente na data de início, ou negociados com
 * motivo), com início hoje ou futuro, uma por data; cancela, com motivo, a que ainda não começou. Valores são
 * copiados na gravação: mudar a tabela depois não altera condição gravada.
 * <li>Dono (administrador do estabelecimento, {@link Permission#VER_CONDICOES_COMERCIAIS}): consulta a condição
 * vigente, as futuras e as encerradas, sem os motivos internos. Gerente e demais papéis: acesso negado.
 * <li>H40: {@link #inEffectInCurrentUnit(LocalDate)} dá a condição vigente no dia (início do ciclo para a
 * mensalidade, dia do pagamento para a comissão), que é gravada junto da operação e nunca recalculada.
 * </ul>
 *
 * Dias no fuso da plataforma ({@code fastpay.billing.time-zone}, padrão America/Sao_Paulo).
 */
@Service
public class CommercialConditions {

    private static final Logger log = LoggerFactory.getLogger(CommercialConditions.class);

    public record PlanVersion(UUID id, Plan plan, BigDecimal monthlyFee, BigDecimal commissionPercent,
            LocalDate effectiveFrom, LocalDate until, Status status, boolean initial, Instant createdAt,
            Instant canceledAt, String cancelReason, boolean cancelable) {
    }

    /** Um plano com a versão vigente hoje e todas as versões, da mais antiga para a mais nova. */
    public record PlanTable(Plan plan, PlanVersion current, List<PlanVersion> versions) {
    }

    /** Condição da unidade; {@code reason} e {@code cancelReason} só para o admin fastPay. */
    public record Condition(UUID id, Plan plan, BigDecimal monthlyFee, BigDecimal commissionPercent,
            boolean negotiated, String reason, LocalDate effectiveFrom, LocalDate until, Status status,
            Instant createdAt, Instant canceledAt, String cancelReason, boolean cancelable) {
    }

    /** Condições de uma unidade: a vigente hoje (se houver) e todas, da mais antiga para a mais nova. */
    public record UnitConditions(UUID establishmentId, String establishmentName, LocalDate today,
            Condition current, List<Condition> conditions) {
    }

    /** Condição vigente num dia, para gravar junto da mensalidade ou da comissão (H40). */
    public record InEffect(UUID conditionId, Plan plan, BigDecimal monthlyFee, BigDecimal commissionPercent,
            LocalDate effectiveFrom) {
    }

    /** Pedido do admin para a condição de uma unidade. Sem {@code negotiated}, valem os valores da tabela. */
    public record Draft(String plan, boolean negotiated, String monthlyFee, String commissionPercent, String reason,
            LocalDate effectiveFrom) {
    }

    public sealed interface Outcome<T> {
    }

    public record Done<T>(T value) implements Outcome<T> {
    }

    public record Rejected<T>(String field, String message) implements Outcome<T> {
    }

    public record NotFound<T>() implements Outcome<T> {
    }

    /** Recusa por estado: {@code code} estável para a tela. */
    public record Conflict<T>(String code, String message) implements Outcome<T> {
    }

    private final PlatformAccess platform;
    private final Memberships memberships;
    private final UnitProfiles units;
    private final JdbcBillingStore store;
    private final Clock clock;
    private final ZoneId zone;

    CommercialConditions(PlatformAccess platform, Memberships memberships, UnitProfiles units, JdbcBillingStore store,
            Clock clock, @Value("${fastpay.billing.time-zone:America/Sao_Paulo}") String zone) {
        this.platform = platform;
        this.memberships = memberships;
        this.units = units;
        this.store = store;
        this.clock = clock;
        this.zone = ZoneId.of(zone);
    }

    /** Dia de hoje no fuso da plataforma. */
    public LocalDate today() {
        return LocalDate.ofInstant(clock.instant(), zone);
    }

    // --- Tabela de planos (admin fastPay) ---

    /** @throws tech.malyah.fastpay.identity.PlatformAccessDeniedException se o ator não é admin fastPay */
    public List<PlanTable> plans(UUID actorId) {
        LocalDate today = today();
        return platform.asPlatformAdmin(actorId, () -> tables(store.planVersions(), today));
    }

    /** Nova versão da tabela de um plano, com início a partir de amanhã. */
    public Outcome<PlanTable> publishPlanVersion(UUID actorId, String planName, String fee, String commission,
            LocalDate effectiveFrom) {
        Optional<Plan> plan = plan(planName);
        if (plan.isEmpty()) {
            return new NotFound<>();
        }
        Optional<BigDecimal> monthly = ConditionRules.fee(fee);
        if (monthly.isEmpty()) {
            return rejected(ConditionRules.feeProblem());
        }
        Optional<BigDecimal> percent = ConditionRules.commission(commission);
        if (percent.isEmpty()) {
            return rejected(ConditionRules.commissionProblem());
        }
        LocalDate today = today();
        Optional<Problem> start = ConditionRules.start(effectiveFrom, today, true);
        if (start.isPresent()) {
            return rejected(start.get());
        }
        try {
            return platform.asPlatformAdmin(actorId, () -> {
                boolean taken = store.planVersions(plan.get()).stream()
                        .anyMatch(v -> v.canceledAt() == null && v.effectiveFrom().equals(effectiveFrom));
                if (taken) {
                    return sameDate();
                }
                store.insertPlanVersion(UUID.randomUUID(), plan.get(), monthly.get(), percent.get(), effectiveFrom,
                        actorId, clock.instant());
                log.info("Tabela do plano {} com nova versão a partir de {} pelo admin fastPay {}", plan.get(),
                        effectiveFrom, actorId);
                return new Done<>(table(plan.get(), store.planVersions(plan.get()), today));
            });
        } catch (DuplicateKeyException e) {
            return sameDate();
        }
    }

    /** Cancela, com motivo, uma versão da tabela que ainda não começou a valer. */
    public Outcome<PlanTable> cancelPlanVersion(UUID actorId, UUID versionId, String reason) {
        Optional<String> why = ConditionRules.reason(reason);
        if (why.isEmpty()) {
            return rejected(ConditionRules.reasonProblem("reason"));
        }
        LocalDate today = today();
        return platform.asPlatformAdmin(actorId, () -> {
            Optional<PlanVersionRow> row = store.planVersion(versionId, false);
            if (row.isEmpty()) {
                return new NotFound<>();
            }
            Optional<Outcome<PlanTable>> refused = cancelRefusal(row.get().canceledAt(), row.get().effectiveFrom(),
                    today);
            if (refused.isPresent()) {
                return refused.get();
            }
            if (!store.cancelPlanVersion(versionId, actorId, why.get(), clock.instant())) {
                return alreadyCanceled();
            }
            return new Done<>(table(row.get().plan(), store.planVersions(row.get().plan()), today));
        });
    }

    // --- Condição da unidade (admin fastPay) ---

    public Outcome<UnitConditions> conditions(UUID actorId, UUID establishmentId) {
        LocalDate today = today();
        return platform.asPlatformAdminIn(actorId, establishmentId,
                () -> units.inCurrentUnit().<Outcome<UnitConditions>>map(
                        u -> new Done<>(unitConditions(u.id(), u.name(), today, true))).orElseGet(NotFound::new));
    }

    public Outcome<UnitConditions> assign(UUID actorId, UUID establishmentId, Draft draft, String correlationId) {
        Optional<Plan> plan = plan(draft.plan());
        if (plan.isEmpty()) {
            return new Rejected<>("plan", "Escolha o plano: Inicial, Pro ou Premium.");
        }
        BigDecimal fee = null;
        BigDecimal commission = null;
        String reason = null;
        if (draft.negotiated()) {
            Optional<BigDecimal> monthly = ConditionRules.fee(draft.monthlyFee());
            if (monthly.isEmpty()) {
                return rejected(ConditionRules.feeProblem());
            }
            Optional<BigDecimal> percent = ConditionRules.commission(draft.commissionPercent());
            if (percent.isEmpty()) {
                return rejected(ConditionRules.commissionProblem());
            }
            Optional<String> why = ConditionRules.reason(draft.reason());
            if (why.isEmpty()) {
                return rejected(ConditionRules.reasonProblem("reason"));
            }
            fee = monthly.get();
            commission = percent.get();
            reason = why.get();
        }
        LocalDate today = today();
        Optional<Problem> start = ConditionRules.start(draft.effectiveFrom(), today, false);
        if (start.isPresent()) {
            return rejected(start.get());
        }
        BigDecimal negotiatedFee = fee;
        BigDecimal negotiatedCommission = commission;
        String negotiatedReason = reason;
        LocalDate from = draft.effectiveFrom();
        try {
            return platform.asPlatformAdminIn(actorId, establishmentId, () -> {
                Optional<UnitProfiles.Profile> unit = units.inCurrentUnit();
                if (unit.isEmpty()) {
                    return new NotFound<>();
                }
                boolean taken = store.contractsInCurrentUnit().stream()
                        .anyMatch(c -> c.canceledAt() == null && c.effectiveFrom().equals(from));
                if (taken) {
                    return sameDate();
                }
                PlanVersionRow table = tableAt(plan.get(), from);
                UUID id = UUID.randomUUID();
                store.insertContract(id, plan.get(), table.id(),
                        draft.negotiated() ? negotiatedFee : table.monthlyFee(),
                        draft.negotiated() ? negotiatedCommission : table.commissionPercent(), draft.negotiated(),
                        negotiatedReason, from, actorId, clock.instant());
                store.audit("condicao_comercial.definida", id, actorId,
                        plan.get().label() + (draft.negotiated() ? " negociado" : "") + " a partir de " + from,
                        correlationId);
                log.info("Condição comercial {} da unidade {} a partir de {} pelo admin fastPay {}", id,
                        establishmentId, from, actorId);
                return new Done<>(unitConditions(unit.get().id(), unit.get().name(), today, true));
            });
        } catch (DuplicateKeyException e) {
            return sameDate();
        }
    }

    public Outcome<UnitConditions> cancelCondition(UUID actorId, UUID establishmentId, UUID conditionId,
            String reason, String correlationId) {
        Optional<String> why = ConditionRules.reason(reason);
        if (why.isEmpty()) {
            return rejected(ConditionRules.reasonProblem("reason"));
        }
        LocalDate today = today();
        return platform.asPlatformAdminIn(actorId, establishmentId, () -> {
            Optional<UnitProfiles.Profile> unit = units.inCurrentUnit();
            Optional<ContractRow> row = unit.isEmpty() ? Optional.empty()
                    : store.contractInCurrentUnit(conditionId, false);
            if (row.isEmpty()) {
                return new NotFound<>();
            }
            Optional<Outcome<UnitConditions>> refused = cancelRefusal(row.get().canceledAt(),
                    row.get().effectiveFrom(), today);
            if (refused.isPresent()) {
                return refused.get();
            }
            if (!store.cancelContract(conditionId, actorId, why.get(), clock.instant())) {
                return alreadyCanceled();
            }
            store.audit("condicao_comercial.cancelada", conditionId, actorId, why.get(), correlationId);
            return new Done<>(unitConditions(unit.get().id(), unit.get().name(), today, true));
        });
    }

    // --- Dono ---

    /**
     * Condições da unidade escolhida, sem motivos internos e sem as canceladas (nunca valeram).
     *
     * @throws tech.malyah.fastpay.identity.PermissionDeniedException sem {@link Permission#VER_CONDICOES_COMERCIAIS}
     */
    public UnitConditions forOwner(UUID actorId, UUID establishmentId) {
        LocalDate today = today();
        return memberships.inUnit(actorId, establishmentId, Permission.VER_CONDICOES_COMERCIAIS, me -> {
            String name = units.inCurrentUnit().map(UnitProfiles.Profile::name).orElse("");
            return unitConditions(establishmentId, name, today, false);
        });
    }

    // --- Contrato para H39/H40 ---

    /** Condição vigente no dia na unidade da transação de quem chama (quem chama já foi autorizado). */
    public Optional<InEffect> inEffectInCurrentUnit(LocalDate day) {
        List<ContractRow> rows = store.contractsInCurrentUnit();
        return ConditionRules.inEffect(rows.stream().map(CommercialConditions::dated).toList(), day)
                .flatMap(id -> rows.stream().filter(r -> r.id().equals(id)).findFirst())
                .map(r -> new InEffect(r.id(), r.plan(), r.monthlyFee(), r.commissionPercent(), r.effectiveFrom()));
    }

    // --- Apoio ---

    private PlanVersionRow tableAt(Plan plan, LocalDate day) {
        List<PlanVersionRow> versions = store.planVersions(plan);
        UUID id = ConditionRules.inEffect(versions.stream()
                .map(v -> new Dated(v.id(), v.effectiveFrom(), v.canceledAt() != null)).toList(), day)
                .orElseThrow(() -> new IllegalStateException("Plano sem tabela vigente em " + day));
        return versions.stream().filter(v -> v.id().equals(id)).findFirst().orElseThrow();
    }

    private UnitConditions unitConditions(UUID unitId, String name, LocalDate today, boolean internal) {
        List<Condition> all = conditionsOf(store.contractsInCurrentUnit(), today, internal);
        List<Condition> shown = internal ? all : all.stream().filter(c -> c.status() != Status.CANCELADA).toList();
        Condition current = all.stream().filter(c -> c.status() == Status.VIGENTE).findFirst().orElse(null);
        return new UnitConditions(unitId, name, today, current, shown);
    }

    private static List<Condition> conditionsOf(List<ContractRow> rows, LocalDate today, boolean internal) {
        Map<UUID, Timeline> timeline = ConditionRules.timeline(rows.stream().map(CommercialConditions::dated).toList(),
                today);
        return rows.stream().map(r -> {
            Timeline t = timeline.get(r.id());
            return new Condition(r.id(), r.plan(), r.monthlyFee(), r.commissionPercent(), r.negotiated(),
                    internal ? r.reason() : null, r.effectiveFrom(), t.until(), t.status(), r.createdAt(),
                    r.canceledAt(), internal ? r.cancelReason() : null,
                    internal && r.canceledAt() == null && ConditionRules.cancelable(r.effectiveFrom(), today));
        }).toList();
    }

    private static List<PlanTable> tables(List<PlanVersionRow> rows, LocalDate today) {
        Map<Plan, List<PlanVersionRow>> byPlan = new EnumMap<>(Plan.class);
        for (Plan p : Plan.values()) {
            byPlan.put(p, new ArrayList<>());
        }
        rows.forEach(r -> byPlan.get(r.plan()).add(r));
        return byPlan.entrySet().stream().map(e -> table(e.getKey(), e.getValue(), today)).toList();
    }

    private static PlanTable table(Plan plan, List<PlanVersionRow> rows, LocalDate today) {
        Map<UUID, Timeline> timeline = ConditionRules.timeline(rows.stream()
                .map(v -> new Dated(v.id(), v.effectiveFrom(), v.canceledAt() != null)).toList(), today);
        List<PlanVersion> versions = rows.stream()
                .sorted(Comparator.comparing(PlanVersionRow::effectiveFrom).thenComparing(PlanVersionRow::createdAt))
                .map(v -> {
                    Timeline t = timeline.get(v.id());
                    return new PlanVersion(v.id(), v.plan(), v.monthlyFee(), v.commissionPercent(), v.effectiveFrom(),
                            t.until(), t.status(), v.initial(), v.createdAt(), v.canceledAt(), v.cancelReason(),
                            !v.initial() && v.canceledAt() == null
                                    && ConditionRules.cancelable(v.effectiveFrom(), today));
                }).toList();
        PlanVersion current = versions.stream().filter(v -> v.status() == Status.VIGENTE).findFirst().orElse(null);
        return new PlanTable(plan, current, versions);
    }

    private static Dated dated(ContractRow r) {
        return new Dated(r.id(), r.effectiveFrom(), r.canceledAt() != null);
    }

    private static <T> Optional<Outcome<T>> cancelRefusal(Instant canceledAt, LocalDate from, LocalDate today) {
        if (canceledAt != null) {
            return Optional.of(alreadyCanceled());
        }
        if (!ConditionRules.cancelable(from, today)) {
            return Optional.of(new Conflict<>("JA_EM_VIGOR",
                    "Já começou a valer e não pode ser cancelada. Cadastre outra com uma data futura."));
        }
        return Optional.empty();
    }

    private static <T> Outcome<T> alreadyCanceled() {
        return new Conflict<>("JA_CANCELADA", "Já estava cancelada.");
    }

    private static <T> Outcome<T> sameDate() {
        return new Conflict<>("DATA_OCUPADA",
                "Já existe uma com essa data de início. Cancele a anterior ou escolha outra data.");
    }

    private static <T> Outcome<T> rejected(Problem problem) {
        return new Rejected<>(problem.field(), problem.message());
    }

    private static Optional<Plan> plan(String name) {
        if (name == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Plan.valueOf(name.strip()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
