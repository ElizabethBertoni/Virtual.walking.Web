
package poupatempo.controller;

import poupatempo.dao.SenhaDAO;
import poupatempo.model.Senha;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/senhas")
public class SenhaController extends HttpServlet {

    private final SenhaDAO senhaDAO = new SenhaDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            List<Senha> senhas = senhaDAO.listarTodas();

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(senhas));

        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().write(
                "{\"erro\":\"Erro ao consultar as senhas.\"}"
            );

            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            JsonObject dados = gson.fromJson(
                request.getReader(),
                JsonObject.class
            );

            if (dados == null
                    || !dados.has("tipoAtendimentoId")
                    || !dados.has("prioridade")
                    || !dados.get("tipoAtendimentoId").isJsonPrimitive()
                    || !dados.get("tipoAtendimentoId").getAsJsonPrimitive().isNumber()
                    || !dados.get("prioridade").isJsonPrimitive()
                    || !dados.get("prioridade").getAsJsonPrimitive().isBoolean()) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    "{\"erro\":\"Informe tipoAtendimentoId e prioridade corretamente.\"}"
                );
                return;
            }

            int tipoAtendimentoId =
                dados.get("tipoAtendimentoId").getAsInt();

            boolean prioridade =
                dados.get("prioridade").getAsBoolean();

            if (tipoAtendimentoId <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    "{\"erro\":\"Tipo de atendimento inválido.\"}"
                );
                return;
            }

            Senha senha = senhaDAO.emitir(
                tipoAtendimentoId,
                prioridade
            );

            response.setStatus(HttpServletResponse.SC_CREATED);
            response.getWriter().write(gson.toJson(senha));

        } catch (JsonParseException | IllegalStateException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "{\"erro\":\"JSON inválido.\"}"
            );

        } catch (SQLException e) {

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(
                "{\"erro\":\"Não foi possível emitir a senha.\"}"
            );

            e.printStackTrace();
        }
    }
}
