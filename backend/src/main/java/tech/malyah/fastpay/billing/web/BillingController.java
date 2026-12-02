package tech.malyah.fastpay.billing.web;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import tech.malyah.fastpay.billing.CommercialConditions;
import tech.malyah.fastpay.billing.CommercialConditions.Condition;
import tech.malyah.fastpay.billing.CommercialConditions.Conflict;
import tech.malyah.fastpay.billing.CommercialConditions.Done;
import tech.malyah.fastpay.billing.CommercialConditions.NotFound;
import tech.malyah.fastpay.billing.CommercialConditions.Outcome;
import tech.malyah.fastpay.billing.CommercialConditions.PlanTable;
import tech.malyah.fastpay.billing.CommercialConditions.PlanVersion;
import tech.malyah.fastpay.billing.CommercialConditions.Rejected;
import tech.malyah.fastpay.billing.CommercialConditions.UnitConditions;
import tech.malyah.fastpay.billing.Plan;
import tech.malyah.fastpay.billing.domain.ConditionRules.Status;
import tech.malyah.fastpay.identity.SessionContext;

/**
 * Planos e condições comerciais (H38, FR-49). {@code /api/v1/billing/**}: só o admin fastPay, com a verificação em
 * duas etapas (403 {@code ACESSO_RESTRITO_PLATAFORMA} para as demais identidades). {@code
 * /api/v1/establishment/commercial-conditions}: o dono na unidade escolhida (403 {@code PERMISSAO_NEGADA} para os
 * demais papéis). Dinheiro como texto com 2 casas ({@code "100.00"}) e percentual com 4 ({@code "1.0000"}), datas
 * {@code AAAA-MM-DD} no fuso da plataforma. Recusas: 400 {@code DADOS_INVALIDOS} com {@code field}; 404
 * {@code PLANO_NAO_ENCONTRADO}, {@code ESTABELECIMENTO_NAO_ENCONTRADO}, {@code CONDICAO_NAO_ENCONTRADA},
 * {@code VERSAO_NAO_ENCONTRADA}; 409 {@code DATA_OCUPADA}, {@code JA_EM_VIGOR}, {@code JA_CANCELADA}.
 */
@RestController
class BillingController {

    private final CommercialConditions conditions;
    private final SessionContext session;

    BillingController(CommercialConditions conditions, SessionContext session) {
        this.conditions = conditions;
        this.session = session;
    }

    // --- Tabela de planos ---

    @GetMapping("/api/v1/billing/plans")
    PlansView plans(HttpServletRequest request) {
        return new PlansView(conditions.today(),
                conditions.plans(session.requireIdentity(request)).stream().map(PlanTableView::of).toList());
    }

    @PostMapping("/api/v1/billing/plans/{plan}/versions")
    PlanTableView publish(@PathVariable String plan, @RequestBody PlanVersionRequest body,
            HttpServletRequest request) {
        UUID actor = session.requireIdentity(request);
        return PlanTableView.of(unwrap(conditions.publishPlanVersion(actor, plan, body.monthlyFee(),
                body.commissionPercent(), date(body.effectiveFrom())), "PLANO_NAO_ENCONTRADO",
                "Plano não encontrado."));
    }

    @PostMapping("/api/v1/billing/plans/versions/{id}/cancel")
    PlanTableView cancelVersion(@PathVariable UUID id, @RequestBody CancelRequest body, HttpServletRequest request) {
        UUID actor = session.requireIdentity(request);
        return PlanTableView.of(unwrap(conditions.cancelPlanVersion(actor, id, body == null ? null : body.reason()),
                "VERSAO_NAO_ENCONTRADA", "Versão da tabela não encontrada."));
    }

    // --- Condições por unidade (admin fastPay) ---

    @GetMapping("/api/v1/billing/establishments/{establishmentId}/conditions")
    UnitConditionsView unitConditions(@PathVariable UUID establishmentId, HttpServletRequest request) {
        return UnitConditionsView.of(unwrap(conditions.conditions(session.requireIdentity(request), establishmentId),
                "ESTABELECIMENTO_NAO_ENCONTRADO", "Estabelecimento não encontrado."));
    }

    @PostMapping("/api/v1/billing/establishments/{establishmentId}/conditions")
    UnitConditionsView assign(@PathVariable UUID establishmentId, @RequestBody ConditionRequest body,
            HttpServletRequest request) {
        UUID actor = session.requireIdentity(request);
        CommercialConditions.Draft draft = new CommercialConditions.Draft(body.plan(),
                Boolean.TRUE.equals(body.negotiated()), body.monthlyFee(), body.commissionPercent(), body.reason(),
                date(body.effectiveFrom()));
        return UnitConditionsView.of(unwrap(conditions.assign(actor, establishmentId, draft,
                UUID.randomUUID().toString()), "ESTABELECIMENTO_NAO_ENCONTRADO", "Estabelecimento não encontrado."));
    }

