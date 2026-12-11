import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

public class ParkingManager {
    private final ParkingSlot[] parkingSlots;
    private final Queue<Vehicle> waitingQueue;
    private final HashMap<String, Vehicle> parkedVehicles;
    private final VehicleDAO vehicleDAO;

    public ParkingManager(int numberOfSlots) {

        parkingSlots = new ParkingSlot[numberOfSlots];

        for (int i = 0; i < numberOfSlots; i++) {
            parkingSlots[i] = new ParkingSlot("A-" + (i + 1));
        }

        waitingQueue = new LinkedList<>();
        parkedVehicles = new HashMap<>();

        vehicleDAO = new VehicleDAO();

        // Load existing parking assignments from MySQL
        HashMap<String, Vehicle> existingVehicles =
                vehicleDAO.getParkedVehiclesWithSlots();

        for (ParkingSlot slot : parkingSlots) {

            Vehicle vehicle = existingVehicles.get(slot.getSlotNumber());

            if (vehicle != null) {
                slot.parkVehicle(vehicle);
                parkedVehicles.put(vehicle.getVehicleNumber(), vehicle);
            }
        }
        // Load existing waiting vehicles from MySQL
        waitingQueue.addAll(vehicleDAO.getWaitingVehicles());

        System.out.println("Waiting queue loaded successfully.");

        System.out.println("Existing parking data loaded successfully.");
    }

    // Add a vehicle to the parking system
    public void addVehicle(Vehicle vehicle) {

        String vehicleNumber = vehicle.getVehicleNumber();

        if (parkedVehicles.containsKey(vehicleNumber)) {
            System.out.println("\nVehicle is already parked.");
            return;
        }

        for (Vehicle waitingVehicle : waitingQueue) {
            if (waitingVehicle.getVehicleNumber()
                    .equalsIgnoreCase(vehicleNumber)) {

                System.out.println("\nVehicle is already in the waiting queue.");
                return;
            }
        }

        // Find an available parking slot
        for (ParkingSlot slot : parkingSlots) {

            if (slot.isAvailable()) {

                boolean assigned = vehicleDAO.assignParkingSlot(
                        vehicleNumber,
                        slot.getSlotNumber()
                );

                if (!assigned) {
                    System.out.println("Database slot assignment failed.");
                    return;
                }

                // Create parking history record
                boolean recordCreated = vehicleDAO.createParkingRecord(
                        vehicleNumber,
                        slot.getSlotNumber()
                );

                if (!recordCreated) {
                    vehicleDAO.releaseParkingSlot(vehicleNumber);

                    System.out.println("Failed to create parking history record.");
                    return;
                }

                    // Update Java memory
                slot.parkVehicle(vehicle);
                parkedVehicles.put(vehicleNumber, vehicle);

                System.out.println("\nVehicle parked successfully.");
                System.out.println("Vehicle Number : " + vehicleNumber);
                System.out.println("Parking Slot   : " + slot.getSlotNumber());

                return;
            }
        }

        // If no parking slot is available
        boolean addedToDatabase =
                vehicleDAO.addToWaitingQueue(vehicleNumber);

        if (addedToDatabase) {
            waitingQueue.offer(vehicle);

            System.out.println("\nParking is full.");
            System.out.println("Vehicle added to the waiting queue.");
        } else {
            System.out.println("\nFailed to add vehicle to the database waiting queue.");
        }
    }

    // Remove a vehicle
    public void removeVehicle(String vehicleNumber) {

        Vehicle vehicle = parkedVehicles.get(vehicleNumber);

        if (vehicle == null) {
            System.out.println("\nVehicle not found in parking area.");
            return;
        }

        ParkingSlot occupiedSlot = null;

        for (ParkingSlot slot : parkingSlots) {
            if (!slot.isAvailable() &&
                    slot.getVehicle().getVehicleNumber()
                            .equalsIgnoreCase(vehicleNumber)) {

                occupiedSlot = slot;
                break;
            }
        }

        if (occupiedSlot == null) {
            System.out.println("Parking slot not found.");
            return;
        }

        // Get the next waiting vehicle without removing it
        Vehicle nextVehicle = waitingQueue.peek();

        String waitingVehicleNumber = null;

        if (nextVehicle != null) {
            waitingVehicleNumber = nextVehicle.getVehicleNumber();
        }

        // Process all database operations in one transaction
        double payment = vehicleDAO.processVehicleExit(
                vehicleNumber,
                waitingVehicleNumber,
                occupiedSlot.getSlotNumber()
        );

        if (payment < 0) {
            System.out.println("Vehicle exit failed. Please try again.");
            return;
        }

        // Update Java memory after successful database transaction
        occupiedSlot.removeVehicle();
        parkedVehicles.remove(vehicle.getVehicleNumber());

        System.out.println("\nVehicle exited successfully.");
        System.out.println("Vehicle Number: " + vehicleNumber);
        System.out.printf("Total Payment: Rs. %.2f%n", payment);

        // Update waiting queue in Java memory
        if (nextVehicle != null) {

            waitingQueue.poll();

            occupiedSlot.parkVehicle(nextVehicle);

            parkedVehicles.put(
                    nextVehicle.getVehicleNumber(),
                    nextVehicle
            );

            System.out.println("\nWaiting vehicle assigned successfully.");
            System.out.println("Vehicle Number: " +
                    nextVehicle.getVehicleNumber());
            System.out.println("Parking Slot: " +
                    occupiedSlot.getSlotNumber());
        }
    }

