# Hospital Backend (100% Java Spring Boot, 0% Frontend)

Pure Java 17 + Spring Boot 3.4 backend demonstrating Hibernate/JPA **N+1 query behavior** vs **`LEFT JOIN FETCH` optimization** with `Doctor` and `Appointment` entities.

## Project Structure

- `pom.xml` — Maven configuration (Spring Boot Web, Spring Data JPA, H2 runtime, Spring Boot Test)
- `src/main/java/com/example/hospital/HospitalApplication.java` — Spring Boot entry point
- `src/main/java/com/example/hospital/Doctor.java` — `@Entity` with `@OneToMany(fetch = FetchType.LAZY)`
- `src/main/java/com/example/hospital/Appointment.java` — `@Entity` with `@ManyToOne(fetch = FetchType.LAZY)`
- `src/main/java/com/example/hospital/DoctorRepository.java` — Includes `findAllWithAppointments()` using `LEFT JOIN FETCH`
- `src/main/java/com/example/hospital/AppointmentRepository.java` — Spring Data JPA repository for `Appointment`
- `src/main/java/com/example/hospital/DoctorController.java` — REST endpoints under `/api/doctors`
- `src/main/java/com/example/hospital/DataSeeder.java` — Seeds sample doctors and appointments on startup
- `src/main/resources/application.properties` — H2 in-memory DB and JPA SQL logging (`open-in-view=false`)
- `src/test/java/com/example/hospital/DoctorControllerTest.java` — Verifies query counts (4 queries for `/n-plus-one` vs 1 query for `/with-join-fetch`)

## Run & Test

```bash
mvn test
mvn spring-boot:run
```

## API Endpoints

- `GET /api/doctors/n-plus-one` — Triggers 1 + N SQL queries
- `GET /api/doctors/with-join-fetch` — Executes a single `LEFT JOIN FETCH` SQL query
- `GET /api/doctors/{id}` — Fetches a single doctor with appointments
- `POST /api/doctors` — Creates a doctor (`{"fullName": "...", "department": "..."}`)
- `POST /api/doctors/{id}/appointments` — Adds an appointment (`{"patientName": "...", "scheduledAt": "2026-12-03T10:00:00"}`)
