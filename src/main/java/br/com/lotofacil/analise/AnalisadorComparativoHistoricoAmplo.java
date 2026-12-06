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
import java.util.TreeSet;

public class AnalisadorComparativoHistoricoAmplo {

        public static class ResultadoComparativo {

                public final String classificacao;
                public final String direcao;
                public final String evidencia;

                public final double percentualGeral;
                public final double percentualSemelhante;

                public ResultadoComparativo(
                                String classificacao,
                                String direcao,
                                String evidencia,
                                double percentualGeral,
                                double percentualSemelhante) {

                        this.classificacao = classificacao;
                        this.direcao = direcao;
                        this.evidencia = evidencia;
                        this.percentualGeral = percentualGeral;
                        this.percentualSemelhante = percentualSemelhante;
                }
        }

        private static final int[] GRUPOS = { 8, 9, 10 };

        private static final int DISTANCIA_MAXIMA_LINHAS = 2;

        /*
         * Quantidade de destaques exibidos:
         */
        private static final int DESTAQUES_DEZENAS = 8;
        private static final int DESTAQUES_PARES = 20;
        private static final int DESTAQUES_COMPOSICOES = 15;

        /*
         * Diferença mínima, em pontos percentuais,
         * para classificar um comportamento como divergente.
         */
        private static final double DIFERENCA_DEZENAS = 10.0;
        private static final double DIFERENCA_OUTROS = 5.0;

        public static void analisar(List<Concurso> concursos) {

                if (concursos == null || concursos.size() < 2) {

                        System.out.println(
                                        "\nHistórico insuficiente para comparação.");

                        return;
                }

                List<Concurso> historico = new ArrayList<>(concursos);

                historico.sort(
                                Comparator.comparingInt(Concurso::getConcurso));

                Concurso ultimo = historico.get(historico.size() - 1);

                int[] linhasAtuais = contarLinhas(ultimo);

                Map<Integer, DadosGrupo> gerais = criarDados();

                Map<Integer, DadosGrupo> semelhantes = criarDados();

                Map<String, Map<Integer, Map<String, ResultadoComparativo>>> resultadosCruzados = new HashMap<>();

                int transicoesValidas = 0;

                for (int i = 0; i < historico.size() - 1; i++) {

                        Concurso anterior = historico.get(i);

                        Concurso sucessor = historico.get(i + 1);

                        if (sucessor.getConcurso() != anterior.getConcurso() + 1) {

                                continue;
                        }

                        transicoesValidas++;

                        Set<Integer> dezenasAnteriores = new HashSet<>(anterior.getDezenas());

                        Set<Integer> dezenasSucessoras = new HashSet<>(sucessor.getDezenas());

                        int mantidas = 0;

                        for (Integer dezena : dezenasSucessoras) {

                                if (dezenasAnteriores.contains(dezena)) {
                                        mantidas++;
                                }
                        }

                        if (!gerais.containsKey(mantidas)) {
                                continue;
                        }

                        /*
                         * Registra no histórico geral.
                         */
                        gerais.get(mantidas).registrar(
                                        dezenasAnteriores,
                                        dezenasSucessoras,
                                        sucessor);

                        /*
                         * Verifica a semelhança entre as linhas
                         * do concurso anterior e as linhas atuais.
                         */
                        int[] linhasAnteriores = contarLinhas(anterior);

                        int distancia = calcularDistancia(
                                        linhasAtuais,
                                        linhasAnteriores);

                        if (distancia <= DISTANCIA_MAXIMA_LINHAS) {

                                semelhantes.get(mantidas).registrar(
                                                dezenasAnteriores,
                                                dezenasSucessoras,
                                                sucessor);
                        }
                }

                imprimirCabecalho(
                                ultimo,
                                transicoesValidas,
                                gerais,
                                semelhantes);

                for (int grupo : GRUPOS) {

                        compararGrupo(
                                        grupo,
                                        gerais.get(grupo),
                                        semelhantes.get(grupo),
                                        resultadosCruzados);
                }

                AnalisadorCruzamentoGrupos.analisar(resultadosCruzados);

                System.out.println("\n======================================================");
                System.out.println(" FIM DA COMPARAÇÃO HISTÓRICA");
                System.out.println("======================================================");
        }

