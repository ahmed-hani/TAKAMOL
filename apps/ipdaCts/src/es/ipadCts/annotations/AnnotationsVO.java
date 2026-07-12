package es.ipadCts.annotations;

import java.util.List;

public class AnnotationsVO
{
	private List Highlights ; 
	private List Notes ; 
	private List PageInfo ; 
	private List Signatures ;
	public List getHighlights()
	{
		return Highlights;
	}
	public void setHighlights(List highlights)
	{
		Highlights = highlights;
	}
	public List getNotes()
	{
		return Notes;
	}
	public void setNotes(List notes)
	{
		Notes = notes;
	}
	public List getPageInfo()
	{
		return PageInfo;
	}
	public void setPageInfo(List pageInfo)
	{
		PageInfo = pageInfo;
	}
	public List getSignatures()
	{
		return Signatures;
	}
	public void setSignatures(List signatures)
	{
		Signatures = signatures;
	} 
	
	
}
