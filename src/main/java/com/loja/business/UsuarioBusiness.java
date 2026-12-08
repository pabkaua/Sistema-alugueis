package com.loja.business;

import com.loja.business.interfaces.IUsuarioBusiness;
import com.loja.exceptions.BusinessException;
import com.loja.exceptions.PersistenciaException;
import com.loja.model.Administrador;
import com.loja.model.Cliente;
import com.loja.model.Funcionario;
import com.loja.model.Usuario;
import com.loja.repositories.interfaces.IUsuarioRepository;

import java.util.Map;

public class UsuarioBusiness implements IUsuarioBusiness {
    private final IUsuarioRepository usuarioRepository;

    public UsuarioBusiness(IUsuarioRepository repository) {
        this.usuarioRepository = repository;
    }

    @Override
    public void cadastrar(Usuario usuario) {
        if (usuario == null) {
            throw new BusinessException("Usuário inválido!");
        } else if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new BusinessException("Nome do usuário inválido!");
        } else if (usuario.getLogin() == null || usuario.getLogin().isBlank()) {
            throw new BusinessException("Login do usuário inválido!");
        } else if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new BusinessException("Senha do usuário inválida!");
        }
        if (usuarioRepository.buscarPorEmail(usuario.getLogin()) != null) {
            throw new BusinessException("Login já cadastrado: " + usuario.getLogin());
        }
        usuarioRepository.salvar(usuario);
    }

    @Override
    public Usuario buscarPorId(String id) {
        Usuario usuario = usuarioRepository.buscar(id);
        if (usuario == null) {
            throw new BusinessException("Usuário não encontrado: " + id);
        }
        return usuario;
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        Usuario usuario = usuarioRepository.buscarPorEmail(email);
        if (usuario == null) {
            throw new BusinessException("Usuário não encontrado: " + email);
        }
        return usuario;
    }

    @Override
    public Map<String, Usuario> listar() {
        return usuarioRepository.listar();
    }

    @Override
    public Map<String, Usuario> listarPorPerfil(String perfil) {
        // Delega ao repositório, que já filtra eficientemente
        return usuarioRepository.listar(perfil);
    }

    @Override
    public void atualizar(Usuario dados) {
        if (dados == null) {
            throw new BusinessException("Dados do usuário não podem ser nulos.");
        }
        Usuario existente = usuarioRepository.buscar(dados.getId());
        if (existente == null) {
            throw new BusinessException("Usuário não encontrado");
        }
        validarConflitoLogin(existente, dados.getLogin());

        existente.setNome(dados.getNome());
        existente.setLogin(dados.getLogin());
        existente.setSenha(dados.getSenha());
        existente.setAtivo(dados.isAtivo());
        copiarAtributosEspecificos(existente, dados);

        usuarioRepository.atualizar(existente);
    }

    private void validarConflitoLogin(Usuario existente, String novoLogin) {
        if (novoLogin == null || novoLogin.equalsIgnoreCase(existente.getLogin())) {
            return;
        }
        Usuario comMesmoLogin = usuarioRepository.buscarPorEmail(novoLogin);
        if (comMesmoLogin != null && !comMesmoLogin.getId().equals(existente.getId())) {
            throw new BusinessException("Login já cadastrado: " + novoLogin);
        }
    }

    private void copiarAtributosEspecificos(Usuario existente, Usuario dados) {
        if (existente instanceof Cliente clienteExistente && dados instanceof Cliente clienteDados) {
            clienteExistente.setInadimplente(clienteDados.isInadimplente());
            clienteExistente.setHistorico(clienteDados.hasHistorico());
        } else if (existente instanceof Funcionario funcExistente && dados instanceof Funcionario funcDados) {
            funcExistente.setCargo(funcDados.getCargo());
            funcExistente.setHistorico(funcDados.hasHistorico());
        } else if (existente instanceof Administrador admExistente && dados instanceof Administrador admDados) {
            admExistente.setNivelAcesso(admDados.getNivelAcesso());
            admExistente.setDepartamento(admDados.getDepartamento());
        }
    }

    @Override
    public void deletar(String id) {
        if (usuarioRepository.buscar(id) == null) {
            throw new BusinessException("Usuário não encontrado: " + id);
        }
        try {
            usuarioRepository.deletar(id);
        } catch (PersistenciaException e) {
            throw new BusinessException("Não é possível excluir o usuário: existem contratos vinculados a ele. Inative-o.");
        }
    }

    @Override
    public Usuario autenticar(String email, String senha) {
        Usuario usuario = usuarioRepository.buscarPorEmail(email);
        if (usuario == null || !usuario.getSenha().equals(senha)) {
            throw new BusinessException("Email ou senha inválidos.");
        }
        if (!usuario.isAtivo()){
            throw new BusinessException("Usuário inativo! Procure um administrador");
        }
        return usuario;
    }
}