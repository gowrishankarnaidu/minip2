import java.sql.*;
class DBConnection {
    String url="jdbc:mysql://localhost:3306/shop";
    String username="root";
    String password="1234567";
    Connection con;
    DBConnection() throws Exception {
        con=DriverManager.getConnection(url,username,password);
    }
}
class Product {
    private int productId;
    private String productName;
    private String category;
    private double price;
    private int stockQuantity;
    Product(int productId,String productName,String category,double price,int stockQuantity) {
        this.productId=productId;
        this.productName=productName;
        this.category=category;
        this.price=price;
        this.stockQuantity=stockQuantity;
    }
    public int getProductId() {
        return productId;
    }
    public String getProductName() {
        return productName;
    }
    public String getCategory() {
        return category;
    }
    public double getPrice() {
        return price;
    }
    public int getStockQuantity() {
        return stockQuantity;
    }
    public void setPrice(double price) {
        this.price=price;
    }
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity=stockQuantity;
    }
}
interface ProductOperations {
    void addProduct(Product p) throws Exception;
    void viewProducts() throws Exception;
    void searchProduct(int id) throws Exception;
    void updateProduct(int id,double price,int quantity) throws Exception;
    void deleteProduct(int id) throws Exception;
}
class ProductDAO implements ProductOperations {
    public void addProduct(Product p) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="INSERT INTO products VALUES(?,?,?,?,?)";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setInt(1,p.getProductId());
        ps.setString(2,p.getProductName());
        ps.setString(3,p.getCategory());
        ps.setDouble(4,p.getPrice());
        ps.setInt(5,p.getStockQuantity());
        ps.executeUpdate();
        System.out.println("Product Added Successfully");
        con.close();
    }
    public void viewProducts() throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="SELECT * FROM products";
        PreparedStatement ps=con.prepareStatement(query);
        ResultSet rs=ps.executeQuery();
        while(rs.next()) {
            System.out.println("Product ID: "+rs.getInt("productId"));
            System.out.println("Product Name: "+rs.getString("productName"));
            System.out.println("Category: "+rs.getString("category"));
            System.out.println("Price: "+rs.getDouble("price"));
            System.out.println("Stock Quantity: "+rs.getInt("stockQuantity"));
            System.out.println("-------------------------");
        }
        con.close();
    }
    public void searchProduct(int id) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="SELECT * FROM products WHERE productId=?";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setInt(1,id);
        ResultSet rs=ps.executeQuery();
        if(rs.next()) {
            System.out.println("Product ID: "+rs.getInt("productId"));
            System.out.println("Product Name: "+rs.getString("productName"));
            System.out.println("Category: "+rs.getString("category"));
            System.out.println("Price: "+rs.getDouble("price"));
            System.out.println("Stock Quantity: "+rs.getInt("stockQuantity"));
        }
        else {
            System.out.println("Product Not Found");
        }
        con.close();
    }
    public void updateProduct(int id,double price,int quantity) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="UPDATE products SET price=?,stockQuantity=? WHERE productId=?";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setDouble(1,price);
        ps.setInt(2,quantity);
        ps.setInt(3,id);
        int rows=ps.executeUpdate();
        if(rows>0)
            System.out.println("Product Updated Successfully");
        else
            System.out.println("Product Not Found");
        con.close();
    }
    public void deleteProduct(int id) throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="DELETE FROM products WHERE productId=?";
        PreparedStatement ps=con.prepareStatement(query);
        ps.setInt(1,id);
        int rows=ps.executeUpdate();
        if(rows>0)
            System.out.println("Product Deleted Successfully");
        else
            System.out.println("Product Not Found");
        con.close();
    }
    public void lowStockProducts() throws Exception {
        DBConnection db=new DBConnection();
        Connection con=db.con;
        String query="SELECT * FROM products WHERE stockQuantity<10";
        PreparedStatement ps=con.prepareStatement(query);
        ResultSet rs=ps.executeQuery();
        System.out.println("\nLow Stock Products");
        while(rs.next()) {
            System.out.println("Product ID: "+rs.getInt("productId"));
            System.out.println("Product Name: "+rs.getString("productName"));
            System.out.println("Stock Quantity: "+rs.getInt("stockQuantity"));
            System.out.println("-------------------------");
        }
        con.close();
    }
}
class Main3{
    public static void main(String[] args) {
        try {
            ProductDAO dao=new ProductDAO();
            Product p1=new Product(101,"Laptop","Electronics",50000,5);
            Product p2=new Product(102,"Mobile","Electronics",20000,15);
            Product p3=new Product(103,"Keyboard","Accessories",1000,8);
            dao.addProduct(p1);
            dao.addProduct(p2);
            dao.addProduct(p3);
            System.out.println("\nAll Products");
            dao.viewProducts();
            System.out.println("\nSearch Product");
            dao.searchProduct(101);
            System.out.println("\nUpdate Product");
            dao.updateProduct(102,22000,20);
            System.out.println("\nLow Stock Products");
            dao.lowStockProducts();
            System.out.println("\nDelete Product");
            dao.deleteProduct(103);
            System.out.println("\nFinal Product Details");
            dao.viewProducts();
        }
        catch(Exception e) {
            System.out.println(e);
        }
    }
}