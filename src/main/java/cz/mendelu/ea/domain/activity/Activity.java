package cz.mendelu.ea.domain.activity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.*;

        @Entity
        @Table(name = "activities_lifestyle")
        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class Activity {

            @Id
            @GeneratedValue(strategy = GenerationType.IDENTITY)
            private Long id;

    @NotNull
    LocalDate date;
    @NotNull
    Long personId;
    @NotNull
    Integer exerciseMins;
    @NotNull
    Integer caffeineIntakeMg;
    @NotNull
    Integer screenTimeBeforeBedMins;
}