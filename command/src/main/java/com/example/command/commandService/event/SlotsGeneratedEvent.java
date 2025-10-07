package com.example.command.commandService.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@Getter
public class SlotsGeneratedEvent {
    private final String slotBatchId;
    private final List<LocalDate> slotDates;
}
