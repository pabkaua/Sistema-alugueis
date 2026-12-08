package com.loja.business;

import com.loja.business.interfaces.ICategoriaBusiness;
import com.loja.exceptions.BusinessException;
import com.loja.exceptions.PersistenciaException;
import com.loja.model.Categoria;
import com.loja.repositories.interfaces.ICategoriaRepository;

import java.util.Map;

public class CategoriaBusiness implements ICategoriaBusiness {
    ICategoriaRepository repo;

    public CategoriaBusiness(ICategoriaRepository repo){
        this.repo = repo;
    }

    public void cadastrar(Categoria c){
        if (c == null){ // se o objeto foi preenchido
            throw new BusinessException("Não foi possivel cadastrar o objeto categoria!");
        } else if (c.getId() == null || c.getId().isBlank()) { // se o id tá ok
            throw new BusinessException("Não foi possível cadastrar a categoria: Falha no ID");
        } else if (c.getNome() == null || c.getNome().isBlank()) { // se o nome tá ok
            throw new BusinessException("Não foi possível cadastrar a categoria: Falha no nome");
        }

        Categoria existente = repo.buscar(c.getId());
        if (existente != null) { // se ja existe com o id
            throw new BusinessException("Já existe outra categoria com esse ID: " + existente.getNome());
        }

        boolean nomeExiste = repo.listar()
                .values()
                .stream()
                .anyMatch(cat -> cat.getNome().equalsIgnoreCase(c.getNome()));

        if (nomeExiste) { // se já existe com o nome
            throw new BusinessException("Já existe uma categoria com o nome: " + c.getNome());
        }

        repo.salvar(c);
    }

    public Categoria buscar(String id){
        if (id == null){
            throw new BusinessException("Id da categoria inválido");
        }

        Categoria categoria = repo.buscar(id);
        if (categoria == null){
            throw new BusinessException("Categoria não encontrada!");
        }

        return categoria;
    }

    public void atualizar(Categoria categoria){
        if (categoria == null){
            throw new BusinessException("Categoria inválida!");
        } else if (categoria.getId() == null || categoria.getId().isBlank()){
            throw new BusinessException("Id da categoria inválido!");
        } else if (categoria.getNome() == null || categoria.getNome().isBlank()){
            throw new BusinessException("Nome da categoria inválido!");
        }

        for (Categoria outra : repo.listar().values()) {
            boolean mesmaCategoria = outra.getId().equalsIgnoreCase(categoria.getId());
            if (!mesmaCategoria && outra.getNome().equalsIgnoreCase(categoria.getNome())) { // se outra já tem esse nome
                throw new BusinessException("Já existe uma categoria com o nome: " + categoria.getNome());
            }
        }

        if (!repo.atualizar(categoria)){
            throw new BusinessException("Não foi possível atualizar!");
        }
    }

    public Map<String, Categoria> listar(){
        return repo.listar();
    }

    public void deletar(String id){
        if (id == null || id.isBlank()){
            throw new BusinessException("Categoria não encontrada: " + id);
        }
        Categoria categoria = repo.buscar(id);
        if (categoria == null){
            throw new BusinessException("Categoria não encontrada: " + id);
        } else if (categoria.hasHistorico()){
            throw new BusinessException("A categoria não pode ser excluida, tem histórico");
        }
        try {
            repo.deletar(id);
        } catch (PersistenciaException e) {
            throw new BusinessException("Não é possível excluir a categoria: existem itens vinculados a ela.");
        }
    }
}