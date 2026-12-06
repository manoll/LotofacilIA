package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class AnalisadorSequenciasPorAno {

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 3) {
            System.out.println(
                    "Histórico insuficiente para analisar sequências por ano."
            );
            return;
        }

        List<Concurso> historico = new ArrayList<>(concursos);

        historico.sort(
                Comparator.comparingInt(Concurso::getConcurso)
        );

        List<Transicao> transicoes = new ArrayList<>();

        // Primeiro identificamos todas as transições.
        for (int i = 1; i < historico.size(); i++) {

            Concurso anterior = historico.get(i - 1);
            Concurso atual = historico.get(i);

            String combinacao = obterCombinacao(anterior, atual);

            transicoes.add(
                    new Transicao(
                            combinacao,
                            obterAno(atual)
                    )
            );
        }

        // Agrupamos as relações consecutivas pelo ano da segunda transição.
        Map<Integer, Estatisticas> porAno = new TreeMap<>();

        for (int i = 0; i < transicoes.size() - 1; i++) {

            Transicao anterior = transicoes.get(i);
            Transicao seguinte = transicoes.get(i + 1);

            int ano = seguinte.ano;

            Estatisticas estatisticas = porAno.computeIfAbsent(
                    ano,
                    chave -> new Estatisticas()
            );

            registrarSequencia(
                    anterior.combinacao,
                    seguinte.combinacao,
                    estatisticas
            );
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("       SEQUÊNCIAS DE COMBINAÇÕES POR ANO");
        System.out.println("==================================================");

        for (Map.Entry<Integer, Estatisticas> entrada : porAno.entrySet()) {

            System.out.println();
            System.out.println("ANO: " + entrada.getKey());

            imprimirEstatisticas(entrada.getValue());
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("       FIM DA ANÁLISE POR ANO");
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

    private static int obterAno(Concurso concurso) {

        if (concurso.getDataSorteio() == null) {
            return 0;
        }

        String data = concurso.getDataSorteio().toString();

        if (data.length() >= 4) {
            return Integer.parseInt(data.substring(0, 4));
        }

        return 0;
    }

    private static void registrarSequencia(
            String combinacaoAnterior,
            String proximaCombinacao,
            Estatisticas estatisticas) {

        Map<String, Integer> proximas =
                estatisticas.sequencias.computeIfAbsent(
                        combinacaoAnterior,
                        chave -> new HashMap<>()
                );

        proximas.put(
                proximaCombinacao,
                proximas.getOrDefault(proximaCombinacao, 0) + 1
        );

        estatisticas.ocorrenciasAnteriores.put(
                combinacaoAnterior,
                estatisticas.ocorrenciasAnteriores.getOrDefault(
                        combinacaoAnterior, 0
                ) + 1
        );

        estatisticas.totalRelacoes++;
    }

    private static void imprimirEstatisticas(
            Estatisticas estatisticas) {

        System.out.println("----------------------------------------------");

        System.out.println(
                "Relações consecutivas analisadas: "
                        + estatisticas.totalRelacoes
        );

        System.out.println(
                "Combinações anteriores diferentes: "
                        + estatisticas.sequencias.size()
        );

        for (Map.Entry<String, Map<String, Integer>> entrada
                : estatisticas.sequencias.entrySet()) {

            String anterior = entrada.getKey();

            Map<String, Integer> proximas = entrada.getValue();

            int total = estatisticas.ocorrenciasAnteriores.get(anterior);

            System.out.println();
            System.out.println("COMBINAÇÃO ANTERIOR:");
            System.out.println(anterior);

            System.out.println(
                    "Quantidade de transições seguintes: " + total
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

            List<Map.Entry<String, Integer>> lista =
                    new ArrayList<>(proximas.entrySet());

            lista.sort(
                    Map.Entry.<String, Integer>comparingByValue()
                            .reversed()
                            .thenComparing(Map.Entry::getKey)
            );

            for (Map.Entry<String, Integer> proxima : lista) {

                int ocorrencias = proxima.getValue();

                double percentual =
                        (ocorrencias * 100.0) / total;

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

    private static class Transicao {

        private final String combinacao;
        private final int ano;

        private Transicao(String combinacao, int ano) {
            this.combinacao = combinacao;
            this.ano = ano;
        }
    }

    private static class Estatisticas {

        private int totalRelacoes;

        private final Map<String, Map<String, Integer>> sequencias =
                new TreeMap<>();

        private final Map<String, Integer> ocorrenciasAnteriores =
                new TreeMap<>();
    }
}