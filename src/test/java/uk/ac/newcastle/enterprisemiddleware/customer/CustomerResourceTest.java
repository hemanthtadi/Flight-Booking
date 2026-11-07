package uk.ac.newcastle.enterprisemiddleware.customer;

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
@TestHTTPEndpoint(CustomerResource.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTestResource(H2DatabaseTestResource.class)
public class CustomerResourceTest {

    private static Customer customer;

    @BeforeAll
    static void setup() {

        customer = new Customer();

        customer.setFirstName("Hemanth");
        customer.setLastName("Tadi");
        customer.setEmail("hemanth@test.com");
    }

    @Test
    @Order(1)
    public void testCanCreateCustomer() {

        given()
                .contentType(ContentType.JSON)
                .body(customer)
                .when()
                .post()
                .then()
                .statusCode(201);
    }

    @Test
    @Order(2)
    public void testCanGetCustomers() {

        Response response =
                when()
                        .get()
                        .then()
                        .statusCode(200)
                        .extract().response();

        Customer[] result = response.body().as(Customer[].class);

        assertTrue(result.length >= 1);

        assertTrue(
                customer.getFirstName().equals(result[0].getFirstName()),
                "First name not equal"
        );

        assertTrue(
                customer.getLastName().equals(result[0].getLastName()),
                "Last name not equal"
        );

        assertTrue(
                customer.getEmail().equals(result[0].getEmail()),
                "Email not equal"
        );
    }
}