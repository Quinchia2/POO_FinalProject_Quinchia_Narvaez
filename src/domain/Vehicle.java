package domain;

import java.io.Serializable;

/**
 * Abstract class representing a generic vehicle within the Smart Parking System-
 * Serves as the superclass for Car, Motorcycle, and ElectricVehicle.
 */

public abstract class Vehicle implements Serializable{
    private static final long serialVersionUID = 1L;

    protected String licensePlate;
    protected String brand;
    protected String color;

    /**
     * Default constructor required for binary serialization.
     */
    public Vehicle(){
    }

    /**
     * Parameterized constructor to initializa vehicle details.
     */
    public Vehicle(String licensePlate, String brand, String color){
       setLicensePlate(licensePlate);
       setBrand(brand);
       setColor(color);
    }

    // Getters and Setters

    public String getLicensePlate(){
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate){
        if (licensePlate == null || licensePlate.isBlank()) {
            throw new IllegalArgumentException("License plate cannot be empty");
        }
        this.licensePlate = licensePlate;
    }

    public String getBrand(){
        return brand;
    }

    public void setBrand(String brand){
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Vehicle brand cannot be empty");
        }
        this.brand = brand;
    }

    public String getColor(){
        return color;
    }

    public void setColor(String color){
        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("Vehicle color cannot be empty");
        }
        this.color = color;
    }
}
