package domain;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Represents a parking ticket issued upon vehicle entry
 * Tracks vehicle, asigned spot, customer, timestamps, status, fee calculation, and payment details. 
 */

public class ParkingTicket implements Serializable {
    private static final long serialVersionUID = 1L;

    private String ticketId;
    private Vehicle vehicle;
    private ParkingSpot spot;
    private Customer customer;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private String status;
    private double totalFee;
    private Payment payment;

    /**
     * Default constructor required for binary serialization
     */
    public ParkingTicket(){
    }

    /**
     * Parameterized constructor to issue a new ParkingTicket
     */
    public ParkingTicket(String ticketId, Vehicle vehicle, ParkingSpot spot, Customer customer, LocalDateTime entryTyme){
        setTicketId(ticketId);
        setVehicle(vehicle);
        setSpot(spot);
        setCustomer(customer);
        setEntryTime(entryTyme);
        this.status = "ACTIVE";
        this.totalFee = 0.0;
        this.exitTime = null;
        this.payment = null;        
    }

    /**
     * Calculates parking duration in hours between entryTime and exitTime (or current time if active)
     */
    public double calculateDurationInHours(){
        if (entryTime == null) {
            return 0.0;
        }
        LocalDateTime end;
        if (exitTime != null) {
            end = exitTime;
        }else{
            end = LocalDateTime.now();
        }

        long minutes = Duration.between(entryTime, end).toMinutes();
        double hours = Math.ceil(minutes / 60.0);

        if (hours < 1.0) {
            return 1.0;
        } else{
            return hours;
        }
    }

    /**
     * Calculates the total fee using only the standard hourly rate
     * Delegates to the overloaded method with a default helmet locker fee of 0.0
     */
    public double calculateTotalFee(double hourlyRate){
        return calculateTotalFee(hourlyRate, 0.0);
    }

    /**
     * Calculates total fee taking into account both hourly rate rate and dynamic helmet locker fees
     */
    public double calculateTotalFee(double hourlyRate, double helmetLockerFee){
        if (hourlyRate < 0) {
            throw new IllegalArgumentException("Hourly rate cannot be negative");
        }
        if (helmetLockerFee < 0) {
            throw new IllegalArgumentException("Helmet locker fee cannot be negative");
        }

        double duration = calculateDurationInHours();
        double baseFee = duration * hourlyRate;

        if (vehicle instanceof Motorcycle) {
            Motorcycle moto = (Motorcycle) vehicle;
            if (moto.hasHelmetLockerRequested()) {
                baseFee += helmetLockerFee;
            }
        }
        this.totalFee = baseFee;
        return this.totalFee;
    }

    /**
     * Generates a payment transaction for this ticket
     */
    public Payment generatePayment(String paymentId, String paymentMethod, double hourlyRate){
        if (paymentId == null || paymentId.isBlank()) {
            throw new IllegalArgumentException("Payment id cannot be empty");
        }
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Payment method cannot be empty");
        }
        if (hourlyRate < 0) {
            throw new IllegalArgumentException("Hourly rate cannot be negative");
        }
        if (this.exitTime == null) {
            this.exitTime = LocalDateTime.now();
        }
        
        if (this.totalFee <= 0) {
            calculateTotalFee(hourlyRate);
        }

        this.payment = new Payment(paymentId, this.totalFee, LocalDateTime.now(), paymentMethod);
        this.status = "PAID";
        return  this.payment;
    }

    //Getters and setters

    public String getTicketId(){
        return ticketId;
    }

    public void setTicketId(String ticketId){
        if (ticketId == null || ticketId.isBlank()) {
            throw new IllegalArgumentException("Ticket id cannot be empty");
        }
        this.ticketId = ticketId;
    }

    public Vehicle getVehicle(){
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle){
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null");
        }
        this.vehicle = vehicle;
    }

    public ParkingSpot getSpot(){
        return spot;
    }

    public void setSpot(ParkingSpot spot){
        if (spot == null) {
            throw new IllegalArgumentException("Parking spot cannot be null");
        }
        this.spot = spot;
    }

    public Customer getCustomer(){
        return customer;
    }

    public void setCustomer(Customer customer){
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        this.customer = customer;
    }

    public LocalDateTime getEntryTime(){
        return entryTime;
    }

    public void  setEntryTime(LocalDateTime entryTime){
        if (entryTime == null) {
            throw new IllegalArgumentException("Entry time cannot be null");
        }
        this.entryTime = entryTime;
    }

    public LocalDateTime getExitTyme(){
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime){
        this.exitTime = exitTime;
    }

    public String getStatus(){
        return status;
    }

    public void setStatus(String status){
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Ticket status cannot be empty");
        }
        this.status = status;
    }

    public double getTotalFee(){
        return totalFee;
    }

    public void setTotalFee(double totalFee){
        if (totalFee < 0) {
            throw new IllegalArgumentException("Total fee cannot be negative");
        }
        this.totalFee = totalFee;
    }

    public Payment getPayment(){
        return payment;
    }

    public void setPayment(Payment payment){
        this.payment = payment;
    }
}
