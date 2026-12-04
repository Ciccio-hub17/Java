package it.polito.oop.test;

import java.util.Collection;
import diet.*;

import static it.polito.oop.utils.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class TestR4_Orders {

    public static final String RESTAURANT_NAME = "Napoli";
    private Takeaway t;
    private Restaurant r;
    private Customer u;
    private Customer u2;

    @BeforeEach
    void setUp() {
        Food food = new Food();
        t = new Takeaway();
        r = t.addRestaurant(RESTAURANT_NAME);
        r.setHours("08:15", "14:00", "19:00", "23:55");
        Menu m1 = food.createMenu("M1");
        Menu m2 = food.createMenu("M2");
        r.addMenu(m1);
        r.addMenu(m2);

        u = t.registerCustomer("Marco", "Rossi", "marco.rossi@example.com", "123456789");
        u2 = t.registerCustomer("Giovanni", "Rossi", "giovanni.rossi@example.com", "123456789");

        Restaurant r2 = t.addRestaurant("Milano");
        r2.setHours("08:15", "12:00", "19:00", "23:59");

    }

    @Test
    void testTakeawayCreateOrder() {
        Order o = t.createOrder(u, RESTAURANT_NAME, "19:10");
        assertNotNull(o, "Missing order");
        assertEquals(Order.OrderStatus.ORDERED, o.getStatus());
        assertEquals(Order.PaymentMethod.CASH, o.getPaymentMethod());
    }

    @ParameterizedTest
    @CsvSource({"09:30,09:30","19:10,19:10","15:30,19:00","08:10,08:15"})
    void testOrderToStringWorkingTime(String time, String expected) {
        Order o = t.createOrder(u, RESTAURANT_NAME, time);
        assertNotNull(o, "Missing order");
        assertEquals("Napoli, Marco Rossi : (" + expected + "):", o.toString().trim());
    }    
    
    @Test
    void testOrderSetStatus() {
        Order o = t.createOrder(u, RESTAURANT_NAME, "19:10");
        assertNotNull(o, "Missing order");
        o.setStatus(Order.OrderStatus.DELIVERED);
        assertEquals(Order.OrderStatus.DELIVERED, o.getStatus());
    }

    @Test
    void testOrderSetPaymentMethod() {
        Order o = t.createOrder(u, RESTAURANT_NAME, "19:10");
        assertNotNull(o, "Missing order");
        o.setPaymentMethod(Order.PaymentMethod.PAID);
        assertEquals(Order.PaymentMethod.PAID, o.getPaymentMethod());
    }

    @Test
    void testOrderaddMenu() {
        Order o = t.createOrder(u, RESTAURANT_NAME, "09:00");
        assertNotNull(o, "Missing order");
        o.addMenu("M1", 1);
        o.addMenu("M2", 2);
        assertEquals("Napoli, Marco Rossi : (09:00):\n\tM1->1\n\tM2->2", o.toString().trim());
    }

    @Test
    void testOrderaddMenuOverwrite() {
        Order o = t.createOrder(u, RESTAURANT_NAME, "09:00");
        assertNotNull(o, "Missing order");
        o.addMenu("M1", 1);
        o.addMenu("M2", 2);
        o.addMenu("M1", 3);
        assertEquals("Napoli, Marco Rossi : (09:00):\n\tM1->3\n\tM2->2", o.toString().trim());
    }

    @Test
    void testOrderaddMenuSorted() {
        Order o = t.createOrder(u, RESTAURANT_NAME, "09:00");
        assertNotNull(o, "Missing order");
        o.addMenu("M2", 2);
        o.addMenu("M1", 1);
        assertEquals("Napoli, Marco Rossi : (09:00):\n\tM1->1\n\tM2->2", o.toString().trim());
    }
    @Test
    void testOpenedRestaurants() {
        Collection<Restaurant> open = t.openRestaurants("08:15");
        assertNotNull(open, "Missing open restaurant list");
        assertEquals(2, open.size(), "Wrong number of open restaurants");
        assertSorted(open, Restaurant::getName, "Open restaurants should be in alphabetic order");
    }

    @Test
    void testOpenedRestaurantsClosing() {
        Collection<Restaurant> open = t.openRestaurants("12:10");
        assertNotNull(open, "Missing open restaurant list");
        assertEquals(1, open.size());
        assertEquals(r.getName(), open.iterator().next().getName());
    }

    @Test
    void testOpenedRestaurantsEmpty() {
        Collection<Restaurant> open = t.openRestaurants("15:00");
        assertNotNull(open, "Missing open restaurant list");
        assertEquals(0, open.size(), "Wrong number of open restaurants");
    }

    @Test
    void testOrdersWithStatus() {
        Order o = t.createOrder(u, "Napoli", "09:00");
        assertNotNull(o, "Missing order");
        o.addMenu("M2", 2);
        o.addMenu("M1", 1);
        t.createOrder(u2, "Napoli", "09:00").addMenu("M1", 1);
        t.createOrder(u, "Napoli", "08:59").addMenu("M1", 3);
        t.createOrder(u, "Napoli", "09:00").addMenu("M1", 1).setStatus(Order.OrderStatus.READY);

        assertEquals("""
                        Napoli, Giovanni Rossi : (09:00):
                        \tM1->1
                        Napoli, Marco Rossi : (08:59):
                        \tM1->3
                        Napoli, Marco Rossi : (09:00):
                        \tM1->1
                        \tM2->2""",
                r.ordersWithStatus(Order.OrderStatus.ORDERED).trim());
    }

}