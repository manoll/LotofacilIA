package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AnalisadorChavesColunas {

    private static final int TOTAL_COLUNAS = 5;
    private static final int TOTAL_DEZENAS = 25;

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.isEmpty()) {
            System.out.println("Nenhum concurso encontrado.");
            return;
        }

        List<Concurso> ordenados = new ArrayList<>(concursos);

        ordenados.sort(
            Comparator.comparingInt(Concurso::getConcurso)
        );

        Map<String, Integer> frequenciaTotal = new HashMap<>();

        Map<Integer, Map<String, Integer>> frequenciaPorAno =
            new TreeMap<>();

        Map<String, Map<Integer, Integer>> dezenasPorChave =
            new HashMap<>();

        List<String> chavesConcursos = new ArrayList<>();

        for (Concurso concurso : ordenados) {

            String chave = calcularChave(concurso);

            chavesConcursos.add(chave);

            frequenciaTotal.merge(chave, 1, Integer::sum);

            int ano = concurso.getDataSorteio().getYear();

            frequenciaPorAno
                .computeIfAbsent(ano, a -> new HashMap<>())
                .merge(chave, 1, Integer::sum);

            Map<Integer, Integer> frequenciaDezenas =
                dezenasPorChave.computeIfAbsent(
                    chave,
                    k -> new HashMap<>()
                );

            for (Integer dezena : concurso.getDezenas()) {

                frequenciaDezenas.merge(
                    dezena,
                    1,
                    Integer::sum
                );
            }
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("      ANALISE HISTORICA DAS CHAVES DE COLUNAS");
        System.out.println("==================================================");

        System.out.println(
            "Total de concursos analisados: " + ordenados.size()
        );

        System.out.println(
            "Quantidade de chaves diferentes: " + frequenciaTotal.size()
        );

        Concurso ultimo = ordenados.get(ordenados.size() - 1);

        String chaveAtual = calcularChave(ultimo);

        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("CHAVE DO ULTIMO CONCURSO");
        System.out.println("----------------------------------------------");

        System.out.println("Concurso: " + ultimo.getConcurso());
        System.out.println("Data: " + ultimo.getDataSorteio());
        System.out.println("Chave atual: " + chaveAtual);

        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("FREQUENCIA HISTORICA COMPLETA");
        System.out.println("----------------------------------------------");

        exibirFrequencias(
            frequenciaTotal,
            ordenados.size()
        );

        System.out.println();
        System.out.println("==================================================");
        System.out.println("FREQUENCIA DAS CHAVES POR ANO");
        System.out.println("==================================================");

        for (Map.Entry<Integer, Map<String, Integer>> anoEntry
                : frequenciaPorAno.entrySet()) {

            int ano = anoEntry.getKey();

            Map<String, Integer> frequencias = anoEntry.getValue();

            int totalAno = frequencias.values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

            System.out.println();
            System.out.println("ANO: " + ano);
            System.out.println("Concursos: " + totalAno);

            exibirFrequencias(frequencias, totalAno);
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("COMPORTAMENTO DOS CONCURSOS RECENTES");
        System.out.println("==================================================");

        exibirRecentes(chavesConcursos, 30);
        exibirRecentes(chavesConcursos, 50);
        exibirRecentes(chavesConcursos, 100);

        analisarTransicoes(chavesConcursos);

        analisarDezenasPorChave(
            frequenciaTotal,
            dezenasPorChave,
            chaveAtual
        );

        System.out.println();
        System.out.println("==================================================");
        System.out.println("FIM DA ANALISE DAS CHAVES DE COLUNAS");
        System.out.println("==================================================");
    }

    private static String calcularChave(Concurso concurso) {

        int[] colunas = new int[TOTAL_COLUNAS];

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena == null ||
                dezena < 1 ||
                dezena > TOTAL_DEZENAS) {

                continue;
            }

            int indiceColuna = (dezena - 1) % 5;

            colunas[indiceColuna]++;
        }

        return colunas[0] + "-" +
               colunas[1] + "-" +
               colunas[2] + "-" +
               colunas[3] + "-" +
               colunas[4];
    }

    private static void exibirFrequencias(
            Map<String, Integer> frequencias,
            int total) {

        List<Map.Entry<String, Integer>> lista =
            new ArrayList<>(frequencias.entrySet());

        lista.sort(
            Comparator
                .<Map.Entry<String, Integer>>comparingInt(
                    Map.Entry::getValue
                )
                .reversed()
                .thenComparing(Map.Entry::getKey)
        );

        System.out.printf(
            "%-18s %-15s %-15s%n",
            "CHAVE",
            "OCORRENCIAS",
            "PERCENTUAL"
        );

        System.out.println("----------------------------------------------");

        for (Map.Entry<String, Integer> entrada : lista) {

            int quantidade = entrada.getValue();

            double percentual = quantidade * 100.0 / total;

            System.out.printf(
                "%-18s %-15d %7.2f%%%n",
                entrada.getKey(),
                quantidade,
                percentual
            );
        }
    }

    private static void exibirRecentes(
            List<String> chaves,
            int quantidade) {

        int inicio = Math.max(
            0,
            chaves.size() - quantidade
        );

        Map<String, Integer> frequencias = new HashMap<>();

        for (int i = inicio; i < chaves.size(); i++) {

            frequencias.merge(
                chaves.get(i),
                1,
                Integer::sum
            );
        }

        int totalAnalisado = chaves.size() - inicio;

        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println(
            "ULTIMOS " + totalAnalisado + " CONCURSOS"
        );
        System.out.println("----------------------------------------------");

        exibirFrequencias(
            frequencias,
            totalAnalisado
        );
    }

    private static void analisarTransicoes(List<String> chaves) {

        Map<String, Integer> transicoes = new HashMap<>();

        int totalTransicoes = 0;

        for (int i = 0; i < chaves.size() - 1; i++) {

            String anterior = chaves.get(i);
            String seguinte = chaves.get(i + 1);

            String transicao = anterior + " -> " + seguinte;

            transicoes.merge(
                transicao,
                1,
                Integer::sum
            );

            totalTransicoes++;
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("TRANSICOES HISTORICAS ENTRE CHAVES");
        System.out.println("==================================================");

        System.out.println(
            "Total de transicoes analisadas: " + totalTransicoes
        );

        List<Map.Entry<String, Integer>> lista =
            new ArrayList<>(transicoes.entrySet());

        lista.sort(
            Comparator
                .<Map.Entry<String, Integer>>comparingInt(
                    Map.Entry::getValue
                )
                .reversed()
                .thenComparing(Map.Entry::getKey)
        );

        System.out.printf(
            "%-25s %-15s %-15s%n",
            "TRANSICAO",
            "OCORRENCIAS",
            "PERCENTUAL"
        );

        System.out.println("----------------------------------------------");

        int limite = Math.min(20, lista.size());

        for (int i = 0; i < limite; i++) {

            Map.Entry<String, Integer> entrada = lista.get(i);

            double percentual =
                entrada.getValue() * 100.0 / totalTransicoes;

            System.out.printf(
                "%-25s %-15d %7.2f%%%n",
                entrada.getKey(),
                entrada.getValue(),
                percentual
            );
        }

        System.out.println();
        System.out.println(
            "Exibindo as 20 transicoes mais frequentes."
        );
    }

    private static void analisarDezenasPorChave(
            Map<String, Integer> frequenciaTotal,
            Map<String, Map<Integer, Integer>> dezenasPorChave,
            String chaveAtual) {

        System.out.println();
        System.out.println("==================================================");
        System.out.println("DEZENAS POR COMPOSICAO DE COLUNAS");
        System.out.println("==================================================");

        List<Map.Entry<String, Integer>> lista =
            new ArrayList<>(frequenciaTotal.entrySet());

        lista.sort(
            Comparator
                .<Map.Entry<String, Integer>>comparingInt(
                    Map.Entry::getValue
                )
                .reversed()
                .thenComparing(Map.Entry::getKey)
        );

        int limite = Math.min(10, lista.size());

        List<String> chavesSelecionadas = new ArrayList<>();

        for (int i = 0; i < limite; i++) {

            chavesSelecionadas.add(
                lista.get(i).getKey()
            );
        }

        if (!chavesSelecionadas.contains(chaveAtual)) {
            chavesSelecionadas.add(chaveAtual);
        }

        for (String chave : chavesSelecionadas) {

            int totalConcursos = frequenciaTotal.get(chave);

            Map<Integer, Integer> frequencias =
                dezenasPorChave.get(chave);

            System.out.println();
            System.out.println("----------------------------------------------");

            System.out.println("CHAVE: " + chave);

            System.out.println(
                "Concursos encontrados: " + totalConcursos
            );

            System.out.println("----------------------------------------------");

            System.out.printf(
                "%-12s %-15s %-15s%n",
                "DEZENA",
                "OCORRENCIAS",
                "PERCENTUAL"
            );

            for (int dezena = 1; dezena <= TOTAL_DEZENAS; dezena++) {

                int quantidade = frequencias.getOrDefault(
                    dezena,
                    0
                );

                double percentual =
                    quantidade * 100.0 / totalConcursos;

                System.out.printf(
                    "%02d           %-15d %7.2f%%%n",
                    dezena,
                    quantidade,
                    percentual
                );
            }
        }
    }
}