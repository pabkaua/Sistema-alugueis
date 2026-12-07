package com.loja.repositories.db;

import com.loja.model.Categoria;
import com.loja.repositories.interfaces.ICategoriaRepository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CategoriaPersistenciaDB
        extends RepositorioJPATemplate
        implements ICategoriaRepository {

    private static final String ERRO_CONSULTA =
            "Erro ao consultar categorias no banco ->";

    private static final String ERRO_GRAVACAO =
            "Erro ao gravar categorias no banco ->";

    // Insere ou atualiza a categoria, sempre com o id em maiúsculo
    @Override
    public void salvar(Categoria categoria) {
        Categoria copia = copiar(categoria);

        executarTransacao(
                em -> em.merge(copia),
                ERRO_GRAVACAO
        );
    }

    // Procura pelo id, retornando null caso não encontre
    @Override
    public Categoria buscar(String id) {
        String chave = id.toUpperCase();

        return consultar(
                em -> em.find(Categoria.class, chave),
                ERRO_CONSULTA
        );
    }

    // Retorna todas as categorias ordenadas pelo nome
    @Override
    public Map<String, Categoria> listar() {
        return consultar(em -> {

            List<Categoria> categorias = em
                    .createQuery(
                            "SELECT c FROM Categoria c ORDER BY c.nome",
                            Categoria.class
                    )
                    .getResultList();

            Map<String, Categoria> mapa = new LinkedHashMap<>();

            for (Categoria categoria : categorias) {
                mapa.put(categoria.getId(), categoria);
            }

            return Collections.unmodifiableMap(mapa);

        }, ERRO_CONSULTA);
    }

    // Altera nome e histórico de uma categoria existente
    @Override
    public boolean atualizar(Categoria categoria) {
        String chave = categoria.getId().toUpperCase();

        return executarTransacao(em -> {

            Categoria existente = em.find(Categoria.class, chave);

            if (existente == null) {
                return false;
            }

            existente.setNome(categoria.getNome());
            existente.setHistorico(categoria.hasHistorico());

            return true;

        }, ERRO_GRAVACAO);
    }

    // Remove a categoria pelo id
    @Override
    public boolean deletar(String id) {
        String chave = id.toUpperCase();

        return executarTransacao(em -> {

            Categoria existente = em.find(Categoria.class, chave);

            if (existente == null) {
                return false;
            }

            em.remove(existente);

            return true;

        }, ERRO_GRAVACAO);
    }

    private Categoria copiar(Categoria original) {
        Categoria copia = new Categoria(
                original.getId().toUpperCase(),
                original.getNome()
        );

        copia.setHistorico(original.hasHistorico());

        return copia;
    }
}