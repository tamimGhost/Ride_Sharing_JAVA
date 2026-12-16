package app.service;

import app.ride.Ride;
import app.ride.RideBooking;

import app.userTypes.Driver;
import app.userTypes.Rider;
import app.userTypes.User;

import app.vehicleTypes.Vehicle;
import app.persistance.DataManager;

import java.util.Random;

import app.exceptions.BookingException;
import app.exceptions.DataStorageException;
import app.exceptions.RideNotFoundException;
import app.exceptions.UserNotFoundException;
import app.exceptions.VehicleNotAvailableException;

import java.util.ArrayList;
import java.util.Collections;


public class RideService {

    public static final String RIDES_FILE = "rides.txt";
    public static final String BOOKINGS_FILE = "booking.txt";

    private static final double MIN_TRIP_KM = 1.0;

    private ArrayList<Ride> rideList;

    private int nextRideID;
    private int nextBookingID;

    private DataManager dataManager;

    private AuthService authService;
    private VehicleService vehicleService;

    private Random random = new Random();

    // Memory-only constructor
    public RideService() {

        rideList = new ArrayList<>();

        nextRideID = 1;
        nextBookingID = 1;
    }


    // Constructor with file handling
    public RideService(DataManager dataManager,
                       AuthService authService,
                       VehicleService vehicleService)
            throws DataStorageException {

        this();

        if (dataManager == null ||
                authService == null ||
                vehicleService == null) {

            throw new IllegalArgumentException(
                    "Required services cannot be null."
            );
        }

        this.dataManager = dataManager;
        this.authService = authService;
        this.vehicleService = vehicleService;

        loadRides();
    }


    // =====================================================
    // 1. FIRST RIDER CREATES THE RIDE
    // =====================================================

