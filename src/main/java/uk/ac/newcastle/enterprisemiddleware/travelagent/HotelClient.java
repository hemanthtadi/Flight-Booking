package uk.ac.newcastle.enterprisemiddleware.travelagent;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import javax.ws.rs.DELETE;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;

@RegisterRestClient(configKey = "hotel-api")
@Path("/api/v1/bookings")
public interface HotelClient {

    @POST
    Response createBooking(HotelBookingRequest request);

    @DELETE
    @Path("/{id}")
    Response cancelBooking(@PathParam("id") Long id);
}