package orionpay.analytics.batch.domain.model;

import java.math.BigDecimal;

public record TopMerchantVolume(
    String merchantId,
    String companyName,
    BigDecimal volume
) {}
