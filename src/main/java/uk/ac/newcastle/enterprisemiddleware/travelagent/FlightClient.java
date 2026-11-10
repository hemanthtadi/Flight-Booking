package uk.ac.newcastle.enterprisemiddleware.travelagent;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import uk.ac.newcastle.enterprisemiddleware.booking.Booking;

import javax.ws.rs.DELETE;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;

@RegisterRestClient(configKey = "flight-api")
@Path("/bookings")
public interface FlightClient {

    @POST
    Booking createBooking(Booking booking);

    @DELETE
    @Path("/{id}")
    Response cancelBooking(@PathParam("id") Long id);
}