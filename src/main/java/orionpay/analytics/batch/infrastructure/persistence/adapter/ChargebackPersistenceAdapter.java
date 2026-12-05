package orionpay.analytics.batch.infrastructure.persistence.adapter;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import orionpay.analytics.batch.domain.repository.ChargebackRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public class ChargebackPersistenceAdapter implements ChargebackRepository {

    private final JdbcTemplate jdbcTemplate;

    public ChargebackPersistenceAdapter(@Qualifier("transactionalDataSource") DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public int countByDate(LocalDate date) {
        // CORREÇÃO: Contando transações com status 'CHARGED_BACK'.
        String sql = "SELECT COUNT(*) FROM core.transaction WHERE DATE(created_at) > ? AND status = 'CHARGED_BACK'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, date);
        return count != null ? count : 0;
    }

    @Override
    public BigDecimal getVolumeByDate(LocalDate date) {
        // CORREÇÃO: Somando o valor de transações com status 'CHARGED_BACK'.
        String sql = "SELECT SUM(amount) FROM core.transaction WHERE DATE(created_at) > ? AND status = 'CHARGED_BACK'";
        BigDecimal volume = jdbcTemplate.queryForObject(sql, BigDecimal.class, date);
        return volume != null ? volume : BigDecimal.ZERO;
    }
}
