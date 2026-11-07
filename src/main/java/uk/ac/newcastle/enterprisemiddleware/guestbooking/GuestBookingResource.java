package uk.ac.newcastle.enterprisemiddleware.guestbooking;

import uk.ac.newcastle.enterprisemiddleware.booking.Booking;
import uk.ac.newcastle.enterprisemiddleware.booking.BookingRepository;
import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.customer.CustomerRepository;

import javax.inject.Inject;
import javax.transaction.UserTransaction;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

@Path("/guestbookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GuestBookingResource {

    @Inject
    CustomerRepository customerRepository;

    @Inject
    BookingRepository bookingRepository;

    @Inject
    UserTransaction userTransaction;

    @POST
    @Operation(
            summary = "Create guest booking",
            description = "Creates a customer and booking within a single transaction"
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "201",
                    description = "Customer and booking created successfully"
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Transaction failed and was rolled back"
            )
    })
    public Response createGuestBooking(GuestBooking guestBooking) {

        try {

            userTransaction.begin();

            Customer customer = guestBooking.getCustomer();

            customerRepository.persist(customer);

            Booking booking = guestBooking.getBooking();

            booking.setCustomer(customer);

            bookingRepository.persist(booking);

            userTransaction.commit();

            return Response.status(Response.Status.CREATED)
                    .entity(booking)
                    .build();

        } catch (Exception e) {

            try {
                userTransaction.rollback();
            } catch (Exception ignored) {
            }

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }
}