package ects.cls.bo.request_original;

import org.jdom.Element;
import org.json.JSONObject;

import es.cls.core.db.DBUtil;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;

public class RequestOriginalConnectorActions extends BaseDispatcher  {

	@Override
	protected Element buildDefaultRootElement() {
		return null;
	}

	@Override
	protected String getFMRoot() {
		return null;
	}

	public void cmd_acceptrequest() throws Exception {		
		String requestId = getParamS("id", "");
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			String sql = "UPDATE CTS_ORIGINAL_PAPER_REQUESTS SET ACCEPTED = 1 WHERE DKEY = " + requestId;
			db.executeUpdate(sql);
			JSONObject jsonRet = new JSONObject(); 
	
			processJsonO(jsonRet);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.close(db);
		}
	}
		
	public void cmd_rejectrequest() throws Exception {		
		String requestId = getParamS("id", "");
		String reason = getParamS("reason", "");
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			String sql = "UPDATE CTS_ORIGINAL_PAPER_REQUESTS SET ACCEPTED = 0, REJECT_REASON = '" + reason + "' WHERE DKEY = " + requestId;
			db.executeUpdate(sql);
			JSONObject jsonRet = new JSONObject(); 
			processJsonO(jsonRet);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.close(db);
		}
	}
	
	public void cmd_confirmrequest() throws Exception {		
		String requestId = getParamS("id", "");
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			String sql = "UPDATE CTS_ORIGINAL_PAPER_REQUESTS SET CONFIRMED = 1 WHERE DKEY = " + requestId;
			db.executeUpdate(sql);
			JSONObject jsonRet = new JSONObject(); 
			processJsonO(jsonRet);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.close(db);
		}
	}
}
