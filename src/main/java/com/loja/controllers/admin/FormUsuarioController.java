package com.loja.controllers.admin;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.loja.padraofacade.interfaces.ILojaFacade;
import com.loja.model.Usuario;
import com.loja.model.Administrador;
import com.loja.model.Funcionario;
import com.loja.model.Cliente;

public class FormUsuarioController {
    @FXML private Label lblTitulo;
    @FXML private TextField campoNome;
    @FXML private Label erroNome;
    @FXML private TextField campoLogin;
    @FXML private Label erroLogin;
    @FXML private ComboBox<String> campoPerfil;
    @FXML private Label erroPerfil;
    @FXML private PasswordField campoSenha;
    @FXML private Label erroSenha;
    @FXML private PasswordField campoConfirmarSenha;
    @FXML private Label erroConfirmarSenha;
    @FXML private ComboBox<String> campoSituacao;

    private ILojaFacade facade;
    private Usuario usuarioEditando;
    private static final String STATUS_ATIVO  = "ATIVO";
    private static final String STATUS_INATIVO = "INATIVO";

    @FXML
    public void initialize(){
        campoPerfil.getItems().addAll("ADMINISTRADOR", "FUNCIONARIO", "CLIENTE");
        campoSituacao.getItems().addAll(STATUS_ATIVO, STATUS_INATIVO);
        campoSituacao.setValue(STATUS_ATIVO);
        erroNome.managedProperty().bind(erroNome.visibleProperty());
        erroLogin.managedProperty().bind(erroLogin.visibleProperty());
        erroPerfil.managedProperty().bind(erroPerfil.visibleProperty());
        erroSenha.managedProperty().bind(erroSenha.visibleProperty());
        erroConfirmarSenha.managedProperty().bind(erroConfirmarSenha.visibleProperty());

        esconderErros();
        Platform.runLater(campoNome::requestFocus);

    }
    private void esconderErros() {
        erroNome.setVisible(false);
        erroLogin.setVisible(false);
        erroPerfil.setVisible(false);
        erroSenha.setVisible(false);
        erroConfirmarSenha.setVisible(false);
    }

    public void setContexto(ILojaFacade facade, Usuario usuario) {
        this.facade = facade;
        this.usuarioEditando = usuario;

        if (usuario != null) {
            lblTitulo.setText("Editar Usuário");
            campoNome.setText(usuario.getNome());
            campoLogin.setText(usuario.getLogin());
            campoPerfil.setValue(usuario.getPerfil().toUpperCase());
            campoPerfil.setDisable(true);
            campoSituacao.setValue(usuario.isAtivo() ? STATUS_ATIVO : STATUS_INATIVO);
        }
    }

    @FXML
    void acaoSalvar(ActionEvent event) {
        esconderErros();
        boolean valido = true;

        // Validação usando &= para mostrar todos os erros de uma vez
        if (campoNome.getText() == null || campoNome.getText().trim().isEmpty()) {
            erroNome.setText("O nome é obrigatório.");
            erroNome.setVisible(true);
            valido &= false;
        }

        if (campoLogin.getText() == null || campoLogin.getText().trim().isEmpty()) {
            erroLogin.setText("O login é obrigatório.");
            erroLogin.setVisible(true);
            valido &= false;
        }

        if (campoPerfil.getValue() == null) {
            erroPerfil.setText("Selecione um perfil.");
            erroPerfil.setVisible(true);
            valido &= false;
        }

        String senha = campoSenha.getText();
        String confirmar = campoConfirmarSenha.getText();

        // Se for cadastro novo, a senha é obrigatória. Na edição, só valida se o utilizador digitar algo.
        if (usuarioEditando == null || (senha != null && !senha.isEmpty())) {
            if (senha == null || senha.trim().isEmpty()) {
                erroSenha.setText("A senha é obrigatória.");
                erroSenha.setVisible(true);
                valido &= false;
            } else if (!senha.equals(confirmar)) {
                erroConfirmarSenha.setText("As senhas não coincidem.");
                erroConfirmarSenha.setVisible(true);
                valido &= false;
            }
        }

        if (valido) {
            processarSalvamento();
            fecharJanela();
        }
    }

    private void processarSalvamento() {
        String nome = campoNome.getText().trim();
        String login = campoLogin.getText().trim();
        String senha = campoSenha.getText(); // Pode estar vazia na edição
        String perfil = campoPerfil.getValue();
        boolean isAtivo = STATUS_ATIVO.equals(campoSituacao.getValue());

        if (usuarioEditando == null) {
            if ("ADMINISTRADOR".equals(perfil)) {
                Administrador novoAdm = new Administrador(nome, login, senha);
                novoAdm.setAtivo(isAtivo);
                facade.cadastrarAdm(novoAdm);
            } else if ("FUNCIONARIO".equals(perfil)) {
                Funcionario novoFunc = new Funcionario(nome, login, senha, "Atendente");
                novoFunc.setAtivo(isAtivo);
                facade.cadastrarFuncionario(novoFunc);
            } else if ("CLIENTE".equals(perfil)) {
                Cliente novoCliente = new Cliente(nome, login, senha);
                novoCliente.setAtivo(isAtivo);
                facade.cadastrarCliente(novoCliente);
            }
        } else {
            // Mantém a senha antiga caso o campo fique em branco
            String senhaFinal = (senha != null && !senha.isEmpty()) ? senha : usuarioEditando.getSenha();

            usuarioEditando.setNome(nome);
            usuarioEditando.setLogin(login); // Permite a edição do login
            usuarioEditando.setSenha(senhaFinal);
            usuarioEditando.setAtivo(isAtivo);

            facade.atualizarUsuario(usuarioEditando.getId(), usuarioEditando);
        }
    }

    @FXML
    void acaoCancelar(ActionEvent event) {
        fecharJanela();
    }

    private void fecharJanela() {
        Stage stage = (Stage) campoNome.getScene().getWindow();
        stage.close();
    }
}