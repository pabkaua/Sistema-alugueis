package com.loja.repositories.db;

import com.loja.exceptions.PersistenciaException;
import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Multa;
import com.loja.repositories.JPAUtil;
import com.loja.repositories.interfaces.IMultaRepository;
import jakarta.persistence.EntityManager;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class MultaPersistenciaDB implements IMultaRepository {

    @Override
    public void salvar(Multa multa) {
        if (multa.getId() == null) {
            multa.setId(UUID.randomUUID().toString().toUpperCase());
        }

        executar(entityManager -> {
            if (multa.getContrato() != null) {
                ContratoAluguel contrato = entityManager.find(
                        ContratoAluguel.class,
                        multa.getContrato().getId()
                );

                if (contrato == null) {
                    throw new IllegalStateException(
                            "Contrato não encontrado no banco de dados."
                    );
                }

                multa.setContrato(contrato);
            }

            return entityManager.merge(multa);
        });
    }

    @Override
    public Multa buscar(String id) {
        return consultar(entityManager ->
                entityManager.find(Multa.class, id.toUpperCase())
        );
    }

    @Override
    public Map<String, Multa> listar() {
        return consultar(entityManager -> {
            List<Multa> multas = entityManager
                    .createQuery("SELECT m FROM Multa m", Multa.class)
                    .getResultList();

            return Collections.unmodifiableMap(paraMapa(multas));
        });
    }

    @Override
    public Map<String, Multa> listar(Cliente cliente) {
        return consultar(entityManager -> {
            List<Multa> multas = entityManager
                    .createQuery(
                            "SELECT m FROM Multa m WHERE m.contrato.cliente.id = :clienteId",
                            Multa.class
                    )
                    .setParameter("clienteId", cliente.getId())
                    .getResultList();

            return paraMapa(multas);
        });
    }

    @Override
    public Map<String, Multa> listarPorCliente(String clienteId) {
        return consultar(em -> {
            List<Multa> multas = em.createQuery(
                            "SELECT m FROM Multa m WHERE m.contrato.cliente.id = :clienteId",
                            Multa.class
                    )
                    .setParameter("clienteId", clienteId)
                    .getResultList();

            return paraMapa(multas);
        });
    }

    @Override
    public Map<String, Multa> listar(String status) {
        return consultar(entityManager -> {
            List<Multa> multas = entityManager
                    .createQuery(
                            "SELECT m FROM Multa m WHERE UPPER(m.status) = UPPER(:status)",
                            Multa.class
                    )
                    .setParameter("status", status)
                    .getResultList();

            return paraMapa(multas);
        });
    }

    @Override
    public boolean atualizar(Multa multa) {
        return executar(entityManager -> {
            Multa existente = entityManager.find(
                    Multa.class, multa.getId()
            );

            if (existente == null) {
                return false;
            }

            entityManager.merge(multa);
            return true;
        });
    }

    @Override
    public boolean deletar(String id) {
        return executar(entityManager -> {
            Multa multa = entityManager.find(
                    Multa.class, id.toUpperCase()
            );

            if (multa == null) {
                return false;
            }

            entityManager.remove(multa);
            return true;
        });
    }

    @Override
    public void carregarDados() {

    }

    @Override
    public void salvarDados() {

    }

    private <T> T consultar(Function<EntityManager, T> operacao) {
        EntityManager entityManager = JPAUtil.getEntityManager();

        try {
            return operacao.apply(entityManager);
        } catch (RuntimeException e) {
            throw new PersistenciaException(
                    "Erro ao consultar multas no banco ->", e);
        } finally {
            entityManager.close();
        }
    }

    private <T> T executar(Function<EntityManager, T> operacao) {
        EntityManager entityManager = JPAUtil.getEntityManager();

        try {
            entityManager.getTransaction().begin();

            T resultado = operacao.apply(entityManager);

            entityManager.getTransaction().commit();

            return resultado;
        } catch (RuntimeException e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }

            throw new PersistenciaException(
                    "Erro ao gravar multas no banco ->", e);
        } finally {
            entityManager.close();
        }
    }

    private Map<String, Multa> paraMapa(List<Multa> multas) {
        Map<String, Multa> mapa = new LinkedHashMap<>();

        for (Multa multa : multas) {
            mapa.put(multa.getId(), multa);
        }

        return mapa;
    }
}