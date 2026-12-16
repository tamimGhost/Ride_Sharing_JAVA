package app.service;

import app.ride.Ride;
import app.ride.RideBooking;

import app.userTypes.Driver;
import app.userTypes.Rider;
import app.userTypes.User;

import app.vehicleTypes.Vehicle;

import app.persistance.DataManager;

import app.exceptions.VehicleNotAvailableException;
import app.exceptions.BookingException;
import app.exceptions.RideNotFoundException;
import app.exceptions.UserNotFoundException;
import app.exceptions.DataStorageException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;


// Manages all rides in the application.
// Rides and bookings are saved using DataManager:
//
// rides.txt:
// ID|driverID|vehicleID|firstRiderID|firstBookingID|start|destination|distance|status
//
// booking.txt:
// ID|rideID|riderID|pickLocation|pickDistance|status


public class RideService
{

    public static final String RIDES_FILE = "rides.txt";
    public static final String BOOKINGS_FILE = "booking.txt";


    // A passenger travels at least this far.
    private static final double MIN_TRIP_KM = 1.0;


    private ArrayList<Ride> rideList;


    // Gives unique IDs to rides and bookings.
    private int nextRideID;
    private int nextBookingID;


    // Makes the simulated pickup distance.
    private Random random;


    // null means "don't save" (only memory).
    private DataManager dataManager;


    // Needed to turn saved IDs back into users and vehicles.
    private AuthService authService;
    private VehicleService vehicleService;


    // --------------------------------------------------
    // CONSTRUCTORS
    // --------------------------------------------------

    // Memory only, nothing is saved.
    public RideService()
    {
        rideList = new ArrayList<>();

        nextRideID = 1;
        nextBookingID = 1;

        random = new Random();

        dataManager = null;
        authService = null;
        vehicleService = null;
    }


    // Saves rides and bookings, and loads the ones already saved.
    // AuthService and VehicleService must be created before this.
    public RideService(
            DataManager dataManager,
            AuthService authService,
            VehicleService vehicleService
    ) throws DataStorageException
    {
        this();

        if (dataManager == null ||
                authService == null ||
                vehicleService == null)
        {
            throw new IllegalArgumentException(
                    "DataManager, AuthService and VehicleService cannot be null."
            );
        }

        this.dataManager = dataManager;
        this.authService = authService;
        this.vehicleService = vehicleService;

        loadRides();
    }


    // --------------------------------------------------
    // CREATING A RIDE
    // --------------------------------------------------

    // Driver and first passenger create a ride.
    //
    // IMPORTANT:
    // The Driver must use a vehicle registered under their own ID.
    //
    // The firstRider parameter is kept because the current Ride
    // constructor requires a first passenger.

    public Ride createRide(
            Driver driver,
            Vehicle vehicle,
            Rider firstRider,
            String startLocation,
            String destination,
            double totalDistance
    ) throws VehicleNotAvailableException,
            BookingException,
            DataStorageException
    {

        // Check Driver.
        if (driver == null)
        {
            throw new BookingException(
                    "Driver cannot be empty."
            );
        }


        // Check vehicle.
        if (vehicle == null)
        {
            throw new VehicleNotAvailableException(
                    "Vehicle cannot be empty."
            );
        }


        // Check first passenger.
        if (firstRider == null)
        {
            throw new BookingException(
                    "First passenger cannot be empty."
            );
        }


        // Check vehicle ownership.
        if (vehicle.getOwnerDriverID() != driver.getId())
        {
            throw new BookingException(
                    "You can only use your own registered vehicle."
            );
        }


        // If this service is connected to VehicleService,
        // verify the actual registered vehicle as well.
        if (vehicleService != null)
        {

            Vehicle registeredVehicle =
                    vehicleService.findVehicle(
                            vehicle.getVehicleId()
                    );


            if (registeredVehicle.getOwnerDriverID() != driver.getId())
            {
                throw new BookingException(
                        "This vehicle does not belong to you."
                );
            }


            // Use the actual vehicle stored in VehicleService.
            vehicle = registeredVehicle;
        }


        // Check vehicle availability.
        if (!vehicle.isAvailable())
        {
            throw new VehicleNotAvailableException(
                    "This vehicle is currently unavailable."
            );
        }


        // A ride must be at least 1 km.
        if (!Double.isFinite(totalDistance) ||
                totalDistance < MIN_TRIP_KM)
        {
            throw new BookingException(
                    "Total ride distance must be at least 1 km."
            );
        }


        // A Driver cannot have two active rides at once.
        if (driverIsBusy(driver))
        {
            throw new BookingException(
                    "Driver already has an active ride."
            );
        }


        checkNoSeparator(startLocation);
        checkNoSeparator(destination);


        Ride ride;

        try
        {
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
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            throw new BookingException(e.getMessage());
        }


        // IDs go up only when the ride was created successfully.
        nextRideID++;
        nextBookingID++;


        rideList.add(ride);

        saveRide(ride);

        return ride;
    }


