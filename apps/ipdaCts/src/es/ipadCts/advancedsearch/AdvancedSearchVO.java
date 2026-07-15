package es.ipadCts.advancedsearch;

import java.util.List;
import java.util.Map;

public class AdvancedSearchVO
{
	private String ErrorMessage ; 
	private int Status ;
	private List <Map<String,Object>> Controls;
	private String SearchTypes ;
	
	
	
	
	
	public String getSearchTypes()
	{
		return SearchTypes;
	}
	public void setSearchTypes(String searchTypes)
	{
		SearchTypes = searchTypes;
	}
	public String getErrorMessage()
	{
		return ErrorMessage;
	}
	public void setErrorMessage(String errorMessage)
	{
		ErrorMessage = errorMessage;
	}
	
	public int getStatus()
	{
		return Status;
	}
	public void setStatus(int status)
	{
		Status = status;
	}
	public List<Map<String, Object>> getControls()
	{
		return Controls;
	}
	public void setControls(List<Map<String, Object>> controls)
	{
		Controls = controls;
	}
}
