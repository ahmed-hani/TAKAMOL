package es.ipadCts.DismissCopyBO;

import es.cls.ctsc.objects.Transfer;
import es.ipadCts.result.ResultVO;
import es.ipadCts.baseAction.BaseAction;
 
public class DismissCopyBO extends BaseAction
{

	public String dismiss(String sUserCode, String transferId)
	{
		ResultVO resultVO = new ResultVO();
		try 
		{
			Transfer transfer = new Transfer(transferId);
		    transfer.changeStatusTablet("Closed", "Dismiss Copy tablet",sUserCode,"");
			resultVO.setErrorMessage(null);
			resultVO.setStatus(1);
		}
		catch (Exception e )
		{
			e.printStackTrace();
		}
		
		return gson.toJson(resultVO);
	
	}

}
