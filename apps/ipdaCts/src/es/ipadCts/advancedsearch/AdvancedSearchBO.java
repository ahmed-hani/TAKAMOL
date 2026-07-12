package es.ipadCts.advancedsearch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.cls.core.clsStaticData;
import es.ipadCts.baseAction.BaseAction;

public class AdvancedSearchBO extends BaseAction
{

	public Object buildAdvancedSearch(String sUserCode, String language)
	{
		AdvancedSearchVO advancedSearchVO = new AdvancedSearchVO();
		try
		{
			List controlList  = new ArrayList();
			Map controlHash   = new HashMap();
			controlHash.put("Id", "REFERENCE_NUMBER");
			controlHash.put("Label", clsStaticData.transKeyWord("REFERENCE_NUMBER",language.toUpperCase()));
			controlHash.put("Options", null);
			controlHash.put("UIControlType", UIControlType.TEXT.ordinal());
			controlList.add(controlHash);
			
			
			controlHash = new HashMap();
			controlHash.put("Id", "label");
			controlHash.put("Label", clsStaticData.transKeyWord("Label",language.toUpperCase()));
			controlHash.put("Options", null);
			controlHash.put("UIControlType", UIControlType.TEXT.ordinal());
			controlList.add(controlHash);
			
			
			controlHash = new HashMap();
			controlHash.put("Id", "TRANSFER_FROM");
			controlHash.put("Label", clsStaticData.transKeyWord("TRANSFER_FROM",language.toUpperCase()));
			controlHash.put("Options", null);
			controlHash.put("UIControlType", UIControlType.TEXT.ordinal());
			controlList.add(controlHash);
			controlHash = new HashMap();
			
			advancedSearchVO.setErrorMessage(null);
			advancedSearchVO.setStatus(1);
			advancedSearchVO.setControls(controlList);
			advancedSearchVO.setSearchTypes(null);
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return gson.toJson(advancedSearchVO);
	}

}
