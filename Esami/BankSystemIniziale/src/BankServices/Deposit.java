package BankServices;

public class Deposit extends Operation{

    public Deposit(int date, double value){
        this.date = date;
        this.value = value;
    }

    @Override
    public String toString() {
        return date + "," + value + "+";
    }	
}
