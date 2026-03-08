package cz.mendelu.ea.domain.work;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class WorkProductivityServiceUnitTest {

    @Mock
    private WorkProductivityRepository repository;

    private WorkProductivityService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new WorkProductivityService(repository);
    }

    @Test
    void testGetAll() {
        WorkProductivity w1 = new WorkProductivity(1L, LocalDate.of(2024,4,12), 1860L, 8.0, 0.85);
        WorkProductivity w2 = new WorkProductivity(2L, LocalDate.of(2024,11,4), 1769L, 7.5, 0.92);
        when(repository.findAll()).thenReturn(List.of(w1, w2));

        List<WorkProductivity> result = service.getAll();

        assertThat(result, contains(w1, w2));
        verify(repository).findAll();
    }

    @Test
    void testGetByIdFound() {
        WorkProductivity w = new WorkProductivity(1L, LocalDate.of(2024,4,12),1860L,8.0,0.85);
        when(repository.findById(1L)).thenReturn(Optional.of(w));

        Optional<WorkProductivity> result = service.getById(1L);

        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(w));
        verify(repository).findById(1L);
    }

    @Test
    void testGetByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Optional<WorkProductivity> result = service.getById(99L);

        assertThat(result.isPresent(), is(false));
        verify(repository).findById(99L);
    }

    @Test
    void testCreate() {
        WorkProductivity toSave = new WorkProductivity(null, LocalDate.now(), 123L, 6.0, 0.75);
        WorkProductivity saved = new WorkProductivity(5L, toSave.getDate(), 123L, 6.0, 0.75);
        when(repository.save(toSave)).thenReturn(saved);

        WorkProductivity result = service.create(toSave);

        assertThat(result, is(saved));
        verify(repository).save(toSave);
    }

    @Test
    void testUpdate() {
        WorkProductivity incoming = new WorkProductivity(null, LocalDate.now(), 456L, 7.0, 0.88);
        WorkProductivity expected = new WorkProductivity(7L, incoming.getDate(), 456L, 7.0, 0.88);
        when(repository.save(expected)).thenReturn(expected);

        WorkProductivity result = service.update(7L, incoming);

        assertThat(result.getId(), is(7L));
        assertThat(result.getWorkHours(), is(7.0));
        assertThat(result.getProductivityScore(), is(0.88));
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
