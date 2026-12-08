package com.loja.business;

import com.loja.business.interfaces.IMultaBusiness;
import com.loja.model.*;
import com.loja.repositories.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ContratoBusinessTest {

    private ContratoRepositoryFake contratoRepo;
    private ItemRepositoryFake itemRepo;
    private UsuarioRepositoryFake usuarioRepo;
    private CategoriaRepositoryFake categoriaRepo;
    private FornecedorRepositoryFake fornecedorRepo;
    private MultaRepositoryFake multaRepo;

    private ContratoBusiness business;

    private Cliente clienteAdimplente;
    private Cliente clienteInadimplente;
    private Item itemDisponivel;
    private Item itemAlugado;

    @BeforeEach
    void setUp() {
        contratoRepo = new ContratoRepositoryFake();
        itemRepo = new ItemRepositoryFake();
        usuarioRepo = new UsuarioRepositoryFake();
        categoriaRepo = new CategoriaRepositoryFake();
        fornecedorRepo = new FornecedorRepositoryFake();
        multaRepo = new MultaRepositoryFake();

        ItemBusiness itemBusiness = new ItemBusiness(itemRepo, categoriaRepo, fornecedorRepo);
        UsuarioBusiness usuarioBusiness = new UsuarioBusiness(usuarioRepo);
        IMultaBusiness multaBusiness = new MultaBusiness(multaRepo);

        business = new ContratoBusiness(contratoRepo, itemBusiness, usuarioBusiness, multaBusiness);

        // cliente adimplente
        clienteAdimplente = new Cliente("João", "joao@email.com", "123");
        usuarioRepo.salvar(clienteAdimplente);

        // cliente inadimplente
        clienteInadimplente = new Cliente("Maria", "maria@email.com", "456");
        clienteInadimplente.setInadimplente(true);
        usuarioRepo.salvar(clienteInadimplente);

        // item disponível
        itemDisponivel = new Item("I1", "Furadeira", new BigDecimal("50.00"), new BigDecimal("500.00"), "DISPONIVEL", null, null);
        itemRepo.salvar(itemDisponivel);

        // item já alugado
        itemAlugado = new Item("I2", "Escada", new BigDecimal("30.00"), new BigDecimal("300.00"), "ALUGADO", null, null);
        itemRepo.salvar(itemAlugado);
    }

    // registrarAluguel
    @Test
    @DisplayName("registrarAluguel: deve criar contrato quando cliente e item estão ok")
    void registrarAluguel_deveCriarContrato_quandoDadosValidos() {
        LocalDate retirada   = LocalDate.now();
        LocalDate devolucao  = retirada.plusDays(5);

        ContratoAluguel contrato = business.registrarAluguel(clienteAdimplente.getId(), "I1", retirada, devolucao);

        assertNotNull(contrato);
        assertEquals("ATIVO", contrato.getStatus());
        assertEquals(0, new BigDecimal("250").compareTo(contrato.getValorTotal()));
    }

    @Test
    @DisplayName("registrarAluguel: deve marcar item como ALUGADO após registrar")
    void registrarAluguel_deveMudarStatusItem_paraAlugado() {
        business.registrarAluguel(clienteAdimplente.getId(), "I1", LocalDate.now(), LocalDate.now().plusDays(3));

        assertEquals("ALUGADO", itemAlugado.getStatus());
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("cenariosDeErroRegistrarAluguel")
    void registrarAluguel_deveLancarExcecao(String tipoCliente, String itemId, String motivo) {
        String clienteId = switch (tipoCliente) {
            case "ADIMPLENTE" -> clienteAdimplente.getId();
            case "INADIMPLENTE" -> clienteInadimplente.getId();
            default -> tipoCliente;
        };
        LocalDate retirada  = LocalDate.now();
        LocalDate devolucao = retirada.plusDays(3);

        assertThrows(RuntimeException.class, () ->
                business.registrarAluguel(clienteId, itemId, retirada, devolucao)
        );
    }

    private static Stream<Arguments> cenariosDeErroRegistrarAluguel() {
        return Stream.of(
                Arguments.of("INADIMPLENTE", "I1", "cliente é inadimplente (RN04)"),
                Arguments.of("ADIMPLENTE", "I2", "item não está disponível (RN01)"),
                Arguments.of("INVALIDO", "I1", "cliente não existe"),
                Arguments.of("ADIMPLENTE", "INVALIDO", "item não existe")
        );
    }

    @Test
    @DisplayName("registrarAluguel: deve lançar exceção quando cliente não existe")
    void registrarAluguel_deveLancarExcecao_quandoClienteNaoExiste() {
        LocalDate retirada  = LocalDate.now();
        LocalDate devolucao = retirada.plusDays(3);

        assertThrows(RuntimeException.class, () ->
                business.registrarAluguel("INVALIDO", "I1", retirada, devolucao)
        );
    }

    @Test
    @DisplayName("registrarAluguel: deve lançar exceção quando item não existe")
    void registrarAluguel_deveLancarExcecao_quandoItemNaoExiste() {
        LocalDate retirada  = LocalDate.now();
        LocalDate devolucao = retirada.plusDays(3);
        String clienteId = clienteAdimplente.getId();

        assertThrows(RuntimeException.class, () ->
                business.registrarAluguel(clienteId, "INVALIDO", retirada, devolucao)
        );
    }

    @Test
    @DisplayName("registrarAluguel: multa PENDENTE bloqueia e multa QUITADA libera")
    void registrarAluguel_multaPendenteBloqueia_quitadaLibera() {
        ContratoAluguel antigo = new ContratoAluguel(
                "C0",
                clienteAdimplente,
                itemAlugado,
                LocalDate.now().minusDays(10),
                LocalDate.now().minusDays(5),
                LocalDate.now(),
                new BigDecimal("100.00"),
                "ENCERRADO"
        );

        Multa multa = new Multa("M1", antigo, "Atraso", new BigDecimal("20.00"), new BigDecimal("5.50"), 5, "PENDENTE");
        multaRepo.salvar(multa);

        LocalDate retirada = LocalDate.now();
        assertThrows(com.loja.exceptions.BusinessException.class,
                () -> business.registrarAluguel(clienteAdimplente.getId(), "I1", retirada, retirada.plusDays(2)));

        multa.setStatus("QUITADA");
        assertNotNull(business.registrarAluguel(clienteAdimplente.getId(), "I1", retirada, retirada.plusDays(2)));
    }

    @Test
    @DisplayName("processarDevolucao: com atraso deve enviar a multa para o repositório")
    void processarDevolucao_comAtraso_deveGravarMultaJuntoComDevolucao() {
        // o business usa America/Sao_Paulo; o teste precisa usar o mesmo fuso
        LocalDate hoje = LocalDate.now(java.time.ZoneId.of("America/Sao_Paulo"));
        ContratoAluguel contrato = business.registrarAluguel(clienteAdimplente.getId(), "I1",
                hoje.minusDays(10), hoje.minusDays(3));

        business.processarDevolucao(contrato.getId());

        Multa multa = contratoRepo.multaGravada;
        assertNotNull(multa);
        assertEquals(3, multa.getDiasAtraso());
        assertEquals("PENDENTE", multa.getStatus());
        assertEquals(0, new BigDecimal("36.50").compareTo(multa.getValorTotal()));
    }

    @Test
    @DisplayName("processarDevolucao: no prazo não deve gerar multa")
    void processarDevolucao_noPrazo_naoDeveGerarMulta() {
        ContratoAluguel contrato = business.registrarAluguel(clienteAdimplente.getId(), "I1",
                LocalDate.now(), LocalDate.now().plusDays(3));

        business.processarDevolucao(contrato.getId());

        assertNull(contratoRepo.multaGravada);
    }

    // processarDevolucao
    @Test
    @DisplayName("processarDevolucao: deve encerrar contrato e liberar item")
    void processarDevolucao_deveEncerrarContrato_e_liberarItem() {
        ContratoAluguel contrato = business.registrarAluguel(clienteAdimplente.getId(), "I1", LocalDate.now(), LocalDate.now().plusDays(3));

        ContratoAluguel encerrado = business.processarDevolucao(contrato.getId());

        assertEquals("ENCERRADO", encerrado.getStatus());
        assertNotNull(encerrado.getDataEfetivaDevolucao());
        assertEquals("DISPONIVEL", itemDisponivel.getStatus());
    }

    @Test
    @DisplayName("processarDevolucao: deve lançar exceção quando contrato não existe")
    void processarDevolucao_deveLancarExcecao_quandoContratoNaoExiste() {
        assertThrows(RuntimeException.class, () ->
                business.processarDevolucao("INVALIDO")
        );
    }

    @Test
    @DisplayName("processarDevolucao: deve lançar exceção quando contrato já está encerrado")
    void processarDevolucao_deveLancarExcecao_quandoContratoJaEncerrado() {
        ContratoAluguel contrato = business.registrarAluguel(clienteAdimplente.getId(), "I1", LocalDate.now(), LocalDate.now().plusDays(3));
        business.processarDevolucao(contrato.getId());

        String contratoId = contrato.getId();
        assertThrows(RuntimeException.class, () ->
                business.processarDevolucao(contratoId)
        );
    }

    // listar
    @Test
    @DisplayName("listarAtivos: deve retornar apenas contratos com status ATIVO")
    void listarAtivos_deveRetornarApenasAtivos() {
        ContratoAluguel contrato = business.registrarAluguel(clienteAdimplente.getId(), "I1", LocalDate.now(), LocalDate.now().plusDays(3));
        business.processarDevolucao(contrato.getId()); // encerra o contrato

        Map<String, ContratoAluguel> ativos = business.listarAtivos();

        assertTrue(ativos.isEmpty());
    }

    @Test
    @DisplayName("listarPorCliente: deve retornar apenas contratos do cliente informado")
    void listarPorCliente_deveRetornarContratosDo_clienteCorreto() {
        business.registrarAluguel(clienteAdimplente.getId(), "I1", LocalDate.now(), LocalDate.now().plusDays(3));

        Map<String, ContratoAluguel> resultado = business.listarPorCliente(clienteAdimplente.getId());

        assertEquals(1, resultado.size());
        resultado.values().forEach(c -> assertEquals(clienteAdimplente.getId(), c.getCliente().getId()));
    }

    @Test
    @DisplayName("listar: deve retornar todos os contratos")
    void listar_deveRetornarTodosOsContratos() {
        business.registrarAluguel(clienteAdimplente.getId(), "I1", LocalDate.now(), LocalDate.now().plusDays(3));

        assertEquals(1, business.listar().size());
    }

    @Test
    @DisplayName("registrarAluguel e listarPorCliente: ID de funcionário deve lançar BusinessException")
    void clienteInformadoQueNaoECliente_deveLancarBusinessException() {
        Funcionario funcionario = new Funcionario("Ana", "ana@email.com", "123", "Atendente");
        usuarioRepo.salvar(funcionario);
        String id = funcionario.getId();
        LocalDate hoje = LocalDate.now();

        assertThrows(com.loja.exceptions.BusinessException.class,
                () -> business.registrarAluguel(id, "I1", hoje, hoje.plusDays(2)));
        assertThrows(com.loja.exceptions.BusinessException.class,
                () -> business.listarPorCliente(id));
    }
}
