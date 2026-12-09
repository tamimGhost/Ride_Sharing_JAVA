package openroad.models;

// A BatteryRunThreeWheelerDriver is a driver who drives a battery-powered three-wheeler, such as an easy bike or tomtom.
public class BatteryRunThreeWheelerDriver extends Driver {
    private static final String VEHICLE_TYPE = "Battery-run Three-Wheeler";

    // On signup, Driver marks the driver available and starts their earnings at zero.
    public BatteryRunThreeWheelerDriver(String id, String name, String email, String password,
            String phoneNumber, String licensePlate) {
        super(id, name, email, password, phoneNumber, VEHICLE_TYPE, licensePlate);
    }

    // When loading a saved account, keep the driver's previous rating, earnings and availability.
    public BatteryRunThreeWheelerDriver(String id, String name, String email, String password,
            String phoneNumber, boolean active, String licensePlate,
            boolean available, double rating, double totalEarnings) {
        super(id, name, email, password, phoneNumber, active, VEHICLE_TYPE,
                licensePlate, available, rating, totalEarnings);
    }
}
