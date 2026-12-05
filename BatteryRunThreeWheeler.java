package openroad.models;

public class BatteryRunThreeWheeler extends Vehicle {
    public BatteryRunThreeWheeler(String model, int seatingCapacity) {
        super(model, seatingCapacity);
    }

    @Override
    public String getVehicleType() {
        return "Battery-run Three-Wheeler";
    }
}
