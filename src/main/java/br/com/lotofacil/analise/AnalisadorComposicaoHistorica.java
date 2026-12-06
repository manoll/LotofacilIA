package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalisadorComposicaoHistorica {

    public void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.isEmpty()) {
            System.out.println("Nenhum concurso encontrado.");
            return;
        }

        Map<String, Integer> paresImpares = new HashMap<>();
        Map<String, Integer> somas = new HashMap<>();
        Map<String, Integer> linhas = new HashMap<>();
        Map<String, Integer> colunas = new HashMap<>();

        int totalValido = 0;

        for (Concurso concurso : concursos) {

            List<Integer> dezenas = concurso.getDezenas();

            if (!concursoValido(dezenas)) {
                continue;
            }

            totalValido++;

            int pares = 0;
            int soma = 0;

            int[] distribuicaoLinhas = new int[5];
            int[] distribuicaoColunas = new int[5];

            for (int dezena : dezenas) {

                soma += dezena;

                if (dezena % 2 == 0) {
                    pares++;
                }

                int linha = (dezena - 1) / 5;
                int coluna = (dezena - 1) % 5;

                distribuicaoLinhas[linha]++;
                distribuicaoColunas[coluna]++;
            }

            int impares = 15 - pares;

            registrar(
                paresImpares,
                pares + " pares / " + impares + " impares"
            );

            registrar(somas, String.valueOf(soma));

            registrar(
                linhas,
                formatarDistribuicao(distribuicaoLinhas)
            );

            registrar(
                colunas,
                formatarDistribuicao(distribuicaoColunas)
            );
        }

        if (totalValido == 0) {
            System.out.println("Nenhum concurso valido encontrado.");
            return;
        }

        System.out.println("\n==============================================");
        System.out.println("      ANALISE DE COMPOSICAO HISTORICA");
        System.out.println("==============================================");

        System.out.println("\nTotal de concursos analisados: " + totalValido);

        imprimirRanking(
            "DISTRIBUICAO DE PARES E IMPARES",
            paresImpares,
            totalValido
        );

        imprimirRanking(
            "SOMAS EXATAS DOS CONCURSOS",
            somas,
            totalValido
        );

        imprimirRanking(
            "DISTRIBUICAO DAS DEZENAS POR LINHAS",
            linhas,
            totalValido
        );

        imprimirRanking(
            "DISTRIBUICAO DAS DEZENAS POR COLUNAS",
            colunas,
            totalValido
        );
    }

    private boolean concursoValido(List<Integer> dezenas) {

        if (dezenas == null || dezenas.size() != 15) {
            return false;
        }

        return dezenas.stream()
                .allMatch(d -> d != null && d >= 1 && d <= 25)
                && dezenas.stream().distinct().count() == 15;
    }

    private void registrar(Map<String, Integer> mapa, String chave) {

        mapa.put(chave, mapa.getOrDefault(chave, 0) + 1);
    }

    private String formatarDistribuicao(int[] distribuicao) {

        return String.format(
            "[%d, %d, %d, %d, %d]",
            distribuicao[0],
            distribuicao[1],
            distribuicao[2],
            distribuicao[3],
            distribuicao[4]
        );
    }

    private void imprimirRanking(
            String titulo,
            Map<String, Integer> dados,
            int totalConcursos) {

        System.out.println("\n----------------------------------------------");
        System.out.println(titulo);
        System.out.println("----------------------------------------------");

        List<Map.Entry<String, Integer>> ranking =
                new ArrayList<>(dados.entrySet());

        ranking.sort(
            Comparator.<Map.Entry<String, Integer>>comparingInt(
                Map.Entry::getValue
            ).reversed()
            .thenComparing(Map.Entry::getKey)
        );

        System.out.printf(
            "%-30s %-12s %-12s%n",
            "COMPOSICAO",
            "OCORRENCIAS",
            "PERCENTUAL"
        );

        for (Map.Entry<String, Integer> entrada : ranking) {

            int quantidade = entrada.getValue();

            double percentual =
                    (quantidade * 100.0) / totalConcursos;

            System.out.printf(
                Locale.forLanguageTag("pt-BR"),
                "%-30s %-12d %.2f%%%n",
                entrada.getKey(),
                quantidade,
                percentual
            );
        }
    }
}