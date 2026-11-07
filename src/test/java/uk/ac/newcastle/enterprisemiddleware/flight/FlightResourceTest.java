package uk.ac.newcastle.enterprisemiddleware.flight;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.h2.H2DatabaseTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestHTTPEndpoint(FlightResource.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
public class FlightResourceTest {

    private static Flight flight;

    @BeforeAll
    static void setup() {

        flight = new Flight();

        flight.setFlightNumber("BA1234");
        flight.setOrigin("London");
        flight.setDestination("Hyderabad");
        flight.setPrice(650);
    }

    @Test
    @Order(1)
    public void testCanCreateFlight() {

        given()
                .contentType(ContentType.JSON)
                .body(flight)
                .when()
                .post()
                .then()
                .statusCode(201);
    }

    @Test
    @Order(2)
    public void testCanGetFlights() {

        Response response =
                when()
                        .get()
                        .then()
                        .statusCode(200)
                        .extract().response();

        Flight[] result = response.body().as(Flight[].class);

        assertTrue(result.length >= 1);

        assertTrue(
                flight.getFlightNumber().equals(result[0].getFlightNumber())
        );

        assertTrue(
                flight.getOrigin().equals(result[0].getOrigin())
        );

        assertTrue(
                flight.getDestination().equals(result[0].getDestination())
        );
    }
}