package com.example.command.commandService.command;


import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class CancelAppointmentCommand {
    @TargetAggregateIdentifier
    private final String appointmentId;
    private final String reason;
}