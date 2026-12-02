# H38 — Evidência de planos e condições com vigência

Registro sanitizado. Claude Code, 02/12/2026, sessão em nuvem (Linux) com Docker. Sem segredos nem dados pessoais: identidades de teste com e-mail `@teste.invalid` e senhas fictícias.

## 1. O que foi entregue

| Peça | Arquivo | Decisão |
|---|---|---|
| Migration | `V26__planos_e_condicoes_comerciais.sql` | `plan_version` (tabela global de planos, versões por data de início, cancelamento com motivo) com a tabela inicial do PRD §13.1; `establishment_contract` (condição por unidade com valores copiados, negociada só com motivo, uma por data entre as não canceladas). O runtime só lê, insere e grava as colunas de cancelamento: sem `UPDATE` de valores nem `DELETE`. RLS: a tabela de planos só para o admin fastPay; a condição lida pela própria unidade ou pelo admin fastPay e gravada só pelo admin fastPay, em nome próprio |
| Regras | `billing.domain.ConditionRules` | Limites (mensalidade R$ 0,00–99.999,99 com 2 casas; comissão 0–5% com até 4 casas; mais casas recusadas, nunca arredondadas), motivo de 5 a 300, início (condição hoje ou depois; tabela a partir de amanhã), cancelamento só antes do início e a linha do tempo (vigente, agendada, encerrada no dia anterior à seguinte, cancelada) |
| Serviço | `billing.CommercialConditions`, `billing.Plan`, `JdbcBillingStore` | Admin fastPay: tabela, nova versão, cancelar versão; condições da unidade, nova condição (tabela vigente na data de início ou negociada), cancelar agendada; auditoria na unidade. Dono: consulta sem motivos e sem as canceladas. Contrato `inEffectInCurrentUnit(dia)` para a H40 |
| Permissão | `identity.Permission.VER_CONDICOES_COMERCIAIS`, `AccessPolicy` | Só o administrador do estabelecimento; fora do gerente (FR-49: gerente não gere assinatura), não delegável |
| API | `billing.web.BillingController` | `/api/v1/billing/**` (admin fastPay) e `/api/v1/establishment/commercial-conditions` (dono); ver especificação §6 |
| Frontend | `billing/billing.service.ts`, `billing/plans-page.ts`, `billing/unit-conditions-page.ts`, `billing/owner-conditions-page.ts`; links em `platform-admin/establishments-page.ts`, `session/unit-selection-page.ts`, `session/unit-home-page.ts` | Admin: "Tabela de planos" e "Condições comerciais de …" em cada estabelecimento. Dono: "Plano e condições" no início da unidade, só leitura |

Nenhuma dependência nova. Nenhuma cobrança, competência ou comissão foi criada: são da H40.

## 2. T-03 da H38 (aprovada por Diego em 02/12/2026, cartão no thread)

| Regra | Valor |
|---|---|
| Tabela | Inicial R$ 100 + 1%, Pro R$ 200 + 0,6%, Premium R$ 400 + 0,3%; versão nova só com início futuro; condições gravadas não mudam |
| Condição | Plano com valores da tabela vigente na data de início, ou negociados (R$ 0,00 a R$ 99.999,99; 0% a 5%, até 4 casas) com motivo de 5 a 300 |
| Vigência | Hoje ou futura (fuso de São Paulo), nunca retroativa, uma por data; agendada cancelável com motivo antes de começar; vigente e passadas nunca editadas nem apagadas |
| Quem vê | Admin fastPay gerencia; dono consulta sem o motivo interno; gerente, garçom, produção e suporte recebem acesso negado |
| Ciclo e comissão | A H40 grava a comissão da condição vigente no pagamento e aplica a mensalidade do ciclo que começar a partir da data de início, sem proporcional e sem recalcular nada antigo |

## 3. Testes

| Teste | Critério da H38 |
|---|---|
| `ConditionRulesTest` (10) | Limites de mensalidade e comissão (inclusive mais casas recusadas), motivo, início hoje/futuro e tabela só a partir de amanhã, cancelamento só antes do início, linha do tempo com encerrada (até o dia anterior à seguinte), vigente, agendada e cancelada, e "sem nada iniciado não há vigente" |
| `CommercialConditionsIntegrationTest.tabelaInicialDoPrdVigente` | Planos 100+1%, 200+0,6%, 400+0,3%, iniciais e não canceláveis |
| `…novaVersaoDaTabelaSoComInicioFuturoENaoMudaCondicaoGravada` | **Alteração da tabela não muda contratos antigos**: condição Premium de hoje fica em R$ 400 + 0,3% depois de publicada (e iniciada) a versão R$ 450 + 0,25%; condição nova depois da virada copia a tabela nova; versão com início hoje 400; mesma data 409 `DATA_OCUPADA` |
| `…versaoFuturaDaTabelaPodeSerCanceladaComMotivoAVigenteNao` | Cancelamento com motivo; repetido 409 `JA_CANCELADA`; tabela inicial 409 `JA_EM_VIGOR`; plano inexistente 404 |
| `…condicaoNegociadaPedeMotivoELimites` | Negociada sem motivo, mensalidade com 3 casas, comissão acima de 5%, plano inexistente, data retroativa e unidade inexistente recusados; negociada R$ 0,00 + 0,45% com motivo vigente e auditada |
| `…condicaoFuturaUmaPorDataCanceladaAntesDeComecar` | **Datas/ciclo**: vigente termina no dia anterior à agendada; uma por data; vigente não se cancela; agendada cancelada libera a data; o banco recusa mudar valor ou apagar a condição pelo papel da aplicação |
| `…vigenteNoDiaParaComissaoECicloNaoMudaComCondicaoPosterior` | **Comissão original preservada**: o contrato da H40 devolve a condição do dia (1% até a véspera da troca, 0,2% a partir dela) e nada antes da primeira |
| `…donoConsultaSemMotivosEDemaisPapeisSaoRecusados` | **Acesso indevido negado**: dono vê vigente e agendada sem motivos e sem a cancelada; gerente, garçom e produção 403 `PERMISSAO_NEGADA`; dono não lê a tabela nem grava condição (403 `ACESSO_RESTRITO_PLATAFORMA`); sem sessão 401 |
| `…outraUnidadeNaoVeACondicaoENaoLeATabela` | RLS: outra unidade não vê a condição; a loja não lê a tabela de planos |
| `AccessPolicyTest` | Matriz: `VER_CONDICOES_COMERCIAIS` só do administrador do estabelecimento |
| `MigrationsIntegrationTest` | 26 migrations em banco vazio e a partir da V1 |
| `billing-pages.spec.ts` (7) | Formatos (R$, %, data); admin vê vigente, agendada e motivo e cancela com motivo; grava negociada e mostra a recusa do servidor; aviso para quem não é admin fastPay; publica versão da tabela; dono vê sem ações; gerente vê aviso de acesso restrito |

## 4. Execuções

| Comando | Ambiente | Resultado |
|---|---|---|
| `./mvnw -B -ntp clean verify` | Contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble`, Testcontainers PostgreSQL | Verde: 528 testes, 0 falhas; Modulith, enforcer e JaCoCo aprovados |
| `./scripts/verify.sh frontend` (npm ci, lint, test:ci, build) | Contêiner `node:24.18.0-trixie-slim` | Verde: 40 arquivos, 231 testes; lint e build sem erro |

Não executados: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado).
