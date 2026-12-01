
package poupatempo.controller;

import poupatempo.config.ConnectionFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

@WebServlet("/api/db-test")
public class DatabaseTestController extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try (Connection connection = ConnectionFactory.getConnection()) {

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(
                "{\"status\":\"ok\",\"message\":\"Conexao com MySQL funcionando!\"}"
            );

        } catch (SQLException e) {

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"" +
                e.getMessage().replace("\"", "'") + "\"}"
                //"{\"status\":\"error\",\"message\":\"Erro ao conectar com MySQL.\"}"
            );

            e.printStackTrace();
        }
    }
}