        /*
         * Estrutura de dados de cada grupo.
         */
        private static class DadosGrupo {

                private int total;

                private final Map<String, Integer> mantidas = new HashMap<>();

                private final Map<String, Integer> entradas = new HashMap<>();

                private final Map<String, Integer> sucessoras = new HashMap<>();

                private final Map<String, Integer> pares = new HashMap<>();

                private final Map<String, Integer> linhas = new HashMap<>();

                private final Map<String, Integer> colunas = new HashMap<>();

                private final Map<String, Integer> cruzamentos = new HashMap<>();

                private void registrar(
                                Set<Integer> dezenasAnteriores,
                                Set<Integer> dezenasSucessoras,
                                Concurso sucessor) {

                        total++;

                        /*
                         * Mantidas, entradas e sucessoras.
                         */
                        for (Integer dezena : dezenasSucessoras) {

                                if (dezena < 1 || dezena > 25) {
                                        continue;
                                }

                                String chave = formatarDezena(dezena);

                                sucessoras.merge(chave, 1, Integer::sum);

                                if (dezenasAnteriores.contains(dezena)) {

                                        mantidas.merge(chave, 1, Integer::sum);

                                } else {

                                        entradas.merge(chave, 1, Integer::sum);
                                }
                        }

                        /*
                         * Pares presentes no concurso sucessor.
                         */
                        List<Integer> lista = new ArrayList<>(dezenasSucessoras);

                        lista.sort(Integer::compareTo);

                        for (int i = 0; i < lista.size(); i++) {

                                for (int j = i + 1; j < lista.size(); j++) {

                                        int d1 = lista.get(i);

                                        int d2 = lista.get(j);

                                        if (d1 < 1 || d1 > 25 || d2 < 1 || d2 > 25) {
                                                continue;
                                        }

                                        String chave = formatarDezena(d1)
                                                        + " - "
                                                        + formatarDezena(d2);

                                        pares.merge(chave, 1, Integer::sum);
                                }
                        }

                        /*
                         * Composições do sucessor.
                         */
                        String chaveLinhas = chaveLinhas(sucessor);

                        String chaveColunas = chaveColunas(sucessor);

                        linhas.merge(chaveLinhas, 1, Integer::sum);

                        colunas.merge(chaveColunas, 1, Integer::sum);

                        cruzamentos.merge(
                                        "L[" + chaveLinhas + "] C[" + chaveColunas + "]",
                                        1,
                                        Integer::sum);
                }
        }

        private static Map<Integer, DadosGrupo> criarDados() {

                Map<Integer, DadosGrupo> dados = new HashMap<>();

                for (int grupo : GRUPOS) {

                        dados.put(grupo, new DadosGrupo());
                }

                return dados;
        }

        private static void imprimirCabecalho(
                        Concurso ultimo,
                        int transicoesValidas,
                        Map<Integer, DadosGrupo> gerais,
                        Map<Integer, DadosGrupo> semelhantes) {

                System.out.println("\n======================================================");
                System.out.println(" COMPARAÇÃO DOS HISTÓRICOS");
                System.out.println("======================================================");

                System.out.println("Último concurso: " + ultimo.getConcurso());

                System.out.println("Data: " + ultimo.getDataSorteio());

                System.out.println("Transições consecutivas válidas: "
                                + transicoesValidas);

                System.out.println("\nDISTÂNCIA MÁXIMA ENTRE AS LINHAS: "
                                + DISTANCIA_MAXIMA_LINHAS);

                System.out.println("\nQUANTIDADE DE TRANSIÇÕES POR GRUPO");

                System.out.println("------------------------------------------------------");

                System.out.printf(
                                "%-12s %15s %18s%n",
                                "GRUPO",
                                "GERAL",
                                "SEMELHANTES");

                for (int grupo : GRUPOS) {

                        System.out.printf(
                                        "%-12d %15d %18d%n",
                                        grupo,
                                        gerais.get(grupo).total,
                                        semelhantes.get(grupo).total);
                }
        }

