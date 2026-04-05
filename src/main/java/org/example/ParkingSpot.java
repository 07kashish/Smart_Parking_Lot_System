package org.example;

import java.util.concurrent.locks.ReentrantLock;
import org.example.interfaces.IParkingSpot;

public class ParkingSpot implements IParkingSpot {

    private final String id;
    private final SpotType spotType;
    private final ReentrantLock lock;
    private boolean occupied;
    private Vehicle parkedVehicle;

    public ParkingSpot(String id, SpotType spotType) {
        this.id = id;
        this.spotType = spotType;
        this.occupied = false;
        this.lock = new ReentrantLock();
    }

    @Override
    public boolean canFitVehicle(Vehicle vehicle) {
        if (occupied) {
            return false;
        }

        return vehicle.getPreferredSpotTypes().contains(spotType);
    }

    public boolean tryParkVehicle(Vehicle vehicle) {
        lock.lock();
        try {
            if (!canFitVehicle(vehicle)) {
                return false;
            }
            this.parkedVehicle = vehicle;
            this.occupied = true;
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void parkVehicle(Vehicle vehicle) {
        if (!tryParkVehicle(vehicle)) {
            throw new IllegalStateException("Unable to park vehicle in spot " + id);
        }
    }

    @Override
    public void removeVehicle() {
        lock.lock();
        try {
            this.parkedVehicle = null;
            this.occupied = false;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public String getId() {
        return id;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    @Override
    public boolean isOccupied() {
        return occupied;
    }

    @Override
    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }
}
