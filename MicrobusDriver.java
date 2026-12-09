package openroad.models;

// A MicrobusDriver is a driver who drives a microbus, such as a Noah or HiAce.
public class MicrobusDriver extends Driver {
    private static final String VEHICLE_TYPE = "Microbus";

    // On signup, Driver marks the driver available and starts their earnings at zero.
    public MicrobusDriver(String id, String name, String email, String password,
            String phoneNumber, String licensePlate) {
        super(id, name, email, password, phoneNumber, VEHICLE_TYPE, licensePlate);
    }

    // When loading a saved account, keep the driver's previous rating, earnings and availability.
    public MicrobusDriver(String id, String name, String email, String password,
            String phoneNumber, boolean active, String licensePlate,
            boolean available, double rating, double totalEarnings) {
        super(id, name, email, password, phoneNumber, active, VEHICLE_TYPE,
                licensePlate, available, rating, totalEarnings);
    }
}
