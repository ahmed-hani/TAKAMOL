package es.rest.request;

import java.util.Map;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class Attributes {
	
@XmlElement
Map<String, String> Attributes  ;

public Attributes() {
	
}

public Map<String, String> getAttributes() {
	return Attributes;
}

public void setAttributes(Map<String, String> attributes) {
	Attributes = attributes;
}


}
