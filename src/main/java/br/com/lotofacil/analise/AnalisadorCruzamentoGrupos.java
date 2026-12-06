package br.com.lotofacil.analise;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class AnalisadorCruzamentoGrupos {

    private static final int[] GRUPOS = {8, 9, 10};

    public static void analisar(
            Map<String, Map<Integer, Map<String,
                    AnalisadorComparativoHistoricoAmplo.ResultadoComparativo>>> resultados) {

        System.out.println("\n======================================================");
        System.out.println(" CRUZAMENTO ENTRE OS GRUPOS 8, 9 E 10");
        System.out.println("======================================================");

        if (resultados == null || resultados.isEmpty()) {

            System.out.println("Nenhum resultado disponível para cruzamento.");

            return;
        }

        System.out.println("\nMétricas armazenadas: " + resultados.size());

        for (Map.Entry<String, Map<Integer, Map<String,
                AnalisadorComparativoHistoricoAmplo.ResultadoComparativo>>> metricaEntrada
                : resultados.entrySet()) {

            String metrica = metricaEntrada.getKey();

            Map<Integer, Map<String,
                    AnalisadorComparativoHistoricoAmplo.ResultadoComparativo>> grupos =
                    metricaEntrada.getValue();

            System.out.println("\n\n======================================================");
            System.out.println("MÉTRICA: " + metrica);
            System.out.println("======================================================");

            if (grupos == null || grupos.isEmpty()) {

                System.out.println("Nenhum grupo possui resultados.");

                continue;
            }

            Set<String> todasChaves = new TreeSet<>();

            // Reúne todos os padrões encontrados nos três grupos.
            for (int grupo : GRUPOS) {

                Map<String,
                        AnalisadorComparativoHistoricoAmplo.ResultadoComparativo> dados =
                        grupos.get(grupo);

                if (dados != null) {
                    todasChaves.addAll(dados.keySet());
                }
            }

            if (todasChaves.isEmpty()) {

                System.out.println("Nenhum padrão encontrado.");

                continue;
            }

            System.out.println();
            System.out.printf(
                    "%-22s %-34s %-34s %-34s %-28s %-20s%n",
                    "PADRÃO",
                    "GRUPO 8",
                    "GRUPO 9",
                    "GRUPO 10",
                    "CONCORDÂNCIA",
                    "SUPORTE");

            System.out.println(
                    "------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");

            for (String chave : todasChaves) {

                var r8 = buscarResultado(grupos, 8, chave);
                var r9 = buscarResultado(grupos, 9, chave);
                var r10 = buscarResultado(grupos, 10, chave);

                int listados = contarListados(r8, r9, r10);

                int favorecidas = contarDirecao(
                        "FAVORECIDA", r8, r9, r10);

                int enfraquecidas = contarDirecao(
                        "ENFRAQUECIDA", r8, r9, r10);

                int equilibradas = contarDirecao(
                        "EQUILIBRADA", r8, r9, r10);

                int evidenciasAdequadas = contarEvidenciasAdequadas(
                        r8, r9, r10);

                String concordancia = classificarConcordancia(
                        listados,
                        favorecidas,
                        enfraquecidas,
                        equilibradas);

                String suporte = classificarSuporte(
                        listados,
                        evidenciasAdequadas);

                System.out.printf(
                        "%-22s %-34s %-34s %-34s %-28s %-20s%n",
                        chave,
                        formatarResultado(r8),
                        formatarResultado(r9),
                        formatarResultado(r10),
                        concordancia,
                        suporte);
            }

            System.out.println("\nTOTAL DE PADRÕES ANALISADOS: "
                    + todasChaves.size());
        }
    }

    private static AnalisadorComparativoHistoricoAmplo.ResultadoComparativo
            buscarResultado(
                    Map<Integer, Map<String,
                            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo>> grupos,
                    int grupo,
                    String chave) {

        Map<String,
                AnalisadorComparativoHistoricoAmplo.ResultadoComparativo> dados =
                grupos.get(grupo);

        if (dados == null) {
            return null;
        }

        return dados.get(chave);
    }

    private static int contarListados(
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo r8,
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo r9,
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo r10) {

        int total = 0;

        if (r8 != null) total++;
        if (r9 != null) total++;
        if (r10 != null) total++;

        return total;
    }

    private static int contarDirecao(
            String direcao,
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo r8,
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo r9,
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo r10) {

        int total = 0;

        if (possuiDirecao(r8, direcao)) total++;
        if (possuiDirecao(r9, direcao)) total++;
        if (possuiDirecao(r10, direcao)) total++;

        return total;
    }

    private static boolean possuiDirecao(
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo resultado,
            String direcao) {

        return resultado != null
                && normalizar(resultado.direcao).equals(direcao);
    }

    private static int contarEvidenciasAdequadas(
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo r8,
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo r9,
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo r10) {

        int total = 0;

        if (evidenciaAdequada(r8)) total++;
        if (evidenciaAdequada(r9)) total++;
        if (evidenciaAdequada(r10)) total++;

        return total;
    }

    private static boolean evidenciaAdequada(
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo resultado) {

        if (resultado == null || resultado.evidencia == null) {
            return false;
        }

        String evidencia = normalizar(resultado.evidencia);

        return evidencia.equals("MODERADA")
                || evidencia.equals("FORTE");
    }

    private static String classificarConcordancia(
            int listados,
            int favorecidas,
            int enfraquecidas,
            int equilibradas) {

        if (listados == 1) {
            return "SINAL EM 1 GRUPO";
        }

        if (favorecidas > 0 && enfraquecidas > 0) {
            return "CONFLITANTE";
        }

        if (favorecidas == 3) {
            return "FAVORECIDA NOS 3";
        }

        if (enfraquecidas == 3) {
            return "ENFRAQUECIDA NOS 3";
        }

        if (favorecidas >= 2) {
            return "FAVORECIDA EM 2+";
        }

        if (enfraquecidas >= 2) {
            return "ENFRAQUECIDA EM 2+";
        }

        if (equilibradas == listados) {
            return "EQUILIBRADA";
        }

        return "SEM CONCORDÂNCIA";
    }

    private static String classificarSuporte(
            int listados,
            int evidenciasAdequadas) {

        if (listados >= 2 && evidenciasAdequadas >= 2) {
            return "SUPORTE ADEQUADO";
        }

        return "SUPORTE INSUFICIENTE";
    }

    private static String formatarResultado(
            AnalisadorComparativoHistoricoAmplo.ResultadoComparativo resultado) {

        if (resultado == null) {
            return "NAO LISTADO";
        }

        return limitar(resultado.classificacao, 11)
                + "/"
                + limitar(resultado.direcao, 12)
                + "/"
                + limitar(resultado.evidencia, 9);
    }

    private static String limitar(String texto, int tamanho) {

        if (texto == null) {
            return "-";
        }

        if (texto.length() <= tamanho) {
            return texto;
        }

        return texto.substring(0, tamanho);
    }

    private static String normalizar(String texto) {

        if (texto == null) {
            return "";
        }

        return texto.trim().toUpperCase(Locale.ROOT);
    }
}