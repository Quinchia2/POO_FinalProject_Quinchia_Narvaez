package domain;

/**
 * Represents a standard car vehicle in the parking system.
 * Extends the abstract Vehicle class by adding specific atributes like doors quantity.
 */

public class Car extends Vehicle {
    private static final long serialVersionUID = 1L;

    private int doorsQuantity;

    /**
     * Default constructor required for binary serialization.
     */
    public Car(){
        super();
    }

    /**
     * Parameterized constructor to initialize a Car object.
     */
    public Car(String licensePlate, String brand, String color, int doorsQuantity){
        super(licensePlate, brand, color);
        setDoorsQuantity(doorsQuantity);
    }

    // Getters and setters

    public int getDoorsQuantity(){
        return doorsQuantity;
    }

    public void setDoorsQuantity(int doorsQuantity){
        if (doorsQuantity <= 0) {
            throw new IllegalArgumentException("Doors quantity must be greater than zero");
        }
        this.doorsQuantity = doorsQuantity;
    }
}
