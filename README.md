# 🚀 orionpay-analytics-batch

Este projeto é um serviço de processamento em lote (batch) responsável por extrair, transformar e carregar dados transacionais da plataforma OrionPay para um schema de analytics. O objetivo principal é pré-agregar Key Performance Indicators (KPIs) diários que serão consumidos por um Dashboard Executivo.

## 🎯 Objetivo

O `orionpay-analytics-batch` atua como um componente ETL (Extract, Transform, Load) que:
1.  **Extrai** dados brutos de transações, lojistas e chargebacks do banco de dados transacional (`core` schema).
2.  **Transforma** esses dados, calculando e agregando KPIs diários, como volume total, contagem de transações, MDR, volume por método de pagamento e top lojistas.
3.  **Carrega** os resultados agregados em uma tabela dedicada no schema de analytics (`analytics.daily_kpi_summary`), otimizada para consultas de dashboard.

## 🏗️ Arquitetura

O projeto segue os princípios da **Arquitetura Hexagonal (Ports & Adapters)** e **Domain-Driven Design (DDD)**, garantindo uma clara separação de responsabilidades e facilitando a manutenção e evolução.

### Destaques Arquiteturais:

*   **Domínio Puro:** A camada de domínio (`domain/model`) contém apenas classes Java puras (Records), sem dependências de frameworks, representando o coração do negócio.
*   **Portas de Saída (Outbound Ports):** Interfaces no domínio (`domain/repository`) que definem o contrato para acesso a dados externos (banco de dados transacional e de analytics).
*   **Adaptadores de Persistência:** Implementações na camada de infraestrutura (`infrastructure/persistence/adapter`) que concretizam as portas de saída. Eles utilizam `JdbcTemplate` para acesso ao banco transacional e Spring Data JPA para o banco de analytics.
*   **Configuração Multi-DataSource:** A aplicação se conecta a dois bancos de dados distintos:
    *   Um **DataSource primário** (configurado em `spring.datasource`) para o schema `analytics`, gerenciado pelo Spring Data JPA para escrita dos KPIs agregados.
    *   Um **DataSource secundário** (configurado em `transactional-datasource`) para o schema `core` (transacional), utilizado pelo `JdbcTemplate` para leitura dos dados brutos.
*   **Processamento Agendado:** O job de ETL é executado em um agendamento configurável via cron (`@Scheduled`).

## ⚙️ Tecnologias Utilizadas

*   **Java 21**
*   **Spring Boot 3.x**
*   **Spring Data JPA**
*   **JdbcTemplate**
*   **PostgreSQL Driver**
*   **MapStruct** (para mapeamento entre entidades e modelos de domínio)
*   **HikariCP** (pool de conexões)
*   **Hypersistence Utils** (para mapeamento de tipos JSONB no JPA)

## 🚀 Como Começar

### Pré-requisitos

*   Java Development Kit (JDK) 21
*   Apache Maven
*   PostgreSQL (com os schemas `core` e `analytics` configurados)

### Configuração do Banco de Dados

Certifique-se de que seus bancos de dados PostgreSQL estejam configurados e acessíveis.

1.  **Schema `analytics`**:
    *   Crie o schema `analytics` e a tabela `daily_kpi_summary` usando o script `analytics_schema.sql` localizado na raiz do projeto.
2.  **Schema `core`**:
    *   Este é o banco de dados transacional. O DDL para as tabelas `core.transaction`, `core.merchant`, `ops.settlement_entry` e `core.terminal` deve estar configurado em seu ambiente.

### Configuração da Aplicação

Edite o arquivo `src/main/resources/application.yaml` com as credenciais e URLs corretas dos seus bancos de dados:

```yaml
# Configuração do Servidor
server:
  port: 8099 # Porta em que a aplicação será executada

# Configurações da Aplicação
app:
  kpi:
    processing:
      # Agendamento do Job de processamento de KPIs.
      # Formato: segundo minuto hora dia-do-mês mês dia-da-semana
      # Ex: "0 0 1 * * ?" -> Todo dia à 1h da manhã.
      cron: "0 0 1 * * ?"
    top-merchants-limit: 5 # Limite de top lojistas a serem agregados

# Configuração do DataSource Principal (usado pelo JPA para o schema 'analytics')
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/orion_analytics # URL do seu banco de analytics
    username: postgres
    password: ${DB_PASSWORD}
    hikari:
      pool-name: Analytics-HikariCP
  jpa:
    hibernate:
      ddl-auto: validate # 'validate' é recomendado para produção
    show-sql: false
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.PostgreSQLDialect

# Configuração do DataSource Secundário (usado pelo JdbcTemplate para o schema 'core')
transactional-datasource:
  url: jdbc:postgresql://localhost:5432/orion_payments # URL do seu banco transacional
  username: postgres
  password: ${TRANSACTIONAL_DB_PASSWORD}
  hikari:
    pool-name: Transactional-HikariCP
```

### Executando a Aplicação

Você pode executar a aplicação Spring Boot de várias maneiras:

1.  **Via Maven:**
    ```bash
    mvn spring-boot:run
    ```
2.  **Via IDE:**
    Execute a classe `OrionpayAnalyticsBatchApplication.java` diretamente.

A aplicação iniciará e o job de processamento de KPIs será agendado conforme a configuração `app.kpi.processing.cron`.

## 📊 Monitoramento e Logs

O `KpiProcessingService` possui logs detalhados para cada fase do processo ETL (Extração, Transformação, Carga), incluindo tempos de execução e valores de KPIs extraídos. Monitore a saída do console ou os arquivos de log da aplicação para acompanhar o funcionamento do batch.

Exemplo de saída de log:

```
INFO [EXTRACT] Starting data extraction from transactional database...
INFO [EXTRACT] Finished data extraction in 123ms.
INFO [EXTRACT] KPIs extracted: [TotalVolume=150000.75, ApprovedTxnCount=1150, ChargebackCount=5]
INFO [TRANSFORM] Starting data transformation and aggregation...
INFO [TRANSFORM] Data aggregation complete.
INFO [LOAD] Starting to save aggregated data to analytics database...
INFO [LOAD] Finished saving data in 45ms.
INFO Finished daily KPI processing job for date: 2023-10-26. Total execution time: 200ms.
```

## 🤝 Contribuição

Contribuições são bem-vindas! Sinta-se à vontade para abrir issues ou pull requests.

---
**OrionPay Analytics Batch**
Desenvolvido para otimizar a análise de dados e o monitoramento de KPIs.