    // --------------------------------------------------
    // FINDING RIDES
    // --------------------------------------------------

    public Ride findRide(int rideID) throws RideNotFoundException
    {

        for (Ride ride : rideList)
        {
            if (ride.getRideID() == rideID)
            {
                return ride;
            }
        }

        throw new RideNotFoundException(
                "No ride found with ID " + rideID
        );
    }


    // Returns a copy so other classes cannot change the original list.
    public ArrayList<Ride> getAllRides()
    {
        return new ArrayList<>(rideList);
    }


    // Returns rides that passengers can still join.
    public ArrayList<Ride> getScheduledRides()
    {

        ArrayList<Ride> result = new ArrayList<>();

        for (Ride ride : rideList)
        {
            if (ride.getRideStatus() == Ride.statusOfRide.schedule)
            {
                result.add(ride);
            }
        }

        return result;
    }


    // Returns rides created by a particular Driver.
    public ArrayList<Ride> getRidesByDriver(int driverID)
    {

        if (driverID <= 0)
        {
            throw new IllegalArgumentException(
                    "Driver ID must be positive."
            );
        }

        ArrayList<Ride> result = new ArrayList<>();

        for (Ride ride : rideList)
        {
            if (ride.getDriver().getId() == driverID)
            {
                result.add(ride);
            }
        }

        return result;
    }


    // --------------------------------------------------
    // JOINING A RIDE
    // --------------------------------------------------

    // Another passenger asks to join.
    // Everyone travels to the same destination.

    public RideBooking requestToJoinRide(
            int rideID,
            Rider passenger,
            String pickLocation
    ) throws RideNotFoundException,
            BookingException,
            DataStorageException
    {

        if (passenger == null)
        {
            throw new BookingException(
                    "Passenger cannot be empty."
            );
        }


        Ride ride = findRide(rideID);

        checkNoSeparator(pickLocation);


        double pickDistance =
                generatePickDistance(ride.getTotalDistance());


        RideBooking booking;

        try
        {
            // Drop-off is copied from the ride.
            // Ride checks that it is exactly the same.
            booking = new RideBooking(
                    nextBookingID,
                    passenger,
                    pickLocation,
                    ride.getDestination(),
                    pickDistance,
                    ride.getTotalDistance()
            );
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            throw new BookingException(e.getMessage());
        }


        // Checks status, route, driver, duplicates and seats.
        ride.addBooking(booking);


        nextBookingID++;

        saveRide(ride);

        return booking;
    }


    // Simulates where along the route the passenger joins.
    // Always at least 1 km before the destination.

    public double generatePickDistance(double totalDistance)
    {

        double latest = totalDistance - MIN_TRIP_KM;


        // Short route: join at the start.
        if (latest <= 0)
        {
            return 0;
        }


        double pickDistance =
                random.nextDouble() * latest;

        return floorToOneDecimal(pickDistance);
    }


    // --------------------------------------------------
    // APPROVE / REJECT BOOKINGS
    // --------------------------------------------------

    public void approveBooking(
            int rideID,
            int bookingID,
            Rider approver
    ) throws RideNotFoundException,
            BookingException,
            DataStorageException
    {

        Ride ride = findRide(rideID);

        ride.approveBooking(bookingID, approver);

        saveRide(ride);
    }


    public void rejectBooking(
            int rideID,
            int bookingID,
            Rider approver
    ) throws RideNotFoundException,
            BookingException,
            DataStorageException
    {

        Ride ride = findRide(rideID);

        ride.rejectBooking(bookingID, approver);

        saveRide(ride);
    }


    // --------------------------------------------------
    // START / COMPLETE / CANCEL
    // --------------------------------------------------

    public void startRide(int rideID)
            throws RideNotFoundException,
            BookingException,
            DataStorageException
    {

        Ride ride = findRide(rideID);

        ride.startRide();

        saveRide(ride);
    }


    public void completeRide(int rideID)
            throws RideNotFoundException,
            BookingException,
            DataStorageException
    {

        Ride ride = findRide(rideID);

        ride.completeRide();

        saveRide(ride);
    }


    public void cancelRide(int rideID)
            throws RideNotFoundException,
            BookingException,
            DataStorageException
    {

        Ride ride = findRide(rideID);

        ride.cancelRide();

        saveRide(ride);
    }


    // --------------------------------------------------
    // FARE CALCULATION
    // --------------------------------------------------

    // Fare for one passenger:
    //
    // - The base fare is split equally between everyone who rode.
    // - The route is cut at every pickup point.
    // - Each part's cost is split between the passengers in the car.
    //
    // Example:
    // A rides 0-10 km.
    // B joins at 4 km.
    // From 0 to 4 A pays alone.
    // From 4 to 10 they share.

