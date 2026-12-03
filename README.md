# Event-Sourced Order Tracker

Rastreamento de pedidos de e-commerce com **Event Sourcing**, **CQRS** e **Clean Architecture**.

Este projeto foi construído como portfólio para demonstrar, na prática, como modelar um domínio com eventos imutáveis, separar o lado de escrita (Write Side) do lado de leitura (Read Side) e reconstruir o estado de um pedido a partir do seu histórico completo.

---

## O problema

Em sistemas tradicionais de e-commerce, o status do pedido costuma ser um único campo sobrescrito a cada mudança de estado. Isso funciona para o presente, mas perde o passado: se o cliente perguntar *"meu pedido foi enviado antes ou depois do pagamento?"*, o sistema pode não conseguir responder.

Este projeto resolve isso registrando **cada mudança de estado como um evento imutável**. O histórico completo do pedido é a fonte da verdade, e o status atual é apenas uma consequência dos eventos que ocorreram.

---

## Arquitetura

```
┌─────────────────────────────────────────────────────────────────┐
│                        Frontend (React + TS)                    │
│              Lista de pedidos + Timeline de eventos             │
└──────────────────────────────┬──────────────────────────────────┘
                               │ HTTP
┌──────────────────────────────▼──────────────────────────────────┐
│                         REST API (Spring Boot)                  │
├──────────────────────────────┬──────────────────────────────────┤
│         Write Side           │           Read Side              │
│  Command Handler + Aggregate │   Query (order_list_view /       │
│  Order + Domain Events       │   order_timeline_view)           │
├──────────────────────────────┼──────────────────────────────────┤
│      EventStoreDB            │          PostgreSQL              │
│   (eventos imutáveis)        │      (projeções / read model)    │
└──────────────────────────────┴──────────────────────────────────┘
                               ▲
                               │ Persistent Subscription
                               │ (resolveLinkTos = true)
                               │
                    ┌──────────┴──────────┐
                    │  OrderProjection    │
                    │  Handler + Listener │
                    └─────────────────────┘
```

- **Write Side**: o Aggregate `Order` valida comandos e gera eventos (`OrderCreatedEvent`, `OrderPaidEvent`, `OrderProcessedEvent`, `OrderShippedEvent`, `OrderDeliveredEvent`). Os eventos são persistidos no EventStoreDB com controle de concorrência otimista via `ExpectedRevision`.
- **Read Side**: uma subscrição persistente no stream de categoria `$ce-order` consome os eventos, resolve os links (`resolveLinkTos`) e atualiza as tabelas desnormalizadas no PostgreSQL.
- **API**: exposta via Spring Boot, com tratamento global de erros usando `ProblemDetail` (RFC 7807).
- **Frontend**: React + TypeScript + SCSS, com duas páginas — lista de pedidos e timeline detalhada.

---

## Decisões técnicas

### Por que Event Sourcing?

Porque o domínio de rastreamento de pedidos é naturalmente orientado a eventos. Cada mudança de estado é um fato que aconteceu no passado e não deve ser sobrescrito. Isso dá auditoria completa, permite reconstruir o estado a qualquer momento e abre espaço para funcionalidades como replay e análise temporal.

### Por que não usar Hibernate/JPA?

O Event Store é append-only e o Read Model é desnormalizado. Um ORM completo adicionaria complexidade (mapeamento objeto-relacional, gerenciamento de sessão, lazy loading) sem benefício real. O projeto usa **Spring Data JDBC** apenas para o Read Model, com tabelas simples e consultas diretas.

### Por que Clean Architecture?

Para isolar o domínio de detalhes de infraestrutura. O Aggregate `Order` não conhece Spring, EventStoreDB ou PostgreSQL — ele é Java puro e testável sem contexto. As dependências apontam para dentro: infraestrutura depende da aplicação, que depende do domínio.

### Concorrência otimista

O `EventStoreDbRepository` usa `ExpectedRevision` ao anexar eventos. Se outro processo tiver escrito no mesmo stream entre o carregamento e a gravação, o EventStoreDB rejeita a escrita e a aplicação trata o conflito. Isso evita lost updates sem locks distribuídos.

### Subscrição persistente com resolução de links

