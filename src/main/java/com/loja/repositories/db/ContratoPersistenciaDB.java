package com.loja.repositories.db;

import com.loja.exceptions.PersistenciaException;
import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Item;
import com.loja.repositories.JPAUtil;
import com.loja.repositories.interfaces.IContratoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ContratoPersistenciaDB implements IContratoRepository {

    @Override
    public void salvar(ContratoAluguel contrato) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(contrato);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new PersistenciaException("Houve um erro ao salvar o contrato no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void registrarAluguel(ContratoAluguel contrato) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Item item = em.find(Item.class, contrato.getItem().getId());
            Cliente cliente = em.find(Cliente.class, contrato.getCliente().getId());
            if (item == null || cliente == null) {
                throw new IllegalStateException("Item ou cliente do contrato não encontrado no banco de dados");
            }

            // as alterações abaixo entram no mesmo commit
            item.setStatus(contrato.getItem().getStatus());
            item.setHistorico(contrato.getItem().hasHistorico());
            cliente.setHistorico(contrato.getCliente().hasHistorico());
            contrato.setItem(item);
            contrato.setCliente(cliente);

            em.persist(contrato);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new PersistenciaException("Houve um erro ao registrar o aluguel no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean registrarDevolucao(ContratoAluguel contrato) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            if (em.find(ContratoAluguel.class, contrato.getId()) == null) {
                em.getTransaction().rollback();
                return false;
            }
            Item item = em.find(Item.class, contrato.getItem().getId());
            if (item == null) {
                throw new IllegalStateException("Item do contrato não encontrado no banco de dados");
            }

            em.merge(contrato);
            item.setStatus(contrato.getItem().getStatus());

            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new PersistenciaException("Houve um erro ao registrar a devolução no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public ContratoAluguel buscar(String id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(ContratoAluguel.class, id);
        } catch (Exception e){
            throw new PersistenciaException("Não foi possível buscar um contrato no banco de dados", e);
        } finally {
            em.close();
        }
    }

    private Map<String, ContratoAluguel> listarComoMap(TypedQuery<ContratoAluguel> query){
        List<ContratoAluguel> lista = query.getResultList();
        return lista.stream().collect(Collectors.toMap(ContratoAluguel::getId, Function.identity()));
    }

    @Override
    public Map<String, ContratoAluguel> listar() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            String jpql = "select c from ContratoAluguel c join fetch c.cliente join fetch c.item";
            TypedQuery<ContratoAluguel> query = em.createQuery(jpql, ContratoAluguel.class);
            return listarComoMap(query);

        } catch (Exception e){
            throw new PersistenciaException("Não foi possível listar os contratos no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Map<String, ContratoAluguel> listar(Cliente cliente) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            String jpql = "select c from ContratoAluguel c join fetch c.cliente join fetch c.item where c.cliente.id = :id_cliente";
            TypedQuery<ContratoAluguel> query = em.createQuery(jpql, ContratoAluguel.class);
            query.setParameter("id_cliente", cliente.getId());
            return listarComoMap(query);

        } catch (Exception e){
            throw new PersistenciaException("Não foi possível listar os contratos do cliente no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Map<String, ContratoAluguel> listar(String status) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            String jpql = "select c from ContratoAluguel c join fetch c.cliente join fetch c.item where c.status = :status";
            TypedQuery<ContratoAluguel> query = em.createQuery(jpql, ContratoAluguel.class);
            query.setParameter("status", status);
            return listarComoMap(query);

        } catch (Exception e){
            throw new PersistenciaException("Não foi possível listar os contratos de status " + status + " no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean atualizar(ContratoAluguel contrato) {
        EntityManager em = JPAUtil.getEntityManager();

        try{
            ContratoAluguel registro = em.find(ContratoAluguel.class, contrato.getId());

            if(registro == null){
                return false;
            }

            em.getTransaction().begin();
            ContratoAluguel atualizado = em.merge(contrato);
            em.getTransaction().commit();

            return atualizado != null;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new PersistenciaException("Houve um erro ao atualizar o registro no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean deletar(String id) {
        EntityManager em = JPAUtil.getEntityManager();

        try{
            ContratoAluguel registro = em.find(ContratoAluguel.class, id);

            if (registro != null) {
                em.getTransaction().begin();
                em.remove(registro);
                em.getTransaction().commit();
                return true;
            }

            return false;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new PersistenciaException("Houve um erro ao deletar o registro no banco de dados", e);
        } finally {
            em.close();
        }
    }
}
