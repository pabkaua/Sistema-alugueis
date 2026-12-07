package com.loja.repositories.interfaces;

import com.loja.model.Fornecedor;
import java.util.Map;

public interface IFornecedorRepository {

    void salvar(Fornecedor fornecedor);
    Fornecedor buscar(String id);
    Map<String, Fornecedor> listar();
    boolean atualizar(Fornecedor fornecedor);
    boolean deletar(String id);
}