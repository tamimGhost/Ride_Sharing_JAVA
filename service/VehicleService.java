
package app.service;




import app.exceptions.DataStorageException;
import app.exceptions.VehicleNotAvailableException;
import app.persistance.DataManager;
import app.vehicleTypes.CNG;
import app.vehicleTypes.Jeep;
import app.vehicleTypes.Microbus;
import app.vehicleTypes.Motorbike;
import app.vehicleTypes.PrivateCar;
import app.vehicleTypes.Scooty;
import app.vehicleTypes.Vehicle;

import java.util.ArrayList;

// Keeps all vehicles and saves them in vehicle.txt using DataManager.
// One line in vehicle.txt:  ID|type|brand|model|registration|capacity|baseFare|farePerKm
// "available" is not saved: RideService sets it again when it loads the rides.

public class VehicleService
{

    public static final String VEHICLES_FILE = "vehicle.txt";

    private final ArrayList<Vehicle> vehicles;

    // null means "don't save" (only memory)
    private DataManager dataManager;


    // memory only, nothing is saved
    public VehicleService()
    {
        this.vehicles = new ArrayList<>();
        this.dataManager = null;
    }


    // saves to vehicle.txt and loads the vehicles already saved there
    public VehicleService(DataManager dataManager) throws DataStorageException
    {
        if (dataManager == null)
        {
            throw new IllegalArgumentException("DataManager cannot be null.");
        }

        this.vehicles = new ArrayList<>();
        this.dataManager = dataManager;

        loadVehicles();
    }


    //  adding

    // type is "Private Car", "CNG", "Motorbike", "Scooty", "Jeep" or "Microbus"
    public Vehicle addVehicle(String type, String brand, String model, String registrationNumber, int passengerCapacity, double baseFare, double farePerKm) throws DataStorageException
    {

        checkNoSeparator(type, brand, model, registrationNumber);

        // the Vehicle constructor checks every value
        Vehicle vehicle = createVehicle(getNextVehicleId(), type, brand, model, registrationNumber, passengerCapacity, baseFare, farePerKm);

        checkNotDuplicate(vehicle);

        // save first: if saving fails, the vehicle is not added
        if (dataManager != null)
        {
            dataManager.addRecord(VEHICLES_FILE, toRecord(vehicle));
        }

        vehicles.add(vehicle);
        return vehicle;
    }


    //  finding

    public Vehicle findVehicle(int vehicleId) throws VehicleNotAvailableException
    {

        for (Vehicle vehicle : vehicles)
        {
            if (vehicle.getVehicleId() == vehicleId)
            {
                return vehicle;
            }
        }

        throw new VehicleNotAvailableException("No vehicle found with ID " + vehicleId + ".");
    }


    public ArrayList<Vehicle> getAllVehicles()
    {
        return new ArrayList<>(vehicles);
    }


    // vehicles that are not on a ride right now
    public ArrayList<Vehicle> getAvailableVehicles()
    {

        ArrayList<Vehicle> result = new ArrayList<>();

        for (Vehicle vehicle : vehicles)
        {
            if (vehicle.isAvailable())
            {
                result.add(vehicle);
            }
        }

        return result;
    }


    public int getNextVehicleId()
    {

        int maxId = 0;

        for (Vehicle vehicle : vehicles)
        {
            if (vehicle.getVehicleId() > maxId)
            {
                maxId = vehicle.getVehicleId();
            }
        }

        return maxId + 1;
    }


    //  saving and loading

    private void loadVehicles() throws DataStorageException
    {

        ArrayList<String> records = dataManager.readRecords(VEHICLES_FILE);

        for (String record : records)
        {
            String[] parts = record.split("\\|", -1);

            if (parts.length != 8)
            {
                throw new DataStorageException("broken line in vehicle.txt: " + record);
            }

            try
            {
                Vehicle vehicle = createVehicle(Integer.parseInt(parts[0].trim()), parts[1], parts[2], parts[3], parts[4],
                        Integer.parseInt(parts[5].trim()), Double.parseDouble(parts[6].trim()), Double.parseDouble(parts[7].trim()));

                checkNotDuplicate(vehicle);
                vehicles.add(vehicle);
            }
            catch (IllegalArgumentException e)
            {
                throw new DataStorageException("bad vehicle in vehicle.txt (" + e.getMessage() + "): " + record);
            }
        }
    }


    private String toRecord(Vehicle v)
    {
        return v.getVehicleId() + "|" + v.getVehicleType() + "|" + v.getBrand() + "|" + v.getModel() + "|" + v.getRegistrationNumber()
                + "|" + v.getPassengerCapacity() + "|" + v.getBaseFare() + "|" + v.getFarePerKm();
    }


    //  small helpers

    // makes the right type of vehicle; every vehicle starts available
    private Vehicle createVehicle(int id, String type, String brand, String model, String registration, int capacity, double baseFare, double farePerKm)
    {

        if (type == null)
        {
            throw new IllegalArgumentException("Vehicle type cannot be empty.");
        }

        // "Private Car" and "PrivateCar" both work
        String t = type.trim().replace(" ", "");

        if (t.equalsIgnoreCase("PrivateCar"))
        {
            return new PrivateCar(id, brand, model, registration, capacity, baseFare, farePerKm, true);
        }
        else if (t.equalsIgnoreCase("CNG"))
        {
            return new CNG(id, brand, model, registration, capacity, baseFare, farePerKm, true);
        }
        else if (t.equalsIgnoreCase("Motorbike"))
        {
            return new Motorbike(id, brand, model, registration, capacity, baseFare, farePerKm, true);
        }
        else if (t.equalsIgnoreCase("Scooty"))
        {
            return new Scooty(id, brand, model, registration, capacity, baseFare, farePerKm, true);
        }
        else if (t.equalsIgnoreCase("Jeep"))
        {
            return new Jeep(id, brand, model, registration, capacity, baseFare, farePerKm, true);
        }
        else if (t.equalsIgnoreCase("Microbus"))
        {
            return new Microbus(id, brand, model, registration, capacity, baseFare, farePerKm, true);
        }

        throw new IllegalArgumentException("Unknown vehicle type: " + type);
    }


    private void checkNotDuplicate(Vehicle vehicle)
    {

        for (Vehicle v : vehicles)
        {
            if (v.getVehicleId() == vehicle.getVehicleId())
            {
                throw new IllegalArgumentException("A vehicle with this ID already exists.");
            }

            if (v.getRegistrationNumber().equals(vehicle.getRegistrationNumber()))
            {
                throw new IllegalArgumentException("This registration number is already used.");
            }
        }
    }


    private void checkNoSeparator(String... values)
    {

        for (String value : values)
        {
            if (value != null && value.contains("|"))
            {
                throw new IllegalArgumentException("The | character is not allowed.");
            }
        }
    }
}