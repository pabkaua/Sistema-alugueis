package com.loja.relatorio;

import java.nio.file.Path;

public interface ExportadorPdf {

    /** Escreve o relatório em {@code destino}, substituindo o arquivo se ele já existir. */
    void exportar(RelatorioPdf relatorio, Path destino);
}
