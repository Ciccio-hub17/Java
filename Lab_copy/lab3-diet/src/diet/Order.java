package diet;

import java.util.Map;
import java.util.TreeMap;

/**
 * Represents and order issued by an {@link Customer} for a {@link Restaurant}.
 *
 * When an order is printed to a string is should look like:
 * <pre>
 *  RESTAURANT_NAME, USER_FIRST_NAME USER_LAST_NAME : DELIVERY(HH:MM):
 *  	MENU_NAME_1->MENU_QUANTITY_1
 *  	...
 *  	MENU_NAME_k->MENU_QUANTITY_k
 * </pre>
 */
public class Order {

	private Customer customer;
	private Restaurant restaurant;
	private String time;
	private OrderStatus orderStatus = OrderStatus.ORDERED;
	private PaymentMethod paymentMethod = PaymentMethod.CASH;
	private Map<String, Integer> menus = new TreeMap<> ();

	public Order (Customer customer, Restaurant restaurant, String time){
		this.customer = customer;
		this.restaurant = restaurant;
		if (restaurant.isOpenAt(time) == false){
			time = restaurant.hour(time);
		}
		this.time = time;
		restaurant.addOrder(this);
	}

	/**
	 * Possible order statuses
	 */
	public enum OrderStatus {
		ORDERED, READY, DELIVERED
	}

	/**
	 * Accepted payment methods
	 */
	public enum PaymentMethod {
		PAID, CASH, CARD
	}

	/**
	 * Set payment method
	 * @param pm the payment method
	 */
	public void setPaymentMethod(PaymentMethod pm) {
		this.paymentMethod = pm;
	}

	/**
	 * Retrieves current payment method
	 * @return the current method
	 */
	public PaymentMethod getPaymentMethod() {
		return paymentMethod;
	}

	/**
	 * Set the new status for the order
	 * @param os new status
	 */
	public void setStatus(OrderStatus os) {
		this.orderStatus = os;
	}

	/**
	 * Retrieves the current status of the order
	 *
	 * @return current status
	 */
	public OrderStatus getStatus() {
		return orderStatus;
	}

	public String getTime (){
		return time;
	}
	public String getRestaurant (){
		return restaurant.getName();
	}
	public String getCustomer(){
		return customer.getFirstName();
	}

	/**
	 * Add a new menu to the order with a given quantity
	 *
	 * @param menu	menu to be added
	 * @param quantity quantity
	 * @return the order itself (allows method chaining)
	 */
	public Order addMenu(String menu, int quantity) {
		menus.put(menu, quantity);
		return this;
	}

	@Override 
	public String toString (){
		StringBuilder s = new StringBuilder();
		s.append(restaurant.getName() + ", " + customer.getFirstName() + " " + customer.getLastName() + " : " + "(" + time + "):\n");
		for (Map.Entry<String, Integer> entry : menus.entrySet()){
			s.append ("\t"+entry.getKey() + "->"+entry.getValue()+"\n");
		}
		return s.toString();
	}
	
}
