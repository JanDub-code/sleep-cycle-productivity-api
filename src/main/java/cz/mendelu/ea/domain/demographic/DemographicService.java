
        package cz.mendelu.ea.domain.demographic;

        import cz.mendelu.ea.domain.activity.Activity;
        import org.springframework.stereotype.Service;
import java.util.*;

        @Service
        public class DemographicService {

            private final DemographicRepository repository;

            public DemographicService(DemographicRepository repository) {
                this.repository = repository;
            }

            public List<Demographic> getAll() {
                List<Demographic> list = new ArrayList<>();
                repository.findAll().forEach(list::add);
                return list;
            }

            public Optional<Demographic> getById(Long id) {
                return repository.findById(id);
            }

            public Demographic create(Demographic entity) {
                return repository.save(entity);
            }

            public Demographic update(Long id, Demographic entity) {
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


            public void saveMany(List<Demographic> activities) {
                repository.saveAll(activities);
            }
        }
