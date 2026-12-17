package BankServices;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Bank {

	private String name;
	private Map<Integer, Account> accounts = new HashMap<>();
	private int nAccounts = 0;
	
	public Bank(String n) {
		this.name = n;
	}
	
	public String getName() {
		return name;
	}
	
	public int createAccount(String name, int date, double initial) {
		nAccounts++;
		accounts.put (nAccounts, new Account(name, date, initial, nAccounts));
		return nAccounts;
	}
	
	public Account deleteAccount(int code, int date) throws InvalidCode {
		if (!accounts.containsKey(code)){
			throw new InvalidCode();
		}
		accounts.get(code).withdraw(accounts.get(code).getValue(), date);
		Account a = accounts.get(code);
		accounts.remove(code);
		nAccounts--;
		return a;
	}
	
	public Account getAccount(int code) throws InvalidCode {
		if (!accounts.containsKey(code)){
			throw new InvalidCode();
		}
		return accounts.get(code);
	}

	public void deposit(int code, int date, double value) throws InvalidCode {
		if (!accounts.containsKey(code)){
			throw new InvalidCode();
		}
		accounts.get(code).deposit(value, date);
	}

	public void withdraw(int code, int date, double value) throws InvalidCode, InvalidValue {
		if (!accounts.containsKey(code)){
			throw new InvalidCode();
		}
		if (value > accounts.get(code).getValue()){
			throw new InvalidValue();
		}
		accounts.get(code).withdraw(value, date);
	}
	
	public void transfer(int fromCode, int toCode, int date, double value) throws InvalidCode, InvalidValue {
		if (!accounts.containsKey(fromCode) || !accounts.containsKey(toCode)){
			throw new InvalidCode();
		}
		if (value > accounts.get(fromCode).getValue()){
			throw new InvalidValue();
		}
		accounts.get(fromCode).withdraw(value, date);
		accounts.get(toCode).deposit(value, date);
	}
	
	public double getTotalDeposit() {
		return accounts.values().stream()
				.collect(Collectors.summingDouble(a -> a.getValue()));
	}
	
	public List<Account> getAccounts() {
		return accounts.values().stream()
				.sorted(Comparator.comparing(Account::getN))
				.collect (Collectors.toList());
	}
	
	public List<Account> getAccountsByBalance(double low, double high) {
		return accounts.values().stream()
				.filter(a -> a.getValue() >= low)
				.filter (a -> a.getValue() <= high)
				.sorted(Comparator.comparing(Account::getValue).reversed())
				.collect (Collectors.toList());
	}
	
	public long getPerCentHigher(double min) {
		long num = accounts.values().stream()
					.filter (a -> a.getValue() >= min)
					.count();
		return (num*100/nAccounts);
	}
}
