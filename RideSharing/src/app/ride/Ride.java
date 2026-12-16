package app.ride;

import app.userTypes.Driver;
import app.userTypes.Rider;
import app.vehicleTypes.Vehicle;
import app.exceptions.BookingException;

import java.util.ArrayList;

public class Ride {

    public enum statusOfRide {
        schedule, ongoing, complete, cancel
    }

    private final int RideID;

    private final Driver driver;
    private final Vehicle vehicle;
    private final Rider firstRider;

    private final String strat_location;
    private final String destination;

    private final double totalDistance;

    // Distance the driver has already travelled
    private double currentDistance;

    private final ArrayList<RideBooking> bookingList;

    private statusOfRide rideStatus;


    // Constructor
    // The first rider creates the route.
    // The first rider is automatically confirmed.

    public Ride(int RideID, Driver driver, Vehicle vehicle,
                Rider firstRider, int firstBookingID,
                String start_location, String destination,
                double totalDistance) throws BookingException {

        if (RideID <= 0) {
            throw new BookingException("Ride ID must be positive.");
        }

        if (driver == null || vehicle == null || firstRider == null) {
            throw new BookingException(
                    "Driver, vehicle and first rider are required."
            );
        }

        validateLocation(start_location, "Starting location");
        validateLocation(destination, "Destination");

        if (!Double.isFinite(totalDistance) || totalDistance < 1.0) {
            throw new BookingException(
                    "Ride distance must be at least 1 km."
            );
        }

        if (!vehicle.isAvailable()) {
            throw new BookingException(
                    "This vehicle is not available."
            );
        }

        this.RideID = RideID;
        this.driver = driver;
        this.vehicle = vehicle;
        this.firstRider = firstRider;

        this.strat_location = start_location.trim();
        this.destination = destination.trim();

        this.totalDistance = totalDistance;
        this.currentDistance = 0;

        this.bookingList = new ArrayList<>();

        this.rideStatus = statusOfRide.schedule;


        // Automatically create the first passenger's booking
        RideBooking firstBooking = new RideBooking(
                firstBookingID,
                firstRider,
                this.strat_location,
                this.destination,
                0,
                totalDistance
        );

        // The first passenger is automatically confirmed
        firstBooking.markConfirmed();

        bookingList.add(firstBooking);

        // Reserve the vehicle for this ride
        vehicle.setAvailable(false);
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
                    "The | character is not allowed."
            );
        }
    }


    // Add another passenger's booking
    public void addBooking(RideBooking booking) throws BookingException {

        if (booking == null) {
            throw new BookingException("Booking cannot be null.");
        }

        if (rideStatus != statusOfRide.schedule &&
                rideStatus != statusOfRide.ongoing) {

            throw new BookingException(
                    "Passengers cannot join this ride anymore."
            );
        }

        // Every passenger must have the same destination
        if (!booking.get_drop_location().equalsIgnoreCase(destination)) {

            throw new BookingException(
                    "Passenger destination must match the first rider's destination."
            );
        }

        // Every passenger must travel to the end of this route
        if (Math.abs(booking.get_drop_distance() - totalDistance) > 0.0001) {

            throw new BookingException(
                    "Invalid drop distance."
            );
        }

        double pickupDistance = booking.get_pick_Distance();

        // The first rider starts at position 0.
        // A joining passenger must be picked up after that position.
        if (pickupDistance <= 0) {

            throw new BookingException(
                    "Pickup distance must be greater than the first rider's starting position."
            );
        }

        double lastPickupDistance = 0;

        for (RideBooking existing : bookingList) {

            if (existing.getStatus() !=
                    RideBooking.StatusOfBooking.cancel) {

                lastPickupDistance = Math.max(
                        lastPickupDistance,
                        existing.get_pick_Distance()
                );
            }
        }

        if (pickupDistance <= lastPickupDistance) {

            throw new BookingException(
                    "New passenger must join after the previous pickup position."
            );
        }

        // Passenger must have at least 1 km of journey remaining
        if (totalDistance - pickupDistance < 1.0) {

            throw new BookingException(
                    "Passenger must have at least 1 km of journey remaining."
            );
        }

        // If the driver has started, the pickup must be ahead of the driver
        if (rideStatus == statusOfRide.ongoing &&
                pickupDistance <= currentDistance) {

            throw new BookingException(
                    "The driver has already passed this pickup location."
            );
        }

        // Check duplicate passenger
        for (RideBooking existing : bookingList) {

            if (existing.getPassenger().getId() ==
                    booking.getPassenger().getId()) {

                if (existing.getStatus() !=
                        RideBooking.StatusOfBooking.cancel) {

                    throw new BookingException(
                            "This passenger already has a booking."
                    );
                }
            }
        }

        // Check passenger capacity
        if (!hasAvailableSeats()) {

            throw new BookingException(
                    "No passenger seats are available."
            );
        }

        bookingList.add(booking);
    }


    // Remove a pending booking if saving it fails
    public void removePendingBooking(int bookingID) {

        for (int i = 0; i < bookingList.size(); i++) {

            RideBooking booking = bookingList.get(i);

            if (booking.getBookingID() == bookingID &&
                    booking.getStatus() ==
                            RideBooking.StatusOfBooking.pending) {

                bookingList.remove(i);
                return;
            }
        }
    }


    // First rider approves another passenger
    public void approveBooking(int bookingID, Rider approver)
            throws BookingException {

        if (approver == null ||
                approver.getId() != firstRider.getId()) {

            throw new BookingException(
                    "Only the first rider can approve a passenger."
            );
        }

        if (rideStatus != statusOfRide.schedule &&
                rideStatus != statusOfRide.ongoing) {

            throw new BookingException(
                    "This ride is no longer accepting approvals."
            );
        }

        for (RideBooking booking : bookingList) {

            if (booking.getBookingID() == bookingID) {

                if (booking.getStatus() !=
                        RideBooking.StatusOfBooking.pending) {

                    throw new BookingException(
                            "This booking is not pending."
                    );
                }

                // Check again because the driver may have moved
                if (rideStatus == statusOfRide.ongoing &&
                        booking.get_pick_Distance() <= currentDistance) {

                    throw new BookingException(
                            "The driver has already passed this pickup location."
                    );
                }

                booking.markConfirmed();
                return;
            }
        }

        throw new BookingException("Booking not found.");
    }


    // First rider rejects another passenger
    public void rejectBooking(int bookingID, Rider approver)
            throws BookingException {

        if (approver == null ||
                approver.getId() != firstRider.getId()) {

            throw new BookingException(
                    "Only the first rider can reject a passenger."
            );
        }

        for (RideBooking booking : bookingList) {

            if (booking.getBookingID() == bookingID) {

                if (booking.getStatus() !=
                        RideBooking.StatusOfBooking.pending) {

                    throw new BookingException(
                            "Only pending bookings can be rejected."
                    );
                }

                booking.markCancelled();
                return;
            }
        }

        throw new BookingException("Booking not found.");
    }


    // Check whether passenger seats are available
    public boolean hasAvailableSeats() {

        int occupiedSeats = 0;

        for (RideBooking booking : bookingList) {

            if (booking.getStatus() ==
                    RideBooking.StatusOfBooking.pending ||
                    booking.getStatus() ==
                            RideBooking.StatusOfBooking.confirm) {

                occupiedSeats++;
            }
        }

        return occupiedSeats < vehicle.getPassengerCapacity();
    }


    // Number of passengers currently occupying seats
    public int getOccupiedSeats() {

        int count = 0;

        for (RideBooking booking : bookingList) {

            if (booking.getStatus() ==
                    RideBooking.StatusOfBooking.pending ||
                    booking.getStatus() ==
                            RideBooking.StatusOfBooking.confirm) {

                count++;
            }
        }

        return count;
    }


    // Driver starts the ride
    public void startRide() throws BookingException {

        if (rideStatus != statusOfRide.schedule) {

            throw new BookingException(
                    "Only a scheduled ride can be started."
            );
        }

        rideStatus = statusOfRide.ongoing;
        vehicle.setAvailable(false);
    }


    // Driver updates the travelled distance
    public void updateCurrentDistance(double distance)
            throws BookingException {

        if (rideStatus != statusOfRide.ongoing) {

            throw new BookingException(
                    "Distance can only be updated while the ride is ongoing."
            );
        }

        if (!Double.isFinite(distance) ||
                distance <= currentDistance ||
                distance > totalDistance) {

            throw new BookingException(
                    "New travelled distance must be greater than the current distance and cannot exceed the route distance."
            );
        }

        currentDistance = distance;
    }


    // Driver completes the ride
    public void completeRide() throws BookingException {

        if (rideStatus != statusOfRide.ongoing) {

            throw new BookingException(
                    "Only an ongoing ride can be completed."
            );
        }

        currentDistance = totalDistance;

        for (RideBooking booking : bookingList) {

            if (booking.getStatus() ==
                    RideBooking.StatusOfBooking.confirm) {

                booking.markCompleted();
            }
            else if (booking.getStatus() ==
                    RideBooking.StatusOfBooking.pending) {

                booking.markCancelled();
            }
        }

        rideStatus = statusOfRide.complete;

        // Vehicle becomes available again
        vehicle.setAvailable(true);
    }


    // Cancel the ride
    public void cancelRide() throws BookingException {

        if (rideStatus == statusOfRide.complete ||
                rideStatus == statusOfRide.cancel) {

            throw new BookingException(
                    "This ride cannot be cancelled."
            );
        }

        for (RideBooking booking : bookingList) {

            if (booking.getStatus() ==
                    RideBooking.StatusOfBooking.pending ||
                    booking.getStatus() ==
                            RideBooking.StatusOfBooking.confirm) {

                booking.markCancelled();
            }
        }

        rideStatus = statusOfRide.cancel;

        // Release the vehicle
        vehicle.setAvailable(true);
    }


    // Getters

    public int getRideID() {
        return RideID;
    }

    public Driver getDriver() {
        return driver;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Rider getFirstRider() {
        return firstRider;
    }

    public String get_start_location() {
        return strat_location;
    }

    public String getDestination() {
        return destination;
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    public double getCurrentDistance() {
        return currentDistance;
    }

    public ArrayList<RideBooking> getBookingList() {
        return new ArrayList<>(bookingList);
    }

    public statusOfRide getRideStatus() {
        return rideStatus;
    }


    @Override
    public String toString() {

        return "Ride #" + RideID +
                " | " + strat_location + " -> " + destination +
                " | Distance: " + totalDistance + " km" +
                " | Driver: " + driver.getName() +
                " | Vehicle: " + vehicle.getModel() +
                " | Seats left: " +
                (vehicle.getPassengerCapacity() - getOccupiedSeats()) +
                " | Status: " + rideStatus;
    }
}