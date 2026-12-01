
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@WebServlet("/api/senhas/*")
public class SenhaController extends HttpServlet {

    private final SenhaDAO senhaDAO = new SenhaDAO();
    private final Gson gson = new Gson();

    /*
     * Consulta todas as senhas.
     */
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        configurarResposta(response);

        String caminho = request.getPathInfo();

        try {

            // GET /api/senhas/fila?guicheId=2
            if ("/fila".equals(caminho)) {

                String parametroGuiche = request.getParameter("guicheId");

                int guicheId;

                try {
                    guicheId = Integer.parseInt(parametroGuiche);
                } catch (NumberFormatException e) {
                    enviarErro(response,
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Informe um guicheId válido.");
                    return;
                }

                if (guicheId <= 0) {
                    enviarErro(response,
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Informe um guicheId válido.");
                    return;
                }

                List<Senha> fila = senhaDAO.listarFilaOrdenada(guicheId);

                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write(gson.toJson(fila));

                return;
            }

            // GET /api/senhas/{id}/a-frente
            Pattern padrao = Pattern.compile("/(\\d+)/a-frente");
            Matcher matcher = caminho == null
                ? null
                : padrao.matcher(caminho);

            if (matcher != null && matcher.matches()) {

                int senhaId = Integer.parseInt(matcher.group(1));

                if (senhaId <= 0) {
                    enviarErro(response,
                        HttpServletResponse.SC_BAD_REQUEST,
                        "ID da senha inválido.");
                    return;
                }

                Integer pessoasAFrente =
                    senhaDAO.contarSenhasAFrente(senhaId);

                if (pessoasAFrente == null) {
                    enviarErro(response,
                        HttpServletResponse.SC_NOT_FOUND,
                        "Senha não encontrada na fila de espera.");
                    return;
                }

                JsonObject resultado = new JsonObject();

                resultado.addProperty("senhaId", senhaId);
                resultado.addProperty("pessoasAFrente", pessoasAFrente);

                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write(gson.toJson(resultado));

                return;
            }

            // GET /api/senhas
            if (caminho != null && !caminho.equals("/")) {
                enviarErro(response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "Rota não encontrada.");
                return;
            }

            List<Senha> senhas = senhaDAO.listarTodas();

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(senhas));

        } catch (SQLException e) {

            e.printStackTrace();

            enviarErro(response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erro ao consultar as senhas.");
        }
    }

    /*
     * Emite uma senha ou chama a próxima senha.
     */
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        configurarResposta(response);

        String caminho = request.getPathInfo();

        // POST /api/senhas/chamar-proxima
        if ("/chamar-proxima".equals(caminho)) {
            chamarProxima(request, response);
            return;
        }

        // POST /api/senhas
        if (caminho != null && !caminho.equals("/")) {
            enviarErro(response, HttpServletResponse.SC_NOT_FOUND,
                "Rota não encontrada.");
            return;
        }

        emitirSenha(request, response);
    }

