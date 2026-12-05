package orionpay.analytics.batch.application.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import orionpay.analytics.batch.domain.model.DailyKpiSummary;
import orionpay.analytics.batch.domain.repository.ChargebackRepository;
import orionpay.analytics.batch.domain.repository.MerchantRepository;
import orionpay.analytics.batch.domain.repository.TransactionRepository;
import orionpay.analytics.batch.infrastructure.persistence.mapper.DailyKpiSummaryMapper;
import orionpay.analytics.batch.infrastructure.persistence.repository.DailyKpiSummaryRepository;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Service
public class KpiProcessingService {

    private static final Logger logger = LoggerFactory.getLogger(KpiProcessingService.class);

    private final TransactionRepository transactionRepository;
    private final MerchantRepository merchantRepository;
    private final ChargebackRepository chargebackRepository;
    private final DailyKpiSummaryRepository dailyKpiSummaryRepository;

    @Value("${app.kpi.top-merchants-limit:5}")
    private int topMerchantsLimit;

    public KpiProcessingService(
            TransactionRepository transactionRepository,
            MerchantRepository merchantRepository,
            ChargebackRepository chargebackRepository,
            DailyKpiSummaryRepository dailyKpiSummaryRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.merchantRepository = merchantRepository;
        this.chargebackRepository = chargebackRepository;
        this.dailyKpiSummaryRepository = dailyKpiSummaryRepository;
    }

    @Scheduled(cron = "${app.kpi.processing.cron:0 0 1 * * ?}")
    public void processDailyKpis() {
        final Instant jobStartTime = Instant.now();
        final LocalDate processingDate = LocalDate.now().minusDays(1);
        logger.info("Starting daily KPI processing job for date: {}", processingDate);

        try {
            // =================================================================
            // 1. EXTRACTION PHASE
            // =================================================================
            logger.info("[EXTRACT] Starting data extraction from transactional database...");
            final Instant extractionStartTime = Instant.now();

            var totalVolume = transactionRepository.getTotalVolumeByDate(processingDate);
            var totalTransactionCount = transactionRepository.countByDate(processingDate);
            var approvedTransactionCount = transactionRepository.countApprovedByDate(processingDate);
            var totalMdrFee = transactionRepository.getTotalMdrFeeByDate(processingDate);
            var paymentMethodsVolume = transactionRepository.getPaymentMethodsVolumeByDate(processingDate);
            var topMerchantsByVolume = transactionRepository.getTopMerchantsByVolume(processingDate, topMerchantsLimit);
            var activeMerchantsCount = merchantRepository.countActiveByDate(processingDate);
            var chargebackCount = chargebackRepository.countByDate(processingDate);
            var chargebackVolume = chargebackRepository.getVolumeByDate(processingDate);

            final Duration extractionDuration = Duration.between(extractionStartTime, Instant.now());
            logger.info("[EXTRACT] Finished data extraction in {}ms.", extractionDuration.toMillis());
            logger.info("[EXTRACT] KPIs extracted: [TotalVolume={}, ApprovedTxnCount={}, ChargebackCount={}]",
                    totalVolume, approvedTransactionCount, chargebackCount);

            // =================================================================
            // 2. TRANSFORMATION PHASE
            // =================================================================
            logger.info("[TRANSFORM] Starting data transformation and aggregation...");
            var summary = new DailyKpiSummary(
                    processingDate,
                    totalVolume,
                    totalTransactionCount,
                    approvedTransactionCount,
                    totalMdrFee,
                    chargebackCount,
                    chargebackVolume,
                    activeMerchantsCount,
                    paymentMethodsVolume,
                    topMerchantsByVolume,
                    OffsetDateTime.now()
            );
            logger.info("[TRANSFORM] Data aggregation complete.");

            // =================================================================
            // 3. LOAD PHASE
            // =================================================================
            logger.info("[LOAD] Starting to save aggregated data to analytics database...");
            final Instant loadStartTime = Instant.now();

            dailyKpiSummaryRepository.save(DailyKpiSummaryMapper.INSTANCE.toEntity(summary));

            final Duration loadDuration = Duration.between(loadStartTime, Instant.now());
            logger.info("[LOAD] Finished saving data in {}ms.", loadDuration.toMillis());

        } catch (Exception e) {
            logger.error("FATAL: An unexpected error occurred during KPI processing for date: {}", processingDate, e);
        } finally {
            final Duration jobDuration = Duration.between(jobStartTime, Instant.now());
            logger.info("Finished daily KPI processing job for date: {}. Total execution time: {}ms.",
                    processingDate, jobDuration.toMillis());
        }
    }
}
