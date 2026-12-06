package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.List;

public class AnalisadorAtrasos {

    public void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.isEmpty()) {

            System.out.println(
                    "Nenhum concurso encontrado."
            );

            return;
        }

        System.out.println();
        System.out.println("====================================");
        System.out.println("        ANÁLISE DE ATRASOS");
        System.out.println("====================================");

        Concurso ultimo =
                concursos.get(concursos.size() - 1);

        System.out.println(
                "Último concurso: "
                + ultimo.getConcurso()
        );

        System.out.println(
                "Data: "
                + ultimo.getDataSorteio()
        );

        System.out.println();

        for (int dezena = 1; dezena <= 25; dezena++) {

            int atraso =
                    calcularAtraso(
                            concursos,
                            dezena
                    );

            System.out.printf(
                    "Dezena %02d → atraso: %d concurso(s)%n",
                    dezena,
                    atraso
            );
        }
    }

    private int calcularAtraso(
            List<Concurso> concursos,
            int dezena
    ) {

        int atraso = 0;

        // Começa do concurso mais recente
        // e caminha para trás.

        for (
                int i = concursos.size() - 1;
                i >= 0;
                i--
        ) {

            Concurso concurso =
                    concursos.get(i);

            if (
                    concurso.getDezenas()
                            .contains(dezena)
            ) {

                return atraso;
            }

            atraso++;
        }

        return atraso;
    }
}