    /*
     * Emite uma nova senha.
     */
    private void emitirSenha(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        try {
            JsonObject dados = gson.fromJson(
                request.getReader(),
                JsonObject.class
            );

            if (dados == null
                    || !dados.has("tipoAtendimentoId")
                    || !dados.has("prioridade")
                    || !dados.get("tipoAtendimentoId").isJsonPrimitive()
                    || !dados.get("tipoAtendimentoId")
                        .getAsJsonPrimitive().isNumber()
                    || !dados.get("prioridade").isJsonPrimitive()
                    || !dados.get("prioridade")
                        .getAsJsonPrimitive().isBoolean()) {

                enviarErro(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Informe tipoAtendimentoId e prioridade corretamente.");
                return;
            }

            int tipoAtendimentoId =
                dados.get("tipoAtendimentoId").getAsInt();

            boolean prioridade =
                dados.get("prioridade").getAsBoolean();

            if (tipoAtendimentoId <= 0) {
                enviarErro(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Tipo de atendimento inválido.");
                return;
            }

            Senha senha = senhaDAO.emitir(
                tipoAtendimentoId,
                prioridade
            );

            response.setStatus(HttpServletResponse.SC_CREATED);
            response.getWriter().write(gson.toJson(senha));

        } catch (JsonParseException | IllegalStateException e) {

            enviarErro(response,
                HttpServletResponse.SC_BAD_REQUEST,
                "JSON inválido.");

        } catch (SQLException e) {

            e.printStackTrace();

            enviarErro(response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Não foi possível emitir a senha.");
        }
    }

    /*
     * Chama a próxima senha compatível com o guichê.
     */
    private void chamarProxima(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        try {
            JsonObject dados = gson.fromJson(
                request.getReader(),
                JsonObject.class
            );

            Integer guicheId = obterGuicheId(dados);

            if (guicheId == null) {
                enviarErro(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Informe um guicheId válido.");
                return;
            }

            Senha senha = senhaDAO.chamarProxima(guicheId);

            response.setStatus(HttpServletResponse.SC_OK);

            // Retorna a senha ou null quando a fila estiver vazia.
            response.getWriter().write(gson.toJson(senha));

        } catch (JsonParseException | IllegalStateException e) {

            enviarErro(response,
                HttpServletResponse.SC_BAD_REQUEST,
                "JSON inválido.");

        } catch (SQLException e) {

            e.printStackTrace();

            enviarErro(response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Não foi possível chamar a próxima senha.");
        }
    }
    private void listarFila(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        String parametroGuiche = request.getParameter("guicheId");

        try {

            if (parametroGuiche == null) {
                enviarErro(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Informe um guicheId válido.");
                return;
            }

            int guicheId = Integer.parseInt(parametroGuiche);

            if (guicheId <= 0) {
                enviarErro(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Informe um guicheId válido.");
                return;
            }

            List<Senha> fila = senhaDAO.listarFilaOrdenada(guicheId);

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(fila));

        } catch (NumberFormatException e) {

            enviarErro(response,
                HttpServletResponse.SC_BAD_REQUEST,
                "guicheId deve ser um número válido.");

        } catch (SQLException e) {

            e.printStackTrace();

            enviarErro(response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Não foi possível consultar a fila.");
        }
    }


    /*
     * Inicia, finaliza ou marca uma senha como ausente.
     */
    @Override
    protected void doPut(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        configurarResposta(response);

        String caminho = request.getPathInfo();

        Pattern padrao = Pattern.compile(
            "/(\\d+)/(iniciar|finalizar|ausente)"
        );

        if (caminho == null) {
            enviarErro(response,
                HttpServletResponse.SC_NOT_FOUND,
                "Rota não encontrada.");
            return;
        }

        Matcher matcher = padrao.matcher(caminho);

        if (!matcher.matches()) {
            enviarErro(response,
                HttpServletResponse.SC_NOT_FOUND,
                "Rota não encontrada.");
            return;
        }

        int senhaId = Integer.parseInt(matcher.group(1));
        String operacao = matcher.group(2);

        try {
            JsonObject dados = gson.fromJson(
                request.getReader(),
                JsonObject.class
            );

            Integer guicheId = obterGuicheId(dados);

            if (senhaId <= 0 || guicheId == null) {
                enviarErro(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Informe senhaId e guicheId válidos.");
                return;
            }

            boolean sucesso;

            switch (operacao) {

                case "iniciar":
                    sucesso = senhaDAO.iniciarAtendimento(
                        senhaId, guicheId
                    );
                    break;

                case "finalizar":
                    sucesso = senhaDAO.finalizarAtendimento(
                        senhaId, guicheId
                    );
                    break;

                case "ausente":
                    sucesso = senhaDAO.marcarAusente(
                        senhaId, guicheId
                    );
                    break;

                default:
                    enviarErro(response,
                        HttpServletResponse.SC_NOT_FOUND,
                        "Operação não encontrada.");
                    return;
            }

            if (!sucesso) {
                enviarErro(response,
                    HttpServletResponse.SC_CONFLICT,
                    "Não foi possível realizar a operação. "
                    + "Verifique o status da senha e o guichê.");
                return;
            }

            response.setStatus(HttpServletResponse.SC_OK);

            JsonObject resultado = new JsonObject();
            resultado.addProperty("sucesso", true);
            resultado.addProperty(
                "mensagem", "Operação realizada com sucesso."
            );

            response.getWriter().write(gson.toJson(resultado));

        } catch (JsonParseException | IllegalStateException e) {

            enviarErro(response,
                HttpServletResponse.SC_BAD_REQUEST,
                "JSON inválido.");

        } catch (SQLException e) {

            e.printStackTrace();

            enviarErro(response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Não foi possível atualizar a senha.");
        }
    }

    /*
     * Extrai e valida o guicheId do JSON.
     */
    private Integer obterGuicheId(JsonObject dados) {

        if (dados == null
                || !dados.has("guicheId")
                || !dados.get("guicheId").isJsonPrimitive()
                || !dados.get("guicheId")
                    .getAsJsonPrimitive().isNumber()) {
            return null;
        }

        int guicheId = dados.get("guicheId").getAsInt();

        return guicheId > 0 ? guicheId : null;
    }

    /*
     * Configura o formato das respostas.
     */
    private void configurarResposta(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }

    /*
     * Envia uma resposta de erro em JSON.
     */
    private void enviarErro(
            HttpServletResponse response,
            int status,
            String mensagem) throws IOException {

        response.setStatus(status);

        JsonObject erro = new JsonObject();
        erro.addProperty("erro", mensagem);

        response.getWriter().write(gson.toJson(erro));
    }
}
