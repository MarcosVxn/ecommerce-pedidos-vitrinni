package com.ecommerce.pedidos.vitrinni.model.Order;

import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "item_pedido")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(nullable = false)
    private int quantidade;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    protected ItemPedido() {
    }

    public ItemPedido(Produto produto, int quantidade, BigDecimal preco) {
        setProduto(produto);
        setQuantidade(quantidade);
        setPreco(preco);
    }

    public Produto getProduto() {
        return produto;
    }

    public Long getId() {
        return id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    void associarPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    private void validarProduto(Produto produto){
        if (produto == null){
            throw new IllegalArgumentException("Produto Invalido");
        }
    }

    private void setProduto(Produto produto) {
        validarProduto(produto);
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    private void validarQuantidade(int quantidade){
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade inválida. Informe um valor maior que zero."
            );
        }
    }

    private void setQuantidade(int quantidade) {
        validarQuantidade(quantidade);
        this.quantidade = quantidade;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    private void validarPreco(BigDecimal preco){
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Preço inválido");
        }
    }

    private void setPreco(BigDecimal preco) {
        validarPreco(preco);
        this.preco = preco;
    }

    public BigDecimal calcularValorTotal(){
        return preco.multiply(BigDecimal.valueOf(quantidade));
    }

    @Override
    public String toString() {
        return String.format(
                "ItemPedido{produto=%s, quantidade=%d, preco=R$ %.2f, valorTotal=R$ %.2f}",
                produto,
                quantidade,
                preco,
                calcularValorTotal()
        );
    }
}
