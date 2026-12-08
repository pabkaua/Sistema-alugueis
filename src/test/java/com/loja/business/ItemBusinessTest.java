
package com.loja.business;

import com.loja.exceptions.BusinessException;
import com.loja.model.Categoria;
import com.loja.model.Fornecedor;
import com.loja.model.Item;
import com.loja.repositories.CategoriaRepositoryFake;
import com.loja.repositories.FornecedorRepositoryFake;
import com.loja.repositories.ItemRepositoryFake;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ItemBusinessTest {

    private ItemRepositoryFake itemRepo;
    private CategoriaRepositoryFake categoriaRepo;
    private FornecedorRepositoryFake fornecedorRepo;
    private ItemBusiness business;

    private Categoria categoria;
    private Fornecedor fornecedor;

    @BeforeEach
    void setUp() {
        itemRepo = new ItemRepositoryFake();
        categoriaRepo = new CategoriaRepositoryFake();
        fornecedorRepo = new FornecedorRepositoryFake();
        business = new ItemBusiness(itemRepo, categoriaRepo, fornecedorRepo);

        categoria = new Categoria("C1", "Ferramentas");
        categoriaRepo.salvar(categoria);

        fornecedor = new Fornecedor(
                "F1", "Bosch", "12345678000199", "87999999999");
        fornecedorRepo.salvar(fornecedor);
    }

    private Item criarItem(String id, String nome, String status) {
        return new Item(
                id, nome,
                new BigDecimal("25.00"),
                new BigDecimal("250.00"),
                status, categoria, fornecedor);
    }

    @Test
    void deveCadastrarItemComSucesso() {
        Item item = criarItem("I1", "Furadeira", "DISPONIVEL");

        business.cadastrar(item);

        Item salvo = business.buscar("I1");
        assertNotNull(salvo);
        assertEquals("Furadeira", salvo.getNome());
        assertEquals("DISPONIVEL", salvo.getStatus());
    }

    @Test
    void deveDefinirStatusDisponivelQuandoStatusNuloOuEmBranco() {
        Item itemNulo = criarItem("I1", "Furadeira", null);
        Item itemBranco = criarItem("I2", "Serra", "   ");

        business.cadastrar(itemNulo);
        business.cadastrar(itemBranco);

        assertEquals("DISPONIVEL", business.buscar("I1").getStatus());
        assertEquals("DISPONIVEL", business.buscar("I2").getStatus());
    }

    @Test
    void naoDeveCadastrarItemComDadosInvalidosOuDuplicados() {
        assertThrows(BusinessException.class,
                () -> business.cadastrar(null));

        Item idInvalido = criarItem("  ", "Furadeira", "DISPONIVEL");
        assertThrows(BusinessException.class,
                () -> business.cadastrar(idInvalido));

        Item nomeInvalido = criarItem("I1", "  ", "DISPONIVEL");
        assertThrows(BusinessException.class,
                () -> business.cadastrar(nomeInvalido));

        Item semCat = new Item(
                "I1", "Furadeira", BigDecimal.TEN, BigDecimal.TEN,
                "DISPONIVEL", null, fornecedor);

        assertThrows(BusinessException.class,
                () -> business.cadastrar(semCat));

        Item catInexistente = new Item(
                "I1", "Furadeira", BigDecimal.TEN, BigDecimal.TEN,
                "DISPONIVEL",
                new Categoria("C99", "Inexistente"), fornecedor);

        assertThrows(BusinessException.class,
                () -> business.cadastrar(catInexistente));

        Item fornInexistente = new Item(
                "I1", "Furadeira", BigDecimal.TEN, BigDecimal.TEN,
                "DISPONIVEL", categoria,
                new Fornecedor("F99", "Inexistente", "000", "000"));

        assertThrows(BusinessException.class,
                () -> business.cadastrar(fornInexistente));

        business.cadastrar(criarItem("I1", "Furadeira", "DISPONIVEL"));

        Item duplicado = criarItem("I1", "Outra", "DISPONIVEL");

        assertThrows(BusinessException.class,
                () -> business.cadastrar(duplicado));
    }

    @Test
    void deveLancarExcecaoAoBuscarIdInvalidoOuInexistente() {
        assertThrows(BusinessException.class,
                () -> business.buscar(null));

        assertThrows(BusinessException.class,
                () -> business.buscar("  "));

        assertThrows(BusinessException.class,
                () -> business.buscar("NAO_EXISTE"));
    }

    @Test
    void deveListarPorStatusCategoriaEFornecedor() {
        Categoria outraCat = new Categoria("C2", "Escadas");
        categoriaRepo.salvar(outraCat);

        Fornecedor outroForn = new Fornecedor(
                "F2", "Makita", "98765432000100", "87988888888");
        fornecedorRepo.salvar(outroForn);

        business.cadastrar(criarItem("I1", "Furadeira", "DISPONIVEL"));

        business.cadastrar(new Item(
                "I2", "Escada", BigDecimal.TEN, BigDecimal.TEN,
                "ALUGADO", outraCat, outroForn));

        assertEquals(2, business.listar().size());

        Map<String, Item> disponiveis = business.listarPorStatus("DISPONIVEL");
        assertEquals(1, disponiveis.size());
        assertTrue(disponiveis.containsKey("I1"));

        Map<String, Item> porCat = business.listarPorCategoria(categoria);
        assertEquals(1, porCat.size());
        assertTrue(porCat.containsKey("I1"));

        Map<String, Item> porForn = business.listarPorFornecedor(outroForn);
        assertEquals(1, porForn.size());
        assertTrue(porForn.containsKey("I2"));
    }

    @Test
    void deveAtualizarItemExistente() {
        business.cadastrar(criarItem("I1", "Furadeira", "DISPONIVEL"));

        Item atualizado = criarItem("I1", "Furadeira Pro", "DISPONIVEL");
        business.atualizar(atualizado);

        assertEquals("Furadeira Pro", business.buscar("I1").getNome());
    }

    @Test
    void atualizarNaoDeveAlterarStatusNemHistorico() {
        Item alugado = criarItem("I1", "Furadeira", "ALUGADO");
        alugado.setHistorico(true);
        business.cadastrar(alugado);

        business.atualizar(criarItem("I1", "Furadeira Pro", "DISPONIVEL"));

        Item salvo = business.buscar("I1");

        assertEquals("Furadeira Pro", salvo.getNome());
        assertEquals("ALUGADO", salvo.getStatus());
        assertTrue(salvo.hasHistorico());
    }

    @Test
    void atualizarDeveRejeitarCatEValoresInvalidos() {
        business.cadastrar(criarItem("I1", "Furadeira", "DISPONIVEL"));

        Item categoriaInvalida = new Item(
                "I1", "Furadeira", BigDecimal.TEN, BigDecimal.TEN,
                "DISPONIVEL",
                new Categoria("C99", "Inexistente"), fornecedor);

        assertThrows(BusinessException.class,
                () -> business.atualizar(categoriaInvalida));

        Item taxaInvalida = new Item(
                "I1", "Furadeira", BigDecimal.ZERO, BigDecimal.TEN,
                "DISPONIVEL", categoria, fornecedor);

        assertThrows(BusinessException.class,
                () -> business.atualizar(taxaInvalida));
    }

    @Test
    void naoDeveAtualizarItemInvalidoOuInexistente() {
        assertThrows(BusinessException.class,
                () -> business.atualizar(null));

        Item idInvalido = criarItem("  ", "Furadeira", "DISPONIVEL");

        assertThrows(BusinessException.class,
                () -> business.atualizar(idInvalido));

        Item inexistente = criarItem("I99", "Furadeira", "DISPONIVEL");

        assertThrows(BusinessException.class,
                () -> business.atualizar(inexistente));
    }

    @Test
    void deveDeletarItemSemHistorico() {
        business.cadastrar(criarItem("I1", "Furadeira", "DISPONIVEL"));

        business.deletar("I1");

        assertThrows(BusinessException.class,
                () -> business.buscar("I1"));
    }

    @Test
    void naoDeveDeletarItemComHistoricoOuInexistente() {
        assertThrows(BusinessException.class,
                () -> business.deletar(null));

        assertThrows(BusinessException.class,
                () -> business.deletar("  "));

        assertThrows(BusinessException.class,
                () -> business.deletar("I99"));

        Item comHistorico = criarItem("I1", "Furadeira", "DISPONIVEL");
        comHistorico.setHistorico(true);
        business.cadastrar(comHistorico);

        assertThrows(BusinessException.class,
                () -> business.deletar("I1"));
    }
}
