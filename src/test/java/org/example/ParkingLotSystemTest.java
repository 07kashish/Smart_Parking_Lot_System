package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.example.config.ParkingConfiguration;
import org.example.parkingFloor.ParkingFloor;
import org.example.parkingStrategy.NearestAvailableSpotStrategy;
import org.example.parkingticket.ParkingTicket;
import org.example.service.ParkingFeeCalculator;
import org.junit.jupiter.api.Test;

class ParkingLotSystemTest {

    @Test
    void shouldAllocateSmallestSuitableSpot() {
        ParkingLot parkingLot = new ParkingLot(new NearestAvailableSpotStrategy());
        ParkingFloor floor = new ParkingFloor("F1");
        floor.addSpot(new ParkingSpot("F1-L1", SpotType.LARGE));
        floor.addSpot(new ParkingSpot("F1-M1", SpotType.MEDIUM));
        parkingLot.addFloor(floor);

        Vehicle car = new Vehicle("KA-01-AA-1001", VehicleType.CAR);
        ParkingTicket ticket = parkingLot.getEntryPanel().parkVehicle(car, parkingLot);

        assertNotNull(ticket);
        assertEquals("F1-M1", ticket.getSpotId());
    }

    @Test
    void shouldCalculateVehicleAwareRoundedFee() {
        Clock clock = Clock.fixed(Instant.parse("2026-04-05T10:00:00Z"), ZoneOffset.UTC);
        ParkingFeeCalculator calculator = new ParkingFeeCalculator(clock);
        ParkingTicket ticket = new ParkingTicket(
                "TICKET-1001",
                new Vehicle("KA-01-AA-1002", VehicleType.BUS),
                "F1",
                "F1-L1",
                SpotType.LARGE.name(),
                Instant.parse("2026-04-05T07:10:00Z")
        );

        double fee = calculator.calculateFee(ticket, Instant.parse("2026-04-05T10:00:00Z"));

        assertEquals(200.0, fee);
        assertEquals(40.0, ParkingConfiguration.getBaseRate(VehicleType.CAR));
    }

    @Test
    void shouldPreventDoubleBookingDuringConcurrentCheckIn() throws Exception {
        ParkingLot parkingLot = new ParkingLot(new NearestAvailableSpotStrategy());
        ParkingFloor floor = new ParkingFloor("F1");
        floor.addSpot(new ParkingSpot("F1-M1", SpotType.MEDIUM));
        parkingLot.addFloor(floor);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Callable<ParkingTicket>> tasks = List.of(
                () -> attemptCheckIn(parkingLot, "KA-01-AA-1003", ready, start),
                () -> attemptCheckIn(parkingLot, "KA-01-AA-1004", ready, start)
        );

        List<Future<ParkingTicket>> futures = new ArrayList<>();
        for (Callable<ParkingTicket> task : tasks) {
            futures.add(executor.submit(task));
        }

        ready.await();
        start.countDown();

        int successCount = 0;
        int failedCount = 0;
        for (Future<ParkingTicket> future : futures) {
            if (future.get() != null) {
                successCount++;
            } else {
                failedCount++;
            }
        }

        executor.shutdownNow();

        assertEquals(1, successCount);
        assertEquals(1, failedCount);
        assertEquals(0L, parkingLot.getAvailabilitySnapshot().get("F1"));
    }

    private ParkingTicket attemptCheckIn(
            ParkingLot parkingLot,
            String license,
            CountDownLatch ready,
            CountDownLatch start
    ) throws InterruptedException {
        ready.countDown();
        start.await();
        return parkingLot.getEntryPanel().parkVehicle(new Vehicle(license, VehicleType.CAR), parkingLot);
    }
}
