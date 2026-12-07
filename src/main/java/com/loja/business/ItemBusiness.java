
package com.loja.business;

import com.loja.business.interfaces.IItemBusiness;
import com.loja.exceptions.BusinessException;
import com.loja.model.Categoria;
import com.loja.model.Fornecedor;
import com.loja.model.Item;
import com.loja.repositories.interfaces.ICategoriaRepository;
import com.loja.repositories.interfaces.IFornecedorRepository;
import com.loja.repositories.interfaces.IItemRepository;

import java.util.Map;

public class ItemBusiness implements IItemBusiness {

    private final IItemRepository repo;
    private final ICategoriaRepository catRepo;
    private final IFornecedorRepository fornRepo;

    public ItemBusiness(IItemRepository repo,
                        ICategoriaRepository catRepo,
                        IFornecedorRepository fornRepo) {
        this.repo = repo;
        this.catRepo = catRepo;
        this.fornRepo = fornRepo;
    }

    @Override
    public void cadastrar(Item i) {
        if (i == null) {
            throw new BusinessException("Item inválido!");
        } else if (i.getId() == null || i.getId().isBlank()) {
            throw new BusinessException("Id do item inválido!");
        } else if (i.getNome() == null || i.getNome().isBlank()) {
            throw new BusinessException("Nome do item inválido!");
        } else if (i.getCategoria() == null
                || i.getCategoria().getId() == null
                || i.getCategoria().getId().isBlank()) {
            throw new BusinessException("Categoria inválida!");
        } else if (i.getFornecedor() == null
                || i.getFornecedor().getId() == null
                || i.getFornecedor().getId().isBlank()) {
            throw new BusinessException("Fornecedor inválido!");
        }

        if (repo.buscar(i.getId()) != null) {
            throw new BusinessException(
                    "Item já cadastrado: " + i.getNome());
        } else if (catRepo.buscar(i.getCategoria().getId()) == null) {
            throw new BusinessException(
                    "Categoria não cadastrada: "
                            + i.getCategoria().getNome());
        } else if (fornRepo.buscar(i.getFornecedor().getId()) == null) {
            throw new BusinessException(
                    "Fornecedor não cadastrado: "
                            + i.getFornecedor().getNome());
        }

        if (i.getStatus() == null || i.getStatus().isBlank()) {
            i.setStatus("DISPONIVEL");
        }

        repo.salvar(i);

        atualizarHistoricoReferencias(i);
    }

    @Override
    public Item buscar(String id) {
        if (id == null || id.isBlank()) {
            throw new BusinessException("Id do item inválido!");
        }

        Item item = repo.buscar(id);

        if (item == null) {
            throw new BusinessException("Item não encontrado: " + id);
        }

        return item;
    }

    @Override
    public Map<String, Item> listar() {
        return repo.listar();
    }

    @Override
    public Map<String, Item> listarPorStatus(String status) {
        return repo.listar(status);
    }

    @Override
    public Map<String, Item> listarPorCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new BusinessException("Categoria inválida!");
        } else if (categoria.getNome() == null
                || categoria.getNome().isBlank()) {
            throw new BusinessException("Nome da categoria inválida!");
        } else if (catRepo.buscar(categoria.getId()) == null) {
            throw new BusinessException(
                    "Categoria não cadastrada: " + categoria.getNome());
        }

        return repo.listar(categoria);
    }

    @Override
    public Map<String, Item> listarPorFornecedor(Fornecedor fornecedor) {
        if (fornecedor == null) {
            throw new BusinessException("Fornecedor inválido!");
        } else if (fornecedor.getNome() == null
                || fornecedor.getNome().isBlank()) {
            throw new BusinessException("Nome do fornecedor inválido!");
        } else if (fornRepo.buscar(fornecedor.getId()) == null) {
            throw new BusinessException(
                    "Fornecedor não cadastrado: " + fornecedor.getNome());
        }

        return repo.listar(fornecedor);
    }

    @Override
    public void atualizar(Item item) {
        validarDadosAtualizacao(item);

        Item existente = buscar(item.getId());

        atualizarCategoria(existente, item);
        atualizarFornecedor(existente, item);
        atualizarDadosBasicos(existente, item);

        if (!repo.atualizar(existente)) {
            throw new BusinessException("Não foi possível atualizar!");
        }

        atualizarHistoricoReferencias(existente);
    }

    private void validarDadosAtualizacao(Item item) {
        if (item == null
                || item.getId() == null
                || item.getId().isBlank()) {
            throw new BusinessException("Item inválido!");
        } else if (item.getNome() == null
                || item.getNome().isBlank()) {
            throw new BusinessException("Nome do item inválido!");
        } else if (item.getTaxaDiaria() != null
                && item.getTaxaDiaria().signum() <= 0) {
            throw new BusinessException("Taxa diária inválida!");
        } else if (item.getValorReposicao() != null
                && item.getValorReposicao().signum() <= 0) {
            throw new BusinessException("Valor de reposição inválido!");
        }
    }

    private void atualizarCategoria(Item existente, Item item) {
        if (item.getCategoria() != null
                && item.getCategoria().getId() != null) {

            Categoria categoria =
                    catRepo.buscar(item.getCategoria().getId());

            if (categoria == null) {
                throw new BusinessException(
                        "Categoria não cadastrada: "
                                + item.getCategoria().getNome());
            }

            existente.setCategoria(categoria);
        }
    }

    private void atualizarFornecedor(Item existente, Item item) {
        if (item.getFornecedor() != null
                && item.getFornecedor().getId() != null) {

            Fornecedor fornecedor =
                    fornRepo.buscar(item.getFornecedor().getId());

            if (fornecedor == null) {
                throw new BusinessException(
                        "Fornecedor não cadastrado: "
                                + item.getFornecedor().getNome());
            }

            existente.setFornecedor(fornecedor);
        }
    }

    private void atualizarDadosBasicos(Item existente, Item item) {
        existente.setNome(item.getNome());

        if (item.getTaxaDiaria() != null) {
            existente.setTaxaDiaria(item.getTaxaDiaria());
        }

        if (item.getValorReposicao() != null) {
            existente.setValorReposicao(item.getValorReposicao());
        }
    }

    private void atualizarHistoricoReferencias(Item item) {
        Categoria cat = catRepo.buscar(item.getCategoria().getId());
        cat.setHistorico(true);
        catRepo.atualizar(cat);

        Fornecedor forn = fornRepo.buscar(item.getFornecedor().getId());
        forn.setHistorico(true);
        fornRepo.atualizar(forn);
    }

    @Override
    public void deletar(String id) {
        if (id == null || id.isBlank()) {
            throw new BusinessException("Id do item inválido!");
        }

        Item item = repo.buscar(id);

        if (item == null) {
            throw new BusinessException("Item não encontrado: " + id);
        }

        if (item.hasHistorico()) {
            throw new BusinessException(
                    "O item não pode ser excluido, tem histórico");
        }

        if (!repo.deletar(id)) {
            throw new BusinessException(
                    "Houve algum erro ao deletar o item");
        }
    }
}
