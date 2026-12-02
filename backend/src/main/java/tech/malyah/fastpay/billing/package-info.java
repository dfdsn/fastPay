/**
 * Comercial da plataforma: planos, condições por estabelecimento e, depois, competências, mensalidade e comissão
 * (especificação §2, {@code billing}). Desde H38 (FR-49, FR-50, FR-53): a tabela de planos com versões por data de
 * início e a condição comercial de cada unidade, com valores copiados na gravação, vigência futura, cancelamento
 * antes do início e histórico. O admin fastPay gerencia; o dono consulta. API pública:
 * {@link tech.malyah.fastpay.billing.CommercialConditions} (a H40 lê a condição vigente no início do ciclo e no
 * pagamento) e {@link tech.malyah.fastpay.billing.Plan}.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Comercial")
package tech.malyah.fastpay.billing;
