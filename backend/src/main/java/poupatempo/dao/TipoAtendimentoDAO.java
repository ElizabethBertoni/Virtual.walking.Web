
package poupatempo.dao;

import poupatempo.config.ConnectionFactory;
import poupatempo.model.TipoAtendimento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class TipoAtendimentoDAO {

    public List<TipoAtendimento> listarTodos() throws SQLException {

        List<TipoAtendimento> tipos = new ArrayList<>();

        String sql = """
            SELECT id, nome, sigla, ativo
            FROM tipos_atendimento
            ORDER BY nome
        """;

        try (
            Connection connection = ConnectionFactory.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                TipoAtendimento tipo = new TipoAtendimento(
                    result.getInt("id"),
                    result.getString("nome"),
                    result.getString("sigla"),
                    result.getBoolean("ativo")
                );

                tipos.add(tipo);
            }
        }

        return tipos;
    }

}
