package es.cls.mmsc.objects.model;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.services.CTSCService;
import java.sql.ResultSet;

public class MMSGroupDetails extends ACTSDBObject {
	public MMSGroupDetails() throws Exception {
		super("MMS_GROUP_DETAILS");
	}

	public MMSGroupDetails(String id) throws Exception {
		super("MMS_GROUP_DETAILS", id);
	}

	public void deleteGroupDetails(String groupId) throws Exception {
		DBUtil db = null;
		CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
		String dbname = service.getDBName();

		try {
			db = new DBUtil(dbname);
			String sql = "delete from MMS_GROUP_DETAILS where GROUP_ID = " + groupId;
			db.execQuery(sql);
		} catch (Exception var9) {
			var9.printStackTrace();
		} finally {
			DBUtil.close(db);
		}

	}
	

	public void deleteGroupDetailsEntity(String groupId, String entityId) throws Exception {
		DBUtil db = null;
		CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
		String dbname = service.getDBName();
		try {
			db = new DBUtil(dbname);
			String sql = "delete from MMS_GROUP_DETAILS "
					+ "where dkey = "+entityId+" and group_Id = (select dkey from MMS_GROUP "
					+ "where dkey = "+groupId+" and user_code = '"+CurrentESSession.getUserCode()+"')";
			db.execQuery(sql);
		} catch (Exception var9) {
			var9.printStackTrace();
		} finally {
			DBUtil.close(db);
		}

	}

	public ObjectList<MMSGroupDetails> getGroupDetails(String GroupId) throws Exception {
		CTSObjectsFactory<MMSGroupDetails> fct = new CTSObjectsFactory(MMSGroupDetails.class, "MMS_GROUP_DETAILS");
		return fct.list("select * from MMS_GROUP_DETAILS where GROUP_ID = '" + GroupId + "'");
	}

	public void saveGroupDetails(String groupId, String entityType, String selectedEntity) throws Exception {
		try {
			this.setAttribute("GROUP_ID", groupId);
			this.setAttribute("ENTITY_TYPE", entityType);
			this.setAttribute("ENTITY_ID", selectedEntity);
			this.save();
		} catch (Exception var5) {
			var5.printStackTrace();
		}

	}

	public String getEntities(String groupId, String entityType) {
		DBUtil db = null;
		ResultSet rs = null;
		String result = "";
		CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
		String dbname = service.getDBName();

		try {
			db = new DBUtil(dbname);
			String sql = "select ENTITY_ID from MMS_GROUP_DETAILS where GROUP_ID = " + groupId + " and " + "ENTITY_TYPE"
					+ " = '" + entityType + "'";

			for (rs = db.execQuery(sql); rs.next(); result = result + rs.getString("ENTITY_ID") + ",") {
				;
			}

			result = result.substring(0, result.length() - 1);
		} catch (Exception var12) {
			var12.printStackTrace();
		} finally {
			DBUtil.close(db);
		}

		return result;
	}
}