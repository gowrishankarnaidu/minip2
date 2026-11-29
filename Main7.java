import java.sql.*;
import java.util.Scanner;

class DBConnection {
    Connection con;

    DBConnection() throws Exception {
        con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/company", "root", "1234567");
    }
}

class Department {
    private int departmentId;
    private String departmentName;

    Department(int departmentId, String departmentName) {
        this.departmentId = departmentId;
        this.departmentName = departmentName;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }
}

class Employee {
    private int employeeId;
    private String employeeName;
    private double salary;
    private Department department;

    Employee(int employeeId, String employeeName, double salary, Department department) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.salary = salary;
        this.department = department;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public double getSalary() {
        return salary;
    }

    public Department getDepartment() {
        return department;
    }

    public double calculateBonus() {
        return salary * 0.05;
    }

    public String getEmployeeType() {
        return "Employee";
    }
}

class Developer extends Employee {
    Developer(int id, String name, double salary, Department department) {
        super(id, name, salary, department);
    }

    @Override
    public double calculateBonus() {
        return getSalary() * 0.15;
    }

    @Override
    public String getEmployeeType() {
        return "Developer";
    }
}

class Tester extends Employee {
    Tester(int id, String name, double salary, Department department) {
        super(id, name, salary, department);
    }

    @Override
    public double calculateBonus() {
        return getSalary() * 0.10;
    }

    @Override
    public String getEmployeeType() {
        return "Tester";
    }
}

class Manager extends Employee {
    Manager(int id, String name, double salary, Department department) {
        super(id, name, salary, department);
    }

    @Override
    public double calculateBonus() {
        return getSalary() * 0.20;
    }

    @Override
    public String getEmployeeType() {
        return "Manager";
    }
}

class EmployeeDAO {
    Connection con;

    EmployeeDAO(Connection con) {
        this.con = con;
    }

    void addDepartment(Department d) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO departments VALUES(?,?)");
        ps.setInt(1, d.getDepartmentId());
        ps.setString(2, d.getDepartmentName());
        ps.executeUpdate();
        System.out.println("Department Added Successfully");
    }

    void addEmployee(Employee e) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO employees VALUES(?,?,?,?,?)");
        ps.setInt(1, e.getEmployeeId());
        ps.setString(2, e.getEmployeeName());
        ps.setDouble(3, e.getSalary());
        ps.setInt(4, e.getDepartment().getDepartmentId());
        ps.setString(5, e.getEmployeeType());
        ps.executeUpdate();
        System.out.println("Employee Added Successfully");
        System.out.println("Employee Bonus: " + e.calculateBonus());
    }

    void searchEmployee(int id) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "SELECT e.*,d.departmentName FROM employees e " +
            "JOIN departments d ON e.departmentId=d.departmentId " +
            "WHERE e.employeeId=?");
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            System.out.println("Employee ID: " + rs.getInt("employeeId"));
            System.out.println("Employee Name: " + rs.getString("employeeName"));
            System.out.println("Salary: " + rs.getDouble("salary"));
            System.out.println("Department: " + rs.getString("departmentName"));
            System.out.println("Employee Type: " + rs.getString("employeeType"));
        } else {
            System.out.println("Employee Not Found");
        }
    }

    void viewEmployees() throws Exception {
        String sql = "SELECT e.employeeId,e.employeeName,e.salary," +
                     "e.employeeType,d.departmentName " +
                     "FROM employees e JOIN departments d " +
                     "ON e.departmentId=d.departmentId " +
                     "ORDER BY d.departmentName";

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            System.out.println("Employee ID: " + rs.getInt("employeeId"));
            System.out.println("Employee Name: " + rs.getString("employeeName"));
            System.out.println("Salary: " + rs.getDouble("salary"));
            System.out.println("Department: " + rs.getString("departmentName"));
            System.out.println("Employee Type: " + rs.getString("employeeType"));
            System.out.println("-------------------------");
        }
    }

    void viewDepartments() throws Exception {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(
            "SELECT * FROM departments ORDER BY departmentName");

        while (rs.next()) {
            System.out.println("\nDepartment: " + rs.getString("departmentName"));

            PreparedStatement ps = con.prepareStatement(
                "SELECT employeeId,employeeName,salary,employeeType " +
                "FROM employees WHERE departmentId=?");
            ps.setInt(1, rs.getInt("departmentId"));
            ResultSet er = ps.executeQuery();

            while (er.next()) {
                System.out.println(er.getInt("employeeId") + " " +
                    er.getString("employeeName") + " " +
                    er.getString("employeeType") + " " +
                    er.getDouble("salary"));
            }
        }
    }
}

class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            DBConnection db = new DBConnection();
            EmployeeDAO dao = new EmployeeDAO(db.con);

            int choice;

            do {
                System.out.println("\n1. Add Department");
                System.out.println("2. Add Developer");
                System.out.println("3. Add Tester");
                System.out.println("4. Add Manager");
                System.out.println("5. Search Employee");
                System.out.println("6. Display All Employees");
                System.out.println("7. Display Employees Department-wise");
                System.out.println("8. Exit");
                System.out.print("Enter Choice: ");
                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        System.out.print("Enter Department ID: ");
                        int did = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Department Name: ");
                        String dname = sc.nextLine();
                        Department d = new Department(did, dname);
                        dao.addDepartment(d);
                        break;

                    case 2:
                    case 3:
                    case 4:
                        System.out.print("Enter Employee ID: ");
                        int eid = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Employee Name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter Salary: ");
                        double salary = sc.nextDouble();

                        System.out.print("Enter Department ID: ");
                        int deptId = sc.nextInt();

                        Department dept = new Department(deptId, "");

                        Employee e;

                        if (choice == 2) {
                            e = new Developer(eid, name, salary, dept);
                        } else if (choice == 3) {
                            e = new Tester(eid, name, salary, dept);
                        } else {
                            e = new Manager(eid, name, salary, dept);
                        }

                        dao.addEmployee(e);
                        break;

                    case 5:
                        System.out.print("Enter Employee ID: ");
                        int searchId = sc.nextInt();
                        dao.searchEmployee(searchId);
                        break;

                    case 6:
                        dao.viewEmployees();
                        break;

                    case 7:
                        dao.viewDepartments();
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