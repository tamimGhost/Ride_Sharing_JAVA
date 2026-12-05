package openroad.models;

import java.util.HashSet;
import java.util.Set;

// One Ride represents one trip. Several passengers can share the same vehicle.
public class Ride {
    // OPEN means the trip has yet to start. IN_PROGRESS means the trip is underway.
    // COMPLETED means the trip has ended. CANCELLED means it was called off before departure.
    public enum Status { OPEN, IN_PROGRESS, COMPLETED, CANCELLED }

    private final Vehicle vehicle;
    private final String pickup;
    private final String destination;
    // This is the guest list for the trip. Each passenger's ID can appear only once.
    private final Set<Integer> passengerIds = new HashSet<>();
    private Status status = Status.OPEN;

    // To offer a ride, choose the vehicle, where passengers will meet, and where the trip ends.
    public Ride(Vehicle vehicle, String pickup, String destination) {
        if (vehicle == null) {
            throw new IllegalArgumentException("A ride needs a vehicle.");
        }
        this.vehicle = vehicle;
        this.pickup = requireLocation(pickup);
        this.destination = requireLocation(destination);
    }

    // A place name must contain more than spaces. Extra spaces at either end are ignored.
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
        // In a five-seat car, the driver takes one seat. With two passengers booked,
        // two more can join. Once booking closes, the ride offers zero seats.
        return status == Status.OPEN ? vehicle.getSeatingCapacity() - 1 - passengerIds.size() : 0;
    }

    // Look up a passenger by ID to see whether their seat is reserved.
    public synchronized boolean hasBooking(int passengerId) {
        return passengerIds.contains(passengerId);
    }

    // Booking requests are handled one at a time so two people cannot claim the last seat.
    public synchronized void bookSeat(int passengerId) {
        requireStatus(Status.OPEN);
        if (passengerId <= 0) {
            throw new IllegalArgumentException("Passenger ID must be positive.");
        }
        if (getAvailableSeats() == 0) {
            throw new IllegalStateException("The ride is full.");
        }
        // Adding the same ID twice would give one person two seats.
        // The guest list rejects the second booking.
        if (!passengerIds.add(passengerId)) {
            throw new IllegalStateException("This passenger already has a booking.");
        }
    }

    // If one passenger cancels before departure, someone else can book that seat.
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

    // A trip can be marked complete only after it has started.
    public synchronized void complete() {
        requireStatus(Status.IN_PROGRESS);
        status = Status.COMPLETED;
    }

    // Calling off the whole trip cancels every passenger's reservation.
    public synchronized void cancel() {
        requireStatus(Status.OPEN);
        passengerIds.clear();
        status = Status.CANCELLED;
    }

    // Check the stage of the trip before making a change, such as booking a seat.
    private void requireStatus(Status required) {
        if (status != required) {
            throw new IllegalStateException("Ride must be " + required + " but is " + status + ".");
        }
    }
}
