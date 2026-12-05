package openroad.models;

import java.util.HashSet;
import java.util.Set;

public class Ride {
    public enum Status { OPEN, IN_PROGRESS, COMPLETED, CANCELLED }

    private final Vehicle vehicle;
    private final String pickup;
    private final String destination;
    // Each passenger ID in this set reserves one seat on this ride.
    private final Set<Integer> passengerIds = new HashSet<>();
    private Status status = Status.OPEN;

    public Ride(Vehicle vehicle, String pickup, String destination) {
        if (vehicle == null) {
            throw new IllegalArgumentException("A ride needs a vehicle.");
        }
        this.vehicle = vehicle;
        this.pickup = requireLocation(pickup);
        this.destination = requireLocation(destination);
    }

    private static String requireLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Pickup and destination must both have a name.");
        }
        return location.trim();
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public String getPickup() {
        return pickup;
    }

    public String getDestination() {
        return destination;
    }

    public synchronized Status getStatus() {
        return status;
    }

    public synchronized int getAvailableSeats() {
        // The vehicle's seating capacity includes the driver.
        return status == Status.OPEN ? vehicle.getSeatingCapacity() - 1 - passengerIds.size() : 0;
    }

    public synchronized boolean hasBooking(int passengerId) {
        return passengerIds.contains(passengerId);
    }

    public synchronized void bookSeat(int passengerId) {
        requireStatus(Status.OPEN);
        if (passengerId <= 0) {
            throw new IllegalArgumentException("Passenger ID must be positive.");
        }
        if (getAvailableSeats() == 0) {
            throw new IllegalStateException("The ride is full.");
        }
        if (!passengerIds.add(passengerId)) {
            throw new IllegalStateException("This passenger already has a booking.");
        }
    }

    public synchronized void cancelBooking(int passengerId) {
        requireStatus(Status.OPEN);
        if (!passengerIds.remove(passengerId)) {
            throw new IllegalStateException("This passenger has no booking to cancel.");
        }
    }

    // Once the ride starts, its passenger list is final.
    public synchronized void start() {
        requireStatus(Status.OPEN);
        status = Status.IN_PROGRESS;
    }

    public synchronized void complete() {
        requireStatus(Status.IN_PROGRESS);
        status = Status.COMPLETED;
    }

    public synchronized void cancel() {
        requireStatus(Status.OPEN);
        passengerIds.clear();
        status = Status.CANCELLED;
    }

    private void requireStatus(Status required) {
        if (status != required) {
            throw new IllegalStateException("Ride must be " + required + " but is " + status + ".");
        }
    }
}
