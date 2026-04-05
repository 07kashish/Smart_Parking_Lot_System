package org.example.service;

import java.time.Clock;
import java.time.Instant;
import org.example.ParkingLot;
import org.example.ParkingSpot;
import org.example.Vehicle;
import org.example.parkingFloor.ParkingFloor;
import org.example.parkingStrategy.ParkingStrategy;
import org.example.parkingticket.ParkingTicket;

public class ParkingManagementService {
    private ParkingStrategy parkingStrategy;
    private final ParkingFeeCalculator feeCalculator;
    private final Clock clock;

    public ParkingManagementService(ParkingStrategy parkingStrategy, ParkingFeeCalculator feeCalculator, Clock clock) {
        this.parkingStrategy = parkingStrategy;
        this.feeCalculator = feeCalculator;
        this.clock = clock;
    }

    public void setParkingStrategy(ParkingStrategy parkingStrategy) {
        this.parkingStrategy = parkingStrategy;
    }

    public ParkingTicket checkIn(Vehicle vehicle, ParkingLot parkingLot) {
        ParkingSpot assignedSpot = parkingStrategy.assignSpot(vehicle, parkingLot);
        if (assignedSpot == null) {
            return null;
        }

        ParkingFloor assignedFloor = parkingLot.getFloorBySpotId(assignedSpot.getId());
        ParkingTicket ticket = new ParkingTicket(
                parkingLot.nextTicketId(),
                vehicle,
                assignedFloor.getFloorId(),
                assignedSpot.getId(),
                assignedSpot.getSpotType().name(),
                Instant.now(clock)
        );
        parkingLot.issueTicket(ticket);
        return ticket;
    }

    public ParkingReceipt checkOut(String ticketId, ParkingLot parkingLot) {
        ParkingTicket ticket = parkingLot.getTicket(ticketId);
        if (ticket == null) {
            return null;
        }

        ParkingSpot spot = parkingLot.getSpotById(ticket.getSpotId());
        if (spot != null) {
            spot.removeVehicle();
        }

        Instant exitTime = Instant.now(clock);
        double amount = feeCalculator.calculateFee(ticket, exitTime);
        ticket.close(exitTime, amount);
        parkingLot.completeTicket(ticket);
        return new ParkingReceipt(ticket, amount);
    }
}