        /*
         * Compara todas as informações de um grupo.
         */
        private static void compararGrupo(
                        int grupo,
                        DadosGrupo geral,
                        DadosGrupo semelhante,
                        Map<String, Map<Integer, Map<String, ResultadoComparativo>>> resultadosCruzados) {

                System.out.println("\n\n======================================================");
                System.out.println(" COMPARAÇÃO DO GRUPO " + grupo);
                System.out.println("======================================================");

                System.out.println("Mantidas: " + grupo);

                System.out.println("Entradas: " + (15 - grupo));

                System.out.println("Saídas: " + (15 - grupo));

                System.out.println("\nTransições no histórico geral: "
                                + geral.total);

                System.out.println("Transições com linhas semelhantes: "
                                + semelhante.total);

                if (geral.total == 0 || semelhante.total == 0) {

                        System.out.println(
                                        "\nNão há amostra suficiente nos dois históricos.");

                        return;
                }

                compararMetrica(
                                "DEZENAS MANTIDAS",
                                geral.mantidas,
                                semelhante.mantidas,
                                geral.total,
                                semelhante.total,
                                DESTAQUES_DEZENAS,
                                DIFERENCA_DEZENAS,
                                30,
                                5,
                                grupo,
                                resultadosCruzados);

                compararMetrica(
                                "DEZENAS QUE ENTRARAM",
                                geral.entradas,
                                semelhante.entradas,
                                geral.total,
                                semelhante.total,
                                DESTAQUES_DEZENAS,
                                DIFERENCA_DEZENAS,
                                30,
                                5,
                                grupo,
                                resultadosCruzados);

                compararMetrica(
                                "TODAS AS DEZENAS DOS SUCESSORES",
                                geral.sucessoras,
                                semelhante.sucessoras,
                                geral.total,
                                semelhante.total,
                                DESTAQUES_DEZENAS,
                                DIFERENCA_DEZENAS,
                                30,
                                5,
                                grupo,
                                resultadosCruzados);

                compararMetrica(
                                "PARES DE DEZENAS",
                                geral.pares,
                                semelhante.pares,
                                geral.total,
                                semelhante.total,
                                DESTAQUES_PARES,
                                DIFERENCA_OUTROS,
                                20,
                                4,
                                grupo,
                                resultadosCruzados);

                compararMetrica(
                                "COMPOSIÇÕES DE LINHAS",
                                geral.linhas,
                                semelhante.linhas,
                                geral.total,
                                semelhante.total,
                                DESTAQUES_COMPOSICOES,
                                DIFERENCA_OUTROS,
                                15,
                                3,
                                grupo,
                                resultadosCruzados);

                compararMetrica(
                                "COMPOSIÇÕES DE COLUNAS",
                                geral.colunas,
                                semelhante.colunas,
                                geral.total,
                                semelhante.total,
                                DESTAQUES_COMPOSICOES,
                                DIFERENCA_OUTROS,
                                15,
                                3,
                                grupo,
                                resultadosCruzados);

                compararMetrica(
                                "CRUZAMENTOS DE LINHAS E COLUNAS",
                                geral.cruzamentos,
                                semelhante.cruzamentos,
                                geral.total,
                                semelhante.total,
                                DESTAQUES_COMPOSICOES,
                                DIFERENCA_OUTROS,
                                10,
                                3,
                                grupo,
                                resultadosCruzados);
        }

