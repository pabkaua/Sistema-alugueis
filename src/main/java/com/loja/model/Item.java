package com.loja.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "item")
public class Item {
    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "taxa_diaria", precision = 10, scale = 2, nullable = false)
    private BigDecimal taxaDiaria;

    @Column(name = "valor_reposicao", precision = 10, scale = 2, nullable = false)
    private BigDecimal valorReposicao;

    @Column(name = "status", nullable = false)
    private String status;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fornecedor_id", nullable = false)
    private Fornecedor fornecedor;

    @Column(name = "historico", nullable = false)
    private boolean historico;

    public Item(String id, String nome, BigDecimal taxaDiaria, BigDecimal valorReposicao, String status, Categoria categoria, Fornecedor fornecedor){
        this.id = id;
        this.nome = nome;
        this.taxaDiaria = taxaDiaria;
        this.valorReposicao = valorReposicao;
        this.status = status;
        this.categoria = categoria;
        this.fornecedor = fornecedor;
        this.historico = false;
    }
    public Item(){}

    public String getId() {
        return id;
    }
    public String getNome() {
        return nome;
    }
    public BigDecimal getTaxaDiaria() {
        return taxaDiaria;
    }
    public BigDecimal getValorReposicao() {
        return valorReposicao;
    }
    public String getStatus() {
        return status;
    }
    public Categoria getCategoria() {
        return categoria;
    }
    public Fornecedor getFornecedor() {
        return fornecedor;
    }
    public boolean hasHistorico(){
        return this.historico;
    }

    public void setId(String id) {
        this.id = id;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public void setTaxaDiaria(BigDecimal taxaDiaria) {
        this.taxaDiaria = taxaDiaria;
    }
    public void setValorReposicao(BigDecimal valorReposicao) {
        this.valorReposicao = valorReposicao;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }
    public void setHistorico(boolean historico) {
        this.historico = historico;
    }
}

