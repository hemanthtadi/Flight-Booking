package uk.ac.newcastle.enterprisemiddleware.booking;

import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.validation.Valid;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookingResource {

    @Inject
    BookingRepository repository;

    @GET
    public Response getAllBookings() {
        return Response.ok(repository.findAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response getBookingById(@PathParam("id") Long id) {

        Booking booking = repository.findById(id);

        if (booking == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(booking).build();
    }

    @POST
    @Transactional
    public Response createBooking(@Valid Booking booking) {

        repository.persist(booking);

        return Response.status(Response.Status.CREATED)
                .entity(booking)
                .build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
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