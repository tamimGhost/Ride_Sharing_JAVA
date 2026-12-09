package openroad.models;

// A SuvDriver is a driver who drives an SUV, such as a Pajero.
public class SuvDriver extends Driver {
    private static final String VEHICLE_TYPE = "SUV";

    // On signup, Driver marks the driver available and starts their earnings at zero.
    public SuvDriver(String id, String name, String email, String password,
            String phoneNumber, String licensePlate) {
        super(id, name, email, password, phoneNumber, VEHICLE_TYPE, licensePlate);
    }

    // When loading a saved account, keep the driver's previous rating, earnings and availability.
    public SuvDriver(String id, String name, String email, String password,
            String phoneNumber, boolean active, String licensePlate,
            boolean available, double rating, double totalEarnings) {
        super(id, name, email, password, phoneNumber, active, VEHICLE_TYPE,
                licensePlate, available, rating, totalEarnings);
    }
}
