
        package cz.mendelu.ea.domain.activity;

        import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.*;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class ActivityResponse {

    Long id;
    LocalDate date;
    Long personId;
    Integer exerciseMins;
    Integer caffeineIntakeMg;
    Integer screenTimeBeforeBedMins;

    public ActivityResponse(Activity entity) {
        this.id = entity.getId();
        this.date = entity.getDate();
        this.personId = entity.getPersonId();
        this.exerciseMins = entity.getExerciseMins();
        this.caffeineIntakeMg = entity.getCaffeineIntakeMg();
        this.screenTimeBeforeBedMins = entity.getScreenTimeBeforeBedMins();
    }
}