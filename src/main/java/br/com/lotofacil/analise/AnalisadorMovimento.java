package br.com.lotofacil.analise;

import br.com.lotofacil.model.Concurso;

import java.util.ArrayList;
import java.util.List;

public class AnalisadorMovimento {

    public void analisar(List<Concurso> concursos) {

        if (concursos == null || concursos.size() < 2) {
            System.out.println("É necessário ter pelo menos 2 concursos.");
            return;
        }

        // Último concurso
        Concurso atual = concursos.get(concursos.size() - 1);

        // Concurso anterior
        Concurso anterior = concursos.get(concursos.size() - 2);

        List<Integer> mantidos = new ArrayList<>();
        List<Integer> sairam = new ArrayList<>();
        List<Integer> entraram = new ArrayList<>();

        // =====================================================
        // 1. MANTIDOS
        // Estavam no concurso anterior e continuam no atual
        // =====================================================
        for (Integer dezena : anterior.getDezenas()) {

            if (atual.getDezenas().contains(dezena)) {
                mantidos.add(dezena);
            }
        }

        // =====================================================
        // 2. SAÍRAM
        // Estavam no anterior, mas não estão no atual
        // =====================================================
        for (Integer dezena : anterior.getDezenas()) {

            if (!atual.getDezenas().contains(dezena)) {
                sairam.add(dezena);
            }
        }

        // =====================================================
        // 3. ENTRARAM
        // Não estavam no anterior, mas apareceram no atual
        // =====================================================
        for (Integer dezena : atual.getDezenas()) {

            if (!anterior.getDezenas().contains(dezena)) {
                entraram.add(dezena);
            }
        }

        // =====================================================
        // EXIBIÇÃO
        // =====================================================

        System.out.println();
        System.out.println("====================================");
        System.out.println("       ANÁLISE DE MOVIMENTO");
        System.out.println("====================================");

        System.out.println(
                "Concurso anterior: " + anterior.getConcurso()
        );

        System.out.println(
                "Concurso atual:    " + atual.getConcurso()
        );

        System.out.println();

        System.out.println(
                "MANTIDOS (" + mantidos.size() + "):"
        );

        System.out.println(mantidos);

        System.out.println();

        System.out.println(
                "SAÍRAM (" + sairam.size() + "):"
        );

        System.out.println(sairam);

        System.out.println();

        System.out.println(
                "ENTRARAM (" + entraram.size() + "):"
        );

        System.out.println(entraram);

        System.out.println();

        System.out.println("====================================");
        System.out.println("RESUMO");
        System.out.println("====================================");

        System.out.println(
                "Mantidos : " + mantidos.size()
        );

        System.out.println(
                "Saíram   : " + sairam.size()
        );

        System.out.println(
                "Entraram : " + entraram.size()
        );

        System.out.println();

        System.out.println(
                "Verificação: "
                + mantidos.size()
                + " + "
                + sairam.size()
                + " = "
                + (mantidos.size() + sairam.size())
        );

        System.out.println(
                "Total do concurso anterior: "
                + anterior.getDezenas().size()
        );

        System.out.println();

        System.out.println(
                "Verificação: "
                + mantidos.size()
                + " + "
                + entraram.size()
                + " = "
                + (mantidos.size() + entraram.size())
        );

        System.out.println(
                "Total do concurso atual: "
                + atual.getDezenas().size()
        );
    }
}