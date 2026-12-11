package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String URL = "jdbc:mysql://127.0.0.1:3306/RL";
    private static final String USUARIO = "root";
    //private static final String SENHA = "1234";
    private static final String SENHA = "lilas123";
    //private static final String SENHA = "130607Ma";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}