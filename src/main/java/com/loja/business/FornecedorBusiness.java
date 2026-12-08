package com.loja.business;

import com.loja.business.interfaces.IFornecedorBusiness;
import com.loja.exceptions.BusinessException;
import com.loja.exceptions.PersistenciaException;
import com.loja.model.Fornecedor;
import com.loja.repositories.interfaces.IFornecedorRepository;
import java.util.Map;

public class FornecedorBusiness implements IFornecedorBusiness {
    IFornecedorRepository repo;

    public FornecedorBusiness(IFornecedorRepository repo){
        this.repo = repo;
    }
    
    public Map<String, Fornecedor> listar() {
        return repo.listar();
    }

    public void cadastrar(Fornecedor f){
        if (f == null){ // se o objeto foi preenchido
            throw new BusinessException("Não foi possivel cadastrar o objeto fornecedor!");
        } else if (f.getId() == null || f.getId().isBlank()) { // se o id tá ok
            throw new BusinessException("Não foi possível cadastrar o fornecedor: Falha no ID");
        } else if (f.getNome() == null || f.getNome().isBlank()) { // se o nome tá ok
            throw new BusinessException("Não foi possível cadastrar o fornecedor: Falha no nome");
        }

        Fornecedor existente = repo.buscar(f.getId());
        if (existente != null) { // se ja existe com o id
            throw new BusinessException("Já existe outro fornecedor com esse ID: " + existente.getNome());
        }

        for (Fornecedor outro : repo.listar().values()) {
            if (outro.getNome().equalsIgnoreCase(f.getNome())) { // se já existe com o nome
                throw new BusinessException("Já existe um fornecedor com o nome: " + f.getNome());
            }
        }

        repo.salvar(f);
    }

    public Fornecedor buscar(String id){
        if (id == null || id.isBlank()){
            throw new BusinessException("Id do fornecedor inválido");
        }

        Fornecedor fornecedor = repo.buscar(id);
        if (fornecedor == null){
            throw new BusinessException("Fornecedor não encontrado!");
        }

        return fornecedor;
    }

    public void atualizar(Fornecedor fornecedor){
        if (fornecedor == null){
            throw new BusinessException("Fornecedor inválido!");
        } else if (fornecedor.getId() == null || fornecedor.getId().isBlank()){
            throw new BusinessException("Id do fornecedor inválido");
        } else if (fornecedor.getNome() == null || fornecedor.getNome().isBlank()){
            throw new BusinessException("Nome do fornecedor inválido!");
        }

        for (Fornecedor outro : repo.listar().values()) {
            boolean mesmoFornecedor = outro.getId().equalsIgnoreCase(fornecedor.getId());
            if (!mesmoFornecedor && outro.getNome().equalsIgnoreCase(fornecedor.getNome())) { // se outro já tem esse nome
                throw new BusinessException("Já existe um fornecedor com o nome: " + fornecedor.getNome());
            }
        }

        if (!repo.atualizar(fornecedor)){
            throw new BusinessException("Não foi possível atualizar!");
        }
    }

    public void deletar(String id){
        if (id == null || id.isBlank()){
            throw new BusinessException("Fornecedor não encontrado: " + id);
        }

        Fornecedor fornecedor = repo.buscar(id);
        if (fornecedor == null){
            throw new BusinessException("Fornecedor não encontrado: " + id);
        } else if (fornecedor.hasHistorico()){
            throw new BusinessException("O fornecedor não pode ser excluído, tem histórico");
        }
        try {
            repo.deletar(id);
        } catch (PersistenciaException e) {
            throw new BusinessException("Não é possível excluir o fornecedor: existem itens vinculados a ele.");
        }
    }
}