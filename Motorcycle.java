package openroad.models;

public class Motorcycle extends Vehicle {
    public Motorcycle(String model, int seatingCapacity) {
        super(model, seatingCapacity);
    }

    @Override
    public String getVehicleType() {
        return "Motorcycle";
    }
}
