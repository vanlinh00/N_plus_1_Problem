package com.example.hospital;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DoctorRepository doctorRepository;

    public DataSeeder(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    public void run(String... args) {
        if (doctorRepository.count() > 0) {
            return;
        }

        LocalDateTime baseTime = LocalDateTime.of(2026, 12, 2, 9, 0);

        Doctor d1 = new Doctor("Dr. Linh Nguyen", "Cardiology");
        d1.addAppointment(new Appointment("Minh Tran", baseTime));
        d1.addAppointment(new Appointment("Lan Pham", baseTime.plusHours(1)));

        Doctor d2 = new Doctor("Dr. Khoa Le", "Pediatrics");
        d2.addAppointment(new Appointment("An Vo", baseTime.plusMinutes(30)));
        d2.addAppointment(new Appointment("Bao Hoang", baseTime.plusHours(2)));

        Doctor d3 = new Doctor("Dr. Mai Do", "Orthopedics");
        d3.addAppointment(new Appointment("Ngoc Bui", baseTime.plusHours(1).plusMinutes(30)));

        doctorRepository.saveAll(List.of(d1, d2, d3));
    }
}
