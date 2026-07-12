package es.ipadCts.annotations.objects;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
@XmlRootElement()
public class DocumentNotesResult
{
	@XmlElement
	 private String     Token ;
	@XmlElement
	private List<Sign> Signatures ;
	@XmlElement
	private PageInfo 	PageInfo ;
	@XmlElement
     private Annotation Annotations ; 
     public String getToken()
	{
		return Token;
	}
	public void setToken(String token)
	{
		Token = token;
	}
	public PageInfo getPageInfo()
	{
		return PageInfo;
	}
	public void setPageInfo(PageInfo pageInfo)
	{
		PageInfo = pageInfo;
	}
	public List<Sign> getSignatures()
	{
		return Signatures;
	}
	public void setSignatures(List<Sign> signatures)
	{
		Signatures = signatures;
	}
	public Annotation getAnnotations()
	{
		return Annotations;
	}
	public void setAnnotations(Annotation annotations)
	{
		Annotations = annotations;
	}
}
