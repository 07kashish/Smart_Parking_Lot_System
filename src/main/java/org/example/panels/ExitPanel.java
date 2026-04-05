package org.example.panels;

import org.example.ParkingLot;
import org.example.displayPanel.ExitDisplayPanel;
import org.example.parkingticket.ParkingTicket;
import org.example.payment.PaymentProcessor;
import org.example.service.ParkingManagementService;
import org.example.service.ParkingReceipt;

public class ExitPanel {
    private final ExitDisplayPanel displayPanel;
    private PaymentProcessor paymentProcessor;
    private ParkingLot parkingLot;
    private ParkingManagementService parkingManagementService;

    public ExitPanel(PaymentProcessor paymentProcessor) {
        this.displayPanel = new ExitDisplayPanel();
        this.paymentProcessor = paymentProcessor;
    }

    public void setParkingLot(ParkingLot parkingLot) {
        this.parkingLot = parkingLot;
    }

    public void setPaymentProcessor(PaymentProcessor paymentProcessor) {
        this.paymentProcessor = paymentProcessor;
    }

    public void setParkingManagementService(ParkingManagementService parkingManagementService) {
        this.parkingManagementService = parkingManagementService;
    }

    public void unparkVehicle(ParkingTicket ticket) {
        if (ticket == null || ticket.getSpotId() == null) {
            return;
        }

        ParkingReceipt receipt = parkingManagementService.checkOut(ticket.getTicketId(), parkingLot);
        if (receipt == null) {
            return;
        }

        paymentProcessor.processPayment(receipt.getAmountPaid());
        displayPanel.displayCost(receipt.getTicket().getVehicle(), receipt.getAmountPaid());
    }
}
