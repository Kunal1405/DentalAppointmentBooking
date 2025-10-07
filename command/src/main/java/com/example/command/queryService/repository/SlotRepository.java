package com.example.command.queryService.repository;


import com.example.command.queryService.entity.Slot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface SlotRepository extends JpaRepository<Slot, String> {
    List<Slot> findByBookedFalse();
    List<Slot> findByDate(LocalDate date);
}
