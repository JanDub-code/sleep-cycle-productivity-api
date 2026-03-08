
        package cz.mendelu.ea.domain.sleep;

        import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.*;

        @Entity
        @Table(name = "sleep_metrics")
        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class SleepMetric {

            @Id
            @GeneratedValue(strategy = GenerationType.IDENTITY)
            private Long id;

    @NotNull
    LocalDate date;
    @NotNull
    Long personId;
    @NotNull
    Double sleepStartTime;
    @NotNull
    Double sleepEndTime;
    @NotNull
    Double totalSleepHours;
    @NotNull
    Double sleepQuality;
}