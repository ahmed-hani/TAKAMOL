/**
 * 
 */
package es.cls.dms.doc;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRecordAPI;

/**
 * @author ara
 *
 */
public class ESDocRecordExt extends ESDocRecordAPI{
	
	public ESDocRecordExt(String dBName, String tableName, String recordKey, boolean check, DBUtil dbsys, DBUtil dbdata) throws Exception {
		
		super(dBName, tableName, recordKey);
		if(dbsys == null)
		{
			dbsys = new DBUtil();
		}
		if(dbdata == null)
		{
			dbdata = new DBUtil(dBName);
		}
		setDBTransaction(dbdata, dbsys);
		
	}

    protected void checkRecord() throws Exception {    	
    	if(getDbData() == null)
    		return;
    	else if (!exists(getRecordKey())) {
            throw new Exception("*** Record does not exist : " + this);
        }
    }

	@Override
    protected boolean exists(String key) {
        boolean bRet = false;

        DBUtil db = null;
        ResultSet rs = null;
        try {
        	if(getDbData()!= null)
        		db = getDbData();
        	else
        	{
        		db = new DBUtil(getDBName());	
        	}
            
            List<DBUtil.Field> lectFields = new ArrayList<DBUtil.Field>();

            String sql = "SELECT " + getTableDesc().getUKField() + " FROM " + getDBTable() + " WHERE " + getTableDesc().getUKField() + "=?";
            if (getTableDesc().isNumeric(getTableDesc().getUKField())) {
                lectFields.add(new DBUtil.Field(getTableDesc().getUKField(), key, java.sql.Types.NUMERIC));
            }
            else {
                lectFields.add(new DBUtil.Field(getTableDesc().getUKField(), key));
            }
            rs = db.execQueryPrepareStatement(getDBTable(), sql, lectFields);

            if (rs != null && rs.next()) {
                bRet = true;
            }
        }
        catch (Exception e) {
            clsStaticData.tra.debug(e);
        }
        finally {
            DBUtil.closeRS(rs);
            if(getDbData()== null)
            	DBUtil.close(db);
        }
        return bRet;
    }
}
