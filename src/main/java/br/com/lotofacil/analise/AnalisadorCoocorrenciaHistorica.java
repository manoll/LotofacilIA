package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

public class AnalisadorCoocorrenciaHistorica {

    private static final int TOTAL_DEZENAS = 25;

    private static final int DEZENAS_POR_CONCURSO = 15;

    private static final int TAMANHO_MINIMO = 2;

    private static final int TAMANHO_MAXIMO = 7;

    private static final int LIMITE_EXEMPLOS = 10;

    private static final Locale LOCAL = new Locale("pt", "BR");

    /*
     * Classificações estatísticas.
     */
    private static final String MUITO_BAIXA = "MUITO BAIXA";
    private static final String BAIXA = "BAIXA";
    private static final String MEDIA = "MEDIA";
    private static final String ALTA = "ALTA";
    private static final String MUITO_ALTA = "MUITO ALTA";

    /*
     * Resultado individual de uma combinação.
     */
    public static class Resultado {

        public final String combinacao;

        public final int tamanho;

        public final int ocorrencias;

        public final double percentual;

        public final double esperado;

        public final double diferenca;

        public final double indice;

        public final double desvioPadrao;

        public final double zScore;

        public final String classificacao;

        public Resultado(
                String combinacao,
                int tamanho,
                int ocorrencias,
                double percentual,
                double esperado,
                double diferenca,
                double indice,
                double desvioPadrao,
                double zScore,
                String classificacao
        ) {
            this.combinacao = combinacao;
            this.tamanho = tamanho;
            this.ocorrencias = ocorrencias;
            this.percentual = percentual;
            this.esperado = esperado;
            this.diferenca = diferenca;
            this.indice = indice;
            this.desvioPadrao = desvioPadrao;
            this.zScore = zScore;
            this.classificacao = classificacao;
        }
    }

    /*
     * Resultado geral da análise.
     *
     * Guarda as ocorrências de todas as combinações encontradas.
     * Também permite consultar uma combinação posteriormente.
     */
    public static class ResultadoAnalise {

        private final Map<String, Integer> ocorrencias;

        private final int totalConcursos;

        private ResultadoAnalise(
                Map<String, Integer> ocorrencias,
                int totalConcursos
        ) {
            this.ocorrencias = Collections.unmodifiableMap(
                    new HashMap<>(ocorrencias)
            );

            this.totalConcursos = totalConcursos;
        }

        public int getTotalConcursos() {
            return totalConcursos;
        }

        public Map<String, Integer> getOcorrencias() {
            return ocorrencias;
        }

        /*
         * Consulta uma combinação pelo texto.
         *
         * Exemplo:
         * buscarCombinacao("01-05-10")
         */
        public Resultado buscarCombinacao(String combinacao) {

            if (combinacao == null || combinacao.isBlank()) {
                return null;
            }

            String chave = normalizarChave(combinacao);

            if (chave == null) {
                return null;
            }

            int tamanho = chave.split("-").length;

            if (tamanho < TAMANHO_MINIMO
                    || tamanho > TAMANHO_MAXIMO) {
                return null;
            }

            int quantidade = ocorrencias.getOrDefault(chave, 0);

            return criarResultado(
                    chave,
                    tamanho,
                    quantidade,
                    totalConcursos
            );
        }

        /*
         * Consulta uma combinação usando uma lista de dezenas.
         *
         * Exemplo:
         * buscarCombinacao(List.of(1, 5, 10))
         */
        public Resultado buscarCombinacao(List<Integer> dezenas) {

            if (dezenas == null) {
                return null;
            }

            TreeSet<Integer> ordenadas = new TreeSet<>(dezenas);

            if (ordenadas.size() != dezenas.size()) {
                return null;
            }

            if (ordenadas.size() < TAMANHO_MINIMO
                    || ordenadas.size() > TAMANHO_MAXIMO) {
                return null;
            }

            for (int dezena : ordenadas) {
                if (dezena < 1 || dezena > TOTAL_DEZENAS) {
                    return null;
                }
            }

            String chave = formatarCombinacao(
                    new ArrayList<>(ordenadas)
            );

            return buscarCombinacao(chave);
        }
    }

    /*
     * Estrutura interna para contar os resultados de cada classe.
     */
    private static class GrupoClassificacao {

        private final String nome;

        private final List<Resultado> exemplos = new ArrayList<>();

        private long quantidade;

        private GrupoClassificacao(String nome) {
            this.nome = nome;
        }
    }

