package tech.malyah.fastpay.billing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import tech.malyah.fastpay.identity.IdentityFixtures;
import tech.malyah.fastpay.identity.MembershipRole;
import tech.malyah.fastpay.identity.MfaFixtures;
import tech.malyah.fastpay.identity.infrastructure.MfaSecretCipher;
import tech.malyah.fastpay.identity.web.Browser;
import tech.malyah.fastpay.identity.web.StaffLogin;
import tech.malyah.fastpay.tenancy.TenantTransactions;
import tech.malyah.fastpay.testsupport.AdjustableClock;
import tech.malyah.fastpay.testsupport.PostgresIntegrationTest;

/**
 * Planos e condições comerciais pela API (H38, FR-49, FR-50, FR-53), com PostgreSQL real, RLS, Spring Session,
 * CSRF e relógio controlado: só o admin fastPay gerencia; o dono consulta sem motivos internos; gerente, garçom e
 * produção são recusados; valores copiados na gravação (tabela nova não muda condição gravada); vigência futura,
 * cancelamento só antes do início e uma condição por data; a condição vigente no dia, para a comissão e o ciclo
 * (H40), não muda com condições posteriores.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(CommercialConditionsIntegrationTest.RelogioControlado.class)
class CommercialConditionsIntegrationTest extends PostgresIntegrationTest {

    static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    @TestConfiguration
    static class RelogioControlado {
        @Bean
        @Primary
        AdjustableClock relogio() {
            return new AdjustableClock(Instant.now().truncatedTo(ChronoUnit.MICROS));
        }
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    AdjustableClock relogio;

    @Autowired
    MfaSecretCipher cifra;

    @Autowired
    CommercialConditions condicoes;

    @Autowired
    TenantTransactions tenants;

    @Autowired
    JdbcTemplate runtime;

    IdentityFixtures fixtures = new IdentityFixtures(admin());
    StaffLogin login;
    Browser adminFastPay;
    UUID adminId;
    UUID loja;
    UUID dono;
    UUID gerente;
    UUID garcom;
    UUID producao;

    @BeforeEach
    void montar() throws Exception {
        relogio.advance(Duration.ofSeconds(30));
        login = new StaffLogin(mvc, fixtures, new MfaFixtures(admin(), cifra), relogio);
        adminId = fixtures.identity("Bia da fastPay", "ADMIN_FASTPAY");
        adminFastPay = login.signIn(adminId);
        loja = fixtures.establishment("Bar das Condições");
        dono = fixtures.identity("Dora Dona");
        gerente = fixtures.identity("Gui Gerente");
        garcom = fixtures.identity("Gina Garçom");
        producao = fixtures.identity("Pedro Produção");
        fixtures.membership(dono, loja, MembershipRole.ADMIN_ESTABELECIMENTO);
        fixtures.membership(gerente, loja, MembershipRole.GERENTE);
        fixtures.membership(garcom, loja, MembershipRole.GARCOM);
        fixtures.membership(producao, loja, MembershipRole.PRODUCAO);
    }

    // --- Tabela de planos ---

    @Test
    void tabelaInicialDoPrdVigente() throws Exception {
        adminFastPay.get("/api/v1/billing/plans").andExpect(status().isOk())
                .andExpect(jsonPath("$.today").value(hoje().toString()))
                .andExpect(jsonPath("$.plans[0].plan").value("INICIAL"))
                .andExpect(jsonPath("$.plans[0].label").value("Inicial"))
                .andExpect(jsonPath("$.plans[0].versions[0].monthlyFee").value("100.00"))
                .andExpect(jsonPath("$.plans[0].versions[0].commissionPercent").value("1.0000"))
                .andExpect(jsonPath("$.plans[0].versions[0].initial").value(true))
                .andExpect(jsonPath("$.plans[0].versions[0].cancelable").value(false))
                .andExpect(jsonPath("$.plans[1].plan").value("PRO"))
                .andExpect(jsonPath("$.plans[1].versions[0].monthlyFee").value("200.00"))
                .andExpect(jsonPath("$.plans[1].versions[0].commissionPercent").value("0.6000"))
                .andExpect(jsonPath("$.plans[2].plan").value("PREMIUM"))
                .andExpect(jsonPath("$.plans[2].versions[0].monthlyFee").value("400.00"))
                .andExpect(jsonPath("$.plans[2].versions[0].commissionPercent").value("0.3000"));
    }

    @Test
    void novaVersaoDaTabelaSoComInicioFuturoENaoMudaCondicaoGravada() throws Exception {
        LocalDate virada = dataLivre();
        // Condição com a tabela vigente (Premium R$ 400 + 0,3%) começando hoje.
        definir(loja, "PREMIUM", false, null, null, null, hoje()).andExpect(status().isOk())
                .andExpect(jsonPath("$.current.monthlyFee").value("400.00"))
                .andExpect(jsonPath("$.current.commissionPercent").value("0.3000"))
                .andExpect(jsonPath("$.current.negotiated").value(false));

        adminFastPay.post("/api/v1/billing/plans/PREMIUM/versions", versao("450.00", "0.25", hoje()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("effectiveFrom"));
        String resposta = adminFastPay.post("/api/v1/billing/plans/PREMIUM/versions", versao("450.00", "0.25", virada))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plan").value("PREMIUM"))
                .andReturn().getResponse().getContentAsString();
        List<String> futuras = JsonPath.read(resposta, "$.versions[?(@.effectiveFrom == '" + virada + "')].status");
        assertThat(futuras).containsExactly("FUTURA");
        adminFastPay.post("/api/v1/billing/plans/PREMIUM/versions", versao("460.00", "0.25", virada))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DATA_OCUPADA"));

        // Condição gravada não muda, nem quando a nova tabela começa a valer.
        relogio.advance(Duration.ofDays(virada.toEpochDay() - hoje().toEpochDay()));
        adminFastPay = login.signIn(adminId);
        adminFastPay.get("/api/v1/billing/establishments/" + loja + "/conditions").andExpect(status().isOk())
                .andExpect(jsonPath("$.current.monthlyFee").value("400.00"))
                .andExpect(jsonPath("$.current.commissionPercent").value("0.3000"));

        // Condição nova a partir da virada copia a tabela nova.
        definir(loja, "PREMIUM", false, null, null, null, virada.plusDays(1)).andExpect(status().isOk())
                .andExpect(jsonPath("$.conditions[1].monthlyFee").value("450.00"))
                .andExpect(jsonPath("$.conditions[1].commissionPercent").value("0.2500"));
    }

    @Test
    void versaoFuturaDaTabelaPodeSerCanceladaComMotivoAVigenteNao() throws Exception {
        LocalDate data = dataLivre();
        String resposta = adminFastPay.post("/api/v1/billing/plans/PRO/versions", versao("210", "0.6", data))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String id = JsonPath.<List<String>>read(resposta, "$.versions[?(@.effectiveFrom == '" + data + "')].id")
                .getFirst();
        adminFastPay.post("/api/v1/billing/plans/versions/" + id + "/cancel", "{\"reason\":\"x\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("reason"));
        adminFastPay.post("/api/v1/billing/plans/versions/" + id + "/cancel", "{\"reason\":\"valor errado\"}")
                .andExpect(status().isOk());
        adminFastPay.post("/api/v1/billing/plans/versions/" + id + "/cancel", "{\"reason\":\"valor errado\"}")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("JA_CANCELADA"));
        adminFastPay.post("/api/v1/billing/plans/versions/6a1d0e1c-38a0-4c1e-9f00-000000000002/cancel",
                "{\"reason\":\"tentar cancelar a inicial\"}")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("JA_EM_VIGOR"));
        adminFastPay.post("/api/v1/billing/plans/BASICO/versions", versao("1", "1", data))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("PLANO_NAO_ENCONTRADO"));
    }

    // --- Condição da unidade ---

    @Test
    void condicaoNegociadaPedeMotivoELimites() throws Exception {
        definir(loja, "PRO", true, "150.00", "0.5", null, hoje())
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("reason"));
        definir(loja, "PRO", true, "150.001", "0.5", "parceria de lançamento", hoje())
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("monthlyFee"));
        definir(loja, "PRO", true, "150", "5.5", "parceria de lançamento", hoje())
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("commissionPercent"));
        definir(loja, "OURO", false, null, null, null, hoje())
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("plan"));
        definir(loja, "PRO", false, null, null, null, hoje().minusDays(1))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.field").value("effectiveFrom"));
        definir(UUID.randomUUID(), "PRO", false, null, null, null, hoje())
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("ESTABELECIMENTO_NAO_ENCONTRADO"));

        definir(loja, "PRO", true, "0", "0,45", "  parceria de lançamento  ", hoje()).andExpect(status().isOk())
                .andExpect(jsonPath("$.current.plan").value("PRO"))
                .andExpect(jsonPath("$.current.monthlyFee").value("0.00"))
                .andExpect(jsonPath("$.current.commissionPercent").value("0.4500"))
                .andExpect(jsonPath("$.current.negotiated").value(true))
                .andExpect(jsonPath("$.current.reason").value("parceria de lançamento"))
                .andExpect(jsonPath("$.current.status").value("VIGENTE"))
                .andExpect(jsonPath("$.current.cancelable").value(false));

        assertThat(admin().queryForList("SELECT action FROM fastpay.audit_event WHERE establishment_id = ?",
                String.class, loja)).containsExactly("condicao_comercial.definida");
    }

    @Test
    void condicaoFuturaUmaPorDataCanceladaAntesDeComecar() throws Exception {
        definir(loja, "INICIAL", false, null, null, null, hoje()).andExpect(status().isOk());
        LocalDate proximoMes = hoje().plusMonths(1);
        String resposta = definir(loja, "PRO", false, null, null, null, proximoMes).andExpect(status().isOk())
                .andExpect(jsonPath("$.current.plan").value("INICIAL"))
                .andExpect(jsonPath("$.current.until").value(proximoMes.minusDays(1).toString()))
                .andExpect(jsonPath("$.conditions[1].status").value("FUTURA"))
                .andExpect(jsonPath("$.conditions[1].cancelable").value(true))
                .andReturn().getResponse().getContentAsString();
        String futura = JsonPath.read(resposta, "$.conditions[1].id");
        String vigente = JsonPath.read(resposta, "$.conditions[0].id");

        definir(loja, "PREMIUM", false, null, null, null, proximoMes)
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DATA_OCUPADA"));
        cancelar(loja, vigente, "não pode mais")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("JA_EM_VIGOR"));
        cancelar(loja, futura, "dono desistiu da troca").andExpect(status().isOk())
                .andExpect(jsonPath("$.conditions[1].status").value("CANCELADA"))
                .andExpect(jsonPath("$.conditions[1].cancelReason").value("dono desistiu da troca"))
                .andExpect(jsonPath("$.current.until").doesNotExist());
        cancelar(loja, UUID.randomUUID().toString(), "não existe esta")
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("CONDICAO_NAO_ENCONTRADA"));
        // Depois de cancelada, a data fica livre.
        definir(loja, "PREMIUM", false, null, null, null, proximoMes).andExpect(status().isOk());

        // O banco não deixa mudar valor de condição gravada nem apagar.
        assertThat(recusadoPeloBanco("UPDATE fastpay.establishment_contract SET monthly_fee = 1 WHERE id = '"
                + vigente + "'")).isTrue();
        assertThat(recusadoPeloBanco("DELETE FROM fastpay.establishment_contract WHERE id = '" + vigente + "'"))
                .isTrue();
    }

    @Test
    void vigenteNoDiaParaComissaoECicloNaoMudaComCondicaoPosterior() throws Exception {
        LocalDate hoje = hoje();
        definir(loja, "INICIAL", false, null, null, null, hoje).andExpect(status().isOk());
        definir(loja, "PREMIUM", true, "350", "0.2", "volume alto negociado", hoje.plusDays(10))
                .andExpect(status().isOk());

        CommercialConditions.InEffect agora = noDia(hoje.plusDays(9)).orElseThrow();
        assertThat(agora.plan()).isEqualTo(Plan.INICIAL);
        assertThat(agora.commissionPercent()).isEqualByComparingTo(new BigDecimal("1"));
        CommercialConditions.InEffect depois = noDia(hoje.plusDays(10)).orElseThrow();
        assertThat(depois.plan()).isEqualTo(Plan.PREMIUM);
        assertThat(depois.monthlyFee()).isEqualByComparingTo(new BigDecimal("350.00"));
        assertThat(depois.commissionPercent()).isEqualByComparingTo(new BigDecimal("0.2"));
        assertThat(noDia(hoje.minusDays(1))).isEmpty();
    }

    // --- Quem vê ---

    @Test
    void donoConsultaSemMotivosEDemaisPapeisSaoRecusados() throws Exception {
        definir(loja, "PRO", true, "180", "0.6", "desconto de parceria", hoje()).andExpect(status().isOk());
        String resposta = definir(loja, "INICIAL", false, null, null, null, hoje().plusDays(20))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String futura = JsonPath.read(resposta, "$.conditions[1].id");
        definir(loja, "PREMIUM", false, null, null, null, hoje().plusDays(30)).andExpect(status().isOk());
        cancelar(loja, futura, "mudou de ideia").andExpect(status().isOk());

        login.inUnit(dono, loja).get("/api/v1/establishment/commercial-conditions").andExpect(status().isOk())
                .andExpect(jsonPath("$.establishmentName").value("Bar das Condições"))
                .andExpect(jsonPath("$.current.plan").value("PRO"))
                .andExpect(jsonPath("$.current.monthlyFee").value("180.00"))
                .andExpect(jsonPath("$.current.negotiated").value(true))
                .andExpect(jsonPath("$.current.reason").doesNotExist())
                .andExpect(jsonPath("$.current.cancelable").value(false))
                .andExpect(jsonPath("$.conditions.length()").value(2))
                .andExpect(jsonPath("$.conditions[1].plan").value("PREMIUM"))
                .andExpect(jsonPath("$.conditions[1].status").value("FUTURA"));

        for (UUID semAcesso : List.of(gerente, garcom, producao)) {
            login.inUnit(semAcesso, loja).get("/api/v1/establishment/commercial-conditions")
                    .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("PERMISSAO_NEGADA"));
        }
        Browser donoNavegador = login.inUnit(dono, loja);
        donoNavegador.get("/api/v1/billing/plans").andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACESSO_RESTRITO_PLATAFORMA"));
        donoNavegador.get("/api/v1/billing/establishments/" + loja + "/conditions").andExpect(status().isForbidden());
        donoNavegador.post("/api/v1/billing/establishments/" + loja + "/conditions",
                condicao("PREMIUM", true, "0", "0", "dono se dá desconto", hoje().plusDays(40)))
                .andExpect(status().isForbidden());
        new Browser(mvc).get("/api/v1/billing/plans").andExpect(status().isUnauthorized());
    }

    @Test
    void outraUnidadeNaoVeACondicaoENaoLeATabela() throws Exception {
        definir(loja, "PRO", true, "180", "0.6", "desconto de parceria", hoje()).andExpect(status().isOk());
        UUID outra = fixtures.establishment("Outro Bar");
        // Runtime no contexto da outra unidade: nada da loja, nada da tabela.
        Integer contratos = tenants.inEstablishment(outra, () -> runtime.queryForObject(
                "SELECT count(*) FROM fastpay.establishment_contract", Integer.class));
        Integer tabela = tenants.inEstablishment(loja, () -> runtime.queryForObject(
                "SELECT count(*) FROM fastpay.plan_version", Integer.class));
        assertThat(contratos).isZero();
        assertThat(tabela).isZero();
    }

    // --- Apoio ---

    private java.util.Optional<CommercialConditions.InEffect> noDia(LocalDate dia) {
        return tenants.inEstablishment(loja, () -> condicoes.inEffectInCurrentUnit(dia));
    }

    private org.springframework.test.web.servlet.ResultActions definir(UUID unidade, String plano, boolean negociado,
            String mensalidade, String comissao, String motivo, LocalDate inicio) throws Exception {
        return adminFastPay.post("/api/v1/billing/establishments/" + unidade + "/conditions",
                condicao(plano, negociado, mensalidade, comissao, motivo, inicio));
    }

    private org.springframework.test.web.servlet.ResultActions cancelar(UUID unidade, String id, String motivo)
            throws Exception {
        return adminFastPay.post("/api/v1/billing/establishments/" + unidade + "/conditions/" + id + "/cancel",
                "{\"reason\":\"" + motivo + "\"}");
    }

    private boolean recusadoPeloBanco(String sql) {
        try {
            int linhas = tenants.inEstablishmentAs(loja, adminId, () -> runtime.update(sql));
            return linhas == 0;
        } catch (DataAccessException e) {
            return true;
        }
    }

    private LocalDate hoje() {
        return LocalDate.ofInstant(relogio.instant(), FUSO);
    }

    /** Data distante e aleatória: a tabela é global e compartilhada entre os testes. */
    private LocalDate dataLivre() {
        return hoje().plusDays(400 + ThreadLocalRandom.current().nextInt(20_000));
    }

    private static String versao(String mensalidade, String comissao, LocalDate inicio) {
        return "{\"monthlyFee\":\"" + mensalidade + "\",\"commissionPercent\":\"" + comissao
                + "\",\"effectiveFrom\":\"" + inicio + "\"}";
    }

    private static String condicao(String plano, boolean negociado, String mensalidade, String comissao,
            String motivo, LocalDate inicio) {
        return "{\"plan\":\"" + plano + "\",\"negotiated\":" + negociado
                + ",\"monthlyFee\":" + json(mensalidade) + ",\"commissionPercent\":" + json(comissao)
                + ",\"reason\":" + json(motivo) + ",\"effectiveFrom\":\"" + inicio + "\"}";
    }

    private static String json(String valor) {
        return valor == null ? "null" : "\"" + valor + "\"";
    }
}
