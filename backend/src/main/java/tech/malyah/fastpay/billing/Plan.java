package tech.malyah.fastpay.billing;

/** Planos do MVP (PRD §13.1): mesmas funcionalidades, mudam mensalidade e comissão integrada. */
public enum Plan {
    INICIAL("Inicial"),
    PRO("Pro"),
    PREMIUM("Premium");

    private final String label;

    Plan(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
