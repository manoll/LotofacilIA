package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.time.LocalDate;
import java.time.MonthDay;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class AnalisadorPeriodoAnual {

    private static final Locale LOCALE = Locale.forLanguageTag("pt-BR");

    public static void analisar(
            List<Concurso> concursos,
            int diaInicial,
            int mesInicial,
            int diaFinal,
            int mesFinal) {

        if (concursos == null || concursos.isEmpty()) {
            System.out.println("Nenhum concurso encontrado.");
            return;
        }

        MonthDay inicio = MonthDay.of(mesInicial, diaInicial);
        MonthDay fim = MonthDay.of(mesFinal, diaFinal);

        if (inicio.isAfter(fim)) {
            System.out.println("O período informado é inválido.");
            return;
        }

        Map<Integer, int[]> frequenciasPorAno = new TreeMap<>();
        Map<Integer, Integer> concursosPorAno = new TreeMap<>();

        for (Concurso concurso : concursos) {

            LocalDate data = concurso.getDataSorteio();

            if (data == null) {
                continue;
            }

            MonthDay diaMes = MonthDay.from(data);

            if (!diaMes.isBefore(inicio) && !diaMes.isAfter(fim)) {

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
        }

        if (frequenciasPorAno.isEmpty()) {
            System.out.println("Nenhum concurso encontrado nesse período.");
            return;
        }

        imprimirResultadosAnuais(
                frequenciasPorAno,
                concursosPorAno
        );

        compararAnos(
                frequenciasPorAno,
                concursosPorAno
        );
    }

    private static void imprimirResultadosAnuais(
            Map<Integer, int[]> frequenciasPorAno,
            Map<Integer, Integer> concursosPorAno) {

        System.out.println();
        System.out.println("==============================================");
        System.out.println("       FREQUENCIA DAS DEZENAS POR ANO");
        System.out.println("==============================================");

        for (int ano : frequenciasPorAno.keySet()) {

            int totalConcursos = concursosPorAno.get(ano);
            int[] frequencias = frequenciasPorAno.get(ano);

            System.out.println();
            System.out.println("ANO: " + ano);
            System.out.println("Concursos encontrados: " + totalConcursos);

            System.out.println("----------------------------------------------");
            System.out.printf("%-10s %-15s %-15s%n",
                    "Dezena", "Ocorrencias", "Percentual");

            for (int dezena = 1; dezena <= 25; dezena++) {

                double percentual =
                        calcularPercentual(
                                frequencias[dezena],
                                totalConcursos
                        );

                System.out.printf(
                        LOCALE,
                        "%02d         %-15d %.2f%%%n",
                        dezena,
                        frequencias[dezena],
                        percentual
                );
            }
        }
    }

    private static void compararAnos(
            Map<Integer, int[]> frequenciasPorAno,
            Map<Integer, Integer> concursosPorAno) {

        int primeiroAno = frequenciasPorAno.keySet()
                .iterator().next();

        int ultimoAno = primeiroAno;

        for (int ano : frequenciasPorAno.keySet()) {
            ultimoAno = ano;
        }

        int quantidadeAnos = frequenciasPorAno.size();

        int presentesEmTodos = 0;
        int presentesEmDois = 0;
        int presentesEmUm = 0;
        int presentesEmNenhum = 0;

        int aumentaram = 0;
        int diminuiram = 0;
        int semelhantes = 0;

        System.out.println();
        System.out.println("==============================================");
        System.out.println("       COMPARACAO DETALHADA ENTRE ANOS");
        System.out.println("==============================================");

        System.out.printf("%-9s", "Dezena");

        for (int ano : frequenciasPorAno.keySet()) {
            System.out.printf("%12s", ano + " (%)");
        }

        System.out.printf("%12s %-15s%n", "Diferenca", "Comportamento");

        System.out.println("--------------------------------------------------------------------------");

        for (int dezena = 1; dezena <= 25; dezena++) {

            int anosPresentes = 0;

            for (int ano : frequenciasPorAno.keySet()) {

                int ocorrencias =
                        frequenciasPorAno.get(ano)[dezena];

                if (ocorrencias > 0) {
                    anosPresentes++;
                }
            }

            if (anosPresentes == quantidadeAnos) {
                presentesEmTodos++;
            } else if (anosPresentes == 2) {
                presentesEmDois++;
            } else if (anosPresentes == 1) {
                presentesEmUm++;
            } else if (anosPresentes == 0) {
                presentesEmNenhum++;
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

            if (quantidadeAnos == 1) {
                comportamento = "Sem comparacao";
            } else if (Math.abs(diferenca) <= 5.0) {
                comportamento = "Semelhante";
                semelhantes++;
            } else if (diferenca > 0) {
                comportamento = "Aumentou";
                aumentaram++;
            } else {
                comportamento = "Diminuiu";
                diminuiram++;
            }

            System.out.printf("%02d        ", dezena);

            for (int ano : frequenciasPorAno.keySet()) {

                double percentual = calcularPercentual(
                        frequenciasPorAno.get(ano)[dezena],
                        concursosPorAno.get(ano)
                );

                System.out.printf(
                        LOCALE,
                        "%11.2f%%",
                        percentual
                );
            }

            System.out.printf(
                    LOCALE,
                    "%11.2f p.p. %-15s%n",
                    diferenca,
                    comportamento
            );
        }

        System.out.println();
        System.out.println("==============================================");
        System.out.println("          RESUMO DA COMPARACAO");
        System.out.println("==============================================");

        System.out.println("Dezenas presentes em todos os anos: " + presentesEmTodos);
        System.out.println("Dezenas presentes em exatamente dois anos: " + presentesEmDois);
        System.out.println("Dezenas presentes em apenas um ano: " + presentesEmUm);
        System.out.println("Dezenas que nao apareceram em nenhum ano: " + presentesEmNenhum);

        System.out.println("----------------------------------------------");

        System.out.println("Dezenas que aumentaram a frequencia: " + aumentaram);
        System.out.println("Dezenas que diminuiram a frequencia: " + diminuiram);
        System.out.println("Dezenas com frequencia semelhante: " + semelhantes);

        System.out.println("----------------------------------------------");
        System.out.println("Comparacao de frequencia: "
                + primeiroAno + " contra " + ultimoAno);

        System.out.println("Diferenca semelhante: ate 5 pontos percentuais.");
        System.out.println("==============================================");
    }

    private static double calcularPercentual(
            int ocorrencias,
            int totalConcursos) {

        if (totalConcursos == 0) {
            return 0.0;
        }

        return (ocorrencias * 100.0) / totalConcursos;
    }
}