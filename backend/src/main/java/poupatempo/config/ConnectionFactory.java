
package poupatempo.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private static final String URL =
        "jdbc:mysql://localhost:3306/poupatempo?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true";

    private static final String USER =
        System.getenv("MYSQL_USER");

    private static final String PASSWORD =
        System.getenv("MYSQL_PASSWORD");

    public static Connection getConnection() throws SQLException {

        if (USER == null || PASSWORD == null) {
            throw new SQLException(
                "As variáveis de ambiente do MySQL não foram configuradas."
            );
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "Driver MySQL não encontrado.",
                e
            );
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
