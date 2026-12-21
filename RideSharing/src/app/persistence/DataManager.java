package app.persistence;
//tells package the class belongs to. pacakage helps to organise.removing it app.persistance.datamanager will no longer work
import app.exceptions.DataStorageException;//custom exception

import java.io.*;//input output package
import java.util.ArrayList;

public class DataManager {//adminservice ,authservice , rideservice, vehicleservice extends to datamanager

    private File dataFolder; // all data will be stored

    public DataManager() throws DataStorageException{

        dataFolder = new File("data");//creates file path

        if(!dataFolder.exists()){    // creates data folder if not exist
            if(!dataFolder.mkdirs()){ // tries to create one but if fails then exception.new File("data") only represents a path.we nned to create physical directory
                throw new DataStorageException("data folder not created " + dataFolder.getPath());//To identify exactly which path caused the problem
            }

        }

        String[] filesNames = {"users.txt", "vehicle.txt", "rides.txt", "booking.txt"}; // file names

        for(String fileName : filesNames){
            File file = new File(dataFolder, fileName);

            try {
                if(!file.exists()){
                    file.createNewFile();
                }
            } catch (IOException e){
                throw new DataStorageException("cant create file: " + fileName);
            }
        }



    }
    //////////////

    private File getDataFile(String filename)throws DataStorageException{
        // returns file using name

        if (filename == null) {
            throw new DataStorageException("file name cannot be null");
        }

        if(!filename.equals("users.txt") && !filename.equals("vehicle.txt") &&   // allows only these fours
                !filename.equals("rides.txt") && !filename.equals("booking.txt") ){

            throw new DataStorageException("invalid file name");
        }

        return new File(dataFolder, filename);
    }

    // gives back the records in the file
    public ArrayList<String> readRecords(String fileName) throws DataStorageException{
            File file = getDataFile(fileName); // this just gets the file that we want the record of
            ArrayList<String> records = new ArrayList<>();

            try(BufferedReader reader = new BufferedReader(new FileReader(file))) {


                String line;

                while ((line = reader.readLine()) != null){
                    if(!line.trim().isEmpty()){     // reading each line at a time while not null and then skip the empty lines and add to list
                        records.add(line);
                    }
                }

            }

            catch (IOException e) {
                throw new DataStorageException("cant read file: " + fileName);
            }

            return records;

    }

    public void addRecord(String fileName, String record)throws DataStorageException{
        if(record == null || record.trim().isEmpty()){
            throw new DataStorageException("record cant be empty");
        }

        String recordID = getRecordID(record);  // gets id

        if (recordID.isEmpty()) {
            throw new DataStorageException("record id  empty.");
        }

        // checks if id already there
        String existingRecord = findRecord(fileName, recordID);

        if (existingRecord != null) {
            throw new DataStorageException(" id already exists.");
        }


        File file = getDataFile(fileName);

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))){
             // append instead of overwriting

            writer.write(record);
            writer.newLine();

        }
        catch (IOException e){
            throw new DataStorageException("cant add record: " + fileName);
        }

    }

    // save the record by overwriting with updates
    public void saveRecords(String FileName, ArrayList<String> records)throws DataStorageException{
        if(records== null){
            throw new DataStorageException("list is null");
        }

        File file = getDataFile(FileName);

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))){


            for(String record: records){

                if(record != null && !record.trim().isEmpty()){ // write record to file
                    writer.write(record);
                    writer.newLine();


                }
            }

        } catch (IOException e) {
            throw new DataStorageException("cant save record to: " + FileName);
        }

    }


    /////////////////////
    // this is like finding id
    private String getRecordID(String record) {

        // format
        // ID|other information|other information

        int separator = record.indexOf('|');

        if (separator == -1) {
            return record.trim();
        }

        return record.substring(0, separator).trim(); // id at 0 index
    }
    ///////////////////

    // returns record using id of one
    public String findRecord(String fileName, String recordID) throws DataStorageException {

        if (recordID == null || recordID.trim().isEmpty()) {
            throw new DataStorageException("Record ID cannot be empty.");
        }

        ArrayList<String> records = readRecords(fileName); // reads the records

        for (String record : records) {

            String currentID = getRecordID(record); // gets the id

            if (currentID.equals(recordID.trim())) {
                return record;
            }
        }

        return null;
    }



    // Updating a record using id
    public void updateRecord(String fileName, String recordID, String updatedRecord) throws DataStorageException {

        if (recordID == null || recordID.trim().isEmpty()) {
            throw new DataStorageException("Record ID cannot be empty.");
        }

        if (updatedRecord == null || updatedRecord.trim().isEmpty()) {
            throw new DataStorageException("Updated record cannot be empty.");
        }

        // checks for same id
        if (!getRecordID(updatedRecord).equals(recordID.trim())) {
            throw new DataStorageException("Updated record must have the same ID.");
        }

        ArrayList<String> records = readRecords(fileName);

        boolean found = false;

        // search record and replace
        for (int i = 0; i < records.size(); i++) {

            if (getRecordID(records.get(i)).equals(recordID.trim()) ) {

                records.set(i, updatedRecord);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new DataStorageException("Record not found. Cannot update.");
        }

        //  updated list
        saveRecords(fileName, records);
    }


    // delete record use id
    public void deleteRecord(String fileName, String recordID) throws DataStorageException {

        if (recordID == null || recordID.trim().isEmpty()) {
            throw new DataStorageException("Record ID cannot be empty.");
        }

        ArrayList<String> records = readRecords(fileName);

        boolean found = false;

        // search for  remove
        for (int i = 0; i < records.size(); i++) {

            if (getRecordID(records.get(i)).equals(recordID.trim())) {

                records.remove(i);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new DataStorageException("Record not found. Cannot delete.");
        }

        // remaining records
        saveRecords(fileName, records);
    }





}
