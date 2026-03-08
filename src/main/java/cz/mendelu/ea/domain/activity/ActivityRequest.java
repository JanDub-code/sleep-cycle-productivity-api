
        package cz.mendelu.ea.domain.activity;

        import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.*;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class ActivityRequest {

    @NotNull
    @Schema(description="date")
    LocalDate date;
    @NotNull
    @Schema(description="personId")
    Long personId;
    @NotNull
    @Schema(description="exerciseMins")
    Integer exerciseMins;
    @NotNull
    @Schema(description="caffeineIntakeMg")
    Integer caffeineIntakeMg;
    @NotNull
    @Schema(description="screenTimeBeforeBedMins")
    Integer screenTimeBeforeBedMins;

    public Activity toEntity() {
        Activity entity = new Activity();
        entity.setDate(date);
        entity.setPersonId(personId);
        entity.setExerciseMins(exerciseMins);
        entity.setCaffeineIntakeMg(caffeineIntakeMg);
        entity.setScreenTimeBeforeBedMins(screenTimeBeforeBedMins);
        return entity;
    }
}