package domain;

import java.io.Serializable;
import java.util.ArrayList;
import  java.util.List;
/**
 * Main controller class for the Smart Parking System
 * Manages parking spots, tickets, customer registrations, payments, and operational logic.
 */
public class ParkingLot implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private double hourlyRate;
    private double helmetLockerFee;
    private List<ParkingSpot> spots;
    private List<ParkingTicket> tickets;
    private List<Customer> customers;
    private List<Payment> payments;

    /**
     * Default constructor required for binary serialization
     */
    public ParkingLot(){
        this.spots = new ArrayList<>();
        this.tickets = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.payments = new ArrayList<>();
    }

    /**
     * Parametrized constructor to initialize a parkingLot system with basic configuration
     */
    public ParkingLot(String name, double hourlyRate){
        setName(name);
        setHourlyRate(hourlyRate);
        this.helmetLockerFee = 0.0;
        this.spots = new ArrayList<>();
        this.tickets = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.payments = new ArrayList<>();
    }

    /**
     * Parameterized constructor to initialize a ParkingLot system
     */
    public ParkingLot(String name, double hourlyRate, double helmetLockerFee){
        setName(name);
        setHourlyRate(hourlyRate);
        setHelmetLockerFee(helmetLockerFee);
        this.spots = new ArrayList<>();
        this.tickets = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.payments = new ArrayList<>();
    }

    /**
     * Adds a new parking spot to the facility
     */
    public void addSpot(ParkingSpot spot){
        if (spot == null) {
            throw new IllegalArgumentException("Parking spot cannot be null");
        }
        this.spots.add(spot);
    }

    /**
     * Registers a new customer in the system
     */
    public void registerCustomer(Customer customer){
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        this.customers.add(customer);
    }

    /**
     * Finds an active parking ticket matching the exact license plate
     */
    public ParkingTicket findActiveTicketByPlate(String licensePlate){
        if (licensePlate == null || licensePlate.isBlank()) {
            return null;
        }
        for(ParkingTicket t: tickets){
            if (t.getVehicle() !=null  &&  t.getVehicle().getLicensePlate().equalsIgnoreCase(licensePlate.trim())  && "ACTIVE".equals(t.getStatus()) ) {
                return t;
            }
        }
        return null;
    }

    /**
     * Finds the first available optimal spot matching the requested spot type
     * Overloaded method for general searches without vehicle context
     */
    public ParkingSpot findOptimalSpot(String spotType){
        return  findOptimalSpot(spotType, null);
    }

    /**
     * Finds the first available optimal spot for a vehicle
     * Prioritizes wide spots for cars with 4 or more doores 
     * falling back to standard spots if no wide spots are available
     */

    public ParkingSpot findOptimalSpot(String spotType, Vehicle vehicle){
        if (spotType == null || spotType.isBlank()) {
            throw new IllegalArgumentException("Spot type search parameter cannot be empty");
        }
        
        boolean prefersWide = false;
        if (vehicle instanceof Car) {
            Car car = (Car) vehicle;
            if (car.getDoorsQuantity() >= 4) {
                prefersWide = true;
            }
        }

        if (prefersWide) {
            for(ParkingSpot spot : spots){
                if (!spot.isOccupied() && spot.getSpotType().equalsIgnoreCase(spotType) && spot.isWide()) {
                    return spot;
                }
            }

        }
    

        for (ParkingSpot spot : spots){
            if (!spot.isOccupied() && spot.getSpotType().equalsIgnoreCase(spotType)) {
                return spot;
            }
        }
        return null;
    }

    /**
     * Issues a new ticket when a vehicle enters the parking lot
     * Validates that the vehicle does not already have an active entry
     */
    public ParkingTicket issueTicket(String ticketId, Vehicle vehicle, Customer customer){
        if (ticketId == null || ticketId.isBlank()) {
            throw new IllegalArgumentException("Ticket id cannot be empty");
        }
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null");
        }

        //Validation: Verify vehicle does not already have an active entry
        if (findActiveTicketByPlate(vehicle.getLicensePlate()) != null) {
            throw new IllegalArgumentException("Vehicle with license plate " + vehicle.getLicensePlate() + " already has an active entry in the facility");
        }

        String requiredSpotType = "CAR";
        if (vehicle instanceof ElectricVehicle) {
            requiredSpotType = "ELECTRIC";
        }else if (vehicle instanceof Motorcycle) {
            requiredSpotType = "MOTORCYCLE";
        }

        ParkingSpot spot = findOptimalSpot(requiredSpotType, vehicle);
        if (spot == null && vehicle instanceof ElectricVehicle) {
            ElectricVehicle ev = (ElectricVehicle) vehicle;
            if (!ev.requiresCharging()) {
                spot = findOptimalSpot("CAR", vehicle);
            }
        }
       
        if (spot != null) {
            spot.setOccupied(true);
            ParkingTicket ticket = new ParkingTicket(ticketId, vehicle, spot, customer, java.time.LocalDateTime.now());
            this.tickets.add(ticket);
            return ticket;
        }

        return null;
    }

    /**
     * Processes payment for a ticket upon vehicle exit and frees the asigned spot
     */
    public Payment processPayment(String ticketId, String paymentId, String paymentMethod){
        if (ticketId == null || ticketId.isBlank()) {
            throw new IllegalArgumentException("Ticket Id cannot be empty");
        }
        if (paymentId == null || paymentId.isBlank()) {
            throw new IllegalArgumentException("Payment Id cannot be empty");
        }
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Payment method cannot be empty");
        }

        ParkingTicket targetTicket = null;
        for(ParkingTicket t: tickets){
            if (t.getTicketId().equalsIgnoreCase(ticketId) && "ACTIVE".equals(t.getStatus())) {
                targetTicket = t;
                break;
            }
        }

        if (targetTicket != null) {
            Payment p = targetTicket.generatePayment(paymentId, paymentMethod, this.hourlyRate, this.helmetLockerFee);
            this.payments.add(p);
            if (targetTicket.getSpot() != null) {
                targetTicket.getSpot().setOccupied(false);
            }
            return p;
        }
        return null;
    }

    /**
     * Calculates the current occupancy rate of the parking lot as a percentage (0.0 to 100.0)
     */
    public double calculateOccupancyRate(){
        if (spots == null || spots.isEmpty()) {
            return 0.0;
        }

        int occupiedCount = 0;
        for(ParkingSpot spot : spots){
            if (spot.isOccupied()) {
                occupiedCount++;
            }
        }
        return ((double) occupiedCount / spots.size()) * 100.0;
    }

    //Getters and setters 

    public String getName(){
      return name;
    }

    public void setName(String name){
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Parkng lot name cannot be empty");
        }
        this.name = name;
    }

    public double getHourlyRate(){
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate){
        if (hourlyRate < 0) {
            throw new IllegalArgumentException("Hourly rate cannot be negative");
        }
        this.hourlyRate = hourlyRate;
    }

    public double getHelmetLockerFee(){
        return helmetLockerFee;
    }

    public void setHelmetLockerFee(double helmetLockerFee){
        if (helmetLockerFee < 0) {
            throw new IllegalArgumentException("Helmet locker fee cannot be negative");
        }
        this.helmetLockerFee = helmetLockerFee;
    }

    public List<ParkingSpot> getSpots(){
        return spots;
    }

    public void setSpots(List<ParkingSpot> spots){
        if (spots == null) {
            throw new IllegalArgumentException("Spots list cannot be null");
        }
        this.spots = spots;
    }

    public List<ParkingTicket> getTickets(){
        return tickets;
    }

    public void setTickets(List<ParkingTicket> tickets){
        if (tickets == null) {
            throw new IllegalArgumentException("Tickets list cannot be null");
        }
        this.tickets = tickets;
    }

    public List<Customer> getCustomers(){
        return customers;
    }

    public void setCustomers(List<Customer> customers){
        if (customers == null) {
            throw new IllegalArgumentException("Customers list cannot be null");
        }
        this.customers = customers;
    }

    public List<Payment> getPayments(){
        return payments;
    }

    public void setPayments(List<Payment> payments){
        if (payments == null) {
            throw new IllegalArgumentException("Payments list cannot be null");
        }
        this.payments = payments;
    }
}
