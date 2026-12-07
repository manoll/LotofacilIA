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
                public final int ocorrenciasSemelhante;
                public final int ocorrenciasNaoSemelhante;
                public final int totalSemelhante;
                public final int totalNaoSemelhante;
                public final double percentualGeral;
                public final double percentualSemelhante;
                public final double percentualNaoSemelhante;
                public final double diferencaPontosPercentuais;

                /*
                 * Construtor antigo mantido para compatibilidade com outras classes
                 * que eventualmente criem esse resultado diretamente.
                 */
                public ResultadoComparativo(
                                String classificacao,
                                String direcao,
                                String evidencia,
                                double percentualGeral,
                                double percentualSemelhante) {
                        this(classificacao, direcao, evidencia,
                                        0, 0, 0, 0,
                                        percentualGeral, percentualSemelhante, 0.0, 0.0);
                }

                public ResultadoComparativo(
                                String classificacao, String direcao, String evidencia,
                                int ocorrenciasSemelhante, int ocorrenciasNaoSemelhante,
                                int totalSemelhante, int totalNaoSemelhante,
                                double percentualGeral, double percentualSemelhante,
                                double percentualNaoSemelhante, double diferencaPontosPercentuais) {
                        this.classificacao = classificacao;
                        this.direcao = direcao;
                        this.evidencia = evidencia;
                        this.ocorrenciasSemelhante = ocorrenciasSemelhante;
                        this.ocorrenciasNaoSemelhante = ocorrenciasNaoSemelhante;
                        this.totalSemelhante = totalSemelhante;
                        this.totalNaoSemelhante = totalNaoSemelhante;
                        this.percentualGeral = percentualGeral;
                        this.percentualSemelhante = percentualSemelhante;
                        this.percentualNaoSemelhante = percentualNaoSemelhante;
                        this.diferencaPontosPercentuais = diferencaPontosPercentuais;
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

                Map<Integer, DadosGrupo> naoSemelhantes = criarDados();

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

                        } else {

                                naoSemelhantes.get(mantidas).registrar(
                                                dezenasAnteriores,
                                                dezenasSucessoras,
                                                sucessor);
                        }
                }

                imprimirCabecalho(
                                ultimo,
                                transicoesValidas,
                                gerais,
                                semelhantes,
                                naoSemelhantes);

                for (int grupo : GRUPOS) {

                        compararGrupo(
                                        grupo,
                                        gerais.get(grupo),
                                        semelhantes.get(grupo),
                                        naoSemelhantes.get(grupo),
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
                        Map<Integer, DadosGrupo> semelhantes,
                        Map<Integer, DadosGrupo> naoSemelhantes) {

                System.out.println("\\n======================================================");
                System.out.println(" COMPARAÇÃO DOS HISTÓRICOS");
                System.out.println("======================================================");
                System.out.println("Último concurso: " + ultimo.getConcurso());
                System.out.println("Data: " + ultimo.getDataSorteio());
                System.out.println("Transições consecutivas válidas: " + transicoesValidas);
                System.out.println("\\nDISTÂNCIA MÁXIMA ENTRE AS LINHAS: " + DISTANCIA_MAXIMA_LINHAS);
                System.out.println("\\nQUANTIDADE DE TRANSIÇÕES POR GRUPO");
                System.out.println("--------------------------------------------------------------------------------");
                System.out.printf("%-10s %12s %15s %18s%n",
                                "GRUPO", "GERAL", "SEMELHANTES", "NÃO SEMELHANTES");

                for (int grupo : GRUPOS) {
                        System.out.printf("%-10d %12d %15d %18d%n",
                                        grupo, gerais.get(grupo).total,
                                        semelhantes.get(grupo).total,
                                        naoSemelhantes.get(grupo).total);
                }
                System.out.println("\\nComparação principal: SEMELHANTES x NÃO SEMELHANTES.");
                System.out.println("GERAL permanece como referência histórica.");
        }

        /*
         * Compara todas as informações de um grupo.
         */
        private static void compararGrupo(
                        int grupo,
                        DadosGrupo geral,
                        DadosGrupo semelhante,
                        DadosGrupo naoSemelhante,
                        Map<String, Map<Integer, Map<String, ResultadoComparativo>>> resultadosCruzados) {

                System.out.println("\\n\\n======================================================");
                System.out.println(" COMPARAÇÃO DO GRUPO " + grupo);
                System.out.println("======================================================");
                System.out.println("Mantidas: " + grupo);
                System.out.println("Entradas: " + (15 - grupo));
                System.out.println("Saídas: " + (15 - grupo));
                System.out.println("\\nTransições no histórico geral: " + geral.total);
                System.out.println("Transições com linhas semelhantes: " + semelhante.total);
                System.out.println("Transições com linhas NÃO semelhantes: " + naoSemelhante.total);

                if (semelhante.total == 0 || naoSemelhante.total == 0) {
                        System.out.println("\\nNão há amostra nos dois grupos para comparação.");
                        return;
                }

                compararMetrica("DEZENAS MANTIDAS",
                                geral.mantidas, semelhante.mantidas, naoSemelhante.mantidas,
                                geral.total, semelhante.total, naoSemelhante.total,
                                DESTAQUES_DEZENAS, DIFERENCA_DEZENAS, grupo, resultadosCruzados);

                compararMetrica("DEZENAS QUE ENTRARAM",
                                geral.entradas, semelhante.entradas, naoSemelhante.entradas,
                                geral.total, semelhante.total, naoSemelhante.total,
                                DESTAQUES_DEZENAS, DIFERENCA_DEZENAS, grupo, resultadosCruzados);

                compararMetrica("TODAS AS DEZENAS DOS SUCESSORES",
                                geral.sucessoras, semelhante.sucessoras, naoSemelhante.sucessoras,
                                geral.total, semelhante.total, naoSemelhante.total,
                                DESTAQUES_DEZENAS, DIFERENCA_DEZENAS, grupo, resultadosCruzados);

                compararMetrica("PARES DE DEZENAS",
                                geral.pares, semelhante.pares, naoSemelhante.pares,
                                geral.total, semelhante.total, naoSemelhante.total,
                                DESTAQUES_PARES, DIFERENCA_OUTROS, grupo, resultadosCruzados);

                compararMetrica("COMPOSIÇÕES DE LINHAS",
                                geral.linhas, semelhante.linhas, naoSemelhante.linhas,
                                geral.total, semelhante.total, naoSemelhante.total,
                                DESTAQUES_COMPOSICOES, DIFERENCA_OUTROS, grupo, resultadosCruzados);

                compararMetrica("COMPOSIÇÕES DE COLUNAS",
                                geral.colunas, semelhante.colunas, naoSemelhante.colunas,
                                geral.total, semelhante.total, naoSemelhante.total,
                                DESTAQUES_COMPOSICOES, DIFERENCA_OUTROS, grupo, resultadosCruzados);

                compararMetrica("CRUZAMENTOS DE LINHAS E COLUNAS",
                                geral.cruzamentos, semelhante.cruzamentos, naoSemelhante.cruzamentos,
                                geral.total, semelhante.total, naoSemelhante.total,
                                DESTAQUES_COMPOSICOES, DIFERENCA_OUTROS, grupo, resultadosCruzados);
        }

        /*
         * Compara uma métrica entre transições semelhantes e não semelhantes.
         * O histórico geral é exibido apenas como referência.
         */
        private static void compararMetrica(
                        String titulo,
                        Map<String, Integer> geral,
                        Map<String, Integer> semelhante,
                        Map<String, Integer> naoSemelhante,
                        int totalGeral,
                        int totalSemelhante,
                        int totalNaoSemelhante,
                        int limiteDestaques,
                        double limiteDivergencia,
                        int grupo,
                        Map<String, Map<Integer, Map<String, ResultadoComparativo>>> resultadosCruzados) {

                Set<String> destaquesSemelhantes = obterDestaques(semelhante, limiteDestaques);
                Set<String> destaquesNaoSemelhantes = obterDestaques(naoSemelhante, limiteDestaques);

                Set<String> chaves = new TreeSet<>();
                chaves.addAll(geral.keySet());
                chaves.addAll(semelhante.keySet());
                chaves.addAll(naoSemelhante.keySet());

                List<String> lista = new ArrayList<>(chaves);
                lista.sort((a, b) -> {
                        double pa = maiorPercentual(a, semelhante, naoSemelhante,
                                        totalSemelhante, totalNaoSemelhante);
                        double pb = maiorPercentual(b, semelhante, naoSemelhante,
                                        totalSemelhante, totalNaoSemelhante);
                        int comparacao = Double.compare(pb, pa);
                        return comparacao != 0 ? comparacao : a.compareTo(b);
                });

                int favorecidos = 0;
                int enfraquecidos = 0;
                int equilibrados = 0;
                int semDestaque = 0;
                int baixaEvidencia = 0;

                System.out.println("\\n\\n------------------------------------------------------");
                System.out.println(titulo);
                System.out.println("------------------------------------------------------");
                System.out.printf("%-24s %7s %8s %7s %8s %7s %8s %11s %14s %11s%n",
                                "PADRÃO", "GERAL", "% GERAL", "SEMELH.", "% SEM.",
                                "NÃO SEM.", "% NÃO SEM.", "DIF. (PP)", "DIREÇÃO", "EVIDÊNCIA");

                for (String chave : lista) {
                        int og = geral.getOrDefault(chave, 0);
                        int os = semelhante.getOrDefault(chave, 0);
                        int ons = naoSemelhante.getOrDefault(chave, 0);

                        double pg = percentual(og, totalGeral);
                        double ps = percentual(os, totalSemelhante);
                        double pns = percentual(ons, totalNaoSemelhante);
                        double diferenca = ps - pns;

                        boolean destaqueS = destaquesSemelhantes.contains(chave);
                        boolean destaqueNS = destaquesNaoSemelhantes.contains(chave);

                        String direcao;
                        if (Math.abs(diferenca) < limiteDivergencia) {
                                direcao = "EQUILIBRADA";
                                equilibrados++;
                        } else if (diferenca > 0) {
                                direcao = "FAVORECIDA";
                                favorecidos++;
                        } else {
                                direcao = "ENFRAQUECIDA";
                                enfraquecidos++;
                        }

                        String classificacao;
                        if (destaqueS && destaqueNS) {
                                classificacao = "DESTAQUE NOS DOIS";
                        } else if (destaqueS || destaqueNS) {
                                classificacao = "DESTAQUE ESPECÍFICO";
                        } else {
                                classificacao = "SEM DESTAQUE";
                                semDestaque++;
                        }

                        String evidencia = calcularForcaEvidencia(os, totalSemelhante, ons, totalNaoSemelhante);
                        if ("FRACA".equals(evidencia)) {
                                baixaEvidencia++;
                        }

                        ResultadoComparativo resultado = new ResultadoComparativo(
                                        classificacao, direcao, evidencia,
                                        os, ons, totalSemelhante, totalNaoSemelhante,
                                        pg, ps, pns, diferenca);

                        resultadosCruzados
                                        .computeIfAbsent(titulo, k -> new HashMap<>())
                                        .computeIfAbsent(grupo, k -> new HashMap<>())
                                        .put(chave, resultado);

                        if (!"SEM DESTAQUE".equals(classificacao) || !"EQUILIBRADA".equals(direcao)) {
                                System.out.printf(
                                                Locale.forLanguageTag("pt-BR"),
                                                "%-24s %7d %7.2f%% %7d %7.2f%% %7d %7.2f%% %+9.2f %14s %11s%n",
                                                chave, og, pg, os, ps, ons, pns, diferenca, direcao, evidencia);
                        }
                }

                System.out.println("\\nRESUMO DA COMPARAÇÃO");
                System.out.println("----------------------------------------------");
                System.out.println("Favorecidos nas transições semelhantes: " + favorecidos);
                System.out.println("Enfraquecidos nas transições semelhantes: " + enfraquecidos);
                System.out.println("Equilibrados: " + equilibrados);
                System.out.println("Sem destaque: " + semDestaque);
                System.out.println("Padrões exibidos com evidência fraca: " + baixaEvidencia);
                System.out.println("Limite de diferença: "
                                + String.format(Locale.forLanguageTag("pt-BR"), "%.2f", limiteDivergencia)
                                + " pontos percentuais");
        }

        private static double percentual(int ocorrencias, int total) {
                return total <= 0 ? 0.0 : ocorrencias * 100.0 / total;
        }

        /*
         * Compara os intervalos de Wilson de 95% dos dois grupos.
         * Intervalos separados indicam evidência mais consistente de diferença.
         */
        private static String calcularForcaEvidencia(
                        int ocorrenciasSemelhantes, int totalSemelhante,
                        int ocorrenciasNaoSemelhantes, int totalNaoSemelhante) {

                if (totalSemelhante <= 0 || totalNaoSemelhante <= 0) {
                        return "INDEFINIDA";
                }
                if (totalSemelhante < 30 || totalNaoSemelhante < 30
                                || ocorrenciasSemelhantes < 5 || ocorrenciasNaoSemelhantes < 5) {
                        return "FRACA";
                }

                double[] intervaloS = intervaloWilson(ocorrenciasSemelhantes, totalSemelhante);
                double[] intervaloNS = intervaloWilson(ocorrenciasNaoSemelhantes, totalNaoSemelhante);

                boolean separados = intervaloS[1] < intervaloNS[0]
                                || intervaloNS[1] < intervaloS[0];

                return separados ? "FORTE" : "MODERADA";
        }

        private static double[] intervaloWilson(int ocorrencias, int total) {
                double z = 1.96;
                double z2 = z * z;
                double p = ocorrencias / (double) total;
                double denominador = 1.0 + z2 / total;
                double centro = (p + z2 / (2.0 * total)) / denominador;
                double margem = z * Math.sqrt(
                                (p * (1.0 - p) / total) + (z2 / (4.0 * total * total)))
                                / denominador;
                return new double[] { centro - margem, centro + margem };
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
                        Map<String, Integer> semelhante,
                        Map<String, Integer> naoSemelhante,
                        int totalSemelhante,
                        int totalNaoSemelhante) {

                double ps = percentual(semelhante.getOrDefault(chave, 0), totalSemelhante);
                double pns = percentual(naoSemelhante.getOrDefault(chave, 0), totalNaoSemelhante);
                return Math.max(ps, pns);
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