    public double calculateFare(
            int rideID,
            int bookingID
    ) throws RideNotFoundException,
            BookingException
    {

        Ride ride = findRide(rideID);


        // Fare only after the ride has started.
        if (ride.getRideStatus() == Ride.statusOfRide.schedule)
        {
            throw new BookingException(
                    "Fare can only be calculated after the ride starts."
            );
        }


        // Passengers who were really in the car.
        ArrayList<RideBooking> riders = new ArrayList<>();

        RideBooking booking = null;


        for (RideBooking b : ride.getBookingList())
        {
            if (isRiding(b))
            {
                riders.add(b);

                if (b.getBookingID() == bookingID)
                {
                    booking = b;
                }
            }
        }


        if (booking == null)
        {
            throw new BookingException(
                    "Fare only for confirmed or completed bookings of this ride."
            );
        }


        Vehicle vehicle = ride.getVehicle();


        // 1. Share of the base fare.
        double fare = vehicle.getBaseFare() / riders.size();


        // 2. Points where the number of passengers changes,
        // from this passenger's pickup to the end.

        ArrayList<Double> points = new ArrayList<>();

        points.add(booking.get_pick_Distance());
        points.add(ride.getTotalDistance());


        for (RideBooking other : riders)
        {
            if (other.get_pick_Distance() >
                    booking.get_pick_Distance())
            {
                points.add(other.get_pick_Distance());
            }
        }


        Collections.sort(points);


        // 3. Go part by part and split the cost of each part.
        for (int i = 0; i < points.size() - 1; i++)
        {

            double from = points.get(i);
            double to = points.get(i + 1);


            if (to <= from)
            {
                continue;
            }


            // Everyone who joined at or before "from"
            // is in the car. All go to the end.

            int onBoard = 0;

            for (RideBooking other : riders)
            {
                if (other.get_pick_Distance() <= from)
                {
                    onBoard++;
                }
            }


            double partCost =
                    vehicle.calculateDistanceFare(to - from);

            fare += partCost / onBoard;
        }


        return Math.round(fare * 100.0) / 100.0;
    }


    // --------------------------------------------------
    // SAVING
    // --------------------------------------------------

    // Writes the ride and all its bookings.
    // Adds new lines and updates old ones.

