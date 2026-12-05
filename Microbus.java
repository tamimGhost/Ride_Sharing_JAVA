package openroad.models;

public class Microbus extends Vehicle {
    public Microbus(String model, int seatingCapacity) {
        super(model, seatingCapacity);
    }

    @Override
    public String getVehicleType() {
        return "Microbus";
    }
}
