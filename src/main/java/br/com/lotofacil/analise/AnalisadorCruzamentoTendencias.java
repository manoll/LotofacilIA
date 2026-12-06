package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.HashSet;

public class AnalisadorCruzamentoTendencias {

    private static final int ULTIMAS_TRANSICOES = 30;

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("Histórico insuficiente para análise.");
            return;
        }

        int[] mantidas = new int[26];
        int[] entradas = new int[26];
        int[] saidas = new int[26];
        int[] ausentes = new int[26];

        int[] mantidasRecentes = new int[26];
        int[] entradasRecentes = new int[26];
        int[] saidasRecentes = new int[26];
        int[] ausentesRecentes = new int[26];

        List<Map<Integer, Integer>> retornosPorAtraso =
                new ArrayList<>();

        for (int i = 0; i <= 25; i++) {
            retornosPorAtraso.add(new TreeMap<>());
        }

        boolean[] jaApareceu = new boolean[26];
        int[] atrasoAtual = new int[26];

        int totalTransicoes = concursos.size() - 1;

        int inicioRecentes = Math.max(
                1,
                concursos.size() - ULTIMAS_TRANSICOES
        );

        // Percorre todo o histórico
        for (int i = 0; i < concursos.size(); i++) {

            Concurso atual = concursos.get(i);

            if (atual.getDezenas() == null) {
                continue;
            }

            Set<Integer> dezenasAtuais =
                    new HashSet<>(atual.getDezenas());

            // Análise de retornos após ausência
            for (int dezena = 1; dezena <= 25; dezena++) {

                if (dezenasAtuais.contains(dezena)) {

                    if (jaApareceu[dezena]
                            && atrasoAtual[dezena] > 0) {

                        int atraso = atrasoAtual[dezena];

                        Map<Integer, Integer> mapa =
                                retornosPorAtraso.get(dezena);

                        mapa.put(
                                atraso,
                                mapa.getOrDefault(atraso, 0) + 1
                        );
                    }

                    jaApareceu[dezena] = true;
                    atrasoAtual[dezena] = 0;

                } else if (jaApareceu[dezena]) {

                    atrasoAtual[dezena]++;
                }
            }

            // A primeira ocorrência não possui concurso anterior
            if (i == 0) {
                continue;
            }

            Concurso anterior = concursos.get(i - 1);

            if (anterior.getDezenas() == null) {
                continue;
            }

            Set<Integer> dezenasAnteriores =
                    new HashSet<>(anterior.getDezenas());

            boolean transicaoRecente =
                    i >= inicioRecentes;

            for (int dezena = 1; dezena <= 25; dezena++) {

                boolean estavaAntes =
                        dezenasAnteriores.contains(dezena);

                boolean estaAgora =
                        dezenasAtuais.contains(dezena);

                if (estavaAntes && estaAgora) {

                    mantidas[dezena]++;

                    if (transicaoRecente) {
                        mantidasRecentes[dezena]++;
                    }

                } else if (!estavaAntes && estaAgora) {

                    entradas[dezena]++;

                    if (transicaoRecente) {
                        entradasRecentes[dezena]++;
                    }

                } else if (estavaAntes && !estaAgora) {

                    saidas[dezena]++;

                    if (transicaoRecente) {
                        saidasRecentes[dezena]++;
                    }

                } else {

                    ausentes[dezena]++;

                    if (transicaoRecente) {
                        ausentesRecentes[dezena]++;
                    }
                }
            }
        }

        imprimirResultado(
                concursos,
                totalTransicoes,
                inicioRecentes,
                mantidas,
                entradas,
                saidas,
                ausentes,
                mantidasRecentes,
                entradasRecentes,
                saidasRecentes,
                ausentesRecentes,
                retornosPorAtraso
        );
    }

    private static void imprimirResultado(
            List<Concurso> concursos,
            int totalTransicoes,
            int inicioRecentes,
            int[] mantidas,
            int[] entradas,
            int[] saidas,
            int[] ausentes,
            int[] mantidasRecentes,
            int[] entradasRecentes,
            int[] saidasRecentes,
            int[] ausentesRecentes,
            List<Map<Integer, Integer>> retornosPorAtraso) {

        System.out.println();
        System.out.println("================================================");
        System.out.println("       CRUZAMENTO DAS TENDÊNCIAS HISTÓRICAS");
        System.out.println("================================================");

        System.out.println(
                "Concursos analisados: " + concursos.size()
        );

        System.out.println(
                "Transições históricas: " + totalTransicoes
        );

        int transicoesRecentes =
                concursos.size() - inicioRecentes;

        System.out.println(
                "Transições recentes: " + transicoesRecentes
        );

        for (int dezena = 1; dezena <= 25; dezena++) {

            System.out.println();
            System.out.printf(
                    "DEZENA %02d%n",
                    dezena
            );

            System.out.println("----------------------------------------------");

            System.out.println("HISTÓRICO COMPLETO");

            imprimirLinha(
                    "Mantida",
                    mantidas[dezena],
                    totalTransicoes
            );

            imprimirLinha(
                    "Entrou",
                    entradas[dezena],
                    totalTransicoes
            );

            imprimirLinha(
                    "Saiu",
                    saidas[dezena],
                    totalTransicoes
            );

            imprimirLinha(
                    "Ausente",
                    ausentes[dezena],
                    totalTransicoes
            );

            System.out.println();
            System.out.println("ÚLTIMAS TRANSIÇÕES");

            imprimirLinha(
                    "Mantida",
                    mantidasRecentes[dezena],
                    transicoesRecentes
            );

            imprimirLinha(
                    "Entrou",
                    entradasRecentes[dezena],
                    transicoesRecentes
            );

            imprimirLinha(
                    "Saiu",
                    saidasRecentes[dezena],
                    transicoesRecentes
            );

            imprimirLinha(
                    "Ausente",
                    ausentesRecentes[dezena],
                    transicoesRecentes
            );

            System.out.println();
            System.out.println("RETORNOS APÓS ATRASO");

            Map<Integer, Integer> retornos =
                    retornosPorAtraso.get(dezena);

            if (retornos.isEmpty()) {

                System.out.println(
                        "Nenhum retorno após ausência registrado."
                );

            } else {

                for (Map.Entry<Integer, Integer> entrada
                        : retornos.entrySet()) {

                    System.out.printf(
                            "Após %d concurso(s) ausente: %d retorno(s)%n",
                            entrada.getKey(),
                            entrada.getValue()
                    );
                }
            }
        }

        System.out.println();
        System.out.println("================================================");
        System.out.println("        FIM DO CRUZAMENTO HISTÓRICO");
        System.out.println("================================================");
    }

    private static void imprimirLinha(
            String nome,
            int quantidade,
            int total) {

        double percentual = total > 0
                ? quantidade * 100.0 / total
                : 0;

        System.out.printf(
                "%-12s %6d ocorrências | %6.2f%%%n",
                nome,
                quantidade,
                percentual
        );
    }
}