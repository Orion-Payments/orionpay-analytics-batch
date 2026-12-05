package orionpay.analytics.batch.domain.repository;

import orionpay.analytics.batch.domain.model.PaymentMethodVolume;
import orionpay.analytics.batch.domain.model.TopMerchantVolume;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository {

    BigDecimal getTotalVolumeByDate(LocalDate date);
    int countByDate(LocalDate date);
    int countApprovedByDate(LocalDate date);
    BigDecimal getTotalMdrFeeByDate(LocalDate date);
    List<PaymentMethodVolume> getPaymentMethodsVolumeByDate(LocalDate date);
    List<TopMerchantVolume> getTopMerchantsByVolume(LocalDate date, int limit);
}
