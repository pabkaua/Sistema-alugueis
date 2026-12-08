package com.loja.controllers.funcionario;

import com.loja.controllers.Alerta;
import com.loja.controllers.ExportacaoPdf;
import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Item;
import com.loja.model.Usuario;
import com.loja.padraofacade.interfaces.ILojaFacade;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Map;

public class ContratosPorClienteController {

    private ILojaFacade facade;
    private final Label placeholder = new Label();

    // todosClientes = lista completa; clientesFiltrados = o que o ComboBox mostra a cada momento
    private final ObservableList<Cliente> todosClientes = FXCollections.observableArrayList();
    private final FilteredList<Cliente> clientesFiltrados = new FilteredList<>(todosClientes, c -> true);
    private StringConverter<Cliente> conversor;
    private boolean atualizandoFiltro = false;

    @FXML private ComboBox<Cliente> listaClientes;
    @FXML private Button botaoExportar;
    @FXML private TableColumn<ContratoAluguel, String> colunaID;
    @FXML private TableColumn<ContratoAluguel, String> colunaItem;
    @FXML private TableColumn<ContratoAluguel, String> colunaValor;
    @FXML private TableColumn<ContratoAluguel, String> colunaStatus;
    @FXML private TableColumn<ContratoAluguel, String> colunaDevolucao;
    @FXML private TableView<ContratoAluguel> tabela;

    public void initialize() {
        DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        colunaID.setCellValueFactory(dado -> new SimpleStringProperty(dado.getValue().getId()));
        colunaItem.setCellValueFactory(dado -> {
            Item item = dado.getValue().getItem();
            return new SimpleStringProperty(item != null ? item.getNome() : "");
        });
        colunaValor.setCellValueFactory(dado -> {
            BigDecimal total = dado.getValue().getValorTotal();
            String valorFormatado = total != null ? String.format("R$ %.2f", total).replace(".", ",") : "R$ 0,00";
            return new SimpleStringProperty(valorFormatado);
        });
        colunaStatus.setCellValueFactory(dado -> new SimpleStringProperty(dado.getValue().getStatus()));
        colunaDevolucao.setCellValueFactory(dado -> {
            LocalDate data = dado.getValue().getDataPrevDevolucao();
            return new SimpleStringProperty(data != null ? data.format(formatador) : "");
        });

        configurarComboClientes();

        tabela.setPlaceholder(placeholder);
        carregarContratos(null);
    }

    // roda DEPOIS do initialize(): é aqui que a facade já existe e dá pra carregar os clientes
    public void setDados(ILojaFacade facade) {
        this.facade = facade;
        carregarClientes();
    }

    @FXML
    void exportarPdf(ActionEvent event) {
        Cliente cliente = listaClientes.getValue();
        if (cliente == null) {
            Alerta.exibirAlertaAviso("Selecione um cliente para exportar os contratos.");
            return;
        }
        ExportacaoPdf.salvar(botaoExportar.getScene().getWindow(), facade,
                ExportacaoPdf.deTabela("Contratos por cliente", "Cliente: " + conversor.toString(cliente), tabela),
                "contratos-" + cliente.getLogin());
    }

    // ---------------------------------------------------------------------
    // ComboBox com busca
    // ---------------------------------------------------------------------

