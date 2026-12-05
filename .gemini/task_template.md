# 🚀 Task Batch: [Nome Curto do Job ou Processamento em Lote]

## 📋 Contexto e Objetivo
Descreva brevemente o lote a ser processado e o valor de negócio.
**Ex:** Criar o Job de Outgoing Clearing (Base II) para gerar o arquivo TC50 diário e enviá-lo para os servidores da VisaNet, liquidando as transações do dia anterior.

---

## 🧠 Regras de Negócio (Domínio)
Liste as regras que devem ser codificadas EXCLUSIVAMENTE nas classes de Domínio (Core), e que serão apenas *invocadas* durante o lote:
- [ ] Regra 1: (Ex: O cálculo do MDR e da Taxa de Intercâmbio deve ser validado no objeto de domínio `Settlement`).
- [ ] Regra 2: (Ex: Transações que já possuem o status `CLEARED` devem ser ignoradas e lançar `TransactionAlreadyClearedException` se tentarem ser processadas).

---

## 🏗️ Checklist de Implementação (Hexagonal + Spring Batch)

### 1. Configuração do Job e Orquestração (Application Layer)
- [ ] Criar a classe de configuração do Job (`@Configuration`).
- [ ] Definir os **JobParameters** necessários para garantir idempotência (ex: `executionDate`, `run.id`).
- [ ] Configurar os **Steps** definindo um `chunk-size` pragmático (ex: 500, 1000) parametrizado no `application.yml`.
- [ ] Definir listeners de falha (`ItemReadListener`, `ItemWriteListener`) caso seja necessário logar itens rejeitados sem derrubar o Job inteiro (Fault Tolerance/Skip Logic).

### 2. Leitor (ItemReader - Outbound Adapter)
- [ ] Criar/Configurar o leitor (`RepositoryItemReader`, `JdbcCursorItemReader`, etc.) no pacote `infrastructure/batch/reader`.
- [ ] Garantir que a query possua **ordenação obrigatória** (`sortKey`) para não pular registros ou causar loops infinitos na paginação.
- [ ] Resolver problemas de N+1 na query original (usar `JOIN FETCH` se os dados das filhas forem ser usados no Processor).

### 3. Processamento e Domínio (ItemProcessor & Core)
*Lembrete: O Processor é a ponte. Ele orquestra, mas NÃO deve conter ifs gigantes de regras de negócio.*
- [ ] Criar o `ItemProcessor` (ex: `VisaClearingProcessor`).
- [ ] Utilizar os **Mappers (MapStruct)** para converter a entidade de infraestrutura lida em um Modelo de Domínio Rico ou DTO de saída.
- [ ] Invocar os métodos de domínio ou UseCases para aplicar transformações (ex: gerar o código de autorização).
- [ ] Retornar `null` se o item não precisar ser escrito (Filtro nativo do Batch).

### 4. Escritor (ItemWriter - Outbound Adapter)
- [ ] Criar/Configurar o escritor (`JpaItemWriter`, `FlatFileItemWriter`, etc.) no pacote `infrastructure/batch/writer`.
- [ ] **Se for arquivo posicional (Fixed-Length):** Utilizar `FormatterLineAggregator` e aplicar formatação estrita (ex: `String.format("%-36.36s", valor)`) para garantir que os dados não vazem (Overflow/Shift).
- [ ] **Se for banco de dados:** Garantir o uso de inserções em lote (Batch Inserts) por baixo dos panos.

---

## 🧪 Estratégia de Testes
- [ ] **Testes de Domínio:** Cobrir as regras matemáticas e transições de estado do objeto em classes puras.
- [ ] **Testes de Step (Isolados):** Usar o `StepScopeTestUtils` para testar a lógica do `ItemProcessor` isoladamente.
- [ ] **Testes de Integração de Job:** Usar `JobLauncherTestUtils` para executar o Job inteiro de ponta a ponta (com H2/Testcontainers).
- [ ] **Teste de Idempotência/Restart:** Simular uma falha no meio da execução e garantir que o reprocessamento pegue de onde parou ou não duplique linhas/arquivos.

---

## 📦 Dependências e Agendamento
- **Como este Job é engatilhado?** [Quartz Scheduler / REST Controller / Cron nativo (`@Scheduled`)].
- **Maneja concorrência?** [Sim/Não] (Se sim, especificar se múltiplas instâncias rodando de madrugada podem causar *Deadlock* nas tabelas).