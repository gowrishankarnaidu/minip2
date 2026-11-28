import java.sql.*;
class EmployeeService{
EmployeeDAO dao;
EmployeeService() throws SQLException{
dao=new EmployeeDAO();
}
void add(Employee e) throws SQLException{
dao.add(e);
}
void view() throws SQLException{
dao.view();
}
void search(int id) throws SQLException{
dao.search(id);
}
void update(int id,String name,String dept,String email) throws SQLException{
dao.update(id,name,dept,email);
}
void updateSalary(int id,double salary) throws SQLException{
dao.updateSalary(id,salary);
}
void delete(int id) throws SQLException{
dao.delete(id);
}
void department(String dept) throws SQLException{
dao.department(dept);
}
void highest() throws SQLException{
dao.highest();
}
void average() throws SQLException{
dao.average();
}
void close() throws SQLException{
dao.close();
}
}