# MeetUp API

API REST para gerenciamento de eventos, participantes e inscrições em meetups. Desenvolvida com Java 21 e Spring Boot 3.4, seguindo arquitetura em camadas e abordagem test-first com auxílio de IA.

---

## Stack

| Tecnologia | Versão | Papel |
|---|---|---|
| Java | 21 | Linguagem |
| Spring Boot | 3.4 | Framework principal |
| Spring Data JPA | — | Persistência |
| MySQL | 8.0 | Banco de dados (produção) |
| H2 | — | Banco de dados em memória (testes) |
| Docker + Docker Compose | — | Infraestrutura local |
| Dev Containers | — | Ambiente de desenvolvimento isolado |
| Maven | 3.x | Build e gerenciamento de dependências |

---

## Como rodar o projeto

### Opção 1 — Dev Containers (recomendado)

Pré-requisitos: [VS Code](https://code.visualstudio.com/) ou [Cursor](https://www.cursor.com/) com a extensão [Dev Containers](https://marketplace.visualstudio.com/items?itemName=ms-vscode-remote.remote-containers) instalada, e Docker em execução.

1. Abra a pasta do projeto no VS Code/Cursor.
2. Quando solicitado, clique em **Reopen in Container** (ou use `Ctrl+Shift+P` → _Dev Containers: Reopen in Container_).
3. Aguarde o container subir e as dependências Maven serem resolvidas (`postCreateCommand`).
4. Execute a aplicação:

```bash
mvn spring-boot:run
```

O container sobe automaticamente um serviço MySQL 8 e expõe as portas `8080` (API) e `3306` (MySQL).

---

### Opção 2 — Docker Compose

Pré-requisitos: Docker e Docker Compose instalados.

```bash
docker compose -f .devcontainer/docker-compose.yml up -d
```

Isso sobe o banco MySQL. Para iniciar a aplicação dentro do container `app`, execute:

```bash
docker compose -f .devcontainer/docker-compose.yml exec app mvn spring-boot:run
```

---

### Opção 3 — Execução local

Pré-requisitos: Java 21, Maven e uma instância MySQL 8 em execução.

1. Crie o banco de dados:

```sql
CREATE DATABASE meetup_db;
```

2. Ajuste as credenciais em `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/meetup_db
    username: <seu-usuario>
    password: <sua-senha>
```

3. Inicie a aplicação:

```bash
mvn spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

---

## Endpoints

### Eventos — `/api/eventos`

| Método | Path | Descrição | Corpo | Status de sucesso |
|--------|------|-----------|-------|-------------------|
| `POST` | `/api/eventos` | Cria um novo evento | `EventRequest` | `201 Created` |
| `GET` | `/api/eventos` | Lista todos os eventos | — | `200 OK` |
| `GET` | `/api/eventos/{id}` | Busca evento por ID | — | `200 OK` |
| `GET` | `/api/eventos/busca?local=` | Busca eventos por local | — | `200 OK` |
| `GET` | `/api/eventos/proximos` | Lista eventos futuros | — | `200 OK` |
| `PUT` | `/api/eventos/{id}` | Atualiza um evento | `EventRequest` | `200 OK` |
| `DELETE` | `/api/eventos/{id}` | Remove um evento | — | `204 No Content` |

**EventRequest:**

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `titulo` | string | sim | Título do evento |
| `descricao` | string | não | Descrição do evento |
| `dataHora` | string (ISO 8601) | sim | Data e hora (deve ser futura) |
| `local` | string | não | Local onde ocorrerá o evento |
| `limiteVagas` | integer | sim | Número máximo de participantes (≥ 1) |

---

### Participantes — `/api/participantes`

| Método | Path | Descrição | Corpo | Status de sucesso |
|--------|------|-----------|-------|-------------------|
| `POST` | `/api/participantes` | Cadastra um participante | `ParticipantRequest` | `201 Created` |
| `PUT` | `/api/participantes/{id}` | Atualiza um participante | `ParticipantRequest` | `200 OK` |
| `DELETE` | `/api/participantes/{id}` | Remove um participante | — | `204 No Content` |

**ParticipantRequest:**

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `nome` | string | sim | Nome completo |
| `email` | string | sim | E-mail válido |

---

### Inscrições — `/api/eventos/{eventoId}/inscricoes`

| Método | Path | Descrição | Corpo | Status de sucesso |
|--------|------|-----------|-------|-------------------|
| `POST` | `/api/eventos/{eventoId}/inscricoes` | Inscreve um participante no evento | `RegistrationRequest` | `201 Created` |
| `GET` | `/api/eventos/{eventoId}/inscricoes` | Lista inscrições do evento | — | `200 OK` |
| `PATCH` | `/api/eventos/{eventoId}/inscricoes/{inscricaoId}/cancelar` | Cancela uma inscrição | — | `200 OK` |

**RegistrationRequest:**

| Campo | Tipo | Obrigatório | Descrição |
|-------|------|-------------|-----------|
| `participanteId` | integer | sim | ID do participante a inscrever |

---

### Respostas de erro

| Status | Situação |
|--------|----------|
| `404 Not Found` | Recurso não encontrado |
| `409 Conflict` | Conflito de estado (ex.: participante já inscrito) |
| `422 Unprocessable Entity` | Dados de entrada inválidos |

Todas as respostas de erro seguem o formato:

```json
{ "mensagem": "Descrição do erro" }
```

---

## Exemplos de uso com curl

### Criar um evento

```bash
curl -s -X POST http://localhost:8080/api/eventos \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Tech Talk — Spring Boot 3.4",
    "descricao": "Novidades do Spring Boot 3.4 e Java 21",
    "dataHora": "2026-12-10T19:00:00",
    "local": "São Paulo — Av. Paulista, 1000",
    "limiteVagas": 50
  }'
