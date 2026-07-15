package es.cls.ctsc.objects.model;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.sysobjects.UserAPI;
import es.cls.ctsc.objects.CTSArchiveStructure;

public class CTSFilingPlan{

	private String AddedById;
	private String Description;
	private String Id;
	private String Name;
	private String Order;
	private String ParentId;
	private String Type;
	
	public CTSFilingPlan(){}
	
	public CTSFilingPlan(CTSArchiveStructure ctsArchStructure)
	{
		AddedById= ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.CREATED_BY, "");
		Description= ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_DESCRIPTION, "");
		Id= ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.DKEY, "");
		Name= ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_NAME, "");
		Order= ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_ORDER, "");
		ParentId= ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.PARENT_DKEY, "");
		Type= ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_TYPE, "");
	}
	
	
	
	public static JSONArray getFilingPlan()
	{
		JSONArray jsonRet = null;
		List<CTSArchiveStructure> filingPlan;
		try {
		    jsonRet = new JSONArray();
			filingPlan = CTSArchiveStructure.getFilingPlan();
			for(CTSArchiveStructure file: filingPlan)
			{
				jsonRet.put(getFile(file));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} 
		return jsonRet;
	}
	
	public static JSONObject getFile(CTSArchiveStructure ctsArchStructure)
	{
		JSONObject jsonRet = null;
		String parentId = null;
		long user = -1;
		try {
		    jsonRet = new JSONObject();
		    user = new UserAPI(ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.CREATED_BY, "")).getUser().getUserID();
		    jsonRet.put("AddedById", user);
		    jsonRet.put("Description", ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_DESCRIPTION, ""));
		    jsonRet.put("Id", Long.valueOf(ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.DKEY, "")));
		    jsonRet.put("Name", ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_NAME, ""));
		    jsonRet.put("Order", ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_ORDER, ""));
		    parentId = ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.PARENT_DKEY, "");
		    jsonRet.put("ParentId", (parentId==null || parentId.isEmpty())?null:Long.valueOf(parentId));
		    jsonRet.put("Type", Long.valueOf(ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_TYPE, "")));
		  			 
		} catch (Exception e) {
			e.printStackTrace();
		} 
		return jsonRet;
	}
}
