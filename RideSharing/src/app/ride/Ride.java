package app.ride;

import app.userTypes.Driver;
import app.userTypes.Rider;

import app.vehicleTypes.Vehicle;

import app.exceptions.VehicleNotAvailableException;
import app.exceptions.BookingException;

import java.util.ArrayList;

public class Ride {

    public enum statusOfRide{
        schedule, ongoing, complete,cancel
    }

    private int RideID;
    private Driver driver;
    private Vehicle vehicle;
    private Rider firstRider;

    private String start_location;
    private String destination;
    private double totalDistance;

    private ArrayList<RideBooking> bookingList;
    private statusOfRide rideStatus;



    public Ride(int RideID, Driver driver, Vehicle vehicle, Rider firstRider, int firstBookingID, String start_location, String destination, double totalDistance) throws VehicleNotAvailableException{

        if (RideID <= 0) {
            throw new IllegalArgumentException("ride id need to be positive.");
        }

        if(driver == null || vehicle == null || firstRider == null){
            throw new IllegalArgumentException("Driver, vehicle or rider is null not valid");
        }

        // driver is not passenger
        if(firstRider.getId() == driver.getId()) {
            throw new IllegalArgumentException("driver should not be passenger");

        }

        if(!vehicle.isAvailable()){
            throw new VehicleNotAvailableException("vehicle not available");
        }


        if (totalDistance <= 0 || !Double.isFinite(totalDistance)) {
            throw new IllegalArgumentException("total distance not valid");
        }


        this.start_location = validateLocation(start_location);
        this.destination = validateLocation(destination);

        this.RideID = RideID;
        this.driver = driver;
        this.vehicle = vehicle;
        this.firstRider = firstRider;
        this.totalDistance = totalDistance;

        this.bookingList = new ArrayList<>(); // empty inititally
        this.rideStatus = statusOfRide.schedule;


        RideBooking firstBooking = new RideBooking(firstBookingID, firstRider, this.start_location, this.destination, 0, totalDistance);
        // creating first rider who confirm the ride auto and vehicle is also not available
        //all in arraylist
        firstBooking.confirmBooking();

        bookingList.add(firstBooking);

        vehicle.setAvailable(false);




    }


    //////////////

    private String validateLocation(String location){

        if(location == null|| location.trim().isEmpty()){
            throw new IllegalArgumentException("location empty");
        }

        return location.trim();
    }

    //////////////
    // getters

    public int getRideID() {return this.RideID;}

    public Driver getDriver() {return this.driver;}
    public Vehicle getVehicle() {return this.vehicle;}
    public Rider getFirstRider() {return this.firstRider;}

    public String get_start_location() {return this.start_location;}
    public String getDestination() {return this.destination;}
    public double getTotalDistance() {return this.totalDistance;}

    public statusOfRide getRideStatus() {return this.rideStatus;}

    public ArrayList<RideBooking> getBookingList() {
        return new ArrayList<>(bookingList);
    }       // booking list is returned but in a totally new list

    //////////////


    // adding another booking in this ride
    public void addBooking(RideBooking anotherBooking) throws BookingException{
        // ride status
        if(getRideStatus() != statusOfRide.schedule){
            throw new BookingException("must be a scheduled ride to add another");
        }

        if(anotherBooking == null){
            throw new BookingException("cant be null booking");

        }

        // booking status
        if(anotherBooking.getStatus() != RideBooking.StatusOfBooking.pending){
            throw new BookingException("to book it should be pending");
        }

        //////
        if(anotherBooking.get_drop_distance() != totalDistance||
                !anotherBooking.get_drop_location().equalsIgnoreCase(destination)  ){
            throw new BookingException("all must travel to same destination");
        }
        //////


        if(anotherBooking.get_pick_Distance() < 0 || anotherBooking.get_drop_distance() > totalDistance){
            throw new BookingException("journey cant be outside of original way");
        }
        if(anotherBooking.getPassenger().getId()== driver.getId()){
            throw new BookingException("driver cant join as a passenger");
        }

        for(RideBooking existingBooking : bookingList){
            if(anotherBooking.getBookingID() == existingBooking.getBookingID() ){
                throw new BookingException("Duplicate booking");
            }
            if(anotherBooking.getPassenger().getId() == existingBooking.getPassenger().getId()){
                throw new BookingException("same passenger");
            }



        }


         if(!riderCapacity()){
             throw new BookingException("no space for new rider");
         }



        // verified so added to list
        bookingList.add(anotherBooking);


    }



