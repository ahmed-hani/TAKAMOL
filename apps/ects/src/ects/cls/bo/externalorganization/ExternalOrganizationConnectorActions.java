package ects.cls.bo.externalorganization;

import java.sql.PreparedStatement;
import java.util.Hashtable;
import java.util.Vector;

import org.jdom.Element;

import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;

public class ExternalOrganizationConnectorActions extends BaseDispatcher{

	@Override
	protected Element buildDefaultRootElement() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected String getFMRoot() {
		// TODO Auto-generated method stub
		return null;
	}
	//Add new external organization
	public void cmd_saveexternalorganization() throws Exception {
	
		try {
			Record rec = new Record("CTS", "CTS_EXT_ORGANIZATION_NEW");
			if (params.checkTemplate() && params.initParams() && params.checkParams()) {
				Hashtable ht = new Hashtable<>();
				for (Object strName : params.getParameterNames()) {
					String strValue = params.getRequestParam(strName.toString(), "");
					if(!strName.toString().equals("C"))
					{
						ht.put(strName.toString(), strValue);
					}
				}
				  rec.addRecord(ht, new UpdateLinksAndFT());
				   rec.execute(new UpdateLinksAndFT());
				}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	//Edit  external organization
	public void cmd_editexternalorganization() throws Exception {
		
		DBUtil db = null;
		Vector<Field> fieldsResult = null;
		Vector fieldsWhere = null;
		fieldsWhere = new Vector();
		PreparedStatement preparedStatement = null;
		String id = getParamS("DKEY", "");
		try {
			db = new DBUtil("CTS");
			fieldsResult = new Vector();
		   if (params.checkTemplate() && params.initParams() && params.checkParams()) {
			Hashtable ht = new Hashtable<>();
			for (Object strName : params.getParameterNames()) {
				String strValue = params.getRequestParam(strName.toString(), "");
				if (!strName.toString().equals("C") && !strName.toString().equals("DKEY")) {
					fieldsResult.add(new Field(strName.toString(), strValue));
				}
				if (strName.toString().equals("DKEY")) {
					fieldsWhere.add(new Field(strName.toString(), strValue));
				}
			}
		}
			db.execUpdatePrepareStatement("CTS_EXT_ORGANIZATION", fieldsResult, fieldsWhere);
			
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.close(db);
			DBUtil.closePrepareStatement(preparedStatement);
		}
	}
	
	//delete  external organization
	public void cmd_deleteexternalorganization() throws Exception {
		String id = getParamS("id", "");
		try {
			SqlTool.execute("CTS", "delete from CTS_EXT_ORGANIZATION where dkey = " + id);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
}
