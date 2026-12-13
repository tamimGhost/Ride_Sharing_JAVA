package app.ride;
import app.userTypes.Rider;

public class RideBooking {

    public enum StatusOfBooking{
        pending, confirm, cancel, complete
    }
    // statuses // enum is for defining fixed set of const

    private StatusOfBooking Status;

    private int BookingID;
    private Rider passenger;

    private String pick_location;
    private String drop_location;

    private double pick_Distance;
    private double drop_distance;


    public RideBooking(int BookingID, Rider passenger, String pick_location, String drop_location, double pick_Distance, double drop_distance){

        if(BookingID <=0){
            throw new IllegalArgumentException("Booking ID need to be positive");
        }

        if(passenger == null){
            throw new IllegalArgumentException("passenger cant be null");
        }



        this.pick_location = validateLocation(pick_location);
        this.drop_location = validateLocation(drop_location);


        if(pick_Distance < 0 || !Double.isFinite(pick_Distance)){
            throw new IllegalArgumentException("Invalid pick distance");
        }
        if(drop_distance <= pick_Distance || !Double.isFinite(drop_distance)){
            throw new IllegalArgumentException("Invalid Drop distance");
        }

        // after verified and all good
        this.BookingID = BookingID;
        this.passenger = passenger;
        this.pick_Distance = pick_Distance;
        this.drop_distance = drop_distance;

        this.Status = StatusOfBooking.pending; //req should be in pending


    }

    ///////////////////

    private String validateLocation(String Location){
        if(Location == null || Location.trim().isEmpty()){
            throw new IllegalArgumentException("Location cant be null or empty");
        }

        return Location.trim();
    }

    //////////////////
    // getters

    public StatusOfBooking getStatus(){
        return this.Status;
    }

    public int getBookingID(){
        return this.BookingID;
    }
    public Rider getPassenger(){
        return this.passenger;
    }

    public String get_pick_location(){
        return this.pick_location;
    }
    public String get_drop_location(){
        return this.drop_location;
    }

    public double get_pick_Distance(){
        return pick_Distance;
    }
    public double get_drop_distance(){
        return this.drop_distance;
    }
    ///////////////////////////////////

    // calculating distance of traveling
    public double getTravelDistance(){
        return (get_drop_distance() - get_pick_Distance()) ;
    }

    // when first passenger confirms
    public void confirmBooking(){
        if(Status != StatusOfBooking.pending){
            throw new IllegalStateException("to confirm status should be in pending");

        }

        this.Status = StatusOfBooking.confirm;
    }

    // when canceling
    public void cancelBooking(){
        if(Status == StatusOfBooking.cancel || Status == StatusOfBooking.complete ){
            throw new IllegalStateException("can cancel if ride is not done or not canceled");
        }

        this.Status = StatusOfBooking.cancel;
    }

    // when travel done
    public void completeBooking(){
        if(Status != StatusOfBooking.confirm){
            throw new IllegalStateException("ride can complete if passenger confirmed before");

        }

        this.Status = StatusOfBooking.complete;
    }



    @Override
    public String toString() {

        return "Booking ID: " + BookingID
                + "\nPassenger: " + getPassenger().getName()
                + "\nPickup: " + get_pick_location()
                + "\nDrop-off: " + get_drop_location()
                + "\nDistance: " + getTravelDistance() + " km"
                + "\nStatus: " + getStatus();
    }



}
