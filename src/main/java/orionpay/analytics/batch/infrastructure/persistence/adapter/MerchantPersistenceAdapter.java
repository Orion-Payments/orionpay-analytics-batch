package orionpay.analytics.batch.infrastructure.persistence.adapter;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import orionpay.analytics.batch.domain.repository.MerchantRepository;
import orionpay.analytics.batch.infrastructure.persistence.JdbcHelper;

import javax.sql.DataSource;
import java.time.LocalDate;

@Repository
public class MerchantPersistenceAdapter implements MerchantRepository {

    private final JdbcTemplate jdbcTemplate;

    public MerchantPersistenceAdapter(@Qualifier("transactionalDataSource") DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public int countActiveByDate(LocalDate date) {
        String sql = "SELECT COUNT(DISTINCT merchant_id) FROM core.transaction WHERE DATE(created_at) > ?";
        return JdbcHelper.queryForObjectOrGetDefault(jdbcTemplate, sql, Integer.class, 0, date);
    }
}
