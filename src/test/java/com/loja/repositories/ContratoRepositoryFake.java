package com.loja.repositories;

import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Multa;
import com.loja.repositories.interfaces.IContratoRepository;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class ContratoRepositoryFake implements IContratoRepository {

    private Map<String, ContratoAluguel> contratos = new HashMap<>();

    // Última multa recebida em registrarDevolucao (para os testes conferirem)
    public Multa multaGravada;

    @Override
    public void salvar(ContratoAluguel contrato) {
        contratos.put(contrato.getId(), contrato);
    }

    @Override
    public void registrarAluguel(ContratoAluguel contrato) {
        if (contrato.getId() == null) {
            contrato.setId(java.util.UUID.randomUUID().toString());
        }
        contratos.put(contrato.getId(), contrato);
    }

    @Override
    public boolean registrarDevolucao(ContratoAluguel contrato, Multa multa) {
        multaGravada = multa;
        return atualizar(contrato);
    }

    @Override
    public ContratoAluguel buscar(String id) {
        return contratos.get(id);
    }

    @Override
    public Map<String, ContratoAluguel> listar() {
        return Collections.unmodifiableMap(contratos);
    }

    @Override
    public Map<String, ContratoAluguel> listar(String status) {
        return contratos.entrySet().stream()
                .filter(e -> e.getValue().getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public Map<String, ContratoAluguel> listar(Cliente cliente) {
        return contratos.entrySet().stream()
                .filter(e -> e.getValue().getCliente().getId().equals(cliente.getId()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public boolean atualizar(ContratoAluguel contrato) {
        if (!contratos.containsKey(contrato.getId())) return false;
        contratos.put(contrato.getId(), contrato);
        return true;
    }

    @Override
    public boolean deletar(String id) {
        return contratos.remove(id) != null;
    }
}