package br.com.lotofacil.analise;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import br.com.lotofacil.model.Concurso;

public class AnalisadorSequenciaCombinacoes {

    private static final int ULTIMAS_100 = 100;
    private static final int ULTIMAS_50 = 50;
    private static final int ULTIMAS_30 = 30;

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 3) {
            System.out.println("Histórico insuficiente para analisar sequências.");
            return;
        }

        List<Concurso> historico = new ArrayList<>(concursos);

        historico.sort(
                Comparator.comparingInt(Concurso::getConcurso)
        );

        /*
         * Primeiro identificamos a composição de cada transição.
         *
         * Exemplo:
         * Transição 1: concurso 100 -> 101
         * Transição 2: concurso 101 -> 102
         *
         * Depois verificamos qual composição veio após a anterior.
         */

        List<String> transicoes = new ArrayList<>();

        for (int i = 1; i < historico.size(); i++) {

            String combinacao = obterCombinacao(
                    historico.get(i - 1),
                    historico.get(i)
            );

            transicoes.add(combinacao);
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("       ANÁLISE DE SEQUÊNCIA DAS COMBINAÇÕES");
        System.out.println("==================================================");

        // Histórico completo
        analisarPeriodo(
                "HISTÓRICO COMPLETO",
                transicoes
        );

        // Últimas 100 transições
        analisarUltimasTransicoes(
                transicoes,
                ULTIMAS_100,
                "ÚLTIMAS 100 TRANSIÇÕES"
        );

        // Últimas 50 transições
        analisarUltimasTransicoes(
                transicoes,
                ULTIMAS_50,
                "ÚLTIMAS 50 TRANSIÇÕES"
        );

        // Últimas 30 transições
        analisarUltimasTransicoes(
                transicoes,
                ULTIMAS_30,
                "ÚLTIMAS 30 TRANSIÇÕES"
        );

        System.out.println();
        System.out.println("==================================================");
        System.out.println("       FIM DA ANÁLISE DE SEQUÊNCIAS");
        System.out.println("==================================================");
    }

    private static String obterCombinacao(
            Concurso anterior,
            Concurso atual) {

        Set<Integer> dezenasAnteriores = obterDezenas(anterior);
        Set<Integer> dezenasAtuais = obterDezenas(atual);

        int mantidas = 0;
        int entradas = 0;
        int saidas = 0;

        for (Integer dezena : dezenasAtuais) {

            if (dezenasAnteriores.contains(dezena)) {
                mantidas++;
            } else {
                entradas++;
            }
        }

        for (Integer dezena : dezenasAnteriores) {

            if (!dezenasAtuais.contains(dezena)) {
                saidas++;
            }
        }

        return String.format(
                "Mantidas: %02d | Entradas: %02d | Saídas: %02d",
                mantidas,
                entradas,
                saidas
        );
    }

    private static Set<Integer> obterDezenas(Concurso concurso) {

        Set<Integer> dezenas = new HashSet<>();

        if (concurso == null || concurso.getDezenas() == null) {
            return dezenas;
        }

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena != null && dezena >= 1 && dezena <= 25) {
                dezenas.add(dezena);
            }
        }

        return dezenas;
    }

    private static void analisarUltimasTransicoes(
            List<String> transicoes,
            int quantidade,
            String titulo) {

        int inicio = Math.max(0, transicoes.size() - quantidade);

        List<String> recorte = new ArrayList<>(
                transicoes.subList(inicio, transicoes.size())
        );

        analisarPeriodo(titulo, recorte);
    }

    private static void analisarPeriodo(
            String titulo,
            List<String> transicoes) {

        /*
         * A chave externa representa a combinação anterior.
         * O mapa interno registra as combinações que vieram depois.
         */

        Map<String, Map<String, Integer>> sequencias = new TreeMap<>();

        // Quantas vezes cada combinação apareceu como combinação anterior.
        Map<String, Integer> ocorrenciasAnteriores = new TreeMap<>();

        int totalSequencias = 0;

        /*
         * Cada posição é uma transição.
         *
         * Com 100 transições, existem 99 relações entre
         * uma transição e a seguinte.
         */

        for (int i = 0; i < transicoes.size() - 1; i++) {

            String anterior = transicoes.get(i);
            String seguinte = transicoes.get(i + 1);

            Map<String, Integer> proximas = sequencias.computeIfAbsent(
                    anterior,
                    chave -> new HashMap<>()
            );

            proximas.put(
                    seguinte,
                    proximas.getOrDefault(seguinte, 0) + 1
            );

            ocorrenciasAnteriores.put(
                    anterior,
                    ocorrenciasAnteriores.getOrDefault(anterior, 0) + 1
            );

            totalSequencias++;
        }

        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println(titulo);
        System.out.println("----------------------------------------------");

        System.out.println(
                "Transições analisadas: " + transicoes.size()
        );

        System.out.println(
                "Relações consecutivas analisadas: " + totalSequencias
        );

        if (totalSequencias == 0) {
            System.out.println("Não existem sequências suficientes.");
            return;
        }

        System.out.println();
        System.out.println(
                "Quantidade de combinações anteriores diferentes: "
                        + sequencias.size()
        );

        for (Map.Entry<String, Map<String, Integer>> entrada
                : sequencias.entrySet()) {

            String combinacaoAnterior = entrada.getKey();

            Map<String, Integer> proximas = entrada.getValue();

            int totalOcorrencias = ocorrenciasAnteriores.get(
                    combinacaoAnterior
            );

            System.out.println();
            System.out.println("COMBINAÇÃO ANTERIOR:");
            System.out.println(combinacaoAnterior);

            System.out.println(
                    "Quantidade de vezes que teve uma transição seguinte: "
                            + totalOcorrencias
            );

            System.out.println();
            System.out.printf(
                    "%-42s %-12s %-12s%n",
                    "PRÓXIMA COMBINAÇÃO",
                    "OCORRÊNCIAS",
                    "PERCENTUAL"
            );

            System.out.println(
                    "--------------------------------------------------------------------------"
            );

            // Ordena as próximas combinações pela quantidade de ocorrências.
            List<Map.Entry<String, Integer>> lista =
                    new ArrayList<>(proximas.entrySet());

            lista.sort(
                    Map.Entry.<String, Integer>comparingByValue()
                            .reversed()
                            .thenComparing(Map.Entry::getKey)
            );

            for (Map.Entry<String, Integer> proxima : lista) {

                int ocorrencias = proxima.getValue();

                double percentual = (
                        ocorrencias * 100.0
                ) / totalOcorrencias;

                System.out.printf(
                        "%-42s %-12d %9.2f%%%n",
                        proxima.getKey(),
                        ocorrencias,
                        percentual
                );
            }

            System.out.println(
                    "--------------------------------------------------------------------------"
            );
        }
    }
}