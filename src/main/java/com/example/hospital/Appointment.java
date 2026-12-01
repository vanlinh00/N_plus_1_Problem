package com.example.hospital;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointment")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String patientName;

    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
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
