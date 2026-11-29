package domain;

import java.io.Serializable;

/**
 * Represents a customer associated with vehicle parking operations
 * Stores customer identification, full name, and contact details.
 */
public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private String customerId;
    private String name;
    private String email;

    /**
     * Default constructor required for binary serialization
     */
    public Customer(){
    }

    /**
     * Parameterized constructor to initialize a Customer object.
     */
    public Customer(String customerId, String name, String email){
        setCustomerId(customerId);
        setName(name);
        setEmail(email);
    }

    //Getters and setters

    public String getCustomerId(){
        return customerId;
    }
    
    public void setCustomerId(String customerId){
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer id cannot be empty");
        }
        this.customerId = customerId;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        this.name = name;
    }

    public String getEmail(){
        return email;
    }

    public void setEmail(String email){
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Customer email cannot be empty");
        }
        this.email = email;
    }
}
