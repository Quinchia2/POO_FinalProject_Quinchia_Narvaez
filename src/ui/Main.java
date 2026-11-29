package ui;

import data.CsvReportExporter;
import data.DataPersistenceManager;
import domain.*;

import java.util.List;
import java.util.Scanner;

/**
 * Main application entry point providing an interactive Command-Line interface
 * for the Smart Parking System. Handles user input, menu navigation, and operational flows
 */

public class Main {
    
    private static final Scanner scanner = new Scanner(System.in);
    private static DataPersistenceManager persistenceManager;
    private static CsvReportExporter csvExporter;
    private static ParkingLot parkingLot;

    public static void main(String[] args) {
        persistenceManager = new DataPersistenceManager();
        csvExporter = new CsvReportExporter();

        //Load persisted data or run first-time setup
        parkingLot = persistenceManager.loadData();
        if (parkingLot == null) {
            setupNewParkingLot();
        }

        boolean running = true;
        while (running) {
            displayMenu();
            System.out.println("Select an option (1-8)");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleVehicleEntry();
                    break;
                case "2":
                    handleVehicleExitAndPayment();
                    break;
                case "3":
                    displayOccupancyAndSpots();
                    break;
                case "4":
                    handleSearchVehicleByPlate();
                    break;
                case "5":
                    handleRegisterCustomer();
                    break;
                case "6":
                    handleAddSpot();
                    break;
                case "7":
                    handleExportReports();
                    break;
                case "8":
                    System.out.println();
                    System.out.println("Saving system data...");
                    persistenceManager.saveData(parkingLot);
                    System.out.println("Data successfully saved. Exiting system");
                    running = false;
                    break;
                default:
                    System.out.println();
                    System.out.println("Invalid option. Please enter a number between 1 and 8");
                    break;
            }
        }
    }

    /**
     * First-time setup procedure to configure facility details and initial capacity
     */
    private static void setupNewParkingLot(){
        System.out.println("--- First-time setup - Smart Parking System ---");

        String name = readNonEmptyString("Enter parking Facility name: ");
        double rate = readNonNegativeDouble("Enter hourly rate ($): ");
        double helmetFee = readNonNegativeDouble("Enter helmet locker fee ($)");

        parkingLot = new ParkingLot(name, rate);
        parkingLot.setHelmetLockerFee(helmetFee);

        System.out.println();
        System.out.println("--Initial capacity setup--");
        int carCount = readNonNegativeInt("Enter number of CAR spots to create");
        int motoCount = readNonNegativeInt("Enter number of MOTORCYCLE spots to create");
        int electricCount = readNonNegativeInt("Enter number of ELECTRIC spots to create");

        // Dynamically populate initial spots
        for(int i = 1; i <= carCount; i++){
            boolean isWide = (i % 2 != 0);
            parkingLot.addSpot(new ParkingSpot("C-" + String.format("%02d", i), "CAR", isWide));
        }

        for(int i = 1; i <= motoCount; i++){
            parkingLot.addSpot(new ParkingSpot("M-" + String.format("%02d", i), "MOTORCYCLE", false));
        }

         for(int i = 1; i <= electricCount; i++){
            parkingLot.addSpot(new ParkingSpot("E-" + String.format("%02d", i), "ELECTRIC", true));
        }

        persistenceManager.saveData(parkingLot);
        System.out.println();
        System.out.println("Facility configuration completed and saves successfully");
    }

    // Validation helper methods for interactive prompts

    private static String readNonEmptyString(String prompt){
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Error: Input cannot be empty. Please try again");
        }
    }

    private static double readNonNegativeDouble(String prompt){
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value >= 0) {
                    return value;
                }else{
                    System.out.println("Error: Value cannot be negative. Please try again");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid number format. Please enter a valid number");
            }
        }
    }

    private static int readNonNegativeInt(String prompt){
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= 0) {
                    return value;
                }else{
                    System.out.println("Error: Value cannot be negative. Please try again");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid number format. Please enter a valid number");
            }
        }
    }

    private static boolean readBooleanOption(String prompt){
        while (true) {
            System.out.print(prompt);
            System.out.println("1. Yes");
            System.out.println("2. No");
            System.out.println("Option: ");
            String input = scanner.nextLine().trim();
            if ("1".equals(input)) {
                return true;
            }else if ("2".equals(input)) {
                return false;
            }
            System.out.println("Error: Invalid option. please enter 1 for Yes or 2 for No");
        }
    }

    private static void displayMenu(){
        System.out.println("---Smart parkng system - Main menu---");
        System.out.println("Facility name: " + parkingLot.getName());
        System.out.println("Hourly rate; $" + parkingLot.getHourlyRate() + " / hour");
        System.out.println("Helmet Locker Fee: $" + String.format("%.2f", parkingLot.getHelmetLockerFee()) );
        System.out.println("Occupancy: " + String.format("%.1f", parkingLot.calculateOccupancyRate()) + "%");
        System.out.println();
        System.out.println("1. Register Vehicle Entry (Issue ticket)");
        System.out.println("2. Process Vehicle exit and payment");
        System.out.println("3. View parking occupancy");
        System.out.println("4. Search active vehicle by license plate");
        System.out.println("5. Register new customer");
        System.out.println("6. Add new parking spot");
        System.out.println("7. Export operational reports (CSV)");
        System.out.println("8. Save and exit");

    }

    private static void handleVehicleEntry(){
        System.out.println("--Vehicle entry--");
        try {
            String licensePlate = readNonEmptyString("Enter license plate");
            String brand = readNonEmptyString("Enter brand");
            String color = readNonEmptyString("Enter color");

            System.out.println("Select vehicle type");
            System.out.println("1. Car");
            System.out.println("2. Motorcycle");
            System.out.println("3. Electric Vehicle");
            System.out.println("Option: ");
            String typeOpt = scanner.nextLine().trim();

            Vehicle vehicle = null;
            if ("1".equals(typeOpt)) {
                int doors = readNonNegativeInt("Enter number of Doors");
                vehicle = new Car(licensePlate, brand, color, doors);
            }else if ("2".equals(typeOpt)) {
                boolean helmetLocker = readBooleanOption("Requires helmet locker service?");
                vehicle = new Motorcycle(licensePlate, brand, color, helmetLocker);
            }else if ("3".equals(typeOpt)) {
                int doors = readNonNegativeInt("Enter number of Doors");
                boolean requiresCharging = readBooleanOption("Requires charging station?");
                vehicle = new ElectricVehicle(licensePlate, brand, color, doors, requiresCharging);
            }else{
                System.out.println("Invalid vehicle type selected. Entry cancelled");
            }

            String customerId = readNonEmptyString("Enter customer Id");

            Customer customer = findCustomerById(customerId);
            if (customer == null) {
                System.out.println("Customer not found. Creating new customer profile");
                String name = readNonEmptyString("Enter customer name");
                String email = readNonEmptyString("Enter customer email");
                customer = new Customer(customerId, name, email);
                parkingLot.registerCustomer(customer);
                System.out.println("New customer registered successfully");
            }

            String ticketId = "TCK-" + (parkingLot.getTickets().size() + 1);
            ParkingTicket ticket = parkingLot.issueTicket(ticketId, vehicle, customer);

            if (ticket != null) {
                System.out.println();
                System.out.println("Ticket issued successfully");
                System.out.println("Ticket Id" + ticket.getTicketId());
                System.out.println("Spot Id: " + ticket.getSpot().getSpotId());
                System.out.println("Spot type: " + ticket.getSpot().getSpotType());
            }else{
                System.out.println();
                System.out.println("Entry failed: No available parking spots matching vehicle requirements");
            }
            
        } catch (IllegalArgumentException e) {
            System.err.println("Validation error: " + e.getMessage());
        }catch(Exception e){
            System.err.println("Error processing entry: " + e.getMessage());
        }
    }

    private static void handleVehicleExitAndPayment(){
        System.out.println();
        System.out.println("--Vehicle exit and payment");
        try {
            String ticketId = readNonEmptyString("Enter ticket Id to process");

            ParkingTicket targetTicket = null;
            for(ParkingTicket t: parkingLot.getTickets()){
                if (t.getTicketId().equalsIgnoreCase(ticketId) && "ACTIVE".equals(t.getStatus())) {
                    targetTicket = t;
                    break;
                }
            }

            if (targetTicket == null) {
                System.out.println("Active ticket not found for Id: " + ticketId);
                return;
            }

            double duration = targetTicket.calculateDurationInHours();
            double fee = targetTicket.calculateTotalFee(parkingLot.getHourlyRate(), parkingLot.getHelmetLockerFee());

            System.out.println("Ticket found  Duration: " + String.format("%.1f", duration) + " hour(s) | Total amount due: $" + String.format("%.2f", fee) );
            String method = readNonEmptyString("Select payment Method (CASH / CREDIT_CARD / APP): ").toUpperCase();

            String paymentId = "PAY-" + (parkingLot.getPayments().size() + 1);
            Payment payment = parkingLot.processPayment(ticketId, paymentId, method);

            if (payment != null) {
                System.out.println();
                System.out.println("Payment processed successfully");
                System.out.println("Payment Id: " + payment.getPaymentId());
                System.out.println("Amount paid: $" + payment.getAmount());
                System.out.println("Spot " + targetTicket.getSpot().getSpotId() + " is now Free");
            }else{
                System.out.println("Error processing payment transaction");
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Validation error: " + e.getMessage());
        }catch(Exception e){
            System.err.println("Error processing exit: " + e.getMessage());
        }
    }

    private static void displayOccupancyAndSpots(){
        System.out.println();
        System.out.println("--Parking spots status--");
        List<ParkingSpot> spots = parkingLot.getSpots();
        if (spots.isEmpty()) {
            System.out.println("No parking spots registered in the facility");
            return ;
        }

        for(ParkingSpot spot : spots){
            String status;
            if (spot.isOccupied()) {
                status = "[ OCCUPIED ]";
            }else{
                status = "[ AVAILABLE ]";
            }

            String wideInfo;
            if (spot.isWide()) {
                wideInfo = " (Wide spot) ";
            }else{
                wideInfo = "";
            }

            System.out.println("Spot id: " + spot.getSpotId() + " | Type: " + spot.getSpotType() + " | Status: " + status + wideInfo);
        }
    }

    private static void handleSearchVehicleByPlate(){
        System.out.println();
        System.out.println("--Search vehicle by license plate--");
        String plate = readNonEmptyString("Enter license plate to search");

        ParkingTicket activeTicket = parkingLot.findActiveTicketByPlate(plate);
        if (activeTicket != null) {
            System.out.println();
            System.out.println("Active vehicle found");
            System.out.println("Ticket Id: " + activeTicket.getTicketId());
            System.out.println("License Plate: " + activeTicket.getVehicle().getLicensePlate());
            System.out.println("Vehicle type: " + activeTicket.getVehicle().getClass().getSimpleName());
            System.out.println("Assigned spot: " + activeTicket.getSpot().getSpotId());
            System.out.println("Entry time: " + activeTicket.getEntryTime());
            System.out.println("Current status: ACTIVE");
        }else{
            System.out.println();
            System.out.println("No active vehicle entry found for license plate: " + plate);
        }
    }

    private static void handleRegisterCustomer(){
        System.out.println();
        System.out.println("--Register new customer--");
        try {
            String id = readNonEmptyString("Enter customer ID");
            String name = readNonEmptyString("Enter customer name");
            String email = readNonEmptyString("Enter customer email");

            Customer customer = new Customer(id, name, email);
            parkingLot.registerCustomer(customer);
            System.out.println("Customer registered successfully");
        } catch (IllegalArgumentException e) {
           System.err.println("Validation Error: " + e.getMessage());
        }
    }

    private static void handleAddSpot(){
        System.out.println();
        System.out.println("--Add new parking spot--");
        try {
            String id = readNonEmptyString("Enter spot Id");
            String type = readNonEmptyString("Enter spot type (CAR / MOTORCYCLE / ELECTRIC): ").toUpperCase();
            boolean isWide = readBooleanOption("Is it a wide spot?");

            ParkingSpot spot = new ParkingSpot(id, type, isWide);
            parkingLot.addSpot(spot);
            System.out.println("Parking spot added successfully");
        } catch (IllegalArgumentException e) {
            System.err.println("Validation error: "  + e.getMessage());
        }
    }

    private static void handleExportReports(){
        System.out.println();
        System.out.println("--Export CSV reports--");
        boolean ticketsOk = csvExporter.exportTicketsReport(parkingLot.getTickets(), "tickets_report.csv");
        boolean spotsOk = csvExporter.exportSpotsReport(parkingLot.getSpots(), "spots_report.csv");
        boolean paymentsOk = csvExporter.exportPaymentsReport(parkingLot.getPayments(), "payments_report.csv");

        if (ticketsOk && spotsOk && paymentsOk) {
            System.out.println("Reports exported successfully to project root");
            System.out.println(" - tickets_report.csv"); 
            System.out.println(" - spots_report.csv"); 
            System.out.println(" - payments_report.csv");
        }else{
            System.err.println("One or more CSV reports failed to export");
        }
    }

    private static Customer findCustomerById(String customerId){
        for(Customer c : parkingLot.getCustomers()){
            if (c.getCustomerId().equalsIgnoreCase(customerId)) {
                return c;
            }
        }
        return null;
    }
}
