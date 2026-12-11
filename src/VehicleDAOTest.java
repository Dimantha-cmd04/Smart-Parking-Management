public class VehicleDAOTest {
    public static void main(String[] args) {

        VehicleDAO vehicleDAO = new VehicleDAO();

        boolean result = vehicleDAO.saveVehicle(
                "ABC-1234",
                "Dimantha",
                "Car"
        );

        if (result) {
            System.out.println("Vehicle saved successfully!");
        } else {
            System.out.println("Vehicle saving failed!");
        }
    }
}