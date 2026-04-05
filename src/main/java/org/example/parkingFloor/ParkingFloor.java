package org.example.parkingFloor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.example.ParkingSpot;
import org.example.SpotType;
import org.example.Vehicle;
import org.example.displayPanel.FloorDisplayPanel;
import org.example.interfaces.IParkingFloor;


public class ParkingFloor implements IParkingFloor {
    private final String floorId;
    private final Map<SpotType, List<ParkingSpot>> spotMap;
    private final FloorDisplayPanel displayPanel;
    private boolean underMaintenance;

    public ParkingFloor(String floorId) {
        this.floorId = floorId;
        this.spotMap = new EnumMap<>(SpotType.class);
        this.displayPanel = new FloorDisplayPanel(floorId);
        this.underMaintenance = false;
        for (SpotType type : SpotType.values()) {
            spotMap.put(type, new ArrayList<>());
        }
    }

    public void addSpot(ParkingSpot spot) {
        spotMap.get(spot.getSpotType()).add(spot);
    }

    public ParkingSpot getAvailableSpot(Vehicle vehicle) {
        if (underMaintenance) {
            return null;
        }

        for (SpotType spotType : vehicle.getPreferredSpotTypes()) {
            for (ParkingSpot spot : spotMap.getOrDefault(spotType, Collections.emptyList())) {
                if (spot.canFitVehicle(vehicle)) {
                    return spot;
                }
            }
        }
        return null;
    }

    public List<ParkingSpot> getCandidateSpots(Vehicle vehicle) {
        if (underMaintenance) {
            return Collections.emptyList();
        }

        List<ParkingSpot> candidateSpots = new ArrayList<>();
        for (SpotType spotType : vehicle.getPreferredSpotTypes()) {
            candidateSpots.addAll(spotMap.getOrDefault(spotType, Collections.emptyList()));
        }
        return candidateSpots;
    }

    public Set<ParkingSpot> getAllSpots() {
        Set<ParkingSpot> allSpots = new LinkedHashSet<>();
        for (List<ParkingSpot> spots : spotMap.values()) {
            allSpots.addAll(spots);
        }
        return allSpots;
    }

    public String getFloorId() {
        return floorId;
    }

    public boolean isUnderMaintenance() {
        return underMaintenance;
    }

    public void setUnderMaintenance(boolean status) {
        this.underMaintenance = status;
    }

    public Map<SpotType, List<ParkingSpot>> getSpotMap() {
        return spotMap;
    }

    public void showFloorDisplay() {
        displayPanel.displayAvailableSpots(spotMap, underMaintenance);
    }

    public boolean isFull() {
        for (List<ParkingSpot> spots : spotMap.values()) {
            for (ParkingSpot spot : spots) {
                if (!spot.isOccupied()) {
                    return false;
                }
            }
        }
        return true;
    }
}
