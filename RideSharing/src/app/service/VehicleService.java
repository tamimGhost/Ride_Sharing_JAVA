package app.service;

import app.exceptions.DataStorageException;
import app.exceptions.VehicleNotAvailableException;
import app.persistence.DataManager;

import app.userTypes.Driver;

import app.vehicleTypes.CNG;
import app.vehicleTypes.Jeep;
import app.vehicleTypes.Microbus;
import app.vehicleTypes.Motorbike;
import app.vehicleTypes.PrivateCar;
import app.vehicleTypes.Scooty;
import app.vehicleTypes.Vehicle;
import app.userTypes.Driver;
import app.vehicleTypes.Vehicle;
import app.exceptions.DataStorageException;
import java.util.ArrayList;


// Keeps all vehicles and saves them in vehicle.txt using DataManager.
// New record format:
// ID|type|brand|model|registration|capacity|baseFare|farePerKm|ownerDriverID
//
// "available" is not saved.
// RideService sets availability again when it loads the rides.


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


    // --------------------------------------------------
    // ADDING VEHICLES
    // --------------------------------------------------

    // Driver registers their own vehicle.
    // type is "Private Car", "CNG", "Motorbike",
    // "Scooty", "Jeep" or "Microbus".

    public Vehicle addVehicle(
            Driver driver,
            String type,
            String brand,
            String model,
            String registrationNumber,
            int passengerCapacity,
            double baseFare,
            double farePerKm
    ) throws DataStorageException
    {

        if (driver == null)
        {
            throw new IllegalArgumentException(
                    "Driver cannot be empty."
            );
        }

        checkNoSeparator(type);
        checkNoSeparator(brand);
        checkNoSeparator(model);
        checkNoSeparator(registrationNumber);


        // Create the correct vehicle object.
        Vehicle vehicle = createVehicle(
                getNextVehicleId(),
                type,
                brand,
                model,
                registrationNumber,
                passengerCapacity,
                baseFare,
                farePerKm
        );


        // Assign ownership to the Driver.
        vehicle.setOwnerDriverID(driver.getId());


        // Check duplicate ID and registration number.
        checkNotDuplicate(vehicle);


        // Save first.
        // If saving fails, the vehicle is not added to memory.
        if (dataManager != null)
        {
            dataManager.addRecord(
                    VEHICLES_FILE,
                    toRecord(vehicle)
            );
        }


        vehicles.add(vehicle);

        return vehicle;
    }


    // --------------------------------------------------
    // FINDING VEHICLES
    // --------------------------------------------------

    public Vehicle findVehicle(int vehicleId) throws VehicleNotAvailableException
    {

        for (Vehicle vehicle : vehicles)
        {
            if (vehicle.getVehicleId() == vehicleId)
            {
                return vehicle;
            }
        }

        throw new VehicleNotAvailableException(
                "No vehicle found with ID " + vehicleId + "."
        );
    }


    // Returns every registered vehicle.
    public ArrayList<Vehicle> getAllVehicles()
    {
        return new ArrayList<>(vehicles);
    }


    // Returns vehicles that are not currently on a ride.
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


    // Returns every vehicle belonging to a particular Driver.
    public ArrayList<Vehicle> getVehiclesByDriver(int driverID)
    {

        if (driverID <= 0)
        {
            throw new IllegalArgumentException(
                    "Driver ID must be positive."
            );
        }

        ArrayList<Vehicle> result = new ArrayList<>();

        for (Vehicle vehicle : vehicles)
        {
            if (vehicle.getOwnerDriverID() == driverID)
            {
                result.add(vehicle);
            }
        }

        return result;
    }


    // Returns only available vehicles belonging to a particular Driver.
    // This method will be used when the Driver creates a ride.
    public ArrayList<Vehicle> getAvailableVehiclesByDriver(int driverID)
    {

        if (driverID <= 0)
        {
            throw new IllegalArgumentException(
                    "Driver ID must be positive."
            );
        }

        ArrayList<Vehicle> result = new ArrayList<>();

        for (Vehicle vehicle : vehicles)
        {
            if (vehicle.getOwnerDriverID() == driverID
                    && vehicle.isAvailable())
            {
                result.add(vehicle);
            }
        }

        return result;
    }


    // --------------------------------------------------
    // ID GENERATION
    // --------------------------------------------------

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


    // --------------------------------------------------
    // SAVING AND LOADING
    // --------------------------------------------------

    private void loadVehicles() throws DataStorageException
    {

        ArrayList<String> records =
                dataManager.readRecords(VEHICLES_FILE);


        for (String record : records)
        {

            String[] parts = record.split("\\|", -1);


            // Accept eight fields for older records
            // and nine fields for the new format.
            if (parts.length != 8 && parts.length != 9)
            {
                throw new DataStorageException(
                        "Broken line in vehicle.txt: " + record
                );
            }


            try
            {

                Vehicle vehicle = createVehicle(
                        Integer.parseInt(parts[0].trim()),
                        parts[1],
                        parts[2],
                        parts[3],
                        parts[4],
                        Integer.parseInt(parts[5].trim()),
                        Double.parseDouble(parts[6].trim()),
                        Double.parseDouble(parts[7].trim())
                );


                // Load Driver ownership if it exists.
                if (parts.length == 9)
                {

                    int ownerDriverID =
                            Integer.parseInt(parts[8].trim());

                    // Zero means an old/unassigned vehicle.
                    if (ownerDriverID < 0)
                    {
                        throw new IllegalArgumentException(
                                "Invalid Driver ID."
                        );
                    }

                    if (ownerDriverID > 0)
                    {
                        vehicle.setOwnerDriverID(ownerDriverID);
                    }
                }


                checkNotDuplicate(vehicle);

                vehicles.add(vehicle);

            }
            catch (IllegalArgumentException e)
            {

                throw new DataStorageException(
                        "Bad vehicle in vehicle.txt ("
                                + e.getMessage()
                                + "): "
                                + record
                );
            }
        }
    }


    // Converts a vehicle into a line of text for vehicle.txt.
    private String toRecord(Vehicle v)
    {

        return v.getVehicleId()
                + "|" + v.getVehicleType()
                + "|" + v.getBrand()
                + "|" + v.getModel()
                + "|" + v.getRegistrationNumber()
                + "|" + v.getPassengerCapacity()
                + "|" + v.getBaseFare()
                + "|" + v.getFarePerKm()
                + "|" + v.getOwnerDriverID();
    }


    // --------------------------------------------------
    // SMALL HELPERS
    // --------------------------------------------------

    // Makes the right type of vehicle.
    // Every new vehicle starts available.
    private Vehicle createVehicle(
            int id,
            String type,
            String brand,
            String model,
            String registration,
            int capacity,
            double baseFare,
            double farePerKm
    )
    {

        if (type == null)
        {
            throw new IllegalArgumentException(
                    "Vehicle type cannot be empty."
            );
        }


        // "Private Car" and "PrivateCar" both work.
        String t = type.trim().replace(" ", "");


        if (t.equalsIgnoreCase("PrivateCar"))
        {
            return new PrivateCar(
                    id, brand, model, registration,
                    capacity, baseFare, farePerKm, true
            );
        }

        else if (t.equalsIgnoreCase("CNG"))
        {
            return new CNG(
                    id, brand, model, registration,
                    capacity, baseFare, farePerKm, true
            );
        }

        else if (t.equalsIgnoreCase("Motorbike"))
        {
            return new Motorbike(
                    id, brand, model, registration,
                    capacity, baseFare, farePerKm, true
            );
        }

        else if (t.equalsIgnoreCase("Scooty"))
        {
            return new Scooty(
                    id, brand, model, registration,
                    capacity, baseFare, farePerKm, true
            );
        }

        else if (t.equalsIgnoreCase("Jeep"))
        {
            return new Jeep(
                    id, brand, model, registration,
                    capacity, baseFare, farePerKm, true
            );
        }

        else if (t.equalsIgnoreCase("Microbus"))
        {
            return new Microbus(
                    id, brand, model, registration,
                    capacity, baseFare, farePerKm, true
            );
        }


        throw new IllegalArgumentException(
                "Unknown vehicle type: " + type
        );
    }


    // Checks duplicate vehicle ID and registration number.
    private void checkNotDuplicate(Vehicle vehicle)
    {

        for (Vehicle v : vehicles)
        {

            if (v.getVehicleId() == vehicle.getVehicleId())
            {
                throw new IllegalArgumentException(
                        "A vehicle with this ID already exists."
                );
            }


            if (v.getRegistrationNumber().equals(
                    vehicle.getRegistrationNumber()))
            {
                throw new IllegalArgumentException(
                        "This registration number is already used."
                );
            }
        }
    }


    // | separates the values in the file,
    // so it cannot be inside a value.
    private void checkNoSeparator(String value)
    {

        if (value != null && value.contains("|"))
        {
            throw new IllegalArgumentException(
                    "The | character is not allowed."
            );
        }
    }

