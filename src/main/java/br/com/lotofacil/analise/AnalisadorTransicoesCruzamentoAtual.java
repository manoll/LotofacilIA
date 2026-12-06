package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

public class AnalisadorTransicoesCruzamentoAtual {

    private static final int MIN_AMOSTRAS = 20;

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("\nHistórico insuficiente para analisar transições.");
            return;
        }

        List<Concurso> historico = new ArrayList<>(concursos);

        historico.sort(Comparator.comparingInt(Concurso::getConcurso));

        int ultimoIndice = historico.size() - 1;

        Concurso concursoAtual = historico.get(ultimoIndice);

        String linhaAtual = chaveLinhas(concursoAtual);
        String colunaAtual = chaveColunas(concursoAtual);

        Resultado exato = new Resultado();
        Resultado mesmaLinha = new Resultado();
        Resultado mesmaColuna = new Resultado();

        int registrosSemSucessorConsecutivo = 0;

        /*
         * Percorre o histórico até o penúltimo concurso.
         *
         * Cada concurso analisado precisa ter seu sucessor
         * conhecido e com numeração consecutiva.
         */
        for (int i = 0; i < ultimoIndice; i++) {

            Concurso anterior = historico.get(i);
            Concurso sucessor = historico.get(i + 1);

            // Evita considerar concursos não consecutivos.
            if (sucessor.getConcurso() != anterior.getConcurso() + 1) {
                registrosSemSucessorConsecutivo++;
                continue;
            }

            String linhaAnterior = chaveLinhas(anterior);
            String colunaAnterior = chaveColunas(anterior);

            String linhaSucessora = chaveLinhas(sucessor);
            String colunaSucessora = chaveColunas(sucessor);

            String composicaoSucessora =
                    "L[" + linhaSucessora + "] C[" + colunaSucessora + "]";

            // NÍVEL 1: mesma chave de linhas e colunas.
            if (linhaAnterior.equals(linhaAtual)
                    && colunaAnterior.equals(colunaAtual)) {

                exato.registrar(sucessor, composicaoSucessora);
            }

            // NÍVEL 2: mesma chave de linhas.
            if (linhaAnterior.equals(linhaAtual)) {

                mesmaLinha.registrar(sucessor, composicaoSucessora);
            }

            // NÍVEL 3: mesma chave de colunas.
            if (colunaAnterior.equals(colunaAtual)) {

                mesmaColuna.registrar(sucessor, composicaoSucessora);
            }
        }

        System.out.println("\n");
        System.out.println("======================================================");
        System.out.println(" TRANSIÇÕES HISTÓRICAS DO CRUZAMENTO ATUAL");
        System.out.println("======================================================");

        System.out.println("Último concurso: " + concursoAtual.getConcurso());
        System.out.println("Data: " + concursoAtual.getDataSorteio());

        System.out.println("\nCOMPOSIÇÃO ATUAL:");
        System.out.println("L[" + linhaAtual + "] C[" + colunaAtual + "]");

        System.out.println("\nRegistros sem sucessor consecutivo ignorados: "
                + registrosSemSucessorConsecutivo);

        imprimirResultado(
                "NÍVEL 1 - CRUZAMENTO EXATO",
                "Mesma chave de linhas E mesma chave de colunas",
                exato
        );

        imprimirResultado(
                "NÍVEL 2 - MESMA CHAVE DE LINHAS",
                "Mesma distribuição nas linhas, independentemente das colunas",
                mesmaLinha
        );

        imprimirResultado(
                "NÍVEL 3 - MESMA CHAVE DE COLUNAS",
                "Mesma distribuição nas colunas, independentemente das linhas",
                mesmaColuna
        );

        System.out.println("\n======================================================");
        System.out.println(" FIM DA ANÁLISE DE TRANSIÇÕES DO CRUZAMENTO");
        System.out.println("======================================================");
    }

    /*
     * Registra a composição e as dezenas do concurso sucessor.
     */
    private static class Resultado {

        private int total;

        private final Map<String, Integer> composicoes = new HashMap<>();

        private final int[] ocorrenciasDezenas = new int[26];

        private void registrar(Concurso sucessor, String composicao) {

            total++;

            composicoes.merge(composicao, 1, Integer::sum);

            for (Integer dezena : sucessor.getDezenas()) {

                if (dezena != null && dezena >= 1 && dezena <= 25) {
                    ocorrenciasDezenas[dezena]++;
                }
            }
        }
    }

    /*
     * Exibe os resultados de cada nível separadamente.
     */
    private static void imprimirResultado(
            String titulo,
            String descricao,
            Resultado resultado) {

        System.out.println("\n\n------------------------------------------------------");
        System.out.println(titulo);
        System.out.println("------------------------------------------------------");

        System.out.println(descricao);

        System.out.println("\nOcorrências anteriores com sucessor conhecido: "
                + resultado.total);

        if (resultado.total == 0) {

            System.out.println("\nNenhuma ocorrência histórica encontrada.");
            return;
        }

        if (resultado.total < MIN_AMOSTRAS) {

            System.out.println("\nATENÇÃO: AMOSTRA PEQUENA.");
            System.out.println("Os resultados são apenas descritivos e não devem");
            System.out.println("ser usados isoladamente para selecionar dezenas.");
        }

        imprimirComposicoes(resultado);

        imprimirDezenas(resultado);
    }

    /*
     * Mostra quais composições de linhas e colunas apareceram
     * nos concursos seguintes.
     */
    private static void imprimirComposicoes(Resultado resultado) {

        System.out.println("\nCOMPOSIÇÕES ENCONTRADAS NOS CONCURSOS SEGUINTES");
        System.out.println("--------------------------------------------------------------");

        System.out.printf(
                "%-38s %12s %14s%n",
                "COMPOSIÇÃO",
                "OCORRÊNCIAS",
                "PERCENTUAL"
        );

        List<Map.Entry<String, Integer>> lista =
                new ArrayList<>(resultado.composicoes.entrySet());

        lista.sort(
                Map.Entry.<String, Integer>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry.comparingByKey())
        );

        for (Map.Entry<String, Integer> entrada : lista) {

            double percentual =
                    entrada.getValue() * 100.0 / resultado.total;

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "%-38s %12d %13.2f%%%n",
                    entrada.getKey(),
                    entrada.getValue(),
                    percentual
            );
        }
    }

    /*
     * Mostra a frequência de cada dezena nos concursos sucessores.
     */
    private static void imprimirDezenas(Resultado resultado) {

        System.out.println("\nDEZENAS PRESENTES NOS CONCURSOS SEGUINTES");
        System.out.println("--------------------------------------------------------------");

        System.out.printf(
                "%-12s %15s %15s%n",
                "DEZENA",
                "OCORRÊNCIAS",
                "PERCENTUAL"
        );

        for (int dezena = 1; dezena <= 25; dezena++) {

            int ocorrencias = resultado.ocorrenciasDezenas[dezena];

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
     * Gera a chave das cinco linhas.
     *
     * Linha 1: dezenas 01 a 05
     * Linha 2: dezenas 06 a 10
     * Linha 3: dezenas 11 a 15
     * Linha 4: dezenas 16 a 20
     * Linha 5: dezenas 21 a 25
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
     * Gera a chave das cinco colunas.
     */
    private static String chaveColunas(Concurso concurso) {

        int[] colunas = new int[5];

        for (Integer dezena : concurso.getDezenas()) {

            int indice = (dezena - 1) % 5;

            colunas[indice]++;
        }

        return formatarChave(colunas);
    }

    /*
     * Transforma o vetor em uma chave como:
     * 2-4-3-2-4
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