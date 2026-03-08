package cz.mendelu.ea.domain.sleep;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
public class SleepMetricIntegrationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    public void testGetAllSleepMetrics() {
        when()
                .get("/sleep_metrics")
                .then()
                .statusCode(200)
                .body("size()", is(2))
                .body("id", containsInAnyOrder(1, 2))
                .body("personId", containsInAnyOrder(1860, 1769))
                .body("sleepStartTime", containsInAnyOrder(22.0F, 23.5F))
                .body("sleepEndTime", containsInAnyOrder(6.0F, 7.25F))
                .body("totalSleepHours", containsInAnyOrder(8.0F, 7.75F))
                .body("sleepQuality", containsInAnyOrder(4.5F, 3.8F));
    }

    @Test
    public void testGetSleepMetricById() {
        when()
                .get("/sleep_metrics/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is("2024-04-12"))
                .body("personId", is(1860))
                .body("sleepStartTime", is(22.0F))
                .body("sleepEndTime", is(6.0F))
                .body("totalSleepHours", is(8.0F))
                .body("sleepQuality", is(4.5F));
    }

    @Test
    public void testGetSleepMetricById_NotFound() {
        when()
                .get("/sleep_metrics/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testCreateSleepMetric() {
        SleepMetricRequest req = new SleepMetricRequest(
                LocalDate.of(2025,1,1),
                123L,
                23.0,      // as double hours
                7.0,
                8.0,
                5.0
        );

        int newId =
                given()
                        .contentType(ContentType.JSON)
                        .body(req)
                        .when()
                        .post("/sleep_metrics")
                        .then()
                        .statusCode(201)
                        .body("personId", is(123))
                        .body("sleepStartTime", is(23.0F))
                        .body("sleepEndTime", is(7.0F))
                        .body("totalSleepHours", is(8.0F))
                        .body("sleepQuality", is(5.0F))
                        .extract()
                        .path("id");

        when()
                .get("/sleep_metrics/" + newId)
                .then()
                .statusCode(200)
                .body("id", is(newId))
                .body("personId", is(123))
                .body("sleepStartTime", is(23.0F))
                .body("sleepEndTime", is(7.0F))
                .body("totalSleepHours", is(8.0F))
                .body("sleepQuality", is(5.0F));
    }

    @Test
    public void testCreateSleepMetric_BadRequest() {
        // missing sleepStartTime
        SleepMetricRequest bad = new SleepMetricRequest(
                LocalDate.now(), 123L, null, 6.0, 7.0, 4.0
        );
        given()
                .contentType(ContentType.JSON)
                .body(bad)
                .when()
                .post("/sleep_metrics")
                .then()
                .statusCode(400);
    }

    @Test
    public void testUpdateSleepMetric() {
        SleepMetricRequest update = new SleepMetricRequest(
                LocalDate.of(2024,12,31),
                1860L,
                22.5,
                6.5,
                8.0,
                4.8
        );
        given()
                .contentType(ContentType.JSON)
                .body(update)
                .when()
                .put("/sleep_metrics/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is("2024-12-31"))
                .body("sleepStartTime", is(22.5F))
                .body("sleepEndTime", is(6.5F))
                .body("totalSleepHours", is(8.0F))
                .body("sleepQuality", is(4.8F));
    }

    @Test
    public void testUpdateSleepMetric_NotFound() {
        SleepMetricRequest update = new SleepMetricRequest(
                LocalDate.of(2024,12,31),
                1L,
                22.0,
                6.0,
                8.0,
                4.0
        );
        given()
                .contentType(ContentType.JSON)
                .body(update)
                .when()
                .put("/sleep_metrics/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteSleepMetric() {
        when()
                .delete("/sleep_metrics/2")
                .then()
                .statusCode(204);

        when()
                .get("/sleep_metrics/2")
                .then()
                .statusCode(404);
    }
}
