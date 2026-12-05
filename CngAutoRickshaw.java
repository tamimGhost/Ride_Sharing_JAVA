package openroad.models;

public class CngAutoRickshaw extends Vehicle {
    public CngAutoRickshaw(String model, int seatingCapacity) {
        super(model, seatingCapacity);
    }

    @Override
    public String getVehicleType() {
        return "CNG Auto-Rickshaw";
    }
}
