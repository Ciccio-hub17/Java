package restaurantChain;

import java.util.*;

public class Chain {
	
		private Map<String, Restaurant> restaurants = new HashMap<>();

		public void addRestaurant(String name, int tables) throws InvalidName{
			if (restaurants.containsKey(name)){
				throw new InvalidName();
			}
			restaurants.put(name, new Restaurant(name, tables));
		}
		
		public Restaurant getRestaurant(String name) throws InvalidName{
			if (!restaurants.containsKey(name)){
				throw new InvalidName();
			}
			return restaurants.get(name);
		}
		
		public List<Restaurant> sortByIncome(){
			List<Restaurant> list = new ArrayList<>(restaurants.values());
			list.sort(Comparator.comparing(Restaurant::getIncome).reversed());
			return list;
		}
		
		public List<Restaurant> sortByRefused(){
			List<Restaurant> list = new ArrayList<>(restaurants.values());
			list.sort(Comparator.comparing(Restaurant::getRefused));
			return list;
		}
		
		public List<Restaurant> sortByUnusedTables(){
			List<Restaurant> list = new ArrayList<>(restaurants.values());
			list.sort(Comparator.comparing(Restaurant::getUnusedTables));
			return list;
		}
}
