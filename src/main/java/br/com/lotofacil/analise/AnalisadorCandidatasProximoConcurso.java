package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AnalisadorCandidatasProximoConcurso {

    /*
     * Quantidade mínima de amostras para classificar
     * uma dezena como candidata com evidência histórica.
     *
     * Esse valor poderá ser ajustado futuramente.
     */
    private static final int MIN_AMOSTRAS = 20;

    private static class Candidata {

        int dezena;
        boolean presenteAtual;

        int amostras;
        int ocorrenciasFavoraveis;
        int ocorrenciasDesfavoraveis;

        double percentualFavoravel;
        //double percentualDesfavoravel;

        Candidata(int dezena, boolean presenteAtual) {
            this.dezena = dezena;
            this.presenteAtual = presenteAtual;
        }

        void registrar(boolean presenteNoSeguinte) {

            amostras++;

            if (presenteNoSeguinte) {
                ocorrenciasFavoraveis++;
            } else {
                ocorrenciasDesfavoraveis++;
            }
        }

        void calcularPercentuais() {

            if (amostras == 0) {
                return;
            }

            percentualFavoravel =
                    ocorrenciasFavoraveis * 100.0 / amostras;

            //percentualDesfavoravel =
            //        ocorrenciasDesfavoraveis * 100.0 / amostras;
        }

        String getSituacao() {

            return presenteAtual ? "PRESENTE" : "AUSENTE";
        }

        //String getComportamentoFavoravel() {

           // return presenteAtual ? "Manteve" : "Entrou";
       // }

        //String getComportamentoDesfavoravel() {

        //    return presenteAtual ? "Saiu" : "Continuou ausente";
        //}
    }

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

    public static void analisar(List<Concurso> concursos) {

        System.out.println("\n\n");
        System.out.println("======================================================");
        System.out.println("       ANALISADOR DE CANDIDATAS AO PRÓXIMO CONCURSO");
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

        System.out.println("\nCONTEXTO ATUAL");
        System.out.println("----------------------------------------------");

        System.out.println(
                "Último concurso: "
                        + concursos.get(ultimoIndice).getConcurso()
        );

        System.out.println(
                "Concurso anterior: "
                        + concursos.get(ultimoIndice - 1).getConcurso()
        );

        System.out.println(
                "Composição atual: " + composicaoAtual
        );

        // Cria as 25 candidatas.

        Candidata[] candidatas = new Candidata[26];

        for (int dezena = 1; dezena <= 25; dezena++) {

            candidatas[dezena] =
                    new Candidata(
                            dezena,
                            atual.contains(dezena)
                    );
        }

        int transicoesEncontradas = 0;

        /*
         * Procura transições históricas com a mesma composição
         * da última transição real.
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

            transicoesEncontradas++;

            /*
             * Compara também a situação individual de cada dezena.
             *
             * A dezena precisa estar presente ou ausente no histórico
             * da mesma maneira que está no concurso atual.
             */

            for (int dezena = 1; dezena <= 25; dezena++) {

                boolean presenteHistorico =
                        historicoAtual.contains(dezena);

                boolean presenteAtual =
                        atual.contains(dezena);

                if (presenteHistorico != presenteAtual) {
                    continue;
                }

                boolean presenteNoSeguinte =
                        historicoSeguinte.contains(dezena);

                candidatas[dezena].registrar(
                        presenteNoSeguinte
                );
            }
        }

        // Calcula os percentuais individuais.

        List<Candidata> manutencao = new ArrayList<>();
        List<Candidata> entrada = new ArrayList<>();
        List<Candidata> poucaEvidencia = new ArrayList<>();

        for (int dezena = 1; dezena <= 25; dezena++) {

            Candidata candidata = candidatas[dezena];

            candidata.calcularPercentuais();

            if (candidata.amostras < MIN_AMOSTRAS) {

                poucaEvidencia.add(candidata);

            } else if (candidata.presenteAtual) {

                manutencao.add(candidata);

            } else {

                entrada.add(candidata);
            }
        }

        /*
         * Ordena pelas frequências históricas favoráveis.
         * Isso organiza a visualização, não determina o palpite.
         */

        Comparator<Candidata> comparador =
                Comparator.comparingDouble(
                        (Candidata c) -> c.percentualFavoravel
                ).reversed();

        manutencao.sort(comparador);
        entrada.sort(comparador);
        poucaEvidencia.sort(comparador);

        System.out.println("\n");
        System.out.println("======================================================");
        System.out.println("RESUMO DA PESQUISA HISTÓRICA");
        System.out.println("======================================================");

        System.out.println(
                "Transições históricas encontradas: "
                        + transicoesEncontradas
        );

        System.out.println(
                "Candidatas à manutenção: " + manutencao.size()
        );

        System.out.println(
                "Candidatas à entrada: " + entrada.size()
        );

        System.out.println(
                "Com pouca evidência histórica: "
                        + poucaEvidencia.size()
        );

        if (transicoesEncontradas == 0) {

            System.out.println(
                    "\nNenhuma transição histórica equivalente encontrada."
            );

            return;
        }

        exibirGrupo(
                "CANDIDATAS À MANUTENÇÃO",
                "Dezenas presentes no último concurso",
                manutencao
        );

        exibirGrupo(
                "CANDIDATAS À ENTRADA",
                "Dezenas ausentes no último concurso",
                entrada
        );

        exibirGrupo(
                "CANDIDATAS COM POUCA EVIDÊNCIA",
                "Menos de " + MIN_AMOSTRAS + " amostras equivalentes",
                poucaEvidencia
        );

        System.out.println("\n");
        System.out.println("======================================================");
        System.out.println("       FIM DA ANÁLISE DE CANDIDATAS");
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

    private static void exibirGrupo(
            String titulo,
            String descricao,
            List<Candidata> lista) {

        System.out.println("\n\n");
        System.out.println("======================================================");
        System.out.println(titulo);
        System.out.println("======================================================");

        System.out.println(descricao);

        if (lista.isEmpty()) {

            System.out.println("Nenhuma dezena neste grupo.");
            return;
        }

        System.out.printf(
                "%-8s %-9s %-10s %-13s %-13s %-13s%n",
                "DEZENA",
                "SITUAÇÃO",
                "AMOSTRAS",
                "FAVORÁVEIS",
                "DESFAVORÁVEIS",
                "PERCENTUAL"
        );

        System.out.println(
                "--------------------------------------------------------------------------"
        );

        for (Candidata c : lista) {

            System.out.printf(
                    "%02d       %-9s %-10d %-13d %-13d %6.2f%%%n",

                    c.dezena,
                    c.getSituacao(),
                    c.amostras,
                    c.ocorrenciasFavoraveis,
                    c.ocorrenciasDesfavoraveis,
                    c.percentualFavoravel
            );
        }
    }
}