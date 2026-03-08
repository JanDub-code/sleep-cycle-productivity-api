package cz.mendelu.ea.domain.demographic;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.*;

        @Entity
        @Table(name = "demographics")
        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class Demographic {

            @Id
            @GeneratedValue(strategy = GenerationType.IDENTITY)
            private Long id;

    @NotNull
    LocalDate date;
    @NotNull
    Long personId;
    @NotNull
    Integer age;
    @NotEmpty
    String gender;
}