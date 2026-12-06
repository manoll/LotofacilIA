package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AnalisadorCruzamentoLinhasColunas {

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

        Map<String, Map<Integer, Integer>> dezenasPorComposicao =
            new HashMap<>();

        List<String> composicoes = new ArrayList<>();

        for (Concurso concurso : ordenados) {

            String chaveLinhas = calcularChaveLinhas(concurso);

            String chaveColunas = calcularChaveColunas(concurso);

            String composicao =
                "L[" + chaveLinhas + "] C[" + chaveColunas + "]";

            composicoes.add(composicao);

            frequenciaTotal.merge(
                composicao,
                1,
                Integer::sum
            );

            int ano = concurso.getDataSorteio().getYear();

            frequenciaPorAno
                .computeIfAbsent(ano, a -> new HashMap<>())
                .merge(composicao, 1, Integer::sum);

            Map<Integer, Integer> frequenciaDezenas =
                dezenasPorComposicao.computeIfAbsent(
                    composicao,
                    c -> new HashMap<>()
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
        System.out.println("     CRUZAMENTO HISTORICO DE LINHAS E COLUNAS");
        System.out.println("==================================================");

        System.out.println(
            "Total de concursos: " + ordenados.size()
        );

        System.out.println(
            "Composicoes diferentes: " + frequenciaTotal.size()
        );

        Concurso ultimo = ordenados.get(ordenados.size() - 1);

        String composicaoAtual =
            "L[" + calcularChaveLinhas(ultimo) + "] C[" +
            calcularChaveColunas(ultimo) + "]";

        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("COMPOSICAO DO ULTIMO CONCURSO");
        System.out.println("----------------------------------------------");

        System.out.println(
            "Concurso: " + ultimo.getConcurso()
        );

        System.out.println(
            "Data: " + ultimo.getDataSorteio()
        );

        System.out.println(composicaoAtual);

        // Histórico completo.
        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("FREQUENCIA HISTORICA DAS COMPOSICOES");
        System.out.println("----------------------------------------------");

        exibirFrequencias(
            frequenciaTotal,
            ordenados.size()
        );

        // Histórico por ano.
        System.out.println();
        System.out.println("==================================================");
        System.out.println("COMPOSICOES POR ANO");
        System.out.println("==================================================");

        for (Map.Entry<Integer, Map<String, Integer>> entrada
                : frequenciaPorAno.entrySet()) {

            int ano = entrada.getKey();

            Map<String, Integer> frequencias = entrada.getValue();

            int totalAno = frequencias.values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

            System.out.println();
            System.out.println("ANO: " + ano);
            System.out.println("Concursos: " + totalAno);

            exibirFrequencias(frequencias, totalAno);
        }

        // Concursos recentes.
        System.out.println();
        System.out.println("==================================================");
        System.out.println("COMPORTAMENTO RECENTE DAS COMPOSICOES");
        System.out.println("==================================================");

        exibirRecentes(composicoes, 30);
        exibirRecentes(composicoes, 50);
        exibirRecentes(composicoes, 100);

        // Transições entre composições.
        analisarTransicoes(composicoes);

        // Dezenas por composição.
        analisarDezenas(
            frequenciaTotal,
            dezenasPorComposicao,
            composicaoAtual
        );

        System.out.println();
        System.out.println("==================================================");
        System.out.println("FIM DO CRUZAMENTO DE LINHAS E COLUNAS");
        System.out.println("==================================================");
    }

    private static String calcularChaveLinhas(Concurso concurso) {

        int[] linhas = new int[5];

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena == null || dezena < 1 || dezena > 25) {
                continue;
            }

            int linha = (dezena - 1) / 5;

            linhas[linha]++;
        }

        return linhas[0] + "-" +
               linhas[1] + "-" +
               linhas[2] + "-" +
               linhas[3] + "-" +
               linhas[4];
    }

    private static String calcularChaveColunas(Concurso concurso) {

        int[] colunas = new int[5];

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena == null || dezena < 1 || dezena > 25) {
                continue;
            }

            int coluna = (dezena - 1) % 5;

            colunas[coluna]++;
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
            "%-40s %-12s %-12s%n",
            "COMPOSICAO",
            "OCORRENCIAS",
            "PERCENTUAL"
        );

        System.out.println(
            "--------------------------------------------------------------------------"
        );

        for (Map.Entry<String, Integer> entrada : lista) {

            int quantidade = entrada.getValue();

            double percentual =
                quantidade * 100.0 / total;

            System.out.printf(
                "%-40s %-12d %7.2f%%%n",
                entrada.getKey(),
                quantidade,
                percentual
            );
        }
    }

    private static void exibirRecentes(
            List<String> composicoes,
            int quantidade) {

        int inicio = Math.max(
            0,
            composicoes.size() - quantidade
        );

        Map<String, Integer> frequencias = new HashMap<>();

        for (int i = inicio; i < composicoes.size(); i++) {

            frequencias.merge(
                composicoes.get(i),
                1,
                Integer::sum
            );
        }

        int total = composicoes.size() - inicio;

        System.out.println();
        System.out.println("----------------------------------------------");

        System.out.println(
            "ULTIMOS " + total + " CONCURSOS"
        );

        System.out.println("----------------------------------------------");

        exibirFrequencias(frequencias, total);
    }

    private static void analisarTransicoes(
            List<String> composicoes) {

        Map<String, Integer> transicoes = new HashMap<>();

        int total = 0;

        for (int i = 0; i < composicoes.size() - 1; i++) {

            String anterior = composicoes.get(i);

            String seguinte = composicoes.get(i + 1);

            String transicao = anterior + " -> " + seguinte;

            transicoes.merge(
                transicao,
                1,
                Integer::sum
            );

            total++;
        }

        System.out.println();
        System.out.println("==================================================");
        System.out.println("TRANSICOES ENTRE COMPOSICOES");
        System.out.println("==================================================");

        System.out.println(
            "Total de transicoes: " + total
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
            "%-75s %-12s %-12s%n",
            "TRANSICAO",
            "OCORRENCIAS",
            "PERCENTUAL"
        );

        System.out.println(
            "--------------------------------------------------------------------------------"
        );

        int limite = Math.min(20, lista.size());

        for (int i = 0; i < limite; i++) {

            Map.Entry<String, Integer> entrada = lista.get(i);

            double percentual =
                entrada.getValue() * 100.0 / total;

            System.out.printf(
                "%-75s %-12d %7.2f%%%n",
                entrada.getKey(),
                entrada.getValue(),
                percentual
            );
        }
    }

    private static void analisarDezenas(
            Map<String, Integer> frequenciaTotal,
            Map<String, Map<Integer, Integer>> dezenasPorComposicao,
            String composicaoAtual) {

        System.out.println();
        System.out.println("==================================================");
        System.out.println("DEZENAS POR CRUZAMENTO DE LINHAS E COLUNAS");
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

        List<String> selecionadas = new ArrayList<>();

        for (int i = 0; i < limite; i++) {

            selecionadas.add(lista.get(i).getKey());
        }

        if (!selecionadas.contains(composicaoAtual)) {
            selecionadas.add(composicaoAtual);
        }

        for (String composicao : selecionadas) {

            int totalConcursos = frequenciaTotal.get(composicao);

            Map<Integer, Integer> frequencias =
                dezenasPorComposicao.get(composicao);

            System.out.println();
            System.out.println("----------------------------------------------");

            System.out.println(composicao);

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