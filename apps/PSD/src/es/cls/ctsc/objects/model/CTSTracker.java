package es.cls.ctsc.objects.model;

import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.Transfer;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import org.json.JSONObject;

public class CTSTracker {
	private String folderID;

	public CTSTracker(String folderID) {
		this.folderID = folderID;
	}

	public JSONObject getJsonData() throws Exception {
		CTSObjectsFactory fct = new CTSObjectsFactory(Transfer.class, "CTS_TRANSFER");
//		String Query = "select * from CTS_TRANSFER where FOLDER_ID=" + this.folderID + " order by " + "DKEY";
		
		String query = null;
		DBUtil db = null;
		String transfersQuery = null;
		PreparedStatement transfersSt = null;
		ResultSet transfersRes = null;
		ArrayList<String> transfersIdsArray = new ArrayList<>();
		String transfersIds = null;
		JSONObject ret = null;
		
		try {
			db = new DBUtil("CTS");
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				transfersQuery = "WITH RESULT (DKEY, PARENT_TRANSFER) AS ( " + 
						 "SELECT DKEY, PARENT_TRANSFER FROM CTS_TRANSFER WHERE FOLDER_ID = ? " +
						 "UNION ALL " +
						 "SELECT T.DKEY, T.PARENT_TRANSFER FROM CTS_TRANSFER AS T JOIN RESULT ON RESULT.PARENT_TRANSFER = T.DKEY ) " +
						 "SELECT * FROM RESULT ";
				
				transfersSt = db.getConnection().prepareStatement(transfersQuery.toString());
				transfersSt.setString(1, this.folderID);
				transfersRes = transfersSt.executeQuery();
				
				while(transfersRes.next()) {
					transfersIdsArray.add(transfersRes.getString("DKEY"));
				}
				
				transfersIds = String.join(",", transfersIdsArray);
				
				query = " SELECT * FROM CTS_TRANSFER WHERE DKEY in (" + transfersIds + ") ";
			}
			else {
				query = "select * from (select * from cts_transfer where  FOLDER_ID = " + this.folderID + ") CONNECT BY PRIOR dkey = parent_transfer  START WITH parent_transfer IS NULL";			
			}
			
			ObjectList allTransfers = fct.list(query);
			if (allTransfers.size() == 0) {
				throw new Exception("No transfers for this folder");
			}
			TransferNode mainNode = new TransferNode((Transfer) allTransfers.get(0), allTransfers);
			ret = mainNode.toJson();
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(transfersRes);
			DBUtil.close(db);
		}
		return ret;
	}
}