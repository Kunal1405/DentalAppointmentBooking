package com.example.command.queryService.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "slots")
public class Slot {
    @Id
    private String id; // e.g. "2025-10-08-10"
    private LocalDate date;
    private LocalTime time;
    private boolean booked = false;
    private String bookedBy; // email of the user who booked
}
