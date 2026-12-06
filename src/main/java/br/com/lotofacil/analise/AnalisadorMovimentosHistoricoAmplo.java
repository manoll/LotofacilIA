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

public class AnalisadorMovimentosHistoricoAmplo {

    private static final int[] GRUPOS = {8, 9, 10};

    /*
     * Distância máxima entre a composição atual
     * e a composição de linhas do concurso anterior.
     *
     * Distância 0 = composição idêntica.
     * Distância 2 = uma dezena mudou de linha.
     */
    private static final int DISTANCIA_MAXIMA_LINHAS = 2;

    private static final int LIMITE_PARES = 20;

    private static final int LIMITE_COMPOSICOES = 15;

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {

            System.out.println(
                    "\nHistórico insuficiente para análise ampla."
            );

            return;
        }

        List<Concurso> historico = new ArrayList<>(concursos);

        historico.sort(
                Comparator.comparingInt(Concurso::getConcurso)
        );

        Concurso ultimo = historico.get(historico.size() - 1);

        int[] linhasAtuais = contarLinhas(ultimo);

        String chaveAtual = formatarChave(linhasAtuais);

        /*
         * Resultados gerais:
         * todas as transições consecutivas dos grupos 8, 9 e 10.
         */
        Map<Integer, Resultado> resultadosGerais =
                criarResultados();

        /*
         * Resultados de transições com linhas semelhantes.
         */
        Map<Integer, Resultado> resultadosSemelhantes =
                criarResultados();

        int totalTransicoesValidas = 0;

        int totalTransicoesGrupos = 0;

        int totalTransicoesSemelhantes = 0;

        /*
         * Percorre todas as transições consecutivas.
         */
        for (int i = 0; i < historico.size() - 1; i++) {

            Concurso anterior = historico.get(i);

            Concurso sucessor = historico.get(i + 1);

            /*
             * Ignora concursos que não sejam consecutivos.
             */
            if (sucessor.getConcurso()
                    != anterior.getConcurso() + 1) {

                continue;
            }

            totalTransicoesValidas++;

            Set<Integer> dezenasAnteriores =
                    new HashSet<>(anterior.getDezenas());

            Set<Integer> dezenasSucessoras =
                    new HashSet<>(sucessor.getDezenas());

            /*
             * Conta quantas dezenas foram mantidas.
             */
            int mantidas = 0;

            for (Integer dezena : dezenasSucessoras) {

                if (dezenasAnteriores.contains(dezena)) {
                    mantidas++;
                }
            }

            /*
             * Só trabalhamos com os grupos 8, 9 e 10.
             */
            if (!resultadosGerais.containsKey(mantidas)) {
                continue;
            }

            totalTransicoesGrupos++;

            /*
             * Registra a transição no histórico geral.
             */
            resultadosGerais.get(mantidas).registrar(
                    dezenasAnteriores,
                    dezenasSucessoras,
                    sucessor
            );

            /*
             * Compara as linhas do concurso anterior
             * com as linhas do último concurso.
             */
            int[] linhasAnteriores = contarLinhas(anterior);

            int distancia = calcularDistancia(
                    linhasAtuais,
                    linhasAnteriores
            );

            /*
             * Se a composição for semelhante,
             * registra também na segunda análise.
             */
            if (distancia <= DISTANCIA_MAXIMA_LINHAS) {

                totalTransicoesSemelhantes++;

                resultadosSemelhantes.get(mantidas).registrar(
                        dezenasAnteriores,
                        dezenasSucessoras,
                        sucessor
                );
            }
        }

        imprimirCabecalho(
                ultimo,
                chaveAtual,
                totalTransicoesValidas,
                totalTransicoesGrupos,
                totalTransicoesSemelhantes
        );

        /*
         * Primeira análise:
         * histórico geral.
         */
        imprimirAnalise(
                "HISTÓRICO GERAL",
                resultadosGerais
        );

        /*
         * Segunda análise:
         * linhas semelhantes.
         */
        imprimirAnalise(
                "HISTÓRICO COM LINHAS SEMELHANTES",
                resultadosSemelhantes
        );