O stream `$ce-order` contém **link events** (`$>`) apontando para os eventos originais. A subscrição persistente é criada com `resolveLinkTos = true`, e o consumer usa `event.getEvent()` (evento resolvido) em vez de `event.getOriginalEvent()` (link). O servidor gerencia o checkpoint, garantindo que os eventos não sejam perdidos entre reinicializações.

---

## Tecnologias

**Backend**
- Java 25
- Spring Boot 4.2
- EventStoreDB (via `db-client-java` 5.4.5)
- PostgreSQL 16
- Spring Data JDBC
- JUnit 5 + AssertJ + Mockito

**Frontend**
- React 19
- TypeScript
- Vite
- SCSS
- React Router

**Infraestrutura**
- Docker Compose (EventStoreDB + PostgreSQL)

---

## Como rodar

### Pré-requisitos

- Java 25 (JDK completo, com `javac`)
- Maven 3.9+
- Node.js 20+
- Docker e Docker Compose

### 1. Subir as dependências

```bash
docker compose up -d
```

Isso sobe o EventStoreDB (porta 2113) e o PostgreSQL (porta 5432).

### 2. Rodar o backend

```bash
mvn spring-boot:run
```

O backend sobe na porta 8080. O perfil `dev` é ativado automaticamente e popula alguns pedidos de exemplo no primeiro início.

Verifique se está tudo certo:

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/orders
```

### 3. Rodar o frontend

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

Acesse `http://localhost:5173`.

---

## Endpoints da API

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/orders` | Lista todos os pedidos (Read Model) |
| `GET` | `/api/orders/{id}/timeline` | Retorna a timeline de eventos do pedido |
| `POST` | `/api/orders` | Cria um novo pedido |
| `POST` | `/api/orders/{id}/advance` | Avança o status do pedido para o próximo estado |
| `GET` | `/actuator/health` | Health check da aplicação |

### Exemplo de criação de pedido

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productName":"Notebook","quantity":1,"price":4500.00}'
```

---

## Testes

```bash
mvn test
```

O projeto inclui:

- **`OrderTest`**: testes unitários do Aggregate, cobrindo transições válidas e inválidas de estado.
- **`OrderCommandHandlerTest`**: testes do handler de comandos com mocks do `EventStoreRepository`.
- **`OrderProjectionHandlerTest`**: testes da lógica de projeção (eventos → Read Model).
- **`EventSourcedOrderTrackerApplicationTests`**: smoke test do contexto Spring, usando H2 em memória.

---

## Estrutura do projeto

```
src/main/java/io/github/alexcorreadev/event_sourced_order_tracker/
├── domain/                    # Java puro, sem dependências externas
│   ├── model/Order.java       # Aggregate Root
│   ├── event/                 # Eventos de domínio
│   └── exception/             # Exceções de negócio
├── application/               # Orquestração
│   ├── port/                  # Interfaces (EventStoreRepository)
│   └── command/               # Command Handler
├── infrastructure/            # Detalhes técnicos
│   ├── persistence/           # EventStoreDB + PostgreSQL (JDBC)
│   ├── projection/            # Listener + Handler de projeção
│   └── config/                # Configuração e seed de dados
└── interfaces/rest/           # Controllers + DTOs + Exception Handler
```

---

## Screenshots

### Lista de pedidos

![Lista de pedidos](docs/screenshots/order-list.png)

### Timeline do pedido

![Timeline do pedido](docs/screenshots/order-timeline.png)

---

## O que este projeto demonstra

- Modelagem de domínio com **Event Sourcing** e **CQRS**
- **Clean Architecture** na prática (domínio isolado, dependências apontando para dentro)
- Controle de **concorrência otimista** com `ExpectedRevision`
- **Projeções** com subscrição persistente e resolução de links
- **Testes unitários** do domínio e da camada de aplicação
- Integração full-stack com **React + TypeScript + SCSS**
- Tratamento de erros com **ProblemDetail** (RFC 7807)
- Orquestração de ambiente com **Docker Compose**

---

## Autor

**Alex Corrêa**

- GitHub: [alex-correa-dev](https://github.com/alex-correa-dev/event-sourced-order-tracker)
- LinkedIn: [alex-correa](https://www.linkedin.com/in/alex-corr%C3%AAa-947955a2/)

---

## Licença

Este projeto está sob a licença MIT. Consulte o arquivo [LICENSE](LICENSE) para mais detalhes.
