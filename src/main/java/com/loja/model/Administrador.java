package com.loja.model;
import jakarta.persistence.*;
import jakarta.persistence.Table;

@Entity
@Table(name = "administrador")
public class Administrador extends Usuario {

    private int nivelAcesso;
    private String departamento;

    public Administrador(){}

    public Administrador(String nome, String login, String senha, int nivelAcesso, String departamento) {
        super(nome, login, senha);
        this.nivelAcesso = nivelAcesso;
        this.departamento = departamento;
    }

    public Administrador(String nome, String login, String senha) {
        this(nome, login, senha, 1, "Geral");
    }

    /** @deprecated usar construtor sem id (gerado automaticamente pelo JPA). */
    @Deprecated(forRemoval = true)
    public Administrador(String id, String nome, String login, String senha, int nivelAcesso, String departamento) {
        this(nome, login, senha, nivelAcesso, departamento);
        //legado
        setId(id);
    }

    /** @deprecated Usar construtor sem ID (gerado automaticamente pelo JPA). */
    @Deprecated(forRemoval = true)
    public Administrador(String id, String nome, String login, String senha) {
        this(nome, login, senha);
        //Legado
        setId(id);
    }

    @Override
    public String getPerfil(){
        return "ADMINISTRADOR";
    }

    public int getNivelAcesso(){
        return nivelAcesso;
    }
    public String getDepartamento(){
        return departamento;
    }

    public void setNivelAcesso(int nivelAcesso) {
        this.nivelAcesso = nivelAcesso;
    }
    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }
}
