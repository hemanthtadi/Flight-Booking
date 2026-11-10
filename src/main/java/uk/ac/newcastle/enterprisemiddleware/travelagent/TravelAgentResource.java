package uk.ac.newcastle.enterprisemiddleware.travelagent;

import uk.ac.newcastle.enterprisemiddleware.booking.Booking;
import uk.ac.newcastle.enterprisemiddleware.booking.BookingRepository;
import uk.ac.newcastle.enterprisemiddleware.customer.Customer;
import uk.ac.newcastle.enterprisemiddleware.customer.CustomerRepository;
import uk.ac.newcastle.enterprisemiddleware.flight.Flight;
import uk.ac.newcastle.enterprisemiddleware.flight.FlightRepository;

import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/travelagent")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TravelAgentResource {

    @Inject
    BookingRepository bookingRepository;

    @Inject
    CustomerRepository customerRepository;

    @Inject
    FlightRepository flightRepository;

    @Inject
    TravelAgentRepository travelAgentRepository;

    @GET
    public Response getAllBookings() {
        return Response.ok(
                        travelAgentRepository.findAll())
                .build();
    }

    @POST
    @Transactional
    public Response createTravelBooking(
            TravelAgentRequest request) {

        Customer customer =
                customerRepository.findById(1L);

        Flight flight =
                flightRepository.findById(
                        request.getFlightId());

        if (customer == null || flight == null) {
            return Response.status(
                            Response.Status.NOT_FOUND)
                    .build();
        }

        Booking booking = new Booking();

        booking.setCustomer(customer);
        booking.setFlight(flight);

        bookingRepository.persist(booking);

        TravelAgentBooking travelBooking =
                new TravelAgentBooking();

        travelBooking.setFlightBookingId(
                booking.getId());

        travelAgentRepository.persist(
                travelBooking);

        return Response.status(
                        Response.Status.CREATED)
                .entity(travelBooking)
                .build();
    }
}