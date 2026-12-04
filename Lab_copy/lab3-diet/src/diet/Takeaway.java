package diet;

import java.util.*;


/**
 * Represents a takeaway restaurant chain.
 * It allows managing restaurants, customers, and orders.
 */
public class Takeaway {

	private HashMap<String, Restaurant> restaurants = new HashMap<>();
	private Set<Customer> customers = new LinkedHashSet<> ();

	/**
	 * Creates a new restaurant with a given name
	 *
	 * @param restaurantName name of the restaurant
	 * @return the new restaurant
	 */
	public Restaurant addRestaurant(String restaurantName) {
		Restaurant r = new Restaurant(restaurantName);
		restaurants.put (restaurantName, r);
		return r;
	}

	/**
	 * Retrieves the names of all restaurants
	 *
	 * @return collection of restaurant names
	 */
	public Collection<String> restaurants() {
		return new ArrayList<String>(restaurants.keySet());
	}

	/**
	 * Creates a new customer for the takeaway
	 * @param firstName first name of the customer
	 * @param lastName	last name of the customer
	 * @param email		email of the customer
	 * @param phoneNumber mobile phone number
	 *
	 * @return the object representing the newly created customer
	 */
	public Customer registerCustomer(String firstName, String lastName, String email, String phoneNumber) {
		Customer c = new Customer(firstName, lastName, email, phoneNumber);
		customers.add (c);
		return c;
	}

	/**
	 * Retrieves all registered customers
	 *
	 * @return sorted collection of customers
	 */
	public Collection<Customer> customers(){
		List<Customer> list = new ArrayList<>(customers);
		list.sort (Comparator.comparing (Customer::getLastName).thenComparing(Customer::getFirstName));
		return list;
	}


	/**
	 * Creates a new order for the chain.
	 *
	 * @param customer		 customer issuing the order
	 * @param restaurantName name of the restaurant that will take the order
	 * @param time	time of desired delivery
	 * @return order object
	 */
	public Order createOrder(Customer customer, String restaurantName, String time) {
		Order o = new Order (customer, restaurants.get(restaurantName), time);
		return o;
	}

	/**
	 * Find all restaurants that are open at a given time.
	 *
	 * @param time the time with format {@code "HH:MM"}
	 * @return the sorted collection of restaurants
	 */
	public Collection<Restaurant> openRestaurants(String time){
		List<Restaurant> list = new ArrayList<>();
		for (Map.Entry<String, Restaurant> entry : restaurants.entrySet()){
			if (entry.getValue().isOpenAt(time)){
				list.add (entry.getValue());
			}
		}
		list.sort ((r1, r2) -> r1.getName().compareTo(r2.getName()));
		return list;
	}
}
