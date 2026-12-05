package openroad.models;

public class Suv extends Vehicle {
    public Suv(String model, int seatingCapacity) {
        // Vehicle checks these values and stores them for the inherited getters.
        super(model, seatingCapacity);
    }

    // Groups vehicles such as a Jeep or Pajero under the SUV category.
    @Override
    public String getVehicleType() {
        return "SUV";
    }
}
