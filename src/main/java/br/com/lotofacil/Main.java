// package br.com.lotofacil;

// import java.sql.Connection;
// import java.sql.SQLException;

// import br.com.lotofacil.conexao.ConexaoMySQL;

// public class Main {

//     public static void main(String[] args) {

//         System.out.println("====================================");
//         System.out.println("          LOTOFÁCIL IA");
//         System.out.println("====================================");

//         try (Connection conexao = ConexaoMySQL.conectar()) {

//             System.out.println("MySQL conectado com sucesso!");

//         } catch (SQLException e) {

//             System.out.println("Erro ao conectar ao MySQL.");

//             e.printStackTrace();
//         }
//     }
// }
//============================inoperante temporario============

package br.com.lotofacil;
import br.com.lotofacil.analise.AnalisadorMovimento;
import br.com.lotofacil.analise.AnalisadorMovimentosHistoricoAmplo;
import br.com.lotofacil.analise.AnalisadorPadroesRetorno;
import br.com.lotofacil.analise.AnalisadorAtrasos;
import br.com.lotofacil.analise.AnalisadorCandidatasProximoConcurso;
import br.com.lotofacil.analise.AnalisadorChavesColunas;
import br.com.lotofacil.analise.AnalisadorChavesLinhas;
import br.com.lotofacil.dao.ConcursoDAO;
import br.com.lotofacil.model.Concurso;
import br.com.lotofacil.analise.AnalisadorRetornos;
import br.com.lotofacil.analise.AnalisadorSequenciaCombinacoes;
import br.com.lotofacil.analise.AnalisadorSequenciasPorAno;
import br.com.lotofacil.analise.AnalisadorTransicoesCruzadasAtual;
import br.com.lotofacil.analise.AnalisadorTransicoesCruzamentoAtual;
import br.com.lotofacil.analise.AnalisadorComportamentoHistorico;
import br.com.lotofacil.analise.AnalisadorComportamentoSucessoresCruzamento;
import br.com.lotofacil.analise.AnalisadorComposicaoHistorica;
import br.com.lotofacil.analise.AnalisadorContextoAtual;
import br.com.lotofacil.analise.AnalisadorCoocorrenciaHistorica;
import br.com.lotofacil.analise.AnalisadorCoocorrenciaPorPeriodo;
import br.com.lotofacil.analise.AnalisadorCruzamentoDezenasAtual;
import br.com.lotofacil.analise.AnalisadorCruzamentoHistorico;
import br.com.lotofacil.analise.AnalisadorCruzamentoLinhasColunas;
import br.com.lotofacil.analise.AnalisadorTransicoesHistoricas;
import br.com.lotofacil.analise.AnalisadorPeriodoAnual;
import br.com.lotofacil.analise.AnalisadorEvolucaoAnual;
import br.com.lotofacil.analise.AnalisadorCruzamentoTendencias;
import br.com.lotofacil.analise.AnalisadorCombinacoesComportamento;
import br.com.lotofacil.analise.AnalisadorDetalhadoCombinacoes;
import br.com.lotofacil.analise.AnalisadorDezenasPorComposicao;
import br.com.lotofacil.analise.AnalisadorDezenasPorMovimentoCruzamento;
import br.com.lotofacil.analise.AnalisadorCombinacoesPorPeriodo;
import br.com.lotofacil.analise.AnalisadorComparativoHistoricoAmplo;
import br.com.lotofacil.analise.AnalisadorComparativoMovimentos;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("          LOTOFÁCIL IA");
        System.out.println("====================================");

        ConcursoDAO dao = new ConcursoDAO();

        List<Concurso> concursos =
                dao.buscarTodos();

        System.out.println();

        System.out.println(
                "Total de concursos no banco: "
                + concursos.size()
        );

        if (!concursos.isEmpty()) {

            Concurso primeiro =
                    concursos.get(0);

            Concurso ultimo =
                    concursos.get(
                            concursos.size() - 1
                    );

            System.out.println(
                    "Primeiro concurso: "
                    + primeiro.getConcurso()
            );

            System.out.println(
                    "Último concurso: "
                    + ultimo.getConcurso()
            );
        }

        AnalisadorAtrasos analisador =new AnalisadorAtrasos();
        analisador.analisar(concursos);

        AnalisadorMovimento movimento = new AnalisadorMovimento();
        movimento.analisar(concursos);

        AnalisadorRetornos retornos = new AnalisadorRetornos();
        retornos.analisar(concursos);

        AnalisadorComportamentoHistorico comportamentoHistorico =
        new AnalisadorComportamentoHistorico();
        comportamentoHistorico.analisar(concursos);

        AnalisadorComposicaoHistorica analisadorComposicao =
        new AnalisadorComposicaoHistorica();
        analisadorComposicao.analisar(concursos);

        AnalisadorTransicoesHistoricas analisadorTransicoes =
        new AnalisadorTransicoesHistoricas();
        analisadorTransicoes.analisar(concursos);

        AnalisadorPadroesRetorno analisadorPadroes =
        new AnalisadorPadroesRetorno();
        analisadorPadroes.analisar(concursos);

        AnalisadorCruzamentoHistorico.analisar(concursos);

        // Analisa os sorteios realizados entre 10 e 20 de julho.
        AnalisadorPeriodoAnual.analisar(
        concursos,
        10, 7,
        20, 7
        );

        AnalisadorEvolucaoAnual.analisar(concursos);

        AnalisadorCruzamentoTendencias.analisar(concursos);

        AnalisadorCombinacoesComportamento.analisar(concursos);

        AnalisadorDetalhadoCombinacoes.analisar(concursos);

        AnalisadorCombinacoesPorPeriodo.analisar(concursos);

        AnalisadorSequenciaCombinacoes.analisar(concursos);

        AnalisadorSequenciasPorAno.analisar(concursos);

        AnalisadorContextoAtual.analisar(concursos);
        
        AnalisadorDezenasPorComposicao.analisar(concursos);

        AnalisadorCruzamentoDezenasAtual.analisar(concursos);

        AnalisadorCandidatasProximoConcurso.analisar(concursos);

        AnalisadorChavesLinhas.analisar(concursos);

        AnalisadorChavesColunas.analisar(concursos);

        AnalisadorCruzamentoLinhasColunas.analisar(concursos);

        AnalisadorTransicoesCruzadasAtual.analisar(concursos);

        AnalisadorTransicoesCruzamentoAtual.analisar(concursos);

        AnalisadorComportamentoSucessoresCruzamento.analisar(concursos);

        AnalisadorDezenasPorMovimentoCruzamento.analisar(concursos);

        AnalisadorComparativoMovimentos.analisar(concursos);

        AnalisadorMovimentosHistoricoAmplo.analisar(concursos);

        AnalisadorComparativoHistoricoAmplo.analisar(concursos);

        AnalisadorCoocorrenciaHistorica.analisar(concursos);

        AnalisadorCoocorrenciaPorPeriodo.analisar(concursos);
    }
}