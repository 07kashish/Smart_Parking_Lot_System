package org.example.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.example.config.ParkingConfiguration;
import org.example.parkingticket.ParkingTicket;

public class ParkingFeeCalculator {
    private final Clock clock;

    public ParkingFeeCalculator(Clock clock) {
        this.clock = clock;
    }

    public double calculateFee(ParkingTicket ticket) {
        return calculateFee(ticket, Instant.now(clock));
    }

    public double calculateFee(ParkingTicket ticket, Instant exitTime) {
        Duration duration = Duration.between(ticket.getEntryTime(), exitTime);
        return ParkingConfiguration.calculateCost(ticket.getVehicleType(), duration);
    }
}
