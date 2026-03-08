
        package cz.mendelu.ea.domain.emotion;

        import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.*;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class EmotionalStressRequest {

    @NotNull
    @Schema(description="date")
    LocalDate date;
    @NotNull
    @Schema(description="personId")
    Long personId;
    @NotNull
    @Schema(description="moodScore")
    Double moodScore;
    @NotNull
    @Schema(description="stressLevel")
    Double stressLevel;

    public EmotionalStress toEntity() {
        EmotionalStress entity = new EmotionalStress();
        entity.setDate(date);
        entity.setPersonId(personId);
        entity.setMoodScore(moodScore);
        entity.setStressLevel(stressLevel);
        return entity;
    }
}