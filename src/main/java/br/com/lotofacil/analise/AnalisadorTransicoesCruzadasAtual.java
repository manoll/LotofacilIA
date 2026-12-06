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

public class AnalisadorTransicoesCruzadasAtual {

    private static final int TOTAL_DEZENAS = 25;

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("Historico insuficiente para analisar transicoes.");
            return;
        }

        List<Concurso> ordenados = new ArrayList<>(concursos);

        ordenados.sort(
            Comparator.comparingInt(Concurso::getConcurso)
        );

        List<String> composicoes = new ArrayList<>();

        for (Concurso concurso : ordenados) {
            composicoes.add(calcularComposicao(concurso));
        }

        Concurso ultimo = ordenados.get(ordenados.size() - 1);

        String composicaoAtual =
            composicoes.get(composicoes.size() - 1);

        Set<Integer> dezenasAtuais =
            new HashSet<>(ultimo.getDezenas());

        // Composicoes seguintes encontradas no historico.
        Map<String, Integer> frequenciaSucessoras =
            new HashMap<>();

        // Comportamento individual das dezenas.
        int[][] comportamento = new int[TOTAL_DEZENAS + 1][3];

        // Comportamento das transicoes por ano.
        Map<Integer, Map<String, Integer>> frequenciaPorAno =
            new TreeMap<>();

        int totalTransicoes = 0;

        /*
         * Procura no historico todas as ocorrencias da
         * composicao do ultimo concurso.
         *
         * O ultimo concurso e excluido porque ainda nao
         * possui um sucessor conhecido.
         */
        for (int i = 0; i < ordenados.size() - 1; i++) {

            String composicaoHistorica = composicoes.get(i);

            if (!composicaoHistorica.equals(composicaoAtual)) {
                continue;
            }

            Concurso anterior = ordenados.get(i);

            Concurso seguinte = ordenados.get(i + 1);

            String composicaoSeguinte = composicoes.get(i + 1);

            frequenciaSucessoras.merge(
                composicaoSeguinte,
                1,
                Integer::sum
            );

            int ano = seguinte.getDataSorteio().getYear();

            frequenciaPorAno
                .computeIfAbsent(ano, a -> new HashMap<>())
                .merge(composicaoSeguinte, 1, Integer::sum);

            Set<Integer> dezenasHistoricas =
                new HashSet<>(anterior.getDezenas());

            Set<Integer> dezenasSeguintes =
                new HashSet<>(seguinte.getDezenas());

            /*
             * Analisa cada dezena somente quando seu estado
             * no concurso historico anterior coincide com
             * seu estado no ultimo concurso atual.
             */
            for (int dezena = 1; dezena <= TOTAL_DEZENAS; dezena++) {

                boolean presenteAtual =
                    dezenasAtuais.contains(dezena);

                boolean presenteHistorico =
                    dezenasHistoricas.contains(dezena);

                if (presenteAtual != presenteHistorico) {
                    continue;
                }

                comportamento[dezena][0]++;

                boolean presenteSeguinte =
                    dezenasSeguintes.contains(dezena);

                if (presenteAtual) {

                    if (presenteSeguinte) {
                        // A dezena foi mantida.
                        comportamento[dezena][1]++;
                    } else {
                        // A dezena saiu.
                        comportamento[dezena][2]++;
                    }

                } else {

                    if (presenteSeguinte) {
                        // A dezena entrou.
                        comportamento[dezena][1]++;
                    } else {
                        // Continuou ausente.
                        comportamento[dezena][2]++;
                    }
                }
            }

            totalTransicoes++;
        }

        exibirCabecalho(ultimo, composicaoAtual);

        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("RESUMO DAS OCORRENCIAS HISTORICAS");
        System.out.println("----------------------------------------------");

        System.out.println(
            "Transicoes encontradas: " + totalTransicoes
        );

        System.out.println(
            "Composicoes seguintes diferentes: " +
            frequenciaSucessoras.size()
        );

        if (totalTransicoes == 0) {
            System.out.println();
            System.out.println(
                "Nenhuma ocorrencia historica com sucessor conhecido."
            );

            return;
        }

        analisarComposicoesSeguintes(
            frequenciaSucessoras,
            totalTransicoes
        );

        analisarDezenas(
            comportamento,
            dezenasAtuais
        );

        analisarPorAno(frequenciaPorAno);

        System.out.println();
        System.out.println("==================================================");
        System.out.println("FIM DAS TRANSICOES CRUZADAS ATUAIS");
        System.out.println("==================================================");
    }

    private static String calcularComposicao(Concurso concurso) {

        int[] linhas = new int[5];

        int[] colunas = new int[5];

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena == null || dezena < 1 || dezena > 25) {
                continue;
            }

            int linha = (dezena - 1) / 5;

            int coluna = (dezena - 1) % 5;

            linhas[linha]++;

            colunas[coluna]++;
        }

        String chaveLinhas =
            linhas[0] + "-" +
            linhas[1] + "-" +
            linhas[2] + "-" +
            linhas[3] + "-" +
            linhas[4];

        String chaveColunas =
            colunas[0] + "-" +
            colunas[1] + "-" +
            colunas[2] + "-" +
            colunas[3] + "-" +
            colunas[4];

        return "L[" + chaveLinhas + "] C[" + chaveColunas + "]";
    }

    private static void exibirCabecalho(
            Concurso ultimo,
            String composicaoAtual) {

        System.out.println();
        System.out.println("==================================================");
        System.out.println("     TRANSICOES HISTORICAS DO CRUZAMENTO ATUAL");
        System.out.println("==================================================");

        System.out.println(
            "Ultimo concurso: " + ultimo.getConcurso()
        );

        System.out.println(
            "Data: " + ultimo.getDataSorteio()
        );

        System.out.println();
        System.out.println("COMPOSICAO ATUAL:");

        System.out.println(composicaoAtual);
    }

    private static void analisarComposicoesSeguintes(
            Map<String, Integer> frequencias,
            int total) {

        System.out.println();
        System.out.println("==================================================");
        System.out.println("COMPOSICOES QUE VIERAM EM SEGUIDA");
        System.out.println("==================================================");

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
            "%-42s %-15s %-15s%n",
            "PROXIMA COMPOSICAO",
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
                "%-42s %-15d %7.2f%%%n",
                entrada.getKey(),
                quantidade,
                percentual
            );
        }
    }

    private static void analisarDezenas(
            int[][] comportamento,
            Set<Integer> dezenasAtuais) {

        System.out.println();
        System.out.println("==================================================");
        System.out.println("COMPORTAMENTO HISTORICO DAS DEZENAS");
        System.out.println("==================================================");

        System.out.println(
            "Os resultados consideram somente ocorrencias " +
            "com o mesmo estado atual da dezena."
        );

        System.out.println();

        System.out.printf(
            "%-8s %-12s %-12s %-12s %-12s%n",
            "DEZENA",
            "ESTADO",
            "AMOSTRAS",
            "FAVORAVEL",
            "DESFAVOR."
        );

        System.out.println(
            "----------------------------------------------------------------"
        );

        for (int dezena = 1; dezena <= TOTAL_DEZENAS; dezena++) {

            int amostras = comportamento[dezena][0];

            int favoravel = comportamento[dezena][1];

            int desfavoravel = comportamento[dezena][2];

            String estado = dezenasAtuais.contains(dezena)
                ? "PRESENTE"
                : "AUSENTE";

            double percentualFavoravel = amostras > 0
                ? favoravel * 100.0 / amostras
                : 0;

            double percentualDesfavoravel = amostras > 0
                ? desfavoravel * 100.0 / amostras
                : 0;

            System.out.printf(
                "%02d       %-12s %-12d %3d (%5.2f%%) %3d (%5.2f%%)%n",
                dezena,
                estado,
                amostras,
                favoravel,
                percentualFavoravel,
                desfavoravel,
                percentualDesfavoravel
            );
        }

        System.out.println();
        System.out.println(
            "PRESENTE: favoravel = manteve; desfavoravel = saiu."
        );

        System.out.println(
            "AUSENTE: favoravel = entrou; desfavoravel = continuou ausente."
        );
    }

    private static void analisarPorAno(
            Map<Integer, Map<String, Integer>> frequenciaPorAno) {

        System.out.println();
        System.out.println("==================================================");
        System.out.println("COMPOSICOES SEGUINTES POR ANO");
        System.out.println("==================================================");

        for (Map.Entry<Integer, Map<String, Integer>> anoEntry
                : frequenciaPorAno.entrySet()) {

            int ano = anoEntry.getKey();

            Map<String, Integer> frequencias = anoEntry.getValue();

            int totalAno = frequencias.values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

            System.out.println();
            System.out.println("ANO: " + ano);

            System.out.println(
                "Transicoes encontradas: " + totalAno
            );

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
                "%-42s %-12s %-12s%n",
                "PROXIMA COMPOSICAO",
                "OCORRENCIAS",
                "PERCENTUAL"
            );

            for (Map.Entry<String, Integer> entrada : lista) {

                double percentual =
                    entrada.getValue() * 100.0 / totalAno;

                System.out.printf(
                    "%-42s %-12d %7.2f%%%n",
                    entrada.getKey(),
                    entrada.getValue(),
                    percentual
                );
            }
        }
    }
}