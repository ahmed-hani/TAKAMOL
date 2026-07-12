package es.cls.ctsc;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URL;
import java.net.URLDecoder;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;
import javax.naming.AuthenticationException;
import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.aspose.pdf.devices.PngDevice;
import com.aspose.pdf.devices.Resolution;
import com.aspose.words.Bookmark;
import com.aspose.words.BookmarkCollection;
import com.aspose.words.SaveFormat;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.RandomAccessFileOrArray;
import com.itextpdf.text.pdf.codec.TiffImage;
import com.sun.jndi.toolkit.chars.BASE64Encoder;

import ects.cls.history.SentHistory;
import ects.cls.solr.SolrFacet;
import es.Webservice.WebserviceTracking;
import es.cls.ais.universalviewer.cache.ViewerFile;
import es.cls.bam.bamTools;
import es.cls.constants.CtsStaticData;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.TableDesc;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.security.password.PassConfig;
import es.cls.core.security.password.Password;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.core.url.Url;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.bam.Audit;
import es.cls.ctsc.bam.BamActionsCTSC;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.notificationservice.CTSNotificationService;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.BarCode;
import es.cls.ctsc.objects.CTSPendingNotifications;
import es.cls.ctsc.objects.CTSTemplate;
import es.cls.ctsc.objects.CTSTransferFollowup;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.Correspondence.CSFOLDER_CTSC;
import es.cls.ctsc.objects.Csfolder_Template;
import es.cls.ctsc.objects.FolderAuditViewer;
import es.cls.ctsc.objects.FolderLink;
import es.cls.ctsc.objects.FolderLinkView;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferHistory;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.objects.lock.LockManager;
import es.cls.ctsc.objects.model.CTSAttributes;
import es.cls.ctsc.objects.model.CTSBaseDocument;
import es.cls.ctsc.objects.model.CTSBranch;
import es.cls.ctsc.objects.model.CTSClassificationEntity;
import es.cls.ctsc.objects.model.CTSConsultantEntity;
import es.cls.ctsc.objects.model.CTSDocumentAttachment;
import es.cls.ctsc.objects.model.CTSFolderClassificationEntity;
import es.cls.ctsc.objects.model.CTSLinkedMail;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.CTSValues;
import es.cls.ctsc.objects.model.NotificationShare;
import es.cls.ctsc.objects.transfer.Recepient;
import es.cls.ctsc.objects.transfer.Recepient.ActorType;
import es.cls.ctsc.objects.transfer.Recepient.TransferType;
import es.cls.ctsc.objects.transfer.TransferData;
import es.cls.ctsc.originals.OriginalFolderRequest;
import es.cls.ctsc.originals.OriginalFoldersHanlder;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.PSDUtils;
import es.cls.ctsvip.objects.model.CTSGridRecord;
import es.cls.daemintegration.manager.DaemManager;
import es.cls.data.core.CoreDao;
import es.cls.data.core.CsUserObject;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRevision;
import es.cls.fld.Folder;
import es.cls.pool.TmpFile;
import es.cls.reports.AReportObject;
import es.cls.reports.ReportsAPI;
import es.cls.services.CTSCService;
import es.cls.tree.JsTreeModel;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.viewerc.BamActionsViewer;
import es.cls.viewerc.ViewerMenuStatus;
import es.data.source.DailyElectronicTransfersDS;
import es.data.source.EnjazInfoDS;
import es.data.source.MainRoleInfo;
import es.data.source.OperationRoomDS;
import es.data.source.TransactionChartDS;
import es.data.source.TransactionStatusDS;
import es.data.source.TransferMemoDS;
import es.esclation.procedure.EsclationApproveService;
import es.srv.core.ShowPageDF;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import sun.misc.BASE64Decoder;

public class PSDCTSConnectorActions extends CTSConnectorActions{
	
	public PSDCTSConnectorActions ()
	{ 
		super();
	}

	public void cmd_transferall() throws Exception{
		try 
		{
			Transfer t = new Transfer(params.getRequestParam("TransferIds", ""));
			t.setAttribute(Transfer.Table.TRANSFER_STATUS, "InboxAll");
			t.setAttribute(Transfer.Table.TRANSFER_TYPE, "CC");
			t.setAttribute(Transfer.Table.TRANSFER_TO, "");
			t.save();
			comments = "Transfered ID's" + params.getRequestParam("TransferIds", ""); 
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		}
	}
	
	
	public void cmd_getlinkcombodata() throws Exception {
		JSONArray jsonArray 	= new JSONArray();
		String search 			= getParamS("search", "");
		String page 			= getParamS("page", "");
		String SrcFields 		= getParamS("SrcFields", "");
		String ReturnField 		= getParamS("ReturnField", "");
		String DBName 			= getParamS("DBName", "");
		String TableName 		= getParamS("TableName", "");
		String operator 		= getParamS("operator", "");
		String linkField 		= getParamS("linkField", "");
		String mainField 		= getParamS("mainField", "");
		String filterQuery 		= getParamS("filterQuery", "");
		String SendingRules 		= getParamS("SendingRules", "");
		if(TableName.isEmpty() || DBName.isEmpty()) {
			DBName 			= getParamS("param1", "");
			TableName 		= getParamS("param2", "");	
		}
		String type 		= getParamS("type", "");
		DBUtil db 				= null;
		ResultSet rs 			= null;
		String privacy ="1";
		String userTasdedAll = (String) CurrentESSession.getAttribute("USER_TASDED_ALL");
		String userTasdedAllPrivate = (String) CurrentESSession.getAttribute("USER_TASDED_ALL_PRIVATE");
		String userPrivacy = (String) CurrentESSession.getAttribute("ctsUserDepartmentPrivacy");
		String fnameLang = "AR".equals(CurrentESSession.getAttributeString("language1", "AR")+"")?"FIRSTNAME_AR":"FIRSTNAME";
		String lnameLang = "AR".equals(CurrentESSession.getAttributeString("language1", "AR")+"")?"LASTNAME_AR":"LASTNAME";
		SrcFields        = "AR".equals(CurrentESSession.getAttributeString("language1", "AR")+"")?SrcFields:SrcFields.replace("_AR", "");
		if("true".equalsIgnoreCase(userTasdedAllPrivate)) 
		{
			privacy="4";
		}
		else{
			privacy=userPrivacy;
		}
		String finalQuery="";
		try {
			
			
			
			if( (search.toUpperCase().contains("FROM") && search.toUpperCase().contains("SELECT")) || (search.toUpperCase().contains("WHERE")&& search.toUpperCase().contains("AND"))
 					||	 (search.toUpperCase().contains("WHERE") && search.toUpperCase().contains("=")) || (search.toUpperCase().contains("AND") && search.toUpperCase().contains("=")) 
 					|| search.toUpperCase().contains("UPDATE") || search.toUpperCase().contains("DELETE"))
 				 {
 					 
 						throw new Exception();
 					
 				 }
			
			
			
			
			
			if("csrole".equalsIgnoreCase(TableName) && SendingRules.equals("true")){
				finalQuery=CTSTransferEntity.getQueryforAllInternalDeptsBySendingRules(getParamS("search", ""));
				db = new DBUtil();
			}else{
				if("csfolder_autocomplete".equalsIgnoreCase(TableName))
				{
					if("1".equals(mainField) ||"4".equals(mainField))
					{
						mainField = "Incoming";
					}
					else if("3".equals(mainField) ||"5".equals(mainField))
					{
						mainField = "Outgoing";
					}
				}
				db 				= new DBUtil(DBName);
	    		StringBuffer sb = new StringBuffer();
	    		TableDesc desc = new TableDesc(DBName, TableName);
	    		TableName = desc.getDBTable();
	    		sb.append("SELECT ");
	    		if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
	    			sb.append(" TOP 50 ");
	    			
	    			if(SrcFields.equals( fnameLang +" || ' ' || " + lnameLang)) {
	    				SrcFields = "CONCAT("+ fnameLang +", ' ', "+ lnameLang +")";
	    			}
	    		}
	    		sb.append(ReturnField).append(" as rtrnfld ").append(","+SrcFields).append(" as srcfld ").append(" from").append(" "+TableName);
	    		sb.append(" WHERE ").append(SrcFields).append(" LIKE (N'%").append(search).append("%') ");
	    		if(!type.isEmpty() && !type.equalsIgnoreCase("LINKED_FOLDER_TYPE"))
	    		{
	    			sb.append(" AND PRIVACY <= "+privacy);
	    		}
	    		
	    		if("csrole".equalsIgnoreCase(TableName)){
	    			sb.append(" OR NAME like N'%"+search+"%' ");
	    			sb.append(" OR ROLE_NAME like N'%"+search+"%' ");
	    		}
	    		if(!CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
	    			sb.append(" AND ROWNUM < 50");
	    		}
	    		
	    		if("CTS_EXT_ORGANIZATION".equalsIgnoreCase(TableName))
	    		{
	    			// Exclude disabled external orgs
	    			sb.append(" and (is_internal = 0 or is_internal is null) ");
	    		}
	    		
	    		if(!operator.isEmpty())
	    		{
	    			sb.append(" and ").append(linkField);
	    			
	    			if(operator.equals("EQ"))
	    			{
	    				sb.append(" = '").append(mainField).append("'");
	    			}
	    			else if(operator.equals("IN"))
	    			{
	    				sb.append(" in ('").append(mainField).append("')");
	    			}
	    			else if(operator.equals("LIKE"))
	    			{
	    				sb.append(" like ('%").append(mainField).append("%')");
	    			}
	    		}
	    		if(!filterQuery.isEmpty() && !type.equalsIgnoreCase("LINKED_FOLDER_TYPE"))
	    		{
	    			sb.append(" and " + filterQuery);
	    		}else if(!type.isEmpty() && type.equalsIgnoreCase("LINKED_FOLDER_TYPE")){
	    			
	    			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	    			String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

	    			String depts = CurrentESSession.getAttributeString("ctsDepartments", "");
	    			String deptId= CurrentESSession.getAttributeString("ctsDepartmentID", "");
	    			String userId = CurrentESSession.getAttributeString("ctsUserId", "");
	    				if(!"true".equals(userTasdedAllPrivate)&&!"true".equals(userTasdedAll)) {
	    			String condition =  filterQuery + " and (dkey in (select folder_id from cts_transfer where ( "
	    					+ "	(transfer_from_dept_id = "+deptId+"  and exists (select 1 from "+DportalSchema+".CSUSERROLES where rolekey = transfer_from_dept_id and userkey = "+userId
	    					+ " and struc_receiver = 'true')) "
	    					+ " OR (transfer_from_dept_id = "+deptId+"  and TRANSFER_FROM_ID = " + userId + ")"
	    					+ " OR (transfer_to_dept_id = "+deptId+"  and exists (select 1 from "+DportalSchema+".CSUSERROLES where rolekey = transfer_to_dept_id and userkey = "+userId
	    					+ " and struc_receiver = 'true')) "
	    					+ " OR (transfer_to_dept_id = "+deptId+"  and transfer_to_id = " + userId + ")"
	    					+ ") ))";
	    			
	    			sb.append(" and " + condition);
}
	    		}
	    		finalQuery=sb.toString();
			}
    		
    		rs 			= db.execQuery(finalQuery);
			jsonArray 	= convertResultsetToJSON(rs);
			comments = "Results: " + jsonArray.toString();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		processJsonA(jsonArray);
	}
	
	public void cmd_getdeptsundercurrentgeneraldept() throws Exception {
		
		JSONArray jsonArray 	= new JSONArray();
		String search 			= getParamS("search", "");
		
		CTSCService ctscService = null;
		DBUtil db 				= null;
		ResultSet rs 			= null;
		String query ="";
		try {
			
			if( (search.toUpperCase().contains("FROM") && search.toUpperCase().contains("SELECT")) || (search.toUpperCase().contains("WHERE")&& search.toUpperCase().contains("AND"))
 					||	 (search.toUpperCase().contains("WHERE") && search.toUpperCase().contains("=")) || (search.toUpperCase().contains("AND") && search.toUpperCase().contains("=")) 
 					|| search.toUpperCase().contains("UPDATE") || search.toUpperCase().contains("DELETE"))
 				 {
 					 
 						throw new Exception();
 					
 				 }
			
			
			db 				= new DBUtil("CTS");
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
    		String descriptionLang = "AR".equals(CurrentESSession.getAttributeString("language1", "AR")+"")?"description_ar":"description";
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
	    		query = "SELECT top 50 r.DKEY as rtrnfld, r."+ descriptionLang +" as srcfld"
						 + " FROM CTS_ROLE_ORG ro"
						 + " join "+schema+".csrole r on r.name = ro.role_name "
						 + " where ( r.description_ar like N'%"+search+"%' or r.name like '%"+search+"%' or r.code like '%"+search+"%' or r.description like '%"+search+"%') and r.IS_ACTIVE = 1 "
						 + " ORDER BY LEN(RO.ROLE_NAME) ";		 
			}
			else {
				query = "SELECT  r.DKEY as rtrnfld, r."+ descriptionLang +" as srcfld"
						 + " FROM CTS_ROLE_ORG ro"
						 + " join "+schema+".csrole r on r.name = ro.role_name "
						 + " where ( r.description_ar like '%"+search+"%' or r.name like '%"+search+"%' or r.description like '%"+search+"%') and r.IS_ACTIVE = 1 "
						 + "  and rownum <50   ORDER BY length(RO.ROLE_NAME) ";
			}
//					 + " WHERE RO.ROLE_NAME LIKE '%" + filter + "%' OR R.DESCRIPTION_AR LIKE '%" + filter + "%'"
//					 + " CONNECT BY PRIOR ro.ROLE_NAME = ro.PARENT_ROLE START WITH ro.ROLE_NAME = '"+CurrentESSession.getAttributeString(CurrentCTSPreferences.P_DEFAULTDEPARTMENT, "")+"'";
					// + " (select * from (select r.name from cts_role_org ro"
					// + " join "+schema+".csrole r on ro.role_name = r.name"
					// + " where r.TYPE = 5"
					// + " CONNECT BY PRIOR ro.PARENT_ROLE= ro.ROLE_NAME START WITH ro.ROLE_NAME = '"+CurrentESSession.getAttributeString(CurrentCTSPreferences.P_DEFAULTDEPARTMENT, "")+"') where rownum=1)"
					// + " ORDER BY length(RO.ROLE_NAME) ";
    		
    		rs 			= db.execQuery(query);
			jsonArray 	= convertResultsetToJSON(rs);
		} 
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		processJsonA(jsonArray);
	}
	
	public void cmd_sendtoreceivingenitities() throws Exception
	{
		
	 StringBuffer jb = new StringBuffer();
	  String line = null;
	    BufferedReader reader = params.getReqObj().getReader();
	    while ((line = reader.readLine()) != null)
	    {
	    	jb.append(line);
	    }
        
        JSONObject obj = new JSONObject(jb.toString());
        Hashtable ht = new Hashtable();
        JSONObject formObj = obj.getJSONObject("form");
        JSONArray arrayObj = obj.getJSONArray("additional");
        updateDocument( formObj ,ht,true,arrayObj);
        JSONObject extraObj = obj.getJSONObject("extra");
		String token  	   = extraObj.getString("token"); 
		folderId  = extraObj.getString("folderId"); 
		transferId  = extraObj.getString("transferId"); 
		String note  	   = ""; 
		String delegatedUserGctId  	   = extraObj.getString("delegatedUserGctId");
		String delegatedDeptId  	   = "";//extraObj.getString("delegatedDeptId");
		
		List<FolderLinkView> allLinkedFolders = new FolderLinkView().getLinkedDocument(folderId);
//		if(allLinkedFolders.isEmpty()){
//			
//		}
		
		PSDManager manager = new PSDManager();
		manager.sendToReceivingEntities(transferId, note, folderId, delegatedUserGctId, delegatedDeptId,token);
		Transfer transfer = new Transfer(transferId);
		es.cls.ctsc.bam.Audit audit = CTSUtilities.auditTrail(null, transfer, BamActionsCTSC.CTSCActions.SEND);
		if(!delegatedUserGctId.equalsIgnoreCase("0"))
		{
			transfer.setAttribute(Transfer.Table.DELEGATE_FOR, delegatedUserGctId);
		}
		
		processJsonA(new JSONArray());
	}
	
	public static JSONArray convertResultsetToJSON(ResultSet resultSet) throws Exception {
		JSONArray jsonArray = new JSONArray();
		JSONObject obj = null;
		while (resultSet.next()) {
			int total_rows = resultSet.getMetaData().getColumnCount();
			obj = new JSONObject();
			for (int i = 0; i < total_rows; i++) {
				obj.put(resultSet.getMetaData().getColumnLabel(i + 1).toLowerCase(),
						(resultSet.getObject(i + 1) != null ? resultSet.getObject(i + 1) : ""));
			}
			jsonArray.put(obj);
		}

		return jsonArray;
	}
	public void cmd_createdirectoutgoing() throws Exception {
		token = getParamS("token", "");
		
		folderId = getParamS("documentId", "");
		
		String DocIdTask = getParamS("DocumentIdTask", "");
		transferId = getParamS("TransferId", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		String fromWhere = getParamS("fromWhere", "");

		String archiveConfirm = getParamS("archiveConfirm", "");

		org.json.JSONObject jsonRet = new org.json.JSONObject();
		
		

			if ((folderId.length() != 0) && (DocIdTask.equalsIgnoreCase("fromInbox"))) {
				String result = "";
				if ("Internal".equals(fromWhere)) {
					result = Correspondence.NewCorrespondenceByTemplateCustomized(token, "Outgoing", transferId, delegatedUserGctId,
							fromWhere);
				} else {
					result = Correspondence.NewCorrespondenceByTemplateCustomized(token, "Outgoing", transferId, delegatedUserGctId, fromWhere);
				}
			
				

				Transfer transfer = new Transfer(transferId);
				
				if (archiveConfirm.equalsIgnoreCase("true")) {
					transfer.changeStatus("Closed", "Create Outgoing From Incoming", "link");
				}
				if (Correspondence.completeMainCorrespondence(transfer.getFolderID())) {
				//	CTSMail.sendMailForComplete(TransferId);
				}
				FolderTransfer ft = new FolderTransfer().getFolderTransferFromDocIdWithCreated(result);
				String transId = ft.getStringAttribute("TRANSFER_ID", "");
			//	attach.addFileWithTransferId(token, folderId, filename, result, esParams, attachtype, Boolean.valueOf(false),transId);
				jsonRet.put("CreateFromFile", "true");
				jsonRet.put("TransferId", transId);
				jsonRet.put("documentID", result);
				String language = CurrentESSession.getPreferedUserLanguage().toUpperCase();
				jsonRet.put("FolderView", "CSFOLDER_OUTGOING_" + language);
				/*String dkey=attach.getAttachedFiles()[0].getId();
				ConverttoPdf(dkey);*/
				processJsonO(jsonRet);
				return;
			}
		
	}
	
	public void cmd_externalorganizations() throws Exception
	{
		String search  = getParamS("search", "");
		JSONArray jar  = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		try
		{
			db = new DBUtil("CTS");
			String sql  = "select * from CTS_EXT_ORGANIZATION WHERE (ORG_NAME LIKE '%"+search+"%' OR DKEY LIKE '%"+search+"%') and IS_INTERNAL = 0 ORDER BY LEN(DKEY)  ";
			rs = db.execQuery(sql);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				String id  = rs.getString("DKEY");
				String name = rs.getString("ORG_NAME");
				obj.put("id", id);
				obj.put("name", name+"-"+id);
				obj.put("isExternal", 1);
				jar.put(obj);
			}
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		comments = "External Origanizations: " + jar.toString();
		 processJsonA(jar);
	}
	
		public void cmd_comboexternalorganizations() throws Exception
	{
		String search  = getParamS("search", "");
		JSONArray jar  = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		try
		{
			db = new DBUtil("CTS");
			String sql = null;
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				sql  = "select * from CTS_EXT_ORGANIZATION WHERE (ORG_NAME LIKE '%"+search+"%' OR DKEY LIKE '%"+search+"%') and (is_internal = 0 or is_internal is null)  ORDER BY LEN(DKEY)  ";
			}
			else {
				sql  = "select * from CTS_EXT_ORGANIZATION WHERE (ORG_NAME LIKE '%"+search+"%' OR DKEY LIKE '%"+search+"%') and (is_internal = 0 or is_internal is null)  ORDER BY length(DKEY)  ";
			}
			rs = db.execQuery(sql);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				String id  = rs.getString("DKEY");
				String name = rs.getString("ORG_NAME");
				obj.put("id", id);
				obj.put("name", name+"-"+id);
				obj.put("IsContact", "false");
				obj.put("ForGrouping", "");
				obj.put("ParentId", "");
				obj.put("isExternal", 1);
				jar.put(obj);
			}
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		comments = "External Origanizations: " + jar.toString();
		 processJsonA(jar);
	}
	
	public void cmd_gettransferrecipient() throws Exception
	{
		transferId = getParamS("transferId", "");
		JSONArray jar  = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		JSONObject obj = new JSONObject();
		try
		{
			db = new DBUtil("CTS");
			String sql  = "select r.rec_name_ar from cts_transfer t join CTS_PHYSICAL_RECIPIENT r on t.PHYSICAL_RECIPIENT = r.dkey where t.dkey = " + transferId;
			rs = db.execQuery(sql);
			
			while(rs.next())
			{
				String name  = rs.getString("rec_name_ar");
				obj.put("name", name);
			}
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		comments = "Returned Recipients: " + obj.toString();
		processJsonO(obj);
	}
	
	public void cmd_getallusers() throws Exception
	{
		String search  = getParamS("search", "");
		JSONArray jar  = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		try
		{
			db = new DBUtil("CTS");
			String sql  = "select dkey,usercode,FIRSTNAME,FIRSTNAME_AR,LASTNAME,LASTNAME_AR from "+portalSchema+".csuser WHERE lower(usercode) LIKE '%"+search+"%'"
			 +" OR lower(FIRSTNAME_AR) LIKE '%"+search+"%' OR lower(LASTNAME_AR) LIKE '%"+search+"%'";
			rs = db.execQuery(sql);
			String id,usercode,firstname,firstname_ar,lastname,lastname_ar  = "";
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				id  = rs.getString("dkey");
				usercode = rs.getString("usercode");
				firstname = rs.getString("FIRSTNAME");
				firstname_ar = rs.getString("FIRSTNAME_AR");
				lastname = rs.getString("LASTNAME");
				lastname_ar = rs.getString("LASTNAME_AR");
				
				obj.put("id", id);
				obj.put("usercode", usercode);
				obj.put("firstname", firstname);
				obj.put("firstname_ar", firstname_ar);
				obj.put("lastname", lastname);
				obj.put("lastname_ar", lastname_ar);
				jar.put(obj);
			}
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		comments = "Returned users: " + jar.toString();
		 processJsonA(jar);
	}

	
	public void cmd_getentities() throws Exception {  
		  String internal = getParamS("IsInternal", "");  
		  String entityId = getParamS("EntityId", "");  
		  String isCC = getParamS("IsCC", "");  
		  String filter = getParamS("filter", "");
		  org.json.JSONObject jsonRet = new org.json.JSONObject();
		  if(filter !=null && filter.length()>0)
		   jsonRet.put("Entity", CTSTransferEntity.getEntitiesFiltered(internal,filter));  
		  jsonRet.put("Recipient", CTSTransferEntity.getSelectedRecipients(entityId, internal, isCC));  
		  comments = "Returned entities: " + jsonRet.toString();
		  processJsonO(jsonRet); 
		 }
	
	public void cmd_fixunfixtransfer() throws Exception{
		transferId = params.getRequestParam("transferId", "");
		int countFix = SqlTool.selectOneInteger("CTS", "select count(1) from CTS_TRANSFER_FIXED where user_id = '"+CurrentESSession.getAttributeString("userkey", "")+"' and transfer_id = "+transferId);
		if(countFix == 0)
		{
			SqlTool.execute("CTS", "insert into CTS_TRANSFER_FIXED select nvl(max(dkey),0)+1 dkey,"+transferId+" TRANSFER_ID,"+CurrentESSession.getAttributeString("userkey", "")+" user_id, sysdate creation_date,null from cts_transfer_fixed");
		}
		else
		{
			SqlTool.execute("CTS", "delete from CTS_TRANSFER_FIXED where user_id = '"+CurrentESSession.getAttributeString("userkey", "")+"' and transfer_id = "+transferId);
		}
		processString(countFix+"");
	}
	
	public void cmd_advancesearchinterfacewithoutent() throws Exception {
		token = getParamS("token", "");
		JSONObject obj = new CTSAttributes().getAllAttributesWithoutent(token);
		comments = "Result: " + obj.toString();
		processJsonO(obj);
		//callAuditTrail("", "", "", "", "SEND", "loadadvancedsearch");
	}
	
	public void cmd_servicetypes() throws Exception {
		token = getParamS("token", "");
		JSONObject obj = new CTSAttributes().getAllServiceTypes(token);
		comments = "Result: " + obj.toString();
		processJsonO(obj);
		//callAuditTrail("", "", "", "", "SEND", "loadadvancedsearch");
	}
	
	public void cmd_attachmentsservicetypes() throws Exception {
		token = getParamS("token", "");
		JSONObject obj = new CTSAttributes().getAllAttachmentServiceTypes(token);
		comments = "Result: " + obj.toString();
		processJsonO(obj);
	}
	public void cmd_getdocumentattachements() throws Exception
	{		token 		= getParamS("token", ""); 
		folderId   = getParamS("documentId", ""); 
//		processJsonO(new JSONObject().put("GetDocumentAttachementsResult", CTSDocumentAttachment.getOriginalFolders()));
		processJsonO(new JSONObject().put("GetDocumentAttachementsResult", CTSDocumentAttachment.getFolders(folderId)));
	}
	
	
	
	  public void cmd_createdocumentwithoutfile()
			    throws Exception
			  {
			    token = getParamS("token", "");
			    String nodeId = getParamS("nodeId", "");		
				String documentCategory = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_CATEGORY);
			    org.json.JSONObject jsonRet = null;
			    String C = getParamS("C", "");
			    try
			    {
			      jsonRet = new org.json.JSONObject();
			      List<ESDocParams> lstuploadedfiles = new ArrayList();
			      String itemtablebame = "OTHERS";
			      if(CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DETAILS_TABLE)!=null) {
			    	  itemtablebame = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DETAILS_TABLE);
			      }
			      String folderView = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FOLDER_VIEW);
			      CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
			      ESURI dest = URISolver.resolve(ESDB.toURI(service.getDBName(), itemtablebame, ""));
			      HashMap<String, Object> htfolderdata = new HashMap();
			      htfolderdata.put("TYPE", documentCategory);
			      
			      String roleName = CurrentCTSPreferences.getUserDepartement();
			      RoleAPI rapi = new RoleAPI(roleName);
			      String orgId = String.valueOf(rapi.getRole().getRoleID());
			      if ((orgId != null) && (orgId.length() > 0)) {
						if (documentCategory.equalsIgnoreCase("incoming")) {
							htfolderdata.put("TARGET_NAME", roleName);
							htfolderdata.put("TARGET", orgId);
						} else if (documentCategory.equalsIgnoreCase("outgoing")) {
							htfolderdata.put("SOURCE_NAME", roleName);
							htfolderdata.put("SOURCE", orgId);
						} else {
							htfolderdata.put("SOURCE", orgId);
							htfolderdata.put("SOURCE_NAME", roleName);
						}
						Calendar cal = Calendar.getInstance();
						SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
						String gregorianDate = dateFormat.format(cal.getTime());
						String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
						htfolderdata.put("CREATION_DATE", gregorianDate);
						htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
						
						// Set the service type by default to "KHITAB"
						htfolderdata.put("SERVICE_TYPE",10);
						
						Correspondence c = new Correspondence(htfolderdata);
				transferId = c.createDraft(dest, htfolderdata,
								(ESDocParams[]) lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "");

				jsonRet.put("FolderId", String.valueOf(c.getId()));
				jsonRet.put("TransferId", String.valueOf(transferId));
				jsonRet.put("FolderView", folderView);

				folderId = String.valueOf(c.getId());
				//callAuditTrail(String.valueOf(c.getId()), transferId, "", "", "CREATECORRESPONDENCE", "createcorrespondence");
			}
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("Error", e.getMessage());
		}
		processJsonO(jsonRet);
	}
	
	
	
	  public org.json.JSONObject cmd_createdocumentwithfile()
			    throws Exception
			  {
			    token = getParamS("token", "");
			    String nodeId = getParamS("nodeId", "");
			    String templateID = getParamS("templateID", "");
				String documentCategory = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_CATEGORY);
			    String delegatedUserGctId = getParamS("delegatedUserGctId", "");
			    org.json.JSONObject jsonRet = null;
			    try
			    {
			      jsonRet = new org.json.JSONObject();
			      List<ESDocParams> lstuploadedfiles = new ArrayList();
			      String itemtablebame = "OTHERS";
			      if(CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DETAILS_TABLE)!=null) {
			    	  itemtablebame = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DETAILS_TABLE);
			      }
			      String folderView = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FOLDER_VIEW);
			      CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
			      ESURI dest = URISolver.resolve(ESDB.toURI(service.getDBName(), itemtablebame, ""));
			      HashMap<String, Object> htfolderdata = new HashMap();
			      htfolderdata.put("TYPE", documentCategory);
			      
			      
			  	if(templateID != null && !templateID.isEmpty()){
					String viewName=CTSTemplate.getfolderViewforTemplate(templateID);
					if(viewName != null && !viewName.isEmpty() )
					{
						folderView=viewName;
					}
				}
			      String roleName = CurrentCTSPreferences.getUserDepartement();
			      RoleAPI rapi = new RoleAPI(roleName);
			      String orgId = String.valueOf(rapi.getRole().getRoleID());
			      if ((orgId != null) && (orgId.length() > 0))
			      {
			        if (documentCategory.equalsIgnoreCase("incoming"))
			        {
			          htfolderdata.put("TARGET_NAME", roleName);
			          htfolderdata.put("TARGET", orgId);
			        }
			        else if (documentCategory.equalsIgnoreCase("outgoing"))
			        {
			          htfolderdata.put("SOURCE_NAME", roleName);
			          htfolderdata.put("SOURCE", orgId);
			        }
			        else
			        {
			          htfolderdata.put("SOURCE", orgId);
			          htfolderdata.put("SOURCE_NAME", roleName);
			        }
			        if ((delegatedUserGctId != "0") && (delegatedUserGctId != "")) {
			          htfolderdata.put("DELEGATE_FOR", delegatedUserGctId);
			        }
			        
			        htfolderdata.put("DOCUMENT_CATEGORY_ID", templateID);
					htfolderdata.put("TEMPLATE_VIEW", folderView);
			        
			        Calendar cal = Calendar.getInstance();
			        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
			        String gregorianDate = dateFormat.format(cal.getTime());
			        String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
			        htfolderdata.put("CREATION_DATE", new Date());
			        htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
			        

			        Correspondence c = new Correspondence(htfolderdata);
			        transferId = c.createDraft(dest, htfolderdata, (ESDocParams[])lstuploadedfiles.toArray(new ESDocParams[lstuploadedfiles.size()]), "", "");
			        folderId = String.valueOf(c.getId());
			        jsonRet.put("FolderId", String.valueOf(c.getId()));
			        jsonRet.put("TransferId", transferId);
			        jsonRet.put("documentID", String.valueOf(c.getId()));
			        jsonRet.put("FolderView", folderView);
			        
			        callAuditTrail(String.valueOf(c.getId()), transferId, "", "", "CREATECORRESPONDENCE", "createcorrespondencebyscanning");
			        
			        return jsonRet;
			      }
			    }
			    catch (Exception e)
			    {
			      e.printStackTrace();
			      jsonRet.put("Error", e.getMessage());
			      

			processJsonO(jsonRet);
		}
		return jsonRet;
	}

	public void cmd_createcorrespondencebytemplate() throws Exception {
		token = getParamS("TokenHidden", "");
		String documentCategory = getParamS("documentCategory", "");
		String templatePath = getParamS("templatePath", "");
		String templateID = getParamS("templateID", "");
		String fileName = getParamS("FileName", "");
		transferId = getParamS("TransferId", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		folderId = "";
		String folderName = "";
		String attachtype = "";

		String fromWhere = getParamS("fromWhere", "");
		String result = "";

		File f = new File(templatePath);
		if (fileName.equalsIgnoreCase("")) {
			fileName = f.getName();
		}
		ESDocParams esParams = new ESDocParams(f);
		org.json.JSONObject Jobj = null;
		if (transferId == "") {
			Jobj = cmd_createdocumentwithfile();
			folderName = "1S";
			attachtype = "C";
			Jobj.put("CreateFromFile", "true");

			folderId = Jobj.getString("documentID");

			Attachment attach = new Attachment();
			//attach.addFile(token, folderId, fileName, documentId, esParams, attachtype, Boolean.valueOf(true));
			processJsonO(Jobj);
		} else {
			if ("Internal".equals(fromWhere)) {
				result = Correspondence.NewCorrespondenceByTemplate(token, documentCategory, transferId,
						delegatedUserGctId, fromWhere);
			} else {
				result = Correspondence.NewCorrespondenceByTemplate(token, documentCategory, transferId,
						delegatedUserGctId);
			}
			//callAuditTrail(folderId, transferId, "", "", "CREATECORRESPONDENCE", "createcorrespondencebytemplate");

			Attachment attach = new Attachment();
			folderName = "1S";
			attachtype = "C";
			attach.addFile(token, folderName, fileName, result, esParams, attachtype, Boolean.valueOf(true));
			processString(result);
		}
	}
	
	
	public void cmd_getallroles()throws Exception
    {
	    List<RoleAPI> listRoles 						= RoleOrg.getRolesList();
		JSONArray jsonRet 								= new JSONArray();
	    
		for(RoleAPI role: listRoles)
        {
	    	jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(role)));
        }
		comments = "Returned Roles: " + listRoles.toString();
	    processJsonA(jsonRet);
    }
	
	public void cmd_linkedmailslist() throws Exception 
	{
		token = getParamS("token", "");
		String isLink = getParamS("isLink", "");
		folderId = getParamS("documentId", "");
		String auditTrailStr = "linkedmailslist";
		if(isLink != null && "0".equals(isLink)){
			auditTrailStr = "icharamailslist";
		}
		processJsonO(new org.json.JSONObject().put("LinkedMailsListResult",new CTSLinkedMail().getLinkedMailList_new(folderId,isLink)));
		//callAuditTrail(documentId, "", "", "", "SEND", auditTrailStr);
	}
	
	public void cmd_linkeddocumentns() throws Exception {
		folderId = getParamS("folderId", "");
		String documentId = getParamS("documentId", "");
		String documentType = getParamS("documentType", "");
		List<String> linkedMails = new ArrayList<String>();
//		if("Outgoing".equalsIgnoreCase(documentType)){
			List<FolderLinkView> allLinkedFolders = new FolderLinkView().getLinkedDocument(folderId);
			linkedMails.add(String.valueOf(allLinkedFolders.size()));
			processJsonO(new org.json.JSONObject().put("isLinkedDocument",allLinkedFolders.size()));
//		}else{
//			processJsonO(new org.json.JSONObject().put("isLinkedDocument",1));
//		}
//				new CTSLinkedMail().getLinkedDocuments(folderId)));
//		callAuditTrail(folderId, "", "", "", "SEND", "linkeddocumentns");
	}
	
	public void cmd_addlinkedmail() throws Exception {
		String data = getParamS("data", "");
		
		if (!data.equalsIgnoreCase("")) {
			org.json.JSONObject jsonOb = new org.json.JSONObject(data);
			String currentDocumentId = jsonOb.getString("currentDocumentId");
			String token = jsonOb.getString("token");
 			
			  String isLink  = "0" ;
			if(jsonOb.has("isLink")){
				  isLink = jsonOb.getString("isLink");
			  if(isLink  == null  || isLink.isEmpty())
				  isLink  = "0" ;
			}
			
			
			String delegateFor = jsonOb.getString("delegateFor");
			org.json.JSONArray linkedDocumentId = jsonOb.getJSONArray("linkedDocumentIds");
			org.json.JSONArray linkedTransferId = null ;
			if(jsonOb.has("linkedTransferIds"))
			linkedTransferId= jsonOb.getJSONArray("linkedTransferIds");
			
			boolean isSuccess = new FolderLink().addLinkedMail(token, currentDocumentId, linkedDocumentId, delegateFor,isLink);
			if(isSuccess)
			{
				if(isLink != null && "1".equals(isLink))
				{
					Audit auditFolder = null;
					String linkedDoc = null;
					FolderTransfer ft = new FolderTransfer();
					
					for(int i = 0 ; i< linkedDocumentId.length();i++)
					{
						linkedDoc = linkedDocumentId.getString(i); 
						
						SqlTool.execute("CTS", "update CTS_TRANSFER set transfer_status = 'Closed',CLOSEDBY_ID = 'link' "
					              +"where dkey in (select ft.TRANSFER_ID from CTS_FOLDER_TRANSFER_INBOX ft where ft.FOLDER_ID = "+linkedDoc+") and transfer_type= 'TO'");
//						String documentId = transfer.getFolderID();
						boolean result = Correspondence.completeMainCorrespondence(linkedDoc);
						if (result) {
							ft = ft.getFolderTransferFromDocId(linkedDoc);
							Transfer transfer = new Transfer(ft.getStringAttribute("TRANSFER_ID", ""));
							auditFolder = CTSUtilities.auditTrail(transfer.getFolder(), null, "COMPLETE");
						}
						
				if( linkedTransferId !=  null   ){
					SqlTool.execute("CTS", "update CTS_TRANSFER set IS_FOLLOWUP_CLOSED = '1',followup_end_date = sysdate "
				               +"where dkey = "+linkedTransferId.getString(i)+" "
				                 +"and exists (select 1 from cts_transfer cs "
				                 + "            where cs.TRANSFER_FOLLOWUP = '1' "
				                               + "and cs.folder_id = "+linkedDocumentId.getString(i)+" )");
				}
						
					}
				}
				
				for (int i = 0; i < linkedDocumentId.length(); i++) {
					callAuditTrail(currentDocumentId, "", linkedDocumentId.getString(i), "", "SEND", "addlinkedmail");
				}
			}
			processJsonO(new org.json.JSONObject().put("AddLinkedMail", isSuccess));
		}
	}
	
	public void cmd_deletelinkedmail() throws Exception {
		String listFolderIds = getParamS("listFolderIds", "");
		String isLink= getParamS("isLink", "");
		String listLinkedFolderIds = getParamS("listLinkedFolderIds", "");

		new FolderLink().deletelinkfolder(listFolderIds, listLinkedFolderIds,isLink);
		
		// re open the linked document in case of tasdeed
		/*if(isLink.equals("1"))
		{
			// iterate over linked folder list, change the status of each document, change the status of the last transfer of type TO
			String[] linkedList = listFolderIds.split(",");
			for(String linkedFolder : linkedList)
			{
				String lastTransfer = PSDUtils.getLastTOTransfer(linkedFolder);
				PSDUtils.reopenTransfer(lastTransfer);
				PSDUtils.reopenDocument(linkedFolder);
			}
		}*/

		String[] FolderIdList = listFolderIds.split(",");
		String[] referenceList = listLinkedFolderIds.split(",");
		for (int i = 0; i < FolderIdList.length; i++) {
			callAuditTrail(FolderIdList[i], "", referenceList[i], "", "SEND", "deletelinkedmail");
		}
		processString("true");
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
			String methodName = "cmd_" + sCmd.toLowerCase();
			Method mMeth = getClass().getMethod(methodName, (Class[]) null);
			mMeth.invoke(this, (Object[]) null);
			callAuditTrail(methodName);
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
	
	public void cmd_classificationlist() throws Exception
	{
		String type = getParamS("type", "");
		String departmentName = getParamS("departmentName", "");
		JSONArray classificationList = new CTSClassificationEntity().getAgencyClassifications(departmentName,Long.valueOf(type));
		comments = "Returned Classifications: " + classificationList.toString();
		processJsonA(classificationList);
		//callAuditTrail(departmentName, "", "", "", "SEND", "classificationlist");
	}
	
	public void cmd_adddocumentclassification() throws Exception
	{
		folderId = getParamS("folderId", "");
		String userCode = getParamS("userCode", "");
		String classificationId= getParamS("classificationId", "");
		processJsonO(new JSONObject().put("AddClassificationResult", new CTSFolderClassificationEntity().addDocumentClassification(folderId, classificationId, userCode)));
		//callAuditTrail(userCode, "", "", "", "SEND", "adddocumentclassification");
	}
	
	public void cmd_editdocumentclassification() throws Exception
	{
		folderId = getParamS("folderId", "");
		String dkey = getParamS("classificationFolderDkey", "");
		String newClassificationId= getParamS("newClassificationId", "");
		processJsonO(new JSONObject().put("EditClassificationResult", new CTSFolderClassificationEntity().editDocumentClassification(Integer.valueOf(dkey), newClassificationId, folderId)));
		//callAuditTrail(newClassificationId, "", "", "", "SEND", "editdocumentclassification");
	}
	
	public void cmd_consultantbyid() throws Exception
	{
		String id = getParamS("id", "");
		CTSConsultantEntity ctsConsultantEntity = new CTSConsultantEntity(id);
		
		processJsonO(new JSONObject().put("Comment", ctsConsultantEntity.getAttribute(CTSConsultantEntity.Table.CONSULTANT_COMMENT)));
		//callAuditTrail(id, "", "", "", "SEND", "consultantbyid");
	}
	
	public void cmd_addconsultant() throws Exception
	{
		folderId = getParamS("folderId", "");
		String consultantId = getParamS("consultantId", "");
		String consultantId2 = getParamS("consultantId2", "");
		String transferType = getParamS("transferType", "");
		String comment= getParamS("comment", "");
		processJsonO(new JSONObject().put("AddConsultantResult", new CTSConsultantEntity().addConsultant(folderId, consultantId, consultantId2, comment,transferType)));
		//callAuditTrail(consultantId, "", "", "", "SEND", "addconsultant");

	}
	
	public void cmd_editconsultantcomment() throws Exception
	{
		String comment = getParamS("comment", "");
		String dkey = getParamS("consultantDkey", "");
		processJsonO(new JSONObject().put("EditConsultantResult", new CTSConsultantEntity().editConsultant(Integer.valueOf(dkey), comment)));
		//callAuditTrail(dkey, "", "", "", "SEND", "editconsultantcomment");
	}
	
	public void cmd_editconsultantsubject() throws Exception
	{
		String subject = getParamS("Subject", "");
		String dkey = getParamS("consultantCommentId", "") !=null ? getParamS("consultantCommentId", "") : "null";
		processJsonO(new JSONObject().put("EditConsultantSubjectResult", new CTSConsultantEntity().editConsultantSubject(Integer.valueOf(dkey), subject)));
		//callAuditTrail(dkey, "", "", "", "SEND", "editconsultantsubject");
	}
	
	
	public void cmd_setfollowupduedate() throws Exception {
		String dueDate = getParamS("dueDate", "");
		String gregorianDate = getParamS("gregorianDate", "");
		transferId = getParamS("transferId", "");
		comments = "Followup date set to: " + dueDate + " Hijri, " + gregorianDate + " Gregorian.";
		processJsonO(new org.json.JSONObject().put("FollowupDueDateResult", new CTSTransferFollowup().setDueDateForFollowup(transferId, dueDate, gregorianDate)));
		//callAuditTrail("", "", "", "", "SEND", "setfollowupduedate");
	}
	public void cmd_setfollowupfinaldate() throws Exception {
		String dueDate = getParamS("dueDate", "");
		String gregorianDate = getParamS("gregorianDate", "");
		transferId = getParamS("transferId", "");
		comments = "Followup final date set to: " + dueDate + " Hijri, " + gregorianDate + " Gregorian.";
		processJsonO(new org.json.JSONObject().put("FollowupDueDateResult", new CTSTransferFollowup().setFinalDateForFollowup(transferId, dueDate, gregorianDate)));
		//callAuditTrail("", "", "", "", "SEND", "setfollowupFinaldate");
	}
	
	public void cmd_completefollowup() throws Exception {
		transferId = getParamS("transferId", "");
		comments = getParamS("comment", "");
		processJsonO(
				new org.json.JSONObject().put("CompleteResult", new CTSTransferFollowup().completeFollowup(transferId, comments)));
		//callAuditTrail("", "", comment, "", "SEND", "completefollowup");
	}
	public void cmd_reopenfollowup() throws Exception {
		transferId = getParamS("transferId", "");
		comments = getParamS("comment", "");
		processJsonO(
				new org.json.JSONObject().put("CompleteResult", new CTSTransferFollowup().reopenFollowup(transferId, comments)));
		//callAuditTrail("", "", comment, "", "SEND", "reopenfollowup");
	}
	
	public void cmd_getnotificationshare()throws Exception
    {
		String userCode   = getParamS("userCode", ""); 
		HashMap map = new HashMap();
		SqlTool.selectOneRecordToMap("CTS", "select dkey, title, subject from NEWS_AND_INFO n "
		                 		            +"where not exists (select 1 from user_read_news un "
		                 		            + "where un.news_id = n.DKEY and un.user_id = "+userCode+")"
		                 		            + " and dkey = (select max(dkey) from NEWS_AND_INFO)"
		                 		            + "order by dkey desc, date_created desc ", map);
		JSONArray jsonRet = new JSONArray();
		if(map.size() > 0)
			jsonRet.put(CTSUtilities.getJsonObjectData(new NotificationShare(map.get("DKEY").toString(),map.get("TITLE").toString(),map.get("SUBJECT").toString())));
		comments = "Returned notification: " + jsonRet.toString();
	    processJsonA(jsonRet);
    }
	
	public void cmd_updatenotificationshare()throws Exception
	{
		String userCode   = getParamS("userCode", ""); 
		String newsId   = getParamS("newsId", ""); 
		String sql = "insert into  user_read_news select (select nvl(max(dkey),0) from user_read_news) + 1,"+ userCode + ","+newsId+ " from dual";
		SqlTool.execute("CTS", sql);
		comments = "Executed Statment: " + sql;
		processString("");
	}
	
	public void cmd_updatemultiplebarcode()throws Exception
	{
		String ctsActiveUser = getParamS("ctsActiveUser", ""); 
		String ctsMaxUserPrivacy = getParamS("ctsMaxUserPrivacy", ""); 
		String ctsDepartment = getParamS("ctsDepartment", ""); 
		String barcodeSpan = getParamS("barcodeSpan", "").replaceAll(", ", "','"); 
    	
		SqlTool.execute("CTS", "update cts_transfer set accepted = 1 "
						 + " where dkey in (select transfer_id "
							              + " from cts_folder_transfer "
							              + " where reference_number in ('"+barcodeSpan+"')"
							              + " and ((TRANSFER_TO = '"+ctsActiveUser+"' and COALESCE(privacy,'0') <= '"+ctsMaxUserPrivacy+"')"
							              + " or (TRANSFER_TO_DEPT in('"+ctsDepartment+"') and COALESCE(privacy,'0') <= '"+ctsMaxUserPrivacy+"')))");
		
		processString("");
	}
	
	public void cmd_updatesessionforsearch()throws Exception
	{
		String userSearchDepartment = CurrentESSession.getAttributeString((String)"ctsUserSearchDepart", (String)"");
		userSearchDepartment = userSearchDepartment.replace(",", "),(1, ");
        userSearchDepartment = "(1, " + userSearchDepartment + ")";
        
        CurrentESSession.setAttribute("ctsSearchDepartUpdated", userSearchDepartment);
        comments = "Attributes 'ctsSearchDepartUpdated' is set to: " + userSearchDepartment;
        
	}
	
	public void cmd_deletesessionforsearch()throws Exception
	{
		CurrentESSession.removeAttribute("ctsSearchDepartUpdated");
	}
	
	public void cmd_multitransferswithstringdocsent() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		org.json.JSONObject jsonData = new org.json.JSONObject(data);
		String documentId = jsonData.getString("document");
		String transferId = jsonData.getString("parentTransfer");
		String isRetransfer = jsonData.getString("isRetransfer");
		String refNumber = ""; 

		jsonRet.put("MultiTransfersWithStringDocumentIdsResult",PSDManager.createMultiTransfersSent(data));
		try
		{
			CTSMail.sendMailForTransfer(data);
		}
		catch(Exception ex)
		{
			// Ignore the exception as it is printed out inside the sendMailForTransfer() method.
		}
		
		String[] documentsIds = documentId.split(",");
		String[] transferIds = transferId.split(",");
		for (int i = 0; i < documentsIds.length; i++) 
		{
			refNumber = new Folder(documentsIds[i]).getStringAttribute("REFERENCE_NUMBER");
//			callAuditTrail(documentsIds[i], transferIds[i], refNumber, "", "SEND", "transfercorrespondence");
			if(isRetransfer.equals("1"))
			{
				SqlTool.execute("CTS", "Delete from CTS_TRANSFER_HISTORY where TRANSFER_ID = "+transferIds[i]);
//				SqlTool.execute("CTS", "Delete from CTS_AUDIT where TRANSFER_ID = "+transferIds[i]);
				SqlTool.execute("CTS", "Delete from CTS_FOLDER_LOCK where TRANSFER_ID = "+transferIds[i]);
				SqlTool.execute("CTS", "Delete from cts_transfer where dkey = "+transferIds[i]);
			}
		}
		
		processJsonO(jsonRet);
	}
	
	public void cmd_multitransferswithstringdocumentids() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		org.json.JSONObject jsonData = new org.json.JSONObject(data);
		String documentId = jsonData.getString("document");
		String transferId = jsonData.getString("parentTransfer");
		String[] documentsIds = documentId.split(",");
		String[] transferIds = transferId.split(",");
		String refNumber = ""; 
		String fromWhere = "";
		String isceda="";
		  if(jsonData.has("fromWhere")){
			  
			  fromWhere=  jsonData.getString("fromWhere");
		  }
		
		if("Search".equals(fromWhere) || "SearchCC".equals(fromWhere))
		{
			jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfersSearch(data,fromWhere));
		}
		else
		{
			jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfers(data));
		}

		try
		{
			CTSMail.sendMailForTransfer(data);
		}
		catch(Exception ex)
		{
			// Ignore the exception as it is printed out inside the sendMailForTransfer() method.
		}
		
		processJsonO(jsonRet);
		for (int i = 0; i < documentsIds.length; i++) 
		{
		    Folder f = new Folder(documentsIds[i]);
			refNumber = f.getStringAttribute("REFERENCE_NUMBER");
			isceda=f.getStringAttribute("ISCEDA");
			jsonData.put("isceda", isceda);
			data=jsonData.toString();
			callAuditTrail(documentsIds[i], transferIds[i], refNumber, "", "SEND", "transfercorrespondence");
		}
	}
	
	
	public void cmd_multitransferswithstringdocsentonbehalf() throws Exception {
		String data = getParamS("data", "");
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		org.json.JSONObject jsonData = new org.json.JSONObject(data);
		String documentId = jsonData.getString("document");
		String transferId = jsonData.getString("parentTransfer");
		String[] documentsIds = documentId.split(",");
		String[] transferIds = transferId.split(",");
		String refNumber = ""; 
		String fromWhere = "";
		String isceda="";
		  if(jsonData.has("fromWhere")){
			  
			  fromWhere=  jsonData.getString("fromWhere");
		  }
		
		if("Search".equals(fromWhere) || "SearchCC".equals(fromWhere))
		{
			jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfersSearch(data,fromWhere));
		}
		else
		{
			jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfers(data));
		}

		try
		{
			CTSMail.sendMailForTransfer(data);
		}
		catch(Exception ex)
		{
			// Ignore the exception as it is printed out inside the sendMailForTransfer() method.
		}
		
		processJsonO(jsonRet);
		for (int i = 0; i < documentsIds.length; i++) 
		{
		    Folder f = new Folder(documentsIds[i]);
			refNumber = f.getStringAttribute("REFERENCE_NUMBER");
			isceda=f.getStringAttribute("ISCEDA");
			jsonData.put("isceda", isceda);
			data=jsonData.toString();
			callAuditTrail(documentsIds[i], transferIds[i], refNumber, "", "SEND", "transfercorrespondence");
		}
	}
	
	public void cmd_accepttransfers() throws Exception
	{
		String transferIds = getParamS("transferIds","");
		JSONArray transferIdsArray = new JSONArray(transferIds);
		DBUtil db = null;
		StringBuffer sb = new StringBuffer();
		List<Integer> smsList = new ArrayList<Integer>();
		for (int i = 0 ; i< transferIdsArray.length(); i++)
		{
			int dkey = Integer.parseInt(transferIdsArray.getString(i));
			Transfer transfer = new Transfer(dkey+"");
			LockManager.get().lockCorrespondence(transfer, "", "");
			if(i == 0)
			{
				sb.append(dkey);
			}
			else
			{
				sb.append(",").append(dkey);
			}
			smsList.add(dkey);
			callAuditTrail(transfer.getFolderID(), transfer.getID(), "", "", "", "cmd_accepttransfers");
		}
		PreparedStatement preparedStatement = null;
		try  {   
			db = new DBUtil("CTS"); 
			
			String sqlTimestampInsertStatement = "UPDATE CTS_TRANSFER set accepted = ? ,accepted_date = ?,accepted_date_hijri = ?,accepted_by=?,accepted_by_id=? where dkey in ("+sb.toString()+")";    
			preparedStatement  = db.getConnection().prepareStatement(sqlTimestampInsertStatement);       
			preparedStatement.setString(1, "1");       
			preparedStatement.setTimestamp(2, getTodayTimestamp()); 
			
			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:MM:ss");
			String gregorianOperationTime = dateFormat.format(cal.getTime());
			String acceptDateHijri = PSDManager.convertDateToHijri(gregorianOperationTime);
			
			preparedStatement.setString(3, acceptDateHijri); 
			preparedStatement.setString(4, CurrentESSession.getUserCode());       //CurrentESSession.getAttributeString("userkey", "")
			preparedStatement.setString(5, CurrentESSession.getAttributeString("userkey", ""));
			// (4) execute the sql timestamp insert statement, then shut everything down      
			preparedStatement.executeUpdate();
			
			// Send SMS in case the document is incoming and phone number is registered, and the transfer is TO 
			PSDUtils.sendSMS(smsList);
		}  
		finally  
		{  
			DBUtil.closePrepareStatement(preparedStatement);  
			DBUtil.close(db);   
		}
		processString("Success");
	}
	
	public void cmd_acceptoriginaltransfers() throws Exception
	{
		String transferIds = getParamS("transferIds","");
		JSONArray transferIdsArray = new JSONArray(transferIds);
		DBUtil db = null;
		StringBuffer sb = new StringBuffer();
		List<Integer> smsList = new ArrayList<Integer>();
		for (int i = 0 ; i< transferIdsArray.length(); i++)
		{
			int dkey = Integer.parseInt(transferIdsArray.getString(i));
			Transfer transfer = new Transfer(dkey+"");
			LockManager.get().lockCorrespondence(transfer, "", "");
			if(i == 0)
			{
				sb.append(dkey);
			}
			else
			{
				sb.append(",").append(dkey);
			}
			smsList.add(dkey);
//			callAuditTrail(transfer.getFolderID(), transfer.getID(), "", "", "", "cmd_accepttransfers");
		}
		PreparedStatement preparedStatement = null;
		try  {   
			db = new DBUtil("CTS"); 
			
			String sqlTimestampInsertStatement = "UPDATE CTS_TRANSFER set ACCEPT_ORIGINAL = ?  where dkey in ("+sb.toString()+")";    
			preparedStatement  = db.getConnection().prepareStatement(sqlTimestampInsertStatement);       
			preparedStatement.setString(1, "0");       
			// (4) execute the sql timestamp insert statement, then shut everything down      
			preparedStatement.executeUpdate();
			
			// Send SMS in case the document is incoming and phone number is registered, and the transfer is TO 
			PSDUtils.sendSMS(smsList);
		}  
		finally  
		{  
			DBUtil.closePrepareStatement(preparedStatement);  
			DBUtil.close(db);   
		}
		processString("Success");
	}
	
	public void cmd_rejecttransfers()throws Exception
	{
		String transferIds = getParamS("transferIds","");
		String rejectReason = getParamS("rejectReason","");
		JSONArray transferId = new JSONArray(transferIds);
			for (int i = 0 ; i<transferId.length();i++)
			{
				String dkey = transferId.getString(i);
				int newTransferId = replyToUsersRejection(dkey,rejectReason);
				updateCurrentTransfer(Integer.valueOf(dkey),newTransferId);
				callAuditTrail("", dkey, "", "", "", "cmd_rejecttransfers");
			}
			processString("Success");
	}
	
	public JSONArray replyToUsers(String transferId,String rejectReason)
	{
		JSONArray result 		 = new JSONArray();
		ArrayList<Recepient> rec = new ArrayList<Recepient>(); 
		Transfer transfer	 	 = null;
		try 
		{
			transfer 	= new Transfer(transferId);
			String 	  to 	= transfer.getStringAttribute("TRANSFER_FROM_DEPT", "");
			Recepient toRec = new Recepient(ActorType.ROLE , to, TransferType.TO);
			rec.add(toRec);
			
			String purpose = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
			String subject = transfer.getStringAttribute("TRANSFER_SUBJECT", "");
			
			String user =  CurrentCTSPreferences.getCtsUser();
			String department =  CurrentCTSPreferences.getUserDepartement();
			
			TransferData transferData = new TransferData(transfer,rec,purpose,subject,rejectReason);
			ObjectList<Transfer> data =  transferData.createTransfers(user,department);
			result.put("SUCCESS");
			result.put(data.get(0));
		} 
		catch (Exception e) {
			result.put(e.getMessage());
			e.printStackTrace();
		}
		return result;
	}
	
	public int replyToUsersRejection(String transferId,String rejectReason)
	{
		JSONArray result 		 = new JSONArray();
		ArrayList<Recepient> rec = new ArrayList<Recepient>(); 
		Transfer transfer	 	 = null;
		int newTransferId     = 0;
		try 
		{
			transfer 	= new Transfer(transferId);
			String 	  to 	= transfer.getStringAttribute("TRANSFER_FROM_DEPT", "");
			Recepient toRec = new Recepient(ActorType.ROLE , to, TransferType.TO);
			rec.add(toRec);
			
			String purpose = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
			String subject = transfer.getStringAttribute("TRANSFER_SUBJECT", "");
			
			String user =  CurrentCTSPreferences.getCtsUser();
			String department =  CurrentCTSPreferences.getUserDepartement();
			
			TransferData transferData = new TransferData(transfer,rec,purpose,subject,rejectReason);
			ObjectList<Transfer> data =  transferData.createTransfers(user,department);
			newTransferId = Integer.valueOf(data.get(0).getID());
		} 
		catch (Exception e) {
			result.put(e.getMessage());
			e.printStackTrace();
		}
		return newTransferId;
	}
	
	public void updateCurrentTransfer(int dkey,int newTransferId) throws Exception
	{
		PreparedStatement preparedStatement = null;
		DBUtil db =  null;
		try  {   
			db = new DBUtil("CTS"); 
			
			String sqlUpdateStatemtn = "UPDATE CTS_TRANSFER set REJECTED  = 1,ACCEPT_ORIGINAL=0 WHERE DKEY IN (?,?)";    
			preparedStatement  = db.getConnection().prepareStatement(sqlUpdateStatemtn);       
			preparedStatement.setInt(1, dkey);     
			preparedStatement.setInt(2, newTransferId); 
			preparedStatement.execute();
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closePrepareStatement(preparedStatement);
		}
	}	
	
	private void deleteTransfer(Transfer t) throws Exception {
		Attachment attachment = new Attachment();
		TransferHistory transferHistory = new TransferHistory();
		List<Attachment> attRec = attachment.getAttachementRecByTransfer(folderId, t.getID());
		for (int j = 0; j < attRec.size(); j++) {
			Attachment a = new Attachment();
			a = (Attachment) attRec.get(j);
			a.deleteAttachedFiles();
			a.delete();
		}
		transferHistory.deleteParentTranferHistory(t.getID());
		t.delete();
	}
	
	public void cmd_recalltransfer() throws Exception {
		try {
			token = getParamS("token", "");
			folderId = getParamS("documentId", "");
			transferId = getParamS("transferId", "");
			Transfer transfer = new Transfer(transferId);
			String parentTransfer = transfer.getParentID();
			boolean isNotInbox = transfer.checkControleRecall(parentTransfer).booleanValue();

			if (!isNotInbox) {
				List<Transfer> transf = transfer.getTransferChildren(parentTransfer);
				if (transf.size() >= 1) {
					for (int i = 0; i < transf.size(); i++) {
						Transfer tr = (Transfer) transf.get(i);
						if ("CC".equalsIgnoreCase((String) tr.getAttribute(Transfer.Table.TRANSFER_TYPE))) {
							deleteTransfer(tr);
							continue;
						}
					}
				}
				if(new Transfer(parentTransfer).getParentID().equalsIgnoreCase("-1")) {
					transfer.updateStatus(parentTransfer, "Created");
				}else {
					transfer.updateStatus(parentTransfer, "Inbox");
				}
				transfer.updateStatus(transferId, "Withdrawn");
				//handleNotifications(folderId);
				processString("true");
			} else {
				processString("false");
			}
		} catch (Exception e) {
			System.out.println("Failed to recall transfer " + transferId + " due to the following error: " + e.getMessage());
		}
	}
	
	private void handleNotifications(String folderId) {

		ConcurrentHashMap<String, Vector<String>> activeUserIds = CTSNotificationService.getActiveUserIds();
		org.json.JSONArray sessionIdArr = new org.json.JSONArray();

		CTSObjectsFactory<CTSPendingNotifications> ctsPendingNotifications = new CTSObjectsFactory(CTSPendingNotifications.class, "CTS_PENDING_NOTIFICATIONS");
		ObjectList<CTSPendingNotifications> ctsPendingNotificationList;
		
		try {
			ctsPendingNotificationList = ctsPendingNotifications.listWhere("FOLDER_ID =" + folderId + " AND TRANSFER_ID =" + transferId);
			CTSNotificationService.prepareRecallSessionIdList(folderId, transferId, ctsPendingNotificationList, activeUserIds, sessionIdArr);
		} catch (Exception e) {
			System.out.println("Failed to send notifications to recall folder-id " + folderId + " due to the following error: " + e.getMessage());
		}
	}
	
	public void cmd_getremainingcombos() throws Exception {
		processJsonO(new CTSAttributes().getAllRemainingCombos());
	}
	
	public void cmd_getdocumentbyidwithlinked() throws Exception {
		folderId = getParamS("documentId", "");
	//	String linkingDirection = getParamS("linkType", "");
		
		JSONObject resultDocument = CTSBaseDocument.getDocumentById(folderId);

		FolderLinkView linkedByDocument = new FolderLinkView();
		List<FolderLinkView> linkedByLst = linkedByDocument.getLinkedFolderReverse(folderId);
		
		/*if (linkingDirection.contentEquals("linkingTo")) {
			linkedByLst = linkedByDocument.getLinkingFolderReverse(null, folderId);
		} else {
			linkedByLst = linkedByDocument.getLinkedFolderReverse(null, folderId);
		}*/
		
	/*	if(linkedByLst != null && linkedByLst.size()>0)
		{
			String linkedById = String.valueOf(linkedByLst.get(0).getAttribute(FolderLinkView.Table.FOLDERID));
			/*if (linkingDirection.contentEquals("linkingTo")) {
				linkedById = String.valueOf(linkedByLst.get(0).getAttribute(FolderLinkView.Table.LINKED_FOLDER_ID));
			} else {
				linkedById = String.valueOf(linkedByLst.get(0).getAttribute(FolderLinkView.Table.FOLDERID));
			}*/
		/*
			String Recipient="";
			String language = CurrentESSession.getPreferedUserLanguage().toUpperCase();
			if (language.equalsIgnoreCase("AR")) {
			 Recipient= SqlTool.selectOneString("CTS", "select TOP 1 cr.DESCRIPTION_AR   " + 
					" from TAKAMOL_CTS..CTS_TRANSFER ct  left join TAKAMOL_PORTAL..CSROLE cr  " + 
					"   on ct.transfer_to_dept = cr.DKEY  where ct.folder_id = " + linkedById +
					" order by ct.DKEY desc ");
			}else {
				Recipient= SqlTool.selectOneString("CTS", "select TOP 1 cr.DESCRIPTION   " + 
						" from TAKAMOL_CTS..CTS_TRANSFER ct  left join TAKAMOL_PORTAL..CSROLE cr  " + 
						"   on ct.transfer_to_dept = cr.DKEY  where ct.folder_id = " + linkedById +
						" order by ct.DKEY desc ");
			}

			
			JSONObject linkedByDocumentJson = CTSBaseDocument.getDocumentById(linkedById);
			resultDocument.put("LinkedByReference", linkedByDocumentJson.get("ReferenceNumber"));
			resultDocument.put("LinkedBySubject", linkedByDocumentJson.get("Subject"));
			resultDocument.put("LinkedByFrom", linkedByDocumentJson.get("Sender"));
			resultDocument.put("LinkedByTo", Recipient);
			resultDocument.put("LinkedByDate", linkedByDocumentJson.get("RegisterDate"));
			resultDocument.put("LinkedByType", clsStaticData.transKeyWord((String.valueOf(linkedByDocumentJson.get("Category"))), CurrentESSession.getPreferedUserLanguage()));
		}
		comments = "Results: " + resultDocument.toString();
		processJsonO(
				new org.json.JSONObject().put("GetDocumentByIdResult", resultDocument));
		*/
		JSONArray linkedByArray = new JSONArray();

		if (linkedByLst != null && !linkedByLst.isEmpty()) {

		    String language = CurrentESSession.getPreferedUserLanguage().toUpperCase();

		    for (int i = 0; i < linkedByLst.size(); i++) {

		        String linkedById = String.valueOf(
		                linkedByLst.get(i).getAttribute(FolderLinkView.Table.FOLDERID)
		        );

		        String recipient;

		        if (language.equalsIgnoreCase("AR")) {
		            recipient = SqlTool.selectOneString(
		                "CTS",
		                "SELECT TOP 1 COALESCE(cr.DESCRIPTION_AR, eo.ORG_NAME_AR) " +
		                "FROM TAKAMOL_CTS..CTS_TRANSFER ct " +
		                "LEFT JOIN TAKAMOL_PORTAL..CSROLE cr " +
		                "       ON ct.transfer_to_dept = cr.DKEY " +
		                "LEFT JOIN TAKAMOL_CTS..CTS_EXT_ORGANIZATION eo " +
		                "       ON ct.transfer_to_dept = eo.DKEY " +
		                "WHERE ct.folder_id = " + linkedById + " " +
		                "AND ct.TRANSFER_TYPE = 'TO' " +
		                "ORDER BY ct.DKEY DESC"
		            );
		        } else {
		            recipient = SqlTool.selectOneString(
		                    "CTS",
		                    "SELECT TOP 1 COALESCE(cr.DESCRIPTION, eo.ORG_NAME) " +
		                    "FROM TAKAMOL_CTS..CTS_TRANSFER ct " +
		                    "LEFT JOIN TAKAMOL_PORTAL..CSROLE cr " +
		                    "       ON ct.transfer_to_dept = cr.DKEY " +
		                    "LEFT JOIN TAKAMOL_CTS..CTS_EXT_ORGANIZATION eo " +
		                    "       ON ct.transfer_to_dept = eo.DKEY " +
		                    "WHERE ct.folder_id = " + linkedById + " " +
		                    "AND ct.TRANSFER_TYPE = 'TO' " +
		                    "ORDER BY ct.DKEY DESC"
		                );
		            } 

		        JSONObject linkedByDocumentJson = CTSBaseDocument.getDocumentById(linkedById);

		        JSONObject obj = new JSONObject();
		        obj.put("LinkedByReference", linkedByDocumentJson.get("ReferenceNumber"));
		        obj.put("LinkedBySubject", linkedByDocumentJson.get("Subject"));
		        obj.put("LinkedByFrom", linkedByDocumentJson.get("Sender"));
		        obj.put("LinkedByTo", recipient);
		        obj.put("LinkedByDate", linkedByDocumentJson.get("RegisterDate"));
		        obj.put("LinkedByType",
		            clsStaticData.transKeyWord(
		                String.valueOf(linkedByDocumentJson.get("Category")),
		                CurrentESSession.getPreferedUserLanguage()
		            )
		        );

		        linkedByArray.put(obj);
		    }
		}

		resultDocument.put("LinkedByList", linkedByArray);
		processJsonO(
				new org.json.JSONObject().put("GetDocumentByIdResult", resultDocument));

	}
	
	public void cmd_checkdocumentexisting() throws Exception {
		String externalReferenceNumber = getParamS("externalReferenceNumber", "");
		String External_Ref_Date_Hijri = getParamS("EXTERNAL_REF_DATE_HIJRI", "");
		String sendingEntity = getParamS("sendingEntity", "");
		String hijriYear = getParamS("hijriYear", "");
		
		String result = "";
		int index = 0;
		String sql = "select Reference_Number from csfolder where  year = '" + hijriYear+"'  and    external_reference like '" + externalReferenceNumber
				+ "' and REFERENCE_NUMBER is not null   and source =     '" + sendingEntity + "' ";
		DBUtil db = null;
		ResultSet res = null;
		try {
			db = new DBUtil("CTS");
			res = db.execQuery(sql);
			while (res != null && res.next()) {
				if(index != 0){
					result +=" , ";
				}
				result += res.getString("Reference_Number");
 				index++;
			}
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		comments = "Result is '" + result + "' for executed query: " + sql.toString();
		processString(result);
	}
	
	public Timestamp getTodayTimestamp() {
		java.util.Date date = null;
		java.sql.Timestamp timeStamp = null;
		try {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(new Date());
			java.sql.Date dt = new java.sql.Date(calendar.getTimeInMillis());
			java.sql.Time sqlTime = new java.sql.Time(calendar.getTime().getTime());
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
			date = simpleDateFormat.parse(dt.toString() + " " + sqlTime.toString());
			timeStamp = new java.sql.Timestamp(date.getTime());
		} catch (Exception e) {
		}
		return timeStamp;
	}
	
	public void cmd_getpostreportcombos() throws Exception {
		String token = getParamS("token", ""); 
		processJsonO(new CTSAttributes().getPostReportCombos(token));
	}
	
	public void cmd_getrecieptnotecombos() throws Exception {
		String token = getParamS("token", ""); 
		String category = getParamS("category", ""); 
		processJsonO(new CTSAttributes().getRecieptNoteCombos(token, category));
	}
	
	public void cmd_sendtoreceivingenities() throws Exception
	{
		String token  	   = getParamS("token", ""); 
		folderId  = getParamS("documentId", ""); 
		 transferId  = getParamS("transferId", ""); 
		String note  	   = getParamS("note", ""); 
		String delegatedUserGctId  	   = getParamS("delegatedUserGctId", "");
		String delegatedDeptId  	   = getParamS("delegatedDeptId", "");

		PSDManager manager = new PSDManager();
		manager.sendToReceivingEntities(transferId, note, folderId, delegatedUserGctId, delegatedDeptId,token);
		Transfer transfer = new Transfer(transferId);
		Audit audit = CTSUtilities.auditTrail(null, transfer, BamActionsCTSC.CTSCActions.SEND);
		if(!delegatedUserGctId.equalsIgnoreCase("0"))
		{
			transfer.setAttribute(Transfer.Table.DELEGATE_FOR, delegatedUserGctId);
			audit.setAttribute(Audit.Table.DELEGATE_FOR, delegatedUserGctId);
		}
		
		processString("");
	}
	
	public void cmd_replytostructure() throws Exception 
	{
	  try 
	  {
		  token = getParamS("token", "");
		  transferId = getParamS("transferId", "");
		   String instruction = getParamS("instruction", "");
		
		   //byte[] bytes = instruction.getBytes(StandardCharsets.ISO_8859_1);
		  // instruction = new String(bytes, StandardCharsets.UTF_8);
		
		   String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		   String delegatedDeptId = getParamS("delegatedDeptId", "");
		   String publicInstruction = getParamS("publicInstruction", "");
		   Transfer trans = new Transfer();
		   folderId = trans.getFolderID();
		   trans.replyToStructure(transferId, instruction, delegatedUserGctId, delegatedDeptId);
		   processString("true");
		   //CTSUtilities.auditTrail(null, trans, "REPLYPREVSTRUCT");
	  } 
	  catch (Exception e) {
		  processString("false");
	  }
	 }
	
	public void cmd_openlaserficheattachment() throws Exception 
	{
		/*File pdf = null;
		try 
		{
			String token = getParamS("token", "");
			String folderId = getParamS("folderId", "");
			String sql      = "Select TOK_ID from csfolder where dkey = "+folderId;
			String tokID  	= SqlTool.selectOneString("CTS", sql);
			if(tokID != null 
					&& !tokID.equals("0") )
			{
				Integration_MOMRA_MUNStub stub = new Integration_MOMRA_MUNStub();
				ExportImage exportImage = new ExportImage();
				exportImage.setAuthID("77626-009-0000007-41700");
				exportImage.setTocID(5664998);
				ExportImageResponse response 	= stub.exportImage(exportImage);
				
				DataHandler result = response.getExportImageResult();
				final InputStream in = result.getInputStream();
				byte[] attachmentBytes=org.apache.commons.io.IOUtils.toByteArray(in);
				
				pdf = convertImageToPdf(attachmentBytes);
			}
			else
			{
				pdf = new File(clsStaticData.getContextPath()+"/apps/ctsc/no_attachments.pdf");
			}
		} 
		catch (Exception e) {
//			e.printStackTrace();
			String message = e.getMessage();
			pdf = new File(clsStaticData.getContextPath()+"/apps/ctsc/no_attachments.pdf");
		}
		
		this.params.getRespObj().setContentType("application/pdf");
		this.params.getRespObj().setHeader("Content-Disposition", "inline; filename=\"attachment.pdf\"");
		
		ServletOutputStream fop = this.params.getRespObj().getOutputStream();
		FileInputStream fif = new FileInputStream(pdf);
		int data;
		while ((data = fif.read()) != -1) {
			fop.write(data);
		}
					
		fif.close();
		fop.close();*/
	}
	
	private File convertImageToPdf(byte[] attachmentBytes) throws Exception {
		TmpFile pdfFile = TmpFile.createNew("Original Image ", "pdf", true);
		try {
			// Read the Tiff File
			RandomAccessFileOrArray myTiffFile = new RandomAccessFileOrArray(attachmentBytes);
			// Find number of images in Tiff file
			int numberOfPages = TiffImage.getNumberOfPages(myTiffFile);
			Document TifftoPDF = new Document();
			PdfWriter writer = PdfWriter.getInstance(TifftoPDF, new FileOutputStream(pdfFile.getFileObject()));
			writer.setStrictImageSequence(true);
			TifftoPDF.open();
			Image tempImage;
			// Run a for loop to extract images from Tiff file
			// into a Image object and add to PDF recursively
			for (int i = 1; i <= numberOfPages; i++) {

				tempImage = TiffImage.getTiffImage(myTiffFile, i);
				Rectangle pageSize = new Rectangle(tempImage.getWidth(), tempImage.getHeight());
				TifftoPDF.setPageSize(pageSize);
				TifftoPDF.newPage();
				TifftoPDF.add(tempImage);
			}
			TifftoPDF.close();
		} catch (Exception i1) {
			i1.printStackTrace();
		}
		return pdfFile.getFileObject();
	}
	
	public void cmd_addressbookadvance() throws Exception {
		org.json.JSONObject jsonRet = new org.json.JSONObject();

		jsonRet.put("Entities", CTSTransferEntity.getAllOrganizationsAndContactsBySendingRules(getParamS("search", "")));

		processJsonO(jsonRet);
	}
	
	
	public static String removeBase64Header(String base64) {  
        if(base64 == null) return  null;  
        return base64.trim().replaceFirst("data[:]image[/]([a-z])+;base64,", "");  
    }  
    
    public static String getImageType(String base64) {  
        String[] header = base64.split("[;]");  
        if(header == null || header.length == 0) return null;  
        return header[0].split("[/]")[1];  
    }  
    
    public static BufferedImage decodeToImage(String imageString) throws IOException {  
        BufferedImage image = null;  
        byte[] imageByte;  
        BASE64Decoder decoder = new BASE64Decoder();  
        imageByte = decoder.decodeBuffer(imageString);  
        ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);  
        image = ImageIO.read(bis);  
        bis.close();  
        return image;  
    }  
    
    public static String encodeToString(File imageFile, String type) throws IOException {  
        String imageString = null;  
        ByteArrayOutputStream bos = new ByteArrayOutputStream();  
  
        BufferedImage image = ImageIO.read(imageFile);  
        ImageIO.write(image, type, bos);  
        byte[] imageBytes = bos.toByteArray();  
  
        BASE64Encoder encoder = new BASE64Encoder();  
        imageString = encoder.encode(imageBytes);  
  
        bos.close();  
        return imageString;  
    }
    
    public static void main(String[] args)
	{
		//String username = "sAMAccountName";
		String username = args[0];
		String password = args[1];
		//String password = "P@ssw0rd@789";
		//String base = "CN=momraall,OU=Applications Groups,DC=MOMRA,DC=NET";
		//String base = "CN=Correspondence Tracking system CTS Admin,OU=Service Accounts,OU=Applications Servers,DC=MOMRA,DC=NET";
		//String base = "DC=MOMRA,DC=NET";
		//String dn = "cn=" + username + ",cn=users," + base;
		//String dn = username + "@MOMRA.NET";
		String dn = username + "@MOMRA.NET";
		String ldapURL = "ldap://10.80.10.21";

		// Setup environment for authenticating
		
		Hashtable<String, String> environment = 
			new Hashtable<String, String>();
		environment.put(Context.INITIAL_CONTEXT_FACTORY,
				"com.sun.jndi.ldap.LdapCtxFactory");
		environment.put(Context.PROVIDER_URL, ldapURL);
		environment.put(Context.SECURITY_AUTHENTICATION, "simple");
		environment.put(Context.SECURITY_PRINCIPAL, dn);
		environment.put(Context.SECURITY_CREDENTIALS, password);

		try
		{
			DirContext authContext = 
				new InitialDirContext(environment);
			// user is authenticated
			
		}
		catch (AuthenticationException ex)
		{
			
			// Authentication failed
			ex.printStackTrace();

		}
		catch (NamingException ex)
		{
			ex.printStackTrace();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
	}
    
    public void cmd_gettransfertype() throws Exception
	{
		 DBUtil db = new DBUtil("CTS");
		 org.json.JSONArray jArray = new org.json.JSONArray();
		 org.json.JSONObject jObj = null;
		 ResultSet res = null;
	     try
	     {
	       String sql = "SELECT * FROM cts_transfer_type_consultant";
	
	       res = db.execQuery(sql);
	       while (res.next())
	       {
	    	 jObj = new org.json.JSONObject();
	         jObj.put("dkey", res.getString("VALUE"));
	         jObj.put("name", res.getString("NAME"));
	         jArray.put(jObj);
	       }
	     }
	     catch (Exception e)
	     {
	       e.printStackTrace();
	     }
	     finally
	     {
	    	 DBUtil.closeRS(res);
		     DBUtil.close(db);
	     }
	     processJsonO(new JSONObject().put("TransferTypeCombo", jArray));
	}
    
    
	public void cmd_createoutgoingnofile() throws Exception
	{
		token = getParamS("token", "");
		transferId = getParamS("TransferId", "");
		String delegatedUserGctId = getParamS("delegatedUserGctId", "");
		String fromWhere = getParamS("fromWhere", "");

		String archiveConfirm = getParamS("archiveConfirm", "");

		org.json.JSONObject jsonRet = new org.json.JSONObject();
		String result = "";
		
		if ("Internal".equals(fromWhere)) 
		{
			result = PSDManager.NewCorrespondenceByTemplate(token, "Outgoing", transferId, delegatedUserGctId,
					fromWhere);
		} 
		else 
		{
			result = PSDManager.NewCorrespondenceByTemplate(token, "Outgoing", transferId, delegatedUserGctId);
		}

		Transfer transfer = new Transfer(transferId);
		folderId = transfer.getFolderID();
		
		transfer.changeStatus("Closed", "Create Outgoing From Incoming", token);

		if (Correspondence.completeMainCorrespondence(transfer.getFolderID())) {
			//CTSMail.sendMailForComplete(TransferId);
		}
		FolderTransfer ft = new FolderTransfer().getFolderTransferFromDocIdWithCreated(result);
		String transId = ft.getStringAttribute("TRANSFER_ID", "");
		jsonRet.put("CreateFromFile", "true");
		jsonRet.put("TransferId", transId);
		jsonRet.put("documentID", result);
		String language = CurrentESSession.getPreferedUserLanguage().toUpperCase();
		jsonRet.put("FolderView", "CSFOLDER_OUTGOING_" + language);
		processJsonO(jsonRet);
		return;
	}
	
	public void cmd_directresponsible() throws Exception
	{
		String search  = getParamS("search", "");
		JSONArray jar  = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		try
		{
			db = new DBUtil("CTS");
			String sql  = "SELECT DKEY , RESP_NAME_AR , RESP_NAME_EN FROM CTS_DIRECT_RESPONSIBLE WHERE upper(RESP_NAME_AR) LIKE upper('%"+search+"%') or dkey like '"+search+"'";
			rs = db.execQuery(sql);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
	    		obj.put("TextAr", rs.getString("RESP_NAME_AR"));
	    		obj.put("Value", rs.getString("DKEY"));
	    		obj.put("Text", rs.getString("RESP_NAME_AR"));
	    		jar.put(obj);
			}
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		comments = "Returned results: " + jar.toString();
		 processJsonA(jar);
	}
	
	public void cmd_physicalrecipient() throws Exception
	{
		
		CTSCService ctscService = null;
		String department = "";
		String search  = getParamS("search", "");
		JSONArray jar  = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		try
		{
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			department = CurrentCTSPreferences.getUserDepartement() ;
			db = new DBUtil(ctscService.getDBName());
			String sql  = "SELECT DKEY , REC_NAME_AR , REC_NAME_EN FROM CTS_PHYSICAL_RECIPIENT WHERE upper(REC_NAME_AR) LIKE upper('%"+search+"%') or dkey like '"+search+"'";
			rs = db.execQuery(sql);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				obj.put("TextAr", rs.getString("REC_NAME_AR"));
				obj.put("Value", rs.getString("DKEY"));
				obj.put("Text", rs.getString("REC_NAME_AR"));
				jar.put(obj);
			}
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		comments = "Returned results: " + jar.toString();
		processJsonA(jar);
	}
	
	public void cmd_addressbookinternalstructureswithagencies() throws Exception {
		processJsonA(CTSTransferEntity.getAllOrganizationsWithAgencies(getParamS("search", "")));
	}
	
	public void cmd_addressbookinternalstructureswithuser() throws Exception {
		processJsonA(CTSTransferEntity.getAllOrganizationsWithUser(getParamS("search", ""),getParamS("ctsDepartmentID", "")));
	}
	
	public void cmd_addressbookinternalstructureswithuserbranch() throws Exception {
		String branch_id=CurrentESSession.getAttributeString("branch_id", "");
		processJsonA(CTSTransferEntity.getAllOrganizationsWithUserBranch(getParamS("search", ""),branch_id));
	}
	public void cmd_addressbookinternalstructureswithagenciesreports() throws Exception {
		processJsonA(CTSTransferEntity.getAllOrganizationsWithAgenciesReports(getParamS("search", "")));
	}
	
	public void cmd_addressbookinternalstructureswithagenciesreportsamanat() throws Exception {
		processJsonA(CTSTransferEntity.getAllOrganizationsWithAgenciesReportsAmanat(getParamS("search", "")));
	}
	
	public void cmd_deletetransfers() throws Exception 
	{
		String transferIds = getParamS("transferIds","");
		JSONArray transferId = new JSONArray(transferIds);
		StringBuilder sb = new StringBuilder();
			for (int i = 0 ; i<transferId.length();i++)
			{
				String dkey = transferId.getString(i);
				if(i == 0)
				{
					sb.append(dkey);
				}
				else
				{
					sb.append(",").append(dkey);
				}
				callAuditTrail("", dkey, "", "", "", "cmd_deletetransfers");
			}
			SqlTool.execute("CTS", "delete from cts_transfer_history where TRANSFER_ID in ("+sb.toString()+")");
			SqlTool.execute("CTS", "delete from cts_transfer where dkey in ("+sb.toString()+")");
			processString("Success");
	}
	
	public void cmd_generatefeedbackletter() throws Exception 
	{
		transferId = getParamS("transferId","");
		String letterTo = getParamS("letterTo","");
		String actionName = getParamS("actionName","");
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		
		try
		{
			dbUtil = new DBUtil("CTS");
			String query = "select (REGEXP_SUBSTR (f.REFERENCE_NUMBER, '[^/]+', 1, 2) || '/' || REGEXP_SUBSTR (f.REFERENCE_NUMBER, '[^/]+', 1, 1)) as REFERENCE_NUMBER, " + 
					" (  regexp_substr(f.TRANSFER_HIJRI_DATE, '[^-]+', 1, 1) ||'/'|| "+
					   " regexp_substr(f.TRANSFER_HIJRI_DATE, '[^-]+', 1, 2))||'/'|| regexp_substr(f.TRANSFER_HIJRI_DATE, '[^-]+', 1, 3) as CREATION_DATE_HIJRI " + 
					",f.LABEL, " + 
					" t.type_name_ar as type, " + 
					"round(to_number(trunc(sysdate) - TRANSFER_DATE)) NUM_DAYS, " + 
					"case TYPE when 'Incoming' then " + 
					"(select a.ORG_NAME_AR from CTS_EXT_ORGANIZATION a where a.DKEY = f.SOURCE) " + 
					"else " + 
					"(select s.DESCRIPTION_AR from "+portalSchema+".CSROLE s where s.dkey = f.SOURCE) end SOURCE_NAME, " + 
					" TRANSFER_TO AS TARGET_NAME, p.priority_name_ar as PRIORITY " + 
					" from CTS_FOLDER_TRANSFER_FOLLOWUP f "
					+ " join cts_transfer_priority p on f.priority = p.dkey "
					+ " join cts_folder_type t on f.type = t.type_name "
					+ "where transfer_id = "+transferId+" and rownum = 1";
			
			rs = dbUtil.execQuery(query);
			Hashtable<String, Object> fields = new Hashtable<String, Object>();
			if(rs.next())
			{
				fields.put("Priority", rs.getString("PRIORITY"));
				fields.put("Type", clsStaticData.transKeyWord(rs.getString("type"), "ar"));
				fields.put("Reference_Number", rs.getString("REFERENCE_NUMBER"));
				fields.put("Date", rs.getString("CREATION_DATE_HIJRI"));
				fields.put("Target", rs.getString("TARGET_NAME"));
				fields.put("Source", rs.getString("SOURCE_NAME"));
				fields.put("Subject", rs.getString("LABEL"));
				fields.put("NUM_DAYS", rs.getString("NUM_DAYS"));
				fields.put("letterTo", letterTo);
				fields.put("actionName", actionName);
			}
			
			// Load the template document.
			String reportPath = "/apps/PSD/reports/feedback-letter.docx";
			com.aspose.words.Document doc = new com.aspose.words.Document(clsStaticData.getContextPath() + reportPath);
			/* doc.getMailMerge().setTrimWhitespaces(true); */
		//	doc.getMailMerge().setRemoveEmptyParagraphs(true);
		//	doc.getMailMerge().setRemoveEmptyRegions(true);
			// Setup mail merge event handler to do the custom work.
			doc.getMailMerge().setFieldMergingCallback(new HandleMergeField());

			// This is the data for mail merge.
			Object[] keyObjects = fields.keySet().toArray();
			String[] fieldNames = Arrays.copyOf(keyObjects, keyObjects.length, String[].class);
			Object[] fieldValues = fields.values().toArray();

			// Execute the mail merge.
			doc.getMailMerge().execute(fieldNames, fieldValues);

			// Save the finished document.
			this.params.getRespObj().setContentType("application/msword");
			doc.save(this.params.getRespObj().getOutputStream(), SaveFormat.DOCX);
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}
	
	public void cmd_gettasks() throws Exception
	{
		String documentId = getParamS("documentId","");
		JSONArray jar = new JSONArray();
		try
		{
			URL url = new URL("https://task.momra.gov.sa/Instructions/GetDocumentEmployees.svc/GetTasksEmployees?id="+documentId);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("GET");
			conn.setRequestProperty("Accept", "application/json");

			if (conn.getResponseCode() != 200) {
				throw new RuntimeException("Failed : HTTP error code : "
						+ conn.getResponseCode());
			}

			BufferedReader br = new BufferedReader(new InputStreamReader(
				(conn.getInputStream()), Charset.forName("UTF-8")));

			String output;
			while ((output = br.readLine()) != null) {
				JSONObject obj = new JSONObject();
				obj.put("text", output);
				jar.put(obj);
			}

			conn.disconnect();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		processJsonA(jar);
	}
	public void cmd_getorders() throws Exception
	{
		String documentId = getParamS("documentId","");
		JSONArray jar = new JSONArray();
		try
		{
			URL url = new URL("https://task.momra.gov.sa/Instructions/GetDocumentEmployees.svc/GetOrdersEmployees?id="+documentId);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("GET");
			conn.setRequestProperty("Accept", "application/json");
			
			if (conn.getResponseCode() != 200) {
				throw new RuntimeException("Failed : HTTP error code : "
						+ conn.getResponseCode());
			}
			
			BufferedReader br = new BufferedReader(new InputStreamReader(
					(conn.getInputStream()) , Charset.forName("UTF-8")));

			String output;
			while ((output = br.readLine()) != null) {
				JSONObject obj = new JSONObject();
				obj.put("text", output);
				jar.put(obj);
			}
			
			conn.disconnect();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		processJsonA(jar);
	}
	
	public void cmd_getorgagnizationtreeprocdures() throws Exception {
		
		String branchId = getParamS( "branchId", "" );
		DBUtil db = new DBUtil("CTS");
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

		String token = CurrentCTSPreferences.getCtsUser();
		org.json.JSONArray jArray = new org.json.JSONArray();
		org.json.JSONObject jObj = new org.json.JSONObject();
		ResultSet res = null;
		try {

			String sql = "SELECT * FROM CTS_LOOKUP_BRANCH WHERE BRANCH_ID = " + branchId;
			res = db.execQuery(sql);

			jObj = new org.json.JSONObject();
			jObj.put("id", "pNode");
			jObj.put("parent", "#");
			jObj.put("text", "Ø§Ù„Ù‡ÙŠÙƒÙ„ Ø§Ù„ØªÙ†Ø¸ÙŠÙ…Ù‰ Ù„Ù„ÙˆØ²Ø§Ø±Ø©");
			jObj.put("icon", "apps/ctsc/images/Resources/organisation.png");
			jObj.put("dkey", "pNode");
			jObj.put("structureId", "pNode");
			jArray.put(jObj);

			while (res.next()) {

				jObj = new org.json.JSONObject();
				jObj.put("id", res.getString("BRANCH_ID"));
				jObj.put("parent", "pNode");
				jObj.put("text", res.getString("BRANCH_NAME"));
				jObj.put("icon", "apps/ctsc/images/Resources/organisation.png");
				jObj.put("dkey", res.getString("BRANCH_ID"));
				jObj.put("structureId", res.getString("BRANCH_ID"));

				jArray.put(jObj);

			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(res); 
		}
		processJsonA(jArray);
	}

	
	 public void cmd_getorgagnizationtreenodemanager()
			    throws Exception
			  {
			    DBUtil db = new DBUtil("CTS");
				String token = CurrentCTSPreferences.getCtsUser();
			    org.json.JSONArray jArray = new org.json.JSONArray();
			    org.json.JSONObject jObj = new org.json.JSONObject();
			    org.json.JSONObject jObj1 = new org.json.JSONObject();
			    ResultSet res = null;
			    try
			    {
					String sql    = "select * from CTS_ROLE_ORG_LAN where '" + token + "' in (    select regexp_substr(MANAGER_NAME,'[^,]+', 1, level) from dual   connect by regexp_substr(MANAGER_NAME, '[^,]+', 1, level) is not null )OR '" + token + "' in (    select regexp_substr(SECRETARY_NAME,'[^,]+', 1, level) from dual   connect by regexp_substr(SECRETARY_NAME, '[^,]+', 1, level) is not null )";
//				 	      String sql = "SELECT * FROM CTS_ROLE_ORG_LAN";
			 //String sql    = "SELECT * FROM CTS_ROLE_ORG_LAN where manager_name like '%" + token + "%'";


			      res = db.execQuery(sql);
			      String language = CurrentESSession.getPreferedUserLanguage();
			      while (res.next())
			      {
			    	  String manager_name =  res.getString("manager_name");
			    	  String secretary_name =  res.getString("SECRETARY_NAME");
			    	  jObj = new org.json.JSONObject();
				        jObj1 = new org.json.JSONObject();
				        jObj1.put("class", "miled");
				        jObj1.put("selected", "true");
				        jObj.put("id", res.getString("ROLE_NAME"));
				        jObj.put("parent","#");// res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
				       // if(token.equalsIgnoreCase(manager_name) || res.getString("ROLE_NAME").equalsIgnoreCase("CTS_ROLE") || ( res.getString("PARENT_ROLE").equalsIgnoreCase("CTS_ROLE") && res.getString("ROLE_NAME").equalsIgnoreCase("1")  )  ){
				        jObj.put("text", res.getString("ROLENAME_" + language)+" - "+res.getString("ROLE_NAME"));
				        jObj.put("icon", "apps/ctsc/images/Resources/organisation.png"); 
				        jObj.put("dkey", res.getString("ROLE_ID"));
				        jObj.put("structureId", res.getString("DKEY"));
				        jObj.put("li_attr", jObj1);
				        jObj.put("manager_name", manager_name);
				        jObj.put("secretary_name", secretary_name);
				        jArray.put(jObj);
				        
			    	 
			      }
			    }
			    catch (Exception e)
			    {
			      e.printStackTrace();
			    }
			    finally
			    {
			    	DBUtil.closeRS(res);
			    	DBUtil.close(db);
			    }
			    processJsonA(jArray);
			  }
	public void cmd_getorganizationtreebymanager() throws Exception
	{
		DBUtil db     = new DBUtil("CTS");
		String token = CurrentCTSPreferences.getCtsUser();
		JSONArray jArray  = new JSONArray();
		JSONObject jObj   = new JSONObject();
		JSONObject jObj1   = new JSONObject();
		 ResultSet res = null;
		 try
	    {
				//String sql    = "SELECT * FROM CTS_ROLE_ORG_LAN_MANAGER where manager_name = '" + token + "'";
				String sql    = "SELECT * FROM CTS_ROLE_ORG_LAN where manager_name like'%" + token + "%'";
	        res = db.execQuery(sql);
			String language = CurrentESSession.getPreferedUserLanguage();
			
			
	        while(res.next())
	        {

		    	  String manager_name =  res.getString("manager_name");
		    	 
		    	  jObj = new org.json.JSONObject();
			        jObj1 = new org.json.JSONObject();
			        jObj1.put("class", "miled");
			        jObj1.put("selected", "true");
			        jObj.put("id", res.getString("ROLE_NAME"));
			        jObj.put("parent", res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
			       // if(token.equalsIgnoreCase(manager_name) || res.getString("ROLE_NAME").equalsIgnoreCase("CTS_ROLE") || ( res.getString("PARENT_ROLE").equalsIgnoreCase("CTS_ROLE") && res.getString("ROLE_NAME").equalsIgnoreCase("1")  )  ){
			        jObj.put("text", res.getString("ROLENAME_" + language));
			        jObj.put("icon", "apps/ctsc/images/Resources/organisation.png"); 
			        jObj.put("dkey", res.getString("ROLE_ID"));
			        jObj.put("structureId", res.getString("DKEY"));
			        jObj.put("li_attr", jObj1);
			        jObj.put("manager_name", manager_name);
			        
			        jArray.put(jObj);
			        
		    	 
		      
	        }
	    }catch(Exception e)
	    {
	    	e.printStackTrace();
	    }finally
	    {
	    	DBUtil.closeRS(res);
	    	DBUtil.close(db);
	    }
		processJsonA(jArray);
		
	}
	
	public void cmd_softdeleteroleuser() throws Exception
	{
		JSONObject ret            = new JSONObject();
		String roleId = getParamS( "roleId", "" );
		String selectedUsers = getParamS("selectedUsers", "");
		DBUtil dbUtil = null;
		try 
		{
			dbUtil = new DBUtil();
			long lRoleId = Long.parseLong(roleId);

			String query = "update csuserroles set is_deleted = 1 where userkey in (" + selectedUsers + ") and rolekey = " + lRoleId;
			dbUtil.executeUpdate(query);
			ret.put("STATUS", "OK");
			comments = "Deleted users: " + selectedUsers;
		} 
		catch ( Exception e ) 
		{
			 e.printStackTrace();
			 ret.put("STATUS", "ERROR");
			 ret.put("MESSAGE", e.getMessage());
		}	
		finally
		{
			DBUtil.close(dbUtil);
		}
		processJsonO(ret);
	}
	
	public void cmd_generatetransfertemplate() throws Exception 
	{
		transferId = getParamS("transferId","");
		String currentDep = getParamS("currentDep","");
		
		// idara kanouniya
		if(PSDUtils.getRoleAgency(currentDep) == 27)
		{
			DBUtil dbUtil = null;
			ResultSet rs = null;
			
			try
			{
				dbUtil = new DBUtil("CTS");
				String query = "select (REGEXP_SUBSTR (cf.REFERENCE_NUMBER, '[^/]+', 1, 2) || '/' || REGEXP_SUBSTR (cf.REFERENCE_NUMBER, '[^/]+', 1, 1)) as REFERENCE_NUMBER, " + 
						"f.TRANSFER_HIJRI_DATE as TRANSFER_HIJRI_DATE " + 
						",cf.ATTACHMENT_DESCRIPTION as attachment_num,cf.LABEL"
						+" from  cts_transfer f join csfolder cf on  f.folder_id=cf.dkey "
						+ "where f.dkey = "+transferId+" and rownum = 1";
				
				rs = dbUtil.execQuery(query);
				Hashtable<String, Object> fields = new Hashtable<String, Object>();
				if(rs.next())
				{
					String attachemnt_num=rs.getString("ATTACHMENT_NUM");
					if(attachemnt_num==null  || attachemnt_num.equals("0") ){
						
						attachemnt_num=clsStaticData.transKeyWord("without", CurrentESSession.getPreferedUserLanguage());
					}
					fields.put("Ref_Num", rs.getString("REFERENCE_NUMBER"));
					fields.put("Date", rs.getString("TRANSFER_HIJRI_DATE"));
					fields.put("LABEL", rs.getString("LABEL"));
					fields.put("att_num", attachemnt_num);
				}
				
				// Load the template document.
				String reportPath = "/apps/PSD/reports/transfer-template.docx";
				com.aspose.words.Document doc = new com.aspose.words.Document(clsStaticData.getContextPath() + reportPath);
				/* doc.getMailMerge().setTrimWhitespaces(true); */
				//doc.getMailMerge().setRemoveEmptyParagraphs(true);
				//doc.getMailMerge().setRemoveEmptyRegions(true);
				// Setup mail merge event handler to do the custom work.
				doc.getMailMerge().setFieldMergingCallback(new HandleMergeField());

				// This is the data for mail merge.
				Object[] keyObjects = fields.keySet().toArray();
				String[] fieldNames = Arrays.copyOf(keyObjects, keyObjects.length, String[].class);
				Object[] fieldValues = fields.values().toArray();

				// Execute the mail merge.
				doc.getMailMerge().execute(fieldNames, fieldValues);

				// Save the finished document.
				this.params.getRespObj().setContentType("application/msword");
				doc.save(this.params.getRespObj().getOutputStream(), SaveFormat.DOCX);
			}
			finally
			{
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}
		}
		else
		{
			processString(clsStaticData.transKeyWord("UnAuthorized", CurrentESSession.getPreferedUserLanguage()));
		}
	}
	
	public void cmd_templates() throws IOException, Exception {
		// String documentId = getParamS("documentId", "");
		String documentCategory = getParamS("documentCategory", "");
		processJsonA(CTSTemplate.getTemplatesforAType(documentCategory));
	}
	
	public void cmd_templatesnew() throws IOException, Exception {
		// String documentId = getParamS("documentId", "");
		String documentCategory = getParamS("documentCategory", "");
		String istemplate = getParamS("IsTemplate", "");
		processJsonA(CTSTemplate.getTemplatesforATypeNew(documentCategory,istemplate));
	}
	
	public void cmd_generatefillmanualbookmarks() throws Exception {

		String data = getParamS("data", "");
		JSONObject jsonOb = new JSONObject(data);
		token = jsonOb.getString("token");
		folderId = jsonOb.getString("documentId");
		transferId = jsonOb.getString("TransferId");
		String filePath = jsonOb.getString("filePath");
		String fileName = jsonOb.getString("FileName");
		List<String> bookMarksNames = new ArrayList<String>();
		List<String> bookMarksId = new ArrayList<String>();
		com.aspose.words.Document doc = null;
		File file = new File(filePath);
		doc = new com.aspose.words.Document(file.getPath());
		BookmarkCollection bookmarks = doc.getRange().getBookmarks();
		if (bookmarks.getCount() > 0) {
			for (Bookmark bookmark : bookmarks) {
				String name = bookmark.getName();
				if (!name.equalsIgnoreCase("_GoBack")) {
					String translatedName = clsStaticData.transKeyWord(name,
							CurrentESSession.getPreferedUserLanguage());
					bookMarksNames.add(translatedName);
					bookMarksId.add(name);
				}
			}
		}
		PSDManager.generateTemplatesManually(folderId, bookMarksId, bookMarksNames, file, fileName, token);

		processString("True");
	}
	
	public void cmd_vipuserrolecheck() throws Exception{
		String userCode = params.getRequestParam("userCode", "");
		RoleAPI r = new RoleAPI("VIPRole");
		es.cls.core.sysobjects.UserAPI usap = new es.cls.core.sysobjects.UserAPI(userCode);
		processString(usap.hasRole(r)+"");
	}
	public void cmd_vipuserroleadd() throws Exception{
		String userCode = params.getRequestParam("userCode", "");
		String value = params.getRequestParam("value", "");
		if("true".equals(value))
		{
			es.cls.core.sysobjects.UserAPI usap = new es.cls.core.sysobjects.UserAPI(userCode);
			RoleAPI r = new RoleAPI("VIPRole");
			usap.assignRole(r);
			comments = "User '" + usap.getUser().getUserID() + "' has been granted '" + r.getRole().getRoleName() + "' role.";
		}
		processString("s");
	}
	public void cmd_vipuserroledelete() throws Exception{
		String userCode = params.getRequestParam("userCode", "");
		String value = params.getRequestParam("value", "");
		if("false".equals(value))
		{
			es.cls.core.sysobjects.UserAPI usap = new es.cls.core.sysobjects.UserAPI(userCode);
			RoleAPI r = new RoleAPI("VIPRole");
			usap.removeRole(r);
			comments = "User '" + usap.getUser().getUserID() + "' has been granted '" + r.getRole().getRoleName() + "' role.";
		}
		processString("s1");
	}
	public void cmd_getfavoritesvip() throws Exception {
		processJsonA(CTSTransferEntity.getAllFavoritesVIP());
	}
	
	public void cmd_checkinvipviewer() throws Exception {
		JSONObject jsonRet = new JSONObject();
		try {
			String filePath = null;
			String docId = getParamS("docId", "");
			ESDoc document = null;
			ViewerFile cache = null;
			String fileuri = "";

			List<Attachment> listAttachment = new Attachment().getAttachementByFolderIdOnly(docId);

			for (int i = 0; i < listAttachment.size(); i++) {
				ESDocRecord record = new ESDocRecord("CTS", "CTS_ATTACHMENT", listAttachment.get(i).getID());
				ESDoc[] docs = ESDoc.fromRecord(record);

				for (int j = 0; j < docs.length; j++) {
					document = docs[j];
					if(document.getLatestRevision().isLocked() && document.getLatestRevision().getLockUser().equals(CurrentESSession.getUserCode())) {
						fileuri = "getdocs:///DocMapCSDOCS.dPortal/" + document.getLatestRevision().getId();
						BamActionsViewer action = new BamActionsViewer(BamActionsViewer.Actions.CHECKIN);
						action.setUriObject(document.getLatestRevision().getURIGETDOCS());
						action.setTime("");
						bamTools.logAction(action);
						
						cache = new ViewerFile(fileuri);
						cache.checkInDocument("", filePath, /* dmshdsdkey */null);
					}
				}
			}
			jsonRet.put("status", "ok");
			comments = "Checked-in: " + jsonRet.toString();
			// jsonRet.put("NewUri" , newUri);
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("status", "error");
			jsonRet.put("message", e.getMessage());
		} finally {
			processJsonO(jsonRet);
		}
	}
	
	public void cmd_checkoutdocumentvipviewer() throws Exception 
	{
	    String docId = getParamS("docId", "");
	    String dmshdsdkey = getParamS("dmshdsdkey", "");
		JSONObject jsonRet = new JSONObject();
		JSONObject jsonVal = new JSONObject();

		ESDocAPI esdoc = new ESDocAPI(docId);
		ESDocRevision docRev = esdoc.getLatestRevision();
		BamActionsViewer action = new BamActionsViewer(BamActionsViewer.Actions.CHECKOUT);
		action.setUriObject(esdoc.getLatestRevision().getURIGETDOCS());
		action.setTime("");
		
		if (!docRev.isLocked() || (docRev.isLocked() && docRev.getLockUser().equals(CurrentESSession.getUserCode())))
		{
			if (docRev.isLocked()) 
			{
				jsonVal.put("LockedBy", docRev.getLockUser());
				jsonVal.put("MenuStatus", ViewerMenuStatus.getMenuStatus("load", esdoc));
			} 
			else 
			{
				if (!StringUtils.isEmpty(dmshdsdkey))
		          {
		               Url url = new Url("DMSC");
		               url.addParameter("s_cmd" , "new_checkout_click");
		               url.addParameter("fromViewer" , "true");
		               url.addParameter("hdsDataKey" , dmshdsdkey);
		               url.addParameter("docId" , docId);
		               
		               processRedirect(url.toString());
		               return;
		          }
		          else
		          {
		               esdoc.lock();
		          }
				esdoc.getURI();
				jsonVal.put("MenuStatus",ViewerMenuStatus.getMenuStatus("checkout", esdoc));
			}
			jsonVal.put("checkoutStatus",true);
		}
		else
		{
			jsonVal.put("checkoutStatus",false);
		}
		jsonVal.put("IsSuccess" , true);
		jsonRet.put("fromAction", new String("checKOutAction"));
		jsonRet.put("loggeduserCode", CurrentESSession.getUserCode());
		jsonRet.put("d", jsonVal);
		comments = "Checked-out: " + jsonRet.toString();
		processJsonO(jsonRet);
	}
	 public void cmd_discardcheckoutvipviewer() throws Exception
	    {
	         String docId = getParamS("docId" , "");
	         String dmshdsdkey = getParamS("dmshdsdkey" , "");
	         
	         JSONObject jsonRet = new JSONObject();
	         JSONObject jsonVal = new JSONObject();
	   		 ESDoc document = null;
	   		 
	   		 List<Attachment> listAttachment = new Attachment().getAttachementByFolderIdOnly(docId);
	   		 ESDocAPI esdoc = null;
	   				
	   		 for(int i = 0 ; i < listAttachment.size(); i++)
	   		 {
	   			 ESDocRecord record = new ESDocRecord( "CTS", "CTS_ATTACHMENT", listAttachment.get(i).getID() );
	   	         ESDoc[] docs = ESDoc.fromRecord(record);
	   	         
	   	         for(int j = 0 ; j < docs.length ; j++)
	   	         {
	   	        	 	 document = docs[j];
			             BamActionsViewer action = new BamActionsViewer(BamActionsViewer.Actions.DISCARDCHECKOUT);
			             action.setUriObject(document.getLatestRevision().getURIGETDOCS());
			             action.setTime("");
			             bamTools.logAction(action);
			             
			             esdoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+document.getLatestRevision().getId());
			             
			             if (!StringUtils.isEmpty(dmshdsdkey))
			             {
			                 Url url = new Url("DMSC");
			                 url.addParameter("s_cmd" , "new_discardcheckout");
			                 url.addParameter("fromViewer" , "true");
			                 url.addParameter("hdsDataKey" , dmshdsdkey);
			                 processRedirect(url.toString());
			                 return;
			             }          
			             else if (StringUtils.isEmpty(dmshdsdkey) ) {
			     			esdoc.unlock();
			     			jsonVal.put("MenuStatus", ViewerMenuStatus.getMenuStatus("load", esdoc));
			     			ViewerFile viewer = new ViewerFile("getdocs:///DocMapCSDOCS.dPortal/"+document.getLatestRevision().getId());
			     			//viewer.deleteInfoFile();
			     			viewer.buildCache();
			     		}
	   	         }
	   		 }
	         
	         jsonVal.put("IsSuccess" , true);
	         jsonVal.put("AnnotationsJSON" , new JSONArray());
	         jsonVal.put("RestoredPagesIds" , new JSONArray());
	         jsonVal.put("PagesCount" , "");
	         jsonVal.put("RequiresRefresh" , "true");
	         
	         jsonRet.put("d" , jsonVal);
			 comments = "Discarded Checked-out: " + jsonRet.toString();
	         processJsonO(jsonRet);
	    }
	    
		public void cmd_getpdfbytearrayvip() throws Exception
		{
		   File file = new File("C:\\Users\\sha\\Desktop\\test.pdf");
		   byte[] bytesArray = new byte[(int) file.length()];

		   FileInputStream fis = new FileInputStream(file);
		   fis.read(bytesArray); //read file into bytes[]
		   fis.close();
		   comments = "File: " + file.getName();
		   processFile(bytesArray,"","");
		}
		
	   public void cmd_addingsignedversionvip() throws Exception
	   {
		   String arr = getParamS("arrayB", "[]");
		   String docURI = getParamS("docURI", "");
		   
		   TmpFile tmpfile = null;
		   File signedFile = null;
		   String isSigned = "false";
		   try {
			   ESDocAPI doc = new ESDocAPI(docURI);
			   tmpfile = TmpFile.createNew(doc.getDocName(), ".pdf", true);
			   signedFile = new File(tmpfile.getFileObject().getAbsolutePath());
			   BASE64Decoder decoder = new BASE64Decoder(); 
			   FileUtils.writeByteArrayToFile(signedFile, decoder.decodeBuffer(arr.replaceAll("\"", "")));
			   
			   ESDocParams docParamsNew = new ESDocParams(signedFile.getAbsolutePath());
		       docParamsNew.setUser(CurrentESSession.getUserCode());
		       docParamsNew.setDocName(doc.getDocName());  
		       
		       doc.lock();
		       doc.addRevision(docParamsNew);
		       doc.unlock();
		       isSigned = "true";
			   
		       comments = "Signed file: " + signedFile.getName();
			   
		   }catch (Exception e) {
			   e.printStackTrace();
			   throw new Exception();
		   }finally {
			   signedFile.delete();
			   tmpfile.delete();
		   }
		   processString(isSigned);
	   }
	   
	   public void cmd_getcorrespondencebystructurevip() throws Exception
		{
			String token 	= getParamS("token", "");
			String category = getParamS("Category", "");
			String fromDate = getParamS("fromDate", "");
			String toDate 	= getParamS("toDate", "");
			String user     = getParamS("User", "");
			String dept 	= getParamS("Department", "");
			
			processJsonA(new PSDManager().getCorrespByStruct(token,category,fromDate,toDate,user,dept));
		}
	  
	  public void cmd_getcorrespondencebystatusbammenuvip() throws Exception
		{
			String token 	= getParamS("token", "");
			String category = getParamS("Category", "");
			String fromDate = getParamS("fromDate", "");
			String toDate 	= getParamS("toDate", "");
			String Department 	= getParamS("Department", "");
			String User 		= getParamS("User", "");
			processJsonA(new PSDManager().getCorrespPercentageBAM(token,category,fromDate,toDate,Department,User));
		}
	  
	  public void cmd_getcorrespondencebymonth() throws Exception
		{
			String token 		= getParamS("token", "");
			String Department 	= getParamS("Department", "");
			String User 		= getParamS("User", "");
			String Year 		= getParamS("Year", "");
			String category = getParamS("Category", "");
			String fromDate = getParamS("fromDate", "");
			String toDate 	= getParamS("toDate", "");
			
			processJsonA(new CTSGridRecord().getCorrespByMonth(token,Department,User,Year,category,fromDate,toDate));
			
		}
	  
	  public void cmd_getcorrespondencebyoverduevip() throws Exception
		{
			String token 		= getParamS("token", "");
			String Department 	= getParamS("Department", "");
			String User 		= getParamS("User", "");
			String category 	= getParamS("Category", "");
			String fromDate 	= getParamS("fromDate", "");
			String toDate 		= getParamS("toDate", "");
			processJsonA(new PSDManager().getCorrespByOverdueDocuments(token,Department,User,category,fromDate,toDate));
			
		}
	  
	  public void cmd_holddocument() throws Exception
	  {
		  String holdedByDept 		= getParamS("holdedByDept", "");
		  String holdedBy 	= getParamS("holdedBy", "");
		  folderId 		= getParamS("folderId", "");
		  String comment 	= getParamS("comment", "");
		  String startDate 	= getParamS("startDate", "");
		  
		  processJsonO(new org.json.JSONObject().put("HoldResult", new PSDManager().holdDocument(folderId, holdedByDept,holdedBy,comment,startDate)));
	  }
	  
	  public void cmd_unholddocument() throws Exception
	  {
		  folderId 		= getParamS("folderId", "");
		  String comment 		= getParamS("comment", "");
		  processJsonO(new org.json.JSONObject().put("HoldResult", new PSDManager().unholdDocument(folderId,comment)));
	  }
	  
	  public void cmd_getcorrespondencebyoverdepvip() throws Exception
		{
			token 		= getParamS("token", "");
			String Department 	= getParamS("Department", "");
	 		String fromDate 	= getParamS("fromDate", "");
			String toDate 		= getParamS("toDate", "");
			//processJsonA(new MOMRAManager().getCorrespByOverdueDocuments(token,Department,User,category,fromDate,toDate));
			
			JSONArray jArr = new PSDManager().getCorrespByOverdueDeparments(token,Department,fromDate,toDate);
			if (jArr == null || jArr.length() == 0) {

				String name = "[{\"label\":"+clsStaticData.transKeyWord("Closed", CurrentESSession.getPreferedUserLanguage())+",\"value\":\"0\"},{\"label\":"+clsStaticData.transKeyWord("Inbox", CurrentESSession.getPreferedUserLanguage())+",\"value\":\"0\"}]";
				jArr = new JSONArray(name);
				processJsonA(jArr);
			}else {
	     		processJsonA(jArr);

	         }
		}
	  
	  public void cmd_getcorrespondencebyoveremdepvip() throws Exception
		{
			token 		= getParamS("token", "");
			String Department 	= getParamS("Department", "");
			String fromDate 	= getParamS("fromDate", "");
			String toDate 		= getParamS("toDate", "");
	 		JSONArray jArr =null;
			try {
				   jArr = new PSDManager().getCorrespByOverdueEmDeparments(token,Department,fromDate,toDate);

			}catch (Exception e)
			{
				e.printStackTrace();
			}
			 
			if (jArr == null || jArr.length() == 0) {

				String name = "[{\"name\":\"0\","+clsStaticData.transKeyWord("Closed", CurrentESSession.getPreferedUserLanguage())+":\"0\","+clsStaticData.transKeyWord("Inbox", CurrentESSession.getPreferedUserLanguage())+":\"0\"} ]";
				jArr = new JSONArray(name);
				processJsonA(jArr);
			}else {
	   		processJsonA(jArr);

	       }
		}
	  
	  public void cmd_gettempurl()throws Exception
	  {
	   
		String attachmentId = getParamS("attachmentId", "");
		String attachmentDkey = getParamS("attachmentDkey", "");
		JSONObject obj = new JSONObject();
		HttpServletRequest request = params.getReqObj();
		ESDocAPI[] es = ESDocAPI.fromRecord("CTS", "CTS_ATTACHMENT", attachmentId, ESDocAPI.RIGHT_VIEW);
		// List<ESDocRevision> rev = es[0].getRevisions();
		for (ESDocRevision rev : es[0].getRevisions()) {
			if (rev.getVersion().toString().equals("1.0.0")) {
				obj.put("url", createURL(rev, request));
			}
		}

		processJson(obj.toString());
	  }
	  
	  private String  createURL(ESDocRevision es, HttpServletRequest request) throws UnknownHostException
	  {
	   
	   String tmpUrl  = "";
	   try
	   {
	    es.getFile().getCanonicalPath();
	    String url = es.getFile().getAbsolutePath().substring( es.getFile().getAbsolutePath().indexOf("\\tmp"),es.getFile().getAbsolutePath().length());
	    String ip   = "";
	    int port;
	    String ctxtPath;
	    ip     = getIPAddress();
	    port    = request.getServerPort();
	    ctxtPath   = request.getContextPath();
	    tmpUrl = "http://"+ip+":" + port+ctxtPath+url;
	    tmpUrl = tmpUrl.replace("\\", "/");
	    
	   } 
	   catch (Exception e)
	   {
	    e.printStackTrace();
	   }
	   return tmpUrl;
	  }
	  
	  
	  private static String getIPAddress() throws SocketException
	  {
	   Enumeration en = NetworkInterface.getNetworkInterfaces();
	      while (en.hasMoreElements()) {
	          NetworkInterface i = (NetworkInterface) en.nextElement();
	          for (Enumeration en2 = i.getInetAddresses(); en2.hasMoreElements();) {
	              InetAddress addr = (InetAddress) en2.nextElement();
	              if(!addr.isLoopbackAddress() && addr instanceof Inet4Address)
	              {
	               return addr.getHostAddress();
	              }
	          }
	      }
	      
	      return "";
	  }
	  
	  public void cmd_senddocumenttofollowup() throws Exception
	  {
		  folderId = getParamS("documentId","");
		  String user = getParamS("user","");
		  String department = getParamS("department","");
		  Folder folder = new Folder(folderId);
		  
		  String sql      = "select t1.dkey from cts_transfer t " + 
		  		"join cts_transfer t1 on t.folder_id = t1.folder_id  " + 
		  		"where t1.parent_transfer = t.dkey and t.parent_Transfer is null and t1.dkey <> t.dkey and t1.transfer_type = 'TO' and t.folder_id = " + folderId;
		  transferId  	= SqlTool.selectOneString("CTS", sql);
		  Transfer parentTransfer = new Transfer(transferId);
		  
		  String followupDep = PSDUtils.getFollowupDepName();
			String priority = (String) folder.getAttribute("PRIORITY");
			ArrayList<Recepient> recipientLst = new ArrayList<Recepient>();
			recipientLst.add(new Recepient(Recepient.ActorType.ROLE, followupDep, Recepient.TransferType.CC));
			TransferData transferData = new TransferData(parentTransfer, recipientLst, "3", priority, "", "", "",
					folderId);
			Transfer t = (Transfer) transferData.createTransfers(user, department).get(0);
	
			t.setAttribute("TRANSFER_FOLLOWUP", "1");
			t.save();
	  }
	  
	  public void cmd_isdocumentinsideministeroffice() throws Exception
	  {
		  folderId = getParamS("documentId","");
		  transferId = SqlTool.selectOneString("CTS", "select GET_DOCUMENT_LAST_TRANSFER(" + folderId + ") from dual");
		  Transfer transfer = new Transfer(transferId);
		  String toDept = transfer.getStringAttribute("TRANSFER_TO_DEPT","");
		  boolean result = PSDUtils.isDepartmentBelongToMinistryOffice(toDept);
		  
		  processJsonO(new org.json.JSONObject().put("Response", result));
	  }
	  
		// mfd - get dynamic template
		public void cmd_getdynamictemplatebycategory() throws Exception  {
			String documentCategory = getParamS("category", "");
			String documentStatus = getParamS("status", "");
			//String documentId = getParamS("documentId", "");
			//String transferId = getParamS("transferId", "");
			processJsonA(CTSTemplate.getDynamicTemplatesforAType(documentCategory,documentStatus));
			//callAuditTrail(documentId, transferId, "", "", BamActionsCTSC.CTSCActions.SEND, "loadcorrespondencebytemplatetree");
		}
		
		

		public void cmd_attachtemplatetooriginaltransfer() throws Exception
		{
			String data = getParamS("data", "");
			org.json.JSONObject jsonOb = new org.json.JSONObject(data);
			
			token = jsonOb.getString("token");
			String templatePath = jsonOb.getString("templatePath");
			folderId = jsonOb.getString("DocumentId");
			transferId = jsonOb.getString("TransferId");
			String templateName = jsonOb.getString("templateName");
			String typee=jsonOb.getString("DocumentCategoryId");
			String InternalOnsave=jsonOb.getString("InternalOnsave");
			
			String templateId = jsonOb.getString("templateId");
			String bookmarkId=  "";
			if(jsonOb.has("bookmarkId")){
				  bookmarkId= jsonOb.getString("bookmarkId");
			}
			String attachmentId=  "";
			if(jsonOb.has("attachmentId")){
				  attachmentId= jsonOb.getString("attachmentId");
			}
			
			JSONObject jsonObj = new JSONObject();
			File file = new File(templatePath);
			String filename = file.getName();
			ESDocParams esParams = new ESDocParams(file);
			
			String folderName = "2S";
			String attachtype = "A";
			/*if(InternalOnsave.equals("yes")){
			 folderId = "1S";
			}*/
			
			
					Attachment attach = new Attachment();
					// related template
					
					
				if(attachmentId=="" || attachmentId.isEmpty() || attachmentId.equals("undefined")){
						
						attach.addFileforOriginalTransfer(token, folderName, templateName, folderId, transferId, esParams,	attachtype, true, templateId);

				         
						
						attachmentId=attach.getStringAttribute(Attachment.Table.DKEY, "");
						
					}
					
					
					jsonObj.put("attachmentId", attachmentId);
	                 
					
					
					
					
					

					JSONArray keysarray = new JSONArray(); 
					
					keysarray.put("SUBJECT");
					keysarray.put("ATTACHMENT_DESCRIPTION");
					keysarray.put("SENDER_DESC");
					keysarray.put("TARGET_DESC");
					keysarray.put("SENDER_ID");
					keysarray.put("TARGET_ID");
					keysarray.put("DESCRIPTION_BODY");
					keysarray.put("PRIORITY");
					keysarray.put("PRIVACY");
					keysarray.put("PRIVACY_ID");
					keysarray.put("PRIORITY_ID");
					keysarray.put("MANAGER_ID");
					keysarray.put("LETTER_TITLE_HEAD");
					keysarray.put("MANAGER_NAME");
				//	keysarray.put("MANAGER_POST");
					keysarray.put("MANAGER_DEPARTMENT");
				
					
					keysarray.put("HIJRI_DATE");
					keysarray.put("REFRENCE_NUMBER");
					//keysarray.put("BARCODE");
					
					String SUBJECT= URLDecoder.decode(jsonOb.getString("SUBJECT"), "UTF-8");//jsonOb.getString("SUBJECT","");
					String ATTACHMENT_DESCRIPTION=URLDecoder.decode(jsonOb.getString("ATTACHMENT_DESCRIPTION"), "UTF-8");//jsonOb.getString("ATTACHMENT_DESCRIPTION","");
					String SENDER_ID=URLDecoder.decode(jsonOb.getString("SENDER_ID"), "UTF-8");//jsonOb.getString("SENDER_ID","");
					String TARGET_ID=URLDecoder.decode(jsonOb.getString("TARGET_ID"), "UTF-8");//jsonOb.getString("TARGET_ID","");
					String SENDER_DESC="";
					String TARGET_DESC="";
					if(typee.equalsIgnoreCase("Internal")){
						
						 SENDER_DESC=getAInternalDepartmentNameById(SENDER_ID);
						
						 TARGET_DESC="Ã˜Â³Ã˜Â¹Ã˜Â§Ã˜Â¯Ã˜Â© Ã™â€¦Ã˜Â¯Ã™Å Ã˜Â±  "+getAInternalDepartmentNameById(TARGET_ID);
					}else if(typee.equalsIgnoreCase("Outgoing")){
						
						 SENDER_DESC=getAInternalDepartmentNameById(SENDER_ID);
						
						 if(InternalOnsave.equals("yes")){
							 TARGET_DESC="Ã™â€¦Ã˜Â¯Ã™Å Ã˜Â± "+getAExternalDepartmentNameById(TARGET_ID);
							}else{
								 TARGET_DESC="Ã™â€¦Ã˜Â¯Ã™Å Ã˜Â± "+getAInternalDepartmentNameById(TARGET_ID);
								
							}
						
					}else if(typee.equalsIgnoreCase("Incoming")){
						
						 SENDER_DESC=getAInternalDepartmentNameById(SENDER_ID);
							
						 TARGET_DESC="Ã˜Â³Ã˜Â¹Ã˜Â§Ã˜Â¯Ã˜Â© Ã™â€¦Ã˜Â¯Ã™Å Ã˜Â±  "+getAInternalDepartmentNameById(TARGET_ID);
					}
					
					
					String DESCRIPTION_BODY=URLDecoder.decode(jsonOb.getString("DESCRIPTION_BODY"), "UTF-8");//jsonOb.getString("DESCRIPTION_BODY");
					String PRIORITY=URLDecoder.decode(jsonOb.getString("PRIORITY"), "UTF-8");//jsonOb.getString("PRIORITY","");
					String PRIVACY=URLDecoder.decode(jsonOb.getString("PRIVACY"), "UTF-8");//jsonOb.getString("PRIVACY","");
					String PRIVACY_ID=URLDecoder.decode(jsonOb.getString("PRIVACY_ID"), "UTF-8");//jsonOb.getString("PRIVACY_ID","");
					String PRIORITY_ID=URLDecoder.decode(jsonOb.getString("PRIORITY_ID"), "UTF-8");//jsonOb.getString("PRIORITY_ID","");
			JSONArray privacyArray=	CTSValues.getRequiredPrivacyNames(PRIVACY_ID);
			String privacyArabic="";
			if(privacyArray.length()>0){
				JSONObject  dsds= (JSONObject) privacyArray.get(0);
				privacyArabic=(String) dsds.get("TextAr");//+"/"+PRIORITY;
			}
		
			PRIVACY="";
			if(Integer.parseInt(PRIVACY_ID)>1){
			PRIVACY=privacyArabic;
			}
			
			
			
			
			String priorityArabic="";
			JSONArray priorityArray=	CTSValues.getAllPriorities();
			for(int rr=0;rr<priorityArray.length();rr++){
				JSONObject  priorityy= (JSONObject) priorityArray.get(rr);
				String priorityValue=(String) priorityy.get("Value");
				
				if(priorityValue.equals(PRIORITY_ID)){
				priorityArabic=(String) priorityy.get("TextAr");
				}
				
			}
			
			
			if(Integer.parseInt(PRIORITY_ID)>1){
				
				if(Integer.parseInt(PRIVACY_ID)>1){
					PRIVACY=privacyArabic+"/"+priorityArabic;
				}else{
					
					PRIVACY=priorityArabic;
				}
				
				
			}
		
					
					String MANAGER_ID=URLDecoder.decode(jsonOb.getString("MANAGER_ID"), "UTF-8");//jsonOb.getString("MANAGER_ID","");
					String LETTER_TITLE_HEAD=URLDecoder.decode(jsonOb.getString("LETTER_TITLE_HEAD"), "UTF-8");
					String MANAGER_NAME=URLDecoder.decode(jsonOb.getString("MANAGER_NAME"), "UTF-8");//jsonOb.getString("MANAGER_NAME","");
				//	String MANAGER_POST=URLDecoder.decode(jsonOb.getString("MANAGER_POST"), "UTF-8");
					String MANAGER_DEPARTMENT=URLDecoder.decode(jsonOb.getString("MANAGER_DEPARTMENT"), "UTF-8");
					
					JSONArray valuesarray = new JSONArray(); 
					

					valuesarray.put(SUBJECT);
					valuesarray.put(ATTACHMENT_DESCRIPTION);
					valuesarray.put(SENDER_DESC);
					valuesarray.put(TARGET_DESC);
					valuesarray.put(SENDER_ID);
					valuesarray.put(TARGET_ID);
					valuesarray.put(DESCRIPTION_BODY);
					valuesarray.put(PRIORITY);
					valuesarray.put(PRIVACY);
					valuesarray.put(PRIVACY_ID);
					valuesarray.put(PRIORITY_ID);
					valuesarray.put(MANAGER_ID);
					valuesarray.put(LETTER_TITLE_HEAD);
					valuesarray.put(MANAGER_NAME);
					//valuesarray.put(MANAGER_POST);
					valuesarray.put(MANAGER_DEPARTMENT);
					
					valuesarray.put(getTodayHijridate());
					
					Folder f = new Folder(folderId);
                       if(f.getAttribute("REFERENCE_NUMBER") !=  null){
       					valuesarray.put(f.getAttribute("REFERENCE_NUMBER"));
                       }else{
                    	   valuesarray.put("");
                       }
				//	valuesarray.put("sas");
				//	valuesarray.put(getBarcodenumberofDocument(DocumentId));
					
					
				
					String MultipleEntityHidden_CARBON_COPY=jsonOb.getString("MultipleEntityHidden_CARBON_COPY");
					
					
					String[] ccArray = MultipleEntityHidden_CARBON_COPY.split("\\s*,\\s*");
					String ccfinalArray="";
					int rrr=0;
					for(int rr=0;rr<ccArray.length;rr++){
						String dsdsd=ccArray[rr];
						if(!dsdsd.isEmpty()){
							
							if(rrr==0)
							ccfinalArray=ccArray[rr];
							else
								ccfinalArray=ccfinalArray+","+ccArray[rr];
							
							rrr++;
						}
						if(rrr==4)
							break;  //If CC More than 5, we will print only first 4 CC.
					}
					if(!ccfinalArray.isEmpty()){
						
						
						String carbonCopyNames="";
						
					
					
					 if(typee.equalsIgnoreCase("Internal")){
							
						 carbonCopyNames=getAllCarbonCopyInternalDepartmentsNames(ccfinalArray);
					}else if(typee.equalsIgnoreCase("Outgoing")){
						if(InternalOnsave.equals("yes")){
							
							 carbonCopyNames=getAllCarbonCopyExternalDepartmentsNames(ccfinalArray);
							 
							}else{
								
								 carbonCopyNames=getAllCarbonCopyInternalDepartmentsNames(ccfinalArray);
								
							}
						
					}else if(typee.equalsIgnoreCase("Incoming")){
						
						 carbonCopyNames=getAllCarbonCopyInternalDepartmentsNames(ccfinalArray);
					}
					 
					 
					 
					keysarray.put("CCNAMES");
					valuesarray.put(carbonCopyNames);
					}else{
						keysarray.put("CCNAMES");
						valuesarray.put("");
					}
				
					fillmanualbookmarkscustom(folderId, attachmentId, keysarray, valuesarray);
		

					 if(bookmarkId=="" || bookmarkId.isEmpty()){
							bookmarkId=	getbookmarkId(folderId,transferId);
							}
					
						 saveBookMarks(attachmentId,transferId,folderId,SUBJECT,SENDER_ID,SENDER_DESC,TARGET_ID,
								TARGET_DESC,DESCRIPTION_BODY,ATTACHMENT_DESCRIPTION,PRIVACY_ID,PRIORITY_ID,MANAGER_ID,LETTER_TITLE_HEAD,
								MANAGER_NAME,MANAGER_DEPARTMENT,bookmarkId,typee,MultipleEntityHidden_CARBON_COPY);
						 
					
					
					jsonObj.put("bookmarkId", bookmarkId);
					
					processJsonO(jsonObj);
		}
		
		public void fillmanualbookmarkscustom(String documentId, String attachmentId,JSONArray keysarray, JSONArray valuesarray) throws Exception {
		
			
			
				Attachment attachment = new Attachment(attachmentId);
				CTSTemplate.UpdateTemplatesManuallyFromTransfer(documentId, keysarray, valuesarray, attachment);
			
			
		}
		
		
		private void saveBookMarks(String ATTACHMENT_ID,String TRANSFER_ID,String FOLDER_ID,String LABEL,String SENDER_ID,
				String SENDER_NAME,String TARGET_ID,String TARGET_NAME,String DESCRIPTION,String ATTCHMENT_DESCRIPTION,String PRIVACY,String PRIORITY,
				String MANAGER_ID,String LETTER_TITLE_HEAD,String MANAGER_NAME,String MANAGER_DEPARTMENT,String bookmarkId,String typee,String CC_IDS ) throws Exception
		{
			
			
			Hashtable <String,Object>allparams = new Hashtable<String,Object>();
			
			DBUtil dbUtil = null;
			try 
			{
			
			
				dbUtil = new DBUtil("CTS");
					
					if(bookmarkId!="" && !bookmarkId.isEmpty()){
						allparams.put("CTS_REPLY_BOOKMARKS" + "." + "#ukvalue#", bookmarkId);
					}
					
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "ATTACHMENT_ID", ATTACHMENT_ID);
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "TRANSFER_ID", TRANSFER_ID);
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "FOLDER_ID", FOLDER_ID);
					
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "LABEL", LABEL);
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "SENDER_ID", SENDER_ID);
					
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "SENDER_NAME", SENDER_NAME);
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "TARGET_ID", TARGET_ID);
					
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "TARGET_NAME", TARGET_NAME);
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "DESCRIPTION", DESCRIPTION);
					
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "ATTCHMENT_DESCRIPTION", ATTCHMENT_DESCRIPTION);
					
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "PRIVACY", PRIVACY);
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "PRIORITY", PRIORITY);
					
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "TYPE", typee);
					
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "MANAGER_ID", MANAGER_ID);
					
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "LETTER_TITLE_HEAD", LETTER_TITLE_HEAD);
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "MANAGER_NAME", MANAGER_NAME);
				//	allparams.put("CTS_REPLY_BOOKMARKS" + "." + "MANAGER_POST", MANAGER_POST);
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "MANAGER_DEPARTMENT", MANAGER_DEPARTMENT);
					allparams.put("CTS_REPLY_BOOKMARKS" + "." + "CC_IDS", CC_IDS);
					
					

					
					 dbUtil.updateRecord(new HashtableParams(), allparams, "CTS_REPLY_BOOKMARKS");
				
			}
			catch (Exception e )
			{
				e.printStackTrace();
			}
			finally
			{
				DBUtil.close(dbUtil);
			}
			
		}
		public String getAllCarbonCopyInternalDepartmentsNames(String ids) throws Exception{
			
			String names="<div>Ã™â€ Ã˜Â³Ã˜Â®Ã˜Â© Ã˜Â§Ã™â€žÃ™â€°:</div><ul>";
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			DBUtil db = null;
			ResultSet rs = null;
			try
			{
				db = new DBUtil("CTS");
				String query = "select DESCRIPTION_AR from "+portalSchema+".csrole where dkey in ("+ids+") ";
						
				rs = db.execQuery(query);
				
				while(rs.next())
				{
					String DESCRIPTION_AR  = rs.getString("DESCRIPTION_AR");
					names=names+"<li>"+DESCRIPTION_AR+"</li>";
				}
				
			}
			finally
			{
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
			names=names+"</ul>";
			
			return names;
			
		}
		
	public String getAllCarbonCopyExternalDepartmentsNames(String ids) throws Exception{
			
			String names="<div>Ã™â€ Ã˜Â³Ã˜Â®Ã˜Â© Ã˜Â§Ã™â€žÃ™â€°:</div><ul>";
			
			DBUtil db = null;
			ResultSet rs = null;
			try
			{
				db = new DBUtil("CTS");
				String query = "select ORG_NAME_AR from CTS_EXT_ORGANIZATION where dkey in ("+ids+") and IS_INTERNAL = 0 ";
						
				rs = db.execQuery(query);
				
				while(rs.next())
				{
					String ORG_NAME_AR  = rs.getString("ORG_NAME_AR");
					names=names+"<li>"+ORG_NAME_AR+"</li>";
				}
				
			}
			finally
			{
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
			names=names+"</ul>";
			
			return names;
			
		}
		
		public String getAInternalDepartmentNameById(String id) throws Exception{
			
		String name="";
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			DBUtil db = null;
			ResultSet rs = null;
			try
			{
				db = new DBUtil("CTS");
				String query = "select DESCRIPTION_AR from "+portalSchema+".csrole where dkey in ("+id+") ";
						
				rs = db.execQuery(query);
				
				while(rs.next())
				{
					String DESCRIPTION_AR  = rs.getString("DESCRIPTION_AR");
					name=DESCRIPTION_AR;
				}
				
			}
			finally
			{
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
			
			
			return name;
			
		}
		
		public String getAExternalDepartmentNameById(String id) throws Exception{
			
		String name="";
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			DBUtil db = null;
			ResultSet rs = null;
			try
			{
				db = new DBUtil("CTS");
				String query = "select ORG_NAME_AR from CTS_EXT_ORGANIZATION where dkey in ("+id+") and IS_INTERNAL = 0 ";
						
				rs = db.execQuery(query);
				
				while(rs.next())
				{
					String ORG_NAME_AR  = rs.getString("ORG_NAME_AR");
					name=ORG_NAME_AR;
				}
				
			}
			finally
			{
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
			
			
			return name;
			
		}
		
		public String getAllCarbonCopyInternalDepartmentsNamesinOptions(String ids) throws Exception{
			
			String names="";
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			DBUtil db = null;
			ResultSet rs = null;
			try
			{
				db = new DBUtil("CTS");
				String query = "select DKEY,DESCRIPTION_AR from "+portalSchema+".csrole where dkey in ("+ids+") ";
						
				rs = db.execQuery(query);
				
				while(rs.next())
				{
					String DESCRIPTION_AR  = rs.getString("DESCRIPTION_AR");
					String DKEY  = rs.getString("DKEY");
					names=names+"<option selected value='"+DKEY+"'>"+DESCRIPTION_AR+" - "+DKEY+"</option>";
				}
				
			}
			finally
			{
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
		
			
			return names;
			
		}
		
		
		public String getAllCarbonCopyExternalDepartmentsNamesinOptions(String ids) throws Exception{
			
			String names="";
			
			DBUtil db = null;
			ResultSet rs = null;
			try
			{
				db = new DBUtil("CTS");
				String query = "select DKEY,ORG_NAME_AR from CTS_EXT_ORGANIZATION where dkey in ("+ids+") ";
						
				rs = db.execQuery(query);
				
				while(rs.next())
				{
					String ORG_NAME_AR  = rs.getString("ORG_NAME_AR");
					String DKEY  = rs.getString("DKEY");
					names=names+"<option selected value='"+DKEY+"'>"+ORG_NAME_AR+" - "+DKEY+"</option>";
				}
				
			}
			finally
			{
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
		
			
			return names;
			
		}
		public void cmd_getbookmarksfortransferattachment() throws Exception{
			
			token = getParamS("token","");
			
			folderId = getParamS("DocumentId","");
			transferId = getParamS("TransferId","");
			
			JSONObject obj = new JSONObject();
			
			JSONArray jar  = new JSONArray();
			DBUtil db = null;
			ResultSet rs = null;
			try
			{
				db = new DBUtil("CTS");
				String query = "select * from CTS_REPLY_BOOKMARKS "
						+ "where  TRANSFER_ID="+transferId+"AND FOLDER_ID="+folderId;
				rs = db.execQuery(query);
				int e=0;
				while(rs.next())
				{
					if (e==1)
						break;
					String DKEY  = rs.getString("DKEY");
					String LABEL = rs.getString("LABEL");
					String SENDER_ID = rs.getString("SENDER_ID");
					String TARGET_ID = rs.getString("TARGET_ID");
					
					String TARGET_NAME = rs.getString("TARGET_NAME");
					String SENDER_NAME = rs.getString("SENDER_NAME");
					String DESCRIPTION = rs.getString("DESCRIPTION");
					String ATTCHMENT_DESCRIPTION = rs.getString("ATTCHMENT_DESCRIPTION");
					
					String PRIVACY = rs.getString("PRIVACY");
					String PRIORITY = rs.getString("PRIORITY");
					String ATTACHMENT_ID = rs.getString("ATTACHMENT_ID");
					String TYPE = rs.getString("TYPE");
					String MANAGER_ID = rs.getString("MANAGER_ID");
					
					String LETTER_TITLE_HEAD = rs.getString("LETTER_TITLE_HEAD");
					String MANAGER_NAME = rs.getString("MANAGER_NAME");
				//	String MANAGER_POST = rs.getString("MANAGER_POST");
					
					String MANAGER_DEPARTMENT = rs.getString("MANAGER_DEPARTMENT");
					String MultipleEntityHidden_CARBON_COPY=rs.getString("CC_IDS");
					if(MultipleEntityHidden_CARBON_COPY==null)
						MultipleEntityHidden_CARBON_COPY="";
						
					
					
					
					
					
					String[] ccArray = MultipleEntityHidden_CARBON_COPY.split("\\s*,\\s*");
					String ccfinalArray="";
					int rrr=0;
					for(int rr=0;rr<ccArray.length;rr++){
						String dsdsd=ccArray[rr];
						if(!dsdsd.isEmpty()){
							
							if(rrr==0)
							ccfinalArray=ccArray[rr];
							else
								ccfinalArray=ccfinalArray+","+ccArray[rr];
							
							rrr++;
						}
						
					}
					if(!ccfinalArray.isEmpty()){
						
						
						String carbonCopyNames="";
						if(TYPE.equalsIgnoreCase("Internal")){
							
							carbonCopyNames=getAllCarbonCopyInternalDepartmentsNamesinOptions(ccfinalArray);	
							
						}else if(TYPE.equalsIgnoreCase("Incoming")){
							
							carbonCopyNames=getAllCarbonCopyInternalDepartmentsNamesinOptions(ccfinalArray);	
							
						}else if(TYPE.equalsIgnoreCase("Outgoing")){
							
							
							//carbonCopyNames=getAllCarbonCopyExternalDepartmentsNamesinOptions(ccfinalArray);	
							carbonCopyNames=getAllCarbonCopyInternalDepartmentsNamesinOptions(ccfinalArray);	
							
						}
						
				
					
					obj.put("carbonCopyNames", carbonCopyNames);
					
					}else{
						obj.put("carbonCopyNames", "");
					}
					
					
					
					
					
					
					
					
					
						
					obj.put("DKEY", DKEY);
					obj.put("LABEL", LABEL);
					obj.put("SENDER_ID", SENDER_ID);
					obj.put("SENDER_NAME", SENDER_NAME);
					
					obj.put("TARGET_ID", TARGET_ID);
					obj.put("TARGET_NAME", TARGET_NAME);
					obj.put("DESCRIPTION", DESCRIPTION);
					obj.put("ATTCHMENT_DESCRIPTION", ATTCHMENT_DESCRIPTION);
					
					obj.put("PRIVACY", PRIVACY);
					obj.put("PRIORITY", PRIORITY);
					obj.put("ATTACHMENT_ID", ATTACHMENT_ID);
					obj.put("TYPE", TYPE);
					obj.put("MANAGER_ID", MANAGER_ID);
					
					obj.put("LETTER_TITLE_HEAD", LETTER_TITLE_HEAD);
					obj.put("MANAGER_NAME", MANAGER_NAME);
				//	obj.put("MANAGER_POST", MANAGER_POST);
					obj.put("MANAGER_DEPARTMENT", MANAGER_DEPARTMENT);
					obj.put("CC_IDS", MultipleEntityHidden_CARBON_COPY);
					jar.put(obj);
					e++;
				}
			}
			finally
			{
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
			 processJsonA(jar);
			
			
			
			
		}
		
		public String getbookmarkId(String DocumentId,String TransferId) throws Exception{
			String DKEY="";
			DBUtil db = null;
			ResultSet rs = null;
			try
			{
				db = new DBUtil("CTS");
				String query = "select DKEY from CTS_REPLY_BOOKMARKS "
						+ "where  TRANSFER_ID="+TransferId+"AND FOLDER_ID="+DocumentId;
				rs = db.execQuery(query);
				int e=0;
				while(rs.next())
				{
					if (e==1)
						break;
					 DKEY  = rs.getString("DKEY");
				
					e++;
				}
			}
			finally
			{
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
			return DKEY;
			
			
			
			
		}
		public void cmd_fillmanualbookmarks() throws Exception {
			
			String data = getParamS("data", "");
			org.json.JSONObject jsonOb = new org.json.JSONObject(data);
			String token = jsonOb.getString("token");
			String documentId = jsonOb.getString("documentId");
			org.json.JSONArray keys = jsonOb.getJSONArray("keys");
			org.json.JSONArray values = jsonOb.getJSONArray("values");
			String attachmentIds = jsonOb.getString("attachmentIds");
			if ((attachmentIds.equalsIgnoreCase("")) || (attachmentIds.length() == 2)) {
				CTSTemplate.UpdateTemplatesManually(documentId, keys, values);
			} else if (documentId.indexOf(",") > -1) {
				String[] docIds = documentId.split(",");
				String[] attachmentId = attachmentIds.split(",");
				for (int i = 0; i < docIds.length; i++) {
					Attachment attachment = new Attachment(attachmentId[i]);
					CTSTemplate.UpdateTemplatesManuallyFromTransfer(docIds[i], keys, values, attachment);
				}
			} else {
				Attachment attachment = new Attachment(attachmentIds);
				CTSTemplate.UpdateTemplatesManuallyFromTransfer(documentId, keys, values, attachment);
			}
			comments = "Processed document id(s): " + documentId;
			processString("True");
		}
		
		public String getTodayHijridate(){
			

		        Calendar cal = Calendar.getInstance();
				SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");//yyyy.MM.dd HH:mm:ss z
				String gregorianDate = dateFormat.format(cal.getTime());
				String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
				
				
				
				String[] parts = hijriDate.split("/");
				if(parts.length>0){
				String part1 = parts[0]; // 004
				String part2 = parts[1]; // 034556
				String part3 = parts[2]; // 034556
				hijriDate=part3+"/ "+part2+"/ "+part1;
				}
			return hijriDate;
			
		}
		
		public void deleteattachementfile(String attachmentID) throws Exception {
			
			try {
				Attachment obj = new Attachment(attachmentID);
				folderId = obj.getStringAttribute("FOLDER_ID", "");
				transferId = obj.getStringAttribute("TRANSFER_ID", "");
				String fileName = obj.getStringAttribute("ATTACH_NAME", "");
				token = fileName;
				obj.deleteAttachedFiles();
				obj.delete();

				//callAuditTrail(folderId, transferId, fileName, "", "SEND", "deleteattachement");
			} catch (Exception e) {
				e.printStackTrace();
			}
			
		}
		
		public String getBarcodenumberofDocument(String documentId) throws Exception {
			JSONArray jsonRet = new JSONArray();
			DBUtil db = null;
			ResultSet rs = null;
			String barcode ="00000000000";
			try {
			
				db = new DBUtil("CTS");
				String strSQL = "select barcode from csfolder where dkey = "+documentId;
				rs = db.execQuery(strSQL);
			
				
				while(rs.next())
				{
					barcode  = rs.getString("BARCODE");
				if(barcode==null){
					barcode="";
					
				}
				}
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
			return barcode;
		}
		
		 public String generateSTCSignImage(String folderId,String transferId) throws IOException, Exception
	        {
	            String code = "STCSignReport";

			   
	            String output = "PNG";
	            String tmpfilePath="";
	             //String url = clsStaticData.getCoreParamString("DocJAIPrefix", "");
	             String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
	            String paramNames ="folderId,CreationDate,SignedBy,link";
	        	String fname =CurrentESSession.getAttributeString("ctsUserFirstNameAr", "");
	    		String lname = CurrentESSession.getAttributeString("ctsUserLastNameAr", "");
	    		Calendar cal = Calendar.getInstance();
				SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
				String gregorianOperationTime = dateFormat.format(cal.getTime());
				
	            String paramValues = folderId+"~~"+gregorianOperationTime+"~~"+fname+" "+lname +"~~"+clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
	            AReportObject rep = null;
	            ReportsAPI reportAPI = null;
	            if (!code.equalsIgnoreCase("")) {
	                reportAPI = new ReportsAPI(code);
	            }
	            rep = reportAPI.GetInstance();
	            this.params.setParam("paramNames", paramNames);
	            this.params.setParam("paramValues", paramValues);
	            if ((output != null) && (output.length() > 0)) {
	                Hashtable<String, Object> htParams = ((HashtableParams) this.params.getVector().firstElement())
	                        .toHashTable();
	                File exportFile = null;
	                     try {
	                        exportFile = rep.ExportToPng(htParams);
	                       
	                    tmpfilePath="tmp"+"/"+"StcSignImage-"+ UUID.randomUUID().toString()+".png";
							 BufferedImage bImage = null;
							 try {
							     bImage = ImageIO.read(exportFile);
							     ImageIO.write(bImage, "png", new File(url+tmpfilePath));
							 } catch (IOException e) {
							       System.out.println("Exception occured :" + e.getMessage());
							 }
							 System.out.println("STCSign-Image were written succesfully.");
                //   ESDocParams esParams = new ESDocParams(new File(url+tmpfilePath));
                  // esParams.setDocName("BC_"+folderId.replace('/', '-')+".png");
							//BarCode BC=new BarCode();
							//BC.addBarcode(folderId, esParams, "");
							/*
							Files.move(
							        sourcePath,
							        destinationPath
							);*/
	                    } catch (Exception e) {
	                        // TODO Auto-generated catch block
	                        e.printStackTrace();
	                    }
	            }
	            return  tmpfilePath;
	        }
		 public String generateBarcodeImage(String folderId,String transferId) throws IOException, Exception
	        {
	            String code = "Barcode_Main_Annotation";

			   if (CurrentESSession.getPreferedUserLanguage().equals("EN")) {
					code = code+"_En";
		        }else {
					code = code+"_Ar";

		        }
	            String output = "PNG";
	            String tmpfilePath="";
	             //String url = clsStaticData.getCoreParamString("DocJAIPrefix", "");
	             String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
	            String paramNames ="folderId,branchId,transferId,link";
	          String branch_id=CurrentESSession.getAttributeString("branch_id", "");
	            String paramValues = folderId+"~~"+branch_id +"~~"+transferId+"~~"+clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
	            AReportObject rep = null;
	            ReportsAPI reportAPI = null;
	            if (!code.equalsIgnoreCase("")) {
	                reportAPI = new ReportsAPI(code);
	            }
	            rep = reportAPI.GetInstance();
	            this.params.setParam("paramNames", paramNames);
	            this.params.setParam("paramValues", paramValues);
	            if ((output != null) && (output.length() > 0)) {
	                Hashtable<String, Object> htParams = ((HashtableParams) this.params.getVector().firstElement())
	                        .toHashTable();
	                File exportFile = null;
	                     try {
	                        exportFile = rep.ExportToPng(htParams);
	                       
	                    tmpfilePath="tmp"+"/"+"Baercoedeiemeage-"+ UUID.randomUUID().toString()+".png";
							 BufferedImage bImage = null;
							 try {
							     bImage = ImageIO.read(exportFile);
							     ImageIO.write(bImage, "png", new File(url+tmpfilePath));
							 } catch (IOException e) {
							       System.out.println("Exception occured :" + e.getMessage());
							 }
							 System.out.println("Barcode-Image were written succesfully.");
                   //   ESDocParams esParams = new ESDocParams(new File(url+tmpfilePath));
                     // esParams.setDocName("BC_"+folderId.replace('/', '-')+".png");
							//BarCode BC=new BarCode();
							//BC.addBarcode(folderId, esParams, "");
							/*
							Files.move(
							        sourcePath,
							        destinationPath
							);*/
	                    } catch (Exception e) {
	                        // TODO Auto-generated catch block
	                        e.printStackTrace();
	                    }
	            }
	            return  tmpfilePath;
	        }
   	private boolean checkconditionlist(JSONObject obj) throws Exception 
		{
			JSONArray jsonRet = new JSONArray();
			DBUtil db = null;
			ResultSet rs = null;
			boolean isExist = false;
			try {
				obj.get("SERVICE_TYPE");
				if(obj.get("SERVICE_TYPE").equals("4")|| obj.get("SERVICE_TYPE").equals("10"))
				{
					db = new DBUtil("CTS");
					String strSQL = "SELECT COUNT(1) cnt FROM CTS_EXT_ORGANIZATION c WHERE c.dkey="+obj.get("SOURCE")+" AND EXISTS (SELECT cc.dkey FROM CTS_EXT_ORGANIZATION cc WHERE cc.dkey IN(7312, 7313, 8534, 8526, 8536, 8543, 8539, 8549, 8550, 8537, 8538, 8542, 8545, 8527, 7397, 10473) AND c.dkey=cc.dkey)";
					rs = db.execQuery(strSQL);
					while(rs.next())
					{
						isExist= rs.getString("cnt") == "0"?false:true;
					}
					
				}
				else
				{
					isExist=false;
				}
				
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
			return isExist;
		}
	public void cmd_multitransferswithdocumentids() throws Exception
		{
			String data  = getParamS("data", ""); 
			JSONObject jsonRet = new JSONObject();	
			JSONObject jsonData = new JSONObject(data);
			folderId = jsonData.getString("document");
			transferId = jsonData.getString("parentTransfer");
			String referenceNumber = jsonData.getString(CSFOLDER_CTSC.REF_NUMBER);
			token = referenceNumber;
			jsonRet.put("MultiTransfersWithStringDocumentIdsResult", Transfer.createMultiTransfers(data));
			CTSMail.sendMailForTransfer(data);
			processJsonO(jsonRet);
			//callAuditTrail(folderId, transferId, referenceNumber, "", BamActionsCTSC.CTSCActions.SEND, "transfercorrespondence");
		}

	public void cmd_getcorrespondencestate() throws Exception {
		
		token = getParamS("token", "");
		String Department = getParamS("department", "");
		String User = getParamS("activeUser", "");
		String ctsMaxUserPrivacy = getParamS("ctsMaxUserPrivacy", "");
		JSONObject obj = new JSONObject();

		String strucReceiver = CurrentESSession.getAttributeString("cts_user_is_receiver", "false");
		String strucSender = CurrentESSession.getAttributeString("cts_user_is_sender", "false");

		String IncomingInboxCount = "0";
		String IncomingSentCount = "0";
		String IncomingClosedCount = "0";
		String IncomingDraftCount = "0";

		String InternalInboxCount = "0";
		String InternalSentCount = "0";
		String InternalClosedCount = "0";
		String InternalDraftCount = "0";

		String OutgoingInboxCount = "0";
		String OutgoingSentCount = "0";
		String OutgoingClosedCount = "0";
		String OutgoingDraftCount = "0";
		SolrFacet solrFacet = null;
		try
		{
			if (SolrFacet.isSolrReady.get()) {
				solrFacet = new SolrFacet();
				StringBuilder inbox = new StringBuilder();
				inbox.append(" TRANSFER_STATUS : Inbox AND PRIVACY:[0 TO " + ctsMaxUserPrivacy + "] ");
				inbox.append(" AND TRANSFER_TO_DEPT : " + Department);
				if (!strucReceiver.equalsIgnoreCase("true"))
					inbox.append(" AND TRANSFER_TO : " + User);
				inbox.append(" AND TRANSFER_DATE : [NOW-7DAY TO NOW] ");

				StringBuilder sent = new StringBuilder();
				sent.append(" !TRANSFER_STATUS : Deactivated AND PRIVACY:[0 TO " + ctsMaxUserPrivacy + "] ");
				sent.append(" AND !TRANSFER_TO : " + User);
				if (strucSender.equalsIgnoreCase("true"))
					sent.append(" AND TRANSFER_FROM_DEPT: " + Department);
				else
					sent.append(" AND TRANSFER_FROM : " + User);
				sent.append(" AND TRANSFER_DATE : [NOW-7DAY TO NOW] ");

				StringBuilder closed = new StringBuilder();
				closed.append(" TRANSFER_STATUS : Closed AND !REJECTED  : 1 AND TRANSFER_TO_DEPT : " + Department + " AND CLOSEDBY_ID : [* TO *] AND TRANSFER_DATE : [NOW-7DAY TO NOW] ");

				StringBuilder draft = new StringBuilder();
				draft.append(" TRANSFER_STATUS : Created ");
				draft.append(" AND TRANSFER_TO : " + User);
				draft.append(" AND TRANSFER_FROM : " + User);
				draft.append(" AND TRANSFER_TO_DEPT : " + Department);
				draft.append(" AND TRANSFER_FROM_DEPT : " + Department + " AND TRANSFER_DATE : [NOW-7DAY TO NOW] ");

				Map<String, Long> inboxRes = solrFacet.getFacet(inbox.toString(), "TYPE");
				Map<String, Long> sentRes = solrFacet.getFacet(sent.toString(), "TYPE");
				Map<String, Long> closedRes = solrFacet.getFacet(closed.toString(), "TYPE");
				Map<String, Long> draftRes = solrFacet.getFacet(draft.toString(), "TYPE");

				IncomingInboxCount = String.valueOf(inboxRes.get(SolrFacet.INCOMING));
				IncomingSentCount = String.valueOf(sentRes.get(SolrFacet.INCOMING));
				IncomingClosedCount = String.valueOf(closedRes.get(SolrFacet.INCOMING));
				IncomingDraftCount = String.valueOf(draftRes.get(SolrFacet.INCOMING));

				InternalInboxCount = String.valueOf(inboxRes.get(SolrFacet.INTERNAL));
				InternalSentCount = String.valueOf(sentRes.get(SolrFacet.INTERNAL));
				InternalClosedCount = String.valueOf(closedRes.get(SolrFacet.INTERNAL));
				InternalDraftCount = String.valueOf(draftRes.get(SolrFacet.INTERNAL));

				OutgoingInboxCount = String.valueOf(inboxRes.get(SolrFacet.OUTGOING));
				OutgoingSentCount = String.valueOf(sentRes.get(SolrFacet.OUTGOING));
				OutgoingClosedCount = String.valueOf(closedRes.get(SolrFacet.OUTGOING));
				OutgoingDraftCount = String.valueOf(draftRes.get(SolrFacet.OUTGOING));
				
				solrFacet.closeSolrClient();

			} else {
				
				DBUtil db = null;
				ResultSet res = null;

				try {
					db = new DBUtil("CTS");

					String sql = "select count(case when TRANSFER_STATUS       = 'Inbox' " + "  AND ((TRANSFER_TO  = '"
							+ User + "' and TRANSFER_TO_DEPT ='" + Department + "') " + "  OR (TRANSFER_TO_DEPT      ='"
							+ Department + "' and '" + strucReceiver + "' = 'true')) " + "  AND COALESCE(privacy,'0') <= '"
							+ ctsMaxUserPrivacy + "' then 1 else null end) as inbox, "
							+ "  count(case when TRANSFER_STATUS <> 'Deactivated' AND (TRANSFER_TO <> '" + User
							+ "' OR TRANSFER_TO IS NULL) " + "  AND ((TRANSFER_FROM  = '" + User
							+ "' and TRANSFER_FROM_DEPT ='" + Department + "') " + "  OR (TRANSFER_FROM_DEPT      ='"
							+ Department + "' and '" + strucSender + "' = 'true')) " + "  AND COALESCE(privacy,'0') <= '"
							+ ctsMaxUserPrivacy + "' then 1 else null end) as sent,  "
							+ "  count(case when TRANSFER_STATUS   = 'Closed' " + "  AND (REJECTED        IS NULL "
							+ "  OR REJECTED           = '0') " + "  AND transfer_to_dept = '" + Department + "' "
							+ "  AND CLOSEDBY_ID     IS NOT NULL then 1 else null end) as closed,  "
							+ "  count(case when TRANSFER_STATUS    = 'Created' " + "  AND TRANSFER_FROM_DEPT = '"
							+ Department + "' AND TRANSFER_TO = '" + User + "' AND TRANSFER_FROM = '" + User + "'"
							+ " AND TRANSFER_TO_DEPT = '" + Department + "' AND TRANSFER_FROM_DEPT = '" + Department
							+ "' then 1 else null end) as draft,  " + "  type " + " from csfolder f "
							+ " join cts_transfer t on f.dkey = t.folder_id   where t.TRANSFER_DATE > DATEADD(DAY, -7, GETDATE())"
							+ " group by type";

					res = db.execQuery(sql);
					String type = "";
					while (res.next()) {
						type = res.getString("type");
						if (type.equalsIgnoreCase("INTERNAL")) {
							InternalInboxCount = res.getString("INBOX");
							InternalSentCount = res.getString("SENT");
							InternalClosedCount = res.getString("CLOSED");
							InternalDraftCount = res.getString("DRAFT");
						} else {
							if (type.equalsIgnoreCase("INCOMING")) {
								IncomingInboxCount = res.getString("INBOX");
								IncomingSentCount = res.getString("SENT");
								IncomingClosedCount = res.getString("CLOSED");
								IncomingDraftCount = res.getString("DRAFT");
							} else {
								OutgoingInboxCount = res.getString("INBOX");
								OutgoingSentCount = res.getString("SENT");
								OutgoingClosedCount = res.getString("CLOSED");
								OutgoingDraftCount = res.getString("DRAFT");
							}
						}
					}

				} catch (Exception e) {
					e.printStackTrace();
				} finally {
					DBUtil.closeRS(res);
					DBUtil.close(db);
				}

			}
		}
		finally
		{
			solrFacet.closeSolrClient();
		}
		
		obj.put("IncomingInboxCount", IncomingInboxCount);
		obj.put("IncomingSentCount", IncomingSentCount);
		obj.put("IncomingClosedCount", IncomingClosedCount);
		obj.put("IncomingDraftCount", IncomingDraftCount);

		obj.put("InternalInboxCount", InternalInboxCount);
		obj.put("InternalSentCount", InternalSentCount);
		obj.put("InternalClosedCount", InternalClosedCount);
		obj.put("InternalDraftCount", InternalDraftCount);

		obj.put("OutgoingInboxCount", OutgoingInboxCount);
		obj.put("OutgoingSentCount", OutgoingSentCount);
		obj.put("OutgoingClosedCount", OutgoingClosedCount);
		obj.put("OutgoingDraftCount", OutgoingDraftCount);
		processJsonO(obj);
	}	
		
	public void cmd_getcorrespondencesbysolr() throws Exception {

		token = getParamS("token", "");
		String department = getParamS("Department", "");
		String dueValue = getParamS("DueValue", "");
	
		String user = getParamS("token", "");
		
		String strucReceiver = CurrentESSession.getAttributeString("cts_user_is_receiver", "false");
		String strucSender = CurrentESSession.getAttributeString("cts_user_is_sender", "false");

		JSONArray result = null;

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		
		SolrFacet solrFacet = null;
		try
		{
			if (SolrFacet.isSolrReady.get()) {
				solrFacet = new SolrFacet();
				System.out.println("Start get correspondence Solr");
				String fl = "TRANSFER_TYPE, TRANSFER_PURPOSE,TYPE,TRANSFER_STATUS,TRANSFER_ID,IS_NEW,TRANSFER_TO,FOLDER_ID,REFERENCE_NUMBER,LABEL,DUEDATE";
				StringBuilder fq = new StringBuilder();
				fq.append(" (TYPE :Incoming OR TYPE: Internal) AND TRANSFER_STATUS : Inbox AND PRIVACY:[0 TO " + CurrentCTSPreferences.getMaxUserPrivacy(user) + "] ");
				fq.append(" AND TRANSFER_TYPE : TO AND TRANSFER_TO_DEPT : " + department);
				if (!strucReceiver.equalsIgnoreCase("true"))
					fq.append(" AND TRANSFER_TO :" + user);
				if (dueValue.equalsIgnoreCase("activeOverdue")) {
					fq.append(" AND DUEDATE : [* TO NOW] ");
				} else if (dueValue.equalsIgnoreCase("activeDueToday")) {
					fq.append(" AND DUEDATE :  NOW ");
				} else if (dueValue.equalsIgnoreCase("activeDueTomorrow")) {
					fq.append(" AND DUEDATE :  NOW+1DAY ");
				}
				
				result = solrFacet.getDocumentList(fq.toString(), fl, 0, 50);
			} else {
				
				System.out.println("Start get correspondence Oracle");
				DBUtil db = null;
				ResultSet res = null;
				try {
					
					result = new JSONArray();
					db = new DBUtil("CTS");

					StringBuilder query = new StringBuilder();
					query.append(" SELECT '' as LOCKEDBY, TRANSFER_TYPE,TRANSFER_PURPOSE,TYPE,TRANSFER_STATUS,t.dkey as transfer_id,IS_NEW,TRANSFER_TO,FOLDER_ID, ");
					query.append(" TRUNC(sysdate - DUEDATE) DAYS,REFERENCE_NUMBER,LABEL,DUEDATE FROM "+ctsSchema+".CSFOLDER f ");
					query.append(" join "+ctsSchema+".CTS_TRANSFER t on t.folder_id = f.dkey WHERE type IN ('Incoming','Internal') AND TRANSFER_STATUS = 'Inbox' ");
					if (dueValue.equalsIgnoreCase("activeOverdue")) {
						query.append(" AND DUEDATe <= TRUNC(sysdate) ");
					} else if (dueValue.equalsIgnoreCase("activeDueToday")) {
						query.append(" AND DUEDATe = TRUNC(sysdate) ");
					} else if (dueValue.equalsIgnoreCase("activeDueTomorrow")) {
						query.append(" AND DUEDATe <= TRUNC(sysdate+1) ");
					}
					query.append(" AND COALESCE(privacy,'0') <= '" + CurrentCTSPreferences.getMaxUserPrivacy(user) + "' AND TRANSFER_TYPE = 'TO' and ((TRANSFER_TO = '" + user + "' and ");
					query.append(" TRANSFER_TO_DEPT = '" + department + "') or (TRANSFER_TO_DEPT = '" + department + "' and '" + strucReceiver + "' = 'true')) order by duedate ASC ");

					res = db.execQuery(query.toString());
		
					JSONObject obj = null;
					
					while (res.next()) {
						obj = new JSONObject();
						obj.put("LOCKEDBY", res.getString("LOCKEDBY"));
						obj.put("TRANSFER_TYPE", res.getString("TRANSFER_TYPE"));
						obj.put("TRANSFER_PURPOSE", res.getString("TRANSFER_PURPOSE"));
						obj.put("TYPE", res.getString("TYPE"));
						obj.put("TRANSFER_STATUS", res.getString("TRANSFER_STATUS"));
						obj.put("TRANSFER_ID", res.getString("transfer_id"));
						obj.put("IS_NEW", res.getString("IS_NEW"));
						obj.put("TRANSFER_TO", res.getString("TRANSFER_TO"));
						obj.put("FOLDER_ID", res.getString("FOLDER_ID"));
						obj.put("DAYS", res.getString("DAYS"));
						obj.put("REFERENCE_NUMBER", res.getString("REFERENCE_NUMBER"));
						obj.put("LABEL", res.getString("LABEL"));
						obj.put("DUEDATE", res.getString("DUEDATE"));
						
						result.put(obj);
					}

				} catch (Exception e) {
					e.printStackTrace();
				} finally {
					DBUtil.closeRS(res);
					DBUtil.close(db);
				}

			}
		}
		finally
		{
			solrFacet.closeSolrClient();
		}
		processJsonA(result);
	}
	
	public void cmd_saverank() throws Exception {

		StringBuffer jb = new StringBuffer();
		String line = null;
		BufferedReader reader = params.getReqObj().getReader();
		while ((line = reader.readLine()) != null) {
			jb.append(line);
		}

		JSONObject jsnobject = new JSONObject(jb.toString());
		JSONArray jsonArray = jsnobject.getJSONArray("favoritelist");
		String favoritename = "";
		String rank = "";
		JSONObject explrObject = null;
		for (int i = 0; i < jsonArray.length(); i++) {
			explrObject = jsonArray.getJSONObject(i);
			favoritename = (String) explrObject.get("favoritename");
			rank = (String) explrObject.get("rank");
			SqlTool.execute("CTS", "update CTS_USER_FAVORITE set rank=" + "'" + rank + "'" + " where FAVORITE_NAME="
					+ "'" + favoritename + "'");
		}
		comments = "Processed ranks: " + jb.toString();
		processString("true");
	}

		public void cmd_registerupdateddocument() throws Exception
		{
			 StringBuffer jb = new StringBuffer();
			  String line = null;
			    BufferedReader reader = params.getReqObj().getReader();
			    while ((line = reader.readLine()) != null)
			    {
			    	jb.append(line);
			    }
		    JSONObject values = new JSONObject();    
		    JSONObject obj = new JSONObject(jb.toString());
			Hashtable ht = new Hashtable();
			JSONArray array = new JSONArray();
			JSONObject registerObj = obj.getJSONObject("form");
			JSONArray arrayObj = obj.getJSONArray("additional");

				updateDocument( registerObj ,ht,true,arrayObj);
				folderId = (String)ht.get("folderId");
				transferId = "";
				token = (String)ht.get("REFERENCE_NUMBER");
				callAuditTrail((String)ht.get("folderId"), "", (String)ht.get("REFERENCE_NUMBER"), "", "SEND", "registerdocument");
				values.put("REFERENCE_NUMBER", ht.get("REFERENCE_NUMBER"));
				values.put("ISCEDA", ht.get("ISCEDA"));
				array.put(values);
				processJsonA(array);
		}
		private void applyAdditionalUpdate(JSONObject formObj,JSONArray additional ) throws Exception
		{
			String dbName     = "";
			String tableName  = "";
			String ukKEY      = "";
			String ukValue    = "";
			String column     = "";
			String whereColum = "";
			Hashtable ht      = new Hashtable();
			DBUtil db         = null;
			PreparedStatement preparedStatement = null;
			
			for(int i = 0; i<additional.length();i++)
			{
				JSONObject obj  = additional.getJSONObject(i);
				tableName       = obj.getString("LINK_TABLE");
				dbName          = obj.getString("DBNAME");
				ukKEY           = obj.getString("KEY");
				ukValue         = obj.getString("KEYVALUE");
				column          = obj.getString("columnname");
				whereColum      = obj.getString("VALUE");
				StringBuffer sb = new StringBuffer();
				sb.append("UPDATE ").append(tableName).append( " set ").append(whereColum).append(" = ").append(" ? ");
				sb.append(" WHERE ").append(ukKEY).append(" = ").append(" ? ");
				try
				{
					db = new DBUtil(dbName); 
					preparedStatement  = db.getConnection().prepareStatement(sb.toString());       
					preparedStatement.setString(1, formObj.getString(column));      
					preparedStatement.setString(2, ukValue); 
					preparedStatement.executeUpdate();
					formObj.remove(column);
				}
				finally
				{
					DBUtil.closePrepareStatement(preparedStatement);
					DBUtil.close(db);
				}
			}
		}


		private void updateDocument(JSONObject formObj, Hashtable ht, boolean register,JSONArray additional) throws Exception 
		{
			if(additional.length() > 0)
			{
				applyAdditionalUpdate(formObj,additional);
			}
			Iterator<String> keys = formObj.keys();
			String linkTypeFolderId = "";
			String linkReferenceNumber = "";
			Record rec = new Record("CTS", "CSFOLDER");
			StringBuffer sb = new StringBuffer();
			String isAppCeda = clsStaticData.getServiceParamValue("ctsc", "ISCEDA", "0");
			if (!formObj.isNull("LINK_TYPE_COMBO") && !formObj.isNull("LINK_TYPE")
					&& (formObj.get("LINK_TYPE_COMBO").equals("1") || formObj.get("LINK_TYPE_COMBO").equals("3"))
					&& formObj.get("LINK_TYPE").equals(null)) {
				sb.append(clsStaticData.transKeyWord("YOUMUSTENTER", CurrentESSession.getPreferedUserLanguage()));
				sb.append(" ");
				sb.append(clsStaticData.transKeyWord("LINK_TYPE", CurrentESSession.getPreferedUserLanguage(), "AR"));
				throw new Exception(sb.toString());
			}
			if (isAppCeda.equals("1")) {
				if (("0".equals(formObj.get("ISCEDA")) || "".equals(formObj.get("ISCEDA")))) {

					if (checkconditionlist(formObj)) {
						if ("".equals(formObj.get("EXTERNAL_REFERENCE"))
								&& (!"".equals(formObj.get("EXTERNAL_REF_DATE_HIJRI")))) {

							sb.append(
									clsStaticData.transKeyWord("YOUMUSTENTER", CurrentESSession.getPreferedUserLanguage()));
							sb.append(" ");
							sb.append(clsStaticData.transKeyWord("EXTERNAL_REFERENCE",
									CurrentESSession.getPreferedUserLanguage(), "AR"));
							throw new Exception(sb.toString());

						} else {
							if ("".equals(formObj.get("EXTERNAL_REF_DATE_HIJRI"))
									&& (!"".equals(formObj.get("EXTERNAL_REFERENCE")))) {
								sb.append(clsStaticData.transKeyWord("YOUMUSTENTER",
										CurrentESSession.getPreferedUserLanguage()));
								sb.append(" ");
								sb.append(clsStaticData.transKeyWord("EXTERNAL_REF_DATE_HIJRI",
										CurrentESSession.getPreferedUserLanguage(), "AR"));
								throw new Exception(sb.toString());

							} else {
								if ("".equals(formObj.get("EXTERNAL_REFERENCE"))
										&& "".equals(formObj.get("EXTERNAL_REF_DATE_HIJRI"))) {
									sb.append(clsStaticData.transKeyWord("YOUMUSTENTER",
											CurrentESSession.getPreferedUserLanguage()));
									sb.append(" ");
									sb.append(clsStaticData.transKeyWord("EXTERNAL_REFERENCE",
											CurrentESSession.getPreferedUserLanguage(), "AR"));
									sb.append(" ");
									sb.append(clsStaticData.transKeyWord("AND", CurrentESSession.getPreferedUserLanguage(),
											"AR"));
									sb.append(" ");
									sb.append(clsStaticData.transKeyWord("EXTERNAL_REF_DATE_HIJRI",
											CurrentESSession.getPreferedUserLanguage(), "AR"));
									throw new Exception(sb.toString());

								} else {
									ht.put("ISCEDA", "1");
								}
							}
						}

					}

				}
			}
			while (keys.hasNext()) {
				String key = keys.next();
				if (!key.equalsIgnoreCase("linkReferenceNumber")) {

					if ("folderId".equalsIgnoreCase(key)) {
						ht.put("#ukvalue#", formObj.get(key));
					} else if ("transferId".equalsIgnoreCase(key)) {

					} else {
						if (!formObj.isNull(key)) {
							if (!key.equals("ISCEDA"))
								ht.put(key, formObj.get(key));
						}
					}
				}
			}
			
			applyEscalation(formObj,ht);
			

			if (register) {
				String referenceNumber = (String) formObj.get(CSFOLDER_CTSC.REF_NUMBER);
				DateFormat dateFormatNeeded = new SimpleDateFormat("dd/MM/yyyy");
				String date = dateFormatNeeded.format(new Date());
				String folderId = (String) formObj.get("folderId");
				if (!formObj.isNull("LINK_TYPE")) {

					linkTypeFolderId = (String) formObj.get("LINK_TYPE");
				}
				if (!formObj.isNull("linkReferenceNumber")) {
					linkReferenceNumber = (String) formObj.get("linkReferenceNumber");
				}
				String linkTypeCombo = "";

				if (!formObj.isNull("LINK_TYPE_COMBO")) {

					linkTypeCombo = (String) formObj.get("LINK_TYPE_COMBO");
				}
				formObj.remove("linkReferenceNumber");

				if ("".equals(referenceNumber)) {

					if ((linkTypeCombo.equals("1") || linkTypeCombo.equals("3") || linkTypeCombo.equals("4")
							|| linkTypeCombo.equals("5")) && !linkTypeFolderId.isEmpty()) {

						referenceNumber = linkReferenceNumber;
						org.json.simple.JSONObject obj = Correspondence.getlinkedRefrenceNumberId(linkTypeFolderId);

						String DKEYCSFOLDER_LINKED_PARENT = (String) obj.get("DKEYCSFOLDER_LINKED_PARENT");

						referenceNumber = (String) obj.get("REFERENCE_NUMBER");

						if (!DKEYCSFOLDER_LINKED_PARENT.isEmpty())
							ht.put("CSFOLDER_LINKED_PARENT", Integer.parseInt(DKEYCSFOLDER_LINKED_PARENT));
						saveLinkedFolder(linkTypeFolderId, folderId);

					} else {

						referenceNumber = new Transfer().getGeneratedReferenceNumber(new Folder(folderId));
					}

					ht.put(CSFOLDER_CTSC.REF_NUMBER, referenceNumber);
					ht.put(CSFOLDER_CTSC.REGISTERED_DATE, date);
					ht.put(CSFOLDER_CTSC.REGISTERED_BY, CurrentESSession.getUserCode());

				}
			} 
			comments = "Updated document: " + formObj.toString();
			rec.addRecord(ht, new UpdateLinksAndFT());
			rec.execute(new UpdateLinksAndFT());

		}
		
		private void updateDocumentSubject(JSONObject formObj, Hashtable ht, boolean register,JSONArray additional) throws Exception 
		{
			
			JSONObject info = null;
			
			if(additional.length() > 0)
			{
				applyAdditionalUpdate(formObj,additional);
			}
			Iterator<String> keys = formObj.keys();
			String linkTypeFolderId = "";
			String linkReferenceNumber = "";
			Record rec = new Record("CTS", "CSFOLDER");
			StringBuffer sb = new StringBuffer();
			String isAppCeda = clsStaticData.getServiceParamValue("ctsc", "ISCEDA", "0");
			if (!formObj.isNull("LINK_TYPE_COMBO") && !formObj.isNull("LINK_TYPE")
					&& (formObj.get("LINK_TYPE_COMBO").equals("1") || formObj.get("LINK_TYPE_COMBO").equals("3"))
					&& formObj.get("LINK_TYPE").equals(null)) {
				sb.append(clsStaticData.transKeyWord("YOUMUSTENTER", CurrentESSession.getPreferedUserLanguage()));
				sb.append(" ");
				sb.append(clsStaticData.transKeyWord("LINK_TYPE", CurrentESSession.getPreferedUserLanguage(), "AR"));
				throw new Exception(sb.toString());
			}
			if (isAppCeda.equals("1")) {
				if (("0".equals(formObj.get("ISCEDA")) || "".equals(formObj.get("ISCEDA")))) {

					if (checkconditionlist(formObj)) {
						if ("".equals(formObj.get("EXTERNAL_REFERENCE"))
								&& (!"".equals(formObj.get("EXTERNAL_REF_DATE_HIJRI")))) {

							sb.append(
									clsStaticData.transKeyWord("YOUMUSTENTER", CurrentESSession.getPreferedUserLanguage()));
							sb.append(" ");
							sb.append(clsStaticData.transKeyWord("EXTERNAL_REFERENCE",
									CurrentESSession.getPreferedUserLanguage(), "AR"));
							throw new Exception(sb.toString());

						} else {
							if ("".equals(formObj.get("EXTERNAL_REF_DATE_HIJRI"))
									&& (!"".equals(formObj.get("EXTERNAL_REFERENCE")))) {
								sb.append(clsStaticData.transKeyWord("YOUMUSTENTER",
										CurrentESSession.getPreferedUserLanguage()));
								sb.append(" ");
								sb.append(clsStaticData.transKeyWord("EXTERNAL_REF_DATE_HIJRI",
										CurrentESSession.getPreferedUserLanguage(), "AR"));
								throw new Exception(sb.toString());

							} else {
								if ("".equals(formObj.get("EXTERNAL_REFERENCE"))
										&& "".equals(formObj.get("EXTERNAL_REF_DATE_HIJRI"))) {
									sb.append(clsStaticData.transKeyWord("YOUMUSTENTER",
											CurrentESSession.getPreferedUserLanguage()));
									sb.append(" ");
									sb.append(clsStaticData.transKeyWord("EXTERNAL_REFERENCE",
											CurrentESSession.getPreferedUserLanguage(), "AR"));
									sb.append(" ");
									sb.append(clsStaticData.transKeyWord("AND", CurrentESSession.getPreferedUserLanguage(),
											"AR"));
									sb.append(" ");
									sb.append(clsStaticData.transKeyWord("EXTERNAL_REF_DATE_HIJRI",
											CurrentESSession.getPreferedUserLanguage(), "AR"));
									throw new Exception(sb.toString());

								} else {
									ht.put("ISCEDA", "1");
								}
							}
						}

					}

				}
			}
			
			String creator = (String) formObj.get("CREATED_BY");
			UserAPI userAPI = new UserAPI(creator);
			String userkey = String.valueOf(userAPI.getUser().getUserID());
			boolean resultCreator = PSDUtils.isUserBelongToMinistryOffice(userkey);
			boolean chnageSubject =true;
			if(resultCreator)
			{
				String currentUser=CurrentESSession.getAttributeString("userkey", "");
				boolean resultCurrent = PSDUtils.isUserBelongToMinistryOffice(currentUser);
				if(!resultCurrent)
				{
					chnageSubject=false;
				}
			}
			String folderId2 = (String) formObj.get("folderId");
			Folder folder2 = new Folder(folderId2);
			while (keys.hasNext()) {
				String key = keys.next();
				if (!key.equalsIgnoreCase("linkReferenceNumber")) {

					if ("folderId".equalsIgnoreCase(key)) {
						ht.put("#ukvalue#", formObj.get(key));
					} else if ("transferId".equalsIgnoreCase(key)) {

					} else if ("label".equalsIgnoreCase(key)&&resultCreator){
						if(chnageSubject) {
							ht.put(key, formObj.get(key));
						}else {
							
						}
						
					}else {
						if (!formObj.isNull(key)) {
							if (!key.equals("ISCEDA"))
								ht.put(key, formObj.get(key));
						}
					}
					if(Integer.parseInt(folder2.getStringAttribute("PRIVACY")) > 1 && formObj.getInt("PRIVACY") == 1){
						
						info = new JSONObject();
						info.put("LABEL", folder2.getStringAttribute("LABEL"));
						info.put("REFERENCE_NUMBER", folder2.getStringAttribute("REFERENCE_NUMBER"));
						info.put("OLD_PRIVACY", folder2.getStringAttribute("PRIVACY"));
						info.put("NEW_PRIVACY", formObj.getString("PRIVACY"));
					}
					
				}
			}
			
			applyEscalation(formObj,ht);
			

			if (register) {
				String referenceNumber = (String) formObj.get(CSFOLDER_CTSC.REF_NUMBER);
				DateFormat dateFormatNeeded = new SimpleDateFormat("dd/MM/yyyy");
				String date = dateFormatNeeded.format(new Date());
				String folderId = (String) formObj.get("folderId");
				if (!formObj.isNull("LINK_TYPE")) {

					linkTypeFolderId = (String) formObj.get("LINK_TYPE");
				}
				if (!formObj.isNull("linkReferenceNumber")) {
					linkReferenceNumber = (String) formObj.get("linkReferenceNumber");
				}
				String linkTypeCombo = "";

				if (!formObj.isNull("LINK_TYPE_COMBO")) {

					linkTypeCombo = (String) formObj.get("LINK_TYPE_COMBO");
				}
				formObj.remove("linkReferenceNumber");

				if ("".equals(referenceNumber)) {

					if ((linkTypeCombo.equals("1") || linkTypeCombo.equals("3") || linkTypeCombo.equals("4")
							|| linkTypeCombo.equals("5")) && !linkTypeFolderId.isEmpty()) {

						referenceNumber = linkReferenceNumber;
						org.json.simple.JSONObject obj = Correspondence.getlinkedRefrenceNumberId(linkTypeFolderId);

						String DKEYCSFOLDER_LINKED_PARENT = (String) obj.get("DKEYCSFOLDER_LINKED_PARENT");

						referenceNumber = (String) obj.get("REFERENCE_NUMBER");

						if (!DKEYCSFOLDER_LINKED_PARENT.isEmpty())
							ht.put("CSFOLDER_LINKED_PARENT", Integer.parseInt(DKEYCSFOLDER_LINKED_PARENT));
						saveLinkedFolder(linkTypeFolderId, folderId);

					} else {

						referenceNumber = new Transfer().getGeneratedReferenceNumber(new Folder(folderId));
					}

					ht.put(CSFOLDER_CTSC.REF_NUMBER, referenceNumber);
					ht.put(CSFOLDER_CTSC.REGISTERED_DATE, date);
					ht.put(CSFOLDER_CTSC.REGISTERED_BY, CurrentESSession.getUserCode());

				}
			} 
			comments = "Updated document: " + formObj.toString();
			rec.addRecord(ht, new UpdateLinksAndFT());
			int res = rec.execute(new UpdateLinksAndFT());

			if (res > 0 && info != null) {

				info.put("USER_NAME", CurrentESSession.getAttribute("ctsUserFirstNameAr") + " "
						+ CurrentESSession.getAttribute("ctsUserLastNameAr"));
				info.put("USER_CODE", CurrentESSession.getUserCode());

				try {

					CTSMail.sendMailToCyberSecurityForCorrespondence(info);

				} catch (Exception e) {

					e.printStackTrace();
				}
			}
		}
		
		private void applyEscalation(JSONObject formObj , Hashtable ht ) throws Exception
		{
			return; /// temporarily stopped
//			int isReplyRequired = 0;
//			int period = 0;
//
//			if (!formObj.isNull("IS_REPLY_REQUIRED")) {
//				isReplyRequired = (Integer) formObj.get("IS_REPLY_REQUIRED");
//
//				if (formObj.getLong("PRIORITY") >= 4) {
//					isReplyRequired = 1;
//				}
//
//				ht.put(CSFOLDER_CTSC.IS_REPLY_REQUIRED, isReplyRequired);
//			}
//
//			if (!formObj.isNull("PERIOD") &&  !"".equals(formObj.get("PERIOD")) ) {
//
//				period = Integer.valueOf(formObj.get("PERIOD").toString());
//				ht.put(CSFOLDER_CTSC.PERIOD, period);
//			}
//			
//			String folderId = (String) formObj.get("folderId");
//			Folder folder = new Folder(folderId);
//
//			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
//
//			Calendar cal = Calendar.getInstance();
//			cal.setTime(dateFormat.parse((String) folder.getAttribute("CREATION_DATE")));
//			Date creationDate = cal.getTime();
//
//			Date currDate = new Date();
//			long diff = currDate.getTime() - creationDate.getTime();
//			int diffDays = (int) (diff / (24 * 60 * 60 * 1000));
//			if(diffDays < 3)
//			{
//				AddFolderProcedure addFolderProcedure = new AddFolderProcedure();
//				if(isReplyRequired > 0)
//				{
//					if(!formObj.isNull("TYPE")  && ("Incoming".equals(formObj.get("TYPE")) || "Internal".equals(formObj.get("TYPE"))))
//					{
//						String branch_id=CurrentESSession.getAttributeString("branch_id", "");
//						org.json.JSONObject obj = addFolderProcedure.checkFolderEsclation(formObj,branch_id);
//
//						if (obj != null) {
//							if (period == 0) {
//								period = obj.getInt("period");
//							}
//
//							String dueDate = addFolderProcedure.addEvent(obj.getLong("id"), Long.parseLong((String) formObj.get("folderId")), period, dateFormat.format(creationDate));
//							ht.put(CSFOLDER_CTSC.FOLDER_DUEDATE, dueDate);
//							ht.put(CSFOLDER_CTSC.FOLDER_HIJRIDUEDATE, MOMRAManager.convertDateToHijri(dueDate));
//					
//						}else{
//							addFolderProcedure.deleteEvent(Long.parseLong((String) formObj.get("folderId")));
//						}
//					}
//				}
//				else
//				{
//					cal.add(Calendar.DATE, 1);					
//					ht.put(CSFOLDER_CTSC.FOLDER_DUEDATE, dateFormat.format(cal.getTime()));
//					addFolderProcedure.deleteEvent(Long.parseLong((String) formObj.get("folderId")));
//				}
//			}
//			else
//			{
//				int currPeriod = folder.getAttribute("PERIOD") == null ? 0 : Integer.parseInt((String) folder.getAttribute("PERIOD"));
//				int currIsReplyRequired = folder.getAttribute("IS_REPLY_REQUIRED") == null ? 0 : Integer.parseInt((String) folder.getAttribute("IS_REPLY_REQUIRED"));
//				long currPriority = Long.parseLong((String) folder.getAttribute("PRIORITY"));
//
//				int updatedPeriod = period == 0 ? 0 : Integer.parseInt((String) formObj.get("PERIOD"));
//				int updatedIsReplyRequired = isReplyRequired == 0 ? 0 : isReplyRequired;
//				long updatedPriority = Long.parseLong((String) formObj.get("PRIORITY"));
//
//				if (currIsReplyRequired != updatedIsReplyRequired || currPeriod != updatedPeriod || currPriority != updatedPriority) {
//
//					EsclationApproveService approveService = new EsclationApproveService();
//
//					boolean result = approveService.checkOpenedEsclationApproveByFolderId(Long.parseLong(folderId));
//
//					if (!result) {
//						approveService.addEsclationApproveRecord(Long.parseLong(folderId),
//								CurrentESSession.getUserCode(), updatedPeriod, updatedIsReplyRequired, updatedPriority, "2");
//					}
//
//					ht.put(CSFOLDER_CTSC.PERIOD, currPeriod);
//					ht.put(CSFOLDER_CTSC.IS_REPLY_REQUIRED, currIsReplyRequired);
//					ht.put(CSFOLDER_CTSC.PRIORITY, currPriority);
//					ht.put(CSFOLDER_CTSC.FOLDER_DUEDATE, folder.getAttribute(CSFOLDER_CTSC.FOLDER_DUEDATE));
//
//				}
//			}
		}
		
		public String generateBarcodeImageold(String folderId) throws IOException, Exception
		{
		
			String code = "Barcode_Main";
			String output = "PDF";
			String tmpfilePath="";
			 //String url = clsStaticData.getCoreParamString("DocJAIPrefix", "");
			 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
			String paramNames ="folderId,branchId";
          String branch_id=CurrentESSession.getAttributeString("branch_id", "");
			
			//String paramValues = transferId+",D:/workspaces/MSD/MSD,10:30";
			//String parentId = CurrentESSession.getAttributeString("parent_id", "");
			String paramValues = folderId+","+branch_id ;
			AReportObject rep = null;
			ReportsAPI reportAPI = null;
			if (!code.equalsIgnoreCase("")) {
				reportAPI = new ReportsAPI(code);
			}
			rep = reportAPI.GetInstance();
			//ReportsService rptService = (ReportsService) clsStaticData.getService("rpt");
			
			this.params.setParam("paramNames", paramNames);
			this.params.setParam("paramValues", paramValues);
		
			if ((output != null) && (output.length() > 0)) {
				Hashtable<String, Object> htParams = ((HashtableParams) this.params.getVector().firstElement())
						.toHashTable();
				
				
				File exportFile = null;
					
					 try {
						exportFile = rep.ExportToPdf(htParams);
						
						

					    Path sourcePath = exportFile.toPath();
					 
					    
					    try {
					    	
					    	
					    	com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(sourcePath.toString());
					    	// Create stream object to save the output image
					    	java.io.OutputStream imageStream = new java.io.FileOutputStream(url+"tmp"+"\""+"Baercoedeiemeage-"+folderId+".png");
					    	
					    	tmpfilePath="tmp"+"\""+"Baercoedeiemeage-"+folderId+".png";
					    	pdfDocument.save(url+"tmp"+"\""+"Baercoedeiemeage-"+folderId+".pdf");
					    	// Create Resolution object
					    	Resolution resolution = new Resolution(50);
					    	// Create PngDevice object with particular resolution
					    	PngDevice pngDevice = new PngDevice(resolution);
					    	// Convert a particular page and save the image to stream
					    	pngDevice.process(pdfDocument.getPages().get_Item(1), imageStream);
					    	// Close the stream
					    	imageStream.close();
					    	
					    	
					    	ESDocParams esParams = new ESDocParams(new File(url+"tmp"+"\""+"Baercoedeiemeage-"+folderId+".png")); 
							esParams.setDocName("BC_"+folderId.replace('/', '-')+".png");
							
							BarCode BC=new BarCode();
							BC.addBarcode(folderId, esParams, "");
					    	
					    	/*
			                Files.move(
			                        sourcePath, 
			                        destinationPath  
			                );*/
			 
			            } catch (IOException e) {
			           
			                e.printStackTrace();
			              
			            }
					    
						
						
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					 
			}
			return  tmpfilePath;
		}
		
		public void cmd_getbarcode() throws Exception {
			folderId = getParamS("documentId", "");
			transferId = getParamS("transferId", "");
			
			if(folderId!=null && !folderId.isEmpty()){
			
				
            Folder folder=new Folder(folderId);
				
				
				String REFERENCE_NUMBER=(String) folder.getAttribute("REFERENCE_NUMBER");
				
				if(REFERENCE_NUMBER!=null && !REFERENCE_NUMBER.isEmpty()){
					org.json.JSONObject Job = new org.json.JSONObject();
				/*BarCode bc = new BarCode().getBarCodeByFolderId(documentId);
				org.json.JSONObject Job = new org.json.JSONObject();
			if (bc != null) {
				ESDocAPI[] esdoc = bc.getAttachedFiles();

			
				String local = clsStaticData.getContextPath();
				String path = local.replace("/", "\\");
				String filepath = esdoc[0].getFile().getPath();
				String fileName = esdoc[0].getFile().getName();

				String pathsss = local.replace("/", "\\");
				TmpFile tmpImageFile = TmpFile.createNew("image_", fileName, true);
				tmpImageFile.attach(filepath);
				String tmppath = tmpImageFile.getFileObject().getCanonicalPath();
				String ServerImagePath = tmppath.replace(pathsss + "\\", "").replace("\\", "/");

				Job.put("BC_URI", ServerImagePath);

				processJsonO(Job);
			} else{
				*/
				String ServerImagePath= generateBarcodeImage(folderId,transferId);
				
				Job.put("BC_URI", ServerImagePath);
				processJsonO(Job);
			//}
				}else {
					
					
					
					processJsonO(new org.json.JSONObject());
				}
			}
			
			else {
				
				
				
				processJsonO(new org.json.JSONObject());
			}
		}
		
		public void cmd_getstcstamp() throws Exception {
			folderId = getParamS("documentId", "");
			transferId = getParamS("transferId", "");
			
			if(folderId!=null && !folderId.isEmpty()){
			
					org.json.JSONObject Job = new org.json.JSONObject();
				
				String ServerImagePath= generateSTCSignImage(folderId,transferId);
				
				Job.put("BC_URI", ServerImagePath);
				processJsonO(Job);
			
			}
			
			else {
				
				
				
				processJsonO(new org.json.JSONObject());
			}
		}
		  public void saveLinkedFolder(String linkTypeFolderId, String folderId)
				    throws Exception
		  {
			  this.folderId = folderId;
			    try
			    {
			          FolderLink l = new FolderLink();
			          l.setAttribute("FOLDER_ID", folderId);
			          l.setAttribute("LINKED_FOLDER_ID", linkTypeFolderId);
			          l.setAttribute("ISLINKED", 1);
			          l.save();
			          
			          SqlTool.execute("CTS", "update CTS_TRANSFER set transfer_status = 'Closed',CLOSEDBY_ID = 'link' "
				              +"where folder_id = "+linkTypeFolderId+" and transfer_type= 'TO'");
			          boolean result = Correspondence.completeMainCorrespondence(linkTypeFolderId);
			    }
			    catch (Exception e)
			    {
			      e.printStackTrace();
			    }
		  }
		public void cmd_updatedocument()throws Exception
		{
		   StringBuffer jb = new StringBuffer();
		   String line = null;
		   JSONObject values = new JSONObject();  
		   JSONArray arr = new JSONArray();
		   BufferedReader reader = params.getReqObj().getReader();
		    while ((line = reader.readLine()) != null)
		    {
		    	jb.append(line);
		    }
	       JSONObject obj = new JSONObject(jb.toString());
		   folderId = obj.getJSONObject("form").getString("folderId");
		   Hashtable ht = new Hashtable();
		   updateDocument( obj.getJSONObject("form") ,ht,false,obj.getJSONArray("additional"));
//		   folderId = (String)ht.get("folderId");
		   token = (String)ht.get("REFERENCE_NUMBER");
		   comments = ht.toString();
			//callAuditTrail(folderId, "", (String)ht.get("REFERENCE_NUMBER"), "", "SEND", "registerdocument");
			values.put("REFERENCE_NUMBER", ht.get("REFERENCE_NUMBER"));
			values.put("ISCEDA", ht.get("ISCEDA"));
			arr.put(values);
			processJsonA(arr);
		}
		
		public void cmd_updatedocumentsubject()throws Exception
		{
		   StringBuffer jb = new StringBuffer();
		   String line = null;
		   JSONObject values = new JSONObject();  
		   JSONArray arr = new JSONArray();
		   BufferedReader reader = params.getReqObj().getReader();
		    while ((line = reader.readLine()) != null)
		    {
		    	jb.append(line);
		    }
	       JSONObject obj = new JSONObject(jb.toString());
		   Hashtable ht = new Hashtable();
		   updateDocumentSubject( obj.getJSONObject("form") ,ht,false,obj.getJSONArray("additional"));
		   folderId = obj.getJSONObject("form").getString("folderId");
		   token = (String)ht.get("REFERENCE_NUMBER");
		   comments = ht.toString();
			//callAuditTrail(folderId, "", (String)ht.get("REFERENCE_NUMBER"), "", "SEND", "registerdocument");
			values.put("REFERENCE_NUMBER", ht.get("REFERENCE_NUMBER"));
			values.put("ISCEDA", ht.get("ISCEDA"));
			arr.put(values);
			processJsonA(arr);
		}
		
		public void cmd_viewfolderauditlog() throws Exception {
			String folderId = params.getParam("folderId");
			if (folderId.isEmpty()) {
				throw new Exception("Parameter folderId cannot be null or empty");
			}
			FolderAuditViewer auditViewer = new FolderAuditViewer(folderId);
			processJsonA(auditViewer.getViewRecords());
		}
		
		public void cmd_getdocumentattachementswithlinkedmail() throws Exception{
			@SuppressWarnings("unused")
			String token 		= getParamS("token", ""); 
			folderId   = getParamS("documentId", "");
			JSONArray linkedMailsList = new JSONArray();
			JSONArray jsonRet = new JSONArray();
			JSONObject jsonObj = new JSONObject();
			JSONArray attachArray = new JSONArray();
			JSONObject document = CTSBaseDocument.getDocumentById(folderId);
			attachArray.put(CTSDocumentAttachment.getFolders(folderId));
			String type = clsStaticData.transKeyWord(document.getString("Category"), CurrentESSession.getPreferedUserLanguage());
			attachArray.put(new JSONObject().put("Name", type+
					" | "+document.getString("ReferenceNumber")+" | "+document.getString("Subject")));
			jsonObj.put("orginal", attachArray);
			jsonRet.put(jsonObj);
			linkedMailsList = new CTSLinkedMail().getLinkedMailList(folderId);
			for(int i=0;i<linkedMailsList.length();i++){
				String docId = linkedMailsList.getJSONObject(i).getString("LinkedDocumentId");
				document = CTSBaseDocument.getDocumentById(docId);
				if(!document.getString("ReferenceNumber").equals("null")){
					type = clsStaticData.transKeyWord(document.getString("Category"), CurrentESSession.getPreferedUserLanguage());
					jsonObj = new JSONObject();
					attachArray = new JSONArray();
					attachArray.put(CTSDocumentAttachment.getFolders(docId));
					attachArray.put(new JSONObject().put("Name", type+
							" | "+document.getString("ReferenceNumber")+" | "+document.getString("Subject")));
					jsonObj.put("linked", attachArray);
					jsonRet.put(jsonObj);
				}					
			}
			processJsonA(jsonRet);
		}
		
public void  cmd_generateletter() throws Exception{
			
			
			StringBuffer jb = new StringBuffer();
			   String line = null;
			   JSONObject values = new JSONObject();  
			   JSONArray arr = new JSONArray();
			   BufferedReader reader = params.getReqObj().getReader();
			    while ((line = reader.readLine()) != null)
			    {
			    	jb.append(line);
			    }
		       JSONObject obj = new JSONObject(jb.toString());
			   Hashtable ht = new Hashtable();
			   updateDocument( obj.getJSONObject("form") ,ht,true,obj.getJSONArray("additional"));
			   
			   folderId = (String)ht.get("folderId");
			   token = (String)ht.get("REFERENCE_NUMBER");
				//callAuditTrail((String)ht.get("folderId"), "", (String)ht.get("REFERENCE_NUMBER"), "", "SEND", "registerdocument");
				values.put("REFERENCE_NUMBER", ht.get("REFERENCE_NUMBER"));
				values.put("ISCEDA", ht.get("ISCEDA"));
				arr.put(values);
			
				
				//Attach Template here
				
				Folder folder=new Folder((String)ht.get("#ukvalue#"));
				
				
				String DOCUMENT_CATEGORY_ID=(String) folder.getAttribute("DOCUMENT_CATEGORY_ID");
				String TEMPLATE_VIEW=(String) folder.getAttribute("TEMPLATE_VIEW");
				
				JSONArray template=CTSTemplate.getTemplatesByID(DOCUMENT_CATEGORY_ID);
				
				int lengthh=template.length();
				if(lengthh>0){
					
					JSONObject sdsdsd=(JSONObject) template.get(0);
					String templatePath=(String) sdsdsd.get("Path");
					String templateName=(String) sdsdsd.get("Name");
			
					File file = new File(templatePath);
					String filename = file.getName();
					ESDocParams esParams = new ESDocParams(file);
					
					String folderId = "1S";
					String attachtype = "A";
					Attachment attach = new Attachment();
					JSONObject formObj=obj.getJSONObject("form");
				transferId=	(String) formObj.get("transferId");
				String documentId=	(String) formObj.get("folderId");//(String)ht.get("#ukvalue#")
					attach.addFileforOriginalFolder("", folderId, templateName, documentId, transferId, esParams,	attachtype, true, DOCUMENT_CATEGORY_ID);
					
					String attachmentId=attach.getStringAttribute(Attachment.Table.DKEY, "");
					JSONArray bookMarks=getDocumentbookmarks(templatePath);
				
					
					JSONArray keysarray = new JSONArray(); 
					
					JSONArray valuesarray = new JSONArray(); 
					

				
					JSONArray bookmarksData=getBookmarksData(TEMPLATE_VIEW,bookMarks,documentId);
					
					for(int rr=0;rr<bookmarksData.length();rr++){
						JSONObject bookmarkObj  		= new JSONObject();
						
						bookmarkObj=(JSONObject) bookmarksData.get(rr);
						
					  
					   
					  
					   
					   String ctrltype="";
						if(!bookmarkObj.isNull("ctrltype")){
							ctrltype=bookmarkObj.getString("ctrltype");
						}
					   
						String filleddata="";
						if(!bookmarkObj.isNull("filleddata")){
							filleddata=bookmarkObj.getString("filleddata");
						}
						String columnname="";
						if(!bookmarkObj.isNull("columnname")){
							columnname=bookmarkObj.getString("columnname");
						}	
								
					
						
						if(ctrltype.equals("cts_addressbook")){
							String ccnames="<ul>";
							String addressBookvalue="";
							JSONArray filleddataArray = new JSONArray(filleddata);
						
							for(int tt=0;tt<filleddataArray.length();tt++){
								JSONObject filleddataObj  		= new JSONObject();
								filleddataObj=(JSONObject) filleddataArray.get(tt);
								String key=filleddataObj.getString("KEY");
								String value=filleddataObj.getString("VALUE");
						
								addressBookvalue=value;
								ccnames=ccnames+"<li>"+value+"</li>";
									}
								
							ccnames=ccnames+"</ul>";
							
							
							
							if(filleddataArray.length()>1){
								
								filleddata=ccnames;
							}else{
								filleddata=addressBookvalue;
							}
							
						
						
						}else 	if(ctrltype.equals("list")){
						
							String arrayvalues="";
							if(!bookmarkObj.isNull("values")){
								arrayvalues=bookmarkObj.getString("values");
								JSONObject filleddataObj= new JSONObject(arrayvalues);
							
								filleddata=filleddataObj.getString(filleddata);
							
							
							}	
						
						
						}
						
						
						
						if(columnname!=null && !columnname.isEmpty()){
						keysarray.put(columnname);
						String valuee=filleddata;
						if(valuee==null)
							valuee="";
						

//						if(columnname.toLowerCase().contains("hijri") )
//						{
//							
//							String[] parts = valuee.split("/");
//							if(parts.length>2){
//							String part1 = parts[0]; 
//						String part2 = parts[1]; 
//						String part3 = parts[2]; 
//							valuee=part3+"/"+part2+"/"+part1;
//							valuesarray.put(valuee);
//						}else{
//							
//							valuesarray.put(valuee);
//						}
//						
//						
//					
//						}else{
							valuesarray.put(valuee);
//						}
						
						
						
						}
			}
					Attachment attachment = new Attachment(attachmentId);
						CTSTemplate.UpdateTemplatesManuallyFromTransfer(documentId, keysarray, valuesarray, attachment);
				
				}
				processJsonA(arr);
			
			
		}
	
	public void cmd_generateletterreply() throws Exception {

		StringBuffer jb = new StringBuffer();
		String line = null;
		JSONArray arr = new JSONArray();
		JSONObject values = new JSONObject();
		BufferedReader reader = params.getReqObj().getReader();
		while ((line = reader.readLine()) != null) {
			jb.append(line);
		}
		JSONObject obj = new JSONObject(jb.toString());
		Hashtable ht = new Hashtable();
		PSDManager manager = new PSDManager();
		String dkey = manager.updateTemplateDocument(obj.getJSONObject("form"), ht);
		values.put("FolderId", dkey);

		folderId = (String) ht.get("folderId");
		token = (String) ht.get("REFERENCE_NUMBER");
		arr.put(values);
		processJsonA(arr);
		//callAuditTrail((String) ht.get("folderId"), "", (String) ht.get("REFERENCE_NUMBER"), "", "SEND","Save Template");

		// Attach Template here
		
		String templateId = (String) ht.get("DOCUMENT_CATEGORY_ID");

		JSONArray template = CTSTemplate.getTemplatesByID(templateId);

		int lengthh = template.length();
		if (lengthh > 0) {

			JSONObject sdsdsd = (JSONObject) template.get(0);
			String templatePath = (String) sdsdsd.get("Path");
			String templateName = (String) sdsdsd.get("Name");

			File file = new File(templatePath);
			String filename = file.getName();
			ESDocParams esParams = new ESDocParams(file);

			String folderId = "1S";
			String attachtype = "A";
			Attachment attach = new Attachment();
			JSONObject formObj = obj.getJSONObject("form");
			String transferId = (String) formObj.get("TRANSFER_ID");
			String documentId = (String) formObj.get("FOLDER_ID");// (String)ht.get("#ukvalue#")
			String templateView = (String) formObj.get("templateView");
			attach.addFileforOriginalTransfer("", folderId, templateName, documentId, transferId, esParams, attachtype,
					true, templateId,dkey,templateView);

			String attachmentId = attach.getStringAttribute(Attachment.Table.DKEY, "");
			JSONArray bookMarks = getDocumentbookmarks(templatePath);

			JSONArray keysarray = new JSONArray();

			JSONArray valuesarray = new JSONArray();

			JSONArray bookmarksData = getBookmarksData(templateView, bookMarks, dkey);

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

				} else if (ctrltype.equals("list")) {

					String arrayvalues = "";
					if (!bookmarkObj.isNull("values")) {
						arrayvalues = bookmarkObj.getString("values");
						JSONObject filleddataObj = new JSONObject(arrayvalues);

						filleddata = filleddataObj.getString(filleddata);

					}

				}

				if (columnname != null && !columnname.isEmpty()) {
					keysarray.put(columnname);
					String valuee = filleddata;
					if (valuee == null)
						valuee = "";

					valuesarray.put(valuee);
				}
			}
			Attachment attachment = new Attachment(attachmentId);
			CTSTemplate.UpdateTemplatesManuallyFromTransfer(documentId, keysarray, valuesarray, attachment);

		}
		arr.put(values);
		processJsonA(arr);

	}
	
	public void cmd_allpriority() throws Exception
	{
		String search  = getParamS("search", "");
		JSONArray jar  = new JSONArray();
		DBUtil db = null;
		ResultSet rs = null;
		try
		{
			db = new DBUtil("CTS");
			String sql  = "select * from Cts_Transfer_Priority WHERE PRIORITY_NAME_AR LIKE '%"+search+"%' OR DKEY LIKE '%"+search+"%'";
			rs = db.execQuery(sql);
			while(rs.next())
			{
				JSONObject obj = new JSONObject();
				String id  = rs.getString("DKEY");
				String name = rs.getString("PRIORITY_NAME_AR");
				obj.put("id", id);
				obj.put("name", name);
 				jar.put(obj);
			}
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		 processJsonA(jar);
	}
	
		public JSONArray getDocumentbookmarks(String filePath) throws Exception {
			
			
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
			comments = "Bookmarks returned for file '" + f.getName() + "'.";
			return jsonId;
		}

		public JSONArray getBookmarksData(String TEMPLATE_VIEW ,JSONArray bookMarks,String documentId) throws Exception
	    {
			folderId = documentId;
	    	
	     	 TableDesc tdesc                 = new TableDesc("CTS",TEMPLATE_VIEW);
	    //	 Collection<String> allFieldOrdered            = tdesc.getAllFieldsCollection();
	     	
	    	DBUtil  db    		= new DBUtil("CTS");
	    	ResultSet res 		= null;
	    	JSONObject mainObj  = new JSONObject();
	    	JSONArray arr  		= null;
	    	JSONObject obj 		= null;
	    	String dbTable 		= null;
	    	JSONArray array     = new JSONArray();
	    	String columnName 	= "";
	    	String control		= "";
	    	String mandatory    = "";
	    	String order		= "";
	    	String formType		= "";
	    	String update		= "";
	    	
	    	
	    	try
	    	{
	    		StringBuffer sb = new StringBuffer();
	    		sb.append("SELECT ");
	    		
	    		int cp = 0;
	    		
	    		
	    		for(int rr=0;rr<bookMarks.length();rr++)
	    		  {
	    			  String ColumName=(String) bookMarks.get(rr);
	    			  if(tdesc.isUpdatable(ColumName))
	    			  {
	    				  String [] keys = tdesc.getFieldAttributes(ColumName).split(" ");
	        			  HashMap<String , String> values = new HashMap<String, String>();
	        			  for(int j = 0 ; j < keys.length;j++)
	        			  {
	        				  if(keys[j].contains("control"))
	        				  {
	        					  values.put("control", keys[j].substring(8, keys[j].length()));
	        				  }
	        				  else
	        				  {
	        					  if(keys[j].contains("="))
	            				  {
	            					  String[] split = keys[j].split("=");
	            					  values.put(split[0], split[1]);
	            				  }
	        				  }
	        				 
	        			  }
	        			columnName 	= ColumName;
	          			control     = values.get("control");
	          			mandatory   = "unchecked".equals(values.get("mandatory").replace("\"", ""))?"0":"1";
	          			order     	= values.get("order");
	          			formType    = values.get("formType").replaceAll("\"", "");
	          			update     	= "true";
	      			 	arr 		= new JSONArray();
	      			 	obj  		= new JSONObject();
	      			 	
	      			 	if(cp == 0)
	    				{
	    					sb.append(" ").append(columnName);
	    				}
	    				else
	    				{
	    					sb.append(" , ").append(columnName);
	    				}
	      			 	
	      			 	obj.put("name", clsStaticData.transKeyWord(columnName, CurrentESSession.getAttributeString("language1", "AR")));
	    				obj.put("readOnly", "false");
	    				obj.put("isMand", mandatory.replaceAll("\"", ""));
	    				obj.put("order", order);
	    				obj.put("formType", formType);
	    				obj.put("update", update);
	    				obj.put("columnname", columnName);
	    				
	    				if(control == null) control = "";
	    				ShowPageDF.prepareControlFormObj(obj,control,params);
	        			
	    				mainObj.put(columnName,obj);
	    				array.put(cp,obj);
	        			cp++;
	    			  }
	    			  else
	    			  {
	    				 continue; 
	    			  }
			      }
	    		//String dkey = params.getRequestParam("DocumentId", "");
	    		sb.append(" FROM ").append(tdesc.getDBTable()).append(" WHERE DKEY = "+documentId);
	    		DBUtil.closeRS(res);
	    		res = db.execQuery(sb.toString());
	    		 ResultSetMetaData rsMetaData = res.getMetaData();
	    	     int numberOfColumns = rsMetaData.getColumnCount();
	    	     HashMap InternalMap = new HashMap();
	    	     HashMap ExternalMap = new HashMap();
	    		if(res.next())
	    		{
	    			for (int j = 1; j <= numberOfColumns; j++)
	    	        {
	    	          String fieldName = rsMetaData.getColumnName(j);
	    	          JSONObject newObj = (JSONObject) mainObj.get(fieldName);
	    	          if("link".equals(newObj.get("ctrltype")) || "list".equals(newObj.get("ctrltype")) || "cts_prioritylist".equals(newObj.get("ctrltype")))
	    	          {
	    	        	  JSONObject filleddata = new JSONObject();
	    	        	  newObj.put("filleddata", res.getString(fieldName));
	    	        	  
	    	        	  if(res.getString(fieldName) != null)
	    	        	  {
	    	        		  if("link".equals(newObj.get("ctrltype")))
	        	        	  {
	        	        		  if("autocomplete".equals(newObj.get("TemplateType")))
	        	        		  {
	        	        			  LinkVO theVO  	= new  LinkVO();
	        	        			  theVO.setDBName(newObj.get("DBName").toString());
	        	        			  theVO.setTableName(newObj.get("TableName").toString());
	        	        			  theVO.setSrcFields(newObj.get("SrcFields").toString());
	        	        			  theVO.setReturnField(newObj.get("ReturnField").toString());
	        	        			//  getTheLinkCombo(newObj,theVO,res.getString(fieldName));
	        	        		  }
	        	        	  }
	    	        	  }
	    	          }
	    	          else if("cts_addressbook".equals(newObj.get("ctrltype")))
	    	          {
//	    	        	  JSONObject val = newObj.getJSONObject("values");
	    	        	  if("true".equals(newObj.get("IsInternal")))
		    	        	  {
		    	        		  AddressBookVO theVO = new AddressBookVO();
		    	        		  theVO.setFieldName(fieldName);
		    	        		  theVO.setValue(res.getString(fieldName));
		    	        		  theVO.setMapopj(newObj);
		    	        		 if(!StringUtils.isEmpty(res.getString(fieldName)) && res.getString(fieldName)!=null &&res.getString(fieldName)!="null")
		    	        		 {
		    	        			 InternalMap.put(fieldName, theVO);
		    	        		 }
		    	        	  }
		    	        	  else if("false".equals(newObj.get("IsInternal")))
		    	        	  {
		    	        		  AddressBookVO theVO = new AddressBookVO();
		    	        		  theVO.setFieldName(fieldName);
		    	        		  theVO.setValue(res.getString(fieldName));
		    	        		  theVO.setMapopj(newObj);
		    	        		  if(!StringUtils.isEmpty(res.getString(fieldName)) && res.getString(fieldName)!=null &&res.getString(fieldName)!="null")
			    	        	  {
			    	        		 ExternalMap.put(fieldName, theVO);
			    	        	  }
		    	        	  }
	    	          }
	    	          else if("cts_htmlEditor".equals(newObj.get("ctrltype")))
	    	          {
	    	        	  JSONObject objVal = (JSONObject) newObj.get("values");
	    	        	  if(!objVal.isNull("LINK_TABLE"))
	    	        	  {
	    	        		  getCSBody(objVal,documentId,newObj);
	    	        	  }
	    	        	  else
	    	        	  {
	    	        		  newObj.put("filleddata", res.getString(fieldName));
	    	        		  mainObj.put("isContentLink", 0);
	    	        	  }
	    	        	  
	    	          }
	    	          else if("text".equals(newObj.get("ctrltype")) || "display".equals(newObj.get("ctrltype")) || "cts_date".equals(newObj.get("ctrltype")) || "cts_htmlEditor".equals(newObj.get("ctrltype")) 
	    	        		  || "hidden".equals(newObj.get("ctrltype")) || "cts_filingplan".equals(newObj.get("ctrltype")))
	        		  {
//	    	        	  JSONObject filleddata = new JSONObject();
	    	        	  newObj.put("filleddata", res.getString(fieldName));
	        		  }
	    	          else if("session".equals(newObj.get("ctrltype")))
	    	          {
	    	        	  if(res.getString(fieldName).length()>0)
	    	        	  {
	    	        		  newObj.put("filleddata", res.getString(fieldName));
	    	        	  }
	    	        	  
	    	          }
	    	        }
	    		}
	    		ShowPageDF.getInternalStructure(InternalMap);
	    		ShowPageDF.getExternalStructure(ExternalMap);
	    		
	    		
	    	}
	    	finally
	    	{
	    		DBUtil.close(db);
	    		DBUtil.closeRS(res);
	    	}
	    	
	    	 
	    	return array;
	    }
		  private void getCSBody(JSONObject obj,String dkey,JSONObject mainObj)
		    {
		    	String DBName    = "";
		    	String tableName = "";
		    	DBUtil db        = null;
		    	ResultSet res    = null;
		    	String valueKey  = "";
		    	String value     = "";
		    	String ukvalue   = "";
		    	try
		    	{
		    		StringBuffer sb = new StringBuffer();
		    		tableName = obj.getString("LINK_TABLE");
		    		valueKey = obj.getString("VALUE");
		    		DBName   = obj.getString("DBNAME");
		    		ukvalue  = obj.getString("KEY");
		    		db = new DBUtil(DBName);
		    		sb = sb.append("SELECT * FROM ").append(tableName).append(" WHERE "+ukvalue+" = "+dkey);
		    		res = db.execQuery(sb.toString());
		    		while(res.next())
		    		{
		    			value = res.getString(valueKey);
		    		}
		    		mainObj.put("isContentLink", 1);
		    		mainObj.put("filleddata",value);
		  	  }
		    	catch(Exception e)
		    	{
		    		e.printStackTrace();
		    	}
		    	finally
		    	{
		    		DBUtil.closeRS(res);
		    		DBUtil.close(db);
		    	}
		    }
		public void cmd_addattachementarchieve() throws Exception {
			String attachmentID = getParamS("attachementId", "");
			try {
				Attachment obj = new Attachment(attachmentID);
				folderId = obj.getStringAttribute("FOLDER_ID", "");
				transferId = obj.getStringAttribute("TRANSFER_ID", "");
				String fileName = obj.getStringAttribute("ATTACH_NAME", "");
				token = fileName;
				obj.setAttribute("TAG", "2S");
				obj.save();
//				db = new DBUtil("CTS");
//				String sql = "UPDATE CTS_ATTACHMENT SET TAG='99S' WHERE DKEY = "+attachmentID+"";
//				db.executeUpdate(sql);
////				obj.deleteAttachedFiles();
//				obj.delete();

				//callAuditTrail(documentId, transferId, fileName, "", "SEND", "AddAttachmentFile");
			} catch (Exception e) {
				e.printStackTrace();
			}
			processJsonO(new org.json.JSONObject());
		}
		
		public void cmd_attachtemplatereply() throws Exception {
			String token = getParamS("token", "");
			String templatePath = getParamS("templatePath", "");
			folderId = getParamS("DocumentId", "");
			transferId = getParamS("transferId", "");
			String Document_Category_Id = getParamS("Document_Category_Id", "");

			String templateName = getParamS("templateName", "");

			org.json.JSONArray jsonAr = new org.json.JSONArray();
			 JSONObject eltVersionJSON = new JSONObject();     
			es.cls.ctsc.objects.Csfolder_Template   csfolder_Template  =  new Csfolder_Template();
			
			String name =csfolder_Template.getCsfolder_Template(transferId, Document_Category_Id);
	 	      eltVersionJSON.put("KEY",name);
	 	     jsonAr.put(eltVersionJSON);

	 		processJsonA(jsonAr);
		}
		public void disableroleorg( String roleName , String disabled) throws Exception {
			
//			SqlTool.execute("CTS", "UPDATE CTS_ROLE_ORG " + "SET IS_DISABLE = '" + disabled + "' where ROLE_NAME = '"+roleName+"'");
			
			DBUtil db = null;
			try {
				db = new DBUtil("CTS");
					String sql="UPDATE CTS_ROLE_ORG " + "SET IS_DISABLE = '" + disabled + "' where ROLE_NAME = '"+roleName+"'";

			db.executeUpdate(sql);
			}catch (Exception e) {
				e.printStackTrace();
			}finally {
				DBUtil.close(db);
			}
		}
		
		public void cmd_addnewrole() throws Exception {
			StringBuffer jb = new StringBuffer();
			String line = null;
			JSONObject values = new JSONObject();
			JSONArray arr = new JSONArray();
			BufferedReader reader = params.getReqObj().getReader();
			while ((line = reader.readLine()) != null) {
				jb.append(line);
			}
			
			JSONObject obj = new JSONObject(jb.toString());
			JSONObject formObj = obj.getJSONObject("form");
			
			boolean isDepExists = false;
			
			String branchId = formObj.getString("BRANCH_ID");
			String isActive = formObj.getString("IS_ACTIVE");
			String disabled ="false";
			
			String deptId = formObj.getString("DKEY");
			boolean editMode = !deptId.equals("0");
			
			String depCode = "";
			if(editMode) {
				if(isActive.equalsIgnoreCase("0")) {
					disabled ="true";
				}else {
					disabled="false";
				}
				
				disableroleorg(formObj.getString("NAME"),disabled);
			}
			if(!editMode)
			{
				depCode = formObj.getString("NAME");
				if(!branchId.equals("1"))
				{
					depCode = branchId + "/" + depCode;
				}
				
				DBUtil dbUtil = null;
				ResultSet rs = null;
				try{
					dbUtil = new DBUtil();
					String sql = "select dkey from csrole where name = '" + depCode + "' and branch_id = " + branchId;
					rs = dbUtil.execQuery(sql);
					if(rs.next())
					{
						isDepExists = true;
					}
				}
				catch(Exception ex)
				{
					ex.printStackTrace();
				}
				finally
				{
					DBUtil.closeRS(rs);
					DBUtil.close(dbUtil);
				}
			}
			
			
			if(!isDepExists)
			{
				Iterator<String> keys = formObj.keys();
				Hashtable ht  = new Hashtable<>();
				ht.put("STYLESHEET", "default.css");
				ht.put("DCHARSET", "utf-8");
				Record rec = new Record("dPortal", "CSROLE");
				while (keys.hasNext()) {
					String key = keys.next();
					if ("DKEY".equalsIgnoreCase(key)&&!"".equals(formObj.get(key))) 
					{
						if(!"0".equals(formObj.get(key)))
						{
							ht.put("#ukvalue#", formObj.get(key));
						}
					}
					else
					{
						String value = String.valueOf(formObj.get(key));
						if(key.equalsIgnoreCase("NAME") || key.equalsIgnoreCase("ROLE_NUMBER"))
						{
							value = editMode ? value : depCode;
						}
						ht.put(key, value);
					}
				}
				rec.addRecord(ht, new UpdateLinksAndFT());
				rec.execute(new UpdateLinksAndFT());
				comments = "Role '" + depCode + "' has been added.";
				processString("true");
			}
			else
			{
				processString("false");
			}
		}
		
		public void cmd_getbranchdepts() throws Exception {
			DBUtil db = new DBUtil();
			String search = getParamS("search", "");
			String branchId = CurrentESSession.getAttributeString("branch_id", "");
			String subBranchId = CurrentESSession.getAttributeString("sub_branch_id", "");
			org.json.JSONArray jArray = new org.json.JSONArray();
			org.json.JSONObject jObj = new org.json.JSONObject();
			ResultSet res = null;
			try {
				
				StringBuilder query = new StringBuilder();
				query.append(" select * from csrole where branch_id =" + branchId );
				
				if(subBranchId != null && !subBranchId.isEmpty() && !subBranchId.equalsIgnoreCase("0"))
					query.append(" AND SUB_BRANCH_ID = " + subBranchId);
				
				query.append(" AND (NAME LIKE '%" + search + "%'" + " OR DESCRIPTION LIKE '%" + search + "%' OR DESCRIPTION_AR LIKE '%" + search + "%') ");

				res = db.execQuery(query.toString());
				while (res.next()) {
					jObj = new org.json.JSONObject();
					
					jObj.put("id", res.getString("dkey"));
					jObj.put("code", res.getString("name"));
					jObj.put("description", res.getString("description_ar"));

					jArray.put(jObj);
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				res.close();
				db.close();
			}
			processJsonA(jArray);
		}

		public void cmd_getsingleorgagnizationtreenode() throws Exception {
			String id = getParamS("id", "");
			String isFilltered = getParamS("isFilltered", "");
			String branchId = CurrentESSession.getAttributeString("branch_id", "");
			String subBranchId = CurrentESSession.getAttributeString("sub_branch_id", "");
			Gson gson = new GsonBuilder().serializeNulls().create();

			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			
			DBUtil db = new DBUtil("CTS");
			ResultSet res = null;

			List<JsTreeModel> list = new ArrayList<JsTreeModel>();
			JsTreeModel node = null;

			try {
				
				String sql = "SELECT RO.DKEY, RO.ROLE_NAME , RO.ROLE_ID , RO.PARENT_ROLE , RO.PARENT_ROLE_ID , RO.ROLENAME_AR  ,  NVL(RO3.NODES , 0)NODES "
						+ " FROM CTS_ROLE_ORG_LAN RO  LEFT JOIN (SELECT RO2.PARENT_ROLE ROLE_NAME ,COUNT(*) NODES FROM CTS_ROLE_ORG_LAN RO2 GROUP BY RO2.PARENT_ROLE) RO3 "
						+ " ON(RO3.ROLE_NAME = RO.ROLE_NAME) WHERE ";

				if (id.equals("#") || id.isEmpty()) {
					sql += " RO.PARENT_ROLE IS NULL ";
				} else {

					if (subBranchId != null && !subBranchId.isEmpty() && !subBranchId.equalsIgnoreCase("0")) {
						
						if("CTS_ROLE".equalsIgnoreCase(id)){						
							sql += " RO.ROLE_NAME = (SELECT SUB_BRANCH_NAME FROM "+ctsSchema+".CTS_LOOKUP_SUB_BRANCH WHERE SUB_BRANCH_ID = " + subBranchId + ")";						
						}else{						
							sql += " RO.PARENT_ROLE = '" + id + "' ";	
						}
						
						sql += " and RO.BRANCH_ID = '" + branchId + "'";
						//sql += " and RO.SUB_BRANCH_ID = '" + subBranchId + "'";

					} else {

						sql += " RO.PARENT_ROLE = '" + id + "' ";					
						if (!branchId.equalsIgnoreCase("1"))
							sql += " and RO.BRANCH_ID = '" + branchId + "'";
					}
				}

				sql += " ORDER BY RO.ROLE_ID ";

				res = db.execQuery(sql);
				String language = CurrentESSession.getPreferedUserLanguage();
				while (res.next()) {
					node = new JsTreeModel();
					node.setChildren(res.getLong("NODES") == 0 ? false : true);
					node.setId(res.getString("ROLE_NAME"));

					String parentName = res.getString("PARENT_ROLE");
					
					if (parentName == null) {
						node.setParent("#");
					} else {

						if (subBranchId != null && !subBranchId.isEmpty() && !subBranchId.equalsIgnoreCase("0") && "CTS_ROLE".equalsIgnoreCase(id)) {
							node.setParent("CTS_ROLE");
						} else {
							node.setParent(res.getString("PARENT_ROLE"));
						}
					}
					
					node.setText(res.getString("ROLENAME_AR") + "-" + res.getString("ROLE_NAME"));
					node.setDkey(res.getString("ROLE_ID"));
					node.setIcon("apps/ctsc/images/Resources/organisation.png");
					node.setStructureId(res.getString("ROLE_ID"));
					node.setGctId(res.getString("DKEY"));
					list.add(node);
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {

				DBUtil.closeRS(res);
				DBUtil.close(db);
			}

			String result = gson.toJson(list);
			processJson(result);
		}
		
		public void cmd_getsingleorgagnizationtreenodemanager() throws Exception {
			DBUtil db = new DBUtil("CTS");
			String branchId = CurrentESSession.getAttributeString("branch_id", "");
			token = CurrentCTSPreferences.getCtsUser();
			org.json.JSONArray jArray = new org.json.JSONArray();
			org.json.JSONObject jObj = new org.json.JSONObject();
			org.json.JSONObject jObj1 = new org.json.JSONObject();
			ResultSet res = null;
			try {
				String sql = "select * from CTS_ROLE_ORG_LAN where branch_id =" + branchId;

				res = db.execQuery(sql);
				String language = CurrentESSession.getPreferedUserLanguage();
				while (res.next()) {
					String manager_name = res.getString("manager_name");

					jObj = new org.json.JSONObject();
					jObj1 = new org.json.JSONObject();
					jObj1.put("class", "miled");
					jObj1.put("selected", "true");
					jObj.put("id", res.getString("ROLE_NAME"));
					jObj.put("parent", res.getString("PARENT_ROLE") == null ? "#" : res.getString("PARENT_ROLE"));
					// res.getString("PARENT_ROLE") == null
					// ? "#" :
					// res.getString("PARENT_ROLE"));
					// if(token.equalsIgnoreCase(manager_name) ||
					// res.getString("ROLE_NAME").equalsIgnoreCase("CTS_ROLE") || (
					// res.getString("PARENT_ROLE").equalsIgnoreCase("CTS_ROLE") &&
					// res.getString("ROLE_NAME").equalsIgnoreCase("1") ) ){

					jObj.put("text", res.getString("ROLENAME_" + language) + " - " + res.getString("ROLE_NAME"));
					jObj.put("icon", "apps/ctsc/images/Resources/organisation.png");
					jObj.put("dkey", res.getString("ROLE_ID"));
					jObj.put("structureId", res.getString("DKEY"));
					jObj.put("li_attr", jObj1);
					jObj.put("manager_name", manager_name);

					jArray.put(jObj);

				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(res);
				DBUtil.close(db);
			}
			processJsonA(jArray);
		}

		public void cmd_gettransferbyid() throws Exception {
			token = getParamS("token", "");
			transferId = getParamS("transferId", "");
			String trackingTransferId = getParamS("trackingTransferId", "");
			folderId = getParamS("documentId", "");
			String documentCatgeory = getParamS("documentCatgeory", "");
			
			String lang = "EN";
	        if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("AR"))
        		lang = "AR";
	        
			if("".equals(documentCatgeory))
			{
				documentCatgeory  ="Internal";
			}else if("Internal_Draft".equalsIgnoreCase(documentCatgeory)){
				documentCatgeory  ="Draft";
			}

			org.json.JSONArray jArray = new org.json.JSONArray();

			org.json.JSONArray fieldsArray = new org.json.JSONArray();
			org.json.JSONArray additionalFieldsArray = new org.json.JSONArray();

			org.json.JSONObject jObj = new org.json.JSONObject();
			org.json.JSONObject additionalObj = new org.json.JSONObject();

			DBUtil db = null;
			String ps = null;
			ResultSet res = null;
			
			String transfersQuery = null;
			PreparedStatement transfersSt = null;
			ResultSet transfersRes = null;
			ArrayList<String> transfersIdsArray = new ArrayList<>();
			String transfersIds = null;

			try {
				db = new DBUtil("CTS");
				ps = "SELECT * FROM FOLDER_TRANSFER_VIEW_" + documentCatgeory + " WHERE DKEY in (" + trackingTransferId + ")";

				res = db.execQuery(ps);
				ResultSetMetaData rsMetaData = res.getMetaData();
				int numberOfColumns = rsMetaData.getColumnCount();
				if (res.next()) {
					for (int i = 1; i <= numberOfColumns; i++) {
						jObj = new org.json.JSONObject();
						String fieldName = rsMetaData.getColumnName(i);
						if (fieldName != null || !fieldName.isEmpty() || !StringUtils.isBlank(fieldName)) {
							if(!fieldName.equalsIgnoreCase("T_CLOSE_REASON") && !fieldName.equalsIgnoreCase("T_REJECTION_REASON") && !fieldName.equalsIgnoreCase("T_RESOURCE_TRANSFERNOTE") && !fieldName.equalsIgnoreCase("T_RESOURCES_WORKFLOW_STATUS_AR")) {
								String dataTable = !StringUtils.isBlank(res.getString(fieldName)) ? res.getString(fieldName) : "";
								if (!"DKEY".equalsIgnoreCase(fieldName) && !"FROM_USER".equalsIgnoreCase(fieldName) && !"FROM_DEPT".equalsIgnoreCase(fieldName)) 
								{
									if(fieldName.startsWith("T_") && fieldName.endsWith("_"+lang)) {
										fieldName = fieldName.replaceFirst("T_", "").replace("_"+lang, "");
										if (dataTable != "") {
											jObj.put(clsStaticData.transKeyWord(fieldName, lang), dataTable);
										} else {
											jObj.put(clsStaticData.transKeyWord(fieldName, lang), "-----");
										}
										fieldsArray.put(jObj);
									}
//									else{
//										if(fieldName.startsWith("T_"))
//										{
//											if (dataTable != "") 
//											{
//												jObj.put(clsStaticData.transKeyWord(fieldName, lang), dataTable);
//											} else 
//											{
//												jObj.put(clsStaticData.transKeyWord(fieldName, lang), "-----");
//											}
//											fieldsArray.put(jObj);
//										}
//									}
								} 
								else if (!"DKEY".equalsIgnoreCase(fieldName)) {
									if ("FROM_USER".equalsIgnoreCase(fieldName) || "FROM_DEPT".equalsIgnoreCase(fieldName)) {
										additionalObj.put(fieldName, dataTable);
									}
								}
							}
						}
					}
				}
				
				ps = "select ";
				
		/*		String transferNoteQuery = " case when ( transfer_to_id = " + CurrentESSession.getAttributeString("ctsUserId", "0");
				transferNoteQuery += " and transfer_to_dept_id = " + CurrentESSession.getAttributeString("ctsDepartmentID", "0");
				transferNoteQuery += " ) or transfer_from_id = " + CurrentESSession.getAttributeString("ctsUserId", "0");
				transferNoteQuery += " then T_RESOURCE_TRANSFERNOTE else '-----' end as ";
			*/	
				
				String transferNoteQuery =
					    " case when ( " +
					    " (transfer_to_id = " + CurrentESSession.getAttributeString("ctsUserId", "0") +
					    " and transfer_to_dept_id = " + CurrentESSession.getAttributeString("ctsDepartmentID", "0") +
					    " ) or ( transfer_from_id = " + CurrentESSession.getAttributeString("ctsUserId", "0") +
					    " and transfer_from_dept_id = " + CurrentESSession.getAttributeString("ctsDepartmentID", "0") +
					    "  ) or ( transfer_to_id IS NULL " +
					    " and " + (CurrentESSession.getAttributeString("cts_user_is_receiver", "false").equals("true") ? "1=1" : "1=0") +
					    " and transfer_to_dept_id = " + CurrentESSession.getAttributeString("ctsDepartmentID", "0") +
					    " ) ) then T_RESOURCE_TRANSFERNOTE else '-----' end as ";

				if(documentCatgeory.equalsIgnoreCase("internal") || documentCatgeory.equalsIgnoreCase("incoming") || documentCatgeory.equalsIgnoreCase("outgoing")) {
					ps += transferNoteQuery +" T_RESOURCE_TRANSFERNOTE, T_CLOSE_REASON, T_REJECTION_REASON ";
				}
				else if(documentCatgeory.equalsIgnoreCase("draft")) {
					ps += transferNoteQuery +" T_RESOURCE_TRANSFERNOTE ";
				}
				else if(documentCatgeory.equalsIgnoreCase("circular")) {
					ps += transferNoteQuery + " RESOURCE_TRANSFERNOTE ";
				}
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					transfersQuery = "WITH RESULT (DKEY, PARENT_TRANSFER) AS ( " + 
							 "SELECT DKEY, PARENT_TRANSFER FROM CTS_TRANSFER WHERE DKEY = ? " +
							 "UNION ALL " +
							 "SELECT T.DKEY, T.PARENT_TRANSFER FROM CTS_TRANSFER AS T JOIN RESULT ON RESULT.PARENT_TRANSFER = T.DKEY ) " +
							 "SELECT * FROM RESULT ";
					
					transfersSt = db.getConnection().prepareStatement(transfersQuery.toString());
					transfersSt.setInt(1, Integer.valueOf(transferId));
					transfersRes = transfersSt.executeQuery();
					
					while(transfersRes.next()) {
						transfersIdsArray.add(transfersRes.getString("DKEY"));
					}
					
					transfersIds = String.join(",", transfersIdsArray);
					
					ps += " FROM FOLDER_TRANSFER_VIEW_" + documentCatgeory + " WHERE DKEY IN (" + transfersIds + ") and DKEY in (" + trackingTransferId + ")";
				}
				else {
					ps += " FROM FOLDER_TRANSFER_VIEW_" + documentCatgeory + " WHERE DKEY IN (SELECT DKEY FROM CTS_TRANSFER START WITH dkey = '" + transferId + "' CONNECT BY PRIOR PARENT_TRANSFER = DKEY) and DKEY in (" + trackingTransferId + ")";
				}
				res = db.execQuery(ps);
				rsMetaData = res.getMetaData();
				numberOfColumns = rsMetaData.getColumnCount();
				if (res.next()) {
					for (int i = 1; i <= numberOfColumns; i++) {
						jObj = new org.json.JSONObject();
						String fieldName = rsMetaData.getColumnName(i);
						if (fieldName != null || !fieldName.isEmpty() || !StringUtils.isBlank(fieldName)) {
							String dataTable = !StringUtils.isBlank(res.getString(fieldName)) ? res.getString(fieldName) : "";
							if (dataTable != "") {
								jObj.put(clsStaticData.transKeyWord(fieldName,lang), dataTable);

							} else {
								jObj.put(clsStaticData.transKeyWord(fieldName, lang), "-----");
							}
							fieldsArray.put(jObj);
						}
					}
					
				}
				
				additionalFieldsArray.put(additionalObj);

				jArray.put(fieldsArray);
				jArray.put(additionalFieldsArray);
				processJsonA(jArray);

			} catch (Exception e) {
				e.printStackTrace();

			} finally {

				DBUtil.closeRS(res);
				DBUtil.close(db);
			}
		}
		
		public void cmd_updateescalationrules() throws Exception {
			StringBuffer jb = new StringBuffer();
			String line = null;
			JSONObject values = new JSONObject();
			JSONArray arr = new JSONArray();
			BufferedReader reader = params.getReqObj().getReader();
			while ((line = reader.readLine()) != null) {
				jb.append(line);
			}
			JSONObject obj = new JSONObject(jb.toString());
			Hashtable ht = new Hashtable();
			PSDManager manager = new PSDManager();
			manager.updateEscalationDocument(obj.getJSONObject("form"), ht);
			comments = "Updated escalation for: " + obj.getJSONObject("form").toString();
			arr.put(values);
			processJsonA(arr);
		}
		
		public void cmd_downloadfile() throws Exception {
			
			String attachmentId =  getParamS("attachmentId", ""); 	
			 ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+attachmentId+"");
			 
			 
			 FileInputStream inStream = new FileInputStream(docApi.getFile());
			 HttpServletResponse response = params.getRespObj();
			 String mimeType = "application/octet-stream";
			 response.setContentType(mimeType);
		      response.setContentLength((int) docApi.getFile().length());
		      String headerKey = "Content-Disposition";
		        String headerValue = String.format("attachment; filename=\"%s\"", docApi.getDocName());
		        response.setHeader(headerKey, headerValue);
		        
		        OutputStream outStream = response.getOutputStream();
		         
		        byte[] buffer = new byte[4096];
		        int bytesRead = -1;
		         
		        while ((bytesRead = inStream.read(buffer)) != -1) {
		            outStream.write(buffer, 0, bytesRead);
		        }
		         
		        inStream.close();
		        outStream.close();     
		       // db = new DBUtil("dPortal");
		        comments = "Downloaded file: " + docApi.getDocName();
//			String token = CurrentCTSPreferences.getCtsUser();
//			org.json.JSONObject jObject = new org.json.JSONObject();
//			String docId = getParamS("documentId", "");
//			DBUtil db = null;
//			ResultSet rs = null;
//			String docPath = null;
//			PSDUtils PSDUtils = new PSDUtils();
//			try {
//				db = new DBUtil("dPortal");
//				String sql = "select * from csdocs where dkey='" + docId + "'";
//				rs = db.execQuery(sql);
//				while (rs.next()) {
//					docPath = rs.getString("DOCPATH");
//				}
//				System.out.println(docPath);
//			} finally {
//				DBUtil.close(db);
//				DBUtil.closeRS(rs);
//			}
//			// ESDocAPI docApi = new ESDocAPI(docId);
//			String windowUser = System.getProperty("user.home");
//			jObject.put("docPath", docPath);
//			jObject.put("windowUser", windowUser);
//			jObject.put("projectPath", System.getProperty("user.dir"));
//			jObject.put("newStr", docPath.replace("/", "\\"));
//			processJsonO(jObject);
//			clsStaticData.tra.info(
//					"*********************************************************************************************************************************************");
//			System.out.println("\n\n\n\n test");

		}
		
		public void cmd_mergeattachmenttoonepdf() throws Exception {
			token = getParamS("token", "");
			String attachmentItems = getParamS("attachmentItems", "");
			String documentId = getParamS("documentId", "");
			org.json.JSONArray attachments = new org.json.JSONArray(attachmentItems);
			org.json.JSONObject att = null;

			com.aspose.pdf.Document outputPdf = new com.aspose.pdf.Document();
			for (int i = 0; i < attachments.length(); i++) {
				att = attachments.getJSONObject(i);
				if (att.getBoolean("IsFile")) {
					ESDocAPI[] esdoc = new Attachment(att.getString("Id")).getAttachedFiles();
					InputStream file1 = new FileInputStream(esdoc[0].getFile());
					if (att.getString("Name").endsWith(".pdf")) {
						com.aspose.pdf.Document pdfDocument2 = new com.aspose.pdf.Document(file1);
						outputPdf.getPages().add(pdfDocument2.getPages());
					} else {
						com.aspose.words.Document Document1 = new com.aspose.words.Document(file1);
						ByteArrayOutputStream pdfSream = new ByteArrayOutputStream();
						Document1.save(pdfSream, 40);
						byte[] pdfbytes = pdfSream.toByteArray();
						InputStream is = new ByteArrayInputStream(pdfbytes);

						com.aspose.pdf.Document pdfDocument1 = new com.aspose.pdf.Document(is);
						outputPdf.getPages().add(pdfDocument1.getPages());
					}
				}
				callAuditTrail(documentId, "", att.getString("Name"), "", "SEND", "printdocument");
			}
			File newfile = new File("outPut.pdf");
			OutputStream foos = new FileOutputStream(newfile);
			outputPdf.save(foos);
			foos.flush();
			foos.close();
			processFile(newfile);
		}	

		
		public void cmd_updatebrancheescalationrules() throws Exception {
			StringBuffer jb = new StringBuffer();
			String line = null;
			JSONObject values = new JSONObject();
			JSONArray arr = new JSONArray();
			BufferedReader reader = params.getReqObj().getReader();
			while ((line = reader.readLine()) != null) {
				jb.append(line);
			}
			JSONObject obj = new JSONObject(jb.toString());
			Hashtable ht = new Hashtable();
			PSDManager manager = new PSDManager();
			manager.updateBranchEscalationDocument(obj.getJSONObject("form"), ht);
			comments = obj.getJSONObject("form").toString();
			arr.put(values);
			processJsonA(arr);
		}

		public void cmd_getctsuserdepartments() throws Exception {
			String userCode = getParamS("userCode",CurrentESSession.getUserCode());
			UserAPI userAPI = new UserAPI(userCode);
			token = String.valueOf(userAPI.getUser().getUserID());
			new CTSTransferEntity();
			processJsonO(new org.json.JSONObject().put("userDepartment", CTSTransferEntity.getAllRolesByUserId(token)));
		}
		
		public boolean doesoriginalrequestexist(String folderId, String transferId) throws Exception {
			this.folderId = folderId;
			this.transferId = transferId;
			DBUtil db = null;
			try {
				db = new DBUtil("CTS");
				StringBuilder sql = new StringBuilder(100);
				sql.append("SELECT COUNT(*) C FROM CTS_ORIGINAL_FOLDER_REQUEST WHERE FOLDER_ID = " + folderId);
				sql.append(" AND TRANSFER_ID = " + transferId);
				sql.append(" AND STATUS = 'PENDING_APPROVAL'");
				ResultSet rs = db.execQuery(sql.toString());
				if (rs.next()) {
					return (rs.getInt("C") == 1);
				} else {
					return false;
				}
			} catch (SQLException e) {
				throw new Exception("Failed to obtain access to CTS database due to the following error: " + e.getMessage());
			} finally {
				if (db != null) {
					db.close();
				}
			}
		}
		
		public void cmd_approveoriginalfolderrequest() throws Exception {
			String data = getParamS("data", "");
			if (StringUtils.isEmpty(data)) {
				throw new Exception("No data received.");
			}
			try {
				JSONObject obj = new JSONObject(data);
				int requestId = obj.getInt("DKEY");
				String departmentName = obj.getString("DEPARTMENT");
				String departmentId = obj.getString("departmentId");
				String isPermanent = obj.getString("isPermanent");
				String periodString = obj.getString("period");
				String reason = obj.getString("reason");
				int period = 0;
				if (periodString != null && !periodString.isEmpty()) {
					period = Integer.parseInt(periodString);
				}
				OriginalFoldersHanlder.getInstance().approveRequest(
						requestId, 
						CurrentESSession.getUserCode(), 
						departmentId, 
						departmentName, 
						"true".equals(isPermanent), 
						period, 
						reason);
				comments = "Approved request number " + requestId;
			} catch (JSONException e) {
				System.out.println("Failed to process the JSON Object: " + data + " ... due to the following error: " + e.getMessage());
			}
		}
		
		public void cmd_rejectoriginalfolderrequest() throws Exception {
			String data = getParamS("data", "");
			if (StringUtils.isEmpty(data)) {
				throw new Exception("No data received.");
			}
			JSONObject obj = new JSONObject(data);
			int requestId = obj.getInt("DKEY");
			String reason = obj.getString("reason");
			OriginalFoldersHanlder.getInstance().rejectRequest(requestId, reason);
			comments = "Rejected request number " + requestId;
		}
		
		public void cmd_closeoriginalfolderrequest() throws Exception {
			String requestId = getParamS("requestId", "");
			String nodeId = getParamS("nodeId", "");
			String names = getParamS("names", "");
			if (!StringUtils.isEmpty(requestId)) {
				OriginalFoldersHanlder.getInstance().closeRequest(requestId, nodeId, names);
			}
			comments = "Closed/Restored request number " + requestId;
		}
		
		public void cmd_originalfolderrequest() throws Exception {
			String data = getParamS("data", "");
			if (StringUtils.isEmpty(data)) {
				throw new Exception("No data received.");
			}
			try {
				JSONObject obj = new JSONObject(data);
				String periodString = obj.getString("period");
				int period = 0;
				if (periodString != null && !periodString.isEmpty()) {
					period = Integer.parseInt(periodString);
				}
				folderId = obj.getString("documentId");	
				transferId = obj.getString("transfers");
				String departmentId = obj.getString("departmentId");
				boolean isPermanent = obj.getBoolean("isPermanent");
				String reason = obj.getString("reason");
				if (!doesoriginalrequestexist(folderId, transferId)) {
					String currentUser = CurrentESSession.getUserCode();
					OriginalFolderRequest request = OriginalFoldersHanlder.getInstance().createRequest(
							folderId, 
							transferId, 
							currentUser, 
							period, 
							departmentId,
							isPermanent,
							reason);
					obj.put("created", true);
					comments = "New Original Folder Request has been created."; 
				} else {
					obj.put("created", false);
				}
			} catch (JSONException e) {
				System.out.println("Failed to process the JSON Object: " + data + " ... due to the following error: " + e.getMessage());
			}
		}
		
		public void cmd_deletestructure() throws Exception {
			String structureId = getParamS("structureId", "");
			String roleID = getParamS("roleID", "");
			DBUtil db = null;
			try {
				db = new DBUtil("CTS");

				long lRoleId = Long.parseLong(structureId);
				RoleAPI rapi = new RoleAPI(Integer.parseInt(roleID));

				FolderTransfer folderTransfer = new FolderTransfer();

				/*ObjectList<FolderTransfer> structureTransfers = folderTransfer
						.getFolderTransferListByStructure(rapi.getRole().getRoleName());*/
				Long  rId = rapi.getRole().getRoleID();
				ObjectList<FolderTransfer> structureTransfers = this.getFolderTransferListByStructure(rapi.getRole().getRoleName());
				if (structureTransfers.size() > 0) {
					org.json.JSONArray jArray = new org.json.JSONArray();
					org.json.JSONObject jObject = new org.json.JSONObject();
					jObject.put("ERROR", "Please complete the pending correspondences before deleting this structure !!");
					jArray.put(jObject);
					processJsonA(jArray);
				} else {
					org.json.JSONArray jArray = new org.json.JSONArray();
					String sql = "DELETE FROM CTS_ROLE_ORG WHERE ROLE_NAME = '" + rapi.getRole().getRoleName() + "'";
					db.executeUpdate(sql);
					sql = "DELETE FROM  CTS_SEND_RULES where REC_DEPART_ID = '"+rId+"' or SEND_DEPART_ID = '"+rId+"' ";
					db.executeUpdate(sql);
					processJsonA(jArray);
				}
			} finally {
				DBUtil.close(db);
			}
		}

		public void cmd_approveesclation() throws Exception {

			JSONObject obj = new JSONObject();

			String dkey = getParamS("dkey", "");
			String status = getParamS("status", "");
			token = getParamS("token", "");
			folderId = getParamS("folderId", "");

			EsclationApproveService esclationApproveService = new EsclationApproveService();
			String branch_id = CurrentESSession.getAttributeString("branch_id", "");
			boolean res = esclationApproveService.updateEsclationApproveStatus(Long.parseLong(dkey),
					CurrentESSession.getUserCode(), status , branch_id);

//			if (res)
//				callAuditTrail(documentId, "", token, status, "ApproveEsclation", "approveesclation");

			obj.put("res", res);
			processJsonO(obj);

		}
		
		

		/**
		 * Created by ABD ABUGHAZALEH AT 2019/08/29 cmd_exportattachmenttoonepdfandmarge
		 * This function to marge selected pdf files and save it in database .
		 */
		public void cmd_exportattachmenttoonepdfandmarge() throws Exception {
			String token = getParamS("token", "");
			String attachmentItems = getParamS("attachmentItems", "");
			folderId = getParamS("documentId", "");
			// String folderId = getParamS("folderId", "");
			// System.out.println(String.format("Folder ID : %s", folderId));
			org.json.JSONArray attachments = new org.json.JSONArray(attachmentItems);
			org.json.JSONObject att = null;

			com.aspose.pdf.Document outputPdf = new com.aspose.pdf.Document();
			for (int i = 0; i < attachments.length(); i++) {
				att = attachments.getJSONObject(i);
				if (att.getBoolean("IsFile")) {
					ESDocAPI[] esdoc = new Attachment(att.getString("Id")).getAttachedFiles();
					InputStream file1 = new FileInputStream(esdoc[0].getFile());
					if (att.getString("Name").endsWith(".pdf")) {
						com.aspose.pdf.Document pdfDocument2 = new com.aspose.pdf.Document(file1);
						outputPdf.getPages().add(pdfDocument2.getPages());
					} else {
						com.aspose.words.Document Document1 = new com.aspose.words.Document(file1);
						ByteArrayOutputStream pdfSream = new ByteArrayOutputStream();
						Document1.save(pdfSream, 40);
						byte[] pdfbytes = pdfSream.toByteArray();
						InputStream is = new ByteArrayInputStream(pdfbytes);

						com.aspose.pdf.Document pdfDocument1 = new com.aspose.pdf.Document(is);
						outputPdf.getPages().add(pdfDocument1.getPages());
					}
				}
				//callAuditTrail(folderId, "", att.getString("Name"), "", "SEND", "printdocument");
				this.deleteattachementfile(att.getString("Id"));
			}

			Folder f = new Folder(folderId);

			String fullFileName = this.generateNewAttachName(f.getStringAttribute("LABEL") + " ", "\\s+", "-", 50);
			String newfileName = fullFileName + "_" + this.generateAttachSeq(f.getStringAttribute("DKEY") + "") + ".pdf";
			newfileName = newfileName.replace(":","_");
			File newfile = new File(newfileName);
			OutputStream foos = new FileOutputStream(newfile);
			outputPdf.save(foos);

			transferId = getParamS("TransferId", "");
			String delegatedUserGctId = getParamS("delegatedUserGctId", "");
			String documentCategory = getParamS("documentCategory", "");
			ESDocParams esParams = new ESDocParams(newfile);
			// String result = Correspondence.NewCorrespondenceByTemplate(token,
			// documentCategory, transferId, null);
			Attachment attach = new Attachment();
			String attachtype = "A";
			String folderName = "2S";
			attach.addFile(token, folderName, newfileName, folderId, esParams, attachtype, Boolean.valueOf(true));
			foos.flush();
			foos.close();
			processFile(newfile);
		}

		/**
		 * Created by ABD ABUGHAZALEH 2019-09-03 this method to create new seq
		 * attachment ,
		 * @throws Exception 
		 */
		public void cmd_generateattachmentserial() throws Exception {
			String search = getParamS("search", "");
			folderId = getParamS("folderId", "");
			JSONObject jsonObject = new JSONObject();
			String attachSeq = null;
			DBUtil db = null;
			ResultSet rs = null;
			Folder f = new Folder(folderId);
			String fullFileName = this.generateNewAttachName(f.getStringAttribute("LABEL"), "\\s+", "-", 50);
			System.out.println("fullFileName : " + fullFileName);
			try {
				db = new DBUtil("CTS");
				String sql = "SELECT COUNT(*) AS NEW_SEQ FROM CTS_ATTACHMENT WHERE FOLDER_ID = " + folderId + "";
				rs = db.execQuery(sql);
				if (rs.next()) {
					int newSeq = Integer.parseInt(rs.getString("NEW_SEQ"));
					newSeq += 1;
					System.out.println("newSeq : " + newSeq);
					jsonObject.put("newSeq", newSeq);
					jsonObject.put("fullFileName", fullFileName);
				}
				processJsonO(jsonObject);
			} catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			} finally {
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
			processJsonO(jsonObject);
			// return 0;
		}

		private int generateAttachSeq(String folderId) throws IOException, JSONException {
			this.folderId = folderId;
			DBUtil db = null;
			ResultSet rs = null;
			int newSeq = 0;
			try {
				db = new DBUtil("CTS");
				String sql = "SELECT COUNT(*) AS NEW_SEQ FROM CTS_ATTACHMENT WHERE FOLDER_ID = '" + folderId + "'";
				rs = db.execQuery(sql);
				if (rs.next()) {
					newSeq = Integer.parseInt(rs.getString("NEW_SEQ"));
					newSeq += 1;
				}
				return newSeq;
			} catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			} finally {
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
			return newSeq;
			// return 0;
		}


		/**
		 * Created by ABD ABUGHAZALEH AT 2019-09-05 this method to collect the name of
		 * attachment
		 */

		private String generateNewAttachName(String fileName, String searchOn, String char1, int n) {
			String fName = null;
			String fNameInLength = null;
			try {
				fName = fileName.replaceAll(searchOn, char1);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			fNameInLength = fName.substring(0, Math.min(fileName.length(), n));
			return n == 0 ? fName : fNameInLength;
		}
		
		public void cmd_transactionassignmentto() throws Exception {	
			JSONObject jret = new JSONObject();
			String roleId = getParamS( "roleId", "" );
			String selectedUser = getParamS("selectedUser", "");
			String selectedUserCode = CoreDao.getUserByUserCode(selectedUser).getUsercode();
			String takenUser = getParamS("takenUser", "");
			CsUserObject takenUserObj = CoreDao.getUserByDkey(Long.parseLong(takenUser));
			String takenUserCode = takenUserObj.getUsercode();
			Long takenUserKey = takenUserObj.getDkey();
			folderId = getParamS("folderId", "");

			Boolean hasOtherRole = false;
	
			try {
	
				SqlTool.execute("CTS",
						"UPDATE CTS_TRANSFER " + "SET TRANSFER_TO = '" + takenUserCode + "' , TRANSFER_TO_ID = " + takenUserKey + " WHERE TRANSFER_TO = '"
								+ selectedUserCode + "' AND FOLDER_ID IN ('" + folderId.replaceAll(",", "','")
								+ "') AND TRANSFER_STATUS IN ('Inbox')");

				SqlTool.execute("CTS", "UPDATE CTS_TRANSFER " + "SET ACCEPTED_BY = '" + takenUserCode + "' , ACCEPTED_BY_ID = " + takenUserKey 
						+ " WHERE ACCEPTED_BY IS NULL AND TRANSFER_TO = '" + selectedUserCode + "' AND FOLDER_ID IN ('"
						+ folderId.replaceAll(",", "','") + "') AND TRANSFER_STATUS IN ('Inbox')");

				SqlTool.execute("CTS",
						"UPDATE CTS_TRANSFER_HISTORY " + "SET TRANSFER_TO = '" + takenUserCode + "'" + " WHERE TRANSFER_TO = '"
								+ selectedUserCode + "' AND FOLDER_ID IN ('" + folderId.replaceAll(",", "','")
								+ "') AND TRANSFER_STATUS IN ('Inbox')");

				SqlTool.execute("CTS",
						"UPDATE CTS_FOLDER_LOCK SET USER_CODE = '" + takenUserCode
								+ "'  WHERE TRANSFER_ID IN (SELECT DKEY FROM CTS_TRANSFER WHERE FOLDER_ID IN ('"
								+ folderId.replaceAll(",", "','") + "') AND TRANSFER_STATUS = 'Inbox') ");			


				jret.put("STATUS", "OK");
			}catch(Exception e){
				jret.put("STATUS", "ERROR");
				jret.put("MESSAGE", e.getMessage());
			} 
			processJsonO(jret);
		}
		
		public void cmd_getusersbyrolewithoutselecteduser() throws Exception {
			JSONObject jret = new JSONObject();
			String roleId = getParamS( "roleId", "" );
			String selectedUser = getParamS("selectedUser", "");
			JSONArray jsonArray = new JSONArray();
			DBUtil db = null;
			ResultSet rs = null;
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			try {
				db = new DBUtil("CTS");
				String strSQL = "select * from "+portalSchema+".CSUSERROLEVIEW where USERCODE != '"+selectedUser+"' and NAME = '"+roleId+"'";
				rs = db.execQuery(strSQL);	
				System.out.println("-----------------------------"+strSQL);
				jsonArray = convertResultsetToJSON(rs);
				if(rs.next()){
					jret.put("hasOtherRole", true);
				}else{
					jret.put("hasOtherRole", false);
				}
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
			jret.put("userslist", jsonArray);
			processJsonO(jret);
		}
		
		public void cmd_getallconsultants() throws Exception
		{
			DBUtil db = new DBUtil();
 			org.json.JSONArray jArray = new org.json.JSONArray();
			org.json.JSONObject jObj = new org.json.JSONObject();
			ResultSet res = null;
			try {
				String sql = " select dkey ,Usercode ,u.FIRSTNAME || ' ' || u.LASTNAME  name    from "+db.getDBShema()+".Csuser u  where  u.Is_Consultant=1" ;

				res = db.execQuery(sql);
				while (res.next()) {
					jObj = new org.json.JSONObject();
					
					jObj.put("id", res.getString("dkey"));
					jObj.put("Usercode", res.getString("Usercode"));
					jObj.put("name", res.getString("name"));

					jArray.put(jObj);
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(res);
				DBUtil.close(db);
			}
			processJsonA(jArray);
		}

		
	 
		public void cmd_generatecustomreport() throws Exception
		{
			
			String fromDate =	getParamS("fromDateGreg", "").replaceAll("'", " ");
			String toDate =	getParamS("toDateGreg", "").replaceAll("'", " ");
			
			JSONArray jar = new JSONArray();
			DBUtil db = null;
			ResultSet rs = null;
			
			MainRoleInfo mainRoleInfo  =new  MainRoleInfo();
			HttpServletResponse response = params.getRespObj();
			InputStream inputStream  = null;
			JRBeanCollectionDataSource beanColDataSource = null;
			OutputStream outputfile = null;
			
			try {
				db = new DBUtil();
			String query=	mainRoleInfo.getQuery(fromDate,toDate);
				  System.out.println(query);
		      rs = db.execQuery(query);

		      List<MainRoleInfo> list = new ArrayList<MainRoleInfo>();
				int A_LLER = 0;
				int INBOX = 0;
				int DELAGTED = 0;
				int L_CLOSED = 0;
				int NL_CLOSED = 0;
				int manjas = 0;
				while (rs.next()) {
					
					if(rs.getString("A_LLER") != null  && ! rs.getString("A_LLER").trim().equalsIgnoreCase("")  ){
						  A_LLER = Integer.parseInt(rs.getString("A_LLER"));
					}
					if(rs.getString("NL_CLOSED") != null  && ! rs.getString("NL_CLOSED").trim().equalsIgnoreCase("")  ){
						NL_CLOSED = Integer.parseInt(rs.getString("NL_CLOSED"));
					}
					if(rs.getString("L_CLOSED") != null  && ! rs.getString("L_CLOSED").trim().equalsIgnoreCase("")  ){
						L_CLOSED = Integer.parseInt(rs.getString("L_CLOSED"));
					}
					if(rs.getString("INBOX") != null  && ! rs.getString("INBOX").trim().equalsIgnoreCase("")  ){
						INBOX = Integer.parseInt(rs.getString("INBOX"));
					}
					if(rs.getString("DELAGTED") != null  && ! rs.getString("DELAGTED").trim().equalsIgnoreCase("")  ){
						DELAGTED = Integer.parseInt(rs.getString("DELAGTED"));
					}
					
					manjas = A_LLER -(NL_CLOSED+INBOX);
					INBOX=INBOX-DELAGTED;
					
					
					MainRoleInfo mainRoleInfo1  =new MainRoleInfo(rs.getString("DESCRIPTION"), rs.getString("A_LLER"), rs.getString("NL_CLOSED"),
							rs.getString("INBOX"), rs.getString("DELAGTED"), rs.getString("L_CLOSED") );
					mainRoleInfo1.setSavedTransfers(manjas+"");
					mainRoleInfo1.setWorkingTransfers(INBOX+"");
					mainRoleInfo1.setManjasTransfers("");
					list.add(mainRoleInfo1);
				}

				EnjazInfoDS ds1 = new EnjazInfoDS();
				EnjazInfoDS ds2 = new EnjazInfoDS();
				EnjazInfoDS ds3 = new EnjazInfoDS();
				EnjazInfoDS ds4 = new EnjazInfoDS();
				EnjazInfoDS ds5 = new EnjazInfoDS();
				EnjazInfoDS ds6 = new EnjazInfoDS();
				EnjazInfoDS ds7 = new EnjazInfoDS();
				EnjazInfoDS ds8 = new EnjazInfoDS();
				EnjazInfoDS ds9 = new EnjazInfoDS();
				EnjazInfoDS ds10 = new EnjazInfoDS();
				EnjazInfoDS ds11 = new EnjazInfoDS();
				EnjazInfoDS ds12 = new EnjazInfoDS();
				EnjazInfoDS ds13 = new EnjazInfoDS();
				EnjazInfoDS ds14 = new EnjazInfoDS();

				ds1.setField1("Ã˜Â¹Ã™â‚¬Ã˜Â¯Ã˜Â¯ Ã˜Â§Ã™â€žÃ™â€¦Ã˜Â¹Ã˜Â§Ã™â€¦Ã™â€žÃ˜Â§Ã˜Âª");			
				ds8.setField1("Ã˜Â¹Ã™â‚¬Ã˜Â¯Ã˜Â¯ Ã˜Â§Ã™â€žÃ™â€¦Ã˜Â¹Ã˜Â§Ã™â€¦Ã™â€žÃ˜Â§Ã˜Âª");

				ds2.setField1("Ã˜Â§Ã™â€žÃ™â€¦Ã˜Â­Ã˜Â§Ã™â€ž");
				ds9.setField1("Ã˜Â§Ã™â€žÃ™â€¦Ã˜Â­Ã˜Â§Ã™â€ž");
				
				ds3.setField1("Ã˜ÂªÃ˜Â­Ã˜Âª Ã˜Â§Ã™â€žÃ˜Â§Ã˜Â¬Ã˜Â±Ã˜Â§Ã˜Â¡");
				ds10.setField1("Ã˜ÂªÃ˜Â­Ã˜Âª Ã˜Â§Ã™â€žÃ˜Â§Ã˜Â¬Ã˜Â±Ã˜Â§Ã˜Â¡");
				
				ds4.setField1("Ã™â€¦Ã˜Â­Ã™Â�Ã™Ë†Ã˜Â¸Ã™â‚¬Ã˜Â©");
				ds11.setField1("Ã™â€¦Ã˜Â­Ã™Â�Ã™Ë†Ã˜Â¸Ã™â‚¬Ã˜Â©");
				
				ds5.setField1("Ã˜Â§Ã™â€žÃ™â€¦Ã˜ÂªÃ˜Â£Ã˜Â®Ã™â‚¬Ã™â‚¬Ã˜Â±Ã˜Â©");
				ds12.setField1("Ã˜Â§Ã™â€žÃ™â€¦Ã˜ÂªÃ˜Â£Ã˜Â®Ã™â‚¬Ã™â‚¬Ã˜Â±Ã˜Â©");
				
				ds6.setField1("Ã˜Â§Ã™â€žÃ™â€¦Ã™â€ Ã˜Â¬Ã™â‚¬Ã™â‚¬Ã˜Â²Ã˜Â©");
				ds13.setField1("Ã˜Â§Ã™â€žÃ™â€¦Ã™â€ Ã˜Â¬Ã™â‚¬Ã™â‚¬Ã˜Â²Ã˜Â©");
				
				ds7.setField1("");
				ds14.setField1("");
				
				for (int i = 0; i < list.size(); i++) {

					if (i == 0) {
						ds1.setField2(list.get(i).getName());
						ds1.setField13(list.get(i).getName());
						ds2.setField2(list.get(i).getTotalTransfers());
						ds3.setField2(list.get(i).getWorkingTransfers());
						ds4.setField2(list.get(i).getCompletedTransfers());
						ds5.setField2(list.get(i).getDelayTranfsers());
						ds6.setField2(list.get(i).getSavedTransfers());
						ds7.setField2(list.get(i).getManjasTransfers());
					} else if (i == 1) {
						ds1.setField3(list.get(i).getName());
						ds1.setField14(list.get(i).getName());
						ds2.setField3(list.get(i).getTotalTransfers());
						ds3.setField3(list.get(i).getWorkingTransfers());
						ds4.setField3(list.get(i).getCompletedTransfers());
						ds5.setField3(list.get(i).getDelayTranfsers());
						ds6.setField3(list.get(i).getSavedTransfers());
						ds7.setField3(list.get(i).getManjasTransfers());
					} else if (i == 2) {
						ds1.setField4(list.get(i).getName());
						ds1.setField15(list.get(i).getName());
						ds2.setField4(list.get(i).getTotalTransfers());
						ds3.setField4(list.get(i).getWorkingTransfers());
						ds4.setField4(list.get(i).getCompletedTransfers());
						ds5.setField4(list.get(i).getDelayTranfsers());
						ds6.setField4(list.get(i).getSavedTransfers());
						ds7.setField4(list.get(i).getManjasTransfers());

					} else if (i == 3) {
						ds1.setField5(list.get(i).getName());
						ds1.setField16(list.get(i).getName());
						ds2.setField5(list.get(i).getTotalTransfers());
						ds3.setField5(list.get(i).getWorkingTransfers());
						ds4.setField5(list.get(i).getCompletedTransfers());
						ds5.setField5(list.get(i).getDelayTranfsers());
						ds6.setField5(list.get(i).getSavedTransfers());
						ds7.setField5(list.get(i).getManjasTransfers());

					} else if (i == 4) {
						ds1.setField6(list.get(i).getName());
						ds1.setField17(list.get(i).getName());
						ds2.setField6(list.get(i).getTotalTransfers());
						ds3.setField6(list.get(i).getWorkingTransfers());
						ds4.setField6(list.get(i).getCompletedTransfers());
						ds5.setField6(list.get(i).getDelayTranfsers());
						ds6.setField6(list.get(i).getSavedTransfers());
						ds7.setField6(list.get(i).getManjasTransfers());

					} else if (i == 5) {
						ds1.setField7(list.get(i).getName());
						ds1.setField18(list.get(i).getName());
						ds2.setField7(list.get(i).getTotalTransfers());
						ds3.setField7(list.get(i).getWorkingTransfers());
						ds4.setField7(list.get(i).getCompletedTransfers());
						ds5.setField7(list.get(i).getDelayTranfsers());
						ds6.setField7(list.get(i).getSavedTransfers());
						ds7.setField7(list.get(i).getManjasTransfers());

					} else if (i == 6) {
						ds1.setField8(list.get(i).getName());
						ds1.setField19(list.get(i).getName());
						ds2.setField8(list.get(i).getTotalTransfers());
						ds3.setField8(list.get(i).getWorkingTransfers());
						ds4.setField8(list.get(i).getCompletedTransfers());
						ds5.setField8(list.get(i).getDelayTranfsers());
						ds6.setField8(list.get(i).getSavedTransfers());
						ds7.setField8(list.get(i).getManjasTransfers());

					} else if (i == 7) {
						ds1.setField9(list.get(i).getName());
						ds1.setField20(list.get(i).getName());
						ds2.setField9(list.get(i).getTotalTransfers());
						ds3.setField9(list.get(i).getWorkingTransfers());
						ds4.setField9(list.get(i).getCompletedTransfers());
						ds5.setField9(list.get(i).getDelayTranfsers());
						ds6.setField9(list.get(i).getSavedTransfers());
						ds7.setField9(list.get(i).getManjasTransfers());

					} else if (i == 8) {
						ds1.setField10(list.get(i).getName());
						ds1.setField21(list.get(i).getName());
						ds2.setField10(list.get(i).getTotalTransfers());
						ds3.setField10(list.get(i).getWorkingTransfers());
						ds4.setField10(list.get(i).getCompletedTransfers());
						ds5.setField10(list.get(i).getDelayTranfsers());
						ds6.setField10(list.get(i).getSavedTransfers());
						ds7.setField10(list.get(i).getManjasTransfers());

					} else if (i == 9) {
						ds1.setField11(list.get(i).getName());
						ds1.setField22(list.get(i).getName());
						ds2.setField11(list.get(i).getTotalTransfers());
						ds3.setField11(list.get(i).getWorkingTransfers());
						ds4.setField11(list.get(i).getCompletedTransfers());
						ds5.setField11(list.get(i).getDelayTranfsers());
						ds6.setField11(list.get(i).getSavedTransfers());
						ds7.setField11(list.get(i).getManjasTransfers());

					} else if (i == 10) {
						ds1.setField12(list.get(i).getName());
						ds1.setField23(list.get(i).getName());
						ds2.setField12(list.get(i).getTotalTransfers());
						ds3.setField12(list.get(i).getWorkingTransfers());
						ds4.setField12(list.get(i).getCompletedTransfers());
						ds5.setField12(list.get(i).getDelayTranfsers());
						ds6.setField12(list.get(i).getSavedTransfers());
						ds7.setField12(list.get(i).getManjasTransfers());

					} else if (i == 11) {
						ds8.setField2(list.get(i).getName());
						ds8.setField13(list.get(i).getName());
						ds9.setField2(list.get(i).getTotalTransfers());
						ds10.setField2(list.get(i).getWorkingTransfers());
						ds11.setField2(list.get(i).getCompletedTransfers());
						ds12.setField2(list.get(i).getDelayTranfsers());
						ds13.setField2(list.get(i).getSavedTransfers());
						ds14.setField2(list.get(i).getManjasTransfers());

					} else if (i == 12) {
						ds8.setField3(list.get(i).getName());
						ds8.setField14(list.get(i).getName());
						ds9.setField3(list.get(i).getTotalTransfers());
						ds10.setField3(list.get(i).getWorkingTransfers());
						ds11.setField3(list.get(i).getCompletedTransfers());
						ds12.setField3(list.get(i).getDelayTranfsers());
						ds13.setField3(list.get(i).getSavedTransfers());
						ds14.setField3(list.get(i).getManjasTransfers());

					} else if (i == 13) {
						ds8.setField4(list.get(i).getName());
						ds8.setField15(list.get(i).getName());
						ds9.setField4(list.get(i).getTotalTransfers());
						ds10.setField4(list.get(i).getWorkingTransfers());
						ds11.setField4(list.get(i).getCompletedTransfers());
						ds12.setField4(list.get(i).getDelayTranfsers());
						ds13.setField4(list.get(i).getSavedTransfers());
						ds14.setField4(list.get(i).getManjasTransfers());

					} else if (i == 14) {
						ds8.setField5(list.get(i).getName());
						ds8.setField16(list.get(i).getName());
						ds9.setField5(list.get(i).getTotalTransfers());
						ds10.setField5(list.get(i).getWorkingTransfers());
						ds11.setField5(list.get(i).getCompletedTransfers());
						ds12.setField5(list.get(i).getDelayTranfsers());
						ds13.setField5(list.get(i).getSavedTransfers());
						ds14.setField5(list.get(i).getManjasTransfers());

					} else if (i == 15) {
						ds8.setField6(list.get(i).getName());
						ds8.setField17(list.get(i).getName());
						ds9.setField6(list.get(i).getTotalTransfers());
						ds10.setField6(list.get(i).getWorkingTransfers());
						ds11.setField6(list.get(i).getCompletedTransfers());
						ds12.setField6(list.get(i).getDelayTranfsers());
						ds13.setField6(list.get(i).getSavedTransfers());
						ds14.setField6(list.get(i).getManjasTransfers());

					} else if (i == 16) {
						ds8.setField7(list.get(i).getName());
						ds8.setField18(list.get(i).getName());
						ds9.setField7(list.get(i).getTotalTransfers());
						ds10.setField7(list.get(i).getWorkingTransfers());
						ds11.setField7(list.get(i).getCompletedTransfers());
						ds12.setField7(list.get(i).getDelayTranfsers());
						ds13.setField7(list.get(i).getSavedTransfers());
						ds14.setField7(list.get(i).getManjasTransfers());

					} else if (i == 17) {
						ds8.setField8(list.get(i).getName());
						ds8.setField19(list.get(i).getName());
						ds9.setField8(list.get(i).getTotalTransfers());
						ds10.setField8(list.get(i).getWorkingTransfers());
						ds11.setField8(list.get(i).getCompletedTransfers());
						ds12.setField8(list.get(i).getDelayTranfsers());
						ds13.setField8(list.get(i).getSavedTransfers());
						ds14.setField8(list.get(i).getManjasTransfers());

					} else if (i == 18) {
						ds8.setField9(list.get(i).getName());
						ds8.setField20(list.get(i).getName());
						ds9.setField9(list.get(i).getTotalTransfers());
						ds10.setField9(list.get(i).getWorkingTransfers());
						ds11.setField9(list.get(i).getCompletedTransfers());
						ds12.setField9(list.get(i).getDelayTranfsers());
						ds13.setField9(list.get(i).getSavedTransfers());
						ds14.setField9(list.get(i).getManjasTransfers());

					} else if (i == 19) {
						ds8.setField10(list.get(i).getName());
						ds8.setField21(list.get(i).getName());
						ds9.setField10(list.get(i).getTotalTransfers());
						ds10.setField10(list.get(i).getWorkingTransfers());
						ds11.setField10(list.get(i).getCompletedTransfers());
						ds12.setField10(list.get(i).getDelayTranfsers());
						ds13.setField10(list.get(i).getSavedTransfers());
						ds14.setField10(list.get(i).getManjasTransfers());

					} else if (i == 20) {
						ds8.setField11(list.get(i).getName());
						ds8.setField22(list.get(i).getName());
						ds9.setField11(list.get(i).getTotalTransfers());
						ds10.setField11(list.get(i).getWorkingTransfers());
						ds11.setField11(list.get(i).getCompletedTransfers());
						ds12.setField11(list.get(i).getDelayTranfsers());
						ds13.setField11(list.get(i).getSavedTransfers());
						ds14.setField11(list.get(i).getManjasTransfers());

					} else if (i == 21) {
						ds8.setField12(list.get(i).getName());
						ds8.setField23(list.get(i).getName());
						ds9.setField12(list.get(i).getTotalTransfers());
						ds10.setField12(list.get(i).getWorkingTransfers());
						ds11.setField12(list.get(i).getCompletedTransfers());
						ds12.setField12(list.get(i).getDelayTranfsers());
						ds13.setField12(list.get(i).getSavedTransfers());
						ds14.setField12(list.get(i).getManjasTransfers());

					}

				}

				List<EnjazInfoDS> dataSource = new ArrayList<EnjazInfoDS>();
				dataSource.add(ds1);
				dataSource.add(ds2);
				dataSource.add(ds3);
				dataSource.add(ds4);
				dataSource.add(ds5);
				dataSource.add(ds6);
				dataSource.add(ds7);
				dataSource.add(ds8);
				dataSource.add(ds9);
				dataSource.add(ds10);
				dataSource.add(ds11);
				dataSource.add(ds12);
				dataSource.add(ds13);
				dataSource.add(ds14);
				
				ESDocAPI api = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/3007817");
				
				 inputStream = new FileInputStream(api.getFile().getAbsoluteFile());
				 beanColDataSource = new JRBeanCollectionDataSource((Collection<?>) dataSource);
				String fileName = "EnajzReport";
				ByteArrayOutputStream output = new ByteArrayOutputStream();
				TmpFile tmpfile = TmpFile.createNew("temp.pdf", "temp.pdf", true);
				 outputfile = new FileOutputStream(tmpfile.getFileObject());
				Map parameters = new HashMap();
				JasperDesign jasperDesign = JRXmlLoader.load(inputStream);
				JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);
				JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, beanColDataSource);
				JasperExportManager.exportReportToPdfFile(jasperPrint,tmpfile.getFileObject().getAbsolutePath());

				FileInputStream inStream = new FileInputStream(tmpfile.getFileObject());
				String mimeType = "application/octet-stream";
				response.setContentType(mimeType);
				response.setContentLength((int) tmpfile.getFileObject().length());
				String headerKey = "Content-Disposition";
				String headerValue = String.format("attachment; filename=\"%s\"", tmpfile.getFileObject().getName());
				response.setHeader(headerKey, headerValue);

				OutputStream outStream = response.getOutputStream();

				byte[] buffer = new byte[4096];
				int bytesRead = -1;

				while ((bytesRead = inStream.read(buffer)) != -1) {
					outStream.write(buffer, 0, bytesRead);
				}

				inStream.close();
				outStream.close();
				
			} finally {
				outputfile.close();
				inputStream.close();
				DBUtil.close(db);
				DBUtil.closeRS(rs);

			}
		}
			
			public void cmd_generatedailyelectronictransfersreport() throws Exception
			{
				
				String fromDate =	getParamS("fromDateGreg", "").replaceAll("'", " ").trim();
				String toDate =	getParamS("toDateGreg", "").replaceAll("'", " ").trim();
				String fromDept = getParamS("fromDept", "").replaceAll("'", " ").trim();
				String toDept = null;
				
				if (getParamS("toDept", "") != null)
					toDept = getParamS("toDept", "").replaceAll("'", " ").trim();
				
				// add fromdept & todept
				
				JSONArray jar = new JSONArray();
				DBUtil db = null;
				ResultSet rs = null;
				

				HttpServletResponse response = params.getRespObj();
				InputStream inputStream  = null;
				JRBeanCollectionDataSource beanColDataSource = null;
				OutputStream outputfile = null;
				
				try {
					db = new DBUtil("CTS");

					String n = " SELECT E.IS_ELECTRONIC IS_ELECTRONIC  , E.ACCEPTED ACCEPTED , COUNT(E.DKEY) TOTAL FROM (SELECT DKEY , NVL(IS_ELECTRONIC , 'false') IS_ELECTRONIC , DECODE(ACCEPTED , 1 , 'true' , 0 , 'false' , 'false') ACCEPTED  "
							+ " ,TRANSFER_FROM_DEPT , TRANSFER_TO_DEPT , TRANSFER_DATE  FROM CTS_TRANSFER ) E WHERE TO_CHAR(E.TRANSFER_DATE ,  'dd/MM/yyyy') >= '" + fromDate + "' "
							+ "AND  TO_CHAR(E.TRANSFER_DATE ,  'dd/MM/yyyy') <= '" + toDate + "' AND E.TRANSFER_FROM_DEPT = '" + fromDept + "' " ;
					
					if(toDept != null){
						n += " AND E.TRANSFER_TO_DEPT = '" + toDept + "' ";
					}
					
					n += " GROUP BY E.IS_ELECTRONIC , E.ACCEPTED  ORDER BY E.IS_ELECTRONIC , E.ACCEPTED ";

					rs = db.execQuery(n);
//					List<EnjazInfoDS> dataSource = new ArrayList<EnjazInfoDS>();
//					List<DailyElectronicTransfersDS> list = new ArrayList<DailyElectronicTransfersDS>();
					List<DailyElectronicTransfersDS> list = new ArrayList<DailyElectronicTransfersDS>();
					
					DailyElectronicTransfersDS ds = new DailyElectronicTransfersDS();
					ds.setFromDate(fromDate);
					ds.setToDate(toDate);
					if(fromDept != null){
						RoleAPI roleAPI = new RoleAPI(fromDept);
						ds.setFromDeptName(roleAPI.getRole().getRoleDescr());				
					}
					
					if(toDept != null){
						RoleAPI roleAPI = new RoleAPI(toDept);
						ds.setToDeptName(roleAPI.getRole().getRoleDescr());				
					}
					
					long totalElectronic = 0;
					long totalPeper = 0;

					while (rs.next()) {
						if (rs.getString("IS_ELECTRONIC").equalsIgnoreCase("true")) {
							if (rs.getString("ACCEPTED").equalsIgnoreCase("true")) {
								ds.setElectronicAccepted(rs.getString("TOTAL"));
							} else {
								ds.setElectronicNotAccepted(rs.getString("TOTAL"));
							}					
							
							totalElectronic += rs.getLong("TOTAL");
							
						} else {
							if (rs.getString("ACCEPTED").equalsIgnoreCase("true")) {
								ds.setPaperAccepted(rs.getString("TOTAL"));

							} else {
								ds.setPaperNotAccepted(rs.getString("TOTAL"));
							}
							
							totalPeper += rs.getLong("TOTAL");
						}
					}

					ds.setTotalElectronic(String.valueOf(totalElectronic));
					ds.setTotalpaper(String.valueOf(totalPeper));
					
					list.add(ds);
					
					ESDocAPI api = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/3065751"); // please edit this for new jasper name
		 			
		 			 inputStream = new FileInputStream(api.getFile().getAbsoluteFile());
//		 			beanColDataSource = new JRBeanCollectionDataSource((Collection<?>) dataSource);
		 			 beanColDataSource = new JRBeanCollectionDataSource((Collection<?>) list);
		 	    	String fileName = "DailyElectronicTransfers";
		 			ByteArrayOutputStream output = new ByteArrayOutputStream();
		     		TmpFile tmpfile = TmpFile.createNew("temp.pdf", "temp.pdf", true);
		  			 outputfile = new FileOutputStream(tmpfile.getFileObject());
		  			Map parameters = new HashMap();
		  			JasperDesign jasperDesign = JRXmlLoader.load(inputStream);
		  			JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);
		  			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, beanColDataSource);
		  			JasperExportManager.exportReportToPdfFile(jasperPrint,tmpfile.getFileObject().getAbsolutePath());
		 
		 			FileInputStream inStream = new FileInputStream(tmpfile.getFileObject());
		 			String mimeType = "application/octet-stream";
		 			response.setContentType(mimeType);
		 			response.setContentLength((int) tmpfile.getFileObject().length());
		 			String headerKey = "Content-Disposition";
		 			String headerValue = String.format("attachment; filename=\"%s\"", tmpfile.getFileObject().getName());
		 		response.setHeader(headerKey, headerValue);
		 
		 			OutputStream outStream = response.getOutputStream();
		 
		 			byte[] buffer = new byte[4096];
		 			int bytesRead = -1;
		 
		 			while ((bytesRead = inStream.read(buffer)) != -1) {
		 				outStream.write(buffer, 0, bytesRead);
		 			}
		 
		 			inStream.close();
		 			outStream.close();
		 			outputfile.close();
					
				} finally {
					
					inputStream.close();
					DBUtil.close(db);
					DBUtil.closeRS(rs);

				}
			}	
			
			
			/**
			 * new Function change electronic treatement to paper teatment
			 * 
			 * @throws Exception
			 * 
			 * 
			 */
			public void cmd_convert2papertreatment() throws Exception {
//				System.out.println(" ***********   cmd_convert2PaperTreatment **********");
				transferId = getParamS("transferId", "");
				JSONObject m=new JSONObject();
				try {
//							this.params.setParam("is_electronic", "true");
//							this.params.setParam("tran_id", 654566);
					
					String strSql = "UPDATE cts_transfer   SET IS_ELECTRONIC = 'false' " + "where dkey ="
							+ transferId;

					SqlTool.execute("CTS", strSql);
					System.out.println("convert electronic treatement to paper __  executed successfully");
					
					m.put("rs", "success");
					processJsonO(m);
				}catch (Exception e) {
					System.out.println(e.getCause());
					m.put("rs", "failed");
				} finally {
//					System.out.println("cmd_convert2papertreatment method extecuted done");
				}
			}
			
			public void cmd_getallagencyes() throws Exception
			{
				String filter  = getParamS("search", "");
				JSONArray jar  = new JSONArray();
				DBUtil dbUtil = null;
				ResultSet rs = null;
				CTSCService ctscService = null;

				try
				{
					
					ctscService = (CTSCService) clsStaticData.getService("ctsc");
					String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
					String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
 					
					dbUtil = new DBUtil();
  					String sql  = "select distinct r.name, r.description from "+schemaportal+".Csrole r join "+schemaportal+".Csrole r2 on"
  							+ " r.name = r2.agency_code where r.agency_code = r.name and r.dkey <> r2.dkey  and ( r.description   like '%"+filter+"%'   or  r.name  like '%"+filter+"%')";
  					
					rs = dbUtil.execQuery(sql);
					while(rs.next())
					{
						JSONObject obj = new JSONObject();
						String id  = rs.getString("name");
						String name = rs.getString("description");
						obj.put("id", id);
						obj.put("name", name);
 						jar.put(obj);
					}
				}
				finally
				{
					DBUtil.close(dbUtil);
					DBUtil.closeRS(rs);
				}
				 processJsonA(jar);
			}
			
			public void cmd_getalldepartmentsinagencyes() throws Exception
			{
				String filter  = getParamS("search", "");
				String  DepartmentID =getParamS("ctsDepartmentID", "") ;   				

				JSONArray jar  = new JSONArray();
				DBUtil dbUtil3 = null;
				ResultSet rs = null;
				CTSCService ctscService = null;

				try
				{
					
					ctscService = (CTSCService) clsStaticData.getService("ctsc");
					String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
					String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
 					
 					dbUtil3 = new DBUtil();
                	String sql  = "select distinct r.name, r.description  from "+schema+".CTS_ROLE_ORG o join "+schemaportal+".Csrole r on r.name = o.role_name      start with o.role_name = '"+DepartmentID+"' connect by prior o.role_name = o.parent_role and r.AGENCY_CODE is  not  null ";

					rs = dbUtil3.execQuery(sql);
					while(rs.next())
					{
						JSONObject obj = new JSONObject();
						String id  = rs.getString("name");
						String name = rs.getString("description");
						obj.put("id", id);
						obj.put("name", name);
 						jar.put(obj);
					}
				}
				finally
				{
					DBUtil.close(dbUtil3);
					DBUtil.closeRS(rs);
				}
				 processJsonA(jar);
			}
			
			
			public void cmd_addnewexternalorganization() throws Exception {
				StringBuffer jb = new StringBuffer();
				String line = null;
				JSONObject values = new JSONObject();
				JSONArray arr = new JSONArray();
				BufferedReader reader = params.getReqObj().getReader();
				while ((line = reader.readLine()) != null) {
					jb.append(line);
				}
				JSONObject obj = new JSONObject(jb.toString());
				JSONObject formObj = obj.getJSONObject("form");

				String ORG_NAME = formObj.getString("ORG_NAME");
				String ORG_ADR = formObj.getString("ORG_ADR");
				String ORG_EMAIL = formObj.getString("ORG_EMAIL");
				String ORG_TEL = formObj.getString("ORG_TEL");
				String ORG_NAME_AR = formObj.getString("ORG_NAME_AR");
		//
//				if(checkrepeatedorgname(ORG_NAME) > 0) {
//					Throwable ii = new Throwable("xxxxx");
//					 ii.getCause();
//				}
				
				StringBuilder sb = new StringBuilder();
				int inserted = 0;
				DBUtil db = null;

				Record rec = new Record("CTS", "CTS_EXT_ORGANIZATION");
				Hashtable ht = new Hashtable<>();
				ht.put("ORG_NAME", ORG_NAME);
				ht.put("ORG_ADR", ORG_ADR);
				ht.put("ORG_EMAIL", ORG_EMAIL);
				ht.put("ORG_TEL", ORG_TEL);
				ht.put("ORG_NAME_AR", ORG_NAME_AR);

				rec.addRecord(ht, new UpdateLinksAndFT());
				inserted = rec.execute(new UpdateLinksAndFT());

				// try {
				// db = new DBUtil("CTS");
				//
				// sb.append("INSERT INTO ioms_momra.CTS_EXT_ORGANIZATION (dkey,
				// ORG_NAME, ORG_ADR_ORG_EMAIL,ORG_TEL,ORG_NAME_AR) "
				// + "VALUES " + " (EXTORGANIZATION_DKEY_SEQ.nextval , " + ORG_NAME + "
				// , " + ORG_ADR + " , "
				// + ORG_EMAIL + " , " + ORG_TEL + ", " + ORG_NAME_AR + " )");
				//
				// inserted = db.executeUpdate(sb.toString());
				//
				// } catch (Exception e) {
				// e.printStackTrace();
				// } finally {
				// DBUtil.close(db);
				// }
				comments = "New Organization data: " + ht.toString();

				if (inserted >= 1) {
					processString("true");
				} else {
					processString("false");
				}
			}
		

			
			private void callAuditTrail(String methodName) 
			{
				List<String> excludeList = new ArrayList<>();
				
				excludeList.add("cmd_createdocumentwithoutfile");
				excludeList.add("cmd_deletelinkedmail");
				excludeList.add("cmd_addlinkedmail");
				excludeList.add("cmd_multitransferswithstringdocsent");
				excludeList.add("cmd_multitransferswithstringdocumentids");
				excludeList.add("cmd_multitransferswithstringdocsentonbehalf");
				excludeList.add("cmd_exportattachmenttoonepdfandmarge");
				excludeList.add("cmd_mergeattachmenttoonepdf");
				excludeList.add("cmd_replytostructure");
				excludeList.add("cmd_exportattachmenttoonepdf");
				excludeList.add("cmd_getstructurecontacts");
				excludeList.add("cmd_addfollowup");
				excludeList.add("cmd_getfollowup");
				excludeList.add("cmd_uploadformtrail");
				excludeList.add("cmd_dismisscopy");
				excludeList.add("cmd_dismisssent");
				excludeList.add("cmd_attachtemplate");
				excludeList.add("cmd_getoriginalmail");
				excludeList.add("cmd_menuitemslist");
				excludeList.add("loadmyprofile");
				excludeList.add("loadmyprofile");
				excludeList.add("cmd_linkedmailslist");
				excludeList.add("cmd_addconsultant");
				excludeList.add("cmd_gettempurl");
				excludeList.add("cmd_classificationlist");
				excludeList.add("cmd_getsearchrulestreenode");
				excludeList.add("loaddocumentmainpage");
				excludeList.add("cmd_getcorrespondencestate");
				excludeList.add("cmd_showreport");
				excludeList.add("cmd_isdocumentinsideministeroffice");
				excludeList.add("cmd_addressbookinternalstructureswithagencies");
				excludeList.add("cmd_viewactions");
				excludeList.add("cmd_fillhiddenvalues");
				excludeList.add("cmd_getemail");
				excludeList.add("cmd_getnote");
				excludeList.add("cmd_addnote");
				excludeList.add("cmd_getbrancheslist");
				excludeList.add("cmd_getorgagnizationtreenode");
				excludeList.add("cmd_transactionassignmentto");
				excludeList.add("cmd_savedqueries");
				excludeList.add("cmd_usernodes");
				excludeList.add("cmd_filingplanlist");
				excludeList.add("cmd_getnotificationshare");
				excludeList.add("cmd_getremainingcombos");
				excludeList.add("cmd_getallusers");
				excludeList.add("cmd_getnotes");
				excludeList.add("cmd_getdepartmentuserstree");
				excludeList.add("cmd_gettasks");
				excludeList.add("cmd_getctsdepartments");
				excludeList.add("cmd_getpurposes");
				excludeList.add("cmd_templatesnew");
				excludeList.add("cmd_getextracorrespondencedata");
				excludeList.add("cmd_privacylist");
				excludeList.add("cmd_getuserinfobyid");
				excludeList.add("cmd_getinstructionsbyuserid");
				excludeList.add("cmd_consultantbyid");
				excludeList.add("cmd_addfilingplan");
				excludeList.add("dismisscopy");
				excludeList.add("cmd_getcorrespondencebystructure");
				excludeList.add("cmd_getdocumentbyid");
				excludeList.add("cmd_getincidents");
				excludeList.add("cmd_getsingleorgagnizationtreenode");
				excludeList.add("cmd_getlinkcombodata");
				excludeList.add("cmd_templates");
				excludeList.add("cmd_getorgagnizationtreenodemanager");
				excludeList.add("cmd_getdocumentfiles");
				excludeList.add("loadmultipletransfers");
				excludeList.add("cmd_createorupdateuser");
				excludeList.add("cmd_getusersbyrolewithoutselecteduser");
				excludeList.add("cmd_createincident");
				excludeList.add("cmd_changelanguage");
				excludeList.add("cmd_getbranchdepts");
				excludeList.add("cmd_addnewrole");
				excludeList.add("cmd_setfollowupduedate");
				//excludeList.add("cmd_checkdocumentuserpermission");
				excludeList.add("cmd_addressbookallinternalstructuresandcontacts");
				excludeList.add("cmd_externalorganizations");
				excludeList.add("cmd_checkdocumentexisting");
				excludeList.add("cmd_linkeddocumentns");
				excludeList.add("linkedmailsearchwithpaging");
				excludeList.add("addlinkedmail");
				excludeList.add("cmd_convert2papertreatment");
				excludeList.add("cmd_loaddata");
				excludeList.add("cmd_getpriorties");
				excludeList.add("cmd_getsendingrulestreenode");
				excludeList.add("cmd_openlaserficheattachment");
				excludeList.add("cmd_gettypes");
				excludeList.add("cmd_deleteroleuser");
				excludeList.add("cmd_getorders");
				excludeList.add("cmd_ishijriselectedforuser");
				if (excludeList.contains(methodName)) {
					return;
				} 
				
				try {
					callAuditTrail(folderId, transferId, token, comments, "", methodName);
				} catch (Exception e) {
					System.out.println("Failed to add audit log for command '" + methodName + "' due to the following error: " + e.getMessage());
				}
				
						
			
				
//				if (
//						//"cmd_createdocumentwithoutfile".equals(methodName) || // logging in loop
//						//"cmd_deletelinkedmail".equals(methodName) || // logging in loop
//						//"cmd_addlinkedmail".equals(methodName) || // logging in loop
//						//"cmd_multitransferswithstringdocsent".equals(methodName) || // logging in loop
//						//"cmd_multitransferswithstringdocumentids".equals(methodName) || // logging in loop
//						//"cmd_multitransferswithstringdocsentonbehalf".equals(methodName) || // logging in loop
//						//"cmd_exportattachmenttoonepdfandmarge".equals(methodName) ||					
//						//"cmd_mergeattachmenttoonepdf".equals(methodName) || // logging in loop
//						//"cmd_replytostructure".equals(methodName) ||  // CTSUtilities.auditTrail
//						// CTSConnectorActions methods start from here
//						//"cmd_exportattachmenttoonepdf".equals(methodName) || // logging in loop
//						//"cmd_getstructurecontacts".equals(methodName) || // conditional logging
//						//"cmd_addfollowup".equals(methodName) || // logging in loop
//						//"cmd_getfollowup".equals(methodName) ||
//						//"cmd_uploadformtrail".equals(methodName) ||
//						//"cmd_dismisscopy".equals(methodName) || 
//						//"cmd_dismisssent".equals(methodName) ||
//						//"cmd_attachtemplate".equals(methodName)
//						
//					) {
//					return;
//				}

				
			}
			
			public void cmd_getincidents() throws Exception
			{
				JSONArray jsonArray 	= new JSONArray();
				String branchName = getParamS("branchName", "");
				String requesterName = getParamS("requesterName", "");
//				String userId = "integrationCTS";
				String selectedValue = getParamS("selectedValue", "");
				DaemManager daemManager = new DaemManager();
//				jsonArray = daemManager.getIncidents(userId,selectedValue);
				jsonArray = daemManager.getIncidents(requesterName,selectedValue);
				processJsonA(jsonArray);
			}
			
			public void cmd_createincident() throws Exception
			{
				JSONObject jsonObject 	= new JSONObject();
				String incidentDescription = getParamS("incidentDescription", "");
				String branchName = getParamS("branchName", "");
				String requesterName = getParamS("requesterName", "");
				String mobileNo = getParamS("mobileNo", "");
				String filePath = getParamS("filePath", "");
//				String fileUploadInput = getParamS("fileUploadInput", "");
				String urgency = getParamS("urgency", "");
				String category = getParamS("category", "");
				
				String filename = "";
				String encodeImg = "";
//				File file = null;
//				try {
//					file = new File(ESServlet.getUploadedFilePath(this.params, ""));
//				} catch (Exception e) {
//					System.out.println("Error "+e.getMessage());
//					// TODO: handle exception
//					e.printStackTrace();
	//
//				}
//				
//				filename = file.getName();
//				String contentName = filename.split("\\.")[0];
//				String contentType = filename.split("\\.")[1];
//				String encodeImg = this.encodeToString(file, contentType);
//				
//				System.out.println("encodeImg ================> "+encodeImg);
//				System.out.println("contentName ================> "+contentName);
//				System.out.println("contentType ================> "+contentType);
				
				DaemManager daemManager = new DaemManager();
				jsonObject = daemManager.createIncident(incidentDescription,branchName,requesterName,mobileNo,encodeImg,urgency,category);
				processString(jsonObject.getString("STATUS"));
			}
			
			public void cmd_getbrancheslist() throws Exception{
				JSONArray branchesList = new CTSBranch().getBranchList();
				processJsonA(branchesList);
			}
			public void cmd_createorupdateuser() throws Exception {
				String user = getParamS("user", "");
				org.json.JSONObject jsonObject = new org.json.JSONObject(user);
				org.json.JSONArray jsonArray = jsonObject.getJSONArray("user");
				org.json.JSONObject userObject = jsonArray.getJSONObject(0);

		String FirstName = (String) userObject.get("FirstName");
		String LastName = " ";//(String) userObject.get("LastName");
//				String FirstNameAr = (String) userObject.get("FirstNameAr");
//				String LastNameAr = (String) userObject.get("LastNameAr");
		String UserCode = (String) userObject.get("UserCode");
		String Email = (String) userObject.get("Email");
		String Phone = (String) userObject.get("Phone");
		String ContactPrivacyLevel = (String) userObject.get("ContactPrivacyLevel");
		String Language = (String) userObject.get("Language");
		String OtherStructureSearch = String.valueOf(userObject.get("OtherStructureSearch"));
		String ShowHijriCalendar = String.valueOf(userObject.get("ShowHijriCalendar"));
		String ShowGregorianCalendar = String.valueOf(userObject.get("ShowGregorianCalendar"));
		String StructureReceiver = String.valueOf(userObject.get("StructureReceiver"));
		String StructureSender = String.valueOf(userObject.get("StructureSender"));
		String DesignatedPerson = String.valueOf(userObject.get("DesignatedPerson"));
		String Password = userObject.has("Password") ? (String) userObject.get("Password") : "";
		String userId = (String) userObject.get("CntId");
		String deptId = (String) userObject.get("deptId");
		String branchId = (String) userObject.get("branchId");

		String inboxType = (String) userObject.get("InboxType");
		DBUtil db = null;
		try {
			db = new DBUtil("dPortal");
			org.json.JSONArray jArray = new org.json.JSONArray();
			String sql = "";
			if ((userId == null) || ("".equals(userId))) {
				String trans = null;

				Password storepsw = new Password(Password, trans);
				try {
					storepsw.convert(PassConfig.getPassTransforms("CSUSER"));
				} catch (Exception e) {
					clsStaticData.tra.info("NormalizePasswordFieldsToStore : " + e.getMessage());
				}
				Password = storepsw.toString();
				trans = storepsw.getPassTransforms().toString();

				sql = "INSERT INTO CSUSER (USERCODE,PASSWORD,LASTNAME,FIRSTNAME,ROLE,MOBILE,EMAIL,LANGUAGE,FIRSTMENU,STYLESHEET,DCHARSET,APPNAME,USRSTATUS,PASSTRANS,HOMEPAGE,LASTNAME_AR,FIRSTNAME_AR,SHOWHIJRI,ONE_INBOX,BRANCH_ID) values ('"
						+

						UserCode + "'," + "'" + Password + "'," + "'" + LastName + "'," + "'" + FirstName + "'," + "'"
						+ deptId + "'," + "'" + Phone + "'," + "'" + Email + "'," + "'" + Language + "'," + "'CTS',"
						+ "'default.css'," + "'utf-8'," + "'CTS'," + "'VALID'," + "'" + trans + "'," + "'home'," + "'"
						+ LastName + "'," + "'" + FirstName + "'," + "'" + ShowHijriCalendar + "'," + "'" + inboxType
						+ "','" + branchId + "')";

				db.executeUpdate(sql);

				sql = "INSERT INTO CSUSERROLES (USERKEY,ROLEKEY,PERM,PRIVACY,STRUC_RECEIVER,STRUC_SENDER,DESIGNATED_PERSON,OTHER_STRUC_SEARCH) values ((select max(DKEY) from CSUSER),'"
						+

						deptId + "'," + "'yes', '" + ContactPrivacyLevel + "'," + "'" + StructureReceiver + "'," + "'"
						+ StructureSender + "'," + "'" + DesignatedPerson + "'," + "'" + OtherStructureSearch + "')";

				db.executeUpdate(sql);
				comments = "Inserted user: " + UserCode;
			} else {
				sql =

						"UPDATE CSUSER SET LASTNAME = '" + LastName + "', " + "FIRSTNAME = '" + FirstName + "', "
								+ "PHONENBR = '" + Phone + "', " + "MOBILE = '" + Phone + "', " + "EMAIL = '" + Email
								+ "', " + "LANGUAGE = '" + Language + "', " + "LASTNAME_AR = '" + LastName + "', "
								+ "FIRSTNAME_AR = '" + FirstName + "', " + "SHOWHIJRI = '" + ShowHijriCalendar + "', "
								+ "ONE_INBOX = '" + inboxType + "', BRANCH_ID = '" + branchId + "' " + "WHERE DKEY = "
								+ userId;

				db.executeUpdate(sql);

				sql = "UPDATE CSUSERROLES SET PRIVACY = '" + ContactPrivacyLevel + "', " + "STRUC_RECEIVER = '"
						+ StructureReceiver + "', " + "STRUC_SENDER = '" + StructureSender + "', "
						+ "DESIGNATED_PERSON = '" + DesignatedPerson + "', " + "OTHER_STRUC_SEARCH = '"
						+ OtherStructureSearch + "' " + "WHERE USERKEY = " + userId + " AND ROLEKEY = " + deptId;

						db.executeUpdate(sql);
						comments = "Updated user: " + UserCode;
					}
					processJsonA(jArray);
				} catch (Exception e) {
					e.printStackTrace();
				} finally {
					db.close();
				}
			}
			
			private ObjectList<FolderTransfer> getFolderTransferListByStructure(String structure) throws Exception 
			{
				CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class, FolderTransfer.Table.TableName);
				return fct.list("SELECT * FROM " + FolderTransfer.Table.TableName + " WHERE  "+FolderTransfer.Table.TRANSFER_TO_DEPT+" = '"+structure+"' AND   " +FolderTransfer.Table.TRANSFER_STATUS+" = 'Inbox' ");
			}
			public void cmd_setfollowupedit() throws Exception {
				String dueDate = getParamS("dueDate", "");
				String gregorianDate = getParamS("gregorianDate", "");
				String transfer_Id = getParamS("transferId", "");
				String txtDescription = getParamS("txtDescription", "");
				comments = "Followup date set to: " + dueDate + " Hijri, " + gregorianDate + " Gregorian.";
				processJsonO(new org.json.JSONObject().put("FollowupDueDateResult", new CTSTransferFollowup().setfollowupEdit(transfer_Id, dueDate, gregorianDate ,txtDescription)));
				callAuditTrail("", "", "", "", "SEND", "setfollowupduedate");
			}

			
			

			public void cmd_getallsubrolesbyparentrolename() throws Exception {
				String DepartmentID = getParamS("ctsDepartmentID", "");

				JSONArray jar = new JSONArray();
				DBUtil dbUtil3 = null;
				ResultSet rs = null;
				CTSCService ctscService = null;

				try {

					ctscService = (CTSCService) clsStaticData.getService("ctsc");
					String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
					String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

					dbUtil3 = new DBUtil();
					String sql = "select r.DESCRIPTION DESCRIPTION , r.NAME NAME from " + ctsSchema + ".CTS_ROLE_ORG o join  " + DportalSchema
							+ ".CSROLE r on r.name = o.role_name  start with o.role_name = '" + DepartmentID
							+ "' connect by prior o.role_name = o.parent_role and r.AGENCY_CODE is not  null";

					rs = dbUtil3.execQuery(sql);
					while (rs.next()) {
						JSONObject obj = new JSONObject();
						String id = rs.getString("NAME");
						String name = rs.getString("DESCRIPTION");
						obj.put("id", id);
						obj.put("name", name);
						jar.put(obj);
					}
				} finally {
					DBUtil.close(dbUtil3);
					DBUtil.closeRS(rs);
				}
				processJsonA(jar);
			}

			public void cmd_getdepartmentuserslist() throws Exception {
				String defaultDept = getParamS("defaultDepartment", "");
				String parentId = getParamS("parentId", "");
				String roleName = getParamS("roleName", "");
				DBUtil db = new DBUtil("dPortal");
				org.json.JSONArray jArray = new org.json.JSONArray();
				org.json.JSONObject jObj = new org.json.JSONObject();
				ResultSet res = null;
				try {
					// String sql = "SELECT * FROM CSUSERROLEVIEW WHERE DKEY IN (SELECT
					// MIN(DKEY) FROM CSUSERROLEVIEW GROUP BY USERDKEY) AND USERCODE NOT
					// IN('anonymous')";
					String sql = "SELECT * FROM  CSUSERROLEVIEW  where  NAME = '" + roleName + "'";

					res = db.execQuery(sql);
					String language = CurrentESSession.getPreferedUserLanguage();
					while (res.next()) {
						jObj = new org.json.JSONObject();
						jObj.put("id", res.getString("USERCODE"));
						jObj.put("parent", parentId);
						if ("AR".equalsIgnoreCase(language)) {
							jObj.put("text", res.getString("FIRSTNAME_AR") + " " + res.getString("LASTNAME_AR"));
						} else {
							jObj.put("text", res.getString("FIRSTNAME") + " " + res.getString("LASTNAME"));
						}
						jArray.put(jObj);
					}
				} catch (Exception e) {
					e.printStackTrace();
				} finally {
					DBUtil.closeRS(res);
					DBUtil.close(db);
				}
				processJsonA(jArray);
			}			
			
			public void cmd_getuserdepartments() throws Exception {

				String filter = getParamS("filter", "");
				String user_id = getParamS("userId", "");
				String usercode = CurrentESSession.getUserCode();
				DBUtil dbUtil = null;
				ResultSet rs = null;
				CTSCService ctscService = null;
				JSONObject obj = new JSONObject();

				try {

					ctscService = (CTSCService) clsStaticData.getService("ctsc");
					String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
					String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();

					dbUtil = new DBUtil();
					String sql = "select r.name from " + schemaportal + ".Csuserroles  us join " + schemaportal
							+ ".Csrole   r  on r.DKEY = us.ROLEKEY where  us.USERKEY   =  " + user_id +" and Us.Privacy   =  " + filter;

					rs = dbUtil.execQuery(sql);
					String roleNames = "";
					int i = 0;
					while (rs.next()) {
						obj = new JSONObject();
						String id = rs.getString("name");

						if (i == 0) {
							roleNames = roleNames + "'" + id + "'";
						} else {
							roleNames = roleNames + ",'" + id + "'";
						}

						i++;
					}
					obj.put("name", roleNames);

				} finally {
					DBUtil.close(dbUtil);
					DBUtil.closeRS(rs);
				}
				processJsonO(obj);

			}

			public void cmd_inittransfermemopage() throws Exception{
				
				String folderId = getParamS("folderId", ""); 
				
				DBUtil dbUtil = null;
				ResultSet rs = null;
				CTSCService ctscService = null;
				JSONArray arrMemoType = new JSONArray();
				JSONArray arrMemoHighPos = new JSONArray();
				JSONArray arrMemoAgency = new JSONArray();
				JSONArray arrMemoManager = new JSONArray();
				JSONArray arrMemoPurpose = new JSONArray();
				JSONArray arrMemoPriority = new JSONArray();
				JSONObject obj = null;

				try {

					ctscService = (CTSCService) clsStaticData.getService("ctsc");
					String schema = ctscService.getParam("CTSSCHEMANAME").getValue();

					dbUtil = new DBUtil();
					String sql = "SELECT TM.CODE  , TM.NAME_AR FROM " + schema + ".CTS_TRANSFER_MEMO_TYPE  TM ";

					rs = dbUtil.execQuery(sql);
					while (rs.next()) {
						obj = new JSONObject();
						obj.put("id", rs.getString("CODE"));
						obj.put("text", rs.getString("NAME_AR"));
						arrMemoType.put(obj);
					}
					
					 sql = " SELECT TS.DKEY , TS.NAME_AR , TS.CLASSIFICATION FROM " + schema + ".CTS_TRANSFER_MEMO_SENT TS ";

					rs = dbUtil.execQuery(sql);
					while (rs.next()) {
						obj = new JSONObject();
						obj.put("id", rs.getString("DKEY"));
						obj.put("text", rs.getString("NAME_AR"));
						if(rs.getString("CLASSIFICATION").equalsIgnoreCase("HIGH")){
							arrMemoHighPos.put(obj);
						}else if(rs.getString("CLASSIFICATION").equalsIgnoreCase("AGENCY")){
							arrMemoAgency.put(obj);
						}else{
							arrMemoManager.put(obj);
						}
					}

					 sql = " SELECT TP.DKEY , TP.NAME_AR FROM " + schema + ".CTS_TRANSFER_MEMO_PURPOSE TP ";

					rs = dbUtil.execQuery(sql);
					while (rs.next()) {
						obj = new JSONObject();
						obj.put("id", rs.getString("DKEY"));
						obj.put("text", rs.getString("NAME_AR"));
						arrMemoPurpose.put(obj);
					}
					
					 sql = " SELECT TP.DKEY , TP.NAME_AR FROM " + schema + ".CTS_TRANSFER_MEMO_PRIORITY TP ";

					rs = dbUtil.execQuery(sql);
					while (rs.next()) {
						obj = new JSONObject();
						obj.put("id", rs.getString("DKEY"));
						obj.put("text", rs.getString("NAME_AR"));
						arrMemoPriority.put(obj);
					}
					
				} finally {
					DBUtil.close(dbUtil);
					DBUtil.closeRS(rs);
				}
				
				JSONObject res = new JSONObject();
				res.put("TYPE", arrMemoType);
				res.put("HIGHPOST", arrMemoHighPos);
				res.put("AGENCY", arrMemoAgency);
				res.put("MANAGERS", arrMemoManager);
				res.put("PURPOSE", arrMemoPurpose);
				res.put("PRIORITY", arrMemoPriority);
				res.put("FILES", CTSDocumentAttachment.getFolders(folderId));
				
				processJsonO(res);;
			}


           
			public void cmd_createtransfermemo() throws Exception {
				
				StringBuffer jb = new StringBuffer();
				String line = null;
				BufferedReader reader = params.getReqObj().getReader();
				while ((line = reader.readLine()) != null) {
					jb.append(line);
				}
				JSONObject obj = new JSONObject(jb.toString());
				JSONObject formObj = obj.getJSONObject("form");

				String DKEY = formObj.getString("DKEY");
				String TRANSFER_ID = formObj.getString("TRANSFER_ID");
				String FOLDER_ID = formObj.getString("FOLDER_ID");
				String REPORT_TYPE = formObj.getString("REPORT_TYPE");
				String HIGH_POS = formObj.getString("HIGH_POS");
				String AGENCY = formObj.getString("AGENCY");
				String MANAGER = formObj.getString("MANAGER");
				String PURPOSE = formObj.getString("PURPOSE");
				String NOTES = formObj.getString("NOTES");
				String PRIORITY = formObj.getString("PRIORITY");
				String FILE = formObj.getString("FILE");
				
				
				int inserted = 0;
				Record rec = new Record("CTS", "CTS_TRANSFER_MEMO");
				Hashtable ht = new Hashtable<>();
				ht.put("TRANSFER_ID", TRANSFER_ID);
				ht.put("FOLDER_ID", FOLDER_ID);
				ht.put("REPORT_TYPE", REPORT_TYPE);
				ht.put("HIGH_POS", HIGH_POS);
				ht.put("AGENCY", AGENCY);
				ht.put("MANAGER", MANAGER);
				ht.put("PURPOSE", PURPOSE);
				ht.put("PRIORITY", PRIORITY);
				ht.put("NOTES", NOTES);

				if(!DKEY.isEmpty()){					
					ht.put("DKEY", DKEY);					
				}else{
					
					Calendar cal = Calendar.getInstance();
					SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
					String gregorianOperationTime = dateFormat.format(cal.getTime());

					ht.put("CREATED_BY", CurrentESSession.getUserCode());
					ht.put("CREATED_DATE", gregorianOperationTime);
				}
				
				rec.addRecord(ht, new UpdateLinksAndFT());
				inserted = rec.execute(new UpdateLinksAndFT());
				String dkey = (String) rec.getCurrentRecord().get("#ukvalue#");

				comments = "New CTS_TRANSFER_MEMO data: " + ht.toString();

				if (inserted >= 1) {
					
					String[] orgFileInfo = FILE.split("-");
					JSONObject result = generateTransferMemoReport(dkey ,FOLDER_ID, orgFileInfo[0] , orgFileInfo[1] , REPORT_TYPE ,PRIORITY, PURPOSE , !AGENCY.equalsIgnoreCase("null")  ? convertJsonArrToList(formObj.getJSONArray("AGENCY"))  : null, !MANAGER.equalsIgnoreCase("null") ? convertJsonArrToList(formObj.getJSONArray("MANAGER")) : null , !HIGH_POS.equalsIgnoreCase("null") ? convertJsonArrToList(formObj.getJSONArray("HIGH_POS")) : null , NOTES);
					processJsonO(result);
				} else {
					processJsonO(null);
				}
			}          

			public void cmd_deletetransfermemo() throws Exception {
				
				StringBuffer jb = new StringBuffer();
				String line = null;
				BufferedReader reader = params.getReqObj().getReader();
				while ((line = reader.readLine()) != null) {
					jb.append(line);
				}
				JSONObject obj = new JSONObject(jb.toString());
				
				String dkey = obj.getString("DKEY");
				
				DBUtil dbUtil = null;
				java.sql.Connection conn = null;
				ResultSet rs = null;
				CTSCService ctscService = null;
				Statement stmt = null;
				
				String docId = null;
				String attachId = null;
				
				try {
					
					ctscService = (CTSCService) clsStaticData.getService("ctsc");
					String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
					String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
					
					dbUtil = new DBUtil();
					conn = dbUtil.getDBConnection();
					stmt = conn.createStatement();

					
					StringBuilder query = new StringBuilder();
					query.append(" SELECT TM.ATTACHMENT_ID , TM.DOC_ID FROM "+schema+".CTS_TRANSFER_MEMO TM ");
					query.append(" WHERE TM.DKEY = " + dkey);

					rs = dbUtil.execQuery(query.toString());
					
					while (rs.next()) {
						docId = rs.getString("DOC_ID");
						attachId = rs.getString("ATTACHMENT_ID");
					}
					
					if(docId == null || attachId == null)
						throw new Exception();

					stmt.addBatch(" UPDATE  "+schemaportal+".CSDOCS SET CURRENT_VERSION = 'true' WHERE DKEY = " + docId);
					stmt.addBatch(" UPDATE "+schemaportal+".CSDOCS SET CURRENT_VERSION = 'false' WHERE TABLENAME = 'CTS_ATTACHMENT' AND RECORDKEY = "+attachId+" AND CURRENT_VERSION = 'true' AND DKEY != " + docId);
					stmt.addBatch(" UPDATE "+schema+".CTS_TRANSFER_MEMO  SET IS_DELETED = 1 WHERE DKEY = " + dkey);
					
					stmt.executeBatch();
					conn.commit();
					
					JSONObject result = new JSONObject();
					result.put("ItemId", docId);
					result.put("Id" , attachId);

					processJsonO(result);
					
				}catch (Exception e) {

					e.printStackTrace();
					e.printStackTrace();
					conn.rollback();
					processJsonO(null);

				} finally {
					DBUtil.close(dbUtil);
					DBUtil.closeRS(rs);
				}				
			}
			
			public void cmd_gettransfermemoreports() throws Exception {
				
				folderId = getParamS("docId", "");

				JSONArray arr = new JSONArray();
				JSONObject obj = null;

				DBUtil dbUtil = null;
				ResultSet rs = null;
				CTSCService ctscService = null;
				
				try {
					
					ctscService = (CTSCService) clsStaticData.getService("ctsc");
					String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
					String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
					
					dbUtil = new DBUtil();
					
					StringBuilder query = new StringBuilder();
					query.append(" SELECT TM.DKEY , TM.CREATED_DATE , U.FIRSTNAME_AR ||' '||U.LASTNAME_AR AS CREATEDBY , TT.NAME_AR AS TYPE");
					query.append(" FROM "+schema+".CTS_TRANSFER_MEMO TM INNER JOIN "+schemaportal+".CSUSER U ");
					query.append(" ON TM.CREATED_BY = U.USERCODE INNER JOIN "+schema+".CTS_TRANSFER_MEMO_TYPE TT ON TM.REPORT_TYPE = TT.CODE WHERE TM.IS_DELETED = 0 ");
					query.append(" AND TM.FOLDER_ID=" + folderId + " ORDER BY TM.DKEY DESC ");
					
					rs = dbUtil.execQuery(query.toString());
					
					while (rs.next()) {
						obj = new JSONObject();
						obj.put("DKEY", rs.getString("DKEY"));
						obj.put("TYPE", rs.getString("TYPE"));
						obj.put("CREATED_DATE", rs.getString("CREATED_DATE"));
						obj.put("CREATEDBY", rs.getString("CREATEDBY"));
						arr.put(obj);
					}
				} finally {
					DBUtil.close(dbUtil);
					DBUtil.closeRS(rs);
				}
				
				processJsonA(arr);
			}

			
	public void cmd_gettransfermemobyid() throws Exception {

		String dkey = getParamS("id", "");

		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		JSONObject obj = new JSONObject();

		try {

			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();

			dbUtil = new DBUtil();
			
			StringBuilder query = new StringBuilder();
			query.append(" SELECT TM.REPORT_TYPE , TM.HIGH_POS , TM.AGENCY , TM.MANAGER , TM.PURPOSE , TM.NOTES , TM.PRIORITY FROM "+schema+".CTS_TRANSFER_MEMO TM ");
			query.append(" WHERE TM.IS_DELETED = 0 AND TM.DKEY = " + dkey);

			rs = dbUtil.execQuery(query.toString());
			while (rs.next()) {
				obj.put("REPORT_TYPE", rs.getString("REPORT_TYPE"));
				obj.put("HIGH_POS", rs.getString("HIGH_POS"));
				obj.put("AGENCY", rs.getString("AGENCY"));
				obj.put("MANAGER", rs.getString("MANAGER"));
				obj.put("PURPOSE", rs.getString("PURPOSE"));
				obj.put("NOTES", rs.getString("NOTES"));
				obj.put("PRIORITY", rs.getString("PRIORITY"));
			}
		} finally {
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}

		processJsonO(obj);
	}


	private JSONObject generateTransferMemoReport(String transferMemoId , String folderId , String attachId, String DocId ,String reportType,String priority , String purpose, ArrayList<String> agency , ArrayList<String> managers , ArrayList<String> highPos , String notes ) throws Exception {

		JSONObject result = null;
		DBUtil db = null;
		ResultSet res = null;
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		HttpServletResponse response = params.getRespObj();
		InputStream inputStream = null;
		OutputStream outputStream = null;
		JRBeanCollectionDataSource beanColDataSource = null;

		try {

			db = new DBUtil("CTS");

			String label = "";
			String refNum = "";
			String source = "";
			String creationHijriDate  = "";
			String reportId = "";

			StringBuilder query = new StringBuilder();
			query.append(" select  f.REFERENCE_NUMBER, f.CREATION_DATE_HIJRI,f.LABEL, ");
			query.append(" decode(f.TYPE,'Internal',(select   E.DESCRIPTION_AR ||' / ' || b.BRANCH_NAME  from "+portalSchema+".CSROLE E ");
			query.append(" join "+ctsSchema+".Cts_Lookup_Branch  b on B.Branch_Id =e.branch_id  where E.DKEY = f.source), ");
			query.append(" (select cts_ext_organization.ORG_NAME_AR  from "+ctsSchema+".Cts_Ext_Organization where  f.source = cts_ext_organization.dkey)) as source, ");
			query.append(" (SELECT MAX(DOC.DKEY)  FROM "+portalSchema+".CSDOCS DOC WHERE DOC.DOCNAME = '"+reportType+"'||'.jrxml' ) AS REPORT_ID ");
			query.append(" from "+ctsSchema+".Csfolder f where f.DKEY=" + folderId);

			
			
			res = db.execQuery(query.toString());			
			while(res.next()){
				label = res.getString("LABEL");
				source = res.getString("SOURCE");
				refNum = res.getString("REFERENCE_NUMBER");
				creationHijriDate = res.getString("CREATION_DATE_HIJRI");
				reportId = res.getString("REPORT_ID");
			}
			
			Map<Integer, String> highPosNames = new HashMap<>();
			
			if(highPos != null && highPos.size() > 0){
				res = db.execQuery(" SELECT MS.DKEY , MS.NAME_AR FROM CTS_TRANSFER_MEMO_SENT MS WHERE MS.CLASSIFICATION = 'HIGH' ");
				while(res.next()){
					highPosNames.put(res.getInt("DKEY"), res.getString("NAME_AR"));
				}
			}
			
			List<TransferMemoDS> list = new ArrayList<>();
			list.add(new TransferMemoDS(refNum, creationHijriDate, label, source, priority, purpose ,  agency , managers , highPos , highPosNames , notes));
			
			ESDocAPI api = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+reportId);

			inputStream = new FileInputStream(api.getFile().getAbsoluteFile());
			beanColDataSource = new JRBeanCollectionDataSource((Collection<?>) list);
			String fileName = "TrnafserMemo";
			ByteArrayOutputStream output = new ByteArrayOutputStream();
			TmpFile tmpfile = TmpFile.createNew("temp.pdf", "temp.pdf", true);
			Map parameters = new HashMap();
			JasperDesign jasperDesign = JRXmlLoader.load(inputStream);
			JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);
			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, beanColDataSource);
			JasperExportManager.exportReportToPdfFile(jasperPrint, tmpfile.getFileObject().getAbsolutePath());

			//upload pdf in attachments
			
			File f =  tmpfile.getFileObject();
			
			Attachment attach = new Attachment(attachId);
			ESDocAPI docAPI = attach.getAttachedFiles()[0];
			
			if(attach != null){
				
				com.aspose.pdf.Document updatedFile = new com.aspose.pdf.Document();
				com.aspose.pdf.Document pdfDocument1 = new com.aspose.pdf.Document(new FileInputStream(f));
				com.aspose.pdf.Document pdfDocument2 = new com.aspose.pdf.Document(new FileInputStream(docAPI.getFile()));
				
				updatedFile.getPages().add(pdfDocument1.getPages());
				updatedFile.getPages().add(pdfDocument2.getPages());

				TmpFile tmpfile2 = TmpFile.createNew("temp2.pdf", "temp2.pdf", true);
			    outputStream = new FileOutputStream(tmpfile2.getFileObject());
				updatedFile.save(outputStream);

				attach.reuploadFile(attach.getStringAttribute("ATTACH_NAME", ""), new ESDocParams(tmpfile2.getFileObject()));
				
				result = new JSONObject();
				result.put("ItemId", docAPI.getId());
				result.put("Id" , attach.getID());
				
			}

			db.executeUpdate("UPDATE CTS_TRANSFER_MEMO SET ATTACHMENT_ID = '"+attach.getID()+"' , DOC_ID = '"+DocId+"' WHERE DKEY =" + transferMemoId);
			db.commit();			

		} catch (Exception e) {
			e.printStackTrace();
			db.rollback();
		} finally {
			inputStream.close();
			outputStream.close();
			DBUtil.close(db);
			DBUtil.closeRS(res);
		}
		
		return result;
	}


	private ArrayList<String> convertJsonArrToList(JSONArray jArray) throws Exception{
		ArrayList<String> listdata = new ArrayList<String>();     
		if (jArray != null) { 
		   for (int i=0;i<jArray.length();i++){ 
		    listdata.add(jArray.getString(i));
		   } 
		}
		return listdata; 
	}
	
			public void cmd_generateoperationroomreport() throws Exception
			{
				
				String fromDate =	getParamS("fromDateGreg", "").replaceAll("'", " ");
				String toDate =	getParamS("toDateGreg", "").replaceAll("'", " ");
				DBUtil db = null;
				ResultSet res = null;
				
				CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
				String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
				String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
				HttpServletResponse response = params.getRespObj();
				InputStream inputStream  = null;
				JRBeanCollectionDataSource beanColDataSource = null;
				OutputStream outputfile = null;
				
				List<String> rolesName = Arrays.asList("2" , "10468" , "97" , "324" , "63" , "135" , "300" , "166" , "10445"  , "204" , "666" , "237") ;
				List<String> rolesName2 = Arrays.asList("2" , "10468" , "97" , "324" , "63" , "135" , "31" , "166" , "10445"  , "666" , "10465" , "339") ;
				List<String> rolesName3 = Arrays.asList("2" , "10468" , "97" , "invest" , "63" , "135" , "300" , "166" , "10445"  , "204" , "10465" , "237") ;
				
				
				
				String [] sources = {"(10120,8545,7217,7397,7216,888892720,6329666,6330052,5331005,888889961,223616,888890393,888890394,888892055)" ,
				                     "(4600733,4600734,4600735,10473)" , 
				                     "(10120,8545,7217,7397,7216,888892720,6329666,6330052,5331005,888889961,223616,888890393,888890394,888892055)" ,
				                     "(7312,7313,8534,8526,8536,8543,12024,3047008)" , 
				                     "(10120,8545,7217,7397,7216,888892720,6329666,6330052,5331005,888889961,223616,888890393,888890394,888892055)" ,
				                     "(888888951)" ,
				                     "(10294,12286,12413,3046481,888889307,6329318,6329319,6328221,65412,6331744,3046498,65396,3046473,3046470,3046471,3046478,3046475,3046476,3046468,3046472,4600609,3046474,3046477,3046479,3046480,3045780,3046127,3045249,3046399,8564,6332907,6332990,6332767,6327946,6331505,6328196,6331830,6331849,6331860,6329759,6328572,6329934,6332316,3046463,5330913,3018508,3018509,3046385,888891764)"};
				
				try {
					
					db = new DBUtil("CTS");
					OperationRoomDS operationRoomDS = new OperationRoomDS();
					operationRoomDS.setFromDate(fromDate);
					operationRoomDS.setToDate(toDate);
					
					for(int x = 0 ; x < 7 ; x++){
					StringBuilder query = new StringBuilder();
					int num = 1;
					
					
					for(String index : rolesName){
						
						query.append(" (SELECT COUNT( CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer, ");
						query.append(" COUNT( CASE s.TRANSFER_STATUSw WHEN 'Inbox' THEN 1 END) AS Inbox , COUNT( CASE s.TRANSFER_STATUSw WHEN 'delagted' THEN 1 END) AS delagted  , " + num + " as NUM ");
						query.append(" FROM(SELECT DISTINCT(f.dkey), 'A_LLer' AS TRANSFER_STATUSw FROM "+ctsSchema+".cts_transfer t4 JOIN "+ctsSchema+".csfolder f ");
						query.append(" ON t4.folder_id  = f.dkey AND t4.transfer_type = 'TO' WHERE t4.transfer_to_dept IN (SELECT r.name FROM "+ctsSchema+".CTS_ROLE_ORG o ");
						query.append("JOIN "+portalSchema+".csrole r ON r.name = o.role_name START WITH o.role_name  = '" + index + "' CONNECT BY prior o.role_name = o.parent_role )");
						query.append(" AND f.type ='Incoming' AND f.SOURCE IN " + sources[x] + " AND f.Reference_Number IS NOT NULL AND ( '" + fromDate + "' IS NULL OR TRUNC(t4.transfer_date) >= to_date('" + fromDate + "','dd/MM/yyyy') ) ");
						query.append(" AND ('" + toDate + "' IS NULL OR TRUNC(t4.transfer_date) <= to_date('" + toDate + "','dd/MM/yyyy') )UNION  SELECT DISTINCT(f.dkey),'Inbox' AS TRANSFER_STATUSw ");
						query.append(" FROM "+ctsSchema+".cts_transfer t4 JOIN "+ctsSchema+".csfolder f ON t4.folder_id = f.dkey WHERE t4.transfer_type   = 'TO' AND t4.transfer_to_dept IN (SELECT r.name ");
						query.append(" FROM "+ctsSchema+".CTS_ROLE_ORG o JOIN "+portalSchema+".csrole r ON r.name = o.role_name START WITH o.role_name  = '" + index + "' CONNECT BY prior o.role_name = o.parent_role ) ");
						query.append("  AND f.type ='Incoming' AND f.Reference_Number IS NOT NULL AND t4.transfer_status = 'Inbox' AND f.STATUS <>'Closed' AND ( '" + fromDate + "' IS NULL ");
						query.append(" OR TRUNC(t4.transfer_date) >= to_date('" + fromDate + "','dd/MM/yyyy') ) AND ('" + toDate + "' IS NULL OR TRUNC(t4.transfer_date) <= to_date('" + toDate + "','dd/MM/yyyy') ) UNION ");
						query.append(" SELECT DISTINCT(f.dkey), 'delagted' AS TRANSFER_STATUSw FROM "+ctsSchema+".cts_transfer t4 JOIN "+ctsSchema+".csfolder f ON t4.folder_id = f.dkey ");
						query.append(" WHERE t4.transfer_type = 'TO' AND t4.transfer_to_dept IN (SELECT r.name FROM "+ctsSchema+".CTS_ROLE_ORG o JOIN "+portalSchema+".csrole r ON r.name = o.role_name ");
						query.append(" START WITH o.role_name = '" + index + "' CONNECT BY prior o.role_name = o.parent_role ) AND f.type ='Incoming' AND f.Reference_Number IS NOT NULL ");
						query.append(" AND TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy')) AND f.Is_Reply_Required =1 AND t4.transfer_status  = 'Inbox' AND ( '" + fromDate + "' IS NULL OR TRUNC(t4.transfer_date) >= to_date('" + fromDate + "','dd/MM/yyyy') ) ");
						query.append(" AND ('" + toDate + "' IS NULL OR TRUNC(t4.transfer_date) <= to_date('" + toDate + "','dd/MM/yyyy') )) s ");
						query.append(") ");
						if (!index.equalsIgnoreCase(rolesName.get(rolesName.size() - 1)))
							query.append(" UNION ");
						num++;			
					}

					query.append("ORDER BY NUM ");

					System.out.println(query.toString());
					res = db.execQuery(query.toString());
					
					long underWork = 0;
					long lated = 0;
					long total = 0;
					long completed = 0;
					
					long totalUnderWork = 0;
					long totalLated = 0;
					long totalAll = 0;
					long totalCompleted = 0;

					
					TransactionStatusDS statusDS1 = new TransactionStatusDS();
					TransactionStatusDS statusDS2 = new TransactionStatusDS();
					TransactionStatusDS statusDS3 = new TransactionStatusDS();
					TransactionStatusDS statusDS4 = new TransactionStatusDS();
					
					TransactionChartDS chartDS1 = new TransactionChartDS();
					TransactionChartDS chartDS2 = new TransactionChartDS();
					TransactionChartDS chartDS3 = new TransactionChartDS();
					
					
					statusDS1.setTypeName("Ã˜Â¥Ã˜Â¬Ã™â€¦Ã˜Â§Ã™â€žÃ™â€° Ã˜Â§Ã™â€žÃ™â€¦Ã˜Â¹Ã˜Â§Ã™â€¦Ã™â€žÃ˜Â§Ã˜Âª");
					statusDS2.setTypeName("Ã™â€¦Ã™â€ Ã˜Â¬Ã™â‚¬Ã™â‚¬Ã˜Â²");
					statusDS3.setTypeName("Ã˜Â¬Ã™â‚¬Ã˜Â§Ã˜Â±Ã™â€° Ã˜Â§Ã™â€žÃ˜Â¹Ã™â€¦Ã™â‚¬Ã™â€ž");
					statusDS4.setTypeName("Ã™â€¦Ã˜ÂªÃ™â‚¬Ã˜Â£Ã˜Â®Ã™â‚¬Ã™â‚¬Ã˜Â±");
					
					chartDS1.setStatus("Ã™â€¦Ã™â€ Ã˜Â¬Ã™â‚¬Ã™â‚¬Ã˜Â²");
					chartDS2.setStatus("Ã˜Â¬Ã™â‚¬Ã˜Â§Ã˜Â±Ã™â€° Ã˜Â§Ã™â€žÃ˜Â¹Ã™â€¦Ã™â‚¬Ã™â€ž");
					chartDS3.setStatus("Ã™â€¦Ã˜ÂªÃ™â‚¬Ã˜Â£Ã˜Â®Ã™â‚¬Ã™â‚¬Ã˜Â±");
					
					
			while (res.next()) {
				
				 underWork = res.getLong("Inbox");
				 lated = res.getLong("delagted");
				 total = res.getLong("A_LLer");
				 completed = total > 0 ? total - underWork - lated : 0 ;
				 
				 totalUnderWork += underWork;
				 totalLated += lated;
				 totalAll += total;
				 totalCompleted += completed;
				
				if (res.getLong("NUM") == 1) {
					statusDS1.setMinistryOffice(String.valueOf(total));
					statusDS2.setMinistryOffice(String.valueOf(completed));
					statusDS3.setMinistryOffice(String.valueOf(underWork));
					statusDS4.setMinistryOffice(String.valueOf(lated));
				}else if(res.getLong("NUM") == 2) {
					statusDS1.setMinistryAssistant(String.valueOf(total));
					statusDS2.setMinistryAssistant(String.valueOf(completed));
					statusDS3.setMinistryAssistant(String.valueOf(underWork));
					statusDS4.setMinistryAssistant(String.valueOf(lated));
				}else if(res.getLong("NUM") == 3) {
					statusDS1.setPlanningPrograms(String.valueOf(total));
					statusDS2.setPlanningPrograms(String.valueOf(completed));
					statusDS3.setPlanningPrograms(String.valueOf(underWork));
					statusDS4.setPlanningPrograms(String.valueOf(lated));
				}else if(res.getLong("NUM") == 4) {
					statusDS1.setLandArea(String.valueOf(total));
					statusDS2.setLandArea(String.valueOf(completed));
					statusDS3.setLandArea(String.valueOf(underWork));
					statusDS4.setLandArea(String.valueOf(lated));
				}else if(res.getLong("NUM") == 5) {
					statusDS1.setMunicipalAffairs(String.valueOf(total));
					statusDS2.setMunicipalAffairs(String.valueOf(completed));
					statusDS3.setMunicipalAffairs(String.valueOf(underWork));
					statusDS4.setMunicipalAffairs(String.valueOf(lated));
				}else if(res.getLong("NUM") == 6) {
					statusDS1.setTechnicalAffairs(String.valueOf(total));
					statusDS2.setTechnicalAffairs(String.valueOf(completed));
					statusDS3.setTechnicalAffairs(String.valueOf(underWork));
					statusDS4.setTechnicalAffairs(String.valueOf(lated));
				}else if(res.getLong("NUM") == 7) {
					statusDS1.setContractorsClassification(String.valueOf(total));
					statusDS2.setContractorsClassification(String.valueOf(completed));
					statusDS3.setContractorsClassification(String.valueOf(underWork));
					statusDS4.setContractorsClassification(String.valueOf(lated));
				}else if(res.getLong("NUM") == 8) {
					statusDS1.setCityPlanning(String.valueOf(total));
					statusDS2.setCityPlanning(String.valueOf(completed));
					statusDS3.setCityPlanning(String.valueOf(underWork));
					statusDS4.setCityPlanning(String.valueOf(lated));
				}else if(res.getLong("NUM") == 9) {
					statusDS1.setHr(String.valueOf(total));
					statusDS2.setHr(String.valueOf(completed));
					statusDS3.setHr(String.valueOf(underWork));
					statusDS4.setHr(String.valueOf(lated));
				}else if(res.getLong("NUM") == 10) {
					statusDS1.setVillageAffairs(String.valueOf(total));
					statusDS2.setVillageAffairs(String.valueOf(completed));
					statusDS3.setVillageAffairs(String.valueOf(underWork));
					statusDS4.setVillageAffairs(String.valueOf(lated));
				}else if(res.getLong("NUM") == 11) {
					statusDS1.setCustomerService(String.valueOf(total));
					statusDS2.setCustomerService(String.valueOf(completed));
					statusDS3.setCustomerService(String.valueOf(underWork));
					statusDS4.setCustomerService(String.valueOf(lated));
				}else if(res.getLong("NUM") == 12) {
					statusDS1.setFinance(String.valueOf(total));
					statusDS2.setFinance(String.valueOf(completed));
					statusDS3.setFinance(String.valueOf(underWork));
					statusDS4.setFinance(String.valueOf(lated));
				}
			}					
			
			statusDS1.setTotalTrx(String.valueOf(totalAll));
			statusDS2.setTotalTrx(String.valueOf(totalCompleted));
			statusDS3.setTotalTrx(String.valueOf(totalUnderWork));
			statusDS4.setTotalTrx(String.valueOf(totalLated));
			
			chartDS1.setDoneTrx(String.valueOf(totalCompleted));
			chartDS1.setUnderWorkTrx(String.valueOf(totalUnderWork));
			chartDS1.setLatedTrx(String.valueOf(totalLated));
			
			chartDS2.setDoneTrx(String.valueOf(totalCompleted));
			chartDS2.setUnderWorkTrx(String.valueOf(totalUnderWork));
			chartDS2.setLatedTrx(String.valueOf(totalLated));

			chartDS3.setDoneTrx(String.valueOf(totalCompleted));
			chartDS3.setUnderWorkTrx(String.valueOf(totalUnderWork));
			chartDS3.setLatedTrx(String.valueOf(totalLated));
			
			chartDS1.setCount(totalCompleted);
			chartDS2.setCount(totalUnderWork);
			chartDS3.setCount(totalLated);
			

			if(x == 0){
				operationRoomDS.setList1(Arrays.asList(statusDS1 , statusDS2 , statusDS3 , statusDS4));
				operationRoomDS.setChart1(Arrays.asList(chartDS1 , chartDS2 , chartDS3));
			}else if(x == 1){
				operationRoomDS.setList2(Arrays.asList(statusDS1 , statusDS2 , statusDS3 , statusDS4));
				operationRoomDS.setChart2(Arrays.asList(chartDS1 , chartDS2 , chartDS3));
			}else if(x == 2){
				operationRoomDS.setList3(Arrays.asList(statusDS1 , statusDS2 , statusDS3 , statusDS4));
				operationRoomDS.setChart3(Arrays.asList(chartDS1 , chartDS2 , chartDS3));
			}else if(x == 3){
				operationRoomDS.setList4(Arrays.asList(statusDS1 , statusDS2 , statusDS3 , statusDS4));
				operationRoomDS.setChart4(Arrays.asList(chartDS1 , chartDS2 , chartDS3));
			}else if(x == 4){
				operationRoomDS.setList5(Arrays.asList(statusDS1 , statusDS2 , statusDS3 , statusDS4));
				operationRoomDS.setChart5(Arrays.asList(chartDS1 , chartDS2 , chartDS3));
			}else if(x == 5){
				operationRoomDS.setList6(Arrays.asList(statusDS1 , statusDS2 , statusDS3 , statusDS4));
				operationRoomDS.setChart6(Arrays.asList(chartDS1 , chartDS2 , chartDS3));
			}else if(x == 6){
				operationRoomDS.setList7(Arrays.asList(statusDS1 , statusDS2 , statusDS3 , statusDS4));
				operationRoomDS.setChart7(Arrays.asList(chartDS1 , chartDS2 , chartDS3));
			}
		}
																
			List<OperationRoomDS> transferListDS = new ArrayList<OperationRoomDS>();
			transferListDS.add(operationRoomDS);

			ESDocAPI api = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/6690401");

			inputStream = new FileInputStream(api.getFile().getAbsoluteFile());
			beanColDataSource = new JRBeanCollectionDataSource((Collection<?>) transferListDS);
			String fileName = "EnajzReport";
			ByteArrayOutputStream output = new ByteArrayOutputStream();
			TmpFile tmpfile = TmpFile.createNew("temp.pdf", "temp.pdf", true);
			outputfile = new FileOutputStream(tmpfile.getFileObject());
			Map parameters = new HashMap();
			JasperDesign jasperDesign = JRXmlLoader.load(inputStream);
			JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);
			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, beanColDataSource);
			JasperExportManager.exportReportToPdfFile(jasperPrint, tmpfile.getFileObject().getAbsolutePath());

			FileInputStream inStream = new FileInputStream(tmpfile.getFileObject());
			String mimeType = "application/octet-stream";
			response.setContentType(mimeType);
			response.setContentLength((int) tmpfile.getFileObject().length());
			String headerKey = "Content-Disposition";
			String headerValue = String.format("attachment; filename=\"%s\"", tmpfile.getFileObject().getName());
			response.setHeader(headerKey, headerValue);

			OutputStream outStream = response.getOutputStream();

			byte[] buffer = new byte[4096];
			int bytesRead = -1;

			while ((bytesRead = inStream.read(buffer)) != -1) {
				outStream.write(buffer, 0, bytesRead);
			}

			inStream.close();
			outStream.close();

		} finally {
			outputfile.close();
			inputStream.close();
			DBUtil.close(db);
			DBUtil.closeRS(res);
		}
	}
			
			public String cmd_addtouserfav() throws JSONException, IOException {
				JSONObject obj = new JSONObject();
				String transfersUserSelected = getParamS("data", "");
				//String[] list=  data;
				DBUtil db = null;
				ResultSet rs = null;
				String queryToGetNextDkeyByUserId= null;
				try {
					 db = new DBUtil("CTS");
					
					String[] listOfTransfersUserSelected = transfersUserSelected.split(",");
					
					queryToGetNextDkeyByUserId=String.format("select max(dkey)+ 1 as dkey from CSUSERFAV where userkey = '%s'  "
							,CurrentCTSPreferences.getCtsUserId());
					
					if(this.checkIfTransferIdExistInUserFavoirteMenu(transfersUserSelected)) {
						obj.put("Status", "DELETE_TRANSFER_EXIST");
						obj.put("SystemMessage", "DELETE_TRANSFER_EXIST");
						obj.put("HttpStatus", HttpStatus.SC_OK);
						this.removeTransferFromUserFav(listOfTransfersUserSelected);
						processJsonO(obj);
						return null;
					}
					for (int i = 0; i < listOfTransfersUserSelected.length; i++) {
						
						Long transferId = Long.parseLong(listOfTransfersUserSelected[i]);
						
							rs = db.execQuery(queryToGetNextDkeyByUserId);
							Long dkey =1L;
						    System.out.println(rs.next());
							if(rs.next())
							  dkey = Long.parseLong(rs.getString("dkey"));
							
							System.out.println("new Dkey "+dkey);
							String queryToInsertUserFavoriteCoresp=String.format("insert into CSUSERFAV(dkey , userkey, folder_id) values(%s,%s,%s)  "
									,dkey,CurrentCTSPreferences.getCtsUserId(),transferId) ;
							System.out.println("------------------------------");
							System.out.println(queryToInsertUserFavoriteCoresp);
							SqlTool.execute("CTS",queryToInsertUserFavoriteCoresp);
							
					}
				} catch (Exception e) {
					// TODO: handle exception
					obj.put("Status", "WARNING");
					obj.put("SystemMessage", e.getMessage());
					obj.put("HttpStatus", HttpStatus.SC_INTERNAL_SERVER_ERROR);
					e.printStackTrace();
					processJsonO(obj);
					return null;
				} finally {
					DBUtil.closeRS(rs);
					DBUtil.close(db);
					
				}
				
				obj.put("Status", "SUCCESS");
				obj.put("SystemMessage", "SUCCESS_ADDED");
				obj.put("HttpStatus", HttpStatus.SC_OK);
				
				processJsonO(obj);
				return null;
			}

			public boolean checkIfTransferIdExistInUserFavoirteMenu(String listOfTransfersUserSelected) { 
				DBUtil db = null;
				ResultSet rs = null;
					try {
						 db = new DBUtil("CTS");
						 String query=String.format("select dkey from CSUSERFAV where folder_id in (%s) and userkey='%s' "
									,listOfTransfersUserSelected,CurrentCTSPreferences.getCtsUserId()) ;
						 rs = db.execQuery(query);
						 System.out.println("Checked .........................");
						 System.out.println(query);
						 if(rs.next())
							 return true ;
					} catch (Exception e) {
						// TODO: handle exception
						e.printStackTrace();
					}finally {
						DBUtil.closeRS(rs);
						DBUtil.close(db);
					}
					return false;
			}


			
	public void cmd_savepermissions() throws Exception {
		StringBuffer jb = new StringBuffer();
		String line = null;
		JSONObject values = new JSONObject();
		JSONArray arr = new JSONArray();
		BufferedReader reader = params.getReqObj().getReader();
		while ((line = reader.readLine()) != null) {
			jb.append(line);
		}
		JSONObject obj = new JSONObject(jb.toString());
		Hashtable ht = new Hashtable();
		JSONObject formObj = obj.getJSONObject("form");
		
		//get user info for cyber security
		
		JSONObject  info = createUserInfoForCyberSecurity(formObj);
		
		Iterator<String> keys = formObj.keys();
		Record rec = new Record("dPortal", "CSUSERROLES");
		StringBuffer sb = new StringBuffer();
		while (keys.hasNext()) {
			String key = keys.next();
			if ("folderId".equalsIgnoreCase(key)) {
				if (!"0".equals(formObj.get(key))) {
					ht.put("#ukvalue#", formObj.get(key));
				}
			} else {
				if (!formObj.isNull(key)) {
					ht.put(key, formObj.get(key));
				}

			}
		}
		rec.addRecord(ht, new UpdateLinksAndFT());
		int res = rec.execute(new UpdateLinksAndFT());
		
		if(res > 0 && info != null){
			info.put("NEW_PRIVACY", formObj.getInt("PRIVACY"));
			if (formObj.has("IS_MANAGER"))
				info.put("IS_MANAGER", formObj.getString("IS_MANAGER"));
			else
				info.put("IS_MANAGER", false);
			info.put("USER_NAME" , CurrentESSession.getAttribute("ctsUserFirstNameAr") + " " + CurrentESSession.getAttribute("ctsUserLastNameAr"));
			info.put("USER_CODE", CurrentESSession.getUserCode());
			
			try {

				CTSMail.sendMailToCyberSecurityForUserPermission(info);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		arr.put(values);
		processJsonA(arr);
	}
			

	private JSONObject createUserInfoForCyberSecurity(JSONObject formObj) throws Exception {

		JSONObject jsonObject = null;
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		if (formObj.getInt("folderId") > 0 && (formObj.getInt("PRIVACY") > 1
				|| (formObj.has("IS_MANAGER") && formObj.getString("IS_MANAGER") == "true"))) {

			boolean addOr = false;

			StringBuilder query = new StringBuilder();
			query.append(
					" SELECT U.FIRSTNAME_AR , U.LASTNAME_AR, R.NAME , R.DESCRIPTION_AR ,  UR.PRIVACY , UR.IS_MANAGER  FROM "+portalSchema+".CSUSERROLES UR ");
			query.append(" INNER JOIN "+portalSchema+".CSUSER U ON (UR.USERKEY = U.DKEY) ");
			query.append(" INNER JOIN "+portalSchema+".CSROLE R ON (UR.ROLEKEY = R.DKEY) ");
			query.append(" WHERE UR.DKEY = " + formObj.getInt("folderId") + " AND ( ");

			if (formObj.getInt("PRIVACY") > 1) {
				query.append(" UR.PRIVACY <  " + formObj.getInt("PRIVACY"));
				addOr = true;
			}

			if (formObj.has("IS_MANAGER") && formObj.getString("IS_MANAGER") == "true") {

				if (addOr)
					query.append(" OR ");

				query.append(" (UR.IS_MANAGER  IS NULL OR UR.IS_MANAGER  = 'false' OR UR.IS_MANAGER = '0' ) ");
			}

			query.append(" ) ");

			DBUtil db = null;
			ResultSet rs = null;

			try {

				db = new DBUtil("dPortal");
				rs = db.execQuery(query.toString());

				if (rs != null && rs.next()) {

					jsonObject = new JSONObject();
					jsonObject.put("FIRSTNAME", rs.getString(1));
					jsonObject.put("LASTNAME", rs.getString(2));
					jsonObject.put("ROLE_NAME", rs.getString(3));
					jsonObject.put("ROLE_DESC", rs.getString(4));
					jsonObject.put("OLD_PRIVACY", rs.getString(5));
				}

			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
		}

		return jsonObject;
	}
	
			/**
			 * Created by ABUGHAZALEH 2/6/2020
			 * */
			public boolean removeTransferFromUserFav(String[] listOfTransfersUserSelected) {
				DBUtil db = null;
				ResultSet rs = null;
					try {
						
						for (int i = 0; i < listOfTransfersUserSelected.length; i++) {
							Long transferId = Long.parseLong(listOfTransfersUserSelected[i]);
							if(this.checkIfTransferIdExistInUserFavoirteMenu(transferId+""))
							{
								 db = new DBUtil("CTS");
								 String query=String.format("delete from CSUSERFAV where folder_id in ('%s') and userkey='%s' "
											,transferId,CurrentCTSPreferences.getCtsUserId()) ;
								 SqlTool.execute("CTS",query);
							}
						}
						
					} catch (Exception e) {
						// TODO: handle exception
						e.printStackTrace();
					}finally {
						DBUtil.closeRS(rs);
						DBUtil.close(db);
					}
					return true;
			}
			public void cmd_externaltracking() throws Exception 
			{
				token = getParamS("token", "");
				String isLink = getParamS("isLink", "");
				String TRANSFER_TO_DEPT = getParamS("TRANSFER_TO_DEPT", "");
 				String EXTERNAL_REFERENCE = getParamS("EXTERNAL_REFERENCE", "");
				String T_EXTERNAL_REFERENCE = getParamS("T_EXTERNAL_REFERENCE", "");
				String ISEXTERNAL = getParamS("ISEXTERNAL", "");
                System.out.println("EXTERNAL_REFERENCE  ======"+EXTERNAL_REFERENCE +"   T_EXTERNAL_REFERENCE  ======"+T_EXTERNAL_REFERENCE);

				if((ISEXTERNAL.trim().equalsIgnoreCase("1")) && T_EXTERNAL_REFERENCE !=null && !T_EXTERNAL_REFERENCE.equalsIgnoreCase("") ){
					EXTERNAL_REFERENCE =T_EXTERNAL_REFERENCE;
				}
                System.out.println("EXTERNAL_REFERENCE  ======"+EXTERNAL_REFERENCE);

				if((ISEXTERNAL.trim().equalsIgnoreCase("1")) && !EXTERNAL_REFERENCE.equalsIgnoreCase("") ){
					switch (TRANSFER_TO_DEPT) {
					case "7424":
						processJsonO(new org.json.JSONObject().put("responsejars",new  WebserviceTracking().alriyad(EXTERNAL_REFERENCE)));
						break;
					case "7568":
						processJsonO(new org.json.JSONObject().put("responsejars",new  WebserviceTracking().maka(EXTERNAL_REFERENCE)));
						break;
					case "8020":
						processJsonO(new org.json.JSONObject().put("responsejars",new  WebserviceTracking().alhasa(EXTERNAL_REFERENCE)));
						break;
					case "7980":
						processJsonO(new org.json.JSONObject().put("responsejars",new  WebserviceTracking().aseer(EXTERNAL_REFERENCE)));
						break;
					case "7730":
						processJsonO(new org.json.JSONObject().put("responsejars",new  WebserviceTracking().Damam(EXTERNAL_REFERENCE)));
						break;	
					case "7497":
						processJsonO(new org.json.JSONObject().put("responsejars",new  WebserviceTracking().Jeddah(EXTERNAL_REFERENCE)));
						break;
					default:
						processJsonO(new org.json.JSONObject().put("responsejars",new  WebserviceTracking().emptydata(EXTERNAL_REFERENCE)));
					}
				}
		 
		 		 
				//callAuditTrail(documentId, "", "", "", "SEND", auditTrailStr);
			}
			
			public void cmd_sendverificationcode() throws IOException {

				String verificationCode = "-1";
				StringBuffer jb = new StringBuffer();
				String line = null;
		 
				BufferedReader reader = params.getReqObj().getReader();
				while ((line = reader.readLine()) != null) {
					jb.append(line);
				}

				JSONObject obj;
				try {
					obj = new JSONObject(jb.toString());
					String phoneNumber = obj.getString("phoneNumber");
					String folderId = obj.getString("folderId");
					System.out.println("phoneNumber" +phoneNumber);
					if(!getDocumentPhoneNumber(folderId,phoneNumber)){
						verificationCode =PSDUtils.sendVertificationCode(phoneNumber);
					}

		 		} catch (JSONException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

				processString(verificationCode);
			}
			public boolean getDocumentPhoneNumber(String folderId ,String Phone_Number)throws Exception
			{

				DBUtil db = null;
				String oldPhone_Number = "";
				ResultSet res = null;

				try {
					db = new DBUtil("CTS");
					String ctsSchema = db.getDBShema();
					res = db.execQuery("select Phone_Number   from "+ctsSchema+".Csfolder   where dkey = " + folderId);
					String lastestDkey = "";
					while (res.next()) {
						oldPhone_Number = res.getString("Phone_Number");
					}
					if(oldPhone_Number != null  && oldPhone_Number.equalsIgnoreCase(Phone_Number))
						return true;

		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		return false;
	}
	
	public void cmd_setdelegation() throws Exception {
		String data = getParamS("data", "");
		String UserID = getParamS("UserID", "");
		
		String delegationId = getParamS("delegationId", "");
		String delegateTo = getParamS("delegateTo", "");
		String delegateFrom = getParamS("delegateFrom", "");
		UserDelegation userDelegation  = new UserDelegation(delegationId);
 		
 		CurrentESSession.setAttribute("ctsDelegationMode", "true");
 		CurrentESSession.setAttribute("delegationMode", "true");
		CurrentESSession.setAttribute("delegate_for",CurrentESSession.getUserCode());
		UserAPI api = new UserAPI(delegateFrom);
		CurrentESSession.loadUserInfo(delegateFrom);
		CurrentESSession.setAttribute("delegated_by",api.getUser().getUserID());
		CurrentESSession.setAttribute("delegation_privacy", userDelegation.getRequiredPrivacy());
		CurrentESSession.setAttribute("delegation_inbox_enabled", userDelegation.getInboxEnabled());
		CurrentESSession.setAttribute("delegation_sent_enabled", userDelegation.getSentEnabled());
		CurrentESSession.setAttribute("delegation_draft_enabled", userDelegation.getDraftEnabled());
		processJsonO(new JSONObject());
	}
	
	
	public void cmd_canceldelegation() throws Exception {
		String data = getParamS("data", "");
		String UserID = getParamS("UserID", "");
		String delegate_for = getParamS("delegate_for", "");
 		CurrentESSession.setAttribute("ctsDelegationMode", "false");
		UserAPI api = new UserAPI( delegate_for);
		CurrentESSession.loadUserInfo(delegate_for);
		CurrentESSession.setAttribute("userkey", api.getUser().getUserID());
		CurrentESSession.setAttribute("delegated_by","");
		CurrentESSession.setAttribute("delegation_privacy", "");
		CurrentESSession.setAttribute("delegated_for","");
		CurrentESSession.setAttribute("delegation_inbox_enabled", "");
		CurrentESSession.setAttribute("delegation_sent_enabled", "");
		CurrentESSession.setAttribute("delegation_draft_enabled", "");
		processJsonO(new JSONObject());
	}
	public JSONObject getdelegationlist(String del) throws Exception {
		Preference pre = new Preference();
		String toDepartmentIds = pre.getDefaultDepartment(CurrentCTSPreferences.getCtsUser());

 		org.json.JSONObject delegationObj = new org.json.JSONObject();

		List<UserDelegation> lst = new UserDelegation().getDelegations(del);
		for (UserDelegation usr : lst) {
			String delegatedDepartment = usr.getStringAttribute("DELEGATED_DEPARTMENTS", "");
			if (toDepartmentIds.equals(delegatedDepartment)) {
				delegationObj.put("ToContact", CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(new UserAPI(usr.getStringAttribute("DELEGATE_ID", "")), "")));
				delegationObj.put("FromContact", CTSUtilities.getJsonObjectData(
						new CTSTransferEntity(new UserAPI(usr.getStringAttribute("USER_ID", "")), "")));
				delegationObj.put("FromDate", CTSUtilities.convertDateFormat(usr.getStringAttribute("START_DATE", "")));
				delegationObj.put("ToDate", CTSUtilities.convertDateFormat(usr.getStringAttribute("END_DATE", "")));
				delegationObj.put("Id", usr.getStringAttribute("DKEY", ""));
				delegationObj.put("CanSign", Boolean.valueOf(usr.getStringAttribute("CANSIGN", "")));
				delegationObj.put("DraftEnabled", Boolean.valueOf(usr.getStringAttribute("DRAFT_ENABLED", "")));
//				delegationObj.put("FollowUpEnabled", Boolean.valueOf(usr.getStringAttribute("FOLLOWUP_ENABLED", "")));
				delegationObj.put("CC_Enabled", Boolean.valueOf(usr.getStringAttribute("CC_ENABLED", "")));
				delegationObj.put("MyInbox_Enabled", Boolean.valueOf(usr.getStringAttribute("MYINBOX", "")));
				delegationObj.put("InboxEnabled", Boolean.valueOf(usr.getStringAttribute("INBOX_ENABLED", "")));
				delegationObj.put("SentEnabled", Boolean.valueOf(usr.getStringAttribute("SENT_ENABLED", "")));
				delegationObj.put("Structure", usr.getStringAttribute("DELEGATED_DEPARTMENTS", ""));
				delegationObj.put("RequiredPrivacyStr", usr.getStringAttribute("REQUIRED_PRIVACY", ""));
				delegationObj.put("RequiredPrivacy",
						CTSValues.getRequiredPrivacyNames(usr.getStringAttribute("REQUIRED_PRIVACY", "")));
 			}
		}
		return delegationObj;
 	}
	public void cmd_getusersemail() throws Exception {
		String searchText = getParamS("search", "");
		String email = "";
		String whereFilter = "";
		if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
			email = " concat(email,'~~',firstname_ar, ' ', lastname_ar) Email ";
			if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("en")) {
				email = "concat(email,'~~',firstname, ' ', lastname) Email ";
			}
			whereFilter = " where lower(usercode) like N'%"+searchText+"%' or lower(firstname) like N'%"+searchText+"%'" 
					+ " or lower(lastname) like N'%"+searchText+"%' or lower(firstname_ar) like N'%"+searchText+"%'"
					+ " or lower(lastname_ar) like N'%"+searchText+"%' or lower(email) like N'%"+searchText+"%'";
		}
		else{
			email = " email || '~~' || firstname_ar || ' ' || lastname_ar Email ";
			if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("en")) {
				email = " email || '~~' || firstname || ' ' || lastname Email ";
			}
			whereFilter = " where lower(usercode) like '%"+searchText+"%' or lower(firstname) like '%"+searchText+"%'" 
					+ " or lower(lastname) like '%"+searchText+"%' or lower(firstname_ar) like '%"+searchText+"%'"
					+ " or lower(lastname_ar) like '%"+searchText+"%' or lower(email) like '%"+searchText+"%'";
		}

		String[] emailList = SqlTool.selectFirstColumnToTabString("dPortal", "select "+email+" from csuser " + whereFilter);
		processJsonO(new JSONObject().put("EmailList", emailList));
	}
	
	public void cmd_gethistoryofsent() throws Exception {
		token = getParamS("token", "");
		folderId = getParamS("docId", "");
		processJsonA(new SentHistory().getHistoryByDocumentId(folderId));
	}
}
