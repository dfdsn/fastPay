package tech.malyah.fastpay.billing.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Regras puras de planos e condições comerciais (H38, FR-49, FR-50, FR-53; T-03 da H38 aprovada por Diego em
 * 02/12/2026): limites de mensalidade e comissão, motivo, data de início e a linha do tempo das vigências.
 *
 * <p>Vigência por dia (fuso da plataforma): vale o item não cancelado de maior data de início já iniciada; os de
 * data futura são futuros; os anteriores ao vigente estão encerrados (no dia anterior ao início do seguinte).
 */
public final class ConditionRules {

    public static final int MONEY_SCALE = 2;
    public static final int PERCENT_SCALE = 4;
    public static final BigDecimal FEE_MAX = new BigDecimal("99999.99");
    public static final BigDecimal COMMISSION_MAX = new BigDecimal("5.0000");
    public static final int REASON_MIN = 5;
    public static final int REASON_MAX = 300;

    private static final Pattern NUMBER = Pattern.compile("\\d{1,6}([.,]\\d{1,6})?");

    /** Campo recusado e mensagem em português para a tela. */
    public record Problem(String field, String message) {
    }

    public enum Status {
        VIGENTE, FUTURA, ENCERRADA, CANCELADA
    }

    /** Item com vigência: tabela de um plano ou condição de uma unidade. */
    public record Dated(UUID id, LocalDate effectiveFrom, boolean canceled) {
    }

    /** Situação de um item no dia, com o último dia de vigência (nulo se não há sucessor). */
    public record Timeline(Status status, LocalDate until) {
    }

    private ConditionRules() {
    }

    /** Mensalidade de R$ 0,00 a R$ 99.999,99, até 2 casas (mais casas são recusadas, nunca arredondadas). */
    public static Optional<BigDecimal> fee(String raw) {
        return decimal(raw, MONEY_SCALE).filter(v -> v.compareTo(FEE_MAX) <= 0);
    }

    /** Comissão integrada de 0% a 5%, até 4 casas. */
    public static Optional<BigDecimal> commission(String raw) {
        return decimal(raw, PERCENT_SCALE).filter(v -> v.compareTo(COMMISSION_MAX) <= 0);
    }

    public static Problem feeProblem() {
        return new Problem("monthlyFee", "Informe a mensalidade de R$ 0,00 a R$ 99.999,99, com até 2 casas.");
    }

    public static Problem commissionProblem() {
        return new Problem("commissionPercent", "Informe a comissão de 0% a 5%, com até 4 casas.");
    }

    /** Motivo de 5 a 300 caracteres, sem espaços nas pontas. */
    public static Optional<String> reason(String raw) {
        if (raw == null) {
            return Optional.empty();
        }
        String s = raw.strip();
        return s.length() >= REASON_MIN && s.length() <= REASON_MAX ? Optional.of(s) : Optional.empty();
    }

    public static Problem reasonProblem(String field) {
        return new Problem(field, "Escreva o motivo, de 5 a 300 caracteres.");
    }

    /**
     * Data de início: condição da unidade hoje ou futura; versão da tabela só futura (a vigente nunca muda).
     * Nunca retroativa.
     */
    public static Optional<Problem> start(LocalDate effectiveFrom, LocalDate today, boolean futureOnly) {
        if (effectiveFrom == null) {
            return Optional.of(new Problem("effectiveFrom", "Informe a data de início."));
        }
        if (futureOnly && !effectiveFrom.isAfter(today)) {
            return Optional.of(new Problem("effectiveFrom", "A nova versão da tabela começa a partir de amanhã."));
        }
        if (effectiveFrom.isBefore(today)) {
            return Optional.of(new Problem("effectiveFrom", "A data de início não pode ser anterior a hoje."));
        }
        return Optional.empty();
    }

    /** Só se cancela o que ainda não começou a valer. */
    public static boolean cancelable(LocalDate effectiveFrom, LocalDate today) {
        return effectiveFrom.isAfter(today);
    }

    /** Situação de cada item no dia {@code today}. */
    public static Map<UUID, Timeline> timeline(List<Dated> items, LocalDate today) {
        List<Dated> active = new ArrayList<>(items.stream().filter(d -> !d.canceled()).toList());
        active.sort(Comparator.comparing(Dated::effectiveFrom));
        Map<UUID, Timeline> result = new HashMap<>();
        UUID current = active.stream().filter(d -> !d.effectiveFrom().isAfter(today))
                .reduce((a, b) -> b).map(Dated::id).orElse(null);
        for (int i = 0; i < active.size(); i++) {
            Dated d = active.get(i);
            LocalDate until = i + 1 < active.size() ? active.get(i + 1).effectiveFrom().minusDays(1) : null;
            Status status = d.effectiveFrom().isAfter(today) ? Status.FUTURA
                    : d.id().equals(current) ? Status.VIGENTE : Status.ENCERRADA;
            result.put(d.id(), new Timeline(status, until));
        }
        items.stream().filter(Dated::canceled)
                .forEach(d -> result.put(d.id(), new Timeline(Status.CANCELADA, null)));
        return result;
    }

    /** Item vigente no dia: o não cancelado de maior data de início já iniciada. */
    public static Optional<UUID> inEffect(List<Dated> items, LocalDate day) {
        return items.stream().filter(d -> !d.canceled() && !d.effectiveFrom().isAfter(day))
                .max(Comparator.comparing(Dated::effectiveFrom)).map(Dated::id);
    }

    private static Optional<BigDecimal> decimal(String raw, int scale) {
        if (raw == null) {
            return Optional.empty();
        }
        String s = raw.strip();
        if (s.startsWith("R$")) {
            s = s.substring(2).strip();
        }
        if (s.endsWith("%")) {
            s = s.substring(0, s.length() - 1).strip();
        }
        if (!NUMBER.matcher(s).matches()) {
            return Optional.empty();
        }
        BigDecimal value = new BigDecimal(s.replace(',', '.'));
        if (value.scale() > scale) {
            return Optional.empty();
        }
        return Optional.of(value.setScale(scale, RoundingMode.UNNECESSARY));
    }
}
