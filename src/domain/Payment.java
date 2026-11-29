package domain;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a payment transaction completed for a parking ticket
 * Stores transaction identification, total amount, timestamp, and payment method used.
 */
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String paymentId;
    private double amount;
    private LocalDateTime paymentDate;
    private String paymentMethod;

    /**
     * Default constructor required for binary serialization
     */
    public Payment(){
    }

    /**
     * Parameterized constructor to initialize a Payment transaction
     */
    public Payment(String paymentId, double amount, LocalDateTime paymentDate, String paymentMethod){
        setPaymentId(paymentId);
        setAmount(amount);
        setPaymentDate(paymentDate);
        setPaymentMethod(paymentMethod);
    }

    //Getters and setters

    public String getPaymentId(){
        return paymentId;
    }

    public void setPaymentId(String paymentId){
        if (paymentId == null || paymentId.isBlank()) {
            throw new IllegalArgumentException("Payment id cannot be empty");
        }
        this.paymentId = paymentId;
    }

    public double getAmount(){
        return  amount;
    }

    public void setAmount(double amount){
        if (amount < 0) {
            throw new IllegalArgumentException("Payment amount cannot be negative");
        }
        this.amount = amount;
    }

    public LocalDateTime getPaymentDate(){
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate){
        if (paymentDate == null) {
            throw new IllegalArgumentException("Payment date cannot be null");
        }
        this.paymentDate = paymentDate;
    }

    public String getPaymentMethod(){
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod){
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Payment method cannot be empty");
        }
        this.paymentMethod = paymentMethod;
    }
}
