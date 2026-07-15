package es.rest.request;
import javax.xml.bind.annotation.XmlElement;
 
 

public class Attachment { 
	
	@XmlElement
	private String sDocName;
	
	
	@XmlElement
	private String sBase64Content;
	
	@XmlElement
	private String sDescription;
	
	@XmlElement
	private String sProfileURI;
 
	public String getsBase64Content() {
		return sBase64Content;
	}
	public void setsBase64Content(String sBase64Content) {
		this.sBase64Content = sBase64Content;
	}
	public String getsDocName() {
		return sDocName;
	}
	public void setsDocName(String sDocName) {
		this.sDocName = sDocName;
	}
	public String getsDescription() {
		return sDescription;
	}
	public void setsDescription(String sDescription) {
		this.sDescription = sDescription;
	}
	public String getsProfileURI() {
		return sProfileURI;
	}
	public void setsProfileURI(String sProfileURI) {
		this.sProfileURI = sProfileURI;
	}
 
	}