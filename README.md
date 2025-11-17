### Domain Model

| Table | Key Fields | Notes |
| --- | --- | --- |
| `flights` | `id`, `flight_number`, `schedule_date`, `available_seats`, `status` | Tracks inventory and schedule metadata |
| `bookings` | `pnr`, `user_email`, `journey_date`, `meal_preference`, `booking_status`, `flight_id` | Stores booking metadata and links to flights |
| `passengers` | `id`, `full_name`, `seat_number`, `booking_pnr` | Denormalized passenger manifest per booking |

### REST API Surface (8 endpoints)

| Method & Path | Description | Sample Payload |
| --- | --- | --- |
| `POST /api/v1/flights` | Create flight inventory | `FlightRequest` |
| `PUT /api/v1/flights/{id}` | Update flight schedule or seats | `FlightRequest` |
| `GET /api/v1/flights/{id}` | Retrieve specific flight | — |
| `GET /api/v1/flights?from=DEL&to=BLR&date=2025-12-01` | Search flights or list all scheduled flights when params omitted | — |
| `POST /api/v1/bookings` | Confirm booking + passengers | `BookingRequest` |
| `GET /api/v1/bookings/{pnr}` | Retrieve booking by PNR | — |
| `GET /api/v1/bookings?email=user@demo.com` | View booking history | — |
| `DELETE /api/v1/bookings/{pnr}` | Cancel upcoming travel, seats restored | — |
| `PATCH /api/v1/bookings/{pnr}/meal` | Update meal preference | `{"mealPreference":"VEG"}` |


### Running Locally

```
mvn spring-boot:run
```