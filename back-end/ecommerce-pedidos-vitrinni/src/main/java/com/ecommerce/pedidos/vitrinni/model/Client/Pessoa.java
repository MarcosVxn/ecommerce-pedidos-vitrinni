package com.ecommerce.pedidos.vitrinni.model.Client;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public sealed abstract class Pessoa permits Cliente, Funcionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(nullable = false, unique = true, length = 20)
    private String documento;

    protected Pessoa() {
    }

    protected Pessoa(String nome, String documento) {
        setNome(nome);
        setDocumento(documento);
    }

    public Long getId() {
        return id;
    }

    /**
     * * Define o nome da pessoa. * O nome não pode ser nulo ou vazio. * * @param
     * nome nome da pessoa * @throws IllegalArgumentException se o nome for nulo ou
     * vazio
     */

    public void setNome(String nome) {
        validarNome(nome);
        this.nome = nome.trim();
    }

    /**
     * * Define o documento da pessoa. * O documento não pode ser nulo ou vazio e
     * deve conter apenas números. * * @param documento documento da pessoa
     * * @throws IllegalArgumentException se o documento for inválido
     */

    public void setDocumento(String documento) {
        validarDocumento(documento);
        this.documento = documento.trim();
    }

    protected void validarDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("Documento inválido!");
        }

        String normalizedDocument = documento.trim();

        if (!normalizedDocument.matches("\\d+")) {
            throw new IllegalArgumentException(
                    "Documento deve conter apenas números!"
            );
        }

        this.documento = normalizedDocument;
    }

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é Obrigatório");
        }
    }

    public String getNome() {
        return this.nome;
    }

    public String getDocumento() {
        return this.documento;
    }

    public abstract String getIdentificacao();

}
