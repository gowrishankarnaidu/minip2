import java.sql.*;
import java.util.*;

class DBConnection {
    Connection con;

    DBConnection() throws Exception {
        con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/company", "root", "1234567");
    }
}

class Employee {
    private int employeeId;
    private String employeeName;
    private String department;
    private double salary;

    Employee(int employeeId, String employeeName, String department, double salary) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.department = department;
        this.salary = salary;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getDepartment() {
        return department;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public void display() {
        System.out.println("Employee ID: " + employeeId);
        System.out.println("Employee Name: " + employeeName);
        System.out.println("Department: " + department);
        System.out.println("Salary: " + salary);
    }
}

class EmployeeDAO {
    Connection con;
    HashMap<Integer, Employee> map = new HashMap<>();

    EmployeeDAO(Connection con) {
        this.con = con;
    }

    void loadEmployees() throws Exception {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM employees");

        while (rs.next()) {
            Employee e = new Employee(
                rs.getInt("employee_id"),
                rs.getString("employee_name"),
                rs.getString("department"),
                rs.getDouble("salary"));

            map.put(e.getEmployeeId(), e);
        }

        System.out.println("Employees Loaded Successfully");
    }

    void addEmployee(Employee e) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO employees VALUES(?,?,?,?)");

        ps.setInt(1, e.getEmployeeId());
        ps.setString(2, e.getEmployeeName());
        ps.setString(3, e.getDepartment());
        ps.setDouble(4, e.getSalary());

        ps.executeUpdate();
        map.put(e.getEmployeeId(), e);

        System.out.println("Employee Added Successfully");
    }

    void displayEmployees() {
        for (Map.Entry<Integer, Employee> entry : map.entrySet()) {
            System.out.println("\nKey: " + entry.getKey());
            entry.getValue().display();
            System.out.println("-------------------------");
        }
    }

    void searchEmployee(int id) {
        Employee e = map.get(id);

        if (e != null) {
            e.display();
        } else {
            System.out.println("Employee Not Found");
        }
    }

    void checkEmployee(int id) {
        if (map.containsKey(id)) {
            System.out.println("Employee ID Exists");
        } else {
            System.out.println("Employee ID Does Not Exist");
        }
    }

    void updateSalary(int id, double salary) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "UPDATE employees SET salary=? WHERE employee_id=?");

        ps.setDouble(1, salary);
        ps.setInt(2, id);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            Employee e = map.get(id);
            if (e != null) {
                e.setSalary(salary);
            }
            System.out.println("Salary Updated Successfully");
        } else {
            System.out.println("Employee Not Found");
        }
    }

    void removeEmployee(int id) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "DELETE FROM employees WHERE employee_id=?");

        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            map.remove(id);
            System.out.println("Employee Removed Successfully");
        } else {
            System.out.println("Employee Not Found");
        }
    }

    void displayByDepartment(String department) {
        boolean found = false;

        for (Employee e : map.values()) {
            if (e.getDepartment().equalsIgnoreCase(department)) {
                e.display();
                System.out.println("-------------------------");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No Employees Found in This Department");
        }
    }
}

class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            DBConnection db = new DBConnection();
            EmployeeDAO dao = new EmployeeDAO(db.con);

            dao.loadEmployees();

            int choice;

            do {
                System.out.println("\n1. Add Employee");
                System.out.println("2. Display All Employees");
                System.out.println("3. Search Employee");
                System.out.println("4. Check Employee ID");
                System.out.println("5. Update Salary");
                System.out.println("6. Remove Employee");
                System.out.println("7. Display By Department");
                System.out.println("8. Exit");
                System.out.print("Enter Choice: ");

                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        System.out.print("Enter Employee ID: ");
                        int id = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Employee Name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter Department: ");
                        String department = sc.nextLine();

                        System.out.print("Enter Salary: ");
                        double salary = sc.nextDouble();

                        Employee e = new Employee(id, name, department, salary);
                        dao.addEmployee(e);
                        break;

                    case 2:
                        dao.displayEmployees();
                        break;

                    case 3:
                        System.out.print("Enter Employee ID: ");
                        int searchId = sc.nextInt();
                        dao.searchEmployee(searchId);
                        break;

                    case 4:
                        System.out.print("Enter Employee ID: ");
                        int checkId = sc.nextInt();
                        dao.checkEmployee(checkId);
                        break;

                    case 5:
                        System.out.print("Enter Employee ID: ");
                        int updateId = sc.nextInt();

                        System.out.print("Enter New Salary: ");
                        double newSalary = sc.nextDouble();

                        dao.updateSalary(updateId, newSalary);
                        break;

                    case 6:
                        System.out.print("Enter Employee ID: ");
                        int deleteId = sc.nextInt();
                        dao.removeEmployee(deleteId);
                        break;

                    case 7:
                        sc.nextLine();
                        System.out.print("Enter Department: ");
                        String dept = sc.nextLine();
                        dao.displayByDepartment(dept);
                        break;

                    case 8:
                        System.out.println("Exiting...");
                        break;

                    default:
                        System.out.println("Invalid Choice");
                }

            } while (choice != 8);

            db.con.close();
            sc.close();

        } catch (Exception ex) {
            System.out.println(ex);
        }
    }
}