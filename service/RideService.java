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
//   rides.txt    ID|driverID|vehicleID|firstRiderID|firstBookingID|start|destination|distance|status
//   booking.txt  ID|rideID|riderID|pickLocation|pickDistance|status

public class RideService
{

    public static final String RIDES_FILE = "rides.txt";
    public static final String BOOKINGS_FILE = "booking.txt";

    // a passenger travels at least this far
    private static final double MIN_TRIP_KM = 1.0;

    private ArrayList<Ride> rideList;

    // gives unique IDs to rides and bookings
    private int nextRideID;
    private int nextBookingID;

    // makes the simulated pickup distance
    private Random random;

    // null means "don't save" (only memory)
    private DataManager dataManager;

    // needed to turn saved IDs back into users and vehicles
    private AuthService authService;
    private VehicleService vehicleService;


    // memory only, nothing is saved
    public RideService()
    {
        rideList = new ArrayList<>();

        nextRideID = 1;
        nextBookingID = 1;

        random = new Random();
    }


    // saves rides and bookings, and loads the ones already saved
    // AuthService and VehicleService must be created (loaded) before this
    public RideService(DataManager dataManager, AuthService authService, VehicleService vehicleService) throws DataStorageException
    {
        this();

        if (dataManager == null || authService == null || vehicleService == null)
        {
            throw new IllegalArgumentException("DataManager, AuthService and VehicleService cannot be null.");
        }

        this.dataManager = dataManager;
        this.authService = authService;
        this.vehicleService = vehicleService;

        loadRides();
    }


    //  creating a ride

    // driver and first passenger create a ride
    public Ride createRide(Driver driver, Vehicle vehicle, Rider firstRider, String startLocation, String destination, double totalDistance) throws VehicleNotAvailableException, BookingException, DataStorageException
    {

        // a ride must be at least 1 km
        if (!Double.isFinite(totalDistance) || totalDistance < MIN_TRIP_KM)
        {
            throw new BookingException("Total ride distance must be at least 1 km.");
        }

        // a driver cannot have two active rides at once
        if (driverIsBusy(driver))
        {
            throw new BookingException("driver already has an active ride");
        }

        checkNoSeparator(startLocation, destination);

        Ride ride;

        try
        {
            ride = new Ride(nextRideID, driver, vehicle, firstRider, nextBookingID, startLocation, destination, totalDistance);
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            throw new BookingException(e.getMessage());
        }

        // IDs go up only when the ride was created successfully
        nextRideID++;
        nextBookingID++;

        rideList.add(ride);
        saveRide(ride);

        return ride;
    }


    //  finding rides

    public Ride findRide(int rideID) throws RideNotFoundException
    {

        for (Ride ride : rideList)
        {
            if (ride.getRideID() == rideID)
            {
                return ride;
            }
        }

        throw new RideNotFoundException("no ride found with ID " + rideID);
    }


    // returns a copy so other classes cannot change the original list
    public ArrayList<Ride> getAllRides()
    {
        return new ArrayList<>(rideList);
    }


    // rides that passengers can still join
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


    //  joining a ride

    // another passenger asks to join; everyone travels to the same destination
    public RideBooking requestToJoinRide(int rideID, Rider passenger, String pickLocation) throws RideNotFoundException, BookingException, DataStorageException
    {

        Ride ride = findRide(rideID);

        checkNoSeparator(pickLocation);

        double pickDistance = generatePickDistance(ride.getTotalDistance());

        RideBooking booking;

        try
        {
            // drop-off is copied from the ride, because Ride checks it must be exactly the same
            booking = new RideBooking(nextBookingID, passenger, pickLocation, ride.getDestination(), pickDistance, ride.getTotalDistance());
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            throw new BookingException(e.getMessage());
        }

        // checks status, route, driver, duplicates and seats
        ride.addBooking(booking);

        nextBookingID++;
        saveRide(ride);

        return booking;
    }


    // simulates where along the route the passenger joins
    // always at least 1 km before the destination
    public double generatePickDistance(double totalDistance)
    {

        double latest = totalDistance - MIN_TRIP_KM;

        // short route: join at the start
        if (latest <= 0)
        {
            return 0;
        }

        double pickDistance = random.nextDouble() * latest;

        return floorToOneDecimal(pickDistance);
    }


    //  approve / reject

    public void approveBooking(int rideID, int bookingID, Rider approver) throws RideNotFoundException, BookingException, DataStorageException
    {
        Ride ride = findRide(rideID);
        ride.approveBooking(bookingID, approver);
        saveRide(ride);
    }


