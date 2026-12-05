package openroad.models;

public class Suv extends Vehicle {
    public Suv(String model, int seatingCapacity) {
        super(model, seatingCapacity);
    }

    @Override
    public String getVehicleType() {
        return "SUV";
    }
}
