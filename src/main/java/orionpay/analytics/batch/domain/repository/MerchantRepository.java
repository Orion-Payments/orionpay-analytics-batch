package orionpay.analytics.batch.domain.repository;

import java.time.LocalDate;

public interface MerchantRepository {

    int countActiveByDate(LocalDate date);
}
