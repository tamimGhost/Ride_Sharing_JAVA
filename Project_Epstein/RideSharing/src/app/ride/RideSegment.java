package app.ride;

// this class is to show the sections during the start and end point
// this helps later to calculate who pays what
// ride and ridebooking class will help to know which passenger is traveling from where to where

public class RideSegment {


    private final RoutePoint startPoint;
    private final RoutePoint endPoint;
    private final double distanceKm;


                                                                            // this takes the obj that was created RoutePoint
    public RideSegment(RoutePoint startPoint, RoutePoint endPoint) {

        if (startPoint == null || endPoint == null) {

            throw new IllegalArgumentException("Start and end points cannot be null.");

        }

        this.startPoint = startPoint;
        this.endPoint = endPoint;

                                                          // calculating distance for 2 points
        this.distanceKm = startPoint.distanceTo(endPoint);  // method is from the RoutePoint that help calculating distance this is in ride package


    }



    //getters--------
    public RoutePoint getStartPoint() {
        return this.startPoint;
    }

    public RoutePoint getEndPoint() {
        return this.endPoint;

    }

    public double getDistanceKm() {

        return this.distanceKm;
    }
    //--------------




    @Override
    public String toString() {

        return startPoint.getLocationName() + " ---> " + endPoint.getLocationName() + " (" + distanceKm + " km)";
    }
}