```

### Listar todos os eventos

```bash
curl -s http://localhost:8080/api/eventos
```

### Buscar próximos eventos

```bash
curl -s http://localhost:8080/api/eventos/proximos
```

### Buscar eventos por local

```bash
curl -s "http://localhost:8080/api/eventos/busca?local=São Paulo"
```

### Cadastrar um participante

```bash
curl -s -X POST http://localhost:8080/api/participantes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Maria Silva",
    "email": "maria.silva@exemplo.com"
  }'
```

### Inscrever participante em um evento

```bash
curl -s -X POST http://localhost:8080/api/eventos/1/inscricoes \
  -H "Content-Type: application/json" \
  -d '{ "participanteId": 1 }'
```

### Listar inscrições de um evento

```bash
curl -s http://localhost:8080/api/eventos/1/inscricoes
```

### Cancelar uma inscrição

```bash
curl -s -X PATCH http://localhost:8080/api/eventos/1/inscricoes/1/cancelar
```

---

## Como rodar os testes

Os testes de unidade usam Mockito e os de integração usam MockMvc com H2 em memória — nenhuma dependência externa é necessária.

```bash
mvn test
```

Para rodar apenas os testes de uma camada específica:

```bash
# Somente testes de unidade (Service)
mvn test -Dtest="*ServiceTest"

