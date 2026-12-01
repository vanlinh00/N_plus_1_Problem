package com.example.hospital;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepository;
    private final SqlQueryRecorder sqlQueryRecorder;

    public DoctorController(DoctorRepository doctorRepository, SqlQueryRecorder sqlQueryRecorder) {
        this.doctorRepository = doctorRepository;
        this.sqlQueryRecorder = sqlQueryRecorder;
    }

    // Triggers N+1: 1 query for all doctors + N queries for each doctor's lazy appointments
    @GetMapping("/n-plus-one")
    @Transactional(readOnly = true)
    public DoctorQueryReportResponse getDoctorsWithNPlusOne() {
        sqlQueryRecorder.startRecording();
        long startNs = System.nanoTime();
        try {
            List<DoctorSummaryResponse> doctors = doctorRepository.findAll().stream()
                    .map(doctor -> new DoctorSummaryResponse(
                            doctor.getId(),
                            doctor.getFullName(),
                            doctor.getDepartment(),
                            doctor.getAppointments().size()
                    ))
                    .toList();

            List<String> executedSqlQueries = sqlQueryRecorder.stopRecording();
            long executionTimeMs = (System.nanoTime() - startNs) / 1_000_000;

            return new DoctorQueryReportResponse(
                    "N+1 PROBLEM (1 query for doctors + N lazy queries for appointments)",
                    executedSqlQueries.size(),
                    executionTimeMs,
                    doctors.size(),
                    executedSqlQueries,
                    doctors
            );
        } finally {
            sqlQueryRecorder.stopRecording();
        }
    }

    // Fixed version using LEFT JOIN FETCH: executes only 1 SQL query total
    @GetMapping("/with-join-fetch")
    @Transactional(readOnly = true)
    public DoctorQueryReportResponse getDoctorsWithJoinFetch() {
        sqlQueryRecorder.startRecording();
        long startNs = System.nanoTime();
        try {
            List<DoctorSummaryResponse> doctors = doctorRepository.findAllWithAppointments().stream()
                    .map(doctor -> new DoctorSummaryResponse(
                            doctor.getId(),
                            doctor.getFullName(),
                            doctor.getDepartment(),
                            doctor.getAppointments().size()
                    ))
                    .toList();

            List<String> executedSqlQueries = sqlQueryRecorder.stopRecording();
            long executionTimeMs = (System.nanoTime() - startNs) / 1_000_000;

            return new DoctorQueryReportResponse(
                    "LEFT JOIN FETCH (Single SQL query)",
                    executedSqlQueries.size(),
                    executionTimeMs,
                    doctors.size(),
                    executedSqlQueries,
                    doctors
            );
        } finally {
            sqlQueryRecorder.stopRecording();
        }
    }

    public record DoctorQueryReportResponse(
            String strategy,
            int sqlQueryCount,
            long executionTimeMs,
            int doctorCount,
            List<String> executedSqlQueries,
            List<DoctorSummaryResponse> doctors
    ) {}

    public record DoctorSummaryResponse(
            Long id,
            String fullName,
            String department,
            int appointmentCount
    ) {}
}
