package com.loja.business.interfaces;

import com.loja.model.Categoria;
import com.loja.model.Fornecedor;
import com.loja.model.Item;

import java.util.Map;

public interface IItemBusiness {

    void cadastrar(Item i);
    Item buscar(String id);
    Map<String, Item> listar();
    Map<String, Item> listarPorStatus(String status);
    Map<String, Item> listarPorCategoria(Categoria categoria);
    Map<String, Item> listarPorFornecedor(Fornecedor fornecedor);
    void atualizar(Item item);
    void deletar(String id);
}
