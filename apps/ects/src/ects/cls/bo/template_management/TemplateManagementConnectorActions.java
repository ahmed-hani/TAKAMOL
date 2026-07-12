package ects.cls.bo.template_management;

import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.aspose.words.Bookmark;
import com.aspose.words.BookmarkCollection;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.Record;
import es.cls.core.db.TableDesc;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.AddressBookVO;
import es.cls.ctsc.LinkVO;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.model.CTSCESDocAPI;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ESDocRevision;
import es.cls.services.CTSCService;
import es.srv.core.ESServlet;
import es.srv.core.ShowPageDF;
import services.CTSTemplate;

public class TemplateManagementConnectorActions extends BaseDispatcher {

	// location to store file uploaded
	private static final String UPLOAD_DIRECTORY = "tmp";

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

	public void cmd_savetemplate() throws Exception {

		String result = "false";
		
		String templateName = getParamS("TEMPLATE_NAME", "");
		String cViewName = getParamS("C_VIEW_NAME", "");
		String rViewName = getParamS("R_VIEW_NAME", "");
		String createe = getParamS("CREATEE", "");
		String reply = getParamS("REPLY", "");
		String cIncoming = getParamS("C_INCOMING", "");
		String cInternal = getParamS("C_INTERNAL", "");
		String cOutgoing = getParamS("C_OUTGOING", "");
		String cAppearAll = getParamS("C_APPEAR_ALL", "");
		String rIncoming = getParamS("R_INCOMING", "");
		String rInternal = getParamS("R_INTERNAL", "");
		String rOutgoing = getParamS("R_OUTGOING", "");
		String rAppearAll = getParamS("R_APPEAR_ALL", "");
		String type = getParamS("TYPE", "");
		String branchId = CurrentESSession.getAttributeString("USER_BRANCH_ID", "");
		
		try {

			if (!getParamS("FilePath", "").isEmpty()) {
				Template template = new Template("CTS_TEMPLATE");
				template.setAttribute("TEMPLATE_NAME", templateName);
				template.setAttribute("C_VIEW_NAME", cViewName);
				template.setAttribute("R_VIEW_NAME", rViewName);
				template.setAttribute("CREATEE", createe);
				template.setAttribute("REPLY", reply);
				template.setAttribute("C_INCOMING", cIncoming);
				template.setAttribute("C_INTERNAL", cInternal);
				template.setAttribute("C_OUTGOING", cOutgoing);
				template.setAttribute("C_APPEAR_ALL", cAppearAll);
				template.setAttribute("R_INCOMING", rIncoming);
				template.setAttribute("R_INTERNAL", rInternal);
				template.setAttribute("R_OUTGOING", rOutgoing);
				template.setAttribute("R_APPEAR_ALL", rAppearAll);
				template.setAttribute("TYPE", type);
				template.setAttribute("BRANCH_ID", (branchId != null && !branchId.isEmpty()) ? Long.valueOf(branchId) : 0);
				template.save();

				File f = new File(ESServlet.getUploadedFilePath(this.params, ""));
				ESDocParams esParams = new ESDocParams(f);
				template.attach(esParams);
				result = "true";
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			result = "false";
		}
		
		processString(result);
	}

	public void cmd_deletetemplate() throws Exception {

		String templateId = getParamS("id", "");
		Template template = new Template();
		boolean result = template.deleteTemplate(templateId);
		processString(String.valueOf(result));
	}

	public void cmd_gettemplatebyid() throws Exception {
		String id = getParamS("id", "");
		HashMap map = new HashMap();
		try {
		//	String query = "select * from cts_template where dkey = " + id;
			String query = " select cd.DOCNAME,ct.* from cts_template ct left join TAKAMOL_PORTAL..CSDOCS cd on ct.DKEY=cd.RECORDKEY " + 
					" and cd.TABLENAME='CTS_TEMPLATE' " + 
					" where cd.CURRENT_VERSION = 'true' and ct.dkey = " + id;
			SqlTool.selectOneRecordToMap("CTS", query, map);
			JSONObject result = new JSONObject(map);
			processJsonO(new JSONObject().put("template", result));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void cmd_edittemplate() throws Exception {

		String result = "false";
		
		String id = getParamS("DKEY", "");
		String templateName = getParamS("TEMPLATE_NAME", "");
		String cViewName = getParamS("C_VIEW_NAME", "");
		String rViewName = getParamS("R_VIEW_NAME", "");
		String createe = getParamS("CREATEE", "");
		String reply = getParamS("REPLY", "");
		String cIncoming = getParamS("C_INCOMING", "");
		String cInternal = getParamS("C_INTERNAL", "");
		String cOutgoing = getParamS("C_OUTGOING", "");
		String cAppearAll = getParamS("C_APPEAR_ALL", "");
		String rIncoming = getParamS("R_INCOMING", "");
		String rInternal = getParamS("R_INTERNAL", "");
		String rOutgoing = getParamS("R_OUTGOING", "");
		String rAppearAll = getParamS("R_APPEAR_ALL", "");
		String type = getParamS("TYPE", "");
		DBUtil db = null;
		Vector<Field> fieldsResult = null;
		Vector fieldsWhere = null;

		try {
			// add new version if attachment is uploaded

			if (!getParamS("FilePath", "").isEmpty()) {
				File f = new File(ESServlet.getUploadedFilePath(this.params, ""));
				ESDocParams esParams = new ESDocParams(f);
				CTSObjectsFactory<Template> fct = new CTSObjectsFactory(Template.class, "CTS_TEMPLATE");
				String sql = "select * from CTS_TEMPLATE where DKEY = '" + id + "'";
				List<Template> templates = fct.list(sql);
				Template template = templates.get(0);
				ESDocAPI[] docs = template.getAttachedFiles();
				if(docs.length > 0){
					ESDocAPI lastDoc = docs[docs.length - 1];
					lastDoc.lock();
					lastDoc.addRevision(esParams);
					lastDoc.unlock();
				}
				else{
					template.attach(esParams);
				}
			}

			// update CTS_TEMPLATE record
			db = new DBUtil("CTS");
			fieldsResult = new Vector();
			fieldsResult.add(new Field("TEMPLATE_NAME", templateName));
			fieldsResult.add(new Field("C_VIEW_NAME", cViewName));
			fieldsResult.add(new Field("R_VIEW_NAME", rViewName));
			fieldsResult.add(new Field("CREATEE", createe));
			fieldsResult.add(new Field("REPLY", reply));
			fieldsResult.add(new Field("C_INCOMING", cIncoming));
			fieldsResult.add(new Field("C_INTERNAL", cInternal));
			fieldsResult.add(new Field("C_OUTGOING", cOutgoing));
			fieldsResult.add(new Field("C_APPEAR_ALL", cAppearAll));
			fieldsResult.add(new Field("R_INCOMING", rIncoming));
			fieldsResult.add(new Field("R_INTERNAL", rInternal));
			fieldsResult.add(new Field("R_OUTGOING", rOutgoing));
			fieldsResult.add(new Field("R_APPEAR_ALL", rAppearAll));
			fieldsResult.add(new Field("TYPE", type));
			fieldsWhere = new Vector();
			fieldsWhere.add(new Field("DKEY", id));
			db.execUpdatePrepareStatement("CTS_TEMPLATE", fieldsResult, fieldsWhere);
			
			result = "true";
			
		} catch (Exception ex) {
			ex.printStackTrace();
			result = "false";
		} finally {
			DBUtil.close(db);
		}
		
		processString(result);
	}

	public void cmd_assignroles() throws Exception {
		String templateId = getParamS("templateId", "");
		String roleName = getParamS("roleName", "");
		String inherit = getParamS("inherit", "");
		String isCreatee = getParamS("isCreatee", "");
		String isReply = getParamS("isReply", "");
		
		RoleAPI api = new RoleAPI(roleName);
		Long roleId = api.getRole().getRoleID();
		System.out.println("TemplateManagementConnectorActions : roleId : "+roleId);

		try {
			if (inherit.equalsIgnoreCase("false")) {
				Record rec = new Record("CTS", "CTS_TEMPLATE_RIGHTS");
				Hashtable ht = new Hashtable<>();
				ht.put("TEMPLATE_ID", templateId);
				ht.put("ROLE_ID", roleId);
				ht.put("CREATEE", !isCreatee.equalsIgnoreCase("null") ? isCreatee : 0);
				ht.put("REPLY", !isReply.equalsIgnoreCase("null") ? isReply : 0);
				rec.addRecord(ht, new UpdateLinksAndFT());
				rec.execute(new UpdateLinksAndFT());
			} else {
				DBUtil dbUtil = null;
				PreparedStatement rolesSt = null;
				ResultSet rolesRes = null;
				try{
					
				dbUtil = new DBUtil("CTS");
				String ROLEOrgQuery = null;
				
				
				StringBuilder query1 = new StringBuilder();

			
					ROLEOrgQuery = "WITH RESULT (ROLE_ID, PARENT_ROLE_ID) AS ( "+
							 "SELECT ROLE_ID, PARENT_ROLE_ID FROM CTS_ROLE_ORG_LAN WHERE PARENT_ROLE_ID =? "+
							 "UNION ALL "+
							 "SELECT T.ROLE_ID, T.PARENT_ROLE_ID FROM CTS_ROLE_ORG_LAN AS T JOIN RESULT ON RESULT.ROLE_ID = T.PARENT_ROLE_ID ) "+
							" SELECT * FROM RESULT  ";
					
					rolesSt = dbUtil.getConnection().prepareStatement(ROLEOrgQuery.toString());
					rolesSt.setString(1, roleId+"");
					rolesRes = rolesSt.executeQuery();
					
					while(rolesRes.next()) {
						
					String dkey =rolesRes.getString("ROLE_ID");
					Hashtable ht = new Hashtable<>();
					Record rec = new Record("CTS", "CTS_TEMPLATE_RIGHTS");
					ht.put("TEMPLATE_ID", templateId);
					ht.put("ROLE_ID", dkey);
					ht.put("CREATEE", !isCreatee.equalsIgnoreCase("null") ? isCreatee : 0);
					ht.put("REPLY", !isReply.equalsIgnoreCase("null") ? isReply : 0);
					rec.addRecord(ht, new UpdateLinksAndFT());
					rec.execute(new UpdateLinksAndFT());
				}
					
					String dkey =roleId+"";
					Hashtable ht = new Hashtable<>();
					Record rec = new Record("CTS", "CTS_TEMPLATE_RIGHTS");
					ht.put("TEMPLATE_ID", templateId);
					ht.put("ROLE_ID", dkey);
					ht.put("CREATEE", !isCreatee.equalsIgnoreCase("null") ? isCreatee : 0);
					ht.put("REPLY", !isReply.equalsIgnoreCase("null") ? isReply : 0);
					rec.addRecord(ht, new UpdateLinksAndFT());
					rec.execute(new UpdateLinksAndFT());
					
					
		
				} catch (Exception e) {
					e.printStackTrace();
					processString("failed");
				} finally {
					DBUtil.closePrepareStatement(rolesSt);
					DBUtil.closeRS(rolesRes);
					DBUtil.close(dbUtil);
				}
			}
			processString("success");
		} catch (Exception e) {
			e.printStackTrace();
			processString("failed");
		} 
	}

	public void cmd_deleterole() throws Exception {
		String id = getParamS("id", "");
		PreparedStatement ps = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			String sql = "delete from cts_template_rights where dkey = ?";
			ps = dbUtil.getConnection().prepareStatement(sql);
			ps.setString(1, id);
			ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(ps);
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}

	public static int getUploadMaxSize() {
		String UploadMaxSize = clsStaticData.getCoreParamString("UploadMaxSize", "524288000");
		return Integer.valueOf(UploadMaxSize);
	}

	private String getFileName(Part part) {
		for (String content : part.getHeader("content-disposition").split(";")) {
			if (content.trim().startsWith("filename"))
				return content.substring(content.indexOf("=") + 2, content.length() - 1);
		}
		return "test";
	}

	public void cmd_templatesnew() throws Exception {

		String documentCategory = getParamS("documentCategory", "");
		// if true mean create , if false mean reply
		String istemplate = getParamS("IsTemplate", "");
		String type = getParamS("Type", "");

		Template template = new Template();
		
		processJsonA(template.getTemplatesByCategoryAndPermissions(documentCategory,type,
				"true".equalsIgnoreCase(istemplate) ? true : false));
	}

	public void cmd_createletter() throws IOException, JSONException {
		JSONArray arr = new JSONArray();

		try {
			String metadataReq = getParamS("metadata", "");
			String documentCategoryId = getParamS("documentCategoryId", "");
			String templateView = getParamS("templateView", "");
			String documentId = getParamS("documentId", "");
			String transferId = getParamS("transferId", "");
			String folderTemplateId = getParamS("folderTemplateId", "");
			boolean MULTIPLE_LETTER = getParamB("MULTIPLE_LETTER", false);
			String recipientEntitiesCountS=getParamS("recipientEntitiesCount", "");
			int recipientEntitiesCount=0;
			if(recipientEntitiesCountS!=null && !recipientEntitiesCountS.isEmpty())
			{
				recipientEntitiesCount=Integer.parseInt(recipientEntitiesCountS);
			}
			JSONObject metadataJson = new JSONObject(metadataReq);
			Hashtable ht = new Hashtable<>();

			JSONArray mainMetadata = (JSONArray) metadataJson.get("main-section");

			for (int i = 0; i < mainMetadata.length(); i++) {
				JSONObject tableMetadata = mainMetadata.getJSONObject(i);
				String code = tableMetadata.getString("id");
				String value = !tableMetadata.isNull("value") ? tableMetadata.getString("value") : "";
				ht.put(code, value);
			}

			Template template = new Template();
			JSONObject objj =new JSONObject();
			
				 objj = template.generateLetter(ht, documentCategoryId, templateView, documentId, transferId,
						folderTemplateId, params,MULTIPLE_LETTER,recipientEntitiesCount);
		
			

			processJsonO(objj);

		} catch (Exception e) {
			e.printStackTrace();
			processJsonA(arr.put("failed"));
		}
	}

	public void cmd_createletterreply() throws IOException, JSONException {

		JSONArray arr = new JSONArray();

		try {
			String metadataReq = getParamS("metadata", "");
			String documentCategoryId = getParamS("documentCategoryId", "");
			String templateView = getParamS("templateView", "");
			String documentId = getParamS("documentId", "");
			String transferId = getParamS("transferId", "");
			String folderTemplateId = getParamS("folderTemplateId", "");
			String type = getParamS("type", "");
			boolean MULTIPLE_LETTER = getParamB("MULTIPLE_LETTER", false);
			String recipientEntitiesCountS=getParamS("recipientEntitiesCount", "");
			int recipientEntitiesCount=0;
			if(recipientEntitiesCountS!=null && !recipientEntitiesCountS.isEmpty())
			{
				recipientEntitiesCount=Integer.parseInt(recipientEntitiesCountS);
			}

			JSONObject metadataJson = new JSONObject(metadataReq);

			Map<String, String> metadata = new HashMap<String, String>();

			Hashtable ht = new Hashtable<>();

			JSONArray mainMetadata = (JSONArray) metadataJson.get("main-section");

			for (int i = 0; i < mainMetadata.length(); i++) {
				JSONObject tableMetadata = mainMetadata.getJSONObject(i);

				String code = tableMetadata.getString("id");
				String value = !tableMetadata.isNull("value") ? tableMetadata.getString("value") : "";
				ht.put(code, value);
				metadata.put(code, value);
			}

			Template template = new Template();
			JSONObject objj = template.generateletterReply(ht, documentCategoryId, templateView, documentId, transferId,
					folderTemplateId , type, params,MULTIPLE_LETTER,recipientEntitiesCount);

			processJsonO(objj);

		} catch (Exception e) {
			e.printStackTrace();
			processJsonA(arr.put("failed"));
		}
	}
}
