package es.ipadCts.annotations.objects;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement()
public class Highlight extends BaseAnnotation
{
	@XmlElement
	 private double Z ;
	@XmlElement
     private double W ;
	public double getZ()
	{
		return Z;
	}
	public void setZ(double z)
	{
		Z = z;
	}
	public double getW()
	{
		return W;
	}
	public void setW(double w)
	{
		W = w;
	}

}
