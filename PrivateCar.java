package openroad.models;

public class PrivateCar extends Vehicle {
    public PrivateCar(String model, int seatingCapacity) {
        super(model, seatingCapacity);
    }

    @Override
    public String getVehicleType() {
        return "Private Car";
    }
}
