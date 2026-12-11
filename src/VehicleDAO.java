import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Queue;
import java.util.LinkedList;


public class VehicleDAO {
    public boolean saveVehicle(String vehicleNumber,
                               String ownerName,
                               String vehicleType) {

        String sql = "INSERT INTO vehicles " +
                "(vehicle_number, owner_name, vehicle_type) " +
                "VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, vehicleNumber);
            statement.setString(2, ownerName);
            statement.setString(3, vehicleType);

            int rowsInserted = statement.executeUpdate();

            return rowsInserted > 0;

        } catch (SQLException | NullPointerException e) {
            System.out.println("Error saving vehicle: " + e.getMessage());
            return false;
        }
    }
    public void displayAllVehicles() {

        String sql = "SELECT * FROM vehicles";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            System.out.println("\n========== REGISTERED VEHICLES ==========");

            while (resultSet.next()) {

                String vehicleNumber =
                        resultSet.getString("vehicle_number");

                String ownerName =
                        resultSet.getString("owner_name");

                String vehicleType =
                        resultSet.getString("vehicle_type");

                System.out.println("Vehicle Number: " + vehicleNumber);
                System.out.println("Owner Name: " + ownerName);
                System.out.println("Vehicle Type: " + vehicleType);
                System.out.println("-----------------------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving vehicles: " + e.getMessage());
        }
    }
    public void searchVehicle(String vehicleNumber) {

        String sql = "SELECT * FROM vehicles WHERE vehicle_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, vehicleNumber);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    System.out.println("\n========== VEHICLE FOUND ==========");
                    System.out.println("Vehicle Number: " +
                            resultSet.getString("vehicle_number"));

                    System.out.println("Owner Name: " +
                            resultSet.getString("owner_name"));

                    System.out.println("Vehicle Type: " +
                            resultSet.getString("vehicle_type"));

                } else {
                    System.out.println("Vehicle not found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching vehicle: " + e.getMessage());
        }
    }

    public boolean vehicleExists(String vehicleNumber) {

        String sql = "SELECT vehicle_number FROM vehicles WHERE vehicle_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, vehicleNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            System.out.println("Error checking vehicle: " + e.getMessage());
            return true; // Do not register if the database check fails
        }
    }

    public boolean assignParkingSlot(String vehicleNumber, String slotNumber) {

        String sql = "UPDATE parking_slots " +
                "SET vehicle_number = ? " +
                "WHERE slot_number = ? AND vehicle_number IS NULL";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, vehicleNumber);
            statement.setString(2, slotNumber);

            int rowsUpdated = statement.executeUpdate();

            return rowsUpdated > 0;

        } catch (SQLException e) {
            System.out.println("Error assigning parking slot: " + e.getMessage());
            return false;
        }
    }

    public boolean releaseParkingSlot(String vehicleNumber) {

        String sql = "UPDATE parking_slots " +
                "SET vehicle_number = NULL " +
                "WHERE vehicle_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, vehicleNumber);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error releasing parking slot: " + e.getMessage());
            return false;
        }
    }

    public boolean addToWaitingQueue(String vehicleNumber) {
        String sql = "INSERT INTO waiting_queue (vehicle_number) VALUES (?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, vehicleNumber);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Failed to add vehicle to waiting queue.");
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeFromWaitingQueue(String vehicleNumber) {
        String sql = "DELETE FROM waiting_queue WHERE vehicle_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, vehicleNumber);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Failed to remove vehicle from waiting queue.");
            e.printStackTrace();
            return false;
        }
    }

    public HashMap<String, Vehicle> getParkedVehiclesWithSlots() {

        HashMap<String, Vehicle> parked = new HashMap<>();

        String sql = """
            SELECT ps.slot_number, v.vehicle_number,
                   v.owner_name, v.vehicle_type
            FROM parking_slots ps
            JOIN vehicles v
            ON ps.vehicle_number = v.vehicle_number
            WHERE ps.vehicle_number IS NOT NULL
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                String slotNumber = resultSet.getString("slot_number");

                Vehicle vehicle = new Vehicle(
                        resultSet.getString("vehicle_number"),
                        resultSet.getString("owner_name"),
                        resultSet.getString("vehicle_type")
                );

                parked.put(slotNumber, vehicle);
            }

        } catch (SQLException e) {
            System.out.println("Failed to load parked vehicles.");
            e.printStackTrace();
        }

        return parked;
    }

    public Queue<Vehicle> getWaitingVehicles() {

        Queue<Vehicle> waitingVehicles = new LinkedList<>();

        String sql = """
            SELECT v.vehicle_number, v.owner_name, v.vehicle_type
            FROM waiting_queue w
            JOIN vehicles v
            ON w.vehicle_number = v.vehicle_number
            ORDER BY w.queue_id ASC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Vehicle vehicle = new Vehicle(
                        resultSet.getString("vehicle_number"),
                        resultSet.getString("owner_name"),
                        resultSet.getString("vehicle_type")
                );

                waitingVehicles.offer(vehicle);
            }

        } catch (SQLException e) {
            System.out.println("Failed to load waiting queue.");
            e.printStackTrace();
        }

        return waitingVehicles;
    }

    public boolean createParkingRecord(String vehicleNumber, String slotNumber) {

        String sql = """
            INSERT INTO parking_records
            (vehicle_number, slot_number, entry_time)
            VALUES (?, ?, NOW())
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, vehicleNumber);
            statement.setString(2, slotNumber);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Failed to create parking record.");
            e.printStackTrace();
            return false;
        }
    }

    public double completeParkingRecord(String vehicleNumber) {

        String selectSQL = """
            SELECT GREATEST(
                1,
                CEIL(TIMESTAMPDIFF(SECOND, entry_time, NOW()) / 3600.0)
            ) AS parking_hours
            FROM parking_records
            WHERE vehicle_number = ?
            AND exit_time IS NULL
            ORDER BY entry_time DESC
            LIMIT 1
            """;

        String updateSQL = """
            UPDATE parking_records
            SET exit_time = NOW(),
                payment_amount = ?
            WHERE vehicle_number = ?
            AND exit_time IS NULL
            ORDER BY entry_time DESC
            LIMIT 1
            """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            int hours;

            try (PreparedStatement selectStatement =
                         connection.prepareStatement(selectSQL)) {

                selectStatement.setString(1, vehicleNumber);

                try (ResultSet resultSet = selectStatement.executeQuery()) {

                    if (!resultSet.next()) {
                        System.out.println("No active parking record found.");
                        return -1;
                    }

                    hours = resultSet.getInt("parking_hours");
                }
            }

            double payment = 100 + ((hours - 1) * 50);

            try (PreparedStatement updateStatement =
                         connection.prepareStatement(updateSQL)) {

                updateStatement.setDouble(1, payment);
                updateStatement.setString(2, vehicleNumber);

                if (updateStatement.executeUpdate() > 0) {

                    System.out.println("Parking Duration: " + hours + " hour(s)");
                    System.out.printf("Parking Payment: Rs. %.2f%n", payment);

                    return payment;
                }
            }

        } catch (SQLException e) {
            System.out.println("Failed to complete parking record.");
            e.printStackTrace();
        }

        return -1;
    }

    public double processVehicleExit(
            String exitingVehicleNumber,
            String waitingVehicleNumber,
            String slotNumber) {

        String selectSQL = """
         SELECT record_id,
         GREATEST(
         1,
         CEIL(TIMESTAMPDIFF(SECOND, entry_time, NOW()) / 3600.0)
         ) AS parking_hours
         FROM parking_records
         WHERE vehicle_number = ?
         AND exit_time IS NULL
         ORDER BY entry_time DESC
         LIMIT 1
         """;

        String completeSQL = """
        UPDATE parking_records
        SET exit_time = NOW(), payment_amount = ?
        WHERE vehicle_number = ?
        AND exit_time IS NULL
        ORDER BY entry_time DESC
        LIMIT 1
        """;

        String releaseSQL = """
        UPDATE parking_slots
        SET vehicle_number = NULL
        WHERE vehicle_number = ? AND slot_number = ?
        """;

        String assignSQL = """
        UPDATE parking_slots
        SET vehicle_number = ?
        WHERE slot_number = ? AND vehicle_number IS NULL
        """;

        String removeQueueSQL =
                "DELETE FROM waiting_queue WHERE vehicle_number = ?";

        String historySQL = """
        INSERT INTO parking_records
        (vehicle_number, slot_number, entry_time)
        VALUES (?, ?, NOW())
        """;

        String paymentSQL = """
        INSERT INTO payments
        (record_id, amount, payment_status)
        VALUES (?, ?, 'UNPAID')
        """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return -1;
            }

            connection.setAutoCommit(false);

            try {
                int hours;
                int recordId;

                try (PreparedStatement statement =
                             connection.prepareStatement(selectSQL)) {

                    statement.setString(1, exitingVehicleNumber);

                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("No active parking record found.");
                        }

                        hours = resultSet.getInt("parking_hours");
                        recordId = resultSet.getInt("record_id");
                    }
                }

                double payment = 100 + ((hours - 1) * 50);

                try (PreparedStatement statement =
                             connection.prepareStatement(paymentSQL)) {

                    statement.setInt(1, recordId);
                    statement.setDouble(2, payment);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Failed to create payment record.");
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(completeSQL)) {

                    statement.setDouble(1, payment);
                    statement.setString(2, exitingVehicleNumber);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Failed to complete parking history.");
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(releaseSQL)) {

                    statement.setString(1, exitingVehicleNumber);
                    statement.setString(2, slotNumber);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Failed to release parking slot.");
                    }
                }

                if (waitingVehicleNumber != null) {

                    try (PreparedStatement statement =
                                 connection.prepareStatement(assignSQL)) {

                        statement.setString(1, waitingVehicleNumber);
                        statement.setString(2, slotNumber);

                        if (statement.executeUpdate() != 1) {
                            throw new SQLException("Failed to assign waiting vehicle.");
                        }
                    }

                    try (PreparedStatement statement =
                                 connection.prepareStatement(removeQueueSQL)) {

                        statement.setString(1, waitingVehicleNumber);

                        if (statement.executeUpdate() != 1) {
                            throw new SQLException("Failed to remove waiting vehicle.");
                        }
                    }

                    try (PreparedStatement statement =
                                 connection.prepareStatement(historySQL)) {

                        statement.setString(1, waitingVehicleNumber);
                        statement.setString(2, slotNumber);

                        if (statement.executeUpdate() != 1) {
                            throw new SQLException("Failed to create parking history.");
                        }
                    }
                }

                connection.commit();

                System.out.println("Parking Duration: " + hours + " hour(s)");
                System.out.printf("Parking Payment: Rs. %.2f%n", payment);

                return payment;

            } catch (SQLException e) {

                connection.rollback();

                System.out.println("Vehicle exit transaction failed.");
                System.out.println(e.getMessage());

                return -1;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database transaction error.");
            e.printStackTrace();
            return -1;
        }
    }

    public void displayUnpaidPayments() {

        String sql = """
        SELECT p.payment_id,
               p.record_id,
               pr.vehicle_number,
               p.amount,
               p.payment_status
        FROM payments p
        JOIN parking_records pr
        ON p.record_id = pr.record_id
        WHERE p.payment_status = 'UNPAID'
        ORDER BY p.payment_id ASC
        """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            System.out.println("\n========== UNPAID PAYMENTS ==========");

            boolean found = false;

            while (resultSet.next()) {

                found = true;

                System.out.println("-------------------------------------");
                System.out.println("Payment ID   : " +
                        resultSet.getInt("payment_id"));
                System.out.println("Vehicle Number: " +
                        resultSet.getString("vehicle_number"));
                System.out.printf("Amount       : Rs. %.2f%n",
                        resultSet.getDouble("amount"));
                System.out.println("Status       : " +
                        resultSet.getString("payment_status"));
            }

            if (!found) {
                System.out.println("No unpaid payments found.");
            }

            System.out.println("=====================================");

        } catch (SQLException e) {
            System.out.println("Failed to retrieve unpaid payments.");
            e.printStackTrace();
        }
    }

    public boolean processPayment(int paymentId, String paymentMethod) {

        String sql = """
        UPDATE payments
        SET payment_status = 'PAID',
            payment_method = ?,
            payment_date = NOW()
        WHERE payment_id = ?
        AND payment_status = 'UNPAID'
        """;

        if (!paymentMethod.equalsIgnoreCase("CASH") &&
                !paymentMethod.equalsIgnoreCase("CARD")) {
            System.out.println("Invalid payment method.");
            return false;
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, paymentMethod.toUpperCase());
            statement.setInt(2, paymentId);

            if (statement.executeUpdate() > 0) {
                System.out.println("Payment completed successfully!");
                return true;
            }

            System.out.println("Payment not found or already paid.");
            return false;

        } catch (SQLException e) {
            System.out.println("Payment processing failed.");
            e.printStackTrace();
            return false;
        }
    }
    public void displayPaymentHistory() {

        String sql = """
        SELECT
            p.payment_id,
            pr.vehicle_number,
            p.amount,
            p.payment_status,
            p.payment_method,
            p.payment_date
        FROM payments p
        JOIN parking_records pr
        ON p.record_id = pr.record_id
        ORDER BY p.payment_id DESC
        """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            System.out.println("\n--------- PAYMENT HISTORY ---------");

            while (resultSet.next()) {

                System.out.println("-----------------------------------");
                System.out.println("Payment ID: " +
                        resultSet.getInt("payment_id"));

                System.out.println("Vehicle Number: " +
                        resultSet.getString("vehicle_number"));

                System.out.printf("Amount: Rs. %.2f%n",
                        resultSet.getDouble("amount"));

                System.out.println("Status: " +
                        resultSet.getString("payment_status"));

                System.out.println("Payment Method: " +
                        resultSet.getString("payment_method"));

                System.out.println("Payment Date: " +
                        resultSet.getString("payment_date"));
            }

            System.out.println("-----------------------------------");

        } catch (SQLException e) {
            System.out.println("Unable to display payment history.");
            e.printStackTrace();
        }
    }
    public void displayPaymentSummary() {

        String sql = """
        SELECT
            COUNT(*) AS total_payments,
            SUM(CASE WHEN payment_status = 'PAID'
                THEN 1 ELSE 0 END) AS paid_count,
            SUM(CASE WHEN payment_status = 'UNPAID'
                THEN 1 ELSE 0 END) AS unpaid_count,
            COALESCE(SUM(CASE WHEN payment_status = 'PAID'
                THEN amount ELSE 0 END), 0) AS total_revenue,
            COALESCE(SUM(CASE WHEN payment_status = 'UNPAID'
                THEN amount ELSE 0 END), 0) AS outstanding_amount
        FROM payments
        """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {

                System.out.println("\n===== PAYMENT SUMMARY =====");

                System.out.println("Total Payments: " +
                        resultSet.getInt("total_payments"));

                System.out.println("Paid Payments: " +
                        resultSet.getInt("paid_count"));

                System.out.println("Unpaid Payments: " +
                        resultSet.getInt("unpaid_count"));

                System.out.printf("Total Revenue: Rs. %.2f%n",
                        resultSet.getDouble("total_revenue"));

                System.out.printf("Outstanding Amount: Rs. %.2f%n",
                        resultSet.getDouble("outstanding_amount"));

                System.out.println("===========================");
            }

        } catch (SQLException e) {
            System.out.println("Unable to display payment summary.");
            e.printStackTrace();
        }
    }
    public void displayDailyRevenueReport() {

        String sql = """
        SELECT
            COUNT(*) AS payment_count,
            COALESCE(SUM(amount), 0) AS total_revenue
        FROM payments
        WHERE payment_status = 'PAID'
        AND DATE(payment_date) = CURDATE()
        """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {

                System.out.println("\n===== DAILY REVENUE REPORT =====");

                System.out.println("Date: " +
                        java.time.LocalDate.now());

                System.out.println("Completed Payments: " +
                        resultSet.getInt("payment_count"));

                System.out.printf("Total Revenue: Rs. %.2f%n",
                        resultSet.getDouble("total_revenue"));

                System.out.println("================================");
            }

        } catch (SQLException e) {
            System.out.println("Unable to generate daily revenue report.");
            e.printStackTrace();
        }
    }

    public void displayMonthlyRevenueReport() {

        String sql = """
        SELECT
            COUNT(*) AS payment_count,
            COALESCE(SUM(amount), 0) AS total_revenue
        FROM payments
        WHERE payment_status = 'PAID'
        AND YEAR(payment_date) = YEAR(CURDATE())
        AND MONTH(payment_date) = MONTH(CURDATE())
        """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {

                System.out.println("\n===== MONTHLY REVENUE REPORT =====");

                System.out.println("Month: " +
                        java.time.YearMonth.now());

                System.out.println("Completed Payments: " +
                        resultSet.getInt("payment_count"));

                System.out.printf("Total Revenue: Rs. %.2f%n",
                        resultSet.getDouble("total_revenue"));

                System.out.println("==================================");
            }

        } catch (SQLException e) {
            System.out.println("Unable to generate monthly revenue report.");
            e.printStackTrace();
        }
    }

    public void displayParkingHistory() {

        String sql = """
            SELECT record_id, vehicle_number, slot_number,
                   entry_time, exit_time, payment_amount
            FROM parking_records
            ORDER BY entry_time DESC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            System.out.println("\n============== PARKING HISTORY ==============");

            while (resultSet.next()) {
                System.out.println("---------------------------------------------");
                System.out.println("Record ID     : " + resultSet.getInt("record_id"));
                System.out.println("Vehicle Number: " + resultSet.getString("vehicle_number"));
                System.out.println("Parking Slot  : " + resultSet.getString("slot_number"));
                System.out.println("Entry Time    : " + resultSet.getTimestamp("entry_time"));
                System.out.println("Exit Time     : " + resultSet.getTimestamp("exit_time"));
                System.out.println("Payment       : Rs. " + resultSet.getDouble("payment_amount"));
            }

            System.out.println("=============================================");

        } catch (SQLException e) {
            System.out.println("Failed to retrieve parking history.");
            e.printStackTrace();
        }
    }
}