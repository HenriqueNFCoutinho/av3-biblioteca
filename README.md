# AV3 — Microsserviços de Biblioteca (Livro, Empréstimo e Gateway)

Projeto feito no mesmo padrão dos exemplos de sala (`ms-produto`, `ms-pedido`, `ms-gateway`):
Spring Boot 4 + Java 21 + Gradle, JPA/PostgreSQL, MapStruct, Lombok, OpenFeign e Spring Cloud Gateway.

| Microsserviço   | Porta | Rota no gateway        | Banco                         |
|-----------------|-------|------------------------|-------------------------------|
| `ms-gateway`    | 8080  | —                      | —                             |
| `ms-livro`      | 8081  | `/api/livros/**`       | `ms_livro` (Postgres na 5432) |
| `ms-emprestimo` | 8082  | `/api/emprestimos/**`  | `ms_emprestimo` (Postgres na 5433) |

```
Cliente (Postman) ──► ms-gateway :8080 ──┬──► ms-livro :8081 ──► Postgres :5432
                                         └──► ms-emprestimo :8082 ──► Postgres :5433
                                                   │
                                                   └── OpenFeign (via gateway) ──► ms-livro
```

## Como rodar

1. Subir os dois bancos (na pasta raiz):
   ```bash
   docker compose up -d
   ```
2. Abrir cada pasta (`ms-livro`, `ms-emprestimo`, `ms-gateway`) no IntelliJ e rodar a classe `*Application`,
   ou pelo terminal, dentro de cada pasta:
   ```bash
   ./gradlew bootRun
   ```
3. Fazer todas as requisições para `http://localhost:8080` (exemplos prontos em `requisicoes.http`).

## Endpoints

**Livros** — `/api/livros`

| Método | Rota                          | O que faz |
|--------|-------------------------------|-----------|
| GET    | `/api/livros`                 | Lista todos |
| GET    | `/api/livros/{id}`            | Busca por id |
| POST   | `/api/livros`                 | Cadastra (o livro nasce `disponivel = true`) |
| PUT    | `/api/livros/{id}/editar`     | Edita título, autor, ISBN e ano |
| PUT    | `/api/livros/{id}/disponibilidade` | Muda a disponibilidade (usado pelo ms-emprestimo) |
| DELETE | `/api/livros/{id}/deletar`    | Exclui (bloqueado se o livro estiver emprestado) |

**Empréstimos** — `/api/emprestimos`

| Método | Rota                              | O que faz |
|--------|-----------------------------------|-----------|
| GET    | `/api/emprestimos`                | Lista todos |
| GET    | `/api/emprestimos/{id}`           | Busca por id |
| POST   | `/api/emprestimos`                | Cadastra: consulta o livro via OpenFeign, recusa se indisponível e marca o livro como emprestado |
| PUT    | `/api/emprestimos/{id}/editar`    | Edita: consulta o livro via OpenFeign; se trocar de livro, o novo precisa estar disponível e o antigo é liberado |
| DELETE | `/api/emprestimos/{id}/deletar`   | Exclui o empréstimo e devolve o livro (volta a ficar disponível) |

## Regras e respostas de erro

- `400` — campos inválidos (lista com as mensagens de validação)
- `404` — livro ou empréstimo não encontrado (inclusive quando o `livroId` do empréstimo não existe no ms-livro)
- `409` — livro indisponível para empréstimo, ISBN repetido ou tentativa de excluir livro emprestado
- `503` — o ms-emprestimo não conseguiu falar com o ms-livro (serviço ou gateway fora do ar)

## Roteiro sugerido para a apresentação

1. Mostrar os 3 serviços rodando nas portas 8080/8081/8082.
2. Cadastrar um livro pelo gateway e listar.
3. Criar um empréstimo desse livro → mostrar que o livro ficou `disponivel: false`.
4. Tentar emprestar o mesmo livro de novo → `409` (prova de que o OpenFeign consultou o ms-livro).
5. Editar o empréstimo trocando para outro livro → o antigo volta a ficar disponível.
6. Excluir o empréstimo → livro disponível de novo.
7. Derrubar o ms-livro e tentar criar um empréstimo → `503`.
