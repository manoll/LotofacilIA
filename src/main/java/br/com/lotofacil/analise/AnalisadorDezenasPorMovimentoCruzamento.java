package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class AnalisadorDezenasPorMovimentoCruzamento {

    private static final int[] GRUPOS = {8, 9, 10};

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("\nHistórico insuficiente para analisar movimentos.");
            return;
        }

        List<Concurso> historico = new ArrayList<>(concursos);

        historico.sort(Comparator.comparingInt(Concurso::getConcurso));

        Concurso ultimo = historico.get(historico.size() - 1);

        String linhaAtual = chaveLinhas(ultimo);

        Map<Integer, Resultado> resultados = new HashMap<>();

        for (int grupo : GRUPOS) {
            resultados.put(grupo, new Resultado());
        }

        Map<String, Integer> movimentosForaDosGrupos = new HashMap<>();

        int totalTransicoes = 0;

        /*
         * Procura concursos anteriores com a mesma chave
         * de linhas do último concurso.
         *
         * Analisa somente sucessores consecutivos.
         */
        for (int i = 0; i < historico.size() - 1; i++) {

            Concurso anterior = historico.get(i);
            Concurso sucessor = historico.get(i + 1);

            if (sucessor.getConcurso() != anterior.getConcurso() + 1) {
                continue;
            }

            if (!chaveLinhas(anterior).equals(linhaAtual)) {
                continue;
            }

            Set<Integer> dezenasAnteriores =
                    new HashSet<>(anterior.getDezenas());

            Set<Integer> dezenasSucessoras =
                    new HashSet<>(sucessor.getDezenas());

            int mantidas = 0;
            int entradas = 0;
            int saidas = 0;

            for (Integer dezena : dezenasSucessoras) {

                if (dezenasAnteriores.contains(dezena)) {
                    mantidas++;
                } else {
                    entradas++;
                }
            }

            for (Integer dezena : dezenasAnteriores) {

                if (!dezenasSucessoras.contains(dezena)) {
                    saidas++;
                }
            }

            totalTransicoes++;

            /*
             * Os três grupos principais são analisados
             * separadamente.
             */
            if (resultados.containsKey(mantidas)) {

                resultados.get(mantidas).registrar(
                        dezenasAnteriores,
                        dezenasSucessoras,
                        sucessor
                );

            } else {

                String movimento =
                        "Mantidas: " + mantidas
                        + " | Entradas: " + entradas
                        + " | Saídas: " + saidas;

                movimentosForaDosGrupos.merge(
                        movimento,
                        1,
                        Integer::sum
                );
            }
        }

        imprimirCabecalho(ultimo, linhaAtual, totalTransicoes);

        for (int grupo : GRUPOS) {

            imprimirGrupo(
                    grupo,
                    resultados.get(grupo)
            );
        }

        imprimirMovimentosForaDosGrupos(movimentosForaDosGrupos);

        System.out.println("\n======================================================");
        System.out.println(" FIM DA ANÁLISE POR MOVIMENTO");
        System.out.println("======================================================");
    }

    /*
     * Estrutura de armazenamento de cada grupo.
     */
    private static class Resultado {

        private int total;

        private final int[] mantidas = new int[26];

        private final int[] entradas = new int[26];

        private final int[] sucessoras = new int[26];

        private final int[][] pares = new int[26][26];

        private final Map<String, Integer> linhas = new HashMap<>();

        private final Map<String, Integer> colunas = new HashMap<>();

        private void registrar(
                Set<Integer> dezenasAnteriores,
                Set<Integer> dezenasSucessoras,
                Concurso sucessor) {

            total++;

            /*
             * Identifica as dezenas mantidas e as que entraram.
             */
            for (Integer dezena : dezenasSucessoras) {

                if (dezena < 1 || dezena > 25) {
                    continue;
                }

                sucessoras[dezena]++;

                if (dezenasAnteriores.contains(dezena)) {
                    mantidas[dezena]++;
                } else {
                    entradas[dezena]++;
                }
            }

            /*
             * Registra os pares presentes no mesmo sucessor.
             */
            List<Integer> lista =
                    new ArrayList<>(dezenasSucessoras);

            lista.sort(Integer::compareTo);

            for (int i = 0; i < lista.size(); i++) {

                for (int j = i + 1; j < lista.size(); j++) {

                    int d1 = lista.get(i);
                    int d2 = lista.get(j);

                    pares[d1][d2]++;
                }
            }

            /*
             * Registra as composições do sucessor.
             */
            linhas.merge(
                    chaveLinhas(sucessor),
                    1,
                    Integer::sum
            );

            colunas.merge(
                    chaveColunas(sucessor),
                    1,
                    Integer::sum
            );
        }
    }

    private static void imprimirCabecalho(
            Concurso ultimo,
            String linhaAtual,
            int totalTransicoes) {

        System.out.println("\n======================================================");
        System.out.println(" ANÁLISE DE DEZENAS POR MOVIMENTO DO CRUZAMENTO");
        System.out.println("======================================================");

        System.out.println("Último concurso: " + ultimo.getConcurso());
        System.out.println("Data: " + ultimo.getDataSorteio());

        System.out.println("Chave de linhas atual: " + linhaAtual);

        System.out.println("\nTotal de transições encontradas: "
                + totalTransicoes);
    }

    /*
     * Imprime os resultados de um grupo.
     */
    private static void imprimirGrupo(
            int quantidadeMantidas,
            Resultado resultado) {

        System.out.println("\n\n======================================================");

        System.out.println("GRUPO - " + quantidadeMantidas
                + " DEZENAS MANTIDAS");

        System.out.println("======================================================");

        System.out.println("Mantidas: " + quantidadeMantidas);

        System.out.println("Entradas: " + (15 - quantidadeMantidas));

        System.out.println("Saídas: " + (15 - quantidadeMantidas));

        System.out.println("Transições encontradas: " + resultado.total);

        if (resultado.total == 0) {

            System.out.println("\nNenhuma ocorrência encontrada neste grupo.");
            return;
        }

        imprimirFrequencia(
                "DEZENAS MANTIDAS",
                resultado.mantidas,
                resultado.total
        );

        imprimirFrequencia(
                "DEZENAS QUE ENTRARAM",
                resultado.entradas,
                resultado.total
        );

        imprimirFrequencia(
                "TODAS AS DEZENAS DOS SUCESSORES",
                resultado.sucessoras,
                resultado.total
        );

        imprimirPares(resultado);

        imprimirComposicoes(
                "COMPOSIÇÕES DE LINHAS",
                resultado.linhas
        );

        imprimirComposicoes(
                "COMPOSIÇÕES DE COLUNAS",
                resultado.colunas
        );
    }

    /*
     * Frequência individual das dezenas.
     */
    private static void imprimirFrequencia(
            String titulo,
            int[] frequencias,
            int total) {

        System.out.println("\n" + titulo);

        System.out.println("--------------------------------------------------------------");

        System.out.printf(
                "%-12s %15s %15s%n",
                "DEZENA",
                "OCORRÊNCIAS",
                "PERCENTUAL"
        );

        for (int dezena = 1; dezena <= 25; dezena++) {

            int ocorrencias = frequencias[dezena];

            double percentual =
                    ocorrencias * 100.0 / total;

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "%02d %15d %14.2f%%%n",
                    dezena,
                    ocorrencias,
                    percentual
            );
        }
    }

    /*
     * Pares que apareceram juntos nos sucessores.
     */
    private static void imprimirPares(Resultado resultado) {

        System.out.println("\nPARES DE DEZENAS NOS SUCESSORES");

        System.out.println("--------------------------------------------------------------");

        List<Par> lista = new ArrayList<>();

        for (int d1 = 1; d1 <= 25; d1++) {

            for (int d2 = d1 + 1; d2 <= 25; d2++) {

                int ocorrencias = resultado.pares[d1][d2];

                if (ocorrencias > 0) {

                    lista.add(new Par(d1, d2, ocorrencias));
                }
            }
        }

        lista.sort(
                Comparator.comparingInt(Par::ocorrencias)
                        .reversed()
                        .thenComparingInt(Par::dezena1)
                        .thenComparingInt(Par::dezena2)
        );

        if (lista.isEmpty()) {
            System.out.println("Nenhum par encontrado.");
            return;
        }

        System.out.printf(
                "%-15s %15s %15s%n",
                "PAR",
                "OCORRÊNCIAS",
                "PERCENTUAL"
        );

        int limite = Math.min(30, lista.size());

        for (int i = 0; i < limite; i++) {

            Par par = lista.get(i);

            double percentual =
                    par.ocorrencias() * 100.0 / resultado.total;

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "%02d - %02d %12d %14.2f%%%n",
                    par.dezena1(),
                    par.dezena2(),
                    par.ocorrencias(),
                    percentual
            );
        }

        System.out.println("\nTotal de pares diferentes encontrados: "
                + lista.size());
    }

    private record Par(
            int dezena1,
            int dezena2,
            int ocorrencias) {
    }

    /*
     * Composições de linhas e colunas.
     */
    private static void imprimirComposicoes(
            String titulo,
            Map<String, Integer> dados) {

        System.out.println("\n" + titulo);

        System.out.println("--------------------------------------------------------------");

        List<Map.Entry<String, Integer>> lista =
                new ArrayList<>(dados.entrySet());

        lista.sort(
                Map.Entry.<String, Integer>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry.comparingByKey())
        );

        System.out.printf(
                "%-25s %12s %14s%n",
                "PADRÃO",
                "OCORRÊNCIAS",
                "PERCENTUAL"
        );

        for (Map.Entry<String, Integer> entrada : lista) {

            double percentual =
                    entrada.getValue() * 100.0 / somaValores(dados);

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "%-25s %12d %13.2f%%%n",
                    entrada.getKey(),
                    entrada.getValue(),
                    percentual
            );
        }
    }

    private static int somaValores(Map<String, Integer> dados) {

        int total = 0;

        for (Integer valor : dados.values()) {
            total += valor;
        }

        return total;
    }

    /*
     * Mostra movimentos que não pertencem aos grupos 8, 9 e 10.
     */
    private static void imprimirMovimentosForaDosGrupos(
            Map<String, Integer> movimentos) {

        System.out.println("\n\nMOVIMENTOS FORA DOS GRUPOS PRINCIPAIS");

        System.out.println("--------------------------------------------------------------");

        if (movimentos.isEmpty()) {

            System.out.println("Nenhuma outra transição encontrada.");
            return;
        }

        for (Map.Entry<String, Integer> entrada : movimentos.entrySet()) {

            System.out.println(
                    entrada.getKey()
                    + " | Ocorrências: "
                    + entrada.getValue()
            );
        }
    }

    /*
     * Chave das cinco linhas.
     */
    private static String chaveLinhas(Concurso concurso) {

        int[] linhas = new int[5];

        for (Integer dezena : concurso.getDezenas()) {

            int indice = (dezena - 1) / 5;

            linhas[indice]++;
        }

        return formatarChave(linhas);
    }

    /*
     * Chave das cinco colunas.
     */
    private static String chaveColunas(Concurso concurso) {

        int[] colunas = new int[5];

        for (Integer dezena : concurso.getDezenas()) {

            int indice = (dezena - 1) % 5;

            colunas[indice]++;
        }

        return formatarChave(colunas);
    }

    private static String formatarChave(int[] valores) {

        StringBuilder chave = new StringBuilder();

        for (int i = 0; i < valores.length; i++) {

            if (i > 0) {
                chave.append("-");
            }

            chave.append(valores[i]);
        }

        return chave.toString();
    }
}