        /*
         * Compara uma métrica entre os dois históricos.
         */
        private static void compararMetrica(
                        String titulo,
                        Map<String, Integer> geral,
                        Map<String, Integer> semelhante,
                        int totalGeral,
                        int totalSemelhante,
                        int limiteDestaques,
                        double limiteDivergencia,
                        int minimoGeral,
                        int minimoSemelhante,
                        int grupo,
                        Map<String, Map<Integer, Map<String, ResultadoComparativo>>> resultadosCruzados) {

                Set<String> destaquesGerais = obterDestaques(
                                geral,
                                limiteDestaques);

                Set<String> destaquesSemelhantes = obterDestaques(
                                semelhante,
                                limiteDestaques);

                /*
                 * União dos destaques dos dois históricos.
                 */
                Set<String> chaves = new TreeSet<>();

                chaves.addAll(geral.keySet());

                chaves.addAll(semelhante.keySet());

                /*
                 * Ordena pelo maior percentual encontrado
                 * em qualquer um dos dois históricos.
                 */
                List<String> lista = new ArrayList<>(chaves);

                lista.sort((a, b) -> {

                        double percentualA = maiorPercentual(
                                        a,
                                        geral,
                                        semelhante,
                                        totalGeral,
                                        totalSemelhante);

                        double percentualB = maiorPercentual(
                                        b,
                                        geral,
                                        semelhante,
                                        totalGeral,
                                        totalSemelhante);

                        int comparacao = Double.compare(
                                        percentualB,
                                        percentualA);

                        if (comparacao != 0) {
                                return comparacao;
                        }

                        return a.compareTo(b);
                });

                int consistentes = 0;

                int especificos = 0;

                int divergentes = 0;

                int semDestaque = 0;

                int baixaEvidencia = 0;

                System.out.println("\n\n------------------------------------------------------");

                System.out.println(titulo);

                System.out.println("------------------------------------------------------");

                System.out.printf(
                                "%-25s %8s %9s %8s %9s %16s %16s %12s%n",
                                "PADRÃO",
                                "GERAL",
                                "% GERAL",
                                "SEMELH.",
                                "% SEMELH.",
                                "CLASSIFICAÇÃO",
                                "DIREÇÃO",
                                "EVIDÊNCIA");

                for (String chave : lista) {

                        int ocorrenciasGeral = geral.getOrDefault(chave, 0);

                        int ocorrenciasSemelhantes = semelhante.getOrDefault(chave, 0);

                        /*
                         * Não classifica padrões com poucas ocorrências.
                         * Eles são contabilizados separadamente.
                         */
                        if (ocorrenciasGeral < minimoGeral
                                        || ocorrenciasSemelhantes < minimoSemelhante) {

                                baixaEvidencia++;

                                continue;
                        }

                        double percentualGeral = ocorrenciasGeral * 100.0 / totalGeral;

                        double percentualSemelhante = ocorrenciasSemelhantes * 100.0 / totalSemelhante;

                        double diferenca = Math.abs(
                                        percentualGeral - percentualSemelhante);

                        boolean destaqueGeral = destaquesGerais.contains(chave);

                        boolean destaqueSemelhante = destaquesSemelhantes.contains(chave);

                        String classificacao;

                        /*
                         * Classificação histórica atual.
                         * Mantemos exatamente os critérios existentes.
                         */
                        if (diferenca >= limiteDivergencia) {

                                classificacao = "DIVERGENTE";

                                divergentes++;

                        } else if (destaqueGeral && destaqueSemelhante) {

                                classificacao = "CONSISTENTE";

                                consistentes++;

                        } else if (destaqueGeral || destaqueSemelhante) {

                                classificacao = "ESPECÍFICO";

                                especificos++;

                        } else {

                                classificacao = "SEM DESTAQUE";

                                semDestaque++;
                        }

                        /*
                         * Não imprime padrões sem destaque.
                         */
                        if ("SEM DESTAQUE".equals(classificacao)) {
                                continue;
                        }

                        /*
                         * Direção da divergência.
                         */
                        String direcao;

                        if (diferenca < limiteDivergencia) {

                                direcao = "EQUILIBRADA";

                        } else if (percentualSemelhante > percentualGeral) {

                                direcao = "FAVORECIDA";

                        } else {

                                direcao = "ENFRAQUECIDA";
                        }

                        /*
                         * Avalia o suporte da amostra considerando:
                         * - quantidade de ocorrências;
                         * - total de transições semelhantes;
                         * - margem de incerteza de 95%.
                         */
                        String forcaEvidencia = calcularForcaEvidencia(
                                        ocorrenciasSemelhantes,
                                        totalSemelhante);
                        resultadosCruzados
                .computeIfAbsent(titulo, k -> new HashMap<>())
                .computeIfAbsent(grupo, k -> new HashMap<>())
                .put(
                        chave,
                        new ResultadoComparativo(
                                classificacao,
                                direcao,
                                forcaEvidencia,
                                percentualGeral,
                                percentualSemelhante));

                        /*
                         * Impressão completa.
                         */
                        System.out.printf(
                                        Locale.forLanguageTag("pt-BR"),
                                        "%-25s %8d %8.2f%% %8d %8.2f%% %16s %16s %12s%n",
                                        chave,
                                        ocorrenciasGeral,
                                        percentualGeral,
                                        ocorrenciasSemelhantes,
                                        percentualSemelhante,
                                        classificacao,
                                        direcao,
                                        forcaEvidencia);
                }

                System.out.println("\nRESUMO DA COMPARAÇÃO");

                System.out.println("----------------------------------------------");

                System.out.println("Consistentes: " + consistentes);

                System.out.println("Específicos: " + especificos);

                System.out.println("Divergentes: " + divergentes);

                System.out.println("Sem destaque: " + semDestaque);

                System.out.println("Baixa evidência: " + baixaEvidencia);

                System.out.println("Limite de divergência: "
                                + String.format(
                                                Locale.forLanguageTag("pt-BR"),
                                                "%.2f",
                                                limiteDivergencia)
                                + " pontos percentuais");
        }

