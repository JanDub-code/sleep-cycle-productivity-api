package cz.mendelu.ea.domain.statistics;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.*;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
class StatisticsIntegrationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    /** 1️⃣ averagesWorkAndProdByGender */
    @Test
    void testWorkDemographicAverages() {
        when()
                .get("/statistics/work-demographics/averages-by-gender")
                .then()
                .statusCode(200);
    }

    /** 2️⃣ sleepActivityCorrelations */
    @Test
    void testSleepActivityCorrelations() {
        when()
                .get("/statistics/sleep-activity/correlations")
                .then()
                .statusCode(200);
    }

    /** 3️⃣ workHoursVsProductivity */
    @Test
    void testWorkHoursProductivityCorrelation() {
        when()
                .get("/statistics/work/correlation-hours-productivity")
                .then()
                .statusCode(200);

    }

    /** 4️⃣ averagesMoodAndStressByGender */
    @Test
    void testMoodStressByGender() {
        when()
                .get("/statistics/emotion-demographics/averages-by-gender")
                .then()
                .statusCode(200);


    }

    /** 5️⃣ averagesActivityByGender */
    @Test
    void testActivityByGender() {
        when()
                .get("/statistics/activity-demographics/averages-by-gender")
                .then()
                .statusCode(200);

    }
}
