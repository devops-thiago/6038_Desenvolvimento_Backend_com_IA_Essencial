---
name: add-feature-test-first
description: >-
  Adds a new feature to this Spring Boot project following a strict test-first
  (skeleton → unit tests → implementation) workflow. Use when the user says
  "adicionar feature", "nova feature", "add feature", "implementar endpoint",
  or provides a feature description with business rules and test scenarios.
disable-model-invocation: true
---

# Add Feature — Test-First Workflow

Guides the agent through adding a new feature to the Events API in three
mandatory steps. **Never jump ahead**: complete each step and wait for
confirmation (or explicit "continue") before starting the next.

## Project conventions (always apply)

- No Lombok — records for DTOs, explicit constructors for entities
- Constructor injection only — never `@Autowired` on fields
- DTO field names in **Portuguese**; entity field names in **English** mapped
  via `@Column(name = "...")`
- Exceptions: `ResourceNotFoundException` → 404, `ConflictException` → 409
- Unit tests: `@ExtendWith(MockitoExtension.class)` + AssertJ — no JUnit 4,
  no `assertTrue`
- Integration tests: `@SpringBootTest` + `@AutoConfigureMockMvc` +
  `@Transactional` (H2); inject via constructor with `@Autowired`; seed data
  through the real Repository; assert with `MockMvc` + `jsonPath`

---

## Prompt template

Copy the block below, replace every `{{VARIAVEL}}` with real content, then
send it as your next message. The agent will execute the three steps in order.

````markdown
## Feature: {{DESCRICAO_FEATURE}}

**Endpoint:** `{{ENDPOINT}}`

**Regras de negócio:**
{{REGRAS_NEGOCIO}}

**Cenários de teste:**
{{CENARIOS_TESTE}}

---

### PASSO 1 — ESQUELETO

Gere apenas as assinaturas, **sem implementar lógica**:

1. **Repository** — declare o(s) método(s) necessário(s) na interface
   `JpaRepository` correspondente (use derived queries quando possível).
2. **Service** — adicione o método público com a assinatura correta; o corpo
   deve conter apenas `throw new UnsupportedOperationException("not implemented");`.
3. **Controller** — adicione o endpoint mapeado (`@GetMapping` / `@PostMapping`
   / `@PutMapping` / `@DeleteMapping`) que delega a chamada ao Service e
   retorna o `ResponseEntity` com o status HTTP correto conforme as convenções
   do projeto.  Use `@Valid` em `@RequestBody` quando aplicável.
4. **DTOs** — crie os records (`Request` / `Response`) somente se ainda não
   existirem ou se a feature exigir campos novos.

Ao final do Passo 1 liste os arquivos criados/alterados e aguarde confirmação
para continuar.

---

### PASSO 2 — TESTES UNITÁRIOS

Com o esqueleto compilando, escreva os testes unitários do **Service**:

- Classe anotada com `@ExtendWith(MockitoExtension.class)`
- Um `@Mock` por repositório/dependência usado pelo Service
- `@InjectMocks` no Service sob teste
- Cada cenário abaixo vira um método `@Test` nomeado em português no padrão
  `deve<Acao><Contexto>`:

{{CENARIOS_TESTE}}

Regras para os testes:
- Use `when(…).thenReturn(…)` para stubs e `verify(…)` para interações
  obrigatórias.
- Asserções com AssertJ (`assertThat` / `assertThatThrownBy`) — nunca JUnit
  `assertTrue` / `assertEquals`.
- **Não implemente a lógica do Service ainda.** Os testes devem falhar com
  `UnsupportedOperationException` ao rodar agora.

Ao final do Passo 2 liste os cenários cobertos e aguarde confirmação para
continuar.

---

### PASSO 3 — TESTES DE INTEGRAÇÃO DO CONTROLLER

Com os testes unitários escritos, escreva os testes de integração do
**Controller** cobrindo os mesmos cenários:

Estrutura obrigatória da classe:
```java
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class {{NomeController}}Test {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final {{NomeRepository}} repository; // para seed de dados

    @Autowired
    {{NomeController}}Test(MockMvc mockMvc, ObjectMapper objectMapper,
                           {{NomeRepository}} repository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.repository = repository;
    }
}
```

