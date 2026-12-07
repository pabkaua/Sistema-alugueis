package com.loja.repositories.db;

import com.loja.model.Fornecedor;
import com.loja.repositories.interfaces.IFornecedorRepository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FornecedorPersistenciaDB
        extends RepositorioJPATemplate
        implements IFornecedorRepository {

    @Override
    public void salvar(Fornecedor fornecedor) {
        executarTransacao(em -> {

            fornecedor.setId(fornecedor.getId().toUpperCase());
            em.persist(fornecedor);

            return null;

        }, "Houve um erro ao salvar o fornecedor no banco de dados");
    }

    @Override
    public Fornecedor buscar(String id) {
        return consultar(
                em -> em.find(Fornecedor.class, id.toUpperCase()),
                "Não foi possível buscar o fornecedor no banco de dados"
        );
    }

    @Override
    public Map<String, Fornecedor> listar() {
        return consultar(em -> {

            List<Fornecedor> lista = em.createQuery(
                    "select f from Fornecedor f order by f.nome",
                    Fornecedor.class
            ).getResultList();

            Map<String, Fornecedor> fornecedores = new LinkedHashMap<>();

            for (Fornecedor fornecedor : lista) {
                fornecedores.put(fornecedor.getId(), fornecedor);
            }

            return Collections.unmodifiableMap(fornecedores);

        }, "Não foi possível listar os fornecedores no banco de dados");
    }

    @Override
    public boolean atualizar(Fornecedor fornecedor) {
        return executarTransacao(em -> {

            String id = fornecedor.getId().toUpperCase();

            Fornecedor registro = em.find(Fornecedor.class, id);

            if (registro == null) {
                return false;
            }

            registro.setNome(fornecedor.getNome());
            registro.setCnpj(fornecedor.getCnpj());
            registro.setTelefone(fornecedor.getTelefone());
            registro.setHistorico(fornecedor.hasHistorico());

            return true;

        }, "Houve um erro ao atualizar o fornecedor no banco de dados");
    }

    @Override
    public boolean deletar(String id) {
        return executarTransacao(em -> {

            Fornecedor registro = em.find(
                    Fornecedor.class, id.toUpperCase()
            );

            if (registro == null) {
                return false;
            }

            em.remove(registro);

            return true;

        }, "Houve um erro ao deletar o fornecedor no banco de dados");
    }
}