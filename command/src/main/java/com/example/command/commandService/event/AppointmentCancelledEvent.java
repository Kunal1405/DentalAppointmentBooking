package com.example.command.commandService.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class AppointmentCancelledEvent {
    private final String appointmentId;
    private final String reason;
}
