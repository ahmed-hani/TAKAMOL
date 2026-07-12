package es.cls.ctsc.objects.model;

import java.util.HashMap;
import java.util.List;

import org.json.JSONArray;

import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class CTSBranch extends ACTSDBObject{
	
	public static final class Table {
		public static final String TableName = "CTS_LOOKUP_BRANCH";
		public static final String BRANCH_ID = "BRANCH_ID";
		public static final String BRANCH_NAME = "BRANCH_NAME";
	}
	public CTSBranch() throws Exception {
		super(Table.TableName);
	}
	public CTSBranch(String id) throws Exception {
		super(Table.TableName,id);
	}
	
	public JSONArray getBranchList(){
		JSONArray jsonRet = new JSONArray();
		try{
			CTSObjectsFactory<CTSBranch> fct = new CTSObjectsFactory<CTSBranch>(CTSBranch.class, CTSBranch.Table.TableName);
			List<CTSBranch> branchList = fct.list("select * from " + CTSBranch.Table.TableName);
			for(CTSBranch branch : branchList){
				jsonRet.put(CTSUtilities.getJsonObjectData(branch.getAttributes()));
			}
		}catch(Exception ex){
			ex.printStackTrace();
		}
		return jsonRet;
	}
	public HashMap<String , String> getBranchMap(){
		HashMap<String , String> branchArray = new HashMap();
		try{
			CTSObjectsFactory<CTSBranch> fct = new CTSObjectsFactory<CTSBranch>(CTSBranch.class, CTSBranch.Table.TableName);
			List<CTSBranch> branchList = fct.list("select * from " + CTSBranch.Table.TableName);
			branchArray.put("0", "");
			for(CTSBranch branch : branchList){
				branchArray.put(branch.getStringAttribute(CTSBranch.Table.BRANCH_ID, ""), branch.getStringAttribute(CTSBranch.Table.BRANCH_NAME, ""));
			}
		}catch(Exception ex){
			ex.printStackTrace();
		}
		return branchArray;
	}
}