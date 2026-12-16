package app.ride;

import app.userTypes.Rider;

public class RideBooking {

    public enum StatusOfBooking {
        pending, confirm, cancel, complete
    }

    private final int bookingID;
    private final Rider passenger;
    private final String pick_location;
    private final String drop_location;
    private final double pick_Distance;
    private final double drop_distance;

    private StatusOfBooking status;


    // Constructor
    public RideBooking(int bookingID, Rider passenger,
                       String pick_location, String drop_location,
                       double pick_Distance, double drop_distance) {

        if (bookingID <= 0) {
            throw new IllegalArgumentException(
                    "Booking ID must be positive."
            );
        }

        if (passenger == null) {
            throw new IllegalArgumentException(
                    "Passenger cannot be null."
            );
        }

        validateLocation(pick_location, "Pickup location");
        validateLocation(drop_location, "Drop location");

        if (!Double.isFinite(pick_Distance) ||
                !Double.isFinite(drop_distance)) {

            throw new IllegalArgumentException(
                    "Pickup and drop distances must be valid numbers."
            );
        }

        if (pick_Distance < 0) {
            throw new IllegalArgumentException(
                    "Pickup distance cannot be negative."
            );
        }

        if (drop_distance <= pick_Distance) {
            throw new IllegalArgumentException(
                    "Drop distance must be greater than pickup distance."
            );
        }

        this.bookingID = bookingID;
        this.passenger = passenger;
        this.pick_location = pick_location.trim();
        this.drop_location = drop_location.trim();
        this.pick_Distance = pick_Distance;
        this.drop_distance = drop_distance;

        this.status = StatusOfBooking.pending;
    }


    // Location validation
    private void validateLocation(String location, String fieldName) {

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty."
            );
        }

        if (location.contains("|")) {
            throw new IllegalArgumentException(
                    "The | character is not allowed in a location."
            );
        }
    }


    // Booking status changes

    public void markConfirmed() {

        if (status != StatusOfBooking.pending) {
            throw new IllegalStateException(
                    "Only pending bookings can be confirmed."
            );
        }

        status = StatusOfBooking.confirm;
    }


    public void markCancelled() {

        if (status == StatusOfBooking.complete ||
                status == StatusOfBooking.cancel) {

            throw new IllegalStateException(
                    "This booking cannot be cancelled."
            );
        }

        status = StatusOfBooking.cancel;
    }


    public void markCompleted() {

        if (status != StatusOfBooking.confirm) {
            throw new IllegalStateException(
                    "Only confirmed bookings can be completed."
            );
        }

        status = StatusOfBooking.complete;
    }


    // Getters

    public int getBookingID() {
        return bookingID;
    }

    public Rider getPassenger() {
        return passenger;
    }

    public String get_pick_location() {
        return pick_location;
    }

    public String get_drop_location() {
        return drop_location;
    }

    public double get_pick_Distance() {
        return pick_Distance;
    }

    public double get_drop_distance() {
        return drop_distance;
    }

    public double getTravelDistance() {
        return drop_distance - pick_Distance;
    }

    public StatusOfBooking getStatus() {
        return status;
    }


    @Override
    public String toString() {

        return "Booking ID: " + bookingID +
                " | Passenger: " + passenger.getName() +
                " | Pickup: " + pick_location +
                " | Pickup position: " + pick_Distance + " km" +
                " | Status: " + status;
    }
}