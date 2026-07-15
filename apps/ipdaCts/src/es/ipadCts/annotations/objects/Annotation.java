package es.ipadCts.annotations.objects;

import javax.xml.bind.annotation.XmlRootElement;

import org.codehaus.jackson.annotate.JsonProperty;
@XmlRootElement()
public class Annotation
{
	@JsonProperty("X")
    private String     x;
	@JsonProperty("Page")
    private String     page;
	@JsonProperty("ParentWidth")
    private String     parentWidth;
	@JsonProperty("New")
    private String     isNew;
	@JsonProperty("Id")
    private String     id;
	@JsonProperty("Y")
    private String     y;
	@JsonProperty("Height")
    private String     height;
	@JsonProperty("Hidden")
    private String     hidden;
	@JsonProperty("Width")
    private String     width;
	@JsonProperty("ImageByte")
	private String     imageByte;
	@JsonProperty("Type")
	private String     type;
	@JsonProperty("ParentHeight")
	private String     parentHeight;
	@JsonProperty("Readonly")
	private String     readonly;
	@JsonProperty("ImageName")
	private String     imageName;
	
	
	
    
    
}
