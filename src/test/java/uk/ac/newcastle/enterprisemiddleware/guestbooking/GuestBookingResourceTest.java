package uk.ac.newcastle.enterprisemiddleware.guestbooking;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.h2.H2DatabaseTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import uk.ac.newcastle.enterprisemiddleware.booking.Booking;
import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.flight.Flight;

import static io.restassured.RestAssured.given;

@QuarkusTest
@TestHTTPEndpoint(GuestBookingResource.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
public class GuestBookingResourceTest {

    @Test
    public void testCanCreateGuestBooking() {

        Customer customer = new Customer();
        customer.setFirstName("Guest");
        customer.setLastName("Customer");
        customer.setEmail("guest@test.com");

        Flight flight = new Flight();
        flight.setId(100L);

        Booking booking = new Booking();
        booking.setFlight(flight);

        GuestBooking guestBooking =
                new GuestBooking();

        guestBooking.setCustomer(customer);
        guestBooking.setBooking(booking);

        given()
                .contentType(ContentType.JSON)
                .body(guestBooking)
                .when()
                .post()
                .then()
                .statusCode(201);
    }
}