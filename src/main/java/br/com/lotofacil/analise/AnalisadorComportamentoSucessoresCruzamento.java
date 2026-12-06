package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
//import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class AnalisadorComportamentoSucessoresCruzamento {

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("\nHistórico insuficiente para analisar sucessores.");
            return;
        }

        List<Concurso> historico = new ArrayList<>(concursos);

        historico.sort(Comparator.comparingInt(Concurso::getConcurso));

        Concurso ultimo = historico.get(historico.size() - 1);

        String linhaAtual = chaveLinhas(ultimo);

        Resultado resultado = new Resultado();

        /*
         * Procura todos os concursos anteriores que possuem
         * a mesma chave de linhas do último concurso.
         *
         * Analisa o concurso seguinte de cada ocorrência.
         */
        for (int i = 0; i < historico.size() - 1; i++) {

            Concurso anterior = historico.get(i);
            Concurso sucessor = historico.get(i + 1);

            // Exige que os concursos sejam consecutivos.
            if (sucessor.getConcurso() != anterior.getConcurso() + 1) {
                continue;
            }

            String linhaAnterior = chaveLinhas(anterior);

            if (!linhaAnterior.equals(linhaAtual)) {
                continue;
            }

            resultado.registrar(anterior, sucessor);
        }

        imprimirCabecalho(ultimo, linhaAtual);

        if (resultado.total == 0) {

            System.out.println("\nNenhuma transição encontrada.");
            return;
        }

        System.out.println("\nTotal de transições analisadas: "
                + resultado.total);

        imprimirFrequenciaDezenas(resultado);

        imprimirPares(resultado);

        imprimirComposicoes(
                "COMPOSIÇÕES DE LINHAS DOS SUCESSORES",
                resultado.linhas
        );

        imprimirComposicoes(
                "COMPOSIÇÕES DE COLUNAS DOS SUCESSORES",
                resultado.colunas
        );

        imprimirComposicoes(
                "PADRÕES DE MOVIMENTO ENTRE ANTERIOR E SUCESSOR",
                resultado.movimentos
        );

        System.out.println("\n======================================================");
        System.out.println(" FIM DA ANÁLISE DOS SUCESSORES DO CRUZAMENTO");
        System.out.println("======================================================");
    }

    private static void imprimirCabecalho(
            Concurso ultimo,
            String linhaAtual) {

        System.out.println("\n======================================================");
        System.out.println(" COMPORTAMENTO DOS SUCESSORES DO CRUZAMENTO");
        System.out.println("======================================================");

        System.out.println("Último concurso: " + ultimo.getConcurso());
        System.out.println("Data: " + ultimo.getDataSorteio());

        System.out.println("\nCHAVE DE LINHAS ATUAL: " + linhaAtual);

        System.out.println("\nCritério da pesquisa:");
        System.out.println("Concursos anteriores com a mesma chave de linhas,");
        System.out.println("considerando somente sucessores consecutivos.");
    }

    /*
     * Estrutura que armazena os resultados da análise.
     */
    private static class Resultado {

        private int total;

        private final int[] dezenas = new int[26];

        private final int[][] pares = new int[26][26];

        private final Map<String, Integer> linhas = new HashMap<>();

        private final Map<String, Integer> colunas = new HashMap<>();

        private final Map<String, Integer> movimentos = new HashMap<>();

        private void registrar(
                Concurso anterior,
                Concurso sucessor) {

            total++;

            Set<Integer> dezenasAnteriores =
                    new HashSet<>(anterior.getDezenas());

            Set<Integer> dezenasSucessoras =
                    new HashSet<>(sucessor.getDezenas());

            /*
             * Frequência individual das dezenas.
             */
            for (Integer dezena : dezenasSucessoras) {

                if (dezena >= 1 && dezena <= 25) {
                    dezenas[dezena]++;
                }
            }

            /*
             * Pares que apareceram juntos no mesmo sucessor.
             */
            List<Integer> lista = new ArrayList<>(dezenasSucessoras);

            lista.sort(Integer::compareTo);

            for (int i = 0; i < lista.size(); i++) {

                for (int j = i + 1; j < lista.size(); j++) {

                    int d1 = lista.get(i);
                    int d2 = lista.get(j);

                    pares[d1][d2]++;
                }
            }

            /*
             * Composição de linhas e colunas do sucessor.
             */
            String chaveLinha = chaveLinhas(sucessor);
            String chaveColuna = chaveColunas(sucessor);

            linhas.merge(chaveLinha, 1, Integer::sum);

            colunas.merge(chaveColuna, 1, Integer::sum);

            /*
             * Movimento entre o concurso anterior e o sucessor.
             */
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

            String movimento =
                    "Mantidas: " + mantidas
                    + " | Entradas: " + entradas
                    + " | Saídas: " + saidas;

            movimentos.merge(movimento, 1, Integer::sum);
        }
    }

    /*
     * Frequência das 25 dezenas nos concursos sucessores.
     */
    private static void imprimirFrequenciaDezenas(Resultado resultado) {

        System.out.println("\n\nFREQUÊNCIA DAS DEZENAS NOS SUCESSORES");
        System.out.println("--------------------------------------------------------------");

        System.out.printf(
                "%-12s %15s %15s%n",
                "DEZENA",
                "OCORRÊNCIAS",
                "PERCENTUAL"
        );

        for (int dezena = 1; dezena <= 25; dezena++) {

            int ocorrencias = resultado.dezenas[dezena];

            double percentual =
                    ocorrencias * 100.0 / resultado.total;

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
     * Pares de dezenas que apareceram juntos.
     *
     * Exibe os 30 pares mais frequentes.
     */
    private static void imprimirPares(Resultado resultado) {

        System.out.println("\n\nPARES DE DEZENAS QUE MAIS APARECERAM JUNTOS");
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
     * Exibe as composições e os padrões encontrados.
     */
    private static void imprimirComposicoes(
            String titulo,
            Map<String, Integer> dados) {

        System.out.println("\n\n" + titulo);
        System.out.println("--------------------------------------------------------------");

        List<Map.Entry<String, Integer>> lista =
                new ArrayList<>(dados.entrySet());

        lista.sort(
                Map.Entry.<String, Integer>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry.comparingByKey())
        );

        System.out.printf(
                "%-45s %12s %14s%n",
                "PADRÃO",
                "OCORRÊNCIAS",
                "PERCENTUAL"
        );

        for (Map.Entry<String, Integer> entrada : lista) {

            double percentual =
                    entrada.getValue() * 100.0 / somaValores(dados);

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "%-45s %12d %13.2f%%%n",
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