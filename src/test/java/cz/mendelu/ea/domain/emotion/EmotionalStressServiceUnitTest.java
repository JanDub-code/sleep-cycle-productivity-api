package cz.mendelu.ea.domain.emotion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class EmotionalStressServiceUnitTest {

    @Mock
    private EmotionalStressRepository repository;

    private EmotionalStressService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new EmotionalStressService(repository);
    }

    @Test
    void testGetAll() {
        EmotionalStress e1 = new EmotionalStress(1L, LocalDate.of(2024,4,12),1860L,3D,6D);
        EmotionalStress e2 = new EmotionalStress(2L, LocalDate.of(2024,11,4),1769L,3D,7D);
        when(repository.findAll()).thenReturn(List.of(e1, e2));

        List<EmotionalStress> result = service.getAll();

        assertThat(result, contains(e1, e2));
        verify(repository).findAll();
    }

    @Test
    void testGetByIdFound() {
        EmotionalStress e = new EmotionalStress(1L, LocalDate.of(2024,4,12),1860L,3D,6D);
        when(repository.findById(1L)).thenReturn(Optional.of(e));

        Optional<EmotionalStress> result = service.getById(1L);

        assertThat(result.isPresent(), is(true));
        assertThat(result.get(), is(e));
        verify(repository).findById(1L);
    }

    @Test
    void testGetByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Optional<EmotionalStress> result = service.getById(99L);

        assertThat(result.isPresent(), is(false));
        verify(repository).findById(99L);
    }

    @Test
    void testCreate() {
        EmotionalStress toSave = new EmotionalStress(null, LocalDate.now(), 123L, 5D, 8D);
        EmotionalStress saved  = new EmotionalStress(5L, toSave.getDate(), 123L, 5D, 8D);
        when(repository.save(toSave)).thenReturn(saved);

        EmotionalStress result = service.create(toSave);

        assertThat(result, is(saved));
        verify(repository).save(toSave);
    }

    @Test
    void testUpdate() {
        EmotionalStress incoming = new EmotionalStress(null, LocalDate.now(), 456L, 4D, 9D);
        EmotionalStress expected = new EmotionalStress(7L, incoming.getDate(), 456L, 4D, 9D);
        when(repository.save(expected)).thenReturn(expected);

        EmotionalStress result = service.update(7L, incoming);

        assertThat(result.getId(), is(7L));
        assertThat(result.getMoodScore(), is(4D));
        assertThat(result.getStressLevel(), is(9D));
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
