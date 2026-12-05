package openroad.models;

public class ElectricBike extends Vehicle {
    public ElectricBike(String model, int seatingCapacity) {
        // Vehicle checks these values and stores them for the inherited getters.
        super(model, seatingCapacity);
    }

    // Identifies an e-bike when the app asks for its vehicle type.
    @Override
    public String getVehicleType() {
        return "Electric Bike";
    }
}
