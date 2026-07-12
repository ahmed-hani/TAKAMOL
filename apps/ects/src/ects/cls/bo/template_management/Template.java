package ects.cls.bo.template_management;

import java.io.File;
import java.io.Serializable;
import java.net.URLDecoder;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.HashMap;
import java.util.Hashtable;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.aspose.words.Bookmark;
import com.aspose.words.BookmarkCollection;

import ects.pdfjs.annotations.AnnotationsBO;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.TableDesc;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.AddressBookVO;
import es.cls.ctsc.LinkVO;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.model.CTSCESDocAPI;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.services.CTSCService;
import es.srv.core.ShowPageDF;
import services.CTSTemplate;

public class Template extends ACTSDBObject implements Serializable {

	public final static String TABLE_NAME = "CTS_TEMPLATE";
	public final static String DB_NAME = "CTS";
	public static final CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	public static final String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
	public static final String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();

	private PreparedStatement ps = null;
	private ResultSet rs = null;
	private DBUtil dbUtil = null;


	public Template() throws Exception {
		super(TABLE_NAME);
	}
	
	public Template(String tableName) throws Exception {
		super(TABLE_NAME);
	}

	public JSONArray getTemplatesByCategoryAndPermissions(String category , String type , boolean create){
		
		JSONArray Jarray = new JSONArray();
		
		StringBuffer sb = new StringBuffer();

		sb.append("  SELECT T.DKEY DKEY, D.DOCNAME DOCNAME, TAB.TABLENAME VIEW_NAME, TAB.DKEY VIEW_ID ,T.TEMPLATE_NAME TEMPLATE_NAME");
		sb.append(" FROM "+Template.TABLE_NAME+" T INNER JOIN " + portalSchema + ".CSDOCS D  ");
		sb.append(" ON (T.DKEY = D.RECORDKEY AND D.CURRENT_VERSION = 'true') ");
		sb.append(" INNER JOIN " + portalSchema + ".CSTABLES TAB ");		
		sb.append(create ? " ON(TAB.TABLENAME = T.C_VIEW_NAME)  " : " ON(TAB.TABLENAME = T.R_VIEW_NAME)  " );
		sb.append(" WHERE D.TABLENAME = 'CTS_TEMPLATE' AND T.TYPE = ? AND (T.IS_DELETED IS NULL OR T.IS_DELETED = 'false')");
		sb.append(create ? " AND T.CREATEE = 'true' AND (T.C_APPEAR_ALL = 'true' " : " AND T.REPLY = 'true' AND (T.R_APPEAR_ALL = 'true' ");
		sb.append("  OR EXISTS (SELECT DISTINCT TR.TEMPLATE_ID FROM CTS_TEMPLATE_RIGHTS TR WHERE TR.ROLE_ID = ? AND TR.TEMPLATE_ID=T.DKEY ");
		sb.append(create ? " AND TR.CREATEE = 'true'))" : " AND TR.REPLY = 'true')) ");

		JSONObject Jobj =  null;
				
		try {
			
			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(sb.toString());
			ps.setString(1, type);
			ps.setString(2, CurrentESSession.getAttributeString("ctsDepartmentID", ""));
			rs = ps.executeQuery();
			
			while (rs.next()) {
				
				String docName = rs.getString("DOCNAME");
				String ext = docName.substring(docName.lastIndexOf("."));

				if (ext.toLowerCase().equals(".doc") || ext.toLowerCase().equals(".docx")) {
					Jobj = new JSONObject();
					Jobj.put("IsFile", "true");
					Jobj.put("ID", rs.getString("DKEY"));
					Jobj.put("Name", rs.getString("TEMPLATE_NAME"));
					Jobj.put("ParentId", "");
					Jobj.put("Path", docName);
					Jobj.put("VIEW_NAME", rs.getString("VIEW_NAME"));
					Jobj.put("VIEW_ID", rs.getString("VIEW_ID"));

					Jarray.put(Jobj);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}		
		return Jarray;
	}

	public JSONObject generateLetter(Hashtable ht, String documentCategoryId, String templateView, String documentId,
			String transferId, String folderTemplateId, clsParams params,boolean MULTIPLE_LETTER,int recipientEntitiesCount) throws Exception {

		JSONObject jsonOb = new JSONObject();
		CTSCESDocAPI esdoc1 = null;
		String attachmentId = "";
		String approvalStatus = "false";
		ESDocRecordAPI record = new ESDocRecordAPI(Template.DB_NAME, Template.TABLE_NAME, documentCategoryId);

		if (record != null) {

			ESDoc[] docs = ESDoc.fromRecord(record, null);
			esdoc1 = new CTSCESDocAPI(docs[0]);

			File f = esdoc1.getFile();
			JSONObject Jobj = null;
			if (f.exists()) {
				String ext = f.getName().substring(f.getName().lastIndexOf("."));
				if (ext.toLowerCase().equals(".doc") || ext.toLowerCase().equals(".docx")) {
					Jobj = new JSONObject();
					Jobj.put("IsFile", "true");
					Jobj.put("Name", esdoc1.getDocName());
					Jobj.put("ParentId", "");
					Jobj.put("Path", esdoc1.getFile().getAbsolutePath());
					Jobj.put("TemplateId", documentCategoryId);
				}
			}

			if (Jobj != null) {

				String templatePath = (String) Jobj.get("Path");
				String templateName = (String) Jobj.get("Name");

				File file = new File(templatePath);
				ESDocParams esParams = new ESDocParams(file);

				String folderId = "1S";
				String attachtype = "A";
				Attachment attach = new Attachment();

				attach.addFileforOriginalTransfer("", folderId, templateName, documentId, transferId, esParams,
						attachtype, true, documentCategoryId, folderId, templateView);

				attachmentId = attach.getStringAttribute(Attachment.Table.DKEY, "");

				JSONObject keysValuesObj = populateBookmarksAskeyValues(templatePath, documentId, documentCategoryId,
						templateView, params);

				Attachment attachment = new Attachment(attachmentId);
				
				if(MULTIPLE_LETTER && recipientEntitiesCount>1){
					
					CTSTemplate.UpdateTemplatesManuallyFromTransferForMultiRecipients(documentId, keysValuesObj.getJSONArray("keys"),
							keysValuesObj.getJSONArray("values"), attachment,MULTIPLE_LETTER,recipientEntitiesCount);
				}else{
					
					CTSTemplate.UpdateTemplatesManuallyFromTransfer(documentId, keysValuesObj.getJSONArray("keys"), keysValuesObj.getJSONArray("values"), attachment);
				}
				
			String serial=	attachment.getStringAttribute("SERIAL", "");
			if(serial!=null && !serial.isEmpty())
			{
				approvalStatus="true";
			}
			AnnotationsBO.deleteAllannotationsandSignatures(attachmentId);
						}
		}

		String itemId = SqlTool.selectOneString("dPortal", "SELECT MAX(DKEY)  FROM CSDOCS WHERE TABLENAME = 'CTS_ATTACHMENT' AND RECORDKEY='" + attachmentId
						+ "'");
		jsonOb.put("attachmentId", attachmentId);
		jsonOb.put("itemId", itemId);
		jsonOb.put("approvalStatus", approvalStatus);
		return jsonOb;

	}

	public JSONObject generateletterReply(Hashtable ht, String documentCategoryId, String templateView,
			String documentId, String transferId, String folderTemplateId,String type, clsParams params,boolean MULTIPLE_LETTER,int recipientEntitiesCount) throws Exception {

		JSONObject jsonOb = new JSONObject();
		String attachmentId = "";
		String approvalStatus = "false";
		if (documentId != null) {
			ht.put("FOLDER_ID", documentId);
		}

		String dkey = updateTemplateDocument(ht, folderTemplateId);

		// Attach Template here

		ESDocRecordAPI record = new ESDocRecordAPI(Template.DB_NAME, Template.TABLE_NAME, documentCategoryId);
		CTSCESDocAPI esdoc1 = null;

		if (record != null) {

			ESDoc[] docs = ESDoc.fromRecord(record, null);
			esdoc1 = new CTSCESDocAPI(docs[0]);

			File f = esdoc1.getFile();
			JSONObject Jobj = null;
			if (f.exists()) {
				String ext = f.getName().substring(f.getName().lastIndexOf("."));
				if (ext.toLowerCase().equals(".doc") || ext.toLowerCase().equals(".docx")) {
					Jobj = new JSONObject();
					Jobj.put("IsFile", "true");
					Jobj.put("Name", esdoc1.getDocName());
					Jobj.put("ParentId", "");
					Jobj.put("Path", esdoc1.getFile().getAbsolutePath());
					Jobj.put("TemplateId", documentCategoryId);
				}
			}

			if (Jobj != null) {

				String templatePath = (String) Jobj.get("Path");
				String templateName = (String) Jobj.get("Name");

				File file = new File(templatePath);
				ESDocParams esParams = new ESDocParams(file);

				String folderId = type.equalsIgnoreCase("G") ? "3S" : "4S";
				String attachtype = "A";
				Attachment attach = new Attachment();

				attach.addFileforOriginalTransfer("", folderId, templateName, documentId, transferId, esParams,
						attachtype, true, documentCategoryId, dkey, templateView);

				attachmentId = attach.getStringAttribute(Attachment.Table.DKEY, "");
				JSONArray bookMarks = getDocumentbookmarks(templatePath);
				JSONArray keysarray = new JSONArray();
				JSONArray valuesarray = new JSONArray();
				JSONArray bookmarksData = getBookmarksData(templateView, bookMarks, dkey, params);
				String Privacy="";
				String Priority="";
				String privacy_priority="";
				for (int rr = 0; rr < bookmarksData.length(); rr++) {
					JSONObject bookmarkObj = new JSONObject();

					bookmarkObj = (JSONObject) bookmarksData.get(rr);

					String ctrltype = "";
					if (!bookmarkObj.isNull("ctrltype")) {
						ctrltype = bookmarkObj.getString("ctrltype");
					}

					String filleddata = "";
					if (!bookmarkObj.isNull("filleddata")) {
						filleddata = bookmarkObj.getString("filleddata");
					}
					String columnname = "";
					if (!bookmarkObj.isNull("columnname")) {
						columnname = bookmarkObj.getString("columnname");
					}

					if (ctrltype.equals("cts_addressbook")) {
						String ccnames = "<ul>";
						String addressBookvalue = "";
						JSONArray filleddataArray = new JSONArray(filleddata);

						for (int tt = 0; tt < filleddataArray.length(); tt++) {
							JSONObject filleddataObj = new JSONObject();
							filleddataObj = (JSONObject) filleddataArray.get(tt);
							String key = filleddataObj.getString("KEY");
							String value = filleddataObj.getString("VALUE");

							addressBookvalue = value;
							ccnames = ccnames + "<li>" + value + "</li>";
						}

						ccnames = ccnames + "</ul>";

						if (filleddataArray.length() > 1) {

							filleddata = ccnames;
						} else {
							filleddata = addressBookvalue;
						}

					} else if (ctrltype.equals("list") || ctrltype.equals("cts_prioritylist") || ctrltype.startsWith("link")) {
		                String pValue=filleddata;
						String arrayvalues = "";
						if (!bookmarkObj.isNull("values")) {
							arrayvalues = bookmarkObj.getString("values");
							JSONObject filleddataObj = new JSONObject(arrayvalues);
							filleddata = filleddataObj.getString(filleddata);
							
							if(columnname.equals("PRIVACY") && !pValue.equals("1")){
								Privacy=filleddata;
								filleddata="";
							}
							if(columnname.equals("PRIVACY")){
								filleddata="";
						}
							if(columnname.equals("PRIORITY") && !pValue.equals("1")){
								Priority=filleddata;
							}
						}

					}
			           if (columnname != null && !columnname.isEmpty()) {
							String valuee = filleddata;
							if (valuee == null)
								valuee = "";
							if(columnname.equals("PRIORITY")){
							}else{
								keysarray.put(columnname);
								valuesarray.put(valuee);
							}
						}
					}
					 if(!Priority.isEmpty() && !Privacy.isEmpty()){
						 privacy_priority=Privacy+" \u0648"+Priority;
						}
					 else if(Priority.isEmpty()){
						 privacy_priority=Privacy;
							}
					 else if(Privacy.isEmpty()){
						 privacy_priority=Priority;
						}
					 if(!privacy_priority.isEmpty()){
						 keysarray.put("PRIORITY");
							valuesarray.put(privacy_priority);
					 }

				Attachment attachment = new Attachment(attachmentId);
                 if(MULTIPLE_LETTER && recipientEntitiesCount>1){
					
					CTSTemplate.UpdateTemplatesManuallyFromTransferForMultiRecipients(documentId, keysarray,
							valuesarray, attachment,MULTIPLE_LETTER,recipientEntitiesCount);
				}else{
					
					CTSTemplate.UpdateTemplatesManuallyFromTransfer(documentId, keysarray, valuesarray, attachment);
				}
				
			
				String serial=	attachment.getStringAttribute("SERIAL", "");
				if(serial!=null && !serial.isEmpty())
				{
					approvalStatus="true";
				}
				AnnotationsBO.deleteAllannotationsandSignatures(attachmentId);
			}
		}

		String itemId = SqlTool.selectOneString("dPortal",
				"SELECT MAX(DKEY)  FROM CSDOCS WHERE TABLENAME = 'CTS_ATTACHMENT' AND RECORDKEY='" + attachmentId
						+ "'");
		jsonOb.put("attachmentId", attachmentId);
		jsonOb.put("itemId", itemId);
		jsonOb.put("approvalStatus", approvalStatus);
		return jsonOb;

	}
	
	public JSONObject populateBookmarksAskeyValues(String templatePath, String documentId, String documentCategoryId,
			String templateView, clsParams params) throws Exception {
		JSONObject result = new JSONObject();
		JSONArray keysarray = new JSONArray();
		JSONArray valuesarray = new JSONArray();
		String Privacy="";
		String Priority="";
		String privacy_priority="";
		JSONArray bookMarks = getDocumentbookmarks(templatePath);
		bookMarks.put("MULTIPLE_LETTER");
		JSONArray bookmarksData = getBookmarksData(templateView, bookMarks, documentId, params);
		for (int rr = 0; rr < bookmarksData.length(); rr++) {
			JSONObject bookmarkObj = new JSONObject();

			bookmarkObj = (JSONObject) bookmarksData.get(rr);

			String ctrltype = "";
			if (!bookmarkObj.isNull("ctrltype")) {
				ctrltype = bookmarkObj.getString("ctrltype");
			}

			String filleddata = "";
			if (!bookmarkObj.isNull("filleddata")) {
				filleddata = bookmarkObj.getString("filleddata");
			}
			String columnname = "";
			if (!bookmarkObj.isNull("columnname")) {
				columnname = bookmarkObj.getString("columnname");
			}

			if (ctrltype.equals("cts_addressbook")) {
				String ccnames = "<ul>";
				String addressBookvalue = "";
				JSONArray filleddataArray = new JSONArray(filleddata);

				for (int tt = 0; tt < filleddataArray.length(); tt++) {
					JSONObject filleddataObj = new JSONObject();
					filleddataObj = (JSONObject) filleddataArray.get(tt);
					String key = filleddataObj.getString("KEY");
					String value = filleddataObj.getString("VALUE");

					addressBookvalue = value;
					ccnames = ccnames + "<li>" + value + "</li>";
				}

				ccnames = ccnames + "</ul>";

				if (filleddataArray.length() > 1) {

					filleddata = ccnames;
				} else {
					filleddata = addressBookvalue;
				}

			} else if (ctrltype.equals("list") || ctrltype.equals("cts_prioritylist") || ctrltype.startsWith("link")) {
                String pValue=filleddata;
				String arrayvalues = "";
				if (!bookmarkObj.isNull("values")) {
					arrayvalues = bookmarkObj.getString("values");
					JSONObject filleddataObj = new JSONObject(arrayvalues);
					filleddata = filleddataObj.getString(filleddata);
					
					if(columnname.equals("PRIVACY") && !pValue.equals("1")){
						Privacy = "("+filleddata+")";
//						filleddata="";
					}
//					if(columnname.equals("PRIVACY")){
//						filleddata="";
//					}
					if(columnname.equals("PRIORITY") && !pValue.equals("1")){
						Priority=filleddata;
					}
				}

			}


           if (columnname != null && !columnname.isEmpty()) {
				String valuee = filleddata;
				if (valuee == null)
					valuee = "";
				if(columnname.equals("PRIORITY") || columnname.equals("PRIVACY")){
				}else{
					keysarray.put(columnname);
					valuesarray.put(valuee);
				}
			}
		}

		 if(!Priority.isEmpty() && !Privacy.isEmpty()){
			 privacy_priority=Privacy+" \u0648"+Priority;
		 }
		 else if(Priority.isEmpty()){
			 privacy_priority=Privacy;
		 }
		 else if(Privacy.isEmpty()){
			 privacy_priority=Priority;
		 }
		 if(!privacy_priority.isEmpty()){
			 keysarray.put("PRIVACY");
			 valuesarray.put(privacy_priority);
		 }
		result.put("keys", keysarray);
		result.put("values", valuesarray);

		return result;
	}

	private JSONArray getDocumentbookmarks(String filePath) throws Exception {

		filePath = URLDecoder.decode(filePath, "UTF-8");
		org.json.JSONArray jsonNames = new org.json.JSONArray();
		org.json.JSONArray jsonId = new org.json.JSONArray();
		org.json.JSONObject jsonOb = new org.json.JSONObject();
		com.aspose.words.Document doc = null;
		File f = new File(filePath);
		doc = new com.aspose.words.Document(f.getPath());
		BookmarkCollection bookmarks = doc.getRange().getBookmarks();
		if (bookmarks.getCount() > 0) {
			for (Bookmark bookmark : bookmarks) {
				String name = bookmark.getName();
				if (!name.equalsIgnoreCase("_GoBack")) {
					jsonNames.put(clsStaticData.transKeyWord(name, CurrentESSession.getPreferedUserLanguage()));
					jsonId.put(name);
				}
			}
		}
		jsonOb.put("TranslatedNames", jsonNames);
		jsonOb.put("IdNames", jsonId);
		return jsonId;
	}
	
	private JSONArray getBookmarksData(String TEMPLATE_VIEW, JSONArray bookMarks, String documentId, clsParams params)
			throws Exception {
		String folderId = documentId;

		TableDesc tdesc = new TableDesc("CTS", TEMPLATE_VIEW);
		// Collection<String> allFieldOrdered = tdesc.getAllFieldsCollection();

		DBUtil db = new DBUtil("CTS");
		ResultSet res = null;
		JSONObject mainObj = new JSONObject();
		JSONArray arr = null;
		JSONObject obj = null;
		String dbTable = null;
		JSONArray array = new JSONArray();
		String columnName = "";
		String control = "";
		String mandatory = "";
		String order = "";
		String formType = "";
		String update = "";

		try {
			StringBuffer sb = new StringBuffer();
			sb.append("SELECT ");

			int cp = 0;

			for (int rr = 0; rr < bookMarks.length(); rr++) {
				String ColumName = (String) bookMarks.get(rr);
				if (tdesc.isUpdatable(ColumName) || ColumName.equalsIgnoreCase("CREATION_DATE_HIJRI")) {
					String[] keys = tdesc.getFieldAttributes(ColumName).split(" ");
					HashMap<String, String> values = new HashMap<String, String>();
					for (int j = 0; j < keys.length; j++) {
						if (keys[j].contains("control")) {
							values.put("control", keys[j].substring(8, keys[j].length()));
						} else {
							if (keys[j].contains("=")) {
								String[] split = keys[j].split("=");
								values.put(split[0], split[1]);
							}
						}

					}
					columnName = ColumName;
					control = values.get("control");
					mandatory = "unchecked".equals(values.get("mandatory").replace("\"", "")) ? "0" : "1";
					order = values.get("order");
					formType = values.get("formType").replaceAll("\"", "");
					update = "true";
					arr = new JSONArray();
					obj = new JSONObject();

					if (cp == 0) {
						sb.append(" ").append(columnName);
					} else {
						sb.append(" , ").append(columnName);
					}

					obj.put("name", clsStaticData.transKeyWord(columnName,
							CurrentESSession.getAttributeString("language1", "AR")));
					obj.put("readOnly", "false");
					obj.put("isMand", mandatory.replaceAll("\"", ""));
					obj.put("order", order);
					obj.put("formType", formType);
					obj.put("update", update);
					obj.put("columnname", columnName);

					if (control == null)
						control = "";
					ShowPageDF.prepareControlFormObjforLetter(obj,control,params);

					mainObj.put(columnName, obj);
					array.put(cp, obj);
					cp++;
				} else {
					continue;
				}
			}
			// String dkey = params.getRequestParam("DocumentId", "");
			sb.append(" FROM ").append(tdesc.getDBTable()).append(" WHERE DKEY = " + documentId);
			DBUtil.closeRS(res);
			res = db.execQuery(sb.toString());
			ResultSetMetaData rsMetaData = res.getMetaData();
			int numberOfColumns = rsMetaData.getColumnCount();
			HashMap InternalMap = new HashMap();
			HashMap ExternalMap = new HashMap();
			if (res.next()) {
				for (int j = 1; j <= numberOfColumns; j++) {
					String fieldName = rsMetaData.getColumnName(j);
					JSONObject newObj = (JSONObject) mainObj.get(fieldName);
					if ("link".equals(newObj.get("ctrltype")) || "list".equals(newObj.get("ctrltype"))
							|| "cts_prioritylist".equals(newObj.get("ctrltype"))) {
						JSONObject filleddata = new JSONObject();
						newObj.put("filleddata", res.getString(fieldName));

						if (res.getString(fieldName) != null) {
							if ("link".equals(newObj.get("ctrltype"))) {
								if ("autocomplete".equals(newObj.get("TemplateType"))) {
									LinkVO theVO = new LinkVO();
									theVO.setDBName(newObj.get("DBName").toString());
									theVO.setTableName(newObj.get("TableName").toString());
									theVO.setSrcFields(newObj.get("SrcFields").toString());
									theVO.setReturnField(newObj.get("ReturnField").toString());
									// getTheLinkCombo(newObj,theVO,res.getString(fieldName));
								}
							}
						}
					} else if ("cts_addressbook".equals(newObj.get("ctrltype"))) {
						// JSONObject val = newObj.getJSONObject("values");
						if ("true".equals(newObj.get("IsInternal"))) {
							AddressBookVO theVO = new AddressBookVO();
							theVO.setFieldName(fieldName);
							theVO.setValue(res.getString(fieldName));
							theVO.setMapopj(newObj);
							if (!StringUtils.isEmpty(res.getString(fieldName)) && res.getString(fieldName) != null
									&& res.getString(fieldName) != "null") {
								InternalMap.put(fieldName, theVO);
							}
						} else if ("false".equals(newObj.get("IsInternal"))) {
							AddressBookVO theVO = new AddressBookVO();
							theVO.setFieldName(fieldName);
							theVO.setValue(res.getString(fieldName));
							theVO.setMapopj(newObj);
							if (!StringUtils.isEmpty(res.getString(fieldName)) && res.getString(fieldName) != null
									&& res.getString(fieldName) != "null") {
								ExternalMap.put(fieldName, theVO);
							}
						}
					} else if ("cts_htmlEditor".equals(newObj.get("ctrltype"))) {
						JSONObject objVal = (JSONObject) newObj.get("values");
						if (!objVal.isNull("LINK_TABLE")) {
							getCSBody(objVal, documentId, newObj);
						} else {
							newObj.put("filleddata", res.getString(fieldName));
							mainObj.put("isContentLink", 0);
						}

					} else if ("text".equals(newObj.get("ctrltype")) || "display".equals(newObj.get("ctrltype"))
							|| "cts_date".equals(newObj.get("ctrltype"))
							|| "cts_htmlEditor".equals(newObj.get("ctrltype"))
							|| "hidden".equals(newObj.get("ctrltype"))
							|| "cts_filingplan".equals(newObj.get("ctrltype"))) {
						// JSONObject filleddata = new JSONObject();
						newObj.put("filleddata", res.getString(fieldName));
					} else if ("session".equals(newObj.get("ctrltype"))) {
						if (res.getString(fieldName).length() > 0) {
							newObj.put("filleddata", res.getString(fieldName));
						}

					}
				}
			}
			ShowPageDF.getInternalStructure(InternalMap);
			ShowPageDF.getExternalStructure(ExternalMap);

		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(res);
		}

		return array;
	}
	
	private void getCSBody(JSONObject obj, String dkey, JSONObject mainObj) {
		String DBName = "";
		String tableName = "";
		DBUtil db = null;
		ResultSet res = null;
		String valueKey = "";
		String value = "";
		String ukvalue = "";
		try {
			StringBuffer sb = new StringBuffer();
			tableName = obj.getString("LINK_TABLE");
			valueKey = obj.getString("VALUE");
			DBName = obj.getString("DBNAME");
			ukvalue = obj.getString("KEY");
			db = new DBUtil(DBName);
			sb = sb.append("SELECT * FROM ").append(tableName).append(" WHERE " + ukvalue + " = " + dkey);
			res = db.execQuery(sb.toString());
			while (res.next()) {
				value = res.getString(valueKey);
			}
			mainObj.put("isContentLink", 1);
			mainObj.put("filleddata", value);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
	}
	
	private String updateTemplateDocument(Hashtable ht, String ukvalue) throws Exception {

		Record rec = new Record("CTS", "CSFOLDER_TEMPLATE");

		if (!ukvalue.isEmpty()) {
			ht.put("#ukvalue#", ukvalue);
		}

		rec.addRecord(ht, new UpdateLinksAndFT());
		rec.execute(new UpdateLinksAndFT());
		return rec.getFirstKey();
	}

	public boolean deleteTemplate(String templateId) {

		boolean result = false;
		// m3amer -- soft delete by set is_Deleted = true and add deleted_by
		String query = " UPDATE CTS_TEMPLATE SET IS_DELETED = 'true'  , DELETED_BY = '"
				+ CurrentESSession.getAttributeString("ctsUserId", "") + "' WHERE DKEY = ?";
		try {

			dbUtil = new DBUtil("CTS");
			ps = dbUtil.getConnection().prepareStatement(query);
			ps.setString(1, templateId);
			int count = ps.executeUpdate();

			if (count > 0)
				result = true;

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(ps);
			DBUtil.close(dbUtil);
		}

		return result;
	}
}
