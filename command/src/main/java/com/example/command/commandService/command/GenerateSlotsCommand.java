package com.example.command.commandService.command;


import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@Getter
public class GenerateSlotsCommand {
    @TargetAggregateIdentifier
    private final String slotBatchId;
    private final List<LocalDate> slotDates;

}
