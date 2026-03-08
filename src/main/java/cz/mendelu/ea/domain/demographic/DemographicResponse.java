
        package cz.mendelu.ea.domain.demographic;

        import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.*;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class DemographicResponse {

    Long id;
    LocalDate date;
    Long personId;
    Integer age;
    String gender;

    public DemographicResponse(Demographic entity) {
        this.id = entity.getId();
        this.date = entity.getDate();
        this.personId = entity.getPersonId();
        this.age = entity.getAge();
        this.gender = entity.getGender();
    }
}