package cz.mendelu.ea.domain.statistics;

import cz.mendelu.ea.domain.activity.Activity;
import cz.mendelu.ea.domain.activity.ActivityRepository;
import cz.mendelu.ea.domain.demographic.Demographic;
import cz.mendelu.ea.domain.demographic.DemographicRepository;
import cz.mendelu.ea.domain.emotion.EmotionalStress;
import cz.mendelu.ea.domain.emotion.EmotionalStressRepository;
import cz.mendelu.ea.domain.sleep.SleepMetric;
import cz.mendelu.ea.domain.sleep.SleepMetricRepository;
import cz.mendelu.ea.domain.work.WorkProductivity;
import cz.mendelu.ea.domain.work.WorkProductivityRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static cz.mendelu.ea.domain.statistics.Statistics.*;

/**
 * Statistické výpočty nad daty controllerů (nyní se všude používá
 * <b>Spearmanova pořadová korelace ρ</b>).
 */
@Service
public class StatisticsService {

    private final WorkProductivityRepository workRepo;
    private final DemographicRepository      demoRepo;
    private final ActivityRepository         actRepo;
    private final SleepMetricRepository      sleepRepo;
    private final EmotionalStressRepository emoRepo;   // ➕ přidáno

    public StatisticsService(WorkProductivityRepository workRepo,
                             DemographicRepository demoRepo,
                             ActivityRepository actRepo,
                             SleepMetricRepository sleepRepo,
                             EmotionalStressRepository emoRepo) {   // ➕ ctor
        this.workRepo  = workRepo;
        this.demoRepo  = demoRepo;
        this.actRepo   = actRepo;
        this.sleepRepo = sleepRepo;
        this.emoRepo   = emoRepo;
    }


    /* ══════════════ 1) Work × Demographics (beze změny) ══════════════ */

    public List<GenderWorkStats> averagesWorkAndProdByGender() {
        Map<LocalDate, Map<Long, String>> genderIndex =
                StreamSupport.stream(demoRepo.findAll().spliterator(), false)
                        .collect(Collectors.groupingBy(
                                Demographic::getDate,
                                Collectors.toMap(
                                        Demographic::getPersonId,
                                        Demographic::getGender,
                                        (g1, g2) -> g1)));

        Map<String, List<WorkProductivity>> grouped = new HashMap<>();
        for (WorkProductivity wp : workRepo.findAll()) {
            String g = Optional.ofNullable(genderIndex.get(wp.getDate()))
                    .map(m -> m.get(wp.getPersonId()))
                    .orElse(null);
            if (g != null)
                grouped.computeIfAbsent(g, k -> new ArrayList<>()).add(wp);
        }

        return grouped.entrySet().stream()
                .map(e -> new GenderWorkStats(
                        e.getKey(),
                        e.getValue().stream()
                                .mapToDouble(WorkProductivity::getWorkHours)
                                .average().orElse(0.0),
                        e.getValue().stream()
                                .mapToDouble(WorkProductivity::getProductivityScore)
                                .average().orElse(0.0)))
                .toList();
    }

    /* ══════════════ 2) Activity × Sleep – Spearman ρ ══════════════ */

    public SleepActivityCorrelation sleepActivityCorrelations() {

        Map<LocalDate, Map<Long, Activity>> actIdx = new HashMap<>();
        for (Activity a : actRepo.findAll()) {
            actIdx.computeIfAbsent(a.getDate(), d -> new HashMap<>())
                    .put(a.getPersonId(), a);
        }

        List<Double> ex = new ArrayList<>(), ca = new ArrayList<>(), sc = new ArrayList<>();
        List<Double> sh = new ArrayList<>(), sq = new ArrayList<>();

        for (SleepMetric s : sleepRepo.findAll()) {
            Activity a = Optional.ofNullable(actIdx.get(s.getDate()))
                    .map(m -> m.get(s.getPersonId()))
                    .orElse(null);
            if (a != null) {
                ex.add((double) a.getExerciseMins());
                ca.add((double) a.getCaffeineIntakeMg());
                sc.add((double) a.getScreenTimeBeforeBedMins());
                sh.add(s.getTotalSleepHours());
                sq.add(s.getSleepQuality());
            }
        }

        return new SleepActivityCorrelation(
                describe("exercise minutes", "total sleep hours",    spearman(ex, sh)),
                describe("exercise minutes", "sleep quality score", spearman(ex, sq)),
                describe("caffeine intake (mg)", "total sleep hours",    spearman(ca, sh)),
                describe("caffeine intake (mg)", "sleep quality score", spearman(ca, sq)),
                describe("screen-time before bed (min)", "total sleep hours",    spearman(sc, sh)),
                describe("screen-time before bed (min)", "sleep quality score", spearman(sc, sq))
        );
    }

    /* ---------- helpers (≤ 20 řádků, max 2 odsazení) ---------- */

    /**
     * Spearmanova korelace ρ (včetně průměrování vazeb).
     */
    private static double spearman(List<Double> x, List<Double> y) {
        int n = Math.min(x.size(), y.size());
        if (n < 2) return 0.0;

        double[] rx = ranks(x, n);
        double[] ry = ranks(y, n);

        double mean = (n + 1) / 2.0;
        double num = 0, denX = 0, denY = 0;
        for (int i = 0; i < n; i++) {
            double dx = rx[i] - mean;
            double dy = ry[i] - mean;
            num  += dx * dy;
            denX += dx * dx;
            denY += dy * dy;
        }
        return denX == 0 || denY == 0 ? 0.0 : num / Math.sqrt(denX * denY);
    }

