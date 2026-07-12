package es.ipadCts.correspondence;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.GET;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.correspondence.correspondenceBO.GetCorrespondenceBO;
public class GetCorrespondence extends BaseAction
{
	@SuppressWarnings("rawtypes")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public String correspondenceResult(String sUserCode, String inboxId, String language, HttpServletRequest request, String index, String pageSize,String additionalFilter) throws Exception
	{
		GetCorrespondenceBO   getCorrespondenceBO   = new GetCorrespondenceBO();
		GetCorrespondenceVO   correspondenceVO		= new GetCorrespondenceVO();
		CorrespondenceInboxVO correspondenceInboxVO = new CorrespondenceInboxVO();
		try
		{
			correspondenceVO.setErrorMessage(null);
			correspondenceVO.setStatus(1);
			//Correspondence
			List<HashMap> correspondences = getCorrespondenceBO.correspondences(inboxId, sUserCode,language,index,pageSize,additionalFilter);
			correspondenceInboxVO.setCorrespondences(correspondences);
			correspondenceInboxVO.setId(inboxId);
			correspondenceInboxVO.setTotal(getCorrespondenceBO.get_total());
			correspondenceInboxVO.setTotalNew(getCorrespondenceBO.getTotalNew());
			
			
			correspondenceVO.setInbox(correspondenceInboxVO);
			correspondenceVO.setInboxItems(null);
		}
			catch (Exception e)
		{
			e.printStackTrace();
		}
		System.out.println(gson.toJson(correspondenceVO));
		return gson.toJson(correspondenceVO);
	}

}
