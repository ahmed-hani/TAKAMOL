package es.cls.ctsc.MOE.apps.MOMRA.src.es.cls.ctsc.objects.transfer;

import org.jdom.Element;

public class Recepient {
	public static enum ActorType {
		ROLE, USER
	}

	public static enum TransferType {
		TO, CC
	}

	private ActorType type;
	private String code;
	private String dept;
	private TransferType transferType;
	private String isExternal;
	public Recepient(Element elt, TransferType transferType) {
		this(ActorType.valueOf(elt.getName()), elt.getText(), transferType);

	}
    
	public TransferType getTransferType() {
		return transferType;
	}

	public void setTransferType(TransferType transferType) {
		this.transferType = transferType;
	}

	public Recepient(ActorType type, String code, TransferType transferType) {

		this.type = type;
		this.code = code;
		this.transferType = transferType;
	}
	//mahmoud
	public Recepient(ActorType type, String code,String dept, TransferType transferType) {

		this.type = type;
		this.code = code;
		this.transferType = transferType;
		this.dept = dept;
	}
	
	public Recepient(ActorType type, String code, TransferType transferType,String IsExternal) {

		this.type = type;
		this.code = code;
		this.transferType = transferType;
		this.isExternal  = IsExternal;
	}
	
	public String getIsExternal()
	{
		return this.isExternal;
	}
	
	public ActorType getType() {
		return type;
	}

	public void setType(ActorType type) {
		this.type = type;
	}
	
	public void setIsExternal(String isExternal)
	{
		this.isExternal = isExternal;
	}
	

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getDept() {
		return dept;
	}

	public void setDept(String dept) {
		this.dept = dept;
	}
	
}