    private void saveRide(Ride ride) throws DataStorageException
    {

        if (dataManager == null)
        {
            return;
        }


        saveRecord(
                RIDES_FILE,
                ride.getRideID(),
                rideToRecord(ride)
        );


        for (RideBooking booking : ride.getBookingList())
        {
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
            String record
    ) throws DataStorageException
    {

        String recordID = String.valueOf(id);


        if (dataManager.findRecord(fileName, recordID) == null)
        {
            dataManager.addRecord(fileName, record);
        }
        else
        {
            dataManager.updateRecord(fileName, recordID, record);
        }
    }


    private String rideToRecord(Ride ride)
    {

        // The first booking is always the first one in the list.
        // Ride's constructor adds it.

        int firstBookingID =
                ride.getBookingList().get(0).getBookingID();


        return ride.getRideID()
                + "|" + ride.getDriver().getId()
                + "|" + ride.getVehicle().getVehicleId()
                + "|" + ride.getFirstRider().getId()
                + "|" + firstBookingID
                + "|" + ride.get_start_location()
                + "|" + ride.getDestination()
                + "|" + ride.getTotalDistance()
                + "|" + ride.getRideStatus().name();
    }


    private String bookingToRecord(
            Ride ride,
            RideBooking booking
    )
    {

        return booking.getBookingID()
                + "|" + ride.getRideID()
                + "|" + booking.getPassenger().getId()
                + "|" + booking.get_pick_location()
                + "|" + booking.get_pick_Distance()
                + "|" + booking.getStatus().name();
    }


    // --------------------------------------------------
    // LOADING
    // --------------------------------------------------

    // Rebuilds every saved ride by replaying it with Ride's own methods:
    //
    // - Create the ride.
    // - Add each booking.
    // - Approve/reject it as saved.
    // - Start/complete/cancel the ride as saved.
    //
    // So all of Ride's rules are still checked.

    private void loadRides() throws DataStorageException
    {

        ArrayList<String> bookingLines =
                dataManager.readRecords(BOOKINGS_FILE);

        int maxBookingID = 0;


        for (String line : dataManager.readRecords(RIDES_FILE))
        {

            String[] p = split(line, 9, RIDES_FILE);


            try
            {

                int rideID =
                        Integer.parseInt(p[0].trim());


                Driver driver = toDriver(
                        authService.findUserById(
                                Integer.parseInt(p[1].trim())
                        )
                );


                Vehicle vehicle =
                        vehicleService.findVehicle(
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


                Ride.statusOfRide status =
                        Ride.statusOfRide.valueOf(p[8].trim());


                // Verify saved vehicle ownership.
                if (vehicle.getOwnerDriverID() != driver.getId())
                {
                    throw new IllegalArgumentException(
                            "Vehicle does not belong to the saved Driver."
                    );
                }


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


                maxBookingID =
                        Math.max(maxBookingID, firstBookingID);


                // The other bookings of this ride.
                for (String bookingLine : bookingLines)
                {

                    String[] b =
                            split(bookingLine, 6, BOOKINGS_FILE);


                    int bookingID =
                            Integer.parseInt(b[0].trim());


                    if (Integer.parseInt(b[1].trim()) != rideID ||
                            bookingID == firstBookingID)
                    {
                        continue;
                    }


                    Rider passenger = toRider(
                            authService.findUserById(
                                    Integer.parseInt(b[2].trim())
                            )
                    );


                    RideBooking.StatusOfBooking saved =
                            RideBooking.StatusOfBooking.valueOf(
                                    b[5].trim()
                            );


                    ride.addBooking(
                            new RideBooking(
                                    bookingID,
                                    passenger,
                                    b[3],
                                    ride.getDestination(),
                                    Double.parseDouble(b[4].trim()),
                                    distance
                            )
                    );


                    if (saved == RideBooking.StatusOfBooking.confirm ||
                            saved == RideBooking.StatusOfBooking.complete)
                    {
                        ride.approveBooking(
                                bookingID,
                                firstRider
                        );
                    }

                    else if (saved == RideBooking.StatusOfBooking.cancel)
                    {
                        ride.rejectBooking(
                                bookingID,
                                firstRider
                        );
                    }


                    maxBookingID =
                            Math.max(maxBookingID, bookingID);
                }


                // Bring the ride to its saved status.
                if (status == Ride.statusOfRide.ongoing ||
                        status == Ride.statusOfRide.complete)
                {
                    ride.startRide();
                }


                if (status == Ride.statusOfRide.complete)
                {
                    ride.completeRide();
                }


                if (status == Ride.statusOfRide.cancel)
                {
                    ride.cancelRide();
                }


                rideList.add(ride);

                nextRideID =
                        Math.max(nextRideID, rideID + 1);

            }
            catch (UserNotFoundException |
                   VehicleNotAvailableException |
                   BookingException |
                   IllegalArgumentException |
                   IllegalStateException e)
            {

                throw new DataStorageException(
                        "Bad ride in rides.txt ("
                                + e.getMessage()
                                + "): "
                                + line
                );
            }
        }


        nextBookingID =
                Math.max(nextBookingID, maxBookingID + 1);
    }


    // --------------------------------------------------
    // SMALL HELPERS
    // --------------------------------------------------

    private String[] split(
            String line,
            int size,
            String fileName
    ) throws DataStorageException
    {

        // -1 keeps empty parts, so a broken line is noticed.
        String[] parts = line.split("\\|", -1);


        if (parts.length != size)
        {
            throw new DataStorageException(
                    "Broken line in " + fileName + ": " + line
            );
        }

        return parts;
    }


    private Driver toDriver(User user)
    {

        if (!(user instanceof Driver))
        {
            throw new IllegalArgumentException(
                    "User " + user.getId() + " is not a Driver."
            );
        }

        return (Driver) user;
    }


    private Rider toRider(User user)
    {

        if (!(user instanceof Rider))
        {
            throw new IllegalArgumentException(
                    "User " + user.getId() + " is not a Rider."
            );
        }

        return (Rider) user;
    }


    // Checks whether a Driver already has an active ride.
    private boolean driverIsBusy(Driver driver)
    {

        if (driver == null)
        {
            return false;
        }


        for (Ride ride : rideList)
        {

            boolean active =
                    ride.getRideStatus() == Ride.statusOfRide.schedule ||
                            ride.getRideStatus() == Ride.statusOfRide.ongoing;


            if (active &&
                    ride.getDriver().getId() == driver.getId())
            {
                return true;
            }
        }

        return false;
    }


    // A passenger rode if their booking was confirmed or completed.
    private boolean isRiding(RideBooking booking)
    {

        return booking.getStatus() ==
                RideBooking.StatusOfBooking.confirm ||

                booking.getStatus() ==
                        RideBooking.StatusOfBooking.complete;
    }


    // Always rounds down, so a joining passenger travels at least 1 km.
    private double floorToOneDecimal(double value)
    {
        return Math.floor(value * 10.0) / 10.0;
    }


    // | separates the values in the file,
    // so it cannot be inside a value.
    private void checkNoSeparator(String value) throws BookingException
    {

        if (value != null && value.contains("|"))
        {
            throw new BookingException(
                    "The | character is not allowed."
            );
        }
    }

}