package tech.malyah.fastpay.billing.infrastructure;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import tech.malyah.fastpay.billing.Plan;

/**
 * Tabela de planos e condições comerciais (H38, V26). Roda sob RLS com o contexto já aberto: o admin fastPay lê
 * tudo e grava em nome próprio (a condição, só na unidade do contexto); a unidade lê a própria condição.
 */
@Repository
public class JdbcBillingStore {

    private final JdbcTemplate jdbc;

    JdbcBillingStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record PlanVersionRow(UUID id, Plan plan, BigDecimal monthlyFee, BigDecimal commissionPercent,
            LocalDate effectiveFrom, boolean initial, Instant createdAt, Instant canceledAt, String cancelReason) {
    }

    public record ContractRow(UUID id, UUID establishmentId, Plan plan, UUID planVersionId, BigDecimal monthlyFee,
            BigDecimal commissionPercent, boolean negotiated, String reason, LocalDate effectiveFrom,
            Instant createdAt, Instant canceledAt, String cancelReason) {
    }

    private static final String PLAN_COLUMNS = """
            id, plan, monthly_fee, commission_percent, effective_from, created_by IS NULL AS initial, created_at,
            canceled_at, cancel_reason
            """;

    private static final String CONTRACT_COLUMNS = """
            id, establishment_id, plan, plan_version_id, monthly_fee, commission_percent, negotiated, reason,
            effective_from, created_at, canceled_at, cancel_reason
            """;

    /** Todas as versões da tabela, por plano e data de início. */
    public List<PlanVersionRow> planVersions() {
        return jdbc.query("SELECT " + PLAN_COLUMNS + " FROM plan_version ORDER BY plan, effective_from, created_at",
                JdbcBillingStore::planVersion);
    }

    public List<PlanVersionRow> planVersions(Plan plan) {
        return jdbc.query("SELECT " + PLAN_COLUMNS + """
                 FROM plan_version WHERE plan = ? ORDER BY effective_from, created_at
                """, JdbcBillingStore::planVersion, plan.name());
    }

    public Optional<PlanVersionRow> planVersion(UUID id, boolean lock) {
        return jdbc.query("SELECT " + PLAN_COLUMNS + " FROM plan_version WHERE id = ?" + (lock ? " FOR UPDATE" : ""),
                JdbcBillingStore::planVersion, id).stream().findFirst();
    }

    public void insertPlanVersion(UUID id, Plan plan, BigDecimal fee, BigDecimal commission, LocalDate from,
            UUID createdBy, Instant now) {
        jdbc.update("""
                INSERT INTO plan_version (id, plan, monthly_fee, commission_percent, effective_from, created_by,
                                          created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, id, plan.name(), fee, commission, from, createdBy, Timestamp.from(now));
    }

    public boolean cancelPlanVersion(UUID id, UUID actor, String reason, Instant now) {
        return jdbc.update("""
                UPDATE plan_version SET canceled_at = ?, canceled_by = ?, cancel_reason = ?
                 WHERE id = ? AND canceled_at IS NULL
                """, Timestamp.from(now), actor, reason, id) == 1;
    }

    /** Condições da unidade do contexto, por data de início. */
    public List<ContractRow> contractsInCurrentUnit() {
        return jdbc.query("SELECT " + CONTRACT_COLUMNS + """
                 FROM establishment_contract WHERE establishment_id = current_establishment_id()
                 ORDER BY effective_from, created_at
                """, JdbcBillingStore::contract);
    }

    public Optional<ContractRow> contractInCurrentUnit(UUID id, boolean lock) {
        return jdbc.query("SELECT " + CONTRACT_COLUMNS + """
                 FROM establishment_contract WHERE establishment_id = current_establishment_id() AND id = ?
                """ + (lock ? " FOR UPDATE" : ""), JdbcBillingStore::contract, id).stream().findFirst();
    }

    public void insertContract(UUID id, Plan plan, UUID planVersionId, BigDecimal fee, BigDecimal commission,
            boolean negotiated, String reason, LocalDate from, UUID createdBy, Instant now) {
        jdbc.update("""
                INSERT INTO establishment_contract (id, establishment_id, plan, plan_version_id, monthly_fee,
                                                    commission_percent, negotiated, reason, effective_from,
                                                    created_by, created_at)
                VALUES (?, current_establishment_id(), ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, id, plan.name(), planVersionId, fee, commission, negotiated, reason, from, createdBy,
                Timestamp.from(now));
    }

    public boolean cancelContract(UUID id, UUID actor, String reason, Instant now) {
        return jdbc.update("""
                UPDATE establishment_contract SET canceled_at = ?, canceled_by = ?, cancel_reason = ?
                 WHERE establishment_id = current_establishment_id() AND id = ? AND canceled_at IS NULL
                """, Timestamp.from(now), actor, reason, id) == 1;
    }

    public void audit(String action, UUID subjectId, UUID actorId, String detail, String correlationId) {
        jdbc.update("""
                INSERT INTO audit_event (id, establishment_id, action, subject_id, actor_id, detail, correlation_id)
                VALUES (?, current_establishment_id(), ?, ?, ?, ?, ?)
                """, UUID.randomUUID(), action, subjectId, actorId, detail, correlationId);
    }

    private static PlanVersionRow planVersion(ResultSet rs, int n) throws SQLException {
        return new PlanVersionRow(rs.getObject("id", UUID.class), Plan.valueOf(rs.getString("plan")),
                rs.getBigDecimal("monthly_fee"), rs.getBigDecimal("commission_percent"),
                rs.getObject("effective_from", LocalDate.class), rs.getBoolean("initial"),
                instant(rs, "created_at"), instant(rs, "canceled_at"), rs.getString("cancel_reason"));
    }

    private static ContractRow contract(ResultSet rs, int n) throws SQLException {
        return new ContractRow(rs.getObject("id", UUID.class), rs.getObject("establishment_id", UUID.class),
                Plan.valueOf(rs.getString("plan")), rs.getObject("plan_version_id", UUID.class),
                rs.getBigDecimal("monthly_fee"), rs.getBigDecimal("commission_percent"), rs.getBoolean("negotiated"),
                rs.getString("reason"), rs.getObject("effective_from", LocalDate.class), instant(rs, "created_at"),
                instant(rs, "canceled_at"), rs.getString("cancel_reason"));
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp t = rs.getTimestamp(column);
        return t == null ? null : t.toInstant();
    }
}
