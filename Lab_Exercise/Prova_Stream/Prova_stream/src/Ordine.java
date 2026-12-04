import java.time.LocalDate;
import java.util.*;
import java.util.stream.*;
record Product(String sku, String name, String category, double price) {}
record OrderItem(Product product, int quantity) {
double subtotal() { return product.price() * quantity; }
}
record Order(String id, String customerEmail, LocalDate date,
String status, List<OrderItem> items) {} // status: "DELIVERED", "PENDING", "CANCELLED"
