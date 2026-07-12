package es.cls.dms.baseclass;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.poi.hssf.usermodel.HSSFDataFormatter;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.solr.client.solrj.util.ClientUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.XML;

import com.aspose.email.system.collections.Hashtable;
import com.aspose.words.Document;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.ibm.icu.text.SimpleDateFormat;
import com.sybase.jdbc2.jdbc.Convert;

import es.cls.DMSGetData;
import es.cls.DMSMail;
import es.cls.DMSScanGetImages;
import es.cls.DMSSearch;
import es.cls.DMSSearch.SUGG_TYPE;
import es.cls.DMSTracker;
import es.cls.DmsMenuHelper;
import es.cls.DmsPermissionHelper;
import es.cls.ais.universalviewer.annotation.AnnotationDBStore;
import es.cls.ais.universalviewer.cache.ViewerFile;
import es.cls.ais.universalviewer.cache.ViewerFile.cacheStatus;
import es.cls.core.CoreService;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESACommons;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.db.lockrec.DBLock;
import es.cls.core.impexp.ExportDocs;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.security.password.Password;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.sysobjects.AppAPI;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.sysobjects.MenuMng;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.TableAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.token.es.ESToken;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.MultiValue;
import es.cls.core.tools.SqlTool;
import es.cls.core.url.Url;
import es.cls.dms.baseclass.DmsDocumentManagerExt.LOCK_STATUS;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSBaseDispatcher;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.coreext.definitions.ViewObject;
import es.cls.dms.ctsintegration.UsersRoles;
import es.cls.dms.datatable.DmsGetDataManager;
import es.cls.dms.datatable.DmsQueryBuilder;
import es.cls.dms.datatable.DmsRecordQueryBuilder;
import es.cls.dms.dbo.AlertMeDbObject;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.CheckAllCategoriesDbObject;
import es.cls.dms.dbo.ContentTypeAttachDbObject;
import es.cls.dms.dbo.ContentTypeDBObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsGridViewsDBObject;
import es.cls.dms.dbo.DmsMetaSearchDbObject;
import es.cls.dms.dbo.DmsNodeContentTypeViewObject;
import es.cls.dms.dbo.DmsRecycleBinAction;
import es.cls.dms.dbo.DmsSessionVariables;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.dbo.PermissionLevelsDBObject;
import es.cls.dms.dbo.UserSettingDBObject;
import es.cls.dms.dbo.mappings.AttachmentTypeDbo;
import es.cls.dms.dbo.mappings.DataTablesParam;
import es.cls.dms.dbo.mappings.DmsDocInfo;
import es.cls.dms.dbo.mappings.DmsMenu;
import es.cls.dms.dbo.mappings.DocumentTypePrivilegeDbo;
import es.cls.dms.dbo.utilities.ContentSearchHelper;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.objects.Separator;
import es.cls.dms.service.DMSService;
import es.cls.dms.thread.DmsMigrationThread;
import es.cls.dms.utils.CheckAllUtils;
import es.cls.dms.utils.SessionFile;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocMerger;
import es.cls.doc.ESDocMerger.outputFormat;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRevision;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNodeRight;
import es.cls.hds.hdsObjectRight;
import es.cls.hds.hdsTools;
import es.cls.menu.MenuExport;
import es.cls.pool.TmpFile;
import es.cls.prf.prfProfileAPI;
import es.cls.reports.AReportObject;
import es.cls.reports.ReportsAPI;
import es.cls.reports.ReportsService;
import es.cls.uri.URISolver;
import es.cls.viewerc.ViewerMenuStatus;
import es.cls.wzd.WzdAPI;
import es.rest.WsUtils;
import es.rest.request.Attachment;
import es.rest.request.RecordAndAttachObj;
import es.srv.core.ESServlet;
import es.srv.wzd.WZDUtilities.servletparams;
import hdsext.hdsNodeRightExt;
import hdsext.hdsObjectRightExt;

public class DMSConnectorActions extends DMSBaseDispatcher {

	private static final String dPortalDBName = DMSService.DBName;

	private static final String DEFAULT_ROLES_TAG = "Default_Roles";

	String userCode = "";
	DMSService service;

	public DMSConnectorActions() {
		service = (DMSService) clsStaticData.getService(DMSService.DMS_SERVICE_NAME);
	}

