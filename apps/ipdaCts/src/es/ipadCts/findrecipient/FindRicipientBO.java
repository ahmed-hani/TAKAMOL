package es.ipadCts.findrecipient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.downloadcoredata.objects.DownloadCoreDataBO;

public class FindRicipientBO extends BaseAction
{
    public static Map<Integer,String> destinationMap = new HashMap<Integer, String>()
    {{
    	put(0, "contact");
    	put(1, "structure");
    	put(2, "Favorites");
    }};
	
	public Object findRec(String sUserCode, String language)
	{
		FindRicipientVO findRecVO = new FindRicipientVO();
		Preference preference = null;
		String currentDep = null;
		String destination = null ; 
		try
		{
			
			preference= CurrentCTSPreferences.getCTSUserPreference(sUserCode);
			currentDep =   preference.getDefaultDepartment();
			
			UserAPI userAPI = new UserAPI(sUserCode);
			Long userId  = userAPI.getUser().getUserID();
			RoleAPI rapi= new RoleAPI(currentDep);
			String orgId = String.valueOf(rapi.getRole().getRoleID());  
			
			DownloadCoreDataBO downloadCoreDataBO = new DownloadCoreDataBO ();
			List sectionsList = new ArrayList();
			Map sectionMap   = new HashMap();
			List listDestination  = new ArrayList();
			
			  for(int i = 0 ;i<3;i++)
		    {
		    	sectionMap 	   = new HashMap();
		    	listDestination = new ArrayList();
		    	
		    	
		    	downloadCoreDataBO.fillListDestination(listDestination,i,orgId,currentDep,userId,sUserCode);
		    	CurrentESSession.loadUserInfo(sUserCode);
		    	sectionMap.put("Destination",listDestination);
		    	sectionMap.put("Id",i);
		    	/*if(i==0)
		    	{
		    		destination = "contact";
		    	}
		    	else 
		    		if (i==1)
		    		{
		    			destination = "structure";
		    		}
	    		else 
	    			if (i==2)
	    			{
	    				destination = "Favorites";
	    			}*/
		    	sectionMap.put("Value",clsStaticData.transKeyWord(destinationMap.get(i),language.toUpperCase()));
		    	sectionsList.add(sectionMap);
		    }
			
			findRecVO.setErrorMessage(null);
			findRecVO.setStatus(1);
			findRecVO.setSections(sectionsList);
		}
		catch (Exception e) 
		{
			e.printStackTrace();
		}
		return gson.toJson(findRecVO);
	}

}
