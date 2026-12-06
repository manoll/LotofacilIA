package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class AnalisadorCruzamentoDezenasAtual {

    private static class Composicao {

        int mantidas;
        int entradas;
        int saidas;

        Composicao(int mantidas) {
            this.mantidas = mantidas;
            this.entradas = 15 - mantidas;
            this.saidas = 15 - mantidas;
        }

        boolean igual(Composicao outra) {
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

        int ocorrencias;

        // Amostras individuais de cada dezena.
        int[] amostras = new int[26];

        // Quantas vezes apareceu no concurso seguinte.
        int[] proximaPresente = new int[26];

        void registrar(
                Set<Integer> historicoAtual,
                Set<Integer> seguinte,
                Set<Integer> atualReal) {

            ocorrencias++;

            for (int dezena = 1; dezena <= 25; dezena++) {

                boolean presenteHistorico =
                        historicoAtual.contains(dezena);

                boolean presenteAtual =
                        atualReal.contains(dezena);

                /*
                 * Só compara situações equivalentes:
                 *
                 * Se está presente agora, considera apenas
                 * históricos em que também estava presente.
                 *
                 * Se está ausente agora, considera apenas
                 * históricos em que também estava ausente.
                 */

                if (presenteHistorico != presenteAtual) {
                    continue;
                }

                amostras[dezena]++;

                if (seguinte.contains(dezena)) {
                    proximaPresente[dezena]++;
                }
            }
        }
    }

    public static void analisar(List<Concurso> concursos) {

        System.out.println("\n");
        System.out.println("======================================================");
        System.out.println("       CRUZAMENTO DAS DEZENAS COM O HISTÓRICO ATUAL");
        System.out.println("======================================================");

        if (concursos == null || concursos.size() < 3) {
            System.out.println("Histórico insuficiente.");
            return;
        }

        int ultimoIndice = concursos.size() - 1;

        Set<Integer> anterior =
                obterDezenas(concursos.get(ultimoIndice - 1));

        Set<Integer> atual =
                obterDezenas(concursos.get(ultimoIndice));

        Composicao composicaoAtual =
                calcularComposicao(anterior, atual);

        System.out.println("\nÚLTIMA TRANSIÇÃO");
        System.out.println("----------------------------------------------");

        System.out.println(
                "Concurso anterior: "
                        + concursos.get(ultimoIndice - 1).getConcurso()
        );

        System.out.println(
                "Último concurso: "
                        + concursos.get(ultimoIndice).getConcurso()
        );

        System.out.println("Composição: " + composicaoAtual);

        Estatisticas geral = new Estatisticas();

        Map<Integer, Estatisticas> porAno = new TreeMap<>();

        /*
         * Pesquisa transições históricas com a mesma composição.
         * O concurso seguinte precisa ser conhecido.
         */

        for (int i = 1; i < concursos.size() - 1; i++) {

            Set<Integer> historicoAnterior =
                    obterDezenas(concursos.get(i - 1));

            Set<Integer> historicoAtual =
                    obterDezenas(concursos.get(i));

            Set<Integer> historicoSeguinte =
                    obterDezenas(concursos.get(i + 1));

            Composicao composicaoHistorica =
                    calcularComposicao(
                            historicoAnterior,
                            historicoAtual
                    );

            if (!composicaoAtual.igual(composicaoHistorica)) {
                continue;
            }

            // Registra somente situações individuais equivalentes.
            geral.registrar(
                    historicoAtual,
                    historicoSeguinte,
                    atual
            );

            int ano = concursos.get(i + 1)
                    .getDataSorteio()
                    .getYear();

            porAno.putIfAbsent(ano, new Estatisticas());

            porAno.get(ano).registrar(
                    historicoAtual,
                    historicoSeguinte,
                    atual
            );
        }

        System.out.println("\n");
        System.out.println("======================================================");
        System.out.println("RESULTADO DO CRUZAMENTO HISTÓRICO");
        System.out.println("======================================================");

        System.out.println(
                "Composição pesquisada: " + composicaoAtual
        );

        System.out.println(
                "Transições históricas encontradas: "
                        + geral.ocorrencias
        );

        if (geral.ocorrencias == 0) {

            System.out.println(
                    "Não existem ocorrências históricas suficientes."
            );

            return;
        }

        exibirResultado(geral, atual);

        System.out.println("\n");
        System.out.println("======================================================");
        System.out.println("COMPARAÇÃO DO CRUZAMENTO POR ANO");
        System.out.println("======================================================");

        for (Map.Entry<Integer, Estatisticas> entrada
                : porAno.entrySet()) {

            System.out.println("\nANO: " + entrada.getKey());

            Estatisticas estatisticas = entrada.getValue();

            System.out.println(
                    "Transições históricas: "
                            + estatisticas.ocorrencias
            );

            exibirResultado(estatisticas, atual);
        }

        System.out.println("\n");
        System.out.println("======================================================");
        System.out.println("       FIM DO CRUZAMENTO DAS DEZENAS ATUAIS");
        System.out.println("======================================================");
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

        return new Composicao(mantidas);
    }

    private static void exibirResultado(
            Estatisticas estatisticas,
            Set<Integer> dezenasAtuais) {

        System.out.println("\n");

        System.out.println(
                "DEZENA | SITUAÇÃO | AMOSTRAS | COMPORTAMENTO HISTÓRICO"
        );

        System.out.println(
                "--------------------------------------------------------------------------"
        );

        for (int dezena = 1; dezena <= 25; dezena++) {

            int amostras = estatisticas.amostras[dezena];

            int presentes =
                    estatisticas.proximaPresente[dezena];

            int ausentes = amostras - presentes;

            boolean presenteAtual =
                    dezenasAtuais.contains(dezena);

            String situacao;
            String comportamento1;
            String comportamento2;

            if (presenteAtual) {

                situacao = "PRESENTE";

                comportamento1 = "Manteve";
                comportamento2 = "Saiu";

            } else {

                situacao = "AUSENTE";

                comportamento1 = "Entrou";
                comportamento2 = "Continuou ausente";
            }

            if (amostras == 0) {

                System.out.printf(
                        "Dezena %02d | %-8s | %8d | Sem amostras equivalentes%n",
                        dezena,
                        situacao,
                        amostras
                );

                continue;
            }

            double percentualPresente =
                    presentes * 100.0 / amostras;

            double percentualAusente =
                    ausentes * 100.0 / amostras;

            System.out.printf(
                    "Dezena %02d | %-8s | %8d | %-19s: %3d (%6.2f%%) | %-19s: %3d (%6.2f%%)%n",

                    dezena,
                    situacao,
                    amostras,

                    comportamento1,
                    presentes,
                    percentualPresente,

                    comportamento2,
                    ausentes,
                    percentualAusente
            );
        }
    }
}
