package cz.mendelu.ea.utils.data;

import com.opencsv.CSVReader;
import cz.mendelu.ea.domain.demographic.Demographic;
import cz.mendelu.ea.domain.demographic.DemographicService;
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
public class DemographicDataImporter {

    private final DemographicService demographicService;
    private final ResourceLoader resourceLoader;

    public DemographicDataImporter(DemographicService demographicService,
                                   ResourceLoader resourceLoader) {
        this.demographicService = demographicService;
        this.resourceLoader = resourceLoader;
    }

    @EventListener(ContextRefreshedEvent.class)
    @Transactional
    public void onApplicationReady() {
        if (demographicService.getAll().isEmpty()) {
            Resource resource = resourceLoader.getResource("classpath:data/demographics.csv");
            List<Demographic> list = parseDemographics(resource);
            if (!list.isEmpty()) {
                demographicService.saveMany(list);
                log.info("Batch loaded {} demographic records successfully.", list.size());
            }
        } else {
            log.info("Skip import: demographics already present ({} records).",
                    demographicService.getAll().size());
        }
    }


    private List<Demographic> parseDemographics(Resource resource) {
        List<Demographic> list = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(resource.getFile()))) {
            reader.skip(1);
            String[] line;
            while ((line = reader.readNext()) != null) {
                Demographic d = new Demographic();
                d.setPersonId(Long.valueOf(line[0]));
                d.setAge(Integer.parseInt(line[1]));
                d.setGender(line[2]);
                d.setDate(LocalDate.parse(line[3]));


                list.add(d);
            }
        } catch (Exception e) {
            log.error("Error parsing demographics CSV file", e);
        }
        return list;
    }
}
