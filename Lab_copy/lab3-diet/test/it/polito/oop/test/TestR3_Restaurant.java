package it.polito.oop.test;

import java.util.Arrays;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;
import static it.polito.oop.utils.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import diet.Customer;
import diet.Food;
import diet.Menu;
import diet.Restaurant;
import diet.Takeaway;

class TestR3_Restaurant {

    private Food food;
    private Takeaway takeaway;

    @BeforeEach
    void setUp() {
        food = new Food();
        takeaway = new Takeaway();
    }

    @Test
    void testRestaurantGetName() {
        Restaurant r = takeaway.addRestaurant("Napoli");
        assertNotNull(r, "No restaurant created");
        assertNotNull(r.getName(), "Missing restaurant name");
        assertEquals("Napoli", r.getName(), "Wrong restaurant name");
    }

    @Test
    void testOpenSingle(){
        Restaurant r = takeaway.addRestaurant("Venezia");
        r.setHours("08:00","20:00");

        assertTrue(r.isOpenAt("12:00"), "Should be open at noon");
        assertFalse(r.isOpenAt("21:00"), "Should be close at 9pm");
    }

    @Test
    void testOpenWPause(){
        Restaurant r = takeaway.addRestaurant("Venezia");
        r.setHours("11:00","14:30","19:00","23:00");

        assertTrue(r.isOpenAt("12:00"), "Should be open at noon");
        assertFalse(r.isOpenAt("17:00"), "Should be close at 5pm");
        assertTrue(r.isOpenAt("21:00"), "Should be open at 9pm");
    }

    @Test
    void testRestaurantCreateMenu() {
        Restaurant r = takeaway.addRestaurant("Napoli");
        Menu m = food.createMenu("M1");
        r.addMenu(m);

        assertNotNull(m, "Missing created menu");
        assertSame(m, r.getMenu("M1"), "Retrieved wrong menu");
    }

    @Test
    void testTakeawayAddRestaurant() {
        takeaway.addRestaurant("Napoli");
        takeaway.addRestaurant("Torino");

        Collection<String> restaurants = takeaway.restaurants();

        assertNotNull(restaurants, "Missing restaurants");
        assertEquals(2, restaurants.size(), "Missing restaurant");
        assertTrue(restaurants.contains("Napoli"));
        assertTrue(restaurants.contains("Torino"));
    }

    @Test
    void testTakeawayRegisterUser() {
        Customer u = takeaway.registerCustomer("Marco", "Rossi", "marco.rossi@example.com", "123456789");
        assertNotNull(u, "Missing new registered user");
        assertEquals("Marco", u.getFirstName());
        assertEquals("Rossi", u.getLastName());
        assertEquals("marco.rossi@example.com", u.getEmail());
        assertEquals("123456789", u.getPhone());
    }

    @Test
    void testUserToString() {
        Customer u = takeaway.registerCustomer("Marco", "Rossi", "marco.rossi@example.com", "123456789");
        assertNotNull(u, "Missing new registered user");
        String us = u.toString();
        assertNotNull(us);
        assertFalse(us.contains("@"), "toString method non redefined for User");
        // We split and reorder to allow both "first last" and "last first"
        String[] usa = us.split(" +");
        Arrays.sort(usa);
        assertArrayEquals(new String[] {"Marco","Rossi"}, usa);
    }

    @Test
    void testUserSetEmail() {
        Customer u = takeaway.registerCustomer("Marco", "Rossi", "marco.rossi@example.com", "123456789");
        assertNotNull(u, "Missing new registered user");
        u.setEmail("marco@example.com");
        assertEquals("marco@example.com", u.getEmail(), "Wrong email");
    }

    @Test
    void testUserSetPhone() {
        Customer u = takeaway.registerCustomer("Marco", "Rossi", "marco.rossi@example.com", "123456789");
        assertNotNull(u, "Missing new registered user");
        u.setPhone("987654321");
        assertEquals("987654321", u.getPhone(), "Wrong mobile");
    }

    @Test
    void testTakeawayUsers() {
        Customer u1 = takeaway.registerCustomer("Giuseppe", "Verdi", "marco.rossi@example.com", "123456789");
        Customer u2 = takeaway.registerCustomer("Marco", "Rossi", "marco.rossi@example.com", "123456789");
        Customer u3 = takeaway.registerCustomer("Giovanni", "Rossi", "giovanni.rossi@example.com", "123456789");
        Collection<Customer> customers = takeaway.customers();
        assertNotNull(customers, "Missing user list");
        assertEquals(3, customers.size(), "Wrong number of users");
        assertTrue(customers.contains(u1), "Missing user in list");
        assertTrue(customers.contains(u2), "Missing user in list");
        assertTrue(customers.contains(u3), "Missing user in list");
    }

    @Test
    void testTakeawayUsersSorted() {
        takeaway.registerCustomer("Giuseppe", "Verdi", "marco.rossi@example.com", "123456789");
        takeaway.registerCustomer("Marco", "Rossi", "marco.rossi@example.com", "123456789");
        takeaway.registerCustomer("Giovanni", "Rossi", "marco.rossi@example.com", "123456789");
        Collection<Customer> customers = takeaway.customers();
        assertNotNull(customers, "Missing user list");
        assertEquals(3, customers.size(), "Wrong number of users");

        assertSorted(customers, u -> u.getLastName()+u.getFirstName(), "Wrong user order");
    }

}