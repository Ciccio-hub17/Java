import java.time.LocalDate;
import java.util.*;
import java.util.stream.*;

public class App {

    private static Optional<Product> parseProduct (String line){
        try {
            String[] fields = line.split(",");
            String sku = fields[0].trim();
            String name = fields[1].trim();
            String category = fields[2].trim();
            Double price = Double.parseDouble(fields[3].trim());
            return Optional.of (new Product(sku, name, category, price));

        } catch (NumberFormatException e){
            return Optional.empty();
        }
    }
    public static void main(String[] args) throws Exception {
        Product p1 = new Product("SKU-001", "Laptop Pro 15", "Electronics", 1299.99);
        Product p2 = new Product("SKU-002", "Mouse Wireless", "Electronics", 29.50);
        Product p3 = new Product("SKU-003", "Tastiera Meccanica", "Electronics", 89.00);
        Product p4 = new Product("SKU-004", "Effective Java", "Books", 45.00);
        Product p5 = new Product("SKU-005", "Clean Code", "Books", 38.50);
        Product p6 = new Product("SKU-006", "Lampada da Scrivania LED", "Home", 34.90);
        Product p7 = new Product("SKU-007", "Sedia Ergonomica", "Home", 249.00);

        List<Order> orders = List.of(
            new Order(
                "ORD-101",
                "mario.rossi@example.com",
                LocalDate.of(2026, 10, 12),
                "DELIVERED",
                List.of(
                    new OrderItem(p1, 1),
                    new OrderItem(p2, 2)
                )
            ),
            new Order(
                "ORD-102",
                "laura.bianchi@example.com",
                LocalDate.of(2026, 10, 15),
                "DELIVERED",
                List.of(
                    new OrderItem(p4, 1),
                    new OrderItem(p5, 1),
                    new OrderItem(p6, 1)
                )
            ),
            new Order(
                "ORD-103",
                "mario.rossi@example.com",
                LocalDate.of(2026, 11, 2),
                "PENDING",
                List.of(
                    new OrderItem(p3, 1),
                    new OrderItem(p7, 1)
                )
            ),
            new Order(
                "ORD-104",
                "giulia.verdi@example.com",
                LocalDate.of(2026, 11, 5),
                "CANCELLED",
                List.of(
                    new OrderItem(p1, 1)
                )
            ),
            new Order(
                "ORD-105",
                "luca.neri@example.com",
                LocalDate.of(2026, 11, 10),
                "DELIVERED",
                List.of(
                    new OrderItem(p2, 3),
                    new OrderItem(p4, 2)
                )
            ),
            new Order(
                "ORD-106",
                "laura.bianchi@example.com",
                LocalDate.of(2026, 11, 18),
                "PENDING",
                List.of(
                    new OrderItem(p7, 2),
                    new OrderItem(p6, 2)
                )
            )
        );

        List<String> uniqueEmails = orders.stream().
                                    filter(o -> (o.status().equals("DELIVERED") && o.date() .getYear() == 2026)).
                                    map(o -> o.customerEmail()).
                                    distinct().sorted().toList();

        double total = orders.stream().filter(o -> o.status().equals("DELIVERED")).
                                flatMap(o -> o.items().stream()).mapToDouble(i -> i.subtotal()).reduce(0.0, Double::sum);

        List<String> names = orders.stream().flatMap(o -> o.items().stream()).
                                    filter (i -> i.quantity() >= 3).
                                    map(i -> i.product()).
                                    distinct().sorted(Comparator.comparingDouble((Product p) -> p.price()).reversed()).
                                    map(p -> p.name()).toList();

        Map<String, Double> map = orders.stream()
                                    .filter(o -> o.status().equals("DELIVERED"))
                                    .flatMap(o -> o.items().stream())
                                    .collect (Collectors.groupingBy(i -> i.product().category(), Collectors.summingDouble(o -> o.subtotal())));

        boolean result = orders.stream().anyMatch(o -> (o.status().equals("PENDING") && o.items().stream().anyMatch(i -> i.subtotal() > 500)));

        Map<Boolean, List<Order>> groups = orders.stream()
                                            .collect (Collectors.partitioningBy(o -> o.status().equals("DELIVERED")));

        List<String> rawLines = List.of(
            "SKU-01,Keyboard,Electronics,79.99",
            "SKU-02,Broken Cable,Electronics,N/A",
            "SKU-03,Mouse,Electronics,29.50",
            "SKU-04,Old Desk,Home,invalid_price",
            "SKU-05,Monitor,Electronics,249.00"
        );
        String names1 = rawLines.stream().map(App::parseProduct).flatMap(Optional::stream).map(Product::name).collect(Collectors.joining(", "));

    }
}
