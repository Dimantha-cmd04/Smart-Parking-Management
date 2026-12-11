import java.util.Scanner;

public class VehicleSearchTest {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        VehicleDAO vehicleDAO = new VehicleDAO();

        System.out.print("Enter Vehicle Number: ");
        String vehicleNumber = scanner.nextLine();

        vehicleDAO.searchVehicle(vehicleNumber);

        scanner.close();
    }
}