    @PostMapping("/api/v1/billing/establishments/{establishmentId}/conditions/{conditionId}/cancel")
    UnitConditionsView cancelCondition(@PathVariable UUID establishmentId, @PathVariable UUID conditionId,
            @RequestBody CancelRequest body, HttpServletRequest request) {
        UUID actor = session.requireIdentity(request);
        return UnitConditionsView.of(unwrap(conditions.cancelCondition(actor, establishmentId, conditionId,
                body == null ? null : body.reason(), UUID.randomUUID().toString()), "CONDICAO_NAO_ENCONTRADA",
                "Condição comercial não encontrada."));
    }

    // --- Dono ---

    @GetMapping("/api/v1/establishment/commercial-conditions")
    UnitConditionsView forOwner(HttpServletRequest request) {
        return UnitConditionsView.of(conditions.forOwner(session.requireIdentity(request),
                session.requireSelectedUnit(request)));
    }

    // --- Representação ---

    record PlanVersionRequest(String monthlyFee, String commissionPercent, String effectiveFrom) {
    }

    record ConditionRequest(String plan, Boolean negotiated, String monthlyFee, String commissionPercent,
            String reason, String effectiveFrom) {
    }

    record CancelRequest(String reason) {
    }

    record PlansView(LocalDate today, List<PlanTableView> plans) {
    }

    record PlanVersionView(UUID id, String monthlyFee, String commissionPercent, LocalDate effectiveFrom,
            LocalDate until, Status status, boolean initial, Instant createdAt, Instant canceledAt,
            String cancelReason, boolean cancelable) {
        static PlanVersionView of(PlanVersion v) {
            return v == null ? null : new PlanVersionView(v.id(), v.monthlyFee().toPlainString(),
                    v.commissionPercent().toPlainString(), v.effectiveFrom(), v.until(), v.status(), v.initial(),
                    v.createdAt(), v.canceledAt(), v.cancelReason(), v.cancelable());
        }
    }

    record PlanTableView(Plan plan, String label, PlanVersionView current, List<PlanVersionView> versions) {
        static PlanTableView of(PlanTable t) {
            return new PlanTableView(t.plan(), t.plan().label(), PlanVersionView.of(t.current()),
                    t.versions().stream().map(PlanVersionView::of).toList());
        }
    }

    record ConditionView(UUID id, Plan plan, String planLabel, String monthlyFee, String commissionPercent,
            boolean negotiated, String reason, LocalDate effectiveFrom, LocalDate until, Status status,
            Instant createdAt, Instant canceledAt, String cancelReason, boolean cancelable) {
        static ConditionView of(Condition c) {
            return c == null ? null : new ConditionView(c.id(), c.plan(), c.plan().label(),
                    c.monthlyFee().toPlainString(), c.commissionPercent().toPlainString(), c.negotiated(), c.reason(),
                    c.effectiveFrom(), c.until(), c.status(), c.createdAt(), c.canceledAt(), c.cancelReason(),
                    c.cancelable());
        }
    }

    record UnitConditionsView(UUID establishmentId, String establishmentName, LocalDate today, ConditionView current,
            List<ConditionView> conditions) {
        static UnitConditionsView of(UnitConditions u) {
            return new UnitConditionsView(u.establishmentId(), u.establishmentName(), u.today(),
                    ConditionView.of(u.current()), u.conditions().stream().map(ConditionView::of).toList());
        }
    }

    private static <T> T unwrap(Outcome<T> outcome, String notFoundCode, String notFoundMessage) {
        return switch (outcome) {
            case Done<T> done -> done.value();
            case Rejected<T> rejected -> {
                ErrorResponseException e = error(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS", rejected.message());
                e.getBody().setProperty("field", rejected.field());
                throw e;
            }
            case NotFound<T> notFound -> throw error(HttpStatus.NOT_FOUND, notFoundCode, notFoundMessage);
            case Conflict<T> conflict -> throw error(HttpStatus.CONFLICT, conflict.code(), conflict.message());
        };
    }

    /** Data {@code AAAA-MM-DD}; vazia ou inválida vira nula (recusada pela regra com mensagem própria). */
    private static LocalDate date(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.strip());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static ErrorResponseException error(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("urn:fastpay:problema:" + code.toLowerCase()));
        problem.setProperty("code", code);
        return new ErrorResponseException(status, problem, null);
    }
}
