package openroad.models;

public class Scooter extends Vehicle {
    public Scooter(String model, int seatingCapacity) {
        super(model, seatingCapacity);
    }

    @Override
    public String getVehicleType() {
        return "Scooter";
    }
}
