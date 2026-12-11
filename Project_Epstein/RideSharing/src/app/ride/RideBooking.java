package app.ride;
import app.userTypes.Rider;



// shows how much one travels
// only rider should be passenger not admin/driver
//


public class RideBooking {

    // status
    public enum BookingStatus {
                                                              // enum is used to define a set of constants
        PENDING, CONFIRMED, CANCELLED, COMPLETED

    }



    private final int bookingId;
    private final Rider passenger;      // passenger is rider only read comment in starting line 2 i guess
    private final RoutePoint pickupPoint;
    private final RoutePoint dropoffPoint;
    private final double distanceKm;
    private BookingStatus status;



    public RideBooking(int bookingId, Rider passenger, RoutePoint pickupPoint, RoutePoint dropoffPoint) {

        this.bookingId = validateBookingId(bookingId);

        if (passenger == null) {

            throw new IllegalArgumentException("Passenger cannot be null.");
        }


        if (pickupPoint == null || dropoffPoint == null) {

            throw new IllegalArgumentException("Pickup and drop-off points cannot be null.");
        }

        this.passenger = passenger;
        this.pickupPoint = pickupPoint;
        this.dropoffPoint = dropoffPoint;

        this.distanceKm = pickupPoint.distanceTo(dropoffPoint); // method from the RoutePoint to calculate individual distance

        this.status = BookingStatus.PENDING; // waiting to confirm


    }


    // Validator---------------
    private int validateBookingId(int bookingId) {

        if (bookingId <= 0) {

            throw new IllegalArgumentException("Booking ID must be a positive number.");
        }

        return bookingId;
    }
//-------------





    // Getters-----------
    public int getBookingId() {
        return this.bookingId;
    }

    public Rider getPassenger() {
        return this.passenger;
    }

    public RoutePoint getPickupPoint() {
        return this.pickupPoint;
    }

    public RoutePoint getDropoffPoint() {
        return this.dropoffPoint;
    }

    public double getDistanceKm() {
        return this.distanceKm;
    }

    public BookingStatus getStatus() {
        return this.status;
    }
//----------------------------------------------------




    public void confirmBooking() {

        if (status != BookingStatus.PENDING) {

            throw new IllegalStateException("Only pending bookings can be confirmed.");
        }

        this.status = BookingStatus.CONFIRMED;
    }



    public void cancelBooking() {                           // canceled/completed cant be cancelled

        if (status == BookingStatus.CANCELLED || status == BookingStatus.COMPLETED) {

            throw new IllegalStateException("This booking cannot be cancelled.");

        }

        this.status = BookingStatus.CANCELLED;
    }



    public void completeBooking() {

        if (status != BookingStatus.CONFIRMED) {        // if only confirmed then to complete

            throw new IllegalStateException("Only confirmed bookings can be completed.");
        }

        this.status = BookingStatus.COMPLETED;

    }


    // Display booking information
    @Override
    public String toString() {

        return "Booking ID: " + bookingId + "\nPassenger: " + passenger.getName() +

                "\nPickup: " + pickupPoint.getLocationName() + "\nDrop-off: " + dropoffPoint.getLocationName() +

                "\nDistance: " + distanceKm + " km" + "\nStatus: " + status;
    }
}
