import java.sql.*;
import java.util.Scanner;

class DBConnection{
    Connection con;
    DBConnection() throws Exception{
        con=DriverManager.getConnection("jdbc:mysql://localhost:3306/library","root","1234567");
    }
}

abstract class LibraryMember{
    int memberId;
    String memberName;

    LibraryMember(int memberId,String memberName){
        this.memberId=memberId;
        this.memberName=memberName;
    }

    abstract int calculateBorrowLimit();
    abstract String getMemberType();
}

class StudentMember extends LibraryMember{
    StudentMember(int id,String name){
        super(id,name);
    }

    int calculateBorrowLimit(){
        return 3;
    }

    String getMemberType(){
        return "Student";
    }
}

class FacultyMember extends LibraryMember{
    FacultyMember(int id,String name){
        super(id,name);
    }

    int calculateBorrowLimit(){
        return 5;
    }

    String getMemberType(){
        return "Faculty";
    }
}

class Book{
    int bookId;
    String bookName;
    String author;
    int availableCopies;

    Book(int id,String name,String author,int copies){
        this.bookId=id;
        this.bookName=name;
        this.author=author;
        this.availableCopies=copies;
    }
}

class LibraryDAO{
    Connection con;

    LibraryDAO() throws Exception{
        DBConnection db=new DBConnection();
        con=db.con;
    }

    void addBook(Book b) throws Exception{
        String sql="INSERT INTO books VALUES(?,?,?,?)";
        PreparedStatement ps=con.prepareStatement(sql);
        ps.setInt(1,b.bookId);
        ps.setString(2,b.bookName);
        ps.setString(3,b.author);
        ps.setInt(4,b.availableCopies);
        ps.executeUpdate();
        System.out.println("Book added successfully");
    }

    void viewBooks() throws Exception{
        String sql="SELECT * FROM books";
        PreparedStatement ps=con.prepareStatement(sql);
        ResultSet rs=ps.executeQuery();

        while(rs.next()){
            System.out.println(rs.getInt("bookId")+" "+rs.getString("bookName")+" "+rs.getString("author")+" "+rs.getInt("availableCopies"));
        }
    }

    void registerMember(LibraryMember m) throws Exception{
        String sql="INSERT INTO members VALUES(?,?,?)";
        PreparedStatement ps=con.prepareStatement(sql);
        ps.setInt(1,m.memberId);
        ps.setString(2,m.memberName);
        ps.setString(3,m.getMemberType());
        ps.executeUpdate();
        System.out.println("Member registered successfully");
        System.out.println("Borrow limit: "+m.calculateBorrowLimit());
    }

    void searchBook(int id) throws Exception{
        String sql="SELECT * FROM books WHERE bookId=?";
        PreparedStatement ps=con.prepareStatement(sql);
        ps.setInt(1,id);
        ResultSet rs=ps.executeQuery();

        if(rs.next()){
            System.out.println(rs.getInt("bookId")+" "+rs.getString("bookName")+" "+rs.getString("author")+" "+rs.getInt("availableCopies"));
        }else{
            System.out.println("Book not found");
        }
    }

    void issueBook(int id) throws Exception{
        String sql="UPDATE books SET availableCopies=availableCopies-1 WHERE bookId=? AND availableCopies>0";
        PreparedStatement ps=con.prepareStatement(sql);
        ps.setInt(1,id);
        int rows=ps.executeUpdate();

        if(rows>0){
            System.out.println("Book issued successfully");
        }else{
            System.out.println("Book not found or no copies available");
        }
    }

    void returnBook(int id) throws Exception{
        String sql="UPDATE books SET availableCopies=availableCopies+1 WHERE bookId=?";
        PreparedStatement ps=con.prepareStatement(sql);
        ps.setInt(1,id);
        int rows=ps.executeUpdate();

        if(rows>0){
            System.out.println("Book returned successfully");
        }else{
            System.out.println("Book not found");
        }
    }

    void availableBooks() throws Exception{
        String sql="SELECT * FROM books WHERE availableCopies>0";
        PreparedStatement ps=con.prepareStatement(sql);
        ResultSet rs=ps.executeQuery();

        while(rs.next()){
            System.out.println(rs.getInt("bookId")+" "+rs.getString("bookName")+" "+rs.getString("author")+" "+rs.getInt("availableCopies"));
        }
    }
}

class Main{
    public static void main(String[] args) throws Exception{
        Scanner sc=new Scanner(System.in);
        LibraryDAO dao=new LibraryDAO();
        int choice;

        do{
            System.out.println("\n1.Add Book");
            System.out.println("2.Display Books");
            System.out.println("3.Register Student");
            System.out.println("4.Register Faculty");
            System.out.println("5.Search Book");
            System.out.println("6.Issue Book");
            System.out.println("7.Return Book");
            System.out.println("8.Display Available Books");
            System.out.println("9.Exit");
            System.out.print("Enter choice: ");
            choice=sc.nextInt();

            switch(choice){
                case 1:
                    System.out.print("Enter Book ID: ");
                    int id=sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Book Name: ");
                    String name=sc.nextLine();
                    System.out.print("Enter Author: ");
                    String author=sc.nextLine();
                    System.out.print("Enter Available Copies: ");
                    int copies=sc.nextInt();
                    dao.addBook(new Book(id,name,author,copies));
                    break;

                case 2:
                    dao.viewBooks();
                    break;

                case 3:
                    System.out.print("Enter Member ID: ");
                    int sid=sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Member Name: ");
                    String sname=sc.nextLine();
                    LibraryMember student=new StudentMember(sid,sname);
                    dao.registerMember(student);
                    break;

                case 4:
                    System.out.print("Enter Member ID: ");
                    int fid=sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Member Name: ");
                    String fname=sc.nextLine();
                    LibraryMember faculty=new FacultyMember(fid,fname);
                    dao.registerMember(faculty);
                    break;

                case 5:
                    System.out.print("Enter Book ID: ");
                    dao.searchBook(sc.nextInt());
                    break;

                case 6:
                    System.out.print("Enter Book ID: ");
                    dao.issueBook(sc.nextInt());
                    break;

                case 7:
                    System.out.print("Enter Book ID: ");
                    dao.returnBook(sc.nextInt());
                    break;

                case 8:
                    dao.availableBooks();
                    break;

                case 9:
                    System.out.println("Thank you");
                    break;

                default:
                    System.out.println("Invalid choice");
            }
        }while(choice!=9);

        dao.con.close();
        sc.close();
    }
}