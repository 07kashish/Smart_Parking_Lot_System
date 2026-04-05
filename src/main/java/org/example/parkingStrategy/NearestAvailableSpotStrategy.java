package org.example.parkingStrategy;

import org.example.ParkingLot;
import org.example.ParkingSpot;
import org.example.Vehicle;
import org.example.parkingFloor.ParkingFloor;


public class NearestAvailableSpotStrategy implements ParkingStrategy {
    @Override
    public ParkingSpot assignSpot(Vehicle vehicle, ParkingLot parkingLot) {
        for (ParkingFloor floor : parkingLot.getFloors()) {
            if (floor.isUnderMaintenance()) continue;
            for (ParkingSpot spot : floor.getCandidateSpots(vehicle)) {
                if (spot.tryParkVehicle(vehicle)) {
                    return spot;
                }
            }
        }
        return null;
    }
}
