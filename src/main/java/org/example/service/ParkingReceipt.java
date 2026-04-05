package org.example.service;

import org.example.parkingticket.ParkingTicket;

public class ParkingReceipt {
    private final ParkingTicket ticket;
    private final double amountPaid;

    public ParkingReceipt(ParkingTicket ticket, double amountPaid) {
        this.ticket = ticket;
        this.amountPaid = amountPaid;
    }

    public ParkingTicket getTicket() {
        return ticket;
    }

    public double getAmountPaid() {
        return amountPaid;
    }
}
