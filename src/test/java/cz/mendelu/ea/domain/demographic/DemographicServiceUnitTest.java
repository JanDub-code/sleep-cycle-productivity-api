package cz.mendelu.ea.domain.demographic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class DemographicServiceUnitTest {

    @Mock
    private DemographicRepository repository;

    private DemographicService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new DemographicService(repository);
    }

    @Test
    void testGetAll() {
        Demographic d1 = new Demographic(1L, LocalDate.of(2024,4,12),1860L,25,"M");
        Demographic d2 = new Demographic(2L, LocalDate.of(2024,11,4),1769L,30,"F");
        when(repository.findAll()).thenReturn(List.of(d1, d2));

        List<Demographic> result = service.getAll();

        assertThat(result, contains(d1, d2));
        verify(repository).findAll();
    }

    @Test
    void testGetByIdFound() {
        Demographic d = new Demographic(1L, LocalDate.of(2024,4,12),1860L,25,"M");
        when(repository.findById(1L)).thenReturn(Optional.of(d));

        Optional<Demographic> result = service.getById(1L);

        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(d));
        verify(repository).findById(1L);
    }

    @Test
    void testGetByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Optional<Demographic> result = service.getById(99L);

        assertThat(result.isPresent(), is(false));
        verify(repository).findById(99L);
    }

    @Test
    void testCreate() {
        Demographic toSave = new Demographic(null, LocalDate.now(), 123L, 22, "F");
        Demographic saved  = new Demographic(5L, LocalDate.now(), 123L, 22, "F");
        when(repository.save(toSave)).thenReturn(saved);

        Demographic result = service.create(toSave);

        assertThat(result, is(saved));
        verify(repository).save(toSave);
    }

    @Test
    void testUpdate() {
        Demographic incoming = new Demographic(null, LocalDate.now(), 456L, 35, "M");
        Demographic expected = new Demographic(7L, LocalDate.now(), 456L, 35, "M");
        when(repository.save(expected)).thenReturn(expected);

        Demographic result = service.update(7L, incoming);

        assertThat(result.getId(), is(7L));
        assertThat(result.getAge(), is(35));
        assertThat(result.getGender(), is("M"));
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