    /*
     * Ponto de entrada principal.
     */
    public static ResultadoAnalise analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.isEmpty()) {
            System.out.println(
                    "Nenhum concurso foi informado para análise."
            );

            return new ResultadoAnalise(
                    new HashMap<>(),
                    0
            );
        }

        System.out.println();
        System.out.println("======================================================");
        System.out.println(" ANÁLISE DE COOCORRÊNCIA HISTÓRICA");
        System.out.println("======================================================");

        /*
         * Ordena os concursos.
         */
        List<Concurso> ordenados = new ArrayList<>(concursos);

        ordenados.sort(
                Comparator.comparingInt(Concurso::getConcurso)
        );

        /*
         * Mapa com as ocorrências históricas.
         */
        Map<String, Integer> ocorrencias = new HashMap<>();

        int concursosValidos = 0;

        int concursosInvalidos = 0;

        /*
         * Primeira etapa:
         * contar todas as combinações que apareceram nos concursos.
         */
        for (Concurso concurso : ordenados) {

            if (concurso == null || concurso.getDezenas() == null) {
                concursosInvalidos++;
                continue;
            }

            TreeSet<Integer> dezenasUnicas =
                    new TreeSet<>(concurso.getDezenas());

            if (!concursoValido(dezenasUnicas)) {
                concursosInvalidos++;
                continue;
            }

            concursosValidos++;

            List<Integer> dezenas =
                    new ArrayList<>(dezenasUnicas);

            for (int tamanho = TAMANHO_MINIMO;
                 tamanho <= TAMANHO_MAXIMO;
                 tamanho++) {

                gerarCombinacoes(
                        dezenas,
                        tamanho,
                        0,
                        new ArrayList<>(),
                        ocorrencias
                );
            }
        }

        System.out.println(
                "Concursos recebidos: " + concursos.size()
        );

        System.out.println(
                "Concursos válidos: " + concursosValidos
        );

        System.out.println(
                "Concursos inválidos: " + concursosInvalidos
        );

        System.out.println();

        if (concursosValidos == 0) {

            System.out.println(
                    "Não existem concursos válidos para análise."
            );

            return new ResultadoAnalise(
                    ocorrencias,
                    0
            );
        }

        /*
         * Segunda etapa:
         * classificar todas as combinações matematicamente possíveis.
         *
         * Inclusive combinações com zero ocorrências.
         */
        imprimirClassificacoes(concursosValidos, ocorrencias);

        /*
         * Retorna os dados para consultas futuras.
         */
        return new ResultadoAnalise(
                ocorrencias,
                concursosValidos
        );
    }

    /*
     * Verifica se o concurso possui exatamente 15 dezenas
     * distintas e dentro do intervalo de 1 a 25.
     */
    private static boolean concursoValido(
            TreeSet<Integer> dezenas
    ) {

        if (dezenas.size() != DEZENAS_POR_CONCURSO) {
            return false;
        }

        for (int dezena : dezenas) {

            if (dezena < 1 || dezena > TOTAL_DEZENAS) {
                return false;
            }
        }

        return true;
    }

    /*
     * Gera combinações a partir das dezenas sorteadas
     * e incrementa as ocorrências no mapa.
     */
    private static void gerarCombinacoes(
            List<Integer> dezenas,
            int tamanho,
            int inicio,
            List<Integer> atual,
            Map<String, Integer> ocorrencias
    ) {

        if (atual.size() == tamanho) {

            String chave = formatarCombinacao(atual);

            ocorrencias.merge(chave, 1, Integer::sum);

            return;
        }

        for (int i = inicio;
             i < dezenas.size();
             i++) {

            atual.add(dezenas.get(i));

            gerarCombinacoes(
                    dezenas,
                    tamanho,
                    i + 1,
                    atual,
                    ocorrencias
            );

            atual.remove(atual.size() - 1);
        }
    }

    /*
     * Percorre todas as combinações possíveis de 1 a 25.
     *
     * A contagem histórica é consultada no mapa.
     * Quando não existe uma ocorrência, utiliza zero.
     */
    private static void classificarCombinacoes(
            List<Integer> universo,
            int tamanho,
            int inicio,
            List<Integer> atual,
            int totalConcursos,
            Map<String, Integer> ocorrencias,
            GrupoClassificacao[] grupos
    ) {

        if (atual.size() == tamanho) {

            String chave = formatarCombinacao(atual);

            int quantidade = ocorrencias.getOrDefault(
                    chave,
                    0
            );

            Resultado resultado = criarResultado(
                    chave,
                    tamanho,
                    quantidade,
                    totalConcursos
            );

            GrupoClassificacao grupo =
                    buscarGrupo(resultado.classificacao, grupos);

            grupo.quantidade++;

            adicionarExemplo(grupo, resultado);

            return;
        }

        for (int i = inicio;
             i < universo.size();
             i++) {

            atual.add(universo.get(i));

            classificarCombinacoes(
                    universo,
                    tamanho,
                    i + 1,
                    atual,
                    totalConcursos,
                    ocorrencias,
                    grupos
            );

            atual.remove(atual.size() - 1);
        }
    }

    /*
     * Executa a classificação separadamente para cada tamanho.
     */
    private static void imprimirClassificacoes(
            int totalConcursos,
            Map<String, Integer> ocorrencias
    ) {

        List<Integer> universo = new ArrayList<>();

        for (int dezena = 1;
             dezena <= TOTAL_DEZENAS;
             dezena++) {

            universo.add(dezena);
        }

        long totalPossivelGeral = 0;

        long totalClassificadoGeral = 0;

        System.out.println();
        System.out.println("======================================================");
        System.out.println(" CLASSIFICAÇÃO ESTATÍSTICA DAS COMBINAÇÕES");
        System.out.println("======================================================");

        for (int tamanho = TAMANHO_MINIMO;
             tamanho <= TAMANHO_MAXIMO;
             tamanho++) {

            GrupoClassificacao[] grupos = {

                    new GrupoClassificacao(MUITO_BAIXA),

                    new GrupoClassificacao(BAIXA),

                    new GrupoClassificacao(MEDIA),

                    new GrupoClassificacao(ALTA),

                    new GrupoClassificacao(MUITO_ALTA)
            };

            long totalPossivel = calcularQuantidadeCombinacoes(
                    TOTAL_DEZENAS,
                    tamanho
            );

            classificarCombinacoes(
                    universo,
                    tamanho,
                    0,
                    new ArrayList<>(),
                    totalConcursos,
                    ocorrencias,
                    grupos
            );

            System.out.println();
            System.out.println("------------------------------------------------------");
            System.out.println(
                    " COMBINAÇÕES DE " + tamanho + " DEZENAS"
            );
            System.out.println("------------------------------------------------------");

            System.out.println(
                    "Combinações possíveis: " + totalPossivel
            );

            long totalClassificado = 0;

            for (GrupoClassificacao grupo : grupos) {
                totalClassificado += grupo.quantidade;
            }

            System.out.println(
                    "Combinações classificadas: " + totalClassificado
            );

            System.out.println();

            for (GrupoClassificacao grupo : grupos) {

                imprimirGrupo(
                        grupo,
                        totalPossivel
                );
            }

            totalPossivelGeral += totalPossivel;

            totalClassificadoGeral += totalClassificado;
        }

        System.out.println();
        System.out.println("======================================================");
        System.out.println(" RESUMO GERAL");
        System.out.println("======================================================");

        System.out.println(
                "Total de combinações possíveis: "
                        + totalPossivelGeral
        );

        System.out.println(
                "Total de combinações classificadas: "
                        + totalClassificadoGeral
        );

        System.out.println(
                "Combinações não classificadas: "
                        + (totalPossivelGeral - totalClassificadoGeral)
        );

        System.out.println("======================================================");
    }

    /*
     * Imprime a quantidade e os exemplos de cada classificação.
     */
    private static void imprimirGrupo(
            GrupoClassificacao grupo,
            long totalPossivel
    ) {

        double percentual = totalPossivel == 0
                ? 0
                : grupo.quantidade * 100.0 / totalPossivel;

        System.out.println();
        System.out.printf(
                LOCAL,
                "%s: %d combinações (%.2f%%)%n",
                grupo.nome,
                grupo.quantidade,
                percentual
        );

        if (grupo.exemplos.isEmpty()) {

            System.out.println("  Nenhuma combinação.");

            return;
        }

        System.out.println(
                "  COMBINAÇÃO       OCORRÊNCIAS   ESPERADO   Z-SCORE"
        );

        for (Resultado resultado : grupo.exemplos) {

            System.out.printf(
                    LOCAL,
                    "  %-17s %7d       %8.2f   %7.3f%n",
                    resultado.combinacao,
                    resultado.ocorrencias,
                    resultado.esperado,
                    resultado.zScore
            );
        }
    }

    /*
     * Mantém somente os melhores exemplos de cada grupo.
     *
     * Isso evita guardar 726 mil objetos Resultado na memória.
     */
    private static void adicionarExemplo(
            GrupoClassificacao grupo,
            Resultado resultado
    ) {

        grupo.exemplos.add(resultado);

        grupo.exemplos.sort(
                comparadorDoGrupo(grupo.nome)
        );

        if (grupo.exemplos.size() > LIMITE_EXEMPLOS) {

            grupo.exemplos.remove(
                    grupo.exemplos.size() - 1
            );
        }
    }

    /*
     * Define quais combinações aparecem como exemplos.
     */
    private static Comparator<Resultado> comparadorDoGrupo(
            String classificacao
    ) {

        switch (classificacao) {

            case MUITO_BAIXA:
            case BAIXA:

                return Comparator.comparingDouble(
                        resultado -> resultado.zScore
                );

            case MEDIA:

                return Comparator.comparingDouble(
                        resultado -> Math.abs(resultado.zScore)
                );

            case ALTA:
            case MUITO_ALTA:

                return Comparator.comparingDouble(
                        (Resultado resultado) -> resultado.zScore
                ).reversed();

            default:

                return Comparator.comparingDouble(
                        resultado -> resultado.zScore
                );
        }
    }

    /*
     * Localiza o grupo correspondente à classificação.
     */
    private static GrupoClassificacao buscarGrupo(
            String classificacao,
            GrupoClassificacao[] grupos
    ) {

        for (GrupoClassificacao grupo : grupos) {

            if (grupo.nome.equals(classificacao)) {
                return grupo;
            }
        }

        throw new IllegalStateException(
                "Classificação desconhecida: " + classificacao
        );
    }

    /*
     * Calcula as métricas estatísticas de uma combinação.
     */
    private static Resultado criarResultado(
            String combinacao,
            int tamanho,
            int ocorrencias,
            int totalConcursos
    ) {

        double probabilidade = calcularProbabilidade(tamanho);

        double esperado = totalConcursos * probabilidade;

        double percentual = totalConcursos == 0
                ? 0
                : ocorrencias * 100.0 / totalConcursos;

        double diferenca = ocorrencias - esperado;

        /*
         * Variância da distribuição binomial:
         *
         * N * p * (1 - p)
         */
        double variancia = totalConcursos
                * probabilidade
                * (1.0 - probabilidade);

        double desvioPadrao = Math.sqrt(variancia);

        double zScore = desvioPadrao == 0
                ? 0
                : diferenca / desvioPadrao;

        double indice = esperado == 0
                ? 0
                : ocorrencias / esperado;

        String classificacao = classificarZScore(zScore);

        return new Resultado(
                combinacao,
                tamanho,
                ocorrencias,
                percentual,
                esperado,
                diferenca,
                indice,
                desvioPadrao,
                zScore,
                classificacao
        );
    }

    /*
     * Probabilidade teórica de uma combinação específica
     * de tamanho K aparecer em um sorteio de 15 entre 25.
     *
     * Exemplo para uma dupla:
     *
     * (15 / 25) * (14 / 24)
     */
    private static double calcularProbabilidade(int tamanho) {

        double probabilidade = 1.0;

        for (int i = 0; i < tamanho; i++) {

            probabilidade *=
                    (double) (DEZENAS_POR_CONCURSO - i)
                            / (TOTAL_DEZENAS - i);
        }

        return probabilidade;
    }

    /*
     * Classifica o Z-score.
     */
    private static String classificarZScore(double zScore) {

        if (zScore < -2.0) {
            return MUITO_BAIXA;
        }

        if (zScore < -1.0) {
            return BAIXA;
        }

        if (zScore <= 1.0) {
            return MEDIA;
        }

        if (zScore <= 2.0) {
            return ALTA;
        }

        return MUITO_ALTA;
    }

    /*
     * Calcula C(n, k).
     *
     * Exemplo:
     * C(25, 2) = 300
     */
    private static long calcularQuantidadeCombinacoes(
            int universo,
            int tamanho
    ) {

        if (tamanho < 0 || tamanho > universo) {
            return 0;
        }

        if (tamanho == 0 || tamanho == universo) {
            return 1;
        }

        int k = Math.min(tamanho, universo - tamanho);

        long resultado = 1;

        for (int i = 1; i <= k; i++) {

            resultado = resultado * (universo - k + i) / i;
        }

        return resultado;
    }

    /*
     * Formata uma combinação:
     *
     * [1, 5, 10] -> 01-05-10
     */
    private static String formatarCombinacao(
            List<Integer> dezenas
    ) {

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < dezenas.size(); i++) {

            if (i > 0) {
                sb.append("-");
            }

            sb.append(
                    String.format(
                            LOCAL,
                            "%02d",
                            dezenas.get(i)
                    )
            );
        }

        return sb.toString();
    }

    /*
     * Normaliza uma chave recebida para consulta.
     *
     * Aceita, por exemplo:
     * 01-05-10
     * 1-5-10
     */
    private static String normalizarChave(String combinacao) {

        try {

            String[] partes = combinacao.trim().split("-");

            TreeSet<Integer> dezenas = new TreeSet<>();

            for (String parte : partes) {

                int dezena = Integer.parseInt(parte.trim());

                if (dezena < 1 || dezena > TOTAL_DEZENAS) {
                    return null;
                }

                if (!dezenas.add(dezena)) {
                    return null;
                }
            }

            if (dezenas.size() != partes.length) {
                return null;
            }

            return formatarCombinacao(
                    new ArrayList<>(dezenas)
            );

        } catch (NumberFormatException e) {

            return null;
        }
    }
}