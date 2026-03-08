package cz.mendelu.ea.domain.statistics;

import cz.mendelu.ea.domain.activity.*;
import cz.mendelu.ea.domain.demographic.*;
import cz.mendelu.ea.domain.emotion.*;
import cz.mendelu.ea.domain.sleep.*;
import cz.mendelu.ea.domain.work.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;

@MockitoSettings(strictness = Strictness.LENIENT)
class StatisticsServiceUnitTest {

    @Mock WorkProductivityRepository workRepo;
    @Mock DemographicRepository      demoRepo;
    @Mock ActivityRepository         actRepo;
    @Mock SleepMetricRepository      sleepRepo;
    @Mock EmotionalStressRepository  emoRepo;

    private StatisticsService service;

    private final LocalDate d1 = LocalDate.of(2024,4,12);  // person 1860 – M
    private final LocalDate d2 = LocalDate.of(2024,11,4);  // person 1769 – F

    @BeforeEach
    void setUp() {
        service = new StatisticsService(workRepo, demoRepo, actRepo, sleepRepo, emoRepo);

        /* společný mock pro všechny testy */
        when(demoRepo.findAll()).thenReturn(List.of(
                new Demographic(1L, d1, 1860L, 25, "male"),
                new Demographic(2L, d2, 1769L, 30, "female")
        ));

        when(workRepo.findAll()).thenReturn(List.of(
                new WorkProductivity(1L, d1, 1860L, 8.0, 0.85),
                new WorkProductivity(2L, d2, 1769L, 7.5, 0.92)
        ));

        when(actRepo.findAll()).thenReturn(List.of(
                new Activity(1L, d1, 1860L, 86, 87, 116),
                new Activity(2L, d2, 1769L, 32, 21,  88)
        ));

        when(sleepRepo.findAll()).thenReturn(List.of(
                new SleepMetric(1L, d1, 1860L, 22.0, 6.0,  8.0, 4.5),
                new SleepMetric(2L, d2, 1769L, 23.5, 7.25, 7.75, 3.8)
        ));

        when(emoRepo.findAll()).thenReturn(List.of(
                new EmotionalStress(1L, d1, 1860L, 3D, 6D),
                new EmotionalStress(2L, d2, 1769L, 3D, 7D)
        ));
    }

    /* 1️⃣ Work × Demographics */
    @Test
    void averagesWorkAndProdByGender_exact() {
        var res = service.averagesWorkAndProdByGender();

        var male = res.stream().filter(r -> r.gender().equals("male")).findFirst().orElseThrow();
        var fem  = res.stream().filter(r -> r.gender().equals("female")).findFirst().orElseThrow();

        assertThat(male.averageWorkHours(), is(8.0));
        assertThat(male.averageProductivityScore(), is(0.85));
        assertThat(fem.averageWorkHours(), is(7.5));
        assertThat(fem.averageProductivityScore(), is(0.92));
    }

    /* 2️⃣ Activity × Sleep – u dvou bodů musí vyjít |ρ| = 1 */
    @Test
    void sleepActivityCorrelations_allOnes() {
        var c = service.sleepActivityCorrelations();

        assertThat(c.exerciseSleepHours().value(),   closeTo( 1.0, 1e-9));
        assertThat(c.exerciseSleepQuality().value(), closeTo( 1.0, 1e-9));
        assertThat(c.caffeineSleepHours().value(),   closeTo( 1.0, 1e-9));
        assertThat(c.caffeineSleepQuality().value(), closeTo( 1.0, 1e-9));
        assertThat(c.screenSleepHours().value(),     closeTo( 1.0, 1e-9));
        assertThat(c.screenSleepQuality().value(),   closeTo( 1.0, 1e-9));
    }

    /* 3️⃣ Work hours × productivity – očekáváme perfektní zápornou korelaci */
    @Test
    void workHoursVsProductivity_minusOne() {
        var corr = service.workHoursVsProductivity();
        assertThat(corr.value(), closeTo(-1.0, 1e-9));
        assertThat(corr.explanation(), containsString("záporná"));
    }

    /* 4️⃣ Mood & Stress podle pohlaví */
    @Test
    void averagesMoodStressByGender_exact() {
        var res = service.averagesMoodAndStressByGender();

        var male = res.stream().filter(r -> r.gender().equals("male")).findFirst().orElseThrow();
        var fem  = res.stream().filter(r -> r.gender().equals("female")).findFirst().orElseThrow();

        assertThat(male.averageMoodScore(), is(3.0));
        assertThat(male.averageStressLevel(), is(6.0));
        assertThat(fem.averageMoodScore(), is(3.0));
        assertThat(fem.averageStressLevel(), is(7.0));
    }

    /* 5️⃣ Activity podle pohlaví */
    @Test
    void averagesActivityByGender_exact() {
        var res = service.averagesActivityByGender();

        var male = res.stream().filter(r -> r.gender().equals("male")).findFirst().orElseThrow();
        var fem  = res.stream().filter(r -> r.gender().equals("female")).findFirst().orElseThrow();

        assertThat(male.averageExerciseMins(),   is(86.0));
        assertThat(male.averageCaffeineMg(),     is(87.0));
        assertThat(male.averageScreenTimeMins(), is(116.0));

        assertThat(fem.averageExerciseMins(),   is(32.0));
        assertThat(fem.averageCaffeineMg(),     is(21.0));
        assertThat(fem.averageScreenTimeMins(), is(88.0));
    }
}
