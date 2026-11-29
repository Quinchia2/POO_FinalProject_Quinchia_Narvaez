package domain;

/**
 * Represents a motorcycle vehicle in the parking system.
 * Extends the abstract Vehicle class by adding a helmet locker preference.
 */

public class Motorcycle extends Vehicle{
    private static final long serialVersionUID = 1L;

    private boolean helmetLockerRequested;

    /**
     * default constructor required for binary serialization.
     */
    public Motorcycle(){
        super();
    }

    /**
     * Parameterized constructor to initialize a Motorcycle object.
     */
    public Motorcycle(String licensePlate, String brand, String color, boolean helmetLockerRequested){
        super(licensePlate, brand, color);
        this.helmetLockerRequested = helmetLockerRequested;
    }

    //Getters and Setters

    public boolean hasHelmetLockerRequested(){
        return helmetLockerRequested;
    }

    public void setHelmetLockerRequested(boolean helmetLockerRequested){
        this.helmetLockerRequested = helmetLockerRequested;
    }
}
