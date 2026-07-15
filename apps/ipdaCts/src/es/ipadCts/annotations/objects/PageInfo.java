package es.ipadCts.annotations.objects;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
@XmlRootElement()
public class PageInfo
{
	@XmlElement
	private Size Size;

	public Size getSize()
	{
		return Size;
	}

	public void setSize(Size size)
	{
		Size = size;
	}
	
}
