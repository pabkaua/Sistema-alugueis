package com.loja.repositories;
import com.loja.model.Cliente;
import com.loja.model.Multa;
import com.loja.repositories.interfaces.IMultaRepository;
import com.loja.exceptions.PersistenciaException;
import jakarta.persistence.EntityManager;
import java.util.function.Function;
import java.util.UUID;
import com.loja.model.Multa;
import com.loja.model.ContratoAluguel;
import java.util.Map;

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
        return Map.of();
    }

    @Override
    public Map<String, Multa> listar(Cliente cliente) {
        return Map.of();
    }

    @Override
    public Map<String, Multa> listar(String status) {
        return Map.of();
    }

    @Override
    public boolean atualizar(Multa multa) {
        return false;
    }

    @Override
    public boolean deletar(String id) {
        return false;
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
}