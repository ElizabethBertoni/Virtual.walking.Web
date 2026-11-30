
package poupatempo.controller;

import poupatempo.dao.SenhaDAO;
import poupatempo.model.Senha;

import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/api/chamadas/*")
public class ChamadaController extends HttpServlet {

    private final SenhaDAO dao = new SenhaDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            String caminho = request.getPathInfo();

            if (caminho == null || !caminho.matches("/\\d+")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    "{\"status\":\"error\",\"message\":\"ID do guichê inválido.\"}"
                );
                return;
            }

            int guicheId = Integer.parseInt(caminho.substring(1));

            Senha senha = dao.chamarProxima(guicheId);

            if (senha == null) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                return;
            }

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(senha));

        } catch (SQLException e) {

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"Erro ao chamar próxima senha.\"}"
            );

            e.printStackTrace();
        }
    }


    
    @Override
    protected void doPut(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            String caminho = request.getPathInfo();

            if (caminho == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            String[] partes = caminho.substring(1).split("/");

            if (partes.length != 3 ||
                    !partes[0].matches("\\d+") ||
                    !partes[2].matches("\\d+")) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    "{\"status\":\"error\",\"message\":\"Caminho inválido.\"}"
                );
                return;
            }

            int guicheId = Integer.parseInt(partes[0]);
            int senhaId = Integer.parseInt(partes[2]);

            boolean sucesso;

            if ("iniciar".equals(partes[1])) {

                sucesso = dao.iniciarAtendimento(senhaId, guicheId);

                if (!sucesso) {
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                    response.getWriter().write(
                        "{\"status\":\"error\",\"message\":\"Senha não encontrada, já iniciada ou pertence a outro guichê.\"}"
                    );
                    return;
                }

                response.getWriter().write(
                    "{\"status\":\"ok\",\"message\":\"Atendimento iniciado com sucesso.\"}"
                );

            } else if ("ausente".equals(partes[1])) {

                sucesso = dao.marcarAusente(senhaId, guicheId);

                if (!sucesso) {
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                    response.getWriter().write(
                        "{\"status\":\"error\",\"message\":\"Senha não encontrada, não está aguardando comparecimento ou pertence a outro guichê.\"}"
                    );
                    return;
                }

                response.getWriter().write(
                    "{\"status\":\"ok\",\"message\":\"Senha marcada como ausente com sucesso.\"}"
                );

            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(
                    "{\"status\":\"error\",\"message\":\"Operação inválida.\"}"
                );
                return;
            }

            response.setStatus(HttpServletResponse.SC_OK);

        } catch (SQLException e) {

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().write(
                "{\"status\":\"error\",\"message\":\"Erro ao atualizar atendimento.\"}"
            );

            e.printStackTrace();
        }
    }






}
