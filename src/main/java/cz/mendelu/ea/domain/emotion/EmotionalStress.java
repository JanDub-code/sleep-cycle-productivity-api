
        package cz.mendelu.ea.domain.emotion;

        import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.*;

        @Entity
        @Table(name = "emotional_stress")
        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class EmotionalStress {

            @Id
            @GeneratedValue(strategy = GenerationType.IDENTITY)
            private Long id;

    @NotNull
    LocalDate date;
    @NotNull
    Long personId;
    @NotNull
    Double moodScore;
    @NotNull
    Double stressLevel;
}