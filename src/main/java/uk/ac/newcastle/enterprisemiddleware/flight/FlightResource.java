package uk.ac.newcastle.enterprisemiddleware.flight;

import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/flights")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FlightResource {

    @Inject
    FlightRepository repository;

    @GET
    public Response getAllFlights() {
        return Response.ok(repository.findAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response getFlightById(@PathParam("id") Long id) {

        Flight flight = repository.findById(id);

        if (flight == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(flight).build();
    }

    @POST
    @Transactional
    public Response createFlight(@Valid Flight flight) {

        repository.persist(flight);

        return Response.status(Response.Status.CREATED)
                .entity(flight)
                .build();
    }
}