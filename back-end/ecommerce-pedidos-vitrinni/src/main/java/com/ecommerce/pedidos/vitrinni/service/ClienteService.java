package com.ecommerce.pedidos.vitrinni.service;

import com.ecommerce.pedidos.vitrinni.exceptions.ClienteNaoEncontradoException;
import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import com.ecommerce.pedidos.vitrinni.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {
    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Cliente salvar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não informado.");
        }
        return repository.save(cliente);
    }

    @Transactional
    public Cliente atualizar(Long id, Cliente dados) throws ClienteNaoEncontradoException {
        Cliente cliente = buscarPorId(id);
        cliente.setNome(dados.getNome());
        cliente.setDocumento(dados.getDocumento());
        cliente.setEmail(dados.getEmail());
        cliente.setTelefone(dados.getTelefone());
        cliente.setEndereco(dados.getEndereco());
        return repository.save(cliente);
    }

    @Transactional
    public Cliente atualizarEmail(Long id, String email) throws ClienteNaoEncontradoException {
        Cliente cliente = buscarPorId(id);
        cliente.setEmail(email);
        return repository.save(cliente);
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long id) throws ClienteNaoEncontradoException {
        validarId(id);
        return repository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException(String.valueOf(id)));
    }

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorEmail(String email) throws ClienteNaoEncontradoException {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-mail não informado.");
        }
        return repository.findByEmail(email.trim())
                .orElseThrow(() -> new ClienteNaoEncontradoException(email));
    }

    @Transactional
    public void remover(Long id) throws ClienteNaoEncontradoException {
        Cliente cliente = buscarPorId(id);
        repository.delete(cliente);
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID do cliente inválido.");
        }
    }
}
