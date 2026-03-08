
        package cz.mendelu.ea.domain.work;

        import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.*;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class WorkProductivityResponse {

    Long id;
    LocalDate date;
    Long personId;
    Double workHours;
    Double productivityScore;

    public WorkProductivityResponse(WorkProductivity entity) {
        this.id = entity.getId();
        this.date = entity.getDate();
        this.personId = entity.getPersonId();
        this.workHours = entity.getWorkHours();
        this.productivityScore = entity.getProductivityScore();
    }
}