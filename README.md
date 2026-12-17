# QuickClinic

Backend for a clinic appointment system built with Spring Boot 3.5.6 and Java 21.
Patients book time slots with doctors. Two people can never hold the same slot.

## Tech stack
Spring Boot 3.5.6, Java 21, Gradle (Kotlin DSL), Spring Data JPA,
H2 (dev), MySQL (prod).

## How to run

Dev profile (default, H2 in-memory database):

    .\gradlew.bat bootRun

- Health check: http://localhost:8080/actuator/health
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:clinic`, user `sa`)

Prod profile (MySQL), set these environment variables first:

    SPRING_PROFILES_ACTIVE=prod
    DB_URL=jdbc:mysql://localhost:3306/clinic
    DB_USER=clinic
    DB_PASSWORD=your-password

The default profile is `dev`, so the server must set
`SPRING_PROFILES_ACTIVE=prod` explicitly.

## Database design

![ER diagram](docs/er-diagram.png)

Extra unique rules not visible in the diagram:

- `slot`: unique (`doctor_id`, `start_time`)
- `booking`: unique (`patient_id`, `idempotency_key`)
- `booking.active_slot_id` is unique. It holds the slot id while the booking
  is BOOKED and NULL when CANCELLED, so a slot can have only one active booking.

## Design decisions
(to be filled as the project grows)

## API endpoints
(to be filled from P5 onwards)