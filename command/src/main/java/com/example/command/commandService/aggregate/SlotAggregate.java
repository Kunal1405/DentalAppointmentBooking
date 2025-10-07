package com.example.command.commandService.aggregate;

import com.example.command.commandService.command.GenerateSlotsCommand;
import com.example.command.commandService.event.SlotsGeneratedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class SlotAggregate {

    @AggregateIdentifier
    private String slotBatchId;

    private Map<LocalDate, List<LocalTime>> slots = new HashMap<>();

    public SlotAggregate() {}

    @CommandHandler
    public SlotAggregate(GenerateSlotsCommand cmd) {
        List<LocalDate> validDates = cmd.getSlotDates().stream()
                .filter(date -> date.getDayOfWeek().getValue() != 7) // skip Sundays
                .toList();

        if (validDates.isEmpty()) {
            throw new IllegalArgumentException("No valid dates to generate slots.");
        }


        apply(new SlotsGeneratedEvent(cmd.getSlotBatchId(), validDates));
    }

    @EventSourcingHandler
    public void on(SlotsGeneratedEvent event) {
        this.slotBatchId = event.getSlotBatchId();

        for (LocalDate date : event.getSlotDates()) {
            // Generate slots hourly from 10:00 to 17:00 (5 PM)
            List<LocalTime> times = new ArrayList<>();
            for (int hour = 10; hour <= 17; hour++) {
                times.add(LocalTime.of(hour, 0));
            }

            // Avoid duplicates
            if (!slots.containsKey(date)) {
                slots.put(date, times);
            }
        }
    }
}
