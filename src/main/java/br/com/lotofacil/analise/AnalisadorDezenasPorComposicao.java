package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class AnalisadorDezenasPorComposicao {

    private static final int MANTIDA = 0;
    private static final int ENTROU = 1;
    private static final int SAIU = 2;
    private static final int AUSENTE = 3;

    private static class Composicao {

        int mantidas;
        int entradas;
        int saidas;

        Composicao(int mantidas, int entradas, int saidas) {
            this.mantidas = mantidas;
            this.entradas = entradas;
            this.saidas = saidas;
        }

        boolean igualA(Composicao outra) {
            return mantidas == outra.mantidas
                    && entradas == outra.entradas
                    && saidas == outra.saidas;
        }

        @Override
        public String toString() {
            return "Mantidas: " + mantidas
                    + " | Entradas: " + entradas
                    + " | Saídas: " + saidas;
        }
    }

    private static class Estatisticas {

        int amostras;

        // [dezena][tipo de movimento]
        int[][] movimentosAtuais = new int[26][4];
        int[][] movimentosSeguintes = new int[26][4];

        void registrar(
                Set<Integer> anterior,
                Set<Integer> atual,
                Set<Integer> seguinte) {

            amostras++;

            for (int dezena = 1; dezena <= 25; dezena++) {

                int movimentoAtual =
                        classificar(anterior, atual, dezena);

                int movimentoSeguinte =
                        classificar(atual, seguinte, dezena);

                movimentosAtuais[dezena][movimentoAtual]++;
                movimentosSeguintes[dezena][movimentoSeguinte]++;
            }
        }
    }

    public static void analisar(List<Concurso> concursos) {

        System.out.println("\n");
        System.out.println("==================================================");
        System.out.println("      ANÁLISE DAS DEZENAS POR COMPOSIÇÃO");
        System.out.println("==================================================");

        if (concursos == null || concursos.size() < 3) {
            System.out.println("Histórico insuficiente.");
            return;
        }

        int ultimoIndice = concursos.size() - 1;

        Set<Integer> penultimo =
                obterDezenas(concursos.get(ultimoIndice - 1));

        Set<Integer> ultimo =
                obterDezenas(concursos.get(ultimoIndice));

        Composicao composicaoAtual =
                calcularComposicao(penultimo, ultimo);

        System.out.println("\nÚLTIMA TRANSIÇÃO");
        System.out.println("----------------------------------------------");

        System.out.println(
                "Concurso anterior: "
                        + concursos.get(ultimoIndice - 1).getConcurso()
        );

        System.out.println(
                "Concurso atual: "
                        + concursos.get(ultimoIndice).getConcurso()
        );

        System.out.println("Composição: " + composicaoAtual);

        exibirMovimentosAtuais(penultimo, ultimo);

        Estatisticas historicoCompleto = new Estatisticas();

        Map<Integer, Estatisticas> estatisticasPorAno =
                new TreeMap<>();

        List<Integer> concursosCorrespondentes = new ArrayList<>();

        /*
         * t representa o índice do concurso que encerra
         * a transição que estamos analisando.
         *
         * Precisamos de t + 1 para conhecer a transição seguinte.
         * Por isso, a última transição não entra nesta contagem.
         */
        for (int t = 1; t < concursos.size() - 1; t++) {

            Set<Integer> anterior =
                    obterDezenas(concursos.get(t - 1));

            Set<Integer> atual =
                    obterDezenas(concursos.get(t));

            Set<Integer> seguinte =
                    obterDezenas(concursos.get(t + 1));

            Composicao composicaoHistorica =
                    calcularComposicao(anterior, atual);

            if (!composicaoHistorica.igualA(composicaoAtual)) {
                continue;
            }

            historicoCompleto.registrar(
                    anterior,
                    atual,
                    seguinte
            );

            int anoSeguinte =
                    concursos.get(t + 1).getDataSorteio().getYear();

            estatisticasPorAno.putIfAbsent(
                    anoSeguinte,
                    new Estatisticas()
            );

            estatisticasPorAno.get(anoSeguinte).registrar(
                    anterior,
                    atual,
                    seguinte
            );

            concursosCorrespondentes.add(
                    concursos.get(t).getConcurso()
            );
        }

        System.out.println("\n");
        System.out.println("==================================================");
        System.out.println("OCORRÊNCIAS HISTÓRICAS DA MESMA COMPOSIÇÃO");
        System.out.println("==================================================");

        System.out.println(
                "Composição procurada: " + composicaoAtual
        );

        System.out.println(
                "Ocorrências com transição seguinte conhecida: "
                        + historicoCompleto.amostras
        );

        System.out.println("\nConcursos correspondentes:");

        if (concursosCorrespondentes.isEmpty()) {
            System.out.println("Nenhuma ocorrência anterior encontrada.");
        } else {
            for (Integer concurso : concursosCorrespondentes) {
                System.out.print(concurso + " ");
            }
            System.out.println();
        }

        if (historicoCompleto.amostras == 0) {
            System.out.println(
                    "\nNão há amostras suficientes para analisar "
                            + "o comportamento individual das dezenas."
            );
            return;
        }

        System.out.println("\n");
        System.out.println("==================================================");
        System.out.println("COMPORTAMENTO DAS DEZENAS NA TRANSIÇÃO");
        System.out.println("==================================================");

        exibirTabela(
                historicoCompleto,
                true,
                "COMPORTAMENTO NAS OCORRÊNCIAS DA COMPOSIÇÃO"
        );

        System.out.println("\n");
        System.out.println("==================================================");
        System.out.println("COMPORTAMENTO DAS DEZENAS NA TRANSIÇÃO SEGUINTE");
        System.out.println("==================================================");

        exibirTabela(
                historicoCompleto,
                false,
                "COMPORTAMENTO DEPOIS DA COMPOSIÇÃO"
        );

        System.out.println("\n");
        System.out.println("==================================================");
        System.out.println("COMPARAÇÃO DO COMPORTAMENTO POR ANO");
        System.out.println("==================================================");

        for (Map.Entry<Integer, Estatisticas> entrada
                : estatisticasPorAno.entrySet()) {

            System.out.println("\nANO: " + entrada.getKey());

            Estatisticas estatisticas = entrada.getValue();

            System.out.println(
                    "Ocorrências com sucessor conhecido: "
                            + estatisticas.amostras
            );

            exibirTabela(
                    estatisticas,
                    false,
                    "COMPORTAMENTO DAS DEZENAS NA TRANSIÇÃO SEGUINTE"
            );
        }

        System.out.println("\n==================================================");
        System.out.println("FIM DA ANÁLISE DAS DEZENAS POR COMPOSIÇÃO");
        System.out.println("==================================================");
    }

    private static Set<Integer> obterDezenas(Concurso concurso) {

        return new HashSet<>(concurso.getDezenas());
    }

    private static Composicao calcularComposicao(
            Set<Integer> anterior,
            Set<Integer> atual) {

        int mantidas = 0;

        for (Integer dezena : atual) {

            if (anterior.contains(dezena)) {
                mantidas++;
            }
        }

        int entradas = 15 - mantidas;
        int saidas = 15 - mantidas;

        return new Composicao(mantidas, entradas, saidas);
    }

    private static int classificar(
            Set<Integer> anterior,
            Set<Integer> atual,
            int dezena) {

        boolean estavaAntes = anterior.contains(dezena);
        boolean estaAgora = atual.contains(dezena);

        if (estavaAntes && estaAgora) {
            return MANTIDA;
        }

        if (!estavaAntes && estaAgora) {
            return ENTROU;
        }

        if (estavaAntes) {
            return SAIU;
        }

        return AUSENTE;
    }

    private static void exibirMovimentosAtuais(
            Set<Integer> anterior,
            Set<Integer> atual) {

        List<Integer> mantidas = new ArrayList<>();
        List<Integer> entradas = new ArrayList<>();
        List<Integer> saidas = new ArrayList<>();

        for (int dezena = 1; dezena <= 25; dezena++) {

            int movimento = classificar(anterior, atual, dezena);

            if (movimento == MANTIDA) {
                mantidas.add(dezena);
            } else if (movimento == ENTROU) {
                entradas.add(dezena);
            } else {
                saidas.add(dezena);
            }
        }

        System.out.println("\nDEZENAS DA ÚLTIMA TRANSIÇÃO");
        System.out.println("----------------------------------------------");
        System.out.println("Mantidas: " + mantidas);
        System.out.println("Entraram: " + entradas);
        System.out.println("Saíram: " + saidas);
    }

    private static void exibirTabela(
        Estatisticas estatisticas,
        boolean transicaoAtual,
        String titulo) {

    System.out.println("\n" + titulo);
    System.out.println("----------------------------------------------------------------");

    System.out.printf(
            "%-8s %13s %13s %13s %13s%n",
            "Dezena", "Mantida", "Entrou", "Saiu", "Ausente"
    );

    System.out.println(
            "----------------------------------------------------------------"
    );

    int[][] dados = transicaoAtual
            ? estatisticas.movimentosAtuais
            : estatisticas.movimentosSeguintes;

    for (int dezena = 1; dezena <= 25; dezena++) {

        System.out.printf(
                "%02d       %5d (%5.1f%%) %5d (%5.1f%%) "
                        + "%5d (%5.1f%%) %5d (%5.1f%%)%n",

                dezena,

                dados[dezena][MANTIDA],
                dados[dezena][MANTIDA] * 100.0 / estatisticas.amostras,

                dados[dezena][ENTROU],
                dados[dezena][ENTROU] * 100.0 / estatisticas.amostras,

                dados[dezena][SAIU],
                dados[dezena][SAIU] * 100.0 / estatisticas.amostras,

                dados[dezena][AUSENTE],
                dados[dezena][AUSENTE] * 100.0 / estatisticas.amostras
        );
    }
}
}