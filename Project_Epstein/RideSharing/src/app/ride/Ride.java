package app.ride;
import app.userTypes.Driver;
import app.userTypes.Rider;
import app.vehicleTypes.Vehicle;
import java.util.ArrayList;
import java.util.Comparator;


// the centre of the package
//


public class Ride {

    public enum RideStatus {

        SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED

        // enum used to define constants

    }



    private final int rideId;
    private final Driver driver;    // assigned driver and vehicle
    private final Vehicle vehicle;
    private RideStatus status;

    private final ArrayList<RoutePoint> routePoints;
    private final ArrayList<RideSegment> segments;
    private final ArrayList<RideBooking> bookings;



    public Ride(int rideId, Driver driver, Vehicle vehicle,
                ArrayList<RoutePoint> routePoints,
                int firstBookingId, Rider firstPassenger) {

        this.rideId = validateRideId(rideId);

        if (driver == null || vehicle == null || firstPassenger == null) {

            throw new IllegalArgumentException("Driver, vehicle and first passenger cannot be null.");
        }

        if (driver.getId() == firstPassenger.getId()) {

            throw new IllegalArgumentException("Driver cannot be a passenger on their own ride.");
        }

        if (!vehicle.isAvailable()) {

            throw new IllegalStateException("This vehicle is currently unavailable.");
        }

        validateRoutePoints(routePoints);

        this.driver = driver;
        this.vehicle = vehicle;

        // Create our own copy of the route points
        this.routePoints = new ArrayList<>(routePoints);

        this.segments = new ArrayList<>();
        this.bookings = new ArrayList<>();

        this.status = RideStatus.SCHEDULED;


        // Create the first passenger's booking
        RideBooking firstBooking = new RideBooking(
                firstBookingId,
                firstPassenger,
                getStartPoint(),
                getDestinationPoint()
        );

        // First passenger is automatically confirmed
        firstBooking.confirmBooking();

        this.bookings.add(firstBooking);


        // Vehicle is now reserved for this ride
        this.vehicle.setAvailable(false);

        // Generate the route segments
        rebuildSegments();
    }


    // Validate ride ID
    private int validateRideId(int rideId) {

        if (rideId <= 0) {
            throw new IllegalArgumentException(
                    "Ride ID must be a positive number."
            );
        }

        return rideId;
    }


    // Validate original route
    private void validateRoutePoints(ArrayList<RoutePoint> routePoints) {

        if (routePoints == null || routePoints.size() < 2) {
            throw new IllegalArgumentException(
                    "A route must contain at least a starting point and destination."
            );
        }

        for (int i = 0; i < routePoints.size(); i++) {

            if (routePoints.get(i) == null) {
                throw new IllegalArgumentException(
                        "Route cannot contain null points."
                );
            }
        }


        // First point must be at 0 km
        if (routePoints.get(0).getDistanceFromStartKm() != 0) {
            throw new IllegalArgumentException(
                    "The original starting point must have distance 0 km."
            );
        }


        // Every next point must be farther along the route
        for (int i = 1; i < routePoints.size(); i++) {

            if (routePoints.get(i).getDistanceFromStartKm()
                    <= routePoints.get(i - 1).getDistanceFromStartKm()) {

                throw new IllegalArgumentException(
                        "Route points must be arranged in increasing distance order."
                );
            }
        }
    }


    // Get original starting point
    public RoutePoint getStartPoint() {
        return routePoints.get(0);
    }


    // Get original destination
    public RoutePoint getDestinationPoint() {
        return routePoints.get(routePoints.size() - 1);
    }


    // Get original route distance
    public double getTotalDistanceKm() {

        return getStartPoint().distanceTo(getDestinationPoint());
    }


