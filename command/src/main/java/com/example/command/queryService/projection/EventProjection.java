package com.example.command.queryService.projection;


import com.example.command.commandService.event.AppointmentBookedEvent;
import com.example.command.commandService.event.AppointmentCancelledEvent;
import com.example.command.commandService.event.SlotsGeneratedEvent;
import com.example.command.queryService.entity.Appointment;
import com.example.command.queryService.entity.Slot;
import com.example.command.queryService.repository.AppointmentRepository;
import com.example.command.queryService.repository.SlotRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class EventProjection {

    private final SlotRepository slotRepo;
    private final AppointmentRepository appointmentRepo;

    public EventProjection(SlotRepository slotRepo, AppointmentRepository appointmentRepo) {
        this.slotRepo = slotRepo;
        this.appointmentRepo = appointmentRepo;
    }

    @EventHandler
    public void on(SlotsGeneratedEvent event) {
        event.getSlotDates().forEach(date -> {
            for (int hour = 10; hour <= 17; hour++) {
                String slotId = date + "-" + hour;
                if (!slotRepo.existsById(slotId)) {
                    slotRepo.save(new Slot(slotId, date, LocalTime.of(hour, 0), false, null));
                }
            }
        });
    }

    @EventHandler
    public void on(AppointmentBookedEvent event) {
        System.out.println(" Booking event received: " + event.getSlotId() + " for " + event.getEmail());
        Slot slot = slotRepo.findById(event.getSlotId()).orElse(null);
        if (slot == null) {
            System.out.println("⚠ Slot not found in DB for ID: " + event.getSlotId());
        } else if (slot.isBooked()) {
            System.out.println("⚠ Slot already booked: " + slot.getId());
        } else {
            slot.setBooked(true);
            slot.setBookedBy(event.getEmail());
            slotRepo.save(slot);
            appointmentRepo.save(new Appointment(event.getAppointmentId(), event.getEmail(), event.getSlotId(), true));
            System.out.println(" Appointment saved successfully: " + event.getAppointmentId());
        }
    }


    @EventHandler
    public void on(AppointmentCancelledEvent event) {
        Appointment appt = appointmentRepo.findById(event.getAppointmentId()).orElse(null);
        if (appt != null) {
            appt.setActive(false);
            appointmentRepo.save(appt);

            Slot slot = slotRepo.findById(appt.getSlotId()).orElse(null);
            if (slot != null) {
                slot.setBooked(false);
                slot.setBookedBy(null);
                slotRepo.save(slot);
            }
        }
    }
}
