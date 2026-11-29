import java.sql.*;
import java.util.Scanner;

class DBConnection {
    Connection con;

    DBConnection() throws Exception {
        con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/college", "root", "1234567");
    }
}

class StudentResult {
    private int resultId;
    private int studentId;
    private String studentName;
    private String subject;
    private int marks;
    private String result;

    StudentResult(int resultId, int studentId, String studentName,
                  String subject, int marks) {
        this.resultId = resultId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.subject = subject;
        this.marks = marks;
        this.result = marks >= 40 ? "Pass" : "Fail";
    }

    public int getResultId() {
        return resultId;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getSubject() {
        return subject;
    }

    public int getMarks() {
        return marks;
    }

    public String getResult() {
        return result;
    }

    public void setMarks(int marks) {
        this.marks = marks;
        this.result = marks >= 40 ? "Pass" : "Fail";
    }

    public void displayDetails() {
        System.out.println("Student Name: " + studentName);
        System.out.println("Subject: " + subject);
        System.out.println("Marks: " + marks);
        System.out.println("Result: " + result);
    }
}

interface ResultOperations {
    void insertResult(StudentResult s) throws Exception;
    void retrieveResult(int studentId) throws Exception;
    void updateMarks(int resultId, int marks) throws Exception;
}

class ResultDAO implements ResultOperations {
    Connection con;

    ResultDAO(Connection con) {
        this.con = con;
    }

    public void insertResult(StudentResult s) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO exam_results VALUES(?,?,?,?,?,?)");

        ps.setInt(1, s.getResultId());
        ps.setInt(2, s.getStudentId());
        ps.setString(3, s.getStudentName());
        ps.setString(4, s.getSubject());
        ps.setInt(5, s.getMarks());
        ps.setString(6, s.getResult());

        ps.executeUpdate();
        System.out.println("Result Inserted Successfully");
    }

    public void retrieveResult(int studentId) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "SELECT * FROM exam_results WHERE studentId=?");

        ps.setInt(1, studentId);
        ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {
            found = true;
            System.out.println("Result ID: " + rs.getInt("resultId"));
            System.out.println("Student Name: " + rs.getString("studentName"));
            System.out.println("Subject: " + rs.getString("subject"));
            System.out.println("Marks: " + rs.getInt("marks"));
            System.out.println("Result: " + rs.getString("result"));
            System.out.println("-------------------------");
        }

        if (!found) {
            System.out.println("Student Result Not Found");
        }
    }

    public void updateMarks(int resultId, int marks) throws Exception {
        String result = marks >= 40 ? "Pass" : "Fail";

        PreparedStatement ps = con.prepareStatement(
            "UPDATE exam_results SET marks=?,result=? WHERE resultId=?");

        ps.setInt(1, marks);
        ps.setString(2, result);
        ps.setInt(3, resultId);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Marks Updated Successfully");
        } else {
            System.out.println("Result ID Not Found");
        }
    }

    void displayAbove80() throws Exception {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(
            "SELECT * FROM exam_results WHERE marks>80");

        while (rs.next()) {
            System.out.println(rs.getString("studentName") + " " +
                rs.getString("subject") + " " +
                rs.getInt("marks"));
        }
    }

    void averageMarks() throws Exception {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(
            "SELECT AVG(marks) AS averageMarks FROM exam_results");

        if (rs.next()) {
            System.out.println("Average Marks: " +
                rs.getDouble("averageMarks"));
        }
    }

    void highestMarks() throws Exception {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(
            "SELECT MAX(marks) AS highestMarks FROM exam_results");

        if (rs.next()) {
            System.out.println("Highest Marks: " +
                rs.getInt("highestMarks"));
        }
    }

    void deleteResult(int resultId) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "DELETE FROM exam_results WHERE resultId=?");

        ps.setInt(1, resultId);

        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Result Deleted Successfully");
        } else {
            System.out.println("Result ID Not Found");
        }
    }
}

class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            DBConnection db = new DBConnection();
            ResultDAO dao = new ResultDAO(db.con);

            int choice;

            do {
                System.out.println("\n1. Insert Student Result");
                System.out.println("2. Retrieve Result Using Student ID");
                System.out.println("3. Update Marks");
                System.out.println("4. Display Students Above 80 Marks");
                System.out.println("5. Calculate Average Marks");
                System.out.println("6. Display Highest Marks");
                System.out.println("7. Delete Result");
                System.out.println("8. Exit");
                System.out.print("Enter Choice: ");

                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        System.out.print("Enter Result ID: ");
                        int rid = sc.nextInt();

                        System.out.print("Enter Student ID: ");
                        int sid = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Student Name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter Subject: ");
                        String subject = sc.nextLine();

                        System.out.print("Enter Marks: ");
                        int marks = sc.nextInt();

                        StudentResult s = new StudentResult(
                            rid, sid, name, subject, marks);

                        dao.insertResult(s);
                        break;

                    case 2:
                        System.out.print("Enter Student ID: ");
                        int searchId = sc.nextInt();
                        dao.retrieveResult(searchId);
                        break;

                    case 3:
                        System.out.print("Enter Result ID: ");
                        int updateId = sc.nextInt();

                        System.out.print("Enter New Marks: ");
                        int newMarks = sc.nextInt();

                        dao.updateMarks(updateId, newMarks);
                        break;

                    case 4:
                        dao.displayAbove80();
                        break;

                    case 5:
                        dao.averageMarks();
                        break;

                    case 6:
                        dao.highestMarks();
                        break;

                    case 7:
                        System.out.print("Enter Result ID: ");
                        int deleteId = sc.nextInt();

                        dao.deleteResult(deleteId);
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

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}