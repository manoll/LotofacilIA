package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.List;

public class AnalisadorRetornos {

    public void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("É necessário ter pelo menos 2 concursos.");
            return;
        }

        Concurso atual = concursos.get(concursos.size() - 1);
        Concurso anterior = concursos.get(concursos.size() - 2);

        List<Integer> retornos = new ArrayList<>();

        System.out.println();
        System.out.println("====================================");
        System.out.println("      RETORNOS DE ATRASADOS");
        System.out.println("====================================");

        System.out.println(
                "Concurso anterior: " + anterior.getConcurso()
        );

        System.out.println(
                "Concurso atual:    " + atual.getConcurso()
        );

        System.out.println();

        for (Integer dezena : atual.getDezenas()) {

            // Se estava no concurso anterior,
            // não é retorno. É número mantido.
            if (anterior.getDezenas().contains(dezena)) {
                continue;
            }

            int atrasoAnterior = calcularAtrasoAteConcursoAnterior(
                    concursos,
                    concursos.size() - 2,
                    dezena
            );

            if (atrasoAnterior > 0) {

                retornos.add(dezena);

                System.out.println(
                        String.format(
                                "Dezena %02d → retornou após %d concurso(s) de atraso.",
                                dezena,
                                atrasoAnterior
                        )
                );
            }
        }

        System.out.println();

        System.out.println(
                "Total de retornos de atrasados: "
                        + retornos.size()
        );

        if (retornos.isEmpty()) {

            System.out.println(
                    "Nenhum número atrasado retornou no último concurso."
            );

        } else {

            System.out.println(
                    "Dezenas que retornaram: "
                            + retornos
            );
        }
    }

    private int calcularAtrasoAteConcursoAnterior(
            List<Concurso> concursos,
            int indiceReferencia,
            int dezena) {

        int atraso = 0;

        for (int i = indiceReferencia; i >= 0; i--) {

            Concurso concurso = concursos.get(i);

            if (concurso.getDezenas().contains(dezena)) {
                return atraso;
            }

            atraso++;
        }

        return atraso;
    }
}