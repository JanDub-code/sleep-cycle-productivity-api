package cz.mendelu.ea.domain.sleep;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class SleepMetricServiceUnitTest {

    @Mock
    private SleepMetricRepository repository;

    private SleepMetricService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new SleepMetricService(repository);
    }

    @Test
    void testGetAll() {
        SleepMetric s1 = new SleepMetric(1L, LocalDate.of(2024,4,12),
                1860L, 22.0, 6.0, 8.0, 4.5);
        SleepMetric s2 = new SleepMetric(2L, LocalDate.of(2024,11,4),
                1769L, 23.5, 7.25, 7.75, 3.8);
        when(repository.findAll()).thenReturn(List.of(s1, s2));

        List<SleepMetric> result = service.getAll();

        assertThat(result, contains(s1, s2));
        verify(repository).findAll();
    }

    @Test
    void testGetByIdFound() {
        SleepMetric s = new SleepMetric(1L, LocalDate.of(2024,4,12),
                1860L, 22.0, 6.0, 8.0, 4.5);
        when(repository.findById(1L)).thenReturn(Optional.of(s));

        Optional<SleepMetric> result = service.getById(1L);

        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(s));
        verify(repository).findById(1L);
    }

    @Test
    void testGetByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Optional<SleepMetric> result = service.getById(99L);

        assertThat(result.isPresent(), is(false));
        verify(repository).findById(99L);
    }

    @Test
    void testCreate() {
        SleepMetric toSave = new SleepMetric(null, LocalDate.now(),
                123L, 22.0, 6.0, 8.0, 5.0);
        SleepMetric saved = new SleepMetric(5L, toSave.getDate(),
                123L, toSave.getSleepStartTime(),
                toSave.getSleepEndTime(),
                8.0, 5.0);
        when(repository.save(toSave)).thenReturn(saved);

        SleepMetric result = service.create(toSave);

        assertThat(result, is(saved));
        verify(repository).save(toSave);
    }

    @Test
    void testUpdate() {
        SleepMetric incoming = new SleepMetric(null, LocalDate.now(),
                456L, 23.0, 7.0, 8.0, 4.2);
        SleepMetric expected = new SleepMetric(7L, incoming.getDate(),
                456L, 23.0, 7.0, 8.0, 4.2);
        when(repository.save(expected)).thenReturn(expected);

        SleepMetric result = service.update(7L, incoming);

        assertThat(result.getId(), is(7L));
        assertThat(result.getTotalSleepHours(), is(8.0));
        assertThat(result.getSleepQuality(), is(4.2));
        verify(repository).save(expected);
    }

    @Test
    void testDelete() {
        when(repository.existsById(3L)).thenReturn(true);

        service.delete(3L);

        verify(repository).deleteById(3L);
        verify(repository).existsById(3L);
    }
}
