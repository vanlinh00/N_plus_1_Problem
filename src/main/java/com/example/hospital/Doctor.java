package com.example.hospital;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String department;

    @OneToMany(mappedBy = "doctor", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Appointment> appointments = new ArrayList<>();

    public Doctor() {}

    public Doctor(String fullName, String department) {
        this.fullName = fullName;
        this.department = department;
    }

    public void addAppointment(Appointment appointment) {
        appointments.add(appointment);
        appointment.setDoctor(this);
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getDepartment() { return department; }
    public List<Appointment> getAppointments() { return appointments; }
}
