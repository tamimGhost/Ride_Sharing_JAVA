package openroad.models;

public class Scooter extends Vehicle {
    public Scooter(String model, int seatingCapacity) {
        // Vehicle checks these values and stores them for the inherited getters.
        super(model, seatingCapacity);
    }

    // Uses the scooter category for a scooty.
    @Override
    public String getVehicleType() {
        return "Scooter";
    }
}
