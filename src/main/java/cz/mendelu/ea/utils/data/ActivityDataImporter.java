package cz.mendelu.ea.utils.data;

import com.opencsv.CSVReader;
import cz.mendelu.ea.domain.activity.Activity;
import cz.mendelu.ea.domain.activity.ActivityService;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ActivityDataImporter {

    private final ActivityService activityService;
    private final ResourceLoader resourceLoader;

    public ActivityDataImporter(ActivityService activityService, ResourceLoader resourceLoader) {
        this.activityService = activityService;
        this.resourceLoader = resourceLoader;
    }

    @EventListener(ContextRefreshedEvent.class)
    @Transactional
    public void onApplicationReady() {
        if (activityService.getAll().isEmpty()) {
            Resource resource = resourceLoader.getResource("classpath:data/activities_lifestyle.csv");
            List<Activity> activityList = parseActivities(resource);
            if (!activityList.isEmpty()) {
                activityService.saveMany(activityList);
                log.info("Batch loaded {} activity records successfully.", activityList.size());
            }
        } else {
            log.info("Skip import: activities already present ({} records).", activityService.getAll().size());
        }
    }

    private List<Activity> parseActivities(Resource resource) {
        List<Activity> activityList = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(resource.getFile()))) {
            reader.skip(1);
            String[] nextLine;
            while ((nextLine = reader.readNext()) != null) {
                Activity activity = new Activity();
                activity.setDate(LocalDate.parse(nextLine[0]));
                activity.setPersonId(Long.valueOf(nextLine[1]));
                activity.setExerciseMins(Integer.parseInt(nextLine[2]));
                activity.setCaffeineIntakeMg(Integer.parseInt(nextLine[3]));
                activity.setScreenTimeBeforeBedMins(Integer.parseInt(nextLine[4]));
                activityList.add(activity);
            }
        } catch (Exception e) {
            log.error("Error parsing activities CSV file", e);
        }
        return activityList;
    }
}
