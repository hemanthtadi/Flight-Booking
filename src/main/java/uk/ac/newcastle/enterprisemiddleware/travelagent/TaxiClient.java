package uk.ac.newcastle.enterprisemiddleware.travelagent;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import javax.ws.rs.DELETE;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;

@RegisterRestClient(configKey = "taxi-api")
@Path("/booking")
public interface TaxiClient {

    @POST
    Response createBooking(TaxiBookingRequest request);

    @DELETE
    @Path("/{id}")
    Response cancelBooking(@PathParam("id") Long id);
}