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

public class AnalisadorTransicoesHistoricas {

    public void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("Historico insuficiente para analisar transicoes.");
            return;
        }

        Map<String, Integer> frequenciaMantidos = new HashMap<>();
        Map<String, Integer> frequenciaEntradas = new HashMap<>();
        Map<String, Integer> retornosPorAtraso = new HashMap<>();
        Map<String, Integer> combinacoes = new HashMap<>();

        int totalComparacoes = 0;
        int totalEntradas = 0;
        int totalRetornosClassificados = 0;
        int primeirasOcorrencias = 0;

        for (int i = 1; i < concursos.size(); i++) {

            Concurso anterior = concursos.get(i - 1);
            Concurso atual = concursos.get(i);

            // Só compara concursos realmente consecutivos.
            if (atual.getConcurso() != anterior.getConcurso() + 1) {
                continue;
            }

            List<Integer> dezenasAnteriores = anterior.getDezenas();
            List<Integer> dezenasAtuais = atual.getDezenas();

            if (!concursoValido(dezenasAnteriores)
                    || !concursoValido(dezenasAtuais)) {
                continue;
            }

            Set<Integer> conjuntoAnterior =
                    new HashSet<>(dezenasAnteriores);

            Set<Integer> conjuntoAtual =
                    new HashSet<>(dezenasAtuais);

            int mantidos = 0;
            int entradas = 0;
            int pares = 0;

            // Guarda quantas dezenas retornaram após cada atraso
            Map<Integer, Integer> atrasosDaTransicao = new TreeMap<>();

            int semHistoricoAnterior = 0;

            for (int dezena : conjuntoAtual) {

                if (conjuntoAnterior.contains(dezena)) {

                    mantidos++;

                } else {

                    entradas++;

                    // Calcula há quantos concursos a dezena estava ausente.
                    int atraso = calcularAtrasoAntesDoRetorno(
                            concursos,
                            i,
                            dezena
                    );

                    if (atraso == -1) {

                        // A dezena ainda não havia aparecido
                        // no histórico anterior disponível.
                        semHistoricoAnterior++;

                    } else {

                        registrar(
                                retornosPorAtraso,
                                atraso + " concurso(s) de ausencia"
                        );

                        atrasosDaTransicao.put(
                                atraso,
                                atrasosDaTransicao.getOrDefault(atraso, 0) + 1
                        );

                        totalRetornosClassificados++;
                    }
                }

                if (dezena % 2 == 0) {
                    pares++;
                }
            }

            int impares = 15 - pares;

            totalEntradas += entradas;
            primeirasOcorrencias += semHistoricoAnterior;

            registrar(
                    frequenciaMantidos,
                    String.valueOf(mantidos)
            );

            registrar(
                    frequenciaEntradas,
                    String.valueOf(entradas)
            );

            // Monta o resumo dos atrasos desta transição.
            String resumoAtrasos = formatarAtrasos(
                    atrasosDaTransicao,
                    semHistoricoAnterior
            );

            String combinacao =
                    mantidos + " mantidos | "
                    + entradas + " entradas | "
                    + pares + " pares / "
                    + impares + " impares | "
                    + resumoAtrasos;

            registrar(combinacoes, combinacao);

            totalComparacoes++;
        }

        if (totalComparacoes == 0) {
            System.out.println("Nenhuma transicao consecutiva valida encontrada.");
            return;
        }

        System.out.println("\n==============================================");
        System.out.println("       ANALISE DE TRANSICOES HISTORICAS");
        System.out.println("==============================================");

        System.out.println(
                "Comparacoes validas: " + totalComparacoes
        );

        System.out.println(
                "Total de dezenas que entraram: " + totalEntradas
        );

        System.out.println(
                "Retornos com historico anterior: "
                + totalRetornosClassificados
        );

        System.out.println(
                "Primeiras ocorrencias no historico: "
                + primeirasOcorrencias
        );

        imprimirRanking(
                "QUANTIDADE DE DEZENAS MANTIDAS",
                frequenciaMantidos,
                totalComparacoes
        );

        imprimirRanking(
                "QUANTIDADE DE DEZENAS QUE ENTRARAM",
                frequenciaEntradas,
                totalComparacoes
        );

        imprimirRanking(
                "RETORNOS POR TEMPO DE AUSENCIA",
                retornosPorAtraso,
                totalRetornosClassificados
        );

        imprimirRanking(
                "COMBINACOES DE MANTIDOS, ENTRADAS, ATRASOS E PARIDADE",
                combinacoes,
                totalComparacoes
        );
    }

    private int calcularAtrasoAntesDoRetorno(
            List<Concurso> concursos,
            int indiceAtual,
            int dezena) {

        int atraso = 0;

        for (int i = indiceAtual - 1; i >= 0; i--) {

            List<Integer> dezenas = concursos.get(i).getDezenas();

            if (dezenas != null && dezenas.contains(dezena)) {
                return atraso;
            }

            atraso++;
        }

        // Não encontrou a dezena no histórico anterior disponível.
        return -1;
    }

    private String formatarAtrasos(
            Map<Integer, Integer> atrasos,
            int semHistorico) {

        List<String> partes = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entrada : atrasos.entrySet()) {

            partes.add(
                    "ausencia " + entrada.getKey()
                    + "x" + entrada.getValue()
            );
        }

        if (semHistorico > 0) {
            partes.add("sem historico x" + semHistorico);
        }

        if (partes.isEmpty()) {
            return "sem retornos";
        }

        return "[" + String.join(", ", partes) + "]";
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

    private void imprimirRanking(
            String titulo,
            Map<String, Integer> dados,
            int total) {

        System.out.println("\n----------------------------------------------");
        System.out.println(titulo);
        System.out.println("----------------------------------------------");

        if (total == 0) {
            System.out.println("Nenhum registro encontrado.");
            return;
        }

        List<Map.Entry<String, Integer>> ranking =
                new ArrayList<>(dados.entrySet());

        ranking.sort(
                Comparator.<Map.Entry<String, Integer>>comparingInt(
                        Map.Entry::getValue
                ).reversed()
                .thenComparing(Map.Entry::getKey)
        );

        System.out.printf(
                "%-75s %-12s %-12s%n",
                "COMPOSICAO",
                "OCORRENCIAS",
                "PERCENTUAL"
        );

        for (Map.Entry<String, Integer> entrada : ranking) {

            int ocorrencias = entrada.getValue();

            double percentual =
                    ocorrencias * 100.0 / total;

            System.out.printf(
                    "%-75s %-12d %.2f%%%n",
                    entrada.getKey(),
                    ocorrencias,
                    percentual
            );
        }
    }
}