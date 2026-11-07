package uk.ac.newcastle.enterprisemiddleware.flight;

import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

@Path("/flights")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FlightResource {

    @Inject
    FlightRepository repository;

    @GET
    @Operation(
            summary = "List all flights",
            description = "Returns all available flights"
    )
    @APIResponse(
            responseCode = "200",
            description = "Flights successfully retrieved"
    )
    public Response getAllFlights() {
        return Response.ok(repository.findAll()).build();
    }

    @GET
    @Path("/{id}")
    @Operation(
            summary = "Get flight by id",
            description = "Returns a flight with the specified id"
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Flight found"
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Flight not found"
            )
    })
    public Response getFlightById(@PathParam("id") Long id) {

        Flight flight = repository.findById(id);

        if (flight == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(flight).build();
    }

    @POST
    @Transactional
    @Operation(
            summary = "Create flight",
            description = "Creates a new flight"
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "201",
                    description = "Flight created successfully"
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Invalid flight data supplied"
            )
    })
    public Response createFlight(@Valid Flight flight) {

        repository.persist(flight);

        return Response.status(Response.Status.CREATED)
                .entity(flight)
                .build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @Operation(
            summary = "Delete flight",
            description = "Deletes a flight and all associated bookings"
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "204",
                    description = "Flight deleted successfully"
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Flight not found"
            )
    })
    public Response deleteFlight(@PathParam("id") Long id) {

        Flight flight = repository.findById(id);

        if (flight == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        repository.delete(flight);

        return Response.noContent().build();
    }
}