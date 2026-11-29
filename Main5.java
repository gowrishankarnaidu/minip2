import java.sql.*;
import java.util.Scanner;

class DBConnection{
    Connection con;
    DBConnection() throws Exception{
        con=DriverManager.getConnection("jdbc:mysql://localhost:3306/hospital","root","1234567");
    }
}

class Person{
    private String name;
    private int age;

    Person(String name,int age){
        this.name=name;
        this.age=age;
    }

    public String getName(){
        return name;
    }

    public int getAge(){
        return age;
    }

    public void displayDetails(){
        System.out.println("Name: "+name);
        System.out.println("Age: "+age);
    }
}

class Patient extends Person{
    private int patientId;
    private String disease;
    private String doctorName;
    private double consultationFee;

    Patient(int patientId,String name,int age,String disease,String doctorName,double fee){
        super(name,age);
        this.patientId=patientId;
        this.disease=disease;
        this.doctorName=doctorName;
        this.consultationFee=fee;
    }

    public int getPatientId(){
        return patientId;
    }

    public String getDisease(){
        return disease;
    }

    public String getDoctorName(){
        return doctorName;
    }

    public double getConsultationFee(){
        return consultationFee;
    }

    @Override
    public void displayDetails(){
        System.out.println("Patient ID: "+patientId);
        System.out.println("Patient Name: "+getName());
        System.out.println("Age: "+getAge());
        System.out.println("Disease: "+disease);
        System.out.println("Doctor Name: "+doctorName);
        System.out.println("Consultation Fee: "+consultationFee);
    }
}

class Doctor extends Person{
    private String specialization;

    Doctor(String name,int age,String specialization){
        super(name,age);
        this.specialization=specialization;
    }

    @Override
    public void displayDetails(){
        System.out.println("Doctor Name: "+getName());
        System.out.println("Age: "+getAge());
        System.out.println("Specialization: "+specialization);
    }
}

class PatientDAO{
    Connection con;

    PatientDAO() throws Exception{
        DBConnection db=new DBConnection();
        con=db.con;
    }

    void addPatient(Patient p) throws Exception{
        String sql="INSERT INTO patients VALUES(?,?,?,?,?,?)";
        PreparedStatement ps=con.prepareStatement(sql);
        ps.setInt(1,p.getPatientId());
        ps.setString(2,p.getName());
        ps.setInt(3,p.getAge());
        ps.setString(4,p.getDisease());
        ps.setString(5,p.getDoctorName());
        ps.setDouble(6,p.getConsultationFee());
        ps.executeUpdate();
        System.out.println("Patient registered successfully");
    }

    void viewPatients() throws Exception{
        String sql="SELECT * FROM patients";
        PreparedStatement ps=con.prepareStatement(sql);
        ResultSet rs=ps.executeQuery();

        while(rs.next()){
            System.out.println(rs.getInt("patientId")+" "+rs.getString("patientName")+" "+rs.getInt("age")+" "+rs.getString("disease")+" "+rs.getString("doctorName")+" "+rs.getDouble("consultationFee"));
        }
    }

    void searchPatient(int id) throws Exception{
        String sql="SELECT * FROM patients WHERE patientId=?";
        PreparedStatement ps=con.prepareStatement(sql);
        ps.setInt(1,id);
        ResultSet rs=ps.executeQuery();

        if(rs.next()){
            System.out.println("Patient ID: "+rs.getInt("patientId"));
            System.out.println("Patient Name: "+rs.getString("patientName"));
            System.out.println("Age: "+rs.getInt("age"));
            System.out.println("Disease: "+rs.getString("disease"));
            System.out.println("Doctor Name: "+rs.getString("doctorName"));
            System.out.println("Consultation Fee: "+rs.getDouble("consultationFee"));
        }else{
            System.out.println("Patient not found");
        }
    }

    void updateDoctor(int id,String doctorName) throws Exception{
        String sql="UPDATE patients SET doctorName=? WHERE patientId=?";
        PreparedStatement ps=con.prepareStatement(sql);
        ps.setString(1,doctorName);
        ps.setInt(2,id);
        int rows=ps.executeUpdate();

        if(rows>0){
            System.out.println("Doctor assignment updated successfully");
        }else{
            System.out.println("Patient not found");
        }
    }

    void deletePatient(int id) throws Exception{
        String sql="DELETE FROM patients WHERE patientId=?";
        PreparedStatement ps=con.prepareStatement(sql);
        ps.setInt(1,id);
        int rows=ps.executeUpdate();

        if(rows>0){
            System.out.println("Patient deleted successfully");
        }else{
            System.out.println("Patient not found");
        }
    }
}

class Main5{
    public static void main(String[] args){
        try{
            Scanner sc=new Scanner(System.in);
            PatientDAO dao=new PatientDAO();
            int choice;

            do{
                System.out.println("\n1.Register Patient");
                System.out.println("2.Display All Patients");
                System.out.println("3.Search Patient");
                System.out.println("4.Update Doctor Assignment");
                System.out.println("5.Delete Patient");
                System.out.println("6.Exit");
                System.out.print("Enter choice: ");
                choice=sc.nextInt();

                switch(choice){
                    case 1:
                        System.out.print("Enter Patient ID: ");
                        int id=sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter Patient Name: ");
                        String name=sc.nextLine();
                        System.out.print("Enter Age: ");
                        int age=sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter Disease: ");
                        String disease=sc.nextLine();
                        System.out.print("Enter Doctor Name: ");
                        String doctor=sc.nextLine();
                        System.out.print("Enter Consultation Fee: ");
                        double fee=sc.nextDouble();

                        Patient p=new Patient(id,name,age,disease,doctor,fee);
                        p.displayDetails();
                        dao.addPatient(p);
                        break;

                    case 2:
                        dao.viewPatients();
                        break;

                    case 3:
                        System.out.print("Enter Patient ID: ");
                        dao.searchPatient(sc.nextInt());
                        break;

                    case 4:
                        System.out.print("Enter Patient ID: ");
                        int pid=sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter New Doctor Name: ");
                        String newDoctor=sc.nextLine();
                        dao.updateDoctor(pid,newDoctor);
                        break;

                    case 5:
                        System.out.print("Enter Patient ID: ");
                        dao.deletePatient(sc.nextInt());
                        break;

                    case 6:
                        System.out.println("Thank you");
                        break;

                    default:
                        System.out.println("Invalid choice");
                }
            }while(choice!=6);

            dao.con.close();
            sc.close();
        }catch(Exception e){
            System.out.println(e);
        }
    }
}