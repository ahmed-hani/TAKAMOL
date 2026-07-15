package es.cls.ctsc.objects.model.sayen.dto;

public class VerifyRequest {

	String email;
	String password;
	String transactionId;
	String verificationCode;

	public VerifyRequest(String email, String password, String transactionId, String verificationCode) {
		super();
		this.email = email;
		this.password = password;
		this.transactionId = transactionId;
		this.verificationCode = verificationCode;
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

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}

	public String getVerificationCode() {
		return verificationCode;
	}

	public void setVerificationCode(String verificationCode) {
		this.verificationCode = verificationCode;
	}

}
