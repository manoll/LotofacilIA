package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class AnalisadorContextoAtual {

    private static class Transicao {

        int concurso;
        int ano;
        int mantidas;
        int entradas;
        int saidas;

        Transicao(int concurso, int ano, int mantidas,
                  int entradas, int saidas) {

            this.concurso = concurso;
            this.ano = ano;
            this.mantidas = mantidas;
            this.entradas = entradas;
            this.saidas = saidas;
        }

        String composicao() {
            return mantidas + "|" + entradas + "|" + saidas;
        }
    }

    public static void analisar(List<Concurso> concursos) {

        System.out.println("\n");
        System.out.println("==============================================");
        System.out.println("       ANÁLISE DO CONTEXTO DA COMPOSIÇÃO ATUAL");
        System.out.println("==============================================");

        if (concursos == null || concursos.size() < 3) {
            System.out.println("Histórico insuficiente para esta análise.");
            return;
        }

        List<Transicao> transicoes = construirTransicoes(concursos);

        if (transicoes.size() < 2) {
            System.out.println("Não existem transições suficientes.");
            return;
        }

        Transicao atual = transicoes.get(transicoes.size() - 1);

        System.out.println("\nÚLTIMA TRANSIÇÃO DO HISTÓRICO");
        System.out.println("----------------------------------------------");
        System.out.println("Concurso: " + atual.concurso);
        System.out.println("Composição atual:");
        exibirComposicao(atual);

        System.out.println("\n");
        System.out.println("==============================================");
        System.out.println("COMPORTAMENTO HISTÓRICO DA MESMA COMPOSIÇÃO");
        System.out.println("==============================================");

        analisarJanela(
                transicoes,
                atual,
                0,
                transicoes.size(),
                "HISTÓRICO COMPLETO"
        );

        analisarJanela(
                transicoes,
                atual,
                Math.max(0, transicoes.size() - 100),
                transicoes.size(),
                "ÚLTIMAS 100 TRANSIÇÕES"
        );

        analisarJanela(
                transicoes,
                atual,
                Math.max(0, transicoes.size() - 50),
                transicoes.size(),
                "ÚLTIMAS 50 TRANSIÇÕES"
        );

        analisarJanela(
                transicoes,
                atual,
                Math.max(0, transicoes.size() - 30),
                transicoes.size(),
                "ÚLTIMAS 30 TRANSIÇÕES"
        );

        analisarPorAno(transicoes, atual);

        System.out.println("\n==============================================");
        System.out.println("FIM DA ANÁLISE DO CONTEXTO ATUAL");
        System.out.println("==============================================");
    }

    private static List<Transicao> construirTransicoes(
            List<Concurso> concursos) {

        List<Transicao> transicoes = new ArrayList<>();

        for (int i = 1; i < concursos.size(); i++) {

            Concurso anterior = concursos.get(i - 1);
            Concurso atual = concursos.get(i);

            Set<Integer> dezenasAnteriores =
                    new HashSet<>(anterior.getDezenas());

            Set<Integer> dezenasAtuais =
                    new HashSet<>(atual.getDezenas());

            int mantidas = 0;

            for (Integer dezena : dezenasAtuais) {

                if (dezenasAnteriores.contains(dezena)) {
                    mantidas++;
                }
            }

            int entradas = 15 - mantidas;
            int saidas = 15 - mantidas;

            int ano = Integer.parseInt(
                    atual.getDataSorteio().toString().substring(0, 4)
            );

            transicoes.add(
                    new Transicao(
                            atual.getConcurso(),
                            ano,
                            mantidas,
                            entradas,
                            saidas
                    )
            );
        }

        return transicoes;
    }

    private static void analisarJanela(
            List<Transicao> transicoes,
            Transicao atual,
            int inicio,
            int fim,
            String titulo) {

        System.out.println("\n");
        System.out.println("----------------------------------------------");
        System.out.println(titulo);
        System.out.println("----------------------------------------------");

        Map<String, Integer> ocorrencias = new TreeMap<>();

        int totalOcorrencias = 0;

        /*
         * A última transição não pode entrar como ocorrência
         * com sucessor, pois ainda não conhecemos sua próxima
         * transição.
         *
         * Por isso, percorremos somente até fim - 2.
         */
        for (int i = inicio; i < fim - 1; i++) {

            Transicao anterior = transicoes.get(i);
            Transicao seguinte = transicoes.get(i + 1);

            if (anterior.composicao().equals(atual.composicao())) {

                String composicaoSeguinte = seguinte.composicao();

                ocorrencias.put(
                        composicaoSeguinte,
                        ocorrencias.getOrDefault(composicaoSeguinte, 0) + 1
                );

                totalOcorrencias++;
            }
        }

        System.out.println("Composição procurada: "
                + formatarComposicao(atual));

        System.out.println("Ocorrências com sucessor conhecido: "
                + totalOcorrencias);

        if (totalOcorrencias == 0) {
            System.out.println(
                    "Não foram encontradas ocorrências anteriores "
                    + "com sucessor conhecido nesta janela."
            );
            return;
        }

        System.out.println("\nCOMPOSIÇÕES QUE VIERAM DEPOIS");
        System.out.printf("%-35s %-15s %-15s%n",
                "PRÓXIMA COMPOSIÇÃO",
                "OCORRÊNCIAS",
                "PERCENTUAL");

        System.out.println(
                "----------------------------------------------------------------"
        );

        List<Map.Entry<String, Integer>> ordenadas =
                new ArrayList<>(ocorrencias.entrySet());

        ordenadas.sort((a, b) ->
                Integer.compare(b.getValue(), a.getValue())
        );

        for (Map.Entry<String, Integer> entrada : ordenadas) {

            double percentual =
                    entrada.getValue() * 100.0 / totalOcorrencias;

            System.out.printf(
                    "%-35s %-15d %10.2f%%%n",
                    formatarComposicao(entrada.getKey()),
                    entrada.getValue(),
                    percentual
            );
        }
    }

    private static void analisarPorAno(
            List<Transicao> transicoes,
            Transicao atual) {

        System.out.println("\n");
        System.out.println("==============================================");
        System.out.println("COMPORTAMENTO SEPARADO POR ANO");
        System.out.println("==============================================");

        Map<Integer, Map<String, Integer>> resultados =
                new LinkedHashMap<>();

        Map<Integer, Integer> totais = new LinkedHashMap<>();

        for (int i = 0; i < transicoes.size() - 1; i++) {

            Transicao anterior = transicoes.get(i);
            Transicao seguinte = transicoes.get(i + 1);

            if (!anterior.composicao().equals(atual.composicao())) {
                continue;
            }

            int ano = seguinte.ano;

            resultados.putIfAbsent(ano, new TreeMap<>());
            totais.put(ano, totais.getOrDefault(ano, 0) + 1);

            Map<String, Integer> mapaAno = resultados.get(ano);

            String composicaoSeguinte = seguinte.composicao();

            mapaAno.put(
                    composicaoSeguinte,
                    mapaAno.getOrDefault(composicaoSeguinte, 0) + 1
            );
        }

        if (resultados.isEmpty()) {
            System.out.println(
                    "Nenhuma ocorrência anterior com sucessor conhecido."
            );
            return;
        }

        for (Integer ano : resultados.keySet()) {

            int total = totais.get(ano);

            System.out.println("\nANO: " + ano);
            System.out.println("Ocorrências encontradas: " + total);

            System.out.printf(
                    "%-35s %-15s %-15s%n",
                    "PRÓXIMA COMPOSIÇÃO",
                    "OCORRÊNCIAS",
                    "PERCENTUAL"
            );

            System.out.println(
                    "----------------------------------------------------------------"
            );

            List<Map.Entry<String, Integer>> ordenadas =
                    new ArrayList<>(resultados.get(ano).entrySet());

            ordenadas.sort((a, b) ->
                    Integer.compare(b.getValue(), a.getValue())
            );

            for (Map.Entry<String, Integer> entrada : ordenadas) {

                double percentual =
                        entrada.getValue() * 100.0 / total;

                System.out.printf(
                        "%-35s %-15d %10.2f%%%n",
                        formatarComposicao(entrada.getKey()),
                        entrada.getValue(),
                        percentual
                );
            }
        }
    }

    private static void exibirComposicao(Transicao transicao) {

        System.out.println("Mantidas: " + transicao.mantidas);
        System.out.println("Entradas: " + transicao.entradas);
        System.out.println("Saídas: " + transicao.saidas);
    }

    private static String formatarComposicao(Transicao transicao) {

        return "Mantidas: " + transicao.mantidas
                + " | Entradas: " + transicao.entradas
                + " | Saídas: " + transicao.saidas;
    }

    private static String formatarComposicao(String composicao) {

        String[] partes = composicao.split("\\|");

        return "Mantidas: " + partes[0]
                + " | Entradas: " + partes[1]
                + " | Saídas: " + partes[2];
    }
}