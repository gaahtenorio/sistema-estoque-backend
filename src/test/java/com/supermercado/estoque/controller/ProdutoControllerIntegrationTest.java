package com.supermercado.estoque.controller;

import com.supermercado.estoque.model.Categoria;
import com.supermercado.estoque.model.Produto;
import com.supermercado.estoque.repository.CategoriaRepository;
import com.supermercado.estoque.repository.MovimentacaoRepository;
import com.supermercado.estoque.repository.ProdutoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração da API de produtos.
 * Rodam com H2 em memória: não precisam do PostgreSQL ligado.
 *
 * <p>Execute com: {@code ./mvnw test}</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProdutoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private MovimentacaoRepository movimentacaoRepository;

    private Categoria categoriaSalva;

    @BeforeEach
    void limparBase() {
        movimentacaoRepository.deleteAll();
        produtoRepository.deleteAll();
        categoriaRepository.deleteAll();
        categoriaSalva = categoriaRepository.save(new Categoria("Bebidas", "Sucos e refrigerantes"));
    }

    /** Limpa ao final de cada teste para não deixar movimentações órfãs para as outras suítes. */
    @AfterEach
    void limparAposTeste() {
        movimentacaoRepository.deleteAll();
        produtoRepository.deleteAll();
        categoriaRepository.deleteAll();
    }

    private String jsonProduto(String nome, String codigoBarras) {
        return """
                {"nome": "%s", "codigoBarras": %s, "preco": 8.99, "estoqueMinimo": 5, "categoriaId": %d}
                """.formatted(nome, codigoBarras == null ? "null" : "\"" + codigoBarras + "\"",
                categoriaSalva.getId());
    }

    @Test
    @DisplayName("POST /api/produtos deve cadastrar com saldo zero e devolver 201 com Location")
    void deveCadastrarProdutoComSaldoZero() throws Exception {
        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonProduto("  Refrigerante Cola 2L  ", "7894900011517")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/produtos/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Refrigerante Cola 2L"))
                .andExpect(jsonPath("$.codigoBarras").value("7894900011517"))
                .andExpect(jsonPath("$.quantidadeEmEstoque").value(0))
                .andExpect(jsonPath("$.categoriaId").value(categoriaSalva.getId()))
                .andExpect(jsonPath("$.categoriaNome").value("Bebidas"));
    }

    @Test
    @DisplayName("POST /api/produtos com código de barras repetido deve devolver 409")
    void deveRecusarCodigoDeBarrasDuplicado() throws Exception {
        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonProduto("Refrigerante Cola 2L", "7894900011517")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonProduto("Outro produto", "7894900011517")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem", containsString("código de barras")));
    }

    @Test
    @DisplayName("POST /api/produtos sem nome deve devolver 400 com mensagem por campo")
    void deveRecusarProdutoSemNome() throws Exception {
        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonProduto("  ", null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.nome", containsString("obrigatório")));
    }

    @Test
    @DisplayName("GET /api/produtos?busca= deve filtrar pelo nome ignorando maiúsculas/minúsculas")
    void deveBuscarProdutoPorNome() throws Exception {
        produtoRepository.save(new Produto("Refrigerante Cola 2L", categoriaSalva, 10, 5));
        produtoRepository.save(new Produto("Suco de Laranja 1L", categoriaSalva, 10, 5));

        mockMvc.perform(get("/api/produtos").param("busca", "cola"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Refrigerante Cola 2L"));
    }

    @Test
    @DisplayName("DELETE /api/produtos/{id} sem movimentações deve excluir e devolver 204")
    void deveExcluirProdutoSemMovimentacoes() throws Exception {
        Produto produto = produtoRepository.save(new Produto("Refrigerante Cola 2L", categoriaSalva, 0, 5));

        mockMvc.perform(delete("/api/produtos/" + produto.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("DELETE /api/produtos/{id} com movimentações deve bloquear com 409 e mensagem clara")
    void deveBloquearExclusaoDeProdutoComMovimentacoes() throws Exception {
        Produto produto = produtoRepository.save(new Produto("Refrigerante Cola 2L", categoriaSalva, 0, 5));

        mockMvc.perform(post("/api/movimentacoes/entrada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"produtoId": %d, "quantidade": 10, "observacao": "Estoque inicial"}
                                """.formatted(produto.getId())))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/produtos/" + produto.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem", containsString("movimentação")))
                .andExpect(jsonPath("$.mensagem", containsString("Refrigerante Cola 2L")));

        // O produto continua existindo, com o saldo e o histórico preservados.
        mockMvc.perform(get("/api/produtos/" + produto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeEmEstoque").value(10));
    }

    @Test
    @DisplayName("DELETE /api/produtos/{id} inexistente deve devolver 404")
    void deveDevolver404AoExcluirProdutoInexistente() throws Exception {
        mockMvc.perform(delete("/api/produtos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}