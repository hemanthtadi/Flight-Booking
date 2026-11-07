package uk.ac.newcastle.enterprisemiddleware.booking;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.h2.H2DatabaseTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.flight.Flight;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestHTTPEndpoint(BookingResource.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
public class BookingResourceTest {

    private static Booking booking;

    @BeforeAll
    static void setup() {

        Customer customer = new Customer();
        customer.setId(100L);

        Flight flight = new Flight();
        flight.setId(100L);

        booking = new Booking();
        booking.setCustomer(customer);
        booking.setFlight(flight);
        booking.setCancelled(false);
    }

    @Test
    @Order(1)
    public void testCanCreateBooking() {

        given()
                .contentType(ContentType.JSON)
                .body(booking)
                .when()
                .post()
                .then()
                .statusCode(201);
    }

    @Test
    @Order(2)
    public void testCanGetBookings() {

        Response response =
                when()
                        .get()
                        .then()
                        .statusCode(200)
                        .extract().response();

        Booking[] result =
                response.body().as(Booking[].class);

        assertTrue(result.length >= 1);

        assertTrue(!result[0].isCancelled());
    }

    @Test
    @Order(3)
    public void testCanCancelBooking() {

        Response response =
                when()
                        .get()
                        .then()
                        .statusCode(200)
                        .extract().response();

        Booking[] bookings =
                response.body().as(Booking[].class);

        Long bookingId = bookings[0].getId();

        when()
                .delete("/" + bookingId)
                .then()
                .statusCode(200);

        Response updatedResponse =
                when()
                        .get()
                        .then()
                        .statusCode(200)
                        .extract().response();

        Booking[] updatedBookings =
                updatedResponse.body().as(Booking[].class);

        assertTrue(updatedBookings[0].isCancelled());
    }
}