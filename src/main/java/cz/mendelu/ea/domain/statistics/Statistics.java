package cz.mendelu.ea.domain.statistics;

/**
 * Všechny DTO z modulu statistik.
 */
public final class Statistics {

    /** Korelace + slovní výklad. */
    public record Correlation(double value, String explanation) { }

    /** Průměrné pracovní metriky podle pohlaví. */
    public record GenderWorkStats(
            String gender,
            double averageWorkHours,
            double averageProductivityScore) { }

    /** Spearmanovy korelace mezi aktivitou a spánkem. */
    public record SleepActivityCorrelation(
            Correlation exerciseSleepHours,
            Correlation exerciseSleepQuality,
            Correlation caffeineSleepHours,
            Correlation caffeineSleepQuality,
            Correlation screenSleepHours,
            Correlation screenSleepQuality) { }

    public record GenderMoodStressStats(
            String gender,
            double averageMoodScore,
            double averageStressLevel) { }

    public record GenderActivityStats(
            String gender,
            double averageExerciseMins,
            double averageCaffeineMg,
            double averageScreenTimeMins) { }


    private Statistics() {}   // util-class
}
