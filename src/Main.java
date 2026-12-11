import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Create parking area with 5 slots
        ParkingManager parkingManager = new ParkingManager(5);
        VehicleDAO vehicleDAO = new VehicleDAO();

        int choice = 0;
        while (choice != 8) {
            displayMenu();
            try {
                System.out.print("Enter your choice: ");
                choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1:
                        addVehicle(scanner, parkingManager, vehicleDAO);
                        break;
                    case 2:
                        removeVehicle(scanner, parkingManager);
                        break;
                    case 3:
                        parkingManager.displayParkingSlots();
                        break;
                    case 4:
                        searchVehicle(scanner, vehicleDAO);
                        break;
                    case 5:
                        parkingManager.displayWaitingQueue();
                        break;
                    case 6:
                        parkingManager.displayStatistics();
                        break;
                    case 7:
                        vehiclePayment(scanner, parkingManager);
                        break;
                    case 8:
                        System.out.println("\nThank you for using Smart Parking Management System.");
                        break;
                    case 9:
                        vehicleDAO.displayParkingHistory();
                        break;
                    case 10:
                        vehicleDAO.displayUnpaidPayments();
                        break;
                    case 11:
                        System.out.println("\n--------- PROCESS PAYMENT ---------");

                        System.out.print("Enter Payment ID: ");

                        try {
                            int paymentId = Integer.parseInt(scanner.nextLine());

                            if (paymentId <= 0) {
                                System.out.println("Payment ID must be greater than 0.");
                                break;
                            }

                            System.out.print("Enter Payment Method (CASH/CARD): ");
                            String paymentMethod = scanner.nextLine().trim();

                            if (!paymentMethod.equalsIgnoreCase("CASH") &&
                                    !paymentMethod.equalsIgnoreCase("CARD")) {
                                System.out.println("Invalid payment method. Use CASH or CARD.");
                                break;
                            }

                            vehicleDAO.processPayment(paymentId, paymentMethod);

                        } catch (NumberFormatException e) {
                            System.out.println("Invalid Payment ID. Enter a valid number.");
                        }

                        break;
                    case 12:
                        vehicleDAO.displayPaymentHistory();
                        break;
                    case 13:
                        vehicleDAO.displayPaymentSummary();
                        break;
                    case 14:
                        vehicleDAO.displayDailyRevenueReport();
                        break;
                    case 15:
                        vehicleDAO.displayMonthlyRevenueReport();
                        break;
                    default:
                        System.out.println("\nInvalid choice. Please select 1-15.");
                }

            } catch (NumberFormatException e) {
                System.out.println("\nInvalid input.");
                System.out.println("Please enter a valid menu number (1-15).");
            }
        }
        scanner.close();
    }

    // Display main menu
    private static void displayMenu() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("     SMART PARKING MANAGEMENT SYSTEM");
        System.out.println("========================================");
        System.out.println("1. Vehicle Entry");
        System.out.println("2. Vehicle Exit");
        System.out.println("3. View Parking Slots");
        System.out.println("4. Search Vehicle");
        System.out.println("5. View Waiting Queue");
        System.out.println("6. View Parking Statistics");
        System.out.println("7. Calculate Vehicle Payment");
        System.out.println("8. Exit");
        System.out.println("9. View Parking History");
        System.out.println("10. View Unpaid Payments");
        System.out.println("11. Process Payment");
        System.out.println("12. View Payment History");
        System.out.println("13. View Payment Statistics");
        System.out.println("14. View Daily Revenue Report");
        System.out.println("15. View Monthly Revenue Report");
        System.out.println("========================================");
    }

    // Add vehicle
    private static void addVehicle(
            Scanner scanner,
            ParkingManager parkingManager,
            VehicleDAO vehicleDAO) {

        System.out.println("\n--------- VEHICLE ENTRY ---------");

        System.out.print("Enter vehicle number: ");
        String vehicleNumber = scanner.nextLine().trim();

        if (vehicleNumber.isEmpty()) {
            System.out.println("Vehicle number cannot be empty.");
            return;
        }

        if (!vehicleNumber.matches("^[A-Za-z0-9 ]{2,15}$")) {
            System.out.println("Invalid vehicle number.");
            System.out.println("Use only letters, numbers and spaces.");
            return;
        }

        System.out.print("Enter owner name: ");
        String ownerName = scanner.nextLine().trim();

        if (ownerName.isEmpty()) {
            System.out.println("Owner name cannot be empty.");
            return;
        }

        if (!ownerName.matches("^[A-Za-z ]{2,50}$")) {
            System.out.println("Invalid owner name.");
            System.out.println("Use letters and spaces only.");
            return;
        }

        ownerName = ownerName.toUpperCase();

        System.out.print("Enter vehicle type: ");
        String vehicleType = scanner.nextLine().trim();

        if (vehicleType.isEmpty()) {
            System.out.println("Vehicle type cannot be empty.");
            return;
        }

        if (!vehicleType.matches("^[A-Za-z ]{2,20}$")) {
            System.out.println("Invalid vehicle type.");
            System.out.println("Use letters only.");
            return;
        }

        vehicleType = vehicleType.toUpperCase();

        // Check whether vehicle already exists
        if (vehicleDAO.vehicleExists(vehicleNumber)) {
            System.out.println("Vehicle already exists or database is unavailable.");
            return;
        }

        // Create vehicle object
        Vehicle vehicle = new Vehicle(
                vehicleNumber,
                ownerName,
                vehicleType
        );

        // Save vehicle into MySQL
        boolean saved = vehicleDAO.saveVehicle(
                vehicleNumber,
                ownerName,
                vehicleType
        );

        if (saved) {
            System.out.println("Vehicle registered in database.");

            // Add vehicle to the parking system
            parkingManager.addVehicle(vehicle);

        } else {
            System.out.println("Vehicle registration failed.");
        }
    }

    // Remove vehicle
    private static void removeVehicle(
            Scanner scanner,
            ParkingManager parkingManager) {

        System.out.println("\n--------- VEHICLE EXIT ---------");
        System.out.print("Enter vehicle number: ");

        String vehicleNumber = scanner.nextLine().trim();

        if (vehicleNumber.isEmpty()) {
            System.out.println("Vehicle number cannot be empty.");
            return;
        }

        parkingManager.removeVehicle(vehicleNumber);
    }

    // Search vehicle
    private static void searchVehicle(
            Scanner scanner,
            VehicleDAO vehicleDAO) {

        System.out.println("\n--------- SEARCH VEHICLE ---------");
        System.out.print("Enter vehicle number: ");

        String vehicleNumber = scanner.nextLine().trim();

        if (vehicleNumber.isEmpty()) {
            System.out.println("Vehicle number cannot be empty.");
            return;
        }

        vehicleDAO.searchVehicle(vehicleNumber);
    }

    // Calculate vehicle payment
    private static void vehiclePayment(Scanner scanner, ParkingManager parkingManager) {
        System.out.println("\n--------- VEHICLE PAYMENT ---------");
        System.out.print("Enter parking hours: ");

        try {
            int hours = Integer.parseInt(scanner.nextLine());
            if (hours <= 0) {
                System.out.println("Parking hours must be greater than 0.");
                return;
            }
            double payment = parkingManager.vehiclePayment(hours);

            System.out.println("\n===== PAYMENT DETAILS =====");
            System.out.println("Parking Hours : " + hours);
            System.out.printf("Total Payment : Rs. %.2f%n", payment);
            System.out.println("===========================");

        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid number.");
        }
    }
}