package com.example.hospital;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String patientName;
    private LocalDateTime scheduledAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    public Appointment() {}

    public Appointment(String patientName, LocalDateTime scheduledAt) {
        this.patientName = patientName;
        this.scheduledAt = scheduledAt;
    }

    public Long getId() { return id; }
    public String getPatientName() { return patientName; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }
}
