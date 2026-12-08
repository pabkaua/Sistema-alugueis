package com.loja.controllers;

import com.loja.controllers.admin.GerenciarCategoriasController;
import com.loja.controllers.admin.GerenciarFornecedoresController;
import com.loja.controllers.admin.GerenciarItensController;
import com.loja.controllers.admin.GerenciarUsuariosController;
import com.loja.controllers.admin.RelatorioAlugueisAtivosController;
import com.loja.controllers.admin.RelatorioFinanceiroController;
import com.loja.controllers.funcionario.ContratosPorClienteController;
import com.loja.controllers.funcionario.ItensDisponiveisController;
import com.loja.padraofacade.interfaces.ILojaFacade;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.io.IOException;

public class SidebarAdminController extends SidebarBaseController {

    @FXML private Button btnAdminGerenciarUsuarios;
    @FXML private Button btnAdminGerenciarItens;
    @FXML private Button btnAdminGerenciarCategorias;
    @FXML private Button btnAdminGerenciarFornecedores;

    // Relatorios
    @FXML private Button btnAdminRelatorios;
    @FXML private VBox submenuAdminRelatorios;
    @FXML private Button btnAdminRelatorioAlugueisAtivos;
    @FXML private Button btnAdminRelatorioAluguelCliente;
    @FXML private Button btnAdminRelatorioFinanceiro;
    @FXML private Button btnAdminRelatorioItensDisponiveis;

    // Sidebar
    @FXML private StackPane conteudo;

    @FXML
    public void initialize() {
        submenuAdminRelatorios.managedProperty().bind(
                submenuAdminRelatorios.visibleProperty()
        );
    }

    public void setContexto(ILojaFacade facade) {
        super.setFacade(facade);
    }

    // Padroniza o dimensionamento das telas administrativas
    private void carregarTelaResponsiva(Node tela) {

        if (tela instanceof Region region) {
            region.setMinSize(0, 0);
            region.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            region.setPrefSize(
                    Region.USE_COMPUTED_SIZE,
                    Region.USE_COMPUTED_SIZE
            );
        }

        conteudo.getChildren().setAll(tela);
    }

    @FXML
    void abrirMenuRelatorios(ActionEvent event) {
        boolean estaVisivel = submenuAdminRelatorios.isVisible();
        submenuAdminRelatorios.setVisible(!estaVisivel);

        if (!estaVisivel) {
            btnAdminRelatorios.setText("⌃   " + "Relatórios");
        } else {
            btnAdminRelatorios.setText("⌄   " + "Relatórios");
        }
    }

