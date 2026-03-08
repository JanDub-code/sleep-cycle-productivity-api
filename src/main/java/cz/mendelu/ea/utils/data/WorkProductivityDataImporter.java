package cz.mendelu.ea.utils.data;

import com.opencsv.CSVReader;
import cz.mendelu.ea.domain.work.WorkProductivity;
import cz.mendelu.ea.domain.work.WorkProductivityService;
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
public class WorkProductivityDataImporter {

    private final WorkProductivityService workProductivityService;
    private final ResourceLoader resourceLoader;

    public WorkProductivityDataImporter(WorkProductivityService workProductivityService,
                                        ResourceLoader resourceLoader) {
        this.workProductivityService = workProductivityService;
        this.resourceLoader = resourceLoader;
    }

    @EventListener(ContextRefreshedEvent.class)
    @Transactional
    public void onApplicationReady() {
        if (workProductivityService.getAll().isEmpty()) {
            Resource resource = resourceLoader.getResource("classpath:data/work_productivity.csv");
            List<WorkProductivity> list = parseWorkProductivity(resource);
            if (!list.isEmpty()) {
                workProductivityService.saveMany(list);
                log.info("Batch loaded {} work productivity records successfully.", list.size());
            }
        } else {
            log.info("Skip import: work productivity data already present ({} records).",
                    workProductivityService.getAll().size());
        }
    }

    private List<WorkProductivity> parseWorkProductivity(Resource resource) {
        List<WorkProductivity> list = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(resource.getFile()))) {
            // skip header
            reader.skip(1);
            String[] line;
            while ((line = reader.readNext()) != null) {
                WorkProductivity wp = new WorkProductivity();
                wp.setDate(LocalDate.parse(line[0]));
                wp.setPersonId(Long.valueOf(line[1]));
                wp.setWorkHours(Double.parseDouble(line[2]));
                wp.setProductivityScore(Double.parseDouble(line[3]));
                list.add(wp);
            }
        } catch (Exception e) {
            log.error("Error parsing work productivity CSV file", e);
        }
        return list;
    }
}
