package orionpay.analytics.batch.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import orionpay.analytics.batch.infrastructure.persistence.entity.DailyKpiSummaryEntity;

import java.time.LocalDate;

@Repository
public interface DailyKpiSummaryRepository extends JpaRepository<DailyKpiSummaryEntity, LocalDate> {
}
