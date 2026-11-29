import java.sql.*;
import java.util.Scanner;
class DBConnection {
    Connection con;
DBConnection() throws Exception {
        con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/shopping", "root", "1234567");
    }
}

class Customer {
    private int customerId;
    private String customerName;
    private String email;

    Customer(int customerId, String customerName, String email) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.email = email;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getEmail() {
        return email;
    }
}

class Product {
    private int productId;
    private String productName;
    private double price;

    Product(int productId, String productName, double price) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getPrice() {
        return price;
    }
}

class Order {
    private int orderId;
    private Customer customer;
    private Product product;
    private int quantity;
    private double totalAmount;

    Order(int orderId, Customer customer, Product product, int quantity) {
        this.orderId = orderId;
        this.customer = customer;
        this.product = product;
        this.quantity = quantity;
        this.totalAmount = product.getPrice() * quantity;
    }

    public int getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}

class ShoppingDAO {
    Connection con;

    ShoppingDAO(Connection con) {
        this.con = con;
    }

    void addCustomer(Customer c) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO customers VALUES(?,?,?)");
        ps.setInt(1, c.getCustomerId());
        ps.setString(2, c.getCustomerName());
        ps.setString(3, c.getEmail());
        ps.executeUpdate();
        System.out.println("Customer Added Successfully");
    }

    void addProduct(Product p) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO products VALUES(?,?,?)");
        ps.setInt(1, p.getProductId());
        ps.setString(2, p.getProductName());
        ps.setDouble(3, p.getPrice());
        ps.executeUpdate();
        System.out.println("Product Added Successfully");
    }

    Customer searchCustomer(int id) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "SELECT * FROM customers WHERE customerId=?");
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Customer(
                rs.getInt("customerId"),
                rs.getString("customerName"),
                rs.getString("email"));
        }
        return null;
    }

    Product searchProduct(int id) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "SELECT * FROM products WHERE productId=?");
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return new Product(
                rs.getInt("productId"),
                rs.getString("productName"),
                rs.getDouble("price"));
        }
        return null;
    }

    void placeOrder(Order o) throws Exception {
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO orders VALUES(?,?,?,?,?)");
        ps.setInt(1, o.getOrderId());
        ps.setInt(2, o.getCustomer().getCustomerId());
        ps.setInt(3, o.getProduct().getProductId());
        ps.setInt(4, o.getQuantity());
        ps.setDouble(5, o.getTotalAmount());
        ps.executeUpdate();
        System.out.println("Order Placed Successfully");
    }

    void viewOrders() throws Exception {
        String sql = "SELECT c.customerName,p.productName,o.quantity,o.totalAmount " +
                    "FROM orders o " +
                 "JOIN customers c ON o.customerId=c.customerId " +
                     "JOIN products p ON o.productId=p.productId";

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            System.out.println("Customer Name: " + rs.getString("customerName"));
            System.out.println("Product Name: " + rs.getString("productName"));
            System.out.println("Quantity: " + rs.getInt("quantity"));
            System.out.println("Total Amount: " + rs.getDouble("totalAmount"));
            System.out.println("-------------------------");
        }
    }
}

class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            DBConnection db = new DBConnection();
            ShoppingDAO dao = new ShoppingDAO(db.con);

            int choice;

            do {
                System.out.println("1. Add Customer");
                System.out.println("2. Add Product");
                System.out.println("3. Place Order");
                System.out.println("4. View Orders");
                System.out.println("5. Exit");
                System.out.print("Enter Choice: ");
                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        System.out.print("Enter Customer ID: ");
                        int cid = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Customer Name: ");
                        String cname = sc.nextLine();

                        System.out.print("Enter Email: ");
                        String email = sc.nextLine();

                        Customer c = new Customer(cid, cname, email);
                        dao.addCustomer(c);
                        break;

                    case 2:
                        System.out.print("Enter Product ID: ");
                        int pid = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Product Name: ");
                        String pname = sc.nextLine();

                        System.out.print("Enter Price: ");
                        double price = sc.nextDouble();

                        Product p = new Product(pid, pname, price);
                        dao.addProduct(p);
                        break;

                    case 3:
                        System.out.print("Enter Order ID: ");
                        int oid = sc.nextInt();

                        System.out.print("Enter Customer ID: ");
                        int customerId = sc.nextInt();

                        System.out.print("Enter Product ID: ");
                        int productId = sc.nextInt();

                        System.out.print("Enter Quantity: ");
                        int quantity = sc.nextInt();

                        Customer customer = dao.searchCustomer(customerId);
                        Product product = dao.searchProduct(productId);

                        if (customer != null && product != null) {
                            Order order = new Order(oid, customer, product, quantity);
                            dao.placeOrder(order);
                            System.out.println("Total Amount: " + order.getTotalAmount());
                        } else {
                            System.out.println("Customer or Product Not Found");
                        }
                        break;

                    case 4:
                        dao.viewOrders();
                        break;

                    case 5:
                        System.out.println("Exiting...");
                        break;

                    default:
                        System.out.println("Invalid Choice");
                }

            } while (choice != 5);

            db.con.close();
            sc.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}