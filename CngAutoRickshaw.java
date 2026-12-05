package openroad.models;

public class CngAutoRickshaw extends Vehicle {
    public CngAutoRickshaw(String model, int seatingCapacity) {
        // Vehicle checks these values and stores them for the inherited getters.
        super(model, seatingCapacity);
    }

    // Identifies a CNG-powered auto-rickshaw in the vehicle list.
    @Override
    public String getVehicleType() {
        return "CNG Auto-Rickshaw";
    }
}
