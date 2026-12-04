
package com.loja.controllers.admin;

import com.loja.model.Categoria;
import com.loja.padraofacade.interfaces.ILojaFacade;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;

public class GerenciarCategoriasController {

    @FXML private TextField idCategoria;
    @FXML private TextField nomeCategoria;
    @FXML private Button botaoBuscar;
    @FXML private Button botaoCateAdd;
    @FXML private Button botaoEditar;
    @FXML private Button botaoExcluir;
    @FXML private TextField campoBusca;
    @FXML private TableColumn<Categoria, String> colunaID;
    @FXML private TableColumn<Categoria, String> colunaNome;
    @FXML private ComboBox<String> listaColuna;
    @FXML private TableView<Categoria> tabela;

    private ILojaFacade facade;

    private final ObservableList<Categoria> dados = FXCollections.observableArrayList();
    private FilteredList<Categoria> filtrados;

    private final BooleanProperty modoEdicao = new SimpleBooleanProperty(false);
    private Categoria emEdicao;

    public void setFacade(ILojaFacade facade) {
        this.facade = facade;
        recarregarTabela();
    }

    private void configurarColunas() {
        colunaID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));

        filtrados = new FilteredList<>(dados, c -> true);

        SortedList<Categoria> listaOrdenada = new SortedList<>(filtrados);
        listaOrdenada.comparatorProperty().bind(tabela.comparatorProperty());

        tabela.setItems(listaOrdenada);
        tabela.setPlaceholder(new Label("Nenhuma categoria encontrada."));
    }

    private void configurarSelecao() {
        tabela.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nova) -> {
            if (modoEdicao.get() && nova != emEdicao) {
                limparFormulario();
            }
        });
    }

    private void configurarBusca() {
        listaColuna.getItems().setAll("Todos", "ID", "Nome");
        listaColuna.getSelectionModel().select("Todos");

        campoBusca.textProperty().addListener((obs, antigo, novo) -> aplicarFiltro());
        listaColuna.valueProperty().addListener((obs, antigo, novo) -> aplicarFiltro());
        campoBusca.setOnAction(e -> aplicarFiltro());
    }

    private void configurarBotoesDeAcao() {
        botaoEditar.disableProperty().bind(
                tabela.getSelectionModel().selectedItemProperty().isNull().or(modoEdicao)
        );

        botaoExcluir.disableProperty().bind(
                tabela.getSelectionModel().selectedItemProperty().isNull().or(modoEdicao)
        );
    }

    private void configurarTeclado() {
        nomeCategoria.setOnAction(e -> confirmar());
        idCategoria.setOnAction(e -> confirmar());

        nomeCategoria.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE && modoEdicao.get()) {
                voltarAoEstadoInicial();
            }
        });
    }

    private void confirmar() {
        if (modoEdicao.get()) {
            salvarEdicao();
        } else {
            cadastrar();
        }
    }

    private void cadastrar() {
        String id = idCategoria.getText().trim();
        String nome = nomeCategoria.getText().trim();

        if (nome.isEmpty()) {
            mostrarErro("O nome da categoria não pode ficar vazio.");
            nomeCategoria.requestFocus();
            return;
        }

        try {
            facade.cadastrarCategoria(new Categoria(id, nome));
            recarregarTabela();
            mostrarInfo("Categoria criada!");
            voltarAoEstadoInicial();
        } catch (RuntimeException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void salvarEdicao() {
        String novoNome = nomeCategoria.getText().trim();

        if (novoNome.isEmpty()) {
            mostrarErro("O nome da categoria não pode ficar vazio.");
            nomeCategoria.requestFocus();
            return;
        }

        Categoria categoria = emEdicao;
        if (categoria == null) return;

        String nomeAntigo = categoria.getNome();

        try {
            categoria.setNome(novoNome);
            facade.atualizarCategoria(categoria);
        } catch (RuntimeException e) {
            categoria.setNome(nomeAntigo);
            mostrarErro(e.getMessage());
            return;
        }

        voltarAoEstadoInicial();
        recarregarTabela();
        mostrarInfo("Categoria atualizada!");
    }

    private void aplicarFiltro() {
        String texto = campoBusca.getText() == null ? "" : campoBusca.getText().toLowerCase().trim();
        String coluna = listaColuna.getValue() == null ? "Todos" : listaColuna.getValue();

        filtrados.setPredicate(c -> {
            if (texto.isEmpty()) return true;

            return switch (coluna) {
                case "ID" -> contem(c.getId(), texto);
                case "Nome" -> contem(c.getNome(), texto);
                default -> contem(c.getId(), texto) || contem(c.getNome(), texto);
            };
        });
    }

    private boolean contem(String valor, String texto) {
        return valor != null && valor.toLowerCase().contains(texto);
    }

    private void recarregarTabela() {
        if (facade == null) return;

        dados.setAll(facade.listarCategoria().values());
        tabela.refresh();
    }

    private void limparFormulario() {
        emEdicao = null;
        modoEdicao.set(false);
        idCategoria.clear();
        idCategoria.setDisable(false);
        nomeCategoria.clear();
        botaoCateAdd.setText("+ Adicionar");
    }

    private void voltarAoEstadoInicial() {
        limparFormulario();
        tabela.getSelectionModel().clearSelection();
        idCategoria.requestFocus();
    }

    private void mostrarInfo(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensagem);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensagem);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    @FXML
    void adicionar(ActionEvent event) {
        confirmar();
    }

    @FXML
    void editar(ActionEvent event) {
        emEdicao = tabela.getSelectionModel().getSelectedItem();

        if (emEdicao == null) return;

        modoEdicao.set(true);
        idCategoria.setText(emEdicao.getId());
        idCategoria.setDisable(true);
        nomeCategoria.setText(emEdicao.getNome());
        botaoCateAdd.setText("Salvar");

        nomeCategoria.requestFocus();
        nomeCategoria.selectAll();
    }

    @FXML
    void excluir(ActionEvent event) {
        Categoria categoria = tabela.getSelectionModel().getSelectedItem();

        if (categoria == null) return;

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Deseja excluir a categoria \"" + categoria.getNome() + "\" (ID " + categoria.getId() + ")?",
                ButtonType.OK, ButtonType.CANCEL);

        confirmacao.setHeaderText(null);
        confirmacao.setTitle("Excluir categoria");

        boolean confirmou = confirmacao.showAndWait()
                .filter(resposta -> resposta == ButtonType.OK)
                .isPresent();

        if (confirmou) {
            try {
                facade.deletarCategoria(categoria.getId());
                recarregarTabela();
                mostrarInfo("Categoria removida.");
            } catch (RuntimeException e) {
                mostrarErro(e.getMessage());
            }
        }

        voltarAoEstadoInicial();
    }

    @FXML
    void buscar(ActionEvent event) {
        aplicarFiltro();
    }

    @FXML
    public void initialize() {
        configurarColunas();
        configurarSelecao();
        configurarBusca();
        configurarBotoesDeAcao();
        configurarTeclado();
        voltarAoEstadoInicial();
    }
}
