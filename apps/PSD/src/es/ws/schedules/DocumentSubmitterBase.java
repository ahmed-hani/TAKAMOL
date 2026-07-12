package es.ws.schedules;

import java.io.File;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.tools.ESException;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRecord;
import es.ws.Attachment;
 
public abstract class DocumentSubmitterBase  {
 	private boolean isInitialized = false;
	private static String CTSSchemaName;
	private static String DPORTALSchemaName;
	
	public DocumentSubmitterBase() {
		init();

	}
	
	/**
	 * Initialize the variables CTSSchemaName and DPORTALSchemaName, with the schema names of CTS and DPORTAL
	 * dynamically as defined in param.xml. 
	 */
	private void init() {
		if (isInitialized) {
			return;
		}		
		CTSSchemaName = clsStaticData.getParamString("CTSSCHEMANAME", "CTS");
		DPORTALSchemaName = clsStaticData.dPortalSchema;
		isInitialized = true;
	}
	
	/**
	 * Submit passed document to Jeddah through SOAP WS
	 * @param doc: The document to be submitted
	 */
	public abstract void submitDocument(Document document);



	/**
	 * Submit passed document to Jeddah through SOAP WS
	 * 
	 * @param doc:
	 *            The document to be submitted
	 */
	public void submitDocuments() {
		ArrayList<Document> docs = getDocumentsToSubmit();
		for (Document doc : docs) {
			submitDocument(doc);
		}
	}

	protected abstract ArrayList<Document> getDocumentsToSubmit();

	/**
	 * Update the ISM-MIGRATED field, for the document of the passed folder ID, on database, setting it to 1
	 * @param folderId The ID of the document
	 */
	protected static void updateDocument(String transferID ,String External_Reference,String Comment) {
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			db.executeUpdate("UPDATE CTS_TRANSFER SET  EXTERNAL_REFERENCE ='"+External_Reference+"' WHERE DKEY = " + transferID);
			db.commit();
		} catch (SQLException e) {
			e.printStackTrace();
			System.out.println("Failed to execute update statement due to the following error: " + e.getMessage());
		} catch (ESException e) {
			e.printStackTrace();
			System.out.println("Failed to execute update statement due to the following error: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Failed to execute update statement due to the following error: " + e.getMessage());
		} finally {
			DBUtil.close(db);
		}
		
	}
	
	abstract class Document {
		private String folderID;
		private String transferID;

		public String getFolderId() {
			return folderID;
		}

		public void setFolderID(String folderId) {
			this.folderID = folderId;
		}

		public String getTransferID() {
			return transferID;
		}

		public void setTransferID(String transferID) {
			this.transferID = transferID;
		}
		

	}

}
