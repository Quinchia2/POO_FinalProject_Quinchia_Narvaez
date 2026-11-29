package data;

import domain.ParkingLot;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Manages binary serialization and deserialization of the ParkingLot system state
 * Handles saving and loading system data to maintain state across application exexutions
 */
public class DataPersistenceManager {

    private static final String DEFAULT_FILE_PATH = "parking_lot.dat";

    /**
     * saves the current ParkingLot instances state to the default binary file path
     */
    public boolean saveData(ParkingLot parkinglot){
        return saveData(parkinglot, DEFAULT_FILE_PATH);
    }

    /**
     * Saves the current ParkingLot instance state to a specified file path
     */
    public boolean saveData(ParkingLot parkingLot, String filePath){
        if (parkingLot == null) {
            throw new IllegalArgumentException("ParkingLot instance to save cannot be null");
        }
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be empty");
        }

        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))){
            oos.writeObject(parkingLot);
            return true;
        } catch (IOException e){
            System.out.println("Error saving binary data to " + filePath + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads the ParkingLot instance from the default binary file
     * Returns null if no previous data file exists
     */
    public ParkingLot loadData(){
        return loadData(DEFAULT_FILE_PATH);
    }

    /**
     * Loads the ParkingLot instance from a specified file path
     * Returns null if no previus data file exists or if a reading error occurs
     */
    public ParkingLot loadData(String filePath){
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be empty");
        }

        File file = new File (filePath);
        if (!file.exists()) {
            return null;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))){
            return (ParkingLot) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error reading data file from: " + filePath + ": " + e.getMessage());
            return null;
        }
    }
}