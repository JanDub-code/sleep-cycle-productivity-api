package cz.mendelu.ea.utils.data;

import com.opencsv.CSVReader;
import cz.mendelu.ea.domain.emotion.EmotionalStress;
import cz.mendelu.ea.domain.emotion.EmotionalStressService;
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
import java.util.NoSuchElementException;

@Service
@Slf4j
public class EmotionalStressDataImporter {

    private final EmotionalStressService emotionalStressService;
    private final ResourceLoader resourceLoader;

    public EmotionalStressDataImporter(EmotionalStressService emotionalStressService,
                                       ResourceLoader resourceLoader) {
        this.emotionalStressService = emotionalStressService;
        this.resourceLoader = resourceLoader;
    }

    @EventListener(ContextRefreshedEvent.class)
    @Transactional
    public void onApplicationReady() {
        if (emotionalStressService.getAll().isEmpty()) {
            Resource resource = resourceLoader.getResource("classpath:data/emotional_stress.csv");
            List<EmotionalStress> list = parseEmotionalStress(resource);
            if (!list.isEmpty()) {
                emotionalStressService.saveMany(list);
                log.info("Batch loaded {} emotional stress records successfully.", list.size());
            }
        } else {
            log.info("Skip import: emotional stress data already present ({} records).",
                    emotionalStressService.getAll().size());
        }
    }

    private List<EmotionalStress> parseEmotionalStress(Resource resource) {
        List<EmotionalStress> list = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(resource.getFile()))) {
            // skip header
            reader.skip(1);
            String[] line;
            while ((line = reader.readNext()) != null) {
                EmotionalStress es = new EmotionalStress();
                es.setDate(LocalDate.parse(line[0]));
                es.setPersonId(Long.valueOf(line[1]));
                es.setMoodScore(Double.valueOf(line[2]));
                es.setStressLevel(Double.valueOf(line[3]));
                list.add(es);
            }
        } catch (Exception e) {
            log.error("Error parsing emotional stress CSV file", e);
        }
        return list;
    }
}
