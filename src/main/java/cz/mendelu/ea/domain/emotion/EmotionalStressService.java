
        package cz.mendelu.ea.domain.emotion;

        import cz.mendelu.ea.domain.demographic.Demographic;
        import org.springframework.stereotype.Service;
import java.util.*;

        @Service
        public class EmotionalStressService {

            private final EmotionalStressRepository repository;

            public EmotionalStressService(EmotionalStressRepository repository) {
                this.repository = repository;
            }

            public List<EmotionalStress> getAll() {
                List<EmotionalStress> list = new ArrayList<>();
                repository.findAll().forEach(list::add);
                return list;
            }

            public Optional<EmotionalStress> getById(Long id) {
                return repository.findById(id);
            }

            public EmotionalStress create(EmotionalStress entity) {
                return repository.save(entity);
            }

            public EmotionalStress update(Long id, EmotionalStress entity) {
                entity.setId(id);
                return repository.save(entity);
            }

            public void delete(Long id) {
                // nejprve zkus najít, jinak vyhoď
                if (!repository.existsById(id)) {
                    throw new NoSuchElementException("Activity with id " + id + " not found");
                }
                repository.deleteById(id);
            }


            public void saveMany(List<EmotionalStress> activities) {
                repository.saveAll(activities);
            }
        }