    public void rejectBooking(int rideID, int bookingID, Rider approver) throws RideNotFoundException, BookingException, DataStorageException
    {
        Ride ride = findRide(rideID);
        ride.rejectBooking(bookingID, approver);
        saveRide(ride);
    }


    //  start / complete / cancel

    public void startRide(int rideID) throws RideNotFoundException, BookingException, DataStorageException
    {
        Ride ride = findRide(rideID);
        ride.startRide();
        saveRide(ride);
    }


    public void completeRide(int rideID) throws RideNotFoundException, BookingException, DataStorageException
    {
        Ride ride = findRide(rideID);
        ride.completeRide();
        saveRide(ride);
    }


    public void cancelRide(int rideID) throws RideNotFoundException, BookingException, DataStorageException
    {
        Ride ride = findRide(rideID);
        ride.cancelRide();
        saveRide(ride);
    }


    //  fare

    // Fare for one passenger:
    //  - the base fare is split equally between everyone who rode
    //  - the route is cut at every pickup point; each part's cost is split between the passengers in the car
    // Example: A rides 0-10 km, B joins at 4 km. From 0 to 4 A pays alone, from 4 to 10 they share.
    public double calculateFare(int rideID, int bookingID) throws RideNotFoundException, BookingException
    {

        Ride ride = findRide(rideID);

        // fare only after the ride has started
        if (ride.getRideStatus() == Ride.statusOfRide.schedule)
        {
            throw new BookingException("Fare can only be calculated after the ride starts.");
        }

        // passengers who were really in the car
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
            throw new BookingException("fare only for confirmed or completed bookings of this ride");
        }

        Vehicle vehicle = ride.getVehicle();

        // 1) share of the base fare
        double fare = vehicle.getBaseFare() / riders.size();

        // 2) points where the number of passengers changes, from this passenger's pickup to the end
        ArrayList<Double> points = new ArrayList<>();
        points.add(booking.get_pick_Distance());
        points.add(ride.getTotalDistance());

        for (RideBooking other : riders)
        {
            if (other.get_pick_Distance() > booking.get_pick_Distance())
            {
                points.add(other.get_pick_Distance());
            }
        }

        Collections.sort(points);

        // 3) go part by part and split the cost of each part
        for (int i = 0; i < points.size() - 1; i++)
        {

            double from = points.get(i);
            double to = points.get(i + 1);

            if (to <= from)
            {
                continue; // two passengers joined at the same point
            }

            // everyone who joined at or before "from" is in the car (all go to the end)
            int onBoard = 0;

            for (RideBooking other : riders)
            {
                if (other.get_pick_Distance() <= from)
                {
                    onBoard++;
                }
            }

            double partCost = vehicle.calculateDistanceFare(to - from); // built-in method in Vehicle
            fare += partCost / onBoard;
        }

