package orionpay.analytics.batch.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record DailyKpiSummary(
    LocalDate summaryDate,
    BigDecimal totalVolume,
    int totalTransactionCount,
    int approvedTransactionCount,
    BigDecimal totalMdrFee,
    int chargebackCount,
    BigDecimal chargebackVolume,
    int activeMerchantsCount,
    List<PaymentMethodVolume> paymentMethodsVolume,
    List<TopMerchantVolume> topMerchantsByVolume,
    OffsetDateTime updatedAt
) {}
