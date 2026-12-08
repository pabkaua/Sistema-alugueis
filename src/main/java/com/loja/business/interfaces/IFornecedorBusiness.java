package com.loja.business.interfaces;

import java.util.Map;
import com.loja.model.Fornecedor;

public interface IFornecedorBusiness {

    void cadastrar(Fornecedor f);
    Fornecedor buscar(String id);
    void atualizar(Fornecedor fornecedor);
    Map<String, Fornecedor> listar();
    void deletar(String id);
}
