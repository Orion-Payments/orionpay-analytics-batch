package orionpay.analytics.batch.infrastructure.persistence.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Type;
import orionpay.analytics.batch.domain.model.PaymentMethodVolume;
import orionpay.analytics.batch.domain.model.TopMerchantVolume;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "daily_kpi_summary", schema = "analytics")
public class DailyKpiSummaryEntity {

    @Id
    @Column(name = "summary_date")
    private LocalDate summaryDate;

    @Column(name = "total_volume", nullable = false)
    private BigDecimal totalVolume;

    @Column(name = "total_transaction_count", nullable = false)
    private int totalTransactionCount;

    @Column(name = "approved_transaction_count", nullable = false)
    private int approvedTransactionCount;

    @Column(name = "total_mdr_fee", nullable = false)
    private BigDecimal totalMdrFee;

    @Column(name = "chargeback_count", nullable = false)
    private int chargebackCount;

    @Column(name = "chargeback_volume", nullable = false)
    private BigDecimal chargebackVolume;

    @Column(name = "active_merchants_count", nullable = false)
    private int activeMerchantsCount;

    @Type(JsonType.class)
    @Column(name = "payment_methods_volume", columnDefinition = "jsonb")
    private List<PaymentMethodVolume> paymentMethodsVolume;

    @Type(JsonType.class)
    @Column(name = "top_merchants_by_volume", columnDefinition = "jsonb")
    private List<TopMerchantVolume> topMerchantsByVolume;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    public LocalDate getSummaryDate() {
        return summaryDate;
    }

    public void setSummaryDate(LocalDate summaryDate) {
        this.summaryDate = summaryDate;
    }

    public BigDecimal getTotalVolume() {
        return totalVolume;
    }

    public void setTotalVolume(BigDecimal totalVolume) {
        this.totalVolume = totalVolume;
    }

    public int getTotalTransactionCount() {
        return totalTransactionCount;
    }

    public void setTotalTransactionCount(int totalTransactionCount) {
        this.totalTransactionCount = totalTransactionCount;
    }

    public int getApprovedTransactionCount() {
        return approvedTransactionCount;
    }

    public void setApprovedTransactionCount(int approvedTransactionCount) {
        this.approvedTransactionCount = approvedTransactionCount;
    }

    public BigDecimal getTotalMdrFee() {
        return totalMdrFee;
    }

    public void setTotalMdrFee(BigDecimal totalMdrFee) {
        this.totalMdrFee = totalMdrFee;
    }

    public int getChargebackCount() {
        return chargebackCount;
    }

    public void setChargebackCount(int chargebackCount) {
        this.chargebackCount = chargebackCount;
    }

    public BigDecimal getChargebackVolume() {
        return chargebackVolume;
    }

    public void setChargebackVolume(BigDecimal chargebackVolume) {
        this.chargebackVolume = chargebackVolume;
    }

    public int getActiveMerchantsCount() {
        return activeMerchantsCount;
    }

    public void setActiveMerchantsCount(int activeMerchantsCount) {
        this.activeMerchantsCount = activeMerchantsCount;
    }

    public List<PaymentMethodVolume> getPaymentMethodsVolume() {
        return paymentMethodsVolume;
    }

    public void setPaymentMethodsVolume(List<PaymentMethodVolume> paymentMethodsVolume) {
        this.paymentMethodsVolume = paymentMethodsVolume;
    }

    public List<TopMerchantVolume> getTopMerchantsByVolume() {
        return topMerchantsByVolume;
    }

    public void setTopMerchantsByVolume(List<TopMerchantVolume> topMerchantsByVolume) {
        this.topMerchantsByVolume = topMerchantsByVolume;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
