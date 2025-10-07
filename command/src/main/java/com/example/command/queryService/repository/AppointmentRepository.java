package com.example.command.queryService.repository;


import com.example.command.queryService.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, String> {
    List<Appointment> findByUserEmail(String email);
}
