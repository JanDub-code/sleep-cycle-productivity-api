
        package cz.mendelu.ea.domain.activity;

import org.springframework.stereotype.Service;
import java.util.*;

        @Service
        public class ActivityService {

            private final ActivityRepository repository;

            public ActivityService(ActivityRepository repository) {
                this.repository = repository;
            }

            public List<Activity> getAll() {
                List<Activity> list = new ArrayList<>();
                repository.findAll().forEach(list::add);
                return list;
            }

            public Optional<Activity> getById(Long id) {
                return repository.findById(id);
            }

            public Activity create(Activity entity) {
                return repository.save(entity);
            }

            public Activity update(Long id, Activity entity) {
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


            public void saveMany(List<Activity> activities) {
                repository.saveAll(activities);
            }
        }