//////////////////////////////
///
///


            private void saveVehicleRecord(Vehicle vehicle)
                throws DataStorageException {

            if (dataManager == null) {
                return;
            }

            String record =
                    vehicle.getVehicleId() + "|" +
                            vehicle.getVehicleType() + "|" +
                            vehicle.getBrand() + "|" +
                            vehicle.getModel() + "|" +
                            vehicle.getRegistrationNumber() + "|" +
                            vehicle.getPassengerCapacity() + "|" +
                            vehicle.getBaseFare() + "|" +
                            vehicle.getFarePerKm() + "|" +
                            vehicle.getOwnerDriverID();

            String fileName = "vehicle.txt";

            String recordID = String.valueOf(vehicle.getVehicleId());

            if (dataManager.findRecord(fileName, recordID) == null) {

                dataManager.addRecord(fileName, record);

            } else {

                dataManager.updateRecord(fileName, recordID, record);
            }
        }

            public synchronized void setVehicleAvailability(
                int vehicleID,
                Driver driver,
                boolean available)
                throws DataStorageException {

            if (driver == null) {
                throw new IllegalArgumentException(
                        "Driver cannot be null."
                );
            }

            Vehicle selectedVehicle = null;

            // Find the selected vehicle
            for (Vehicle vehicle : getAllVehicles()) {

                if (vehicle.getVehicleId() == vehicleID) {
                    selectedVehicle = vehicle;
                    break;
                }
            }

            if (selectedVehicle == null) {
                throw new IllegalArgumentException(
                        "Vehicle not found."
                );
            }

            // Check vehicle ownership
            if (selectedVehicle.getOwnerDriverID() != driver.getId()) {
                throw new IllegalArgumentException(
                        "You cannot change another driver's vehicle."
                );
            }

            boolean oldAvailability = selectedVehicle.isAvailable();

            // Change availability
            selectedVehicle.setAvailable(available);

            try {

                saveVehicleRecord(selectedVehicle);

            } catch (DataStorageException e) {

                // Restore previous status if file saving fails
                selectedVehicle.setAvailable(oldAvailability);

                throw e;
            }
        }




}