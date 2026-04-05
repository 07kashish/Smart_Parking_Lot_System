package org.example;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import org.example.factory.PaymentProcessorFactory;
import org.example.interfaces.IParkingLot;
import org.example.panels.EntryPanel;
import org.example.panels.ExitPanel;
import org.example.parkingFloor.ParkingFloor;
import org.example.parkingStrategy.ParkingStrategy;
import org.example.parkingticket.ParkingTicket;
import org.example.service.ParkingFeeCalculator;
import org.example.service.ParkingManagementService;

public class ParkingLot implements IParkingLot {
    private final List<ParkingFloor> floors;
    private final EntryPanel entryPanel;
    private ExitPanel exitPanel;
    private final Map<String, ParkingTicket> activeTickets;
    private final Map<String, ParkingTicket> completedTickets;
    private final AtomicInteger ticketSequence;
    private final ParkingManagementService parkingManagementService;

    public ParkingLot(ParkingStrategy strategy) {
        this.floors = new CopyOnWriteArrayList<>();
        this.activeTickets = new ConcurrentHashMap<>();
        this.completedTickets = new ConcurrentHashMap<>();
        this.ticketSequence = new AtomicInteger(org.example.config.ParkingConfiguration.getTicketIdStart());
        this.parkingManagementService = new ParkingManagementService(
                strategy,
                new ParkingFeeCalculator(Clock.systemUTC()),
                Clock.systemUTC()
        );
        this.entryPanel = new EntryPanel();
        this.exitPanel = new ExitPanel(PaymentProcessorFactory.createCardProcessor());
        this.entryPanel.setParkingLot(this);
        this.entryPanel.setParkingManagementService(parkingManagementService);
        this.exitPanel.setParkingLot(this);
        this.exitPanel.setParkingManagementService(parkingManagementService);
    }

    public void addFloor(ParkingFloor floor) {
        floors.add(floor);
    }

    public List<ParkingFloor> getFloors() {
        return floors;
    }

    public EntryPanel getEntryPanel() {
        return entryPanel;
    }

    public ExitPanel getExitPanel() {
        return exitPanel;
    }

    public void changeStrategy(ParkingStrategy strategy) {
        parkingManagementService.setParkingStrategy(strategy);
    }

    public void issueTicket(ParkingTicket ticket) {
        activeTickets.put(ticket.getTicketId(), ticket);
    }

    public ParkingTicket getTicket(String ticketId) {
        return activeTickets.get(ticketId);
    }

    public void setExitPanel(ExitPanel exitPanel) {
        this.exitPanel = exitPanel;
        this.exitPanel.setParkingLot(this);
        this.exitPanel.setParkingManagementService(parkingManagementService);
    }

    public void isParkingLotFull() {
        for (ParkingFloor floor : floors) {
            if (!floor.isFull()) {
                System.out.println("Parking lot is not full.");
                return;
            }
        }
        System.out.println("Parking lot is full.");
    }

    public ParkingSpot getSpotById(String spotId) {
        for (ParkingFloor floor : floors) {
            for (ParkingSpot spot : floor.getAllSpots()) {
                if (spot.getId().equals(spotId)) {
                    return spot;
                }
            }
        }
        return null;
    }

    public ParkingFloor getFloorBySpotId(String spotId) {
        for (ParkingFloor floor : floors) {
            for (ParkingSpot spot : floor.getAllSpots()) {
                if (spot.getId().equals(spotId)) {
                    return floor;
                }
            }
        }
        return null;
    }

    public void removeTicket(String ticketId) {
        activeTickets.remove(ticketId);
    }

    public String nextTicketId() {
        return "TICKET-" + ticketSequence.incrementAndGet();
    }

    public void completeTicket(ParkingTicket ticket) {
        activeTickets.remove(ticket.getTicketId());
        completedTickets.put(ticket.getTicketId(), ticket);
    }

    public Map<String, Long> getAvailabilitySnapshot() {
        Map<String, Long> availability = new ConcurrentHashMap<>();
        for (ParkingFloor floor : floors) {
            availability.put(
                    floor.getFloorId(),
                    floor.getAllSpots().stream().filter(spot -> !spot.isOccupied()).count()
            );
        }
        return availability;
    }

    public ParkingManagementService getParkingManagementService() {
        return parkingManagementService;
    }
}
