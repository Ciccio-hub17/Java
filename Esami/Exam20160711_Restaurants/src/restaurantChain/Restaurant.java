package restaurantChain;

import java.util.*;

public class Restaurant {
	private String name;
	private int tables;
	private Map<String, Double> menus = new HashMap<>();
	private Map<String, Integer> reservations = new HashMap<>();
	private Map <String, Double> orders = new HashMap<>();
	private List<String> unpaid = new ArrayList<>();
	private int occupiedTables = 0;
	private int refused = 0;
	private double totalRevenue = 0;

	public Restaurant (String name, int tables){
		this.name = name;
		this.tables = tables;
	}
	
	public String getName(){
		return name;
	}
	
	public void addMenu(String name, double price) throws InvalidName{
		if (menus.containsKey(name)){
			throw new InvalidName();
		}
		menus.put(name, price);
	}
	
	public int reserve(String name, int persons) throws InvalidName{
		if (reservations.containsKey(name)){
			throw new InvalidName();
		}
		int difference = persons % 4;
		int numberTables = (persons - difference) / 4;
		if (difference != 0){
			numberTables++;
		}

		if (numberTables > tables-occupiedTables){
			refused += persons;
			return 0;
		}
		reservations.put (name, persons);
		occupiedTables += numberTables;
		return numberTables;
	}
	
	public int getRefused(){
		return refused;
	}
	
	public int getUnusedTables(){
		return tables-occupiedTables;
	}
	
	public boolean order(String name, String... menu) throws InvalidName{
		if (!reservations.containsKey(name)){
			throw new InvalidName();
		}
		if (reservations.get(name) > menu.length){
			return false;
		}
		double totalPrice = 0;
		for (String m : menu){
			if (!menus.containsKey(m)){
				throw new InvalidName();
			}
			totalPrice += menus.get(m);
		}
		double tot;
		if (orders.containsKey(name)){
			tot = orders.get(name);
			orders.put(name, tot + totalPrice);
		}
		else
			orders.put(name, totalPrice);

		unpaid.add(name);
		return true;
	}
	
	public List<String> getUnordered(){
		List<String> list = new ArrayList<> ();
		for (String name : reservations.keySet()){
			if (!orders.containsKey(name)){
				list.add(name);
			}
		}
		list.sort(Comparator.naturalOrder());
		return list;
	}
	
	public double pay(String name) throws InvalidName{
		if (!reservations.containsKey(name)){
			throw new InvalidName();
		}
		if (!orders.containsKey(name)){
			return 0;
		}
		double totalToPay = orders.get(name);
		unpaid.remove(name);
		totalRevenue += totalToPay;
		return totalToPay;
	}
	
	public List<String> getUnpaid(){
		unpaid.sort (Comparator.naturalOrder());
		return unpaid;
	}
	
	public double getIncome(){
		return totalRevenue;
	}
}
