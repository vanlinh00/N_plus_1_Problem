package com.example.hospital;

import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepository;
    private final Statistics statistics;

    public DoctorController(DoctorRepository doctorRepository, EntityManagerFactory entityManagerFactory) {
        this.doctorRepository = doctorRepository;
        this.statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        this.statistics.setStatisticsEnabled(true);
    }

    // Triggers N+1: 1 query for all doctors + N queries for each doctor's lazy appointments
    @GetMapping("/n-plus-one")
    @Transactional(readOnly = true)
    public DoctorQueryReportResponse getDoctorsWithNPlusOne() {
        long queriesBefore = statistics.getPrepareStatementCount();
        long startNs = System.nanoTime();

        List<DoctorSummaryResponse> doctors = doctorRepository.findAll().stream()
                .map(doctor -> new DoctorSummaryResponse(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getDepartment(),
                        doctor.getAppointments().size()
                ))
                .toList();

        long sqlQueryCount = statistics.getPrepareStatementCount() - queriesBefore;
        long executionTimeMs = (System.nanoTime() - startNs) / 1_000_000;

        return new DoctorQueryReportResponse(
                "N+1 PROBLEM (1 query for doctors + N lazy queries for appointments)",
                sqlQueryCount,
                executionTimeMs,
                doctors.size(),
                doctors
        );
    }

    // Fixed version using LEFT JOIN FETCH: executes only 1 SQL query total
    @GetMapping("/with-join-fetch")
    @Transactional(readOnly = true)
    public DoctorQueryReportResponse getDoctorsWithJoinFetch() {
        long queriesBefore = statistics.getPrepareStatementCount();
        long startNs = System.nanoTime();

        List<DoctorSummaryResponse> doctors = doctorRepository.findAllWithAppointments().stream()
                .map(doctor -> new DoctorSummaryResponse(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getDepartment(),
                        doctor.getAppointments().size()
                ))
                .toList();

        long sqlQueryCount = statistics.getPrepareStatementCount() - queriesBefore;
        long executionTimeMs = (System.nanoTime() - startNs) / 1_000_000;

        return new DoctorQueryReportResponse(
                "LEFT JOIN FETCH (Single SQL query)",
                sqlQueryCount,
                executionTimeMs,
                doctors.size(),
                doctors
        );
    }

    public record DoctorQueryReportResponse(
            String strategy,
            long sqlQueryCount,
            long executionTimeMs,
            int doctorCount,
            List<DoctorSummaryResponse> doctors
    ) {}

    public record DoctorSummaryResponse(
            Long id,
            String fullName,
            String department,
            int appointmentCount
    ) {}
}
