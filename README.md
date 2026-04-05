# Smart Parking Lot System

This project implements the low-level design for a smart parking lot backend. The code now supports automatic spot allocation, ticket-based entry and exit, vehicle-aware pricing, real-time availability tracking, and thread-safe spot reservation.

## Core Components

- `ParkingLot`: aggregate root for floors, active tickets, completed tickets, and availability
- `ParkingFloor`: manages spot inventory on each floor
- `ParkingSpot`: thread-safe parking spot with atomic assignment
- `Vehicle`: vehicle identity plus allowed spot sizes
- `ParkingTicket`: parking transaction with entry, exit, status, and amount
- `ParkingManagementService`: service layer for check-in and check-out
- `ParkingFeeCalculator`: isolated duration and rate-card based billing logic

## Spot Allocation Algorithm

1. Map vehicle type to allowed spot types
2. Prefer the smallest suitable spot first
3. Scan floors according to the selected strategy
4. Reserve the spot atomically using a lock
5. Issue the ticket only after a reservation succeeds

This best-fit approach avoids wasting large spots on smaller vehicles.

## Fee Logic

- First hour uses a base rate
- Each additional started hour uses a vehicle-specific hourly rate
- Duration is rounded up to the next whole hour

Current pricing:

- `MOTORCYCLE`: base `20`, extra hour `10`
- `CAR`: base `40`, extra hour `20`
- `BUS`: base `100`, extra hour `50`
- `TRUCK`: base `120`, extra hour `60`

## Suggested Database Schema

### `parking_lots`

- `id` bigint primary key
- `name` varchar
- `address` varchar

### `parking_floors`

- `id` bigint primary key
- `parking_lot_id` bigint foreign key
- `floor_code` varchar
- `under_maintenance` boolean

### `parking_spots`

- `id` bigint primary key
- `parking_floor_id` bigint foreign key
- `spot_code` varchar unique
- `spot_type` varchar
- `status` varchar
- `current_vehicle_id` bigint nullable

### `vehicles`

- `id` bigint primary key
- `license_number` varchar unique
- `vehicle_type` varchar

### `parking_tickets`

- `id` bigint primary key
- `ticket_number` varchar unique
- `vehicle_id` bigint foreign key
- `spot_id` bigint foreign key
- `entry_time` timestamp
- `exit_time` timestamp nullable
- `status` varchar
- `amount_paid` decimal(10,2) nullable

## Concurrency Handling

- `ParkingSpot` uses `ReentrantLock` to prevent double booking
- active and completed tickets use `ConcurrentHashMap`
- ticket numbers are generated with `AtomicInteger`
- floors are stored in `CopyOnWriteArrayList` for safe concurrent reads

## Test Coverage

- smallest suitable spot allocation
- vehicle-aware fee calculation
- concurrent check-in on a single remaining spot
