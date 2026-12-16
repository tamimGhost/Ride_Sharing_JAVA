package app.service;

import app.persistance.DataManager;
import app.exceptions.DataStorageException;

import java.util.ArrayList;

// Manages administrative operations.
// File reading and writing is done by DataManager, this class only calls it.

public class AdminService
{

    // the four file names, so nobody has to type them (and make typos)
    public static final String USERS_FILE = "users.txt";
    public static final String VEHICLES_FILE = "vehicle.txt";
    public static final String RIDES_FILE = "rides.txt";
    public static final String BOOKINGS_FILE = "booking.txt";

    private DataManager dataManager;


    public AdminService(DataManager dataManager)
    {
        if (dataManager == null)
        {
            throw new IllegalArgumentException("DataManager cannot be null.");
        }

        this.dataManager = dataManager;
    }


    //  viewing records

    // all records of one file
    public ArrayList<String> viewRecords(String fileName) throws DataStorageException
    {
        return dataManager.readRecords(fileName);
    }


    public ArrayList<String> viewUsers() throws DataStorageException
    {
        return viewRecords(USERS_FILE);
    }


    public ArrayList<String> viewVehicles() throws DataStorageException
    {
        return viewRecords(VEHICLES_FILE);
    }


    public ArrayList<String> viewRides() throws DataStorageException
    {
        return viewRecords(RIDES_FILE);
    }


    public ArrayList<String> viewBookings() throws DataStorageException
    {
        return viewRecords(BOOKINGS_FILE);
    }


    // how many records a file has
    public int countRecords(String fileName) throws DataStorageException
    {
        return viewRecords(fileName).size();
    }


    //  searching

    // returns the record, or null if there is no record with that ID
    public String findRecord(String fileName, String recordID) throws DataStorageException
    {
        return dataManager.findRecord(fileName, recordID);
    }


    public boolean recordExists(String fileName, String recordID) throws DataStorageException
    {
        return findRecord(fileName, recordID) != null;
    }


    //  changing records

    public void addRecord(String fileName, String record) throws DataStorageException
    {
        dataManager.addRecord(fileName, record);
    }


    public void updateRecord(String fileName, String recordID, String updatedRecord) throws DataStorageException
    {
        dataManager.updateRecord(fileName, recordID, updatedRecord);
    }


    public void deleteRecord(String fileName, String recordID) throws DataStorageException
    {
        dataManager.deleteRecord(fileName, recordID);
    }
}