    /**
     * Vrátí pole průměrných pořadí (1..n). Vazby (stejné hodnoty) dostanou
     * průměrné pořadí daného bloku.
     */
    private static double[] ranks(List<Double> v, int n) {
        /* ▸▪ objektové pole ▪▸ */
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;

        Arrays.sort(idx, Comparator.comparingDouble(v::get));

        double[] r = new double[n];
        for (int i = 0; i < n; ) {
            int j = i;
            while (j + 1 < n && v.get(idx[j]).equals(v.get(idx[j + 1]))) j++;
            double rank = (i + j + 2) / 2.0;   // průměrná pozice
            for (int k = i; k <= j; k++) r[idx[k]] = rank;
            i = j + 1;
        }
        return r;
    }

    /** Vrátí {@link Correlation} se slovním trendem. */
    private static Correlation describe(String x, String y, double rho) {
        String trend = Math.abs(rho) < 0.2 ? "slabá/nejasná"
                : rho > 0 ? "kladná (více " + x + " → více " + y + ")"
                : "záporná (více " + x + " → méně " + y + ")";
        return new Correlation(rho, trend);
    }
    /* ══════════════ 3) Work: korelace hodin × productivity ══════════════ */

    /**
     * Spearmanova korelace mezi {@code workHours} a {@code productivityScore}
     * napříč všemi řádky WorkProductivity.
     */
    public Correlation workHoursVsProductivity() {

        List<Double> hours = new ArrayList<>();
        List<Double> prod  = new ArrayList<>();

        for (WorkProductivity wp : workRepo.findAll()) {
            hours.add(wp.getWorkHours());
            prod.add(wp.getProductivityScore());
        }
        return describe("work hours", "productivity score",
                spearman(hours, prod));
    }

    /* ══════════════ 4) Emotion × Demographics ══════════════ */

    /**
     * Průměrné hodnoty {@code moodScore} a {@code stressLevel}
     * seskupené podle genderu (pouze shodné date & personId).
     */
    public List<GenderMoodStressStats> averagesMoodAndStressByGender() {

        /* index pohlaví podle (date, personId) */
        Map<LocalDate, Map<Long, String>> genderIdx =
                StreamSupport.stream(demoRepo.findAll().spliterator(), false)
                        .collect(Collectors.groupingBy(
                                Demographic::getDate,
                                Collectors.toMap(
                                        Demographic::getPersonId,
                                        Demographic::getGender,
                                        (g1, g2) -> g1)));   // při kolizi necháme první

        /* seskupení emocí podle genderu */
        Map<String, List<EmotionalStress>> grouped = new HashMap<>();
        for (EmotionalStress es : emoRepo.findAll()) {
            String g = Optional.ofNullable(genderIdx.get(es.getDate()))
                    .map(m -> m.get(es.getPersonId()))
                    .orElse(null);
            if (g != null)
                grouped.computeIfAbsent(g, k -> new ArrayList<>()).add(es);
        }

        return grouped.entrySet().stream()
                .map(e -> new GenderMoodStressStats(
                        e.getKey(),
                        e.getValue().stream()
                                .mapToDouble(EmotionalStress::getMoodScore)
                                .average().orElse(0.0),
                        e.getValue().stream()
                                .mapToDouble(EmotionalStress::getStressLevel)
                                .average().orElse(0.0)))
                .toList();
    }

    /* ══════════════ 5) Activity × Demographics ══════════════ */

    /**
     * Průměrné hodnoty {@code exerciseMins}, {@code caffeineIntakeMg}
     * a {@code screenTimeBeforeBedMins} seskupené podle genderu
     * (pouze shodné {@code date & personId} v obou tabulkách).
     */
    public List<GenderActivityStats> averagesActivityByGender() {

        /* index pohlaví podle (date, personId) */
        Map<LocalDate, Map<Long, String>> genderIdx =
                StreamSupport.stream(demoRepo.findAll().spliterator(), false)
                        .collect(Collectors.groupingBy(
                                Demographic::getDate,
                                Collectors.toMap(
                                        Demographic::getPersonId,
                                        Demographic::getGender,
                                        (g1, g2) -> g1)));

        /* seskupení aktivit podle genderu */
        Map<String, List<Activity>> grouped = new HashMap<>();
        for (Activity a : actRepo.findAll()) {
            String g = Optional.ofNullable(genderIdx.get(a.getDate()))
                    .map(m -> m.get(a.getPersonId()))
                    .orElse(null);
            if (g != null)
                grouped.computeIfAbsent(g, k -> new ArrayList<>()).add(a);
        }

        return grouped.entrySet().stream()
                .map(e -> new GenderActivityStats(
                        e.getKey(),
                        e.getValue().stream()
                                .mapToDouble(Activity::getExerciseMins)
                                .average().orElse(0.0),
                        e.getValue().stream()
                                .mapToDouble(Activity::getCaffeineIntakeMg)
                                .average().orElse(0.0),
                        e.getValue().stream()
                                .mapToDouble(Activity::getScreenTimeBeforeBedMins)
                                .average().orElse(0.0)))
                .toList();
    }
}