    private void configurarComboClientes() {
        // o usuário enxerga "Nome (login)"; o UUID fica só por baixo, dentro do objeto Cliente
        conversor = new StringConverter<>() {
            @Override
            public String toString(Cliente cliente) {
                return cliente != null ? cliente.getNome() + " (" + cliente.getLogin() + ")" : "";
            }

            // No ComboBox editável o JavaFX chama isto ao confirmar o texto (Enter / perder o foco).
            // Se devolvesse sempre null, o cliente escolhido seria desmarcado ao clicar na tabela.
            @Override
            public Cliente fromString(String texto) {
                return todosClientes.stream()
                        .filter(c -> this.toString(c).equals(texto))
                        .findFirst()
                        .orElse(null);
            }
        };

        listaClientes.setEditable(true);
        listaClientes.setConverter(conversor);
        listaClientes.setItems(clientesFiltrados);

        TextField editor = listaClientes.getEditor();
        editor.textProperty().addListener((obs, antigo, novo) -> {
            Cliente selecionado = listaClientes.getValue();

            // o texto mudou porque o usuário ESCOLHEU um cliente na lista: não refiltra
            if (selecionado != null && novo.equals(conversor.toString(selecionado))) {
                return;
            }

            // runLater evita mexer na lista no meio do evento de digitação
            // (o ComboBox editável do JavaFX tem bug conhecido nesse caso: JDK-8081700)
            Platform.runLater(this::filtrarClientes);
        });

        listaClientes.valueProperty().addListener((obs, antigo, novo) -> {
            if (atualizandoFiltro) {
              return;
            }
            carregarContratos(novo);
        });

        listaClientes.showingProperty().addListener((obs, estavaAberto, abriu) -> {
          if(abriu) {
            Cliente selecionado = listaClientes.getValue();
            atualizandoFiltro = true;
            try{
              clientesFiltrados.setPredicate(c -> true);
              if (selecionado != null){
                listaClientes.setValue(selecionado);
              }
            } finally {
              atualizandoFiltro = false;
            }
          }
        });
    }

    private void filtrarClientes() {
        TextField editor = listaClientes.getEditor();
        String digitado = editor.getText();
        String texto = digitado == null ? "" : digitado; // nunca null daqui em diante
        String termo = normalizar(texto);

        clientesFiltrados.setPredicate(cliente ->
                termo.isBlank() || normalizar(conversor.toString(cliente)).contains(termo));

        // Se o cliente marcado saiu da lista filtrada, o ComboBox pode apagar o campo.
        // Devolve o que o usuário tinha digitado.
        String atual = editor.getText();
        if (atual == null || !atual.equals(texto)) {
            editor.setText(texto);
            editor.positionCaret(texto.length());
        }

        if (!termo.isBlank() && editor.isFocused() && !listaClientes.isShowing()) {
            listaClientes.show();
        }
    }

    // minúsculas e sem acento: "jose" encontra "José"
    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }

    // ---------------------------------------------------------------------
    // Dados
    // ---------------------------------------------------------------------

    private void carregarClientes() {
        try {
            Map<String, Usuario> mapClientesBruta = facade.listarUsuarioPorPerfil("CLIENTE");

            if (mapClientesBruta != null) {
                todosClientes.setAll(mapClientesBruta.values().stream()
                        .filter(Cliente.class::isInstance)
                        .map(Cliente.class::cast)
                        .sorted(Comparator.comparing(Cliente::getNome))
                        .toList());
            } else {
                todosClientes.clear();
            }

        } catch (RuntimeException e) {
            Alerta.exibirAlertaErro("Erro ao carregar clientes", e.getMessage());
        }
    }

    private void carregarContratos(Cliente cliente) {
        if (cliente == null) {
            placeholder.setText("Selecione um cliente para ver os contratos.");
            tabela.setItems(FXCollections.observableArrayList());
            return;
        }

        placeholder.setText("Este cliente ainda não possui contratos.");

        try {
            Map<String, ContratoAluguel> mapContratosBruta = facade.consultarHistoricoCliente(cliente.getId());

            ObservableList<ContratoAluguel> listaContratosBruta;
            if (mapContratosBruta != null) {
                listaContratosBruta = FXCollections.observableArrayList(mapContratosBruta.values());
            } else {
                listaContratosBruta = FXCollections.observableArrayList();
            }

            SortedList<ContratoAluguel> listaContratosOrdenada = new SortedList<>(listaContratosBruta);
            listaContratosOrdenada.comparatorProperty().bind(tabela.comparatorProperty());
            tabela.setItems(listaContratosOrdenada);

        } catch (RuntimeException e) {
            Alerta.exibirAlertaErro("Erro ao listar contratos", e.getMessage());
        }
    }
}
