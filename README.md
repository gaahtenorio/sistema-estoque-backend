# EstoqueUp — Back-end (API de Gestão de Estoque)

API REST do **EstoqueUp**, sistema web de gestão de estoque para supermercado.
Controla categorias, produtos, entradas e saídas de mercadoria e alerta itens com
estoque baixo. Desenvolvido em **Java 21 + Spring Boot** com **PostgreSQL**, como
projeto final da Residência Porto Digital (SENAC – 3º período).

O front-end em Angular fica em um repositório separado:
**[lorena-torres07/sistema-estoque-front](https://github.com/lorena-torres07/sistema-estoque-front)**

---

## Equipe

| Integrante | Frente | Responsabilidade |
|---|---|---|
| Gabriel Tenório | Back-end | Estrutura do projeto Spring Boot, conexão com PostgreSQL, módulo de **Categorias** |
| Renata Oliveira | Back-end | Módulo de **Movimentações** (entrada/saída) e consulta de **estoque baixo** |
| Luis Felipe Bezerra | Back-end | Módulo de **Produtos** (CRUD, validações, código de barras) |
| Mariana Oliveira | Front-end | Estrutura e navegação do Angular, **Dashboard**, **Catálogo** e layout responsivo |
| Lorena Torres | Front-end | Telas de **Produtos** e **Categorias**, organização do repositório e publicação |
| José Luis Felipe | Front-end | Tela/modal de **Movimentações** (entrada e saída) |

---

## 1. Descrição do projeto

### Objetivo

Oferecer a um supermercado um controle simples e confiável do estoque: saber o que
há em estoque, quanto entrou e saiu, e quais itens precisam de reposição — com um
histórico auditable de todas as movimentações.

### Funcionalidades implementadas

- **Categorias** — cadastro, listagem (com busca e contagem de produtos), edição e exclusão.
- **Produtos** — cadastro com código de barras, preço, estoque mínimo e categoria; listagem com busca por nome; edição e exclusão.
- **Movimentações** — registro de **entradas** e **saídas** por produto, com observação; o saldo do produto é sempre atualizado junto com o histórico.
- **Alertas** — consulta de produtos com estoque igual ou inferior ao mínimo (`estoque baixo`), incluindo itens zerados.
- **Dashboard** (front) — total de produtos, unidades em estoque, alertas e últimas movimentações, todos calculados a partir da API.
- **Erros padronizados** — toda falha devolve JSON com `status`, `mensagem` e, em validação, o mapa de campos, para o front exibir mensagens claras.

### Regras de negócio

| Regra | Onde |
|---|---|
| Nome de categoria é obrigatório, único (sem diferenciar maiúsculas) e tem de 2 a 80 caracteres | `CategoriaService` / `CategoriaRequestDTO` |
| Não é possível excluir uma categoria que ainda possui produtos | `CategoriaService.excluir` |
| Produto exige nome, categoria existente e estoque mínimo ≥ 0; preço ≥ 0 quando informado | `ProdutoRequestDTO` / `ProdutoService` |
| Código de barras é opcional, mas não pode se repetir entre produtos (inclusive na edição) | `ProdutoService.validarCodigoBarras*` |
| **O saldo do produto só muda por meio de movimentações** — o cadastro cria o produto com saldo 0 e a edição não altera o saldo | `ProdutoService.criar/atualizar` |
| Movimentação exige quantidade inteira > 0 e produto existente | `MovimentacaoRequestDTO` / `MovimentacaoService` |
| Uma **saída** não pode ser maior que o saldo disponível | `MovimentacaoService.registrarSaida` |
| Não é possível excluir um produto que já possui movimentações (preserva o histórico) | `ProdutoService.excluir` |
| Produto está com **estoque baixo** quando `quantidadeEmEstoque <= estoqueMinimo` | `ProdutoRepository.findProdutosComEstoqueBaixo` |

---

## 2. Tecnologias e versões

| Tecnologia | Versão | Uso |
|---|---|---|
| Java (JDK) | **21** | Linguagem / runtime (`java.version=21`) |
| Spring Boot | **4.1.2** | Framework web (Spring MVC), Spring Data JPA, Bean Validation |
| Hibernate ORM | 7.4.x (gerenciado pelo Spring Boot) | Mapeamento objeto-relacional |
| PostgreSQL | **17** | Banco de dados da aplicação |
| H2 Database | 2.4.x | Banco em memória **apenas nos testes automatizados** |
| Maven | 3.10.0 via **Maven Wrapper** (`mvnw`) | Build — não é preciso instalar o Maven |
| JUnit 5, Spring Boot Test, MockMvc, Hamcrest | gerenciadas pelo Spring Boot | 21 testes de integração |
| Git / GitHub | — | Versionamento, branches e pull requests |

Front-end (repositório separado): **Angular 21.2**, **TypeScript 5.9**, **Node.js 20.19+**, RxJS 7.8.

---

## 3. Pré-requisitos

- **JDK 21** instalado e no `PATH` (`java -version` deve mostrar `21.x`)
- **PostgreSQL 17** rodando localmente (usuário padrão `postgres`)
- **Git**
- Para rodar o front: **Node.js 20.19+** e `npm`

---

## 4. Como configurar e executar

### 4.1 Clonar o repositório

```bash
git clone https://github.com/gaahtenorio/sistema-estoque-backend.git
cd sistema-estoque-backend
```

### 4.2 Criar o banco de dados

No `psql` ou no pgAdmin, execute **uma única vez**:

```sql
CREATE DATABASE estoque WITH ENCODING 'UTF8' TEMPLATE template0;
```

O script completo está em [`db/create-database.sql`](db/create-database.sql).
As **tabelas são criadas automaticamente** pelo Hibernate na primeira execução
(`spring.jpa.hibernate.ddl-auto=update`); o script traz os `CREATE TABLE` só como
referência da modelagem.

### 4.3 Configurar a conexão (variáveis de ambiente)

Nenhuma senha fica no repositório. Os valores abaixo são os **padrões** e podem ser
sobrescritos por variáveis de ambiente:

| Variável | Padrão | Descrição |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/estoque` | URL JDBC do banco |
| `DB_USER` | `postgres` | Usuário do PostgreSQL |
| `DB_PASSWORD` | `postgres` | Senha do PostgreSQL |
| `SERVER_PORT` | `8080` | Porta da API |

```bash
# Linux / macOS
export DB_URL=jdbc:postgresql://localhost:5432/estoque
export DB_USER=postgres
export DB_PASSWORD=sua_senha
```

```powershell
# Windows PowerShell
$env:DB_URL="jdbc:postgresql://localhost:5432/estoque"
$env:DB_USER="postgres"
$env:DB_PASSWORD="sua_senha"
```

Se o seu PostgreSQL usa exatamente os padrões, nenhuma variável é obrigatória.

### 4.4 Subir a API

```bash
./mvnw spring-boot:run          # Linux / macOS
mvnw.cmd spring-boot:run        # Windows
```

A API sobe em **http://localhost:8080**. Teste no navegador:
`http://localhost:8080/api/categorias` → deve devolver `[]` (ou os dados do banco).

### 4.5 Rodar o front-end

Em outra pasta/terminal:

```bash
git clone https://github.com/lorena-torres07/sistema-estoque-front.git
cd sistema-estoque-front
npm ci
npm start
```

Abra **http://localhost:4200**. O servidor de desenvolvimento do Angular usa o
`proxy.conf.json` para encaminhar todas as chamadas `/api/**` para a API na porta 8080.

### 4.6 Rodar os testes automatizados

```bash
./mvnw test                     # Linux / macOS
mvnw.cmd test                   # Windows
```

Resultado esperado: `Tests run: 21, Failures: 0, Errors: 0, Skipped: 0`.
Os testes usam **H2 em memória** (perfil `test`): não precisam do PostgreSQL ligado
e não alteram nenhum banco compartilhado.

---

## 5. Como o front-end se comunica com o back-end

```
Angular (localhost:4200)  ──/api/**──►  proxy.conf.json (ng serve)  ──►  Spring Boot (localhost:8080)
```

- O Angular usa a **base relativa `/api`** em todas as chamadas (`src/app/services/catalogo-api.ts` e `dashboard-api.ts`).
- Em desenvolvimento, o `proxy.conf.json` do Angular redireciona `/api/**` para `http://127.0.0.1:8080`, evitando problemas de CORS.
- O back-end também libera CORS para `http://localhost:4200` e `http://127.0.0.1:4200` em `/api/**` ([`CorsConfig.java`](src/main/java/com/supermercado/estoque/config/CorsConfig.java)), permitindo chamadas diretas se o front for configurado com a URL completa.
- Respostas de erro seguem um formato único (`ErroResponse`), e o Angular exibe o campo `mensagem` ao usuário.

### Endpoints consumidos por tela

| Tela (Angular) | Endpoints utilizados |
|---|---|
| **Dashboard** | `GET /api/produtos` · `GET /api/produtos/estoque-baixo` · `GET /api/movimentacoes` |
| **Catálogo** (consulta) | `GET /api/produtos` · `GET /api/categorias` |
| **Produtos** (gestão) | `GET /api/produtos` · `POST /api/produtos` · `PUT /api/produtos/{id}` · `DELETE /api/produtos/{id}` · `GET /api/categorias` |
| **Categorias** (gestão) | `GET /api/categorias` · `POST /api/categorias` · `PUT /api/categorias/{id}` · `DELETE /api/categorias/{id}` · `GET /api/produtos` (contagem por categoria) |
| **Movimentação** (entrada/saída) | `POST /api/movimentacoes/entrada` · `POST /api/movimentacoes/saida` · `GET /api/produtos` (lista de produtos) |

---

## 6. Endpoints da API

Base: `http://localhost:8080`. Conteúdo e respostas em JSON. Campos nulos são omitidos.
Datas no formato ISO-8601 (ex.: `2026-11-29T14:00:00`).

### 6.1 Categorias — `docs/API-CATEGORIAS.md`

| Método | Endpoint | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| GET | `/api/categorias` | Lista categorias ordenadas por nome; aceita `?busca=` | 200 | — |
| GET | `/api/categorias/{id}` | Busca categoria por id | 200 | 404 |
| POST | `/api/categorias` | Cadastra categoria | 201 + `Location` | 400, 409 |
| PUT | `/api/categorias/{id}` | Atualiza categoria | 200 | 400, 404, 409 |
| DELETE | `/api/categorias/{id}` | Exclui categoria (bloqueado se houver produtos) | 204 | 404, 409 |

### 6.2 Produtos

| Método | Endpoint | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| GET | `/api/produtos` | Lista produtos; aceita `?busca=` (parte do nome) | 200 | — |
| GET | `/api/produtos/{id}` | Busca produto por id | 200 | 404 |
| POST | `/api/produtos` | Cadastra produto (saldo inicial **0**) | 201 + `Location` | 400, 404, 409 |
| PUT | `/api/produtos/{id}` | Atualiza dados cadastrais (não altera o saldo) | 200 | 400, 404, 409 |
| DELETE | `/api/produtos/{id}` | Exclui produto (bloqueado se houver movimentações) | 204 | 404, 409 |

### 6.3 Movimentações e estoque — `docs/API-MOVIMENTACOES.md`

| Método | Endpoint | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/api/movimentacoes/entrada` | Registra entrada e soma ao saldo | 201 + `Location` | 400, 404, 409 |
| POST | `/api/movimentacoes/saida` | Registra saída e subtrai do saldo | 201 + `Location` | 400, 404, 409 |
| GET | `/api/movimentacoes` | Histórico (mais recentes primeiro); aceita `?produtoId=` e `?tipo=ENTRADA\|SAIDA` | 200 | 400, 404 |
| GET | `/api/movimentacoes/produto/{produtoId}` | Histórico de um produto | 200 | 404 |
| GET | `/api/produtos/estoque-baixo` | Produtos com `quantidadeEmEstoque <= estoqueMinimo` | 200 | — |

### 6.4 Exemplos de JSON

**`POST /api/categorias`**

```json
{ "nome": "Bebidas", "descricao": "Sucos e refrigerantes" }
```

```json
{ "id": 1, "nome": "Bebidas", "descricao": "Sucos e refrigerantes", "quantidadeProdutos": 0 }
```

**`POST /api/produtos`**

```json
{
  "nome": "Refrigerante Cola 2L",
  "codigoBarras": "7894900011517",
  "preco": 8.49,
  "estoqueMinimo": 5,
  "categoriaId": 1
}
```

```json
{
  "id": 1, "nome": "Refrigerante Cola 2L", "codigoBarras": "7894900011517",
  "preco": 8.49, "quantidadeEmEstoque": 0, "estoqueMinimo": 5,
  "categoriaId": 1, "categoriaNome": "Bebidas"
}
```

**`POST /api/movimentacoes/entrada`** (saída usa o mesmo corpo em `/saida`)

```json
{ "produtoId": 1, "quantidade": 15, "observacao": "Compra fornecedor" }
```

```json
{
  "id": 1, "produtoId": 1, "produtoNome": "Refrigerante Cola 2L",
  "tipo": "ENTRADA", "quantidade": 15, "estoqueAtual": 15,
  "dataMovimentacao": "2026-11-29T14:00:00", "observacao": "Compra fornecedor"
}
```

**Resposta de erro (formato único `ErroResponse`)**

```json
{
  "dataHora": "2026-11-29T14:05:00",
  "status": 409,
  "erro": "Regra de negócio violada",
  "mensagem": "Quantidade solicitada (50) maior que o estoque disponível (15) para o produto 'Refrigerante Cola 2L'.",
  "caminho": "/api/movimentacoes/saida"
}
```

Em erros de validação (400) há também o objeto `campos` com uma mensagem por campo:

```json
{
  "status": 400, "erro": "Dados inválidos",
  "mensagem": "Um ou mais campos estão inválidos",
  "campos": { "nome": "O nome do produto é obrigatório" }
}
```

---

## 7. Estrutura do projeto

```
sistema-estoque-backend/
├── db/
│   └── create-database.sql            # criação do banco + referência da modelagem
├── docs/
│   ├── API-CATEGORIAS.md             # contrato detalhado de categorias
│   └── API-MOVIMENTACOES.md          # contrato detalhado de movimentações e estoque
├── mvnw / mvnw.cmd                   # Maven Wrapper (não é preciso instalar Maven)
├── pom.xml                           # dependências e versões
└── src/
    ├── main/
    │   ├── java/com/supermercado/estoque/
    │   │   ├── EstoqueApplication.java          # classe principal (@SpringBootApplication)
    │   │   ├── config/CorsConfig.java           # CORS para o Angular (localhost:4200)
    │   │   ├── controller/                      # endpoints REST
    │   │   │   ├── CategoriaController.java     # /api/categorias
    │   │   │   ├── ProdutoController.java       # /api/produtos
    │   │   │   └── MovimentacaoController.java  # /api/movimentacoes e /api/produtos/estoque-baixo
    │   │   ├── dto/                             # registros de entrada/saída da API
    │   │   │   ├── CategoriaRequestDTO / CategoriaResponseDTO
    │   │   │   ├── ProdutoRequestDTO / ProdutoResponseDTO / ProdutoEstoqueBaixoDTO
    │   │   │   └── MovimentacaoRequestDTO / MovimentacaoResponseDTO
    │   │   ├── exception/                       # erros padronizados
    │   │   │   ├── GlobalExceptionHandler.java   # 400/404/409/500 em JSON
    │   │   │   ├── ErroResponse.java
    │   │   │   ├── RegraDeNegocioException.java (409)
    │   │   │   └── RecursoNaoEncontradoException.java (404)
    │   │   ├── model/                           # entidades JPA
    │   │   │   ├── Categoria.java · Produto.java · Movimentacao.java · TipoMovimentacao.java
    │   │   ├── repository/                      # acesso a dados (Spring Data JPA)
    │   │   │   ├── CategoriaRepository · ProdutoRepository · MovimentacaoRepository
    │   │   └── service/                         # regras de negócio
    │   │       ├── CategoriaService · ProdutoService · MovimentacaoService
    │   └── resources/application.properties     # porta, PostgreSQL, JPA (sem senhas)
    └── test/
        ├── java/com/supermercado/estoque/
        │   ├── EstoqueApplicationTests.java                    # contexto sobe
        │   └── controller/
        │       ├── CategoriaControllerIntegrationTest.java     # 8 testes
        │       ├── ProdutoControllerIntegrationTest.java       # 7 testes
        │       └── MovimentacaoControllerIntegrationTest.java  # 5 testes
        └── resources/application-test.properties               # H2 em memória
```

Camadas: **controller** (HTTP) → **service** (regras) → **repository** (persistência). DTOs isolam a API das entidades; exceções de domínio são convertidas em respostas HTTP pelo `GlobalExceptionHandler`.

---

## 8. Testes automatizados

| Classe | Testes | O que cobre |
|---|---|---|
| `CategoriaControllerIntegrationTest` | 8 | cadastro, validação de nome, duplicidade, edição, exclusão bloqueada com produtos, 404 |
| `ProdutoControllerIntegrationTest` | 7 | cadastro com saldo 0, código de barras duplicado, validação, busca por nome, exclusão permitida, exclusão bloqueada com movimentações, 404 |
| `MovimentacaoControllerIntegrationTest` | 5 | entrada soma saldo, saída subtrai, saída acima do saldo → 409, quantidade inválida → 400, histórico e estoque baixo |
| `EstoqueApplicationTests` | 1 | o contexto do Spring Boot carrega |
| **Total** | **21** | |

Os testes são de **integração**: sobem a aplicação inteira com H2 em memória e fazem
requisições reais via `MockMvc`.

---

## 9. Fluxo de trabalho no GitHub

- A branch principal é **`main`** e sempre deve estar compilando e com os testes verdes.
- Cada entrega é feita em uma branch própria (`feat/...`, `fix/...`, `docs/...`), aberta via **Pull Request** e revisada por outro integrante antes do merge.
- Antes de cada PR, rodar `./mvnw test`.
- Mensagens de commit no padrão `tipo: descrição` (`feat:`, `fix:`, `docs:`, `chore:`).

---

## 10. Observações para o time

- `spring.jpa.hibernate.ddl-auto=update`: **mudou uma entidade, avise no grupo** — a alteração é aplicada no banco de todo mundo na próxima execução. Em um passo futuro, migrar para Flyway.
- Nenhuma senha fica no repositório; usem as variáveis `DB_*`.
- Os nomes dos campos JSON estão documentados em `docs/API-CATEGORIAS.md` e `docs/API-MOVIMENTACOES.md` — o front não deve inventar outros nomes.
- O saldo de um produto **só** muda por `POST /api/movimentacoes/*`; manter essa regra é o que garante que o Dashboard bata com o histórico.