# Somente testes de integração (Controller)
mvn test -Dtest="*ControllerTest"
```

---

## Estrutura do projeto

```
meetup-api/
├── .cursor/                        # Configurações de IA para o Cursor/VS Code
│   ├── rules/                      # Regras aplicadas automaticamente ao agente
│   │   ├── api-conventions.mdc     # Convenções REST (status HTTP, validação, erros)
│   │   ├── java-code-style.mdc     # Estilo Java (sem Lombok, records, injeção por construtor)
│   │   └── project-stack.mdc       # Stack, arquitetura em camadas e convenções de nomes
│   ├── skills/                     # Skills (capacidades) do agente de IA
│   │   ├── add-feature-test-first/ # Skill para adicionar features com fluxo test-first
│   │   ├── code-review/            # Skill para revisão estruturada de código
│   │   └── semantic-commits/       # Skill para geração de Conventional Commits
│   └── workflows/                  # Workflows de alto nível para processos recorrentes
│       └── add-feature.md          # Workflow completo: planejar → esqueleto → testar → implementar
│
├── .devcontainer/                  # Configuração do Dev Container
│   ├── devcontainer.json           # Definição do container (Java 21, extensões, portas)
│   └── docker-compose.yml          # Serviços: app (Java) + mysql (MySQL 8)
│
├── src/
│   ├── main/
│   │   ├── java/br/com/alura/meetup/
│   │   │   ├── controller/         # Controllers REST — apenas mapeamento HTTP
│   │   │   │   ├── EventController.java
│   │   │   │   ├── ParticipantController.java
│   │   │   │   └── RegistrationController.java
│   │   │   ├── service/            # Regras de negócio e transações
│   │   │   │   ├── EventService.java
│   │   │   │   ├── ParticipantService.java
│   │   │   │   └── RegistrationService.java
│   │   │   ├── repository/         # Interfaces JpaRepository
│   │   │   │   ├── EventRepository.java
│   │   │   │   ├── ParticipantRepository.java
│   │   │   │   └── RegistrationRepository.java
│   │   │   ├── entity/             # Entidades JPA
│   │   │   │   ├── Event.java
│   │   │   │   ├── Participant.java
│   │   │   │   ├── Registration.java
│   │   │   │   └── RegistrationStatus.java
│   │   │   ├── dto/
│   │   │   │   ├── request/        # Records de entrada (campos em português)
│   │   │   │   │   ├── EventRequest.java
│   │   │   │   │   ├── ParticipantRequest.java
│   │   │   │   │   └── RegistrationRequest.java
│   │   │   │   └── response/       # Records de saída
│   │   │   │       ├── EventResponse.java
│   │   │   │       ├── ParticipantResponse.java
│   │   │   │       ├── RegistrationResponse.java
│   │   │   │       └── ErrorResponse.java
│   │   │   ├── exception/          # Exceções de domínio e handler centralizado
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   └── ConflictException.java
│   │   │   └── MeetupApiApplication.java
│   │   └── resources/
│   │       └── application.yml     # Configuração principal (MySQL, JPA, servidor)
│   │
│   └── test/
│       ├── java/br/com/alura/meetup/
│       │   ├── service/            # Testes unitários (Mockito + AssertJ)
│       │   │   ├── EventServiceTest.java
│       │   │   ├── ParticipantServiceTest.java
│       │   │   └── RegistrationServiceTest.java
│       │   └── controller/         # Testes de integração (MockMvc + H2)
│       │       ├── EventControllerTest.java
│       │       ├── ParticipantControllerTest.java
│       │       └── RegistrationControllerTest.java
│       └── resources/
│           └── application.yml     # Configuração de teste (H2 em memória)
│
└── pom.xml
```

---

## Sobre a pasta `.cursor/`

A pasta `.cursor/` contém instruções e ferramentas de IA que guiam o agente do Cursor durante o desenvolvimento. Ela é composta por três tipos de artefatos:

### Rules (`.cursor/rules/`)

Regras aplicadas automaticamente pelo agente em toda conversa. Definem as convenções do projeto: stack permitida, estilo de código Java, padrões REST e nomenclatura de campos. O agente as segue sem precisar ser lembrado a cada mensagem.

### Skills (`.cursor/skills/`)

Capacidades especializadas que o agente executa sob demanda. Para usar uma skill, mencione-a no chat:

| Skill | Como acionar | O que faz |
|-------|-------------|-----------|
| `add-feature-test-first` | _"Use a skill add-feature-test-first"_ | Guia a adição de features em 4 passos: esqueleto → testes unitários → testes de integração → implementação |
| `code-review` | _"Rode a skill de code review"_ | Revisa arquivos contra um checklist de severidades (CRÍTICA → BAIXA) |
| `semantic-commits` | _"Use a skill semantic-commits"_ | Gera Conventional Commits organizados por unidade lógica |

### Workflows (`.cursor/workflows/`)

Processos de alto nível que orquestram múltiplas skills e pontos de validação humana. O workflow `add-feature.md` descreve o ciclo completo de adição de um endpoint: planejar → esqueleto → testar → implementar → revisar → documentar.

---

## Abordagem de desenvolvimento

Este projeto adota um fluxo **test-first com assistência de IA**, operado diretamente no Cursor:

1. **Planejar** — O desenvolvedor descreve a feature em linguagem natural: endpoint, regras de negócio e cenários de teste.
2. **Esqueleto** — O agente gera assinaturas de método (repository, service, controller, DTOs) sem implementar lógica. O código compila, mas os métodos lançam `UnsupportedOperationException`.
3. **Testes** — O agente escreve os testes unitários do Service (Mockito + AssertJ) e os testes de integração do Controller (MockMvc + H2). Nesse ponto, todos os testes falham com `UnsupportedOperationException`.
4. **Implementar** — O agente implementa a lógica no Service até que `mvn test` fique verde.
5. **Revisar** — A skill `code-review` analisa os arquivos alterados contra o checklist do projeto e aponta findings por severidade.
6. **Documentar** — O README é atualizado com os novos endpoints.

Essa separação garante que os testes sejam escritos **antes** da lógica, eliminando o viés de escrever testes que se encaixam na implementação já existente.
