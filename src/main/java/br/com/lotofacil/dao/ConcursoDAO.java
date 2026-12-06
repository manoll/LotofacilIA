package br.com.lotofacil.dao;

import br.com.lotofacil.conexao.ConexaoMySQL;
import br.com.lotofacil.model.Concurso;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConcursoDAO {

    // =========================================================
    // INSERIR OU ATUALIZAR UM CONCURSO
    // =========================================================
    public void inserirOuAtualizar(Concurso concurso) {

        String sql = """
                INSERT INTO concursos (
                    concurso,
                    data_sorteio,
                    d01, d02, d03, d04, d05,
                    d06, d07, d08, d09, d10,
                    d11, d12, d13, d14, d15
                )
                VALUES (
                    ?, ?, ?, ?, ?, ?, ?,
                    ?, ?, ?, ?, ?, ?, ?, ?, ?, ?
                )
                ON DUPLICATE KEY UPDATE
                    data_sorteio = VALUES(data_sorteio),
                    d01 = VALUES(d01),
                    d02 = VALUES(d02),
                    d03 = VALUES(d03),
                    d04 = VALUES(d04),
                    d05 = VALUES(d05),
                    d06 = VALUES(d06),
                    d07 = VALUES(d07),
                    d08 = VALUES(d08),
                    d09 = VALUES(d09),
                    d10 = VALUES(d10),
                    d11 = VALUES(d11),
                    d12 = VALUES(d12),
                    d13 = VALUES(d13),
                    d14 = VALUES(d14),
                    d15 = VALUES(d15)
                """;

        try (
                Connection conexao = ConexaoMySQL.conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {

            stmt.setInt(1, concurso.getConcurso());
            stmt.setDate(
                    2,
                    java.sql.Date.valueOf(concurso.getDataSorteio())
            );

            List<Integer> dezenas = concurso.getDezenas();

            for (int i = 0; i < 15; i++) {
                stmt.setInt(i + 3, dezenas.get(i));
            }

            stmt.executeUpdate();

        } catch (SQLException e) {

            System.out.println(
                    "Erro ao inserir ou atualizar concurso."
            );

            e.printStackTrace();
        }
    }

    // =========================================================
    // BUSCAR TODOS OS CONCURSOS
    // =========================================================
    public List<Concurso> buscarTodos() {

        List<Concurso> concursos = new ArrayList<>();

        String sql = """
                SELECT
                    concurso,
                    data_sorteio,
                    d01, d02, d03, d04, d05,
                    d06, d07, d08, d09, d10,
                    d11, d12, d13, d14, d15
                FROM concursos
                ORDER BY concurso ASC
                """;

        try (
                Connection conexao = ConexaoMySQL.conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {

            while (rs.next()) {

                List<Integer> dezenas = new ArrayList<>();

                for (int i = 1; i <= 15; i++) {

                    String coluna =
                            "d" + String.format("%02d", i);

                    dezenas.add(
                            rs.getInt(coluna)
                    );
                }

                Concurso concurso = new Concurso(
                        rs.getInt("concurso"),
                        rs.getDate("data_sorteio").toLocalDate(),
                        dezenas
                );

                concursos.add(concurso);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Erro ao buscar histórico dos concursos."
            );

            e.printStackTrace();
        }

        return concursos;
    }
}