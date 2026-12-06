package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AnalisadorChavesLinhas {

    private static final int TOTAL_LINHAS = 5;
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

        // Percorre todo o histórico.
        for (Concurso concurso : ordenados) {

            String chave = calcularChave(concurso);

            chavesConcursos.add(chave);

            // Frequência geral.
            frequenciaTotal.merge(chave, 1, Integer::sum);

            // Frequência por ano.
            int ano = concurso.getDataSorteio().getYear();

            frequenciaPorAno
                .computeIfAbsent(ano, a -> new HashMap<>())
                .merge(chave, 1, Integer::sum);

            // Dezenas que aparecem em cada chave.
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
        System.out.println("       ANALISE HISTORICA DAS CHAVES DE LINHAS");
        System.out.println("==================================================");

        System.out.println(
            "Total de concursos analisados: " + ordenados.size()
        );

        System.out.println(
            "Quantidade de chaves diferentes: " + frequenciaTotal.size()
        );

        // Chave do último concurso.
        Concurso ultimo = ordenados.get(ordenados.size() - 1);

        String chaveAtual = calcularChave(ultimo);

        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("CHAVE DO ULTIMO CONCURSO");
        System.out.println("----------------------------------------------");

        System.out.println(
            "Concurso: " + ultimo.getConcurso()
        );

        System.out.println(
            "Data: " + ultimo.getDataSorteio()
        );

        System.out.println(
            "Chave atual: " + chaveAtual
        );

        // Histórico completo.
        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("FREQUENCIA HISTORICA COMPLETA");
        System.out.println("----------------------------------------------");

        exibirFrequencias(
            frequenciaTotal,
            ordenados.size()
        );

        // Histórico por ano.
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

        // Últimos 30, 50 e 100 concursos.
        System.out.println();
        System.out.println("==================================================");
        System.out.println("COMPORTAMENTO DOS CONCURSOS RECENTES");
        System.out.println("==================================================");

        exibirRecentes(chavesConcursos, 30);
        exibirRecentes(chavesConcursos, 50);
        exibirRecentes(chavesConcursos, 100);

        // Transições entre chaves.
        analisarTransicoes(chavesConcursos);

        // Dezenas que aparecem dentro de cada chave.
        analisarDezenasPorChave(
            frequenciaTotal,
            dezenasPorChave,
            chaveAtual
        );

        System.out.println();
        System.out.println("==================================================");
        System.out.println("FIM DA ANALISE DAS CHAVES DE LINHAS");
        System.out.println("==================================================");
    }

    // Calcula a quantidade de dezenas em cada linha.
    private static String calcularChave(Concurso concurso) {

        int[] linhas = new int[TOTAL_LINHAS];

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena == null ||
                dezena < 1 ||
                dezena > TOTAL_DEZENAS) {

                continue;
            }

            int indiceLinha = (dezena - 1) / 5;

            linhas[indiceLinha]++;
        }

        return linhas[0] + "-" +
               linhas[1] + "-" +
               linhas[2] + "-" +
               linhas[3] + "-" +
               linhas[4];
    }

    // Exibe frequências ordenadas da maior para a menor.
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

            double percentual =
                quantidade * 100.0 / total;

            System.out.printf(
                "%-18s %-15d %7.2f%%%n",
                entrada.getKey(),
                quantidade,
                percentual
            );
        }
    }

    // Analisa os últimos N concursos.
    private static void exibirRecentes(
            List<String> chaves,
            int quantidade) {

        int totalDisponivel = chaves.size();

        int inicio = Math.max(
            0,
            totalDisponivel - quantidade
        );

        Map<String, Integer> frequencias = new HashMap<>();

        for (int i = inicio; i < totalDisponivel; i++) {

            frequencias.merge(
                chaves.get(i),
                1,
                Integer::sum
            );
        }

        int totalAnalisado = totalDisponivel - inicio;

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

    // Analisa quais chaves costumam suceder outras chaves.
    private static void analisarTransicoes(
            List<String> chaves) {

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

    // Analisa as dezenas que aparecem em cada composição de linhas.
    private static void analisarDezenasPorChave(
            Map<String, Integer> frequenciaTotal,
            Map<String, Map<Integer, Integer>> dezenasPorChave,
            String chaveAtual) {

        System.out.println();
        System.out.println("==================================================");
        System.out.println("DEZENAS POR COMPOSICAO DE LINHAS");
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

        // Analisa as 10 chaves mais frequentes.
        int limite = Math.min(10, lista.size());

        List<String> chavesSelecionadas = new ArrayList<>();

        for (int i = 0; i < limite; i++) {

            chavesSelecionadas.add(
                lista.get(i).getKey()
            );
        }

        // Garante que a chave atual também seja analisada.
        if (!chavesSelecionadas.contains(chaveAtual)) {
            chavesSelecionadas.add(chaveAtual);
        }

        for (String chave : chavesSelecionadas) {

            int totalConcursos = frequenciaTotal.get(chave);

            Map<Integer, Integer> frequencias =
                dezenasPorChave.get(chave);

            System.out.println();
            System.out.println("----------------------------------------------");

            System.out.println(
                "CHAVE: " + chave
            );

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