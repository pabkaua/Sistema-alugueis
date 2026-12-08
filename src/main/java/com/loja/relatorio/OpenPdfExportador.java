package com.loja.relatorio;

import com.loja.exceptions.BusinessException;
import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class OpenPdfExportador implements ExportadorPdf {

    private static final ZoneId ZONA_PADRAO = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Color ROXO = new Color(0x3b, 0x07, 0x64);
    private static final Color CINZA_CLARO = new Color(0xf3, 0xf1, 0xf7);

    private static final Font FONTE_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
    private static final Font FONTE_TEXTO = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font FONTE_CABECALHO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    private static final Font FONTE_RODAPE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

    @Override
    public void exportar(RelatorioPdf relatorio, Path destino) {
        if (relatorio == null) throw new IllegalArgumentException("Relatório nulo.");
        if (destino == null) throw new IllegalArgumentException("Destino do PDF não informado.");

        // A fonte Helvetica padrão do PDF usa WinAnsi, que cobre os acentos do português.
        // Paisagem, porque a tela de aluguéis tem 7 colunas.
        Document documento = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
        try (OutputStream saida = Files.newOutputStream(destino)) {
            PdfWriter.getInstance(documento, saida);
            documento.open();
            adicionarCabecalho(documento, relatorio);
            documento.add(montarTabela(relatorio));
            adicionarRodape(documento, relatorio);
            // fecha antes do stream: o close() ainda grava o final do arquivo
            documento.close();
        } catch (IOException | DocumentException e) {
            throw new BusinessException("Não foi possível gerar o PDF: " + e.getMessage());
        }
    }

    private void adicionarCabecalho(Document documento, RelatorioPdf relatorio) {
        documento.add(new Paragraph(relatorio.titulo(), FONTE_TITULO));
        if (relatorio.subtitulo() != null && !relatorio.subtitulo().isBlank()) {
            documento.add(new Paragraph(relatorio.subtitulo(), FONTE_TEXTO));
        }
        Paragraph geracao = new Paragraph("Gerado em " + LocalDateTime.now(ZONA_PADRAO).format(DATA_HORA), FONTE_TEXTO);
        geracao.setSpacingAfter(12);
        documento.add(geracao);
    }

    private PdfPTable montarTabela(RelatorioPdf relatorio) {
        PdfPTable tabela = new PdfPTable(relatorio.colunas().size());
        tabela.setWidthPercentage(100);
        tabela.setHeaderRows(1); // repete o cabeçalho em cada página

        for (String coluna : relatorio.colunas()) {
            PdfPCell cabecalho = new PdfPCell(new Phrase(coluna, FONTE_CABECALHO));
            cabecalho.setBackgroundColor(ROXO);
            cabecalho.setPadding(6);
            tabela.addCell(cabecalho);
        }

        boolean zebra = false;
        for (var linha : relatorio.linhas()) {
            for (String valor : linha) {
                PdfPCell celula = new PdfPCell(new Phrase(valor == null ? "" : valor, FONTE_TEXTO));
                celula.setPadding(5);
                if (zebra) celula.setBackgroundColor(CINZA_CLARO);
                tabela.addCell(celula);
            }
            zebra = !zebra;
        }

        if (relatorio.linhas().isEmpty()) {
            PdfPCell vazio = new PdfPCell(new Phrase("Nenhum registro encontrado.", FONTE_TEXTO));
            vazio.setColspan(relatorio.colunas().size());
            vazio.setHorizontalAlignment(Element.ALIGN_CENTER);
            vazio.setPadding(10);
            tabela.addCell(vazio);
        }
        return tabela;
    }

    private void adicionarRodape(Document documento, RelatorioPdf relatorio) {
        if (relatorio.rodape() == null || relatorio.rodape().isBlank()) return;
        Paragraph rodape = new Paragraph(relatorio.rodape(), FONTE_RODAPE);
        rodape.setSpacingBefore(12);
        documento.add(rodape);
    }
}
