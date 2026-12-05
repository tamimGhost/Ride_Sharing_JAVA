package openroad.models;

public class ElectricBike extends Vehicle {
    public ElectricBike(String model, int seatingCapacity) {
        super(model, seatingCapacity);
    }

    @Override
    public String getVehicleType() {
        return "Electric Bike";
    }
}
