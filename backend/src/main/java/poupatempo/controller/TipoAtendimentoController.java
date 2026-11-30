
package poupatempo.controller;

import poupatempo.dao.TipoAtendimentoDAO;
import poupatempo.model.TipoAtendimento;

import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/tipos-atendimento")
public class TipoAtendimentoController extends HttpServlet {

    private final TipoAtendimentoDAO dao = new TipoAtendimentoDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {

            List<TipoAtendimento> tipos = dao.listarTodos();

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(tipos));

        } catch (SQLException e) {

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"Erro ao buscar tipos de atendimento.\"}"
            );

            e.printStackTrace();
        }
    }
}
