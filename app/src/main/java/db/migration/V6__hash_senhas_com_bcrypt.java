package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Converte credenciais criadas antes do RNF08 sem exigir que o usuário redefina a senha.
 */
public class V6__hash_senhas_com_bcrypt extends BaseJavaMigration {

    private static final String PREFIXO_BCRYPT = "$2";

    @Override
    public void migrate(Context context) throws Exception {
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        var connection = context.getConnection();

        try (PreparedStatement consulta = connection.prepareStatement(
                "SELECT id, senha FROM correntistas");
                ResultSet usuarios = consulta.executeQuery();
                PreparedStatement atualizacao = connection.prepareStatement(
                        "UPDATE correntistas SET senha = ? WHERE id = ?")) {
            while (usuarios.next()) {
                String senha = usuarios.getString("senha");
                if (senha != null && !senha.startsWith(PREFIXO_BCRYPT)) {
                    atualizacao.setString(1, encoder.encode(senha));
                    atualizacao.setLong(2, usuarios.getLong("id"));
                    atualizacao.addBatch();
                }
            }
            atualizacao.executeBatch();
        }
    }
}
