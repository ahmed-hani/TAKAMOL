package es.cls.ctsc.objects;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.db.DBUtil;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class CTSExternalOrganization extends ACTSDBObject{
	
	public static final class Table {
		public static final String TableName = "CTS_EXT_ORGANIZATION";
		public static final String DKEY = "DKEY";
		public static final String ORG_NAME = "ORG_NAME";
		public static final String ORG_NAME_AR = "ORG_NAME_AR";
		public static final String ORG_ADR = "ORG_ADR";
		public static final String ORG_EMAIL = "ORG_EMAIL";
		public static final String ORG_TEL = "ORG_TEL";
		public static final String IS_INTERNAL = "IS_INTERNAL";
		public static final String ORG_CODE = "ORG_CODE";
	}
	public CTSExternalOrganization() throws Exception {
		super(Table.TableName);
	}
	public CTSExternalOrganization(String id) throws Exception {
		super(Table.TableName,id);
	}
	
	public static List<CTSExternalOrganization> getAllExternalOrganizations() throws Exception {
		
		/*DBUtil dbUtil = null;
		ResultSet rs = null;
		List<CTSExternalOrganization> lst = new ArrayList<CTSExternalOrganization>();
		try
		{
			dbUtil = new DBUtil("CTS");
			String sql = "select * from cts_ext_organization";
			rs = dbUtil.execQuery(sql);
			while(rs.next())
			{
				CTSExternalOrganization ext = new CTSExternalOrganization();
				ext.setAttribute("DKEY", rs.getString("DKEY"));
				ext.setAttribute("ORG_NAME", "ORG_NAME");
				lst.add(ext);
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}
		
		return lst;*/
		
		CTSObjectsFactory<CTSExternalOrganization> fct = new CTSObjectsFactory<CTSExternalOrganization>(CTSExternalOrganization.class, CTSExternalOrganization.Table.TableName);
		return fct.listAll();
	}
	
	public static List<CTSExternalOrganization> getAllExternalOrganizations(String filter) throws Exception {
		CTSObjectsFactory<CTSExternalOrganization> fct = new CTSObjectsFactory<CTSExternalOrganization>(CTSExternalOrganization.class, CTSExternalOrganization.Table.TableName);
		return fct.list("select * from " + CTSExternalOrganization.Table.TableName + " where " + CTSExternalOrganization.Table.IS_INTERNAL + " <> 1 AND(UPPER("+CTSExternalOrganization.Table.ORG_NAME_AR+") like upper('%"+filter+"%') OR  UPPER("+CTSExternalOrganization.Table.DKEY+") like upper('%"+filter+"%'))" );
	}
	
	public static List<CTSExternalOrganization> getAllExternalOrganizationsByDkey(int DKEY) throws Exception {
		CTSObjectsFactory<CTSExternalOrganization> fct = new CTSObjectsFactory<CTSExternalOrganization>(CTSExternalOrganization.class, CTSExternalOrganization.Table.TableName);
		return fct.list("select * from " + CTSExternalOrganization.Table.TableName + " where   "+CTSExternalOrganization.Table.DKEY+"='"+DKEY+"' " );
	}
	
	
	//daf
	public static void AddExternalOrganization(String token,String Name,String NameAr,String Address,String Email,String Telephone) throws Exception {
		
		CTSExternalOrganization extOrg = new CTSExternalOrganization();
		extOrg.setAttribute(CTSExternalOrganization.Table.ORG_NAME, Name);
		extOrg.setAttribute(CTSExternalOrganization.Table.ORG_NAME_AR, NameAr);
		extOrg.setAttribute(CTSExternalOrganization.Table.ORG_ADR, Address);
		extOrg.setAttribute(CTSExternalOrganization.Table.ORG_EMAIL, Email);
		extOrg.setAttribute(CTSExternalOrganization.Table.ORG_TEL, Telephone);
		
		extOrg.save();
	}
	
}
