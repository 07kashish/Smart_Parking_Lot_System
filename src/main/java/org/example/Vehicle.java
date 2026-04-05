package org.example;

import java.util.List;

public class Vehicle {

    private final String licenseNumber;

    private final VehicleType type;

    public Vehicle(String licenseNumber, VehicleType type) {
        this.licenseNumber = licenseNumber;
        this.type = type;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public VehicleType getType() {
        return type;
    }

    public List<SpotType> getPreferredSpotTypes() {
        return switch (type) {
            case MOTORCYCLE -> List.of(SpotType.SMALL, SpotType.MEDIUM, SpotType.LARGE);
            case CAR -> List.of(SpotType.MEDIUM, SpotType.LARGE);
            case BUS, TRUCK -> List.of(SpotType.LARGE);
        };
    }
}
