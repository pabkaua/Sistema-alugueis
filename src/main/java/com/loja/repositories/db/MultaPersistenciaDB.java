package com.loja.repositories.db;

import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Multa;
import com.loja.repositories.interfaces.IMultaRepository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MultaPersistenciaDB
        extends RepositorioJPATemplate
        implements IMultaRepository {

    private static final String ERRO_CONSULTA =
            "Erro ao consultar multas no banco ->";

    private static final String ERRO_GRAVACAO =
            "Erro ao gravar multas no banco ->";

    @Override
    public void salvar(Multa multa) {
        if (multa == null) {
            throw new IllegalArgumentException("Multa não pode ser nula.");
        }

        if (multa.getId() == null) {
            multa.setId(UUID.randomUUID().toString().toUpperCase());
        }

        executarTransacao(em -> {
            if (multa.getContrato() != null) {
                ContratoAluguel contrato = em.find(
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

            return em.merge(multa);
        }, ERRO_GRAVACAO);
    }

    @Override
    public Multa buscar(String id) {
        return consultar(em ->
                        em.find(Multa.class, id.toUpperCase()),
                ERRO_CONSULTA
        );
    }

    @Override
    public Map<String, Multa> listar() {
        return consultar(em -> {
            List<Multa> multas = em
                    .createQuery("SELECT m FROM Multa m", Multa.class)
                    .getResultList();

            return Collections.unmodifiableMap(paraMapa(multas));
        }, ERRO_CONSULTA);
    }

    @Override
    public Map<String, Multa> listar(Cliente cliente) {
        return consultar(em -> {
            List<Multa> multas = em.createQuery(
                            "SELECT m FROM Multa m WHERE m.contrato.cliente.id = :clienteId",
                            Multa.class
                    )
                    .setParameter("clienteId", cliente.getId())
                    .getResultList();

            return paraMapa(multas);
        }, ERRO_CONSULTA);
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
        }, ERRO_CONSULTA);
    }

    @Override
    public Map<String, Multa> listar(String status) {
        return consultar(em -> {
            List<Multa> multas = em.createQuery(
                            "SELECT m FROM Multa m WHERE UPPER(m.status) = UPPER(:status)",
                            Multa.class
                    )
                    .setParameter("status", status)
                    .getResultList();

            return paraMapa(multas);
        }, ERRO_CONSULTA);
    }

    @Override
    public boolean atualizar(Multa multa) {
        if (multa == null || multa.getId() == null) {
            return false;
        }

        return executarTransacao(em -> {
            Multa existente = em.find(
                    Multa.class, multa.getId()
            );

            if (existente == null) {
                return false;
            }

            Multa atualizada = em.merge(multa);
            return atualizada != null;
        }, ERRO_GRAVACAO);
    }

    @Override
    public boolean deletar(String id) {
        return executarTransacao(em -> {
            Multa multa = em.find(
                    Multa.class, id.toUpperCase()
            );

            if (multa == null) {
                return false;
            }

            em.remove(multa);
            return true;
        }, ERRO_GRAVACAO);
    }

    private Map<String, Multa> paraMapa(List<Multa> multas) {
        Map<String, Multa> mapa = new LinkedHashMap<>();

        for (Multa multa : multas) {
            mapa.put(multa.getId(), multa);
        }

        return mapa;
    }
}