# Progresso — fastPay

Atualizado em 08/10/2026. Responsável pelo aceite: Diego.

## Situação real

Atualizado em 04/11/2026 por Claude Code (H19 reconciliada: PR #26 mergeado em `develop` `1bdfa6e`, CI de `develop` verde; T-03 da H19 aprovada por Diego; H18 reconciliada: PR #24 mergeado em `develop` `d77b512`, CI de `develop` verde; T-03 da H18 aprovada por Diego; H17 reconciliada: PR #23 mergeado em `develop` `e575de0`, CI de `develop` verde; T-03 da H17 aprovada por Diego; H16 reconciliada: PR #21 mergeado em `develop` `da4e270`, CI de `develop` verde; T-03 da H16 aprovada por Diego; H15 reconciliada: PR #19 mergeado em `develop` `d3ec085`, CI de `develop` verde; P-07 recuperação avulsa, P-18, T-01 `qrcodegen` e T-03 da H15 aprovadas por Diego; H14 reconciliada: PR #17 mergeado em `develop` `cf1fccb`, CI de `develop` verde; T-03 da H14 e P-17 aprovadas por Diego; H13 reconciliada: PR #15 mergeado em `develop` `6dbf324`, CI de `develop` verde; T-03/T-04 de imagens e `imageio-webp` aprovados por Diego).

**Correção de registro (08/10/2026):** até 08/10/2026 o repositório local não tinha nenhum commit, embora esta seção dissesse que `main`, `develop` e `feature/H01-bootstrap` existiam. A chave GPG de Diego (assinatura obrigatória) estava bloqueada. Depois de desbloqueada, os commits foram criados: pacote documental em `main` (e `develop`), H01 em `feature/H01-bootstrap` e H02 em `feature/H02-ambientes-docker-ci`, criada a partir da H01 porque a H01 ainda não está em `develop`.

**Troca de história:** em 08/10/2026 Diego pediu “Implemente a próxima história elegível” com a H01 aguardando validação. Tratei o pedido como a autorização explícita de troca exigida pelo AGENTS. A H01 continua aguardando validação.

**Remoto:** `https://github.com/dfdsn/fastPay` desde 08/10/2026. Branches `main`, `develop`, `feature/H01-bootstrap` e `feature/H02-ambientes-docker-ci` publicadas em 08/10/2026.

**PR #1 (11/10/2026, reconciliação):** [dfdsn/fastPay#1](https://github.com/dfdsn/fastPay/pull/1) (H01 + H02, base `develop`) foi mergeado por Diego; merge `216002c` em `develop`. A CI desse PR (run 37806871793) e a do push em `develop` (run 37828730825) **falharam** no job de backend: `Failed to validate Maven distribution SHA-256`. O frontend passou nas duas. Causa: sem `unzip` (caso da imagem Temurin e do WSL) o `mvnw` troca o `.zip` pelo `.tar.gz`, e o checksum fixado é o do `.zip` (conferido de novo contra o SHA-512 oficial em 11/10/2026). Reproduzido no WSL Ubuntu com clone limpo de `216002c`. O job de imagens e smoke Compose ficou `skipped` e nunca rodou. Correção na branch `feature/H02-corrige-ci-maven`.

**PR #2 (11/10/2026):** [dfdsn/fastPay#2](https://github.com/dfdsn/fastPay/pull/2) corrige a CI em dois pontos: `unzip` para o Maven Wrapper e healthcheck do backend sem `curl` (a imagem JRE não tem `curl`). CI verde no commit `ebb6871` (run 38105381291): backend, frontend, imagens e smoke Compose. Evidência em [evidencias/H02-ambientes.md](evidencias/H02-ambientes.md) §3.3–3.4.

Histórias aguardando revisão: **H01 e H02** (PR #2 aberto, CI verde). Próximo passo delas: Diego revisa e faz o merge do PR #2; depois, conferir a CI do push em `develop` e a publicação das imagens no GHCR (privadas) e registrar H01/H02 como concluídas com o hash real.

**Troca para H03 (11/10/2026):** Diego pediu “Siga com o desenvolvimento” com o PR #2 ainda aberto. Tratei como autorização para a próxima história. A H03 foi feita em `feature/H03-migrations-rls`, criada a partir de `feature/H02-corrige-ci-maven`, porque precisa da CI corrigida. **H03 aguardando revisão** no [PR #3](https://github.com/dfdsn/fastPay/pull/3): CI verde em `0d10270` (run 38165969878), com 17 testes, incluindo os de isolamento e migração em PostgreSQL real, e o smoke Compose. Próximo passo: Diego faz o merge do PR #2 e depois do PR #3; então conferir a CI em `develop` e registrar H01–H03 como concluídas com os hashes reais.

**Reconciliação após merge (11/10/2026):** Diego fez o merge do [PR #2](https://github.com/dfdsn/fastPay/pull/2) (`33dfc80`, 19:05 UTC) e do [PR #3](https://github.com/dfdsn/fastPay/pull/3) (`96ac6bf`, 19:19 UTC) em `develop`. CI do push em `develop`: run 38166528466 em `33dfc80` e run 38167523089 em `96ac6bf`, ambas verdes (backend, frontend, imagens e smoke Compose). Com isso **H01, H02 e H03 estão concluídas**. A visibilidade privada dos pacotes no GHCR não pôde ser conferida pela API desta sessão (T-02, Diego confere).

**H04 (11/10/2026):** Diego pediu “Implemente a próxima história elegível”. Sem história em revisão, a menor elegível é a H04 (depende só da H03; H05 depende de acesso ao PSP). Feita em `feature/H04-eventos-duraveis-jobs`, a partir de `develop` (`96ac6bf`). **Aguardando revisão** no [PR #4](https://github.com/dfdsn/fastPay/pull/4), CI verde; detalhes no registro da H04.

**Reconciliação da H04 (11/10/2026):** Diego fez o merge do [PR #4](https://github.com/dfdsn/fastPay/pull/4) em `develop` (`4bed847`, 20:56 UTC). CI do push em `develop` verde (run 38174306620). **H04 concluída.** A T-06 (fila própria em vez do registry do Modulith) entrou em `develop` com o merge, mas não há aceite explícito registrado; continua aguardando a palavra de Diego.

**H07 (11/10/2026):** Diego pediu “pode seguir com a próxima história”. H05 e H06 seguem bloqueadas pelo acesso ao PSP (P-01); a menor elegível é a H07 (depende só da H03). Feita em `feature/H07-identidade-vinculos`, a partir de `develop` (`4bed847`). **Aguardando revisão** no PR da H07; detalhes no registro da H07.

**Reconciliação da H07 (12/10/2026):** Diego fez o merge do [PR #5](https://github.com/dfdsn/fastPay/pull/5) em `develop` (`97dde12`, 11/10/2026 22:37 UTC). CI do push em `develop` verde (run 38181137432). **H07 concluída.**

**H08 (12/10/2026):** Diego pediu “próxima história”. H05 e H06 seguem bloqueadas pelo acesso ao PSP (P-01); a menor elegível é a H08 (depende só da H07). O gate P-07 (política de senha) não tinha resposta: a H08 adotou uma proposta configurável, aprovada por Diego em 12/10/2026 junto com os limites de tentativa (P-07/T-03). Feita em `feature/H08-login-sessoes`, a partir de `develop` (`97dde12`). **Aguardando revisão** no PR da H08; detalhes no registro da H08.

**Reconciliação da H08 (13/10/2026):** Diego fez o merge do [PR #6](https://github.com/dfdsn/fastPay/pull/6) em `develop` (`85659f7`, 12/10/2026 03:17 UTC). CI do push em `develop` verde (run 38199173689). **H08 concluída.**

**H09 (13/10/2026):** Diego pediu “próxima historia”. H05 e H06 seguem bloqueadas pelo acesso ao PSP (P-01); a menor elegível é a H09 (depende só da H08). Os gates P-07 (recuperação excepcional) e T-05 (bootstrap) não tinham resposta: a H09 implementou uma proposta configurável e a registrou como pendente de aprovação. Feita em `feature/H09-totp-bootstrap-admin`, a partir de `develop` (`85659f7`). **Aguardando revisão** no PR da H09; detalhes no registro da H09.

**Reconciliação da H09 (13/10/2026):** Diego fez o merge do [PR #7](https://github.com/dfdsn/fastPay/pull/7) em `develop` (`6a4bc0e`, 13/10/2026 13:51 UTC). CI do push em `develop` verde (run 38408452083). **H09 concluída.** O merge não é decisão: as propostas P-07 (recuperação excepcional de MFA e limite de códigos) e T-05 (bootstrap) continuam aguardando a palavra de Diego, assim como o aceite da T-06.

**H12 (13/10/2026):** Diego pediu “proxima historia”. H05 e H06 seguem bloqueadas pelo acesso ao PSP (P-01); H10 depende de H09 e H12; a menor elegível é a H12 (depende de H04 e H08). Feita em `feature/H12-email-duravel`, a partir de `develop` (`6a4bc0e`). **Aguardando revisão** no PR da H12; detalhes no registro da H12.

**Reconciliação da H12 (14/10/2026):** Diego fez o merge do [PR #8](https://github.com/dfdsn/fastPay/pull/8) em `develop` (`21b2058`, 14/10/2026 00:54 UTC). CI do push em `develop` verde (run 38492760180). **H12 concluída** no código; o envio real pelo Gmail de homologação continua dependendo da conta de teste (T-02).

**H10 (14/10/2026):** Diego pediu “proxima Historia”. H05 e H06 seguem bloqueadas pelo acesso ao PSP (P-01); com H09 e H12 em `develop`, a menor elegível é a H10. Feita em `feature/H10-estabelecimento-convite-dono`, a partir de `develop` (`21b2058`). **Aguardando revisão** no PR da H10; detalhes no registro da H10.

**Reconciliação da H10 (16/10/2026):** Diego fez o merge do [PR #9](https://github.com/dfdsn/fastPay/pull/9) em `develop` (`9151720`, 16/10/2026 01:52 UTC). CI do push em `develop` verde (run 38837453986). **H10 concluída.** T-02 (Gmail de homologação), P-07, T-05 e T-06 seguem aguardando Diego.

**H11 (16/10/2026):** Diego pediu “proxima historia”. H05 e H06 seguem bloqueadas pelo acesso ao PSP (P-01); com H10 em `develop`, a menor elegível é a H11. FR-66 não define quem é o suporte nem o prazo máximo: a H11 implementou uma proposta configurável, registrada como P-16 e aprovada por Diego em 19/10/2026. Feita em `feature/H11-equipe-permissoes-suporte`, a partir de `develop` (`9151720`). **Aguardando revisão** no PR da H11; detalhes no registro da H11.

**Merge da H11 (19/10/2026):** Diego fez o merge do [PR #10](https://github.com/dfdsn/fastPay/pull/10) em `develop` (`54728ce`, 19/10/2026 00:56 UTC). A CI do push em `develop` **falhou** (run 39183045432): `SupportAccessIntegrationTest.semConcessaoVigenteNaUnidadeOSuporteERecusado` dependia da ordem de duas concessões com o mesmo horário (relógio de teste parado; desempate pelo id aleatório). Falha do teste, não do código; corrigida em `feature/H11-corrige-teste-suporte`. A H11 só fica concluída com a CI de `develop` verde depois desse PR.

**Reconciliação da H11 (29/10/2026):** Diego fez o merge do [PR #11](https://github.com/dfdsn/fastPay/pull/11) em `develop` (`32c78a6`, 19/10/2026 01:15 UTC). CI do push em `develop` verde (run 39184491303). **H11 concluída.**

**Decisões de 29/10/2026:** Diego aprovou P-07 (recuperação excepcional de MFA), T-05 (bootstrap do primeiro admin fastPay) e T-06 (fila de jobs própria) como implementadas, com os detalhes de P-07 registrados em `decisoes-pendentes.md`. O aviso por e-mail após `redefinir-mfa`, parte da aprovação de P-07, entrou em `feature/H09-aprova-mfa-bootstrap-eventos`. Diego criou a conta Gmail de homologação com senha de app (T-02); o envio real não pôde ser testado da sessão em nuvem (sem saída SMTP) e fica para o fim, na máquina dele, com `scripts/gerar-env-hml.sh` e o Compose de homologação. Senha só no `.env.hml` local, nunca no Git.

**Reconciliação do PR #13 (02/11/2026):** Diego fez o merge do [PR #13](https://github.com/dfdsn/fastPay/pull/13) (T-02: saída de rede do backend de homologação e motivo da falha SMTP no log) em `develop` (`5f841fe`, 02/11/2026 20:52 UTC). CI do push em `develop` verde (run 41523156399). O PR #14 (`develop` → `main`, aberto por engano) foi fechado por Diego sem merge; release para `main` só por branch `release/x.y.z`.

**H13 (02/11/2026):** Diego pediu a próxima história e escolheu a H13 no cartão de decisão do thread do projeto. H05 e H06 seguem bloqueadas pelo PSP (Mercado Pago escolhido; credenciais de teste ainda em criação); H13 e H14 estavam elegíveis (dependem só da H11). Feita em `feature/H13-catalogo-setores-logo`, a partir de `develop` (`5f841fe`). Diego fez o merge do PR #15 em 03/11/2026 (`6dbf324`) e aprovou, na mesma data, as propostas T-03 (limites de imagem e catálogo), T-04 (tratamento de imagens) e a dependência `imageio-webp` (T-01). **Concluída.** Detalhes no registro da H13.

**H14 (03/11/2026):** Diego pediu "Pode iniciar o H14" no thread do projeto. Feita em `feature/H14-configuracoes-versionadas`, a partir de `develop` (`dd06c44`). Diego fez o merge do PR #17 em 03/11/2026 (`cf1fccb`) e aprovou, na mesma data, os limites e padrões da configuração (T-03 da H14) e o limite de desconto por pessoa (P-17). **Concluída.** Detalhes no registro da H14.

**H15 (03/11/2026):** Diego pediu "pode começar" no thread do projeto (H15 era a próxima elegível: H13 e H14 concluídas). Antes de implementar, Diego decidiu nos cartões do thread a prova da recuperação avulsa (P-07: presencial + nome + item da conta) e a abertura de comanda antes da ativação (P-18: só em desenvolvimento e homologação). Feita em `feature/H15-comanda-visita-qr`, a partir de `develop` (`33bca8c`). Diego fez o merge do PR #19 em 03/11/2026 (`d3ec085`) e aprovou, na mesma data, a dependência `qrcodegen` (T-01) e os limites da H15 (T-03). **Concluída.** Detalhes no registro da H15.

**H16 (03/11/2026):** Diego pediu "pode começar" no thread do projeto (H16 era a próxima elegível: H04 e H15 concluídas; PR #20 da reconciliação da H15 mergeado). Feita em `feature/H16-rascunho-envio-preco`, a partir de `develop` (`4e2423a`). Diego fez o merge do PR #21 em 03/11/2026 (`da4e270`) e aprovou, na mesma data, os limites da H16 (T-03). **Concluída.** Detalhes no registro da H16.

**H17 (04/11/2026):** Diego pediu "pode começar a H17, e se não tiver erro e nenhum ponto para ser decidido por mim, pode fazer a H18 também" no thread do projeto (H17 era a próxima elegível: H04, H15 e H16 concluídas; PR #22 da reconciliação da H16 mergeado). Feita em `feature/H17-sincronizacao-sse`, a partir de `develop` (`dccb4b7`). Diego aprovou os tempos e limites da sincronização (T-03 da H17) em 04/11/2026, o que liberou a H18 pela condição do pedido, e fez o merge do PR #23 na mesma data (`e575de0`). **Concluída.** Detalhes no registro da H17.

**H18 (04/11/2026):** iniciada pelo mesmo pedido de Diego, depois da aprovação da T-03 da H17. Feita em `feature/H18-fila-producao-entrega`, a partir de `feature/H17-sincronizacao-sse` (`d9a2c7e`), porque depende do código da H17 e o PR #23 ainda não foi mergeado; Diego fez o merge do PR #24 em 04/11/2026 (`d77b512`, depois do #23) e aprovou, na mesma data, os limites e escolhas da H18 (T-03). **Concluída.** Detalhes no registro da H18.

**H19 (04/11/2026):** Diego pediu "pode começar" no thread do projeto (H19 era a próxima elegível: H18 concluída e gate D-04 resolvida). Feita em `feature/H19-lote-producao`, a partir de `develop` (`a3a1885`). Diego aprovou a T-03 da H19 em 04/11/2026 (cartão no thread) e fez o merge do PR #26 na mesma data (`1bdfa6e`). **Concluída.** Detalhes no registro da H19.

**H38 (02/12/2026):** Diego pediu "Pode seguir com a proxima historia" no thread do projeto. H30 continua bloqueada (depende de H05/H06 e do gate P-01: credenciais do Mercado Pago ainda não chegaram) e, por ela, H31–H37 e H39–H43; H38 (planos e condições, depende só de H10 e H11, sem gate) é a menor elegível. Diego aprovou a T-03 da H38 no cartão do thread em 02/12/2026 ("Aprovar como proposto"). Feita em `feature/H38-planos-condicoes`, a partir de `develop` (`2d7e5f3`). **Aguardando revisão.** Detalhes no registro da H38.

## Estados

Não iniciada → em andamento → aguardando validação ou revisão → concluída. Bloqueada quando falta pré-requisito concreto. Aguardando revisão inclui PR aberto; concluída só após checks e merge develop verificados. Uma release possui registro separado do estado das histórias. Progresso inicialmente sem agente/branch/commit/PR.

## Histórias

| ID | História | Estado | Evidência / próximo passo |
|---|---|---|---|
| H01 | Bootstrap reproduzível e contratos de qualidade | Concluída | Merge em `develop` pelo [PR #1](https://github.com/dfdsn/fastPay/pull/1) (`216002c`) e correção da CI no [PR #2](https://github.com/dfdsn/fastPay/pull/2) (`33dfc80`); CI de `develop` verde (run 38166528466) ([evidência](evidencias/H01-build.md)) |
| H02 | Ambientes Docker e pipeline GitHub | Concluída | [PR #1](https://github.com/dfdsn/fastPay/pull/1) + [PR #2](https://github.com/dfdsn/fastPay/pull/2) (`33dfc80`); CI de `develop` verde com imagens e smoke (run 38166528466) ([evidência](evidencias/H02-ambientes.md)); visibilidade do GHCR a conferir (T-02) |
| H03 | Migrations e fundação de isolamento RLS | Concluída | [PR #3](https://github.com/dfdsn/fastPay/pull/3) (`96ac6bf`); CI de `develop` verde (run 38167523089) ([evidência](evidencias/H03-migrations-rls.md)) |
| H04 | Eventos duráveis, idempotência e jobs | Concluída | [PR #4](https://github.com/dfdsn/fastPay/pull/4) (`4bed847`); CI de `develop` verde (run 38174306620) ([evidência](evidencias/H04-eventos-jobs.md)); T-06 aprovada por Diego em 29/10/2026 |
| H05 | Prova PSP: recebedor, cobrança e split | Bloqueada | Falta acesso ao PSP (P-01); Diego providencia |
| H06 | Prova PSP: devolução, conciliação e mensalidade | Bloqueada | Depende da H05 e do acesso ao PSP (P-01) |
| H07 | Identidade, vínculo e seleção de unidade | Concluída | [PR #5](https://github.com/dfdsn/fastPay/pull/5) (`97dde12`); CI de `develop` verde (run 38181137432) ([evidência](evidencias/H07-identidade-vinculos.md)) |
| H08 | Login da equipe e sessões seguras | Concluída | [PR #6](https://github.com/dfdsn/fastPay/pull/6) (`85659f7`); CI de `develop` verde (run 38199173689) ([evidência](evidencias/H08-login-sessoes.md)); política de senha e limites aprovados (P-07/T-03) |
| H09 | TOTP, códigos e bootstrap administrativo | Concluída | [PR #7](https://github.com/dfdsn/fastPay/pull/7) (`6a4bc0e`); CI de `develop` verde (run 38408452083) ([evidência](evidencias/H09-mfa-bootstrap.md)); P-07 (recuperação excepcional) e T-05 (bootstrap) aprovadas por Diego em 29/10/2026; aviso por e-mail da recuperação no PR das aprovações |
| H10 | Criar estabelecimento e convidar dono | Concluída | [PR #9](https://github.com/dfdsn/fastPay/pull/9) (`9151720`); CI de `develop` verde (run 38837453986) ([evidência](evidencias/H10-estabelecimento-convite-dono.md)); envio pelo Gmail de homologação depende da conta de teste (T-02) |
| H11 | Equipe, permissões e concessão de suporte | Concluída | [PR #10](https://github.com/dfdsn/fastPay/pull/10) (`54728ce`) + correção do teste no [PR #11](https://github.com/dfdsn/fastPay/pull/11) (`32c78a6`); CI de `develop` verde (run 39184491303) ([evidência](evidencias/H11-equipe-permissoes-suporte.md)); P-16 (suporte) aprovada por Diego em 19/10/2026; ver registro abaixo |
| H12 | Convites e e-mail durável em homologação | Concluída | [PR #8](https://github.com/dfdsn/fastPay/pull/8) (`21b2058`); CI de `develop` verde (run 38492760180) ([evidência](evidencias/H12-email-duravel.md)); envio pelo Gmail de homologação depende da conta de teste (T-02) |
| H13 | Catálogo, setores, disponibilidade e logo | Concluída | PR #15, merge `6dbf324` em `develop`, CI de `develop` run 41643198934 verde ([evidência](evidencias/H13-catalogo-setores-logo.md)); T-03/T-04 de imagens e `imageio-webp` aprovados por Diego em 03/11/2026 |
| H14 | Configurações versionadas por estabelecimento | Concluída | PR #17, merge `cf1fccb` em `develop`, CI de `develop` run 41659354531 verde ([evidência](evidencias/H14-configuracoes-versionadas.md)); T-03 da H14 e P-17 aprovadas por Diego em 03/11/2026 |
| H15 | Comanda individual, visita e QR avulso | Concluída | PR #19, merge `d3ec085` em `develop`, CI de `develop` run 41672570090 verde ([evidência](evidencias/H15-comanda-visita-qr.md)); P-07 recuperação avulsa, P-18, T-01 (`qrcodegen`) e T-03 da H15 aprovadas por Diego em 03/11/2026 |
| H16 | Rascunho, envio atômico e preço capturado | Concluída | PR #21, merge `da4e270` em `develop`, CI de `develop` run 41715851513 verde ([evidência](evidencias/H16-rascunho-envio-preco.md)); T-03 da H16 aprovada por Diego em 03/11/2026 |
| H17 | Sincronização operacional SSE e reconexão | Concluída | PR #23, merge `e575de0` em `develop`, CI de `develop` run 41758795363 verde ([evidência](evidencias/H17-sincronizacao-sse.md)); T-03 da H17 aprovada por Diego em 04/11/2026 |
| H18 | Fila de produção e entrega por linha | Concluída | PR #24, merge `d77b512` em `develop`, CI de `develop` run 41758906795 verde ([evidência](evidencias/H18-fila-producao-entrega.md)); T-03 da H18 aprovada por Diego em 04/11/2026 |
| H19 | Operações em lote de produção | Concluída | PR #26, merge `1bdfa6e` em `develop`, CI de `develop` run 41768784263 verde ([evidência](evidencias/H19-lote-producao.md)); T-03 da H19 aprovada por Diego em 04/11/2026; caso "linha cancelada" coberto pela H23 (PR #35) |
| H20 | Atendimento responsável ou central | Concluída | PR #28, merge `c06b7b8` em `develop`, CI de `develop` run 41855357662 verde ([evidência](evidencias/H20-atendimento-responsavel-central.md)); T-03 da H20 aprovada por Diego em 04/11/2026 |
| H21 | Problemas do consumidor e conclusão autorizada | Concluída | PR #30, merge `157d591` em `develop`, CI de `develop` run 41871502419 verde ([evidência](evidencias/H21-problemas-consumidor.md)); T-03 da H21 aprovada por Diego em 04/11/2026 |
| H22 | Composição, serviço e descontos exatos | Concluída | PR #32, merge `2da7c4a` em `develop`, CI de `develop` run 41884465186 verde ([evidência](evidencias/H22-composicao-servico-descontos.md)); T-03 da H22 aprovada em 04/11/2026 (delegada por Diego, opção recomendada) |
| H23 | Cancelar quantidade e alertar produção | Concluída | PR #35, merge `9ff79c1` em `develop`, CI de `develop` run 42268110634 verde ([evidência](evidencias/H23-cancelamento-quantidade.md)); T-03 da H23 aprovada por Diego em 06/11/2026 ("Pode seguir com o T-03 como sugerido"); inclui o caso "linha cancelada" do lote da H19 e a revisão de desconto da H22 com o cancelamento real |
| H24 | Desfazer entrega com histórico | Concluída | PR #37, merge `30706e9` em `develop`, CI de `develop` run 42283001366 verde ([evidência](evidencias/H24-desfazer-entrega.md)); T-03 da H24 aprovada por Diego em 06/11/2026 (cartão de decisão no thread da H24, "Aprovar como proposto") |
| H25 | Transferir unidades sem duplicar produção | Concluída | PR #39, merge `4bb791f` em `develop`, CI de `develop` run 42311207147 verde ([evidência](evidencias/H25-transferir-unidades.md)); T-03 da H25 proposta, aguardando Diego |
| H26 | Continuação de visita e ajustes de couvert | Concluída | PR #41, merge `9774f4f` em `develop`, CI de `develop` run 42393012742 verde ([evidência](evidencias/H26-continuacao-visita-couvert.md)); T-03 da H26 proposta, aguardando Diego |
| H27 | Google opcional e histórico do consumidor | Aguardando validação | PR #44, merge `ff5fa3d` em `develop`, CI de `develop` run 42399872363 verde ([evidência](evidencias/H27-google-historico-consumidor.md)); P-13 e T-03 da H27 aprovadas por Diego em 07/11/2026; feita em paralelo com a H28 a pedido de Diego (exceção à D-28); login com Google real aguarda o cliente OAuth de teste (Diego) |
| H28 | Conferência, bloqueio e reabertura | Concluída | PR #43, merge `15e90fb` em `develop`, CI de `develop` run 42397051924 verde ([evidência](evidencias/H28-conferencia-bloqueio-reabertura.md)); T-03 da H28 aprovada por Diego em 07/11/2026 |
| H29 | Encerramento de conta zerada | Concluída | PR #47, merge `290d964` em `develop`, CI de `develop` run 42407072475 verde ([evidência](evidencias/H29-encerramento-conta-zerada.md)); T-03 da H29 proposta em 07/11/2026, aguardando Diego |
| H30 | Pagamento integrado e reconciliação de incerteza | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H31 | Recebimento externo e invalidação | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H32 | Saída automática ou validada | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H33 | Comprovante não fiscal em PDF | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H34 | Encerrar débito e regularizar depois | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H35 | Devolução integrada atribuída ou livre | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H36 | Devolução externa com evidências | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H37 | Conciliação financeira e chargeback | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H38 | Planos e condições com vigência | Aguardando revisão | Branch `feature/H38-planos-condicoes`, PR para `develop` ([evidência](evidencias/H38-planos-condicoes.md)); T-03 da H38 aprovada por Diego em 02/12/2026 |
| H39 | Checklist e ativação pelo admin fastPay | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H40 | Mensalidade Pix e comissão por pagamento | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H41 | Suspensão, cancelamento e reativação | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H42 | Dashboard financeiro e calendário operacional | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H43 | Métricas operacionais e ranking local | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H44 | Catálogo de referência da rede | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H45 | Exportações CSV assíncronas | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H46 | Indicadores da rede e exportação protegida | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H47 | Privacidade, exclusão e retenção | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H48 | Contingência manual e procedimento de suporte | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H49 | S3 privado e SES produtivo | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H50 | Deploy manual Hostinger, domínio e tunnel | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H51 | Backup PITR e restauração cronometrada | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H52 | Monitoramento e alertas externos | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H53 | Jornadas, segurança, acessibilidade e carga | Não iniciada | Sem evidência; ver dependências/gates no backlog |
| H54 | Aceite e liberação do piloto acompanhado | Não iniciada | Sem evidência; ver dependências/gates no backlog |

## Registro de execução (preencher por história)

- História e estado:
- Data/hora e agente (Codex ou Claude Code):
- Objetivo e critérios atendidos:
- Critérios faltantes / motivo:
- Branch e commit reais:
- PR, checks e merge real (se existente):
- Arquivos/migrations/contratos alterados:
- Testes: comando, ambiente, resultado, artefato/link e commit testado:
- Testes não executados e por quê:
- Decisões novas/alteradas (IDs e aprovação):
- Bloqueios / quem resolve / gate:
- Próximo passo concreto:


### H01 — Bootstrap reproduzível e contratos de qualidade

- História e estado: H01, **aguardando validação** (critérios atendidos localmente; sem remoto, PR, checks de CI ou merge).
- Data/hora e agente: 07/10/2026, ~13:15–14:00 (BRT), Claude Code.
- Objetivo e critérios atendidos:
  - Backend mínimo Java 25 / Boot 4.1.1 / Modulith 2.1.1 com Maven Wrapper 3.3.4 (Maven 3.9.16, SHA-256 fixado) e enforcer de versões.
  - Frontend Angular 22.0.8 standalone/Signals/Material 22.0.7 com `package-lock.json` e versões exatas; npm 11.16.0 exigido.
  - Tela “Situação do sistema” (carregando/sucesso/erro com nova tentativa, região `status`, foco por teclado) consumindo `GET /api/v1/platform/info`; saúde em `GET /actuator/health` (somente status). Sem regra comercial.
  - Lint (ESLint + angular-eslint com regras de acessibilidade de template), Vitest com cobertura, JUnit, JaCoCo com gate 80/70 em domain/application e teste de fronteiras Modulith com prova de que o gate detecta violação.
  - README executável, `scripts/verify.sh`, `.env.example` com as variáveis efetivas, tabela de comandos do AGENTS atualizada.
  - Versões e incompatibilidades registradas em [evidencias/H01-build.md](evidencias/H01-build.md); T-01 marcado como parcial em decisões.
- Critérios faltantes / motivo:
  - “Scripts CI executáveis”: o script roda localmente; a execução em CI depende do remoto GitHub e da pipeline de H02.
  - “Build limpo em ambiente novo”: feito sem artefatos do projeto, mas com caches `~/.m2`/npm já populados e no Windows, não em WSL2 (WSL sem rede nesta máquina). Prova em máquina nova fica para a CI.
  - PIT e Playwright não configurados: não fazem parte do aceite de H01 (entram na primeira regra crítica e na história de E2E).
- Branch e commit reais: `feature/H01-bootstrap` (a partir de `develop`), commit `403c606`, criado em 08/10/2026 depois do desbloqueio da chave GPG.
- PR, checks e merge real: nenhum; não existe remoto.
- Arquivos alterados: `backend/**`, `frontend/**`, `scripts/verify.sh`, `.env.example`, `.gitignore`, `.gitattributes`, `README.md`, `AGENTS.md` (comandos), `docs/especificacao-tecnica.md` (estado/versões), `docs/decisoes-pendentes.md` (T-01), `docs/evidencias/H01-build.md`, este arquivo. Sem migrations nem contratos de negócio.
- Testes:
  - `./scripts/verify.sh` (Git Bash, Windows 11 10.0.26200, Temurin 25.0.4.1+1, Node 24.18.0, npm 11.16.0), 07/10/2026 13:44 BRT, a partir de estado sem `target`/`node_modules`: **exit 0**. Backend: 6 testes, 0 falhas, enforcer e JaCoCo ok, BUILD SUCCESS. Frontend: lint sem erros, 4 testes Vitest aprovados (linhas 100%, branches 94,28%), build de produção ok. Saídas em [evidencias/H01-build.md](evidencias/H01-build.md).
  - Smoke manual com `java -jar` + `ng serve`: health 200 UP, info via proxy 200, `/actuator/env` 404, tela com sucesso e com backend parado (mensagem em português, foco no botão).
  - Testado na árvore de trabalho que compõe o commit da H01 (sem alterações de código depois da execução; somente documentação).
- Testes não executados e por quê: CI (sem remoto); execução em WSL2 (sem rede no WSL); E2E Playwright e PIT (fora do escopo de H01).
- Decisões novas/alteradas: nenhuma decisão de produto. Escolhas técnicas rotineiras: pacote base `tech.malyah.fastpay` (domínio `malyah.tech`); módulo inicial `platform` só com identificação da aplicação; fonte do sistema no lugar de fontes via CDN; Actuator expõe apenas `health`.
- Bloqueios / quem resolve: (1) criar remoto GitHub privado: Diego define nome e destino; (2) commits exigem assinatura GPG com a chave pessoal de Diego, que pede senha; Diego desbloqueia a chave; (3) WSL2 sem rede (VPN/DNS corporativo): Diego, se quiser paridade local.
- Próximo passo concreto: Diego valida a H01 e informa o remoto; então push de `main`, `develop` e `feature/H01-bootstrap` e PR para `develop`.

### H02 — Ambientes Docker e pipeline GitHub

- História e estado: H02, **bloqueada** (critérios de código/configuração atendidos; validações que exigem Docker, remoto e CI não executadas).
- Data/hora e agente: 08/10/2026, ~09:30–10:00 (BRT), Claude Code. Troca a partir da H01 autorizada pelo pedido de Diego (ver Situação real).
- Objetivo e critérios atendidos:
  - Compose dev (`infra/compose.dev.yml`) e HML (`infra/compose.hml.yml`) com PostgreSQL 18.6 só na rede interna e volume persistente; frontend na mesma origem com `/api` encaminhado ao backend.
  - Imagens backend (JDK/JRE 25, sem root) e frontend (Node 24.18.0 + nginx sem root), bases fixadas por digest.
  - `.env.example` com as variáveis do Compose, sem segredo; senha do banco obrigatória.
  - GitHub Actions: testa PR para `develop`/`main` (backend e frontend em contêineres fixados), relatórios como artefatos, smoke Compose, build das imagens e push no GHCR privado só em push para `develop`/`main`. Sem deploy automático.
  - `scripts/compose-smoke.sh` prova restart sem perder dados e banco sem porta publicada; `verify.sh` aceita `backend`/`frontend`.
- Critérios faltantes / motivo:
  - Build das imagens, restart sem perder DB e smoke: Docker Desktop 4.50.0 fecha ao iniciar (socket antigo em `%LOCALAPPDATA%\Docker\run`). Diego resolve.
  - Execução no WSL2: WSL com rede, mas sem JDK/Node instalados; não instalei nada sem pedido.
  - CI com artefatos, GHCR e “repositório usa develop/main”: dependem do push para o remoto e da primeira execução da CI.
- Branch e commit reais: `feature/H02-ambientes-docker-ci`, criada a partir de `feature/H01-bootstrap` (`403c606`); hash no `git log`.
- PR, checks e merge real: [dfdsn/fastPay#1](https://github.com/dfdsn/fastPay/pull/1) mergeado em `develop` (`216002c`) com o job de backend falhando (checksum do Maven Wrapper; ver Situação real). Frontend verde na CI. Correção no [PR #2](https://github.com/dfdsn/fastPay/pull/2), CI verde em `ebb6871`.
- Arquivos alterados: `infra/**` (Dockerfiles, `.dockerignore`, Compose dev/HML), `frontend/nginx/default.conf.template`, `.github/workflows/ci.yml`, `scripts/verify.sh`, `scripts/compose-smoke.sh`, `.env.example`, `README.md`, `AGENTS.md` (comandos), `docs/especificacao-tecnica.md`, `docs/decisoes-pendentes.md` (T-01), `docs/evidencias/H02-ambientes.md`, este arquivo. Sem migrations nem contratos de negócio.
- Testes:
  - `./scripts/verify.sh` (Git Bash, Windows 11 10.0.26200, Temurin 25.0.4.1+1, Node 24.18.0, npm 11.16.0), 08/10/2026 09:47–09:49 BRT: **exit 0** (6 testes backend, enforcer e JaCoCo ok; lint, 4 testes Vitest, build). Sem commit testado: árvore de trabalho.
  - `docker compose … config -q` dos dois arquivos: ok; sem `POSTGRES_PASSWORD` recusa com mensagem em português. Workflow lido como YAML válido.
- Testes não executados e por quê: `compose-smoke.sh` e build das imagens (Docker Desktop), WSL2 (sem JDK/Node), CI/GHCR (sem remoto), actionlint (não instalado).
- Decisões novas/alteradas: T-01 parcial atualizado. Escolhas técnicas rotineiras: PostgreSQL 18.6 (19 ainda beta); nginx sem root servindo o frontend e encaminhando `/api` em dev/HML; CI dentro de contêineres com o mesmo digest dos Dockerfiles; imagens etiquetadas `sha-<commit>` e nome da branch.
- Bloqueios / quem resolve: (1) chave GPG: resolvido em 08/10/2026; (2) Docker Desktop: Diego reinicia o Windows ou remove `%LOCALAPPDATA%\Docker\run` com o Docker fechado; (3) visibilidade privada dos pacotes no GHCR: Diego confere após a primeira publicação (T-02); (4) `JAVA_HOME` padrão aponta para o JDK 23: usar `%USERPROFILE%\.tools\jdk-25.0.4.1+1`.
- Próximo passo concreto: push, PR da H01 e da H02 para `develop`, conferir a CI (smoke Compose em Linux) e registrar o resultado.

### H03 — Migrations e fundação de isolamento RLS

- História e estado: H03, **aguardando revisão** (critérios atendidos e CI verde; sem merge).
- Data/hora e agente: 11/10/2026, Claude Code. Troca autorizada pelo pedido de Diego (ver Situação real).
- Objetivo e critérios atendidos no código: schema inicial pelo Flyway (V1 contexto, V2 `establishment` global e `audit_event` por unidade); papéis `fastpay_migration`/`fastpay_app`; contexto de tenant transacional (`TenantTransactions`); convenção de FK escopada com prova em fixture; tabela global separada com policy própria; Hibernate `validate`; RLS ENABLE + FORCE e fail-closed; Testcontainers com o mesmo script de papéis e a mesma imagem do Compose.
- Critérios faltantes / motivo: nenhum dos critérios da história. A execução local com PostgreSQL não é possível nesta máquina (Docker); a prova é a CI.
- Branch e commit reais: `feature/H03-migrations-rls` (a partir de `feature/H02-corrige-ci-maven`); hash no `git log`.
- PR, checks e merge real: [PR #3](https://github.com/dfdsn/fastPay/pull/3) para `develop`; run 38165808131 falhou por asserção (ver evidência §3.2); run 38165969878 em `0d10270` verde (backend, frontend, imagens e smoke). Sem merge.
- Arquivos/migrations/contratos: `backend/src/main/resources/db/migration/V1__contexto_de_tenant.sql`, `V2__estabelecimento_e_auditoria.sql`, `backend/pom.xml`, `application.yaml`, módulos `tenancy` e `establishments`, testes em `tenancy/` e `testsupport/`, fixture `db/testfixture/V1000__…`, `infra/postgres/init/01-roles.sh`, Compose, `compose-smoke.sh`, CI, `.env.example`, README, AGENTS, T-01, [evidência](evidencias/H03-migrations-rls.md).
- Testes: local `test-compile` ok e `Modularity*` 3/3 (Windows, Git Bash, Temurin 25.0.4.1+1, 11/10/2026). CI `0d10270`: 17/17 no backend com PostgreSQL 18.6 real via Testcontainers, smoke Compose com `ok 2 migrations; fastpay_app sem SUPERUSER/BYPASSRLS`.
- Decisões novas/alteradas: T-01 atualizado. Escolhas técnicas: contexto por `set_config(..., true)` e recusa de transação aninhada; `audit_event` como primeira tabela por unidade (append-only); `establishment` só legível no contexto até H10; senhas dos papéis por variável de ambiente no init.
- Bloqueios / quem resolve: Docker Desktop local (Diego); volumes de dev criados antes da H03 precisam ser recriados (`down -v`, dados sintéticos).
- Próximo passo concreto: revisão e merge do PR #2 e do PR #3 por Diego; depois, reconciliar o progresso com os hashes de merge.

### H04 — Eventos duráveis, idempotência e jobs

- História e estado: H04, **aguardando revisão** (critérios atendidos e testados com PostgreSQL real; sem merge).
- Data/hora e agente: 11/10/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Intenção persistida na transação do fato: `Jobs.enqueue` exige transação ativa com contexto de unidade; commit publica, rollback descarta.
  - Deduplicação por efeito: um job por (unidade, tipo, chave); evento repetido devolve o job existente, inclusive depois de concluído.
  - Retry recuperável: reserva com lease por `claim_due_jobs` (`FOR UPDATE SKIP LOCKED`); worker caído é retomado quando o lease vence; job em execução fica travado e não roda duas vezes.
  - 5 tentativas totais para não financeiros, backoff progressivo configurável (`fastpay.jobs.*`), fila de falhas (`EXHAUSTED`) com último erro sanitizado, tentativas, próxima execução e correlationId.
  - Retomada autorizada da mesma operação (`Jobs.retryExhausted`) com auditoria (`job.retomada_autorizada`, ator e job em `audit_event.subject_id`).
  - Worker estabelece o contexto da unidade de cada job (RLS); a reserva global devolve só id, unidade e lease.
  - Financeiros sem teto de tentativas.
- Critérios faltantes / motivo: nenhum dos critérios da H04. Fica para histórias seguintes, por depender de identidade e permissões: o endpoint/tela da fila de falhas e a checagem de permissão do ator na retomada (H07/H11; hoje o chamador autoriza) e a chave de idempotência de comandos HTTP com hash do payload (especificação §4; entra com o primeiro comando crítico, H16). Nenhum efeito real usa a fila ainda (primeiro uso: e-mail em H12).
- Branch e commit reais: `feature/H04-eventos-duraveis-jobs` (a partir de `develop` `96ac6bf`); hash no `git log`.
- PR, checks e merge real: [PR #4](https://github.com/dfdsn/fastPay/pull/4) para `develop`; run 38170119581 em `f715888` verde (backend, frontend, imagens e smoke). Merge por Diego em `4bed847` (11/10/2026 20:56 UTC); CI de `develop` verde (run 38174306620).
- Arquivos/migrations/contratos: `V3__fila_de_jobs.sql` (tabela `job`, função `claim_due_jobs`, coluna `audit_event.subject_id`), módulo `jobs` (`Jobs`, `JobHandler`, `JobRequest`, `JobExecution`, `JobFailure`, `JobSummary`, `domain/RetryPolicy`, `domain/SafeError`, `application/JobWorker`, `application/JobHandlers`, `infrastructure/*`), testes em `jobs/` e `MigrationsIntegrationTest`, `PostgresIntegrationTest` (worker desligado nos testes), `application.yaml`, especificação §9, decisões (T-01, T-06), [evidência](evidencias/H04-eventos-jobs.md).
- Testes: `./mvnw -B -ntp clean verify` no contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble` (mesmo digest da CI) com Docker para o Testcontainers (PostgreSQL 18.6, mesmo digest), 11/10/2026: **39 testes, 0 falhas**, enforcer e JaCoCo ok, BUILD SUCCESS. Detalhes e cobertura na evidência. CI do PR verde em `f715888` (run 38170119581).
- Testes não executados e por quê: frontend sem mudança (roda na CI); E2E/PIT fora do escopo (sem regra financeira crítica nesta história).
- Decisões novas/alteradas: T-06 (fila de jobs própria no PostgreSQL em vez do registry JDBC do Spring Modulith), registrada para aceite de Diego no PR.
- Bloqueios / quem resolve: nenhum para a H04. Aceite da T-06: Diego.
- Próximo passo concreto: ~~Diego revisa o PR e decide a T-06~~ PR mergeado; falta só o aceite explícito da T-06.
- Estado após o merge: **concluída** (reconciliado em 11/10/2026 no registro da H07).

### H07 — Identidade, vínculo e seleção de unidade

- História e estado: H07, **aguardando revisão** (critérios atendidos e testados com PostgreSQL real; sem merge).
- Data/hora e agente: 11/10/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Identidade global (`user_identity`) separada do vínculo por unidade (`membership`, com papel e situação).
  - Selecionar só unidade com vínculo ativo; lista mostra o papel em cada uma; com um único vínculo, entrada direta; unidade ativa e papel sempre visíveis no cabeçalho.
  - Trocar de unidade limpa o contexto no frontend (limpezas registradas) e no servidor (troca do id da sessão; cada operação revalida o vínculo na mesma transação).
  - Desativar vínculo preserva a linha (autor, data, papel), audita e não afeta vínculos da pessoa em outras unidades; a sessão com a unidade revogada perde acesso na operação seguinte.
  - Acesso global (admin fastPay) não concede operação de loja.
  - Admin de uma loja não vê vínculos em outras (RLS).
- Critérios faltantes / motivo: nenhum dos critérios da H07. Fica para as histórias seguintes: login que grava a identidade na sessão, Spring Session JDBC e CSRF (H08; até lá a API responde 401 fora dos testes); criar vínculos por convite e o comando HTTP de desativação com permissão (H10/H11); permissões por ação (H11).
- Branch e commit reais: `feature/H07-identidade-vinculos` (a partir de `develop` `4bed847`); código em `c5de5a5`, documentação no commit seguinte.
- PR, checks e merge real: PR da H07 para `develop`; CI a conferir no PR. Sem merge.
- Arquivos/migrations/contratos: `V4__identidade_e_vinculos.sql` (`current_identity_id()`, `user_identity`, `membership`, policies e leitura do nome das próprias unidades), módulo `identity` (`Memberships`, `SessionContext`, `UnitMembership`, `MembershipRole`, `IdentitySummary`, exceções, `infrastructure/JdbcMembershipStore`, `web/SessionUnitController`, `web/IdentityProblems`), `tenancy.TenantTransactions.asIdentity`, frontend `src/app/session/*`, `app.ts`, `app.routes.ts`, `app.config.ts`, especificação §5, [evidência](evidencias/H07-identidade-vinculos.md).
- Testes: backend `./mvnw -B -ntp clean verify` no contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble` (mesmo digest da CI) com Docker para o Testcontainers (PostgreSQL 18.6), em `c5de5a5`: **61 testes, 0 falhas**, enforcer, Modulith e JaCoCo ok. Frontend `./scripts/verify.sh frontend` no contêiner `node:24.18.0-trixie-slim` (mesmo digest da CI): lint ok, **28 testes Vitest**, build ok. Detalhes na evidência.
- Testes não executados e por quê: E2E Playwright (ainda não configurado no projeto); jornada com login real (depende de H08).
- Decisões novas/alteradas: nenhuma de produto. Escolhas técnicas registradas na especificação §5: unidade escolhida na sessão do servidor, 409 `UNIDADE_NAO_SELECIONADA`, mesma resposta 403 para unidade alheia/inexistente/desativada.
- Bloqueios / quem resolve: nenhum para a H07.
- Próximo passo concreto: Diego revisa e faz o merge do PR da H07; depois, reconciliar o progresso com o hash real. A próxima elegível é a H08 (gate P-07, política de senha, antes de concluir).
- Estado após o merge: **concluída** ([PR #5](https://github.com/dfdsn/fastPay/pull/5), `97dde12`, CI de `develop` run 38181137432; reconciliado em 12/10/2026 no registro da H08).

### H08 — Login da equipe e sessões seguras

- História e estado: H08, **aguardando revisão** (critérios atendidos e testados com PostgreSQL real; sem merge). Política de senha e limites de tentativa aprovados por Diego em 12/10/2026 (P-07/T-03).
- Data/hora e agente: 12/10/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - E-mail/senha da equipe com hash `{bcrypt}`; Spring Session JDBC (schema na V5) e cookie `FASTPAY_SESSION` HttpOnly, Secure e SameSite=Lax; login descarta a sessão anterior e emite id novo.
  - CSRF em toda mutação (inclusive login, logout e redefinição), integrado ao Angular.
  - Expiração por perfil (inatividade e absoluta, perfil mais restritivo alcançável), aplicada no servidor antes de qualquer operação; polling marcado com `X-Fastpay-Background` não renova; trocar de unidade não estende o início.
  - Redefinição: link de 30 min, uso único, pedido novo invalida o anterior, concluir revoga todas as sessões; MFA não é tocado.
  - Mensagens não enumeram contas (login e pedido de redefinição com a mesma resposta; bloqueio por tentativas também para e-mail inexistente).
  - Remetente de teste (caixa em memória) até H12; nenhum e-mail real.
  - Frontend: telas de login, “esqueci minha senha” e nova senha; guard de sessão; volta ao login com sessão vencida; nome e “Sair” no cabeçalho.
- Critérios faltantes / motivo: nenhum dos critérios de código da H08. Política de senha (P-07) e limites (T-03) aprovados por Diego em 12/10/2026. Fora do aceite e registrados na evidência: aviso antes de expirar (a API já devolve os prazos), MFA (H09), e-mail real (H12), E2E (Playwright não configurado).
- Branch e commit reais: `feature/H08-login-sessoes` (a partir de `develop` `97dde12`); hash no `git log`.
- PR, checks e merge real: [PR #6](https://github.com/dfdsn/fastPay/pull/6) para `develop`; CI a conferir no PR. Sem merge.
- Arquivos/migrations/contratos: `V5__credenciais_e_sessoes.sql` (`user_credential`, `password_reset_token`, `auth_attempt`, `spring_session*`, policy de login em `user_identity`), `backend/pom.xml` (Spring Security, Spring Session JDBC, security-test), `application.yaml` (`fastpay.auth.*`), `tenancy.TenantTransactions` (`forLoginEmail`, `forResetToken`), módulo `identity` (`SessionContext`, `domain/*`, `application/*`, `infrastructure/AuthConfiguration`, `AuthProperties`, `JdbcCredentialStore`, `JdbcAuthAttemptStore`, `TestMailbox`, `web/AuthController`, `SessionExpiryFilter`, `TestMailboxController`), frontend `src/app/auth/*`, `app.ts`, `app.routes.ts`, `app.config.ts`, `status-page.ts`, Compose dev/HML, `.env.example`, README, especificação §5, decisões P-07/T-03, [evidência](evidencias/H08-login-sessoes.md).
- Testes: backend `./mvnw -B -ntp clean verify` no contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble` (mesmo digest da CI) com Docker para o Testcontainers (PostgreSQL 18.6): **109 testes, 0 falhas**, enforcer, Modulith e JaCoCo ok. Frontend `./scripts/verify.sh frontend` no contêiner `node:24.18.0-trixie-slim` (mesmo digest da CI): lint ok, **53 testes Vitest**, build ok. Smoke com o jar real e `curl` (CSRF, reset, login, sessão, logout). Detalhes na evidência.
- Testes não executados e por quê: E2E Playwright (não configurado); envio real de e-mail (H12); reset com MFA real (H09).
- Decisões novas/alteradas: P-07 (política de senha) e T-03 (limites de login e redefinição), propostos na H08 e aprovados por Diego em 12/10/2026. Escolhas técnicas na especificação §5: bcrypt prefixado, token no fragmento do link, header `X-Fastpay-Background`, cookie definido por customizador (o Boot 4.1 ignora `server.servlet.session.cookie.*` sem servidor embutido).
- Bloqueios / quem resolve: nenhum para a H08. Aceite da T-06 continua pendente desde a H04.
- Próximo passo concreto: Diego revisa e faz o merge do PR #6; depois do merge, reconciliar o progresso com o hash real. A próxima elegível depois da H08 é a H09 (TOTP, códigos e bootstrap; gate P-07 recuperação excepcional e T-05).

### H09 — TOTP, códigos e bootstrap administrativo

- História e estado: H09, **aguardando revisão** (critérios atendidos e testados com PostgreSQL real; sem merge). Recuperação excepcional de MFA (P-07) e bootstrap do admin (T-05) implementados como proposta, aguardando aprovação de Diego.
- Data/hora e agente: 13/10/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - MFA privilegiado obrigatório (admin fastPay, admin do estabelecimento, gerente) antes de qualquer função; opcional para garçom e produção, ativável pela tela “Segurança”.
  - TOTP (RFC 6238) com janela de um passo de cada lado e sem reuso do mesmo passo; segredo cifrado com chave fora do banco (`MFA_ENCRYPTION_KEY`).
  - 10 códigos de recuperação de uso único, só hash no banco, mostrados uma vez.
  - Senha + código de recuperação abre só o recadastro, que invalida autenticador e códigos antigos, encerra todas as sessões e envia aviso (caixa de teste até H12).
  - Promoção durante a sessão exige o cadastro antes da operação seguinte; redefinir a senha não remove MFA.
  - Bootstrap do primeiro admin fastPay por comando de operador, sem cadastro público nem credencial padrão; recuperação excepcional (inclusive do único admin) pelo mesmo caminho, com operador e motivo na trilha `security_event`. Procedimento no README e na especificação §5.
  - Frontend: telas `/verificacao` e `/configurar-verificacao`; login, guard e interceptor levam à etapa certa.
- Critérios faltantes / motivo: aprovação de Diego para a recuperação excepcional (P-07) e para o bootstrap (T-05); ensaio no ambiente produtivo fica para H50. Fora do aceite: QR code na tela (exigiria biblioteca nova; há link `otpauth://` e chave para digitar), aviso por e-mail real (H12), E2E (Playwright não configurado).
- Branch e commit reais: `feature/H09-totp-bootstrap-admin` (a partir de `develop` `85659f7`); hash no `git log`.
- PR, checks e merge real: PR da H09 para `develop`; CI a conferir no PR. Sem merge.
- Arquivos/migrations/contratos: `V6__mfa_e_operador.sql`; módulo `identity` (`MfaRequiredException`, `SessionContext`, `domain/AuthStage`, `Totp`, `Base32`, `RecoveryCodes`, `application/MultiFactor`, `OperatorCommands`, `AccountMailer` (antes `PasswordResetMailer`), `TeamAuthentication`, `infrastructure/MfaSecretCipher`, `JdbcMfaStore`, `OperatorCommandRunner`, `AuthProperties`, `TestMailbox`, `web/MfaController`, `AuthController`, `IdentityProblems`, `SessionExpiryFilter`); `application.yaml`; frontend `src/app/auth/*`, `app.ts`, `app.routes.ts`; Compose dev/HML, `scripts/compose-smoke.sh`, `.env.example`, README, especificação §5, decisões P-07/T-05, [evidência](evidencias/H09-mfa-bootstrap.md).
- Testes: backend `./mvnw -B -ntp verify` no contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble` com Docker para o Testcontainers (PostgreSQL 18.6): **155 testes, 0 falhas**, enforcer, Modulith e JaCoCo ok. Frontend `./scripts/verify.sh frontend` no contêiner `node:24.18.0-trixie-slim`: lint ok, **68 testes Vitest**, build ok. Smoke com o jar real (bootstrap, cadastro do MFA pela API, recuperação excepcional). Detalhes na evidência.
- Testes não executados e por quê: `compose-smoke.sh` (roda na CI do PR); E2E Playwright (não configurado); aplicativo autenticador num celular real; envio real de e-mail (H12).
- Decisões novas/alteradas: propostas P-07 (recuperação excepcional e limite de 5 códigos errados por identidade em 15 min) e T-05 (bootstrap), aguardando Diego. Escolhas técnicas na especificação §5: etapas de sessão, AES-256-GCM com id da identidade como dado associado, códigos de 16 caracteres, comandos de operador com a credencial de migração.
- Bloqueios / quem resolve: aprovação de P-07/T-05 (Diego). Aceite da T-06 continua pendente desde a H04.
- Próximo passo concreto: Diego revisa o PR, decide P-07/T-05 e faz o merge; depois, reconciliar o progresso com o hash real. A próxima elegível depois da H09 é a H12 (convites e e-mail durável; H10 depende de H09 e H12).
- Estado após o merge: **concluída** ([PR #7](https://github.com/dfdsn/fastPay/pull/7), `6a4bc0e`, CI de `develop` run 38408452083; reconciliado em 13/10/2026 no registro da H12). P-07/T-05 continuam pendentes de aprovação.

### H12 — Convites e e-mail durável em homologação

- História e estado: H12, **aguardando revisão** (critérios de código atendidos e testados com PostgreSQL real e servidor SMTP de teste; sem merge). Envio real pelo Gmail de homologação depende da conta de teste (T-02).
- Data/hora e agente: 13/10/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - EmailPort com SMTP (STARTTLS obrigatório, prazos curtos) e caixa de teste de desenvolvimento; módulo `mail` novo.
  - Modelos de convite, redefinição de senha e aviso de MFA trocado, em português, com o ambiente marcado fora de produção.
  - E-mail durável pela fila de jobs (H04), agora também por identidade (V7): redefinição de senha e aviso de MFA gravados na transação do fato; 5 tentativas; falha visível na fila de falhas com erro sanitizado, no log e na métrica `fastpay.email`.
  - Links com `PUBLIC_BASE_URL` (substitui `PASSWORD_RESET_LINK_BASE`); token no fragmento; nenhum token em claro na fila: o link nasce no envio e o prazo conta dele.
  - Destinatários de teste protegidos: lista obrigatória com SMTP fora de produção; quem está fora não recebe nem ganha link.
  - Configuração perigosa não sobe (segredo SMTP ausente, caixa de teste em produção, caixa legível fora de dev).
  - Reenvio: a redefinição é reenviada por um pedido novo pela mesma tela e limites (mesma autorização da origem); repetição de um envio usa o mesmo `Message-ID` e deixa só o último link valendo.
- Critérios faltantes / motivo: envio real pelo Gmail de homologação (conta e senha de app ainda não existem, T-02). Fluxo do convite em si (token de 48 h, aceite, reenvio que invalida o anterior e quem pode reenviar) entra com a H10/H11, que criam o convite e usam o modelo, o link e o envio desta história. Tela da fila de falhas e retomada de jobs de conta com H11. Status de entrega (bounce) com o SES (H49).
- Branch e commit reais: `feature/H12-email-duravel` (a partir de `develop` `6a4bc0e`); hash no `git log`.
- PR, checks e merge real: PR da H12 para `develop`; CI a conferir no PR. Sem merge.
- Arquivos/migrations/contratos: `V7__jobs_por_identidade.sql`; módulo `jobs` (`Jobs`, `JobExecution` com `identityId`, `JobWorker`, `JdbcJobStore`); módulo novo `mail` (`Emails`, `EmailTemplates`, `PublicLinks`, `EmailMessage`, `application/EmailPort`, `domain/RecipientAllowlist`, `infrastructure/MailProperties`, `MailConfiguration`, `SmtpEmailPort`, `TestMailbox`, `web/TestMailboxController`); módulo `identity` (`PasswordResets`, `MultiFactor`, `PasswordResetEmailJob`, `MfaReplacedEmailJob`, `OperatorCommandRunner`, `AuthProperties`; removidos `AccountMailer`, `TestMailbox` e `TestMailboxController` da identidade); `backend/pom.xml` (`spring-boot-starter-mail`); `application.yaml`; Compose dev/HML; `.env.example`; README; especificação §5/§9; decisões D-25/T-02; [evidência](evidencias/H12-email-duravel.md).
- Testes: backend `./mvnw -B -ntp verify` no contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble` com Docker para o Testcontainers (PostgreSQL 18.6 e Mailpit): **179 testes, 0 falhas**, enforcer, Modulith e JaCoCo ok. Detalhes na evidência.
- Testes não executados e por quê: frontend sem mudança (roda na CI); `compose-smoke.sh` (roda na CI do PR); envio pelo Gmail real (T-02); E2E Playwright (não configurado).
- Decisões novas/alteradas: nenhuma de produto. Escolhas técnicas registradas na especificação §9: jobs por identidade, token criado no envio, lista de destinatários por endereço ou domínio, destinatário bloqueado não é falha a repetir.
- Bloqueios / quem resolve: conta Gmail de homologação com senha de app e lista de destinatários de teste (T-02, Diego). P-07, T-05 e T-06 seguem aguardando Diego.
- Próximo passo concreto: Diego revisa e faz o merge do PR da H12; depois, reconciliar com o hash real. Com H09 e H12 em `develop`, a próxima elegível é a H10 (criar estabelecimento e convidar dono; gate T-05).

### H10 — Criar estabelecimento e convidar dono

- História e estado: H10, **aguardando revisão** (critérios atendidos e testados com PostgreSQL real; sem merge).
- Data/hora e agente: 14/10/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Admin fastPay cadastra nome, e-mail do dono e CNPJ quando informado; ID interno é um UUID gerado pelo servidor; unidade nasce em `CONFIGURACAO`. Só o admin fastPay (papel conferido no banco a cada chamada; sessão com MFA).
  - Convite do dono (papel administrador do estabelecimento) gravado na mesma transação, com e-mail pela fila (H12); 48 h a partir do envio, uso único; token só no envio e só como hash.
  - Aceite: sem conta, a pessoa cria nome e senha no próprio aceite; com conta, entra (com MFA quando exigido) e aceita com o e-mail do convite; aceites simultâneos têm um vencedor.
  - Reenvio pelo admin fastPay invalida o convite anterior; recusado depois do aceite.
  - Cadastro não ativa nem gera mensalidade: nenhum job além do e-mail do convite; nenhuma tabela de cobrança tocada.
  - Validações exigidas: duplicidade de aceite, token vencido, tentativa por loja (admin de estabelecimento) e por garçom, ausência de CNPJ permitida e nenhum fluxo produtivo liberado. Consumidor ainda não tem sessão (H15/H27): a tentativa sem sessão de equipe cai em 401.
  - Telas: área do admin fastPay (`/admin/estabelecimentos`, com atalho na escolha de unidade) e aceite de convite (`/convite`).
- Critérios faltantes / motivo: nenhum do texto da H10. Fora do escopo: o dono convidar a equipe (H11), ativação e ciclo comercial (H39), validação cadastral do CNPJ/titular (P-02), envio real pelo Gmail de homologação (T-02).
- Branch e commit reais: `feature/H10-estabelecimento-convite-dono` (a partir de `develop` `21b2058`); hash no `git log`.
- PR, checks e merge real: PR da H10 para `develop`; CI a conferir no PR. Sem merge.
- Arquivos/migrations/contratos: `V8__estabelecimento_e_convites.sql`; módulo `establishments` (`application/EstablishmentRegistry`, `domain/Cnpj`, `infrastructure/JdbcEstablishmentStore`, `web/EstablishmentController`); módulo `identity` (`PlatformAccess`, `PlatformAccessDeniedException`, `Invitations`, `MembershipRole.label`, `application/InvitationAcceptance`, `application/InvitationEmailJob`, `infrastructure/JdbcInvitationStore`, `web/InvitationController`, `SessionUnitController`, `IdentityProblems`); `tenancy.TenantTransactions` (contextos combinados); frontend (`invitations/`, `platform-admin/`, rotas, `AuthService.withCsrf`, seleção de unidade); especificação §5; decisões D-19/P-02/T-05; [evidência](evidencias/H10-estabelecimento-convite-dono.md).
- Testes: backend `./mvnw clean verify` no contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble` com Docker para o Testcontainers: **203 testes, 0 falhas**, enforcer, Modulith e JaCoCo ok. Frontend `./scripts/verify.sh frontend` no contêiner `node:24.18.0-trixie-slim`: lint ok, **83 testes**, build ok. Detalhes na evidência.
- Testes não executados e por quê: envio real pelo Gmail de homologação (T-02); E2E Playwright (não configurado); `compose-smoke.sh` (roda na CI do PR).
- Decisões novas/alteradas: nenhuma de produto. Escolhas técnicas registradas na especificação §5: UUID como ID interno; CNPJ numérico e alfanumérico só com verificadores, sem unicidade; conta existente precisa entrar para aceitar e o e-mail da conta tem de ser o do convite; erros de token limitados como os links de redefinição.
- Bloqueios / quem resolve: T-02 (conta Gmail de homologação, Diego). P-07 (recuperação excepcional e limite de códigos MFA), T-05 (bootstrap) e T-06 seguem aguardando a palavra de Diego. P-02 segue parcial (não bloqueia a H10, só a ativação).
- Próximo passo concreto: Diego revisa e faz o merge do PR da H10; depois, reconciliar com o hash real. A próxima elegível passa a ser a H11 (equipe, permissões e concessão de suporte).

- Estado após o merge: **concluída** ([PR #9](https://github.com/dfdsn/fastPay/pull/9), `9151720`, CI de `develop` run 38837453986; reconciliado em 16/10/2026 no registro da H11).

### H11 — Equipe, permissões e concessão de suporte

- História e estado: H11, **aguardando revisão** (critérios atendidos e testados com PostgreSQL real; sem merge). P-16 aprovada por Diego em 19/10/2026.
- Data/hora e agente: 16/10/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Permissões por ação (PRD §4.2), conferidas no servidor em cada comando; matriz testada por ação, inclusive devolução, débito, regularização e invalidação externa não delegáveis.
  - Dono (admin do estabelecimento) convida papéis, reenvia e cancela convite, troca papel e desativa; gerente vê a equipe e delega a garçons só ações delegáveis.
  - Último admin preservado, inclusive com duas remoções ao mesmo tempo; ninguém altera o próprio vínculo.
  - Desativação, delegação e revogação valem na sessão ativa; promoção exige MFA na próxima requisição.
  - Suporte: o dono concede a uma pessoa da equipe fastPay acesso temporário de leitura, com motivo e prazo, e encerra quando quiser; cada consulta é auditada com a identidade do suporte, roda somente leitura no banco e não assume a identidade de ninguém da loja. Vencida, encerrada, de outra loja ou sem concessão: recusa.
  - Telas: equipe (`/equipe`), acesso de suporte do dono (`/acesso-de-suporte`) e área de suporte (`/admin/suporte`).
- Critérios faltantes / motivo: nenhum do texto da H11. Fora do escopo: consultas do suporte a comandas, produção e pagamentos (entram com as histórias desses dados, pelo mesmo mecanismo); tela da fila de falhas (citada na H12, fica para quando houver operação de loja a retomar).
- Branch e commit reais: `feature/H11-equipe-permissoes-suporte` (a partir de `develop` `9151720`); hash no `git log`.
- PR, checks e merge real: PR da H11 para `develop`; CI a conferir no PR. Sem merge.
- Arquivos/migrations/contratos: `V9__equipe_permissoes_suporte.sql`; módulo `identity` (`Permission`, `PermissionDeniedException`, `Team`, `UnitMembership.permissions`, `Memberships.inUnit` com permissão, `domain/AccessPolicy`, `infrastructure/JdbcMembershipStore`, `JdbcInvitationStore`, `web/TeamController`, `SessionUnitController`, `IdentityProblems`); módulo `platform` (`SupportAccess`, `SupportNotAuthorizedException`, `infrastructure/JdbcSupportGrantStore`, `SupportProperties`, `SupportConfiguration`, `web/SupportController`); `tenancy.TenantTransactions.readOnlyInEstablishmentAs`; `application.yaml` (`fastpay.support.max-duration`); frontend (`team/`, `support/`, rotas, início da unidade, escolha de unidade); especificação §5; decisão P-16; [evidência](evidencias/H11-equipe-permissoes-suporte.md).
- Testes: backend `./mvnw clean verify` no contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble` com Docker para o Testcontainers: **243 testes, 0 falhas**, enforcer, Modulith e JaCoCo ok. Frontend `./scripts/verify.sh frontend` no contêiner `node:24.18.0-trixie-slim`: lint ok, **102 testes**, build ok. Detalhes na evidência.
- Testes não executados e por quê: E2E Playwright (não configurado); `compose-smoke.sh` (roda na CI do PR); envio real de convite pelo Gmail de homologação (T-02).
- Decisões novas/alteradas: P-16 (aprovada por Diego em 19/10/2026, cartão de decisão no thread da H11): suporte = admin fastPay escolhido pelo e-mail, prazo de 1 h a 72 h configurável, consulta só leitura auditada. Escolhas técnicas na especificação §5: delegação só a garçom; admin do estabelecimento exerce as permissões do gerente; trocar papel de garçom revoga as delegações; perfil de inatividade só muda no próximo login.
- Bloqueios / quem resolve: nenhum da H11. T-02, P-07, T-05 e T-06 seguem aguardando Diego.
- Próximo passo concreto: merge feito em 19/10/2026 (`54728ce`), CI de `develop` vermelha (run 39183045432) por teste dependente de ordem. Diego faz o merge do PR de correção; com a CI de `develop` verde, registrar a H11 como concluída.

- Estado após o merge: **concluída** ([PR #10](https://github.com/dfdsn/fastPay/pull/10) `54728ce` + [PR #11](https://github.com/dfdsn/fastPay/pull/11) `32c78a6`, CI de `develop` run 39184491303; reconciliado em 29/10/2026).

### Aprovações P-07, T-05, T-06 e homologação com Gmail (29/10/2026)

- História e estado: sem história nova; fecha decisões da H04 (T-06) e da H09 (P-07, T-05) e prepara a T-02. **Aguardando revisão** no PR de `feature/H09-aprova-mfa-bootstrap-eventos`.
- Data/hora e agente: 29/10/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Decisões: Diego aprovou P-07, T-05 e T-06 no thread do projeto (29/10/2026). P-07: só o operador da plataforma (hoje Diego) executa `redefinir-mfa`; equipe de loja é recuperada pelo dono ou admin do estabelecimento, nunca direto pela fastPay; dono/admin passa por chamada de vídeo com documento que confira com o nome cadastrado e confirmação por um contato registrado antes do pedido; pedido só por e-mail nunca basta; aviso por e-mail ao endereço da conta; limite de 5 códigos MFA errados em 15 min mantido; cadastrar um segundo admin fastPay quando houver pessoa de confiança.
- Mudança de código: `OperatorCommands.resetMfa` grava, na mesma transação, o job `identity.email_acesso_redefinido` (escopo da identidade, teto `fastpay.jobs.max-attempts`); `MfaResetEmailJob` envia `EmailTemplates.mfaReset`, sem link. O comando roda sem worker, então o e-mail sai quando o backend estiver no ar. Sem migration nova (a policy `job_dispatch` já cobre o papel de migração).
- Homologação: `scripts/gerar-env-hml.sh` cria o `.env.hml` com senhas aleatórias do banco, chave MFA, imagens `develop` do GHCR e Gmail (senha de app pedida no terminal, sem eco); não sobrescreve um `.env.hml` existente. Testado com senha fictícia; o Compose de homologação não foi executado.
- Testes: backend `./mvnw clean verify` no contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble` com Docker para o Testcontainers (sessão em nuvem, 29/10/2026): **243 testes, 0 falhas**, enforcer, Modulith e JaCoCo ok. `scripts/gerar-env-hml.sh` testado com senha fictícia (arquivo criado com permissão 600, chave MFA de 32 bytes, recusa sobrescrever). Frontend sem mudança (roda na CI).
- Testes não executados e por quê: envio real pelo Gmail (T-02; a sessão em nuvem não tem saída SMTP, Diego testa por último na máquina dele); Compose de homologação; E2E Playwright (não configurado).
- Bloqueios / quem resolve: T-02, Diego roda a homologação local e confirma a chegada do e-mail. H05/H06 seguem bloqueadas pelo PSP (P-01).
- Próximo passo concreto: Diego revisa e faz o merge; depois, escolhe a próxima história.

- Estado após o merge: [PR #12](https://github.com/dfdsn/fastPay/pull/12) mergeado em `develop` (`91bd5f7`, 30/10/2026 19:15 UTC); CI do push em `develop` verde. Aprovações registradas; T-02 segue aberta.

### T-02 — Primeiro teste local do Gmail de homologação (31/10/2026)

- Estado: parte de e-mail da T-02 **validada** em 02/11/2026 (envio real confirmado por Diego); o restante da T-02 (VPS, DNS/tunnel, S3, SES, PSP, orçamento) segue aberto.
- Onde rodou: máquina de Diego (Windows, Docker Desktop 28.5.1, PowerShell), `develop` `91bd5f7`, `.env.hml` gerado por `scripts/gerar-env-hml.sh`.
- O que aconteceu: o Docker Desktop não conseguiu baixar camadas do GHCR nem do Docker Hub (`EOF` ao abrir o download no CDN; `curl` do Windows alcança o mesmo endereço). Contorno: imagens de backend e frontend construídas localmente a partir de `develop` com as tags do GHCR e `up -d --pull never`; Postgres baixou depois de `max-concurrent-downloads: 1`. Ambiente saudável, migrations V1–V9 aplicadas, `criar-admin-fastpay` ok, pedido de redefinição entrou na fila. O envio falhou em todas as tentativas com `MailSendException` (falha de conexão/TLS antes do login; senha recusada apareceria como `MailAuthenticationException`).
- Mudança: `Emails` passa a registrar o motivo da falha por tipo de exceção (sem conexão, DNS, tempo esgotado, TLS, conexão encerrada, usuário/senha, destinatário), sem o texto do servidor, em `feature/T02-motivo-falha-smtp`.
- Testes: backend `./mvnw clean verify` no contêiner da CI: **244 testes, 0 falhas**.
- Diagnóstico (31/10/2026): da máquina de Diego, `Test-NetConnection` até `smtp.gmail.com:587` deu certo por IPv6 e IPv4, e `Send-MailMessage` com a senha de app entregou o e-mail: conta e senha valem. Causa da falha no Compose: em `compose.hml.yml` o backend estava só na rede `internal` (`internal: true`, sem saída), então nunca alcançava o SMTP. Correção: rede `egress` para o backend, sem porta publicada.
- Próximo passo concreto: Diego atualiza o branch (ou `develop` depois do merge), roda `up -d --pull never` para recriar o backend na rede nova, pede "Esqueci minha senha" e confirma a chegada; com isso, fechar a T-02.
- Validação (02/11/2026): na máquina de Diego, Avast Web/Mail Shield interceptava o TLS (STARTTLS em `smtp.gmail.com:587` com emissor "Avast Web/Mail Shield Root"); o Java do contêiner recusava (`SSLHandshakeException`, visível com o log novo). Com a verificação de e-mail/SSL do Avast desligada, `up -d --pull never` com o backend na rede `egress` e novo pedido em `/esqueci-a-senha`, **o e-mail de redefinição chegou à caixa do Gmail**. Diego confirmou no thread do projeto. Ambiente: Windows, Docker Desktop 28.5.1, imagens construídas a partir de `feature/T02-motivo-falha-smtp`.
- Pendências fora do código: Diego troca a senha de app (ficou visível em um print) e decide se mantém o Avast sem a verificação de e-mail/SSL para a homologação local.

### H13 — Catálogo, setores, disponibilidade e logo

- História e estado: H13, **concluída** (critérios atendidos e testados com PostgreSQL real; merge em `develop` verificado em 03/11/2026). Propostas T-03, T-04 e a dependência nova aprovadas por Diego em 03/11/2026.
- Data/hora e agente: 02/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - CRUD autorizado de produto (nome, categoria, preço, descrição opcional, setor de preparo ou sem preparo) e de setor, com versão esperada, nome único entre ativos e arquivamento que preserva a linha; só o administrador do estabelecimento altera (PRD §3), toda a equipe consulta.
  - Disponibilidade (disponível/esgotado) por quem tem `ALTERAR_DISPONIBILIDADE`, idempotente; esgotado continua listado e marcado.
  - Uma foto opcional por produto e logo opcional com inclusão, substituição e remoção; sem logo, iniciais do nome nas telas.
  - Storage local por interface (`StoragePort`); verificação real de formato pelo conteúdo, tamanho e dimensões antes de decodificar, decodificação completa e regravação sem metadados.
  - Produção consulta o catálogo sem preços.
  - Telas `/catalogo` e `/logo`, logo/iniciais e links no início da unidade.
- Critérios faltantes / motivo: nenhum do texto da H13. Fora do escopo: preço capturado e disponibilidade conferida no envio (H16), fila por setor (H18), catálogo de referência (H44), S3 (H49).
- Branch e commit reais: `feature/H13-catalogo-setores-logo` (a partir de `develop` `5f841fe`), commit `dac908b`.
- PR, checks e merge real: [PR #15](https://github.com/dfdsn/fastPay/pull/15), checks verdes no PR (backend, frontend, imagens e smoke Compose); merge por Diego em 03/11/2026, commit `6dbf324`; CI de `develop` após o merge: run 41643198934, sucesso.
- Arquivos/migrations/contratos: `V10__catalogo_setores_e_imagens.sql`; módulos novos `files` e `catalog`; `establishments` (`Branding`, `BrandingController`, `JdbcEstablishmentStore.branding/setLogo`); `identity.Permission` e `AccessPolicy`; `application.yaml` (`fastpay.storage.*`, multipart 6 MB); `pom.xml` (`imageio-webp`); infra (Dockerfile, Compose, nginx, `.env.example`); frontend (`catalog/`, `branding/`, rotas, início da unidade); especificação §6 e §10; decisões T-01, T-03, T-04; [evidência](evidencias/H13-catalogo-setores-logo.md).
- Testes: backend `./mvnw -B -ntp verify` no contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble` com Docker para o Testcontainers: **301 testes, 0 falhas**, enforcer, Modulith e JaCoCo ok. Frontend no contêiner `node:24.18.0-trixie-slim`: lint ok, **118 testes**, build ok. Detalhes na evidência.
- Testes não executados e por quê: `compose-smoke.sh` e build das imagens (rodam na CI do PR); E2E Playwright (não configurado); teste manual na homologação de Diego.
- Decisões novas/alteradas: T-03 (limites de imagem e de catálogo) e T-04 (tratamento de imagens) propostas e configuráveis, aguardando Diego; T-01 ganha `imageio-webp` 3.12.0, aguardando aceite. Permissões novas `GERIR_CATALOGO` e `CONFIGURAR_ESTABELECIMENTO` só para administrador do estabelecimento, conforme PRD §3 (sem mudança de regra).
- Bloqueios / quem resolve: nenhum da H13. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H13. Próxima candidata elegível: H14, só quando Diego pedir.

### H14 — Configurações versionadas por estabelecimento

- História e estado: H14, **concluída** (critérios atendidos e testados com PostgreSQL real; merge em `develop` verificado em 03/11/2026). T-03 da H14 e P-17 aprovadas por Diego em 03/11/2026.
- Data/hora e agente: 03/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Configuração por unidade de serviço (habilitado, percentual, base antes/depois do desconto, couvert na base), couvert (valor por pessoa, automático ou manual), formatos de desconto aceitos, modalidade de atendimento e de saída, fuso e corte do dia operacional.
  - Versões imutáveis: salvar cria a versão seguinte, com versão esperada, auditoria e histórico; a versão capturada antes de uma mudança continua igual depois (`EstablishmentSettings.currentInCurrentUnit/versionInCurrentUnit`, pontos de captura para H15/H20/H22/H32).
  - Fuso e corte com vigência futura: valem no início do próximo dia operacional, sem reclassificar o passado; mudança pendente substituível ou cancelável; `dayInCurrentUnit` classifica pelo calendário da época (FR-57, CA-26).
  - Validação no servidor e no banco (limites T-03 aprovados); configuração inválida e limite percentual fora de 0–100 recusados com mensagem por campo.
  - Permissão: gerente vê, só o administrador altera (`VER_CONFIGURACAO`, `CONFIGURAR_ESTABELECIMENTO`); mudança de papel/permissão vale na operação seguinte.
  - Limite de desconto por pessoa (FR-30, P-17) na equipe, efetivo em `UnitMembership.discountLimitPercent`.
  - Tela `/configuracao` (administrador edita, gerente consulta) e limite de desconto na tela Equipe.
- Critérios faltantes / motivo: "Comandas antes/depois de mudança mantêm snapshot correto" foi provado no ponto de captura (versão guardada e relida), porque ainda não existem comandas; a gravação do `versionId` na comanda é da H15. Uso do limite e dos formatos ao conceder desconto e cálculo C/D/K/S são da H22; atendimento da H20; saída da H32.
- Branch e commit reais: `feature/H14-configuracoes-versionadas` (a partir de `develop` `dd06c44`), último commit `6dd538f`.
- PR, checks e merge real: [PR #17](https://github.com/dfdsn/fastPay/pull/17), checks verdes no PR (backend, frontend, imagens e smoke Compose); merge por Diego em 03/11/2026, commit `cf1fccb`; CI de `develop` após o merge: run 41659354531, sucesso.
- Arquivos/migrations/contratos: `V11__configuracao_versionada.sql`; `establishments` (`EstablishmentSettings`, `SettingsValues`, `SettingsVersion`, `OperationalDay`, enums, `domain.SettingsRules`, `domain.CalendarRules`, `infrastructure.JdbcSettingsStore`, `web.SettingsController`); `identity` (`Permission.VER_CONFIGURACAO`, `AccessPolicy.discountLimit*`, `UnitMembership.discountLimitPercent`, `Team.setDiscountLimit`, `TeamController` `/discount-limit`, `JdbcMembershipStore`); frontend (`settings/`, `team/`, rota, início da unidade); especificação §6 e §7; decisões T-03 e P-17; [evidência](evidencias/H14-configuracoes-versionadas.md).
- Testes: backend `./mvnw -B clean verify` no contêiner `eclipse-temurin:25.0.4.1_1-jdk-noble` com Docker para o Testcontainers: **323 testes, 0 falhas**, enforcer, Modulith e JaCoCo ok. Frontend no contêiner `node:24.18.0-trixie-slim`: lint ok, **125 testes**, build ok. Detalhes na evidência.
- Testes não executados e por quê: `compose-smoke.sh` e build das imagens (rodam na CI do PR); E2E Playwright (não configurado); teste manual na homologação de Diego.
- Decisões novas/alteradas: T-03 (limites e padrões da configuração) e P-17 (limite de desconto por pessoa), aprovadas por Diego em 03/11/2026 como implementadas; FR-30 do PRD ganhou o detalhe do limite por pessoa.
- Bloqueios / quem resolve: nenhum da H14. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H14. Próxima candidata elegível: H15, só quando Diego pedir.

### H15 — Comanda individual, visita e QR avulso

- História e estado: H15, **concluída** (critérios atendidos e testados com PostgreSQL real; merge em `develop` verificado em 03/11/2026). P-07 recuperação avulsa, P-18, T-01 (`qrcodegen`) e T-03 da H15 aprovadas por Diego em 03/11/2026.
- Data/hora e agente: 03/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Funcionário com `OPERAR_COMANDA` abre a comanda de uma pessoa com visita nova, número automático distinto entre as ativas, nome/apelido (repetido permitido) e mesa opcional; a comanda guarda a versão da configuração vigente (ponto de captura da H14). Trocar mesa não muda titular.
  - QR de vínculo de 2 minutos e uso único, exibido na tela; gerar outro invalida o anterior; prévia não consome; confirmar consome atomicamente e cria o único acesso ativo da comanda (QR simultâneo: só um vínculo).
  - Consumidor avulso consulta a própria comanda sem login, por acesso guardado em cookie persistente (sobrevive a fechar o navegador); nome, número ou mesa não dão acesso; consumidor não abre comanda (CA-01).
  - Recuperação com a conferência aprovada em P-07 e `RECUPERAR_ACESSO_CONSUMIDOR`: revoga o acesso anterior e gera QR novo, sem mudar a comanda (CA-02).
  - Expiração do acesso avulso: sem prazo enquanto em atendimento ou com pendência; resolução + 7 dias depois (regra `GuestAccessRules`, provada com o prazo gravado direto no banco).
  - Só unidade ativa abre comanda em produção (P-18); em desenvolvimento e homologação a unidade em configuração também abre. Nenhum teste simula unidade ativa.
  - Telas `/comandas` (equipe) e `/c`, `/minhas-comandas`, `/minha-comanda/:id` (consumidor).
- Critérios faltantes / motivo: gravar `access_until` ao encerrar, quitar ou resolver pendência é das histórias de chamado, fechamento e pagamento (H21, H28–H32); vincular continuação de visita é da H26; itens e conta na tela do consumidor chegam com H16/H22. Leitura do QR por câmera de celular real não executada.
- Branch e commit reais: `feature/H15-comanda-visita-qr` (a partir de `develop` `33bca8c`), commit `26edaa7`.
- PR, checks e merge real: [PR #19](https://github.com/dfdsn/fastPay/pull/19), checks verdes no PR (backend, frontend, imagens e smoke Compose); merge por Diego em 03/11/2026, commit `d3ec085`; CI de `develop` após o merge: run 41672570090, sucesso.
- Arquivos/migrations/contratos: `V12__comanda_visita_acesso.sql`; módulo novo `tabs` (`Tabs`, `GuestAccess`, `domain.TabRules`, `domain.GuestAccessRules`, `domain.AccessTokens`, `domain.QrSvg`, `infrastructure.JdbcTabStore`, `infrastructure.TabsProperties`, `web.TabController`, `web.GuestController`); `establishments.UnitProfiles`; `tenancy.TenantTransactions.forBindingToken/forGuestGrant`; `application.yaml` (`fastpay.tabs.*`); `pom.xml` (`qrcodegen`); frontend (`tabs/`, `guest/`, rotas, início da unidade); PRD FR-09; especificação §5 e §6; decisões P-07, P-18, T-01, T-03; [evidência](evidencias/H15-comanda-visita-qr.md).
- Testes: ver a evidência (backend no contêiner Temurin 25 com PostgreSQL real; frontend no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e build das imagens (rodam na CI do PR); E2E Playwright (não configurado); QR lido por celular real e teste manual na homologação de Diego.
- Decisões novas/alteradas: P-07 recuperação avulsa e P-18 aprovadas por Diego em 03/11/2026 antes da implementação; T-01 (`io.nayuki:qrcodegen` 1.8.0) e T-03 da H15 aprovadas por Diego em 03/11/2026 como implementadas (cartão no thread, depois do merge do PR #19).
- Bloqueios / quem resolve: nenhum da H15. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H15. Próxima candidata elegível: H16, só quando Diego pedir.

### H16 — Rascunho, envio atômico e preço capturado

- História e estado: H16, **concluída** (critérios atendidos e testados com PostgreSQL real; merge em `develop` verificado em 03/11/2026). T-03 da H16 aprovada por Diego em 03/11/2026.
- Data/hora e agente: 03/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Garçom (quem tem `OPERAR_COMANDA`) monta o rascunho só no aparelho, guardado por pessoa na unidade e comanda (`membershipId`), com até 50 linhas e 1–99 unidades por linha e observação; antes de "Enviar pedido" nada vai ao servidor (FR-15, NFR-11).
  - Envio atômico: comanda travada (contrato com o fechamento), produtos travados para leitura, disponibilidade e preço conferidos; esgotado ou fora do catálogo deixa o pedido inteiro no rascunho; preço mudado volta com o preço atual e pede reconfirmação; nada é gravado nesses casos (FR-14, FR-16, CA-05).
  - Aprovado, grava pedido, linhas com o snapshot do produto (nome, preço do envio, setor), alocação na comanda, auditoria e o job de encaminhamento no mesmo commit; preço posterior do catálogo não muda o enviado e o mesmo produto aparece com preços distintos.
  - Idempotência: chave de operação gerada pelo aparelho, impressão SHA-256 do conteúdo e constraint única; repetir (clique duplo, simultâneo, timeout) devolve o mesmo pedido; outra pessoa/conteúdo/comanda com a mesma chave é recusada; a tela confere a operação antes de repetir e nunca reenvia sozinha (CA-06).
  - Fechamento concorrente pelo contrato da trava da comanda: o envio espera o fechamento e é recusado com a comanda encerrada, ou entra antes da consolidação (CA-07).
  - Encaminhamento durável: a produção (módulo novo `production`) recebe uma sequência por linha (aguardando preparo no setor; sem setor, pronta); restart entre o commit e o job só atrasa; reprocessar não duplica; falha esgotada aparece no pedido e é reenviada sem outro lançamento (FR-15).
  - Tela `/comandas/:id` (pedido da comanda) e botão "Pedido" na lista de comandas.
- Critérios faltantes / motivo: nenhum do texto da H16. Fora do escopo: fila e etapas da produção (H18), SSE e aviso de rascunho após reautenticar (H17), itens e conta na tela do consumidor (H22, composição da conta), estado "em fechamento" da comanda (H28; o contrato da trava já está pronto), cancelamento (H23) e transferência (H25).
- Branch e commit reais: `feature/H16-rascunho-envio-preco` (a partir de `develop` `4e2423a`), commit `454b80a`.
- PR, checks e merge real: [PR #21](https://github.com/dfdsn/fastPay/pull/21), checks verdes no PR (backend, frontend, imagens e smoke Compose); merge por Diego em 03/11/2026, commit `da4e270`; CI de `develop` após o merge: run 41715851513, sucesso.
- Arquivos/migrations/contratos: `V13__pedido_envio_e_producao.sql`; módulo novo `orders` (`Orders`, `domain.OrderRules`, `infrastructure.JdbcOrderStore`, `web.OrderController`); módulo novo `production` (`ProductionIntake`, `infrastructure.JdbcProductionStore`); `Tabs.lockForOrderInCurrentUnit/existsInCurrentUnit`; `Catalog.forOrderInCurrentUnit`; `Jobs.statesInCurrentTransaction/retryExhaustedInCurrentTransaction`; `membershipId` em `GET /api/v1/session/unit`; frontend (`orders/`, rota, link na lista de comandas, `TabsService.find`); especificação §6; decisões T-03; [evidência](evidencias/H16-rascunho-envio-preco.md).
- Testes: ver a evidência (backend no contêiner Temurin 25 com PostgreSQL real; frontend no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e build das imagens (rodam na CI do PR); E2E Playwright (não configurado); queda real de rede no celular e teste manual na homologação de Diego.
- Decisões novas/alteradas: T-03 da H16 (observação até 140 caracteres numa linha, produto repetido em linhas, espera de 20 s, sem limite de envios) aprovada por Diego em 03/11/2026 (cartão no thread, depois do merge do PR #21).
- Bloqueios / quem resolve: nenhum da H16. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H16. Próxima candidata elegível: H17, só quando Diego pedir.

### H17 — Sincronização operacional SSE e reconexão

- História e estado: H17, **concluída** (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). T-03 da H17 (tempos e limites) aprovada por Diego em 04/11/2026.
- Data/hora e agente: 04/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - SSE por contexto: equipe na unidade escolhida (sessão + vínculo ativo) e consumidor na própria comanda (acesso válido); avisos só dizem que algo mudou (tópico e comanda) e a tela relê pela API autorizada; nenhum aviso de outra unidade; consumidor sem produção (FR-27, NFR-02).
  - Avisos gravados no commit do fato, em sequência densa por unidade na ordem dos commits; rollback desfaz o aviso.
  - Polling como alternativa, no mesmo formato, com espera crescente; queda/reconexão com replay pelo cursor; cursor perdido (retenção, inválido, de outra sequência, atrás demais) pede releitura completa.
  - Ressincroniza ao reconectar, ao voltar o foco/aba e quando a rede volta; dados possivelmente desatualizados aparecem na tela com a hora do último contato.
  - Heartbeat, polling e a própria conexão não renovam a sessão; sessão vencida ou encerrada, logout, troca de unidade, desativação do vínculo e acesso do consumidor revogado encerram a conexão na reconferência.
  - Rascunho nunca enviado sozinho: reconexão só relê e confere envio pendente pela chave; rascunho de antes (outra visita, queda, novo login) pede conferência (especificação §5).
  - Cache PWA privado seguro definido: sem service worker no MVP, API `no-store`, `index.html` `no-cache`, só o rascunho fica no aparelho.
- Critérios faltantes / motivo: nenhum do texto da H17. Fora do escopo: avisos de etapas da produção (H18 publica nos próprios comandos), proxy/tunnel de produção (H50), som/sinal visual da produção (H18), aviso antes de a sessão expirar.
- Branch e commit reais: `feature/H17-sincronizacao-sse` (a partir de `develop` `dccb4b7`); commits `26effc6` e `d9a2c7e`.
- PR, checks e merge real: [PR #23](https://github.com/dfdsn/fastPay/pull/23), checks verdes nos commits `26effc6` e `d9a2c7e` (backend, frontend, imagens e smoke Compose); merge por Diego em 04/11/2026 (`e575de0`); CI de `develop` run 41758795363 verde.
- Arquivos/migrations/contratos: `V14__sincronizacao_operacional.sql`; módulo novo `sync` (`Changes`, `Streams`, `Poll`, `web.SyncController`, `web.SyncProblems`, `infrastructure.JdbcSyncStore`, `SyncProperties`); `identity.LiveSessions`; `SessionExpiryFilter` (caminho do SSE como segundo plano); publicação em `Tabs`, `GuestAccess`, `Orders`, `ProductionIntake`; `Orders.tabInCurrentUnit`; `GuestController` (`/tabs/{id}/stream`, `/tabs/{id}/changes`); `application.yaml` (`fastpay.sync.*`, agendador com 2 threads); frontend `live/`; especificação §2 e §6; decisões T-03; [evidência](evidencias/H17-sincronizacao-sse.md).
- Testes: ver a evidência (backend no contêiner Temurin 25 com PostgreSQL real; frontend no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e build das imagens (rodam na CI do PR); E2E Playwright (não configurado); queda real de rede num celular/tablet e proxy de produção (H50); teste manual na homologação de Diego.
- Decisões novas/alteradas: T-03 da H17 (tempos e limites da sincronização) proposta e aprovada por Diego em 04/11/2026 (cartão no thread).
- Bloqueios / quem resolve: nenhum da H17. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H17.

### H18 — Fila de produção e entrega por linha

- História e estado: H18, **concluída** (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). T-03 da H18 (limites e escolhas) aprovada por Diego em 04/11/2026.
- Data/hora e agente: 04/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Aguardando preparo → em preparo → pronto → entregue por linha, sem pular etapa; sem setor entra pronta e aparece numa classe separada ("Sem preparo") na entrega (FR-19).
  - Uma sequência para toda a quantidade: quantidade 3 é uma linha só, entregue de uma vez a todos os destinos (D-06).
  - Fila por setor (ou todos) e entrega mostram produto, quantidade, observação, destinos (comanda, nome, mesa, unidades), responsável, tempo desde o envio e na etapa, sem valores (FR-18).
  - Atraso: limite por setor (catálogo), destaque visual sem nada automático (FR-22); sinal visual de item novo na fila (FR-27; som opcional fica com a H20).
  - "Não é possível atender" com motivo: aparece para quem atende e bloqueia qualquer avanço até ser retirado ou a linha cancelada (FR-21, H23).
  - Validação exigida: permissões por papel e unidade (produção opera a fila, quem atende entrega, outra unidade 404), linha impossível não avança, entrega com versão desatualizada recusada (contrato com transferência/cancelamento), relógios de etapa gravados e no histórico, linha única para quantidade maior que 1; entregas simultâneas: só uma passa.
- Critérios faltantes / motivo: nenhum do texto da H18. Fora do escopo: lote (H19), responsável/central, notificação dirigida e som (H20), bloqueio do fechamento por item pronto não entregue (CA-08, nas histórias de fechamento H28/H29, que leem `production_line`), cancelamento e ciência da produção (H23), desfazer entrega (H24), transferência (H25).
- Branch e commit reais: `feature/H18-fila-producao-entrega` (a partir de `feature/H17-sincronizacao-sse` `d9a2c7e`); commit `577c14b`.
- PR, checks e merge real: [PR #24](https://github.com/dfdsn/fastPay/pull/24), checks verdes no commit `577c14b` (backend, frontend, imagens e smoke Compose); merge por Diego em 04/11/2026 (`d77b512`); CI de `develop` run 41758906795 verde.
- Arquivos/migrations/contratos: `V15__producao_etapas_e_entrega.sql`; `production.Production`, `production.domain.ProductionRules`, `production.web.ProductionController`, `JdbcProductionStore` (etapas e histórico); `Orders.forProductionInCurrentUnit`, `Tabs.labelsInCurrentUnit`, `Catalog.sectorsInCurrentUnit` e limite de atraso no setor (`updateSector`), `Memberships.namesInCurrentUnit`; frontend `production/` (`/producao`, `/entregas`), atraso do setor no catálogo, atalhos no início; especificação §6; decisões T-03; [evidência](evidencias/H18-fila-producao-entrega.md).
- Testes: ver a evidência (backend no contêiner Temurin 25 com PostgreSQL real; frontend no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e build das imagens (rodam na CI do PR); E2E Playwright (não configurado); uso real num tablet de cozinha e teste manual na homologação de Diego.
- Decisões novas/alteradas: T-03 da H18 proposta (limite de atraso 1–240 min, padrão 15; motivo 5–300; produção pode retirar a própria sinalização; sem pular etapa; responsável = quem abriu a comanda até a H20; 200 linhas por leitura), aprovada por Diego em 04/11/2026 (cartão no thread).
- Bloqueios / quem resolve: nenhum da H18. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H18. Próxima candidata elegível: H19 (gate D-04 resolvida), só quando Diego pedir.

### H19 — Operações em lote de produção

- História e estado: H19, **concluída** (critérios atendidos, merge em `develop` verificado, CI de `develop` verde; o caso "linha cancelada" depende da H23). T-03 da H19 aprovada por Diego em 04/11/2026 (cartão no thread).
- Data/hora e agente: 04/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Até 50 linhas por lote, cada uma com a versão esperada; acima disso o lote inteiro é recusado sem tocar em linha (FR-69, D-13).
  - Resultado por linha (concluída, ignorada, falha com motivo), cada linha na própria transação: conflito alheio não reverte sucessos (D-04).
  - Repetição do mesmo lote não avança uma segunda etapa: volta como "já estava feito".
  - Autorização item a item: vínculo e permissão reconferidos por linha; linha de outra unidade falha sozinha.
  - Validação exigida: lote misto com conflitante/impossível/permitida/outra unidade, limite 51 e retry do mesmo lote. Linha cancelada: o cancelamento é da H23, que acrescenta o caso ao teste do lote.
- Critérios faltantes / motivo: nenhum do texto da H19, exceto o caso "cancelada", que depende da H23.
- Branch e commit reais: `feature/H19-lote-producao` (a partir de `develop` `a3a1885`); commits `62073d9` e `ed0e4b2` (registro da aprovação).
- PR, checks e merge real: [PR #26](https://github.com/dfdsn/fastPay/pull/26), checks verdes no commit `ed0e4b2` (backend, frontend, imagens e smoke Compose); merge por Diego em 04/11/2026 (`1bdfa6e`); CI de `develop` run 41768784263 verde.
- Arquivos/migrations/contratos: sem migration; `Production.batch`, `ProductionRules.BATCH_MAX`, `JdbcProductionStore.applied`, `POST /api/v1/production/batch`; frontend `production-page.ts` e `production.service.ts`; especificação §6; decisões T-03; [evidência](evidencias/H19-lote-producao.md).
- Testes: ver a evidência (backend 375 no contêiner Temurin 25 com PostgreSQL real; frontend 171 no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); uso real num tablet de cozinha e homologação de Diego.
- Decisões novas/alteradas: T-03 da H19 proposta (lote só para iniciar e pronto; uma ação por lote; pedido inválido recusa tudo; transação por linha; repetição = "já estava feito"), aprovada por Diego em 04/11/2026 (cartão no thread).
- Bloqueios / quem resolve: nenhum da H19. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: Diego revisa e faz o merge do PR #26; depois do merge, PR de reconciliação.

### H20 — Atendimento responsável ou central

- História e estado: H20, **concluída** no código (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). T-03 da H20 aprovada como proposta em 04/11/2026: Diego delegou a decisão ("pode decidir tbm", thread da H21) e foi adotada a opção recomendada no cartão do thread da H20.
- Data/hora e agente: 04/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Modalidade capturada na abertura: a da versão da configuração gravada na comanda; trocar a da unidade só vale para comandas novas, sem migrar chamados antigos (FR-23, FR-68).
  - Garçom responsável: quem abre assume; o gerente reatribui (os chamados em aberto acompanham); os demais ajudam (FR-23).
  - Central: fila compartilhada, cada chamado assumido por uma pessoa de forma exclusiva; o gerente reatribui e acompanha (FR-23).
  - Fila de prontos e de impossibilidades em `/atendimento` (problemas do consumidor chegam com a H21); entrega conclui o aviso de pronto, leitura não conclui; sem botão "Chamar atendimento" (FR-26, FR-27); som opcional na produção e no atendimento.
  - Validação exigida: dois funcionários assumem ao mesmo tempo, ajuda permitida, reatribuição e troca de modo sem migrar chamadas antigas.
- Critérios faltantes / motivo: nenhum do texto da H20. Fora do escopo: problemas do consumidor (H21), cancelamento que conclui a impossibilidade (H23).
- Branch e commit reais: `feature/H20-atendimento-responsavel-central` (a partir de `develop` `1bdfa6e`); commit `a19f985`.
- PR, checks e merge real: [PR #28](https://github.com/dfdsn/fastPay/pull/28), checks verdes no commit `a19f985` (backend, frontend, imagens e smoke Compose); merge por Diego em 04/11/2026 (`c06b7b8`); CI de `develop` run 41855357662 verde.
- Arquivos/migrations/contratos: `V16__atendimento_responsavel_ou_central.sql`; módulo `attendance`; `Permission.REATRIBUIR_ATENDIMENTO`; `Tabs.reassign` e `PUT /api/v1/tabs/{id}/responsible`; `production.ProductionLineChanged`; `/api/v1/attendance/*`; frontend `attendance/`, `live/chime.ts`; especificação §6; decisões T-03; [evidência](evidencias/H20-atendimento-responsavel-central.md).
- Testes: ver a evidência (backend 384 no contêiner Temurin 25 com PostgreSQL real; frontend 179 no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); teste com dois aparelhos na homologação de Diego.
- Decisões novas/alteradas: T-03 da H20 proposta (permissão de reatribuir só gerente/administrador; ajuda na entrega; sem devolver à central; um aviso por item e comanda; impossibilidade não dispensável; som desligado por padrão; 200 por leitura), aprovada como proposta em 04/11/2026: Diego delegou a decisão ("pode decidir tbm", thread da H21) e foi adotada a opção recomendada no cartão do thread da H20.
- Bloqueios / quem resolve: nenhum da H20. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H20. Próxima candidata elegível: H21 (dependências H15 e H20 concluídas), só quando Diego pedir.

### H21 — Problemas do consumidor e conclusão autorizada

- História e estado: H21, **concluída** no código (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). T-03 da H21 aprovada por Diego em 04/11/2026 (seguir a opção recomendada).
- Data/hora e agente: 04/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Cliente informa problema de um item da própria comanda ou da conta, com motivo; acompanha aberto, em atendimento e tratado, com a resolução (FR-24, UJ-03).
  - Na fila de atendimento com a modalidade da comanda (H20): no garçom responsável, do responsável; na central, exclusivo de quem atende; o gerente reatribui na central.
  - Concluir como tratado com permissão delegável (`CONCLUIR_PROBLEMA`), resolução obrigatória e declaração da correção (nada a corrigir ou já feita); marcar tratado não altera valores e nenhuma correção conclui o problema; sem permissão ou sem a autorização da correção, encaminhar ao gerente (FR-24, CA-14).
  - Problema não tratado bloqueia nova cobrança: contrato `ConsumerIssues.blocksChargeInCurrentUnit` para H28/H30; cobrança existente não é cancelada aqui (FR-24, CA-14).
  - Pós-pagamento: problema permitido enquanto o acesso vale; não mexe em encerramento, pagamento ou saída; nasce encaminhado e só quem autoriza devolução conclui (FR-25).
  - Validação exigida: cliente de outra comanda, tratar sem permissão, cobrança bloqueada pelo contrato, correção sem concluir o chamado e caso pago encaminhado ao gerente.
- Critérios faltantes / motivo: "cobrança em andamento" só pode ser exercitada com a cobrança real (H30); aqui fica provado o contrato que ela vai chamar. O prazo do acesso avulso (FR-11: problema suspende a expiração e a última resolução dá mais 7 dias) é gravado por quem encerra (H28–H32), porque hoje nenhuma comanda encerra; o caso pago foi testado encerrando a comanda direto no banco. Fora do escopo: bloqueio de transferência por problema (H25), limite de atraso de problemas de conta (FR-22) e cancelamento/desconto como correção (H22, H23).
- Branch e commit reais: `feature/H21-problemas-consumidor` (a partir de `develop` `c06b7b8`); commits `af5c476` (história), `29b1414` (teste do caso pago passa a usar o relógio da aplicação: na CI o relógio controlado estava mais de 7 dias à frente do banco), `1fe7f87`/`09c73bc`/`7755e76` (registro das decisões) e `4407626` (merge do `develop` com o PR #29).
- PR, checks e merge real: [PR #30](https://github.com/dfdsn/fastPay/pull/30), checks verdes no commit `4407626` (backend, frontend, imagens e smoke Compose); merge por Diego em 04/11/2026 (`157d591`); CI de `develop` run 41871502419 verde.
- Arquivos/migrations/contratos: `V17__problemas_do_consumidor.sql`; `attendance.ConsumerIssues`, `attendance.domain.IssueRules`, `JdbcIssueStore`, `GuestIssueController`, `/api/v1/attendance/issues/*`; `tabs.GuestCookie`, `GuestAccess.inTab`; `Orders.itemsOfTabInCurrentUnit`; `sync.Topic.PROBLEMA`; frontend `guest/guest-issues.ts`, `attendance/issues-panel.ts`; especificação §6; decisões T-03; [evidência](evidencias/H21-problemas-consumidor.md).
- Testes: ver a evidência (backend 397 no contêiner Temurin 25 com PostgreSQL real; frontend 185 no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); teste com celular real do cliente na homologação de Diego.
- Decisões novas/alteradas: T-03 da H21 proposta (textos 5–300; um aberto por item e um da conta; itens sem valores; quem atende e quem conclui; resolução visível ao cliente; caso pago só gerente; equipe não abre em nome do cliente; 200 por leitura), aprovada por Diego em 04/11/2026. Depende da T-03 da H20 só na reatribuição (aprovada por Diego em 04/11/2026).
- Bloqueios / quem resolve: nenhum da H21. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H21. Próxima candidata elegível: H22 (dependências H14 e H16 concluídas; gate T-03 monetários), só quando Diego pedir.

### H22 — Composição, serviço e descontos exatos

- História e estado: H22, **concluída** no código (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). T-03 da H22 aprovada como proposta em 04/11/2026 (Diego delegou a decisão; opção recomendada).
- Data/hora e agente: 04/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - C/D/K/S e total com BigDecimal e HALF_UP em 2 casas, D arredondado antes da base do serviço, base antes/depois do desconto e couvert na base só se configurado (PRD §10.2, FR-28, FR-68, especificação §7); total nunca negativo.
  - Cliente retira ou devolve o serviço sem autorização, enquanto a comanda está aberta (FR-28); a equipe também, a pedido dele.
  - Desconto um por comanda, em reais ou percentual sobre o consumo (nunca sobre o couvert), com motivo e autoria, formato aceito pela configuração vigente e limite da pessoa (FR-30, P-17); conceder de novo substitui; retirar com motivo.
  - Redução do consumo limita o desconto fixo ao consumo e, se o percentual efetivo passa da autoridade de quem concedeu, marca revisão e bloqueia a cobrança até alguém com limite revisar, trocar ou retirar, sem impedir correção (FR-68, D-09); contratos `Bills.snapshotInCurrentUnit` e `Bills.blocksChargeInCurrentUnit` para H28/H30.
  - Snapshot: serviço e couvert automático da versão capturada na abertura; desconto guarda consumo, valor e limite da concessão.
  - Validação exigida: tabela de bases do serviço, centavos, retirada, desconto 100%, overflow/limite, redução pós-concessão e autorização no backend.
- Critérios faltantes / motivo: a redução do consumo foi exercitada direto no banco, porque o cancelamento é da H23 (e a transferência da H25); "em fechamento" e "cobrança existente" passam a recusar mudanças quando existirem (H28, H30). Couvert manual, dispensa e contestação são da H26.
- Branch e commit reais: `feature/H22-composicao-servico-descontos` (a partir de `develop` `7fc6aaa`); commit `7c3f49f`.
- PR, checks e merge real: [PR #32](https://github.com/dfdsn/fastPay/pull/32), checks verdes no commit `7c3f49f` (backend, frontend, imagens e smoke Compose); merge por Diego em 04/11/2026 (`2da7c4a`); CI de `develop` run 41884465186 verde.
- Arquivos/migrations/contratos: `V18__conta_desconto_servico.sql`; módulo `bills` (`Bills`, `domain.BillRules`, `JdbcBillStore`, `BillController`, `GuestBillController`); `Orders.chargedLinesOfTabInCurrentUnit`; `Tabs.forBillInCurrentUnit`; `sync.Topic.CONTA`; frontend `bills/bill-panel.ts`, `guest/guest-bill.ts`; especificação §6; decisões T-03; [evidência](evidencias/H22-composicao-servico-descontos.md).
- Testes: ver a evidência (backend 439 no contêiner Temurin 25 com PostgreSQL real; frontend 192 no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); celular real do cliente na homologação de Diego.
- Decisões novas/alteradas: T-03 da H22 proposta (formatos e limites de valor, motivo 5–300, formatos pela configuração vigente, substituição com desconto esperado, quem retira e quem revisa, só fixo entra em revisão, serviço pelo cliente ou pela equipe, couvert automático só, o que o cliente vê), aprovada como proposta em 04/11/2026 (Diego delegou: "pode decidir").
- Bloqueios / quem resolve: nenhum da H22. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H22. Próxima candidata elegível: H23 (dependências H18, H21 e H22 concluídas), só quando Diego pedir.

### H23 — Cancelar quantidade e alertar produção

- História e estado: H23, **concluída** (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). T-03 da H23 aprovada por Diego em 06/11/2026 ("Pode seguir com o T-03 como sugerido").
- Data/hora e agente: 04/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Quem tem `CANCELAR_ITEM` cancela unidades inteiras, parcial ou total, em qualquer etapa, com motivo (FR-20, CA-04); original, cancelado e restante aparecem na comanda e na produção.
  - Antes do preparo a fila só diminui; em preparo ou pronto a produção recebe o aviso e dá ciência, sem que a correção da conta espere (CA-09); cancelamento total antes da entrega encerra a linha e resolve a impossibilidade e os avisos de atendimento (FR-21); entregue continua no histórico e só a conta é corrigida.
  - Nada é apagado: linha enviada, alocação (zerada), histórico da produção e fato do cancelamento ficam; comanda encerrada (paga) recusa e orienta a devolução.
  - Cancelar não conclui problema do consumidor (FR-20).
  - Validação exigida: duas correções concorrentes, quantidade inválida, antes/durante/depois do preparo, ciência repetida, desconto em revisão (teste da H22 agora com o cancelamento real) e pagamento existente (comanda encerrada).
  - Pendências de outras histórias fechadas aqui: o lote da H19 com linha cancelada (falha `ETAPA_INVALIDA` sem impedir as demais) e o aviso de impossibilidade da H20 terminando pelo cancelamento.
- Critérios faltantes / motivo: "pagamento existente" foi exercitado com a comanda encerrada direto no banco, porque o pagamento é da H30; "em fechamento" (H28) e cobrança existente (H30) devem recusar o cancelamento quando existirem. A devolução em si é da história de devoluções.
- Branch e commit reais: `feature/H23-cancelar-quantidade` (a partir de `develop` `585f2c1`, com `develop` `68d672c` mesclada depois do PR #34); commits no PR.
- PR, checks e merge real: [PR #35](https://github.com/dfdsn/fastPay/pull/35), checks verdes no commit `0c1c5d5` (backend, frontend, imagens e smoke Compose); merge por Diego em 06/11/2026 (`9ff79c1`); CI de `develop` run 42268110634 verde.
- Arquivos/migrations/contratos: `V19__cancelamento_de_itens.sql`; `production.Cancellations`, `JdbcCancellationStore`, `CancellationController`, `ProductionRules.cancel`; `Orders.cancelTargetInCurrentUnit`/`cancelInCurrentUnit`; `ProductionLineChanged.CANCELADA` e `attendance.ProductionCalls`; frontend `orders/tab-orders-page.ts`, `production/production-page.ts`; especificação §6; decisões T-03; [evidência](evidencias/H23-cancelamento-quantidade.md).
- Testes: ver a evidência (backend 444 no contêiner Temurin 25 com PostgreSQL real; frontend 196 no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); celular e tela da cozinha reais na homologação de Diego.
- Decisões novas/alteradas: T-03 da H23 proposta (quem cancela, motivo 5–300, ciência só em preparo/pronto com setor e por qualquer pessoa da produção, quantidade vista na tela contra correções simultâneas, cancelamento total encerra a linha, item ainda não recebido recusado, comanda encerrada orienta devolução, problema não é concluído, lista de ciência até 200 com som), aprovada por Diego em 06/11/2026 ("Pode seguir com o T-03 como sugerido").
- Bloqueios / quem resolve: nenhum da H23. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H23. Próxima candidata elegível: H24 (desfazer entrega; dependências H18 e H23 concluídas), só quando Diego pedir.

### H24 — Desfazer entrega com histórico

- História e estado: H24, **concluída** (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). T-03 da H24 aprovada por Diego em 06/11/2026 (cartão de decisão no thread da H24, "Aprovar como proposto").
- Data/hora e agente: 06/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Gerente, administrador ou garçom com a delegação `DESFAZER_ENTREGA` volta a linha entregue para pronta, com motivo, quando todas as comandas com unidades ativas dela estão abertas (FR-70, D-07, CA-04).
  - A linha volta às entregas com aviso novo de item pronto; o histórico guarda a entrega e o desfazer, que invalida a amostra da entrega errada sem apagar nada; a nova entrega válida redefine o tempo (FR-75).
  - Com alguma comanda encerrada (paga) não se desfaz: registra-se ocorrência no histórico da linha, sem reabrir, sem mexer na conta e sem devolução automática.
  - Validação exigida: destinos múltiplos com um fechado, corrida com o fechamento (trava da comanda), permissão revogada e nova entrega substituindo a amostra antiga.
- Critérios faltantes / motivo: destinos múltiplos foram montados dividindo a alocação direto no banco (a transferência é da H25) e a comanda paga encerrando-a no banco (fechamento e pagamento são da H28/H30); "em fechamento" (H28) e cobrança existente (H30) devem impedir desfazer quando existirem. A métrica que usa a amostra válida é da H43.
- Branch e commit reais: `feature/H24-desfazer-entrega` (a partir de `develop` `9ff79c1`); commits no PR.
- PR, checks e merge real: [PR #37](https://github.com/dfdsn/fastPay/pull/37), checks verdes nos commits `f424bbb` e `0daec9b` (backend, frontend, imagens e smoke Compose); `develop` mesclada na branch (`dbd3023`, depois do PR #36); merge por Diego em 06/11/2026 (`30706e9`); CI de `develop` run 42283001366 verde.
- Arquivos/migrations/contratos: `V20__desfazer_entrega.sql`; `production.DeliveryCorrections`, `DeliveryCorrectionController`, `ProductionRules.undoDelivery`, `JdbcProductionStore`; `ProductionLineChanged.ENTREGA_DESFEITA` e `attendance.ProductionCalls`; `Tabs.Label.closed` e `Production.Destination.closed`; frontend `production/deliveries-page.ts`; especificação §6; decisões T-03; [evidência](evidencias/H24-desfazer-entrega.md).
- Testes: ver a evidência (backend 449 no contêiner Temurin 25 com PostgreSQL real; frontend 199 no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); celular real na homologação de Diego.
- Decisões novas/alteradas: T-03 da H24 proposta (quem desfaz, motivo 5–300, lista das 50 entregas mais recentes, sem prazo enquanto as comandas estão abertas, aviso novo de item pronto, ocorrência só com comanda encerrada e sem devolução automática, tudo cancelado não desfaz, versão lida contra concorrência), aprovada por Diego em 06/11/2026 (cartão de decisão no thread da H24, "Aprovar como proposto").
- Bloqueios / quem resolve: nenhum da H24. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum na H24. Próxima candidata elegível: H25 (transferir unidades; dependências H21–H24 concluídas, gate P-10), só quando Diego pedir.

### H25 — Transferir unidades sem duplicar produção

- História e estado: H25, **concluída** (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). Gate P-10 já resolvido (D-05, D-08–D-12). T-03 da H25 proposta, aguardando Diego (cartão de decisão no thread da H25).
- Data/hora e agente: 06/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Quem tem `TRANSFERIR_UNIDADES` transfere unidades inteiras, parte ou todas, de um item entre comandas abertas da mesma unidade, com motivo, numa transação só (FR-17, RN-01, CA-10, D-05).
  - Linha enviada, preço do envio, observação, produção e etapas preservados; só as alocações mudam; a versão da linha sobe e a entrega com os destinos de antes é recusada; as duas contas mudam no mesmo commit.
  - Problema do item bloqueia o item; problema da conta bloqueia entradas e saídas da comanda; desconto reavaliado nas duas contas (revisão bloqueia só a cobrança).
  - Validação exigida: rollback entre contas, lock em ordem, divisão de 3 unidades em 2 + 1 com produção única, tentativa fora da unidade, linha entregue e conflito de destinos na entrega.
  - Pendência de outras histórias fechada aqui: o cancelamento (H23) passa a usar as unidades da própria comanda, e itens recebidos por transferência aparecem e podem ser corrigidos na comanda de destino.
- Critérios faltantes / motivo: comandas encerradas foram simuladas encerrando-as no banco (fechamento e pagamento são da H28/H30); "em fechamento" (H28) e cobrança existente (H30) devem recusar a transferência quando existirem. O ranking sem duplicar (CA-10) é da H43; aqui fica garantido que a linha e a produção continuam uma só.
- Branch e commit reais: `feature/H25-transferir-unidades` (a partir de `develop` `ef8e519`); commits no PR.
- PR, checks e merge real: [PR #39](https://github.com/dfdsn/fastPay/pull/39), checks verdes no commit `be863e9` (backend, frontend, imagens e smoke Compose); merge por Diego em 06/11/2026 (`4bb791f`); CI de `develop` run 42311207147 verde.
- Arquivos/migrations/contratos: `V21__transferencia_de_unidades.sql`; `production.Transfers`, `production.TransferGuard`, `TransferController`, `JdbcTransferStore`, `JdbcProductionStore.transfer`; `Orders.transferInCurrentUnit`, `Orders.receivedOfTab`, `SentLine.inTabQuantity`/`transferredQuantity`; `attendance.IssueTransferGuard` e `ProductionCalls` (`ProductionLineChanged.TRANSFERIDA`); frontend `orders/tab-orders-page.ts`; especificação §6; decisões T-03; [evidência](evidencias/H25-transferir-unidades.md).
- Testes: ver a evidência (backend 454 no contêiner Temurin 25 com PostgreSQL real; frontend 201 no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); celular real na homologação de Diego.
- Decisões novas/alteradas: T-03 da H25 proposta (quem transfere, motivo 5–300, destino entre as comandas abertas, qualquer etapa inclusive entregue, bloqueio por problema do item e da conta, desconto reavaliado nas duas, avisos seguindo as unidades, trava em ordem de id, sem "desfazer"), aguardando Diego.
- Bloqueios / quem resolve: Diego responde a T-03 da H25. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: registrar a resposta de Diego à T-03 da H25. Próxima candidata elegível: H26 (continuação de visita e couvert; dependências H15, H22 e H23 concluídas), só quando Diego pedir.

### H26 — Continuação de visita e ajustes de couvert

- História e estado: H26, **concluída** (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). Sem gate; dependências H15, H22 e H23 concluídas. T-03 da H26 proposta, aguardando Diego (cartão de decisão no thread da H26).
- Data/hora e agente: 07/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Quem tem `VINCULAR_CONTINUACAO_VISITA` vincula a comanda nova à visita da anterior do mesmo consumidor, escolhida numa lista por hora de abertura e com a permanência confirmada presencialmente; o sistema nunca vincula nem sugere pelo nome (FR-12). Vínculo auditado, único por comanda.
  - Couvert automático capturado na abertura (valor da versão) e manual na inclusão (valor vigente); um válido por comanda e por visita: não se repete na continuação (FR-29, FR-68, CA-13).
  - Cancelar ou devolver por indevido/isenção mantém a dispensa na visita; duplicidade preserva o válido original; correção exige inclusão explícita do valor correto, sem recobrança automática (FR-12, D-12).
  - Virada do dia e saída automática não encerram a visita; a saída validada encerra a continuidade (contrato para a H32).
  - Contestação do couvert pelo cliente (problema da conta marcado) e cancelamento pelo autorizado com motivo (FR-29).
  - Validação exigida: virada do dia, segunda comanda, nomes iguais, devolução com motivo distinto simulada pelo contrato da H35 e ausência de recobrança implícita.
- Critérios faltantes / motivo: saída validada (H32) e devolução (H35) exercitadas pelos contratos que essas histórias vão chamar; duas cobranças válidas na mesma visita montadas no banco (o caso real é a comanda paga antes do vínculo, H30). Comanda encerrada como anterior só existirá com a H28/H29 (lista e vínculo já aceitam). "Em fechamento" (H28) e cobrança existente (H30) devem fazer couvert e vínculo recusarem quando existirem.
- Branch e commit reais: `feature/H26-continuacao-visita-couvert` (a partir de `develop` `d364281`); commit `405344f`.
- PR, checks e merge real: [PR #41](https://github.com/dfdsn/fastPay/pull/41), checks verdes no commit `405344f` (backend, frontend, imagens e smoke Compose); merge por Diego em 07/11/2026 (`9774f4f`); CI de `develop` run 42393012742 verde.
- Arquivos/migrations/contratos: `V22__continuacao_de_visita_e_couvert.sql`; `tabs.Tabs.linkVisit`/`continuationCandidates`/`visitInCurrentUnit`/`endVisitByValidatedExitInCurrentUnit`, eventos `tabs.TabOpened` e `tabs.VisitLinked`; `bills.Bills` (couvert e `recordCouvertRefundInCurrentUnit`), `bills.CouvertCharges`, `bills.domain.CouvertRules`; `attendance.ConsumerIssues.report(…, aboutCouvert, …)`; frontend `tabs/tabs-page.ts`, `bills/bill-panel.ts`, `guest/guest-bill.ts`, `guest/guest-issues.ts`, `attendance/issues-panel.ts`; especificação §6; decisões T-03; [evidência](evidencias/H26-continuacao-visita-couvert.md).
- Testes: ver a evidência (backend 478 no contêiner Temurin 25 com PostgreSQL real; frontend 208 no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); celular real na homologação de Diego.
- Decisões novas/alteradas: T-03 da H26 proposta (quem vincula e como escolhe, prazo de 24 h, vínculo único sem desfazer, fim da visita, couvert no vínculo, inclusão manual, cancelamento com motivo, inclusão de correção, contestação pelo problema da conta, contrato de devolução), aguardando Diego.
- Bloqueios / quem resolve: Diego responde a T-03 da H26 (e a da H25). H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: registrar a resposta de Diego à T-03 da H26. H27 depende do gate P-13 (aberto); a menor história elegível sem gate é a H28 (dependências H21, H22, H25 e H26 concluídas).

### H27 — Google opcional e histórico do consumidor

- História e estado: H27, **aguardando validação** (merge em `develop` verificado, CI de `develop` verde; falta o login com uma conta Google real, que depende do cliente OAuth de teste). Gate P-13 resolvido para identidade (aprovada por Diego em 07/11/2026; parte do PSP fica para a H30). T-03 da H27 aprovada por Diego em 07/11/2026. Dependência H15 concluída.
- Paralelismo (exceção à D-28): em 07/11/2026 Diego perguntou "é possível ir desenvolvendo em paralelo o H27?" com a H28 em andamento em outro thread; tratei como a autorização explícita para trabalhar as duas ao mesmo tempo, cada uma na própria branch. Combinado com o thread da H28: H28 usa a V23 e a H27 a V24; a H28 não mexe em `GuestAccess`, `GuestController`, `SessionExpiryFilter` nem na configuração de segurança. Quem for mergeado depois ajusta a contagem do `MigrationsIntegrationTest` e as linhas do progresso.
- Data/hora e agente: 07/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Login Google opcional do consumidor com escopos mínimos (`openid email`), state, nonce e PKCE de uso único e 10 min; recusa ou falha mantém o avulso (FR-04).
  - Aviso de privacidade antes de criar a conta, com a versão aceita; recusar não guarda nada (P-13).
  - Sessão do consumidor de 7 dias parada e 30 dias no total; tráfego automático não renova (especificação §5).
  - Comanda entra no histórico só com acesso avulso válido no mesmo navegador, login e confirmação, inclusive depois de encerrada enquanto o acesso vale; uma conta por comanda; repetição não duplica (FR-10).
  - Histórico entre lojas sem expor terceiros: a pessoa vê só as próprias comandas; cada loja vê só a marca "cadastrado" (P-13).
  - Conta Google separada da equipe: mesmo e-mail não funde nem passa privilégio; uma sessão é da equipe ou do consumidor (FR-04, P-13).
  - Validação exigida: OAuth com falha/negado, conta Google diferente, login sem grant, associação repetida, privacidade e prazos de sessão.
- Critérios faltantes / motivo: login com uma conta Google real depende do cliente OAuth de teste no Google Cloud (Diego cria; `GOOGLE_CLIENT_ID`/`GOOGLE_CLIENT_SECRET`/`GOOGLE_REDIRECT_URI` só no `.env` local); até lá a troca do código é simulada no teste de API e a conferência do ID token testada com chave própria. Texto do aviso de privacidade é provisório até a validação profissional (P-03/P-08). Exclusão, exportação e retenção da conta são da H47 (P-08). A marca "cadastrado" existe na API da equipe (`GET /api/v1/tabs/{id}/consumer-account`), sem tela da equipe nesta história.
- Branch e commit reais: `feature/H27-google-historico-consumidor` (a partir de `develop` `9774f4f`, com `develop` `85c1c3f` mesclado, que só mudou docs, e depois `develop` `15e90fb` com a H28 e `7494f00` com a reconciliação dela); último commit da história `090387a`.
- PR, checks e merge real: [PR #44](https://github.com/dfdsn/fastPay/pull/44), checks verdes no commit `090387a` (backend, frontend, imagens e smoke Compose); merge por Diego em 07/11/2026 (`ff5fa3d`); CI de `develop` run 42399872363 verde.
- Arquivos/migrations/contratos: `V24__conta_google_e_historico.sql`; `identity.ConsumerSession`, `identity.application.GoogleSignIn`, `identity.infrastructure.GoogleOidcClient`/`GoogleIdTokenVerifier`/`ConsumerProperties`/`JdbcConsumerAccountStore`, `identity.web.ConsumerController`/`ConsumerSessionFilter`, `SessionProfile.CONSUMIDOR`; `tenancy.TenantTransactions.forGoogleSubject`/`asConsumer`/`inEstablishmentAsConsumer`; `tabs.ConsumerHistory`, `tabs.GuestAccess.inTabAsConsumer`, `tabs.web.ConsumerHistoryController`; frontend `consumer/*`, `guest/guest-tab-page.ts`, `guest/guest-tabs-page.ts`; dependência `spring-security-oauth2-jose`; especificação §5; decisões P-13 e T-03; [evidência](evidencias/H27-google-historico-consumidor.md).
- Testes: ver a evidência (backend 500 no contêiner Temurin 25 com PostgreSQL real; frontend 218 no contêiner Node 24.18.0). Depois de mesclar a H28: backend 504 e frontend verde no mesmo ambiente.
- Testes não executados e por quê: login Google real (sem cliente OAuth de teste); `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); celular real na homologação de Diego.
- Decisões novas/alteradas: P-13 aprovada (identidade; PSP para a H30); T-03 da H27 aprovada; exceção à D-28 para H27 em paralelo com a H28.
- Bloqueios / quem resolve: Diego cria o cliente OAuth de teste no Google Cloud para a validação real. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: Diego cria o cliente OAuth de teste no Google Cloud; com ele, validar o login Google real (aceitar, recusar, conta diferente) e então marcar a H27 como concluída. Próxima candidata elegível: H29, só quando Diego pedir.

### H28 — Conferência, bloqueio e reabertura

- História e estado: H28, **concluída** (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). Sem gate; dependências H21, H22, H25 e H26 concluídas. Diego escolheu a H28 em vez da H27 (gate P-13 aberto) e aprovou a T-03 da H28 em 07/11/2026 (cartões de decisão no thread da H28).
- Data/hora e agente: 07/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Conferência exige todas as unidades enviadas entregues ou canceladas e nenhum problema em aberto; aguardando, em preparo, pronto ou impossível impedem (FR-31, CA-08). Desconto em revisão também impede (T-03).
  - O rascunho não bloqueia. Depois do bloqueio ele não é enviado e fica no aparelho até reabrir (FR-31).
  - Iniciar o fechamento trava a comanda e consolida a conta com versão e total (`bill_version`). Um lançamento concorrente entra antes ou é recusado (FR-32, CA-07).
  - O serviço é ajustável na conferência, antes da cobrança, e grava uma nova versão; os itens continuam bloqueados (FR-28, CA-11).
  - Reabrir só com `REABRIR_COMANDA` e motivo, com a configuração capturada preservada (FR-33).
  - Validação exigida: corrida envio × fechamento em paralelo; cancelamento e transferência recusados em fechamento; pronta não entregue; reabertura com o rascunho preservado.
- Critérios faltantes / motivo: "reabrir só após resolução definitiva da tentativa" e "paga não reabre consumo" dependem da cobrança (H30) e do pagamento (H31), que não existem ainda. Ficam como contrato documentado (`Closings.reopen` e `currentVersionInCurrentUnit`) para testar nessas histórias. As corridas de cancelamento e transferência contra o fechamento usam a mesma trava do envio e foram testadas em sequência, não em paralelo.
- Branch e commit reais: `feature/H28-conferencia-bloqueio-reabertura` (a partir de `develop` `9774f4f`); commit `823b858`.
- PR, checks e merge real: [PR #43](https://github.com/dfdsn/fastPay/pull/43), checks verdes no commit `823b858` (backend, frontend, imagens e smoke Compose); merge por Diego em 07/11/2026 (`15e90fb`); CI de `develop` run 42397051924 verde.
- Arquivos/migrations/contratos: `V23__fechamento_e_reabertura.sql`; `bills.Closings` (`/api/v1/tabs/{id}/closing`, `/reopen`, `/api/v1/guest/tabs/{id}/closing`); `tabs.Tabs` (`OrderTarget.EM_FECHAMENTO`, `startClosingInCurrentUnit`, `reopenInCurrentUnit`); `production.Production.pendingOfTabInCurrentUnit`; recusas em `Orders`, `Cancellations`, `Transfers`, `DeliveryCorrections`, `Bills` e `Tabs.linkVisit`; frontend `bills/bill-panel.ts`, `guest/guest-bill.ts`, `tabs/tabs-page.ts`; especificação §6; decisões T-03; [evidência](evidencias/H28-conferencia-bloqueio-reabertura.md).
- Testes: ver a evidência (backend 482 no contêiner Temurin 25 com PostgreSQL real; frontend 211 no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); celular real na homologação de Diego.
- Decisões novas/alteradas: T-03 da H28 aprovada por Diego em 07/11/2026 ("Aprovar como proposto").
- Bloqueios / quem resolve: seguem sem resposta as T-03 da H25 e da H26. H05/H06 seguem aguardando as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: nenhum pendente na H28. Próxima candidata elegível: H29 (gate D-02, resolvida), só quando Diego pedir.

### H29 — Encerramento de conta zerada

- História e estado: H29, **concluída** (critérios atendidos, merge em `develop` verificado, CI de `develop` verde). Gate D-02 resolvido; dependência H28 concluída. Diego pediu "Inicie o próximo desenvolvimento" em 07/11/2026; a H29 é a menor elegível (a H27 segue aguardando validação, com o teste real adiado por Diego).
- Data/hora e agente: 07/11/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - O consumidor encerra a conta zerada elegível sem autorização nem PSP; a equipe também, pelo cliente sem celular (FR-41, CA-20, D-02).
  - O registro é de encerramento sem valor, não de pagamento: nenhuma cobrança, pagamento ou comissão; situação "Encerrada sem valor a pagar".
  - Mantém os requisitos de pendência e produção: item não entregue nem cancelado, problema em aberto e desconto em revisão impedem.
  - Funcionário encerra a comanda abandonada vazia, com motivo e auditoria (FR-42).
  - Acesso avulso por 7 dias depois do encerramento; problema aberto depois suspende e a última resolução reinicia (FR-11).
  - Validação exigida: conta sem pedidos, desconto de 100% com e sem serviço, couvert, problema aberto e ausência de pagamento e comissão.
- Critérios faltantes / motivo: "cobrança incerta" depende da cobrança (H30), que ainda não existe; o contrato fica em `Closings.finish`. "Manter o modo de saída": o encerramento não libera nem valida saída; a H32 decide pelo modo capturado na abertura.
- Branch e commit reais: `feature/H29-encerramento-conta-zerada` (a partir de `develop` `bf915b6`); commit `b80fa22`.
- PR, checks e merge real: [PR #47](https://github.com/dfdsn/fastPay/pull/47), checks verdes no commit `b80fa22` (backend, frontend, imagens e smoke Compose); merge por Diego em 07/11/2026 (`290d964`); CI de `develop` run 42407072475 verde.
- Arquivos/migrations/contratos: `V25__encerramento_sem_valor.sql`; `tabs.Tabs` (`ClosureKind`, `closeInCurrentUnit`, `closureInCurrentUnit`, `refreshAccessAfterClosureInCurrentUnit`); `bills.Closings` (`/closing/without-value`, `/closing/abandon`, `/api/v1/guest/tabs/{id}/closing/without-value`); `attendance.ConsumerIssues` (prazo do acesso depois do encerramento); frontend `bills/bill-panel.ts`, `bills/bills.service.ts`, `guest/guest-bill.ts`; especificação §6; decisões T-03; [evidência](evidencias/H29-encerramento-conta-zerada.md).
- Testes: ver a evidência (backend 509 no contêiner Temurin 25 com PostgreSQL real; frontend 224 no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado); celular real na homologação de Diego.
- Decisões novas/alteradas: T-03 da H29 proposta em 07/11/2026 (cartão no thread da H29), aguardando Diego.
- Bloqueios / quem resolve: resposta de Diego à T-03 da H29; seguem sem resposta as T-03 da H25 e da H26. H05/H06 aguardam as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: registrar a resposta de Diego à T-03 da H29. Próxima candidata: H30 depende de H05/H06 e do gate P-01 (credenciais do Mercado Pago); só quando Diego pedir.

### H38 — Planos e condições com vigência

- História e estado: H38, **aguardando revisão** (PR aberto para `develop`). Dependências H10 e H11 concluídas; sem gate. Diego pediu "Pode seguir com a proxima historia" em 02/12/2026; H30 e as que dependem dela seguem bloqueadas pelo P-01 (Mercado Pago), e a H38 é a menor elegível.
- Data/hora e agente: 02/12/2026, Claude Code (sessão em nuvem, a partir do GitHub).
- Objetivo e critérios atendidos:
  - Planos Inicial R$ 100 + 1%, Pro R$ 200 + 0,6% e Premium R$ 400 + 0,3%, com as mesmas funções (PRD §13.1), na tabela inicial (V26).
  - A plataforma (admin fastPay) gerencia as condições de cada estabelecimento, da tabela ou negociadas com motivo; o dono consulta (FR-49).
  - Histórico e vigência futura: cada condição tem data de início (hoje ou futura, nunca retroativa), uma por data; a agendada pode ser cancelada com motivo antes de começar; vigente e passadas nunca mudam.
  - Alteração da tabela não muda contratos antigos: versões novas da tabela só com início a partir de amanhã, e a condição guarda cópia dos valores.
  - Gerente sem gestão de assinatura: só o administrador do estabelecimento (`VER_CONDICOES_COMERCIAIS`) consulta; gerente, garçom e produção recebem 403.
  - Validação exigida: datas (início hoje/futuro, encerramento no dia anterior ao seguinte, cancelamento só antes do início), comissão original preservada (a condição vigente no dia não muda com condições ou tabelas posteriores) e acesso indevido negado (papéis, outra unidade e RLS).
- Critérios faltantes / motivo: "ciclo" no sentido de competência de mensalidade e comissão gravada por pagamento são da H40 (dependem de H06/P-01); aqui fica o contrato `CommercialConditions.inEffectInCurrentUnit(dia)`, que a H40 chama no início do ciclo e no pagamento. Ativação e exigência de condição antes de ativar são da H39.
- Branch e commit reais: `feature/H38-planos-condicoes` (a partir de `develop` `2d7e5f3`).
- PR, checks e merge real: PR para `develop` aberto em 02/12/2026; merge pendente (Diego).
- Arquivos/migrations/contratos: `V26__planos_e_condicoes_comerciais.sql`; módulo novo `billing` (`CommercialConditions`, `Plan`, `domain.ConditionRules`, `infrastructure.JdbcBillingStore`, `web.BillingController`); `identity.Permission.VER_CONDICOES_COMERCIAIS`; frontend `billing/*` (telas `/admin/planos`, `/admin/estabelecimentos/:id/condicoes`, `/plano`); especificação §6; decisões T-03; [evidência](evidencias/H38-planos-condicoes.md).
- Testes: ver a evidência (backend no contêiner Temurin 25 com PostgreSQL real; frontend no contêiner Node 24.18.0).
- Testes não executados e por quê: `compose-smoke.sh` e imagens (CI do PR); E2E Playwright (não configurado).
- Decisões novas/alteradas: T-03 da H38 aprovada por Diego em 02/12/2026 (cartão no thread "Desenvolver próxima história e CI Docker Hub").
- Bloqueios / quem resolve: revisão e merge do PR por Diego. H05/H06 aguardam as credenciais do Mercado Pago (Diego).
- Próximo passo concreto: Diego revisa e faz o merge; depois, reconciliar o progresso com o hash real. Próxima candidata elegível: H44 (gate P-11 na parte histórica), só quando Diego pedir.

## Registro de release (ainda nenhum)

Tag/imagens/digests; histórias incluídas; migrations; restore/backup; validação Diego; autorização deploy; ambiente/data; smoke; rollback compatível; resultado. Merge main não substitui autorização de publicação.

## Histórico documental

06/10/2026: consolidados PRD3.0, especificação, decisões, instruções dos agentes e54 histórias. Verificação desta entrega é documental (links/IDs/dependências/conflitos textuais), não teste funcional nem parecer externo. Persistem gates do PSP, políticas de identidade/privacidade e configurações produtivas.

07/10/2026: H01 implementada por Claude Code e repositório Git local iniciado (sem remoto e, como corrigido em 08/10/2026, sem commit até o desbloqueio do GPG). Detalhes no registro de execução da H01.

08/10/2026: H02 implementada por Claude Code; commits criados após desbloqueio do GPG; remoto informado por Diego. Detalhes no registro da H02.
