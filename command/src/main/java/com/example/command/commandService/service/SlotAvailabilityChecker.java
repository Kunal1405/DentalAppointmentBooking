package com.example.command.commandService.service;

import com.example.command.queryService.repository.SlotRepository;
import org.springframework.stereotype.Service;

@Service
public class SlotAvailabilityChecker {

    private final SlotRepository slotRepository;

    public SlotAvailabilityChecker(SlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    /**
     * Returns true if the slot exists and is NOT booked
     */
    public boolean isSlotAvailable(String slotId) {
        return slotRepository.findById(slotId)
                .map(slot -> !slot.isBooked())
                .orElse(false);
    }
}
