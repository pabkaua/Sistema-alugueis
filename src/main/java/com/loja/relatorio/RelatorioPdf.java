package com.loja.relatorio;

import java.util.List;

/**
 * Modelo neutro de um relatório tabular. Não conhece a biblioteca de PDF:
 * quem monta o relatório só preenche textos, e o {@link ExportadorPdf} desenha.
 */
public record RelatorioPdf(String titulo,
                           String subtitulo,
                           List<String> colunas,
                           List<List<String>> linhas,
                           String rodape) {

    public RelatorioPdf {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O relatório precisa de um título.");
        }
        if (colunas == null || colunas.isEmpty()) {
            throw new IllegalArgumentException("O relatório precisa de ao menos uma coluna.");
        }
        linhas = linhas == null ? List.of() : List.copyOf(linhas);
        colunas = List.copyOf(colunas);
        for (List<String> linha : linhas) {
            if (linha.size() != colunas.size()) {
                throw new IllegalArgumentException("Toda linha deve ter o mesmo número de células das colunas.");
            }
        }
    }
}
