package data;

import domain.ParkingSpot;
import domain.ParkingTicket;
import domain.Payment;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Handles exporting system data and operational reports into CSV format
 * Provides utility methods to generate formatted comma-separated reports for tickets, spots, and payments
 */

public class CsvReportExporter {
    
    /**
     * Exports a list of parking tickets to a CSV file
     */
    public boolean exportTicketsReport(List<ParkingTicket> tickets, String filePath){
        if (tickets == null) {
            throw new IllegalArgumentException("Tickets list cannot be null");
        }
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be empty");
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))){
            writer.println("TicketID;LicensePlate;VehicleType;SpotID;CustomerName;EntryTime;ExitTime;Status;TotalFee");

            for(ParkingTicket ticket : tickets){
                String licensePlate;
                if (ticket.getVehicle() != null) {
                    licensePlate = ticket.getVehicle().getLicensePlate();
                }else{
                    licensePlate = "N/A";
                }

                String vehicleType;
                if (ticket.getVehicle() != null) {
                    vehicleType = ticket.getVehicle().getClass().getSimpleName();
                }else{
                    vehicleType = "N/A";
                }

                String spotId;
                if (ticket.getSpot() != null) {
                    spotId = ticket.getSpot().getSpotId();
                }else{
                    spotId = "N/A";
                }

                String customerName;
                if (ticket.getCustomer() != null) {
                    customerName = ticket.getCustomer().getName();
                }else{
                    customerName = "N/A";
                }

                String entryTime;
                if (ticket.getEntryTime() != null) {
                    entryTime = ticket.getEntryTime().toString();
                }else{
                    entryTime = "N/A";
                }

                String exitTime;
                if (ticket.getExitTime() != null) {
                    exitTime = ticket.getExitTime().toString();
                }else{
                    exitTime = "N/A";
                }

                writer.printf("%s;%s;%s;%s;%s;%s;%s;%s;%.2f%n", ticket.getTicketId(), licensePlate, vehicleType, spotId, customerName, entryTime, exitTime, ticket.getStatus(), ticket.getTotalFee());
            }
            return true;
        } catch (IOException e) {
           System.err.println("Error exporting tickets to CSV: " + e.getMessage());
           return false;
        }
    }

    /**
     * Exports the estatus of all parking spots to CSV file
     */
    public boolean exportSpotsReport(List<ParkingSpot> spots, String filePath){
        if (spots == null) {
            throw new IllegalArgumentException("Spots list cannot be null");
        }
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be empty");
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))){
            writer.println("SpotID;SpotType;IsOccupied;IsWide");

            for(ParkingSpot spot : spots){
                writer.printf("%s;%s;%b;%b%n", spot.getSpotId(), spot.getSpotType(), spot.isOccupied(), spot.isWide());
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error exporting spots to CSV: " + e.getMessage());
            return false;
        }
    }

    /**
     * Exports payment transactions history to a CSV file
     */
    public boolean exportPaymentsReport(List<Payment> payments, String filePath){
        if (payments == null) {
            throw new IllegalArgumentException("Payments list cannot be null");
        }
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be empty");
        }

        try (PrintWriter writer = new  PrintWriter(new FileWriter(filePath))){
            writer.println("PaymentID;Amount;PaymentDate;PaymentMethod");

            for(Payment payment : payments){
                String paymentDate;
                if (payment.getPaymentDate() != null) {
                    paymentDate = payment.getPaymentDate().toString();
                }else{
                    paymentDate = "N/A";
                }

                writer.printf("%s;%.2f;%s;%s%n", payment.getPaymentId(), payment.getAmount(), paymentDate, payment.getPaymentMethod());
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error exporting payments to CSV: " + e.getMessage());
            return false;
        }
    }
}
