package openroad.models;

public class Microbus extends Vehicle {
    public Microbus(String model, int seatingCapacity) {
        // Vehicle checks these values and stores them for the inherited getters.
        super(model, seatingCapacity);
    }

    // Groups models such as the Noah and HiAce under the microbus category.
    @Override
    public String getVehicleType() {
        return "Microbus";
    }
}
