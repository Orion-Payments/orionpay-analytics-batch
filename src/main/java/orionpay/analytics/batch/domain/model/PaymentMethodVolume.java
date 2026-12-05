package orionpay.analytics.batch.domain.model;

import java.math.BigDecimal;

public record PaymentMethodVolume(
    String paymentMethod,
    BigDecimal volume
) {}
