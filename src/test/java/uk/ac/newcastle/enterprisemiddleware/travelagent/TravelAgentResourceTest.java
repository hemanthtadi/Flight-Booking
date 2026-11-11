package uk.ac.newcastle.enterprisemiddleware.travelagent;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.h2.H2DatabaseTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;

@QuarkusTest
@TestHTTPEndpoint(TravelAgentResource.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
public class TravelAgentResourceTest {

    @Test
    public void testCanGetTravelBookings() {

        when()
                .get()
                .then()
                .statusCode(200);
    }

    @Test
    public void testTravelBookingHandlesFailure() {

        TravelAgentRequest request =
                new TravelAgentRequest();

        request.setFlightId(999L);
        request.setHotelId(999L);
        request.setTaxiId(999L);
        request.setBookingDate("2026-12-01");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post()
                .then()
                .statusCode(404);
    }
}