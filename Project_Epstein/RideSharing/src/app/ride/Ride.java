package app.ride;

import app.userTypes.Driver;
import app.userTypes.Rider;
import app.vehicleTypes.Vehicle;

import java.util.ArrayList;

public class Ride {


    public enum RideStatus {
        SCHEDULED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }


    private final int rideId;

    private final Driver driver;
    private final Vehicle vehicle;

    private final String startLocation;
    private final String destination;

    private final double totalDistance;

    // bookings for this ride in arraylist
    private final ArrayList<RideBooking> bookings;

    // creator of first ride
    private final Rider firstPassenger;

    private RideStatus status;




    public Ride(int rideId, Driver driver, Vehicle vehicle, String startLocation, String destination,
                                                                            double totalDistance, int firstBookingId, Rider firstPassenger) {

        if (rideId <= 0) {
            throw new IllegalArgumentException("Ride ID must be positive.");
        }

        if (driver == null) {
            throw new IllegalArgumentException("Driver cannot be null.");
        }

        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null.");
        }

        if (firstPassenger == null) {
            throw new IllegalArgumentException("First passenger cannot be null.");
        }

        if (driver.getId() == firstPassenger.getId()) { // driver!= passenger
            throw new IllegalArgumentException("A driver cannot book their own ride.");
        }

        if (!vehicle.isAvailable()) {
            throw new IllegalStateException("Vehicle is not available.");
        }

        this.rideId = rideId;
        this.driver = driver;
        this.vehicle = vehicle;

        this.startLocation = validateLocation(startLocation);
        this.destination = validateLocation(destination);

        if (!Double.isFinite(totalDistance) || totalDistance <= 0) {
            throw new IllegalArgumentException("Invalid ride distance.");
        }

        this.totalDistance = totalDistance;

        this.firstPassenger = firstPassenger;

        this.bookings = new ArrayList<>(); // arraylist ot store bookings

        this.status = RideStatus.SCHEDULED;


        //first booking automatically also auto confirm // this is an obj
        RideBooking firstBooking = new RideBooking(firstBookingId, firstPassenger, this.startLocation, this.destination, 0, this.totalDistance);

        firstBooking.confirmBooking();

        bookings.add(firstBooking); // adding to list

        // not available as on the way
        vehicle.setAvailable(false);


    }


    // Validate------------------------------
    private String validateLocation(String location) {

        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be empty.");
        }

        return location.trim();
    }
