package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
//import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalisadorCoocorrenciaPorPeriodo {

    private static final int TAMANHO_MINIMO = 2;
    private static final int TAMANHO_MAXIMO = 7;
    private static final int LIMITE_RESULTADOS = 20;

    private static final int[] ANO_INICIAL = {
            2003, 2010, 2016, 2021
    };

    private static final int[] ANO_FINAL = {
            2009, 2015, 2020, 2026
    };

    private static final String[] NOMES_PERIODOS = {
            "2003-2009",
            "2010-2015",
            "2016-2020",
            "2021-2026"
    };

    private static class Resultado {

        String combinacao;
        int tamanho;
        int[] ocorrencias = new int[4];

        int periodosAcima;
        double menorIndiceAcima;
        int totalOcorrencias;

    }

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.isEmpty()) {
            System.out.println(
                    "Nenhum concurso encontrado para a análise."
            );
            return;
        }

        /*
         * Cada combinação guarda quatro contadores:
         * um para cada período histórico.
         */
        Map<String, int[]> mapa = new HashMap<>();

        int[] totalConcursosPorPeriodo = new int[4];

        /*
         * Percorre todos os concursos e identifica
         * a qual período cada um pertence.
         */
        for (Concurso concurso : concursos) {

            if (concurso.getDataSorteio() == null
                    || concurso.getDezenas() == null) {
                continue;
            }

            int ano = concurso.getDataSorteio().getYear();

            int periodo = identificarPeriodo(ano);

            if (periodo == -1) {
                continue;
            }

            totalConcursosPorPeriodo[periodo]++;

            int[] dezenas = concurso.getDezenas()
                    .stream()
                    .mapToInt(Integer::intValue)
                    .sorted()
                    .toArray();

            /*
             * Gera todas as combinações de 2 até 7 dezenas
             * presentes no concurso.
             */
            for (int tamanho = TAMANHO_MINIMO;
                    tamanho <= TAMANHO_MAXIMO;
                    tamanho++) {

                int[] escolhidas = new int[tamanho];

                gerarCombinacoes(
                        dezenas,
                        escolhidas,
                        0,
                        0,
                        tamanho,
                        periodo,
                        mapa
                );
            }
        }

        System.out.println();
        System.out.println("======================================================");
        System.out.println(" COOCORRÊNCIA HISTÓRICA POR PERÍODO");
        System.out.println("======================================================");

        System.out.println();

        int totalConcursosAnalisados = 0;

        for (int i = 0; i < 4; i++) {

            totalConcursosAnalisados +=
                    totalConcursosPorPeriodo[i];

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "%-12s Concursos: %d%n",
                    NOMES_PERIODOS[i],
                    totalConcursosPorPeriodo[i]
            );
        }

        System.out.println("----------------------------------------------");
        System.out.println(
                "Total de concursos analisados: "
                        + totalConcursosAnalisados
        );

        System.out.println(
                "Combinações diferentes encontradas: "
                        + mapa.size()
        );

        /*
         * Exibe os resultados separadamente
         * para combinações de 2, 3, 4, 5, 6 e 7 dezenas.
         */
        for (int tamanho = TAMANHO_MINIMO;
                tamanho <= TAMANHO_MAXIMO;
                tamanho++) {

            exibirResultados(
                    mapa,
                    tamanho,
                    totalConcursosPorPeriodo
            );
        }
    }

    private static int identificarPeriodo(int ano) {

        for (int i = 0; i < ANO_INICIAL.length; i++) {

            if (ano >= ANO_INICIAL[i]
                    && ano <= ANO_FINAL[i]) {
                return i;
            }
        }

        return -1;
    }

    private static void gerarCombinacoes(
            int[] dezenas,
            int[] escolhidas,
            int inicio,
            int nivel,
            int tamanho,
            int periodo,
            Map<String, int[]> mapa) {

        if (nivel == tamanho) {

            String chave = criarChave(escolhidas);

            int[] contadores = mapa.computeIfAbsent(
                    chave,
                    k -> new int[4]
            );

            contadores[periodo]++;

            return;
        }

        for (int i = inicio;
                i <= dezenas.length - (tamanho - nivel);
                i++) {

            escolhidas[nivel] = dezenas[i];

            gerarCombinacoes(
                    dezenas,
                    escolhidas,
                    i + 1,
                    nivel + 1,
                    tamanho,
                    periodo,
                    mapa
            );
        }
    }

    private static String criarChave(int[] dezenas) {

        StringBuilder chave = new StringBuilder();

        for (int i = 0; i < dezenas.length; i++) {

            if (i > 0) {
                chave.append("-");
            }

            chave.append(
                    String.format("%02d", dezenas[i])
            );
        }

        return chave.toString();
    }

    private static double calcularProbabilidade(int tamanho) {

        double probabilidade = 1.0;

        for (int i = 0; i < tamanho; i++) {

            probabilidade *=
                    (15.0 - i) / (25.0 - i);
        }

        return probabilidade;
    }

    private static void exibirResultados(
            Map<String, int[]> mapa,
            int tamanho,
            int[] totalConcursosPorPeriodo) {

        List<Resultado> resultados = new ArrayList<>();

        /*
         * Calcula os indicadores de cada combinação.
         */
        for (Map.Entry<String, int[]> entrada : mapa.entrySet()) {

            String combinacao = entrada.getKey();

            int quantidadeDezenas =
                    combinacao.split("-").length;

            if (quantidadeDezenas != tamanho) {
                continue;
            }

            Resultado resultado = new Resultado();

            resultado.combinacao = combinacao;
            resultado.tamanho = tamanho;
            resultado.ocorrencias = entrada.getValue().clone();

            resultado.menorIndiceAcima =
                    Double.POSITIVE_INFINITY;

            for (int periodo = 0; periodo < 4; periodo++) {

                int observadas =
                        resultado.ocorrencias[periodo];

                int totalConcursos =
                        totalConcursosPorPeriodo[periodo];

                resultado.totalOcorrencias += observadas;

                if (totalConcursos == 0) {
                    continue;
                }

                double probabilidade =
                        calcularProbabilidade(tamanho);

                double esperadas =
                        totalConcursos * probabilidade;

                double indice =
                        observadas / esperadas;

                if (indice > 1.0) {

                    resultado.periodosAcima++;

                    resultado.menorIndiceAcima =
                            Math.min(
                                    resultado.menorIndiceAcima,
                                    indice
                            );
                }
            }

            if (resultado.periodosAcima == 0) {
                resultado.menorIndiceAcima = 0.0;
            }

            resultados.add(resultado);
        }

        /*
         * Primeiro: mais períodos acima da expectativa.
         *
         * Segundo: maior índice no período mais fraco
         * entre aqueles que ficaram acima da expectativa.
         *
         * Terceiro: maior quantidade total de ocorrências.
         */
        resultados.sort(
                Comparator
                        .comparingInt(
                                (Resultado r) -> r.periodosAcima
                        )
                        .reversed()
                        .thenComparing(
                                Comparator.comparingDouble(
                                        (Resultado r) ->
                                                r.menorIndiceAcima
                                ).reversed()
                        )
                        .thenComparing(
                                Comparator.comparingInt(
                                        (Resultado r) ->
                                                r.totalOcorrencias
                                ).reversed()
                        )
        );

        System.out.println();
        System.out.println();
        System.out.println("======================================================");
        System.out.println(
                " COMBINAÇÕES DE " + tamanho + " DEZENAS"
        );
        System.out.println("======================================================");

        System.out.printf(
                "%-25s %-12s %-12s %-12s %-12s %-10s%n",
                "COMBINAÇÃO",
                "2003-2009",
                "2010-2015",
                "2016-2020",
                "2021-2026",
                "ACIMA"
        );

        System.out.println(
                "-----------------------------------------------------------------------------------------------"
        );

        int limite = Math.min(
                LIMITE_RESULTADOS,
                resultados.size()
        );

        for (int i = 0; i < limite; i++) {

            Resultado r = resultados.get(i);

            System.out.printf(
                    "%-25s %-12s %-12s %-12s %-12s %d/4%n",
                    r.combinacao,
                    formatarPeriodo(
                            r.ocorrencias[0],
                            totalConcursosPorPeriodo[0],
                            tamanho
                    ),
                    formatarPeriodo(
                            r.ocorrencias[1],
                            totalConcursosPorPeriodo[1],
                            tamanho
                    ),
                    formatarPeriodo(
                            r.ocorrencias[2],
                            totalConcursosPorPeriodo[2],
                            tamanho
                    ),
                    formatarPeriodo(
                            r.ocorrencias[3],
                            totalConcursosPorPeriodo[3],
                            tamanho
                    ),
                    r.periodosAcima
            );
        }

        System.out.println();
        System.out.println(
                "Combinações diferentes encontradas: "
                        + resultados.size()
        );

        System.out.println(
                "Exibidas: " + limite
        );
    }

    private static String formatarPeriodo(
            int ocorrencias,
            int totalConcursos,
            int tamanho) {

        if (totalConcursos == 0) {
            return "--";
        }

        double esperadas =
                totalConcursos
                        * calcularProbabilidade(tamanho);

        double indice = ocorrencias / esperadas;

        return String.format(
                Locale.forLanguageTag("pt-BR"),
                "%d (%.2fx)",
                ocorrencias,
                indice
        );
    }
}