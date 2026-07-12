package es.ipadCts.annotations.objects;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement()
public class Sign extends BaseAnnotation
{
	  @XmlElement
	  private String Id;
	  @XmlElement
      private String Content;
      
	public String getId()
	{
		return Id;
	}
	public void setId(String id)
	{
		Id = id;
	}
	public String getContent()
	{
		return Content;
	}
	public void setContent(String content)
	{
		Content = content;
	}
}
