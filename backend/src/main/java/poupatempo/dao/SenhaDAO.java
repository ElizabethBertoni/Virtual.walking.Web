
package poupatempo.dao;

import poupatempo.config.ConnectionFactory;
import poupatempo.model.Senha;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class SenhaDAO {

    public List<Senha> listarTodas() throws SQLException {

        String sql = """
            SELECT id, numero, tipo_atendimento_id, prioridade,
                   status, guiche_id, criado_em, chamado_em,
                   iniciado_em, finalizado_em
            FROM senhas
            ORDER BY criado_em
        """;

        List<Senha> senhas = new ArrayList<>();

        try (
            Connection conexao = ConnectionFactory.getConnection();
            PreparedStatement stmt = conexao.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery()
        ) {
            while (resultado.next()) {

                Senha senha = new Senha(
                    resultado.getInt("id"),
                    resultado.getString("numero"),
                    resultado.getInt("tipo_atendimento_id"),
                    resultado.getBoolean("prioridade"),
                    resultado.getString("status"),
                    (Integer) resultado.getObject("guiche_id"),
                    resultado.getTimestamp("criado_em"),
                    resultado.getTimestamp("chamado_em"),
                    resultado.getTimestamp("iniciado_em"),
                    resultado.getTimestamp("finalizado_em")
                );

                senhas.add(senha);
            }
        }

        return senhas;
    }

    public boolean iniciarAtendimento(int senhaId, int guicheId)
            throws SQLException {

        String sql = """
            UPDATE senhas
            SET status = 'EM_ATENDIMENTO',
                iniciado_em = CURRENT_TIMESTAMP
            WHERE id = ?
            AND guiche_id = ?
            AND status = 'CHAMADA'
        """;

        try (
            Connection conexao = ConnectionFactory.getConnection();
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {

            stmt.setInt(1, senhaId);
            stmt.setInt(2, guicheId);

            return stmt.executeUpdate() == 1;
        }
    }

    public List<Senha> listarFilaOrdenada(int guicheId) throws SQLException {

        List<Senha> prioritarias = new ArrayList<>();
        List<Senha> normais = new ArrayList<>();
        List<Senha> filaOrdenada = new ArrayList<>();

        int prioritariasConsecutivas;

       try (Connection conexao = ConnectionFactory.getConnection()) {

            // Consulta o contador atual de prioridades do guichê.
            String sqlGuiche = """
                SELECT prioritarias_consecutivas
                FROM guiches
                WHERE id = ?
                AND ativo = TRUE
            """;

            try (PreparedStatement stmt = conexao.prepareStatement(sqlGuiche)) {

                stmt.setInt(1, guicheId);

                try (ResultSet resultado = stmt.executeQuery()) {

                    if (!resultado.next()) {
                        throw new SQLException("Guichê inexistente ou inativo.");
                    }

                    prioritariasConsecutivas =
                        resultado.getInt("prioritarias_consecutivas");
                }
            }

            // Consulta as senhas compatíveis que estão aguardando.
            String sqlSenhas = """
                SELECT s.id, s.numero, s.tipo_atendimento_id,
                    s.prioridade, s.status, s.guiche_id,
                    s.criado_em, s.chamado_em,
                    s.iniciado_em, s.finalizado_em
                FROM senhas s
                INNER JOIN guiche_tipos_atendimento gt
                    ON gt.tipo_atendimento_id = s.tipo_atendimento_id
                WHERE gt.guiche_id = ?
                AND s.status = 'AGUARDANDO'
                ORDER BY s.criado_em, s.id
            """;

            try (PreparedStatement stmt = conexao.prepareStatement(sqlSenhas)) {

                stmt.setInt(1, guicheId);

                try (ResultSet resultado = stmt.executeQuery()) {

                    while (resultado.next()) {

                        Senha senha = new Senha(
                            resultado.getInt("id"),
                            resultado.getString("numero"),
                            resultado.getInt("tipo_atendimento_id"),
                            resultado.getBoolean("prioridade"),
                            resultado.getString("status"),
                            (Integer) resultado.getObject("guiche_id"),
                            resultado.getTimestamp("criado_em"),
                            resultado.getTimestamp("chamado_em"),
                            resultado.getTimestamp("iniciado_em"),
                            resultado.getTimestamp("finalizado_em")
                        );

                        if (senha.isPrioridade()) {
                            prioritarias.add(senha);
                        } else {
                            normais.add(senha);
                        }
                    }
                }
            }
        }

        // Simula a ordem em que chamarProxima() selecionaria as senhas.
        while (!prioritarias.isEmpty() || !normais.isEmpty()) {

            Senha proximaSenha = null;

            if (prioritariasConsecutivas >= 2 && !normais.isEmpty()) {

                proximaSenha = normais.remove(0);

            } else if (!prioritarias.isEmpty()) {

                proximaSenha = prioritarias.remove(0);

            } else if (!normais.isEmpty()) {

                proximaSenha = normais.remove(0);
            }

            if (proximaSenha == null) {
                break;
            }

            filaOrdenada.add(proximaSenha);

            if (proximaSenha.isPrioridade()) {
                prioritariasConsecutivas++;
            } else {
                prioritariasConsecutivas = 0;
            }
        }

        return filaOrdenada;
    }
    
    
    public Integer contarSenhasAFrente(int senhaId) throws SQLException {

        List<Senha> prioritarias = new ArrayList<>();
        List<Senha> normais = new ArrayList<>();

        String sql = """
            SELECT id, numero, tipo_atendimento_id, prioridade,
                status, guiche_id, criado_em, chamado_em,
                iniciado_em, finalizado_em
            FROM senhas
            WHERE status = 'AGUARDANDO'
            ORDER BY criado_em, id
        """;

        try (
            Connection conexao = ConnectionFactory.getConnection();
            PreparedStatement stmt = conexao.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery()
        ) {

            while (resultado.next()) {

                Senha senha = new Senha(
                    resultado.getInt("id"),
                    resultado.getString("numero"),
                    resultado.getInt("tipo_atendimento_id"),
                    resultado.getBoolean("prioridade"),
                    resultado.getString("status"),
                    (Integer) resultado.getObject("guiche_id"),
                    resultado.getTimestamp("criado_em"),
                    resultado.getTimestamp("chamado_em"),
                    resultado.getTimestamp("iniciado_em"),
                    resultado.getTimestamp("finalizado_em")
                );

                if (senha.isPrioridade()) {
                    prioritarias.add(senha);
                } else {
                    normais.add(senha);
                }
            }
        }

        int prioritariasConsecutivas = 0;
        int pessoasAFrente = 0;

        while (!prioritarias.isEmpty() || !normais.isEmpty()) {

            Senha proximaSenha;

            if (prioritariasConsecutivas >= 2 && !normais.isEmpty()) {
                proximaSenha = normais.remove(0);
            } else if (!prioritarias.isEmpty()) {
                proximaSenha = prioritarias.remove(0);
            } else {
                proximaSenha = normais.remove(0);
            }

            if (proximaSenha.getId() == senhaId) {
                return pessoasAFrente;
            }

            pessoasAFrente++;

            if (proximaSenha.isPrioridade()) {
                prioritariasConsecutivas++;
            } else {
                prioritariasConsecutivas = 0;
            }
        }

        return null;
    }

    public Senha chamarProxima(int guicheId) throws SQLException {

        try (Connection conexao = ConnectionFactory.getConnection()) {

            conexao.setAutoCommit(false);

            try {

                // Bloqueia a fila durante a operação.
                String sqlBloqueio = """
                    SELECT id
                    FROM controle_fila
                    WHERE id = 1
                    FOR UPDATE
                """;

                try (
                    PreparedStatement stmt =
                        conexao.prepareStatement(sqlBloqueio);
                    ResultSet resultado = stmt.executeQuery()
                ) {
                    if (!resultado.next()) {
                        throw new SQLException(
                            "Controle da fila não encontrado."
                        );
                    }
                }

                // Verifica se o guichê existe e está ativo.
                String sqlGuiche = """
                    SELECT prioritarias_consecutivas
                    FROM guiches
                    WHERE id = ? AND ativo = TRUE
                    FOR UPDATE
                """;

                int prioritariasConsecutivas;

                try (PreparedStatement stmt =
                        conexao.prepareStatement(sqlGuiche)) {

                    stmt.setInt(1, guicheId);

                    try (ResultSet resultado = stmt.executeQuery()) {

                        if (!resultado.next()) {
                            throw new SQLException(
                                "Guichê não encontrado ou inativo."
                            );
                        }

                        prioritariasConsecutivas =
                            resultado.getInt("prioritarias_consecutivas");
                    }
                }

                Senha proximaSenha = null;

                // Após duas prioritárias, tenta chamar uma normal.
                if (prioritariasConsecutivas >= 2) {
                    proximaSenha = buscarSenhaAguardando(
                        conexao, guicheId, false
                    );
                }

                // Se não houver normal, ou ainda não atingiu duas,
                // dá preferência à fila prioritária.
                if (proximaSenha == null) {
                    proximaSenha = buscarSenhaAguardando(
                        conexao, guicheId, true
                    );
                }

                // Se não houver prioritária, tenta uma normal.
                if (proximaSenha == null) {
                    proximaSenha = buscarSenhaAguardando(
                        conexao, guicheId, false
                    );
                }

                // Não existe senha compatível aguardando.
                if (proximaSenha == null) {
                    conexao.commit();
                    return null;
                }

                // Atualiza a senha e associa ao guichê.
                String sqlAtualizarSenha = """
                    UPDATE senhas
                    SET status = 'CHAMADA',
                        guiche_id = ?,
                        chamado_em = CURRENT_TIMESTAMP
                    WHERE id = ?
                      AND status = 'AGUARDANDO'
                """;

                try (PreparedStatement stmt =
                        conexao.prepareStatement(sqlAtualizarSenha)) {

                    stmt.setInt(1, guicheId);
                    stmt.setInt(2, proximaSenha.getId());

                    if (stmt.executeUpdate() != 1) {
                        throw new SQLException(
                            "Não foi possível chamar a senha."
                        );
                    }
                }

                // Atualiza o contador de prioritárias consecutivas.
                int novoContador = proximaSenha.isPrioridade()
                    ? prioritariasConsecutivas + 1
                    : 0;

                String sqlContador = """
                    UPDATE guiches
                    SET prioritarias_consecutivas = ?
                    WHERE id = ?
                """;

                try (PreparedStatement stmt =
                        conexao.prepareStatement(sqlContador)) {

                    stmt.setInt(1, novoContador);
                    stmt.setInt(2, guicheId);
                    stmt.executeUpdate();
                }

                // Recupera o horário registrado pelo banco.
                String sqlHorario = """
                    SELECT chamado_em
                    FROM senhas
                    WHERE id = ?
                """;

                try (PreparedStatement stmt =
                        conexao.prepareStatement(sqlHorario)) {

                    stmt.setInt(1, proximaSenha.getId());

                    try (ResultSet resultado = stmt.executeQuery()) {
                        if (resultado.next()) {
                            proximaSenha.setChamadoEm(
                                resultado.getTimestamp("chamado_em")
                            );
                        }
                    }
                }

                proximaSenha.setStatus("CHAMADA");
                proximaSenha.setGuicheId(guicheId);

                conexao.commit();

                return proximaSenha;

            } catch (SQLException e) {

                conexao.rollback();
                throw e;
            }
        }
    }

    private Senha buscarSenhaAguardando(
            Connection conexao,
            int guicheId,
            boolean prioridade
    ) throws SQLException {

        String sql = """
            SELECT s.id, s.numero, s.tipo_atendimento_id,
                   s.prioridade, s.status, s.guiche_id,
                   s.criado_em, s.chamado_em,
                   s.iniciado_em, s.finalizado_em
            FROM senhas s
            INNER JOIN guiche_tipos_atendimento gt
                ON gt.tipo_atendimento_id = s.tipo_atendimento_id
            WHERE gt.guiche_id = ?
              AND s.status = 'AGUARDANDO'
              AND s.prioridade = ?
            ORDER BY s.criado_em, s.id
            LIMIT 1
            FOR UPDATE
        """;

        try (PreparedStatement stmt =
                conexao.prepareStatement(sql)) {

            stmt.setInt(1, guicheId);
            stmt.setBoolean(2, prioridade);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (!resultado.next()) {
                    return null;
                }

                return new Senha(
                    resultado.getInt("id"),
                    resultado.getString("numero"),
                    resultado.getInt("tipo_atendimento_id"),
                    resultado.getBoolean("prioridade"),
                    resultado.getString("status"),
                    (Integer) resultado.getObject("guiche_id"),
                    resultado.getTimestamp("criado_em"),
                    resultado.getTimestamp("chamado_em"),
                    resultado.getTimestamp("iniciado_em"),
                    resultado.getTimestamp("finalizado_em")
                );
            }
        }
    }

    public Senha emitir(int tipoAtendimentoId, boolean prioridade)
            throws SQLException {

        String prefixo;

        try (Connection conexao = ConnectionFactory.getConnection()) {

            conexao.setAutoCommit(false);

            try {

                // Bloqueia o controle da fila para evitar números duplicados.
                String sqlBloqueio = """
                    SELECT id
                    FROM controle_fila
                    WHERE id = 1
                    FOR UPDATE
                """;

                try (
                    PreparedStatement stmt =
                        conexao.prepareStatement(sqlBloqueio);
                    ResultSet resultado = stmt.executeQuery()
                ) {
                    if (!resultado.next()) {
                        throw new SQLException(
                            "Registro de controle da fila não encontrado."
                        );
                    }
                }

                // Busca a sigla do tipo de atendimento.
                String sqlTipo = """
                    SELECT sigla
                    FROM tipos_atendimento
                    WHERE id = ? AND ativo = TRUE
                """;

                try (PreparedStatement stmt =
                        conexao.prepareStatement(sqlTipo)) {

                    stmt.setInt(1, tipoAtendimentoId);

                    try (ResultSet resultado = stmt.executeQuery()) {

                        if (!resultado.next()) {
                            throw new SQLException(
                                "Tipo de atendimento não encontrado ou inativo."
                            );
                        }

                        String sigla = resultado.getString("sigla");

                        prefixo = (prioridade ? "P" : "") + sigla + "-";
                    }
                }

                // Descobre o último número emitido para essa categoria.
                String sqlUltimoNumero = """
                    SELECT COALESCE(
                        MAX(CAST(SUBSTRING(numero, ?) AS UNSIGNED)),
                        0
                    ) AS ultimo_numero
                    FROM senhas
                    WHERE numero LIKE ?
                      AND tipo_atendimento_id = ?
                      AND prioridade = ?
                """;

                int ultimoNumero;

                try (PreparedStatement stmt =
                        conexao.prepareStatement(sqlUltimoNumero)) {

                    stmt.setInt(1, prefixo.length() + 1);
                    stmt.setString(2, prefixo + "%");
                    stmt.setInt(3, tipoAtendimentoId);
                    stmt.setBoolean(4, prioridade);

                    try (ResultSet resultado = stmt.executeQuery()) {
                        resultado.next();
                        ultimoNumero = resultado.getInt("ultimo_numero");
                    }
                }

                String numero = prefixo + String.format(
                    "%03d", ultimoNumero + 1
                );

                // Salva a nova senha.
                String sqlInserir = """
                    INSERT INTO senhas (
                        numero,
                        tipo_atendimento_id,
                        prioridade,
                        status
                    )
                    VALUES (?, ?, ?, 'AGUARDANDO')
                """;

                try (PreparedStatement stmt =
                        conexao.prepareStatement(sqlInserir)) {

                    stmt.setString(1, numero);
                    stmt.setInt(2, tipoAtendimentoId);
                    stmt.setBoolean(3, prioridade);

                    stmt.executeUpdate();
                }

                // Recupera o ID e a data de emissão.
                int id;
                Timestamp criadoEm;

                String sqlNovaSenha = """
                    SELECT id, criado_em
                    FROM senhas
                    WHERE id = LAST_INSERT_ID()
                """;

                try (
                    PreparedStatement stmt =
                        conexao.prepareStatement(sqlNovaSenha);
                    ResultSet resultado = stmt.executeQuery()
                ) {
                    if (!resultado.next()) {
                        throw new SQLException(
                            "Não foi possível recuperar a senha emitida."
                        );
                    }

                    id = resultado.getInt("id");
                    criadoEm = resultado.getTimestamp("criado_em");
                }

                conexao.commit();

                return new Senha(
                    id,
                    numero,
                    tipoAtendimentoId,
                    prioridade,
                    "AGUARDANDO",
                    null,
                    criadoEm,
                    null,
                    null,
                    null
                );

            } catch (SQLException e) {

                conexao.rollback();
                throw e;
            }
        }
    }

    public boolean finalizarAtendimento(int senhaId, int guicheId)
            throws SQLException {

        String sql = """
            UPDATE senhas
            SET status = 'FINALIZADA',
                finalizado_em = CURRENT_TIMESTAMP
            WHERE id = ?
            AND guiche_id = ?
            AND status = 'EM_ATENDIMENTO'
        """;

        try (
            Connection conexao = ConnectionFactory.getConnection();
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {

            stmt.setInt(1, senhaId);
            stmt.setInt(2, guicheId);

            return stmt.executeUpdate() == 1;
        }
    }

    public boolean marcarAusente(int senhaId, int guicheId)
            throws SQLException {

        String sql = """
            UPDATE senhas
            SET status = 'AUSENTE'
            WHERE id = ?
            AND guiche_id = ?
            AND status = 'CHAMADA'
        """;

        try (
            Connection conexao = ConnectionFactory.getConnection();
            PreparedStatement stmt = conexao.prepareStatement(sql)
        ) {

            stmt.setInt(1, senhaId);
            stmt.setInt(2, guicheId);

            return stmt.executeUpdate() == 1;
        }
    }
}
