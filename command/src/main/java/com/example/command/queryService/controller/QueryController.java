package com.example.command.queryService.controller;



import com.example.command.queryService.entity.Appointment;
import com.example.command.queryService.entity.Slot;
import com.example.command.queryService.repository.AppointmentRepository;
import com.example.command.queryService.repository.SlotRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/query")
public class QueryController {

    private final SlotRepository slotRepo;
    private final AppointmentRepository appointmentRepo;

    public QueryController(SlotRepository slotRepo, AppointmentRepository appointmentRepo) {
        this.slotRepo = slotRepo;
        this.appointmentRepo = appointmentRepo;
        System.out.println("✅ QueryController initialized and listening on /query/**");
    }

    // 🦷 Available slots (for user)
    @GetMapping("/slots/available")
    public List<Slot> getAvailableSlots() {
        return slotRepo.findByBookedFalse();
    }

    // 📅 Slots by date
    @GetMapping("/slots/date/{date}")
    public List<Slot> getSlotsByDate(@PathVariable String date) {
        return slotRepo.findByDate(LocalDate.parse(date));
    }

    // 📋 User-specific appointments
    @GetMapping("/appointments/user/{email}")
    public List<Appointment> getUserAppointments(@PathVariable String email) {
        return appointmentRepo.findByUserEmail(email);
    }

    // 🧾 All appointments (admin)
    @GetMapping("/appointments/all")
    public List<Appointment> getAllAppointments() {
        return appointmentRepo.findAll();
    }
}
