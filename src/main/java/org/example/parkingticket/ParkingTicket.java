package org.example.parkingticket;

import java.time.Instant;
import org.example.Vehicle;
import org.example.VehicleType;


public class ParkingTicket {
    private final String ticketId;
    private final Vehicle vehicle;
    private final String floorId;
    private final String spotId;
    private final String spotType;
    private final Instant entryTime;
    private Instant exitTime;
    private double totalFee;
    private TicketStatus status;

    public ParkingTicket(String ticketId, Vehicle vehicle, String floorId, String spotId, String spotType, Instant entryTime) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.floorId = floorId;
        this.spotId = spotId;
        this.spotType = spotType;
        this.entryTime = entryTime;
        this.status = TicketStatus.ACTIVE;
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public VehicleType getVehicleType() {
        return vehicle.getType();
    }

    public String getFloorId() {
        return floorId;
    }

    public String getSpotId() {
        return spotId;
    }

    public String getSpotType() {
        return spotType;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public Instant getExitTime() {
        return exitTime;
    }

    public double getTotalFee() {
        return totalFee;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void close(Instant exitTime, double totalFee) {
        this.exitTime = exitTime;
        this.totalFee = totalFee;
        this.status = TicketStatus.CLOSED;
    }
}
