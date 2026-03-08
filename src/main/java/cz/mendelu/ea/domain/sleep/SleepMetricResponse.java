
        package cz.mendelu.ea.domain.sleep;

        import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.*;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class SleepMetricResponse {

    Long id;
    LocalDate date;
    Long personId;
    Double sleepStartTime;
    Double sleepEndTime;
    Double totalSleepHours;
    Double sleepQuality;

    public SleepMetricResponse(SleepMetric entity) {
        this.id = entity.getId();
        this.date = entity.getDate();
        this.personId = entity.getPersonId();
        this.sleepStartTime = entity.getSleepStartTime();
        this.sleepEndTime = entity.getSleepEndTime();
        this.totalSleepHours = entity.getTotalSleepHours();
        this.sleepQuality = entity.getSleepQuality();
    }
}