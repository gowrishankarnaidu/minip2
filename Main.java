import java.sql.*;
class DBConnection {
    String url="jdbc:mysql://localhost:3306/college";
    String username="root";
    String password="1234567";
    Connection con;
    DBConnection() throws Exception {
        con=DriverManager.getConnection(url,username,password);
    }
}
class Student {
    private int studentid;
    private String studentName;
    private int age;
    private String department;
    private String email;
    Student(int studentid,String studentName,int age,String department,String email) {
        this.studentid=studentid;
        this.studentName=studentName;
        this.age=age;
        this.department=department;
        this.email=email;
    }
    public int getstudentid() {
        return studentid;
    }
    public String getstudentName() {
        return studentName;
    }
    public int getage() {
        return age;
    }
    public String getdepartment() {
        return department;
    }
    public String getemail() {
        return email;
    }
    public void setid(int studentid) {
        this.studentid=studentid;
    }
    public void setname(String studentName) {
        this.studentName=studentName;
    }
    public void setage(int age) {
        this.age=age;
    }
    public void setdep(String department) {
        this.department=department;
    }
    public void setemail(String email) {
        this.email=email;
    }
}
class StudentDao {
    public void insertstudent(Student s) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="INSERT INTO student VALUES(?,?,?,?,?)";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setInt(1,s.getstudentid());
        ps.setString(2,s.getstudentName());
        ps.setInt(3,s.getage());
        ps.setString(4,s.getdepartment());
        ps.setString(5,s.getemail());
        ps.executeUpdate();
        System.out.println("Student Inserted Successfully");
        con.close();
    }
    public void displayStudents() throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query1="SELECT * FROM student";
        PreparedStatement ps=con.prepareStatement(query1);
        ResultSet rs=ps.executeQuery();
        while(rs.next()) {
            System.out.println("Student ID: "+rs.getInt("studentid"));
            System.out.println("Student Name: "+rs.getString("studentName"));
            System.out.println("Age: "+rs.getInt("age"));
            System.out.println("Department: "+rs.getString("department"));
            System.out.println("Email: "+rs.getString("email"));
        }
    }
}
class Main {
    public static void main(String[] args) {
        try {
            StudentDao dao=new StudentDao();
            Student s1=new Student(101,"Gowri",20,"CSE","gowri@gmail.com");
            Student s2=new Student(102,"Ravi",21,"ECE","ravi@gmail.com");
            dao.insertstudent(s1);
            dao.insertstudent(s2);
            System.out.println("\nAll Student Details");
            dao.displayStudents();
        }
        catch(Exception e) {
            System.out.println(e);
        }
    }
}