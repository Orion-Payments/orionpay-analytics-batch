package orionpay.analytics.batch.domain.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface ChargebackRepository {

    int countByDate(LocalDate date);
    BigDecimal getVolumeByDate(LocalDate date);
}
