package com.loja.repositories.db;

import com.loja.exceptions.PersistenciaException;
import com.loja.model.Fornecedor;
import com.loja.repositories.JPAUtil;
import com.loja.repositories.interfaces.IFornecedorRepository;
import jakarta.persistence.EntityManager;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FornecedorPersistenciaDB implements IFornecedorRepository {

    @Override
    public void salvar(Fornecedor fornecedor) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            fornecedor.setId(fornecedor.getId().toUpperCase());
            em.getTransaction().begin();
            em.persist(fornecedor);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new PersistenciaException("Houve um erro ao salvar o fornecedor no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Fornecedor buscar(String id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(Fornecedor.class, id.toUpperCase());
        } catch (Exception e) {
            throw new PersistenciaException("Não foi possível buscar o fornecedor no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Map<String, Fornecedor> listar() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            List<Fornecedor> lista = em.createQuery("select f from Fornecedor f order by f.nome", Fornecedor.class)
                    .getResultList();

            Map<String, Fornecedor> fornecedores = new LinkedHashMap<>();
            for (Fornecedor fornecedor : lista) {
                fornecedores.put(fornecedor.getId(), fornecedor);
            }
            return Collections.unmodifiableMap(fornecedores);
        } catch (Exception e) {
            throw new PersistenciaException("Não foi possível listar os fornecedores no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean atualizar(Fornecedor fornecedor) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            String id = fornecedor.getId().toUpperCase();
            Fornecedor registro = em.find(Fornecedor.class, id);

            if (registro == null) {
                return false;
            }

            em.getTransaction().begin();
            registro.setNome(fornecedor.getNome());
            registro.setCnpj(fornecedor.getCnpj());
            registro.setTelefone(fornecedor.getTelefone());
            registro.setHistorico(fornecedor.hasHistorico());
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new PersistenciaException("Houve um erro ao atualizar o fornecedor no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean deletar(String id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            Fornecedor registro = em.find(Fornecedor.class, id.toUpperCase());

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
            throw new PersistenciaException("Houve um erro ao deletar o fornecedor no banco de dados", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void carregarDados() {
        // sai da interface quando os PersistenciaCSV forem apagados
    }

    @Override
    public void salvarDados() {
        // sai da interface quando os PersistenciaCSV forem apagados
    }
}
