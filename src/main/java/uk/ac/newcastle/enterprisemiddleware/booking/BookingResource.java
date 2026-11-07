package uk.ac.newcastle.enterprisemiddleware.booking;

import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookingResource {

    @Inject
    BookingRepository repository;

    @GET
    @Operation(
            summary = "List all bookings",
            description = "Returns all bookings in the system"
    )
    @APIResponse(
            responseCode = "200",
            description = "Bookings successfully retrieved"
    )
    public Response getAllBookings() {
        return Response.ok(repository.findAll()).build();
    }

    @GET
    @Path("/{id}")
    @Operation(
            summary = "Get booking by id",
            description = "Returns a booking with the specified id"
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Booking found"
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Booking not found"
            )
    })
    public Response getBookingById(@PathParam("id") Long id) {

        Booking booking = repository.findById(id);

        if (booking == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(booking).build();
    }

    @POST
    @Transactional
    @Operation(
            summary = "Create booking",
            description = "Creates a new booking for a customer and flight"
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "201",
                    description = "Booking created successfully"
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Invalid booking data supplied"
            )
    })
    public Response createBooking(@Valid Booking booking) {

        repository.persist(booking);

        return Response.status(Response.Status.CREATED)
                .entity(booking)
                .build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @Operation(
            summary = "Cancel booking",
            description = "Cancels an existing booking"
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Booking cancelled successfully"
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Booking not found"
            )
    })
    public Response cancelBooking(@PathParam("id") Long id) {

        Booking booking = repository.findById(id);

        if (booking == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        booking.setCancelled(true);
        repository.update(booking);

        return Response.ok(booking).build();
    }
}