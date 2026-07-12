package es.ipadCts.annotations.objects;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement()
public class BaseAnnotation
{
	  @XmlElement
    private int Status ;
	  @XmlElement
    private int AnnotationId ;
	  @XmlElement
    private int AttachmentId ;
	  @XmlElement
    private int Page ;
	  @XmlElement
    private double X ;
	  @XmlElement
    private double Y ;
	  @XmlElement
    private float Height ;
	  @XmlElement
    private float Width ;
	public int getStatus()
	{
		return Status;
	}
	public void setStatus(int status)
	{
		Status = status;
	}
	public int getAnnotationId()
	{
		return AnnotationId;
	}
	public void setAnnotationId(int annotationId)
	{
		AnnotationId = annotationId;
	}
	public int getAttachmentId()
	{
		return AttachmentId;
	}
	public void setAttachmentId(int attachmentId)
	{
		AttachmentId = attachmentId;
	}
	public int getPage()
	{
		return Page;
	}
	public void setPage(int page)
	{
		Page = page;
	}
	public double getX()
	{
		return X;
	}
	public void setX(double x)
	{
		X = x;
	}
	public double getY()
	{
		return Y;
	}
	public void setY(double y)
	{
		Y = y;
	}
	public float getHeight()
	{
		return Height;
	}
	public void setHeight(float height)
	{
		Height = height;
	}
	public float getWidth()
	{
		return Width;
	}
	public void setWidth(float width)
	{
		Width = width;
	}
}
