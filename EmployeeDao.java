import java.sql.*;
class EmployeeDAO{
Connection con;
EmployeeDAO() throws SQLException{
con=DBConnection.getConnection();
Statement st=con.createStatement();
st.executeUpdate("CREATE TABLE IF NOT EXISTS employees(id INT PRIMARY KEY,name VARCHAR(100),department VARCHAR(100),email VARCHAR(100),salary DOUBLE)");
}
void add(Employee e) throws SQLException{
PreparedStatement ps=con.prepareStatement("INSERT INTO employees VALUES(?,?,?,?,?)");
ps.setInt(1,e.id);
ps.setString(2,e.name);
ps.setString(3,e.department);
ps.setString(4,e.email);
ps.setDouble(5,e.salary);
ps.executeUpdate();
System.out.println("Employee Added Successfully");
}
void view() throws SQLException{
ResultSet rs=con.createStatement().executeQuery("SELECT * FROM employees");
while(rs.next()){
System.out.println(rs.getInt(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getString(4)+" "+rs.getDouble(5));
}
}
void search(int id) throws SQLException{
PreparedStatement ps=con.prepareStatement("SELECT * FROM employees WHERE id=?");
ps.setInt(1,id);
ResultSet rs=ps.executeQuery();
if(rs.next()){
System.out.println(rs.getInt(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getString(4)+" "+rs.getDouble(5));
}else System.out.println("Employee Not Found");
}
void update(int id,String name,String dept,String email) throws SQLException{
PreparedStatement ps=con.prepareStatement("UPDATE employees SET name=?,department=?,email=? WHERE id=?");
ps.setString(1,name);
ps.setString(2,dept);
ps.setString(3,email);
ps.setInt(4,id);
if(ps.executeUpdate()>0)System.out.println("Employee Details Updated");
else System.out.println("Employee Not Found");
}
void updateSalary(int id,double salary) throws SQLException{
PreparedStatement ps=con.prepareStatement("UPDATE employees SET salary=? WHERE id=?");
ps.setDouble(1,salary);
ps.setInt(2,id);
if(ps.executeUpdate()>0)System.out.println("Salary Updated Successfully");
else System.out.println("Employee Not Found");
}
void delete(int id) throws SQLException{
PreparedStatement ps=con.prepareStatement("DELETE FROM employees WHERE id=?");
ps.setInt(1,id);
if(ps.executeUpdate()>0)System.out.println("Employee Deleted Successfully");
else System.out.println("Employee Not Found");
}
void department(String dept) throws SQLException{
PreparedStatement ps=con.prepareStatement("SELECT * FROM employees WHERE department=?");
ps.setString(1,dept);
ResultSet rs=ps.executeQuery();
while(rs.next()){
System.out.println(rs.getInt(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getString(4)+" "+rs.getDouble(5));
}
}
void highest() throws SQLException{
ResultSet rs=con.createStatement().executeQuery("SELECT * FROM employees ORDER BY salary DESC LIMIT 1");
if(rs.next())System.out.println(rs.getInt(1)+" "+rs.getString(2)+" "+rs.getDouble(5));
else System.out.println("No Employees Found");
}
void average() throws SQLException{
ResultSet rs=con.createStatement().executeQuery("SELECT AVG(salary) FROM employees");
if(rs.next())System.out.println("Average Salary: "+rs.getDouble(1));
}
void close() throws SQLException{
con.close();
}
}