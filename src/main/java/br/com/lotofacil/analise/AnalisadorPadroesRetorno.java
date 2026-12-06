package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class AnalisadorPadroesRetorno {

    public void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("Historico insuficiente.");
            return;
        }

        Map<Integer, Integer> frequenciaAtrasos = new TreeMap<>();

        Map<String, Integer> frequenciaFaixas = new HashMap<>();

        Map<Integer, Integer> entradasComAtrasoLongo = new TreeMap<>();

        Map<String, Integer> paresQueEntraramJuntos = new HashMap<>();

        int totalTransicoes = 0;
        int totalRetornosClassificados = 0;
        int totalTransicoesComAtrasoLongo = 0;
        int totalRetornosLongos = 0;
        int transicoesComHistoricoIncompleto = 0;

        for (int i = 1; i < concursos.size(); i++) {

            Concurso anterior = concursos.get(i - 1);
            Concurso atual = concursos.get(i);

            // Compara somente concursos consecutivos.
            if (atual.getConcurso() != anterior.getConcurso() + 1) {
                continue;
            }

            List<Integer> dezenasAnteriores = anterior.getDezenas();
            List<Integer> dezenasAtuais = atual.getDezenas();

            if (!concursoValido(dezenasAnteriores)
                    || !concursoValido(dezenasAtuais)) {
                continue;
            }

            Set<Integer> conjuntoAnterior =
                    new HashSet<>(dezenasAnteriores);

            Set<Integer> conjuntoAtual =
                    new HashSet<>(dezenasAtuais);

            List<Integer> dezenasQueEntraram = new ArrayList<>();

            int retornosLongosNaTransicao = 0;
            boolean historicoIncompleto = false;

            for (int dezena : conjuntoAtual) {

                if (!conjuntoAnterior.contains(dezena)) {

                    dezenasQueEntraram.add(dezena);

                    int atraso = calcularAtraso(
                            concursos,
                            i,
                            dezena
                    );

                    if (atraso == -1) {
                        historicoIncompleto = true;
                        continue;
                    }

                    totalRetornosClassificados++;

                    frequenciaAtrasos.put(
                            atraso,
                            frequenciaAtrasos.getOrDefault(atraso, 0) + 1
                    );

                    registrarFaixa(frequenciaFaixas, atraso);

                    if (atraso >= 5) {
                        retornosLongosNaTransicao++;
                        totalRetornosLongos++;
                    }
                }
            }

            if (historicoIncompleto) {
                transicoesComHistoricoIncompleto++;
            }

            // Analisa as transições que tiveram pelo menos
            // um retorno após 5 ou mais concursos de ausência.
            if (retornosLongosNaTransicao > 0) {

                totalTransicoesComAtrasoLongo++;

                int quantidadeEntradas = dezenasQueEntraram.size();

                entradasComAtrasoLongo.put(
                        quantidadeEntradas,
                        entradasComAtrasoLongo.getOrDefault(
                                quantidadeEntradas, 0
                        ) + 1
                );
            }

            // Conta quais dezenas entraram juntas.
            dezenasQueEntraram.sort(Integer::compareTo);

            for (int a = 0; a < dezenasQueEntraram.size(); a++) {

                for (int b = a + 1; b < dezenasQueEntraram.size(); b++) {

                    String par =
                            formatarDezena(dezenasQueEntraram.get(a))
                            + " e "
                            + formatarDezena(dezenasQueEntraram.get(b));

                    paresQueEntraramJuntos.put(
                            par,
                            paresQueEntraramJuntos.getOrDefault(par, 0) + 1
                    );
                }
            }

            totalTransicoes++;
        }

        System.out.println("\n==============================================");
        System.out.println("       ANALISE DE PADROES DE RETORNO");
        System.out.println("==============================================");

        System.out.println(
                "Transicoes analisadas: " + totalTransicoes
        );

        System.out.println(
                "Retornos com historico completo: "
                + totalRetornosClassificados
        );

        System.out.println(
                "Retornos apos 5 ou mais concursos: "
                + totalRetornosLongos
        );

        System.out.println(
                "Transicoes com pelo menos um retorno longo: "
                + totalTransicoesComAtrasoLongo
        );

        System.out.println(
                "Transicoes com historico anterior incompleto: "
                + transicoesComHistoricoIncompleto
        );

        imprimirAtrasos(frequenciaAtrasos, totalRetornosClassificados);

        imprimirRanking(
                "RETORNOS POR FAIXA DE AUSENCIA",
                frequenciaFaixas,
                totalRetornosClassificados
        );

        imprimirRanking(
                "QUANTIDADE DE ENTRADAS QUANDO HOUVE RETORNO LONGO",
                converterMapa(entradasComAtrasoLongo),
                totalTransicoesComAtrasoLongo
        );

        imprimirRanking(
                "DEZENAS QUE MAIS ENTRARAM JUNTAS",
                paresQueEntraramJuntos,
                totalTransicoes
        );
    }

    private int calcularAtraso(
            List<Concurso> concursos,
            int indiceAtual,
            int dezena) {

        int atraso = 0;

        int concursoEsperado =
                concursos.get(indiceAtual).getConcurso() - 1;

        for (int i = indiceAtual - 1; i >= 0; i--) {

            Concurso concursoAnterior = concursos.get(i);

            // Se houver uma lacuna no histórico, não podemos
            // afirmar quantos concursos a dezena ficou ausente.
            if (concursoAnterior.getConcurso() != concursoEsperado) {
                return -1;
            }

            List<Integer> dezenas = concursoAnterior.getDezenas();

            if (!concursoValido(dezenas)) {
                return -1;
            }

            if (dezenas.contains(dezena)) {
                return atraso;
            }

            atraso++;
            concursoEsperado--;
        }

        // A dezena não foi encontrada em todo o histórico disponível.
        return -1;
    }

    private void registrarFaixa(
            Map<String, Integer> mapa,
            int atraso) {

        String faixa;

        if (atraso <= 2) {
            faixa = "Curto (1 a 2)";
        } else if (atraso <= 4) {
            faixa = "Intermediario (3 a 4)";
        } else if (atraso <= 7) {
            faixa = "Longo (5 a 7)";
        } else {
            faixa = "Muito longo (8 ou mais)";
        }

        mapa.put(faixa, mapa.getOrDefault(faixa, 0) + 1);
    }

    private boolean concursoValido(List<Integer> dezenas) {

        if (dezenas == null || dezenas.size() != 15) {
            return false;
        }

        return dezenas.stream()
                .allMatch(d -> d != null && d >= 1 && d <= 25)
                && dezenas.stream().distinct().count() == 15;
    }

    private String formatarDezena(int dezena) {
        return String.format("%02d", dezena);
    }

    private Map<String, Integer> converterMapa(
            Map<Integer, Integer> mapaOriginal) {

        Map<String, Integer> mapa = new HashMap<>();

        for (Map.Entry<Integer, Integer> entrada
                : mapaOriginal.entrySet()) {

            mapa.put(
                    entrada.getKey() + " entradas",
                    entrada.getValue()
            );
        }

        return mapa;
    }

    private void imprimirAtrasos(
            Map<Integer, Integer> dados,
            int total) {

        System.out.println("\n----------------------------------------------");
        System.out.println("FREQUENCIA DE CADA TEMPO DE AUSENCIA");
        System.out.println("----------------------------------------------");

        System.out.printf(
                "%-25s %-15s %-12s%n",
                "ATRASO",
                "OCORRENCIAS",
                "PERCENTUAL"
        );

        for (Map.Entry<Integer, Integer> entrada : dados.entrySet()) {

            double percentual = total == 0
                    ? 0
                    : entrada.getValue() * 100.0 / total;

            System.out.printf(
                    "%-25s %-15d %.2f%%%n",
                    entrada.getKey() + " concurso(s)",
                    entrada.getValue(),
                    percentual
            );
        }
    }

    private void imprimirRanking(
            String titulo,
            Map<String, Integer> dados,
            int total) {

        System.out.println("\n----------------------------------------------");
        System.out.println(titulo);
        System.out.println("----------------------------------------------");

        if (total == 0 || dados.isEmpty()) {
            System.out.println("Nenhum registro encontrado.");
            return;
        }

        List<Map.Entry<String, Integer>> ranking =
                new ArrayList<>(dados.entrySet());

        ranking.sort(
                Comparator.<Map.Entry<String, Integer>>comparingInt(
                        Map.Entry::getValue
                ).reversed()
                .thenComparing(Map.Entry::getKey)
        );

        System.out.printf(
                "%-40s %-15s %-12s%n",
                "COMPOSICAO",
                "OCORRENCIAS",
                "PERCENTUAL"
        );

        for (Map.Entry<String, Integer> entrada : ranking) {

            int ocorrencias = entrada.getValue();

            double percentual =
                    ocorrencias * 100.0 / total;

            System.out.printf(
                    "%-40s %-15d %.2f%%%n",
                    entrada.getKey(),
                    ocorrencias,
                    percentual
            );
        }
    }
}