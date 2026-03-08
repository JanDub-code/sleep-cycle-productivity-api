package cz.mendelu.ea.domain.activity;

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

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.*;

@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql("/test-data/cleanup.sql")
@Sql("/test-data/base-data.sql")
public class ActivityIntegrationTest {

    private final static String BASE_URI = "http://localhost";

    @LocalServerPort
    private int port;

    @BeforeEach
    public void configureRestAssured() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.port = port;
    }

    @Test
    public void testGetAllActivities() {
        given()
                .when()
                .get("/activities_lifestyle")
                .then()
                .log().all()
                .statusCode(200)
                .body("size()", is(2))
                .body("id", containsInAnyOrder(1, 2))
                .body("personId", containsInAnyOrder(1860, 1769))
                .body("exerciseMins", containsInAnyOrder(86, 32))
                .body("caffeineIntakeMg", containsInAnyOrder(87, 21))
                .body("screenTimeBeforeBedMins", containsInAnyOrder(116, 88));
    }

    @Test
    public void testGetActivityById() {
        given()
                .when()
                .get("/activities_lifestyle/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is("2024-04-12"))
                .body("personId", is(1860))
                .body("exerciseMins", is(86))
                .body("caffeineIntakeMg", is(87))
                .body("screenTimeBeforeBedMins", is(116));
    }

    @Test
    public void testGetActivityById_NotFound() {
        given()
                .when()
                .get("/activities_lifestyle/3")
                .then()
                .statusCode(404);
    }

    @Test
    public void testCreateActivity() {
        ActivityRequest req = new ActivityRequest(
                LocalDate.of(2025, 1, 1),
                999L,
                15,
                120,
                30
        );

        int newId = given()
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/activities_lifestyle")
                .then()
                .statusCode(201)
                .body("personId", is(999))
                .body("exerciseMins", is(15))
                .body("caffeineIntakeMg", is(120))
                .body("screenTimeBeforeBedMins", is(30))
                .extract()
                .path("id");

        when()
                .get("/activities_lifestyle/" + newId)
                .then()
                .statusCode(200)
                .body("id", is(newId))
                .body("personId", is(999))
                .body("exerciseMins", is(15))
                .body("caffeineIntakeMg", is(120))
                .body("screenTimeBeforeBedMins", is(30));
    }

    @Test
    public void testCreateActivity_BadRequest() {
        // chybí datum
        ActivityRequest bad = new ActivityRequest(null, 1L, 10, 20, 5);
        given()
                .contentType(ContentType.JSON)
                .body(bad)
                .when()
                .post("/activities_lifestyle")
                .then()
                .statusCode(400);
    }

    @Test
    public void testUpdateActivity() {
        ActivityRequest update = new ActivityRequest(
                LocalDate.of(2024, 12, 31),
                1860L,
                100,
                200,
                50
        );
        given()
                .contentType(ContentType.JSON)
                .body(update)
                .when()
                .put("/activities_lifestyle/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is("2024-12-31"))
                .body("exerciseMins", is(100))
                .body("caffeineIntakeMg", is(200))
                .body("screenTimeBeforeBedMins", is(50));
    }

    @Test
    public void testUpdateActivity_NotFound() {
        ActivityRequest update = new ActivityRequest(
                LocalDate.of(2024, 12, 31),
                1L,
                10,
                10,
                10
        );
        given()
                .contentType(ContentType.JSON)
                .body(update)
                .when()
                .put("/activities_lifestyle/999999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteActivity() {
        when()
                .delete("/activities_lifestyle/2")
                .then()
                .statusCode(204);

    }
}