Regras para cada `@Test`:
- **Cenários de sucesso**: persista o estado necessário via `repository.save()`
  antes de realizar a requisição.
- **Cenários de erro de validação** (campo inválido / em branco):
  envie o body inválido e espere `status().isUnprocessableEntity()` +
  `jsonPath("$.mensagem").exists()`.
- **Cenários de não encontrado**: use id fictício (ex.: `9999`) e espere
  `status().isNotFound()` + `jsonPath("$.mensagem").exists()`.
- **Cenários de conflito**: persista o estado conflitante e espere
  `status().isConflict()` + `jsonPath("$.mensagem").exists()`.
- **Criação bem-sucedida**: além de `status().isCreated()`, verifique
  `header().exists("Location")` e os campos principais do body com `jsonPath`.
- **Deleção bem-sucedida**: espere apenas `status().isNoContent()`.
- Nomeie os métodos em português no padrão `deve<Acao><Contexto>`.
- Agrupe os testes por endpoint com um comentário separador:
  `// --- METHOD /caminho/do/endpoint ---`

Ao final do Passo 3 liste os cenários cobertos e aguarde confirmação para
continuar.

---

### PASSO 4 — IMPLEMENTAÇÃO

Implemente a lógica no Service para que **todos os testes dos Passos 2 e 3
passem**:

- Aplique cada regra de negócio listada:
{{REGRAS_NEGOCIO}}
- Lance `ResourceNotFoundException` para entidade não encontrada (404).
- Lance `ConflictException` para violações de unicidade/estado (409).
- Envolva operações de escrita com `@Transactional` no Service; leituras puras
  podem usar `@Transactional(readOnly = true)`.
- Mapeie entidades ↔ DTOs dentro do Service — nunca no Controller.

Execute `mvn test` ao final e confirme que **todos** os testes passam. Se
algum falhar, corrija a implementação antes de concluir.
````

---

## Checklist de revisão pós-geração

Após o Passo 3, valide cada item antes de considerar a feature pronta:

### Esqueleto
- [ ] Repository usa derived query ou `@Query` — sem SQL nativo desnecessário
- [ ] Controller não contém lógica de negócio (só chama Service e monta
      `ResponseEntity`)
- [ ] DTOs são records com campos em português e anotações Bean Validation
      (`@NotBlank`, `@NotNull`, `@Future`, etc.)
- [ ] `@Valid` presente em todo `@RequestBody`

### Testes unitários do Service (Passo 2)
- [ ] Todos os cenários de sucesso cobertos
- [ ] Todos os cenários de erro/exceção cobertos
- [ ] Asserções com AssertJ (`assertThat` / `assertThatThrownBy`)
- [ ] `verify(repository, never()).save(any())` nos cenários que não devem
      persistir
- [ ] Nenhum `@SpringBootTest` — testes unitários usam apenas Mockito

### Testes de integração do Controller (Passo 3)
- [ ] Classe anotada com `@SpringBootTest` + `@AutoConfigureMockMvc` +
      `@Transactional`
- [ ] Injeção via construtor com `@Autowired`
- [ ] Dados de pré-condição inseridos via `repository.save()` — nunca mocks
- [ ] Cenários de sucesso verificam status HTTP + campos relevantes do body
      com `jsonPath`
- [ ] Criação verifica `header().exists("Location")`
- [ ] Cenários de erro verificam status + `jsonPath("$.mensagem").exists()`
- [ ] Os mesmos cenários dos testes unitários estão presentes

### Implementação
- [ ] Service usa injeção por construtor (campo `final`, sem `@Autowired`)
- [ ] Nenhuma annotation Lombok em nenhuma classe
- [ ] `@Transactional` nas operações de escrita; `readOnly = true` nas leituras
- [ ] Exceções corretas: `ResourceNotFoundException` (404) /
      `ConflictException` (409)
- [ ] Mapeamento entidade ↔ DTO feito exclusivamente no Service
- [ ] Todos os testes dos Passos 2 e 3 passam (`mvn test`)
