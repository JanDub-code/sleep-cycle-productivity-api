
        package cz.mendelu.ea.domain.emotion;

        import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.*;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class EmotionalStressResponse {

    Long id;
    LocalDate date;
    Long personId;
    Double moodScore;
    Double stressLevel;

    public EmotionalStressResponse(EmotionalStress entity) {
        this.id = entity.getId();
        this.date = entity.getDate();
        this.personId = entity.getPersonId();
        this.moodScore = entity.getMoodScore();
        this.stressLevel = entity.getStressLevel();
    }
}