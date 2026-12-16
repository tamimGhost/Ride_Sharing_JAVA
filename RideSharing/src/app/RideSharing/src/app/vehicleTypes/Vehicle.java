package app.vehicleTypes;

import app.interfaces.FareCalculate;
import java.util.Locale;

public abstract class Vehicle implements FareCalculate {

    private final int vehicleId;
    private String brand;
    private String model;
    private String registrationNumber;
    private int passengerCapacity;
    private double baseFare;
    private double farePerKm;
    private boolean available;

    private int ownerDriverID; // added later

    public Vehicle(int vehicleId, String brand, String model, String registrationNumber, int passengerCapacity, double baseFare, double farePerKm, boolean available) {

        validateVehicleId(vehicleId);               // verifies  all
        validateBrand(brand);
        validateModel(model);
        validateRegistrationNumber(registrationNumber);
        validatePassengerCapacity(passengerCapacity);
        validateBaseFare(baseFare);
        validateFarePerKm(farePerKm);

        this.vehicleId = vehicleId;
        this.brand = brand.trim();
        this.model = model.trim();

        this.registrationNumber = registrationNumber.trim().toUpperCase(Locale.ROOT); // removes white spaces at start, end and  makes all uppercase letter
                                                                                        // different language can have different capitalization rules, we want it directly in English letters only
                                                                                      // so locale root makes sures that instead is using computers regional setting it uses neutral capitalization rules so all it stays pure English
        this.passengerCapacity = passengerCapacity;
        this.baseFare = baseFare;
        this.farePerKm = farePerKm;
        this.available = available;


    }



    private void validateVehicleId(int vehicleId) {

        if (vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle ID must be a positive number.");
        }
    }



    private void validateBrand(String brand) {

        if (brand == null || brand.isBlank()) {   // checks for null or if blank

            throw new IllegalArgumentException("Vehicle brand cannot be empty.");
        }

        String cleanBrand = brand.trim();  // removes white spaces at start, end

        for (int i = 0; i < cleanBrand.length(); i++) {

            char ch = cleanBrand.charAt(i);

            boolean isValidChar = (ch >= 'a' && ch <= 'z')  ||  (ch >= 'A' && ch <= 'Z')  ||  (ch >= '0' && ch <= '9') ||
                            ch == ' '  ||  ch == '-'  ||  ch == '&'  ||  ch == '.';

                                            // checks if it is a-z, A-Z, 0-9, space, hyphens, &, '.'
                                            // if these are not there then throw exception

            if (!isValidChar) {

                throw new IllegalArgumentException("Brand can only contain English letters, numbers, spaces, hyphens, ampersands and periods.");
            }
        }
    }



