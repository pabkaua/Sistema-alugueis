package com.loja.controllers;

import com.loja.padraofacade.interfaces.ILojaFacade;
import com.loja.relatorio.RelatorioPdf;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExportacaoPdf {

    private ExportacaoPdf() {
        // classe utilitária
    }

    public static <T> RelatorioPdf deTabela(String titulo, String subtitulo, TableView<T> tabela) {
        List<TableColumn<T, ?>> colunas = tabela.getColumns().stream()
                .filter(TableColumn::isVisible)
                .toList();

        List<String> cabecalhos = colunas.stream().map(TableColumn::getText).toList();

        List<List<String>> linhas = new ArrayList<>();
        for (int i = 0; i < tabela.getItems().size(); i++) {
            List<String> linha = new ArrayList<>();
            for (TableColumn<T, ?> coluna : colunas) {
                Object valor = coluna.getCellData(i);
                linha.add(valor == null ? "" : valor.toString());
            }
            linhas.add(linha);
        }

        String rodape = "Total de registros: " + linhas.size();
        return new RelatorioPdf(titulo, subtitulo, cabecalhos, linhas, rodape);
    }

    public static void salvar(Window janela, ILojaFacade facade, RelatorioPdf relatorio, String prefixoArquivo) {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Salvar relatório em PDF");
        seletor.setInitialFileName(prefixoArquivo.replaceAll("[^\\w.-]", "_") + "-" + LocalDate.now() + ".pdf");
        seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo PDF (*.pdf)", "*.pdf"));

        File arquivo = seletor.showSaveDialog(janela);
        if (arquivo == null) {
            return;
        }

        File destino = arquivo.getName().toLowerCase().endsWith(".pdf")
                ? arquivo
                : new File(arquivo.getParentFile(), arquivo.getName() + ".pdf");

        try {
            facade.exportarPdf(relatorio, destino.toPath());
            Alerta.exibirAlertaSucesso("PDF salvo em:\n" + destino.getAbsolutePath());
        } catch (RuntimeException e) {
            Alerta.exibirAlertaErro("Erro ao exportar PDF", e.getMessage());
        }
    }
}
