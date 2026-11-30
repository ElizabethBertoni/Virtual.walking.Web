
package poupatempo.dao;

import poupatempo.config.ConnectionFactory;
import poupatempo.model.Guiche;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class GuicheDAO {

    public List<Guiche> listarTodos() throws SQLException {

        List<Guiche> guiches = new ArrayList<>();

        String sql = """
            SELECT id, nome, ativo, prioritarias_consecutivas
            FROM guiches
            ORDER BY id
        """;

        try (
            Connection connection = ConnectionFactory.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                Guiche guiche = new Guiche(
                    result.getInt("id"),
                    result.getString("nome"),
                    result.getBoolean("ativo"),
                    result.getInt("prioritarias_consecutivas")
                );

                guiches.add(guiche);
            }
        }

        return guiches;
    }
}
