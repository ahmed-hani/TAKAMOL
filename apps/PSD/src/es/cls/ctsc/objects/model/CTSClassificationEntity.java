package es.cls.ctsc.objects.model;

import java.util.Hashtable;
import java.util.List;

import org.json.JSONArray;

import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.utilities.PSDUtils;

public class CTSClassificationEntity extends ACTSDBObject{
	
	public static final class Table {
		public static final String TableName = "LKP_AGENCY_CLASSIFICATION";
		public static final String DKEY = "DKEY";
		public static final String DESCRIPTION = "DESCRIPTION";
		public static final String DESCRIPTION_AR = "DESCRIPTION_AR";
		public static final String CLASSIFICATION_TYPE = "CLASSIFICATION_TYPE";
		public static final String CREATED_BY = "CREATED_BY";
		public static final String AGENCY_ID = "AGENCY_ID";
	}
	public CTSClassificationEntity() throws Exception {
		super(Table.TableName);
	}
	public CTSClassificationEntity(String id) throws Exception {
		super(Table.TableName,id);
	}
	
	public JSONArray getAgencyClassifications(String departmentName, long classificationType)
	{
		
		JSONArray jsonRet = new JSONArray();
		try
		{
			// get agency of this role
			long agencyId = PSDUtils.getRoleAgency(departmentName);
			CTSObjectsFactory<CTSClassificationEntity> fct = new CTSObjectsFactory<CTSClassificationEntity>(CTSClassificationEntity.class, CTSClassificationEntity.Table.TableName);
			List<CTSClassificationEntity> classifications = fct.list("select * from " + CTSClassificationEntity.Table.TableName + " where " + CTSClassificationEntity.Table.AGENCY_ID + " = " + agencyId + " AND " + CTSClassificationEntity.Table.CLASSIFICATION_TYPE + " = " + classificationType);
			for(CTSClassificationEntity classification : classifications)
			{
				jsonRet.put(CTSUtilities.getJsonObjectData(classification.getAttributes()));
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		return jsonRet;
	}
	
	public void addClassification(String description, String descriptionAr, int classificationType, String userCode)
	{
		try{
			// Get the main department of the user
			String mainDep = PSDUtils.getUserMainDepartment(userCode);
			// Get the agency of the main department
			long agencyId = PSDUtils.getRoleAgency(mainDep);
						
			CTSClassificationEntity classification = new CTSClassificationEntity();
			classification.setAttribute(CTSClassificationEntity.Table.DESCRIPTION, description);
			classification.setAttribute(CTSClassificationEntity.Table.DESCRIPTION_AR, descriptionAr);
			classification.setAttribute(CTSClassificationEntity.Table.CLASSIFICATION_TYPE, classificationType);
			classification.setAttribute(CTSClassificationEntity.Table.CREATED_BY, userCode);
			classification.setAttribute(CTSClassificationEntity.Table.AGENCY_ID, agencyId);
			
			classification.save();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
	}
	
}
