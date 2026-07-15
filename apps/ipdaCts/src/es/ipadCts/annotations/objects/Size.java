package es.ipadCts.annotations.objects;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement()
public class Size
{
	@XmlElement
	 private double Height ;
	@XmlElement
     private double Width ;
	public double getHeight()
	{
		return Height;
	}
	public void setHeight(double height)
	{
		Height = height;
	}
	public double getWidth()
	{
		return Width;
	}
	public void setWidth(double width)
	{
		Width = width;
	}
}
