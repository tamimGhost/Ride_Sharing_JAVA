package app.ride;

// this comment is my understanding of my idea for what I am about to do also updating as I get idea

// this class will help to calculate the share for each the passenger traveling from a certain distance to a certain distance
// the idea is that if a passenger books from x to z then in between a point y gets in
// then the another point w between y and z as well also there could be another person in point p
// on the way to z from x/y or between x and y starting
// as p is between so p to w is longer than y to w is never possible and it is never a real scenario
// for all the fare will be calculated
// ======
//no I mean suppose in Dhaka I choose from block f to AIUB the app auto detects
// it but here as I am not auto detecting im using random in math so I get a distance
// but I specify both start end point and others may join on the way
//=======
//



public class RoutePoint {

    // final as the location should not change for this obj
    private final String locationName;
    private final double distanceFromStartKm;



    public RoutePoint(String locationName, double distanceFromStartKm) {

        this.locationName = validateLocationName(locationName);

        this.distanceFromStartKm = validateDistance(distanceFromStartKm);
                                                                            // verifying and initializing


    }


    // Validators------------
    private String validateLocationName(String locationName) {

        if (locationName == null || locationName.trim().isEmpty()) {
                                                                        // checks for empty or null
            throw new IllegalArgumentException("Location name cannot be empty.");
        }

        return locationName.trim(); // removes white space

    }




    private double validateDistance(double distance) {

        if (!Double.isFinite(distance) || distance < 0) {
                                                                    // checks if it is finite or not and if negative
            throw new IllegalArgumentException("Distance must be a valid non-negative number.");
        }

        return distance;

    }
    // --------------------



    //getters----------
    public String getLocationName() {
        return this.locationName;
    }

    public double getDistanceFromStartKm() {
        return distanceFromStartKm;
    }
    //-------------



    // important method as this will help to calculate 2 points
    public double distanceTo(RoutePoint nextPoint) {                // this called in RouteSegment

                                    // this method takes another obj that is routePoint(location, distance)
        if (nextPoint == null) {

            throw new IllegalArgumentException("Next route point cannot be null.");
        }

        if (nextPoint.distanceFromStartKm <= this.distanceFromStartKm) {

            throw new IllegalArgumentException("The destination must be after the pickup point.");
        }

        return (nextPoint.distanceFromStartKm - this.distanceFromStartKm) ;
    }



    @Override
    public String toString() {

        return locationName +
                " (" + distanceFromStartKm + " km)";
    }
}