//---------------------



    // getters--------------------
    public int getRideId() {
        return rideId;
    }

    public Driver getDriver() {
        return driver;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public String getDestination() {
        return destination;
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    public Rider getFirstPassenger() {
        return firstPassenger;
    }

    public RideStatus getStatus() {
        return status;
    }

    public ArrayList<RideBooking> getBookings() {
        return new ArrayList<>(bookings);
    }
//---------------------------------------------




    // another  booking
    public void addBooking(RideBooking booking) {           // makes sure another is going the way to the way of my destination
                                                            // checks if duplicate and also for capacity

        if (status != RideStatus.SCHEDULED) {

            throw new IllegalStateException("Passengers can only join a scheduled ride.");
        }

        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null.");
        }

        // another should travel in the way we are

        if (booking.getPickupDistance() < 0 || booking.getDropoffDistance() > totalDistance) {

            throw new IllegalArgumentException("Passenger's journey is outside the original route.");
        }



        if (booking.getPassenger().getId() == driver.getId()) {

            throw new IllegalArgumentException("Driver cannot join their own ride as a passenger.");
        }


        // duplicate booking and passenger
        for (RideBooking existingBooking : bookings) {

            if (existingBooking.getBookingId() == booking.getBookingId()) {

                throw new IllegalArgumentException("This booking ID already exists.");
            }

            if (existingBooking.getPassenger().getId() == booking.getPassenger().getId()) {

                throw new IllegalArgumentException("This passenger already has a booking in this ride.");
            }
        }

        //  capacity
        if (!hasEnoughCapacity(booking)) {

            throw new IllegalStateException("Not enough passenger seats available.");
        }

        bookings.add(booking); // adding to list of booking
    }




//-------------------------------------------------------------------------need some braining power forgetting

    // capacity checker
    public boolean hasEnoughCapacity(RideBooking newBooking) {

        if (newBooking == null) {
            throw new IllegalArgumentException("Booking cannot be null.");
        }


        if (  countPassengersAt(newBooking.getPickupDistance(), newBooking) > vehicle.getPassengerCapacity()) {

            return false;
        }

        // check capacity at pickup points of passenger
        for (RideBooking existingBooking : bookings) {

            if (existingBooking.getStatus() == RideBooking.BookingStatus.PENDING ||
                    existingBooking.getStatus() == RideBooking.BookingStatus.CONFIRMED) {


                double position = existingBooking.getPickupDistance();

                if (position >= newBooking.getPickupDistance()   &&   position < newBooking.getDropoffDistance()) {


                    if (countPassengersAt(position, newBooking) > vehicle.getPassengerCapacity()) {

                        return false;
                    }

                }



            }


        }

        return true;
    }


    // counts the passengers travel at a specific route position
    private int countPassengersAt(double position, RideBooking newBooking) {

        int passengerCount = 0;



        for (RideBooking booking : bookings) {


            // Canceled and completed bookings do not take seats
            if (booking.getStatus() == RideBooking.BookingStatus.PENDING
                    || booking.getStatus() == RideBooking.BookingStatus.CONFIRMED) {


                if (booking.getPickupDistance() <= position   &&   booking.getDropoffDistance() > position) {

                    passengerCount++;
                }


            }


        }

        // Include the new passenger in the count
        if (newBooking.getPickupDistance() <= position
                && newBooking.getDropoffDistance() > position) {



            passengerCount++;


        }

        return passengerCount;
    }

//-------------------------------------------------------------------------





    // approves another passenger booking by the first person
    public void approveBooking(int bookingId, Rider approver) {

        checkFirstPassenger(approver);

        if (status != RideStatus.SCHEDULED) {

            throw new IllegalStateException("Bookings cannot be approved now.");
        }

        RideBooking booking = findBooking(bookingId);

        booking.confirmBooking();
    }


    // Rejects another passenger's booking
    public void rejectBooking(int bookingId, Rider approver) {

        checkFirstPassenger(approver);

        if (status != RideStatus.SCHEDULED) {

            throw new IllegalStateException("Bookings cannot be rejected now.");
        }

        RideBooking booking = findBooking(bookingId);

        booking.cancelBooking();
    }






    // verify for only first passenger can approve or reject requests // helper method
    private void checkFirstPassenger(Rider approver) {

        if (approver == null || approver.getId() != firstPassenger.getId()) {

            throw new IllegalStateException("Only the first passenger can approve or reject bookings.");
        }
    }




    // find/ checks for  a booking to accept or reject that specific booking
    private RideBooking findBooking(int bookingId) {

        for (RideBooking booking : bookings) {

            if (booking.getBookingId() == bookingId) {
                return booking;
            }
        }

        throw new IllegalArgumentException("Booking not found.");
    }




    // start ride
    public void startRide() {

        if (status != RideStatus.SCHEDULED) {
            // need to schedule
            throw new IllegalStateException("This ride cannot be started.");
        }

        // all requests must be approved or rejected first
        for (RideBooking booking : bookings) {

            if (booking.getStatus() == RideBooking.BookingStatus.PENDING) { // checks for pending

                throw new IllegalStateException("There are still pending booking requests.");
            }
        }

        status = RideStatus.IN_PROGRESS;
    }




    // complete ride
    public void completeRide() {

        if (status != RideStatus.IN_PROGRESS) {

            throw new IllegalStateException("Only an ongoing ride can be completed.");
        }
            // for all if confirmed ride then completed
        for (RideBooking booking : bookings) {

            if (booking.getStatus() == RideBooking.BookingStatus.CONFIRMED) {
                booking.completeBooking();
            }
        }

        status = RideStatus.COMPLETED;

        // again available
        vehicle.setAvailable(true);
    }


    // cancel before start
    public void cancelRide() {
                                                        // checks if the there is pending or confirmed as the ride didnt even start this
                                                                        // also is cancel for other this is not canceling one passenger but the whole
        if (status != RideStatus.SCHEDULED) {

            throw new IllegalStateException("Only a scheduled ride can be cancelled.");
        }

        for (RideBooking booking : bookings) {

            if (booking.getStatus() == RideBooking.BookingStatus.PENDING || booking.getStatus() == RideBooking.BookingStatus.CONFIRMED) {

                booking.cancelBooking();
            }
        }

        status = RideStatus.CANCELLED;

        // available again
        vehicle.setAvailable(true);

    }


    @Override
    public String toString() {

        return "Ride ID: " + rideId
                + "\nDriver: " + driver.getName()
                + "\nVehicle: " + vehicle.getVehicleType()
                + "\nStart: " + startLocation
                + "\nDestination: " + destination
                + "\nTotal Distance: " + totalDistance + " km"
                + "\nTotal Bookings: " + bookings.size()
                + "\nRide Status: " + status;
    }
}