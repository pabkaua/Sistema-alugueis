package com.loja.relatorio;

import com.loja.exceptions.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenPdfExportadorTest {

    private final ExportadorPdf exportador = new OpenPdfExportador();

    @TempDir
    Path pasta;

    private static String cabecalho(Path arquivo) throws IOException {
        byte[] bytes = Files.readAllBytes(arquivo);
        return new String(bytes, 0, 5, StandardCharsets.US_ASCII);
    }

    @Test
    void geraPdfValidoComLinhasEAcentos() throws IOException {
        RelatorioPdf relatorio = new RelatorioPdf(
                "Aluguéis ativos", "Sem filtro",
                List.of("ID", "Item"),
                List.of(List.of("1", "Furadeira"), List.of("2", "Serra elétrica")),
                "Total de registros: 2");
        Path destino = pasta.resolve("saida.pdf");

        exportador.exportar(relatorio, destino);

        assertTrue(Files.size(destino) > 0);
        assertEquals("%PDF-", cabecalho(destino));
    }

    @Test
    void geraPdfValidoSemLinhas() throws IOException {
        RelatorioPdf relatorio = new RelatorioPdf("Vazio", null, List.of("ID"), List.of(), null);
        Path destino = pasta.resolve("vazio.pdf");

        exportador.exportar(relatorio, destino);

        assertEquals("%PDF-", cabecalho(destino));
    }

    @Test
    void falhaQuandoODestinoNaoPodeSerEscrito() {
        RelatorioPdf relatorio = new RelatorioPdf("T", null, List.of("A"), List.of(List.of("x")), null);
        Path invalido = pasta.resolve("nao-existe").resolve("saida.pdf");

        assertThrows(BusinessException.class, () -> exportador.exportar(relatorio, invalido));
    }

    @Test
    void rejeitaArgumentosNulos() {
        RelatorioPdf relatorio = new RelatorioPdf("T", null, List.of("A"), List.of(), null);
        Path destino = pasta.resolve("a.pdf");

        assertThrows(IllegalArgumentException.class, () -> exportador.exportar(null, destino));
        assertThrows(IllegalArgumentException.class, () -> exportador.exportar(relatorio, null));
    }

    @Test
    void modeloRejeitaLinhaComTamanhoDiferenteDasColunas() {
        List<String> colunas = List.of("A", "B");
        List<List<String>> linhas = List.of(List.of("so-uma"));

        assertThrows(IllegalArgumentException.class, () -> new RelatorioPdf("T", null, colunas, linhas, null));
    }

    @Test
    void modeloExigeTituloEColunas() {
        List<String> colunas = List.of("A");
        List<String> semColunas = List.of();
        List<List<String>> semLinhas = List.of();

        assertThrows(IllegalArgumentException.class, () -> new RelatorioPdf(" ", null, colunas, semLinhas, null));
        assertThrows(IllegalArgumentException.class, () -> new RelatorioPdf("T", null, semColunas, semLinhas, null));
    }
}
