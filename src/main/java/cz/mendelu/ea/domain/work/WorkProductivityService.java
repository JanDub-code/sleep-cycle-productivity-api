
        package cz.mendelu.ea.domain.work;

        import cz.mendelu.ea.domain.sleep.SleepMetric;
        import org.springframework.stereotype.Service;
import java.util.*;

        @Service
        public class WorkProductivityService {

            private final WorkProductivityRepository repository;

            public WorkProductivityService(WorkProductivityRepository repository) {
                this.repository = repository;
            }

            public List<WorkProductivity> getAll() {
                List<WorkProductivity> list = new ArrayList<>();
                repository.findAll().forEach(list::add);
                return list;
            }

            public Optional<WorkProductivity> getById(Long id) {
                return repository.findById(id);
            }

            public WorkProductivity create(WorkProductivity entity) {
                return repository.save(entity);
            }

            public WorkProductivity update(Long id, WorkProductivity entity) {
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


            public void saveMany(List<WorkProductivity> activities) {
                repository.saveAll(activities);
            }
        }
