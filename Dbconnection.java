import java.sql.*;
class DBConnection{
public static Connection getConnection() throws SQLException{
String url="jdbc:mysql://localhost:3306/college";
String username="root";
String password="1234567";
return DriverManager.getConnection(url,username,password);
}
}