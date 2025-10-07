package com.example.command.commandService.aggregate;

import com.example.command.commandService.command.BookAppointmentCommand;
import com.example.command.commandService.command.CancelAppointmentCommand;
import com.example.command.commandService.event.AppointmentBookedEvent;
import com.example.command.commandService.event.AppointmentCancelledEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class AppointmentAggregate {

    @AggregateIdentifier
    private String appointmentId;
    private String email;
    private String slotId;
    private boolean active;

    public AppointmentAggregate() {}

    @CommandHandler
    public AppointmentAggregate(BookAppointmentCommand cmd) {
        apply(new AppointmentBookedEvent(cmd.getAppointmentId(), cmd.getEmail(), cmd.getSlotId()));
    }

    @EventSourcingHandler
    public void on(AppointmentBookedEvent event) {
        this.appointmentId = event.getAppointmentId();
        this.email = event.getEmail();
        this.slotId = event.getSlotId();
        this.active = true;
    }

    @CommandHandler
    public void handle(CancelAppointmentCommand cmd) {
        if (!active) throw new IllegalStateException("Appointment already cancelled");
        apply(new AppointmentCancelledEvent(cmd.getAppointmentId(), cmd.getReason()));
    }

    @EventSourcingHandler
    public void on(AppointmentCancelledEvent event) {
        this.active = false;
    }
}
