package com.loja.repositories.db;

import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Item;
import com.loja.model.Multa;
import com.loja.repositories.interfaces.IContratoRepository;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ContratoPersistenciaDB
        extends RepositorioJPATemplate
        implements IContratoRepository {

    @Override
    public void salvar(ContratoAluguel contrato) {
        executarTransacao(em -> {
            em.persist(contrato);
            return null;
        }, "Houve um erro ao salvar o contrato no banco de dados");
    }

    @Override
    public void registrarAluguel(ContratoAluguel contrato) {
        executarTransacao(em -> {

            Item item = em.find(
                    Item.class, contrato.getItem().getId()
            );

            Cliente cliente = em.find(
                    Cliente.class, contrato.getCliente().getId()
            );

            if (item == null || cliente == null) {
                throw new IllegalStateException(
                        "Item ou cliente do contrato não encontrado no banco de dados"
                );
            }

            // As alterações entram na mesma transação
            item.setStatus(contrato.getItem().getStatus());
            item.setHistorico(contrato.getItem().hasHistorico());
            cliente.setHistorico(contrato.getCliente().hasHistorico());

            contrato.setItem(item);
            contrato.setCliente(cliente);

            em.persist(contrato);

            return null;

        }, "Houve um erro ao registrar o aluguel no banco de dados");
    }

    @Override
    public boolean registrarDevolucao(ContratoAluguel contrato, Multa multa) {
        return executarTransacao(em -> {

            if (em.find(ContratoAluguel.class, contrato.getId()) == null) {
                return false;
            }

            Item item = em.find(
                    Item.class, contrato.getItem().getId()
            );

            if (item == null) {
                throw new IllegalStateException(
                        "Item do contrato não encontrado no banco de dados"
                );
            }

            ContratoAluguel gerenciado = em.merge(contrato);
            item.setStatus(contrato.getItem().getStatus());

            if (multa != null) {
                multa.setId(UUID.randomUUID().toString().toUpperCase());
                multa.setContrato(gerenciado);
                em.persist(multa);
            }

            return true;

        }, "Houve um erro ao registrar a devolução no banco de dados");
    }

    @Override
    public ContratoAluguel buscar(String id) {
        return consultar(em ->
                        em.find(ContratoAluguel.class, id),
                "Não foi possível buscar um contrato no banco de dados"
        );
    }

    private Map<String, ContratoAluguel> listarComoMap(
            TypedQuery<ContratoAluguel> query) {

        List<ContratoAluguel> lista = query.getResultList();

        return lista.stream().collect(
                Collectors.toMap(
                        ContratoAluguel::getId,
                        Function.identity()
                )
        );
    }

    @Override
    public Map<String, ContratoAluguel> listar() {
        return consultar(em -> {

            String jpql = "select c from ContratoAluguel c join fetch c.cliente join fetch c.item";

            TypedQuery<ContratoAluguel> query =
                    em.createQuery(jpql, ContratoAluguel.class);

            return listarComoMap(query);

        }, "Não foi possível listar os contratos no banco de dados");
    }

    @Override
    public Map<String, ContratoAluguel> listar(Cliente cliente) {
        return consultar(em -> {

            String jpql = "select c from ContratoAluguel c join fetch c.cliente join fetch c.item where c.cliente.id = :id_cliente";

            TypedQuery<ContratoAluguel> query =
                    em.createQuery(jpql, ContratoAluguel.class);

            query.setParameter("id_cliente", cliente.getId());

            return listarComoMap(query);

        }, "Não foi possível listar os contratos do cliente no banco de dados");
    }

    @Override
    public Map<String, ContratoAluguel> listar(String status) {
        return consultar(em -> {

            String jpql = "select c from ContratoAluguel c join fetch c.cliente join fetch c.item where c.status = :status";

            TypedQuery<ContratoAluguel> query =
                    em.createQuery(jpql, ContratoAluguel.class);

            query.setParameter("status", status);

            return listarComoMap(query);

        }, "Não foi possível listar os contratos de status "
                + status + " no banco de dados");
    }

    @Override
    public boolean atualizar(ContratoAluguel contrato) {
        return executarTransacao(em -> {

            ContratoAluguel registro = em.find(
                    ContratoAluguel.class, contrato.getId()
            );

            if (registro == null) {
                return false;
            }

            ContratoAluguel atualizado = em.merge(contrato);

            return atualizado != null;

        }, "Houve um erro ao atualizar o registro no banco de dados");
    }

    @Override
    public boolean deletar(String id) {
        return executarTransacao(em -> {

            ContratoAluguel registro = em.find(
                    ContratoAluguel.class, id
            );

            if (registro == null) {
                return false;
            }

            em.remove(registro);

            return true;

        }, "Houve um erro ao deletar o registro no banco de dados");
    }
}