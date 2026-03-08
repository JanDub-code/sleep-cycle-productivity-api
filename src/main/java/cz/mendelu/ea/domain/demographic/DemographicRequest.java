
        package cz.mendelu.ea.domain.demographic;

        import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.*;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public class DemographicRequest {

    @NotNull
    @Schema(description="date")
    LocalDate date;
    @NotNull
    @Schema(description="personId")
    Long personId;
    @NotNull
    @Schema(description="age")
    Integer age;
    @NotEmpty
    @Schema(description="gender")
    String gender;

    public Demographic toEntity() {
        Demographic entity = new Demographic();
        entity.setDate(date);
        entity.setPersonId(personId);
        entity.setAge(age);
        entity.setGender(gender);
        return entity;
    }
}