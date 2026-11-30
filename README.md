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
histórico confiável de todas as movimentações.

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