    @FXML
    void navegarDashboard(ActionEvent event) {
        try {
            URL url = getClass().getResource("/ui/funcionario/dashboard.fxml");

            if (url == null) {
                Alerta.exibirAlertaErro("Erro de navegação", "O arquivo dashboard.fxml não foi localizado.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node tela = loader.load();

            carregarTelaResponsiva(tela);

        } catch (IOException e) {
            Alerta.exibirAlertaErro("Erro de navegação", e.getMessage());
        }
    }

    @FXML
    void navegarGerenciarUsuarios(ActionEvent event) {
        try {
            URL url = getClass().getResource("/ui/admin/gerenciar-usuarios.fxml");

            if (url == null) {
                Alerta.exibirAlertaErro("Erro: 404 Not Found", "Arquivo gerenciar-usuarios.fxml não encontrado");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node tela = loader.load();

            GerenciarUsuariosController controller = loader.getController();
            controller.setContexto(super.getFacade());

            carregarTelaResponsiva(tela);

        } catch (IOException e) {
            Alerta.exibirAlertaErro("Erro de carregamento", "Erro ao carregar a tela de usuários");
        }
    }

    @FXML
    void navegarGerenciarItens(ActionEvent event) {
        try {
            URL url = getClass().getResource("/ui/admin/gerenciar-itens.fxml");

            if (url == null) {
                Alerta.exibirAlertaErro("Erro: 404 Not Found", "Arquivo gerenciar-itens.fxml não encontrado");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node tela = loader.load();

            GerenciarItensController controller = loader.getController();
            controller.setContexto(super.getFacade(), conteudo);

            carregarTelaResponsiva(tela);

        } catch (IOException e) {
            Alerta.exibirAlertaErro("Erro de carregamento", "Erro ao carregar a tela de itens");
        }
    }

    @FXML
    void navegarGerenciarCategorias(ActionEvent event) {
        try {
            URL url = getClass().getResource("/ui/admin/gerenciar-categorias.fxml");

            if (url == null) {
                Alerta.exibirAlertaErro("Erro: 404 Not Found", "Arquivo gerenciar-categorias.fxml não encontrado");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node tela = loader.load();

            GerenciarCategoriasController controller = loader.getController();
            controller.setFacade(super.getFacade());

            carregarTelaResponsiva(tela);

        } catch (IOException e) {
            Alerta.exibirAlertaErro("Erro de carregamento", "Erro ao carregar a tela de categorias");
        }
    }

    @FXML
    void navegarGerenciarFornecedores(ActionEvent event) {
        try {
            URL url = getClass().getResource("/ui/admin/gerenciar-fornecedores.fxml");

            if (url == null) {
                Alerta.exibirAlertaErro("Erro: 404 Not Found", "Arquivo gerenciar-fornecedores.fxml não encontrado");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node tela = loader.load();

            GerenciarFornecedoresController controller = loader.getController();
            controller.setFacade(super.getFacade());

            carregarTelaResponsiva(tela);

        } catch (IOException e) {
            Alerta.exibirAlertaErro("Erro de carregamento", "Erro ao carregar a tela de fornecedores");
        }
    }

    @FXML
    void navegarRelatorioItensDisponiveis(ActionEvent event) {
        try {
            URL url = getClass().getResource("/ui/funcionario/itens-disponiveis.fxml");

            if (url == null) {
                Alerta.exibirAlertaErro("Erro de navegação", "O arquivo itens-disponiveis.fxml não foi localizado.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node tela = loader.load();

            ItensDisponiveisController controller = loader.getController();
            controller.setDados(super.getFacade());

            carregarTelaResponsiva(tela);

        } catch (IOException e) {
            Alerta.exibirAlertaErro("Erro de navegação", e.getMessage());
        }
    }

    @FXML
    void navegarRelatorioAlugueisAtivos(ActionEvent event) {
        try {
            URL url = getClass().getResource("/ui/admin/relatorio-alugueis-ativos.fxml");

            if (url == null) {
                Alerta.exibirAlertaErro("Erro de navegação", "O arquivo relatorio-alugueis-ativos.fxml não foi localizado.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node tela = loader.load();

            RelatorioAlugueisAtivosController controller = loader.getController();
            controller.setDados(super.getFacade());

            carregarTelaResponsiva(tela);

        } catch (IOException e) {
            Alerta.exibirAlertaErro("Erro de navegação", e.getMessage());
        }
    }

    @FXML
    void navegarRelatorioAluguelCliente(ActionEvent event) {
        try {
            URL url = getClass().getResource("/ui/funcionario/contratos-por-cliente.fxml");

            if (url == null) {
                Alerta.exibirAlertaErro("Erro de navegação", "O arquivo contratos-por-cliente.fxml não foi localizado.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node tela = loader.load();

            ContratosPorClienteController controller = loader.getController();
            controller.setDados(super.getFacade());

            carregarTelaResponsiva(tela);

        } catch (IOException e) {
            Alerta.exibirAlertaErro("Erro de navegação", e.getMessage());
        }
    }

    @FXML
    void navegarRelatorioFinanceiro(ActionEvent event) {
        try {
            URL url = getClass().getResource("/ui/admin/relatorio-financeiro.fxml");

            if (url == null) {
                Alerta.exibirAlertaErro("Erro de navegação", "O arquivo relatorio-financeiro.fxml não foi localizado.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node tela = loader.load();

            RelatorioFinanceiroController controller = loader.getController();
            controller.setDados(super.getFacade());

            carregarTelaResponsiva(tela);

        } catch (IOException e) {
            Alerta.exibirAlertaErro("Erro de navegação", e.getMessage());
            e.printStackTrace();
        }
    }
}