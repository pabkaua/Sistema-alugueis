package com.loja.repositories.interfaces;

import com.loja.model.Categoria;
import java.util.Map;

public interface ICategoriaRepository {

    void salvar(Categoria categoria);
    Categoria buscar(String id);
    Map<String, Categoria> listar();
    boolean atualizar(Categoria categoria);
    boolean deletar(String id);
}
