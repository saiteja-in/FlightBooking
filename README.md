## API Endpoints

### Flights

- **POST /api/v1/flights**  
  Create a new flight inventory.  
  **Payload:** `FlightRequest`

- **PUT /api/v1/flights/{id}**  
  Update an existing flight’s schedule or seat details.  
  **Payload:** `FlightRequest`

- **GET /api/v1/flights/{id}**  
  Retrieve a specific flight by ID.

- **GET /api/v1/flights?from=DEL&to=BLR&date=2025-12-01**  
  Search flights.  
  If query params are omitted, returns all scheduled flights.

### Bookings

- **POST /api/v1/bookings**  
  Confirm booking with passenger details.  
  **Payload:** `BookingRequest`

- **GET /api/v1/bookings/{pnr}**  
  Retrieve booking details using PNR.

- **GET /api/v1/bookings?email=user@demo.com**  
  View all bookings associated with an email.

- **DELETE /api/v1/bookings/{pnr}**  
  Cancel upcoming travel and restore seats.

- **PATCH /api/v1/bookings/{pnr}/meal**  
  Update meal preference. 
