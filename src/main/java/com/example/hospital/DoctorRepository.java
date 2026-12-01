package com.example.hospital;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Query("SELECT DISTINCT d FROM Doctor d LEFT JOIN FETCH d.appointments")
    List<Doctor> findAllWithAppointments();

    @Query("SELECT d FROM Doctor d LEFT JOIN FETCH d.appointments WHERE d.id = :id")
    Optional<Doctor> findByIdWithAppointments(@Param("id") Long id);
}