    ////////////////////////////
    // checking capacity
    private boolean riderCapacity(){
        int riderCount = 0;
        for(RideBooking existBooking : bookingList){
            if(  existBooking.getStatus() == RideBooking.StatusOfBooking.confirm || existBooking.getStatus() == RideBooking.StatusOfBooking.pending){
                riderCount++;
            }
        }

        return  riderCount< vehicle.getPassengerCapacity();
    }

    ////////////////////////////
    // first passenger checker
    private void checkRideCreator(Rider approver) throws BookingException{
        if(approver == null || approver.getId() != getFirstRider().getId() ){
            throw new BookingException("ride creator can approve");
        }
    }

    private RideBooking findBooking(int BookingID) throws BookingException{

        for(RideBooking booking: bookingList){
            if(booking.getBookingID() == BookingID){
                return booking;
            }
        }
        throw new BookingException("no booking found");
    }

    //approve
    public void approveBooking(int BookingID, Rider approver)throws BookingException{
        checkRideCreator(approver);

        if(rideStatus!= statusOfRide.schedule){
            throw new BookingException("cant approve booking");
        }

        RideBooking booking = findBooking(BookingID); // finds booking

        if(booking.getPassenger().getId() == firstRider.getId()){
            throw new BookingException("first person is already confirmed");
        }
        if(booking.getStatus() != RideBooking.StatusOfBooking.pending){
            throw new BookingException("only pending can approved");
        }

        booking.confirmBooking();


    }

    //reject

    public void rejectBooking(int BookingID, Rider approver)throws BookingException{
        checkRideCreator(approver);

        if(rideStatus!= statusOfRide.schedule){
            throw new BookingException("cant reject booking");
        }

        RideBooking booking = findBooking(BookingID); // finds booking

        if(booking.getPassenger().getId() == firstRider.getId()){
            throw new BookingException("first person cant reject");
        }
        if(booking.getStatus() != RideBooking.StatusOfBooking.pending){
            throw new BookingException("only pending can reject");
        }

        booking.cancelBooking();


    }

    public void startRide() throws BookingException{
        if(rideStatus!= statusOfRide.schedule){
            throw new BookingException("cant start as not schedule");
        }

        for(RideBooking booking: bookingList){
            if(booking.getStatus() == RideBooking.StatusOfBooking.pending){
                throw new BookingException("Cant start while pending");
            }
        }

        rideStatus = statusOfRide.ongoing;
    }

    public void completeRide() throws BookingException{
        if(rideStatus!= statusOfRide.ongoing){
            throw new BookingException("cant complete if not ongoing");
        }

        for(RideBooking booking: bookingList){
            if(booking.getStatus() == RideBooking.StatusOfBooking.confirm){ // confirmed can be completed
                booking.completeBooking();
            }
        }

        rideStatus = statusOfRide.complete;
        vehicle.setAvailable(true);
    }

    ///////
    // cancel ride before start
    public void cancelRide() throws BookingException{
        if(rideStatus!= statusOfRide.schedule){
            throw new BookingException("cant cancel now");
        }

        for(RideBooking booking: bookingList){
            if(booking.getStatus() == RideBooking.StatusOfBooking.pending  ||   booking.getStatus() == RideBooking.StatusOfBooking.confirm){
                booking.cancelBooking();
            }
        }

        rideStatus = statusOfRide.cancel;
        vehicle.setAvailable(true);
    }




    /////////////
    @Override
    public String toString() {

        return "Ride ID: " + getRideID()
                + "\nDriver: " + getDriver().getName()
                + "\nVehicle: " + getVehicle().getVehicleType()
                + "\nStart: " + get_start_location()
                + "\nDestination: " + getDestination()
                + "\nTotal Distance: " + getTotalDistance() + " km"
                + "\nTotal Bookings: " + bookingList.size()
                + "\nRide Status: " + getRideStatus();

    }


// ride java is to manage one ride and ride service is to manage all the services in the app



}