    // helper--------
    private boolean justHelper(String value) {

        for (int i = 0; i < value.length(); i++) {          // this is just an helper just thought of it why not try something
                                                            // allowing  a-z, A-Z, 0-9, space, hyphens, slash

            char ch = value.charAt(i);

            boolean isValidChar =
                    (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || (ch >= '0' && ch <= '9') ||
                            ch == ' ' || ch == '-' || ch == '/';

            if (!isValidChar) {
                return false;
            }
        }

        return true;
    }
    // helper--------




    private void validateModel(String model) {

        if (model == null || model.isBlank()) {

            throw new IllegalArgumentException("Vehicle model cannot be empty.");
        }

        String cleanModel = model.trim(); // whitespace remove

        if (!justHelper(cleanModel)) { // called just helper
            throw new IllegalArgumentException(
                    "Model can only contain English letters, numbers, spaces, hyphens and slashes."
            );
        }
    }




    private void validateRegistrationNumber(String registrationNumber) {

        if (registrationNumber == null || registrationNumber.isBlank()) {
            throw new IllegalArgumentException("Registration number cannot be empty.");
        }

        String cleanNumber = registrationNumber.trim();

        if (!justHelper(cleanNumber)) {         // called just helper
            throw new IllegalArgumentException(

                    "Registration number contains invalid characters.");
        }
    }




    private void validatePassengerCapacity(int passengerCapacity) {

        if (passengerCapacity <= 0) {  // checks if capacity > 0 this is excluding driver

            throw new IllegalArgumentException("Passenger capacity must be greater than zero.");
        }
    }




    private void validateBaseFare(double baseFare) {

        if (!Double.isFinite(baseFare) || baseFare < 0) {
                                                                // checks as it should not be 0 or negative or infinite
            throw new IllegalArgumentException("Base fare must be a valid non-negative amount.");
        }
    }



    private void validateFarePerKm(double farePerKm) {

        if (!Double.isFinite(farePerKm) || farePerKm <= 0) {
                                                            // checks as it should not be 0 or negative or infinite
            throw new IllegalArgumentException("Fare per kilometre must be a positive valid amount.");
        }
    }



    private void validateDistance(double distance) {

        if (!Double.isFinite(distance) || distance <= 0) {     // checks as it should not be 0 or negative or infinite

            throw new IllegalArgumentException("Distance must be a positive valid number.");
        }
    }




    public double calculateDistanceFare(double distance) {

        validateDistance(distance); // verify distance

        double distanceFare = distance * farePerKm;  // formula

        if (!Double.isFinite(distanceFare)) {   // should be a finite

            throw new ArithmeticException("Calculated distance fare is too large.");
        }

        return distanceFare;


    }



    @Override   // took from interface
    public double calculateFare(double distance) {  // total fare

        double totalFare = baseFare + calculateDistanceFare(distance);  // called the above method for distance verification and distance amount

        if (!Double.isFinite(totalFare)) { // need to be finite
            throw new ArithmeticException("Total fare is too large.");
        }

        return totalFare;
    }




    // getters --------------------------------

    public int getVehicleId() {
        return this.vehicleId;
    }

    public String getBrand() {
        return this.brand;
    }

    public String getModel() {
        return this.model;
    }

    public String getRegistrationNumber() {
        return this.registrationNumber;
    }

    public int getPassengerCapacity() {
        return this.passengerCapacity;
    }

    public double getBaseFare() {
        return this.baseFare;
    }

    public double getFarePerKm() {
        return this.farePerKm;
    }

    public boolean isAvailable() {
        return this.available;
    }


    // Setters --------------------------------

    public void setBrand(String brand) {

        validateBrand(brand);
        this.brand = brand.trim();
    }

    public void setModel(String model) {

        validateModel(model);
        this.model = model.trim();
    }

    public void setRegistrationNumber(String registrationNumber) {

        validateRegistrationNumber(registrationNumber); // verifying
                                                            // uses neutral capitalization rules
        this.registrationNumber = registrationNumber.trim().toUpperCase(Locale.ROOT);

    }

    public void setPassengerCapacity(int passengerCapacity) {

        validatePassengerCapacity(passengerCapacity);
        this.passengerCapacity = passengerCapacity;
    }

    public void setBaseFare(double baseFare) {

        validateBaseFare(baseFare);
        this.baseFare = baseFare;
    }

    public void setFarePerKm(double farePerKm) {

        validateFarePerKm(farePerKm);
        this.farePerKm = farePerKm;
    }

    public void setAvailable(boolean available) {

        this.available = available;
    }


   // this to let the subclass know it should have vehicle type
    public abstract String getVehicleType();

////////////// added later

public int getOwnerDriverID() {
    return ownerDriverID;
}


    public void setOwnerDriverID(int ownerDriverID) {

        if (ownerDriverID <= 0) {
            throw new IllegalArgumentException(
                    "Driver ID must be a positive number."
            );
        }

        this.ownerDriverID = ownerDriverID;
    }


/////////////

    @Override
    public String toString() {

        return getVehicleType() + " - " + brand + "  " + model + " | Registration: " + registrationNumber +
                " | Capacity: " + passengerCapacity + " | Status: " + (available ? "Available" : "Unavailable");
                                                                                                        // available if true used ternary operator
    }


}