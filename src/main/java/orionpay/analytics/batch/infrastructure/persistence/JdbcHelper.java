package orionpay.analytics.batch.infrastructure.persistence;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.lang.Nullable;

import java.util.Optional;

public final class JdbcHelper {

    private JdbcHelper() {
        // Classe utilitária não deve ser instanciada
    }

    /**
     * Executa uma query que deve retornar um único objeto e lida com resultados nulos.
     *
     * @param jdbcTemplate O template a ser usado.
     * @param sql A query SQL.
     * @param requiredType O tipo do objeto de retorno.
     * @param defaultValue O valor padrão a ser retornado se a query não encontrar nada.
     * @param args Os argumentos da query.
     * @param <T> O tipo genérico do resultado.
     * @return O resultado da query ou o valor padrão.
     */
    public static <T> T queryForObjectOrGetDefault(
            JdbcTemplate jdbcTemplate,
            String sql,
            Class<T> requiredType,
            T defaultValue,
            Object... args
    ) {
        // Usamos Optional para evitar a verificação explícita de nulo
        return Optional.ofNullable(jdbcTemplate.queryForObject(sql, requiredType, args))
                .orElse(defaultValue);
    }
}
