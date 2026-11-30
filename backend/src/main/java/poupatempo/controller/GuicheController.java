
package poupatempo.controller;

import poupatempo.dao.GuicheDAO;
import poupatempo.model.Guiche;

import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/guiches")
public class GuicheController extends HttpServlet {

    private final GuicheDAO dao = new GuicheDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {

            List<Guiche> guiches = dao.listarTodos();

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(guiches));

        } catch (SQLException e) {

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"Erro ao buscar guichês.\"}"
            );

            e.printStackTrace();
        }
    }
}
