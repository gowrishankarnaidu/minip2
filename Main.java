import java.util.*;
import java.sql.*;
class Main{
static Scanner sc=new Scanner(System.in);
static int readInt(){
while(true){
try{return Integer.parseInt(sc.nextLine());}
catch(NumberFormatException e){System.out.println("Enter a valid number:");}
}
}
static double readDouble(){
while(true){
try{return Double.parseDouble(sc.nextLine());}
catch(NumberFormatException e){System.out.println("Enter a valid salary:");}
}
}
public static void main(String[] args){
try{
EmployeeService s=new EmployeeService();
int choice;
do{
System.out.println("\n========== EMPLOYEE MANAGEMENT SYSTEM ==========");
System.out.println("1.Add Employee\n2.View All Employees\n3.Search Employee\n4.Update Employee Details\n5.Update Employee Salary\n6.Delete Employee\n7.Display Employees by Department\n8.Display Highest Paid Employee\n9.Display Average Salary\n10.Exit");
System.out.println("Enter Your Choice:");
choice=readInt();
try{
if(choice==1){
System.out.println("Enter ID:");
int id=readInt();
System.out.println("Enter Name:");
String name=sc.nextLine();
System.out.println("Enter Department:");
String dept=sc.nextLine();
System.out.println("Enter Email:");
String email=sc.nextLine();
System.out.println("Enter Salary:");
double salary=readDouble();
s.add(new Employee(id,name,dept,email,salary));
}
else if(choice==2)s.view();
else if(choice==3){
System.out.println("Enter Employee ID:");
s.search(readInt());
}
else if(choice==4){
System.out.println("Enter Employee ID:");
int id=readInt();
System.out.println("Enter New Name:");
String name=sc.nextLine();
System.out.println("Enter New Department:");
String dept=sc.nextLine();
System.out.println("Enter New Email:");
String email=sc.nextLine();
s.update(id,name,dept,email);
}
else if(choice==5){
System.out.println("Enter Employee ID:");
int id=readInt();
System.out.println("Enter New Salary:");
double salary=readDouble();
s.updateSalary(id,salary);
}
else if(choice==6){
System.out.println("Enter Employee ID:");
s.delete(readInt());
}
else if(choice==7){
System.out.println("Enter Department:");
s.department(sc.nextLine());
}
else if(choice==8)s.highest();
else if(choice==9)s.average();
else if(choice==10)System.out.println("Program Closed");
else System.out.println("Invalid Choice");
}catch(SQLException e){
System.out.println("Database Error: "+e.getMessage());
}
}while(choice!=10);
s.close();
}catch(SQLException e){
System.out.println("Connection Error: "+e.getMessage());
}
}
}