
package com.loja.business;

import com.loja.exceptions.BusinessException;
import com.loja.model.Administrador;
import com.loja.model.Cliente;
import com.loja.model.Funcionario;
import com.loja.model.Usuario;
import com.loja.repositories.UsuarioRepositoryFake;
import com.loja.util.UsuarioTestHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioBusinessTest {

    private UsuarioRepositoryFake repositorio;
    private UsuarioBusiness business;

    @BeforeEach
    void setUp() {
        repositorio = new UsuarioRepositoryFake();
        business = new UsuarioBusiness(repositorio);
    }

    @Test
    @DisplayName("cadastrar: deve salvar usuário quando login não existe")
    void cadastrar_deveSalvar_quandoLoginNaoExiste() {
        Cliente cliente = new Cliente("João", "joao@email.com", "123");

        business.cadastrar(cliente);

        assertNotNull(cliente.getId());
        assertNotNull(repositorio.buscar(cliente.getId()));
    }

    @Test
    @DisplayName("cadastrar: deve lançar exceção quando login já está cadastrado")
    void cadastrar_deveLancarExcecao_quandoLoginJaExiste() {
        business.cadastrar(new Cliente("João", "joao@email.com", "123"));
        Cliente duplicado = new Cliente("João 2", "joao@email.com", "456");

        assertThrows(RuntimeException.class, () -> business.cadastrar(duplicado));
        assertEquals(1, repositorio.listar().size());
    }

    @Test
    @DisplayName("cadastrar: deve permitir logins diferentes")
    void cadastrar_devePermitir_loginsDiferentes() {
        business.cadastrar(new Cliente("João", "joao@email.com", "123"));
        business.cadastrar(new Cliente("Maria", "maria@email.com", "456"));

        assertEquals(2, business.listar().size());
    }

    @Test
    @DisplayName("buscarPorId: deve retornar usuário quando id existe")
    void buscarPorId_deveRetornarUsuario_quandoIdExiste() {
        Cliente cliente = new Cliente("João", "joao@email.com", "123");
        business.cadastrar(cliente);

        Usuario resultado = business.buscarPorId(cliente.getId());

        assertEquals("João", resultado.getNome());
    }

    @Test
    @DisplayName("buscarPorId: deve lançar exceção quando id não existe")
    void buscarPorId_deveLancarExcecao_quandoIdNaoExiste() {
        assertThrows(RuntimeException.class, () -> business.buscarPorId("99"));
    }

    @Test
    @DisplayName("buscarPorEmail: deve retornar usuário quando email existe")
    void buscarPorEmail_deveRetornarUsuario_quandoEmailExiste() {
        Cliente cliente = new Cliente("João", "joao@email.com", "123");
        business.cadastrar(cliente);

        Usuario resultado = business.buscarPorEmail("joao@email.com");

        assertNotNull(resultado);
        assertEquals(cliente.getId(), resultado.getId());
    }

    @Test
    @DisplayName("buscarPorEmail: deve lançar exceção quando email não existe")
    void buscarPorEmail_deveLancarExcecao_quandoEmailNaoExiste() {
        assertThrows(RuntimeException.class,
                () -> business.buscarPorEmail("naoexiste@email.com"));
    }

    @Test
    @DisplayName("autenticar: deve retornar usuário quando credenciais corretas")
    void autenticar_deveRetornarUsuario_quandoCredenciaisCorretas() {
        Cliente cliente = new Cliente("João", "joao@email.com", "senha123");
        cliente.setAtivo(true);
        business.cadastrar(cliente);

        Usuario resultado = business.autenticar("joao@email.com", "senha123");

        assertNotNull(resultado);
        assertEquals("João", resultado.getNome());
    }

    @Test
    @DisplayName("autenticar: deve lançar exceção quando senha está errada")
    void autenticar_deveLancarExcecao_quandoSenhaErrada() {
        business.cadastrar(new Cliente("João", "joao@email.com", "senha123"));

        assertThrows(RuntimeException.class,
                () -> business.autenticar("joao@email.com", "senhaErrada"));
    }

    @Test
    @DisplayName("autenticar: deve lançar exceção quando email não existe")
    void autenticar_deveLancarExcecao_quandoEmailNaoExiste() {
        assertThrows(RuntimeException.class,
                () -> business.autenticar("naoexiste@email.com", "123"));
    }

    @Test
    @DisplayName("inativo: deve lançar exceção quando usuário não ativo")
    void autenticar_deveLancarExcecao_quandoInativo() {
        Cliente usuario = new Cliente("Teste", "teste@email.com", "123");
        usuario.setAtivo(false);
        business.cadastrar(usuario);

        String login = usuario.getLogin();
        String senha = usuario.getSenha();

        assertThrows(RuntimeException.class,
                () -> business.autenticar(login, senha));
    }

    @Test
    @DisplayName("autenticar: deve ser case-insensitive no email")
    void autenticar_deveFuncionar_comEmailEmCaseDiferente() {
        Cliente cliente = new Cliente("João", "joao@email.com", "123");
        cliente.setAtivo(true);

        business.cadastrar(cliente);

        Usuario resultado = business.autenticar("JOAO@EMAIL.COM", "123");

        assertNotNull(resultado);
    }

    @Test
    @DisplayName("atualizar: deve alterar nome, login e senha")
    void atualizar_deveAlterarDados_quandoUsuarioExiste() {
        Cliente original = new Cliente("João", "joao@email.com", "123");
        business.cadastrar(original);

        Cliente dadosNovos = new Cliente("João Novo", "novo@email.com", "456");
        UsuarioTestHelper.atribuirId(dadosNovos, original.getId());

        business.atualizar(dadosNovos);

        Usuario atualizado = repositorio.buscar(original.getId());

        assertEquals("João Novo", atualizado.getNome());
        assertEquals("novo@email.com", atualizado.getLogin());
        assertEquals("456", atualizado.getSenha());
    }

    @Test
    @DisplayName("atualizar: deve copiar ativo, inadimplente e historico de Cliente")
    void atualizar_deveCopiarAtributosDeCliente() {
        Cliente original = new Cliente("João", "joao@email.com", "123");
        original.setAtivo(true);
        business.cadastrar(original);

        Cliente dadosNovos = new Cliente("João", "joao@email.com", "123");
        UsuarioTestHelper.atribuirId(dadosNovos, original.getId());

        dadosNovos.setAtivo(false);
        dadosNovos.setInadimplente(true);
        dadosNovos.setHistorico(true);

        business.atualizar(dadosNovos);

        Cliente atualizado = (Cliente) repositorio.buscar(original.getId());

        assertFalse(atualizado.isAtivo());
        assertTrue(atualizado.isInadimplente());
        assertTrue(atualizado.hasHistorico());
    }

    @Test
    @DisplayName("atualizar: deve copiar cargo, historico e ativo de Funcionario")
    void atualizar_deveCopiarAtributosDeFuncionario() {
        Funcionario original = new Funcionario(
                "Ana", "ana@email.com", "123", "Atendente");

        original.setAtivo(true);
        business.cadastrar(original);

        Funcionario dadosNovos = new Funcionario(
                "Ana", "ana@email.com", "123", "Gerente");

        UsuarioTestHelper.atribuirId(dadosNovos, original.getId());

        dadosNovos.setAtivo(false);
        dadosNovos.setHistorico(true);

        business.atualizar(dadosNovos);

        Funcionario atualizado = (Funcionario) repositorio.buscar(original.getId());

        assertEquals("Gerente", atualizado.getCargo());
        assertTrue(atualizado.hasHistorico());
        assertFalse(atualizado.isAtivo());
    }

    @Test
    @DisplayName("atualizar: deve copiar nivelAcesso, departamento e ativo de Administrador")
    void atualizar_deveCopiarAtributosDeAdministrador() {
        Administrador original = new Administrador(
                "Carlos", "carlos@email.com", "123", 1, "TI");

        original.setAtivo(true);
        business.cadastrar(original);

        Administrador dadosNovos = new Administrador(
                "Carlos", "carlos@email.com", "123", 3, "Diretoria");

        UsuarioTestHelper.atribuirId(dadosNovos, original.getId());
        dadosNovos.setAtivo(false);

        business.atualizar(dadosNovos);

        Administrador atualizado = (Administrador) repositorio.buscar(original.getId());

        assertEquals(3, atualizado.getNivelAcesso());
        assertEquals("Diretoria", atualizado.getDepartamento());
        assertFalse(atualizado.isAtivo());
    }

    @Test
    @DisplayName("atualizar: deve lançar BusinessException quando login pertence a outro usuário")
    void atualizar_deveLancarExcecao_quandoLoginPertenceAOutroUsuario() {
        Cliente joao = new Cliente("João", "joao@email.com", "123");
        Cliente maria = new Cliente("Maria", "maria@email.com", "456");

        business.cadastrar(joao);
        business.cadastrar(maria);

        Cliente dadosConflitantes = new Cliente("Maria", "JOAO@EMAIL.COM", "456");
        UsuarioTestHelper.atribuirId(dadosConflitantes, maria.getId());

        assertThrows(BusinessException.class,
                () -> business.atualizar(dadosConflitantes));

        assertEquals("maria@email.com", repositorio.buscar(maria.getId()).getLogin());
    }

    @Test
    @DisplayName("atualizar: deve lançar exceção quando usuário não existe")
    void atualizar_deveLancarExcecao_quandoUsuarioNaoExiste() {
        Cliente cliente = new Cliente("X", "x@x.com", "x");
        UsuarioTestHelper.atribuirId(cliente, "99");

        assertThrows(RuntimeException.class,
                () -> business.atualizar(cliente));
    }

    @Test
    @DisplayName("deletar: deve remover usuário existente")
    void deletar_deveRemoverUsuario_quandoExiste() {
        Cliente cliente = new Cliente("João", "joao@email.com", "123");
        business.cadastrar(cliente);

        business.deletar(cliente.getId());

        assertNull(repositorio.buscar(cliente.getId()));
    }

    @Test
    @DisplayName("deletar: deve lançar exceção quando usuário não existe")
    void deletar_deveLancarExcecao_quandoUsuarioNaoExiste() {
        assertThrows(RuntimeException.class, () -> business.deletar("99"));
    }

    @Test
    @DisplayName("listar: deve retornar todos os usuários cadastrados")
    void listar_deveRetornarTodosOsUsuarios() {
        business.cadastrar(new Cliente("João", "joao@email.com", "123"));
        business.cadastrar(new Administrador("Carlos", "carlos@email.com", "abc", 1, "TI"));

        Map<String, Usuario> resultado = business.listar();

        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("listar: deve retornar mapa vazio quando não há usuários")
    void listar_deveRetornarVazio_quandoNenhumCadastrado() {
        assertTrue(business.listar().isEmpty());
    }

    @Test
    @DisplayName("listarPorPerfil: deve retornar apenas clientes")
    void listarPorPerfil_deveRetornarApenasClientes() {
        Cliente c1 = new Cliente("João", "joao@email.com", "123");
        Cliente c2 = new Cliente("Maria", "maria@email.com", "456");
        Administrador adm = new Administrador("Carlos", "carlos@email.com", "abc", 1, "TI");

        business.cadastrar(c1);
        business.cadastrar(c2);
        business.cadastrar(adm);

        Map<String, Usuario> clientes = business.listarPorPerfil("CLIENTE");

        assertEquals(2, clientes.size());
        assertTrue(clientes.containsKey(c1.getId()));
        assertTrue(clientes.containsKey(c2.getId()));
        assertFalse(clientes.containsKey(adm.getId()));
    }

    @Test
    @DisplayName("listarPorPerfil: deve retornar apenas funcionários")
    void listarPorPerfil_deveRetornarApenasFuncionarios() {
        Funcionario func = new Funcionario("Ana", "ana@email.com", "123", "Caixa");

        business.cadastrar(func);
        business.cadastrar(new Cliente("João", "joao@email.com", "456"));

        Map<String, Usuario> funcionarios = business.listarPorPerfil("FUNCIONARIO");

        assertEquals(1, funcionarios.size());
        assertTrue(funcionarios.containsKey(func.getId()));
    }

    @Test
    @DisplayName("listarPorPerfil: deve retornar vazio quando perfil não tem usuários")
    void listarPorPerfil_deveRetornarVazio_quandoNenhumNoPerfil() {
        business.cadastrar(new Cliente("João", "joao@email.com", "123"));

        Map<String, Usuario> admins = business.listarPorPerfil("ADMINISTRADOR");

        assertTrue(admins.isEmpty());
    }

    @Test
    @DisplayName("cadastrar: deve recusar usuário nulo e nome, login ou senha vazios")
    void cadastrar_deveRecusarDadosInvalidos() {
        Cliente semNome = new Cliente(" ", "a@email.com", "123");
        Cliente semLogin = new Cliente("Ana", null, "123");
        Cliente semSenha = new Cliente("Ana", "a@email.com", "");

        assertThrows(BusinessException.class, () -> business.cadastrar(null));
        assertThrows(BusinessException.class, () -> business.cadastrar(semNome));
        assertThrows(BusinessException.class, () -> business.cadastrar(semLogin));
        assertThrows(BusinessException.class, () -> business.cadastrar(semSenha));
    }
}
