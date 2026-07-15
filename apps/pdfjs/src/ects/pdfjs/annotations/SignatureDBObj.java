package ects.pdfjs.annotations;

import es.cls.uri.ESURI;

public class SignatureDBObj {
	private String dKey;
	private ESURI ImageURI;
	private ESURI keyStoreURI;
	private String keyStorePassword;
	private String Title;
	private String name;
	private boolean showTitle;
	private String pin;
	private String path;
	private String permanentPath;
	private String signType;
	
	
	
	
	public String getSignType() {
		return signType;
	}
	public void setSignType(String signType) {
		this.signType = signType;
	}
	public String getdKey() {
		return dKey;
	}
	public void setdKey(String dKey) {
		this.dKey = dKey;
	}
	public ESURI getImageURI() {
		return ImageURI;
	}
	public void setImageURI(ESURI imageURI) {
		ImageURI = imageURI;
	}
	public ESURI getKeyStoreURI() {
		return keyStoreURI;
	}
	public void setKeyStoreURI(ESURI keyStoreURI) {
		this.keyStoreURI = keyStoreURI;
	}

	public String getKeyStorePassword() {
		return keyStorePassword;
	}
	public void setKeyStorePassword(String keyStorePassword) {
		this.keyStorePassword = keyStorePassword;
	}
	public String getTitle() {
		return Title;
	}
	public void setTitle(String title) {
		Title = title;
	}
	public boolean isShowTitle() {
		return showTitle;
	}
	public void setShowTitle(boolean showTitle) {
		this.showTitle = showTitle;
	}
	public String getPin() {
		return pin;
	}
	public void setPin(String pin) {
		this.pin = pin;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getPath() {
		return path;
	}
	public void setPath(String path) {
		this.path = path;
	}
	public void setPermanentPath(String permanentPath){
		this.permanentPath = permanentPath;
	}
	public String getPermanentPath(){
		return this.permanentPath;
	}
}
