# Smart Parking System - Final Project POO

## Team Members
* **Daniel Sebastian Narvaez Muñoz** - Código: `75276` - Github: `@DanielSebastianN`
* **David Quinchia Morcillo** - Código: `75456` - Github: `@Quinchia2`

## System Overview 
The Smart Parking System is an internal operational Command-Line application developed for parking facility operators and administrators to manage daily garage operations. Built entirely in java 25 LTS adhering to Object-Oriented Programming principles and layered architecture (ui, domain, data), the system automates parking spot allocation, ticket issuance, dynamic billing, customer registration, and accounting data exports.

## Instructions to build and run
### Prerequisites
* **Java development kit (JDK 25 LTS)** or higher installed.
* **Git** installed for version control.

---

### Execution Steps

1. **Clone the repository:**:
   ```bash
   git clone https://github.com/Quinchia2/POO_FinalProject_Quinchia_Narvaez
   cd POO_FinalProject_Quinchia_Narvaez
   ```

2. **Compile the source code:**:
   ```bash
   javac -d bin src/**/*.java
   ```

3. **Run the application:**:
   ```bash
   java -cp bin ui.Main
   ```
---

## Input / Output Example

### 1. First-time Facility setup
```text
--- First-time setup - Smart Parking System ---
Enter parking facility name: Central Smart Garage
Enter hourly rate ($): 5.0
Enter helmet locker fee ($): 2.0

--Initial capacity setup--
Enter number of CAR spots to create: 2
Enter numbre of MOTORCYCLE spots to create: 1
Enter number of ELECTRIC spots to create: 1

Facility configuration completed and saved successfully
```

### 2. Main menu and Vehicle entry
```text
---Smart parking system - Main menu---
Facility name: Central Smart Garage
Hourly rate: $5.00 / hour
Helmet Locker Fee: $2.00
Occupancy: 0.0%

1. Register vehicle entry
2. Process Vehicle exit and payment
3. View parking occupancy
4. Search Active vehicle by license plate
5. Registered new customer
6. Add new parking spot
7. Export operational reports (CSV)
8. Save and exit
Select an option (1-8): 1

--Vehicle entry--
Enter license plate: ABC-123
Enter brand: Tesla
Enter Color: Red
Select vehicle type:
 1. Car
 2. Motorcycle
 3. Electric vehicle
Option: 3
Enter number of Doors: 4
Requires Charging station?
 1. Yes
 2. No
Option: 1
Enter customer Id: CUST-01
Customer not found. Creating new customer profile
Enter customer name: John Doe
Enter customer email: john@example.com
New customer registered successfully

Ticket issued successfully
 Ticket Id: TCK-1
 Spot id: E-01
 Spot type: ELECTRIC
```

### 3. Processing vehicle exit and payment
```text
---Smart parking system - Main menu---
Facility name: Central Smart Garage
Hourly rate: $5.00 / hour
Helmet Locker Fee: $2.00
Occupancy: 25.0%

1. Register vehicle entry
2. Process Vehicle exit and payment
3. View parking occupancy
4. Search Active vehicle by license plate
5. Registered new customer
6. Add new parking spot
7. Export operational reports (CSV)
8. Save and exit
Select an option (1-8): 2

--Vehicle exit and payment--
Enter ticket Id to process: TCK-1
Ticket found Duration: 2.5 hour(s)  | Total amount Due: $12.50
Select payment method (CASH / CREDIT_CARD / APP): CREDIT_CARD

Payment processed successfully
 Payment id: PAY-1
 Amount paid: $12.50
 Spot E-01 is now Free
```

---

## Domain Class Diagram (Mermaid)
```mermaid
classDiagram
    direction TB
    class Vehicle {
        <<abstract>>
        #String licensePlate
        #String brand
        #String color
        +Vehicle()
        +getLicensePlate() String
        +setLicensePlate(String licensePlate) void
        +getBrand() String
        +setBrand(String brand) void
        +getColor() String
        +setColor(String color) void
    }

class Car {
        -int doorsQuantity
        +Car()
        +getDoorsQuantity() int
        +setDoorsQuantity(int doorsQuantity) void
    }

class Motorcycle {
        -boolean helmetLockerRequested
        +Motorcycle()
        +hasHelmetLockerRequested() boolean
        +setHelmetLockerRequested(boolean requested) void
    }

class ElectricVehicle {
        -boolean requiresCharging
        +ElectricVehicle()
        +requiresCharging() boolean
        +setRequiresCharging(boolean charging) void
    }

class ParkingSpot {
        -String spotId
        -String spotType
        -boolean occupied
        -boolean isWide
        +ParkingSpot()
        +isOccupied() boolean
        +setOccupied(boolean occupied) void
        +isWide() boolean
    }

class ParkingTicket {
       -String ticketId
       -LocalDateTime entryTime
       -LocalDateTime exitTime
       -String status
       -double totalFee
       +ParkingTicket()
       +calculateDurationInHours() double
       +calculateTotalFee() double
       +generatePayment() Payment
   }

class Customer {
       -String customerId
       -String name
       -String email
       +Customer()
       +getCustomerId() String
       +getName() String
       +getEmail() String
   }

class Payment {
       -String paymentId
       -double amount
       -LocalDateTime paymentDate
       -String paymentMethod
       +Payment()
       +getPaymentId() String
       +getAmount() double
       +getPaymentDate() LocalDateTime
       +setPaymentMethod(String method) void
   }

class ParkingLot {
       -String name
       -double hourlyRate
       -List~ParkingSpot~ spots
       -List~ParkingTicket~ tickets
       -List~Customer~ customers
       -List~Payment~ payments
       +ParkingLot()
       +addSpot(ParkingSpot spot) void
       +registerCustomer(Customer customer) void
       +issueTicket() ParkingTicket
       +processPayment() Payment
       +findOptimalSpot() ParkingSpot
       +calculateOccupancyRate() double
   }
   Vehicle <|-- Car
   Vehicle <|-- Motorcycle
   Car <|-- ElectricVehicle

   ParkingLot "1" *-- "*" ParkingSpot : manages
   ParkingLot "1" *-- "*" ParkingTicket : registers
   ParkingLot "1" *-- "*" Payment : collects
   ParkingLot "1" --> "*" Customer : stores

   ParkingTicket "*" --> "1" Vehicle : vehicle
   ParkingTicket "*" --> "1" ParkingSpot : spot
   ParkingTicket "*" --> "1" Customer : customer
   ParkingTicket "1" --> "0..1" Payment : payment
```
