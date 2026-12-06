package br.com.lotofacil.importacao;

import br.com.lotofacil.dao.ConcursoDAO;
import br.com.lotofacil.model.Concurso;

import org.apache.poi.ss.usermodel.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ImportadorExcel {

    private static final String ARQUIVO =
            "/home/manolo/Downloads/resultados_lotofacil.xlsx";

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void importar() {

        ConcursoDAO dao = new ConcursoDAO();

        int linhaCabecalho = -1;
        int totalImportados = 0;
        int totalIgnorados = 0;

        try (
                FileInputStream arquivo =
                        new FileInputStream(ARQUIVO);

                Workbook workbook =
                        WorkbookFactory.create(arquivo)
        ) {

            Sheet planilha = workbook.getSheetAt(0);

            System.out.println();
            System.out.println("====================================");
            System.out.println("      IMPORTAÇÃO DA LOTOFÁCIL");
            System.out.println("====================================");
            System.out.println("Arquivo: " + ARQUIVO);
            System.out.println();

            // ------------------------------------------------
            // 1. PROCURAR O CABEÇALHO
            // ------------------------------------------------

            for (Row linha : planilha) {

                if (linhaTemCabecalho(linha)) {

                    linhaCabecalho = linha.getRowNum();

                    System.out.println(
                            "Cabeçalho encontrado na linha: "
                            + (linhaCabecalho + 1)
                    );

                    break;
                }
            }

            if (linhaCabecalho == -1) {

                System.out.println(
                        "ERRO: Cabeçalho não encontrado."
                );

                return;
            }

            // ------------------------------------------------
            // 2. LER OS CONCURSOS
            // ------------------------------------------------

            for (
                    int numeroLinha = linhaCabecalho + 1;
                    numeroLinha <= planilha.getLastRowNum();
                    numeroLinha++
            ) {

                Row linha = planilha.getRow(numeroLinha);

                if (linha == null) {
                    continue;
                }

                try {

                    Concurso concurso =
                            converterLinha(linha);

                    if (concurso == null) {

                        totalIgnorados++;
                        continue;
                    }

                    dao.inserirOuAtualizar(concurso);

                    totalImportados++;

                    if (
                            totalImportados <= 5
                            || totalImportados % 500 == 0
                    ) {

                        System.out.println(
                                "Importado: "
                                + concurso.getConcurso()
                                + " | "
                                + concurso.getDataSorteio()
                                + " | "
                                + concurso.getDezenas()
                        );
                    }

                } catch (Exception e) {

                    totalIgnorados++;

                    System.out.println(
                            "Linha "
                            + (numeroLinha + 1)
                            + " ignorada: "
                            + e.getMessage()
                    );
                }
            }

            System.out.println();
            System.out.println("====================================");
            System.out.println("           RESULTADO");
            System.out.println("====================================");
            System.out.println(
                    "Importados: " + totalImportados
            );
            System.out.println(
                    "Ignorados:  " + totalIgnorados
            );
            System.out.println(
                    "Total de linhas: "
                    + (planilha.getLastRowNum() + 1)
            );

        } catch (IOException e) {

            System.out.println(
                    "Erro ao abrir o arquivo Excel."
            );

            e.printStackTrace();
        }
    }

    // ========================================================
    // PROCURA O CABEÇALHO
    // ========================================================

    private boolean linhaTemCabecalho(Row linha) {

        Cell primeiraCelula = linha.getCell(0);

        if (primeiraCelula == null) {
            return false;
        }

        String valor =
                primeiraCelula
                        .toString()
                        .trim()
                        .toLowerCase();

        return valor.equals("concurso");
    }

    // ========================================================
    // CONVERTE UMA LINHA DO EXCEL EM CONCURSO
    // ========================================================

    private Concurso converterLinha(Row linha) {

        // --------------------------------------------
        // Concurso
        // --------------------------------------------

        int numeroConcurso =
                lerInteiro(linha.getCell(0));

        if (numeroConcurso <= 0) {
            return null;
        }

        // --------------------------------------------
        // Data
        // --------------------------------------------

        LocalDate data =
                lerData(linha.getCell(1));

        if (data == null) {
            throw new IllegalArgumentException(
                    "Data inválida"
            );
        }

        // --------------------------------------------
        // 15 dezenas
        // --------------------------------------------

        List<Integer> dezenas =
                new ArrayList<>();

        for (int i = 0; i < 15; i++) {

            Cell celula =
                    linha.getCell(i + 2);

            int dezena =
                    lerInteiro(celula);

            if (dezena < 1 || dezena > 25) {

                throw new IllegalArgumentException(
                        "Dezena inválida: " + dezena
                );
            }

            dezenas.add(dezena);
        }

        // --------------------------------------------
        // Validar quantidade
        // --------------------------------------------

        if (dezenas.size() != 15) {

            throw new IllegalArgumentException(
                    "O concurso não possui 15 dezenas"
            );
        }

        return new Concurso(
                numeroConcurso,
                data,
                dezenas
        );
    }

    // ========================================================
    // LER NÚMERO
    // ========================================================

    private int lerInteiro(Cell celula) {

        if (celula == null) {
            throw new IllegalArgumentException(
                    "Célula vazia"
            );
        }

        if (
                celula.getCellType()
                        == CellType.NUMERIC
        ) {

            return (int) celula.getNumericCellValue();
        }

        String valor =
                celula
                        .toString()
                        .trim();

        return Integer.parseInt(valor);
    }

    // ========================================================
    // LER DATA
    // ========================================================

    private LocalDate lerData(Cell celula) {

        if (celula == null) {
            return null;
        }

        // Excel armazenou como data
        if (
                celula.getCellType()
                        == CellType.NUMERIC
                && DateUtil.isCellDateFormatted(celula)
        ) {

            return celula
                    .getLocalDateTimeCellValue()
                    .toLocalDate();
        }

        // Excel armazenou como texto
        String texto =
                celula
                        .toString()
                        .trim();

        if (texto.isEmpty()) {
            return null;
        }

        return LocalDate.parse(
                texto,
                FORMATO_DATA
        );
    }
}
