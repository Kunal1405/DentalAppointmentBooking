package com.example.command.commandService.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@AllArgsConstructor
@Getter
public class BookAppointmentCommand {
    @TargetAggregateIdentifier
    private final String appointmentId;
    private final String email;
    private final String slotId;

}