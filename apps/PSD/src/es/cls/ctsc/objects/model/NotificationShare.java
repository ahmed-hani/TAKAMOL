package es.cls.ctsc.objects.model;

public class NotificationShare 
{
	private String dkey;
	private String title;
	private String subject;
	
	public NotificationShare(String dkey,String title,String subject){
		this.dkey = dkey;
		this.title = title;
		this.subject = subject;
	}
	
	public String getDkey() {
		return dkey;
	}
	public void setDkey(String dkey) {
		this.dkey = dkey;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	
	

}
