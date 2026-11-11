package uk.ac.newcastle.enterprisemiddleware.travelagent;

import org.eclipse.microprofile.rest.client.inject.RestClient;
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

    @Inject
    @RestClient
    HotelClient hotelClient;

    @Inject
    @RestClient
    TaxiClient taxiClient;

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

        if (customer == null) {
            return Response.status(
                            Response.Status.NOT_FOUND)
                    .entity("Travel Agent customer not found")
                    .build();
        }

        if (flight == null) {
            return Response.status(
                            Response.Status.NOT_FOUND)
                    .entity("Flight not found")
                    .build();
        }

        Booking booking = new Booking();

        booking.setCustomer(customer);
        booking.setFlight(flight);

        bookingRepository.persist(booking);

        /*
         * Hotel booking
         */

        HotelBookingRequest hotelRequest =
                new HotelBookingRequest();

        hotelRequest.setCustomerId(1L);
        hotelRequest.setHotelId(2L);

        hotelRequest.setBookingDate(
                request.getBookingDate());

        System.out.println("HOTEL CUSTOMER ID = "
                + hotelRequest.getCustomerId());

        System.out.println("HOTEL HOTEL ID = "
                + hotelRequest.getHotelId());

        System.out.println("HOTEL DATE = "
                + hotelRequest.getBookingDate());

        Response hotelResponse;

        try {
            hotelResponse =
                    hotelClient.createBooking(
                            hotelRequest);
        } catch (Exception e) {

            rollbackFlightBooking(booking);

            return Response.status(
                            Response.Status.BAD_REQUEST)
                    .entity("Hotel booking failed. "
                            + "Flight booking rolled back.")
                    .build();
        }

        if (hotelResponse.getStatus() >= 400) {

            booking.setCancelled(true);

            return Response.status(
                            Response.Status.BAD_REQUEST)
                    .entity("Hotel booking failed")
                    .build();
        }

        /*
         * Taxi booking
         */

        TaxiBookingRequest taxiRequest =
                new TaxiBookingRequest();

        taxiRequest.setCustomerId(1L);
        taxiRequest.setTaxiId(2L);

        taxiRequest.setDate(
                request.getBookingDate());

        Response taxiResponse =
                taxiClient.createBooking(
                        taxiRequest);

        if (taxiResponse.getStatus() >= 400) {

            booking.setCancelled(true);

            return Response.status(
                            Response.Status.BAD_REQUEST)
                    .entity("Taxi booking failed")
                    .build();
        }

        TravelAgentBooking travelBooking =
                new TravelAgentBooking();

        travelBooking.setFlightBookingId(
                booking.getId());

        /*
         * Temporary values.
         * Later we can extract the real ids
         * returned from the remote APIs.
         */

        travelBooking.setHotelBookingId(1L);
        travelBooking.setTaxiBookingId(1L);

        travelAgentRepository.persist(
                travelBooking);

        return Response.status(
                        Response.Status.CREATED)
                .entity(travelBooking)
                .build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response cancelTravelBooking(
            @PathParam("id") Long id) {

        TravelAgentBooking booking =
                travelAgentRepository.findById(id);

        if (booking == null) {
            return Response.status(
                            Response.Status.NOT_FOUND)
                    .build();
        }

        booking.setCancelled(true);

        return Response.ok(booking)
                .build();
    }

    private void rollbackFlightBooking(
            Booking booking) {

        if (booking != null) {
            booking.setCancelled(true);
        }
    }
}