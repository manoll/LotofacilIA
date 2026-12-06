package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class AnalisadorDetalhadoCombinacoes {

    private static final int ULTIMAS_TRANSICOES = 30;

    private static class Resumo {

        int ocorrencias;
        int ocorrenciasRecentes;

        int[] mantidas = new int[26];
        int[] entradas = new int[26];
        int[] saidas = new int[26];
        int[] ausentes = new int[26];

        int[] mantidasRecentes = new int[26];
        int[] entradasRecentes = new int[26];
        int[] saidasRecentes = new int[26];
        int[] ausentesRecentes = new int[26];

        int totalRetornos;
        int totalRetornosRecentes;

        int transicoesComRetorno;
        int transicoesRecentesComRetorno;

        Map<Integer, Integer> retornosPorAtraso = new TreeMap<>();
        Map<Integer, Integer> retornosRecentesPorAtraso = new TreeMap<>();

        Map<Integer, Map<Integer, Integer>> retornosPorDezena =
                new TreeMap<>();

        Map<Integer, Map<Integer, Integer>> retornosRecentesPorDezena =
                new TreeMap<>();

        List<Integer> concursos = new ArrayList<>();
    }

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println(
                    "Histórico insuficiente para análise detalhada."
            );
            return;
        }

        Map<String, Resumo> combinacoes = new TreeMap<>();

        int[] ultimaAparicao = new int[26];

        for (int dezena = 1; dezena <= 25; dezena++) {
            ultimaAparicao[dezena] = -1;
        }

        Set<Integer> primeirasDezenas =
                obterDezenas(concursos.get(0));

        for (int dezena : primeirasDezenas) {
            ultimaAparicao[dezena] = 0;
        }

        int totalTransicoes = concursos.size() - 1;

        int inicioRecentes = Math.max(
                1,
                concursos.size() - ULTIMAS_TRANSICOES
        );

        for (int i = 1; i < concursos.size(); i++) {

            Concurso anterior = concursos.get(i - 1);
            Concurso atual = concursos.get(i);

            Set<Integer> dezenasAnteriores =
                    obterDezenas(anterior);

            Set<Integer> dezenasAtuais =
                    obterDezenas(atual);

            int quantidadeMantidas = 0;
            int quantidadeEntradas = 0;
            int quantidadeSaidas = 0;

            for (int dezena = 1; dezena <= 25; dezena++) {

                boolean estavaAntes =
                        dezenasAnteriores.contains(dezena);

                boolean estaAgora =
                        dezenasAtuais.contains(dezena);

                if (estavaAntes && estaAgora) {
                    quantidadeMantidas++;

                } else if (!estavaAntes && estaAgora) {
                    quantidadeEntradas++;

                } else if (estavaAntes && !estaAgora) {
                    quantidadeSaidas++;
                }
            }

            String chave = String.format(
                    "Mantidas: %02d | Entradas: %02d | Saídas: %02d",
                    quantidadeMantidas,
                    quantidadeEntradas,
                    quantidadeSaidas
            );

            Resumo resumo = combinacoes.computeIfAbsent(
                    chave,
                    k -> new Resumo()
            );

            resumo.ocorrencias++;

            boolean recente = i >= inicioRecentes;

            if (recente) {
                resumo.ocorrenciasRecentes++;
            }

            resumo.concursos.add(atual.getConcurso());

            boolean houveRetorno = false;

            for (int dezena = 1; dezena <= 25; dezena++) {

                boolean estavaAntes =
                        dezenasAnteriores.contains(dezena);

                boolean estaAgora =
                        dezenasAtuais.contains(dezena);

                if (estavaAntes && estaAgora) {

                    resumo.mantidas[dezena]++;

                    if (recente) {
                        resumo.mantidasRecentes[dezena]++;
                    }

                } else if (!estavaAntes && estaAgora) {

                    resumo.entradas[dezena]++;

                    if (recente) {
                        resumo.entradasRecentes[dezena]++;
                    }

                    // Verifica se a dezena está retornando
                    if (ultimaAparicao[dezena] >= 0) {

                        int atraso = i
                                - ultimaAparicao[dezena]
                                - 1;

                        if (atraso > 0) {

                            houveRetorno = true;
                            resumo.totalRetornos++;

                            incrementar(
                                    resumo.retornosPorAtraso,
                                    atraso
                            );

                            incrementarRetornoPorDezena(
                                    resumo.retornosPorDezena,
                                    dezena,
                                    atraso
                            );

                            if (recente) {

                                resumo.totalRetornosRecentes++;

                                incrementar(
                                        resumo.retornosRecentesPorAtraso,
                                        atraso
                                );

                                incrementarRetornoPorDezena(
                                        resumo.retornosRecentesPorDezena,
                                        dezena,
                                        atraso
                                );
                            }
                        }
                    }

                } else if (estavaAntes) {

                    resumo.saidas[dezena]++;

                    if (recente) {
                        resumo.saidasRecentes[dezena]++;
                    }

                } else {

                    resumo.ausentes[dezena]++;

                    if (recente) {
                        resumo.ausentesRecentes[dezena]++;
                    }
                }
            }

            if (houveRetorno) {

                resumo.transicoesComRetorno++;

                if (recente) {
                    resumo.transicoesRecentesComRetorno++;
                }
            }

            // Atualiza a última aparição das dezenas sorteadas
            for (int dezena : dezenasAtuais) {
                ultimaAparicao[dezena] = i;
            }
        }

        imprimirResultado(
                combinacoes,
                totalTransicoes,
                inicioRecentes,
                concursos.size()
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

    private static void incrementar(
            Map<Integer, Integer> mapa,
            int chave) {

        mapa.put(
                chave,
                mapa.getOrDefault(chave, 0) + 1
        );
    }

    private static void incrementarRetornoPorDezena(
            Map<Integer, Map<Integer, Integer>> mapa,
            int dezena,
            int atraso) {

        Map<Integer, Integer> atrasos =
                mapa.computeIfAbsent(
                        dezena,
                        k -> new TreeMap<>()
                );

        incrementar(atrasos, atraso);
    }

    private static void imprimirResultado(
            Map<String, Resumo> combinacoes,
            int totalTransicoes,
            int inicioRecentes,
            int totalConcursos) {

        int totalRecentes = totalConcursos - inicioRecentes;

        System.out.println();
        System.out.println("======================================================");
        System.out.println("       ANÁLISE DETALHADA DAS COMBINAÇÕES");
        System.out.println("======================================================");

        System.out.println(
                "Transições históricas: " + totalTransicoes
        );

        System.out.println(
                "Últimas transições: " + totalRecentes
        );

        System.out.println(
                "Combinações diferentes: " + combinacoes.size()
        );

        for (Map.Entry<String, Resumo> entrada
                : combinacoes.entrySet()) {

            String chave = entrada.getKey();
            Resumo resumo = entrada.getValue();

            double percentualHistorico =
                    resumo.ocorrencias * 100.0 / totalTransicoes;

            double percentualRecente = totalRecentes > 0
                    ? resumo.ocorrenciasRecentes * 100.0 / totalRecentes
                    : 0;

            System.out.println();
            System.out.println("======================================================");
            System.out.println(chave);
            System.out.println("======================================================");

            System.out.printf(
                    "Ocorrências históricas: %d | %.2f%%%n",
                    resumo.ocorrencias,
                    percentualHistorico
            );

            System.out.printf(
                    "Últimas transições: %d | %.2f%%%n",
                    resumo.ocorrenciasRecentes,
                    percentualRecente
            );

            System.out.println();
            System.out.println("CONCURSOS EM QUE OCORREU:");
            System.out.println(resumo.concursos);

            System.out.println();
            System.out.println("COMPORTAMENTO HISTÓRICO:");

            imprimirDezenas("MANTIDAS", resumo.mantidas,
                    resumo.ocorrencias);

            imprimirDezenas("ENTRADAS", resumo.entradas,
                    resumo.ocorrencias);

            imprimirDezenas("SAÍDAS", resumo.saidas,
                    resumo.ocorrencias);

            imprimirDezenas("AUSENTES", resumo.ausentes,
                    resumo.ocorrencias);

            System.out.println();
            System.out.println("COMPORTAMENTO NAS ÚLTIMAS TRANSIÇÕES:");

            imprimirDezenas("MANTIDAS", resumo.mantidasRecentes,
                    resumo.ocorrenciasRecentes);

            imprimirDezenas("ENTRADAS", resumo.entradasRecentes,
                    resumo.ocorrenciasRecentes);

            imprimirDezenas("SAÍDAS", resumo.saidasRecentes,
                    resumo.ocorrenciasRecentes);

            imprimirDezenas("AUSENTES", resumo.ausentesRecentes,
                    resumo.ocorrenciasRecentes);

            System.out.println();
            System.out.println("RETORNOS NO HISTÓRICO COMPLETO:");

            imprimirRetornos(
                    resumo.retornosPorAtraso,
                    resumo.retornosPorDezena
            );

            System.out.println();
            System.out.println("RETORNOS NAS ÚLTIMAS TRANSIÇÕES:");

            imprimirRetornos(
                    resumo.retornosRecentesPorAtraso,
                    resumo.retornosRecentesPorDezena
            );

            System.out.println();
            System.out.println(
                    "Transições históricas com retorno: "
                            + resumo.transicoesComRetorno
            );

            System.out.println(
                    "Total histórico de dezenas que retornaram: "
                            + resumo.totalRetornos
            );

            System.out.println(
                    "Transições recentes com retorno: "
                            + resumo.transicoesRecentesComRetorno
            );

            System.out.println(
                    "Total recente de dezenas que retornaram: "
                            + resumo.totalRetornosRecentes
            );
        }

        System.out.println();
        System.out.println("======================================================");
        System.out.println("       FIM DA ANÁLISE DETALHADA");
        System.out.println("======================================================");
    }

    private static void imprimirRetornos(
            Map<Integer, Integer> retornosPorAtraso,
            Map<Integer, Map<Integer, Integer>> retornosPorDezena) {

        if (retornosPorAtraso.isEmpty()) {
            System.out.println("Nenhum retorno registrado.");
            return;
        }

        System.out.println("RETORNOS POR ATRASO:");

        for (Map.Entry<Integer, Integer> retorno
                : retornosPorAtraso.entrySet()) {

            System.out.printf(
                    "Após %d concurso(s): %d retorno(s)%n",
                    retorno.getKey(),
                    retorno.getValue()
            );
        }

        System.out.println();
        System.out.println("RETORNOS POR DEZENA:");

        for (Map.Entry<Integer, Map<Integer, Integer>> dezena
                : retornosPorDezena.entrySet()) {

            System.out.printf(
                    "Dezena %02d: ",
                    dezena.getKey()
            );

            for (Map.Entry<Integer, Integer> atraso
                    : dezena.getValue().entrySet()) {

                System.out.printf(
                        "%d concurso(s) ausente: %d retorno(s) | ",
                        atraso.getKey(),
                        atraso.getValue()
                );
            }

            System.out.println();
        }
    }

    private static void imprimirDezenas(
            String titulo,
            int[] ocorrencias,
            int total) {

        System.out.println();
        System.out.println(titulo);

        boolean encontrou = false;

        for (int dezena = 1; dezena <= 25; dezena++) {

            if (ocorrencias[dezena] > 0) {

                encontrou = true;

                double percentual = total > 0
                        ? ocorrencias[dezena] * 100.0 / total
                        : 0;

                System.out.printf(
                        "Dezena %02d: %4d ocorrência(s) | %6.2f%%%n",
                        dezena,
                        ocorrencias[dezena],
                        percentual
                );
            }
        }

        if (!encontrou) {
            System.out.println("Nenhuma ocorrência.");
        }
    }
}