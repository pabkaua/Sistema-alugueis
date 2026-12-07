package com.loja.repositories.db;

import com.loja.exceptions.PersistenciaException;
import com.loja.repositories.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.function.Function;

public abstract class RepositorioJPATemplate {

    protected final <T> T executarTransacao(
            Function<EntityManager, T> operacao,
            String mensagemErro) {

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

    protected final <T> T consultar(
            Function<EntityManager, T> operacao,
            String mensagemErro) {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return operacao.apply(em);

        } catch (RuntimeException e) {
            throw new PersistenciaException(mensagemErro, e);

        } finally {
            em.close();
        }
    }
}