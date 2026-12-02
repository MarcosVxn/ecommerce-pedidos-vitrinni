package com.ecommerce.pedidos.vitrinni.service;

import com.ecommerce.pedidos.vitrinni.exceptions.ProdutoNaoEncontrado;
import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import com.ecommerce.pedidos.vitrinni.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {
    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Produto salvar(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não informado.");
        }
        return repository.save(produto);
    }

    @Transactional
    public Produto atualizar(Long id, Produto dados) throws ProdutoNaoEncontrado {
        Produto produto = buscarQualquer(id);
        produto.setCodigo(dados.getCodigo());
        produto.setNome(dados.getNome());
        produto.setDescricao(dados.getDescricao());
        produto.setPreco(dados.getPreco());
        produto.setQuantidade(dados.getQuantidadeEmEstoque());
        produto.setImagemUrl(dados.getImagemUrl()); // PUT substitui: omitir remove a imagem, como em descricao
        return repository.save(produto);
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) throws ProdutoNaoEncontrado {
        validarId(id);
        return repository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new ProdutoNaoEncontrado(String.valueOf(id)));
    }

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        return repository.findAllByAtivoTrue();
    }

    @Transactional(readOnly = true)
    public List<Produto> buscarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome não informado.");
        }
        return repository.findByNomeContainingIgnoreCaseAndAtivoTrue(nome.trim());
    }

    @Transactional
    public void inativar(Long id) throws ProdutoNaoEncontrado {
        Produto produto = buscarQualquer(id);
        produto.setAtivo(false);
    }

    @Transactional
    public void reativar(Long id) throws ProdutoNaoEncontrado {
        Produto produto = buscarQualquer(id);
        produto.setAtivo(true);
    }

    private Produto buscarQualquer(Long id) throws ProdutoNaoEncontrado {
        validarId(id);
        return repository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontrado(String.valueOf(id)));
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID do produto inválido.");
        }
    }
}
