package com.loja.repositories;

import com.loja.exceptions.PersistenciaException;
import com.loja.model.Categoria;
import com.loja.model.Fornecedor;
import com.loja.model.Item;
import com.loja.repositories.interfaces.IItemRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ItemPersistenciaDB implements IItemRepository {

    private static final String SELECT_BASE =
            "SELECT i FROM Item i JOIN FETCH i.categoria JOIN FETCH i.fornecedor";

    @Override
    public void salvar(Item item) {
        executar(em -> {
            item.setId(item.getId().toUpperCase());
            vincularReferencias(em, item);
            em.persist(item);
            return null;
        }, "Houve um erro ao salvar o item no banco de dados");
    }

    @Override
    public Item buscar(String id) {
        if (id == null) {
            return null;
        }
        return consultar(
                em -> em.find(Item.class, id.toUpperCase()),
                "Não foi possível buscar o item no banco de dados"
        );
    }

    @Override
    public Map<String, Item> listar() {
        return consultar(em -> {
            TypedQuery<Item> query = em.createQuery(
                    SELECT_BASE + " ORDER BY i.nome", Item.class);
            return listarComoMap(query);
        }, "Não foi possível listar os itens no banco de dados");
    }

    @Override
    public Map<String, Item> listar(String status) {
        if (status == null) {
            return Collections.emptyMap();
        }
        return consultar(em -> {
            TypedQuery<Item> query = em.createQuery(
                    SELECT_BASE + " WHERE UPPER(i.status) = UPPER(:status) ORDER BY i.nome", Item.class);
            query.setParameter("status", status);
            return listarComoMap(query);
        }, "Não foi possível listar os itens por status no banco de dados");
    }

    @Override
    public Map<String, Item> listar(Categoria categoria) {
        if (categoria == null || categoria.getId() == null) {
            return Collections.emptyMap();
        }
        return consultar(em -> {
            TypedQuery<Item> query = em.createQuery(
                    SELECT_BASE + " WHERE i.categoria.id = :categoriaId ORDER BY i.nome", Item.class);
            query.setParameter("categoriaId", categoria.getId().toUpperCase());
            return listarComoMap(query);
        }, "Não foi possível listar os itens por categoria no banco de dados");
    }

    @Override
    public Map<String, Item> listar(Fornecedor fornecedor) {
        if (fornecedor == null || fornecedor.getId() == null) {
            return Collections.emptyMap();
        }
        return consultar(em -> {
            TypedQuery<Item> query = em.createQuery(
                    SELECT_BASE + " WHERE i.fornecedor.id = :fornecedorId ORDER BY i.nome", Item.class);
            query.setParameter("fornecedorId", fornecedor.getId().toUpperCase());
            return listarComoMap(query);
        }, "Não foi possível listar os itens por fornecedor no banco de dados");
    }

    @Override
    public boolean atualizar(Item item) {
        return executar(em -> {
            Item existente = em.find(Item.class, item.getId().toUpperCase());
            if (existente == null) {
                return false;
            }
            existente.setNome(item.getNome());
            existente.setTaxaDiaria(item.getTaxaDiaria());
            existente.setValorReposicao(item.getValorReposicao());
            existente.setStatus(item.getStatus());
            existente.setHistorico(item.hasHistorico());

            if (item.getCategoria() != null && item.getCategoria().getId() != null) {
                existente.setCategoria(em.getReference(Categoria.class, item.getCategoria().getId().toUpperCase()));
            }
            if (item.getFornecedor() != null && item.getFornecedor().getId() != null) {
                existente.setFornecedor(em.getReference(Fornecedor.class, item.getFornecedor().getId().toUpperCase()));
            }
            return true;
        }, "Houve um erro ao atualizar o item no banco de dados");
    }

    @Override
    public boolean deletar(String id) {
        if (id == null) {
            return false;
        }
        return executar(em -> {
            Item existente = em.find(Item.class, id.toUpperCase());
            if (existente == null) {
                return false;
            }
            em.remove(existente);
            return true;
        }, "Houve um erro ao deletar o item no banco de dados");
    }

    @Override
    public void carregarDados() {
        // sai da interface quando os PersistenciaCSV forem apagados
    }

    @Override
    public void salvarDados() {
        // sai da interface quando os PersistenciaCSV forem apagados
    }

    private void vincularReferencias(EntityManager em, Item item) {
        if (item.getCategoria() != null && item.getCategoria().getId() != null) {
            item.setCategoria(em.getReference(Categoria.class, item.getCategoria().getId().toUpperCase()));
        }
        if (item.getFornecedor() != null && item.getFornecedor().getId() != null) {
            item.setFornecedor(em.getReference(Fornecedor.class, item.getFornecedor().getId().toUpperCase()));
        }
    }

    private Map<String, Item> listarComoMap(TypedQuery<Item> query) {
        List<Item> lista = query.getResultList();
        Map<String, Item> itens = new LinkedHashMap<>();
        for (Item item : lista) {
            itens.put(item.getId(), item);
        }
        return Collections.unmodifiableMap(itens);
    }

    private <T> T consultar(Function<EntityManager, T> operacao, String mensagemErro) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return operacao.apply(em);
        } catch (RuntimeException e) {
            throw new PersistenciaException(mensagemErro, e);
        } finally {
            em.close();
        }
    }

    private <T> T executar(Function<EntityManager, T> operacao, String mensagemErro) {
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
