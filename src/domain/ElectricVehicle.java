package domain;

/**
 * Represents an electric car vehicle in the parking system.
 * Extends the Car class by adding charging requirement preferences.
 */

public class ElectricVehicle extends Car {
    private static final long serialVersionUID = 1L;

    private boolean requiresCharging;

    /**
     * Default constructor required for binary serialization.
     */
    public ElectricVehicle(){
        super();
    }

    /**
     * Parameterized constructor to initialize an ElectricVehicle object.
     */
    public ElectricVehicle(String licensePlate, String brand, String color, int doorsQuantity, boolean requiresCharging){
        super(licensePlate, brand, color, doorsQuantity);
        this.requiresCharging = requiresCharging;
    }

    //Getters and setters

    public boolean requiresCharging(){
        return requiresCharging;
    }

    public void setRequiresCharging(boolean requiresCharging){
        this.requiresCharging = requiresCharging;
    }
}
