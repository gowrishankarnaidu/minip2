
import java.sql.*;
class DBConnection {
    String url="jdbc:mysql://localhost:3306/company";
    String username="root";
    String password="1234567";
    Connection con;
    DBConnection() throws Exception {
        con=DriverManager.getConnection(url,username,password);
    }
}
class Employee {
    private int employeeId;
    private String employeeName;
    private String designation;
    private double salary;
    private String department;
    Employee(int employeeId,String employeeName,String designation,double salary,String department) {
        this.employeeId=employeeId;
        this.employeeName=employeeName;
        this.designation=designation;
        this.salary=salary;
        this.department=department;
    }
    public int getEmployeeId() {
        return employeeId;
    }
    public String getEmployeeName() {
        return employeeName;
    }
    public String getDesignation() {
        return designation;
    }
    public double getSalary() {
        return salary;
    }
    public String getDepartment() {
        return department;
    }
    public void setSalary(double salary) {
        this.salary=salary;
    }
}
class EmployeeDAO {
    public void insertEmployee(Employee e) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="INSERT INTO employees VALUES(?,?,?,?,?)";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setInt(1,e.getEmployeeId());
        ps.setString(2,e.getEmployeeName());
        ps.setString(3,e.getDesignation());
        ps.setDouble(4,e.getSalary());
        ps.setString(5,e.getDepartment());
        ps.executeUpdate();
        System.out.println("Employee Inserted Successfully");
        con.close();
    }
    public void searchEmployee(int id) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="SELECT * FROM employees WHERE employeeId=?";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setInt(1,id);
        ResultSet rs=ps.executeQuery();
        if(rs.next()) {
            System.out.println("Employee ID: "+rs.getInt("employeeId"));
            System.out.println("Employee Name: "+rs.getString("employeeName"));
            System.out.println("Designation: "+rs.getString("designation"));
            System.out.println("Salary: "+rs.getDouble("salary"));
            System.out.println("Department: "+rs.getString("department"));
        }
        else {
            System.out.println("Employee Not Found");
        }
        con.close();
    }
    public void updateSalary(int id,double salary) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="UPDATE employees SET salary=? WHERE employeeId=?";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setDouble(1,salary);
        ps.setInt(2,id);
        int rows=ps.executeUpdate();
        if(rows>0)
            System.out.println("Salary Updated Successfully");
        else
            System.out.println("Employee Not Found");
        con.close();
    }
    public void updateSalary(int id,double percentage,boolean increment) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="UPDATE employees SET salary=salary+(salary*?/100) WHERE employeeId=?";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setDouble(1,percentage);
        ps.setInt(2,id);
        int rows=ps.executeUpdate();
        if(rows>0)
            System.out.println("Salary Increased by "+percentage+"%");
        else
            System.out.println("Employee Not Found");
        con.close();
    }
}
class Main1{
    public static void main(String[] args) {
        try {
            EmployeeDAO dao=new EmployeeDAO();
            Employee e1=new Employee(101,"Gowri","Developer",30000,"CSE");
            Employee e2=new Employee(102,"Ravi","Tester",25000,"Testing");
            dao.insertEmployee(e1);
            dao.insertEmployee(e2);
            System.out.println("\nSearch Employee");
            dao.searchEmployee(101);
            System.out.println("\nUpdate Salary");
            dao.updateSalary(101,40000);
            System.out.println("\nIncrease Salary by Percentage");
            dao.updateSalary(102,10,true);
            System.out.println("\nUpdated Employee Details");
            dao.searchEmployee(101);
            dao.searchEmployee(102);
        }
        catch(Exception e) {
            System.out.println(e);
        }
    }
}