package org.example.parkingStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.example.ParkingLot;
import org.example.ParkingSpot;
import org.example.Vehicle;
import org.example.parkingFloor.ParkingFloor;


public class RandomSpotStrategy implements ParkingStrategy {
    @Override
    public ParkingSpot assignSpot(Vehicle vehicle, ParkingLot parkingLot) {
        List<ParkingFloor> floors = new ArrayList<>(parkingLot.getFloors());
        Collections.shuffle(floors);
        for (ParkingFloor floor : floors) {
            if (floor.isUnderMaintenance()) continue;
            List<ParkingSpot> candidateSpots = new ArrayList<>(floor.getCandidateSpots(vehicle));
            Collections.shuffle(candidateSpots);
            for (ParkingSpot spot : candidateSpots) {
                if (spot.tryParkVehicle(vehicle)) {
                    return spot;
                }
            }
        }
        return null;
    }
}
