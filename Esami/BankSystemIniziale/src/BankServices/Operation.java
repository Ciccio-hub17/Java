package BankServices;

public abstract class Operation {

	protected  int date;
    protected  double value;
	
	public int getDate(){
		return date;
	}

	public double getValue(){
		return value;
	}
	public abstract String toString();
}
