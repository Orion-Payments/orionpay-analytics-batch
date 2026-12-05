-- =====================================================================
--  DDL para o Schema de Analytics e Tabela de Agregação Diária
-- =====================================================================
--
--  Este script cria a estrutura necessária para o serviço de batch
--  armazenar os dados pré-calculados que alimentarão o Dashboard Executivo.
--
-- =====================================================================

-- 1. Criação do Schema de Analytics (se ainda não existir)
CREATE SCHEMA IF NOT EXISTS analytics;

-- 2. Criação da Tabela de Agregação Diária de KPIs
CREATE TABLE IF NOT EXISTS analytics.daily_kpi_summary (
    -- Chave e Dimensão Principal
    summary_date DATE NOT NULL PRIMARY KEY,

    -- KPIs de Volume e Transações
    total_volume DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    total_transaction_count INT NOT NULL DEFAULT 0,
    approved_transaction_count INT NOT NULL DEFAULT 0,

    -- KPIs de Receita e Risco
    total_mdr_fee DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    chargeback_count INT NOT NULL DEFAULT 0,
    chargeback_volume DECIMAL(19, 2) NOT NULL DEFAULT 0.00,

    -- KPIs de Lojistas
    active_merchants_count INT NOT NULL DEFAULT 0,

    -- Dados Agregados para Gráficos (formato JSON)
    payment_methods_volume JSONB,
    top_merchants_by_volume JSONB,

    -- Metadados de Controle do Batch
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Adiciona comentários para clareza das colunas
COMMENT ON TABLE analytics.daily_kpi_summary IS 'Tabela de agregação diária com os principais KPIs da plataforma para alimentar dashboards.';
COMMENT ON COLUMN analytics.daily_kpi_summary.summary_date IS 'Data (dia) a que este resumo de KPIs se refere. Chave primária da tabela.';
COMMENT ON COLUMN analytics.daily_kpi_summary.total_volume IS 'Volume Total de Pagamentos (TPV) transacionado no dia, em BRL.';
COMMENT ON COLUMN analytics.daily_kpi_summary.total_transaction_count IS 'Número total de transações processadas (aprovadas, negadas, etc).';
COMMENT ON COLUMN analytics.daily_kpi_summary.approved_transaction_count IS 'Número de transações que foram aprovadas com sucesso.';
COMMENT ON COLUMN analytics.daily_kpi_summary.total_mdr_fee IS 'Receita bruta total gerada a partir das taxas de MDR (Merchant Discount Rate) no dia.';
COMMENT ON COLUMN analytics.daily_kpi_summary.chargeback_count IS 'Número de novos chargebacks iniciados no dia.';
COMMENT ON COLUMN analytics.daily_kpi_summary.chargeback_volume IS 'Volume financeiro total dos novos chargebacks iniciados no dia.';
COMMENT ON COLUMN analytics.daily_kpi_summary.active_merchants_count IS 'Número de lojistas únicos que tiveram pelo menos uma transação no dia.';
COMMENT ON COLUMN analytics.daily_kpi_summary.payment_methods_volume IS 'Objeto JSON com o volume agregado por método de pagamento. Ex: {"PIX": 1200.50, "CREDIT_CARD": 800.00}';
COMMENT ON COLUMN analytics.daily_kpi_summary.top_merchants_by_volume IS 'Array JSON com os top 5 lojistas por volume. Ex: [{"merchantId": "...", "companyName": "...", "volume": 12345.67}]';
COMMENT ON COLUMN analytics.daily_kpi_summary.updated_at IS 'Timestamp da última atualização do registro pelo serviço de batch.';

-- Cria um índice no campo de data para otimizar buscas por range
CREATE INDEX IF NOT EXISTS idx_daily_kpi_summary_date ON analytics.daily_kpi_summary(summary_date);
