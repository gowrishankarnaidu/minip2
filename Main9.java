import java.sql.*;
import java.util.Scanner;
class DBConnection {
    Connection con;

    DBConnection() throws Exception {
        con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/rental", "root", "1234567");
    }
}

abstract class Vehicle {
    private int vehicleId;
    private String vehicleName;
    private double rentPerDay;
    private String availability;

    Vehicle(int vehicleId, String vehicleName, double rentPerDay,
            String availability) {
        this.vehicleId = vehicleId;
        this.vehicleName = vehicleName;
        this.rentPerDay = rentPerDay;
        this.availability = availability;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public String getVehicleName() {
        return vehicleName;
    }

    public double getRentPerDay() {
        return rentPerDay;
    }

    public String getAvailability() {
        return availability;
    }

    abstract double calculateRent(int days);

    abstract String getVehicleType();
}

class Car extends Vehicle {
    Car(int id, String name, double rent, String availability) {
        super(id, name, rent, availability);
    }

    @Override
    double calculateRent(int days) {
        return getRentPerDay() * days;
    }

    @Override
    String getVehicleType() {
        return "Car";
    }
}

class Bike extends Vehicle {
    Bike(int id, String name, double rent, String availability) {
        super(id, name, rent, availability);
    }

    @Override
    double calculateRent(int days) {
        return getRentPerDay() * days;
    }

    @Override
    String getVehicleType() {
        return "Bike";
    }
}

class Truck extends Vehicle {
    Truck(int id, String name, double rent, String availability) {
        super(id, name, rent, availability);
    }

    @Override
    double calculateRent(int days) {
        return getRentPerDay() * days;
    }

    @Override
    String getVehicleType() {
        return "Truck";
    }
}

class VehicleDAO {
    Connection con;

    VehicleDAO(Connection con) {
        this.con = con;
    }

    void addVehicle(Vehicle v) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO vehicles VALUES(?,?,?,?,?)");

        ps.setInt(1, v.getVehicleId());
        ps.setString(2, v.getVehicleName());
        ps.setString(3, v.getVehicleType());
        ps.setDouble(4, v.getRentPerDay());
        ps.setString(5, v.getAvailability());

        ps.executeUpdate();
        System.out.println("Vehicle Added Successfully");
    }

    void viewAvailableVehicles() throws Exception {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(
            "SELECT * FROM vehicles WHERE availability='Available'");

        while (rs.next()) {
            System.out.println("Vehicle ID: " + rs.getInt("vehicleId"));
            System.out.println("Vehicle Name: " + rs.getString("vehicleName"));
            System.out.println("Vehicle Type: " + rs.getString("vehicleType"));
            System.out.println("Rent Per Day: " + rs.getDouble("rentPerDay"));
            System.out.println("Availability: " + rs.getString("availability"));
            System.out.println("-------------------------");
        }
    }

    void searchVehicle(int id) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "SELECT * FROM vehicles WHERE vehicleId=?");

        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            System.out.println("Vehicle ID: " + rs.getInt("vehicleId"));
            System.out.println("Vehicle Name: " + rs.getString("vehicleName"));
            System.out.println("Vehicle Type: " + rs.getString("vehicleType"));
            System.out.println("Rent Per Day: " + rs.getDouble("rentPerDay"));
            System.out.println("Availability: " + rs.getString("availability"));
        } else {
            System.out.println("Vehicle Not Found");
        }
    }

    void updateAvailability(int id, String status) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "UPDATE vehicles SET availability=? WHERE vehicleId=?");

        ps.setString(1, status);
        ps.setInt(2, id);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Vehicle Availability Updated");
        } else {
            System.out.println("Vehicle Not Found");
        }
    }

    void deleteVehicle(int id) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "DELETE FROM vehicles WHERE vehicleId=?");

        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Vehicle Deleted Successfully");
        } else {
            System.out.println("Vehicle Not Found");
        }
    }
}

class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            DBConnection db = new DBConnection();
            VehicleDAO dao = new VehicleDAO(db.con);

            int choice;

            do {
                System.out.println("\n1. Add Car");
                System.out.println("2. Add Bike");
                System.out.println("3. Add Truck");
                System.out.println("4. Display Available Vehicles");
                System.out.println("5. Search Vehicle");
                System.out.println("6. Rent Vehicle");
                System.out.println("7. Return Vehicle");
                System.out.println("8. Delete Vehicle");
                System.out.println("9. Exit");
                System.out.print("Enter Choice: ");

                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                    case 2:
                    case 3:
                        System.out.print("Enter Vehicle ID: ");
                        int id = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Vehicle Name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter Rent Per Day: ");
                        double rent = sc.nextDouble();

                        Vehicle v;

                        if (choice == 1) {
                            v = new Car(id, name, rent, "Available");
                        } else if (choice == 2) {
                            v = new Bike(id, name, rent, "Available");
                        } else {
                            v = new Truck(id, name, rent, "Available");
                        }

                        dao.addVehicle(v);
                        break;

                    case 4:
                        dao.viewAvailableVehicles();
                        break;

                    case 5:
                        System.out.print("Enter Vehicle ID: ");
                        int searchId = sc.nextInt();
                        dao.searchVehicle(searchId);
                        break;

                    case 6:
                        System.out.print("Enter Vehicle ID: ");
                        int rentId = sc.nextInt();

                        System.out.print("Enter Rental Days: ");
                        int days = sc.nextInt();

                        PreparedStatement ps = db.con.prepareStatement(
                            "SELECT * FROM vehicles WHERE vehicleId=? AND availability='Available'");
                        ps.setInt(1, rentId);
                        ResultSet rs = ps.executeQuery();

                        if (rs.next()) {
                            String type = rs.getString("vehicleType");
                            String vehicleName = rs.getString("vehicleName");
                            double dailyRent = rs.getDouble("rentPerDay");

                            Vehicle rentedVehicle;

                            if (type.equalsIgnoreCase("Car")) {
                                rentedVehicle = new Car(rentId, vehicleName,
                                    dailyRent, "Available");
                            } else if (type.equalsIgnoreCase("Bike")) {
                                rentedVehicle = new Bike(rentId, vehicleName,
                                    dailyRent, "Available");
                            } else {
                                rentedVehicle = new Truck(rentId, vehicleName,
                                    dailyRent, "Available");
                            }

                            System.out.println("Total Rent: " +
                                rentedVehicle.calculateRent(days));

                            dao.updateAvailability(rentId, "Rented");
                        } else {
                            System.out.println("Vehicle Not Available");
                        }
                        break;

                    case 7:
                        System.out.print("Enter Vehicle ID: ");
                        int returnId = sc.nextInt();
                        dao.updateAvailability(returnId, "Available");
                        break;

                    case 8:
                        System.out.print("Enter Vehicle ID: ");
                        int deleteId = sc.nextInt();
                        dao.deleteVehicle(deleteId);
                        break;

                    case 9:
                        System.out.println("Exiting...");
                        break;

                    default:
                        System.out.println("Invalid Choice");
                }

            } while (choice != 9);

            db.con.close();
            sc.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}