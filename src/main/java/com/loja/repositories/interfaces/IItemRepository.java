package com.loja.repositories.interfaces;

import com.loja.model.Categoria;
import com.loja.model.Fornecedor;
import com.loja.model.Item;
import java.util.Map;

public interface IItemRepository {

    void salvar(Item item);
    Item buscar(String id);
    Map<String, Item> listar();
    Map<String, Item> listar(String status);
    Map<String, Item> listar(Categoria categoria);
    Map<String, Item> listar(Fornecedor fornecedor);
    boolean atualizar(Item item);
    boolean deletar(String id);
}
