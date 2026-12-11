package com.autodrive;

import com.autodrive.models.Car;
import com.autodrive.models.Car.CarStatus;
import com.autodrive.models.Customer;
import com.autodrive.models.Payment;
import com.autodrive.services.CarService;
import com.autodrive.services.CustomerService;
import com.autodrive.services.PaymentService;
import com.autodrive.services.RentalService;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Scanner;

public class ConsoleMain {

    private static final Scanner scanner = new Scanner(System.in);

    // ---------- Safe input helpers (nextLine + re-ask on error) ----------
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("-> [Input Error] Please enter a whole number.");
            }
        }
    }

    private static BigDecimal readDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("-> [Input Error] Please enter a valid amount (e.g., 450.00).");
            }
        }
    }

    private static Date readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Date.valueOf(scanner.nextLine().trim());
            } catch (IllegalArgumentException e) {
                System.out.println("-> [Input Error] Use the format YYYY-MM-DD (e.g., 2026-11-05).");
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("-> [Input Error] This field cannot be empty.");
        }
    }

    private static <E extends Enum<E>> E readEnum(String prompt, Class<E> type) {
        while (true) {
            System.out.print(prompt);
            try {
                return Enum.valueOf(type, scanner.nextLine().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("-> [Input Error] Invalid choice, please try again.");
            }
        }
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        RentalService rentalService = new RentalService();
        PaymentService paymentService = new PaymentService();
        CarService carService = new CarService();
        CustomerService customerService = new CustomerService();
        boolean running = true;

        System.out.println("==================================================");
        System.out.println("===           AUTODRIVE SYSTEM                 ===");
        System.out.println("==================================================");

        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Create New Rental Contract");
            System.out.println("2. Close Active Rental Contract");
            System.out.println("3. Process Payment");
            System.out.println("4. Add New Car");
            System.out.println("5. Add New Customer");
            System.out.println("6. Reports (not implemented yet)");
            System.out.println("7. Exit");

            switch (readInt("Choose an option (1-7): ")) {
                case 1: createRental(rentalService); break;
                case 2: closeRental(rentalService); break;
                case 3: processPayment(paymentService); break;
                case 4: addCar(carService); break;
                case 5: addCustomer(customerService); break;
                case 6: System.out.println("-> Reports are not implemented yet."); break;
                case 7:
                    running = false;
                    System.out.println("Exiting AutoDrive System. Goodbye!");
                    break;
                default:
                    System.out.println("-> [Error] Invalid option! Choose between 1 and 7.");
            }
        }
        scanner.close();
    }

    private static void createRental(RentalService rentalService) {
        System.out.println("\n[MODULE] Create New Rental Contract");
        int customerId = readInt("Enter Customer ID: ");
        int carId = readInt("Enter Car ID: ");
        int userId = readInt("Enter User (Employee) ID: ");
        int startMileage = readInt("Enter Current Car Mileage: ");
        BigDecimal dailyRate = readDecimal("Enter Agreed Daily Rate (e.g., 450.00): ");
        Date pickupDate = readDate("Enter Pickup Date (YYYY-MM-DD): ");
        Date plannedReturn = readDate("Enter Planned Return Date (YYYY-MM-DD): ");

        boolean created = rentalService.createNewRental(
                customerId, carId, userId, startMileage, dailyRate, pickupDate, plannedReturn);
        System.out.println(created
                ? "-> STATUS: Contract created successfully."
                : "-> STATUS: Contract creation rejected. See the message above.");
    }

    private static void closeRental(RentalService rentalService) {
        System.out.println("\n[MODULE] Close Rental Contract");
        int rentalId = readInt("Enter Rental ID to close: ");
        int endMileage = readInt("Enter End Mileage: ");
        Date actualReturn = readDate("Enter Actual Return Date (YYYY-MM-DD): ");

        boolean closed = rentalService.closeRentalContract(rentalId, endMileage, actualReturn);
        System.out.println(closed
                ? "-> STATUS: Contract closed successfully. Car is now AVAILABLE."
                : "-> STATUS: Closure rejected. See the message above.");
    }

    private static void processPayment(PaymentService paymentService) {
        System.out.println("\n[MODULE] Process Payment");
        int rentalId = readInt("Enter Rental ID for payment: ");
        BigDecimal amount = readDecimal("Enter Payment Amount: ");
        BigDecimal lateFee = readDecimal("Enter Late Fee (0 if none): ");
        Date paymentDate = readDate("Enter Payment Date (YYYY-MM-DD): ");
        Payment.PaymentMethod method =
                readEnum("Enter Payment Method [CASH, CARD, TRANSFER]: ", Payment.PaymentMethod.class);
        Payment.PaymentStatus status =
                readEnum("Enter Payment Status [PENDING, PAID, REFUNDED]: ", Payment.PaymentStatus.class);

        try {
            Payment payment = new Payment(rentalId, amount, lateFee, paymentDate, method, status);
            boolean ok = paymentService.processPayment(payment);
            System.out.println(ok
                    ? "-> STATUS: Payment recorded."
                    : "-> STATUS: Payment failed. See the message above.");
        } catch (IllegalArgumentException e) {
            System.out.println("-> [Validation Error] " + e.getMessage());
        }
    }

    private static void addCar(CarService carService) {
        System.out.println("\n[MODULE] Add New Car");
        String plate = readText("Enter Plate Number: ");
        String model = readText("Enter Brand/Model: ");
        BigDecimal rate = readDecimal("Enter Daily Rate: ");
        int mileage = readInt("Enter Initial Mileage: ");

        try {
            Car car = new Car(plate, model, rate, mileage, CarStatus.AVAILABLE);
            System.out.println(carService.addCar(car)
                    ? "-> SUCCESS! Car added and set to AVAILABLE."
                    : "-> FAILED! See the message above.");
        } catch (IllegalArgumentException e) {
            System.out.println("-> [Validation Error] " + e.getMessage());
        }
    }

    private static void addCustomer(CustomerService customerService) {
        System.out.println("\n[MODULE] Add New Customer");
        String natId = readText("Enter National ID: ");
        String fullName = readText("Enter Full Name: ");
        String phone = readText("Enter Phone Number: ");
        String license = readText("Enter License Number: ");

        try {
            Customer customer = new Customer(natId, fullName, phone, license);
            System.out.println(customerService.registerCustomer(customer)
                    ? "-> SUCCESS! Customer registered successfully."
                    : "-> FAILED! See the message above.");
        } catch (IllegalArgumentException e) {
            System.out.println("-> [Validation Error] " + e.getMessage());
        }
    }
}