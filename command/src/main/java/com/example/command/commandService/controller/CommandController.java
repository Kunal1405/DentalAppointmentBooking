package com.example.command.commandService.controller;

import com.example.command.commandService.command.BookAppointmentCommand;
import com.example.command.commandService.command.CancelAppointmentCommand;
import com.example.command.commandService.command.GenerateSlotsCommand;
import com.example.command.commandService.service.SlotAvailabilityChecker;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/command")
public class CommandController {

    private final CommandGateway commandGateway;
    private final SlotAvailabilityChecker slotAvailabilityChecker;

    public CommandController(CommandGateway commandGateway, SlotAvailabilityChecker slotAvailabilityChecker) {
        this.commandGateway = commandGateway;
        this.slotAvailabilityChecker = slotAvailabilityChecker;
    }

    @PostMapping("/slots/generate")
    public String generateSlots() {
        List<LocalDate> nextSixDays = IntStream.rangeClosed(1, 6)
                .mapToObj(i -> LocalDate.now().plusDays(i))
                .filter(date -> date.getDayOfWeek().getValue() != 7)
                .collect(Collectors.toList());

        String batchId = UUID.randomUUID().toString();

        commandGateway.send(new GenerateSlotsCommand(batchId, nextSixDays));
        return "Slots generated successfully for next 6 working days (10 AM - 5 PM). Batch ID: " + batchId;
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void autoGenerateSlots() {
        List<LocalDate> nextSixDays = IntStream.rangeClosed(1, 6)
                .mapToObj(i -> LocalDate.now().plusDays(i))
                .filter(date -> date.getDayOfWeek().getValue() != 7)
                .collect(Collectors.toList());

        String batchId = UUID.randomUUID().toString();
        commandGateway.send(new GenerateSlotsCommand(batchId, nextSixDays));

        System.out.println(" Auto slots generated for next 6 working days. Batch ID: " + batchId);
    }



    @PostMapping("/appointments/book")
    public ResponseEntity<String> bookAppointment(@RequestBody Map<String, String> req) {
        String appointmentId = UUID.randomUUID().toString();
        String email = req.get("email");
        String slotId = req.get("slotId");

        if (email == null || slotId == null) {
            return ResponseEntity.badRequest().body(" Missing required fields: email or slotId.");
        }

        // Check if slot is available before booking
        boolean available = slotAvailabilityChecker.isSlotAvailable(slotId);
        if (!available) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(" Slot " + slotId + " is not available. Please choose another time.");
        }

        commandGateway.send(new BookAppointmentCommand(appointmentId, email, slotId));
        return ResponseEntity.ok(" Appointment booking initiated for " + email + " (slot: " + slotId + ")");
    }

    @PostMapping("/appointments/cancel")
    public String cancelAppointment(@RequestBody Map<String, String> req) {
        String appointmentId = req.get("appointmentId");
        String reason = req.getOrDefault("reason", "Cancelled by admin");

        if (appointmentId == null) {
            return " Missing required field: appointmentId.";
        }

        commandGateway.send(new CancelAppointmentCommand(appointmentId, reason));
        return " Appointment " + appointmentId + " cancellation initiated.";
    }
}
