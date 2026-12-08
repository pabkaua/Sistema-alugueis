package com.loja.model;
import jakarta.persistence.*;

@Entity
@Table(name = "usuario")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Usuario {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;
  private String nome;
  @Column(unique = true, nullable = false)
  private String login;
  private String senha;
  private boolean ativo;

  protected Usuario(String nome, String login, String senha) {
    this.nome = nome;
    this.login = login;
    this.senha = senha;
  }
  protected Usuario(){}

  public abstract String getPerfil();

  public String getId() {
    return id;
  }
  public String getNome() {
    return nome;
  }
  public String getLogin() {
    return login;
  }
  public String getSenha() {
    return senha;
  }
  public boolean isAtivo() {
    return ativo;
  }

  /**
   * @deprecated Mantido temporariamente apenas para compatibilidade com repositorios CSV e testes em memoria.
   * Sera removido quando ContratoAluguel/Item/Multa migrarem para JPA.
   */
  @Deprecated(forRemoval = true)
  public void setId(String id){
    this.id = id;
  }
  public void setNome(String nome) {
    this.nome = nome;
  }
  public void setLogin(String login) {
    this.login = login;
  }
  public void setSenha(String senha) {
    this.senha = senha;
  }
  public void setAtivo(boolean ativo) {
    this.ativo = ativo;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Usuario other)) return false;
    return id != null && other.id != null && id.equalsIgnoreCase(other.id);
  }

  @Override
  public int hashCode() {
    return id != null ? id.toLowerCase().hashCode() : System.identityHashCode(this);
  }
}
