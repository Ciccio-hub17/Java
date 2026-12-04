package diet;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import diet.Order.OrderStatus;

/**
 * Represents a restaurant class with given opening times and a set of menus.
 */
public class Restaurant {

	private String name;
	private String[] hours;
	private HashMap <String, Menu> menus = new HashMap<>();
	private List<Order> orders = new ArrayList<> ();

	public Restaurant (String name){
		this.name = name;
	}
	
	/**
	 * retrieves the name of the restaurant.
	 *
	 * @return name of the restaurant
	 */
	public String getName() {
		return name;
	}

	/**
	 * Define opening times.
	 * Accepts an array of strings (even number of elements) in the format {@code "HH:MM"},
	 * so that the closing hours follow the opening hours
	 * (e.g., for a restaurant opened from 8:15 until 14:00 and from 19:00 until 00:00,
	 * arguments would be {@code "08:15", "14:00", "19:00", "00:00"}).
	 *
	 * @param hm sequence of opening and closing times
	 */
	public void setHours(String ... hm) {
		hours = new String[hm.length];
		for (int i = 0; i < hm.length; i++){
			hours[i] = hm[i];
		}
	}

	/**
	 * Checks whether the restaurant is open at the given time.
	 *
	 * @param time time to check
	 * @return {@code true} is the restaurant is open at that time
	 */
	public boolean isOpenAt(String time){
		for (int i = 0; i < hours.length; i+=2){
			if (hours[i].compareTo(hours[i+1]) < 0){
				if (hours[i].compareTo(time) <= 0 && hours[i+1].compareTo(time) >= 0){
					return true;
				}
			}
			else if (hours[i].compareTo(hours[i+1]) > 0){
				if (hours[i].compareTo(time) >= 0 || hours[i+1].compareTo(time) <= 0){
					return true;
				}
			}
		}
		return false;
	}

	public String hour (String time){
		for (int i = 1; i < hours.length-2; i+=2){
			if (hours[i].compareTo(time) < 0 && hours[i+2].compareTo(time) > 0){
				return hours[i+1];
			}
		}
		return hours[0];
	}

	/**
	 * Adds a menu to the list of menus offered by the restaurant
	 *
	 * @param menu	the menu
	 */
	public void addMenu(Menu menu) {
		menus.put (menu.getName(), menu);
	}

	/**
	 * Gets the restaurant menu with the given name
	 *
	 * @param name	name of the required menu
	 * @return menu with the given name
	 */
	public Menu getMenu(String name) {
		return menus.get(name);
	}

	public void addOrder (Order order){
		this.orders.add(order);
	}

	/**
	 * Retrieve all order with a given status with all the relative details in text format.
	 *
	 * @param status the status to be matched
	 * @return textual representation of orders
	 */
	public String ordersWithStatus(OrderStatus status) {
		List <Order> list = new ArrayList <> ();
		for (Order entry : orders){
			if (entry.getStatus().equals(status)){
				list.add(entry);
			}
		}
		list.sort(Comparator.comparing((Order o) -> o.getRestaurant()).thenComparing((Order o) -> o.getCustomer()).thenComparing((Order o) -> o.getTime()));
		StringBuilder s = new StringBuilder();
		for (Order entry : list){
			s.append(entry.toString());
		}
		return s.toString();
	}
}