    // Assign a free slot to the first vehicle in the queue
    private void assignWaitingVehicle(ParkingSlot slot) {

        if (waitingQueue.isEmpty()) {
            return;
        }

        Vehicle nextVehicle = waitingQueue.peek();

        boolean assigned = vehicleDAO.assignParkingSlot(
                nextVehicle.getVehicleNumber(),
                slot.getSlotNumber()
        );

        if (!assigned) {
            System.out.println("Failed to assign waiting vehicle in database.");
            return;
        }

        boolean removed = vehicleDAO.removeFromWaitingQueue(
                nextVehicle.getVehicleNumber()
        );

        if (!removed) {
            vehicleDAO.releaseParkingSlot(nextVehicle.getVehicleNumber());
            System.out.println("Failed to update waiting queue in database.");
            return;
        }

        // Create a parking history record
        boolean recordCreated = vehicleDAO.createParkingRecord(
                nextVehicle.getVehicleNumber(),
                slot.getSlotNumber()
        );

        if (!recordCreated) {
            vehicleDAO.addToWaitingQueue(nextVehicle.getVehicleNumber());
            vehicleDAO.releaseParkingSlot(nextVehicle.getVehicleNumber());

            System.out.println("Failed to create parking history record.");
            return;
        }

        waitingQueue.poll();

        slot.parkVehicle(nextVehicle);
        parkedVehicles.put(nextVehicle.getVehicleNumber(), nextVehicle);

        System.out.println("\nWaiting vehicle assigned successfully.");
        System.out.println("Vehicle Number: " + nextVehicle.getVehicleNumber());
        System.out.println("Parking Slot: " + slot.getSlotNumber());
    }

    // Display all parking slots
    public void displayParkingSlots() {
        System.out.println("\n========== PARKING SLOTS ==========");

        for (ParkingSlot slot : parkingSlots) {
            slot.displaySlot();
        }
        System.out.println("===================================");
    }

    // Search for a vehicle
    public void searchVehicle(String vehicleNumber) {
        Vehicle vehicle = parkedVehicles.get(vehicleNumber);

        if (vehicle == null) {
            System.out.println("\nVehicle not found.");
            return;
        }

        System.out.println("\n========== VEHICLE FOUND ==========");
        System.out.println("Vehicle Number : " + vehicle.getVehicleNumber());
        System.out.println("Owner Name     : " + vehicle.getOwnerName());
        System.out.println("Vehicle Type   : " + vehicle.getVehicleType());

        // Find the parking slot
        for (ParkingSlot slot : parkingSlots) {
            if (!slot.isAvailable()
                    && slot.getVehicle()
                    .getVehicleNumber()
                    .equalsIgnoreCase(vehicleNumber)) {

                System.out.println(
                        "Parking Slot   : "
                                + slot.getSlotNumber()
                );
                break;
            }
        }
        System.out.println("===================================");
    }

    // Display waiting vehicles
    public void displayWaitingQueue() {
        System.out.println("\n========= WAITING QUEUE =========");

        if (waitingQueue.isEmpty()) {
            System.out.println("No vehicles are waiting.");
        } else {
            int position = 1;
            for (Vehicle vehicle : waitingQueue) {
                System.out.println(
                        position + ". "
                                + vehicle.getVehicleNumber()
                                + " - "
                                + vehicle.getOwnerName()
                );
                position++;
            }
        }
        System.out.println("=================================");
    }

    // Display parking statistics
    public void displayStatistics() {
        int totalSlots = parkingSlots.length;
        int occupiedSlots = parkedVehicles.size();
        int availableSlots = totalSlots - occupiedSlots;

        System.out.println("\n======= PARKING STATISTICS =======");
        System.out.println("Total Slots      : " + totalSlots);
        System.out.println("Occupied Slots   : " + occupiedSlots);
        System.out.println("Available Slots  : " + availableSlots);
        System.out.println("Waiting Vehicles : " + waitingQueue.size());
        System.out.println("==================================");
    }
    // Calculate vehicle parking payment
    public double vehiclePayment(int hours) {
        double firstHourRate = 100.00;
        double additionalHourRate = 50.00;
        if (hours <= 0) {
            return 0.00;
        }
        if (hours == 1) {
            return firstHourRate;
        }
        return firstHourRate + ((hours - 1) * additionalHourRate);
    }
}