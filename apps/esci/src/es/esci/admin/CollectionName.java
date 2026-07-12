package es.esci.admin;

import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class CollectionName {
	private String name;

	public CollectionName() {
	}

	public CollectionName(String name) {
		this.name = name;
	}
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
