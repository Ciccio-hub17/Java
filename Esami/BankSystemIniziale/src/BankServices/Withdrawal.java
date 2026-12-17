package BankServices;

public class Withdrawal extends Operation{

    public Withdrawal(int date, double value){
        this.date = date;
        this.value = value;
    }

    @Override
    public String toString() {
        return date + "," + value + "-";
    }
}
