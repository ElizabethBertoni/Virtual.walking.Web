
package poupatempo.controller;

import poupatempo.dao.GuicheTipoAtendimentoDAO;
import poupatempo.model.GuicheTipoAtendimento;

import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/guiches/*")
public class GuicheTipoAtendimentoController extends HttpServlet {

    private final GuicheTipoAtendimentoDAO dao =
        new GuicheTipoAtendimentoDAO();

    private final Gson gson = new Gson();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String caminho = request.getPathInfo();

        if (caminho == null || !caminho.matches("/\\d+/tipos")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"Caminho inválido.\"}"
            );
            return;
        }

        try {

            int guicheId = Integer.parseInt(
                caminho.split("/")[1]
            );

            List<GuicheTipoAtendimento> relacionamentos =
                dao.listarPorGuiche(guicheId);

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(relacionamentos));

        } catch (NumberFormatException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"ID do guichê inválido.\"}"
            );

        } catch (SQLException e) {

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"Erro ao buscar tipos do guichê.\"}"
            );

            e.printStackTrace();
        }
    }
}
