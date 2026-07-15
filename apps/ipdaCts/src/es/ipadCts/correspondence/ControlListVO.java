package es.ipadCts.correspondence;

import java.util.HashMap;
import java.util.List;

public class ControlListVO
{
	@SuppressWarnings("rawtypes")
	private List<HashMap>   CustomToolbarItems;
	@SuppressWarnings("rawtypes")
	private List<HashMap>  ToolbarItems;
	
	@SuppressWarnings("rawtypes")
	public List<HashMap> getCustomToolbarItems()
	{
		return CustomToolbarItems;
	}
	@SuppressWarnings("rawtypes")
	public void setCustomToolbarItems(List<HashMap> customToolbarItems)
	{
		CustomToolbarItems = customToolbarItems;
	}
	@SuppressWarnings("rawtypes")
	public List<HashMap> getToolbarItems()
	{
		return ToolbarItems;
	}
	@SuppressWarnings("rawtypes")
	public void setToolbarItems(List<HashMap> toolbarItems)
	{
		ToolbarItems = toolbarItems;
	}
}
