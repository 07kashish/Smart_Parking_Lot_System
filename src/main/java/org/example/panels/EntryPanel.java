package org.example.panels;

import org.example.ParkingLot;
import org.example.Vehicle;
import org.example.displayPanel.EntryDisplayPanel;
import org.example.parkingticket.ParkingTicket;
import org.example.service.ParkingManagementService;

public class EntryPanel {
    private final EntryDisplayPanel displayPanel;
    private ParkingLot parkingLot;
    private ParkingManagementService parkingManagementService;

    public EntryPanel() {
        this.displayPanel = new EntryDisplayPanel();
    }

    public void setParkingLot(ParkingLot parkingLot) {
        this.parkingLot = parkingLot;
    }

    public void setParkingManagementService(ParkingManagementService parkingManagementService) {
        this.parkingManagementService = parkingManagementService;
    }

    public ParkingTicket parkVehicle(Vehicle vehicle, ParkingLot ignoredParkingLot) {
        ParkingTicket ticket = parkingManagementService.checkIn(vehicle, parkingLot);
        displayPanel.displayTicketIssued(ticket);
        return ticket;
    }
}
