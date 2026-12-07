package com.loja.repositories.db;

import com.loja.exceptions.PersistenciaException;
import com.loja.model.Categoria;
import com.loja.repositories.JPAUtil;
import com.loja.repositories.interfaces.ICategoriaRepository;
import jakarta.persistence.EntityManager;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

// persiste as categorias no banco (MariaDB via JPA/Hibernate), usando o JPAUtil do projeto
public class CategoriaPersistenciaDB implements ICategoriaRepository {

    // insere ou atualiza a categoria, sempre com o id em maiúsculo (mesma regra do CSV)
    @Override
    public void salvar(Categoria categoria) {
        Categoria copia = copiar(categoria);
        executar(entityManager -> entityManager.merge(copia));
    }

    // procura pelo id (ignora maiúsculas/minúsculas), retorna null caso não encontrar
    @Override
    public Categoria buscar(String id) {
        String chave = id.toUpperCase();
        return consultar(entityManager -> entityManager.find(Categoria.class, chave));
    }

    // retorna todas as categorias indexadas pelo id, ordenadas pelo nome
    @Override
    public Map<String, Categoria> listar() {
        return consultar(entityManager -> {
            List<Categoria> categorias = entityManager
                    .createQuery("SELECT c FROM Categoria c ORDER BY c.nome", Categoria.class)
                    .getResultList();

            Map<String, Categoria> mapa = new LinkedHashMap<>();
            for (Categoria categoria : categorias) {
                mapa.put(categoria.getId(), categoria);
            }
            return Collections.unmodifiableMap(mapa);
        });
    }

    // altera nome e histórico de uma categoria existente; retorna false se ela não existir
    @Override
    public boolean atualizar(Categoria categoria) {
        String chave = categoria.getId().toUpperCase();
        return executar(entityManager -> {
            Categoria existente = entityManager.find(Categoria.class, chave);
            if (existente == null) {
                return false;
            }
            existente.setNome(categoria.getNome());
            existente.setHistorico(categoria.hasHistorico());
            return true;
        });
    }

    // remove a categoria pelo id; retorna false se ela não existir
    @Override
    public boolean deletar(String id) {
        String chave = id.toUpperCase();
        return executar(entityManager -> {
            Categoria existente = entityManager.find(Categoria.class, chave);
            if (existente == null) {
                return false;
            }
            entityManager.remove(existente);
            return true;
        });
    }

    // os dados ficam no banco e são lidos sob demanda: não há carga para memória
    @Override
    public void carregarDados() {
        // intencionalmente vazio
    }

    // cada operação já é gravada com commit no próprio método: não há o que salvar em lote
    @Override
    public void salvarDados() {
        // intencionalmente vazio
    }

    // executa uma leitura sem transação
    private <T> T consultar(Function<EntityManager, T> operacao) {
        EntityManager entityManager = JPAUtil.getEntityManager();
        try {
            return operacao.apply(entityManager);
        } catch (RuntimeException e) {
            throw new PersistenciaException("Erro ao consultar categorias no banco ->", e);
        } finally {
            entityManager.close();
        }
    }

    // executa uma operação dentro de transação, com rollback em caso de erro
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
            throw new PersistenciaException("Erro ao gravar categorias no banco ->", e);
        } finally {
            entityManager.close();
        }
    }

    private Categoria copiar(Categoria original) {
        Categoria copia = new Categoria(original.getId().toUpperCase(), original.getNome());
        copia.setHistorico(original.hasHistorico());
        return copia;
    }
}
