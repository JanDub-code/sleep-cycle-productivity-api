package cz.mendelu.ea.domain.emotion;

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
public class EmotionalStressIntegrationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void configureRestAssured() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    public void testGetAllEmotionalStress() {
        when()
                .get("/emotional_stress")
                .then()
                .statusCode(200)
                .body("size()", is(2))
                .body("id", containsInAnyOrder(1, 2))
                .body("personId", containsInAnyOrder(1860, 1769))
                .body("moodScore", containsInAnyOrder(3F, 3F))
                .body("stressLevel", containsInAnyOrder(6F, 7F));
    }

    @Test
    public void testGetEmotionalStressById() {
        when()
                .get("/emotional_stress/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is("2024-04-12"))
                .body("personId", is(1860))
                .body("moodScore", is(3F))
                .body("stressLevel", is(6F));
    }

    @Test
    public void testGetEmotionalStressById_NotFound() {
        when()
                .get("/emotional_stress/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testCreateEmotionalStress() {
        EmotionalStressRequest req = new EmotionalStressRequest(
                LocalDate.of(2025, 1, 1),
                123L,
                5D,
                8D
        );

        int newId =
                given()
                        .contentType(ContentType.JSON)
                        .body(req)
                        .when()
                        .post("/emotional_stress")
                        .then()
                        .statusCode(201)
                        .body("personId", is(123))
                        .body("moodScore", is(5F))
                        .body("stressLevel", is(8F))
                        .extract()
                        .path("id");

        when()
                .get("/emotional_stress/" + newId)
                .then()
                .statusCode(200)
                .body("id", is(newId))
                .body("personId", is(123))
                .body("moodScore", is(5F))
                .body("stressLevel", is(8F));
    }

    @Test
    public void testCreateEmotionalStress_BadRequest() {
        // missing moodScore (null)
        EmotionalStressRequest bad = new EmotionalStressRequest(
                LocalDate.now(), 123L, null, 4D
        );

        given()
                .contentType(ContentType.JSON)
                .body(bad)
                .when()
                .post("/emotional_stress")
                .then()
                .statusCode(400);
    }

    @Test
    public void testUpdateEmotionalStress() {
        EmotionalStressRequest update = new EmotionalStressRequest(
                LocalDate.of(2024, 12, 31),
                1860L,
                4D,
                9D
        );

        given()
                .contentType(ContentType.JSON)
                .body(update)
                .when()
                .put("/emotional_stress/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("date", is("2024-12-31"))
                .body("moodScore", is(4F))
                .body("stressLevel", is(9F));
    }

    @Test
    public void testUpdateEmotionalStress_NotFound() {
        EmotionalStressRequest update = new EmotionalStressRequest(
                LocalDate.of(2024, 12, 31),
                1L,
                2D,
                3D
        );

        given()
                .contentType(ContentType.JSON)
                .body(update)
                .when()
                .put("/emotional_stress/999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteEmotionalStress() {
        when()
                .delete("/emotional_stress/2")
                .then()
                .statusCode(204);

        when()
                .get("/emotional_stress/2")
                .then()
                .statusCode(404);
    }
}
