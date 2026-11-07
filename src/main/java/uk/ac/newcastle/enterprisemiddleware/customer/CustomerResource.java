package uk.ac.newcastle.enterprisemiddleware.customer;

import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {

    @Inject
    CustomerRepository repository;

    @GET
    public Response getAllCustomers() {
        return Response.ok(repository.findAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response getCustomerById(@PathParam("id") Long id) {

        Customer customer = repository.findById(id);

        if (customer == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(customer).build();
    }

    @POST
    @Transactional
    public Response createCustomer(@Valid Customer customer) {

        repository.persist(customer);

        return Response.status(Response.Status.CREATED)
                .entity(customer)
                .build();
    }
}