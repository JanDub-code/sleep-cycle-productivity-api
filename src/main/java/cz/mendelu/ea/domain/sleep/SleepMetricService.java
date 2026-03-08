
        package cz.mendelu.ea.domain.sleep;

        import cz.mendelu.ea.domain.emotion.EmotionalStress;
        import org.springframework.stereotype.Service;
import java.util.*;

        @Service
        public class SleepMetricService {

            private final SleepMetricRepository repository;

            public SleepMetricService(SleepMetricRepository repository) {
                this.repository = repository;
            }

            public List<SleepMetric> getAll() {
                List<SleepMetric> list = new ArrayList<>();
                repository.findAll().forEach(list::add);
                return list;
            }

            public Optional<SleepMetric> getById(Long id) {
                return repository.findById(id);
            }

            public SleepMetric create(SleepMetric entity) {
                return repository.save(entity);
            }

            public SleepMetric update(Long id, SleepMetric entity) {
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


            public void saveMany(List<SleepMetric> activities) {
                repository.saveAll(activities);
            }
        }
