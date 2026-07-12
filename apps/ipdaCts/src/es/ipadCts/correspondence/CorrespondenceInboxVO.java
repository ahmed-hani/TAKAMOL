package es.ipadCts.correspondence;
import java.util.HashMap;
import java.util.List;

public class CorrespondenceInboxVO
{
	@SuppressWarnings("rawtypes")
	private List<HashMap>   Correspondences;
	private String		    Id;
	private int		        Total;
	private int				TotalNew;
	
	
	public void setTotalNew(int totalNew)
	{
		TotalNew = totalNew;
	}
	public int getTotalNew()
	{
		return TotalNew;
	}
	public String getId()
	{
		return Id;
	}
	public void setId(String id)
	{
		Id = id;
	}
	public int getTotal()
	{
		return Total;
	}
	public void setTotal(int total)
	{
		Total = total;
	}
	@SuppressWarnings("rawtypes")
	public List<HashMap> getCorrespondences()
	{
		return Correspondences;
	}
	@SuppressWarnings("rawtypes")
	public void setCorrespondences(List<HashMap> correspondences)
	{
		Correspondences = correspondences;
	}
}