    public synchronized Ride createRide(
            Rider firstRider,
            Driver driver,
            Vehicle vehicle,
            String startLocation,
            String destination,
            double totalDistance)
            throws BookingException, DataStorageException {

        if (firstRider == null || driver == null || vehicle == null) {
            throw new BookingException(
                    "Rider, driver and vehicle are required."
            );
        }

        if (startLocation == null || startLocation.isBlank() ||
                destination == null || destination.isBlank()) {

            throw new BookingException(
                    "Starting location and destination are required."
            );
        }

        checkNoSeparator(startLocation, destination);

        if (!Double.isFinite(totalDistance) ||
                totalDistance < MIN_TRIP_KM) {

            throw new BookingException(
                    "Total ride distance must be at least 1 km."
            );
        }

        // Make sure the selected vehicle belongs to this driver
        if (vehicle.getOwnerDriverID() != driver.getId()) {

            throw new BookingException(
                    "This vehicle does not belong to the selected driver."
            );
        }

        // Driver must have marked the vehicle available
        if (!vehicle.isAvailable()) {

            throw new BookingException(
                    "This driver's vehicle is not available."
            );
        }

        // Driver cannot have another scheduled or ongoing ride
        if (driverIsBusy(driver)) {

            throw new BookingException(
                    "This driver already has an active ride."
            );
        }

        Ride ride;

        try {

            ride = new Ride(
                    nextRideID,
                    driver,
                    vehicle,
                    firstRider,
                    nextBookingID,
                    startLocation,
                    destination,
                    totalDistance
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            throw new BookingException(e.getMessage());
        }

        // Add the ride and save it
        rideList.add(ride);

        try {

            saveRide(ride);

        } catch (DataStorageException e) {

            rideList.remove(ride);
            vehicle.setAvailable(true);

            throw e;
        }

        // Increase IDs only after successful saving
        nextRideID++;
        nextBookingID++;

        return ride;
    }


    // =====================================================
    // 2. FINDING RIDES
    // =====================================================

    public synchronized Ride findRide(int rideID)
            throws RideNotFoundException {

        for (Ride ride : rideList) {

            if (ride.getRideID() == rideID) {
                return ride;
            }
        }

        throw new RideNotFoundException(
                "No ride found with ID " + rideID
        );
    }


    public synchronized ArrayList<Ride> getAllRides() {

        return new ArrayList<>(rideList);
    }


    // Scheduled rides
    public synchronized ArrayList<Ride> getScheduledRides() {

        ArrayList<Ride> result = new ArrayList<>();

        for (Ride ride : rideList) {

            if (ride.getRideStatus() ==
                    Ride.statusOfRide.schedule) {

                result.add(ride);
            }
        }

        return result;
    }


    // Rides that are still accepting passengers
    // This includes scheduled and ongoing rides.
    public synchronized ArrayList<Ride> getAvailableRides() {

        ArrayList<Ride> result = new ArrayList<>();

        for (Ride ride : rideList) {

            boolean canJoin =
                    ride.getRideStatus() ==
                            Ride.statusOfRide.schedule ||
                            ride.getRideStatus() ==
                                    Ride.statusOfRide.ongoing;

            if (canJoin && ride.hasAvailableSeats()) {
                result.add(ride);
            }
        }

        return result;
    }


    // Rides belonging to a particular driver
    public synchronized ArrayList<Ride> getRidesByDriver(Driver driver) {

        ArrayList<Ride> result = new ArrayList<>();

        if (driver == null) {
            return result;
        }

        for (Ride ride : rideList) {

            if (ride.getDriver().getId() == driver.getId()) {
                result.add(ride);
            }
        }

        return result;
    }


    // Rides in which a particular rider has booked
    public synchronized ArrayList<Ride> getRidesByRider(Rider rider) {

        ArrayList<Ride> result = new ArrayList<>();

        if (rider == null) {
            return result;
        }

        for (Ride ride : rideList) {

            for (RideBooking booking : ride.getBookingList()) {

                if (booking.getPassenger().getId() == rider.getId()) {

                    result.add(ride);
                    break;
                }
            }
        }

        return result;
    }


    // =====================================================
    // 3. ANOTHER RIDER REQUESTS TO JOIN
    // =====================================================

    public synchronized RideBooking requestToJoinRide(
            int rideID,
            Rider passenger,
            String pickLocation)
            throws RideNotFoundException,
            BookingException,
            DataStorageException {

        Ride ride = findRide(rideID);

        checkNoSeparator(pickLocation);

        // Generate a random pickup position along the original route
        double pickDistance = generatePickDistance(ride);

        RideBooking booking;

        try {

            booking = new RideBooking(
                    nextBookingID,
                    passenger,
                    pickLocation,
                    ride.getDestination(),
                    pickDistance,
                    ride.getTotalDistance()
            );

            ride.addBooking(booking);

        } catch (IllegalArgumentException | IllegalStateException e) {

            throw new BookingException(e.getMessage());
        }

        try {

            saveRide(ride);

        } catch (DataStorageException e) {

            ride.removePendingBooking(nextBookingID);
            throw e;
        }

        nextBookingID++;

        return booking;
    }

    private double generatePickDistance(Ride ride)
            throws BookingException {

        double lastPickupDistance = 0;

        // Find the last active passenger's pickup position
        for (RideBooking booking : ride.getBookingList()) {

            if (booking.getStatus() !=
                    RideBooking.StatusOfBooking.cancel) {

                lastPickupDistance = Math.max(
                        lastPickupDistance,
                        booking.get_pick_Distance()
                );
            }
        }

        // A new passenger must join after the last pickup
        // and ahead of the driver's current position
        double minimumPosition = Math.max(
                lastPickupDistance,
                ride.getCurrentDistance()
        );

        // Work with one decimal place
        int minimumTenths =
                (int) Math.floor(minimumPosition * 10.0 + 0.000001) + 1;

        // Keep at least 1 km remaining
        int maximumTenths =
                (int) Math.floor(
                        (ride.getTotalDistance() - 1.0) * 10.0 + 0.000001
                );

        if (minimumTenths > maximumTenths) {

            throw new BookingException(
                    "No valid pickup position remains on this route."
            );
        }

        // Generate a random position
        int randomPosition = minimumTenths +
                random.nextInt(maximumTenths - minimumTenths + 1);

        return randomPosition / 10.0;
    }


    // =====================================================
    // 4. FIRST RIDER APPROVES OR REJECTS
    // =====================================================

    public synchronized void approveBooking(
            int rideID,
            int bookingID,
            Rider approver)
            throws RideNotFoundException,
            BookingException,
            DataStorageException {

        Ride ride = findRide(rideID);

        ride.approveBooking(bookingID, approver);

        saveRide(ride);
    }


    public synchronized void rejectBooking(
            int rideID,
            int bookingID,
            Rider approver)
            throws RideNotFoundException,
            BookingException,
            DataStorageException {

        Ride ride = findRide(rideID);

        ride.rejectBooking(bookingID, approver);

        saveRide(ride);
    }


    // =====================================================
    // 5. DRIVER STARTS THE RIDE
    // =====================================================

    public synchronized void startRide(
            int rideID,
            Driver driver)
            throws RideNotFoundException,
            BookingException,
            DataStorageException {

        Ride ride = findRide(rideID);

        checkCorrectDriver(ride, driver);

        ride.startRide();

        saveRide(ride);
    }


    // =====================================================
    // 6. DRIVER UPDATES TRAVELLED DISTANCE
    // =====================================================

    public synchronized void updateRideProgress(
            int rideID,
            Driver driver,
            double travelledDistance)
            throws RideNotFoundException,
            BookingException,
            DataStorageException {

        Ride ride = findRide(rideID);

        checkCorrectDriver(ride, driver);

        ride.updateCurrentDistance(travelledDistance);

        saveRide(ride);
    }


    // =====================================================
    // 7. DRIVER COMPLETES THE RIDE
    // =====================================================

    public synchronized void completeRide(
            int rideID,
            Driver driver)
            throws RideNotFoundException,
            BookingException,
            DataStorageException {

        Ride ride = findRide(rideID);

        checkCorrectDriver(ride, driver);

        ride.completeRide();

        saveRide(ride);
    }


    // =====================================================
    // 8. DRIVER CANCELS THE RIDE
    // =====================================================

    public synchronized void cancelRide(
            int rideID,
            Driver driver)
            throws RideNotFoundException,
            BookingException,
            DataStorageException {

        Ride ride = findRide(rideID);

        checkCorrectDriver(ride, driver);

        ride.cancelRide();

        saveRide(ride);
    }


    // =====================================================
    // 9. FARE CALCULATION
    // =====================================================

    public synchronized double calculateFare(
            int rideID,
            int bookingID)
            throws RideNotFoundException, BookingException {

        Ride ride = findRide(rideID);

        if (ride.getRideStatus() == Ride.statusOfRide.schedule) {

            throw new BookingException(
                    "Fare cannot be calculated before the ride starts."
            );
        }

        ArrayList<RideBooking> passengers = new ArrayList<>();

        RideBooking selectedBooking = null;

        // Get only passengers who actually rode
        for (RideBooking booking : ride.getBookingList()) {

            if (isRiding(booking)) {

                passengers.add(booking);

                if (booking.getBookingID() == bookingID) {
                    selectedBooking = booking;
                }
            }
        }

        if (selectedBooking == null) {

            throw new BookingException(
                    "This booking does not belong to a confirmed passenger."
            );
        }

        Vehicle vehicle = ride.getVehicle();

        // -----------------------------------------
        // 1. Split base fare among actual passengers
        // -----------------------------------------

        double fare = vehicle.getBaseFare() / passengers.size();


        // -----------------------------------------
        // 2. Find the route positions
        // -----------------------------------------

        ArrayList<Double> points = new ArrayList<>();

        points.add(selectedBooking.get_pick_Distance());
        points.add(ride.getTotalDistance());

        for (RideBooking other : passengers) {

            double otherPickup = other.get_pick_Distance();

            if (otherPickup > selectedBooking.get_pick_Distance() &&
                    otherPickup < ride.getTotalDistance()) {

                points.add(otherPickup);
            }
        }

        Collections.sort(points);


        // -----------------------------------------
        // 3. Calculate the cost of each section
        // -----------------------------------------

        for (int i = 0; i < points.size() - 1; i++) {

            double from = points.get(i);
            double to = points.get(i + 1);

            if (to <= from) {
                continue;
            }

            int passengersOnBoard = 0;

            for (RideBooking other : passengers) {

                if (other.get_pick_Distance() <= from) {
                    passengersOnBoard++;
                }
            }

            if (passengersOnBoard > 0) {

                double sectionCost =
                        vehicle.calculateDistanceFare(to - from);

                fare += sectionCost / passengersOnBoard;
            }
        }

        // Round to two decimal places
        return Math.round(fare * 100.0) / 100.0;
    }


    // =====================================================
    // 10. SAVING
    // =====================================================

    private void saveRide(Ride ride) throws DataStorageException {

        if (dataManager == null) {
            return;
        }

        saveRecord(
                RIDES_FILE,
                ride.getRideID(),
                rideToRecord(ride)
        );

        for (RideBooking booking : ride.getBookingList()) {

            saveRecord(
                    BOOKINGS_FILE,
                    booking.getBookingID(),
                    bookingToRecord(ride, booking)
            );
        }
    }


    private void saveRecord(
            String fileName,
            int id,
            String record)
            throws DataStorageException {

        String recordID = String.valueOf(id);

        if (dataManager.findRecord(fileName, recordID) == null) {

            dataManager.addRecord(fileName, record);

        } else {

            dataManager.updateRecord(fileName, recordID, record);
        }
    }


    // New rides.txt format:
    // ID|driverID|vehicleID|firstRiderID|firstBookingID|
    // start|destination|distance|status|currentDistance

    private String rideToRecord(Ride ride) {

        int firstBookingID =
                ride.getBookingList().get(0).getBookingID();

        return ride.getRideID() + "|" +
                ride.getDriver().getId() + "|" +
                ride.getVehicle().getVehicleId() + "|" +
                ride.getFirstRider().getId() + "|" +
                firstBookingID + "|" +
                ride.get_start_location() + "|" +
                ride.getDestination() + "|" +
                ride.getTotalDistance() + "|" +
                ride.getRideStatus().name() + "|" +
                ride.getCurrentDistance();
    }


    // booking.txt format stays the same:
    // ID|rideID|riderID|pickLocation|pickDistance|status

    private String bookingToRecord(
            Ride ride,
            RideBooking booking) {

        return booking.getBookingID() + "|" +
                ride.getRideID() + "|" +
                booking.getPassenger().getId() + "|" +
                booking.get_pick_location() + "|" +
                booking.get_pick_Distance() + "|" +
                booking.getStatus().name();
    }


    // =====================================================
    // 11. LOADING
    // =====================================================

    private void loadRides() throws DataStorageException {

        ArrayList<String> bookingLines =
                dataManager.readRecords(BOOKINGS_FILE);

        int maxBookingID = 0;

        // Find the highest existing booking ID
        for (String line : bookingLines) {

            String[] b = split(line, 6, BOOKINGS_FILE);

            try {

                int id = Integer.parseInt(b[0].trim());

                maxBookingID = Math.max(maxBookingID, id);

            } catch (NumberFormatException e) {

                throw new DataStorageException(
                        "Invalid booking ID in booking.txt: " + line
                );
            }
        }


        for (String line : dataManager.readRecords(RIDES_FILE)) {

            String[] p = line.split("\\|", -1);

            // Old format: 9 fields
            // New format: 10 fields
            if (p.length != 9 && p.length != 10) {

                throw new DataStorageException(
                        "Invalid ride record: " + line
                );
            }

            try {

                int rideID = Integer.parseInt(p[0].trim());

                Driver driver = toDriver(
                        authService.findUserById(
                                Integer.parseInt(p[1].trim())
                        )
                );

                Vehicle vehicle = vehicleService.findVehicle(
                        Integer.parseInt(p[2].trim())
                );

                Rider firstRider = toRider(
                        authService.findUserById(
                                Integer.parseInt(p[3].trim())
                        )
                );

                int firstBookingID =
                        Integer.parseInt(p[4].trim());

                double distance =
                        Double.parseDouble(p[7].trim());

                Ride.statusOfRide savedStatus =
                        Ride.statusOfRide.valueOf(p[8].trim());

                // Old records have no saved driver progress
                double savedCurrentDistance = 0;

                if (p.length == 10) {
                    savedCurrentDistance =
                            Double.parseDouble(p[9].trim());
                }


                // Rebuild the ride
                Ride ride = new Ride(
                        rideID,
                        driver,
                        vehicle,
                        firstRider,
                        firstBookingID,
                        p[5],
                        p[6],
                        distance
                );


                // Rebuild all other passenger bookings
                for (String bookingLine : bookingLines) {

                    String[] b =
                            split(bookingLine, 6, BOOKINGS_FILE);

                    int bookingID =
                            Integer.parseInt(b[0].trim());

                    int savedRideID =
                            Integer.parseInt(b[1].trim());

                    if (savedRideID != rideID ||
                            bookingID == firstBookingID) {

                        continue;
                    }

                    Rider passenger = toRider(
                            authService.findUserById(
                                    Integer.parseInt(b[2].trim())
                            )
                    );

                    String pickLocation = b[3];

                    double pickDistance =
                            Double.parseDouble(b[4].trim());

                    RideBooking.StatusOfBooking savedBookingStatus =
                            RideBooking.StatusOfBooking.valueOf(
                                    b[5].trim()
                            );


                    RideBooking booking = new RideBooking(
                            bookingID,
                            passenger,
                            pickLocation,
                            ride.getDestination(),
                            pickDistance,
                            distance
                    );

                    ride.addBooking(booking);


                    if (savedBookingStatus ==
                            RideBooking.StatusOfBooking.confirm ||
                            savedBookingStatus ==
                                    RideBooking.StatusOfBooking.complete) {

                        ride.approveBooking(bookingID, firstRider);

                    } else if (savedBookingStatus ==
                            RideBooking.StatusOfBooking.cancel) {

                        ride.rejectBooking(bookingID, firstRider);
                    }
                }


                // Restore ride status and driver progress

                if (savedStatus == Ride.statusOfRide.ongoing ||
                        savedStatus == Ride.statusOfRide.complete) {

                    ride.startRide();
                }

                if (savedStatus == Ride.statusOfRide.ongoing &&
                        savedCurrentDistance > 0) {

                    ride.updateCurrentDistance(
                            savedCurrentDistance
                    );
                }

                if (savedStatus == Ride.statusOfRide.complete) {

                    ride.updateCurrentDistance(distance);

                    ride.completeRide();
                }

                if (savedStatus == Ride.statusOfRide.cancel) {

                    ride.cancelRide();
                }


                rideList.add(ride);

                nextRideID = Math.max(
                        nextRideID,
                        rideID + 1
                );

            } catch (UserNotFoundException |
                     VehicleNotAvailableException |
                     BookingException |
                     IllegalArgumentException |
                     IllegalStateException e) {

                throw new DataStorageException(
                        "Could not load ride record: " +
                                e.getMessage() + " | " + line
                );
            }
        }

        nextBookingID = maxBookingID + 1;
    }


    // =====================================================
    // 12. HELPERS
    // =====================================================

    private String[] split(
            String line,
            int expectedSize,
            String fileName)
            throws DataStorageException {

        String[] parts = line.split("\\|", -1);

        if (parts.length != expectedSize) {

            throw new DataStorageException(
                    "Broken line in " + fileName + ": " + line
            );
        }

        return parts;
    }


    private Driver toDriver(User user) {

        if (!(user instanceof Driver)) {

            throw new IllegalArgumentException(
                    "User " + user.getId() + " is not a driver."
            );
        }

        return (Driver) user;
    }


    private Rider toRider(User user) {

        if (!(user instanceof Rider)) {

            throw new IllegalArgumentException(
                    "User " + user.getId() + " is not a rider."
            );
        }

        return (Rider) user;
    }


    private boolean driverIsBusy(Driver driver) {

        for (Ride ride : rideList) {

            boolean active =
                    ride.getRideStatus() ==
                            Ride.statusOfRide.schedule ||
                            ride.getRideStatus() ==
                                    Ride.statusOfRide.ongoing;

            if (active &&
                    ride.getDriver().getId() == driver.getId()) {

                return true;
            }
        }

        return false;
    }


    private void checkCorrectDriver(Ride ride, Driver driver)
            throws BookingException {

        if (driver == null ||
                ride.getDriver().getId() != driver.getId()) {

            throw new BookingException(
                    "Only the assigned driver can perform this action."
            );
        }
    }


    // Only confirmed or completed passengers actually rode
    private boolean isRiding(RideBooking booking) {

        return booking.getStatus() ==
                RideBooking.StatusOfBooking.confirm ||
                booking.getStatus() ==
                        RideBooking.StatusOfBooking.complete;
    }


    private void checkNoSeparator(String... values)
            throws BookingException {

        for (String value : values) {

            if (value != null && value.contains("|")) {

                throw new BookingException(
                        "The | character is not allowed."
                );
            }
        }
    }
}