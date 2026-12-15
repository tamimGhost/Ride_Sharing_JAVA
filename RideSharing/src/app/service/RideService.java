package app.service;

import app.ride.Ride;
import app.ride.RideBooking;
import app.userTypes.Driver;
import app.userTypes.Rider;
import app.vehicleTypes.Vehicle;

import app.exceptions.VehicleNotAvailableException;
import app.exceptions.BookingException;
import app.exceptions.RideNotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

// Manages all rides in the application.

public class RideService 
{

    // a passenger travels at least this far 
    private static final double MIN_TRIP_KM = 1.0;

   
    private ArrayList<Ride> rideList;

    // gives unique IDs to rides and bookings
    private int nextRideID;
    private int nextBookingID;

    // makes the simulated pickup distance
    private Random random;


    public RideService()
    {
        rideList = new ArrayList<>();

        nextRideID = 1;
        nextBookingID = 1;

        random = new Random();
    }


    //  creating a ride

    // driver and first passenger create a ride
    public Ride createRide(Driver driver, Vehicle vehicle, Rider firstRider, String startLocation, String destination, double totalDistance)
                                        throws VehicleNotAvailableException, BookingException {


        ///////////// min 1 km it is kind of vague but lets keep it just added this check so it says ride should be at least 1 km
        if (!Double.isFinite(totalDistance) || totalDistance < MIN_TRIP_KM) {
            throw new BookingException("Total ride distance must be at least 1 km.");
        }
        ///////////
        // a driver cannot have two active rides at once
        if (driverIsBusy(driver))
        {
            throw new BookingException("driver already has an active ride");
        }

        try
        {
            Ride ride = new Ride(nextRideID, driver, vehicle, firstRider, nextBookingID, startLocation, destination, totalDistance);

            // IDs go up only when the ride was created successfully
            nextRideID++;
            nextBookingID++;

            rideList.add(ride);
            return ride;
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            throw new BookingException(e.getMessage());
        }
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
    public RideBooking requestToJoinRide(int rideID, Rider passenger, String pickLocation) throws RideNotFoundException, BookingException
    {

        Ride ride = findRide(rideID);

        double pickDistance = generatePickDistance(ride.getTotalDistance());

        try
        {
            // drop-off is copied from the ride, because Ride checks it must be exactly the same
            RideBooking booking = new RideBooking(nextBookingID, passenger, pickLocation, ride.getDestination(), pickDistance, ride.getTotalDistance());

            // checks status, route, driver, duplicates and seats
            ride.addBooking(booking);

            nextBookingID++;
            return booking;
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            throw new BookingException(e.getMessage());
        }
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

        return roundToOneDecimal(pickDistance);
    }


    //  approve / reject

    public void approveBooking(int rideID, int bookingID, Rider approver) throws RideNotFoundException, BookingException
    {
        Ride ride = findRide(rideID);
        ride.approveBooking(bookingID, approver);
    }


    public void rejectBooking(int rideID, int bookingID, Rider approver) throws RideNotFoundException, BookingException
    {
        Ride ride = findRide(rideID);
        ride.rejectBooking(bookingID, approver);
    }


    //  start / complete / cancel

    public void startRide(int rideID) throws RideNotFoundException, BookingException
    {
        Ride ride = findRide(rideID);
        ride.startRide();
    }


    public void completeRide(int rideID) throws RideNotFoundException, BookingException
    {
        Ride ride = findRide(rideID);
        ride.completeRide();
    }


    public void cancelRide(int rideID) throws RideNotFoundException, BookingException
    {
        Ride ride = findRide(rideID);
        ride.cancelRide();
    }


    //  fare

    // Fare for one passenger:
    //  - the base fare is split equally between everyone who rode
    //  - the route is cut at every pickup point; each part's cost is split between the passengers in the car
    // Example: A rides 0-10 km, B joins at 4 km. From 0 to 4 A pays alone, from 4 to 10 they share.
    public double calculateFare(int rideID, int bookingID) throws RideNotFoundException, BookingException
    {

        Ride ride = findRide(rideID);

       ////////// checks if the ride is schedule if schedule it stops the ride should start not schedule
        if (ride.getRideStatus() == Ride.statusOfRide.schedule) {
            throw new BookingException("Fare can only be calculated after the ride starts.");
        }
        ////////////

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
//////////////////
            double partCost = vehicle.calculateDistanceFare(to - from); // we have built-in method in vehicle
            fare += partCost / onBoard;
        }
/////////////////
        return Math.round(fare * 100.0) / 100.0;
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


    private double roundToOneDecimal(double value)
    {
        ///////////////
        return Math.floor(value * 10.0) / 10.0; // round to floor as floor will always at least 1 km travel
    //////////////////////
    }
}