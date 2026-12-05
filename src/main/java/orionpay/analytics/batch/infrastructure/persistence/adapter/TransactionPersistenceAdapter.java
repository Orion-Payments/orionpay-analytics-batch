package orionpay.analytics.batch.infrastructure.persistence.adapter;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import orionpay.analytics.batch.domain.model.PaymentMethodVolume;
import orionpay.analytics.batch.domain.model.TopMerchantVolume;
import orionpay.analytics.batch.domain.repository.TransactionRepository;
import orionpay.analytics.batch.infrastructure.persistence.JdbcHelper;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Repository
public class TransactionPersistenceAdapter implements TransactionRepository {

    private final JdbcTemplate jdbcTemplate;

    public TransactionPersistenceAdapter(@Qualifier("transactionalDataSource") DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }
    @Override
    public BigDecimal getTotalVolumeByDate(LocalDate date) {
        String sql = "SELECT SUM(amount) FROM core.transaction WHERE DATE(created_at) > ?";
        return JdbcHelper.queryForObjectOrGetDefault(jdbcTemplate, sql, BigDecimal.class, BigDecimal.ZERO, date);
    }

    @Override
    public int countByDate(LocalDate date) {
        String sql = "SELECT COUNT(*) FROM core.transaction WHERE DATE(created_at) > ?";
        return JdbcHelper.queryForObjectOrGetDefault(jdbcTemplate, sql, Integer.class, 0, date);
    }

    @Override
    public int countApprovedByDate(LocalDate date) {
        String sql = "SELECT COUNT(*) FROM core.transaction WHERE DATE(created_at) > ? AND status = 'APPROVED'";
        return JdbcHelper.queryForObjectOrGetDefault(jdbcTemplate, sql, Integer.class, 0, date);
    }

    @Override
    public BigDecimal getTotalMdrFeeByDate(LocalDate date) {
        String sql = "SELECT SUM(se.mdr_amount) FROM ops.settlement_entry se " +
                     "JOIN core.transaction t ON se.transaction_id = t.id " +
                     "WHERE DATE(t.created_at) > ?";
        return JdbcHelper.queryForObjectOrGetDefault(jdbcTemplate, sql, BigDecimal.class, BigDecimal.ZERO, date);
    }

    @Override
    public List<PaymentMethodVolume> getPaymentMethodsVolumeByDate(LocalDate date) {
        String sql = "SELECT product_type, SUM(amount) as volume " +
                     "FROM core.transaction " +
                     "WHERE DATE(created_at) > ? " +
                     "GROUP BY product_type";
        return jdbcTemplate.query(sql, this::mapRowToPaymentMethodVolume, date);
    }

    @Override
    public List<TopMerchantVolume> getTopMerchantsByVolume(LocalDate date, int limit) {
        String sql = "SELECT t.merchant_id, m.legal_name, SUM(t.amount) as volume " +
                     "FROM core.transaction t " +
                     "JOIN core.merchant m ON t.merchant_id = m.id " +
                     "WHERE DATE(t.created_at) > ? " +
                     "GROUP BY t.merchant_id, m.legal_name " +
                     "ORDER BY volume DESC " +
                     "LIMIT ?";
        return jdbcTemplate.query(sql, this::mapRowToTopMerchantVolume, date, limit);
    }

    private PaymentMethodVolume mapRowToPaymentMethodVolume(ResultSet rs, int rowNum) throws SQLException {
        return new PaymentMethodVolume(
                rs.getString("product_type"),
                rs.getBigDecimal("volume")
        );
    }

    private TopMerchantVolume mapRowToTopMerchantVolume(ResultSet rs, int rowNum) throws SQLException {
        return new TopMerchantVolume(
                rs.getString("merchant_id"),
                rs.getString("legal_name"),
                rs.getBigDecimal("volume")
        );
    }
}
