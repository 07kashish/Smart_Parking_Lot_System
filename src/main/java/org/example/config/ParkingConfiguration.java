package org.example.config;

import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;
import org.example.VehicleType;

/**
 * Configuration class for parking lot pricing and rules.
 * Makes pricing and business rules configurable and extensible.
 */
public class ParkingConfiguration {
    private static final int TICKET_ID_START = 1000;
    private static final Map<VehicleType, Double> BASE_RATES = new EnumMap<>(VehicleType.class);
    private static final Map<VehicleType, Double> HOURLY_RATES = new EnumMap<>(VehicleType.class);

    static {
        BASE_RATES.put(VehicleType.MOTORCYCLE, 20.0);
        BASE_RATES.put(VehicleType.CAR, 40.0);
        BASE_RATES.put(VehicleType.BUS, 100.0);
        BASE_RATES.put(VehicleType.TRUCK, 120.0);

        HOURLY_RATES.put(VehicleType.MOTORCYCLE, 10.0);
        HOURLY_RATES.put(VehicleType.CAR, 20.0);
        HOURLY_RATES.put(VehicleType.BUS, 50.0);
        HOURLY_RATES.put(VehicleType.TRUCK, 60.0);
    }

    private ParkingConfiguration() {
    }

    public static double getBaseRate(VehicleType vehicleType) {
        return BASE_RATES.get(vehicleType);
    }

    public static double getHourlyRate(VehicleType vehicleType) {
        return HOURLY_RATES.get(vehicleType);
    }

    public static int getTicketIdStart() {
        return TICKET_ID_START;
    }

    public static double calculateCost(VehicleType vehicleType, Duration duration) {
        long roundedHours = Math.max(1L, (long) Math.ceil(duration.toMinutes() / 60.0));
        return getBaseRate(vehicleType) + ((roundedHours - 1) * getHourlyRate(vehicleType));
    }
}