	/**
	 * 
	 * used to upload seperator SeperatoUpload.html
	 */
	public void cmd_separatorupload() {
		try {
			String separatorfile = ESServlet.getUploadedFilePath(params, "");
			File f = new File(separatorfile);
			ESDocParams esParams = new ESDocParams(f);
			Separator attach = new Separator();
			attach.addFile(esParams);
//			DMSScanGetImages scanImages = new DMSScanGetImages();
//			scanImages.uploadNewSeprator(separatorfile);
		} catch (Exception e) {
			e.printStackTrace();
//			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getdocumentlockedinfo DMSConnector Actions");
//			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}
	/**
	 * used to get separator from csdocs
	 */
	public void cmd_loadseparator() {
		try {
			Separator separator = new Separator();
			processString(separator.getSeparator());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	/**
	 * add/update content type (profile) Used in ContentTypeForm.js
	 */
	public void cmd_savemodifycontenttype() {
		String contentTypeId = getParamS("contentTypeId", "");
		String cttypeName = getParamS("cttypeName", "");
		String cttypeLabel = getParamS("cttypeLabel", "");
		String type = getParamS("type", "");
		String tableId = getParamS("tableId", "");
		String profileCode = getParamS("profileCode", "");
		String mandatoryAttachment = getParamS("ATTACHMENT_MANDATORY","false");
		DmsContentTypeManager cttMngr = null;
		try {

			cttMngr = new DmsContentTypeManager();

			cttMngr.createContentType(contentTypeId, cttypeName, cttypeLabel, tableId, profileCode, type, mandatoryAttachment);

			DmsStaticData.getInstance().reloadContentTyps();

			processJsonO(new JSONObject());

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savemodifycontenttype DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}
	
	public void cmd_savemodifyattachmenttype() throws JSONException, Exception {
		String attachmentTypeId = getParamS("attachmentTypeId", "");
		String typeEN = getParamS("TypeEN", "");
		String typeAR = getParamS("TypeAR", "");
		String description = getParamS("Description", "");
		JSONObject jsonRet 	= new JSONObject();
		
		jsonRet.put("Result", AttachmentTypeDbo.insertUpdateAttachmentType(attachmentTypeId,typeEN,typeAR,description));
		processJsonO(jsonRet);
	}
	
	public void cmd_addhdsaudit() throws JSONException, Exception {
		String hdsListRecord = getParamS("hdsListRecord", "");
		String auditStatus 	 = getParamS("auditStatus", "");
		String description 	 = getParamS("description", "");
		String arrCheckbox 	 = getParamS("arrCheckbox", "");
		JsonObject obj 		 = null;
		String checkType 	 = "";
		String dateVal = "";
		DBUtil dbUtil = new DBUtil("DMS");
		if(dbUtil.getJDBCDriverInfo().isSqlServer()){
			dateVal = " convert(varchar, getdate(), 103) ";
		}
		else{
			dateVal = " to_char(SYSDATE,'dd/mm/yyyy') ";
		}
		
		
		SqlTool.execute("DMS", "update HDSDATALST set AUDIT_DATE = "+ dateVal +" , AUDIT_CMNT = '"+description+"', "
				+ " AUDIT_STATUS = '"+ auditStatus+"', AUDITED_BY = '"+ CurrentESSession.getUserCode()+"' "
				+ " where dkey  =" + hdsListRecord);
		
		Gson gson = new Gson();
		JsonElement jelem = gson.fromJson(arrCheckbox, JsonElement.class);
		JsonArray checkArray = jelem.getAsJsonArray();
		
		for (int i=0; i < checkArray.size(); i++){
			obj = (JsonObject) checkArray.get(i);
			checkType = obj.get("ACTIONTYPE").getAsString();
			if("INSERT".equalsIgnoreCase(obj.get("ACTIONTYPE").getAsString())){
				SqlTool.execute("DMS", "INSERT INTO DMS_AUDIT_FIELDS_VALUES (HDSDATALSTKEY, AUDITFIELDKEY, CONTENT) "
						+ "	values ('"+hdsListRecord+"','"+obj.get("DKEY").toString()+"','"+obj.get("VALUE").toString()+"')");
			}
			else if("UPDATE".equalsIgnoreCase(obj.get("ACTIONTYPE").getAsString())){
				SqlTool.execute("DMS", "UPDATE DMS_AUDIT_FIELDS_VALUES SET CONTENT = '"+obj.get("VALUE").toString()+"' "
						+ " WHERE HDSDATALSTKEY = '"+ hdsListRecord +"' AND AUDITFIELDKEY = '"+ obj.get("DKEY").toString() +"'");
			}
		}
	}

	public void cmd_gethdsauditfields() throws JSONException, Exception {
		DBUtil dbUtil 			= null;
		ResultSet rs 			= null;
		JSONObject jsonRet 		= null;
		JSONObject resultObj    = null;
		JSONArray  resulArray	= null;
		String sql 				= "";
		try {
			String hdsListRecord = getParamS("hdsListRecord", "");
			String tableName = getParamS("tableName", "");
			String language = getParamS("language", "");
			resulArray = new JSONArray();
			resultObj = new JSONObject();
			dbUtil = new DBUtil("DMS");
			sql="select DKEY,COLUMNNAME,TYPE,COLVALUE , case when COLVALUE is null then 'INSERT' else 'UPDATE' end ACTIONTYPE "
				+ " from ( select DKEY,COLUMNNAME,ORDER_NO,TYPE "
				+ " ,(select v.CONTENT from DMS_AUDIT_FIELDS_VALUES v where v.AUDITFIELDKEY = f.DKEY and v.HDSDATALSTKEY = "+hdsListRecord+" ) COLVALUE "
				+ " from DMS_AUDIT_FIELDS f "
				+ " where (TYPE = 'METADATA' and TABLENAME = '"+tableName+"') or TYPE = 'ATTACHMNENT' ) tbl "
				+ " order by TYPE, ORDER_NO ";
			rs = dbUtil.execQuery(sql);
			
			while(rs.next())
			{
				jsonRet 	= new JSONObject();
				jsonRet.put("DKEY", rs.getString("DKEY"));
				jsonRet.put("COLUMNNAME", clsStaticData.transKeyWord(rs.getString("COLUMNNAME"), language.toUpperCase()));
				jsonRet.put("TYPE", rs.getString("TYPE"));
				jsonRet.put("COLVALUE", rs.getString("COLVALUE"));
				jsonRet.put("ACTIONTYPE", rs.getString("ACTIONTYPE"));
				resulArray.put(jsonRet);
			}
			
			sql = "select AUDIT_CMNT, AUDIT_STATUS from HDSDATALST where DKEY= "+ hdsListRecord;
			rs = dbUtil.execQuery(sql);
			while(rs.next())
			{
				jsonRet 	= new JSONObject();
				jsonRet.put("AUDIT_CMNT", rs.getString("AUDIT_CMNT"));
				jsonRet.put("AUDIT_STATUS", rs.getString("AUDIT_STATUS"));
			}
			
			resultObj.put("resultArray", resulArray);
			resultObj.put("resultMain", jsonRet);
		}catch(Exception e){
			clsStaticData.tra.error(e.getMessage());
		}
		finally{
			if(rs!=null)
				rs.close();
		    if(dbUtil!=null)
				dbUtil.close();	
			DBUtil.close(dbUtil);
		}
		processJsonO(resultObj);
	}
	
	public void cmd_getattachmenttypesdatatablerecords() {
		try {
			processJsonO(AttachmentTypeDbo.getGrid("DMS_ATTACHMENT_TYPE","",params));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getattachmenttypesdatatablerecords DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	public void cmd_getattachmenttypeinfo() {
		try {
			String attachmentTypeId = getParamS("attachmentTypeId", "");
			processJsonO(AttachmentTypeDbo.getRecord(attachmentTypeId));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getAttachmentTypeInfo DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}
	/**
	 * display content types in form (profiles) Used in ContentTypeForm.js
	 */
	public void cmd_getcontenttypeinfo() {
		String contentTypeId = getParamS("contentTypeId", "");
		DmsContentTypeObject cttObj = null;
		JSONObject retVal = null;
		JSONObject contentType = null;
		try {
			retVal = new JSONObject();
			cttObj = new DmsContentTypeObject(contentTypeId);
			contentType = cttObj.getJson();

			contentType.put("TableName",
					DmsStaticData.getInstance().getDmsTablesMap().get(cttObj.getTableId()).getTableName());
			retVal.put("ct_info", contentType);

			processJsonO(retVal);

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getdocumentlockedinfo DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	/**
	 * get document locked info
	 */
	public void cmd_getdocumentlockedinfo() {
		String hdsObjectDkey = getParamS("hdsObjectDkey", "");
		DmsDocumentManagerExt dmMngr = null;
		DmsDocInfo docInfo = null;
		JSONObject retObj = null;
		try {

			retObj = new JSONObject();
			dmMngr = new DmsDocumentManagerExt();
			docInfo = dmMngr.getDocumentLockedInfo(hdsObjectDkey);

			retObj.put("contentTypeTableName", docInfo.getContentTypeTableName());
			retObj.put("contentTypeRecordKey", docInfo.getContentTypeRecordKey());

			processJsonO(retObj);

		}
		/*
		 * catch (DMSException dmsExp) { processDMSError(dmsExp); }
		 */
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getdocumentlockedinfo DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	/**
	 * reload table button in settings.html
	 */
	public void cmd_reloadtable() {

		try {

			DmsStaticData.getInstance().reloadTables();
			processJsonO(new JSONObject("{d:1}"));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_reloadTable DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * Reload menus in Settings.html
	 */
	public void cmd_reloadmenus() {

		try {

			DmsStaticData.getInstance().reloadMenus();

			processJsonO(new JSONObject("{d:1}"));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_menus DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * Reload Content types in Settings.html
	 */
	public void cmd_reloadcontenttype() {

		try {

			DmsStaticData.getInstance().reloadContentTyps();
			processJsonO(new JSONObject("{d:1}"));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_contenttype DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * reload all in Settings
	 */
	public void cmd_reloadaddstaticdata() {

		try {
			DmsStaticData.getInstance().reloadTables();
			DmsStaticData.getInstance().reloadMenus();
			DmsStaticData.getInstance().reloadContentTyps();

			processJsonO(new JSONObject("{d:1}"));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_menus DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * folder alert me
	 */
	public void cmd_folder_alertme() {
		try {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(new Date());

			String nodeId = getParamS("folderId", "");
			String alertOn = getParamS("eventType", "");
			String nodeType = getParamS("nodeType", "");

			String alertWhen = "";
			if (nodeType.equals(DMSBaseClass.FOLDERTYPE))
				alertWhen = "-2";
			else
				alertWhen = getParamS("changeType", "");
			String name = getParamS("name", "");
			String periodicity = getParamS("frequency", "");
			String dayOfWeek = getParamS("dayOfWeek", "");
			String hourOfDay = getParamS("hourOfDay", "");

			if (dayOfWeek.isEmpty())
				dayOfWeek = String.valueOf(calendar.get(Calendar.DAY_OF_WEEK));
			if (hourOfDay.isEmpty())
				hourOfDay = String.valueOf(calendar.get(Calendar.HOUR_OF_DAY));

			DMSFolderObjects.AlertOnFolder(nodeId, alertOn, alertWhen, dayOfWeek, hourOfDay, periodicity, name);

			processJsonO(new JSONObject("{d:1}"));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_folder_alertme DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * used to load the tree
	 */
	public void cmd_treemanager() {
		try {
			String nodeId = getParamS("nodeId", "-1").equals("#") ? "1" : getParamS("nodeId", "-1");
			String nodeType = getParamS("nodeType", "1");
			String start = getParamS("start", "0");
			String searchText = getParamS("search", "");
			String exactText = getParamS("exactText", "");
//			String nodeId = getParamS("nodeId", "-1");
//			if(nodeId.equals("#")) {
//				nodeId = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "nodeDefault_Record_ContentTypeId", "1");
//			} 
			if(!searchText.equals("") && exactText.equalsIgnoreCase("false")) {
				searchText = "%" + searchText.toLowerCase() + "%";
			}
			processJson(new TreeBuilder().performTask(nodeId, nodeType, Integer.parseInt(start), searchText));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_treemanager DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * later for audit trail
	 */
	public void cmd_getactionslist() {
		try {
			String type = getParamS("type", "");
			processJsonO(new JSONObject().put("d", new DMSBamLogs().getLogActions(type)));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getactionslist DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/* mka */
	// -------------------------------------- Management Pattern Folder

	/**
	 * used to get the maximun number of folders
	 */
	public void cmd_ismaxnumberoffoldersexceeded() {
		try {
			String nodeId = getParamS("nodeId", "");
			if(nodeId.equalsIgnoreCase("1"))
			{
				nodeId = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, ParameterNames.DMS_ROOT_FOLDER, "1");
			}
			processJsonO(new DMSFolderObjects(dPortalDBName).isMaxNumberOfFoldersExceeded(Long.valueOf(nodeId)));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_ismaxnumberoffoldersexceeded DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * builds the tree of pattern folders
	 */
	public void cmd_getpatternfolders() {

		try {
			String nodeId = getParamS("nodeId", "-1").equals("#") ? "1" : getParamS("nodeId", "-1");
			String nodeType = getParamS("nodeType", "2");

			processJson(new TreeBuilder().performTask(nodeId, nodeType));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getpatternfolders DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * builds the combo box pattern tree
	 */
	public void cmd_getpatternlist() {
		try {
			userCode = params.getSessionValue("usercode");
			String folderId = getParamS("folderId", "");

			processJsonO(new TreeBuilder().getPatternList(userCode, folderId));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getpatternlist DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * add pattern folder to pattern tree
	 */
	public void cmd_addpatternfolder() {
		try {
			DMSBaseClass dmsBaseClass = new DMSBaseClass();
			String folderName = getParamS("name", "");
			String isRecord = getParamS("isRecord", "");
			userCode = params.getSessionValue("usercode");
//			String parentFolderId = getParamS("parentFolderId", String.valueOf(dmsBaseClass.dmsPatternRootId))
//					.equals("") ? String.valueOf(dmsBaseClass.hdsDefaultRootId)
//							: getParamS("parentFolderId", String.valueOf(dmsBaseClass.dmsPatternRootId));
			String parentFolderId = getParamS("parentFolderId", "")
					.equals("") ? String.valueOf(dmsBaseClass.dmsPatternRootId) 
							: getParamS("parentFolderId", String.valueOf(dmsBaseClass.dmsPatternRootId));;
			if(new DMSFolderObjects(dPortalDBName).isMaxNumberFoldersExceeded(new Long( parentFolderId)))
			{
				processDMSError(new DMSException(DMS_ERROR.MAX_NUMBER_EXCEEDED));
				return;
			}
			processJsonO(new DMSPatternManager(dPortalDBName).addPatternFolder(folderName, parentFolderId, userCode,
					isRecord));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_addpatternfolder DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * save pattern folder after setting content type
	 */
	public void cmd_savepattern() {
		try {
			String folderId = getParamS("patternId", "-99");
			String contentTypeId = getParamS("contentTypeId", "-99");
			userCode = params.getSessionValue("usercode");
			String newName = getParamS("name", "");

			processJsonO(
					new DMSPatternManager(dPortalDBName).savePatternFolder(folderId, newName, contentTypeId, userCode));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savepattern DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * get pattern by unique id
	 */
	public void cmd_getpatternbyuniqueid() {
		try {
			long patternId = getParamL("patternId", -9);
			userCode = params.getSessionValue("usercode");

			processJsonO(new TreeBuilder().getPatternInfo(patternId, userCode));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getpatternbyuniqueid DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * apply pattern folder in the main tree
	 */
	public void cmd_executepattern() {
		try {
			String folderId = getParamS("folderId", "-99");
			String name = getParamS("name", "");
			String patternId = getParamS("patternId", "-99");
			userCode = params.getSessionValue("usercode");
			if(Strings.isNullOrEmpty(name)) {
				processJsonO(new DMSPatternManager(dPortalDBName).executePattern(folderId, patternId, userCode));
			}else {
				processJsonO(new DMSPatternManager(dPortalDBName).executePattern(folderId, patternId, name, userCode));
			}
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_executepattern DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * add/Edit Cabinet
	 */
	public void cmd_manipulatecabinet() 
	{
		try {
			String cabinetName = getParamS("cabinetName", "");
			String cabinetNameAR = getParamS("cabinetNameAR", "");
			String retention = getParamS("retention", "");
			userCode = params.getSessionValue("usercode");
			String cabinetNewName = getParamS("cabinetNewName", "");
			String cabinetNewNameAR = getParamS("cabinetNewNameAR", "");
			boolean isEditMode = getParamB("isEditMode", false);
			String fileVersionHistory = getParamS("fileVersionHistory", "CreateMajorVersions");
			String isContentTypeAllowed = getParamS("isContentTypeAllowed", "yes");
			String defaultCabCtt = getParamS("defaultCabCtt", "");
			String isNeedCheckOut = getParamS("isNeedCheckOut", "No");
			String allowMultiContentType = getParamS("allowMultiContentType", "1");
			String iscontent = getParamS("isContent", "");
			String parentNode = getParamS("parentNode", "");
			String relatedColumn = getParamS("relatedColumn", "");
			/*
			 * * cabinetName TestEditPat cabinetNewName TestEditPat
			 * fileVersionHistory NoVersionning isContentTypeAllowed Yes
			 * isEditMode false isNeedCheckOut No s_cmd manipulatecabinet
			 */
			if (isEditMode)
				processJsonO(new DMSFolderObjects(DMSService.DBName).editCabinet(cabinetName, cabinetNewName,
						fileVersionHistory, userCode, allowMultiContentType,defaultCabCtt,iscontent,cabinetNewNameAR,parentNode,cabinetNameAR,retention, relatedColumn));
			else
				processJsonO(new DMSFolderObjects(DMSService.DBName).addCabinet(cabinetName, fileVersionHistory,
						isContentTypeAllowed, isNeedCheckOut, userCode, allowMultiContentType, defaultCabCtt,iscontent,cabinetNewNameAR,parentNode,retention, relatedColumn));
		} catch (DMSException dmsExp) {
			processDMSError(dmsExp);
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_manipulatecabinet DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * changes language
	 */
	public void cmd_changelanguage() {
		try {
			// CoreMng?Category=User&Action=Update&UserCode="+user+"&UserLanguage="+lang
			String lang = getParamS("UserLanguage", "EN");
			userCode = params.getSessionValue("usercode");
			CurrentESSession.setAttribute("language1", lang);
			params.setUserLang(lang);
			processJsonO(new JSONObject());

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_changelanguage DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_getlanguage() {
		try {
			String lang = params.getUserLang();
			if (lang.equalsIgnoreCase("ar"))
				CurrentESSession.setAttribute("LCID", "12289");
			else
				CurrentESSession.setAttribute("LCID", "1111");
			userCode = params.getSessionValue("usercode");

			UserAPI userapi = new UserAPI(userCode);

			String userName = CurrentESSession.getUserCode();

			UserAPI useapi = new UserAPI(userName);
			JSONObject jo = new JSONObject();
			JSONObject joTmp = new JSONObject();
			joTmp.put("lang", lang);
			joTmp.put("user", userName);

			// ------AJD--------

			Vector<RoleAPI> roles = userapi.getRoles();
			StringBuffer rolesBuffer = new StringBuffer();
			String roleName = StringUtils.EMPTY;
			String[] deafultCTs = null;
			if (!clsStaticData.getParamString(DEFAULT_ROLES_TAG).isEmpty()) {
				deafultCTs = MiscTool.stringToTabString(clsStaticData.getParamString(DEFAULT_ROLES_TAG), ",");
				Vector<String> deafultCTsVector = new Vector<String>(Arrays.asList(deafultCTs));
				for (RoleAPI role : roles) {
					roleName = role.getRole().getRoleName();
					if (!deafultCTsVector.contains(roleName)) {
						rolesBuffer.append(roleName);
						rolesBuffer.append("-");

					}

				}

				joTmp.put("depart", rolesBuffer.replace(rolesBuffer.length() - 1, rolesBuffer.length(), ""));
			} else {

				joTmp.put("depart", useapi.getUser().getUserCode());
			}
			// -----AJD----------

			String strLang = "";
			switch (lang.toLowerCase()) {
			case "en":
				strLang = "[{\"label\":\"Arabic (Saudi Arabia)\",\"action\":\"ChangeLanguage(\u0027AR\u0027,\u0027"
						+ userCode + "\u0027)\"}]";
//				{\"label\":\"French \",\"action\":\"ChangeLanguage(\u0027FR\u0027,\u0027" + userCode
//					+ "\u0027);\"},
				break;
			case "fr":
				strLang = "[{\"label\":\"English (United States)\",\"action\":\"ChangeLanguage(\u0027EN\u0027,\u0027"
						+ userCode
						+ "\u0027);\"},{\"label\":\"Arabic (Saudi Arabia)\",\"action\":\"ChangeLanguage(\u0027AR\u0027,\u0027"
						+ userCode + "\u0027)\"}]";
				break;
			case "ar":
				strLang = "[{\"label\":\"الإنجليزية (الولايات المتحدة)\",\"action\":\"ChangeLanguage(\u0027EN\u0027,\u0027"
						+ userCode
						+ "\u0027);\"}]";
//				,{\"label\":\"French \",\"action\":\"ChangeLanguage(\u0027FR\u0027,\u0027"
//						+ userCode + "\u0027);\"}
				break;
			}

			joTmp.put("hasUniquePermission",
					(userapi.hasRole(new RoleAPI("Admin")) || userCode.equals("admin")) ? "1" : "0");
			joTmp.put("languages", strLang);
			jo.put("d", joTmp);

			processJsonO(jo);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getlanguage DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * get cabinet info
	 */
	public void cmd_getcabinet() {
		try {
			String cabinetId = getParamS("cabinetId", "");
			userCode = params.getSessionValue("usercode");
			processJsonO(new DMSFolderObjects(dPortalDBName).getCabinet(cabinetId, userCode));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getcabinet DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	
	public void cmd_getnodecontenttype() {
		try {
			String cabinetId = getParamS("cabinetId", "");
			String contentTypeName = SqlTool.selectFirstColumnToString(DMSService.DBName, "select ct2.CT_NAME from dms_cttype2 ct2, dmsnode_cttype2 ct "
					+ " where ct2.dkey = ct.contenttype_id and ct2.CT_NAME not in ('FOLDER','REC') and ct.NODE_ID = " + cabinetId, ",");
			processString(contentTypeName);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getNodeContentType DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * get node properties
	 */
	public void cmd_getnodeprop() {
		try {
			String nodeId = getParamS("nodeId", "");
			userCode = params.getSessionValue("usercode");
			JSONObject nodeProp;
			/* if(nodeType.equalsIgnoreCase("cabinet")) */
			nodeProp = new DMSFolderObjects(dPortalDBName).getCabinet(nodeId, userCode);
			/*
			 * else nodeProp=new
			 * DMSFolderObjects(dPortalDBName).getFolder(nodeId, userCode);
			 */

			processJsonO(nodeProp);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getnodeprop DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * Saves folder
	 */
	public void cmd_savefolder() {
		try {
			String folderName = getParamS("folderName", "");
			String folderNameAR = getParamS("folderNameAR", "");
			userCode = params.getSessionValue("usercode");
			String parentFolderId = getParamS("parentFolderId", "");
			String allowMultiContentType = getParamS("allowMultiContentType", "");
			String folderPerm = getParamS("folderPerm", "");
			String iscontent = getParamS("isContent", "");
			if (!allowMultiContentType.equalsIgnoreCase("0"))
				allowMultiContentType = "1";

			JSONObject jsonObject = new DMSFolderObjects(dPortalDBName).addFolder(folderName, parentFolderId, userCode,
					allowMultiContentType, folderPerm,iscontent,folderNameAR);

			if (jsonObject.has("d"))
				if (jsonObject.getString("d").equals("Exists"))
					throw new DMSException(DMS_ERROR.FILE_EXIST, "FileExistOrNoPermission");
				else
					processJsonO(jsonObject);

		} catch (DMSException dmx) {
			processDMSError(dmx);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savefolder DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * TODO to check
	 */
	public void cmd_savenewfolderexist() {
		HdsTrVw treV = null;
		String parentFolder = "";
		JSONObject retValJson = null;
		try {
			String MCType = getParamS("MCType", "");
			String action = getParamS("action", "");
			String oldName = getParamS("oldName", "");
			String newName = getParamS("newName", "");
			String iscontent = getParamS("isContent", "");

			DMSFolderObjects foldetObjects = new DMSFolderObjects(dPortalDBName);
			parentFolder = getParamS("parentFolder", "");
			switch (action) {
			case "0": // RemoveFolderFromRecycleBin

				treV = new HdsTrVw(CurrentESSession.getUserCode(), DMSService.DBName);
				if (parentFolder.equals("0"))
					parentFolder = clsStaticData.getParamString(ParameterNames.DMS_ROOT_FOLDER); // rootNode

				Element toRemove = treV.getNodeByInfos("", parentFolder, oldName, "", "", "", "");

				Element Node = (Element) toRemove.getChildren().get(0);
				String RecordKey = Node.getAttribute("DKEY").getValue();

				if (DmsRecycleBinAction.deleteFolderOrCabFromRecycleBinWithRecord(RecordKey)) {
					if (!foldetObjects.deleteFolder(Long.valueOf(RecordKey), CurrentESSession.getUserCode())
							.getString("d").equals("FailedToDeleteFiles")) {
						retValJson = foldetObjects.addFolder(oldName, parentFolder, CurrentESSession.getUserCode(),
								MCType, "onlyMe",iscontent,oldName);
						if (retValJson.getString("d").equals("Exist")) {
							retValJson = new JSONObject().put("d", "-1");
						} else {

							AlertMeDbObject.deleteFolderAlert(RecordKey);
							retValJson = new JSONObject().put("d", 1);
						}

					} else {
						retValJson = new JSONObject().put("d", "-3");
					}
				} else {
					retValJson = new JSONObject().put("d", "-3");
				}

				break;
			case "1": // RestoreFolderFromrRecycleBin
				treV = new HdsTrVw(CurrentESSession.getUserCode(), DMSService.DBName);
				Element toRemove1 = treV.getNodeByInfos("", parentFolder, oldName, "", "", "", "");

				Element Node1 = (Element) toRemove1.getChildren().get(0);
				String RecordKey1 = Node1.getAttribute("DKEY").getValue();
				if (DmsRecycleBinAction.deleteFolderOrCabFromRecycleBinWithRecord(RecordKey1)) {
					AlertMeDbObject.deleteFolderAlert(RecordKey1);
					retValJson = new JSONObject().put("d", 1);
				} else {
					retValJson = new JSONObject().put("d", "-3");
				}

				break;
			case "2": // RenameThisAndKeepInRecycleBin
				retValJson = foldetObjects.addFolder(newName, parentFolder, CurrentESSession.getUserCode(), MCType,
						"onlyMe",iscontent,newName);
				if (retValJson.getString("d").equals("Exist"))
					retValJson = new JSONObject().put("d", "-2");
				break;

			}

			retValJson.put("parentNode", parentFolder);
			processJsonO(retValJson);
		} catch (DMSException dmx) {
			processDMSError(dmx);
		} catch (Exception e) {
			clsStaticData.tra.error(e.getMessage());
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		} finally {
			treV.close();
		}

	}

	public void cmd_permadeleteallitems() {

		/*
		 * JSONObject itemIdsObj = null; String itemIds;
		 */
		try {

			if (new DmsRecycleBinActionManager().deleteAllItems())
				processJsonO(new JSONObject().put("d", "success"));
			else
				processJsonO(new JSONObject().put("d", "ItemsDoNotExists"));

		}

		catch (Exception e) {
			clsStaticData.tra.error(e.getStackTrace().toString());
			try {
				processJsonO(new JSONObject().put("d", "FailedToDeleteFiles"));
			} catch (IOException | JSONException e1) {
				clsStaticData.tra.error(e.getStackTrace().toString());
				processError(e1.getMessage());
			}
		}

	}

	/* mka */
	/**
	 * hard delete item
	 */
	public void cmd_permadeleteitems() {
		List<String> recycleBinRecordKeys = null;
		JSONObject itemIdsObj = null;
		String itemIds;
		try {

			recycleBinRecordKeys = new ArrayList<String>();

			itemIds = getParamS("data", "");
			itemIdsObj = new JSONObject(itemIds);
			JSONArray folders = itemIdsObj.getJSONArray("folders");

			for (int i = 0; i < folders.length(); i++) {
				recycleBinRecordKeys.add(folders.getString(i));
			}

			if (new DmsRecycleBinActionManager().deleteItems(recycleBinRecordKeys))
				processJsonO(new JSONObject().put("d", "success"));
			else
				processJsonO(new JSONObject().put("d", "ItemsDoNotExists"));

		}

		catch (Exception e) {
			clsStaticData.tra.error(e.getStackTrace().toString());
			try {
				processJsonO(new JSONObject().put("d", "FailedToDeleteFiles"));
			} catch (IOException | JSONException e1) {
				clsStaticData.tra.error(e.getStackTrace().toString());
				processError(e1.getMessage());
			}
		}

	}

	/**
	 * @throws Exception
	 *             TODO Used to delete pattern folder
	 */
	public void cmd_deletefolder() throws Exception {
		long folderId = getParamL("folderId", -99);
		String nodeIdTO = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, ParameterNames.RECYCLE_BIN_FOLDER, "1");
		long fatherId = getParamL("fatherId", -99);

		/*
		 * DBObject hdsNodeObject= new DBObject(DMSService.DBName ,
		 * hdsTools.T_HDSNODE.TableName , String.valueOf(folderId) , false);
		 * String parentId=(String)
		 * hdsNodeObject.getAttribute(hdsTools.T_HDSNODE.FATHER_ID );
		 */
		userCode = params.getSessionValue("usercode");

		if (new DmsDocumentManagerExt().deleteNodeAction(folderId, fatherId, nodeIdTO, "2")) {
			AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.deletefolder.toString(), new Long( folderId).toString(), null);
			processJsonO(new JSONObject().put("d", "success"));
		}
		// retVal.put("d" , "success");
		// processJsonO(new
		// DMSFolderObjects(dPortalDBName).deleteFolder(folderId , userCode));
	}

	/* mka */
	/**
	 * soft delete folder or cabinet
	 */
	public void cmd_softdeletefolderorcabinet() {

		String nodeIdTO;
		long nodeId, nodeIdFrom;
		JSONArray jarray = new JSONArray();
		JSONObject retValChild = new JSONObject();
		DBUtil dbUtil = null;
		hdsNodeRightExt nodeRight = null;
		try {
			dbUtil = new DBUtil(DMSService.DBName);
			nodeRight = new hdsNodeRightExt(dbUtil, null);
			nodeId = getParamL("folderId", -99);
			nodeIdTO = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, ParameterNames.RECYCLE_BIN_FOLDER, "1");
			nodeIdFrom = getParamL("parentId", -99);

			// processJsonO(new JSONObject("{'d':'1'}"));
			retValChild.put("Key", "tree");
			jarray.put(retValChild);
			retValChild = new JSONObject();
			// return new JSONObject().put("d" , jarray);

			if (!nodeRight.getArrayRights(String.valueOf(nodeId), false)[hdsNodeRight.infoRightsNode._cstNumMove]) {
				throw new DMSException(DMS_ERROR.PERMISSON_ERROR, DMSException.CreateErrorMessage(""));
			} else {
				String nodeProject = new DMSFolderObjects(DMSService.DBName).getNodeProperties(String.valueOf(nodeId))
						.getNODETYPE();

				if (NodePropertiesDBObject.NODE_TYPE.CABINET.equals(nodeProject)) {
					if (new DmsDocumentManagerExt().deleteNodeAction(nodeId, nodeIdFrom, nodeIdTO, "2")) {
						processJsonO(new JSONObject().put("d", jarray));
					}
				} else {
					if (new DmsDocumentManagerExt().deleteNodeAction(nodeId, nodeIdFrom, nodeIdTO, "1")) {
						processJsonO(new JSONObject().put("d", jarray));
					}
				}
				AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.softdeletefolderorcabinet.toString(), new Long( nodeId).toString(), null);
			}

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_softdeletefolderorcabinet DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.DELETE_ERROR, e));
		} finally {
			if (null != nodeRight) {
				nodeRight.close();
			}
			if (null != dbUtil) {
				dbUtil.close();
			}
		}

	}

	/**
	 * simple rename
	 */
	public void cmd_renamecontainer() {
		try {
			long folderId = getParamL("containerId", -99);
			userCode = params.getSessionValue("usercode");
			String newName = getParamS("newName", "");
			String oldName = getParamS("oldName", "");

			if (oldName.isEmpty())
				oldName = newName;
			processJsonO(new DMSFolderObjects(dPortalDBName).renameFolder(folderId, newName, oldName, userCode));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_renamecontainer DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * rename when from properties
	 */
	public void cmd_renamecontainerandcheckchange() {
		try {
			// long folderId = getParamL("containerId" , -99);
			long folderId = getParamL("folderNode", -99);
			userCode = params.getSessionValue("usercode");
			String newName = getParamS("newName", "");
			String oldName = getParamS("oldName", "");
			String record_Key = getParamS("record_Key", "");
			// String requestedContentType = getParamS("ContentType" , "");

			String requestedContentType = getParamS("newContentTypeId", "");
			// newContentTypeId
			if (oldName.isEmpty())
				oldName = newName;
			ContentTypeDBObject.changeContentTypeIfChanged(folderId, newName, record_Key, requestedContentType);
			processJsonO(new DMSFolderObjects(dPortalDBName).renameFolder(folderId, newName, oldName, userCode));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_renamecontainerandcheckchange DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_geturlrecord() {
		try {
			String objectId = getParamS("itemId", "");
			HdsDataListDbObject hdsObject = new HdsDataListDbObject(objectId);
			processJsonO(new JSONObject().put("URIGETDOCS", new DmsGetDataManager().geturlrecord(objectId,hdsObject.getObjTablename())));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_geturlrecord DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ATTACH_Error, e));
		}

	}

	/* mka */
	/**
	* 
	*/
	public void cmd_getrecyclebinrecords() {
		JSONObject baseJO = null;
		try {
			baseJO = new JSONObject();

			String filterConditions = getParamS("filterConditions", "");

			baseJO = new DmsRecycleBinActionManager().getRecycleBinData(filterConditions, params);

			processJsonO(baseJO);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getrecyclebinrecords DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.GetRecycleBinRecordsERROR, e));
		}

	}

	// never
	/*
	 * public void cmd_newattach() { long nodeId = getParamL("folderId" , -9);
	 * userCode = params.getSessionValue("usercode"); String isChecked =
	 * getParamS("NewVersionCheckbox" , ""); JSONObject retObj; DBObject obj;
	 * try {
	 * 
	 * retObj = new JSONObject(); obj = new
	 * DMSDocumentManager().uploadFile(nodeId , params , isChecked);
	 * 
	 * retObj.put("object" , obj.getJson()); retObj.put("contentType" , 1);
	 * processJsonO(retObj);
	 * 
	 * } catch (DMSException dmsExp) { processDMSError(dmsExp); } catch
	 * (Exception e) { clsStaticData.tra.
	 * error("TRANSLATED :ERROR IN cmd_newattach DMSConnector Actions");
	 * processDMSError(new DMSException(DMS_ERROR.ERROR)); }
	 * 
	 * }
	 */

/*	public void cmd_uploadon() {
		try {
			long nodeId = getParamL("folderId", -9);
			String upoadOn = getParamS("UploadOnRecord", "");

			userCode = params.getSessionValue("usercode");
			String isChecked = getParamS("NewVersionCheckbox", "");

			processJsonO(new DMSDocumentManager().attachOnRecord(nodeId, upoadOn, params, userCode, isChecked));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_uploadon DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}
*/
	public void cmd_scandocument() {
		try {
			long nodeId = getParamL("folderId", -9);
			userCode = params.getSessionValue("usercode");
			String isChecked = getParamS("NewVersionCheckbox", "");
			// processJsonO(new DMSDocumentManager().attachDocument(nodeId,
			// params,
			// userCode, isChecked));
			processJsonO(new DMSDocumentManager().attachDocumentNEW(nodeId, params, userCode, isChecked));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_scandocument DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_checkcabinetversion() {
		try {

			String nodeId = getParamS("nodeId", "");
			JSONObject nodeProps = new DMSCabinetProp().getNodeProperties(nodeId, false);
			JSONObject retVal = new JSONObject();
			retVal.put("versioning", nodeProps.getString(NodePropertiesDBObject.TABLE.VERSIONING));

			processJsonO(retVal);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_checkcabinetversion DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	public void cmd_multipleupload() {
		try {
			long nodeId = getParamL("nodeId", -99);
			userCode = params.getSessionValue("usercode");
			String isChecked = getParamS("NewVersion", "");
			String defaultContentTypeId = getParamS("ContentTypeId", "");
			String hdsDatalst = getParamS("hdsDatalst", "");
			String attachmentType = getParamS("attachmentType", "");
			String comments = getParamS("fileDescription", "");
			String file = ESServlet.getUploadedFilePath(params, "");
			boolean isAttachment = false;
			boolean recordMulti = (getParamS("RecordMulti", "").equals("yes")) ? true : false;
			if(attachmentType != null && !"".equals(attachmentType) && !"null".equals(attachmentType))
				comments = attachmentType;

			if (recordMulti)
				processString(new DMSDocumentManager().prepareAttachOn(userCode,nodeId, hdsDatalst, params, isChecked,comments,0l));
			else
				processJsonO(new DMSDocumentManager().attachMultiple(nodeId, userCode, file, params, isChecked,
						defaultContentTypeId, isAttachment));

		} catch (DMSException dmsExp) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_multipleupload DMSConnector Actions");
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_multipleupload DMSConnector Actions");
			JSONObject jsonObject = new JSONObject();
			try {
				jsonObject.put("uploadMessage", dmsExp.getMessage());
				jsonObject.put("uploadStatus", "0");
				processJsonO(jsonObject);
			} catch (Exception e1) {

				processDMSError(new DMSException(DMS_ERROR.ERROR, e1));
			}
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_multipleupload DMSConnector Actions");
			JSONObject jsonObject = new JSONObject();
			try {
				jsonObject.put("uploadMessage", e.getMessage());
				jsonObject.put("uploadStatus", "0");
				processJsonO(jsonObject);
			} catch (Exception e1) {

				processDMSError(new DMSException(DMS_ERROR.ERROR, e1));
			}

		}

	}

	// Check
	public void cmd_multipleuploadsimul() {
		try {
			long nodeId = getParamL("nodeId", -99);
			userCode = params.getSessionValue("usercode");
			String path = params.getUploadPath();

			Enumeration<String> files = params.getUploadedFileNames();

			new DMSDocumentManager().attachMultipleSim(nodeId, userCode, path, files);

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_multipleuploadsimul DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/* mka */
	public void cmd_softdeleterecords() {
		String nodeIdTO, nodeIdFrom, prfCode, type, objectDkey;
		int notDelete = 0;
		hdsObjectRight objectRight = null;
		DBObject objectlist = null;
		try {
			objectRight = new hdsObjectRight(DMSService.DBName);
			JSONArray itmesJsonArray = new JSONArray(getParamS("filesIds", ""));
			nodeIdTO = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, ParameterNames.RECYCLE_BIN_FOLDER, "1");
			nodeIdFrom = getParamS("nodeId", "");
			type = getParamS("type", "");
			List<String> itmesList = new ArrayList<String>();

			for (int i = 0; i < itmesJsonArray.length(); i++) {

				objectlist = new DMSObject(hdsTools.T_HDSDATALST.TableName, itmesJsonArray.getString(i));
				prfCode = objectlist.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME).toString();
				objectDkey = objectlist.getAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY).toString();
				if (!objectRight.getArrayRights(DMSService.DBName, prfCode, objectDkey,
						false)[hdsObjectRight.infoRightsObject._cstNumDelete]) {
					notDelete++;
				}

				itmesList.add(itmesJsonArray.getString(i));
			}

			if (new DmsDocumentManagerExt().deleteDocumentAction(nodeIdFrom, nodeIdTO, itmesList, type)) {
				if (notDelete == 0) {
					processJsonO(new JSONObject("{'d':'0'}"));
				} else {
					JSONObject jo = new JSONObject();
					jo.put("d", "1");
					jo.put("notDelete", notDelete);
					processJsonO(jo);
				}
			}

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_copydocument DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.DELETE_ERROR, e));
		}

	}

	/* mka */
	public void cmd_restoredeleteditems() {
		String RecycleBinNodeID = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, ParameterNames.RECYCLE_BIN_FOLDER,
				"1");
		List<String> listDKEY = null;
		JSONObject itemIdsObj = null;

		try {

			listDKEY = new ArrayList<String>();

			String itemIds = getParamS("data", "");
			itemIdsObj = new JSONObject(itemIds);
			JSONArray folders = itemIdsObj.getJSONArray("itemsToRestore");
			for (int i = 0; i < folders.length(); i++) {
				listDKEY.add(folders.getString(i));
			}

			if (new DmsRecycleBinActionManager().restoreObjectNode(RecycleBinNodeID, listDKEY))
				processJsonO(new JSONObject().put("d", "success"));
			processJsonO(new JSONObject().put("d", "FailedToRestoreItems"));
		} catch (DMSException dmsExp) {
			processDMSError(dmsExp);
		} catch (Exception e) {
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// check
	public void cmd_checkin_click() {
		try {
			long nodeId = getParamL("nodeId", -99);
			String fileId = getParamS("itemIds[]", "");
			userCode = params.getSessionValue("usercode");
			String comment = getParamS("comment", "");
			String revisionType = getParamS("revisionType", "");
			/* DBLock lock = DBLock.getInstance("DMS"); */

			processJsonO(new DMSDocumentManager().checkInDocFromNode(nodeId, fileId, comment, revisionType, userCode));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_checkin_click DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// ------------------------------------------------------New
	public void cmd_multiple_discard_checkout() {
		JSONObject itemIdsObj;

		try {

			DmsDocumentManagerExt docMgr = new DmsDocumentManagerExt();

			String itemIds = getParamS("data", "");
			itemIdsObj = new JSONObject(itemIds);
			JSONArray folders = itemIdsObj.getJSONArray("records");
			for (int i = 0; i < folders.length(); i++) {

				docMgr.discardcheckout(folders.getString(i), DMSService.DBName, null, null);

			}

			processJsonO(new JSONObject().put("d", "success"));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_discardcheckout DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_multiple_checkout() {
		JSONObject itemIdsObj;

		try {

			DmsDocumentManagerExt docMgr = new DmsDocumentManagerExt();

			String itemIds = getParamS("data", "");
			itemIdsObj = new JSONObject(itemIds);
			JSONArray folders = itemIdsObj.getJSONArray("records");
			for (int i = 0; i < folders.length(); i++) {
				docMgr.checkOutRecord(folders.getString(i), DMSService.DBName, null, null, null);
			}

			processJsonO(new JSONObject().put("d", "success"));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_discardcheckout DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_multiple_checkin() {
		JSONObject itemIdsObj;

		try {

			DmsDocumentManagerExt docMgr = new DmsDocumentManagerExt();

			String itemIds = getParamS("data", "");
			itemIdsObj = new JSONObject(itemIds);
			JSONArray folders = itemIdsObj.getJSONArray("records");
			for (int i = 0; i < folders.length(); i++) {
				docMgr.checkInRecord(folders.getString(i), DMSService.DBName, null, "Major/Minor", "asdasdasd",null);

			}

			processJsonO(new JSONObject().put("d", "success"));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_discardcheckout DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_new_discardcheckout() {

		hdsObjectRight objectRight = null;
		try {
			JSONObject jsonVal = new JSONObject();
			JSONObject jsonRet = new JSONObject();
			userCode = params.getSessionValue("usercode");
			String anId = getParamS("hdsDataKey", "");
			boolean fromViewer = getParamB("fromViewer", false);
			DmsDocumentManagerExt docMgr = new DmsDocumentManagerExt();
			objectRight = new hdsObjectRight(DMSService.DBName);
			HdsDataListDbObject hdsObject = new HdsDataListDbObject(anId);
			if (!objectRight.getArrayRights(DMSService.DBName, hdsObject.getObjTablename(), hdsObject.getObjDkey(),
					false)[hdsObjectRight.infoRightsObject._cstNumWrite]) {

				throw new DMSException(DMS_ERROR.DISCARD_CHECK_OUT_PERMISSION);
			}
			docMgr.discardcheckout(anId, DMSService.DBName, null, null);

			if (!fromViewer) {
				processJsonO(new JSONObject().put("d", "success"));
			} else {
				jsonVal.put("IsSuccess", true);
				jsonVal.put("AnnotationsJSON", new JSONArray());
				jsonVal.put("RestoredPagesIds", new JSONArray());
				jsonVal.put("PagesCount", "");
				jsonVal.put("RequiresRefresh", "true");
				jsonVal.put("newUri", new DmsGetDataManager().geturlrecord(anId, hdsObject.getObjTablename()));
				jsonRet.put("d", jsonVal);
				processJsonO(jsonRet);
			}
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_discardcheckout DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_new_checkout_click() {

		userCode = params.getSessionValue("usercode");
		hdsObjectRight objectRight = null;
		String anId = getParamS("hdsDataKey", "");
		boolean fromViewer = getParamB("fromViewer", false);

		DmsDocumentManagerExt docMgr = new DmsDocumentManagerExt();
		JSONObject jsonVal = new JSONObject();
		JSONObject jsonRet = new JSONObject();
		String newUri = "";
		String oldUri = "";
		try {
			objectRight = new hdsObjectRight(DMSService.DBName);
			HdsDataListDbObject hdsObject = new HdsDataListDbObject(anId);
			if (!objectRight.getArrayRights(DMSService.DBName, hdsObject.getObjTablename(), hdsObject.getObjDkey(),
					false)[hdsObjectRight.infoRightsObject._cstNumWrite])

			{

				throw new DMSException(DMS_ERROR.CHECK_OUT_PERMISSION);
			}
			// -------------------this is Check out Method "Only Name is
			// incorrect "

			oldUri = new DmsGetDataManager().geturlrecord(anId,hdsObject.getObjTablename());
			ViewerFile oldCache = new ViewerFile(oldUri);
			if(oldCache.getStatus() == cacheStatus.notfound )
			{
				oldCache.buildCache();
			}
			docMgr.checkOutRecord(anId, DMSService.DBName, null, null, null);

			newUri = new DmsGetDataManager().geturlrecord(anId,hdsObject.getObjTablename());
			AnnotationDBStore annotationStore = new AnnotationDBStore(URISolver.resolve(oldUri));
			annotationStore.saveAnnotationsToDB(oldCache.getFileinfo(), newUri);
			if (!fromViewer) {
				processJsonO(new JSONObject().put("d", "success"));
			} else {
				String docId = getParamS("docId", "");
				ESDocAPI esdoc = new ESDocAPI(docId);
				// jsonVal.put("MenuStatus",ViewerMenuStatus.getMenuStatus("checkout",
				// esdoc));
				jsonVal.put("IsSuccess", true);
				jsonRet.put("fromAction", new String("checKOutAction"));
				jsonRet.put("loggeduserCode", CurrentESSession.getUserCode());
				jsonVal.put("MenuStatus", ViewerMenuStatus.getMenuStatus("checkout", esdoc));
				jsonVal.put("newDocUri", newUri);
				jsonRet.put("d", jsonVal);
				processJsonO(jsonRet);
			}

		} catch (DMSException dmsExp) {
			processDMSError(dmsExp);
		} catch (Exception e) {

			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_new_checkin_click DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));

		}
	}

	public void cmd_new_checkin_click() {
		hdsObjectRight objectRight = null;
		try {
			JSONObject jsonRet = new JSONObject();
			userCode = params.getSessionValue("usercode");
			DmsDocumentManagerExt docMgr = new DmsDocumentManagerExt();
			boolean fromViewer = getParamB("fromViewer", false);
			String anId = getParamS("hdsDataKey", "");
			String newUri = "";
			String oldUri = "";

			objectRight = new hdsObjectRight(DMSService.DBName);
			HdsDataListDbObject hdsObject = new HdsDataListDbObject(anId);
			if (!objectRight.getArrayRights(DMSService.DBName, hdsObject.getObjTablename(), hdsObject.getObjDkey(),
					false)[hdsObjectRight.infoRightsObject._cstNumWrite]) {

				throw new DMSException(DMS_ERROR.CHECK_IN_PERMISSION);
			}


			oldUri = new DmsGetDataManager().geturlrecord(anId, hdsObject.getObjTablename());
			ESDocAPI docAPI = new ESDocAPI(oldUri);
			ViewerFile oldCache = new ViewerFile(oldUri);
			//AnnotationDBStore annotationStore = new AnnotationDBStore(URISolver.resolve(oldUri));

			/*while (oldCache.getStatus() != ViewerFile.cacheStatus.completed) {
				Thread.sleep(100);
			}*/

			//if (oldCache.getStatus() == ViewerFile.cacheStatus.completed) {
			//}			
			docMgr.checkInRecordViewer(anId, DMSService.DBName, null, "Major/Minor", "asdasdasd", docAPI);
			newUri = new DmsGetDataManager().geturlrecord(anId, hdsObject.getObjTablename());
			//annotationStore.saveAnnotationsToDB(oldCache.getFileinfo(), newUri);
			if (oldCache.getStatus() == ViewerFile.cacheStatus.completed) {
				ViewerFile cache = new ViewerFile(newUri, oldCache.getFileinfo());

				newUri = cache.checkInDocument("DMS Viewer", null, anId);
			}
			if (!fromViewer) {
				processJsonO(new JSONObject().put("d", "success"));
			} else {
				jsonRet.put("status", "ok");
				jsonRet.put("NewUri", newUri);
				processJsonO(jsonRet);
			}

		} catch (DMSException dmsExp) {
			processDMSError(dmsExp);
		} catch (Exception e) {

			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_new_checkout_click DMSConnector Actions");

		}

		/*
		 * processJsonO(new DMSDocumentManager().checkInDocFromNode(nodeId,
		 * fileId, comment, revisionType, userCode));
		 */

	}

	// ----------------------------------------------- End Check Manage

	// Start ------------------------------------- Manage Version mka
	public void cmd_versionhistory_datatable() {
		try {
			DmsGetDataManager dmsGetDataManager = new DmsGetDataManager();
			long fileId = getParamL("fileId", -99);

			Map<String, String> orderMap = new HashMap<String, String>();
			String orderColumnData = DataTablesParam.getOrderColumnData(params, 0);

			if (DataTablesParam.getOrderColumnData(params, 0).contains("^")) {
				orderMap.put(orderColumnData.replace("^", "."), DataTablesParam.getOrderDir(params, 0));

			}

			processJsonO(dmsGetDataManager.getRecodsDataTableVersions(String.valueOf(fileId)));

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			processDMSError(new DMSException(DMS_ERROR.VERSION_HISTORY_DATATABLE_ERROR, e));
		}
		/*
		 * 
		 * Object currtotalNumberOfRecords =
		 * xmlJson.getJSONObject(strTableName).get(RECORD_COUNT).toString();
		 * Object totalNumberOfRecords =
		 * Integer.valueOf(currtotalNumberOfRecords);
		 * 
		 * Object nbRecords = Integer.valueOf(xmlJson.getJSONObject(strTableName
		 * ).get("NumberOfRecords").toString());
		 */
	}

	public void cmd_versionhistory() {
		JSONObject jo = new JSONObject();
		JSONObject joTmp = new JSONObject();
		List<ESDocRevision> revisions = null;

		ESDocRevision revision;
		DBObject hdsRecord;
		String fileId, ObjTableName, attachmentRecordId;
		try {
			fileId = getParamS("docID", "");
			userCode = params.getSessionValue("usercode");

			hdsRecord = new DBObject(DMSService.DBName, hdsTools.T_HDSDATALST.TableName, fileId, false,null);

			ObjTableName = (String) hdsRecord.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME);
			revisions = new DmsContentTypeManager().getDocRevisionList(fileId, "ALL", null);

			// -------------------------------------------

			joTmp.put("Name", "No.");
			joTmp.put("Value", "VersionNumber");
			joTmp.put("Type", "text");
			joTmp.put("Hidden", "false");
			jo.append("ColumnsHeader", joTmp);
			joTmp = new JSONObject();

			joTmp.put("Name", "Modification Date");
			joTmp.put("Value", "DateModified");
			joTmp.put("Type", "text");
			joTmp.put("Hidden", "false");
			jo.append("ColumnsHeader", joTmp);
			joTmp = new JSONObject();

			joTmp.put("Name", "Modified By");
			joTmp.put("Value", "ModifiedByUser");
			joTmp.put("Type", "text");
			joTmp.put("Hidden", "false");
			jo.append("ColumnsHeader", joTmp);
			joTmp = new JSONObject();

			joTmp.put("Name", "Size");
			joTmp.put("Value", "Size");
			joTmp.put("Type", "text");
			joTmp.put("Hidden", "false");
			jo.append("ColumnsHeader", joTmp);
			joTmp = new JSONObject();

			joTmp.put("Name", "Comment");
			joTmp.put("Value", "Comment");
			joTmp.put("Type", "text");
			joTmp.put("Hidden", false);
			jo.append("ColumnsHeader", joTmp);
			joTmp = new JSONObject();
			// "Name": "", "Value": "VersionsHistoryActions", "Type":
			// "VersionsHistoryActions", "Hidden": false
			joTmp.put("Name", "");
			joTmp.put("Value", "VersionsHistoryActions");
			joTmp.put("Type", "VersionsHistoryActions");
			joTmp.put("Hidden", false);
			jo.append("ColumnsHeader", joTmp);
			joTmp = new JSONObject();

			for (int i = 0; i < revisions.size(); i++) {
				revision = revisions.get(i);
				if (revision.isLocked() && !revision.getLockUser().equalsIgnoreCase(userCode))
					continue;

				//revision.getRecord()
				
				joTmp.put("VersionNumber", revision.getVersion());
				joTmp.put("DateModified", revision.getCreationDate());
				joTmp.put("ModifiedByUser", (revision.getUser() == null) ? "" : revision.getUser());
				joTmp.put("Size", (revision.getFileSize() / 1024) + " KB");
				joTmp.put("Comment", (revision.getDescription() == null) ? "" : revision.getDescription());
				joTmp.put("VersionId", revision.getId());
				joTmp.put("isCurrentVersion", revision.isLatest());
				joTmp.put("ContentTypeDKEY", revision.getRecord().getRecordKey());
				joTmp.put("ContentTypeTableID", revision.getRecord().getTableDesc().getTableKey());
				joTmp.put("ContentTypeRecordID",
						revision.getRecord().getRecordKey());
				joTmp.put("ObjTableName", ObjTableName);

				jo.append("DataSource", joTmp);
				joTmp = new JSONObject();

			}

			// -------------------------------------------
			processJsonO(jo);
			// processJsonO(new
			// DMSDocumentManager().getDocRevisionsFromNode(fileId , userCode));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_versionhistory DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}
	
	public void cmd_getdocumentattachements(){
		JSONArray JARR = new JSONArray();
		JSONObject eltAttachJSON = null;
		try {
			String objectDKEY = getParamS("ID", "");
			String objectTableName = getParamS("TableName", "");
			DMSObject object = new DMSDocumentManager().getObjectFromHds(objectDKEY, objectTableName);
			
			for (ESDocAPI attachment : object.getAttachedFiles())
			{
				eltAttachJSON = new JSONObject();
				eltAttachJSON.put("docId", attachment.getId());
				eltAttachJSON.put("fileName", attachment.getDocName());
				eltAttachJSON.put("fileURI", attachment.getURI());
				JARR.put(eltAttachJSON);
			}
			processJsonA(JARR);
		}
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getdocumentattachements DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	
	public void cmd_fileversionhistory() {
		JSONArray JARR = new JSONArray();
		JSONObject eltVersionJSON = null;
		try {
			String attachUri = getParamS("attachUri", "");
			ESDocAPI attachment = new ESDocAPI(attachUri);
			for (ESDocRevision revision : attachment.getRevisions())
			{
			      eltVersionJSON = new JSONObject();
			      eltVersionJSON.put("CreatedBy", revision.getUser());
			      eltVersionJSON.put("CreatedDate", revision.getCreationDate().getTime());
			      eltVersionJSON.put("FileName", revision.getDocName());
			      eltVersionJSON.put("FileSize", revision.getFileSize());
			      eltVersionJSON.put("FileUrl", revision.getDocPath());
			      eltVersionJSON.put("ModifiedDate", revision.getCreationDate().getTime());
			      eltVersionJSON.put("VersionLabel", revision.getVersion().toString());
			      eltVersionJSON.put("RevisionId", revision.getId());
			      eltVersionJSON.put("NbPages", SqlTool.selectOneString("dPortal", "select NB_PAGES from csdocs where dkey = " + revision.getId()));
			      JARR.put(eltVersionJSON);
			}
			processJsonA(JARR);
		}
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_fileversionhistory DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	
	public void cmd_filecurrentversion() {
		JSONArray JARR = new JSONArray();
		JSONObject eltVersionJSON = null;
		 HdsDataListDbObject hdsObj = null;
		try 
		{
			String itemId = getParamS("itemId", "");
			hdsObj = new HdsDataListDbObject(itemId);
			ConcurrentHashMap<String, TableDesc> tableMap = DmsStaticData.getInstance().getDmsTablesMap();
			ConcurrentHashMap<String, DmsContentTypeObject> profilesMap = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap();
			DmsContentTypeObject ctt = profilesMap.get(hdsObj.getObjTablename());
			TableDesc tableDesc = tableMap.get(ctt.getTableId());
			DMSObject ctObject = new DMSObject(tableDesc.getTableName() , hdsObj.getObjDkey());
            for (ESDocAPI docApi1 : ctObject.getAttachedFiles())
            {
            	ESDocRevision revision = docApi1.getLatestRevision();
            	eltVersionJSON = new JSONObject();
            	eltVersionJSON.put("CreatedBy", revision.getUser());
			    eltVersionJSON.put("CreatedDate", revision.getCreationDate().getTime());
			    eltVersionJSON.put("FileName", revision.getDocName());
			    eltVersionJSON.put("FileSize", revision.getFileSize());
			    eltVersionJSON.put("FileUrl", revision.getDocPath());
			    eltVersionJSON.put("ModifiedDate", revision.getCreationDate().getTime());
			    eltVersionJSON.put("VersionLabel", revision.getVersion().toString());
			    eltVersionJSON.put("RevisionId", revision.getId());
			    eltVersionJSON.put("NbPages", SqlTool.selectOneString("dPortal", "select NB_PAGES from csdocs where dkey = " + revision.getId()));
			    JARR.put(eltVersionJSON);
            }
			processJsonA(JARR);
		}
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_filecurrentversion DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	
	public void cmd_deletefileversion() throws IOException, Exception {
		String attachUri = getParamS("attachUri", "");
		String version = getParamS("versionName", "");
		String revName = "";
		
		ESDocAPI attachment = new ESDocAPI(attachUri);
	    for (ESDocRevision rev : attachment.getRevisions()) {
	        if (version.equalsIgnoreCase(rev.getVersion().toString()))
	        {
	          revName = rev.getDocName();
	          rev.delete(true);
	        }
	    }
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_restorefileversion() throws Exception {
		String attachUri = getParamS("attachUri", "");
		String version = getParamS("versionName", "");
		ESDocAPI attachment = new ESDocAPI(attachUri);
		
	    for (ESDocRevision rev : attachment.getRevisions()) {
	        if (version.equalsIgnoreCase(rev.getVersion().toString()))
	        {
	          ESDocParams docParams = new ESDocParams(rev.getDocURI().toString());
	          docParams.setUser(CurrentESSession.getUserCode());
	          docParams.setDocName(rev.getDocName());
	          docParams.setRevisionType("MAJ");
//	          a.setAttribute("ATTACH_NAME", rev.getDocName());
	          attachment.lock();
	          attachment.addRevision(docParams);
	          attachment.unlock();
//	          a.save();
	        }
	    }
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_deleteallversions() {
		JSONObject jo = new JSONObject();
		long validate;
		String fileId;

		try {
			fileId = getParamS("docID", "");
			userCode = params.getSessionValue("usercode");

			validate = new DmsVersionManager().deleteAllDocRevisionsFromNode(fileId, null);
			jo.put("d", validate);
			processJsonO(jo);

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_deleteallversions DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// ----------------------------------- I do'nt modify this
	public void cmd_deleteminorversions() {
		int validate = 0;
		JSONObject jo = null;
		try {
			jo = new JSONObject();
			String fileId = getParamS("docID", "");
			userCode = params.getSessionValue("usercode");

			validate = new DmsVersionManager().deleteMinorDocRevisionsFromNode(fileId, userCode);
			jo.put("d", validate);
			processJsonO(jo);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_deleteminorversions DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// ----------------------------------- I do'nt modify this
	public void cmd_cabinetcheckminorversions() {
		try {
			long nodeId = getParamL("nodeId", -99);
			String retVal = null;
			switch (new DMSCabinetProp().getVersioning(String.valueOf(nodeId))) {
			case "no":
				retVal = "no";
				break;
			case "MAJ":
				retVal = "maj";
				break;
			case "MIN":
				retVal = "minor";
				break;
			}

			processJsonO(new JSONObject().put("d", retVal));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_cabinetcheckminorversions DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_deleteversion() {
		JSONObject jo = new JSONObject();
		long validate;
		String fileId, connectorContentTypeDKEY, versionId;
		try {
			fileId = getParamS("record", "");
			connectorContentTypeDKEY = getParamS("connectorContentTypeId", "");
			versionId = getParamS("versionId", "");
			userCode = params.getSessionValue("usercode");
			validate = new DmsVersionManager().deleteDocRevisionFromNode(fileId, versionId, connectorContentTypeDKEY);

			jo.put("d", String.valueOf(validate));
			processJsonO(jo);
			// processJsonO(new
			// DMSDocumentManager().deleteDocRevisionFromNode(fileId ,
			// versionId,connectorContentTypeDKEY));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_deleteversion DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * important
	 */
	public void cmd_restoreversion() {
		JSONObject jo = new JSONObject();
		long validate;
		String fileId, versionId;

		try {
			fileId = getParamS("record", "");
			versionId = getParamS("versionId", "");
			userCode = params.getSessionValue("usercode");
			validate = new DmsVersionManager().restoreDocRevisionFromNode(fileId, versionId);

			jo.put("d", String.valueOf(validate));

			processJsonO(jo);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_restoreversion DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// ----------------------------------- This Doing In client Site ...... Only
	public void cmd_viewversionprop() {
		String fileId, versionId;

		try {
			fileId = getParamS("record", "");
			versionId = getParamS("versionId", "");

			userCode = params.getSessionValue("usercode");

			processJsonO(new DmsVersionManager().getViewVersionProperties(fileId, versionId));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_viewversionprop DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// End ------------------------------------- Manage Version

	// Check
	public void cmd_getfavdatatablerecords() {
		try {
			JSONObject baseJO = new JSONObject();
			String maxRows = getParamS("maxRows", "10");
			if (maxRows.equals(""))
				maxRows = "10";
			userCode = params.getSessionValue("usercode");

			String strParentNodeId = getParamS("folderId", "-99");
			userCode = params.getSessionValue("usercode");
			if (strParentNodeId.contains("_FAV")) {
				strParentNodeId = strParentNodeId.substring(0, strParentNodeId.length() - 4);
			}

			baseJO = new DMSFavorites().getFavDataTableRecs(maxRows,
					"PARENT=" + strParentNodeId + " AND NODE_TYPE=2 AND CREUSER='" + userCode + "'", params, userCode);

			System.out.println("\n\n\n" + baseJO.toString() + " \n\n\n");
			processJsonO(baseJO);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getfavdatatablerecords DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// Start ------------------------------------- Manage Favorites
	public void cmd_getfavoritestree() {
		try {
			String parentNodeId = getParamS("nodeId", "-1");
			userCode = params.getSessionValue("usercode");
			if (parentNodeId.contains("_FAV")) {
				parentNodeId = parentNodeId.substring(0, parentNodeId.length() - 4);
			}
			processJsonA(new DMSFavorites().getFavoritesTree(parentNodeId, userCode));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getfavoritestree DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_getfavrecords() {
		try {
			String strParentNodeId = getParamS("folderId", "-99");
			userCode = params.getSessionValue("usercode");
			if (strParentNodeId.contains("_FAV")) {
				strParentNodeId = strParentNodeId.substring(0, strParentNodeId.length() - 4);
			}
			processJsonO(new DMSFavorites().getFavoritesRecords(strParentNodeId, userCode));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getfavrecords DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_newfavfolder() {
		try {
			String strParentNode = params.getParam("folderId");
			String favName2 = params.getParam("name");
			userCode = params.getSessionValue("usercode");
			if (strParentNode.contains("_FAV")) {
				strParentNode = strParentNode.substring(0, strParentNode.length() - 4);
			}
			processJsonO(new DMSFavorites().addFavoriteFolder(strParentNode, favName2, userCode));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_newfavfolder DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	public void cmd_deletefavfolder() {
		try {
			String folderid = getParamS("folderId", "");
			userCode = params.getSessionValue("usercode");
			// folderid = folderid.split(DMSGetData.recordSeparator)[1];
			if (folderid.contains("_FAV")) {
				folderid = folderid.substring(0, folderid.length() - 4);
			}
			processJsonO(new DMSFavorites().deleteFavoriteFolder(folderid, userCode));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_deletefavfolder DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_savefavorites() {
		try {
			long folderid = getParamL("nodeId", -99);
			userCode = params.getSessionValue("usercode");
			String parentFolderId = getParamS("folderId", "-99");
			String fileId = getParamS("fileId", "-99");
			String favName = getParamS("name", "");
			String type = getParamS("TYPE", "");
			boolean isDocument = ("document".equalsIgnoreCase(type)) ? true : false;
			if (parentFolderId.contains("_FAV")) {
				parentFolderId = parentFolderId.substring(0, parentFolderId.length() - 4);
			}

			processJsonO(
					new DMSFavorites().saveFavorites(folderid, parentFolderId, fileId, favName, userCode, isDocument));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savefavorites DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// End ------------------------------------- Manage Favorites
	// re check
	public void cmd_search() {
		try {
			String textToSearch = getParamS("textToSearch", "");
			userCode = params.getSessionValue("usercode");

			processJsonO(new DMSSearch().simpleSearch(textToSearch, userCode, params));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_search DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_foldersearchdatatablerecords() {
		DmsSearchManager dmsSrchMngr = null;
		try {
			String searchText = java.net.URLDecoder.decode(getParamS("searchText", ""),
					StandardCharsets.UTF_8.toString()).trim();

			dmsSrchMngr = new DmsSearchManager();

			processJsonO(dmsSrchMngr.getFolderSearchRecords(params, searchText.toLowerCase()));
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_search DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * important
	 */
	public void cmd_savenewlink() {
		DmsLinkManager dmslnkMngr = null;
		try {
			String nodeId = getParamS("nodeId", "");
			String newLinkId = getParamS("newLinkId", "");
			String tableName = getParamS("tableName", "");
			String contentType = getParamS("contentType", "");
			String description = getParamS("fileDescription", "");
			dmslnkMngr = new DmsLinkManager();
			dmslnkMngr.saveNewLinkPrepare(nodeId, newLinkId, tableName, contentType,description);
			processJsonO(new JSONObject());
		}
		catch (DMSException dmsExp) {
			processDMSError(dmsExp);
		}
		catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_search DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	
	/**
	 * important
	 */
	public void cmd_deletelink() {
		DmsLinkManager dmslnkMngr = null;
		try {

			String docsDBName = getParamS("docsDBNAME", "");
			String docKey = getParamS("docskey", "");
			
			ESDocAPI docApi = new ESDocAPI(docsDBName, docKey);
			//String prfCode = docApi.getRecord().getProfile().profile().getProfileCode();
			String dbName = docApi.getRecord().getDBName();
			String recKey = docApi.getRecord().getRecordKey();
			//String recURI = AuditTrailDbObject.getProfileUri(dbName, prfCode, recKey);
			String docURI = docApi.getURI();
			docApi.delete(true);
			AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.deleteattachemnts.toString(), null,  null, docURI, null);
			processJsonO(new JSONObject());

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_deletelink DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	
	public void cmd_renamelink() {
		try 
		{
			String docsDBName = getParamS("docsDBNAME", "");
			String docKey = getParamS("docskey", "");
			String Attname = getParamS("attachmentName", "");
			String itemIds = getParamS("hdsListRecord", "");
			String newName = Attname;
   		 	boolean existsName = false;
   		    int i = 1;
   		 
			JSONArray atachments = null;
			atachments = new JSONArray();
			String[] items = itemIds.split(",");
			DmsRecordManager dmsRecMngr = null;
			
			for (String anitem : items) {
				dmsRecMngr = new DmsRecordManager();
				for (ESDocAPI esDoc : dmsRecMngr.getRecordDocs(hdsTools.T_HDSDATALST.TableName, anitem, null)) {
					atachments.put(esDoc.getLatestRevision().getDocName());
					if(esDoc.getLatestRevision().getDocName().equals(Attname + esDoc.getLatestRevision().getDocName().substring(esDoc.getLatestRevision().getDocName().indexOf("."))))
						existsName = true;
				}
			}
			 
			if(existsName)
			{
				for(int k=0; k<atachments.length(); k++)
				{
					if((newName).equals(atachments.get(k).toString().substring(0,atachments.get(k).toString().indexOf(".")))){
						newName = Attname + "_" + (i);
						i++;
					}
				}
			}
			
			ESDocAPI docApi = new ESDocAPI(docsDBName, docKey);
		    String ExtfileName = docApi.getLatestRevision().getDocName().substring(docApi.getLatestRevision().getDocName().lastIndexOf(".") + 1, docApi.getLatestRevision().getDocName().length());
		    String sourceuri = docApi.getLatestRevision().getDocURI().toString();
		    
		    ESDocParams docParams = new ESDocParams(sourceuri);
		    docParams.setDocName(newName + "." + ExtfileName);
		    if(docApi.getDescription() != null && !"".equals(docApi.getDescription()) && !"null".equals(docApi.getDescription()))
		    	docParams.setDescription(docApi.getDescription());
		    docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(CurrentESSession.getUserCode());
		    docApi.lock();
		    docApi.addRevision(docParams);
		    docApi.unlock();
		    
			processJsonO(new JSONObject());
		} 
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_renamelink DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * important
	 */
	public void cmd_editlink() {
		DmsLinkManager dmslnkMngr = null;
		try {
			String nodeId = getParamS("nodeId", "");
			String newLinkId = getParamS("newLinkId", "");
			String tableName = getParamS("tableName", "");
			String contentType = getParamS("contentType", "");
			String hdsDkey = getParamS("hdsDkey", "");

			dmslnkMngr = new DmsLinkManager();

			dmslnkMngr.editLinkProperties(hdsDkey, nodeId, newLinkId, tableName, contentType);

			processJsonO(new JSONObject());

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_search DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	public void cmd_getcontenttypesdatatablerecords() {
		DmsContentTypeManager dmsCttMngr = null;
		try {

			dmsCttMngr = new DmsContentTypeManager();

			processJsonO(dmsCttMngr.getContentTypesGrid(params));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_search DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	public void cmd_getpermissionleveldatatablerecords() {
		DmsPermissionHelper dmsCttMngr = null;
		try {

			dmsCttMngr = new DmsPermissionHelper();

			processJsonO(dmsCttMngr.getPermissionLevels(params));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_search DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	public void cmd_deletepermission() {
		try {

			String permissionId = getParamS("permissionId", "");

			PermissionLevelsDBObject permLvlDB = new PermissionLevelsDBObject(permissionId);
			permLvlDB.delete();

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_search DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_setdefaultcontenttypes() {
		DmsContentTypeManager dmsCttMngr = null;
		String retval = "success";
		try {
			String contentTypeId = getParamS("contentTypeId", "");
			dmsCttMngr = new DmsContentTypeManager();
			
			dmsCttMngr.setDefaultContentType(contentTypeId);
			AuditTrailDbObject.saveContentTypeTrail(DMSAuditTrailEnum.setdefaultcontenttypes.toString(), null, contentTypeId, null);
			processJson(retval);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_setdefaultcontenttypes DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_deletecontenttype() {
		DmsContentTypeManager dmsCttMngr = null;
		try {
			String contentTypeId = getParamS("contentTypeId", "");
			dmsCttMngr = new DmsContentTypeManager();

			if (dmsCttMngr.deleteContentType(contentTypeId))
			{
				AuditTrailDbObject.saveContentTypeTrail(DMSAuditTrailEnum.deletecontenttype.toString(), null,
						contentTypeId, null);
				processJsonO(new JSONObject());
			}
				
			else
				throw new DMSException(DMS_ERROR.CANT_DELET_CONTENTTYPE,
						DMSException.CreateErrorMessage("UnableToDeleteCTType"));

		} catch (DMSException dmsExp) {
			processDMSError(dmsExp);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_setdefaultcontenttypes DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_getsavedqueriesdatatablerecords() {
		DmsSearchManager dmsSrchMngr = null;
		try {

			dmsSrchMngr = new DmsSearchManager();

			processJsonO(dmsSrchMngr.getSavedQueries(params));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_search DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	// re check

	public void cmd_foldersearch() {
		try {
			String filterText = getParamS("filterText", "");
			userCode = params.getSessionValue("usercode");
			String folderId = getParamS("folderId", "-9");

			processJsonO(new DMSSearch().folderSearch(filterText, userCode, folderId));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_foldersearch DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// Check
	public void cmd_advsearchdataquery() {
		try {
			// String folderId = getParamS("node","-9");
			String folderId = getParamS("folderId", "-9");
			String contentTypeId = getParamS("contentTypeId", "");
			String includeSubs = getParamS("includeSubs", "true");
			userCode = params.getSessionValue("usercode");
			String viewId = getParamS("viewId", "");
			String viewFields = getParamS("viewFields", "");
			String queryText = getParamS("queryText", "");

			processJsonO(DMSSearch.advSearchGetDataQuery(folderId, contentTypeId, includeSubs, viewId, viewFields,
					queryText, userCode, params));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_advsearchdataquery DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// Check
	public void cmd_advsearch() {
		try {
			String folderId = getParamS("node", "-9");
			String contentTypeId = getParamS("contentTypeId", "");
			userCode = params.getSessionValue("usercode");
			String metasearch = getParamS("metasearch", "true");
			String contenttypestype = getParamS("contenttypestype", "");

			processJsonO(new DMSSearch().advSearchForm(folderId, contentTypeId, contenttypestype, userCode, params,
					metasearch));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_advsearch DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/* mka */
	/**
	 * get content type drop down list
	 */
	public void cmd_getcontenttypes() {
		JSONArray allcontents = null;
		JSONObject jo;
		JSONArray retJsonArray;
		JSONObject jsonObject;

		DmsContentTypeManager dmsContentTypeManagerObject = null;
		String folderId;
		int order;
		try {
			dmsContentTypeManagerObject = new DmsContentTypeManager();
			folderId = getParamS("folderId", "-99");
			userCode = params.getSessionValue("usercode");
			order = 1;
			retJsonArray = new JSONArray();
			jsonObject = new JSONObject();
			jo = new JSONObject();

			for (DmsNodeContentTypeViewObject contentType : dmsContentTypeManagerObject
					.getNodeContenTypeSelected(folderId)) {
				jsonObject = new JSONObject();

				jsonObject.put("Id", contentType.getStringAttribute("DKEYCT", "").toString());
				jsonObject.put("Name", contentType.getStringAttribute("CT_NAME", "").toString());
				jsonObject.put("Title", contentType.getStringAttribute("DESCRIPTIONCT", "").toString());
				jsonObject.put("Order", contentType.getStringAttribute("CT_ORDER", "").toString());
				jsonObject.put("ContentTypeId", contentType.getStringAttribute("DKEYCT", "").toString());
				jsonObject.put("Type", contentType.getStringAttribute("TYPE", "").toString());
				jsonObject.put("Group", "Document");

				retJsonArray.put(jsonObject);
			}

			jo.put("arrCurrentContentTypes", retJsonArray);

			retJsonArray = new JSONArray();

			for (DmsContentTypeObject contentType : dmsContentTypeManagerObject
					.getNotUsedContentTypesOfFolder(folderId)) {
				jsonObject = new JSONObject();

				jsonObject.put("Id", contentType.getDkey());
				jsonObject.put("Name", contentType.getName());
				jsonObject.put("Title", contentType.getDescription());
				jsonObject.put("Order", order++);
				jsonObject.put("ContentTypeId", contentType.getDkey());

				jsonObject.put("Group", "Document");

				retJsonArray.put(jsonObject);
			}
			allcontents = retJsonArray;

			jo.put("arrContentTypes", allcontents);
			jo.put("contentTypeGroups", new JSONArray().put("Document"));

			processJsonO(jo);

			// processJsonO(new
			// DMSFolderObjects(dPortalDBName).getContentTypesWithFolderType(folderId
			// , userCode));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getcontenttypes DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/* mka */
	public void cmd_setcontenttype() {
		JSONObject jo = null;
		String folderId;
		int result;
		MultiValue<Object> contentTypeToAdd = null;
		try {
			jo = new JSONObject();
			folderId = getParamS("folderId", "-99");
			contentTypeToAdd = params.getParamMultiValue("contentTypeToAdd[]");
			userCode = params.getSessionValue("usercode");
			result = new DMSFolderObjects(dPortalDBName).setContentType(folderId, contentTypeToAdd);
			if (result == 1) {
				jo.put("d", "1");
				processJsonO(jo);
			} else if (result == 2) {
				jo.put("d", "2");
				processJsonO(jo);
			} else {
				jo.put("d", "0");
				processJsonO(jo);
			}

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_setcontenttype DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/* mka */
	/**
	 * get content type order
	 */
	public void cmd_getcontenttypeorder() {

		JSONObject joRetVal = new JSONObject();
		JSONObject jo = new JSONObject();
		JSONObject joTmp = new JSONObject();
		String nodeId;
		JSONObject jsonObject;
		DmsContentTypeManager dmsContentTypeManagerObject = null;

		try {
			nodeId = getParamS("folderId", "");
			dmsContentTypeManagerObject = new DmsContentTypeManager();

			for (DmsNodeContentTypeViewObject contentType : dmsContentTypeManagerObject
					.getNodeContenTypeSelected(nodeId)) {
				jsonObject = new JSONObject();

				jsonObject.put("Id",
						contentType.getStringAttribute(DmsNodeContentTypeViewObject.TABLE.DKEYCT, "").toString());
				jsonObject.put("Name", contentType.getStringAttribute("CT_NAME", "").toString());
				jsonObject.put("Title", contentType.getStringAttribute("DESCRIPTIONCT", "").toString());
				jsonObject.put("Order", contentType.getStringAttribute("CT_ORDER", "").toString());
				jsonObject.put("ContentTypeId",
						contentType.getStringAttribute(DmsNodeContentTypeViewObject.TABLE.DKEYCT, "").toString());
				jsonObject.put("Group", "Document");

				// retJsonArray.put(jsonObject);
				joRetVal.append("arrCurrentContentTypes", jsonObject);
			}

			// jo.put("arrCurrentContentTypes" , retJsonArray);

			jo.put("DataSource", joRetVal.getJSONArray("arrCurrentContentTypes"));

			joTmp.put("Name", "Content Type");
			joTmp.put("Value", "Name");
			joTmp.put("Type", "text");
			joTmp.put("Hidden", false);

			jo.append("ColumnsHeader", joTmp);
			joTmp = new JSONObject();

			joTmp.put("Name", "Position From Top");
			joTmp.put("Value", "Order");
			joTmp.put("Type", "dropdown");
			joTmp.put("Hidden", false);

			jo.append("ColumnsHeader", joTmp);
			JSONObject nodeProps = new DMSCabinetProp().getNodeProperties(nodeId, false);

			jo.put("versioning", nodeProps.getString(NodePropertiesDBObject.TABLE.VERSIONING));
			joRetVal.put("d", jo);
			processJsonO(joRetVal);
			// processJsonO(new
			// DMSFolderObjects(dPortalDBName).getContentTypeOrder(nodeId));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getcontenttypeorder DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/* mka */
	/**
	 * change content type order
	 */
	public void cmd_savenewcontentorder() {
		JSONObject jo = null;
		String folderId, contentTypeNewOrder;
		try {
			jo = new JSONObject();
			folderId = getParamS("folderId", "");
			contentTypeNewOrder = getParamS("contentTypeNewOrder", "");

			if (new DMSFolderObjects(dPortalDBName).updateContentTypeOrder(folderId, contentTypeNewOrder)) {
				jo.put("d", "1");
				processJsonO(jo);
			}
			// processJsonO(new
			// DMSFolderObjects(dPortalDBName).updateContentTypeOrder(folderId ,
			// contentTypeNewOrder));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savenewcontentorder DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * goto location
	 */
	public void cmd_gotolocation() {
		try {
			String itemId = getParamS("itemId", "");
			String nodeId = getParamS("nodeId", "");
			processJsonO(new DMSDocumentManager().getLocation(nodeId));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_gotolocation DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * new folder used from menu
	 */
	public void cmd_getrecentaddednode() {
		try {
			String itemId = getParamS("itemId", "");
			JSONObject jo = new JSONObject();
			jo.put("ParentId", itemId);
			jo.put("Id", DMSGetData.getLastNodeAdd(itemId));
			processJsonO(new JSONObject().put("d", new JSONArray().put(jo)));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getrecentaddednode DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * ????
	 */
	public void cmd_getfolderheirarchybyid() {
		try {
			String itemId = getParamS("itemId", "");

			processJsonO(new DMSFolderObjects(dPortalDBName).getFolderHeirarchy(itemId));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getfolderheirarchybyid DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * open document favorite recheck
	 */
	public void cmd_openfavoritefile() {
		try {
			String fileId = getParamS("fileId", "").trim();
			JSONObject jo = new JSONObject();
			try {
				ESDocAPI esDoc = new ESDocAPI(fileId);
				if (esDoc.getFile().exists())
					jo.put("d", "1");
				else
					jo.put("d", "");
			} catch (Exception e) {
				jo.put("d", "");
			}

			processJsonO(jo);

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_openfavoritefile DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * get main menus
	 */
	public void cmd_getmainmenus() {
		try {

			DmsMenuManager menuMngr = new DmsMenuManager();

			JSONObject retValJSON = new JSONObject();
			JSONArray mainMenusARRAY = new JSONArray();

			Set<String> allowedMenus = DmsMenuHelper.getRoleMenus();

			Vector<DmsMenu> mainMenus = menuMngr.getMainMenus();

			for (DmsMenu menu : mainMenus) {
				if (!allowedMenus.contains(String.valueOf(menu.getMenu().getMenu().getMenuID()))
						&& !clsStaticData.isAdminAllowed(CurrentESSession.getUserCode()))
					continue;
				JSONObject temp = menu.toJSON(allowedMenus, null);
				temp.put("TITLE", clsStaticData.transKeyWord(temp.getString("TITLE"), CurrentESSession.getPreferedUserLanguage()) ); 
				mainMenusARRAY.put(temp);

			}
			retValJSON.put("MAINMAENUS", mainMenusARRAY);
			processJsonO(retValJSON);

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getmainmenus DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_getsitemenus() {
		try {

			DmsMenuManager menuMngr = new DmsMenuManager();

			JSONObject retValJSON = new JSONObject();
			JSONArray mainMenusARRAY = new JSONArray();

			Set<String> allowedMenus = DmsMenuHelper.getRoleMenus();

			Vector<DmsMenu> siteMenus = menuMngr.getSiteMenus();
			
			

			for (DmsMenu menu : siteMenus) {
				if (!allowedMenus.contains(String.valueOf(menu.getMenu().getMenu().getMenuID())) 
						&& !clsStaticData.isAdminAllowed(CurrentESSession.getUserCode()))
					continue;
				mainMenusARRAY.put(menu.toJSON(allowedMenus, null));

			}
			retValJSON.put("SITEMENUS", mainMenusARRAY);
			processJsonO(retValJSON);

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getmainmenus DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/* mka */
	/* ajd */
	/**
	 * get menus
	 */
	public void cmd_getmenus() {
		try {
			String lang = CurrentESSession.getPreferedUserLanguage();
			ViewList<DmsNodeContentTypeViewObject> contenttypeList = new ViewList<DmsNodeContentTypeViewObject>();
			DmsContentTypeManager manager = new DmsContentTypeManager();
			String typeFrom = "";
			String typeTo = "";
			userCode = params.getSessionValue("usercode");
			String menuType = getParamS("menuType", "context");
			String folderId = getParamS("folderId", "");
			String recordPermissionId = getParamS("recordPermissionId", "");
			if (folderId.isEmpty())
				folderId = getParamS("id", "");
			DmsMenuManager menuMngr = new DmsMenuManager();
			JSONObject retValJSON = new JSONObject();
			JSONArray gridMenusARRAY = new JSONArray();
			JSONArray treeMenusARRAY = new JSONArray();
			JSONArray contextMenusARRAY = new JSONArray();
		     // add menu for attachments tree in workspace
			JSONArray workspaceAttachmentMenusARRAY = new JSONArray();
		     // add menu for attachments toolbar in workspace
			JSONArray workspaceAttachmentToolbarMenusARRAY = new JSONArray();
		     // add menu for properties toolbar in workspace
			JSONArray workspacePropertiesToolbarMenusARRAY = new JSONArray();

			NodePropertiesDBObject nodeProject = new DMSFolderObjects(DMSService.DBName).getNodeProperties(folderId);
			NodePropertiesDBObject parentCabProperties;

			DmsHdsRightManager hdsRight = new DmsHdsRightManager(DMSService.DBName);
			int permissionLevel = 1;
			if(Strings.isNullOrEmpty(recordPermissionId) || "0".equals(recordPermissionId) ) {
				permissionLevel = hdsRight.getNodePermissionLevel(folderId);
			}
			else if("-1".equals(recordPermissionId) ) {
				System.out.println("samir ==== " + clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "deafultPermissionId", "4"));
				permissionLevel = Integer.parseInt(clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "deafultPermissionId", "4"));
			}
			else {
				RoleAPI roleAPI = new RoleAPI(Long.parseLong(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString()));
				String defaultDepName = roleAPI.getRole().getRoleName();
				permissionLevel = new hdsObjectRightExt(DMSService.DBName).getPermissionLevel(folderId, recordPermissionId, defaultDepName, userCode);
			}
			Set<String> allowedMenus = DmsMenuHelper.getMenuAllowedMenuList(permissionLevel);
//			Set<String> allowedMenus = DmsMenuHelper.getMenuAllowedMenuList(hdsRight.getNodePermissionLevel(folderId));

			String userDMSAudit = SqlTool.selectOneString("dPortal", "select count(1) from CSROLE R, CSUSERROLES UR,CSUSER U WHERE R.DKEY = UR.ROLEKEY AND U.DKEY = UR.USERKEY AND U.USERCODE = '"
					+CurrentESSession.getUserCode()+"' AND R.NAME = 'Back_Log_Audit'");
			String menuAddAudit = SqlTool.selectOneString("dPortal", "select dkey from csmenu where name = 'ES-DMS-W-P-T-AddAuditWorkspace'");
			
			if(allowedMenus.contains(menuAddAudit) && "0".equals(userDMSAudit))
				allowedMenus.remove(menuAddAudit);
			
			retValJSON.put("PASTEITEMDISABLED", "true");
			retValJSON.put("NODEDEST005", "");
			retValJSON.put("PASTEFOLDERDISABLED", "true");
			retValJSON.put("NODEDPARENT007", "");
			
			if(!CurrentESSession.getAttributeString("NODEDEST005", "").isEmpty())
			{
				String nodeIdFrom = CurrentESSession.getAttributeString("NODEDEST005", "");
				contenttypeList = manager.getNodeContenTypeSelected(nodeIdFrom);
				if (!contenttypeList.isEmpty()) {
					typeFrom = contenttypeList.get(0).getContenttypeId();
				}
				String nodeIdTo = folderId;
				contenttypeList = manager.getNodeContenTypeSelected(nodeIdTo);
				if (!contenttypeList.isEmpty()) {
					typeTo = contenttypeList.get(0).getContenttypeId();
				}
				
				if(typeFrom.equals(typeTo)){
					//Records action top of grid
					retValJSON.put("PASTEITEMDISABLED", "false");
					retValJSON.put("NODEDEST005", CurrentESSession.getAttributeString("NODEDEST005", ""));
					//Right click tree
					retValJSON.put("PASTEFOLDERDISABLED", "false");
					retValJSON.put("NODEDPARENT007", CurrentESSession.getAttributeString("NODEDPARENT007", ""));
				}
			}
			
//			if(!CurrentESSession.getAttributeString("NODEDEST005", "").isEmpty())
//			{
//				retValJSON.put("PASTEITEMDISABLED", "false");
//				retValJSON.put("NODEDEST005", CurrentESSession.getAttributeString("NODEDEST005", ""));
//			}
//			else
//			{
//				retValJSON.put("PASTEITEMDISABLED", "true");
//			}
			
//			if(!CurrentESSession.getAttributeString("NODEDPARENT007", "").isEmpty())
//			{
//				retValJSON.put("PASTEFOLDERDISABLED", "false");
//				retValJSON.put("NODEDPARENT007", CurrentESSession.getAttributeString("NODEDPARENT007", ""));
//			}
//			else
//			{
//				retValJSON.put("PASTEFOLDERDISABLED", "true");
//			}
			
			if (menuType.equals("contentSearch")) {
				Vector<DmsMenu> gridMenus = menuMngr.getGridMenus(nodeProject.getISADOCUMENT(), "contentSearch");

				for (DmsMenu menu : gridMenus) {
					if (!allowedMenus.contains(String.valueOf(menu.getMenu().getMenu().getMenuID())))
						continue;
					gridMenusARRAY.put(menu.toJSON(allowedMenus, nodeProject.getISADOCUMENT()));

				}
				retValJSON.put("GRID", gridMenusARRAY);
				processJsonO(retValJSON);

				return;
			}

			Vector<DmsMenu> gridMenus = menuMngr.getGridMenus(nodeProject.getISADOCUMENT(), null);

			for (DmsMenu menu : gridMenus) {
				if (!allowedMenus.contains(String.valueOf(menu.getMenu().getMenu().getMenuID())))
					continue;
				gridMenusARRAY.put(menu.toJSON(allowedMenus, nodeProject.getISADOCUMENT()));

			}
			retValJSON.put("GRID", gridMenusARRAY);
			Vector<DmsMenu> treeMenus = menuMngr.getTreeMenus(nodeProject.getISADOCUMENT(), nodeProject.getNODETYPE());

			for (DmsMenu menu : treeMenus) {
				if (!allowedMenus.contains(String.valueOf(menu.getMenu().getMenu().getMenuID())))
					continue;
				treeMenusARRAY.put(menu.toJSON(allowedMenus, nodeProject.getISADOCUMENT()));

			}
			retValJSON.put("TREE", treeMenusARRAY);

		     // add menu for attachments tree in workspace
			Vector<DmsMenu> workspaceAttachmentMenus = menuMngr.getWorkspaceAttachmentMenus();
			for (DmsMenu menu : workspaceAttachmentMenus) {
				if (!allowedMenus.contains(String.valueOf(menu.getMenu().getMenu().getMenuID())))
					continue;
				workspaceAttachmentMenusARRAY.put(menu.toJSON(allowedMenus, nodeProject.getISADOCUMENT()));

			}
			retValJSON.put("WORKSPACE_ATTACHMENT", workspaceAttachmentMenusARRAY);
			
		     // add menu for attachments toolbar in workspace
			Vector<DmsMenu> workspaceAttachmentToolbarMenus = menuMngr.getWorkspaceAttachmentToolbarMenus();
			for (DmsMenu menu : workspaceAttachmentToolbarMenus) {
				if (!allowedMenus.contains(String.valueOf(menu.getMenu().getMenu().getMenuID())))
					continue;
				workspaceAttachmentToolbarMenusARRAY.put(menu.toJSON(allowedMenus, nodeProject.getISADOCUMENT()));

			}
			retValJSON.put("WORKSPACE_ATTACHMENT_TOOLBAR", workspaceAttachmentToolbarMenusARRAY);

		     // add menu for properties toolbar in workspace
			Vector<DmsMenu> workspacePropertiesToolbarMenus = menuMngr.getWorkspacePropertiesToolbarMenus();
			for (DmsMenu menu : workspacePropertiesToolbarMenus) {
				if (!allowedMenus.contains(String.valueOf(menu.getMenu().getMenu().getMenuID())))
					continue;
				workspacePropertiesToolbarMenusARRAY.put(menu.toJSON(allowedMenus, nodeProject.getISADOCUMENT()));

			}
			retValJSON.put("WORKSPACE_PROPETIES_TOOLBAR", workspacePropertiesToolbarMenusARRAY);

			JSONObject singleContextMenu;
			// for (String menuId :
			// DmsStaticData.getInstance().getDmsMenusMapNAME().get("ES-DMS-G-DocumentActions").getChildren())
			for (DmsMenu dmsMenu : menuMngr.getContextMenus(nodeProject.getISADOCUMENT())) {
				/*
				 * DmsMenu dmsMenu =
				 * DmsStaticData.getInstance().getDmsMenusMapID().get(menuId);
				 */
				singleContextMenu = new JSONObject();
//				allowedMenus.contains("40045")
				if (!allowedMenus.contains(String.valueOf(dmsMenu.getMenu().getMenu().getMenuID())))
					continue;

				if (dmsMenu.getMenu().getMenu().getMenuParentMenu() != null)
					continue;
				if (("VERSIONING").equals(dmsMenu.getMenu().getMenu().getMenuAction())) {
					String versioning = "";
					if (nodeProject.getNODETYPE().equals(NodePropertiesDBObject.NODE_TYPE.CABINET))
						versioning = nodeProject.getVERSIONING();
					else {
						parentCabProperties = new NodePropertiesDBObject(nodeProject.getPARENT_CAB_PROP());
						versioning = parentCabProperties.getVERSIONING();
					}

					if (versioning.equals(ESDocParams.REVISION_TYPE_REPLACE)) {
						continue;
					}
				}
				if (dmsMenu.getMenu().getMenu().getMenuJsBloc() != null) {
					singleContextMenu.put("Order", dmsMenu.getMenu().getMenu().getMenuRank());
					if (dmsMenu.getMenu().getMenu().getMenuJsBloc().contains("();"))
						singleContextMenu.put("cmd", dmsMenu.getMenu().getMenu().getMenuJsBloc().replace("();", ""));
					else
						singleContextMenu.put("cmd", dmsMenu.getMenu().getMenu().getMenuJsBloc());
				}
				singleContextMenu.put("title",
						clsStaticData.transKeyWord(dmsMenu.getMenu().getMenu().getMenuTitle(), lang));

				singleContextMenu.put("uiIcon", dmsMenu.getMenu().getMenu().getMenuIcon());
				singleContextMenu.put("Target", dmsMenu.getMenu().getMenu().getMenuTarget());
				
				if("icon_showDiff.png".equals(dmsMenu.getMenu().getMenu().getMenuIcon())){
					System.out.println(dmsMenu.getMenu().getMenu().getMenuID());
				}
				
				if (dmsMenu.getChildren().size() > 0)
					singleContextMenu.put("children",
							menuMngr.getSubMenu(dmsMenu.getChildren(), allowedMenus, nodeProject));
				contextMenusARRAY.put(singleContextMenu);

			}
			retValJSON.put("CONTEXT", contextMenusARRAY);

			processJsonO(retValJSON);
			System.out.println(retValJSON.toString());
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getmenus DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * alert Me
	 */
	public void cmd_nodetype() {
		try {
			String nodeId = getParamS("node", "");
			// JSONObject retJsonObj = new JSONObject();

			DMSFolderObjects dmsFolderObject = new DMSFolderObjects(dPortalDBName);

			processJsonO(dmsFolderObject.getNodeProps(nodeId));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_nodetype DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * get page url send mail email
	 */
	public void cmd_getpageurl() {
		try {
			String folderId = getParamS("folderId", "");
			String itemIds = getParamS("itemIds", "");
			String filerefs = getParamS("fileRefs", "");
			String[] urls;
			// folderId;.

			JSONObject retVal = new JSONObject().put("d", "attachments");
			String url = StringUtils.EMPTY;

			if (!StringUtils.isEmpty(itemIds)) {
				String[] items = MiscTool.stringToTabString(itemIds, ",");

				if (items[0].contains(DMSGetData.recordSeparator)) {
					if (!filerefs.isEmpty()) {
						urls = MiscTool.stringToTabString(filerefs, ",");

						for (int i = 0; i < urls.length; i++) {
							if (i != 0 && i != urls.length) {
								url += "<br/>";
							}

							url += clsStaticData.getESContext() + "/" + DmsQueries.AIS_MANAGER_URL_PREFIX + urls[i];
						}

					} else {

						url += clsStaticData.getESContext() + "/" + "DMSC?folder=" + folderId;
					}
				} else {
					for (int i = 0; i < items.length; i++) {
						if (i != 0 && i != items.length) {
							url += "<br/>";
						}
						url += clsStaticData.getESContext() + "/" + "DMSC?folder=" + folderId;

					}

				}
				retVal.put("url", url);
				processJsonO(retVal);
				return;
			}
			if (!StringUtils.isEmpty(folderId)) {
				retVal.put("url", clsStaticData.getESContext() + "/" + "DMSC?folder=" + folderId);
				processJsonO(retVal);

			}
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getpageurl DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}
	
	/**
	 * manage attachment type permission
	 */
	public void cmd_nodeprofilepermissionlist() {
		try {
			String attachmentType = getParamS("attachmentType", "");
			processJsonO(new AttachmentTypeDbo().getNodeProfilePermissionList(attachmentType));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_rolepermissionlist DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * manage menu permission
	 */
	public void cmd_rolepermissionlist() {
		try {
			processJsonO(new DMSPermissions().getRolePermissionList());
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_rolepermissionlist DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * manage menu permission check
	 */
	public void cmd_rolemenulist() {
		try {
			long roleId = getParamL("roleId", -99);

			processJsonO(new DMSPermissions().getMenuPermissionList(roleId));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_rolemenulist DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * get datatable user permission list unused
	 */
	public void cmd_userdefinitionlist() {
		try {
			processJsonO(new DMSPermissions().getPermissionList());

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_userdefinitionlist DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * save edit insert permission
	 */
	public void cmd_loadeditpermission() {
		try {
			String userChosen = getParamS("userLoginName", "");
			String folderId = getParamS("folderId", "");
			long listId = getParamL("listId", -99);
			


				Boolean noFiltering = getParamB("checkAll", false);
				if (!String.valueOf(listId).equalsIgnoreCase("") && listId != -99)
					processJsonO(new DMSPermissions().loadEditPermission(userChosen, listId));
				else
					processJsonO(new DMSPermissions().loadEditPermission(userChosen, new Long(folderId).longValue()));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_loadeditpermission DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}	
	
	/**
	 * save edit insert permission
	 */
	public void cmd_saveeditpermission() {
		try {
			String userChosen = getParamS("userLoginName", "");
			String folderId = getParamS("folderId", "");
			String permissionLevelId = getParamS("permissionLevelId", "");
			long listId = getParamL("listId", -99);
			String permType = getParamS("permType", "");
			String hdsItemId = getParamS("itemId", "");
			
			

			if ("item".equals(permType)) {
				processJsonO(
						new DMSPermissions().editObjectPermission(userChosen, permissionLevelId, hdsItemId, params));
			} else {
				Boolean noFiltering = getParamB("checkAll", false);
				if (!String.valueOf(listId).equalsIgnoreCase("") && listId != -99)
					processJsonO(new DMSPermissions().editPermission(userChosen, permissionLevelId, listId, params, noFiltering));
				else
					processJsonO(new DMSPermissions().editPermission(userChosen, permissionLevelId,Long.valueOf(folderId), params, noFiltering));

			}
			processJsonO(new JSONObject().put("d", "1"));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_saveeditpermission DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * invite user permission
	 */
	public void cmd_inviteuser() {
		try 
		{
			String userChosen = getParamS("userChosen", "");
			long listId = getParamL("listId", -99);
			String folderId = getParamS("folderId", "");
			String permissionLevel = getParamS("permissionLevel", "");
			String hdsDataLstKey = getParamS("hdsDataLstKey", "");
			if (!StringUtils.isEmpty(hdsDataLstKey)) {
				String[] invitedInfo = userChosen.split("_%%_");
				if (invitedInfo[0].equalsIgnoreCase("ROLE")) {
//					new DmsHdsRightManager(DMSService.DBName).inviteUserToObject(hdsDataLstKey,
//							hdsTools.ActorRight.lActorRole, invitedInfo[1], permissionLevel);
					new DmsHdsRightManager(DMSService.DBName).inviteUserToObject(hdsDataLstKey,hdsTools.ActorRight.lActorRole, invitedInfo[1], permissionLevel, folderId);
				} else {
					new DmsHdsRightManager(DMSService.DBName).inviteUserToObject(hdsDataLstKey,hdsTools.ActorRight.lActorUser, invitedInfo[1], permissionLevel,folderId);
				}
			} else {
				boolean noFiltering = getParamB("checkAll", false);
				if (!StringUtils.isEmpty(String.valueOf(listId)) || !StringUtils.isEmpty(folderId)) {
					if (!String.valueOf(listId).equalsIgnoreCase("") && listId != -99)
						processJsonO(new DMSPermissions().inviteUser(userChosen, permissionLevel, listId, params,noFiltering));
					else
						processJsonO(new DMSPermissions().inviteUser(userChosen, permissionLevel,Long.valueOf(folderId), params, noFiltering));
//				CheckAllCategoriesDbObject checkAllCategoriesDbObject = new CheckAllCategoriesDbObject();
				} else {
					throw new DMSException(DMS_ERROR.ERROR, DMSException.CreateErrorMessage("NO REQUEST DATA"));
				}
			}
			processJsonO(new JSONObject());
		}
		catch (DMSException dmsExp) {
			processDMSError(dmsExp);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_inviteuser DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * user permission folder delete user
	 */
	public void cmd_deleteuserfromfolderpermission()

	{
		try {
			MultiValue<Object> usersLoginName = params.getParamMultiValue("usersLoginName[]");
			long listId = getParamL("listId", -99);
			String folderId = getParamS("folderId", "");
			String itemObjId = getParamS("itemObjId", "");
			String hdsDataLstKey = getParamS("hdsDataLstKey", "");
			String permType = getParamS("permType", "");
			if (permType.equalsIgnoreCase("item")) {
				if (new DMSPermissions().deleteUserFromObjectPerm(usersLoginName, Long.valueOf(folderId), hdsDataLstKey,
						itemObjId)) {
					processJsonO(new JSONObject().put("d", "1"));
				}
			} else {
				if (!String.valueOf(listId).equalsIgnoreCase("") && listId != -99)
					processJsonO(new DMSPermissions().deleteUserFromFolderPerm(usersLoginName, listId));
				else
					processJsonO(new DMSPermissions().deleteUserFromFolderPerm(usersLoginName, Long.valueOf(folderId)));
			}

			processJsonO(new JSONObject());

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_deleteuserfromfolderpermission DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// ------------------------------------------- Management Email
	/**
	 * get attachment send mail
	 */
	public void cmd_getattachmentnamesandtypes() {
		DmsRecordManager dmsRecMngr = null;
		Map<String, Vector<String>> map = new HashMap<String, Vector<String>>();

		try {
			JSONArray atachments = null;
			JSONArray atachmentTypes = null;
			JSONObject retVal = null;
			JSONObject atachmentType = null;
			String itemIds = getParamS("itemIds", "");
			String nodeId = getParamS("nodeId", "");
			atachments = new JSONArray();
			atachmentTypes = new JSONArray();
			retVal = new JSONObject();
			map = new HashMap<String, Vector<String>>();
			
			String attachTypeQuery = "select tn.ATT_TYPE_ID, at.TYPE_AR, at.TYPE_EN, at.DESCRIPTION from DMS_ATTACHMENT_TYPE_NODE tn, DMS_ATTACHMENT_TYPE at "
						 + " where tn.ATT_TYPE_ID = at.DKEY and NODE_ID = " + nodeId;
			
			map = SqlTool.selectToMapOfVectors("DMS", attachTypeQuery, map);
			for(Entry<String , Vector<String> > object : map.entrySet())
			{
				atachmentType = new JSONObject();
				atachmentType.put("attachTypeId",object.getValue().get(0));
				atachmentType.put("attachTypeAr",object.getValue().get(1));
				atachmentType.put("attachTypeEn",object.getValue().get(2));
				atachmentTypes.put(atachmentType);
			}
				
				
			if(itemIds.trim().length()>0) {
				String[] items = itemIds.split(",");
				
				for (String anitem : items) {
					
					dmsRecMngr = new DmsRecordManager();
					
					for (ESDocAPI esDoc : dmsRecMngr.getRecordDocs(hdsTools.T_HDSDATALST.TableName, anitem, null)) {
						atachments.put(esDoc.getLatestRevision().getDocName());
					}
				}
			}

			retVal.put("atachments", atachments);
			retVal.put("atachmentTypes", atachmentTypes);
			processJsonO(retVal);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getattachmentnames DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * send mail email
	 */
	public void cmd_sendmail() {
		DmsRecordManager dmsRecMngr = null;
		try {
			String itm = getParamS("itemIds", "");
			String itemType = getParamS("itemType", "");
			ArrayList<ESDocAPI> uriArray = new ArrayList<ESDocAPI>();
			String folderId = getParamS("folderId", "");

			if (!itm.isEmpty() && !"2".equalsIgnoreCase(itemType)) {
				String[] items = itm.split(",");

				for (String item : items) {
					dmsRecMngr = new DmsRecordManager();

					for (ESDocAPI esDoc : dmsRecMngr.getRecordDocs(hdsTools.T_HDSDATALST.TableName, item, null)) {
						uriArray.add(esDoc);
					}
				}
			}
			
			//TODO
			String from = StringUtils.EMPTY;
			String to = getParamS("to", "");
			String cc = getParamS("cc", "");
			String subject = getParamS("subject", "");
			String body = getParamS("body", "");
			boolean zippedAttachments = getParamB("zippedAttachments", false);

			DMSMail ctsMail = new DMSMail(from, to, cc, subject, body, uriArray, zippedAttachments);
			ctsMail.send();
			processJsonO(new JSONObject().put("d", "1"));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_sendmail DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e), e.getMessage());
		}

	}

	@Override
	protected Element buildDefaultRootElement() {
		
		return new Element("DMSC");
	}

	@Override
	protected String getFMRoot() {
		return "DMSDOM";
	}

	public void cmd_menuexport() {
		MenuExport export = new MenuExport();
		try {
			export.exportMenu();
		} catch (IOException e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_menuexport DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * scan multi
	 */
	public void cmd_scanmultidocument() {
		try {
			userCode = params.getSessionValue("usercode");
			File f = new File(ESServlet.getUploadedFilePath(params, ""));
			String fromSeparator = getParamS("fromSeparator", "");
			String cacheGuid = getParamS("cacheGuid", "");

			processJsonO(new DMSScanGetImages().scanMultiDocument(f, fromSeparator, cacheGuid, userCode, params));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_scanmultidocument DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * scan image get
	 */
	public void cmd_getimagesfromdirectory() {
		try {
			String path = getParamS("path", "");
			String fromSeparator = getParamS("fromSeparator", "");
			String fromMultiple = getParamS("frommultiple", "");
			if (fromMultiple.equalsIgnoreCase("1")) {
				path = params.getSessionValue(CurrentESSession.getUserCode());
			}
			// processString("path");
			processJsonO(new JSONObject().put("d", new DMSScanGetImages().getImages(path, fromSeparator)));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getimagesfromdirectory DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * delete scan image single
	 */
	public void cmd_deletesinglescanimage() {
		try {
			MultiValue<Object> itm = params.getParamMultiValue("imageIds[]");
			System.out.println(itm);
			String path = itm.get(0).toString().substring(0, itm.get(0).toString().lastIndexOf("/"));
			for (int i = 0; i < itm.size(); i++) {
				String recI = String.valueOf(itm.get(i));
				File f = new File(recI);
				f.delete();
			}
			String retVal = "success";

			File dir = new File(path);
			if (dir.listFiles(DMSScanGetImages.IMAGE_FILTER).length == 0)
				retVal = "emptyfolder";

			processJsonO(new JSONObject().put("d", retVal));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_deletesinglescanimage DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * save scan image pdf
	 */
	public void cmd_savescannedimagestopdf() {
		try {
			MultiValue<Object> itm = params.getParamMultiValue("imageIds[]");
			long listId = getParamL("listId", -99);
			String fileName = getParamS("fileName", "-99");
			String path = itm.get(0).toString().substring(0, itm.get(0).toString().lastIndexOf("/"));
			String parentPath = path.substring(0, path.lastIndexOf("/"));
			String userCode = params.getSessionValue("usercode");
			String fromMultiple = getParamS("fromMultiple", "-99");

			List<File> fileList = new ArrayList<>();
			for (int i = 0; i < itm.size(); i++) {
				String recI = String.valueOf(itm.get(i));
				File f = new File(clsStaticData.getContextPath() + "/" + recI);
				fileList.add(f);
			}

			processJsonO(new DMSScanGetImages().SaveToPDF(fileList, parentPath, fileName, listId, userCode, path,
					fromMultiple));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savescannedimagestopdf DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * Skip scan
	 */
	public void cmd_skipscan() {
		try {
			MultiValue<Object> itm = params.getParamMultiValue("imageIds[]");
			String cacheGuid = getParamS("cacheGuid", "");
			String pathFolder = getParamS("pathFolder", "");

			processJsonO(new DMSScanGetImages().skipScan(cacheGuid, itm, pathFolder));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_skipscan DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	public void cmd_uploadimages() {
		try {
			String cacheGuid = getParamS("cacheGuid", "");

			new DMSScanGetImages().uploadImages(cacheGuid, params);

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_uploadimages DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * save query
	 */
	public void cmd_savequery() {
		try {
			String retVal = "success";
			String QUERY = getParamS("QUERY", "");
			String NODE_ID = getParamS("NODE_ID", "");
			String CONTENT_TYPE_ID = getParamS("CONTENT_TYPE_ID", "-99");
			String QUERY_NAME = getParamS("QUERY_NAME", "");
			String QUERY_DESC = getParamS("QUERY_DESC", "");
			String INCLUDE_SUB = getParamS("INCLUDE_SUB", "");
			String TABLENAME = getParamS("TABLENAME", "");

			new DmsSearchManager().saveAdvSearchQuery(
					java.net.URLDecoder.decode(QUERY, StandardCharsets.UTF_8.toString()), NODE_ID, CONTENT_TYPE_ID,
					QUERY_NAME, QUERY_DESC, INCLUDE_SUB, TABLENAME);
			processJsonO(new JSONObject().put("d", retVal));
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savequery DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * delete saved queries
	 */
	public void cmd_deletesavedquery() {
		List<String> requestArray = null;
		JSONArray requestObj = null;
		try {
			String queryIds = getParamS("queryIds", "");

			requestObj = new JSONArray(queryIds);
			requestArray = new ArrayList<String>();

			for (int i = 0; i < requestObj.length(); i++) {
				requestArray.add(requestObj.getString(i));
			}
			new DmsSearchManager().deleteAdvQueries(requestArray);
			processJsonO(new JSONObject());

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_deletesavedquery DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * audit trail configuration
	 */
	public void cmd_objconfig() {
		try {
			String OBJID = getParamS("OBJID", "");
			processJsonO(new JSONObject().put("d", new DMSBamLogs().checkOBJConfig(OBJID)));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_objconfig DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * save audit trail configuration
	 */
	public void cmd_saveatconfig() {
		try {
			String OBJID = getParamS("OBJID", "");
			String tblName = getParamS("tblName", "");
			String SaveType = getParamS("SaveType", "");
			if (SaveType.equalsIgnoreCase("fullon")) {
				new DMSBamLogs().initActionsStatus(OBJID, tblName, "true");
			} else if (SaveType.equalsIgnoreCase("fulloff")) {
				new DMSBamLogs().initActionsStatus(OBJID, tblName, "false");
			} else {
				String data = getParamS("data", "");
				JSONArray config = new JSONArray(data);
				for (int i = 0; i < config.length(); i++) {
					new DMSBamLogs().saveActionStatus(config.getJSONObject(i).getString("action"), OBJID, tblName,
							config.getJSONObject(i).getString("status"));
				}
			}

			processJsonO(new JSONObject());
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_saveatconfig DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * get tracking history
	 */
	public void cmd_gettrackinghistory() {
		try {
			String routeId = getParamS("routeId", "");
			JSONObject obj = new DMSTracker().getJsonData(routeId);
			// id: \u002750\u0027, name: \u0027True~Mohammad
			// ABBOUD~i:0#.w|everteam-mea\\mha~For
			// Approval~18/08/2016~~8/31/2016
			// 12:00:00 AM~colorToUser~icon-routed\u0027,
			// data:[],children:[]}
			// obj = new JSONObject().put("id", "\u002750\u0027").put("name",
			// "\u0027True~Mohammad ABBOUD~i:0#.w|everteam-mea\\mha~For
			// Approval~18/08/2016~~8/31/2016 12:00:00
			// AM~colorToUser~icon-routed\u0027").put("data",
			// new JSONArray()).put("children", new JSONArray());

			processJsonO(obj);

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_gettrackinghistory DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * close route
	 */
	public void cmd_closeroute() {
		try {
			userCode = CurrentESSession.getUserCode();
			String routeId = getParamS("routeId", "");
			String comment = getParamS("comment", "");
			if (new DMSRouteManager().closeRoute(routeId, comment, params, userCode))
				processJsonO(new JSONObject().put("d", "1"));
			processJsonO(new JSONObject().put("d", "0"));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_closeroute DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * reply route
	 */
	public void cmd_replyroute() {
		try {
			userCode = CurrentESSession.getUserCode();
			String routeId = getParamS("routeId", "");
			String purposeId = getParamS("purpose", "");
			String purposeText = getParamS("purposeText", "");
			String comment = getParamS("comment", "");

			if (new DMSRouteManager().replyRoute(routeId, purposeId, purposeText, comment, params, userCode))
				processJsonO(new JSONObject().put("d", "1"));
			processJsonO(new JSONObject().put("d", "0"));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_replyroute DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * Route tracking
	 */
	public void cmd_getroutedata() {
		try {
			userCode = CurrentESSession.getUserCode();
			String routeId = getParamS("RouteId", "");
			processJsonO(new JSONObject().put("d", new DMSRouteManager().getRouteData(routeId, params, userCode)));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getroutedata DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * expand comment route
	 */
	public void cmd_getroutes() {
		try {
			userCode = CurrentESSession.getUserCode();
			String routeBox = getParamS("Route", "");
			String routeChoice = getParamS("routeChoice", "");
			// processJsonO(new JSONObject().put("d", new
			// DMSGetData().getRoutes(routeBox,routeChoice, userCode)));
			processJsonO(new DMSRouteManager().getDynamicRoutes(routeBox, routeChoice, userCode, params));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getroutes DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * route datatable
	 */
	public void cmd_get_route_datatable() {
		try {

			String routeBox = getParamS("Route", "");
			String routeChoice = getParamS("routeChoice", "");

			userCode = CurrentESSession.getUserCode();

			DmsGetDataManager dmsGetDataManager = new DmsGetDataManager();
			String orderColumnData = DataTablesParam.getOrderColumnData(params, 0);

			Map<String, String> orderMap = new HashMap<String, String>();
//			if (DataTablesParam.getOrderColumnData(params, 0).contains("^")) {
//				orderMap.put(orderColumnData.replace("^", "."), DataTablesParam.getOrderDir(params, 0));
//
//			} else {
//				orderMap.put(orderColumnData, DataTablesParam.getOrderDir(params, 0));
//			}
			processJsonO(dmsGetDataManager.getRecodsDataTableRoute(routeChoice, routeBox, userCode, orderMap));
		} 
		catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			processDMSError(new DMSException(DMS_ERROR.VERSION_HISTORY_DATATABLE_ERROR, e));
		}
		/*
		 * 
		 * Object currtotalNumberOfRecords =
		 * xmlJson.getJSONObject(strTableName).get(RECORD_COUNT).toString();
		 * Object totalNumberOfRecords =
		 * Integer.valueOf(currtotalNumberOfRecords);
		 * 
		 * Object nbRecords = Integer.valueOf(xmlJson.getJSONObject(strTableName
		 * ).get("NumberOfRecords").toString());
		 */
	}

	/* mka */
	/**
	 * copy document
	 */
	public void cmd_copydocument() {
		JSONArray itmesJsonArray = null;
		List<String> itmesList = null;
		DBUtil dbUtil = null;
		hdsNodeRightExt nodeRight = null;
		String nodeId;
		try {
			dbUtil = new DBUtil(DMSService.DBName);
			nodeRight = new hdsNodeRightExt(dbUtil, null);
			nodeId = getParamS("nodeId", "");

			if (!nodeRight.getArrayRights(nodeId, false)[hdsNodeRight.infoRightsNode._cstNumLinkObject]) {
				throw new DMSException(DMS_ERROR.PERMISSON_ERROR, DMSException.CreateErrorMessage("NoRights"));
			} else {
				NodePropertiesDBObject nodeProject = new DMSFolderObjects(DMSService.DBName).getNodeProperties(nodeId);

				if (nodeProject.getISADOCUMENT().equals("1")) {
					CurrentESSession.setAttribute(DmsSessionVariables.CONTENT_TYPE,
							DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT);
				} else {
					CurrentESSession.setAttribute(DmsSessionVariables.CONTENT_TYPE,
							DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD);
				}

				itmesJsonArray = new JSONArray(getParamS("filesIds", ""));
				itmesList = new ArrayList<String>();

				for (int i = 0; i < itmesJsonArray.length(); i++) {
					itmesList.add(itmesJsonArray.getString(i));
				}

				if (new DmsDocumentManagerExt().copyDocumentAction(Long.valueOf(nodeId), itmesList)) {
					processJsonO(new JSONObject("{'d':'1'}"));
				} else {
					clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_copydocument DMSConnector Actions");
					processDMSError(new DMSException(DMS_ERROR.COPY_ERROR));
				}
			}
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_copydocument DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.COPY_ERROR, e));
		} finally {
			nodeRight.close();
			if(dbUtil != null)
			{
				dbUtil.close();
			}
		}
	}

	/* mka */
	/**
	 * copy folder
	 */
	public void cmd_copyfolder() {
		DBUtil dbUtil = null;
		int notCopy = 0;
		try {
			dbUtil = new DBUtil(DMSService.DBName);
			JSONObject folderJson = new JSONObject(getParamS("folderData", ""));
			JSONArray itmesJsonArray = new JSONArray().put(folderJson);

			notCopy = new DMSFolderObjects(dPortalDBName).copyFolderAction(itmesJsonArray);

			if (notCopy == 0) {
				processJsonO(new JSONObject("{'d':'1'}"));
			} else {
				JSONObject jo = new JSONObject();
				jo.put("d", "1");
				jo.put("notCopy", notCopy);
				processJsonO(jo);
			}

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_copydocument DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.CUT_ERROR, e));
		} finally {
			DBUtil.close(dbUtil);
		}

	}

	/* mka */
	/**
	 * Cut document
	 */
	public void cmd_cutdocument() {
		DBObject dbObject = null;
		hdsObjectRight obiectRight = null;
		String objectId, prfCode;
		int notCut = 0;
		JSONObject jo = null;
		String nodeId = getParamS("nodeId", "");
		try {
			jo = new JSONObject();
			obiectRight = new hdsObjectRight(DMSService.DBName);

			JSONArray itmesJsonArray = new JSONArray(getParamS("filesIds", ""));
			NodePropertiesDBObject nodeProject = new DMSFolderObjects(DMSService.DBName).getNodeProperties(nodeId);

			if (nodeProject.getISADOCUMENT().equals("1")) {
				CurrentESSession.setAttribute(DmsSessionVariables.CONTENT_TYPE,
						DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT);
			} else {
				CurrentESSession.setAttribute(DmsSessionVariables.CONTENT_TYPE,
						DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD);
			}
			List<String> itmesList = new ArrayList<String>();
			for (int i = 0; i < itmesJsonArray.length(); i++) {
				objectId = itmesJsonArray.getString(i);
				dbObject = new DMSObject(hdsTools.T_HDSDATALST.TableName, objectId);
				prfCode = dbObject.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME).toString();
				if (!obiectRight.getArrayRights(DMSService.DBName, prfCode, itmesJsonArray.getString(i),
						false)[hdsObjectRight.infoRightsObject._cstNumMove])

				{
					notCut++;
				}
				itmesList.add(itmesJsonArray.getString(i));
			}
			if (new DmsDocumentManagerExt().cutDocumentAction(Long.valueOf(nodeId), itmesList)) {
				if (notCut == 0) {
					processJsonO(new JSONObject("{'d':'1'}"));
				} else {
					jo.put("d", "1");
					jo.put("notCut", notCut);
					processJsonO(jo);

				}
			} else {
				clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_copydocument DMSConnector Actions");
				processDMSError(new DMSException(DMS_ERROR.CUT_ERROR));
			}

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_copydocument DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.CUT_ERROR, e));
		}

	}

	/* mka */
	/**
	 * cut folder
	 */
	public void cmd_cutfolder() {
		// String folderParent;
		JSONArray itmesJsonArray = null;

		DBUtil dbUtil = null;

		int notCut = 0;
		try {
			dbUtil = new DBUtil(DMSService.DBName);

			// folderParent = getParamS("folderParent" , "");
			JSONObject folderJson = new JSONObject(getParamS("folderData", ""));
			itmesJsonArray = new JSONArray().put(folderJson);

			notCut = new DMSFolderObjects(dPortalDBName).cutFolderAction(itmesJsonArray);

			if (notCut == 0) {
				processJsonO(new JSONObject("{'d':'1'}"));
			} else {
				JSONObject jo = new JSONObject();
				jo.put("d", "1");
				jo.put("notCut", notCut);
				processJsonO(jo);
			}

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_copydocument DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.CUT_ERROR, e));
		} finally {
			DBUtil.close(dbUtil);
		}
	}

	/**
	 * empty clipboard
	 */
	public void cmd_emptyclipboard() {

		try {

			JSONObject jo = new JSONObject();
			CurrentESSession.setAttribute("itemId", null);

			CurrentESSession.setAttribute(DmsSessionVariables.ITEMID_NAME, null);
			CurrentESSession.setAttribute(DmsSessionVariables.ACTION_COPY, null);
			CurrentESSession.setAttribute(DmsSessionVariables.ACTION_CUT, null);
			CurrentESSession.setAttribute(DmsSessionVariables.ACTION_DELETE, null);
			CurrentESSession.setAttribute(DmsSessionVariables.DOCUMENT_ACTION_TYPE, null);
			CurrentESSession.setAttribute(DmsSessionVariables.DOCUMENT_TYPR_VALUE, null);
			CurrentESSession.setAttribute(DmsSessionVariables.FOLDER_TYPE, null);
			CurrentESSession.setAttribute(DmsSessionVariables.FOLDER_TYPE_VALUE, null);
			CurrentESSession.setAttribute(DmsSessionVariables.NODEDEST, null);
			CurrentESSession.setAttribute(DmsSessionVariables.NODEDPARENT, null);
			CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_COMMENT, null);
			CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_FILE_PATH, null);
			CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_NV_CHECK, null);

			jo.put("d", "1");
			AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.emptyclipboard.toString(), null, null);
			processJsonO(jo);
			/*
			 * } catch (Exception e) { e.printStackTrace(); }
			 */

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_emptyclipboard DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/* mka */
	/**
	 * paste action
	 */
	@SuppressWarnings("unchecked")
	public void cmd_pasteactions() {
		List<String> itemId = null;
		try {
			itemId = new ArrayList<>();
			boolean isAttachment = false;
			String folderId = getParamS("folderId", "");
			String emptyClipboard = getParamS("emptyClipboard", "");
			String typePasteAction = getParamS("action", "");
			String ACTION_TYPE = CurrentESSession.getAttribute(DmsSessionVariables.DOCUMENT_ACTION_TYPE).toString();
			Object itm = CurrentESSession.getAttribute(DmsSessionVariables.ITEMID_NAME);
			itemId = (List<String>) itm;// [100,290,...] list

			if (itemId.size() > 0) {
				processJsonO(new DMSFolderObjects(dPortalDBName).pasteAction(folderId, itemId, ACTION_TYPE,
						typePasteAction, emptyClipboard, isAttachment));
			}

		} catch (DMSException dmsException) {
			processDMSError(dmsException);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_pasteactions DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * manage menu permission
	 */
	public void cmd_savemenuitempermission() {
		try {
			String roleId = getParamS("roleId", "");
			MultiValue<Object> itm = params.getParamMultiValue("itemIds[]");
			MultiValue<Object> itmToRmv = params.getParamMultiValue("itemToRemove[]");
			String location = getParamS("location", "");

			System.out.println("the params are: " + roleId + "--" + itm + "--" + itmToRmv + "--" + location);

			processJsonO(new DMSPermissions().saveItemPermissions(roleId, itm, itmToRmv));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savemenuitempermission DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}
	// delete
	/*
	 * public void cmd_test() { try { DMSMail mailer = null; UserAPI userApi =
	 * null; Calendar calendar = Calendar.getInstance(); calendar.setTime(new
	 * Date()); List<String> usersToSendMailFor =
	 * AlertMeDbObject.getUsersToAlert(AlertMe.Frequency.Daily ,
	 * calendar.get(Calendar.HOUR_OF_DAY) , calendar.get(Calendar.DAY_OF_WEEK));
	 * for (String user : usersToSendMailFor) {
	 * 
	 * List<AlertMe> alertForFolders = AlertMeDbObject.getFoldersToAlert(user ,
	 * AlertMe.Frequency.Daily , calendar.get(Calendar.HOUR_OF_DAY) ,
	 * calendar.get(Calendar.DAY_OF_WEEK)); List<FolderModifications>
	 * modifications = null; userApi = new UserAPI(user); for (AlertMe UserAlert
	 * : alertForFolders) { modifications =
	 * FolderModificationDbObject.GetModifications(UserAlert); if
	 * (modifications.size() > 0) { mailer = new DMSMail(DMSMail.getMailServer()
	 * , userApi.getUser().getUserEMail() , "" ,
	 * AlertMe.getMailSubject(UserAlert) , AlertMe.getMailBody(UserAlert ,
	 * modifications) , null); if (mailer.send()) {
	 * FolderModificationDbObject.markSent(modifications , user); } }
	 * 
	 * } } } catch (Exception e) { clsStaticData.tra.
	 * error("TRANSLATED :ERROR IN cmd_test DMSConnector Actions");
	 * processDMSError(new DMSException(DMS_ERROR.ERROR , e)); }
	 * 
	 * }
	 */

	// delete
	/*
	 * public void cmd_getallcontentypes() {
	 * 
	 * JSONArray allContentTypesJA = null; DmsContentTypeManager CTM = null; try
	 * { allContentTypesJA = new JSONArray(); CTM = new DmsContentTypeManager();
	 * 
	 * for (DmsContentTypeObject contentObject :
	 * CTM.getAllAvailableContentTypes()) {
	 * allContentTypesJA.put(contentObject.getJson()); }
	 * processJsonA(allContentTypesJA);
	 * 
	 * } catch (Exception e) { clsStaticData.tra.
	 * error("TRANSLATED :ERROR IN cmd_getallcontentypes DMSConnector Actions");
	 * processDMSError(new DMSException(DMS_ERROR.ERROR , e)); }
	 * 
	 * }
	 */
	// delete
	/*
	 * public void cmd_getnodecontentypeselected() {
	 * 
	 * String NODEID = getParamS("NODEID" , "");
	 * 
	 * JSONArray allNodeContentTypesJA = null; DmsContentTypeManager CTM = null;
	 * try { allNodeContentTypesJA = new JSONArray(); CTM = new
	 * DmsContentTypeManager();
	 * 
	 * for (DmsNodeContentTypeViewObject contentObject :
	 * CTM.getNodeContenTypeSelected(NODEID)) {
	 * allNodeContentTypesJA.put(contentObject.getJson()); }
	 * processJsonA(allNodeContentTypesJA);
	 * 
	 * } catch (Exception e) { clsStaticData.tra.
	 * error("TRANSLATED :ERROR IN cmd_getallcontentypes DMSConnector Actions");
	 * processDMSError(new DMSException(DMS_ERROR.ERROR , e)); }
	 * 
	 * }
	 */

	// ===== AJD 2:30 5-9-2016

	/**
	 * used for go to location
	 */
	public void cmd_getfolderpath() {
		try {
			String folderId = getParamS("folderId", "");

			JSONArray paths = DMSFolderObjects.getFolderPath(folderId);

			processJsonO(new JSONObject().put("headers", paths));

			/*
			 * } catch (Exception e) {
			 * clsStaticData.tra.error(e.getStackTrace().toString());
			 * 
			 * }
			 */
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getfolderpath DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	// ----- AJD

	// ===== AJD 7-9-2016

	/**
	 * download folder zip
	 */
	public void cmd_downloadfolderzip() {
		try {
			DMSFolderObjects foldObjs = new DMSFolderObjects(DMSService.DBName);
			String folderId = getParamS("folderId", "");

			File file = foldObjs.dowloadFolderAsZip(folderId);
			HttpServletResponse response = params.getRespObj();
			response.setContentType("application/zip");
			response.setContentLength(Integer.valueOf(file.length() + ""));

			ServletOutputStream out = response.getOutputStream();
			response.setHeader("Content-Disposition", "inline; filename=output.zip;");

			FileInputStream inStream = new FileInputStream(file);

			IOUtils.copy(inStream, out);

			IOUtils.closeQuietly(inStream);

			out.flush();
			out.close();

			file.delete();

			FileUtils.deleteDirectory(new File("tempForDownload"));
			AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.downloadfolderzip.toString(), folderId, null);
		} catch (IOException IOE) {
			processDMSError(new DMSException(DMS_ERROR.ERROR, IOE));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_downloadfolderzip DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * used to download documents as zip
	 */
	public void cmd_downloaddocumentszip() {
		try {
			NodePropertiesDBObject nodeProp = null;
			String DocumentUniqueIds = getParamS("documentIds", "");
			String folderId = getParamS("folderId", "");

			JSONArray doumentIds = new JSONArray(DocumentUniqueIds);
			File file = null;
			DMSFolderObjects foldObjs = new DMSFolderObjects(DMSService.DBName);
			nodeProp = new DMSFolderObjects(DMSService.DBName).getNodeProperties(folderId);
			if (NodePropertiesDBObject.FOLDER_TYPE.DOCUMENT.equals(nodeProp.getISADOCUMENT())) {

				file = new DMSDocumentManager().dowloadDocumentsAsZip(doumentIds);
			} else if (NodePropertiesDBObject.FOLDER_TYPE.RECORD.equals(nodeProp.getISADOCUMENT())) {

				file = new DmsRecordManager().dowloadRecordsAsZip(doumentIds);

			}
			HttpServletResponse response = params.getRespObj();
			response.setContentType("application/zip");
			response.setContentLength(Integer.valueOf(file.length() + ""));

			ServletOutputStream out = response.getOutputStream();
			response.setHeader("Content-Disposition", "inline; filename=output.zip;");

			FileInputStream inStream = new FileInputStream(file);

			IOUtils.copy(inStream, out);

			IOUtils.closeQuietly(inStream);

			out.flush();
			out.close();

			file.delete();
		} catch (Exception e) {
			// processError(e.getMessage());
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_downloaddocumentszip DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));

		}
	}

	/*** used to export documents and records */
	public void cmd_exportdocs() 
	{
		String DocumentUniqueIds = getParamS("documentIds", "");
		File file = null;
		File fileOut = null;
		ExportDocs exportDocs = null;
		HdsDataListDbObject hdsObj = null;
		String objDkeys = "";
		String tableName = "";
		String objTableName = "";
		String objDBName = "";
		String path = "";
		String pathOut = "";
		String DMSExportPath = "";
		
		try {
			JSONArray doumentIds = new JSONArray(DocumentUniqueIds);
			for (int i = 0; i < doumentIds.length(); i++)
	        {
				hdsObj = new HdsDataListDbObject(doumentIds.getString(i));
				if(i==0) {
					tableName = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(hdsObj.getObjTablename()).getTableId();
					objTableName = DmsStaticData.getInstance().getDmsTablesMap().get(tableName).getTableName();
					objDBName = DmsStaticData.getInstance().getDmsTablesMap().get(tableName).getDBName();
					objDkeys = hdsObj.getObjDkey();
				}else {
					objDkeys+=","+hdsObj.getObjDkey();
				}
	        }
			
			DMSExportPath = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "DMSExportPath", new File(".").getCanonicalPath());
			path = DMSExportPath + File.separator + "DMSExport";
			pathOut = DMSExportPath + File.separator +"DMSExportOut";
			
            exportDocs = new ExportDocs(objDBName, objTableName, false, true, "", objDkeys, path, path, "Export");
            exportDocs.runBatch();
            
			file = new File(path);
			fileOut = new File(pathOut);
			
			file = ManagerUtils.zipFolder(file.toPath(), fileOut.toPath());
			HttpServletResponse response = params.getRespObj();
			response.setContentType("application/zip");
			response.setContentLength(Integer.valueOf(file.length() + ""));

			ServletOutputStream out = response.getOutputStream();
			response.setHeader("Content-Disposition", "inline; filename=output.zip;");

			FileInputStream inStream = new FileInputStream(file);
			IOUtils.copy(inStream, out);
			IOUtils.closeQuietly(inStream);

			out.flush();
			out.close();
			
		} catch (Exception e) {
			// processError(e.getMessage());
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_exportdocs DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));

		}finally {
			try {
				file = new File(path);
				FileUtils.deleteDirectory(file);
				file.delete();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	
	/**
	 * used to download documents
	 */
	public void cmd_downloaddocuments() {
		HttpServletResponse response = null;
		try {
			String DocumentUniqueIds = getParamS("documentIds", "");

			JSONArray doumentIds = new JSONArray(DocumentUniqueIds);

			DMSFolderObjects foldObjs = new DMSFolderObjects(DMSService.DBName);

			List<ESDocAPI> file = new DMSDocumentManager().dowloadDocuments(doumentIds);

			for (int i = 0; i < file.size(); i++) {
				response = params.getRespObj();

				response.setContentType(
						"application/octet-stream"/*
													 * +StringUtils.split(file.get
													 * (i).getLatestRevision().
													 * getDocName(),".")[1]
													 */);
				response.setContentLength(Integer.valueOf(file.get(i).getLatestRevision().getFile().length() + ""));
				ServletOutputStream out = response.getOutputStream();
				response.setHeader("Content-Disposition",
						"inline; filename=" + file.get(i).getLatestRevision().getDocName() + ";");

				// File fileOutput=new File(file.get(i).toString());
				FileInputStream inStream = new FileInputStream(file.get(i).getLatestRevision().getFile());

				IOUtils.copy(inStream, out);

				IOUtils.closeQuietly(inStream);

				out.flush();
				out.close();

			}

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_downloaddocument DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));

		}
	}

	// ==== AJD

	/**
	 * save frame view
	 */
	public void cmd_savepin() {
		try {
			String width = getParamS("frameWidth", "");

			UserSettingDBObject.setFrameViewOfUser(CurrentESSession.getUserCode(), width);

			processJsonO(new JSONObject());
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savepin DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * get saved frame view
	 */
	public void cmd_getpin() {
		try {

			String savedFrameWidth = UserSettingDBObject.getFramViewOfUser(CurrentESSession.getUserCode());
			if (savedFrameWidth == null)
				savedFrameWidth = "";
			processJsonO(new JSONObject().put("pin", savedFrameWidth));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getpin DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * get permission levels
	 */
	public void cmd_getpermissionlevels() {
		try {
			processJsonO(new DmsPermissionHelper().getPermissionLevels(params));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getpermissionlevels DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * fill the datatable for manage menus
	 */
	public void cmd_getpermismenues() {
		try {

			String permissionId = getParamS("permissionId", "");
			processJsonO(new DmsPermissionHelper().getPermissionMenues(params, permissionId));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getpermismenues DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * construct views
	 */
	public void cmd_getallviews() {
		try {

			String viewId = getParamS("viewId", "");
			String folderId = getParamS("folderId", "");
			processJsonO(new DmsViewsManager().getViews(viewId, folderId));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getpermismenues DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * save fields for views
	 */
	public void cmd_savefields() {
		try {
			String viewId = getParamS("viewId", "");
			String insertMenus = getParamS("insertMenus", "");
			String mode = getParamS("mode", "");
			String foldeId = getParamS("folderId", "");
			String viewName = getParamS("viewName", "");
			Boolean makeDefault = Boolean.valueOf(getParamS("makeDefault", ""));
			JSONObject retVal = new JSONObject();
			List<String> insertsList = new ArrayList<String>();
			JSONArray inserts = new JSONArray(insertMenus);

			for (int i = 0; i < inserts.length(); i++) {
				insertsList.add(inserts.getString(i));

			}
			new DmsViewsManager().saveFields(viewId, viewName, foldeId, insertsList, mode, makeDefault);

			processJsonO(retVal);

		} catch (DMSException e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savepermissionmenues DMSConnector Actions");
			processDMSError(e);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savepermissionmenues DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}

	}

	/**
	 * used to delete views
	 */
	public void cmd_deleteview() {
		try {
			String viewId = getParamS("viewId", "");

			JSONObject retVal = new JSONObject();
			new DmsViewsManager().deleteView(viewId);

			processJsonO(retVal);

		} catch (DMSException e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savepermissionmenues DMSConnector Actions");
			processDMSError(e);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savepermissionmenues DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * use for manage menu permission
	 */
	public void cmd_savepermissionmenues() {
		try {
			String permissionId = getParamS("permissionId", "");
			String deleteMenus = getParamS("deleteMenus", "");
			String insertMenus = getParamS("insertMenus", "");

			JSONObject retVal = new JSONObject();
			try {
				if (new DmsPermissionHelper().savePermission(permissionId, deleteMenus, insertMenus))
					retVal.put("d", 1);
				else
					retVal.put("d", 0);
			} catch (Exception e) {
				clsStaticData.tra.error(e.getMessage());
				retVal.put("d", -1);
			}

			processJsonO(retVal);

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_savepermissionmenues DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	
	public void cmd_saveattachmenttypepermission() {
		try {
			String attachmentType = getParamS("attachmentType", "");
			String deleteTypes = getParamS("deleteTypes", "");
			String insertTypes = getParamS("insertTypes", "");

			JSONObject retVal = new JSONObject();
			try {
				if (new AttachmentTypeDbo().savePermission(attachmentType, deleteTypes, insertTypes))
					retVal.put("d", 1);
				else
					retVal.put("d", 0);
			} catch (Exception e) {
				clsStaticData.tra.error(e.getMessage());
				retVal.put("d", -1);
			}

			processJsonO(retVal);

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_saveattachmenttypepermission DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	
	public void cmd_deleteattachmenttype(){
		JSONObject jsonRet 	= new JSONObject();
		String contentTypeId = getParamS("contentTypeId", "");
		try {
			jsonRet.put("Result", AttachmentTypeDbo.deleteAttachmentType(contentTypeId));
			processJsonO(jsonRet);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_deleteattachmenttype DMSConnector Actions");
			e.printStackTrace();
		}
	}
	
	public void cmd_updateattachmenttype()
	{
		HdsDataListDbObject hdsObj = null;
		String docskey = getParamS("docskey", "");
		String attachmentType = getParamS("attachmentType", "");
		try{
			SqlTool.execute(clsStaticData.dPortalDBName, "update CSDOCS set DESCRIPTION = '"+ attachmentType +"' where dkey = " + docskey);
			processJsonO(new JSONObject());
		} 
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_updateattachmenttype DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}

	/**
	 * used to fill datatable
	 */
	public void cmd_getdatatablerecords() {
		try {			
			DmsGetDataManager dmsGetDataManager = new DmsGetDataManager(DMSService.DBName,
					hdsTools.T_HDSDATALST.TableName);
			long nodeId = getParamL("folderId", -99);
			boolean containgSearch = getParamB("containsSearch", false);
			boolean isrecent = getParamB("isrecent", false);
			boolean showLinks = getParamB("showLinks", false);
			String  applycsFilter = StringUtils.isNotBlank(getParamS("RMSFilter", "false"))? getParamS("RMSFilter", "false"): "";
			Map<String, String> tablesMap = new HashMap<String, String>();
			String contentTypeId = null;
			String type = null;
			DmsContentTypeManager manager = new DmsContentTypeManager();
			ViewList<DmsNodeContentTypeViewObject> contenttypeList = new ViewList<DmsNodeContentTypeViewObject>();
			if (!showLinks && containgSearch) {
				contentTypeId = getParamS("searchContentTypeId", "");

				if (null != contentTypeId && !contentTypeId.isEmpty()) {
					DmsContentTypeObject contentTypeObj = new DmsContentTypeObject(contentTypeId);
					type = contentTypeObj.getType();
				} else {
					contenttypeList = manager.getNodeContenTypeSelected(new Long(nodeId).toString());
					if (!contenttypeList.isEmpty()) {
						type = contenttypeList.get(0).getType();
					}
				}

				if (null != type && !type.isEmpty()
						&& type.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD)) {
					showLinks = true;
				}
			}

			if (!showLinks) {


					DmsContentTypeManager dmsContentTypeManager = new DmsContentTypeManager();
					
					DmsNodeContentTypeViewObject nodeContentTypeProfile = dmsContentTypeManager.getNodeContenTypeRecordSelected(String.valueOf(nodeId), null, DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT);
					
					if(!containgSearch)
					{
						contentTypeId = nodeContentTypeProfile.getContenttypeId();
					}

				// profileNames.add("DMSDFLT");
				Map<String, String> orderMap = new HashMap<String, String>();
				String orderColumnData = DataTablesParam.getOrderColumnData(params, 0);

				DmsQueryBuilder qb = null;

				if (containgSearch) {

					qb = new DmsQueryBuilder(hdsTools.T_HDSDATALST.TableName,
							 String.valueOf(nodeId), contentTypeId);

					String WhereXmlElment = getParamS("searchConditions", "");
					WhereXmlElment = java.net.URLDecoder.decode(WhereXmlElment, StandardCharsets.UTF_8.toString());
					String searchContentTypeTable = getParamS("searchContentTypeTable", "");
					String WhereClause = "";
					JSONObject jsonWhere = XML.toJSONObject(WhereXmlElment);

					JSONObject CRITERIA = jsonWhere.getJSONObject("CRITERIA");
					Object CRITERIONS = CRITERIA.get("CRITERION");
					WhereClause = "";
					if (CRITERIONS instanceof JSONArray) {
						JSONArray obj = (JSONArray) CRITERIONS;
						for (int i = 0; i < obj.length(); i++) {
							JSONObject jsonObj = obj.getJSONObject(i);

							if (jsonObj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL").isEmpty())
								continue;
							WhereClause += searchContentTypeTable + "." + jsonObj.getString("FIELD") + " "
									+ jsonObj.getString("OPERATOR") + " " + "'"
									+ jsonObj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL") + "'";
							if (i != obj.length() - 1)
								WhereClause += " " + jsonObj.getString("INTEROPERATOR") + " ";

						}
						if (!WhereClause.isEmpty())
							tablesMap.put(searchContentTypeTable, WhereClause);
					} else if (CRITERIONS instanceof JSONObject) {
						JSONObject obj = (JSONObject) CRITERIONS;

						WhereClause = searchContentTypeTable + "." + obj.getString("FIELD") + " "
								+ obj.getString("OPERATOR") + " " + "''" + (obj.getString("OPERATOR").equalsIgnoreCase("LIKE")?"%":"") 
								+ obj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL") + (obj.getString("OPERATOR").equalsIgnoreCase("LIKE")?"%":"")+"''";
						if (!obj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL").isEmpty()) {
							tablesMap.put(searchContentTypeTable, WhereClause);
						} else {
							if ("IS NOT NULL".equalsIgnoreCase(obj.getString("OPERATOR"))
									|| "IS NULL".equalsIgnoreCase(obj.getString("OPERATOR")))
								tablesMap.put(searchContentTypeTable, WhereClause.replace("'", ""));
						}

					}
					
					qb.setTablesWhereClause(tablesMap);
					
				} else {
					qb = new DmsQueryBuilder(hdsTools.T_HDSDATALST.TableName,
							 String.valueOf(nodeId), contentTypeId);
				}
				qb.setSearchAllValue(DataTablesParam.getSearchValue(params));
				String Query = qb.buildQuery(params);

 				if (Query.isEmpty()) {
					processJsonO(dmsGetDataManager.emptyDataTable());
					return;
				}

				String start = DataTablesParam.getStart(params);

				String length = DataTablesParam.getLength(params);
				
				String xmlJson = dmsGetDataManager.getQueryXMLData(DMSService.DBName, hdsTools.T_HDSDATALST.TableName,
						Query, params.getReqObj(), params.getRespObj(), start, length, "100", null); // TODO							// Record
				
				
				JSONObject resJson = XML.toJSONObject(xmlJson.trim());

				processJsonO(dmsGetDataManager.parseGetRecodsDataTable(resJson.toString(),
						hdsTools.T_HDSDATALST.TableName, isrecent));


			}

			else {
				DmsRecordQueryBuilder qb = null;

				String start = DataTablesParam.getStart(params);
				String length = DataTablesParam.getLength(params);
				JSONObject retObject;
				DmsLinkManager dmsLinkMngr = new DmsLinkManager();

				Map<String, String> orderMap = new HashMap<String, String>();
				String orderColumnData = DataTablesParam.getOrderColumnData(params, 0);

				if(!orderColumnData.isEmpty() && !orderColumnData.equals("CHECKBOX"))
				{
					orderMap.put(orderColumnData,
							DataTablesParam.getOrderDir(params, 0));
					
				}

				if (containgSearch) {
					contentTypeId = getParamS("searchContentTypeId", "");

					if (null != contentTypeId && !contentTypeId.isEmpty()) {
						qb = new DmsRecordQueryBuilder(hdsTools.T_HDSDATALST.TableName, String.valueOf(nodeId),
								contentTypeId,applycsFilter);
						String WhereXmlElment = StringUtils.EMPTY;
						
						try
						{
							String paramInBody = getParamS("paramInBody", "");
							WhereXmlElment = getParamS("searchConditions", "");
							if(paramInBody != null && !"".equals(paramInBody) && !"null".equals(paramInBody))
							{
								WhereXmlElment = paramInBody;
							}
							WhereXmlElment = java.net.URLDecoder.decode(WhereXmlElment, StandardCharsets.UTF_8.toString());
							WhereXmlElment = StringEscapeUtils.unescapeXml(WhereXmlElment);
							String searchContentTypeTable = getParamS("searchContentTypeTable", "");
							String searchContentTypeDbTable = new TableDesc(DMSService.DBName, searchContentTypeTable).getDBTable();
							String WhereClause = "";
							JSONObject jsonWhere = XML.toJSONObject(WhereXmlElment);
							if(jsonWhere.has("CRITERIA"))
							{
								JSONObject CRITERIA = jsonWhere.getJSONObject("CRITERIA");
								Object CRITERIONS = CRITERIA.get("CRITERION");
								WhereClause = "";
								
								if (CRITERIONS instanceof JSONArray) {
									JSONArray obj = (JSONArray) CRITERIONS;
									for (int i = 0; i < obj.length(); i++) {
										JSONObject jsonObj = obj.getJSONObject(i);

										if (jsonObj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL").isEmpty())
											continue;
										WhereClause += searchContentTypeDbTable + "." + jsonObj.getString("FIELD") + " "
												+ jsonObj.getString("OPERATOR") + " " + "'"
												+ (jsonObj.getString("OPERATOR").equalsIgnoreCase("LIKE") ? "%" : "")
												+ jsonObj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL") 
												+ (jsonObj.getString("OPERATOR").equalsIgnoreCase("LIKE") ? "%" : "") + "'";
										if (i != obj.length() - 1)
											WhereClause += " " + jsonObj.getString("INTEROPERATOR") + " ";

									}
									if (!WhereClause.isEmpty())
										tablesMap.put(searchContentTypeTable, WhereClause);
								} else if (CRITERIONS instanceof JSONObject) {
									JSONObject obj = (JSONObject) CRITERIONS;
									if("IS NOT NULL".equalsIgnoreCase(obj.getString("OPERATOR"))
											|| "IS NULL".equalsIgnoreCase(obj.getString("OPERATOR")) 
											|| obj.getString("OPERATOR").contains("IN"))
									{
//										WhereClause = "(1," + searchContentTypeDbTable + "." + obj.getString("FIELD") + ") " + obj.getString("OPERATOR");//solrsamir								
										WhereClause = searchContentTypeDbTable + "." + obj.getString("FIELD") + " "+ obj.getString("OPERATOR");								
									}
									else
									{
										WhereClause = searchContentTypeDbTable + "." + obj.getString("FIELD") + " "
												+ obj.getString("OPERATOR") + " " + "'" + (obj.getString("OPERATOR").equalsIgnoreCase("LIKE")?"%":"") 
												+ obj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL") + (obj.getString("OPERATOR").equalsIgnoreCase("LIKE")?"%":"")+"'";
										
									}
	/*								if (!obj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL").isEmpty())
*/
										tablesMap.put(searchContentTypeTable, WhereClause);

								}

								qb.setTablesWhereClause(tablesMap);								
								
							}
						}
						catch(Exception e)
						{
							
						}

						
						

						
						
						
						
					} else {
						qb = new DmsRecordQueryBuilder(hdsTools.T_HDSDATALST.TableName, String.valueOf(nodeId), null,applycsFilter);

					}

				} else {
					qb = new DmsRecordQueryBuilder(hdsTools.T_HDSDATALST.TableName, String.valueOf(nodeId), null,applycsFilter);
				}

				qb.setOrderFields(orderMap);
				qb.setSearchAllValue(DataTablesParam.getSearchValue(params));
				
				String contentTTableName = DmsStaticData.getInstance().getDmsTablesMap().get(manager.getNodeContenTypeSelected(new Long(nodeId).toString()).get(0).getTableId()).getTableName();
				
				
 				String xmlJson = dmsGetDataManager.getQueryXMLData(DMSService.DBName,contentTTableName,
						qb.buildQuery(params), params.getReqObj(), params.getRespObj(), start, length, "100", null);
				JSONObject resJson = XML.toJSONObject(xmlJson.trim());

				String currtotalNumberOfRecords = resJson.getJSONObject(contentTTableName)
						.get("RecordCount").toString();

				int nbRecords = Integer.valueOf(
						resJson.getJSONObject(contentTTableName).get("NumberOfRecords").toString());

				JSONArray records = new JSONArray();
				if (nbRecords != 0) {
					if (nbRecords > 1)
						records = resJson.getJSONObject(contentTTableName).getJSONArray("record");
					else {

						records.put(resJson.getJSONObject(contentTTableName).getJSONObject("record"));
					}
				}
				System.out.println(resJson);
				JSONObject finalRet = new JSONObject();
				ArrayList<String> recordKeyArray = new ArrayList<String>(); 
						
				if (nbRecords > 0) {
					JSONArray jsonFieldsArray = records.getJSONObject(0).getJSONArray("FieldList");
					String profileCode = "";
					String uniqueKey = "";
					DmsContentTypeObject dmsContent = null;
					String contentTableName = StringUtils.EMPTY;
					for (int recordNb = 0; recordNb < records.length(); recordNb++) {
						retObject = new JSONObject();
						for (int i = 0; i < jsonFieldsArray.length(); i++) {
							if (jsonFieldsArray.getJSONObject(i).has("plain_label"))
								if (records.getJSONObject(recordNb)
										.getJSONObject(jsonFieldsArray.getJSONObject(i).getString("plain_label"))
										.has("content"))
									retObject.put(jsonFieldsArray.getJSONObject(i).getString("plain_label"),
											records.getJSONObject(recordNb)
													.getJSONObject(
															jsonFieldsArray.getJSONObject(i).getString("plain_label"))
													.getString("content"));

						}

						profileCode = retObject
								.getString("HDT_"+hdsTools.T_HDSDATALST.OBJ_TABLENAME);
						uniqueKey = retObject
								.getString("HDT_"+hdsTools.T_HDSDATALST.DKEY);
						
						dmsContent = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(profileCode);
						retObject.put("contentTypeId", dmsContent.getID());
						contentTableName = DmsStaticData.getInstance().getDmsTablesMap()
								.get(dmsContent.getTableId()).getTableName();
						retObject.put("TableName", DmsStaticData.getInstance().getDmsTablesMap()
								.get(dmsContent.getTableId()).getTableName());
						recordKeyArray.add(retObject
								.getString("HDT_"+hdsTools.T_HDSDATALST.OBJ_DKEY));
						//retObject.put("NumberOfAttachments",
						//		dmsLinkMngr.getAttachmentsCount(hdsTools.T_HDSDATALST.TableName, uniqueKey));
						retObject.put("TYPE", "record");
						finalRet.append("aaData", retObject);
					}
					
					Map<String, String> attachmentNbMap = new DMSDocumentManager().buildAttachmentMap(recordKeyArray, contentTableName,"DMS"); 
					for (int recordNb = 0; recordNb < finalRet.getJSONArray("aaData").length(); recordNb++) {
						JSONObject retObject2 = finalRet.getJSONArray("aaData").getJSONObject(recordNb);
						String recordKey = retObject2.getString("HDT_"+hdsTools.T_HDSDATALST.OBJ_DKEY);
						if(attachmentNbMap!= null && attachmentNbMap.containsKey(recordKey))
						{
							retObject2.put("NumberOfAttachments",attachmentNbMap.get(recordKey));
						}
						else
						{
							retObject2.put("NumberOfAttachments",0);
						}
						
					}

				}

				if (nbRecords == 0 || !finalRet.has("aaData")) {
					finalRet.put("aaData", new JSONObject());
					finalRet.put("iTotalRecords", nbRecords);
					finalRet.put("iTotalDisplayRecords", currtotalNumberOfRecords);
				}

				finalRet.put("iTotalRecords", nbRecords);
				finalRet.put("iTotalDisplayRecords", currtotalNumberOfRecords);

				processJsonO(finalRet);

			}

		} catch (DMSException dmsExp) {
			processDMSError(dmsExp);
		} catch (Exception e) {
			e.printStackTrace();
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
		

	}

	/**
	 * step before scanning
	 */
	public void cmd_prepareupload() {
		long nodeId = getParamL("folderId", -9);
		userCode = params.getSessionValue("usercode");
		String isChecked = getParamS("NewVersionCheckbox", "");
		boolean recordScan = getParamB("RecordScan", false);
		String hdsDataList = getParamS("hdsDataList", "");
		String attachmentType = getParamS("attachmentType", "");
		String comments = getParamS("fileDescription", "");
		Long nbPages = getParamL("nbPages", 0l);
		String attachUri = getParamS("attachUri", "");
		if(attachmentType != null && !"".equals(attachmentType) && !"null".equals(attachmentType))
			comments = attachmentType;
		JSONObject retObj;
		hdsNodeRightExt nodeRight = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil(DMSService.DBName);
			nodeRight = new hdsNodeRightExt(dbUtil, null);
			if (!nodeRight.getArrayRights(String.valueOf(nodeId),
					false)[hdsNodeRight.infoRightsNode._cstNumLinkObject]) {
				throw new DMSException(DMS_ERROR.PERMISSON_ERROR, DMSException.CreateErrorMessage(""));
			}

			if (recordScan) {
//				new DMSDocumentManager().prepareAttachOn(nodeId, hdsDataList, params, isChecked,comments,nbPages);
				new DMSDocumentManager().prepareAttachOn(nodeId, hdsDataList, params, isChecked,comments,nbPages, attachUri);
				processJsonO(new JSONObject());
				AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.prepareupload.toString(),
						String.valueOf(nodeId), AuditTrailDbObject.getProfileUri(hdsDataList,null), null, null);

				return;
			}

			CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_NV_CHECK, isChecked.equalsIgnoreCase("true"));
			CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_FILE_PATH,
					ESServlet.getUploadedFilePath(params, ""));
			CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_COMMENT, params.getParam("Comments"));
			retObj = new JSONObject();

			File attachment = new File(ESServlet.getUploadedFilePath(params, ""));

			retObj.put("fileName", attachment.getName());
			retObj.put("extension", FilenameUtils.getExtension(attachment.getName()));

			processJsonO(retObj);
		} catch (DMSException dmsExp) {
			processDMSError(dmsExp);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_attach DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		} finally {
			nodeRight.close();
			if (null != dbUtil) {
				dbUtil.close();
			}
		}

	}
	
	public void cmd_uploadnewversion() {

		try {
			JSONObject jsonObject = new JSONObject();
			String attchUri = getParamS("attchUri", "");
			userCode = params.getSessionValue("usercode");
			String comments = getParamS("fileDescription", "");
			Long nbPages = getParamL("nbPages", 0l);
			long nodeId = getParamL("folderId", -9);
			int pagesCount = 1;
			
			SessionFile tmp = new SessionFile(ESServlet.getUploadedFilePath(params , ""), nbPages.intValue());
			if(tmp.getNbPages() > 0){
				pagesCount = tmp.getNbPages(); 
			}
			else
			{
				String fileExt = tmp.getFileName().substring(tmp.getFileName().lastIndexOf(".")).toLowerCase();
				if (fileExt.equals(".pdf")) {
					File attachmentFile = new File(tmp.getFileName());
					PDDocument pd = Loader.loadPDF(attachmentFile);
					pagesCount = pd.getPages().getCount();
				}
				if (fileExt.equals(".doc") || fileExt.equals(".docx")) {
					Document doc = new Document(tmp.getFileName());
					pagesCount = doc.getPageCount();
				}
			}
			java.util.Hashtable<String, String> metadata = new java.util.Hashtable<String, String>();
			metadata.put("NB_PAGES", pagesCount+"");
			
			File attachment = new File(ESServlet.getUploadedFilePath(params, ""));
			ESDocAPI docApi = new ESDocAPI(attchUri);
			ESDocParams docParams = new ESDocParams(attachment);
//			docParams.setDescription(comments);
			docParams.setDescription(docApi.getDescription());
		    docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setMetadata(metadata);
			docApi.lock();
			docApi.addRevision(docParams);
			
			TableDesc tbDesc = new TableDesc(docApi.getRecord().getDBName(), docApi.getRecord().getTableName());
            Vector<prfProfileAPI> prf = prfProfileAPI.getProfilesFromTBDesc(docApi.getRecord().getDBName(), tbDesc);
			
			AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.uploadnewversion.toString(),String.valueOf(nodeId), 
					AuditTrailDbObject.getProfileUri(docApi.getRecord().getDBName(),prf.get(0).profile().getProfileCode(),docApi.getRecord().getRecordKey()), null, null);

			jsonObject.put("uploadMessage" , "resources_FileAddedSuccessfully");
            jsonObject.put("uploadStatus" , "1");
            
            processJsonO(jsonObject);
            
		} catch (DMSException dmsExp) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_uploadnewversion DMSConnector Actions");
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_uploadnewversion DMSConnector Actions");
			JSONObject jsonObject = new JSONObject();
			try {
				jsonObject.put("uploadMessage", dmsExp.getMessage());
				jsonObject.put("uploadStatus", "0");
				processJsonO(jsonObject);
			} catch (Exception e1) {

				processDMSError(new DMSException(DMS_ERROR.ERROR, e1));
			}
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_uploadnewversion DMSConnector Actions");
			JSONObject jsonObject = new JSONObject();
			try {
				jsonObject.put("uploadMessage", e.getMessage());
				jsonObject.put("uploadStatus", "0");
				processJsonO(jsonObject);
			} catch (Exception e1) {

				processDMSError(new DMSException(DMS_ERROR.ERROR, e1));
			}

		}
	}

	/**
	 * Important
	 */
	public void cmd_doupload() {
		userCode = params.getSessionValue("usercode");
		JSONObject retObj;
		//ContentTypeAttachDbObject intialObj;
		DBObject ObjData;
		DBObject hdsDataListObject;
		DMSObject object = null;
		try {
			retObj = new JSONObject();
			boolean isAttachment = false;
			long nodeId = getParamL("folderId", -9);
			String newContentDkey = getParamS("newContentDkey", "");
			String newContentTypeId = getParamS("newContentTypeId", "");
			String plan = getParamS("plan", "");
			boolean check = (boolean) CurrentESSession.getAttribute(DmsSessionVariables.UPLOAD_NV_CHECK);
			String uploadedFilePath = (String) CurrentESSession.getAttribute(DmsSessionVariables.UPLOAD_FILE_PATH);
			String Comments = (String) CurrentESSession.getAttribute(DmsSessionVariables.UPLOAD_COMMENT);

			File attach = new File(uploadedFilePath);
			prfProfileAPI profile = new DmsDocumentManagerExt().getProfileFromCttype(newContentTypeId);
			object = new DmsDocumentManagerExt().getObjectByProfileDkey(newContentDkey, newContentTypeId);
			TableDesc tDesc = object.getTDesc();
			String[] hdsDatalstKey = {""};
			if (plan.equals("withplan"))
			{
				object = (ContentTypeAttachDbObject) new DMSDocumentManager().uploadFilePlan(nodeId, attach, check,
				Comments, newContentTypeId, newContentDkey, true,isAttachment);		
			}
			else
				object = new DmsDocumentManagerExt().uploadFile(new Long(nodeId).toString(), object, attach, profile, tDesc, Comments, false, hdsDatalstKey);
//				intialObj = (ContentTypeAttachDbObject) new DMSDocumentManager().uploadFile(nodeId, attach, check,
//						Comments, newContentTypeId, newContentDkey, isAttachment,null);


			hdsDataListObject = new HdsDataListDbObject(hdsDatalstKey[0]);

			retObj.put("object", object.getJson()); // DMSDOCUMENT Table
			retObj.put("MainInfo", object.getJson()); // DMS_CTTYPE_ATTACH
															// Table
			retObj.put("hdsListInfo", hdsDataListObject.getJson()); // HDSDATALST
																	// Table
			retObj.put("contentType", 1);

			processJsonO(retObj);

		} catch (DMSException dmsExp) {
			dmsExp.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_attach DMSConnector Actions",dmsExp);
			processDMSError(dmsExp);
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_attach DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	// delete
	/*
	 * public void cmd_attach() { long nodeId = getParamL("folderId" , -9);
	 * userCode = params.getSessionValue("usercode"); String isChecked =
	 * getParamS("NewVersionCheckbox" , ""); JSONObject retObj;
	 * ContentTypeAttachDbObject intialObj; DBObject ObjData; DBObject
	 * hdsDataListObject; try { retObj = new JSONObject(); intialObj =
	 * (ContentTypeAttachDbObject) new DMSDocumentManager().uploadFile(nodeId ,
	 * params , isChecked);
	 * 
	 * TableDesc contentTableDesc = new
	 * TableDesc(intialObj.getCONTENT_TYPE_TABLEID()); ObjData = new
	 * DBObject(intialObj.getDBName() , contentTableDesc.getTableName() ,
	 * intialObj.getCONTENT_TYPE_RECORDKEY() , false); hdsDataListObject = new
	 * DBObject(intialObj.getDBName() , hdsTools.T_HDSDATALST.TableName ,
	 * intialObj.getHDS_DATALST_KEY() , false);
	 * FolderModificationDbObject.createModification(FolderModificationDbObject.
	 * AlertOn.Add , String.valueOf(nodeId) , hdsDataListObject.getID() ,
	 * hdsDataListObject.getTableName()); retObj.put("object" ,
	 * ObjData.getJson()); // DMSDOCUMENT Table retObj.put("MainInfo" ,
	 * intialObj.getJson()); // DMS_CTTYPE_ATTACH Tablr retObj.put("hdsListInfo"
	 * , hdsDataListObject.getJson()); // HDSDATALST Table
	 * retObj.put("contentType" , 1); processJsonO(retObj);
	 * 
	 * } catch (DMSException dmsExp) { processDMSError(dmsExp); } catch
	 * (Exception e) { clsStaticData.tra.
	 * error("TRANSLATED :ERROR IN cmd_attach DMSConnector Actions");
	 * processDMSError(new DMSException(DMS_ERROR.ERROR)); }
	 * 
	 * }
	 */
	/**
	 * Important Used for content type change
	 */
	public void cmd_contenttypechange() {
		try {
			String dataListKey = getParamS("dataListKey", "");
			String newContentTypeId = getParamS("newContentTypeId", "");
			String newContentDkey = getParamS("newContentDkey", "");

			DmsContentTypeManager dmsContentMngr = new DmsContentTypeManager();

			dmsContentMngr.contentTypeEdit(dataListKey, newContentDkey, newContentTypeId);

			processJsonO(new JSONObject());
		} catch (Exception exp) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_contenttypechange DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, exp));
		}

	}

	public void cmd_ishdslstlocked() {

		String hdsObjectDkey = getParamS("hdsObjectDkey", "");
		DmsDocumentManagerExt dmMngr = null;
		LOCK_STATUS hdsLock = null;
		JSONObject retObj = null;
		try {

			retObj = new JSONObject();
			if (hdsObjectDkey.isEmpty()) {
				processJsonO(retObj);
				return;
			}

			dmMngr = new DmsDocumentManagerExt();
			hdsLock = dmMngr.hdsLockedStatus(hdsObjectDkey);

			if (hdsLock == LOCK_STATUS.LOCKED)
				throw new DMSException(DMS_ERROR.FILE_LOCKED);

			processJsonO(retObj);

		}
		/*
		 * catch (DMSException dmsExp) { processDMSError(dmsExp); }
		 */
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getdocumentlockedinfo DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}

	}

	/**
	 * for M&M application
	 */
	public void cmd_getmenusm() {

		JSONArray menus;
		JSONObject dmsMenus;
		JSONArray dmsChildrenMenus;
		JSONObject dmsSingleMenuJO;
		try {
			DmsMenuManager dmsManager = new DmsMenuManager();
			dmsManager.getGridMenus(null, null);
			menus = new JSONArray();
			AppAPI app = new AppAPI(DMSService.DMS_APPLICATION_NAME);

			dmsMenus = new JSONObject();
			dmsChildrenMenus = new JSONArray();

			dmsMenus.put("id", "dms");
			dmsMenus.put("text", app.getApp().getAppName());

			for (MenuAPI singleDmsMenu : app.getMenus()) {
				dmsSingleMenuJO = new JSONObject();
				dmsSingleMenuJO.put("id", singleDmsMenu.getMenu().getMenuID());
				dmsSingleMenuJO.put("text", singleDmsMenu.getMenu().getMenuTitle());
				dmsSingleMenuJO.put("icon", "jstree-file");
				if (singleDmsMenu.getMenu().getMenuParentMenu() == null) {
					dmsChildrenMenus.put(dmsSingleMenuJO);
				} else {
					MenuMng mng = new MenuMng();
					mng.getList();
				}
			}

			dmsMenus.put("children", dmsChildrenMenus);
			menus.put(dmsMenus);

			processJsonA(menus);
		} catch (IOException | JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ESException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * content search datatable
	 */
	public void cmd_contentsearchdatatablerecords() {
		ConcurrentHashMap<String, TableDesc> dmsTables = null;
		HashMap<String, ViewObject> nodesMap = new HashMap<String, ViewObject>();
		ViewList<ViewObject> nodeList = new ViewList<ViewObject>();
		HashMap<String, ContentSearchHelper> contentHelperMap = new HashMap<String, ContentSearchHelper>();
		try {
			Integer totalSum = 0;
			Double addedPercentages = 0d; 
			DMSSearch dmsSear = new DMSSearch();
			dmsTables = DmsStaticData.getInstance().getDmsTablesMap();
//			nodeList = new DMSWSManager().executeQuery();
			String nodeId = StringUtils.EMPTY;
			String numFound = StringUtils.EMPTY;
			String recycleBinId = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, ParameterNames.RECYCLE_BIN_FOLDER, "1");
			String profileId = StringUtils.EMPTY;
			ArrayList<String> nodeIdList = new ArrayList<String>();
			nodeIdList.add(recycleBinId);
//			for(ViewObject node : nodeList)
//			{
//				
//				nodeIdList.add(node.getStringAttribute("DKEY", StringUtils.EMPTY));
//				nodesMap.put(node.getAttribute("DKEY").toString(),node);
//			}
			String contentSearchText = java.net.URLDecoder.decode(getParamS("searchText", ""),
					StandardCharsets.UTF_8.toString());
			String searchOCR = getParamS("searchOCR", "");
			String searchResult = dmsSear.testSimpleSearch(params, contentSearchText,nodeIdList, searchOCR);
//			String searchResult = "{\"responseHeader\":{\"status\":0,\"QTime\":4154,\"params\":{\"q\":\"(SEARCH_METADATA:*03*09*2020*) AND (SEARCH_METADATA:*P6*) AND (SEARCH_METADATA:*Report_R1.pdf*) AND  (TableName:DMS_ATTACHMES_CONT_SEARCH OR TableName:DMS_RECORD_CS ) \",\"qt\":\"/select\",\"fl\":\"OBJ_DKEY\",\"group.limit\":\"400\",\"user_token\":\"6fb3360d55bc1b9cafb7ed4aceacd36643d2bbb42236ef81170c7f2c5f5ccfc7329cce65926e306e69528c98c812b33b\",\"wt\":\"json\",\"version\":\"2.2\",\"group.field\":\"NODE_ID\",\"group\":\"true\"}},\"grouped\":{\"NODE_ID\":{\"matches\":1,\"groups\":[{\"groupValue\":\"297508\",\"doclist\":{\"numFound\":1,\"start\":0,\"docs\":[{\"OBJ_DKEY\":\"564616\"}]}}]}}}";
			System.out.println(searchResult);
			if (null == searchResult || searchResult.isEmpty()) {
				System.out.println("searchResult is empty");
				processJsonO(new DmsGetDataManager().emptyDataTable());
				return;
			}
			DMSObject hdsNode = null;
			JSONArray docIds = null;
			DmsContentTypeObject cttypeObject = null;
			JSONObject contentSearchRet = new JSONObject(searchResult);
			JSONObject finalRet = new JSONObject();
			if(!contentSearchRet.has("grouped") || !contentSearchRet.getJSONObject("grouped").has("NODE_ID") || !contentSearchRet.getJSONObject("grouped").getJSONObject("NODE_ID").has("groups"))
			{
				processJsonO(new DmsGetDataManager().emptyDataTable());
				return;				
			}
			List<String> nodes = new ArrayList<String>();
			String nodeIds = "";
			JSONArray groups = contentSearchRet.getJSONObject("grouped").getJSONObject("NODE_ID").getJSONArray("groups");
			for (int i = 0; i < groups.length(); i++) {
				JSONObject singleGroup = groups.getJSONObject(i);
				if(!singleGroup.has("groupValue") && singleGroup.has("doclist") && singleGroup.getJSONObject("doclist").has("numFound"))
				{
					continue;
				}
				nodeId = singleGroup.getString("groupValue");
				if(!nodes.contains(nodeId)) {
					nodes.add(nodeId);
					if(!nodeIds.isEmpty()) {
						nodeIds += ",";
					}
					nodeIds += nodeId;
				}
			}

			nodeList = new DMSWSManager().executeQuery(nodeIds);
			for(ViewObject node : nodeList){
				nodeIdList.add(node.getStringAttribute("DKEY", StringUtils.EMPTY));
				nodesMap.put(node.getAttribute("DKEY").toString(),node);
			}

			for (int i = 0; i < groups.length(); i++) {
				JSONObject singleGroup = groups.getJSONObject(i);
				if(!singleGroup.has("groupValue") && singleGroup.has("doclist") && singleGroup.getJSONObject("doclist").has("numFound"))
				{
					continue;
				}
				nodeId = singleGroup.getString("groupValue");
				if(!nodesMap.containsKey(nodeId))
				{
					continue;
				}
				numFound = singleGroup.getJSONObject("doclist").getString("numFound");
				ViewObject nodeView = nodesMap.get(nodeId);
				ContentSearchHelper tmp = new ContentSearchHelper();
				tmp.setNodeId(nodeId);
				if(recycleBinId.equalsIgnoreCase(nodeId)){
					tmp.setNodeName("RecycleBin");
				}else{
					tmp.setProfileCode(nodeView.getStringAttribute(DmsContentTypeObject.TABLE.HDSProfile, StringUtils.EMPTY));
					profileId = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(tmp.getProfileCode()).getID();
					tmp.setProfileId(profileId);
					tmp.setProfileDescription(nodeView.getStringAttribute(DmsContentTypeObject.TABLE.DESCRIPTION, StringUtils.EMPTY));
					tmp.setNodeName(nodeView.getStringAttribute(hdsTools.T_HDSNODE.NAME, StringUtils.EMPTY));
					TableDesc tdesc = DmsStaticData.getInstance().getDmsTablesMap().get(nodeView.getStringAttribute(DmsContentTypeObject.TABLE.TABLE_ID, StringUtils.EMPTY));
					tmp.setTableName(tdesc.getTableName());
					tmp.setUkFieldName(tdesc.getUKField());
					DmsGridViewsDBObject viewObject =  DmsGridViewsDBObject.getDefaultViewByNode(nodeId, "admin");
					if(null!= viewObject && viewObject.exists())
					{
						tmp.setViewId(viewObject.getID());
					}
				}
				tmp.setIndex(i);
				tmp.setCount(Integer.parseInt(numFound));
				totalSum += tmp.getCount();
				contentHelperMap.put(nodeId, tmp);
				docIds = singleGroup.getJSONObject("doclist").getJSONArray("docs");
				for (int j = 0; j < docIds.length(); j++) {
//					tmp.getFilteredList().add("(1," + docIds.getJSONObject(j).getString("OBJ_DKEY") + ")");
					tmp.getFilteredList().add(docIds.getJSONObject(j).getString("OBJ_DKEY"));//solrsamir
				}
				//
				tmp.buildFilter();

			}
			for(Entry<String , ContentSearchHelper> entry : contentHelperMap.entrySet())
			{
				Double percentage = entry.getValue().getCount()*100.0/totalSum;
				if(percentage < 1d)
				{
					addedPercentages += (1-percentage);
					entry.getValue().setPercentage(1d);
				}
				else
				{
					entry.getValue().setPercentage(percentage);
				}
			}
			if(addedPercentages != 0d)
			{
				for(Entry<String , ContentSearchHelper> entry : contentHelperMap.entrySet())
				{
					if(entry.getValue().getPercentage() > 5)
					{
						entry.getValue().setPercentage((entry.getValue().getPercentage() - entry.getValue().getPercentage()*addedPercentages/100));
					}
				}				
			}
			for(Entry<String , ContentSearchHelper> entry : contentHelperMap.entrySet())
			{
				finalRet.append("aaData", entry.getValue().getJson());
			}
 
			if (groups.length() != 0)
				processJsonO(finalRet); 
			else
				processJsonO(new DmsGetDataManager().emptyDataTable());
 
		}
 
		catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getdocumentlockedinfo DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}	
}

	/**
	 * get files to be added to a record
	 */
	public void cmd_getfilesinsession() {
		try {

			DmsDocumentManagerExt documentManager = new DmsDocumentManagerExt();

			processJsonA(documentManager.getUploadedFilesFromSessionPrepare());

		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getfilesinsession DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	/**
	 * remove attachment from session
	 */
	public void cmd_rmvefilefromsession() {
		String objectDkey = null;
		try {
			objectDkey = getParamS("objectDkey", "");

			DmsDocumentManagerExt documentManager = new DmsDocumentManagerExt();
			documentManager.removeRecordFromFilesSessionPrepare(objectDkey);
			processJsonO(new JSONObject());

		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getfilesinsession DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	/**
	 * DMS Create table
	 */
	public void cmd_createtable() {
		DBUtil dbUtil = null;
		try {

			String TAG_FRMFIELDSHTML_URL = "apps/core/templates/wzd/declaration/frmfields.htm";
			String TAG_SHOWPAGE = "ShowPage";
			String TAG_USEFM = "UseFM";
			String TAG_TARGET = "Target";
			String TAG_SERVLETNAME = "ServletName";

			String dbName = getParamS(servletparams.P_DBNAME, "");
			String tbName = getParamS(servletparams.P_DBTABLE, "");
			String fields = getParamS(servletparams.P_FIELDS, "");
			String template = getParamS(servletparams.P_TEMPLATE, TAG_FRMFIELDSHTML_URL);
			WzdAPI wzdApi = new WzdAPI(dbName, tbName);
			wzdApi.createSQLTable(fields);
			dbUtil = new DBUtil(DMSService.DBName);
			if (dbUtil.doesTableExistWithCache(tbName)) {
				AppAPI dmsApplication = new AppAPI(DMSService.DMS_APPLICATION_NAME);
				TableAPI table = new TableAPI(dbName, tbName);
				dmsApplication.assignTable(table);
				DmsStaticData.getInstance().reloadTables();

				for (RoleAPI role : dmsApplication.getRoles()) {
					role.assignTable(table, true, true, true, true);
				}
				Url url = new Url(TAG_SHOWPAGE);
				url.setParameter("Template", template);
				url.setParameter(TAG_USEFM, "yes");
				url.addParameter("DBName", dbName);
				url.addParameter("DBTable", tbName);
				url.addParameter("TableName", tbName);
				url.addParameter(TAG_TARGET, "main");
				url.addParameter(TAG_SERVLETNAME, "UpdateSqlTableDesc");
				processRedirect(url.toString().substring(0, url.toString().length() - 1));
			}
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getdocumentlockedinfo DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	/**
	 * Save record with filing plan
	 */
	public void cmd_savenodeidforplan() {
		try {
			String nodeId = getParamS("nodeId", "");

			if (!StringUtils.isEmpty(nodeId)) {
				CurrentESSession.setAttribute(DmsSessionVariables.RECORD_PLAN_NODEID, nodeId);
				processJsonO(new JSONObject());
			}

		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN savenodeidforplan DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}

	}

	/**
	 * Create The Links Tree on Record on Double Click
	 * 
	 */

	public void cmd_linkstree() {
		DmsLinkManager dmsLinkManager = null;
		try {
			String hdsDataListKey = getParamS("hdsListRecord", "");
			boolean isFirst = getParamB("first", false);
			String nodeParent = getParamS("nodeParent", "");

			dmsLinkManager = new DmsLinkManager();

			processJsonA(dmsLinkManager.getLinkAttachmentsForJSTree(hdsDataListKey, isFirst, nodeParent));
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_linksTree DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	public void cmd_mergepdf() {
		HttpServletResponse response = null;
		DmsDocumentManagerExt documentManager = null;
		JSONArray mergeItemsArray = null;
		List<String> mergedItems = null;
		TmpFile file = null;
		try {

			String mergeItemList = getParamS("mergeItems", "");
			String itemId = getParamS("itemId", "");

			documentManager = new DmsDocumentManagerExt();

			mergeItemsArray = new JSONArray(mergeItemList);
			mergedItems = new ArrayList<String>();
			for (int i = 0; i < mergeItemsArray.length(); i++) {
				mergedItems.add(mergeItemsArray.getString(i));
			}
			
			file = TmpFile.createNew("merged" , ".pdf" , true);
			FileOutputStream outputStream = new FileOutputStream(file.getFileObject());
			String[] mergedArray = mergedItems.toArray(new String[mergedItems.size()]);
			ESDocMerger.mergeFiles(mergedArray, null, clsStaticData.getContextPath(), outputStream,outputFormat.PDF);

			response = params.getRespObj();

			response.setContentType("application/octet-stream");
			response.setContentLength(Integer.valueOf(file.getFileObject().length() + ""));
			ServletOutputStream out = response.getOutputStream();
			response.setHeader("Content-Disposition", "inline; filename=" + "merged.pdf" + ";");

			// File fileOutput=new File(file.get(i).toString());
			FileInputStream inStream = new FileInputStream(file.getFileObject());

			IOUtils.copy(inStream, out);

			IOUtils.closeQuietly(inStream);

			file.delete();
			inStream.close();
			outputStream.close();
			out.flush();
			out.close();

		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_mergepdf DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}

	}

	public void cmd_downloadrecorddocuments() {
		HttpServletResponse response = null;
		TmpFile file = null;
		String selectItems = null;
		String docsDBName = null;
		ESDocAPI tmp = null;
		try {

			selectItems = getParamS("selectItems", "");
			docsDBName = getParamS("docsDBNAME", "");
			JSONArray selectItemsJsonArray = new JSONArray(selectItems);
			List<String> mergedItems = new ArrayList<String>();
			for (int i = 0; i < selectItemsJsonArray.length(); i++) {

				tmp = new ESDocAPI(docsDBName, selectItemsJsonArray.getString(i)); 
				
                TableDesc tbDesc = new TableDesc(tmp.getRecord().getDBName(), tmp.getRecord().getTableName());
                Vector<prfProfileAPI> prf = prfProfileAPI.getProfilesFromTBDesc(tmp.getRecord().getDBName(), tbDesc);
				
				mergedItems.add(tmp.getLatestRevision().getURIGETDOCS().toString());
				AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.downloadrecorddocuments.toString(), null,
						AuditTrailDbObject.getProfileUri(tmp.getRecord().getDBName(),
								prf.get(0).profile().getProfileCode(),
								tmp.getRecord().getRecordKey()),
						null, null);

			}
			String[] mergedArray = new String[mergedItems.size()]; 
			mergedArray = mergedItems.toArray(mergedArray);
			FileOutputStream outputStream = null;
			file = TmpFile.createNew("merged" , ".pdf" , true);			
			outputStream = new FileOutputStream(file.getFileObject());
			ESDocMerger.mergeFiles(mergedArray, null, clsStaticData.getContextPath(), outputStream,outputFormat.PDF);
			response = params.getRespObj();
			response.setContentType("application/octet-stream");
			response.setContentLength(Integer.valueOf(file.getFileObject().length() + ""));
			ServletOutputStream out = response.getOutputStream();
			response.setHeader("Content-Disposition", "inline; filename=" + "merged.pdf" + ";");

			// File fileOutput=new File(file.get(i).toString());
			FileInputStream inStream = new FileInputStream(file.getFileObject());

			IOUtils.copy(inStream, out);

			IOUtils.closeQuietly(inStream);

			file.delete();
			inStream.close();
			out.flush();
			outputStream.close();
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_downloadrecorddocuments DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	public void cmd_lockrecord() {
		try {

			String lockId = getParamS("lockId", "");
			DBLock dbLock = DBLock.getInstance(clsStaticData.dPortalDBName);

			dbLock.lockRecord(clsStaticData.dPortalDBName, "ESDMS_DEMO", "5");

		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_lockrecord DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}

	}

	public void cmd_getrecordversions() {
		try {
			String hdsDataLstId = getParamS("hdsDataLstId", "");
			DmsRecordManager recordMngr = new DmsRecordManager();
			JSONArray allVersions = new JSONArray();
			JSONObject singleVersion = null;

			processJsonO(recordMngr.getRecordsVersionsDataTable(params, hdsDataLstId));

		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getrecordversions DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	public void cmd_restorerecordversion() {
		try {
			JSONObject retJson = new JSONObject();

			String hdsDataLstId = getParamS("hdsDataLst", "");
			String versionMaj = getParamS("versionMaj", "");
			String versionMin = getParamS("versionMin", "");
			String versionMdf = getParamS("versionMdf", "");

			DmsRecordManager recordMngr = new DmsRecordManager();

			recordMngr.restoreRecordVersion(hdsDataLstId, versionMaj, versionMin, versionMdf);
			retJson.put("d", "1");

			processJsonO(retJson);

		} catch (DMSException e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_restorerecordversion DMSConnector Actions");
			processDMSError(e);
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_restorerecordversion DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	public void cmd_createnewversion() {
		try {
			String hdsDataLstId = getParamS("hdsDataLst", "");
			String versionMaj = getParamS("versionMaj", "");
			String versionMin = getParamS("versionMin", "");
			String versionMdf = getParamS("versionMdf", "");

			DmsRecordManager recordMngr = new DmsRecordManager();

			// recordMngr.restoreRecordVersion(DMSService.DBName,"2701","5\\\\\\\\\\\\\\1","1","0");
			recordMngr.addNewRecordVersion(DMSService.DBName, "2701", "51");

		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_createnewversion DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	public void cmd_getrecordpermission() {
		try {
			String hdsObjectDkey = getParamS("hdsObjectRight", "");
			DmsHdsRightManager dmsRightManager = new DmsHdsRightManager(DMSService.DBName);
			dmsRightManager.getObjectPermissionLevel(hdsObjectDkey);

		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getrecordpermission DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	public void cmd_getnoderights() {
		try {
			String nodeId = getParamS("nodeId", "");
			DmsHdsRightManager dmsRightManager = new DmsHdsRightManager(DMSService.DBName);
			boolean[] rights = dmsRightManager.getBooleanNodeRights(nodeId);

			JSONObject jsonObjectRight = new JSONObject();

			jsonObjectRight.put(hdsTools.NodeRightLabel.R_COPY, rights[hdsNodeRight.infoRightsNode._cstNumCopy]);
			jsonObjectRight.put(hdsTools.NodeRightLabel.R_WRITE, rights[hdsNodeRight.infoRightsNode._cstNumWrite]);
			jsonObjectRight.put(hdsTools.NodeRightLabel.R_READ, rights[hdsNodeRight.infoRightsNode._cstNumRead]);
			jsonObjectRight.put(hdsTools.NodeRightLabel.R_RIGHTS, rights[hdsNodeRight.infoRightsNode._cstNumRights]);
			jsonObjectRight.put(hdsTools.NodeRightLabel.R_DEL, rights[hdsNodeRight.infoRightsNode._cstNumDelete]);
			jsonObjectRight.put(hdsTools.NodeRightLabel.R_MOVE, rights[hdsNodeRight.infoRightsNode._cstNumMove]);
			jsonObjectRight.put(hdsTools.NodeRightLabel.R_LINK, rights[hdsNodeRight.infoRightsNode._cstNumLinkNode]);
			jsonObjectRight.put(hdsTools.NodeRightLabel.R_LINKOBJ,
					rights[hdsNodeRight.infoRightsNode._cstNumLinkObject]);

			processJsonO(jsonObjectRight);

		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getnoderights DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	public void cmd_getrecordrights() {
		try {
			String hdsObjectDkey = getParamS("hdsObjectRight", "");
			DmsHdsRightManager dmsRightManager = new DmsHdsRightManager(DMSService.DBName);
			boolean[] rights = dmsRightManager.getBooleanObjectRights(hdsObjectDkey);

			JSONObject jsonObjectRight = new JSONObject();

			jsonObjectRight.put(hdsTools.ObjectRightLabel.R_COPY, rights[hdsObjectRight.infoRightsObject._cstNumCopy]);
			jsonObjectRight.put(hdsTools.ObjectRightLabel.R_WRITE,
					rights[hdsObjectRight.infoRightsObject._cstNumWrite]);
			jsonObjectRight.put(hdsTools.ObjectRightLabel.R_READ, rights[hdsObjectRight.infoRightsObject._cstNumRead]);
			jsonObjectRight.put(hdsTools.ObjectRightLabel.R_RIGHTS,
					rights[hdsObjectRight.infoRightsObject._cstNumRights]);
			jsonObjectRight.put(hdsTools.ObjectRightLabel.R_DEL, rights[hdsObjectRight.infoRightsObject._cstNumDelete]);
			jsonObjectRight.put(hdsTools.ObjectRightLabel.R_MOVE, rights[hdsObjectRight.infoRightsObject._cstNumMove]);

			processJsonO(jsonObjectRight);

		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getrecordrights DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	public void cmd_autosuggest() {
		try {
			DMSSearch dmsSear = new DMSSearch();
			String searchTerm = getParamS("term", "");
			String suggestType = getParamS("type", SUGG_TYPE.INFIX.toString());

			String suggesetrIndex = StringUtils.EMPTY;
			String dictionary = StringUtils.EMPTY;

			ServiceImpl dmsService = (ServiceImpl) clsStaticData._serviceManager
					.getService(DMSService.DMS_SERVICE_NAME);

			String suggesterIndexName = dmsService.getParamValue(ParameterNames.SOLR_SUGGESTER_INDEX);

			JSONObject suggesterJson = new JSONObject(suggesterIndexName);

			suggesetrIndex = suggesterJson.getString("suggesterIndex");
			if (suggestType.equals(SUGG_TYPE.INFIX.toString())) {
				dictionary = suggesterJson.getString("lookupImplAnalyzingInfix");
			} else if (suggestType.equals(SUGG_TYPE.FUZZY.toString())) {
				dictionary = suggesterJson.getString("lookupImplFuzzySuggester");
			}
			String suggestions = dmsSear.getSuggustions(params, searchTerm, suggesetrIndex, dictionary, false);
			JSONObject returnJSON = new JSONObject(
					suggestions);
			JSONArray retJsonArray = new JSONArray();

			JSONArray terms = returnJSON.getJSONObject("suggest").getJSONObject(dictionary).getJSONObject(ClientUtils.escapeQueryChars(searchTerm).replace("\\ ", " ") )
					.getJSONArray("suggestions");
			String aTerm;
			for (int i = 0; i < terms.length(); i++) {
				aTerm = terms.getJSONObject(i).getString("term");
				/*
				 * if (aTerm.length() > 70) retJsonArray.put(aTerm.substring(0 ,
				 * 70)); else retJsonArray.put(aTerm);
				 */
				if (aTerm.contains("<b>"))
					for (String mark : dmsSear.getMarkedTextLists(aTerm, "<b>", "</b>", 3, 3)) {
						if (retJsonArray.length() < 12) {

							JSONObject retObj = new JSONObject();
							String value = mark.replace("... ", "");
							value = value.replace(" ...", "");
							value = value.replace("<b>", "");
							value = value.replace("</b>", "");
							retObj.put("value", value);
							retObj.put("label", i + "  " + mark);
							retJsonArray.put(retObj);
						}
					}

			}
			processJsonA(retJsonArray);
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_autosuggest DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}

	/**
	 * http://localhost:8080/es/DMSC?s_cmd=migrateprofile&profileCode=MIG
	 */
	public void cmd_migrateprofile() {
		try {
			String profileCode = getParamS("profileCode", "");
			DmsMigrationThread dmsMigrationThread = new DmsMigrationThread(DmsMigrationThread.MIGRATE_RECORD_PROFILE, profileCode);
			dmsMigrationThread.start();
			} catch (Exception e) {
				e.printStackTrace();
				clsStaticData.tra.error("error in migration");
				processDMSError(new DMSException(DMS_ERROR.ERROR));
			}	

	}
	
	public void cmd_migrateallprofiles() {
		try {
			DmsMigrationThread dmsMigrationThread = new DmsMigrationThread(DmsMigrationThread.MIGRATE_ALL_RECORD);
			dmsMigrationThread.start();
			} catch (Exception e) {
				e.printStackTrace();
				clsStaticData.tra.error("error in migration");
				processDMSError(new DMSException(DMS_ERROR.ERROR));
			}	

	}
	
	public void cmd_migratenodeprofiles()
	{

		try {
			DMSMigrationManager dmsMigrationManager = new DMSMigrationManager();
			dmsMigrationManager.migrateNodeContentType();
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("error in migration");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}		
	}
	
    public void cmd_createcsdocs() throws Exception
    {
        	Map<String, Vector<String>> ht = new HashMap<String, Vector<String>>();
    		SqlTool.selectToMapOfVectors("dPortal", "SELECT DKEY, DBNAME, TABLENAME, RECORDKEY FROM CSDOCS WHERE DBNAME = 'DMS' AND CURRENT_VERSION = 'true' AND TABLENAME = 'Maintenance_Contracts'", ht  );
        	for (String key : ht.keySet())
        	{
        		es.cls.coreext.definitions.DBObject tmpObject = null;
        		tmpObject = new es.cls.coreext.definitions.DBObject(ht.get(key).get(1), ht.get(key).get(2), ht.get(key).get(3), false);
        		for(ESDocAPI docApi : tmpObject.getAttachedFiles())
        		{
				if (!docApi.getLatestRevision().getFile().exists())
				{
					if(!docApi.getLatestRevision().getFile().getParentFile().exists())
					{
						docApi.getLatestRevision().getFile().getParentFile().mkdirs();
					}
					PrintWriter writer = new PrintWriter(docApi.getLatestRevision().getFile(), "UTF-8");
					writer.println("The first line");
					writer.println("The second line");
					writer.close();

				}
        		}
					
        	}
        	
        	processJsonO(new JSONObject());

    	
    }
    
    public void cmd_cleanupcsdocs() throws Exception
    {
		try {
			DmsMigrationThread dmsMigrationThread = new DmsMigrationThread(DmsMigrationThread.CLEANUP_CSDOCS);
			dmsMigrationThread.start();
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("error in migration");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}	
    }
    
    public void cmd_test() throws Exception
    {
		try {
			DBObject object = new DBObject("dPortal","ESDMS_DEMO", "190", false, null);
			ESDocAPI[] attachedFiles = object.getAttachedFiles();
			if(null != attachedFiles && attachedFiles.length > 0)
			{
				
				for(ESDocAPI doc : attachedFiles)
				{
					File directory = new File("E:\\docs\\"+doc.getDoc().getLatestRevision().getDocPath());
					if(!directory.exists())
					{
						directory.mkdirs();
					}
					System.out.println(doc.getFile().renameTo(new File(directory,doc.getDocName())));
				}				
			}
			

			
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("error in migration");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}    	
    }
	
	public void cmd_testfilter()
	{
		String filteredQuery = StringUtils.EMPTY;
		try {
			filteredQuery = ESASQL.getFilteredSQLQuery(params , "DMS" , "ACTIONREPORT" , " SELECT * FROM HDSDATALST HDSDATALST JOIN ACTIONREPORT ACTIONREPORT ON HDSDATALST.OBJ_DKEY = ACTIONREPORT.ACTIONREPORT_ID AND HDSDATALST.OBJ_TABLENAME = 'ACTRPT'" , new prfProfileAPI("ACTRPT") , "hds");
			System.out.println(filteredQuery);
	        
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
    
	/**
	 * http://localhost:8080/es/DMSC?s_cmd=migrateprofile&profileCode=MIG
	 */
	public void cmd_migrateprofiledocument() {
		try {
			String profileCode = getParamS("profileCode", "");
			DmsMigrationThread dmsMigrationThread = new DmsMigrationThread(DmsMigrationThread.MIGRATE_DOCUMENT_PROFILE,
					profileCode);
			dmsMigrationThread.start();
		} catch (Exception e) {
			e.printStackTrace();
			clsStaticData.tra.error("error in migration");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}

	}
	
	public void cmd_viewmerged() {
		DmsDocumentManagerExt documentManager = null;
		DmsRecordManager recordManager = null;
		HttpServletResponse response = null;
		TmpFile file = null;
		String selectItems = null;
		HdsDataListDbObject hdsObj = null;
		try {

			selectItems = getParamS("selectItems", "");
			recordManager = new DmsRecordManager();
			JSONArray selectItemsJsonArray = new JSONArray(selectItems);
			List<String> mergedItems = new ArrayList<String>();
			for (int i = 0; i < selectItemsJsonArray.length(); i++) {
//				hdsObj = new HdsDataListDbObject(selectItemsJsonArray.getString(i));
//				DmsContentTypeObject dmsContentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
//						.get(hdsObj.getObjTablename());
//				List<ESDocAPI> files = null;
//				if (dmsContentType.getType().equals(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD)) {
//					files = recordManager.getRecordDocs(hdsTools.T_HDSDATALST.TableName, selectItemsJsonArray.getString(i), null);
//					for (ESDocAPI singleFile : files) {
//						mergedItems.add(singleFile.getLatestRevision().getURIGETDOCS().toString());
//					}
//				} else {
//					files = recordManager.getRecordDocs(hdsTools.T_HDSDATALST.TableName, hdsObj.getObjDkey(), null);
//					if(files != null && !files.isEmpty())
//					{
//						mergedItems.add(files.get(0).getLatestRevision().getURIGETDOCS().toString());						
//					}
//				}
//				AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.downloadrecorddocuments.toString(), hdsObj.getNodeId(),
//				AuditTrailDbObject.getProfileUri(hdsObj.getObjDbname(),hdsObj.getObjTablename(),hdsObj.getObjDkey()), null, null);
				String countCsDocs = SqlTool.selectOneString("dPortal", "select count(1) from csdocs where dkey = " + selectItemsJsonArray.getString(i));
				if(!"0".equals(countCsDocs)) {
					ESDocAPI esdoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + selectItemsJsonArray.getString(i));
					mergedItems.add(esdoc.getLatestRevision().getURIGETDOCS().toString());
				}
			}
			if(mergedItems.size() > 0) {
				FileOutputStream outputStream = null;
				TmpFile tmpfile = null;
				tmpfile = TmpFile.createNew("merged" , ".pdf" , true);
				outputStream = new FileOutputStream(tmpfile.getFileObject());
				String[] a = new String[mergedItems.size()]; 
				a = mergedItems.toArray(a);
				ESDocMerger.mergeFiles(a, null, clsStaticData.getContextPath(), outputStream,outputFormat.PDF);
				
				processJsonO(new JSONObject("{fileUrl:'" + tmpfile.getURL(new ESToken(CurrentESSession.getUserCode(), "test")) + "'}"));
				outputStream.close();
			}
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_viewmerged DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}
	
	public void cmd_printdocuments() {
		DmsDocumentManagerExt documentManager = null;
		DmsRecordManager recordManager = null;
		HttpServletResponse response = null;
		TmpFile file = null;
		String selectItem = null;
		HdsDataListDbObject hdsObj = null;
		try {

			selectItem = getParamS("selectItem", "");
			recordManager = new DmsRecordManager();
			JSONArray selectItemsJsonArray = new JSONArray(selectItem);
			List<String> mergedItems = new ArrayList<String>();
			for (int i = 0; i < selectItemsJsonArray.length(); i++) {

				hdsObj = new HdsDataListDbObject(selectItemsJsonArray.getString(i));

				List<ESDocAPI> files = null; 
				files = recordManager.getRecordDocs(hdsTools.T_HDSDATALST.TableName,
						hdsObj.getObjDkey(), null);
				for(ESDocAPI docAPI: files)
				{
					mergedItems.add(docAPI.getLatestRevision().getURIGETDOCS().toString());
				}
				

			}


			FileOutputStream outputStream = null;
			TmpFile tmpfile = null;
			tmpfile = TmpFile.createNew("merged" , ".pdf" , true);
			outputStream = new FileOutputStream(tmpfile.getFileObject());
			String[] a = new String[mergedItems.size()]; 
			a = mergedItems.toArray(a);
			ESDocMerger.mergeFiles(a, null, clsStaticData.getContextPath(), outputStream,outputFormat.PDF);
			processJsonO(new JSONObject("{fileUrl:'" + tmpfile.getURL(new ESToken(CurrentESSession.getUserCode(), "test")) + "'}"));
			outputStream.close();

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_printdocuments DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}		
	
	public void cmd_workspacefilter()
	{
		try
		{
			String nodeId = getParamS("NODEID", "");
			//
			DmsHdsRightManager hdsRight = new DmsHdsRightManager(DMSService.DBName);
			String url = params.getReqObj().getRequestURL().toString()+"?"+params.getReqObj().getQueryString();
			Set<String> allowedMenus = DmsMenuHelper.getMenuAllowedMenuList(hdsRight.getNodePermissionLevel(nodeId));
			MenuAPI scanMenu = new MenuAPI("ES-DMS-C-ScanOn");
			MenuAPI uploadMenu = new MenuAPI("ES-DMS-C-UploadOn");
			if(allowedMenus.contains(new Long (uploadMenu.getMenu().getMenuID()).toString()))
			{
				url +="&showUpload=true";
			}
			if(allowedMenus.contains(new Long (scanMenu.getMenu().getMenuID()).toString()))
			{
				url +="&showScan=true";
			}			
			url = url.replace("DMSC?", "GetDMSRecords?");
			processRedirect(url);
		}
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN workspacefilter DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}
	
	public void cmd_migratesolr() throws Exception{
		DMSModifyFcts modify = null;
		String sqlStr = "";
		DBUtil dbUtil = null;
		try
		{
			dbUtil = new DBUtil();
			ObjectsFactory<HdsDataListDbObject> hdsFactory = new ObjectsFactory<HdsDataListDbObject>(HdsDataListDbObject.class, "DMS", hdsTools.T_HDSDATALST.TableName);
			ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
			Map<String, Vector<String>> map = new HashMap<String, Vector<String>>();
			//ObjectList<HdsDataListDbObject> hdsList = hdsFactory.list("SELECT * FROM HDSDATALST WHERE OBJ_TABLENAME IN ('Attach', 'OUTINBX','OUTBOX','OIBRCH') AND DKEY NOT IN (SELECT HDSLST_DKEY FROM DMS_METASEARCH)", null);
			
			int totalCount = SqlTool.selectOneInteger("DMS", "SELECT COUNT(1) FROM HDSDATALST WHERE DKEY NOT IN (SELECT HDSLST_DKEY FROM DMS_METASEARCH)");
			//Map<String, String> map = SqlTool.selectFirstAndSecondColumnToMap("DMS", );
			clsStaticData.tra.error("hdsList size"+totalCount);
			ESSession essession = CurrentESSession.createAndLoadUser(ESSession.RUNAS_BATCH, ESSession.RUNMODE_BACKGROUND, null, CurrentESSession.getUserCode());
			CurrentESSession.set(essession);
			clsStaticData.tra.error("session changed");
			String profileCode = StringUtils.EMPTY;
			String identifier = StringUtils.EMPTY;
			modify = new DMSModifyFcts(arrerr);
			DmsContentTypeObject profileObject = null;
			TableDesc profileTable = null;
			long lBegin = System.currentTimeMillis();
			int count = 0;
			
			while (count <totalCount)
			{
//				if(count %10000 == 0 || count == (totalCount-1))
//				{
					if(dbUtil.getJDBCDriverInfo().isSqlServer()){
						sqlStr = "SELECT top 10000 DKEY, OBJ_TABLENAME, OBJ_DKEY FROM HDSDATALST WHERE DKEY NOT IN (SELECT HDSLST_DKEY FROM DMS_METASEARCH) ORDER BY DKEY";
					}
					else{
						sqlStr = "SELECT DKEY, OBJ_TABLENAME, OBJ_DKEY FROM HDSDATALST WHERE DKEY NOT IN (SELECT HDSLST_DKEY FROM DMS_METASEARCH) AND ROWNUM < 10000 ORDER BY DKEY";
					}
					
					map = new HashMap<String, Vector<String>>();
					map = SqlTool.selectToMapOfVectors("DMS", sqlStr , map);
					for(Entry<String , Vector<String> > object : map.entrySet())
					{
						clsStaticData.tra.error("updating count: "+count);
						profileCode = object.getValue().get(1);
						identifier = object.getValue().get(2);
						profileObject = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(profileCode);
						profileTable = new TableDesc(profileObject.getTableId());
						DMSObject metadataObject= null;
						try
						{
							metadataObject = new DMSObject(profileTable.getTableName(), identifier, false); 
						}
						catch (Exception e) {
							metadataObject  = null;
						}
						
								
						if(metadataObject!= null && metadataObject.exists())
						{
							DmsMetaSearchDbObject metaSearch = new DmsMetaSearchDbObject(); 
			                metaSearch.setHDSLST_DKEY(object.getKey());
			                metaSearch.setCHKOUT_METADATA(metadataObject.getFullSearchJson().toString());
			                metaSearch.setSEARCH_METADATA(metadataObject.getFullSearchString());
			                metaSearch.setCHKIN_METADATA("");
			                metaSearch.save(modify);							
						}

		                count++;
		                if(count %1000 == 0 && count != 0)
		                {
		                	clsStaticData.tra.error("commit:"+count/1000);
		                    modify.doSignJob();
		                    modify.commitDBUtilPool();
		                    long lEnd = System.currentTimeMillis();
		                    modify.doJobOnCommit(lEnd-lBegin);
		                    lBegin = System.currentTimeMillis();
		                }
					}					
//				}
			}
			

			clsStaticData.tra.error("final commit");
            modify.doSignJob();
            modify.commitDBUtilPool();
            long lEnd = System.currentTimeMillis();
            modify.doJobOnCommit(lEnd-lBegin);
			

		}
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN migratesolr DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
		finally
        {
			if(null!=dbUtil)
			{
				dbUtil.close();
			}
             if(modify != null)
             {
          	  modify.close();
          	  modify.closeDBUtilPool();
             }
             
        }
	}	
	
	public void cmd_filldashboardata(){
		DBUtil dbUtil = null;
		try{
			dbUtil = new DBUtil("DMS");
			String usercode = CurrentESSession.getUserCode();
			String language = CurrentESSession.getAttributeString("language1", "");
			JSONObject jObj = new JSONObject();
			JSONArray jStatistics = new JSONArray();
			JSONArray jChart = new JSONArray();
			JSONObject attributeObj;
			JSONObject obj;
			
			JSONObject dfltDocMonth = new JSONObject();
			dfltDocMonth.put("Title", clsStaticData.transKeyWord("Created Documents", language));
			dfltDocMonth.put("Type", "bar");
			dfltDocMonth.put("Color", "#32a087");
			dfltDocMonth.put("Position", "thirdElem");
			dfltDocMonth.put("Size", "col-lg-12 col-md-12");
			dfltDocMonth.put("Data", new DMSDashboard().getAllDocCountByUserCodeAndMonth(usercode, true,false));
			
			JSONObject noDfltDocMonth = new JSONObject();
			noDfltDocMonth.put("Title",  clsStaticData.transKeyWord("Created Records", language));
			noDfltDocMonth.put("Type", "bar");
			noDfltDocMonth.put("Color", "#9acfee");
			noDfltDocMonth.put("Position", "thirdElem");
			noDfltDocMonth.put("Size", "col-lg-12 col-md-12");
			noDfltDocMonth.put("Data", new DMSDashboard().getAllDocCountByUserCodeAndMonth(usercode, false,false));
			
			
			JSONObject noDfltDocPagesMonth = new JSONObject();
			noDfltDocPagesMonth.put("Title",  clsStaticData.transKeyWord("no of pages", language));
			noDfltDocPagesMonth.put("Type", "bar");
			noDfltDocPagesMonth.put("Color", "#4eb1e1");
			noDfltDocPagesMonth.put("Position", "thirdElem");
			noDfltDocPagesMonth.put("Size", "col-lg-12 col-md-12");
			noDfltDocPagesMonth.put("Data", new DMSDashboard().getAllDocCountByUserCodeAndMonth(usercode, false,true));
			
			
			
			JSONArray dfltChart = new JSONArray();
			dfltChart.put(dfltDocMonth);
			dfltChart.put(noDfltDocMonth);
			dfltChart.put(noDfltDocPagesMonth);
			JSONObject dfltChartObject = new JSONObject();
			dfltChartObject.put("Title",clsStaticData.transKeyWord("Created Documents Per Month", language) );
			dfltChartObject.put("Data", dfltChart);
			dfltChartObject.put("Position", "thirdElem");
			dfltChartObject.put("Size", "col-lg-12 col-md-12");
			dfltChartObject.put("MultiDataSet", true);
			
			JSONObject dfltDoc = new JSONObject();
			JSONArray dfltDocAttributes = new JSONArray();
			dfltDoc.put("Title", clsStaticData.transKeyWord("Created Documents", language));
			dfltDoc.put("Total", new DMSDashboard().getAllDocCountByUserCode(usercode,true,false));
			dfltDoc.put("Icon", "file");
			dfltDoc.put("Color", "color1");
			attributeObj = new JSONObject();
			attributeObj.put("Name", clsStaticData.transKeyWord("FromCurrentMonth", language) );
			obj = dfltDocMonth.getJSONArray("Data").getJSONObject(dfltDocMonth.getJSONArray("Data").length()-1);
			if(obj.has("Count"))
				attributeObj.put("Value", obj.getString("Count"));
			else
				attributeObj.put("Value", "0");
				
			dfltDocAttributes.put(attributeObj);
			dfltDoc.put("Attributes", dfltDocAttributes);
			dfltDoc.put("Position", "firstElem");
			dfltDoc.put("Size", "col-lg-12 col-md-12");
			
			JSONObject noDfltDoc = new JSONObject();
			JSONArray noDfltDocAttributes = new JSONArray();
			noDfltDoc.put("Title",  clsStaticData.transKeyWord("Created Records", language));
			noDfltDoc.put("Total", new DMSDashboard().getAllDocCountByUserCode(usercode,false,false));
			noDfltDoc.put("Icon", "file");
			noDfltDoc.put("Color", "color2");
			attributeObj = new JSONObject();
			attributeObj.put("Name",clsStaticData.transKeyWord("FromCurrentMonth", language) );
			obj = noDfltDocMonth.getJSONArray("Data").getJSONObject(noDfltDocMonth.getJSONArray("Data").length()-1);
			if(obj.has("Count"))
				attributeObj.put("Value", obj.getString("Count"));
			else
				attributeObj.put("Value", "0");
			noDfltDocAttributes.put(attributeObj);
			noDfltDoc.put("Attributes", noDfltDocAttributes);
			noDfltDoc.put("Position", "firstElem");
			noDfltDoc.put("Size", "col-lg-12 col-md-12");
			
			
			
			JSONObject noOfDocPages = new JSONObject();
			JSONArray noOfDocPagesAttributes1 = new JSONArray();
			noOfDocPages.put("Title",  clsStaticData.transKeyWord("no of pages", language));
			noOfDocPages.put("Total", new DMSDashboard().getAllDocCountByUserCode(usercode,false,true));
			noOfDocPages.put("Icon", "file");
			noOfDocPages.put("Color", "color3");
			attributeObj = new JSONObject();
			attributeObj.put("Name",clsStaticData.transKeyWord("FromCurrentMonth", language) );
			obj = noDfltDocPagesMonth.getJSONArray("Data").getJSONObject(noDfltDocPagesMonth.getJSONArray("Data").length()-1);
			if(obj.has("Count"))
				attributeObj.put("Value", obj.getString("Count"));
			else
				attributeObj.put("Value", "0");
			noOfDocPagesAttributes1.put(attributeObj);
			noOfDocPages.put("Attributes", noOfDocPagesAttributes1);
			noOfDocPages.put("Position", "firstElem");
			noOfDocPages.put("Size", "col-lg-12 col-md-12");
			
			jStatistics.put(dfltDoc);
			jStatistics.put(noDfltDoc);
			jStatistics.put(noOfDocPages);
			jChart.put(dfltChartObject);
			
			//Recent Files
			JSONObject recentFilesObject = new JSONObject();
			recentFilesObject.put("Title",clsStaticData.transKeyWord("Recent Files", language) );
			recentFilesObject.put("Data", new DMSDashboard().getRecentFilesData(dbUtil,"RecentFiles"));
			recentFilesObject.put("Position", "secondElem");
			recentFilesObject.put("Size", "col-lg-12 col-md-12");
			recentFilesObject.put("Color", "#6c757d");
			jObj.put("RecentFiles", recentFilesObject);
			
			//Recent Opened Files
			JSONObject recentOpenedFilesObject = new JSONObject();
			recentOpenedFilesObject.put("Title",clsStaticData.transKeyWord("Recent Opened Files", language) );
			recentOpenedFilesObject.put("Data", new DMSDashboard().getRecentFilesData(dbUtil,"RecentOpenedFiles"));
			recentOpenedFilesObject.put("Position", "fourthElem");
			recentOpenedFilesObject.put("Size", "col-lg-12 col-md-12");
			recentOpenedFilesObject.put("Color", "#6c757d");
			jObj.put("RecentOpenedFiles", recentOpenedFilesObject);
			
			jObj.put("Statistic", jStatistics);
			jObj.put("Chart", jChart);
			processJsonO(jObj);
		}
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN fillDashboarData DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
		finally
		{
			if(null!=dbUtil)
			{
				dbUtil.close();
			}
		}
	}
	
	public void cmd_getaudittrailreport() {
		DmsAuditTrailManager dmsAuditTrailManager = null;
		String tableName = getParamS("TableName", "");
		String dateFrom = getParamS("dateFrom", "");
		String dateTo = getParamS("dateTo", "");
		String userId = getParamS("userId", "");
		String prfCode = getParamS("prfCode", "");
		String actionName = getParamS("actionName", "");
		String dkey = getParamS("dkey", "");
		String filter = StringUtils.EMPTY;
		SimpleDateFormat initialFormatter = new SimpleDateFormat("dd/MM/yyyy");
		SimpleDateFormat initialParser = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
		try {
			String orderColumnData = DataTablesParam.getOrderColumnData(params, 0);
			
			String searchValue = "";

			if(!dateFrom.isEmpty() && !dateFrom.equals("undefined"))
			{
				Date dateFromDate = initialFormatter.parse(dateFrom);
				String parsedDateFrom = initialParser.format(dateFromDate);
				filter += " ACTION_DATE >= CAST('" + parsedDateFrom+"' AS DATETIME)";

			}
			if(!dateTo.isEmpty() && !dateTo.equals("undefined"))
			{
				
				Date dateToDate = initialFormatter.parse(dateTo);
				
				String parsedDateTo = initialParser.format(dateToDate);
				parsedDateTo = parsedDateTo.replace("00:00:00.000", "23:59:59.999");
				if(!filter.isEmpty())
				{
					filter += " AND ";
				}
				filter += " ACTION_DATE <= CAST('" + parsedDateTo+"' AS DATETIME)";

			}
			if(!userId.isEmpty() && !userId.equals("undefined"))
			{
				if(!filter.isEmpty())
				{
					filter += " AND ";
				}
				filter += " ACTION_USER = "+userId;

			}
			if(!prfCode.isEmpty() && !prfCode.equals("undefined"))
			{
				if(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode))
				{
					DmsContentTypeObject contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
					prfProfileAPI profileAPI = new prfProfileAPI(prfCode);
					
					if(!filter.isEmpty())
					{
						filter += " AND ";
					}
					filter = "( REC_PRFCODE = N'"+profileAPI.profile().getProfileLabel()+"'" ;
					filter += " OR REC_PRFCODE2 = N'"+profileAPI.profile().getProfileLabel() +"'" ;
					filter += " OR CTTYPE_ID = "+contentType + ")";
				} 

			}
			
			if(!actionName.isEmpty() && !actionName.equals("undefined"))
			{
				if(!filter.isEmpty())
				{
					filter += " AND ";
				}
				filter += " ACTION_NAME= '"+actionName+"'";

			}
			if(!dkey.isEmpty() && !dkey.equals("undefined"))
			{
				if(!filter.isEmpty())
				{
					filter += " AND ";
				}
				filter = "( REC_DKEY = "+dkey ;
				filter += " OR REC_DKEY2 = "+dkey+")" ;

			}
			
			Map<String, String> orderMap = new HashMap<String, String>();

			if (DataTablesParam.getOrderColumnData(params, 0).contains("^")) {
				orderMap.put(orderColumnData.replace("^", "."), DataTablesParam.getOrderDir(params, 0));

			} else {
				orderMap.put(orderColumnData, DataTablesParam.getOrderDir(params, 0));
			}

			dmsAuditTrailManager = new DmsAuditTrailManager();
			
			processJsonO(dmsAuditTrailManager.getAuditTrailReport(params, tableName, filter, orderMap, searchValue));
			// processJsonO(dmslnkMngr.getLinkedDocumentsRecords(params,
			// hdsTools.T_HDSDATALST.TableName));

		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getaudittrailreport DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}	
	
	public void cmd_testversion() {
		try {
//			DMSObject object = new DMSObject("NEWDOC","65");
			//DMSObject object2 = new DMSObject("NEWDOC");
			//object2.setAttribute("LABEL", "");
			//RecordExt clsRec = new RecordExt("DMS" , "NEWDOC");
			//Record clsRec = new Record("DMS" , "NEWDOC");
			prfProfileAPI profile = new prfProfileAPI("NEWDOC");
			DMSObject object2 = new DMSObject("NEWDOC");
			object2.setAttribute("LABEL", " ");

			//clsRec.addRecord(new Hashtable<String, Object>(),new UpdateLinksAndFT());
			//clsRec.execute();
			//
			
			object2.save(profile,"hds");
			System.out.println(object2.getID());
			
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_testversion DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		} 
		
	}
	
	public void cmd_accessrecyclebin()
	{
		String recycleBinKey = getParamS("recycleBinKey", "");
		String tableName = StringUtils.EMPTY;
		String databaseName = StringUtils.EMPTY;
		String nodeId = StringUtils.EMPTY;
		String profileId = StringUtils.EMPTY;
		String titleLabel = "Record Label";
		String icon = "link";
		String documentInfoLabel = StringUtils.EMPTY;
		String createdBy = StringUtils.EMPTY;
		String createdOn = StringUtils.EMPTY;
		String checkedOut = StringUtils.EMPTY;
		String code = StringUtils.EMPTY;
		String hdsListRecord = StringUtils.EMPTY;
		String profileCode = StringUtils.EMPTY;
		String url = "?ShowPage=dummy&CSRFId=&s_cmd=workspacefilter&Template=apps/dms/templates/Properties/ViewRecordWorkSpace.html&DBName={0}&TableName={1}&choosenContent={2}&DocumentTitleLabel={3}&icon={4}&DocumentInfosLabel={5}&CreatedBy={6}&CreatedOn={7}&CheckedOutLabel=&NODEID={8}&Code={9}&hdsListRecord={10}&HideToolBar=true&nbAttachments={11}";
		String filledUrl = StringUtils.EMPTY;
		String internalFormat = "yyyyMMdd";
		String visibleFormat = "dd/MM/yyyy";
		try
		{
			DmsRecycleBinAction recycleBinRecord = new DmsRecycleBinAction(recycleBinKey);
			SimpleDateFormat internalDateFormat = new SimpleDateFormat(internalFormat);
			SimpleDateFormat visibleDateFormat = new SimpleDateFormat(visibleFormat);
			if(!recycleBinRecord.exists())
			{
				throw new IllegalArgumentException();
			}
			nodeId = recycleBinRecord.getStringAttribute(DmsRecycleBinAction.TABLE.NODE_TO, StringUtils.EMPTY);
			databaseName = DMSService.DBName;
			hdsListRecord = recycleBinRecord.getStringAttribute(DmsRecycleBinAction.TABLE.NODEID, StringUtils.EMPTY);
			HdsDataListDbObject hdsdatalstObject = new HdsDataListDbObject(hdsListRecord);
			if(!hdsdatalstObject.exists())
			{
				throw new IllegalArgumentException();
			}
			profileCode = hdsdatalstObject.getObjTablename();
			profileId = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(profileCode).getID();
			tableName = DmsStaticData.getInstance().getDmsTablesMap().get(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(profileCode).getTableId()).getTableName();
			//Date createdDate = internalDateFormat.parse(hdsdatalstObject.getDatecreat());
			documentInfoLabel = hdsdatalstObject.getDatecreat();
			createdOn = documentInfoLabel;
			createdBy = hdsdatalstObject.getUsercreat();
			code = hdsdatalstObject.getObjDkey();
			DmsLinkManager dmsLinkManager = new DmsLinkManager();
			Integer nbAttachments = dmsLinkManager.getAttachmentsCount(hdsTools.T_HDSDATALST.TableName, hdsListRecord);
			filledUrl = MessageFormat.format(url, databaseName, tableName, profileId, titleLabel, icon, documentInfoLabel, createdBy,createdOn, nodeId, code, hdsListRecord,nbAttachments.toString());

			processRedirect(params.getReqObj().getRequestURL()+filledUrl);
		}
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_accessrecyclebin DMSConnector Actions",e);
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
		
	}
	
	
	
	public void cmd_filldefaultdepartmentsession() throws Exception
	{
		UserAPI userAPI = new UserAPI(CurrentESSession.getUserCode());		
		Vector<RoleAPI> r = userAPI.getRoles();
		JSONArray jsonRet = new JSONArray();
		DBUtil dbUtil = null;
		int cntRole = 0;
		try{
			dbUtil = new DBUtil();
			String portalSchema = dbUtil.getDBShema();
			if(dbUtil.getJDBCDriverInfo().isSqlServer()){
				portalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
			}
			String defaultDeptexist = "false";
			String defaultDept = SqlTool.selectOneString("dPortal", "select DMS_DEFAULT_DEPT from csuser where usercode = '"+ CurrentESSession.getUserCode()+"'");
			if(defaultDept != null && !"".equals(defaultDept) && !"null".equals(defaultDept))
				defaultDeptexist = SqlTool.selectOneString("dPortal", "select case when count(1) > 0 then 'true' else 'false' end as defaultexist "
					+ "from csuser u, csuserroles ur where ur.userkey = u.dkey and u.USERCODE = '"+ CurrentESSession.getUserCode()+"' and ur.ROLEKEY = " +defaultDept);
			
			RoleAPI roleAPI =null;
			if(defaultDept != null && !"".equals(defaultDept) && !"null".equals(defaultDept) && "true".equals(defaultDeptexist)){
				roleAPI = new RoleAPI(Long.parseLong(defaultDept));
			}
			else{
				String integrationCts = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "Permission_Integrated_CTS", "");
				for (RoleAPI RoleAPI1  : r) {
					if (StringUtils.isNotBlank(RoleAPI1.getRole().getRoleAppName())) {
						if("true".equals(integrationCts))
						{
							cntRole = SqlTool.selectOneInteger("CTS", "select count(1) from CTS_ROLE_ORG where ROLE_NAME = '" + RoleAPI1.getRole().getRoleName() + "'"
									+ " and exists (select 1 from "+portalSchema+".csuserroles where rolekey = " + RoleAPI1.getRole().getRoleID() 
									+ " and userkey = "+ userAPI.getUser().getUserID() +" and DMS_ACCESS in ('1','true','TRUE'))");
							if (cntRole > 0) {
								roleAPI = RoleAPI1;
								continue;
							}
						}
						else{
							if (RoleAPI1.getRole().getRoleAppName().equals("DMS")) {
								roleAPI = RoleAPI1;
								continue;
							}
						}
					}
				}
			}
				
			if (roleAPI != null) {
					Hashtable roles = new Hashtable();
					roles.put("RoleKey", roleAPI.getRole().getRoleID());
					roles.put("RoleNameAR", roleAPI.getRole().getSuppField("DESCRIPTION_AR"));
					roles.put("RoleNameEN", roleAPI.getRole().getRoleDescr());
					jsonRet.put(roles);
					prepareSession(roleAPI.getRole().getRoleID()+"");
					//jsonRet.put("UserInfo",p.getDefaultDepartment());
			}
		}
		catch ( Exception e ){
			e.printStackTrace();
		} 
		finally
		{
			if(null!=dbUtil)
			{
				dbUtil.close();
			}
		}
		processJsonO(new org.json.JSONObject().put("userDepartment", jsonRet));
	}
	
	public void cmd_getdmsdepartments() throws Exception {
		UserAPI userAPI = new UserAPI(CurrentESSession.getUserCode());		
		Vector<RoleAPI> r = userAPI.getRoles();
		JSONArray jsonRet = new JSONArray();
		DBUtil dbUtil = new DBUtil();
		String integrationCts = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "Permission_Integrated_CTS", "");
		int cntRole = 0;
		
		String portalSchema = dbUtil.getDBShema();
		if(dbUtil.getJDBCDriverInfo().isSqlServer()){
			portalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
		}
		
		for (RoleAPI roleAPI : r) {
			if (StringUtils.isNotBlank(roleAPI.getRole().getRoleAppName())) {
				if("true".equals(integrationCts))
				{
					if (roleAPI.getRole().getRoleAppName().equals("CTS") && !"VIPRole".equals(roleAPI.getRole().getRoleName())) {
						cntRole = SqlTool.selectOneInteger("CTS", "select count(1) from CTS_ROLE_ORG where ROLE_NAME = '" + roleAPI.getRole().getRoleName() + "'"
								+ " and exists (select 1 from "+portalSchema+".csuserroles where rolekey = " + roleAPI.getRole().getRoleID()
								+ " and userkey = "+ userAPI.getUser().getUserID() 
								+" and DMS_ACCESS in ('1','true','TRUE'))");
						
						if (cntRole > 0) {
							Hashtable roles = new Hashtable();
							roles.put("RoleKey", roleAPI.getRole().getRoleID());
							roles.put("RoleNameAR", roleAPI.getRole().getSuppField("DESCRIPTION_AR"));
							roles.put("RoleNameEN", roleAPI.getRole().getRoleDescr());
							jsonRet.put(roles);
						}
					}
				}
				else{
					if (roleAPI.getRole().getRoleAppName().equals("DMS")) {
						Hashtable roles = new Hashtable();
						roles.put("RoleKey", roleAPI.getRole().getRoleID());
						roles.put("RoleNameAR", roleAPI.getRole().getSuppField("DESCRIPTION_AR"));
						roles.put("RoleNameEN", roleAPI.getRole().getRoleDescr());
						jsonRet.put(roles);
					}
				}
			}
		}
		dbUtil.close();
		processJsonO(new org.json.JSONObject().put("userDepartment", jsonRet));
	}

	public void cmd_saveuserdepartment() throws Exception{
		String data 		= getParamS("data", "");
		JSONObject jsonRet 	= new JSONObject();
		JSONObject jsonParam = new JSONObject(data);
		String defaultDepartment = jsonParam.get("defaultDepartment").toString();
		jsonRet = prepareSession(defaultDepartment);
		processJsonO(jsonRet);
	}
	
	public void cmd_saveuserdidepartment() throws Exception{
		String data 		= getParamS("data", "");
		JSONObject jsonParam = new JSONObject(data);
		String defaultDepartment = jsonParam.get("defaultDepartment").toString();
		SqlTool.execute("dPortal", "update csuser set DI_DEFAULT_DEPT = '"+ defaultDepartment 
				+"' where usercode = '"+ CurrentESSession.getUserCode()+"'");
	}
	
	public void cmd_filldidepartmentsession() throws Exception
	{
		String defaultDept = SqlTool.selectOneString("dPortal", "select DI_DEFAULT_DEPT from csuser "
															+ "where usercode = '"+ CurrentESSession.getUserCode()+"'");
		CurrentESSession.setAttribute("dmsUserDIDepartmentId", defaultDept);
		processString(defaultDept);
	}
	
	public JSONObject prepareSession(String dpt)
	{
		JSONObject jsonRet = new JSONObject();
		try {
			CurrentESSession.setAttribute("cts_db_type", "sqlserver");
			SqlTool.execute("dPortal", "update csuser set DMS_DEFAULT_DEPT = '"+ (new RoleAPI(Long.parseLong(dpt))).getRole().getRoleID() 
					+"' where usercode = '"+ CurrentESSession.getUserCode()+"'");
			SqlTool.execute("dPortal", "update csuser set DI_DEFAULT_DEPT = '"+ (new RoleAPI(Long.parseLong(dpt))).getRole().getRoleID() 
					+"' where usercode = '"+ CurrentESSession.getUserCode()+"' and DI_DEFAULT_DEPT is null");
			CurrentESSession.setAttribute("dmsUserDefaultDepartment", dpt);
			CurrentESSession.setAttribute("dmsUserDefaultDepartmentId", (new RoleAPI(Long.parseLong(dpt))).getRole().getRoleID());
			CurrentESSession.setAttribute("dmsUserDIDepartmentId", SqlTool.selectOneString("dPortal", "select DI_DEFAULT_DEPT from csuser where usercode = '"+CurrentESSession.getUserCode()+"'"));
			
			if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("en")){
		    	CurrentESSession.setAttribute("ctsUserLanguageForm", " ");
				CurrentESSession.setAttribute("ctsUserLanguageForm", "");
			}
		    else{
		    	CurrentESSession.setAttribute("ctsUserLanguageForm", "_AR");
	    	}
			
			
			int countAdmin = SqlTool.selectOneInteger("dPortal", "select count(1) from CSUSER U, CSUSERROLES UR, CSROLE R where ur.userkey = u.dkey and ur.ROLEKEY = r.dkey "
				+ " and r.NAME = 'DMS Admin' and  u.usercode = '"+CurrentESSession.getUserCode()+"'");
			boolean isAdmin = false;
			if(countAdmin > 0){
				isAdmin = true;
			}
			CurrentESSession.setAttribute("isAdmin", isAdmin);
			
			Map<String, String> privilegeMap = new HashMap<String, String>();
			privilegeMap = DocumentTypePrivilegeDbo.getPvgRoleLstByTblName();
			HashMap<String, CheckAllUtils> checkAllUtilsMap = new HashMap<String, CheckAllUtils>();
			checkAllUtilsMap = CheckAllCategoriesDbObject.getAllCategoriesForUser();
			String tmpFilter = StringUtils.EMPTY;
			String filter = StringUtils.EMPTY;
			if (checkAllUtilsMap != null && !checkAllUtilsMap.isEmpty()) {
				for (Entry<String, CheckAllUtils> tmpCheckAll : checkAllUtilsMap.entrySet()) {
					if (privilegeMap.containsKey(tmpCheckAll.getValue().getTableName())) {
						tmpFilter = privilegeMap.get(tmpCheckAll.getValue().getTableName());
						if (tmpFilter != null && !tmpFilter.isEmpty()) {
							filter = DmsQueries.IN_EXPRESSION + DmsQueries.OPENING_BRACKET + tmpFilter
									+ DmsQueries.CLOSING_BRACKET;
						} else {
							filter = DmsQueries.EQUAL_EXPRESSION
									+ CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId", "1");
						}
						if (tmpCheckAll.getValue().getCheckAll().equals("1")) {
							filter = " IS NOT NULL" + DmsQueries.OR_EXPRESSION + " 1=1";
						}
					} else {
						if (tmpCheckAll.getValue().getCheckAll().equals("1")) {
							filter = " IS NOT NULL" + DmsQueries.OR_EXPRESSION + " 1=1";
						} else {
							filter = DmsQueries.EQUAL_EXPRESSION + CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId", "1");
						}
					}
					CurrentESSession.setAttribute(tmpCheckAll.getValue().getTableName() + "_filter", filter);
				}
			}
		} catch (Exception e) {
			clsStaticData.tra.fatal(e.getMessage());
		}

		return jsonRet;
	}
	
	public void cmd_invitedocumenttypeprivilege() throws Exception{
		String data 		= getParamS("data", "");
		JSONObject jsonRet 	= new JSONObject();
		JSONObject jsonParam = new JSONObject(data);
		String fromOrg = jsonParam.get("fromOrg").toString();
		String toOrg = jsonParam.get("toOrg").toString();
		String catId = jsonParam.get("categoryChosen").toString();
		jsonRet.put("Result", DocumentTypePrivilegeDbo.insertDocPrivilege(fromOrg,toOrg,catId));
		processJsonO(jsonRet);
	}
	
	
	public void cmd_deleteprivilegebyid() throws Exception{
		String data 		= getParamS("data", "");
		JSONObject jsonRet 	= new JSONObject();
		JSONObject jsonParam = new JSONObject(data);
		String privilegeIds = jsonParam.get("privilegeIds").toString().replace("\"","'").replace("[","").replace("]","");
		jsonRet.put("d", DocumentTypePrivilegeDbo.deleteDocPrivilegeById(privilegeIds));
		processJsonO(jsonRet);
	}
	
	
	public void cmd_getcategorybyorganizationid() throws Exception{
		String data 		= getParamS("data", "");
		JSONObject jsonRet 	= new JSONObject();
		JSONObject jsonParam = new JSONObject(data);
		String orgId = jsonParam.get("fromOrg").toString();
		jsonRet.put("Category", DocumentTypePrivilegeDbo.getDocTypeByOrganizationId(orgId));
		processJsonO(jsonRet);
	}
	
	
	public void cmd_getpermissionlistbylistid() {
		DBUtil dbUtil = null;
		try {
			String tableName = params.getRequestParam("tableName" , "");
			String nodeId = params.getRequestParam("nodeId" , "");
			String objId = params.getRequestParam("objId" , "");
			String objTableName = params.getRequestParam("objTableName" , "");
			String searchValue = DataTablesParam.getSearchValue(params);
			String filter = StringUtils.EMPTY;
			String where = "";
			
			//TableAPI tbApi = new TableAPI(DMSService.DBName, "V_DMS_NODE_PERMISSIONS");
//			TableDesc tbApi  = new TableDesc(DMSService.DBName, "V_DMS_NODE_PERMISSIONS");
			TableDesc tbApi  = new TableDesc(DMSService.DBName, tableName);
		   if(searchValue != null && !searchValue.trim().isEmpty())
            {
             
			   filter+=(DmsQueries.OPENING_BRACKET);

             dbUtil = new DBUtil(DMSService.DBName);
             for(EsDbField field : tbApi.getMinFields())
             {
              filter+=(field.getName());
                    
              filter+=(DmsQueries.LIKE);
              if(dbUtil.getJDBCDriverInfo().isSqlServer())
              {
            	  filter+=("N'%" + StringEscapeUtils.escapeSql(searchValue.trim()) + "%'"); 
              }
              else
              {
            	  filter+=("'%" + StringEscapeUtils.escapeSql(searchValue.trim()) + "%'"); 
              }
              
              filter+=(DmsQueries.OR_EXPRESSION);
             }
             
             filter = filter.substring(0, filter.length() - DmsQueries.OR_EXPRESSION.length() );
             filter+=(DmsQueries.CLOSING_BRACKET);
            }	
		   if(tableName.equalsIgnoreCase("V_DMS_NODE_PERMISSIONS")) {
			   where += " HNR_NODEID = " + nodeId;
		   }else if(tableName.equalsIgnoreCase("V_DMS_OBJECT_PERMISSIONS")) {
			   where += " HOR_OBJDKEY = '" + objId + "'";
			   where += " AND HOR_OBJTABLENAME = '" + objTableName + "'";
			   where += " AND DATEDELET IS NULL";
			   where += " AND USERDELET IS NULL";
		   }
//			processJsonO(DocumentTypePrivilegeDbo.getGrid("V_DMS_NODE_PERMISSIONS"," HNR_NODEID = " + nodeId+" AND "+filter,params));
			processJsonO(DocumentTypePrivilegeDbo.getGrid(tableName, where+" AND "+filter,params));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_search DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
		finally
		{
			if(null!=dbUtil)
			{
				dbUtil.close();
			}
		}
	}
	
	public void cmd_getdocumenttypeprivilegegrid() {
		try {
			processJsonO(DocumentTypePrivilegeDbo.getGrid("V_DOCUMENT_TYPES_PRIVILEGES","",params));
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_search DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	
	public void cmd_getinternalstructuresandcontacts() throws Exception {
		String allowUsers = getParamS("allowUsers" , "");
		String allowFilter = getParamS("allowFilter" , "");
		processJsonA(UsersRoles.getAllOrganizationsAndContacts(allowUsers));
	}
	
	
	public boolean executeTask(clsParams params) {
		boolean bret = false;
		this.params = params;
		String sCmd = getParamS("C", null);
		try {
			if (sCmd == null || sCmd.length() == 0) {
				processError("no command was passed to dispatcher. add a C parameter");
			} else {
				if (CurrentESSession.isGuestUser()) {
					throw new ESException("AuthenticationFailed", null);
				}
			}
			clsStaticData.tra.debug(">> Executing " + "cmd_" + sCmd.toLowerCase());
//			Method mMeth = getClass().getDeclaredMethod("cmd_" + sCmd.toLowerCase());
			Method mMeth = getClass().getMethod("cmd_" + sCmd.toLowerCase(), (Class[]) null);
			mMeth.invoke(this, (Object[]) null);
			bret = true;

		} catch (NoSuchMethodException nsme) {
			// unknown command
			processError("The '" + sCmd + "' action is not defined yet");

		} catch (SecurityException se) {
			// command unaccessible (should not happen since we have all rights
			// on this class)
			processError("The '" + sCmd + "' action is not available");

		} catch (IllegalAccessException iae) {
			// illegal access to command (should not happen)
			processError("The '" + sCmd + "' action is unaccessible");

		} catch (IllegalArgumentException iae) {
			// my mistake in that case
			processError("The developper made a mistake in his coding");

		} catch (InvocationTargetException ite) {
			// command generated an exception
			Throwable e = ite.getTargetException();
			String sEMessage = "";

			e.printStackTrace();

			sEMessage = e.getMessage();
			if (sEMessage == null || sEMessage.length() == 0) {
				sEMessage = clsStaticData.transKeyWord("UnkownError", CurrentESSession.getPreferedUserLanguage());
			}

			processError(sEMessage);
		} catch (Exception e) {
			processError(e.getMessage());
		}
		if (getResponseType() == ResponseType.none) {
			clsStaticData.tra.warn(
					"Command " + sCmd + " in Service " + getClass().getName() + " did not return anything to client");
		}
		return bret;
	}
	
	
	
	public void cmd_getdmsreports() throws Exception {
		processJsonA(new DmsMenuHelper().getReportsList());
	}
	
	
	public void cmd_showreport() throws Exception {
		String dkey = getParamS("Dkey", "");
		String code = getParamS("code", "");
		String output = getParamS("output", "Pdf");
		boolean signatureInfo = getParamB("SignatureInfo", false);
		boolean addUserInfo = getParamB("UserInfo", false);
		boolean imagePath = getParamB("ImagePath", false);

		AReportObject rep = null;
		ReportsAPI reportAPI = null;
		if ((dkey != null) && (!dkey.equalsIgnoreCase(""))) {
			reportAPI = new ReportsAPI(Convert.objectToInt(dkey).intValue());
		} else if (!code.equalsIgnoreCase("")) {
			reportAPI = new ReportsAPI(code);
		}
		rep = reportAPI.GetInstance();
		ReportsService rptService = (ReportsService) clsStaticData.getService("rpt");
		if (signatureInfo) {
			String strSignInfo = rptService.getParamValue("SignatureInfo", "");
			String strSignName = rptService.getParamValue("SignatureName", "");
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_SignatureInfo,Default_SignatureName";
				paramValues = paramValues + "," + strSignInfo + "," + strSignName;
			} else {
				paramNames = "Default_SignatureInfo,Default_SignatureName";
				paramValues = strSignInfo + "," + strSignName;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}
		if (addUserInfo) {
			String strUserCode = CurrentESSession.getUserCode();
			UserAPI user = new UserAPI(strUserCode);
			String strUserName = user.getUser().getUserFirstName() + " " + user.getUser().getUserLastName();
			if (CurrentESSession.getPreferedUserLanguage().equals("AR")) {
				strUserName = CurrentESSession.getAttributeString("firstname_ar", "") + " " + CurrentESSession.getAttributeString("lastname_ar", "");
			}
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + "~~Default_UserCode~~createdUser";
				paramValues = paramValues + "~~" + strUserCode + "~~" + strUserName;
			} else {
				paramNames = "Default_UserCode,createdUser";
				paramValues = strUserCode + "~~" + strUserName;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}
		if (imagePath) {
			String image = "images/login/CTSLoginLogoEN.png";
			CoreService coreService = (CoreService) clsStaticData.getService("core");
			String mainPath = coreService.getParamValue("core-contexturl", "");
			if (CurrentESSession.getPreferedUserLanguage().equals("AR")) {
				image = "images/login/CTSLoginLogoAR.png";
			}
			String fullPath = mainPath + "/" + image;
			String paramNames = getParamS("paramNames", "");
			String paramValues = getParamS("paramValues", "");
			if ((paramNames != null) && (paramNames.length() > 0)) {
				paramNames = paramNames + ",Default_imagePath";
				paramValues = paramValues + "," + fullPath;
			} else {
				paramNames = "Default_imagePath";
				paramValues = fullPath;
			}
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		}
		if ((output != null) && (output.length() > 0)) {
			java.util.Hashtable<String, Object> htParams = ((HashtableParams) this.params.getVector().firstElement())
					.toHashTable();
			File exportFile = null;
			if (output.equalsIgnoreCase(AReportObject.ExportTypes.PDF.name())) {
				this.params.getRespObj().setContentType("application/pdf");
//				exportFile = rep.ExportToPdf(htParams, this.params.getRespObj().getOutputStream());
				exportFile = rep.ExportToPdf(htParams);
				HttpServletResponse response = this.params.getRespObj();
				FileInputStream inStream = new FileInputStream(exportFile);
				response.setContentType("application/pdf");
				response.setContentLength((int) exportFile.length());
				String headerKey = "Content-Disposition";
				String headerValue = String.format("inline;filename=\"%s\"", exportFile.getName());
				response.setHeader(headerKey, headerValue);
				OutputStream outStream = response.getOutputStream();
				byte[] buffer = new byte[4096];
				int bytesRead = -1;
				while ((bytesRead = inStream.read(buffer)) != -1) {
					outStream.write(buffer, 0, bytesRead);
				}
				inStream.close();
				outStream.close();
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.HTML.name())) {
				exportFile = rep.ExportToHtml(htParams, this.params.getReqObj(), this.params.getRespObj(), output);
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.XLS.name())) {
				this.params.getRespObj().setContentType("application/xls");
				exportFile = rep.ExportToXls(htParams, this.params.getRespObj().getOutputStream());
			} else if (output.equalsIgnoreCase(AReportObject.ExportTypes.DOC.name())) {
				this.params.getRespObj().setContentType("application/x-msdownload");
				exportFile = rep.ExportToDoc(htParams, this.params.getRespObj().getOutputStream());
			}
		}
	}
	public void cmd_contenttypeorder_datatable() {
		try {
			DmsGetDataManager dmsGetDataManager = new DmsGetDataManager(DMSService.DBName,
					hdsTools.T_HDSDATALST.TableName, ContentTypeAttachDbObject.TABLE.TABLE_NAME);
			DmsContentTypeManager contentTypeManager = new DmsContentTypeManager();
			long folderId = getParamL("folderId", -99);

			Map<String, String> orderMap = new HashMap<String, String>();

			String orderColumnData = DataTablesParam.getOrderColumnData(params, 0);
			orderMap.put(orderColumnData, DataTablesParam.getOrderDir(params, 0));

			String start = DataTablesParam.getStart(params);
			String length = DataTablesParam.getLength(params);

			String Query = contentTypeManager.getContentTypeOrderQueryOfNode(folderId, orderMap);

			String xmlJson = dmsGetDataManager.getQueryXMLData(DMSService.DBName, hdsTools.T_HDSDATALST.TableName,
					Query, params.getReqObj(), params.getRespObj(), start, length, "100", null); // TODO
																									// max
																									// Record
																									// Length
			JSONObject resJson = XML.toJSONObject(xmlJson.trim());

			processJsonO(dmsGetDataManager.parseGetRecodsDataTable(resJson.toString(), hdsTools.T_HDSDATALST.TableName,
					false));

		} catch (Exception e) {
			e.printStackTrace();
			processDMSError(new DMSException(DMS_ERROR.CONTENT_TYPE_ORDER_DATATABLE_ERROR, e));
		}
	}
	
	public void cmd_importexcel() 
	{
		String errorMsg = "";
		String executionMsg = "";
		JSONObject retObj = new JSONObject();
		File attachment = null;
		RecordAndAttachObj recordObj= null;
		WsUtils wsUtils = new WsUtils();
		ESACommons esaCommons = new ESACommons();
		int o = 0;
		int p = 0;
		File att = null;

		try
		{
			String language = CurrentESSession.getAttributeString("language1", "");
			String nodeId   = getParamS("nodeId", org.apache.commons.lang.StringUtils.EMPTY);
			String userCode = params.getSessionValue("usercode");
			String curUsrDept = CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString();
			String filePath = getParamS("filePath", org.apache.commons.lang.StringUtils.EMPTY);
			String attachmentPath = getParamS("attachmentPath", org.apache.commons.lang.StringUtils.EMPTY);
			
			if(attachmentPath.equals("")){
				errorMsg = clsStaticData.transKeyWord("ImportCommonDirectoryEmpty", language);
			}
			else if(!"".equals(attachmentPath))
			{
				File dir = new File(attachmentPath);
			    if (!dir.exists())
			    	errorMsg = clsStaticData.transKeyWord("DirectoryNotExist", language);
			}  
			
			attachment = new File(ESServlet.getUploadedFilePath(params, ""));//excel file under tmp directory
			
			FileInputStream fis=new FileInputStream(attachment);//obtaining input bytes from a file  
			Workbook workBook = WorkbookFactory.create(fis);
			Sheet         sheet    		= workBook.getSheetAt (0);
			Row row 					= sheet.getRow(0);
			short minColIx 					= row.getFirstCellNum(); 
			short maxColIx 					= row.getLastCellNum(); 
			Map<Integer, String> columnsmap = new HashMap<Integer, String>();
			Integer filePathIx              = 0;
			
			String tableId = SqlTool.selectOneString("DMS", "select ct2.TABLE_ID from DMSNODE_CTTYPE2 nc, dms_cttype2 ct2 "
					+ "where nc.CONTENTTYPE_ID = ct2.DKEY and ct2.CT_NAME not in ('FOLDER','REC','DFLTDOC') "
					+ "and nc.NODE_ID = " + nodeId);
			String HDSPROFILE = SqlTool.selectOneString("DMS", "select ct2.HDSPROFILE from DMSNODE_CTTYPE2 nc, dms_cttype2 ct2 "
					+ "where nc.CONTENTTYPE_ID = ct2.DKEY and ct2.CT_NAME not in ('FOLDER','REC','DFLTDOC') "
					+ "and nc.NODE_ID = " + nodeId);
			if(!"".equals(tableId)){
				ConcurrentHashMap<String, TableDesc> tableMap = DmsStaticData.getInstance().getDmsTablesMap();
				TableDesc tableDesc = tableMap.get(tableId);
		        String AllFields = tableDesc.getAllFields();
		        Vector<String> allFieldsArray = MiscTool.stringToVector(AllFields , ",");
		        
				for(short colIx=minColIx; colIx<maxColIx; colIx++) 
				{//fill excel columns
					Cell cell = row.getCell(colIx);
					if(cell.getStringCellValue().toUpperCase().equals("Path".toUpperCase()))
					{
						filePathIx = cell.getColumnIndex();
					}
					else
					{
						if(!allFieldsArray.contains(cell.getStringCellValue().toUpperCase()))
							errorMsg= clsStaticData.transKeyWord("ColumnsNotInTable", language);
						columnsmap.put(cell.getColumnIndex(),cell.getStringCellValue().toUpperCase());
					}
				}
				
				if("".equals(errorMsg))
				{
					Row valueRow;
					Cell valueCell;  
					Cell filePathCell; 
					HSSFDataFormatter dataformat = new HSSFDataFormatter();
					filePath = "";
					java.util.Hashtable<String, Object> valParams;
					String sJsonAttributes = "";
					
					JSONObject json = null;
					String xmlAttributes = "";
					Element eltReturn = null;
					JSONObject xmlJSONObj = null;
					JSONObject root = null;
					JSONObject info = null;
							
					for (int j = 1; j <= sheet.getLastRowNum(); j++) 
					{
						filePath = "";
						valueRow 	= sheet.getRow(j);
						if(valueRow != null)
						{
							valParams 	= new java.util.Hashtable<String, Object>();
							sJsonAttributes = "{'Attributes':[{";
							for(short colIx=minColIx; colIx<maxColIx; colIx++) 
							{
								valueCell = valueRow.getCell(colIx);
								
								if(valueCell != null && !"".equals(valueCell) && !"null".equalsIgnoreCase(valueCell.toString()))
								{
									if(valueCell.getColumnIndex() != filePathIx)
									{
								    	valParams.put(columnsmap.get(valueCell.getColumnIndex()), dataformat.formatCellValue(valueCell).toUpperCase());
								    	sJsonAttributes += "'" + columnsmap.get(valueCell.getColumnIndex()) + "':'"+dataformat.formatCellValue(valueCell)+"',";
									}
								}
							}
							if(!"{'Attributes':[{".equals(sJsonAttributes))
							{
								sJsonAttributes = sJsonAttributes.substring(0,sJsonAttributes.length()-1) + "}]}";
								filePathCell = valueRow.getCell(filePathIx);
								if(filePathCell != null)
									filePath     			= filePathCell.getStringCellValue();
								
								recordObj = new RecordAndAttachObj();
								recordObj.setsProfileURI("esprf:///DMS/"+HDSPROFILE+"/");
//								recordObj.setsJsonAttributes(sJsonAttributes);
								recordObj.setsDepartmentId(curUsrDept);
								recordObj.setsNodeId(nodeId);
								
								List<Attachment> attachments = new ArrayList<Attachment>();
								if(!"".equals(filePath)){
									att = new File(attachmentPath + filePath);
									if (!att.exists())
								    	errorMsg = clsStaticData.transKeyWord("AttachmentFileNotExist", language);
									else{
										Attachment a = new Attachment();
										String fileName = att.getName();
										byte[] bytes = FileUtils.readFileToByteArray(att);
										String fileStr = Base64.getEncoder().encodeToString(bytes);
										a.setsBase64Content(fileStr);
										a.setsDocName(fileName);
										attachments.add(a);
									}
								}
								
								if("".equals(errorMsg))
								{
									recordObj.setAttachments(attachments);
									json = new JSONObject(recordObj.getsJsonAttributes());
									xmlAttributes = XML.toString(json);
									
//									eltReturn = wsUtils.JDOMInsertRecordAndAttachBase64(recordObj.getsProfileURI(),
//											xmlAttributes, recordObj.getsNodeId(), recordObj.getAttachments(),
//											userCode,"insertRecordAndAttachFilePart");
									xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, false));
									root = xmlJSONObj.getJSONObject("root");
									if(root.has("information"))
									{
										info = root.getJSONObject("information");
										if(info.has("exception"))
											o++;
									}
									else{
										p++;
									}
								}
							}	
						}
					}
				}
			}
			else{
				errorMsg = clsStaticData.transKeyWord("IssueTable", language);
			}
			
			retObj.put("errorMsg", errorMsg);
			executionMsg = clsStaticData.transKeyWord("TotalEntries", language) + " " + p;
			if(o > 0){
				executionMsg += " , " + clsStaticData.transKeyWord("ErrorEntries", language) + " " + o;
			}
			retObj.put("executionMsg", executionMsg);
			
			attachment.delete();
			attachment.getParentFile().delete();
			processJsonO(retObj);
		}
		catch(Exception ex)
		{
			attachment.delete();
			attachment.getParentFile().delete();
			ex.printStackTrace();
		}
	}
	
	public void cmd_exportexcelform() 
	{
		String path = "";
		String DMSExportPath = "";
		try
		{
			String nodeId   = getParamS("nodeId", org.apache.commons.lang.StringUtils.EMPTY);
			if(!"".equals(nodeId))
			{
				String tableId = SqlTool.selectOneString("DMS", "select ct2.TABLE_ID from DMSNODE_CTTYPE2 nc, dms_cttype2 ct2 "
						+ "where nc.CONTENTTYPE_ID = ct2.DKEY and ct2.CT_NAME not in ('FOLDER','REC','DFLTDOC') "
						+ "and nc.NODE_ID = " + nodeId);
				String HDSPROFILE = SqlTool.selectOneString("DMS", "select ct2.HDSPROFILE from DMSNODE_CTTYPE2 nc, dms_cttype2 ct2 "
						+ "where nc.CONTENTTYPE_ID = ct2.DKEY and ct2.CT_NAME not in ('FOLDER','REC','DFLTDOC') "
						+ "and nc.NODE_ID = " + nodeId);
				
				if(!"".equals(tableId))
				{
					DMSExportPath = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "DMSExportPath", new File(".").getCanonicalPath());
					path = DMSExportPath + File.separator + "DMSExport/";
					
					Workbook wb = new HSSFWorkbook();
					CreationHelper createHelper = wb.getCreationHelper();
					Sheet sheet = wb.createSheet("Sheet 1");
					int rowCount = 0;
					Row row = sheet.createRow(rowCount++);
					int columnCount = 0;
					
					ConcurrentHashMap<String, TableDesc> tableMap = DmsStaticData.getInstance().getDmsTablesMap();
					TableDesc tableDesc = tableMap.get(tableId);
					String AllFields = tableDesc.getAllFields();
					Vector<String> allFieldsArray = MiscTool.stringToVector(AllFields , ",");		
					java.util.Hashtable<String, java.util.Hashtable<String, String>> AllFieldsHash = tableDesc.getFields();
					for(String field: allFieldsArray){
						if(!"DKEY".equalsIgnoreCase(field)){
							java.util.Hashtable<String, String> test = AllFieldsHash.get(field);
							String checked = test.get("insert");
							if("checked".equalsIgnoreCase(checked)){
								Cell cell = row.createCell(columnCount++);
								cell.setCellValue((String) field);
							}
						}
					}
					Cell cell = row.createCell(columnCount++);
					cell.setCellValue("PATH");
					
			        FileOutputStream fileOut = new FileOutputStream(path+"SampleData.xls");
					wb.write(fileOut);
					fileOut.close();
					
					File downloadFile = new File(path+"SampleData.xls");
					HttpServletResponse response = params.getRespObj();
					response.setContentType("application/xls");
					response.setContentLength(Integer.valueOf(downloadFile.length() + ""));

					ServletOutputStream out = response.getOutputStream();
					response.setHeader("Content-Disposition", "inline; filename=SampleData.xls;");

					FileInputStream inStream = new FileInputStream(downloadFile);

					IOUtils.copy(inStream, out);
					IOUtils.closeQuietly(inStream);

					out.flush();
					out.close();

					downloadFile.delete();
				}
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
	}
	
	public void cmd_updateretentiondate(){
		DBUtil dbUtil = null;
		String retentionColExist =  "";
		try
		{
			dbUtil = new DBUtil();
			String tableName   = getParamS("tableName", org.apache.commons.lang.StringUtils.EMPTY);
			String recordKey   = getParamS("recordKey", org.apache.commons.lang.StringUtils.EMPTY);
			String contentTypeId   = getParamS("contentTypeId", org.apache.commons.lang.StringUtils.EMPTY);
			String sRetentionDate, sRetentionDateHij;
			Map<String, String> res = new HashMap<String, String>();
			
			if(dbUtil.getJDBCDriverInfo().isSqlServer())
				retentionColExist = SqlTool.selectOneString("DMS" ,"SELECT COUNT(*) FROM information_schema.columns "
						+ "WHERE column_name = 'RETENTION_DATE' AND table_name = '"+tableName+"'");
			else
				retentionColExist = SqlTool.selectOneString("DMS" ,"SELECT COUNT(*) FROM SYS.user_tab_cols "
						+ "WHERE column_name = 'RETENTION_DATE' AND table_name = '"+tableName+"'");
			
			if("1".equals(retentionColExist))
			{
				SqlTool.selectOneRecordToMap("DMS" ,"select RETENTION_DATE, RETENTION_DATE_HIJRI from "+tableName+" where dkey ="+recordKey, res);
				sRetentionDate = /*df.format(*/res.get("RETENTION_DATE")/*)*/;
				sRetentionDateHij = /*df.format(*/res.get("RETENTION_DATE_HIJRI")/*)*/;
				if(!"".equals(sRetentionDate)) {
					String hdsTable = SqlTool.selectOneString("DMS", "select HDSPROFILE from DMS_CTTYPE2 where dkey = " + contentTypeId);
					if(!"".equals(hdsTable)) {
						SqlTool.execute("DMS", "update HDSDATALST set RETENTION_DATE = '"+sRetentionDate+"', "
								+ "RETENTION_DATE_HIJRI ='"+sRetentionDateHij+"' "
								+ "where OBJ_TABLENAME = '"+hdsTable+"' and OBJ_DKEY = " + recordKey);
					}
				}
			}
			//else not needed if no column exists so no update needed on hdsdatalst
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally{
			DBUtil.close(dbUtil);
		}
	}
	
	public void cmd_getnbyearforretention(){
		try 
		{
			String nodeId   = getParamS("nodeId", org.apache.commons.lang.StringUtils.EMPTY);
			String result = "0";
			if(!"".equals(nodeId)) {
				result = SqlTool.selectOneString("DMS", "select (r.NB_DAYS/365) RES from HDSNODE h,RETENTION_PERIODS r "
						+ "where h.RETENTIONID = r.DKEY and h.dkey = " + nodeId);
			}
			processString(result);
		} 
		catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public void cmd_updateuserpassword() {
		String oldPass = getParamS("oldPass", "");
		String newPass = getParamS("newPass", "");
		String userCode = CurrentESSession.getUserCode();
		try{
			UserAPI user = new UserAPI(userCode);
			Password oldPsw = new Password(oldPass);
            Password newPsw = new Password(newPass);
            boolean result = user.changePwd(oldPsw, newPsw);
			processString(result+"");
		}
		catch (Exception e) {
			try {
				processString("false");
			} catch (IOException e1) {
				e1.printStackTrace();
			}
			e.printStackTrace();		
		}
	}
	
	public void cmd_getmaxvaluebykey() {
		String keyField = getParamS("KEY_FIELD", "");
		String valueField = getParamS("VALUE_FIELD", "");
		String tablename = getParamS("TABLENAME", "");
		String returnField = getParamS("RETURN_FIELD", "");
		String result = "";
		String sql = "";
		try {
			if(!Strings.isNullOrEmpty(tablename) && !Strings.isNullOrEmpty(returnField)) {
				if(!Strings.isNullOrEmpty(keyField) && !Strings.isNullOrEmpty(valueField))
					sql = "select nvl(max("+returnField+"), 0) RETURNVALUE from "+tablename+" where "+keyField+" = '"+valueField+"'";
				else
					sql = "select nvl(max("+returnField+"), 0) RETURNVALUE from "+tablename;
				result = SqlTool.selectOneString(DMSService.DBName, sql);
			}
			processString(result);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public void cmd_getformbytablename() {
		DBUtil dbUtil = null;
		String sql =  "";
		try {
			dbUtil = new DBUtil();
			String dbname = getParamS("DBName", "");
			String tablename = getParamS("TableName", "");
			String formType = getParamS("FormType", "");
			
			if(dbUtil.getJDBCDriverInfo().isSqlServer()){
				sql = "select COALESCE(FORMNAME, '') from CSTABLEFORMS where DBNAME = '"+dbname+"' and TABLENAME = '"+tablename+"' "
						+ " and FORMTYPE='"+formType+"' order by DKEY";
			}
			else{
				sql = "select nvl(FORMNAME, '') from CSTABLEFORMS where DBNAME = '"+dbname+"' and TABLENAME = '"+tablename+"' "
						+ " and FORMTYPE='"+formType+"' order by DKEY";
			}
			String formName = SqlTool.selectOneString("dPortal", sql);
			if(formName == null) {
				formName = "";
			}
			processString(formName);
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally{
			DBUtil.close(dbUtil);
		}
	}
	
	public void cmd_getroutepurpose() throws IOException{
		DBUtil dbUtil = null;
		ResultSet rs = null;
		JSONObject jObj = null;
		JSONArray jArr = null;
		try {
			String sqlQuery = "select * from DMS_ROUTE_PURPOSE";
			dbUtil = new DBUtil(DMSService.DBName);
			rs = dbUtil.execQuery(sqlQuery);
			jArr = new JSONArray();
			while (rs.next()) {
				jObj = new JSONObject();
				jObj.put("Id", rs.getString("DKEY"));
				jObj.put("Text", rs.getString("NAME_"+CurrentESSession.getPreferedUserLanguage()));
				jArr.put(jObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		processJsonA(jArr);
	}
	
	public void cmd_getnodetablename() {
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil();
			String folderId = getParamS("folderId", "");
			String tableName = ""; 
			if(folderId != null && folderId != ""){	
				if(dbUtil.getJDBCDriverInfo().isSqlServer()){
					String dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
					tableName = SqlTool.selectOneString("DMS", "select cs.TABLENAME from HDSNODE h, DMSNODE_CTTYPE2 nc , DMS_CTTYPE2 c, "+dPortalSchema+".CSTABLES cs "
							+ " where h.dkey = nc.NODE_ID and c.dkey = nc.CONTENTTYPE_ID and cs.DKEY = c.TABLE_ID and nc.CONTENTTYPE_ID <> 1 "
							+ " and h.dkey = " + folderId);
				}
				else{
					tableName = SqlTool.selectOneString("DMS", "select cs.TABLENAME from HDSNODE h, DMSNODE_CTTYPE2 nc , DMS_CTTYPE2 c, "+dbUtil.getDBShema()+".CSTABLES cs "
							+ " where h.dkey = nc.NODE_ID and c.dkey = nc.CONTENTTYPE_ID and cs.DKEY = c.TABLE_ID and nc.CONTENTTYPE_ID <> 1 "
							+ " and h.dkey = " + folderId);
				}
			}
			DBUtil.close(dbUtil);
			processString(tableName);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getnodetablename DMSConnector Actions");
			DBUtil.close(dbUtil);
			processDMSError(new DMSException(DMS_ERROR.ERROR, e));
		}
	}
	
	public void cmd_downloadfile() throws Exception {
		String attachmentId =  getParamS("attachmentId", ""); 	
		ESDocRevision docApi = new ESDocRevision(attachmentId);
		File dowloadedFile = docApi.getFile();
		
		FileInputStream inStream = new FileInputStream(dowloadedFile);
		HttpServletResponse response = params.getRespObj();
		String mimeType = "application/octet-stream";
		response.setContentType(mimeType);
	    String headerKey = "Content-Disposition";
	    String fileName = URLEncoder.encode(docApi.getDocName(), "UTF-8");
	    fileName = URLDecoder.decode(fileName, "ISO8859_1");
	    String headerValue = String.format("attachment; filename=\"%s\"",fileName );
	    response.setHeader(headerKey, headerValue);
	        
	    OutputStream outStream = response.getOutputStream();
	         
	    byte[] buffer = new byte[4096];
	    int bytesRead = -1;
	         
	    while ((bytesRead = inStream.read(buffer)) != -1) {
	    	outStream.write(buffer, 0, bytesRead);
	    }
	         
	    inStream.close();
	    outStream.close();     
	}
	
	public void cmd_getrecorddbname() {
		DMSObject object = null;
		JSONObject retObj = null;
		try 
		{
			retObj = new JSONObject();
			String hdsKey = getParamS("hdsKey", "0");
			object = new DMSDocumentManager().getObjectFromHds(hdsKey,StringUtils.EMPTY);
			retObj.put("recordTableName", object.getTDesc().getDBTable());
			processJsonO(retObj);
		}
		catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getdocumentlockedinfo DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}
	
	public void cmd_updatecommand(){
		String dbName = getParamS("dbName", "");
		String queryStr = getParamS("query", "");
		SqlTool.execute(dbName, queryStr);
	}
	
	public void cmd_getcountcommand(){
		String dbName = getParamS("dbName", "");
		String queryStr = getParamS("query", "");
		String count = SqlTool.selectOneString(dbName, queryStr);
		JSONObject retObj = null;
		
		try {
			retObj = new JSONObject();
			retObj.put("queryCount", count);
			processJsonO(retObj);
		} catch (Exception e) {
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_getcountcommand DMSConnector Actions");
			processDMSError(new DMSException(DMS_ERROR.ERROR));
		}
	}
}
