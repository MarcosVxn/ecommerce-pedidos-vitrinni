package com.ecommerce.pedidos.vitrinni.model.Order;


import com.ecommerce.pedidos.vitrinni.exceptions.PagamentoRecusadoException;
import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import com.ecommerce.pedidos.vitrinni.model.Payment.AutorizadorPagamento;
import com.ecommerce.pedidos.vitrinni.model.Payment.FormaPagamento;
import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import com.ecommerce.pedidos.vitrinni.exceptions.EstoqueInsuficienteException;
import com.ecommerce.pedidos.vitrinni.exceptions.PedidoInvalidoException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private int numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "data_pedido", nullable = false)
    private int data;

    @Transient
    private FormaPagamento formaPagamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoPedido situacao = SituacaoPedido.ABERTO;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(int numero, Cliente cliente, int data) {
        setNumero(numero);
        setData(data);
        setCliente(cliente);
    }

    private void validarNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("Número do pedido inválido");
        }
    }

    private void setNumero(int numero) {
        validarNumero(numero);
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }

    public Long getId() {
        return id;
    }

    private void validarPedidoAberto() throws PedidoInvalidoException {
        if (situacao != SituacaoPedido.ABERTO) {
            throw new PedidoInvalidoException(
                    "Operação não permitida. O pedido está " + situacao
            );
        }
    }

    private void validarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente é obrigatório");
        }
    }

    private void setCliente(Cliente cliente) {
        validarCliente(cliente);
        this.cliente = cliente;
    }

    public Cliente getCliente() {
        return cliente;
    }

    private void setData(int data) {
        this.data = data;
    }

    public int getData() {
        return data;
    }

    private void validarSituacao(SituacaoPedido situacao) {
        if (situacao == null) {
            throw new IllegalArgumentException("Situação do pedido é obrigatória");
        }
    }

    private void setSituacao(SituacaoPedido situacao) throws PedidoInvalidoException {
        validarSituacao(situacao);
        validarMudancaSituacao(situacao);
        this.situacao = situacao;
    }

    private void validarMudancaSituacao(SituacaoPedido novaSituacao)
            throws PedidoInvalidoException {

        if (situacao == SituacaoPedido.PAGO
                && novaSituacao != SituacaoPedido.PAGO) {

            throw new PedidoInvalidoException(
                    "Não é possível alterar a situação de um pedido pago."
            );
        }

        if (situacao == SituacaoPedido.CANCELADO
                && novaSituacao != SituacaoPedido.CANCELADO) {

            throw new PedidoInvalidoException(
                    "Não é possível alterar a situação de um pedido cancelado."
            );
        }
    }

    public SituacaoPedido getSituacao() {
        return situacao;
    }

    public List<ItemPedido> getItens() {
       return  List.copyOf(itens);
    }

    private void validarFormaPagamento(FormaPagamento formaPagamento){
        if (formaPagamento == null){
            throw new IllegalArgumentException("Forma de pagamento invalida");
        }
    }

    private void setFormaPagamento(FormaPagamento formaPagamento) {
        validarFormaPagamento(formaPagamento);
        this.formaPagamento = formaPagamento;
    }

    private void validarItens() throws PedidoInvalidoException {
        if (itens.isEmpty()) {
            throw new PedidoInvalidoException(
                    "Não é possível realizar o pagamento. O pedido não possui itens."
            );
        }
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void cancelarPedido() throws PedidoInvalidoException {

        validarPedidoAberto();

        for (ItemPedido item : itens) {
            item.getProduto().reporEstoque(item.getQuantidade());
        }

        setSituacao(SituacaoPedido.CANCELADO);
    }

    public void realizarPagamento(
            FormaPagamento formaPagamento,
            AutorizadorPagamento autorizador
    ) throws PedidoInvalidoException, PagamentoRecusadoException {

        validarPedidoAberto();

        validarFormaPagamento(formaPagamento);

        validarItens();

        validarValorPagamento(formaPagamento);

        formaPagamento.processar(autorizador);

        setFormaPagamento(formaPagamento);

        setSituacao(SituacaoPedido.PAGO);
    }

    public BigDecimal calcularValorTotal(){
        BigDecimal valorTotal = BigDecimal.ZERO;
        for (ItemPedido item : itens) {
            valorTotal = valorTotal.add(item.calcularValorTotal());
        }

        return valorTotal;
    }

    public void removeItem(ItemPedido item)
            throws PedidoInvalidoException {

        validarPedidoAberto();

        if (item == null) {
            throw new IllegalArgumentException("Item é obrigatório.");
        }

        if (itens.remove(item)) {
            item.associarPedido(null);
            item.getProduto().reporEstoque(item.getQuantidade());
        }
    }

    public void addItem(Produto produto, int quantidade)
            throws PedidoInvalidoException, EstoqueInsuficienteException {

        validarPedidoAberto();

        if (produto == null) {
            throw new IllegalArgumentException("Produto é obrigatório.");
        }

        ItemPedido novoItem = new ItemPedido(
                produto,
                quantidade,
                produto.getPreco()
        );

        produto.baixarEstoque(quantidade);

        novoItem.associarPedido(this);
        itens.add(novoItem);
    }

    private void validarValorPagamento(FormaPagamento formaPagamento) {

        BigDecimal valorPedido = calcularValorTotal();

        BigDecimal valorInformado = formaPagamento.getValorPagamento();

        if (valorInformado.compareTo(valorPedido) != 0) {
            throw new IllegalArgumentException(
                    "Valor do pagamento divergente. Esperado: R$ "
                            + valorPedido + ", informado: R$ " + valorInformado
            );
        }
    }

    @Override
    public String toString() {
        return String.format(
            "Pedido{numero=%d, cliente=%s, data=%d, situacao='%s', itens=%s}",
            numero,
            cliente,
            data,
            situacao,
            itens
    );
}
}
