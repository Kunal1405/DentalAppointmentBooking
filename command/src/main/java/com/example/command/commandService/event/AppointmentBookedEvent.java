package com.example.command.commandService.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class AppointmentBookedEvent {
    private final String appointmentId;
    private final String email;
    private final String slotId;
}
