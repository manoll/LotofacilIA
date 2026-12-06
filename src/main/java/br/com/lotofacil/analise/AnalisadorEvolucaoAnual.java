package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class AnalisadorEvolucaoAnual {

    private static final Locale LOCALE = Locale.forLanguageTag("pt-BR");

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.isEmpty()) {
            System.out.println("Nenhum concurso encontrado.");
            return;
        }

        // Frequência das dezenas em cada ano.
        Map<Integer, int[]> frequenciasPorAno = new TreeMap<>();

        // Quantidade de concursos em cada ano.
        Map<Integer, Integer> concursosPorAno = new TreeMap<>();

        // Organiza os dados por ano.
        for (Concurso concurso : concursos) {

            LocalDate data = concurso.getDataSorteio();

            if (data == null) {
                continue;
            }

            int ano = data.getYear();

            frequenciasPorAno.putIfAbsent(ano, new int[26]);

            concursosPorAno.put(
                    ano,
                    concursosPorAno.getOrDefault(ano, 0) + 1
            );

            for (int dezena : concurso.getDezenas()) {

                if (dezena >= 1 && dezena <= 25) {
                    frequenciasPorAno.get(ano)[dezena]++;
                }
            }
        }

        if (frequenciasPorAno.isEmpty()) {
            System.out.println("Não existem concursos com datas válidas.");
            return;
        }

        imprimirResumoHistorico(
                frequenciasPorAno,
                concursosPorAno
        );

        imprimirEvolucaoDasDezenas(
                frequenciasPorAno,
                concursosPorAno
        );
    }

    // ==================================================
    // RESUMO GERAL DO HISTÓRICO
    // ==================================================

    private static void imprimirResumoHistorico(
            Map<Integer, int[]> frequenciasPorAno,
            Map<Integer, Integer> concursosPorAno) {

        System.out.println();
        System.out.println("==================================================");
        System.out.println("       EVOLUCAO HISTORICA ANUAL");
        System.out.println("==================================================");

        int totalConcursos = 0;

        for (int quantidade : concursosPorAno.values()) {
            totalConcursos += quantidade;
        }

        int primeiroAno = frequenciasPorAno.keySet()
                .iterator().next();

        int ultimoAno = primeiroAno;

        for (int ano : frequenciasPorAno.keySet()) {
            ultimoAno = ano;
        }

        System.out.println("Primeiro ano: " + primeiroAno);
        System.out.println("Último ano: " + ultimoAno);
        System.out.println("Anos encontrados: " + frequenciasPorAno.size());
        System.out.println("Total de concursos analisados: " + totalConcursos);

        System.out.println();
        System.out.println("CONCURSOS ENCONTRADOS POR ANO");
        System.out.println("------------------------------------------");

        for (int ano : concursosPorAno.keySet()) {
            System.out.printf(
                    LOCALE,
                    "%d -> %d concursos%n",
                    ano,
                    concursosPorAno.get(ano)
            );
        }
    }

    // ==================================================
    // EVOLUÇÃO INDIVIDUAL DAS 25 DEZENAS
    // ==================================================

    private static void imprimirEvolucaoDasDezenas(
            Map<Integer, int[]> frequenciasPorAno,
            Map<Integer, Integer> concursosPorAno) {

        int primeiroAno = frequenciasPorAno.keySet()
                .iterator().next();

        int ultimoAno = primeiroAno;

        for (int ano : frequenciasPorAno.keySet()) {
            ultimoAno = ano;
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("       EVOLUCAO DAS 25 DEZENAS");
        System.out.println("==================================================");

        for (int dezena = 1; dezena <= 25; dezena++) {

            int anosPresentes = 0;

            for (int ano : frequenciasPorAno.keySet()) {

                if (frequenciasPorAno.get(ano)[dezena] > 0) {
                    anosPresentes++;
                }
            }

            double percentualInicial = calcularPercentual(
                    frequenciasPorAno.get(primeiroAno)[dezena],
                    concursosPorAno.get(primeiroAno)
            );

            double percentualFinal = calcularPercentual(
                    frequenciasPorAno.get(ultimoAno)[dezena],
                    concursosPorAno.get(ultimoAno)
            );

            double diferenca = percentualFinal - percentualInicial;

            String comportamento;

            if (frequenciasPorAno.size() == 1) {
                comportamento = "Sem comparacao";
            } else if (Math.abs(diferenca) <= 5.0) {
                comportamento = "Semelhante";
            } else if (diferenca > 0) {
                comportamento = "Aumentou";
            } else {
                comportamento = "Diminuiu";
            }

            System.out.println();
            System.out.println("------------------------------------------");
            System.out.printf("DEZENA %02d%n", dezena);
            System.out.println("Anos em que apareceu: "
                    + anosPresentes + " de "
                    + frequenciasPorAno.size());

            System.out.println("Evolução anual:");

            for (int ano : frequenciasPorAno.keySet()) {

                int ocorrencias =
                        frequenciasPorAno.get(ano)[dezena];

                int total =
                        concursosPorAno.get(ano);

                double percentual =
                        calcularPercentual(ocorrencias, total);

                System.out.printf(
                        LOCALE,
                        "%d -> %d de %d concursos (%.2f%%)%n",
                        ano,
                        ocorrencias,
                        total,
                        percentual
                );
            }

            System.out.println("------------------------------------------");

            System.out.printf(
                    LOCALE,
                    "Primeiro ano (%d): %.2f%%%n",
                    primeiroAno,
                    percentualInicial
            );

            System.out.printf(
                    LOCALE,
                    "Último ano (%d): %.2f%%%n",
                    ultimoAno,
                    percentualFinal
            );

            System.out.printf(
                    LOCALE,
                    "Diferença: %+.2f pontos percentuais%n",
                    diferenca
            );

            System.out.println("Comportamento: " + comportamento);
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("       FIM DA EVOLUCAO HISTORICA");
        System.out.println("==================================================");
    }

    // ==================================================
    // CÁLCULO DO PERCENTUAL
    // ==================================================

    private static double calcularPercentual(
            int ocorrencias,
            int totalConcursos) {

        if (totalConcursos == 0) {
            return 0.0;
        }

        return (ocorrencias * 100.0) / totalConcursos;
    }
}