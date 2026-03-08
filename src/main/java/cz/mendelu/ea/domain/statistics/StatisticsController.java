package cz.mendelu.ea.domain.statistics;

import cz.mendelu.ea.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cz.mendelu.ea.domain.statistics.Statistics.*;

@RestController
@RequestMapping("/statistics")
@Validated
@Tag(name = "Statistics",
        description = "Cross-domain analytical endpoints – derive insights by combining data "
                + "from multiple controllers (Work, Demographic, Activity, Sleep, Emotion).")
public class StatisticsController {

    private final StatisticsService service;

    public StatisticsController(StatisticsService service) {
        this.service = service;
    }

    /* ─────────────────────────────────────────────────────────────── */

    @GetMapping(value = "/work-demographics/averages-by-gender", produces = "application/json")
    @Operation(
            summary     = "Average work hours & productivity by gender",
            description = "Combines WorkProductivity with Demographic records that share the same "
                    + "date and personId, then returns the average number of worked hours and "
                    + "productivity score for each gender.")
    @ApiResponses(@ApiResponse(responseCode = "200",
            description   = "List of averages grouped by gender"))
    public ObjectResponse<List<GenderWorkStats>> averagesByGender() {
        return new ObjectResponse<>(service.averagesWorkAndProdByGender(), 1);
    }

    /* ─────────────────────────────────────────────────────────────── */

    @GetMapping(value = "/sleep-activity/correlations", produces = "application/json")
    @Operation(
            summary     = "Spearman correlations between daily activity and sleep",
            description = "Pairs Activity and SleepMetric on (date, personId) and returns Spearman "
                    + "rank correlations for exercise minutes, caffeine intake and screen-time "
                    + "before bed versus total sleep hours and sleep quality score.")
    @ApiResponses(@ApiResponse(responseCode = "200",
            description   = "Object with six correlation values and human-readable explanations"))
    public ObjectResponse<SleepActivityCorrelation> sleepActivityCorr() {
        return new ObjectResponse<>(service.sleepActivityCorrelations(), 1);
    }

    /* ─────────────────────────────────────────────────────────────── */

    @GetMapping(value = "/work/correlation-hours-productivity", produces = "application/json")
    @Operation(
            summary     = "Spearman correlation: work hours vs. productivity",
            description = "Calculates the monotonic relationship between worked hours and productivity "
                    + "score across all WorkProductivity records.")
    @ApiResponses(@ApiResponse(responseCode = "200",
            description   = "Single correlation value with explanation"))
    public ObjectResponse<Correlation> workHoursProdCorr() {
        return new ObjectResponse<>(service.workHoursVsProductivity(), 1);
    }

    /* ─────────────────────────────────────────────────────────────── */

    @GetMapping(value = "/emotion-demographics/averages-by-gender", produces = "application/json")
    @Operation(
            summary     = "Average mood & stress level by gender",
            description = "Joins EmotionalStress with Demographic records by (date, personId) and "
                    + "returns the average mood score and stress level for each gender.")
    @ApiResponses(@ApiResponse(responseCode = "200",
            description   = "List of averages grouped by gender"))
    public ObjectResponse<List<GenderMoodStressStats>> moodStressByGender() {
        return new ObjectResponse<>(service.averagesMoodAndStressByGender(), 1);
    }

    /* ─────────────────────────────────────────────────────────────── */

    @GetMapping(value = "/activity-demographics/averages-by-gender", produces = "application/json")
    @Operation(
            summary     = "Average exercise, caffeine and screen-time by gender",
            description = "Matches Activity with Demographic data on (date, personId) and returns "
                    + "the average exercise minutes, caffeine intake (mg) and screen-time before "
                    + "bed (minutes) for each gender.")
    @ApiResponses(@ApiResponse(responseCode = "200",
            description   = "List of averages grouped by gender"))
    public ObjectResponse<List<GenderActivityStats>> activityByGender() {
        return new ObjectResponse<>(service.averagesActivityByGender(), 1);
    }
}
