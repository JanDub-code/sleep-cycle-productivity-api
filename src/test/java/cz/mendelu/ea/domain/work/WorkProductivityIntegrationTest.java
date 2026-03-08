package cz.mendelu.ea.domain.work;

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
public class WorkProductivityIntegrationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    public void testGetAllWorkProductivity() {
        when()
                .get("/work_productivity")
                .then()
                .statusCode(200)
                .body("size()", is(2))
                .body("id", containsInAnyOrder(1, 2))
                .body("personId", containsInAnyOrder(1860, 1769))
                .body("workHours", containsInAnyOrder(8.0F, 7.5F))
                .body("productivityScore", containsInAnyOrder(0.85F, 0.92F));
    }

    @Test
    public void testGetWorkProductivityById() {
        when()
                .get("/work_productivity/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is("2024-04-12"))
                .body("personId", is(1860))
                .body("workHours", is(8.0F))
                .body("productivityScore", is(0.85F));
    }

    @Test
    public void testGetWorkProductivityById_NotFound() {
        when()
                .get("/work_productivity/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testCreateWorkProductivity() {
        WorkProductivityRequest req = new WorkProductivityRequest(
                LocalDate.of(2025,1,1),
                123L,
                9.0,
                0.78
        );

        int newId =
                given()
                        .contentType(ContentType.JSON)
                        .body(req)
                        .when()
                        .post("/work_productivity")
                        .then()
                        .statusCode(201)
                        .body("personId", is(123))
                        .body("workHours", is(9.0F))
                        .body("productivityScore", is(0.78F))
                        .extract()
                        .path("id");

        when()
                .get("/work_productivity/" + newId)
                .then()
                .statusCode(200)
                .body("id", is(newId))
                .body("personId", is(123))
                .body("workHours", is(9.0F))
                .body("productivityScore", is(0.78F));
    }

    @Test
    public void testCreateWorkProductivity_BadRequest() {
        // missing workHours
        WorkProductivityRequest bad = new WorkProductivityRequest(
                LocalDate.now(), 123L, null, 0.5
        );
        given()
                .contentType(ContentType.JSON)
                .body(bad)
                .when()
                .post("/work_productivity")
                .then()
                .statusCode(400);
    }

    @Test
    public void testUpdateWorkProductivity() {
        WorkProductivityRequest update = new WorkProductivityRequest(
                LocalDate.of(2024,12,31),
                1860L,
                7.5,
                0.95
        );
        given()
                .contentType(ContentType.JSON)
                .body(update)
                .when()
                .put("/work_productivity/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is("2024-12-31"))
                .body("workHours", is(7.5F))
                .body("productivityScore", is(0.95F));
    }

    @Test
    public void testUpdateWorkProductivity_NotFound() {
        WorkProductivityRequest update = new WorkProductivityRequest(
                LocalDate.of(2024,12,31),
                1L,
                6.0,
                0.80
        );
        given()
                .contentType(ContentType.JSON)
                .body(update)
                .when()
                .put("/work_productivity/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteWorkProductivity() {
        when()
                .delete("/work_productivity/2")
                .then()
                .statusCode(204);

        when()
                .get("/work_productivity/2")
                .then()
                .statusCode(404);
    }
}
