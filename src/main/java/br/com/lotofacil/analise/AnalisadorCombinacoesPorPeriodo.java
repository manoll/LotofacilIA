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

public class AnalisadorCombinacoesPorPeriodo {

    private static final int ULTIMAS_100 = 100;
    private static final int ULTIMAS_50 = 50;
    private static final int ULTIMAS_30 = 30;

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("Histórico insuficiente para analisar combinações.");
            return;
        }

        // Garantimos que os concursos estejam em ordem cronológica.
        List<Concurso> historico = new ArrayList<>(concursos);

        historico.sort(
                Comparator.comparingInt(Concurso::getConcurso)
        );

        System.out.println();
        System.out.println("==================================================");
        System.out.println("       ANÁLISE DE COMBINAÇÕES POR PERÍODO");
        System.out.println("==================================================");

        // 1. Histórico completo
        Estatisticas historicoCompleto = new Estatisticas();

        for (int i = 1; i < historico.size(); i++) {
            registrarTransicao(
                    historico.get(i - 1),
                    historico.get(i),
                    historicoCompleto
            );
        }

        imprimirPeriodo("HISTÓRICO COMPLETO", historicoCompleto);

        // 2. Análise separada por ano
        Map<Integer, Estatisticas> estatisticasPorAno = new TreeMap<>();

        for (int i = 1; i < historico.size(); i++) {

            Concurso anterior = historico.get(i - 1);
            Concurso atual = historico.get(i);

            int ano = obterAno(atual);

            Estatisticas estatisticas = estatisticasPorAno.computeIfAbsent(
                    ano,
                    chave -> new Estatisticas()
            );

            registrarTransicao(anterior, atual, estatisticas);
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("              ANÁLISE ANO A ANO");
        System.out.println("==================================================");

        for (Map.Entry<Integer, Estatisticas> entrada : estatisticasPorAno.entrySet()) {

            System.out.println();
            System.out.println("ANO: " + entrada.getKey());

            imprimirPeriodo(
                    "COMBINAÇÕES ENCONTRADAS",
                    entrada.getValue()
            );
        }

        // 3. Últimas 100 transições
        imprimirUltimasTransicoes(
                historico,
                ULTIMAS_100,
                "ÚLTIMAS 100 TRANSIÇÕES"
        );

        // 4. Últimas 50 transições
        imprimirUltimasTransicoes(
                historico,
                ULTIMAS_50,
                "ÚLTIMAS 50 TRANSIÇÕES"
        );

        // 5. Últimas 30 transições
        imprimirUltimasTransicoes(
                historico,
                ULTIMAS_30,
                "ÚLTIMAS 30 TRANSIÇÕES"
        );

        System.out.println();
        System.out.println("==================================================");
        System.out.println("       FIM DA ANÁLISE POR PERÍODO");
        System.out.println("==================================================");
    }

    private static void registrarTransicao(
            Concurso anterior,
            Concurso atual,
            Estatisticas estatisticas) {

        Set<Integer> dezenasAnteriores = obterDezenas(anterior);
        Set<Integer> dezenasAtuais = obterDezenas(atual);

        int mantidas = 0;
        int entradas = 0;
        int saidas = 0;

        // Dezenas que permaneceram nos dois concursos.
        for (Integer dezena : dezenasAtuais) {
            if (dezenasAnteriores.contains(dezena)) {
                mantidas++;
            } else {
                entradas++;
            }
        }

        // Dezenas que estavam no concurso anterior e saíram.
        for (Integer dezena : dezenasAnteriores) {
            if (!dezenasAtuais.contains(dezena)) {
                saidas++;
            }
        }

        String combinacao = criarChave(mantidas, entradas, saidas);

        estatisticas.totalTransicoes++;

        estatisticas.combinacoes.put(
                combinacao,
                estatisticas.combinacoes.getOrDefault(combinacao, 0) + 1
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

    private static String criarChave(
            int mantidas,
            int entradas,
            int saidas) {

        return String.format(
                "Mantidas: %02d | Entradas: %02d | Saídas: %02d",
                mantidas,
                entradas,
                saidas
        );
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

    private static void imprimirUltimasTransicoes(
            List<Concurso> historico,
            int quantidade,
            String titulo) {

        Estatisticas estatisticas = new Estatisticas();

        /*
         * Uma transição compara dois concursos.
         *
         * Para analisar 100 transições, precisamos de até
         * 101 concursos.
         */

        int inicio = Math.max(1, historico.size() - quantidade);

        for (int i = inicio; i < historico.size(); i++) {

            registrarTransicao(
                    historico.get(i - 1),
                    historico.get(i),
                    estatisticas
            );
        }

        imprimirPeriodo(titulo, estatisticas);
    }

    private static void imprimirPeriodo(
            String titulo,
            Estatisticas estatisticas) {

        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println(titulo);
        System.out.println("----------------------------------------------");

        System.out.println(
                "Total de transições analisadas: "
                        + estatisticas.totalTransicoes
        );

        if (estatisticas.combinacoes.isEmpty()) {
            System.out.println("Nenhuma combinação encontrada.");
            return;
        }

        System.out.printf(
                "%-42s %-12s %-12s%n",
                "COMBINAÇÃO",
                "OCORRÊNCIAS",
                "PERCENTUAL"
        );

        System.out.println(
                "--------------------------------------------------------------------------"
        );

        // Ordena da combinação mais frequente para a menos frequente.
        List<Map.Entry<String, Integer>> lista =
                new ArrayList<>(estatisticas.combinacoes.entrySet());

        lista.sort(
                Map.Entry.<String, Integer>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry::getKey)
        );

        for (Map.Entry<String, Integer> entrada : lista) {

            int ocorrencias = entrada.getValue();

            double percentual = estatisticas.totalTransicoes > 0
                    ? (ocorrencias * 100.0) / estatisticas.totalTransicoes
                    : 0;

            System.out.printf(
                    "%-42s %-12d %9.2f%%%n",
                    entrada.getKey(),
                    ocorrencias,
                    percentual
            );
        }

        System.out.println(
                "--------------------------------------------------------------------------"
        );

        System.out.println(
                "Combinações diferentes encontradas: "
                        + estatisticas.combinacoes.size()
        );
    }

    private static class Estatisticas {

        private int totalTransicoes;

        private final Map<String, Integer> combinacoes = new HashMap<>();
    }
}