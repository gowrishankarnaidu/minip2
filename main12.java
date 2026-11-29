import java.sql.*;
import java.util.*;
class Order{
int orderId;
String customerName,productName,orderStatus;
double totalAmount;
Order(int orderId,String customerName,String productName,double totalAmount,String orderStatus){
this.orderId=orderId;
this.customerName=customerName;
this.productName=productName;
this.totalAmount=totalAmount;
this.orderStatus=orderStatus;
}
public String toString(){
return orderId+" "+customerName+" "+productName+" "+totalAmount+" "+orderStatus;
}
}
class Main12{
public static void main(String[] args){
String url="jdbc:mysql://localhost:3306/gowri";
String username="root";
String password="1234567";
try{
Connection con=DriverManager.getConnection(url,username,password);
LinkedHashMap<Integer,Order> orders=new LinkedHashMap<>();
LinkedList<Order> pendingOrders=new LinkedList<>();
String sql="SELECT * FROM orders ORDER BY order_id";
Statement st=con.createStatement();
ResultSet rs=st.executeQuery(sql);
while(rs.next()){
Order o=new Order(rs.getInt("order_id"),rs.getString("customer_name"),rs.getString("product_name"),rs.getDouble("total_amount"),rs.getString("order_status"));
orders.put(o.orderId,o);
if(o.orderStatus.equalsIgnoreCase("Pending")){
pendingOrders.add(o);
}
}
System.out.println("===== ALL ORDERS =====");
for(Order o:orders.values()){
System.out.println(o);
}
System.out.println("\n===== PENDING ORDERS =====");
for(Order o:pendingOrders){
System.out.println(o);
}
if(!pendingOrders.isEmpty()){
Order o=pendingOrders.getFirst();
String update="UPDATE orders SET order_status=? WHERE order_id=?";
PreparedStatement ps=con.prepareStatement(update);
ps.setString(1,"Processed");
ps.setInt(2,o.orderId);
int result=ps.executeUpdate();
if(result>0){
o.orderStatus="Processed";
pendingOrders.removeFirst();
System.out.println("\nOrder Processed Successfully!");
System.out.println("Processed Order ID: "+o.orderId);
}
ps.close();
}else{
System.out.println("\nNo Pending Orders!");
}
System.out.println("\n===== REMAINING PENDING ORDERS =====");
for(Order o:pendingOrders){
System.out.println(o);
}
rs.close();
st.close();
con.close();
}catch(Exception e){
System.out.println(e);
}
}
}