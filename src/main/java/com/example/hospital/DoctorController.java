package com.example.hospital;

import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private static final Logger log = LoggerFactory.getLogger(DoctorController.class);

    private final DoctorRepository doctorRepository;
    private final Statistics statistics;

    public DoctorController(DoctorRepository doctorRepository, EntityManagerFactory entityManagerFactory) {
        this.doctorRepository = doctorRepository;
        this.statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    }

    // Triggers N+1 if each doctor's appointments are accessed
    @GetMapping("/n-plus-one")
    @Transactional(readOnly = true)
    public ResponseEntity<List<DoctorSummaryResponse>> getDoctorsWithNPlusOne() {
        long beforeQueries = statistics.getPrepareStatementCount();
        long startNanos = System.nanoTime();

        List<DoctorSummaryResponse> doctors = doctorRepository.findAll().stream()
                .map(doctor -> new DoctorSummaryResponse(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getDepartment(),
                        doctor.getAppointments().size()
                ))
                .toList();

        long queryCount = statistics.getPrepareStatementCount() - beforeQueries;
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
        log.info("[N+1] Returned {} doctors using {} SQL queries in {} ms", doctors.size(), queryCount, elapsedMs);

        return ResponseEntity.ok()
                .header("X-SQL-Query-Count", String.valueOf(queryCount))
                .header("X-Execution-Time-Ms", String.valueOf(elapsedMs))
                .body(doctors);
    }

    // Fixed version using LEFT JOIN FETCH (requires findAllWithAppointments() in DoctorRepository)
    @GetMapping("/with-join-fetch")
    @Transactional(readOnly = true)
    public ResponseEntity<List<DoctorSummaryResponse>> getDoctorsWithJoinFetch() {
        long beforeQueries = statistics.getPrepareStatementCount();
        long startNanos = System.nanoTime();

        List<DoctorSummaryResponse> doctors = doctorRepository.findAllWithAppointments().stream()
                .map(doctor -> new DoctorSummaryResponse(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getDepartment(),
                        doctor.getAppointments().size()
                ))
                .toList();

        long queryCount = statistics.getPrepareStatementCount() - beforeQueries;
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
        log.info("[JOIN FETCH] Returned {} doctors using {} SQL queries in {} ms", doctors.size(), queryCount, elapsedMs);

        return ResponseEntity.ok()
                .header("X-SQL-Query-Count", String.valueOf(queryCount))
                .header("X-Execution-Time-Ms", String.valueOf(elapsedMs))
                .body(doctors);
    }

    public record DoctorSummaryResponse(
            Long id,
            String fullName,
            String department,
            int appointmentCount
    ) {}
}
