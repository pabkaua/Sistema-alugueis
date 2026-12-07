package com.loja.repositories.db;

import com.loja.exceptions.PersistenciaException;
import com.loja.model.Administrador;
import com.loja.model.Cliente;
import com.loja.model.Funcionario;
import com.loja.model.Usuario;
import com.loja.repositories.JPAUtil;
import com.loja.repositories.interfaces.IUsuarioRepository;
import jakarta.persistence.EntityManager;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public class UsuarioRepositoryDB implements IUsuarioRepository {

    private static final Map<String, Class<? extends Usuario>> PERFIS_ENTIDADE = Map.of(
            "ADMINISTRADOR", Administrador.class,
            "FUNCIONARIO", Funcionario.class,
            "CLIENTE", Cliente.class
    );

    @Override
    public void salvar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }
        executarEmTransacao(em -> {
            em.persist(usuario);
            return null;
        }, "Erro ao salvar usuário no banco de dados.");
    }

    @Override
    public Usuario buscar(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return executarConsulta(
                em -> em.find(Usuario.class, id),
                "Erro ao buscar usuário por ID no banco de dados."
        );
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return executarConsulta(
                em -> em.createQuery(
                                "SELECT u FROM Usuario u WHERE LOWER(u.login) = LOWER(:email)",
                                Usuario.class)
                        .setParameter("email", email)
                        .getResultStream()
                        .findFirst()
                        .orElse(null),
                "Erro ao buscar usuário por e-mail no banco de dados."
        );
    }

    @Override
    public Map<String, Usuario> listar() {
        return executarConsulta(em -> {
            List<Usuario> usuarios = em.createQuery("SELECT u FROM Usuario u", Usuario.class)
                    .getResultList();
            return mapearPorId(usuarios);
        }, "Erro ao listar usuários no banco de dados.");
    }

    @Override
    public Map<String, Usuario> listar(String perfil) {
        if (perfil == null || perfil.isBlank()) {
            return Collections.emptyMap();
        }
        Class<? extends Usuario> classePerfil = PERFIS_ENTIDADE.get(perfil.trim().toUpperCase(Locale.ROOT));
        if (classePerfil == null) {
            return Collections.emptyMap();
        }
        return executarConsulta(em -> {
            String jpql = "SELECT u FROM " + classePerfil.getSimpleName() + " u";
            List<? extends Usuario> usuarios = em.createQuery(jpql, classePerfil).getResultList();
            return mapearPorId(usuarios);
        }, "Erro ao listar usuários por perfil no banco de dados.");
    }

    @Override
    public boolean atualizar(Usuario usuario) {
        if (usuario == null || usuario.getId() == null || usuario.getId().isBlank()) {
            return false;
        }
        return executarEmTransacao(em -> {
            if (em.find(Usuario.class, usuario.getId()) == null) {
                return false;
            }
            em.merge(usuario);
            return true;
        }, "Erro ao atualizar usuário no banco de dados.");
    }

    @Override
    public boolean deletar(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return executarEmTransacao(em -> {
            Usuario usuario = em.find(Usuario.class, id);
            if (usuario == null) {
                return false;
            }
            em.remove(usuario);
            return true;
        }, "Erro ao deletar usuário no banco de dados.");
    }

    @Override
    public void carregarDados() {
      // Dados carregados pelo bando de dados
    }

    @Override
    public void salvarDados() {
      // commit para salvar feito pelo banco de dados
    }

    private Map<String, Usuario> mapearPorId(List<? extends Usuario> usuarios) {
        Map<String, Usuario> mapa = new LinkedHashMap<>();
        for (Usuario usuario : usuarios) {
            mapa.put(usuario.getId(), usuario);
        }
        return Collections.unmodifiableMap(mapa);
    }

    private <T> T executarConsulta(Function<EntityManager, T> operacao, String mensagemErro) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return operacao.apply(em);
        } catch (RuntimeException e) {
            throw new PersistenciaException(mensagemErro, e);
        } finally {
            em.close();
        }
    }

    private <T> T executarEmTransacao(Function<EntityManager, T> operacao, String mensagemErro) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            T resultado = operacao.apply(em);
            em.getTransaction().commit();
            return resultado;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new PersistenciaException(mensagemErro, e);
        } finally {
            em.close();
        }
    }
}
