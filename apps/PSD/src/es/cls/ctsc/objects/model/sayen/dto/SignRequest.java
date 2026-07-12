package es.cls.ctsc.objects.model.sayen.dto;

public class SignRequest {

	String email;
	String password;
	String firstName;
	String lastName;
	String fileBase64;
	Stamp stamp;
	public SignRequest(String email, String password, String firstName, String lastName, String fileBase64,Stamp stamp) {
		super();
		this.email = email;
		this.password = password;
		this.firstName = firstName;
		this.lastName = lastName;
		this.fileBase64 = fileBase64;
		this.stamp = stamp;
	}
	
	

	public Stamp getStamp() {
		return stamp;
	}



	public void setStamp(Stamp stamp) {
		this.stamp = stamp;
	}



	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getFileBase64() {
		return fileBase64;
	}

	public void setFileBase64(String fileBase64) {
		this.fileBase64 = fileBase64;
	}

}
