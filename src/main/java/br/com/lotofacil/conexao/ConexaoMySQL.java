package br.com.lotofacil.conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoMySQL {

    private static final String URL =
            "jdbc:mysql://localhost:3306/lotofacil"
            + "?useSSL=false"
            + "&serverTimezone=America/Sao_Paulo"
            + "&allowPublicKeyRetrieval=true";

    private static final String USUARIO = "manolo";

    private static final String SENHA = "M1l10n4r10$";

    public static Connection conectar() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USUARIO,
                SENHA
        );
    }
}
