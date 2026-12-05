package openroad.models;

public class BatteryRunThreeWheeler extends Vehicle {
    public BatteryRunThreeWheeler(String model, int seatingCapacity) {
        // Vehicle checks these values and stores them for the inherited getters.
        super(model, seatingCapacity);
    }

    // Groups battery-powered autos, easy bikes, and tomtoms together.
    @Override
    public String getVehicleType() {
        return "Battery-run Three-Wheeler";
    }
}
