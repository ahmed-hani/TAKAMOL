package es.ipadCts.login;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;


@XmlRootElement
public class LoginReq1 {
	
	@XmlElement
	boolean includeIcons;
	@XmlElement
	String language;
	@XmlElement
	String initializeData;
	@XmlElement
	String ipAddress;
	@XmlElement
	String macAddress;
	@XmlElement
	String machineName;
	
	
	public boolean isIncludeIcons() {
		return includeIcons;
	}
	public void setIncludeIcons(boolean includeIcons) {
		this.includeIcons = includeIcons;
	}
	public String getLanguage() {
		return language;
	}
	public void setLanguage(String language) {
		this.language = language;
	}
	public boolean getIncludeIcons(){
		return this.includeIcons;
	}
	
	public String getInitializeData() {
		return initializeData;
	}
	public void setInitializeData(String initializeData) {
		this.initializeData = initializeData;
	}
	public String getIpAddress() {
		return ipAddress;
	}
	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}
	public String getMacAddress() {
		return macAddress;
	}
	public void setMacAddress(String macAddress) {
		this.macAddress = macAddress;
	}
	public String getMachineName() {
		return machineName;
	}
	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}
	
	
	

}
