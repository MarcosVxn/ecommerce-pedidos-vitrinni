package com.ecommerce.pedidos.vitrinni.controller;

import com.ecommerce.pedidos.vitrinni.dto.response.CampoInvalido;
import com.ecommerce.pedidos.vitrinni.dto.response.ErroResponse;
import com.ecommerce.pedidos.vitrinni.exceptions.ClienteNaoEncontradoException;
import com.ecommerce.pedidos.vitrinni.exceptions.EstoqueInsuficienteException;
import com.ecommerce.pedidos.vitrinni.exceptions.PagamentoRecusadoException;
import com.ecommerce.pedidos.vitrinni.exceptions.PedidoInvalidoException;
import com.ecommerce.pedidos.vitrinni.exceptions.PedidoNaoEncontradoException;
import com.ecommerce.pedidos.vitrinni.exceptions.ProdutoNaoEncontrado;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({ProdutoNaoEncontrado.class, ClienteNaoEncontradoException.class,
            PedidoNaoEncontradoException.class})
    ResponseEntity<ErroResponse> naoEncontrado(Exception exception, HttpServletRequest request) {
        return responder(HttpStatus.NOT_FOUND, "Não encontrado", exception.getMessage(), request, null);
    }

    @ExceptionHandler({EstoqueInsuficienteException.class, PagamentoRecusadoException.class,
            PedidoInvalidoException.class, DataIntegrityViolationException.class})
    ResponseEntity<ErroResponse> conflito(Exception exception, HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, "Conflito", exception.getMessage(), request, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException exception,
                                            HttpServletRequest request) {
        List<CampoInvalido> campos = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new CampoInvalido(error.getField(), error.getDefaultMessage()))
                .toList();
        return responder(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "Há campos inválidos na requisição", request, campos);
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErroResponse> requisicaoInvalida(Exception exception, HttpServletRequest request) {
        return responder(HttpStatus.BAD_REQUEST, "Requisição inválida", exception.getMessage(), request, null);
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<ErroResponse> persistencia(DataAccessException exception, HttpServletRequest request) {
        log.error("Falha de persistência em {}", request.getRequestURI(), exception);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Não foi possível concluir a operação.", request, null);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErroResponse> inesperada(Exception exception, HttpServletRequest request) {
        log.error("Falha inesperada em {}", request.getRequestURI(), exception);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Ocorreu um erro interno na aplicação.", request, null);
    }

    private ResponseEntity<ErroResponse> responder(HttpStatus status, String erro, String mensagem,
                                                   HttpServletRequest request, List<CampoInvalido> campos) {
        return ResponseEntity.status(status).body(new ErroResponse(status.value(), erro, mensagem,
                request.getRequestURI(), Instant.now(), campos));
    }
}
