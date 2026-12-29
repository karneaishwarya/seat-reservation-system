:::writing{variant="document" id="63821"}
# Seat Reservation at Scale

A full-stack event seat reservation system designed to handle concurrent booking requests while preventing double bookings.

## Tech Stack

**Backend**
- Java
- Spring Boot
- Spring Data JPA / Hibernate
- Spring Security
- JWT Authentication
- MySQL

**Frontend**
- Angular
- TypeScript
- HTML
- CSS

## Key Features

- User registration and login.
- JWT-based authentication.
- Event listing and seat selection.
- Single-seat and bulk seat reservation.
- Prevention of double booking.
- Idempotency support for booking requests.
- Per-user booking limits.
- Database transaction management.
- Concurrent reservation handling.

## Architecture

Angular Frontend → REST APIs → Spring Boot Services → Spring Data JPA → MySQL

## How to Run

### Backend
1. Configure MySQL credentials and JWT secret using environment variables.
2. Run the Spring Boot application using Maven.

### Frontend
1. Run `npm install`.
2. Run `ng serve`.
3. Open `http://localhost:4200`.

## Project Status

Authentication UI and backend login integration implemented. Further enhancements, including automatic JWT attachment through HTTP interceptors, are in progress.

:::
