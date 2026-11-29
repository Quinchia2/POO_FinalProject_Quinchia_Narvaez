package domain;

import  java.io.Serializable;

/**
 * Represents a physical parking spot within the facility.
 * Tracks spot availability, spot type, and special dimension characteristics.
 */

public class ParkingSpot implements Serializable {
    private static final long serialVersionUID = 1L;

    private String spotId;
    private String spotType;
    private boolean occupied;
    private boolean isWide;

    /**
     * Default constructor required for binary serialization.
     */
    public ParkingSpot(){
    }

    /**
     * Parameterized constructor to initialize a ParkingSpot object.
     */
    public ParkingSpot(String spotId, String spotType, boolean isWide){
        setSpotId(spotId);
        setSpotType(spotType);
        this.isWide = isWide;
        this.occupied = false; // Spots start as free by default
    }

    // Getters and setters

    public String getSpotId(){
        return spotId;
    }

    public void setSpotId(String spotId){
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("Spot id cannot be empty");
        }
        this.spotId = spotId;
    }

    public String getSpotType(){
        return spotType;
    }

    public void setSpotType(String spotType){
        if (spotType == null || spotType.isBlank()) {
            throw new IllegalArgumentException("Spot type cannot be empty");
        }
        this.spotType = spotType;
    }

    public boolean isOccupied(){
        return occupied;
    }

    public void setOccupied(boolean occupied){
        this.occupied = occupied;
    }

    public boolean isWide(){
        return isWide;
    }

    public void setWide(boolean isWide){
        this.isWide = isWide;
    }
}
