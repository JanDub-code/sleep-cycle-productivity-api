
        package cz.mendelu.ea.domain.work;

        import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.*;

        @Entity
        @Table(name = "work_productivity")
        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class WorkProductivity {

            @Id
            @GeneratedValue(strategy = GenerationType.IDENTITY)
            private Long id;

    @NotNull
    LocalDate date;
    @NotNull
    Long personId;
    @NotNull
    Double workHours;
    @NotNull
    Double productivityScore;
}