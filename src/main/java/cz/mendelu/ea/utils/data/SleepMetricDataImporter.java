package cz.mendelu.ea.utils.data;

import com.opencsv.CSVReader;
import cz.mendelu.ea.domain.sleep.SleepMetric;
import cz.mendelu.ea.domain.sleep.SleepMetricService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class SleepMetricDataImporter {

    private final SleepMetricService sleepMetricService;
    private final ResourceLoader resourceLoader;

    public SleepMetricDataImporter(SleepMetricService sleepMetricService,
                                   ResourceLoader resourceLoader) {
        this.sleepMetricService = sleepMetricService;
        this.resourceLoader = resourceLoader;
    }

    @EventListener(ContextRefreshedEvent.class)
    @Transactional
    public void onApplicationReady() {
        if (sleepMetricService.getAll().isEmpty()) {
            Resource resource = resourceLoader.getResource("classpath:data/sleep_metrics.csv");
            List<SleepMetric> list = parseSleepMetrics(resource);
            if (!list.isEmpty()) {
                sleepMetricService.saveMany(list);
                log.info("Batch loaded {} sleep metric records successfully.", list.size());
            }
        } else {
            log.info("Skip import: sleep metrics already present ({} records).",
                    sleepMetricService.getAll().size());
        }
    }

    private List<SleepMetric> parseSleepMetrics(Resource resource) {
        List<SleepMetric> list = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(resource.getFile()))) {
            // skip header
            reader.skip(1);
            String[] line;
            while ((line = reader.readNext()) != null) {
                SleepMetric sm = new SleepMetric();
                sm.setDate(LocalDate.parse(line[0]));
                sm.setPersonId(Long.valueOf(line[1]));
                sm.setSleepStartTime(Double.parseDouble(line[2]));
                sm.setSleepEndTime(Double.parseDouble(line[3]));
                sm.setTotalSleepHours(Double.parseDouble(line[4]));
                sm.setSleepQuality(Double.parseDouble(line[5]));
                list.add(sm);
            }
        } catch (Exception e) {
            log.error("Error parsing sleep metrics CSV file", e);
        }
        return list;
    }
}
