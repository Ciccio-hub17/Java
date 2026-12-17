package BankServices;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Account {

	private int n;
	private String owner;
	private int lastDate;
	private double value;
	private List<Operation> operations = new ArrayList<>();

	public Account (String name, int date, double initial, int n){
		this.owner = name;
		this.lastDate = date;
		value = initial;
		this.n = n;
		operations.add(new Deposit(lastDate, value));
	}

	public int getDate(){
		return lastDate;
	}

	public double getValue (){
		return value;
	}

	public int getN (){
		return n;
	}

	public void deposit(double value, int date){
		if (date > lastDate){
			lastDate = date;
		}
		this.value += value;
		operations.add (new Deposit(lastDate, value));

	}

	public void withdraw (double value, int date){
		if (date > lastDate){
			lastDate = date;
		}
		this.value -= value;
		operations.add (new Withdrawal(lastDate, value));
	}

	
	public String toString() {
		return n + "," + owner + "," + lastDate + "," + value;
	}
		
	public List<Operation> getMovements() {
		return operations.stream()
				.sorted(Comparator.comparing(Operation::getDate).reversed())
				.collect(Collectors.toList());
	}
	
	public List<Deposit> getDeposits() {
		return operations.stream()
				.filter(o -> o instanceof Deposit)
				.sorted(Comparator.comparing(Operation::getValue).reversed())
				.map(o -> (Deposit) o)
				.collect (Collectors.toList());
	}

	public List<Withdrawal> getWithdrawals() {
		return operations.stream()
				.filter(o -> o instanceof Withdrawal)
				.sorted(Comparator.comparing(Operation::getValue).reversed())
				.map(o -> (Withdrawal) o)
				.collect (Collectors.toList());
	}
}
