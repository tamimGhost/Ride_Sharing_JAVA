package openroad.models;

public class PrivateCar extends Vehicle {
    public PrivateCar(String model, int seatingCapacity) {
        // Vehicle checks these values and stores them for the inherited getters.
        super(model, seatingCapacity);
    }

    // Groups sedans and hatchbacks under the same vehicle type.
    @Override
    public String getVehicleType() {
        return "Private Car";
    }
}
