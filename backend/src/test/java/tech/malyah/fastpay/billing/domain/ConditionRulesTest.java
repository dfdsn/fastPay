package tech.malyah.fastpay.billing.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import tech.malyah.fastpay.billing.domain.ConditionRules.Dated;
import tech.malyah.fastpay.billing.domain.ConditionRules.Status;
import tech.malyah.fastpay.billing.domain.ConditionRules.Timeline;

/** Limites, datas e linha do tempo das condições comerciais (H38, T-03 aprovada em 02/12/2026). */
class ConditionRulesTest {

    static final LocalDate HOJE = LocalDate.of(2026, 12, 2);

    @Test
    void mensalidadeDeZeroAoMaximoComDuasCasas() {
        assertThat(ConditionRules.fee("0")).contains(new BigDecimal("0.00"));
        assertThat(ConditionRules.fee("R$ 150,5")).contains(new BigDecimal("150.50"));
        assertThat(ConditionRules.fee("99999.99")).contains(new BigDecimal("99999.99"));
        assertThat(ConditionRules.fee("100000.00")).isEmpty();
        assertThat(ConditionRules.fee("10.001")).as("mais casas recusadas, nunca arredondadas").isEmpty();
        assertThat(ConditionRules.fee("-1")).isEmpty();
        assertThat(ConditionRules.fee(null)).isEmpty();
    }

    @Test
    void comissaoDeZeroACincoPorCentoComQuatroCasas() {
        assertThat(ConditionRules.commission("0")).contains(new BigDecimal("0.0000"));
        assertThat(ConditionRules.commission("0,6%")).contains(new BigDecimal("0.6000"));
        assertThat(ConditionRules.commission("5")).contains(new BigDecimal("5.0000"));
        assertThat(ConditionRules.commission("5.0001")).isEmpty();
        assertThat(ConditionRules.commission("0.12345")).isEmpty();
        assertThat(ConditionRules.commission("um")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "    ", "abcd"})
    void motivoCurtoRecusado(String motivo) {
        assertThat(ConditionRules.reason(motivo)).isEmpty();
    }

    @Test
    void motivoDeCincoATrezentos() {
        assertThat(ConditionRules.reason("  acordo  ")).contains("acordo");
        assertThat(ConditionRules.reason("x".repeat(300))).isPresent();
        assertThat(ConditionRules.reason("x".repeat(301))).isEmpty();
    }

    @Test
    void condicaoComecaHojeOuDepoisETabelaSoAPartirDeAmanha() {
        assertThat(ConditionRules.start(HOJE, HOJE, false)).isEmpty();
        assertThat(ConditionRules.start(HOJE.plusDays(30), HOJE, false)).isEmpty();
        assertThat(ConditionRules.start(HOJE.minusDays(1), HOJE, false)).isPresent();
        assertThat(ConditionRules.start(null, HOJE, false)).isPresent();
        assertThat(ConditionRules.start(HOJE, HOJE, true)).as("a tabela vigente nunca muda").isPresent();
        assertThat(ConditionRules.start(HOJE.plusDays(1), HOJE, true)).isEmpty();
    }

    @Test
    void soCancelaOQueAindaNaoComecou() {
        assertThat(ConditionRules.cancelable(HOJE.plusDays(1), HOJE)).isTrue();
        assertThat(ConditionRules.cancelable(HOJE, HOJE)).isFalse();
        assertThat(ConditionRules.cancelable(HOJE.minusDays(3), HOJE)).isFalse();
    }

    @Test
    void linhaDoTempoComEncerradaVigenteFuturaECancelada() {
        UUID antiga = UUID.randomUUID();
        UUID vigente = UUID.randomUUID();
        UUID futura = UUID.randomUUID();
        UUID cancelada = UUID.randomUUID();
        List<Dated> itens = List.of(
                new Dated(futura, HOJE.plusDays(10), false),
                new Dated(antiga, HOJE.minusDays(40), false),
                new Dated(cancelada, HOJE.plusDays(5), true),
                new Dated(vigente, HOJE.minusDays(1), false));

        Map<UUID, Timeline> linha = ConditionRules.timeline(itens, HOJE);

        assertThat(linha.get(antiga)).isEqualTo(new Timeline(Status.ENCERRADA, HOJE.minusDays(2)));
        assertThat(linha.get(vigente)).isEqualTo(new Timeline(Status.VIGENTE, HOJE.plusDays(9)));
        assertThat(linha.get(futura)).isEqualTo(new Timeline(Status.FUTURA, null));
        assertThat(linha.get(cancelada)).isEqualTo(new Timeline(Status.CANCELADA, null));
        assertThat(ConditionRules.inEffect(itens, HOJE)).contains(vigente);
        assertThat(ConditionRules.inEffect(itens, HOJE.plusDays(10))).contains(futura);
        assertThat(ConditionRules.inEffect(itens, HOJE.plusDays(5))).as("cancelada nunca vale").contains(vigente);
        assertThat(ConditionRules.inEffect(itens, HOJE.minusDays(41))).isEmpty();
    }

    @Test
    void semNadaIniciadoNaoHaVigente() {
        UUID futura = UUID.randomUUID();
        Map<UUID, Timeline> linha = ConditionRules.timeline(List.of(new Dated(futura, HOJE.plusDays(1), false)), HOJE);
        assertThat(linha.get(futura).status()).isEqualTo(Status.FUTURA);
        assertThat(ConditionRules.inEffect(List.of(new Dated(futura, HOJE.plusDays(1), false)), HOJE)).isEmpty();
    }
}