        System.out.println("\n======================================================");
        System.out.println(" FIM DA ANÁLISE HISTÓRICA AMPLA");
        System.out.println("======================================================");
    }

    /*
     * Cria os resultados dos grupos 8, 9 e 10.
     */
    private static Map<Integer, Resultado> criarResultados() {

        Map<Integer, Resultado> resultados = new HashMap<>();

        for (int grupo : GRUPOS) {

            resultados.put(grupo, new Resultado());
        }

        return resultados;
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

        private final Map<String, Integer> cruzamentos = new HashMap<>();

        private void registrar(
                Set<Integer> dezenasAnteriores,
                Set<Integer> dezenasSucessoras,
                Concurso sucessor) {

            total++;

            /*
             * Registra mantidas, entradas e sucessoras.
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
             * Registra os pares presentes no sucessor.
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
            String chaveLinhas = chaveLinhas(sucessor);

            String chaveColunas = chaveColunas(sucessor);

            linhas.merge(
                    chaveLinhas,
                    1,
                    Integer::sum
            );

            colunas.merge(
                    chaveColunas,
                    1,
                    Integer::sum
            );

            cruzamentos.merge(
                    "L[" + chaveLinhas + "] C[" + chaveColunas + "]",
                    1,
                    Integer::sum
            );
        }
    }

    /*
     * Cabeçalho geral.
     */
    private static void imprimirCabecalho(
            Concurso ultimo,
            String chaveAtual,
            int totalValidas,
            int totalGrupos,
            int totalSemelhantes) {

        System.out.println("\n======================================================");
        System.out.println(" ANÁLISE DE MOVIMENTOS HISTÓRICOS AMPLA");
        System.out.println("======================================================");

        System.out.println("Último concurso: " + ultimo.getConcurso());

        System.out.println("Data: " + ultimo.getDataSorteio());

        System.out.println("Linhas atuais: " + chaveAtual);

        System.out.println("\nTransições consecutivas válidas: "
                + totalValidas);

        System.out.println("Transições dos grupos 8, 9 e 10: "
                + totalGrupos);

        System.out.println("Transições com linhas semelhantes: "
                + totalSemelhantes);

        System.out.println("\nCritério de semelhança entre linhas:");

        System.out.println("Distância máxima: "
                + DISTANCIA_MAXIMA_LINHAS);
    }

    /*
     * Imprime uma análise completa.
     */
    private static void imprimirAnalise(
            String titulo,
            Map<Integer, Resultado> resultados) {

        System.out.println("\n\n======================================================");
        System.out.println(" " + titulo);
        System.out.println("======================================================");

        for (int grupo : GRUPOS) {

            imprimirGrupo(
                    grupo,
                    resultados.get(grupo)
            );
        }
    }

    /*
     * Imprime cada grupo.
     */
    private static void imprimirGrupo(
            int grupo,
            Resultado resultado) {

        System.out.println("\n\n------------------------------------------------------");

        System.out.println("GRUPO DE " + grupo + " DEZENAS MANTIDAS");

        System.out.println("------------------------------------------------------");

        System.out.println("Mantidas: " + grupo);

        System.out.println("Entradas: " + (15 - grupo));

        System.out.println("Saídas: " + (15 - grupo));

        System.out.println("Transições encontradas: " + resultado.total);

        if (resultado.total == 0) {

            System.out.println("Nenhuma ocorrência encontrada.");

            return;
        }

        imprimirFrequencias(
                "DEZENAS MANTIDAS",
                resultado.mantidas,
                resultado.total
        );

        imprimirFrequencias(
                "DEZENAS QUE ENTRARAM",
                resultado.entradas,
                resultado.total
        );

        imprimirFrequencias(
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

        imprimirComposicoes(
                "CRUZAMENTOS DE LINHAS E COLUNAS",
                resultado.cruzamentos
        );
    }

    /*
     * Imprime frequências individuais.
     */
    private static void imprimirFrequencias(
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
     * Imprime os pares mais frequentes.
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

        int limite = Math.min(LIMITE_PARES, lista.size());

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

        System.out.println("\nTotal de pares diferentes: "
                + lista.size());
    }

    private record Par(
            int dezena1,
            int dezena2,
            int ocorrencias) {
    }

    /*
     * Imprime composições encontradas.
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

        if (lista.isEmpty()) {

            System.out.println("Nenhuma composição encontrada.");

            return;
        }

        System.out.printf(
                "%-35s %12s %14s%n",
                "PADRÃO",
                "OCORRÊNCIAS",
                "PERCENTUAL"
        );

        int limite = Math.min(
                LIMITE_COMPOSICOES,
                lista.size()
        );

        for (int i = 0; i < limite; i++) {

            Map.Entry<String, Integer> entrada = lista.get(i);

            double percentual =
                    entrada.getValue() * 100.0 / somaValores(dados);

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "%-35s %12d %13.2f%%%n",
                    entrada.getKey(),
                    entrada.getValue(),
                    percentual
            );
        }

        System.out.println("\nTotal de padrões diferentes: "
                + lista.size());
    }

    private static int somaValores(Map<String, Integer> dados) {

        int total = 0;

        for (Integer valor : dados.values()) {

            total += valor;
        }

        return total;
    }

    /*
     * Conta as dezenas em cada uma das cinco linhas.
     */
    private static int[] contarLinhas(Concurso concurso) {

        int[] linhas = new int[5];

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena < 1 || dezena > 25) {
                continue;
            }

            int indice = (dezena - 1) / 5;

            linhas[indice]++;
        }

        return linhas;
    }

    /*
     * Conta as dezenas em cada uma das cinco colunas.
     */
    private static int[] contarColunas(Concurso concurso) {

        int[] colunas = new int[5];

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena < 1 || dezena > 25) {
                continue;
            }

            int indice = (dezena - 1) % 5;

            colunas[indice]++;
        }

        return colunas;
    }

    /*
     * Calcula a distância entre duas composições de linhas.
     */
    private static int calcularDistancia(
            int[] linhasAtuais,
            int[] linhasAnteriores) {

        int distancia = 0;

        for (int i = 0; i < 5; i++) {

            distancia += Math.abs(
                    linhasAtuais[i] - linhasAnteriores[i]
            );
        }

        return distancia;
    }

    /*
     * Gera a chave das linhas.
     */
    private static String chaveLinhas(Concurso concurso) {

        return formatarChave(contarLinhas(concurso));
    }

    /*
     * Gera a chave das colunas.
     */
    private static String chaveColunas(Concurso concurso) {

        return formatarChave(contarColunas(concurso));
    }

    /*
     * Formata uma composição.
     */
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