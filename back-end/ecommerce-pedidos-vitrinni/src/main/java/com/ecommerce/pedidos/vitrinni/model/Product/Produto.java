package com.ecommerce.pedidos.vitrinni.model.Product;

import com.ecommerce.pedidos.vitrinni.exceptions.EstoqueInsuficienteException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URISyntaxException;

@Entity
@Table(name = "produto")
public class Produto {

    // Atributos
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String codigo;
    @Column(nullable = false, length = 160)
    private String nome;
    @Column(length = 500)
    private String descricao;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;
    @Column(name = "quantidade_estoque", nullable = false)
    private int quantidadeEmEstoque;

    @Column(nullable = false)
    private boolean ativo;

    // Só a URL externa; os bytes da imagem nunca vão para o banco.
    @Column(name = "imagem_url", length = 1000)
    private String imagemUrl;

    protected Produto() {
    }

    public Produto(String codigo, String nome, String descricao,
            BigDecimal preco, int quantidadeEmEstoque) {
        setCodigo(codigo);
        setNome(nome);
        setDescricao(descricao);
        setPreco(preco);
        setQuantidade(quantidadeEmEstoque);
        setAtivo(true);
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public Long getId() {
        return id;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    /** Opcional: vazio vira null (sem imagem); se informada, precisa ser http(s) com host. */
    public void setImagemUrl(String imagemUrl) {
        if (imagemUrl == null || imagemUrl.isBlank()) {
            this.imagemUrl = null;
            return;
        }
        String url = imagemUrl.trim();
        validarImagemUrl(url);
        this.imagemUrl = url;
    }

    private void validarImagemUrl(String url) {
        try {
            URI uri = new URI(url);
            String esquema = uri.getScheme();
            if (esquema != null && (esquema.equalsIgnoreCase("http") || esquema.equalsIgnoreCase("https"))
                    && uri.getHost() != null && url.length() <= 1000) {
                return;
            }
        } catch (URISyntaxException ignorada) {
            // cai na mensagem única abaixo
        }
        throw new IllegalArgumentException("A URL da imagem deve ser http ou https (até 1000 caracteres).");
    }

    public void setNome(String nome) {
        validarNome(nome);
        this.nome = nome.trim();
    }
    private void validarNome(String nome){
        if (nome == null || nome.isBlank()){
            throw new IllegalArgumentException("O nome é obrigatório ");
        }
    }


    public void setCodigo(String codigo) {
        validarCodigo(codigo);
        this.codigo = codigo.trim();
    }
    private void validarCodigo(String codigo){
        if (codigo == null || codigo.isBlank()){
            throw new IllegalArgumentException("O codigo é obrigatório ");
        }
    }
    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return this.nome;
    }

    public String getDescricao() {
        return this.descricao;
    }

    public boolean isAtivo() {
        return this.ativo;
    }

    public BigDecimal getPreco() {
        return this.preco;
    }

    public int getQuantidadeEmEstoque() {
        return quantidadeEmEstoque;
    }

    /**
     * * Define o preço do produto. * O preço deve ser maior que zero. * * @param
     * preco preço do produto * @throws IllegalArgumentException se o preço for
     * menor ou igual a zero
     */

    public void setPreco(BigDecimal preco) {
        validarPreco(preco);
        this.preco = preco;
    }

    private void validarPreco(BigDecimal preco) {
        if (preco == null) {
            throw new IllegalArgumentException(
                    "Preço não informado."
            );
        }

        if (preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero.");
        }
    }

    /**
     * * Define a quantidade disponível em estoque. * A quantidade deve ser maior
     * que zero. * * @param quantidadeEmEstoque quantidade disponível em estoque
     * * @throws IllegalArgumentException se a quantidade for menor ou igual a zero
     */

    public void setQuantidade(int quantidadeEmEstoque) {
        validarQuantidade(quantidadeEmEstoque);
        this.quantidadeEmEstoque = quantidadeEmEstoque;
    }

    private void validarQuantidade(int quantidadeEmEstoque) {
        if (quantidadeEmEstoque < 0) {
            throw new IllegalArgumentException("Estoque não pode ser negativo");
        }
    }

    public boolean temEstoqueDisponivel(int quantidadeDesejada) {
        return ativo && quantidadeDesejada > 0 && quantidadeEmEstoque >= quantidadeDesejada;
    }

    @Override
    public String toString() {
        return String.format("[%-10s] %-15s R$ %9s (%6d em estoque)", codigo, nome, preco, quantidadeEmEstoque);
    }

    public void baixarEstoque(int quantidade)
            throws EstoqueInsuficienteException {

        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero."
            );
        }

        if (quantidade > quantidadeEmEstoque) {
            throw new EstoqueInsuficienteException(
                    "Estoque insuficiente para " + nome +
                            ". Disponível: " + quantidadeEmEstoque +
                            ", solicitado: " + quantidade
            );
        }

        quantidadeEmEstoque -= quantidade;
    }

    public void reporEstoque(int quantidade) {

        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade para reposição deve ser maior que zero."
            );
        }

        quantidadeEmEstoque += quantidade;
    }


}
