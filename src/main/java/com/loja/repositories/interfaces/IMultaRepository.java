package com.loja.repositories.interfaces;

import com.loja.model.Cliente;
import com.loja.model.Multa;
import java.util.Map;

public interface IMultaRepository {

    void salvar(Multa multa);
    Multa buscar(String id);

    Map<String, Multa> listar();
    Map<String, Multa> listar(Cliente cliente);
    Map<String, Multa> listar(String status);
    Map<String, Multa> listarPorCliente(String clienteId);

    boolean atualizar(Multa multa);
    boolean deletar(String id);
}