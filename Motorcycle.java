package openroad.models;

public class Motorcycle extends Vehicle {
    public Motorcycle(String model, int seatingCapacity) {
        // Vehicle checks these values and stores them for the inherited getters.
        super(model, seatingCapacity);
    }

    // Uses one motorcycle category for bikes and motorbikes.
    @Override
    public String getVehicleType() {
        return "Motorcycle";
    }
}
