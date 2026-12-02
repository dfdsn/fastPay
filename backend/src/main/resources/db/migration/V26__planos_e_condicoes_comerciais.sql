-- H38: planos e condições comerciais com vigência (FR-49, FR-50, FR-53; T-03 da H38 aprovada por Diego em
-- 02/12/2026).
--   * plan_version é a tabela de planos da plataforma (global). Cada versão de um plano tem mensalidade, comissão
--     integrada e a data em que passa a valer (dia no fuso da plataforma). Vale a versão não cancelada de maior
--     data já iniciada. O admin fastPay publica versões só com data futura e cancela uma versão que ainda não
--     começou; a vigente e as passadas nunca mudam. As três versões iniciais do PRD §13.1 entram aqui.
--   * establishment_contract é a condição comercial da unidade: plano, mensalidade e comissão COPIADOS na
--     gravação (da tabela vigente na data de início ou negociados, com motivo). Mudar a tabela depois não altera
--     condição já gravada. Vale a condição não cancelada de maior data de início já iniciada; uma por data.
--     Só se cancela uma condição que ainda não começou, com motivo; nunca se edita ou apaga. A H40 usa a
--     condição vigente no início do ciclo (mensalidade) e no pagamento (comissão), sem recalcular nada antigo.
--   * As datas (hoje ou futura, cancelamento antes do início) são conferidas na aplicação com o relógio dela;
--     o banco garante quem grava (admin fastPay, em nome próprio) e o que nunca muda.
--   * Leitura: o admin fastPay lê tudo; na unidade do contexto, a condição da própria unidade (a aplicação só a
--     mostra a quem tem VER_CONDICOES_COMERCIAIS, o administrador do estabelecimento). A tabela de planos não é
--     lida pela loja.

CREATE TABLE plan_version (
    id                 uuid          PRIMARY KEY,
    plan               text          NOT NULL CHECK (plan IN ('INICIAL', 'PRO', 'PREMIUM')),
    monthly_fee        numeric(7, 2) NOT NULL CHECK (monthly_fee BETWEEN 0 AND 99999.99),
    commission_percent numeric(6, 4) NOT NULL CHECK (commission_percent BETWEEN 0 AND 5),
    effective_from     date          NOT NULL,
    created_by         uuid          REFERENCES user_identity (id),
    created_at         timestamptz   NOT NULL,
    canceled_at        timestamptz,
    canceled_by        uuid          REFERENCES user_identity (id),
    cancel_reason      text          CHECK (char_length(btrim(cancel_reason)) BETWEEN 5 AND 300),
    CHECK ((canceled_at IS NULL) = (canceled_by IS NULL)),
    CHECK ((canceled_at IS NULL) = (cancel_reason IS NULL)),
    -- Versão inicial (created_by nulo) não se cancela.
    CHECK (created_by IS NOT NULL OR canceled_at IS NULL)
);

CREATE UNIQUE INDEX plan_version_active_uq ON plan_version (plan, effective_from) WHERE canceled_at IS NULL;

-- Tabela inicial do PRD §13.1, válida desde antes de qualquer unidade (antes de ligar o RLS).
INSERT INTO plan_version (id, plan, monthly_fee, commission_percent, effective_from, created_at) VALUES
    ('6a1d0e1c-38a0-4c1e-9f00-000000000001', 'INICIAL', 100.00, 1.0000, DATE '2026-01-01', now()),
    ('6a1d0e1c-38a0-4c1e-9f00-000000000002', 'PRO', 200.00, 0.6000, DATE '2026-01-01', now()),
    ('6a1d0e1c-38a0-4c1e-9f00-000000000003', 'PREMIUM', 400.00, 0.3000, DATE '2026-01-01', now());

ALTER TABLE plan_version ENABLE ROW LEVEL SECURITY;
ALTER TABLE plan_version FORCE ROW LEVEL SECURITY;

CREATE POLICY plan_version_platform_admin_read ON plan_version
    FOR SELECT TO ${app_role}
    USING (current_platform_admin());

CREATE POLICY plan_version_platform_admin_insert ON plan_version
    FOR INSERT TO ${app_role}
    WITH CHECK (current_platform_admin() AND created_by = current_identity_id() AND canceled_at IS NULL);

CREATE POLICY plan_version_platform_admin_cancel ON plan_version
    FOR UPDATE TO ${app_role}
    USING (current_platform_admin() AND canceled_at IS NULL AND created_by IS NOT NULL)
    WITH CHECK (current_platform_admin() AND canceled_by = current_identity_id());

GRANT SELECT, INSERT ON plan_version TO ${app_role};
GRANT UPDATE (canceled_at, canceled_by, cancel_reason) ON plan_version TO ${app_role};

CREATE TABLE establishment_contract (
    id                 uuid          PRIMARY KEY,
    establishment_id   uuid          NOT NULL REFERENCES establishment (id),
    plan               text          NOT NULL CHECK (plan IN ('INICIAL', 'PRO', 'PREMIUM')),
    -- Versão da tabela vigente na data de início, de onde vieram os valores (ou que foi negociada).
    plan_version_id    uuid          NOT NULL REFERENCES plan_version (id),
    monthly_fee        numeric(7, 2) NOT NULL CHECK (monthly_fee BETWEEN 0 AND 99999.99),
    commission_percent numeric(6, 4) NOT NULL CHECK (commission_percent BETWEEN 0 AND 5),
    negotiated         boolean       NOT NULL,
    -- Motivo interno da negociação: obrigatório só quando negociada; o dono não vê.
    reason             text          CHECK (char_length(btrim(reason)) BETWEEN 5 AND 300),
    effective_from     date          NOT NULL,
    created_by         uuid          NOT NULL REFERENCES user_identity (id),
    created_at         timestamptz   NOT NULL,
    canceled_at        timestamptz,
    canceled_by        uuid          REFERENCES user_identity (id),
    cancel_reason      text          CHECK (char_length(btrim(cancel_reason)) BETWEEN 5 AND 300),
    UNIQUE (establishment_id, id),
    CHECK (negotiated = (reason IS NOT NULL)),
    CHECK ((canceled_at IS NULL) = (canceled_by IS NULL)),
    CHECK ((canceled_at IS NULL) = (cancel_reason IS NULL))
);

CREATE UNIQUE INDEX establishment_contract_active_uq ON establishment_contract (establishment_id, effective_from)
    WHERE canceled_at IS NULL;

ALTER TABLE establishment_contract ENABLE ROW LEVEL SECURITY;
ALTER TABLE establishment_contract FORCE ROW LEVEL SECURITY;

CREATE POLICY establishment_contract_runtime_read ON establishment_contract
    FOR SELECT TO ${app_role}
    USING (establishment_id = current_establishment_id() OR current_platform_admin());

CREATE POLICY establishment_contract_platform_admin_insert ON establishment_contract
    FOR INSERT TO ${app_role}
    WITH CHECK (current_platform_admin() AND establishment_id = current_establishment_id()
                AND created_by = current_identity_id() AND canceled_at IS NULL);

CREATE POLICY establishment_contract_platform_admin_cancel ON establishment_contract
    FOR UPDATE TO ${app_role}
    USING (current_platform_admin() AND establishment_id = current_establishment_id() AND canceled_at IS NULL)
    WITH CHECK (current_platform_admin() AND establishment_id = current_establishment_id()
                AND canceled_by = current_identity_id());

GRANT SELECT, INSERT ON establishment_contract TO ${app_role};
GRANT UPDATE (canceled_at, canceled_by, cancel_reason) ON establishment_contract TO ${app_role};