        /*
         * Calcula o suporte estatístico da amostra.
         *
         * Utiliza a margem de incerteza de 95%
         * pelo método do intervalo de Wilson.
         */
        private static String calcularForcaEvidencia(
                        int ocorrencias,
                        int total) {

                if (total <= 0 || ocorrencias < 0 || ocorrencias > total) {
                        return "INDEFINIDA";
                }

                /*
                 * Poucas ocorrências representam
                 * uma amostra com suporte fraco.
                 */
                if (ocorrencias < 5) {
                        return "FRACA";
                }

                double z = 1.96;

                double proporcao = ocorrencias / (double) total;

                double zQuadrado = z * z;

                double denominador = 1.0 + zQuadrado / total;

                double margem = z * Math.sqrt(
                                (proporcao * (1.0 - proporcao) / total)
                                                + (zQuadrado / (4.0 * total * total)))
                                / denominador;

                /*
                 * Converte a margem para pontos percentuais.
                 */
                double margemPercentual = margem * 100.0;

                /*
                 * Classifica o suporte considerando
                 * a quantidade de ocorrências e a precisão.
                 */
                if (ocorrencias < 15 || margemPercentual > 8.0) {

                        return "MODERADA";

                }

                return "FORTE";
        }

        /*
         * Obtém os padrões mais frequentes.
         */
        private static Set<String> obterDestaques(
                        Map<String, Integer> dados,
                        int limite) {

                List<Map.Entry<String, Integer>> lista = new ArrayList<>(dados.entrySet());

                lista.sort(
                                Map.Entry.<String, Integer>comparingByValue()
                                                .reversed()
                                                .thenComparing(Map.Entry.comparingByKey()));

                Set<String> destaques = new HashSet<>();

                int quantidade = Math.min(limite, lista.size());

                for (int i = 0; i < quantidade; i++) {

                        destaques.add(lista.get(i).getKey());
                }

                return destaques;
        }

        private static double maiorPercentual(
                        String chave,
                        Map<String, Integer> geral,
                        Map<String, Integer> semelhante,
                        int totalGeral,
                        int totalSemelhante) {

                double percentualGeral = geral.getOrDefault(chave, 0) * 100.0 / totalGeral;

                double percentualSemelhante = semelhante.getOrDefault(chave, 0)
                                * 100.0 / totalSemelhante;

                return Math.max(
                                percentualGeral,
                                percentualSemelhante);
        }

        private static String formatarDezena(int dezena) {

                return String.format("%02d", dezena);
        }

        private static int[] contarLinhas(Concurso concurso) {

                int[] linhas = new int[5];

                for (Integer dezena : concurso.getDezenas()) {

                        if (dezena < 1 || dezena > 25) {
                                continue;
                        }

                        linhas[(dezena - 1) / 5]++;
                }

                return linhas;
        }

        private static int[] contarColunas(Concurso concurso) {

                int[] colunas = new int[5];

                for (Integer dezena : concurso.getDezenas()) {

                        if (dezena < 1 || dezena > 25) {
                                continue;
                        }

                        colunas[(dezena - 1) % 5]++;
                }

                return colunas;
        }

        private static int calcularDistancia(
                        int[] linhasAtuais,
                        int[] linhasAnteriores) {

                int distancia = 0;

                for (int i = 0; i < 5; i++) {

                        distancia += Math.abs(
                                        linhasAtuais[i] - linhasAnteriores[i]);
                }

                return distancia;
        }

        private static String chaveLinhas(Concurso concurso) {

                return formatarChave(contarLinhas(concurso));
        }

        private static String chaveColunas(Concurso concurso) {

                return formatarChave(contarColunas(concurso));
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