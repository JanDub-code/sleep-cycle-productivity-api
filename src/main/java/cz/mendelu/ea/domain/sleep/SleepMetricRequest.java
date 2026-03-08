
        package cz.mendelu.ea.domain.sleep;

        import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.*;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class SleepMetricRequest {

    @NotNull
    @Schema(description="date")
    LocalDate date;
    @NotNull
    @Schema(description="personId")
    Long personId;
    @NotNull
    @Schema(description="sleepStartTime")
    Double sleepStartTime;
    @NotNull
    @Schema(description="sleepEndTime")
    Double sleepEndTime;
    @NotNull
    @Schema(description="totalSleepHours")
    Double totalSleepHours;
    @NotNull
    @Schema(description="sleepQuality")
    Double sleepQuality;

    public SleepMetric toEntity() {
        SleepMetric entity = new SleepMetric();
        entity.setDate(date);
        entity.setPersonId(personId);
        entity.setSleepStartTime(sleepStartTime);
        entity.setSleepEndTime(sleepEndTime);
        entity.setTotalSleepHours(totalSleepHours);
        entity.setSleepQuality(sleepQuality);
        return entity;
    }
}