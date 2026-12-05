# Plano de Implementação: Serviço de Batch para Analytics

Este plano descreve a implementação do serviço de batch para analytics do Dashboard Executivo.

---

## Serviço de Batch para Analytics (`orionpay-analytics-batch`)

Este será um novo projeto/módulo Spring Boot. Ele terá acesso de leitura ao banco de dados transacional e acesso de escrita ao schema de analytics.

### 1. Setup do Projeto
- [ ] Criar um novo projeto Spring Boot (`orionpay-analytics-batch`).
- [ ] Adicionar dependências: `Spring Web`, `Spring Data JPA`, `PostgreSQL Driver`.
- [ ] Configurar as fontes de dados (DataSource) para se conectar ao banco de dados de produção.

### 2. Camada de Banco de Dados
- [ ] **DDL**: Criar o schema `analytics`.
- [ ] **DDL**: Definir e criar a tabela de agregação `analytics.daily_kpi_summary`.
    - **Colunas Sugeridas**: `summary_date` (DATE, PK), `total_volume` (DECIMAL), `transaction_count` (INT), `approved_transaction_count` (INT), `chargeback_count` (INT), `active_merchants_count` (INT), `payment_methods_volume` (JSONB), `top_merchants_by_volume` (JSONB).

### 3. Lógica de Processamento (ETL)
- [ ] Criar uma classe `@Service` com um método agendado (`@Scheduled`).
    - Exemplo: `@Scheduled(cron = "0 0 1 * * ?")` para rodar todo dia à 1h da manhã.
- [ ] **Extração (Extract)**: O job irá executar queries SQL otimizadas diretamente no banco de dados transacional (`core.transaction`, `core.merchant`, etc.) para calcular os KPIs do dia anterior (D-1).
- [ ] **Transformação (Transform)**: Os dados brutos serão agregados em memória para montar os objetos JSON para as colunas `payment_methods_volume` e `top_merchants_by_volume`.
- [ ] **Carregamento (Load)**: O job usará um comando `INSERT ... ON CONFLICT (summary_date) DO UPDATE ...` (UPSERT) para inserir ou atualizar o registro do dia na tabela `analytics.daily_kpi_summary`. Isso torna o job re-executável e idempotente.
