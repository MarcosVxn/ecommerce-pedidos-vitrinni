package com.ecommerce.pedidos.vitrinni.repository;

import com.ecommerce.pedidos.vitrinni.model.Order.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {
    List<ItemPedido> findByPedido_Id(Long pedidoId);
}
