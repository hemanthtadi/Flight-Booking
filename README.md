# Flight Booking and Travel Agent API

A Quarkus REST API for managing customers, flights, and bookings. The project also supports guest checkout and combined travel bookings by integrating with independent Hotel and Taxi APIs.

## Features

| Component | Supported operations |
| --- | --- |
| Customers | Create, list, and delete customers |
| Flights | Create, list, and delete flights |
| Bookings | Create, list, and cancel flight bookings |
| Guest bookings | Create a customer and a flight booking in a single transaction |
| Travel agent | Create, list, and cancel combined travel bookings |

The API validates incoming requests and documents endpoints, request bodies, responses, and error codes through Swagger UI.

## How the Project Works

### Part 1 — Flight Booking Service

The service exposes REST resources for customers, flights, and bookings. Each resource uses a repository to persist its corresponding JPA entity.

### Part 2 — Persistence and Transactions

- **Cascade deletion.** Deleting a customer or flight removes its associated bookings, preserving referential integrity.
- **Guest booking.** The service uses JTA `UserTransaction` to create a customer and the associated booking in one transaction. If booking creation fails after customer creation, the transaction rolls back both operations.

### Part 3 — Travel Agent Service

The Travel Agent service combines a local flight booking with Hotel and Taxi bookings through MicroProfile REST Clients. It uses a dedicated entity and repository to persist travel-agent bookings.

If a Hotel or Taxi request fails, the service rolls back the local flight booking. Hotel and Taxi manage their own data, so undoing a reservation already created by either remote service requires a separate cancellation request.

During integration testing, the Hotel API sometimes returned `CUSTOMER_NOT_FOUND` or `HOTEL_NOT_FOUND` when the required records were missing from its dataset. The service uses input validation, logging, and error handling to help diagnose these failures.

## Technology Stack

| Technology | Purpose |
| --- | --- |
| Quarkus | Application framework and REST API |
| JPA | Entity persistence and relationships |
| JTA | Transaction handling for guest bookings |
| MicroProfile REST Client | Hotel and Taxi API integration |
| Swagger/OpenAPI | Interactive API documentation |
| REST Assured | REST integration testing |
| Maven | Build and test execution |
| Git and GitHub | Version control and source hosting |
| OpenShift | Application deployment |

## Testing

Run the Maven test suite:

```bash
mvn test
```

REST Assured tests cover customer, flight, booking, guest booking, and travel-agent resources. They exercise resource creation and retrieval, booking cancellation, transaction handling, and error responses.

To build the application and run the test suite:

```bash
mvn clean package
```

## Deployment

The Flight Booking Service was deployed to OpenShift. To explore the deployed API, open `/q/swagger-ui/` on the service's OpenShift route.
