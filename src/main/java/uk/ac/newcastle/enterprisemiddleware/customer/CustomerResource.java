package uk.ac.newcastle.enterprisemiddleware.customer;

import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

@Path("/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {

    @Inject
    CustomerRepository repository;

    @GET
    @Operation(
            summary = "List all customers",
            description = "Returns all customers in the system"
    )
    @APIResponse(
            responseCode = "200",
            description = "Customers successfully retrieved"
    )
    public Response getAllCustomers() {
        return Response.ok(repository.findAll()).build();
    }

    @GET
    @Path("/{id}")
    @Operation(
            summary = "Get customer by id",
            description = "Returns a customer with the specified id"
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Customer found"
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Customer not found"
            )
    })
    public Response getCustomerById(@PathParam("id") Long id) {

        Customer customer = repository.findById(id);

        if (customer == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(customer).build();
    }

    @POST
    @Transactional
    @Operation(
            summary = "Create customer",
            description = "Creates a new customer"
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "201",
                    description = "Customer created successfully"
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Invalid customer data supplied"
            )
    })
    public Response createCustomer(@Valid Customer customer) {

        repository.persist(customer);

        return Response.status(Response.Status.CREATED)
                .entity(customer)
                .build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @Operation(
            summary = "Delete customer",
            description = "Deletes a customer and all associated bookings"
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "204",
                    description = "Customer deleted successfully"
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Customer not found"
            )
    })
    public Response deleteCustomer(@PathParam("id") Long id) {

        Customer customer = repository.findById(id);

        if (customer == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        repository.delete(customer);

        return Response.noContent().build();
    }
}