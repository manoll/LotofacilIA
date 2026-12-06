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

public class AnalisadorCombinacoesComportamento {

    private static final int ULTIMAS_TRANSICOES = 30;

    private static class Resumo {

        int ocorrencias;
        int ocorrenciasRecentes;

        // Quantidade de dezenas que retornaram após cada atraso.
        Map<Integer, Integer> retornosPorAtraso = new TreeMap<>();

        // Quantas transições tiveram pelo menos um retorno naquele atraso.
        Map<Integer, Integer> transicoesComRetorno = new TreeMap<>();
    }

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("Histórico insuficiente para análise.");
            return;
        }

        Map<String, Resumo> combinacoes = new HashMap<>();

        int[] ultimoIndiceAparicao = new int[26];

        for (int i = 0; i <= 25; i++) {
            ultimoIndiceAparicao[i] = -1;
        }

        int totalTransicoes = 0;

        int inicioRecentes = Math.max(
                1,
                concursos.size() - ULTIMAS_TRANSICOES
        );

        int transicoesRecentes = 0;

        // Inicializa a última aparição com o primeiro concurso.
        Set<Integer> primeiroResultado =
                obterDezenas(concursos.get(0));

        for (int dezena : primeiroResultado) {
            ultimoIndiceAparicao[dezena] = 0;
        }

        // Percorre os concursos em ordem cronológica.
        for (int i = 1; i < concursos.size(); i++) {

            Set<Integer> anteriores =
                    obterDezenas(concursos.get(i - 1));

            Set<Integer> atuais =
                    obterDezenas(concursos.get(i));

            int mantidas = 0;
            int entradas = 0;
            int saidas = 0;

            // Identifica mantidas, entradas e saídas.
            for (int dezena : atuais) {

                if (anteriores.contains(dezena)) {
                    mantidas++;
                } else {
                    entradas++;
                }
            }

            for (int dezena : anteriores) {

                if (!atuais.contains(dezena)) {
                    saidas++;
                }
            }

            // Identifica a composição desta transição.
            String chave = String.format(
                    "Mantidas: %02d | Entradas: %02d | Saídas: %02d",
                    mantidas,
                    entradas,
                    saidas
            );

            Resumo resumo = combinacoes.computeIfAbsent(
                    chave,
                    k -> new Resumo()
            );

            resumo.ocorrencias++;

            boolean recente = i >= inicioRecentes;

            if (recente) {
                resumo.ocorrenciasRecentes++;
                transicoesRecentes++;
            }

            totalTransicoes++;

            // Identifica retornos após períodos de ausência.
            Map<Integer, Integer> retornosNestaTransicao =
                    new TreeMap<>();

            for (int dezena : atuais) {

                // A dezena entrou neste concurso.
                if (!anteriores.contains(dezena)) {

                    int ultimaAparicao =
                            ultimoIndiceAparicao[dezena];

                    if (ultimaAparicao >= 0) {

                        int atraso = i - ultimaAparicao - 1;

                        if (atraso >= 1) {

                            retornosNestaTransicao.put(
                                    atraso,
                                    retornosNestaTransicao.getOrDefault(
                                            atraso, 0
                                    ) + 1
                            );
                        }
                    }
                }
            }

            // Registra os retornos associados à composição.
            for (Map.Entry<Integer, Integer> retorno
                    : retornosNestaTransicao.entrySet()) {

                int atraso = retorno.getKey();
                int quantidade = retorno.getValue();

                resumo.retornosPorAtraso.put(
                        atraso,
                        resumo.retornosPorAtraso.getOrDefault(
                                atraso, 0
                        ) + quantidade
                );

                resumo.transicoesComRetorno.put(
                        atraso,
                        resumo.transicoesComRetorno.getOrDefault(
                                atraso, 0
                        ) + 1
                );
            }

            // Atualiza a última aparição de cada dezena sorteada.
            for (int dezena : atuais) {
                ultimoIndiceAparicao[dezena] = i;
            }
        }

        imprimirResultado(
                combinacoes,
                totalTransicoes,
                transicoesRecentes
        );
    }

    private static Set<Integer> obterDezenas(Concurso concurso) {

        Set<Integer> dezenas = new HashSet<>();

        if (concurso.getDezenas() == null) {
            return dezenas;
        }

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena != null && dezena >= 1 && dezena <= 25) {
                dezenas.add(dezena);
            }
        }

        return dezenas;
    }

    private static void imprimirResultado(
            Map<String, Resumo> combinacoes,
            int totalTransicoes,
            int transicoesRecentes) {

        System.out.println();
        System.out.println("======================================================");
        System.out.println("       COMBINAÇÕES DE COMPORTAMENTO HISTÓRICO");
        System.out.println("======================================================");

        System.out.println(
                "Total de transições analisadas: " + totalTransicoes
        );

        System.out.println(
                "Transições recentes analisadas: " + transicoesRecentes
        );

        System.out.println(
                "Combinações diferentes encontradas: " + combinacoes.size()
        );

        // Ordena as combinações da mais frequente para a menos frequente.
        List<Map.Entry<String, Resumo>> lista =
                new ArrayList<>(combinacoes.entrySet());

        lista.sort(
                Comparator.comparingInt(
                        (Map.Entry<String, Resumo> e) ->
                                e.getValue().ocorrencias
                ).reversed()
        );

        int posicao = 1;

        for (Map.Entry<String, Resumo> entrada : lista) {

            String chave = entrada.getKey();
            Resumo resumo = entrada.getValue();

            double percentual =
                    resumo.ocorrencias * 100.0 / totalTransicoes;

            double percentualRecente = transicoesRecentes > 0
                    ? resumo.ocorrenciasRecentes * 100.0
                            / transicoesRecentes
                    : 0;

            System.out.println();
            System.out.println("----------------------------------------------");

            System.out.println("COMBINAÇÃO " + posicao);

            System.out.println(chave);

            System.out.printf(
                    "Histórico: %d ocorrência(s) | %.2f%%%n",
                    resumo.ocorrencias,
                    percentual
            );

            System.out.printf(
                    "Últimas transições: %d ocorrência(s) | %.2f%%%n",
                    resumo.ocorrenciasRecentes,
                    percentualRecente
            );

            System.out.println("RETORNOS ASSOCIADOS:");

            if (resumo.retornosPorAtraso.isEmpty()) {

                System.out.println(
                        "Nenhum retorno após ausência registrado."
                );

            } else {

                for (Map.Entry<Integer, Integer> retorno
                        : resumo.retornosPorAtraso.entrySet()) {

                    int atraso = retorno.getKey();
                    int quantidade = retorno.getValue();

                    int transicoesComRetorno =
                            resumo.transicoesComRetorno.get(atraso);

                    System.out.printf(
                            "Após %d concurso(s): %d dezena(s) retornaram"
                                    + " em %d transição(ões)%n",
                            atraso,
                            quantidade,
                            transicoesComRetorno
                    );
                }
            }

            posicao++;
        }

        System.out.println();
        System.out.println("======================================================");
        System.out.println("       FIM DA ANÁLISE DE COMBINAÇÕES");
        System.out.println("======================================================");
    }
}
