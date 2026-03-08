package cz.mendelu.ea.domain.activity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class ActivityServiceUnitTest {

    @Mock
    private ActivityRepository repository;

    private ActivityService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new ActivityService(repository);
    }

    @Test
    void testGetAll() {
        Activity a1 = new Activity(1L, LocalDate.of(2024,4,12), 1860L, 86, 87, 116);
        Activity a2 = new Activity(2L, LocalDate.of(2024,11,4), 1769L, 32, 21, 88);
        when(repository.findAll()).thenReturn(List.of(a1, a2));

        List<Activity> result = service.getAll();

        assertThat(result, contains(a1, a2));
        verify(repository).findAll();
    }

    @Test
    void testGetByIdFound() {
        Activity a = new Activity(1L, LocalDate.of(2024,4,12), 1860L, 86, 87, 116);
        when(repository.findById(1L)).thenReturn(Optional.of(a));

        Optional<Activity> result = service.getById(1L);

        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(a));
        verify(repository).findById(1L);
    }

    @Test
    void testGetByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Optional<Activity> result = service.getById(99L);

        assertThat(result.isPresent(), is(false));
        verify(repository).findById(99L);
    }

    @Test
    void testCreate() {
        Activity toSave = new Activity(null, LocalDate.now(), 123L, 10, 20, 30);
        Activity saved  = new Activity(5L, LocalDate.now(), 123L, 10, 20, 30);
        when(repository.save(toSave)).thenReturn(saved);

        Activity result = service.create(toSave);

        assertThat(result, is(saved));
        verify(repository).save(toSave);
    }

    @Test
    void testUpdate() {
        Activity incoming = new Activity(null, LocalDate.now(), 456L, 5, 5, 5);
        Activity expected = new Activity(7L, LocalDate.now(), 456L, 5, 5, 5);
        // service.update nastaví ID a zavolá save:
        when(repository.save(expected)).thenReturn(expected);

        Activity result = service.update(7L, incoming);

        assertThat(result.getId(), is(7L));
        assertThat(result, is(expected));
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
