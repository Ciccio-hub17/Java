package diet;

public class Customer{
	private String name;
	private String lastName;
	private String email;
	private String phone;

	public Customer (String name, String surname, String email, String phone){
		this.name = name;
		this.lastName = surname;
		this.email = email;
		this.phone = phone;
	}
	
	public String getLastName() {
		return lastName;
	}
	
	public String getFirstName() {
		return name;
	}
	
	public String getEmail() {
		return email;
	}
	
	public String getPhone() {
		return phone;
	}
	
	public void setEmail(String email) {
		this.email = email;
	}
	
	public void setPhone(String phone) {
		this.phone = phone;
	}

	@Override 
	public String toString (){
		return name + " " + lastName;
	}
	
}
