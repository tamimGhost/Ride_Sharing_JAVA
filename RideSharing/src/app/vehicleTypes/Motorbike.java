package app.vehicleTypes;

public class Motorbike extends Vehicle{
    public  Motorbike(int vehicleId, String brand, String model, String registrationNumber, int passengerCapacity,
                     double baseFare, double farePerKm, boolean available) {       // calling parent class constructor parameterized
        super(vehicleId, brand, model, registrationNumber, passengerCapacity, baseFare, farePerKm, available);
    }

    @Override
    public String getVehicleType(){
        return "Motorbike";
    }
}
