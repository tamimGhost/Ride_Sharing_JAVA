package app.ride;

import app.userTypes.Rider;

public class RideBooking {


    public enum BookingStatus {   // enum to define a fixed set of constant // low knowledge here
        PENDING,
        CONFIRMED,
        CANCELLED,
        COMPLETED
    }


    private final int bookingId;
    private final Rider passenger;

    private final String pickupLocation;
    private final String dropoffLocation;
// location

  // distance
    private final double pickupDistance;
    private final double dropoffDistance;

    private BookingStatus status;



    public RideBooking(int bookingId, Rider passenger, String pickupLocation, String dropoffLocation, double pickupDistance, double dropoffDistance) {

        if (bookingId <= 0) {

            throw new IllegalArgumentException("Booking ID must be positive.");
        }

        if (passenger == null) {

            throw new IllegalArgumentException("Passenger cannot be null.");
        }

        this.pickupLocation = validateLocation(pickupLocation);
        this.dropoffLocation = validateLocation(dropoffLocation);

        validateDistance(pickupDistance, dropoffDistance);

        this.bookingId = bookingId;
        this.passenger = passenger;
        this.pickupDistance = pickupDistance;
        this.dropoffDistance = dropoffDistance;

        // booking waits for being approved
        this.status = BookingStatus.PENDING;



    }


    // Validators-------------------------------
    private String validateLocation(String location) {

        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be empty.");
        }

        return location.trim(); // return without white space
    }


    private void validateDistance(double pickupDistance, double dropoffDistance) {

        if (!Double.isFinite(pickupDistance) || pickupDistance < 0) { // should be finite and positive

            throw new IllegalArgumentException("Invalid pickup distance.");
        }

        if (!Double.isFinite(dropoffDistance) || dropoffDistance <= pickupDistance) {

            throw new IllegalArgumentException("Drop-off distance must be greater than pickup distance.");
        }
    }
//------------------------------------------------------



    // getters----------------------
    public int getBookingId() {
        return bookingId;
    }

    public Rider getPassenger() {
        return passenger;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public String getDropoffLocation() {
        return dropoffLocation;
    }

    public double getPickupDistance() {
        return pickupDistance;
    }

    public double getDropoffDistance() {
        return dropoffDistance;
    }

    //calculates travel distance
    public double getDistanceKm() {
        return dropoffDistance - pickupDistance;
    }

    public BookingStatus getStatus() {
        return status;
    }
//--------------------------------



    // Confirms a passenger's booking
    public void confirmBooking() {

        if (status != BookingStatus.PENDING) {
            // must be in pending
            throw new IllegalStateException("Only pending bookings can be confirmed.");
        }

        status = BookingStatus.CONFIRMED;

    }


    // cancels booking
    public void cancelBooking() {

        if (status == BookingStatus.CANCELLED || status == BookingStatus.COMPLETED) {

            throw new IllegalStateException("This booking cannot be cancelled.");
        }

        status = BookingStatus.CANCELLED;

    }



    public void completeBooking() {

        if (status != BookingStatus.CONFIRMED) {

            throw new IllegalStateException("Only confirmed bookings can be completed.");

        }

        status = BookingStatus.COMPLETED;
    }


    @Override
    public String toString() {

        return "Booking ID: " + bookingId
                + "\nPassenger: " + passenger.getName()
                + "\nPickup: " + pickupLocation
                + "\nDrop-off: " + dropoffLocation
                + "\nDistance: " + getDistanceKm() + " km"
                + "\nStatus: " + status;
    }
}