package cz.mendelu.ea.domain.demographic;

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
public class DemographicIntegrationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void configureRestAssured() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    public void testGetAllDemographics() {
        when()
                .get("/demographics")
                .then()
                .statusCode(200)
                .body("size()", is(2))
                .body("id", containsInAnyOrder(1, 2))
                .body("personId", containsInAnyOrder(1860, 1769))
                .body("age", containsInAnyOrder(25, 30))
                .body("gender", containsInAnyOrder("M", "F"));
    }

    @Test
    public void testGetDemographicById() {
        when()
                .get("/demographics/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is("2024-04-12"))
                .body("personId", is(1860))
                .body("age", is(25))
                .body("gender", is("M"));
    }

    @Test
    public void testGetDemographicById_NotFound() {
        when()
                .get("/demographics/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testCreateDemographic() {
        DemographicRequest req = new DemographicRequest(
                LocalDate.of(2025, 1, 1),
                123L,
                40,
                "F"
        );

        int newId =
                given()
                        .contentType(ContentType.JSON)
                        .body(req)
                        .when()
                        .post("/demographics")
                        .then()
                        .statusCode(201)
                        .body("personId", is(123))
                        .body("age", is(40))
                        .body("gender", is("F"))
                        .extract()
                        .path("id");

        when()
                .get("/demographics/" + newId)
                .then()
                .statusCode(200)
                .body("id", is(newId))
                .body("personId", is(123))
                .body("age", is(40))
                .body("gender", is("F"));
    }

    @Test
    public void testCreateDemographic_BadRequest() {
        // chybí personId
        DemographicRequest bad = new DemographicRequest(
                LocalDate.now(), null, 20, "M"
        );
        given()
                .contentType(ContentType.JSON)
                .body(bad)
                .when()
                .post("/demographics")
                .then()
                .statusCode(400);
    }

    @Test
    public void testUpdateDemographic() {
        DemographicRequest update = new DemographicRequest(
                LocalDate.of(2024, 12, 31),
                1860L,
                28,
                "M"
        );
        given()
                .contentType(ContentType.JSON)
                .body(update)
                .when()
                .put("/demographics/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is("2024-12-31"))
                .body("age", is(28))
                .body("gender", is("M"));
    }

    @Test
    public void testUpdateDemographic_NotFound() {
        DemographicRequest update = new DemographicRequest(
                LocalDate.of(2024, 12, 31),
                1L,
                22,
                "F"
        );
        given()
                .contentType(ContentType.JSON)
                .body(update)
                .when()
                .put("/demographics/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteDemographic() {
        when()
                .delete("/demographics/2")
                .then()
                .statusCode(204);

        when()
                .get("/demographics/2")
                .then()
                .statusCode(404);
    }
}
