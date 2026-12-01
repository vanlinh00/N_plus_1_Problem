# N+1 Query Problem 
---

## 1) Let's review the N+1 problem and how to use `JOIN FETCH` to solve it

### The N+1 Problem 

In `Doctor.java`, the `appointments` collection is configured with lazy loading:

```java
@OneToMany(mappedBy = "doctor", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
private List<Appointment> appointments = new ArrayList<>();
```

When `DoctorController.getDoctorsWithNPlusOne()` calls `doctorRepository.findAll()` and then reads `doctor.getAppointments()` for each doctor:

1. **1 query** fetches all `N` doctors (`SELECT ... FROM doctor`).
2. **N additional queries** are triggered by Hibernate—one per doctor—when `doctor.getAppointments()` is accessed (`SELECT ... FROM appointment WHERE doctor_id = ?`).

With 3 seeded doctors, Hibernate executes **1 + 3 = 4 SQL queries** (with 1,000 doctors, it would execute **1,001 queries**).

#### Postman Response (`/api/doctors/n-plus-one`)

![Postman N+1 Response](./images/1-postman-n-plus-one.png)

#### Hibernate SQL Console Logs (1 Doctor Query + 3 Appointment Queries)

![Console N+1 SQL Logs](./images/2-console-n-plus-one.png)

---

### Solving It with `LEFT JOIN FETCH` (`GET /api/doctors/fixed-join-fetch`)

In `DoctorRepository.java`, `findAllWithAppointments()` eagerly loads doctors together with their appointments in a single JPQL query:

```java
@Query("SELECT DISTINCT d FROM Doctor d LEFT JOIN FETCH d.appointments")
List<Doctor> findAllWithAppointments();
```

- Hibernate generates **1 single SQL `LEFT JOIN` query** that fetches both `doctor` and `appointment` rows in one database round-trip.
- Both endpoints return the **exact same JSON response** in Postman, while reducing database round-trips from **`1 + N`** down to **`1`**.

#### Postman Response (`/api/doctors/fixed-join-fetch` — Same Output)

![Postman JOIN FETCH Response](./images/3-postman-join-fetch.png)

#### Hibernate SQL Console Logs (Single `LEFT JOIN` Query)

![Console JOIN FETCH SQL Log](./images/4-console-join-fetch.png)

---
