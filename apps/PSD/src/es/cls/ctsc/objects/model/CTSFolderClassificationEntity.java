package es.cls.ctsc.objects.model;

import java.sql.ResultSet;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.services.CTSCService;

public class CTSFolderClassificationEntity extends ACTSDBObject{
	
	public static final class Table {
		public static final String TableName = "CTS_DOCUMENT_CLASSIFICATION";
		public static final String DKEY = "DKEY";
		public static final String FOLDER_ID = "FOLDER_ID";
		public static final String CLASSIFICATION_ID = "CLASSIFICATION_ID";
		public static final String CREATED_BY = "CREATED_BY";
	}
	public CTSFolderClassificationEntity() throws Exception {
		super(Table.TableName);
	}
	public CTSFolderClassificationEntity(String id) throws Exception {
		super(Table.TableName,id);
	}
	
	public boolean addDocumentClassification(String folderId, String classificationId, String addedByUser)
	{
		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		boolean result = true;
		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			dbUtil = new DBUtil(ctscService.getDBName());
			
			// Check if classification already exists
			String query = "select * from CTS_DOCUMENT_CLASSIFICATION where folder_id = '" + folderId + "' and classification_id = '" + classificationId + "'";
			rs = dbUtil.execQuery(query);
			if(rs.next())
			{
				result = false;
			}
			else
			{
				CTSFolderClassificationEntity ctsFolderClassificationEntity = new CTSFolderClassificationEntity();
				ctsFolderClassificationEntity.setAttribute(CTSFolderClassificationEntity.Table.FOLDER_ID, folderId);
				ctsFolderClassificationEntity.setAttribute(CTSFolderClassificationEntity.Table.CLASSIFICATION_ID, classificationId);
				ctsFolderClassificationEntity.setAttribute(CTSFolderClassificationEntity.Table.CREATED_BY, addedByUser);
				
				ctsFolderClassificationEntity.save();
			}
			
		}
		catch(Exception ex)
		{
			result = false;
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.close(dbUtil);
		}
		
		return result;
	}
	
	public boolean editDocumentClassification( int classificationDkey, String newClassificationId, String folderId)
	{
		
		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		boolean result = true;
		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			dbUtil = new DBUtil(ctscService.getDBName());
			
			// Check if classification already exists
			String query = "select * from CTS_DOCUMENT_CLASSIFICATION where folder_id = '" + folderId + "' and classification_id = '" + newClassificationId + "'";
			rs = dbUtil.execQuery(query);
			if(rs.next())
			{
				result = false;
			}
			else
			{
				CTSFolderClassificationEntity ctsFolderClassificationEntity = new CTSFolderClassificationEntity(String.valueOf(classificationDkey));
				ctsFolderClassificationEntity.setAttribute(CTSFolderClassificationEntity.Table.CLASSIFICATION_ID, newClassificationId);
				ctsFolderClassificationEntity.save();
			}
		}
		catch(Exception ex)
		{
			result = false;
			ex.printStackTrace();
		}finally{
			dbUtil.close();
		}
		return result;
	}
	
}