        return Math.round(fare * 100.0) / 100.0;
    }


    //  saving

    // writes the ride and all its bookings (adds new lines, updates old ones)
    private void saveRide(Ride ride) throws DataStorageException
    {

        if (dataManager == null)
        {
            return; // memory only
        }

        saveRecord(RIDES_FILE, ride.getRideID(), rideToRecord(ride));

        for (RideBooking booking : ride.getBookingList())
        {
            saveRecord(BOOKINGS_FILE, booking.getBookingID(), bookingToRecord(ride, booking));
        }
    }


    private void saveRecord(String fileName, int id, String record) throws DataStorageException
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
        // the first booking is always the first one in the list (Ride's constructor adds it)
        int firstBookingID = ride.getBookingList().get(0).getBookingID();

        return ride.getRideID() + "|" + ride.getDriver().getId() + "|" + ride.getVehicle().getVehicleId() + "|" + ride.getFirstRider().getId()
                + "|" + firstBookingID + "|" + ride.get_start_location() + "|" + ride.getDestination() + "|" + ride.getTotalDistance()
                + "|" + ride.getRideStatus().name();
    }


    private String bookingToRecord(Ride ride, RideBooking booking)
    {
        return booking.getBookingID() + "|" + ride.getRideID() + "|" + booking.getPassenger().getId() + "|" + booking.get_pick_location()
                + "|" + booking.get_pick_Distance() + "|" + booking.getStatus().name();
    }


    //  loading

    // Rebuilds every saved ride by "replaying" it with Ride's own methods:
    // create the ride, add each booking and approve/reject it as saved,
    // then start / complete / cancel the ride as saved.
    // So all of Ride's rules are still checked, and the vehicles become busy or free again.
    // Lines are in the order they were created, because DataManager adds new lines at the end.
    private void loadRides() throws DataStorageException
    {

        ArrayList<String> bookingLines = dataManager.readRecords(BOOKINGS_FILE);
        int maxBookingID = 0;

        for (String line : dataManager.readRecords(RIDES_FILE))
        {
            String[] p = split(line, 9, RIDES_FILE);

            try
            {
                int rideID = Integer.parseInt(p[0].trim());
                Driver driver = toDriver(authService.findUserById(Integer.parseInt(p[1].trim())));
                Vehicle vehicle = vehicleService.findVehicle(Integer.parseInt(p[2].trim()));
                Rider firstRider = toRider(authService.findUserById(Integer.parseInt(p[3].trim())));
                int firstBookingID = Integer.parseInt(p[4].trim());
                double distance = Double.parseDouble(p[7].trim());
                Ride.statusOfRide status = Ride.statusOfRide.valueOf(p[8].trim());

                Ride ride = new Ride(rideID, driver, vehicle, firstRider, firstBookingID, p[5], p[6], distance);

                maxBookingID = Math.max(maxBookingID, firstBookingID);

                // the other bookings of this ride
                for (String bookingLine : bookingLines)
                {
                    String[] b = split(bookingLine, 6, BOOKINGS_FILE);

                    int bookingID = Integer.parseInt(b[0].trim());

                    if (Integer.parseInt(b[1].trim()) != rideID || bookingID == firstBookingID)
                    {
                        continue;
                    }

                    Rider passenger = toRider(authService.findUserById(Integer.parseInt(b[2].trim())));
                    RideBooking.StatusOfBooking saved = RideBooking.StatusOfBooking.valueOf(b[5].trim());

                    ride.addBooking(new RideBooking(bookingID, passenger, b[3], ride.getDestination(), Double.parseDouble(b[4].trim()), distance));

                    if (saved == RideBooking.StatusOfBooking.confirm || saved == RideBooking.StatusOfBooking.complete)
                    {
                        ride.approveBooking(bookingID, firstRider);
                    }
                    else if (saved == RideBooking.StatusOfBooking.cancel)
                    {
                        ride.rejectBooking(bookingID, firstRider);
                    }

                    maxBookingID = Math.max(maxBookingID, bookingID);
                }

                // bring the ride to its saved status
                if (status == Ride.statusOfRide.ongoing || status == Ride.statusOfRide.complete)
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
                nextRideID = Math.max(nextRideID, rideID + 1);
            }
            catch (UserNotFoundException | VehicleNotAvailableException | BookingException | IllegalArgumentException | IllegalStateException e)
            {
                // NumberFormatException and a wrong status name are also IllegalArgumentException
                throw new DataStorageException("bad ride in rides.txt (" + e.getMessage() + "): " + line);
            }
        }

        nextBookingID = Math.max(nextBookingID, maxBookingID + 1);
    }


    private String[] split(String line, int size, String fileName) throws DataStorageException
    {

        // -1 keeps empty parts, so a broken line is noticed
        String[] parts = line.split("\\|", -1);

        if (parts.length != size)
        {
            throw new DataStorageException("broken line in " + fileName + ": " + line);
        }

        return parts;
    }


    private Driver toDriver(User user)
    {
        if (!(user instanceof Driver))
        {
            throw new IllegalArgumentException("user " + user.getId() + " is not a driver");
        }

        return (Driver) user;
    }


    private Rider toRider(User user)
    {
        if (!(user instanceof Rider))
        {
            throw new IllegalArgumentException("user " + user.getId() + " is not a rider");
        }

        return (Rider) user;
    }


    //  small helpers

    private boolean driverIsBusy(Driver driver)
    {

        if (driver == null)
        {
            return false; // Ride's constructor will report the null driver
        }

        for (Ride ride : rideList)
        {
            boolean active = ride.getRideStatus() == Ride.statusOfRide.schedule || ride.getRideStatus() == Ride.statusOfRide.ongoing;

            if (active && ride.getDriver().getId() == driver.getId())
            {
                return true;
            }
        }

        return false;
    }


    // a passenger rode if their booking was confirmed or completed
    private boolean isRiding(RideBooking booking)
    {
        return booking.getStatus() == RideBooking.StatusOfBooking.confirm || booking.getStatus() == RideBooking.StatusOfBooking.complete;
    }


    // always rounds down, so a joining passenger always travels at least 1 km
    private double floorToOneDecimal(double value)
    {
        return Math.floor(value * 10.0) / 10.0;
    }


    private void checkNoSeparator(String... values) throws BookingException
    {

        for (String value : values)
        {
            if (value != null && value.contains("|"))
            {
                throw new BookingException("The | character is not allowed.");
            }
        }
    }
}