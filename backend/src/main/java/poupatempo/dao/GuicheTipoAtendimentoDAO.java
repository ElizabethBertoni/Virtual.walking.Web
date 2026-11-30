
package poupatempo.dao;

import poupatempo.config.ConnectionFactory;
import poupatempo.model.GuicheTipoAtendimento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class GuicheTipoAtendimentoDAO {

    public List<GuicheTipoAtendimento> listarPorGuiche(
            int guicheId
    ) throws SQLException {

        List<GuicheTipoAtendimento> relacionamentos = new ArrayList<>();

        String sql = """
            SELECT guiche_id, tipo_atendimento_id
            FROM guiche_tipos_atendimento
            WHERE guiche_id = ?
            ORDER BY tipo_atendimento_id
        """;

        try (
            Connection connection = ConnectionFactory.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, guicheId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    GuicheTipoAtendimento relacionamento =
                        new GuicheTipoAtendimento(
                            result.getInt("guiche_id"),
                            result.getInt("tipo_atendimento_id")
                        );

                    relacionamentos.add(relacionamento);
                }
            }
        }

        return relacionamentos;
    }
}
