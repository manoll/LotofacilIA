package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
//import java.util.TreeMap;

public class AnalisadorCruzamentoHistorico {

    // Representa o conjunto de características de uma transição.
    private record Padrao(
            int mantidas,
            int entradas,
            int pares,
            int impares,
            String linhas,
            String colunas,
            int soma,
            int retornosLongos
    ) {}

    public static void analisar(List<Concurso> concursos) {

        System.out.println("\n==============================================");
        System.out.println("       CRUZAMENTO DE PADROES HISTORICOS");
        System.out.println("==============================================");

        if (concursos == null || concursos.size() < 2) {
            System.out.println("Historico insuficiente.");
            return;
        }

        Map<Padrao, Integer> frequencias = new HashMap<>();

        int totalTransicoes = 0;
        //int transicoesValidas = 0;

        for (int i = 1; i < concursos.size(); i++) {

            Concurso anterior = concursos.get(i - 1);
            Concurso atual = concursos.get(i);

            // Somente concursos realmente consecutivos.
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

            // Identifica as dezenas mantidas.
            Set<Integer> mantidas = new HashSet<>(conjuntoAnterior);
            mantidas.retainAll(conjuntoAtual);

            // Identifica as dezenas que entraram.
            Set<Integer> entradas = new HashSet<>(conjuntoAtual);
            entradas.removeAll(conjuntoAnterior);

            int pares = 0;
            int impares = 0;
            int soma = 0;

            int[] linhas = new int[5];
            int[] colunas = new int[5];

            for (int dezena : dezenasAtuais) {

                soma += dezena;

                if (dezena % 2 == 0) {
                    pares++;
                } else {
                    impares++;
                }

                int linha = (dezena - 1) / 5;
                int coluna = (dezena - 1) % 5;

                linhas[linha]++;
                colunas[coluna]++;
            }

            // Conta retornos após pelo menos 5 concursos ausentes.
            int retornosLongos = 0;

            for (int dezena : entradas) {

                int atraso = calcularAtraso(
                        concursos,
                        i - 1,
                        dezena
                );

                if (atraso >= 5) {
                    retornosLongos++;
                }
            }

            String distribuicaoLinhas = Arrays.toString(linhas);
            String distribuicaoColunas = Arrays.toString(colunas);

            Padrao padrao = new Padrao(
                    mantidas.size(),
                    entradas.size(),
                    pares,
                    impares,
                    distribuicaoLinhas,
                    distribuicaoColunas,
                    soma,
                    retornosLongos
            );

            frequencias.merge(padrao, 1, Integer::sum);

            totalTransicoes++;
            //transicoesValidas++;
        }

        if (totalTransicoes == 0) {
            System.out.println("Nenhuma transicao valida encontrada.");
            return;
        }

        System.out.println("\nTotal de transicoes analisadas: "
                + totalTransicoes);

        System.out.println("Combinacoes historicas diferentes: "
                + frequencias.size());

        System.out.println("\n==============================================");
        System.out.println("       PADROES ENCONTRADOS NO HISTORICO");
        System.out.println("==============================================");

        List<Map.Entry<Padrao, Integer>> ranking =
                new ArrayList<>(frequencias.entrySet());

        ranking.sort(
                Comparator.<Map.Entry<Padrao, Integer>>
                        comparingInt(Map.Entry::getValue)
                        .reversed()
        );

        for (Map.Entry<Padrao, Integer> entrada : ranking) {

            Padrao p = entrada.getKey();

            int ocorrencias = entrada.getValue();

            double percentual =
                    ocorrencias * 100.0 / totalTransicoes;

            System.out.println("\n----------------------------------------------");

            System.out.printf("Ocorrencias: %d (%.2f%%)%n",
                    ocorrencias, percentual);

            System.out.println("Dezenas mantidas: " + p.mantidas());
            System.out.println("Dezenas que entraram: " + p.entradas());

            System.out.println("Pares: " + p.pares());
            System.out.println("Impares: " + p.impares());

            System.out.println("Linhas: " + p.linhas());
            System.out.println("Colunas: " + p.colunas());

            System.out.println("Soma: " + p.soma());

            System.out.println("Retornos com atraso de 5 ou mais: "
                    + p.retornosLongos());
        }

        System.out.println("\n==============================================");
        System.out.println("FIM DO CRUZAMENTO HISTORICO");
        System.out.println("==============================================");
    }

    private static int calcularAtraso(
            List<Concurso> concursos,
            int indiceAnterior,
            int dezena) {

        int atraso = 0;

        for (int i = indiceAnterior; i >= 0; i--) {

            Concurso concurso = concursos.get(i);

            // Não permite atravessar lacunas no histórico.
            if (i < indiceAnterior) {

                Concurso proximo = concursos.get(i + 1);

                if (proximo.getConcurso()
                        != concurso.getConcurso() + 1) {
                    return -1;
                }
            }

            if (concurso.getDezenas().contains(dezena)) {
                return atraso;
            }

            atraso++;
        }

        // Não foi possível localizar a ocorrência anterior.
        return -1;
    }

    private static boolean concursoValido(List<Integer> dezenas) {

        if (dezenas == null || dezenas.size() != 15) {
            return false;
        }

        Set<Integer> distintas = new HashSet<>(dezenas);

        if (distintas.size() != 15) {
            return false;
        }

        for (int dezena : dezenas) {

            if (dezena < 1 || dezena > 25) {
                return false;
            }
        }

        return true;
    }
}