---
name: code-review
description: Performs a structured code review of Java/Spring Boot files following project standards. Returns a prioritised list of findings (CRÍTICA, ALTA, MÉDIA, BAIXA) with concrete fix suggestions. Use when the user asks for a code review, asks to review a file, or asks to check code quality.
disable-model-invocation: true
---

# Code Review — Java / Spring Boot

Analyse every Java file in scope against the checklist below. Return **only** findings — skip categories with no issues. If everything is fine, say so briefly.

## Output format

One block per finding:

```
[SEVERIDADE] Categoria — NomeDoArquivo.java:linha
Problema: <o que está errado>
Sugestão: <correção concreta, com trecho de código quando útil>
```

Severities in descending priority: **CRÍTICA** | **ALTA** | **MÉDIA** | **BAIXA**

---

## Checklist

### 1 · Separação de responsabilidades
- Controllers delegam toda lógica de negócio ao Service — sem `if/else`, cálculos ou chamadas diretas ao Repository.
- Services não montam respostas HTTP (`ResponseEntity`, `HttpStatus`).

```java
// ❌ lógica no controller
if (repository.existsByTitulo(req.titulo())) return ResponseEntity.badRequest().build();

// ✅ delegar ao service
return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
```

### 2 · Injeção de dependência
- Apenas injeção via construtor — nunca `@Autowired` em campo ou setter.
- Dependências declaradas como `private final`.

### 3 · Tratamento de exceções
- Exceções específicas (`EntityNotFoundException`, exceções de domínio customizadas) — nunca `RuntimeException` ou `Exception` nua.
- Mapeamento de exceção → HTTP centralizado em `@RestControllerAdvice`.

### 4 · Nomes descritivos
- Classes: substantivos que revelam propósito (`EventRegistrationService`, não `EventSvc`).
- Métodos: verbos com intenção clara (`findUpcomingEvents`, não `getEvents2`).
- Variáveis: sem letras únicas nem abreviações (`participant`, não `p`).

### 5 · Transações
- `@Transactional` em todo método de Service que escreve no banco.
- Métodos somente-leitura usam `@Transactional(readOnly = true)`.
- Controllers e Repositories **não** recebem `@Transactional`.

```java
// ✅
@Transactional
public EventResponse create(EventRequest req) { ... }

@Transactional(readOnly = true)
public List<EventResponse> listAll() { ... }
```

### 6 · Validações
- Bean Validation (`@NotBlank`, `@NotNull`, `@Future`, etc.) em todos os campos do DTO.
- `@Valid` em todo `@RequestBody` no Controller.
- Regras de negócio (duplicidade, capacidade, etc.) validadas no Service, não no Controller.

### 7 · Segurança
- Nenhum dado sensível (senhas, tokens, IDs internos que permitam enumeração) em DTOs de resposta.
- Todas as queries passam por JPA/Spring Data — sem JPQL construído por concatenação de strings.
- Endpoints paginados limitam o tamanho máximo da página.

### 8 · Testes
- Cada método público cobre ao menos o caminho feliz **e** um caminho de falha.
- Nomes de teste seguem `should<Resultado>When<Condicao>` (ex.: `shouldThrowExceptionWhenEventNotFound`).
- Controllers testados com `@WebMvcTest`; Repositories com `@DataJpaTest`; sem `@SpringBootTest` salvo necessidade real.
- Nenhuma lógica de produção duplicada nos testes — usar builders ou factory methods para dados de teste.
