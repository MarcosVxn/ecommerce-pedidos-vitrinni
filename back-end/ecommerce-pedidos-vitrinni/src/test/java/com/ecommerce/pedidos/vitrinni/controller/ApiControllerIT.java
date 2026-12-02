package com.ecommerce.pedidos.vitrinni.controller;

import com.ecommerce.pedidos.vitrinni.exceptions.PedidoNaoEncontradoException;
import com.ecommerce.pedidos.vitrinni.exceptions.ProdutoNaoEncontrado;
import com.ecommerce.pedidos.vitrinni.model.Client.Cliente;
import com.ecommerce.pedidos.vitrinni.model.Client.Endereco;
import com.ecommerce.pedidos.vitrinni.model.Order.Pedido;
import com.ecommerce.pedidos.vitrinni.model.Product.Produto;
import com.ecommerce.pedidos.vitrinni.service.ClienteService;
import com.ecommerce.pedidos.vitrinni.service.PedidoService;
import com.ecommerce.pedidos.vitrinni.service.ProdutoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ProdutoController.class, ClienteController.class, PedidoController.class})
@DisplayName("Contrato HTTP da API")
class ApiControllerIT {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProdutoService produtoService;

    @MockitoBean
    private ClienteService clienteService;

    @MockitoBean
    private PedidoService pedidoService;

    @Test
    @DisplayName("POST produto retorna 201 e Location")
    void criaProduto() throws Exception {
        Produto produto = org.mockito.Mockito.mock(Produto.class);
        when(produto.getId()).thenReturn(42L);
        when(produto.getCodigo()).thenReturn("P1");
        when(produto.getNome()).thenReturn("Notebook");
        when(produto.getDescricao()).thenReturn("Descrição");
        when(produto.getPreco()).thenReturn(new BigDecimal("100.00"));
        when(produto.getQuantidadeEmEstoque()).thenReturn(5);
        when(produto.isAtivo()).thenReturn(true);
        when(produto.getImagemUrl()).thenReturn("https://cdn.exemplo.com/p1.jpg");
        when(produtoService.salvar(any(Produto.class))).thenReturn(produto);

        mvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"codigo":"P1","nome":"Notebook","descricao":"Descrição","preco":100,"quantidadeEmEstoque":5,
                                 "imagemUrl":"https://cdn.exemplo.com/p1.jpg"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/produtos/42"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.estoque").value(5))
                .andExpect(jsonPath("$.imagemUrl").value("https://cdn.exemplo.com/p1.jpg"));
    }

    @Test
    @DisplayName("POST produto com imagemUrl não-http retorna 400 no campo")
    void rejeitaImagemUrlInvalida() throws Exception {
        mvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"P1\",\"nome\":\"N\",\"preco\":1,\"quantidadeEmEstoque\":1,\"imagemUrl\":\"ftp://x/a.jpg\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0].campo").value("imagemUrl"));
    }

    @Test
    @DisplayName("POST produto inválido retorna 400 com campos")
    void rejeitaProdutoInvalido() throws Exception {
        mvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"\",\"nome\":\"\",\"preco\":0,\"quantidadeEmEstoque\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos").isArray());
    }

    @Test
    @DisplayName("GET produto inexistente retorna 404")
    void produtoNaoEncontrado() throws Exception {
        when(produtoService.buscarPorId(99L)).thenThrow(new ProdutoNaoEncontrado("99"));

        mvc.perform(get("/produtos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.caminho").value("/produtos/99"));
    }

    @Test
    @DisplayName("DELETE produto retorna 204 sem corpo")
    void removeProduto() throws Exception {
        doNothing().when(produtoService).inativar(7L);

        mvc.perform(delete("/produtos/7"))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$").doesNotExist());
    }

    @Test
    @DisplayName("GET cliente retorna DTO sem entidade JPA")
    void buscaCliente() throws Exception {
        Cliente cliente = new Cliente("Ana", "12345678900", "ana@exemplo.com", "11999999999",
                new Endereco("Rua A", "10", "Centro", "São Paulo", "SP", "01000-000"));
        when(clienteService.buscarPorId(1L)).thenReturn(cliente);

        mvc.perform(get("/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana"))
                .andExpect(jsonPath("$.email").value("ana@exemplo.com"));
    }

    @Test
    @DisplayName("GET pedido inexistente retorna 404")
    void pedidoNaoEncontrado() throws Exception {
        when(pedidoService.buscarPorId(8L)).thenThrow(new PedidoNaoEncontradoException("8"));

        mvc.perform(get("/pedidos/8"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("GET lista de produtos retorna 200")
    void listaProdutos() throws Exception {
        Produto produto = org.mockito.Mockito.mock(Produto.class);
        when(produto.getId()).thenReturn(1L);
        when(produto.getCodigo()).thenReturn("P1");
        when(produto.getNome()).thenReturn("Produto");
        when(produto.getPreco()).thenReturn(BigDecimal.TEN);
        when(produto.getQuantidadeEmEstoque()).thenReturn(2);
        when(produto.isAtivo()).thenReturn(true);
        when(produtoService.listarTodos()).thenReturn(List.of(produto));

        mvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("P1"));
    }
}
