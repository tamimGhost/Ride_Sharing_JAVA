package app.vehicleTypes;

public class PrivateCar extends Vehicle{

    public PrivateCar(int vehicleId, String brand, String model, String registrationNumber, int passengerCapacity,
                      double baseFare, double farePerKm, boolean available) {       // calling parent class constructor parameterized
        super(vehicleId, brand, model, registrationNumber, passengerCapacity, baseFare, farePerKm, available);
    }

    @Override        // overridden abstract method
    public String getVehicleType(){
        return "Private Car";
    }

}
