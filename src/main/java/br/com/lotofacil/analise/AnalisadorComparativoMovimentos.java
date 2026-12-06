package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class AnalisadorComparativoMovimentos {

    private static final int[] GRUPOS = {8, 9, 10};

    private static final int LIMITE_PARES = 30;

    private static final int LIMITE_COMPOSICOES = 30;

    private static final double PERCENTUAL_FORTE = 50.0;

    public static void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println(
                    "\nHistórico insuficiente para comparação de movimentos."
            );
            return;
        }

        List<Concurso> historico = new ArrayList<>(concursos);

        historico.sort(
                Comparator.comparingInt(Concurso::getConcurso)
        );

        Concurso ultimo = historico.get(historico.size() - 1);

        String linhaAtual = chaveLinhas(ultimo);

        Map<Integer, ResultadoGrupo> grupos = new LinkedHashMap<>();

        for (int grupo : GRUPOS) {
            grupos.put(grupo, new ResultadoGrupo());
        }

        int totalTransicoes = 0;
        int transicoesFora = 0;

        /*
         * Procura transições anteriores cuja chave de linhas
         * seja igual à chave de linhas do último concurso.
         */
        for (int i = 0; i < historico.size() - 1; i++) {

            Concurso anterior = historico.get(i);
            Concurso sucessor = historico.get(i + 1);

            // Somente concursos consecutivos.
            if (sucessor.getConcurso()
                    != anterior.getConcurso() + 1) {
                continue;
            }

            // Mesma composição de linhas do concurso atual.
            if (!chaveLinhas(anterior).equals(linhaAtual)) {
                continue;
            }

            Set<Integer> dezenasAnteriores =
                    new HashSet<>(anterior.getDezenas());

            Set<Integer> dezenasSucessoras =
                    new HashSet<>(sucessor.getDezenas());

            int mantidas = 0;

            for (Integer dezena : dezenasSucessoras) {

                if (dezenasAnteriores.contains(dezena)) {
                    mantidas++;
                }
            }

            totalTransicoes++;

            ResultadoGrupo resultado = grupos.get(mantidas);

            if (resultado != null) {

                resultado.registrar(
                        dezenasAnteriores,
                        dezenasSucessoras,
                        sucessor
                );

            } else {

                transicoesFora++;
            }
        }

        imprimirCabecalho(
                ultimo,
                linhaAtual,
                totalTransicoes,
                transicoesFora
        );

        /*
         * Mostra quantas transições foram encontradas
         * em cada grupo.
         */
        imprimirResumoGrupos(grupos);

        /*
         * Compara as três categorias de dezenas.
         */
        compararCategoria(
                "DEZENAS MANTIDAS",
                grupos,
                ResultadoGrupo::getMantidas,
                25
        );

        compararCategoria(
                "DEZENAS QUE ENTRARAM",
                grupos,
                ResultadoGrupo::getEntradas,
                25
        );

        compararCategoria(
                "TODAS AS DEZENAS DOS SUCESSORES",
                grupos,
                ResultadoGrupo::getSucessoras,
                25
        );

        /*
         * Compara os pares.
         */
        compararCategoria(
                "PARES DE DEZENAS",
                grupos,
                ResultadoGrupo::getPares,
                LIMITE_PARES
        );

        /*
         * Compara as composições de linhas.
         */
        compararCategoria(
                "COMPOSIÇÕES DE LINHAS",
                grupos,
                ResultadoGrupo::getLinhas,
                LIMITE_COMPOSICOES
        );

        /*
         * Compara as composições de colunas.
         */
        compararCategoria(
                "COMPOSIÇÕES DE COLUNAS",
                grupos,
                ResultadoGrupo::getColunas,
                LIMITE_COMPOSICOES
        );

        /*
         * Compara o cruzamento simultâneo
         * das linhas e colunas.
         */
        compararCategoria(
                "CRUZAMENTO DE LINHAS E COLUNAS",
                grupos,
                ResultadoGrupo::getCruzamentos,
                LIMITE_COMPOSICOES
        );

        System.out.println("\n======================================================");
        System.out.println(" FIM DA ANÁLISE COMPARATIVA DOS MOVIMENTOS");
        System.out.println("======================================================");
    }

    // =====================================================
    // RESULTADO DE CADA GRUPO
    // =====================================================

    private static class ResultadoGrupo {

        private int total;

        private final Map<String, Integer> mantidas =
                new HashMap<>();

        private final Map<String, Integer> entradas =
                new HashMap<>();

        private final Map<String, Integer> sucessoras =
                new HashMap<>();

        private final Map<String, Integer> pares =
                new HashMap<>();

        private final Map<String, Integer> linhas =
                new HashMap<>();

        private final Map<String, Integer> colunas =
                new HashMap<>();

        private final Map<String, Integer> cruzamentos =
                new HashMap<>();

        private void registrar(
                Set<Integer> dezenasAnteriores,
                Set<Integer> dezenasSucessoras,
                Concurso sucessor) {

            total++;

            List<Integer> lista =
                    new ArrayList<>(dezenasSucessoras);

            lista.sort(Integer::compareTo);

            /*
             * Registra dezenas mantidas,
             * entradas e todas as dezenas do sucessor.
             */
            for (Integer dezena : lista) {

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
             * Registra pares que apareceram juntos.
             */
            for (int i = 0; i < lista.size(); i++) {

                for (int j = i + 1; j < lista.size(); j++) {

                    int d1 = lista.get(i);
                    int d2 = lista.get(j);

                    String par =
                            formatarDezena(d1)
                            + " - "
                            + formatarDezena(d2);

                    pares.merge(par, 1, Integer::sum);
                }
            }

            /*
             * Registra composição de linhas e colunas.
             */
            String chaveLinha = chaveLinhas(sucessor);

            String chaveColuna = chaveColunas(sucessor);

            linhas.merge(chaveLinha, 1, Integer::sum);

            colunas.merge(chaveColuna, 1, Integer::sum);

            /*
             * Registra o cruzamento simultâneo.
             */
            String cruzamento =
                    "L[" + chaveLinha + "] C[" + chaveColuna + "]";

            cruzamentos.merge(
                    cruzamento,
                    1,
                    Integer::sum
            );
        }

        private int getTotal() {
            return total;
        }

        private Map<String, Integer> getMantidas() {
            return mantidas;
        }

        private Map<String, Integer> getEntradas() {
            return entradas;
        }

        private Map<String, Integer> getSucessoras() {
            return sucessoras;
        }

        private Map<String, Integer> getPares() {
            return pares;
        }

        private Map<String, Integer> getLinhas() {
            return linhas;
        }

        private Map<String, Integer> getColunas() {
            return colunas;
        }

        private Map<String, Integer> getCruzamentos() {
            return cruzamentos;
        }
    }

    // =====================================================
    // CABEÇALHO
    // =====================================================

    private static void imprimirCabecalho(
            Concurso ultimo,
            String linhaAtual,
            int totalTransicoes,
            int transicoesFora) {

        System.out.println("\n======================================================");
        System.out.println(" ANÁLISE COMPARATIVA DOS MOVIMENTOS");
        System.out.println("======================================================");

        System.out.println("Último concurso: " + ultimo.getConcurso());

        System.out.println("Data: " + ultimo.getDataSorteio());

        System.out.println("Chave de linhas atual: " + linhaAtual);

        System.out.println(
                "\nTotal de transições encontradas: " + totalTransicoes
        );

        System.out.println(
                "Transições fora dos grupos 8, 9 e 10: " + transicoesFora
        );
    }

    // =====================================================
    // RESUMO DOS GRUPOS
    // =====================================================

    private static void imprimirResumoGrupos(
            Map<Integer, ResultadoGrupo> grupos) {

        System.out.println("\n======================================================");
        System.out.println(" RESUMO DAS TRANSIÇÕES");
        System.out.println("======================================================");

        System.out.printf(
                "%-15s %15s %15s%n",
                "GRUPO",
                "TRANSIÇÕES",
                "PERCENTUAL"
        );

        int total = 0;

        for (ResultadoGrupo resultado : grupos.values()) {
            total += resultado.getTotal();
        }

        for (int grupo : GRUPOS) {

            int ocorrencias = grupos.get(grupo).getTotal();

            double percentual = total == 0
                    ? 0
                    : ocorrencias * 100.0 / total;

            System.out.printf(
                    Locale.forLanguageTag("pt-BR"),
                    "%-15s %15d %14.2f%%%n",
                    grupo + " mantidas",
                    ocorrencias,
                    percentual
            );
        }

        System.out.println("\nTotal nos três grupos: " + total);
    }

    // =====================================================
    // COMPARAÇÃO GERAL DAS CATEGORIAS
    // =====================================================

    @FunctionalInterface
    private interface Extrator {

        Map<String, Integer> extrair(ResultadoGrupo resultado);
    }

    private static void compararCategoria(
        String titulo,
        Map<Integer, ResultadoGrupo> grupos,
        Extrator extrator,
        int limite) {

    Map<String, Map<Integer, Integer>> comparacao =
            new HashMap<>();

    // Reúne os padrões dos três grupos.
    for (int grupo : GRUPOS) {

        Map<String, Integer> dados =
                extrator.extrair(grupos.get(grupo));

        for (Map.Entry<String, Integer> entrada
                : dados.entrySet()) {

            comparacao
                    .computeIfAbsent(
                            entrada.getKey(),
                            k -> new HashMap<>()
                    )
                    .put(grupo, entrada.getValue());
        }
    }

    List<ItemComparacao> fortesTres = new ArrayList<>();
    List<ItemComparacao> fortesDois = new ArrayList<>();
    List<ItemComparacao> especificos = new ArrayList<>();
    List<ItemComparacao> insuficientes = new ArrayList<>();

    // Classifica cada padrão pela força em cada grupo.
    for (Map.Entry<String, Map<Integer, Integer>> entrada
            : comparacao.entrySet()) {

        ItemComparacao item = new ItemComparacao(
                entrada.getKey(),
                entrada.getValue()
        );

        int gruposFortes = 0;

        for (int grupo : GRUPOS) {

            int ocorrencias = item.ocorrencias(grupo);

            int total = grupos.get(grupo).getTotal();

            double percentual = total == 0
                    ? 0
                    : ocorrencias * 100.0 / total;

            if (percentual >= PERCENTUAL_FORTE) {
                gruposFortes++;
            }
        }

        switch (gruposFortes) {

            case 3 -> fortesTres.add(item);

            case 2 -> fortesDois.add(item);

            case 1 -> especificos.add(item);

            default -> insuficientes.add(item);
        }
    }

    /*
     * Ordenação:
     * Primeiro, maior quantidade de grupos fortes.
     * Depois, maior percentual combinado.
     * Por último, maior número de ocorrências.
     */
    Comparator<ItemComparacao> comparador =
            Comparator.comparingDouble(
                    (ItemComparacao item) ->
                            item.percentualCombinado(grupos)
            ).reversed()
            .thenComparing(
                    Comparator.comparingInt(
                            ItemComparacao::totalOcorrencias
                    ).reversed()
            )
            .thenComparing(ItemComparacao::getNome);

    fortesTres.sort(comparador);
    fortesDois.sort(comparador);
    especificos.sort(comparador);

    insuficientes.sort(
            Comparator.comparingInt(
                    ItemComparacao::totalOcorrencias
            ).reversed()
            .thenComparing(ItemComparacao::getNome)
    );

    System.out.println("\n\n======================================================");
    System.out.println(" COMPARAÇÃO: " + titulo);
    System.out.println("======================================================");

    imprimirItens(
            "PADRÕES FORTES NOS TRÊS GRUPOS",
            fortesTres,
            grupos,
            limite
    );

    imprimirItens(
            "PADRÕES FORTES EM DOIS GRUPOS",
            fortesDois,
            grupos,
            limite
    );

    imprimirItens(
            "PADRÕES ESPECÍFICOS DE UM GRUPO",
            especificos,
            grupos,
            limite
    );

    imprimirItens(
            "PADRÕES COM FORÇA INSUFICIENTE",
            insuficientes,
            grupos,
            limite
    );

    System.out.println("\nRESUMO DA CLASSIFICAÇÃO");

    System.out.println("----------------------------------------------");

    System.out.println("Total de padrões diferentes: "
            + comparacao.size());

    System.out.println("Fortes nos três grupos: "
            + fortesTres.size());

    System.out.println("Fortes em dois grupos: "
            + fortesDois.size());

    System.out.println("Específicos de um grupo: "
            + especificos.size());

    System.out.println("Força insuficiente: "
            + insuficientes.size());
}

    // =====================================================
    // IMPRESSÃO DOS PADRÕES
    // =====================================================

    private static void imprimirItens(
        String titulo,
        List<ItemComparacao> itens,
        Map<Integer, ResultadoGrupo> grupos,
        int limite) {

    System.out.println("\n" + titulo);

    System.out.println(
            "--------------------------------------------------------------"
    );

    if (itens.isEmpty()) {

        System.out.println("Nenhum padrão encontrado.");

        return;
    }

    System.out.printf(
            "%-25s %8s %8s %8s %10s%n",
            "PADRÃO",
            "GRUPO 8",
            "GRUPO 9",
            "GRUPO 10",
            "GRUPOS"
    );

    int quantidade = Math.min(limite, itens.size());

    for (int i = 0; i < quantidade; i++) {

        ItemComparacao item = itens.get(i);

        int g8 = item.ocorrencias(8);
        int g9 = item.ocorrencias(9);
        int g10 = item.ocorrencias(10);

        System.out.printf(
                "%-25s %8s %8s %8s %10d%n",
                item.getNome(),

                formatarOcorrencia(
                        g8,
                        grupos.get(8).getTotal()
                ),

                formatarOcorrencia(
                        g9,
                        grupos.get(9).getTotal()
                ),

                formatarOcorrencia(
                        g10,
                        grupos.get(10).getTotal()
                ),

                item.quantidadeGruposFortes(grupos)
        );
    }

    if (itens.size() > limite) {

        System.out.println(
                "\nExibidos " + limite
                + " de " + itens.size() + " padrões."
        );
    }
}

    private static String formatarOcorrencia(
            int ocorrencias,
            int total) {

        if (total == 0) {
            return "-";
        }

        return ocorrencias + "/" + total;
    }

    // =====================================================
    // ITEM COMPARATIVO
    // =====================================================

    private static class ItemComparacao {

    private final String nome;

    private final Map<Integer, Integer> ocorrencias;

    private ItemComparacao(
            String nome,
            Map<Integer, Integer> ocorrencias) {

        this.nome = nome;

        this.ocorrencias = ocorrencias;
    }

    private String getNome() {
        return nome;
    }

    private int ocorrencias(int grupo) {

        return ocorrencias.getOrDefault(grupo, 0);
    }

    private int totalOcorrencias() {

        int total = 0;

        for (Integer valor : ocorrencias.values()) {
            total += valor;
        }

        return total;
    }

    private int quantidadeGruposFortes(
            Map<Integer, ResultadoGrupo> grupos) {

        int quantidade = 0;

        for (int grupo : GRUPOS) {

            int total = grupos.get(grupo).getTotal();

            if (total == 0) {
                continue;
            }

            double percentual =
                    ocorrencias(grupo) * 100.0 / total;

            if (percentual >= PERCENTUAL_FORTE) {
                quantidade++;
            }
        }

        return quantidade;
    }

    private double percentualCombinado(
            Map<Integer, ResultadoGrupo> grupos) {

        double soma = 0;

        int quantidade = 0;

        for (int grupo : GRUPOS) {

            int total = grupos.get(grupo).getTotal();

            if (total == 0) {
                continue;
            }

            soma += ocorrencias(grupo) * 100.0 / total;

            quantidade++;
        }

        return quantidade == 0
                ? 0
                : soma / quantidade;
    }
}

    // =====================================================
    // CHAVES DE LINHAS E COLUNAS
    // =====================================================

    private static String chaveLinhas(Concurso concurso) {

        int[] linhas = new int[5];

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena == null || dezena < 1 || dezena > 25) {
                continue;
            }

            int indice = (dezena - 1) / 5;

            linhas[indice]++;
        }

        return formatarChave(linhas);
    }

    private static String chaveColunas(Concurso concurso) {

        int[] colunas = new int[5];

        for (Integer dezena : concurso.getDezenas()) {

            if (dezena == null || dezena < 1 || dezena > 25) {
                continue;
            }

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

    private static String formatarDezena(int dezena) {

        return String.format("%02d", dezena);
    }
}