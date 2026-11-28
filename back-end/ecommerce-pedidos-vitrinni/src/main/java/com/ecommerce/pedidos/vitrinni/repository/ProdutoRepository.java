package com.ecommerce.pedidos.vitrinni.repository;

import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    Optional<Produto> findByIdAndAtivoTrue(Long id);
    Optional<Produto> findByCodigoAndAtivoTrue(String codigo);
    List<Produto> findAllByAtivoTrue();
    List<Produto> findByNomeContainingIgnoreCaseAndAtivoTrue(String nome);
}
