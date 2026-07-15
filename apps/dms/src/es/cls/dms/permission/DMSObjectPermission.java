package es.cls.dms.permission;

import java.sql.ResultSet;
import java.util.HashMap;

import org.apache.commons.lang.StringUtils;

import com.google.common.base.Strings;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.exception.DMSException;
import es.cls.dms.service.DMSService;

public class DMSObjectPermission {
	
	public DMSObjectPermission() {
		super();
	}

	public String getListObjectKeyByNodeId(String nodeId) throws DMSException {
		String objectKey = "";
		String objectKeys = "";
		DMSService dmsService = null;
		DBUtil dbUtil = null;
		DBUtil portalDB = null;
		ResultSet rs = null;
		String sqlQuery = "";
		String dPortalSchema = "";
		String usercode = CurrentESSession.getUserCode();
		String defaultDepartmentId = CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId", "");
		try {
			dmsService = (DMSService) clsStaticData.getService("dms");
			dbUtil = new DBUtil(dmsService.getDMSDBName());
			portalDB = new DBUtil();
			boolean isSqlServer = portalDB.getJDBCDriverInfo().isSqlServer();
			if(isSqlServer)
				dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
			else
				dPortalSchema = portalDB.getDBShema();
			
			sqlQuery = "select HOR_OBJDKEY"
					+ " from V_DMS_OBJECT_PERMISSIONS"
					+ " where HOR_NODEID = '"+ nodeId +"' and ("
						+ "(ACTOR_NAME = '"+ usercode +"' and ACTOR_TYPE = 'USER')"
						+ " or (ACTOR_NAME = ( SELECT NAME FROM "+dPortalSchema+".CSROLE WHERE DKEY = '"+ defaultDepartmentId +"') and ACTOR_TYPE = 'ROLE'))"
						+ " AND DATEDELET IS NULL AND USERDELET IS NULL";
			rs = dbUtil.execQuery(sqlQuery);
			while (rs.next()) {
				objectKey = rs.getString(1);
				objectKeys += "'"+objectKey+"',";
			}
			if(!Strings.isNullOrEmpty(objectKeys)) {
				objectKeys = objectKeys.substring(0, objectKeys.length()-1);
			}
		} catch (Exception e) {
			clsStaticData.tra.fatal(e.getMessage());
			throw new DMSException(e.getMessage());
		} finally {
			if (null != rs)
				DBUtil.closeRS(rs);
			if (dbUtil != null)
				DBUtil.close(dbUtil);
			if (portalDB != null)
				DBUtil.close(portalDB);

		}
		return objectKeys;
	}
}