    // Add a new passenger booking
    public void addBooking(RideBooking booking) {

        if (status != RideStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "New passengers cannot join a ride that has already started."
            );
        }

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking cannot be null."
            );
        }

        if (booking.getStatus() != RideBooking.BookingStatus.PENDING) {
            throw new IllegalArgumentException(
                    "A new passenger booking must be pending."
            );
        }


        // Check duplicate booking ID and passenger
        for (RideBooking existingBooking : bookings) {

            if (existingBooking.getBookingId() == booking.getBookingId()) {
                throw new IllegalArgumentException(
                        "Duplicate booking ID."
                );
            }

            if (existingBooking.getPassenger().getId()
                    == booking.getPassenger().getId()) {

                throw new IllegalArgumentException(
                        "This passenger already has a booking in this ride."
                );
            }
        }


        // Check whether passenger's journey is inside the original route
        validateBookingRoute(booking);


        // Check vehicle capacity
        if (!hasEnoughCapacity(booking)) {
            throw new IllegalStateException(
                    "Vehicle passenger capacity has been reached."
            );
        }


        // Store booking as pending
        bookings.add(booking);

        // Update segments using new passenger locations
        rebuildSegments();
    }


    // Validate passenger pickup and drop-off positions
    private void validateBookingRoute(RideBooking booking) {

        double pickupDistance =
                booking.getPickupPoint().getDistanceFromStartKm();

        double dropoffDistance =
                booking.getDropoffPoint().getDistanceFromStartKm();

        double startDistance =
                getStartPoint().getDistanceFromStartKm();

        double destinationDistance =
                getDestinationPoint().getDistanceFromStartKm();


        if (pickupDistance < startDistance ||
                dropoffDistance > destinationDistance) {

            throw new IllegalArgumentException(
                    "Passenger journey must remain within the original route."
            );
        }


        if (dropoffDistance <= pickupDistance) {
            throw new IllegalArgumentException(
                    "Drop-off must be after pickup."
            );
        }
    }


    // Check vehicle capacity
    private boolean hasEnoughCapacity(RideBooking newBooking) {

        ArrayList<RideBooking> consideredBookings =
                new ArrayList<>(bookings);

        consideredBookings.add(newBooking);


        int maximumPassengers = 0;


        // Check passenger count at every pickup position
        for (RideBooking startingBooking : consideredBookings) {

            if (!occupiesSeat(startingBooking)) {
                continue;
            }

            double currentPosition =
                    startingBooking.getPickupPoint().getDistanceFromStartKm();

            int passengerCount = 0;


            for (RideBooking booking : consideredBookings) {

                if (!occupiesSeat(booking)) {
                    continue;
                }

                double pickup =
                        booking.getPickupPoint().getDistanceFromStartKm();

                double dropoff =
                        booking.getDropoffPoint().getDistanceFromStartKm();


                // Passenger is inside the vehicle at this position
                if (pickup <= currentPosition &&
                        dropoff > currentPosition) {

                    passengerCount++;
                }
            }


            if (passengerCount > maximumPassengers) {
                maximumPassengers = passengerCount;
            }
        }


        return maximumPassengers <= vehicle.getPassengerCapacity();
    }


    // Check whether a booking currently occupies a seat
    private boolean occupiesSeat(RideBooking booking) {

        return booking.getStatus() == RideBooking.BookingStatus.PENDING ||
                booking.getStatus() == RideBooking.BookingStatus.CONFIRMED;
    }


    // Approve an additional passenger
    public void approveBooking(int bookingId, Rider approvingPassenger) {

        checkFirstPassengerPermission(approvingPassenger);


        RideBooking booking = findBooking(bookingId);


        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking not found."
            );
        }


        booking.confirmBooking();
    }


    // Reject an additional passenger
    public void rejectBooking(int bookingId, Rider approvingPassenger) {

        checkFirstPassengerPermission(approvingPassenger);


        RideBooking booking = findBooking(bookingId);


        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking not found."
            );
        }


        booking.cancelBooking();

        rebuildSegments();
    }


    // Verify first passenger's permission
    private void checkFirstPassengerPermission(Rider approvingPassenger) {

        if (approvingPassenger == null ||
                approvingPassenger.getId() != getFirstPassenger().getId()) {

            throw new SecurityException(
                    "Only the first passenger can approve or reject new passengers."
            );
        }
    }


    // Get first passenger
    public Rider getFirstPassenger() {

        return bookings.get(0).getPassenger();
    }


    // Find booking using booking ID
    private RideBooking findBooking(int bookingId) {

        for (RideBooking booking : bookings) {

            if (booking.getBookingId() == bookingId) {
                return booking;
            }
        }

        return null;
    }


    // Rebuild segments using all route and passenger locations
    private void rebuildSegments() {

        ArrayList<RoutePoint> allPoints =
                new ArrayList<>(routePoints);


        // Add passenger pickup and drop-off locations
        for (RideBooking booking : bookings) {

            if (booking.getStatus() !=
                    RideBooking.BookingStatus.CANCELLED) {

                allPoints.add(booking.getPickupPoint());
                allPoints.add(booking.getDropoffPoint());
            }
        }


        // Arrange points by distance from original starting point
        allPoints.sort(
                Comparator.comparingDouble(
                        RoutePoint::getDistanceFromStartKm
                )
        );


        // Remove duplicate positions
        ArrayList<RoutePoint> uniquePoints = new ArrayList<>();

        for (RoutePoint point : allPoints) {

            if (uniquePoints.isEmpty() ||
                    Double.compare(
                            point.getDistanceFromStartKm(),
                            uniquePoints.get(uniquePoints.size() - 1)
                                    .getDistanceFromStartKm()
                    ) != 0) {

                uniquePoints.add(point);
            }
        }


        // Create new segments
        segments.clear();

        for (int i = 0; i < uniquePoints.size() - 1; i++) {

            RideSegment segment = new RideSegment(
                    uniquePoints.get(i),
                    uniquePoints.get(i + 1)
            );

            segments.add(segment);
        }
    }


    // Start ride
    public void startRide() {

        if (status != RideStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "Ride cannot be started."
            );
        }


        // All pending bookings must be approved or rejected first
        for (RideBooking booking : bookings) {

            if (booking.getStatus() ==
                    RideBooking.BookingStatus.PENDING) {

                throw new IllegalStateException(
                        "Resolve all pending passenger requests before starting the ride."
                );
            }
        }


        this.status = RideStatus.IN_PROGRESS;
    }


    // Complete ride
    public void completeRide() {

        if (status != RideStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Only an ongoing ride can be completed."
            );
        }


        for (RideBooking booking : bookings) {

            if (booking.getStatus() ==
                    RideBooking.BookingStatus.CONFIRMED) {

                booking.completeBooking();
            }
        }


        this.status = RideStatus.COMPLETED;

        // Vehicle becomes available again
        this.vehicle.setAvailable(true);
    }


    // Cancel ride
    public void cancelRide() {

        if (status != RideStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "Only a scheduled ride can be cancelled."
            );
        }


        for (RideBooking booking : bookings) {

            if (booking.getStatus() == RideBooking.BookingStatus.PENDING ||
                    booking.getStatus() == RideBooking.BookingStatus.CONFIRMED) {

                booking.cancelBooking();
            }
        }


        this.status = RideStatus.CANCELLED;

        // Release vehicle
        this.vehicle.setAvailable(true);
    }


    // Getters
    public int getRideId() {
        return rideId;
    }

    public Driver getDriver() {
        return driver;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ArrayList<RoutePoint> getRoutePoints() {
        return new ArrayList<>(routePoints);
    }

    public ArrayList<RideSegment> getSegments() {
        return new ArrayList<>(segments);
    }

    public ArrayList<RideBooking> getBookings() {
        return new ArrayList<>(bookings);
    }

    public RideStatus getStatus() {
        return status;
    }


    // Display ride information
    @Override
    public String toString() {

        return "Ride ID: " + rideId +
                "\nDriver: " + driver.getName() +
                "\nVehicle: " + vehicle.getVehicleType() +
                "\nStarting Point: " + getStartPoint().getLocationName() +
                "\nDestination: " + getDestinationPoint().getLocationName() +
                "\nTotal Distance: " + getTotalDistanceKm() + " km" +
                "\nPassenger Bookings: " + bookings.size() +
                "\nRide Status: " + status;
    }
}