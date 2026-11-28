package com.ecommerce.pedidos.vitrinni.repository;

import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByDocumento(String documento);
    Optional<Cliente> findByEmail(String email);
}
