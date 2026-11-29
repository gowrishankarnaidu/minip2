import java.sql.*;
class DBConnection {
    String url="jdbc:mysql://localhost:3306/bank";
    String username="root";
    String password="1234567";
    Connection con;
    DBConnection() throws Exception {
        con=DriverManager.getConnection(url,username,password);
    }
}
class BankAccount {
    private int accountId;
    private String customerName;
    private double balance;
    BankAccount(int accountId,String customerName,double balance) {
        this.accountId=accountId;
        this.customerName=customerName;
        this.balance=balance;
    }
    public int getAccountId() {
        return accountId;
    }
    public String getCustomerName() {
        return customerName;
    }
    public double getBalance() {
        return balance;
    }
    public void setBalance(double balance) {
        this.balance=balance;
    }
    public double calculateInterest() {
        return 0;
    }
    public String getAccountType() {
        return "BankAccount";
    }
}
class SavingsAccount extends BankAccount {
    SavingsAccount(int accountId,String customerName,double balance) {
        super(accountId,customerName,balance);
    }
    @Override
    public double calculateInterest() {
        return getBalance()*4/100;
    }
    @Override
    public String getAccountType() {
        return "Savings";
    }
}
class CurrentAccount extends BankAccount {
    CurrentAccount(int accountId,String customerName,double balance) {
        super(accountId,customerName,balance);
    }
    @Override
    public double calculateInterest() {
        return getBalance()*0/100;
    }
    @Override
    public String getAccountType() {
        return "Current";
    }
}
class BankAccountDAO {
    public void insertAccount(BankAccount b) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="INSERT INTO bank_accounts VALUES(?,?,?,?)";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setInt(1,b.getAccountId());
        ps.setString(2,b.getCustomerName());
        ps.setString(3,b.getAccountType());
        ps.setDouble(4,b.getBalance());
        ps.executeUpdate();
        System.out.println("Account Created Successfully");
        con.close();
    }
    public void searchAccount(int id) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="SELECT * FROM bank_accounts WHERE accountId=?";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setInt(1,id);
        ResultSet rs=ps.executeQuery();
        if(rs.next()) {
            System.out.println("Account ID: "+rs.getInt("accountId"));
            System.out.println("Customer Name: "+rs.getString("customerName"));
            System.out.println("Account Type: "+rs.getString("accountType"));
            System.out.println("Balance: "+rs.getDouble("balance"));
        }
        else {
            System.out.println("Account Not Found");
        }
        con.close();
    }
    public void deposit(int id,double amount) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;

        String query="UPDATE bank_accounts SET balance=balance+? WHERE accountId=?";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setDouble(1,amount);
        ps.setInt(2,id);
        int rows=ps.executeUpdate();
        if(rows>0)
            System.out.println("Amount Deposited Successfully");
        else
            System.out.println("Account Not Found");
        con.close();
    }
    public void withdraw(int id,double amount) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="UPDATE bank_accounts SET balance=balance-? WHERE accountId=? AND balance>=?";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setDouble(1,amount);
        ps.setInt(2,id);
        ps.setDouble(3,amount);
        int rows=ps.executeUpdate();
        if(rows>0)
            System.out.println("Amount Withdrawn Successfully");
        else
            System.out.println("Insufficient Balance or Account Not Found");
        con.close();
    }
}
class Main2 {
    public static void main(String[] args) {
        try {
            BankAccountDAO dao=new BankAccountDAO();
            BankAccount b1=new SavingsAccount(101,"Gowri",30000);
            BankAccount b2=new CurrentAccount(102,"Ravi",50000);
            dao.insertAccount(b1);
            dao.insertAccount(b2);
            System.out.println("\nAccount Details");
            dao.searchAccount(101);
            System.out.println("\nDeposit");
            dao.deposit(101,5000);
            System.out.println("\nWithdraw");
            dao.withdraw(102,10000);
            System.out.println("\nUpdated Account Details");
            dao.searchAccount(101);
            dao.searchAccount(102);
            System.out.println("\nInterest Details");
            System.out.println("Savings Interest: "+b1.calculateInterest());
            System.out.println("Current Interest: "+b2.calculateInterest());
        }
        catch(Exception e) {
            System.out.println(e);
        }
    }
}


