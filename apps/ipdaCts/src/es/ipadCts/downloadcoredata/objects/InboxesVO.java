package es.ipadCts.downloadcoredata.objects;
import java.util.List;

public class InboxesVO
{
	private List<DataItemsVO> DataItems;
	private int id ; 
	
	
	
	public List<DataItemsVO> getDataItems()
	{
		return DataItems;
	}
	public void setDataItems(List<DataItemsVO> dataItems)
	{
		DataItems = dataItems;
	}
	public int getId()
	{
		return id;
	}
	public void setId(int id)
	{
		this.id = id;
	}
}
