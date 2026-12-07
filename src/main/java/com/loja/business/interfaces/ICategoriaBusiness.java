package com.loja.business.interfaces;

import com.loja.model.Categoria;

import java.util.Map;

public interface ICategoriaBusiness {

    void cadastrar(Categoria c);
    Categoria buscar(String id);
    void atualizar(Categoria categoria);
    Map<String, Categoria> listar();
    void deletar(String id);
}
