package com.ecommerce.pedidos.vitrinni.repository;

import com.ecommerce.pedidos.vitrinni.model.Order.Pedido;
import com.ecommerce.pedidos.vitrinni.model.Order.SituacaoPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    @Override
    @EntityGraph(attributePaths = {"itens", "itens.produto"})
    java.util.Optional<Pedido> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"itens", "itens.produto"})
    List<Pedido> findAll();

    @EntityGraph(attributePaths = {"itens", "itens.produto"})
    List<Pedido> findByCliente_Id(Long clienteId);

    @EntityGraph(attributePaths = {"itens", "itens.produto"})
    List<Pedido> findBySituacao(SituacaoPedido situacao);
}
