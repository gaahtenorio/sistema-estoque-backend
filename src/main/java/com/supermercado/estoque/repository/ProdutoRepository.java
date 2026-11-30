package com.supermercado.estoque.repository;

import com.supermercado.estoque.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /** Quantidade de produtos vinculados a uma categoria (usado no DTO e na exclusão). */
    long countByCategoriaId(Long categoriaId);

    /**
     * Busca parcial pelo nome, ignorando maiúsculas/minúsculas.
     * Usado em GET /api/produtos?busca=...
     */
    List<Produto> findByNomeContainingIgnoreCase(String nome);

    /**
     * Verifica se já existe um produto com o código de barras informado.
     * Usado no cadastro para impedir duplicidade.
     */
    boolean existsByCodigoBarras(String codigoBarras);

    /**
     * Verifica se o código de barras pertence a OUTRO produto (id diferente).
     * Usado na edição para impedir duplicidade desconsiderando o próprio registro.
     */
    boolean existsByCodigoBarrasAndIdNot(String codigoBarras, Long id);

    @Query("""
            SELECT p FROM Produto p
            JOIN FETCH p.categoria
            WHERE p.quantidadeEmEstoque <= p.estoqueMinimo
            ORDER BY p.quantidadeEmEstoque ASC, p.nome ASC
            """)
    List<Produto> findProdutosComEstoqueBaixo();
}