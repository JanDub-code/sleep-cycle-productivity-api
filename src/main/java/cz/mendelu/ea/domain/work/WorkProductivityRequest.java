
        package cz.mendelu.ea.domain.work;

        import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.*;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class WorkProductivityRequest {

    @NotNull
    @Schema(description="date")
    LocalDate date;
    @NotNull
    @Schema(description="personId")
    Long personId;
    @NotNull
    @Schema(description="workHours")
    Double workHours;
    @NotNull
    @Schema(description="productivityScore")
    Double productivityScore;

    public WorkProductivity toEntity() {
        WorkProductivity entity = new WorkProductivity();
        entity.setDate(date);
        entity.setPersonId(personId);
        entity.setWorkHours(workHours);
        entity.setProductivityScore(productivityScore);
        return entity;
    }
}