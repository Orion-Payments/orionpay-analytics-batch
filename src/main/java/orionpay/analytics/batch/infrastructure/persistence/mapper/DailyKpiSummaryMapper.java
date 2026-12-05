package orionpay.analytics.batch.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import orionpay.analytics.batch.domain.model.DailyKpiSummary;
import orionpay.analytics.batch.infrastructure.persistence.entity.DailyKpiSummaryEntity;

@Mapper
public interface DailyKpiSummaryMapper {

    DailyKpiSummaryMapper INSTANCE = Mappers.getMapper(DailyKpiSummaryMapper.class);

    DailyKpiSummary toDomain(DailyKpiSummaryEntity entity);

    DailyKpiSummaryEntity toEntity(DailyKpiSummary domain);
}
