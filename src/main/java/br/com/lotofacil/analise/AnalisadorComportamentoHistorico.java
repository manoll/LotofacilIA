package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.List;
import java.util.Locale;

public class AnalisadorComportamentoHistorico {

    public void analisar(List<Concurso> concursos) {

        System.out.println();
        System.out.println("==============================================");
        System.out.println("      COMPORTAMENTO HISTÓRICO DA LOTOFÁCIL");
        System.out.println("==============================================");

        if (concursos == null || concursos.size() < 2) {
            System.out.println(
                "É necessário ter pelo menos dois concursos no histórico."
            );
            return;
        }

        // Guarda quantas vezes cada quantidade de dezenas
        // mantidas apareceu entre dois concursos consecutivos.
        int[] frequenciaMantidos = new int[16];

        int totalComparacoes = 0;
        int totalMantidos = 0;

        // Compara cada concurso com o concurso imediatamente anterior.
        for (int i = 1; i < concursos.size(); i++) {

            Concurso anterior = concursos.get(i - 1);
            Concurso atual = concursos.get(i);

            int mantidos = 0;

            for (Integer dezenaAnterior : anterior.getDezenas()) {

                if (atual.getDezenas().contains(dezenaAnterior)) {
                    mantidos++;
                }
            }

            frequenciaMantidos[mantidos]++;

            totalMantidos += mantidos;
            totalComparacoes++;
        }

        double mediaMantidos =
            (double) totalMantidos / totalComparacoes;

        double mediaEntradasESaidas = 15.0 - mediaMantidos;

        System.out.println(
            "Concursos carregados: " + concursos.size()
        );

        System.out.println(
            "Comparações entre concursos consecutivos: "
            + totalComparacoes
        );

        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("FREQUÊNCIA DE DEZENAS MANTIDAS");
        System.out.println("----------------------------------------------");

        System.out.printf(
            "%-18s %-15s %-12s%n",
            "Dezenas mantidas",
            "Ocorrências",
            "Percentual"
        );

        for (int quantidade = 0; quantidade <= 15; quantidade++) {

            int ocorrencias = frequenciaMantidos[quantidade];

            if (ocorrencias > 0) {

                double percentual =
                    (ocorrencias * 100.0) / totalComparacoes;

                System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "%-18d %-15d %.2f%%%n",
                    quantidade,
                    ocorrencias,
                    percentual
                );
            }
        }

        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("RESUMO DO HISTÓRICO");
        System.out.println("----------------------------------------------");

        System.out.printf(
            Locale.forLanguageTag("pt-BR"),
            "Média de dezenas mantidas: %.2f%n",
            mediaMantidos
        );

        System.out.printf(
            Locale.forLanguageTag("pt-BR"),
            "Média de dezenas que saem: %.2f%n",
            mediaEntradasESaidas
        );

        System.out.printf(
            Locale.forLanguageTag("pt-BR"),
            "Média de dezenas que entram: %.2f%n",
            mediaEntradasESaidas
        );

        System.out.println("==============================================");
    }
}