package es.cls.ctsc.objects;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.UUID;
import java.util.Vector;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Context;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.json.JSONArray;
import org.json.JSONObject;


import es.cls.ais.aisRight;
import es.cls.ais.security.right.impl.GenericDocRightChecker;
import es.cls.core.CoreService;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.search.sql.ESASQL.field;
import es.cls.core.search.sql.ESASQL.record;
import es.cls.core.search.sql.ESASQL.result;
import es.cls.core.security.right.Actor;
import es.cls.core.security.right.DocRightChecker;
import es.cls.core.security.right.RightItem;
import es.cls.core.security.right.Actor.ActorType;
import es.cls.core.security.right.DocRightChecker.Action;
import es.cls.core.security.right.DocRightChecker.ActionType;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tag.Tag;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.bookmark.BookmarkFiller;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.model.CTSBaseDocument;
import es.cls.ctsc.objects.model.CTSCESDocAPI;
import es.cls.ctsc.objects.model.CTSFollowUps;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.DocMapCSDOCS;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocAPIManager;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ESDocRevision;
import es.cls.doc.ESDocRevisionRights;
import es.cls.fld.Folder;
import es.cls.services.CTSCService;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.GETDOCS;


public class CTSTemplate extends ACTSDBObject {
	public static Boolean appearAll = false;
	public static   String VIEW_NAME = "VIEW_NAME";
	public static   String VIEW_ID = "VIEW_ID";

	public static final class Table {
		public static final String TableName = "CTS_DOCUMENT_CATEGORY";
		public static final String DKEY = "DKEY";
		public static final String CATEGORY_NAME = "CATEGORY_NAME";
	}

	public CTSTemplate() throws Exception {
		super(Table.TableName);

	}
	
	public static Boolean getAppearAll() {
		return appearAll;
	}
	public static void setAppearAll(Boolean appearAll) {
		CTSTemplate.appearAll = appearAll;
	}

	public static void setViewName(String view_name  ) {
		VIEW_NAME = view_name;
	}



	public static String getViewName() {
		return VIEW_NAME;
	}
	
	public static void setViewId(String vIEW_ID) {
		VIEW_ID = vIEW_ID;
	}
	
	public static String getViewId() {
		return VIEW_ID;
	}


	/**
	 * JMS
	 * @param eltRoot
	 * @throws Exception
	 */
	private void addDocuments(JSONArray eltRoot) throws Exception {
		
//		String roles = CurrentCTSPreferences.getUserDepartments();

		CTSCESDocAPI[] documents = ctsGetAttachedFiles();

		for (int k = 0; k < documents.length; k++) {

			String ext = documents[k].getDescription().substring(documents[k].getDescription().lastIndexOf("."));
			if (ext.toLowerCase().equals(".doc") || ext.toLowerCase().equals(".docx")) {
				String docname = documents[k].getDocName();
				String ID = documents[k].getId();
				JSONObject Jobj = new JSONObject();
				Jobj.put("IsFile", "true");
				Jobj.put("ID", this.getID());
				Jobj.put("Name", docname);
				Jobj.put("ParentId", "");
				Jobj.put("Path", documents[k].getDescription());
				Jobj.put("VIEW_NAME", getViewName());
				Jobj.put("VIEW_ID", getViewId());
				eltRoot.put(Jobj);
			}
		}
	}
	
	private void addDocuments(JSONArray eltRoot,boolean securityCheck) throws Exception {

		CTSCESDocAPI[] documents = ctsGetAttachedFiles(securityCheck);

		for (int k = 0; k < documents.length; k++) {

			String ext = documents[k].getDescription().substring(documents[k].getDescription().lastIndexOf("."));
			if (ext.toLowerCase().equals(".doc") || ext.toLowerCase().equals(".docx")) {
				String docname = documents[k].getDocName();
				String ID = documents[k].getId();
				JSONObject Jobj = new JSONObject();
				Jobj.put("IsFile", "true");
				Jobj.put("ID", this.getID());
				Jobj.put("Name", docname);
				Jobj.put("ParentId", "");
				Jobj.put("Path", documents[k].getDescription());
				Jobj.put("VIEW_NAME", getViewName());
				Jobj.put("VIEW_ID", getViewId());
				eltRoot.put(Jobj);
			}
		}
	}
	

	private void addDocuments(JSONArray eltRoot, String templateId) throws Exception {
		CTSCESDocAPI[] documents = ctsGetAttachedFiles();
		for (int k = 0; k < documents.length; k++) {
			if (this.getID().equalsIgnoreCase(templateId)) {
				File f = documents[k].getFile();
				if (f.exists()) {
					String ext = f.getName().substring(f.getName().lastIndexOf("."));
					if (ext.toLowerCase().equals(".doc") || ext.toLowerCase().equals(".docx")) {
						String docname = documents[k].getDocName();
						String getdocs = documents[k].getFile().getAbsolutePath();
						long size = documents[k].getLatestRevision().getFileSize();
						JSONObject Jobj = new JSONObject();
						Jobj.put("IsFile", "true");
						Jobj.put("Name", docname);
						Jobj.put("ParentId", "");
						Jobj.put("Path", getdocs);
						Jobj.put("TemplateId", templateId);
						eltRoot.put(Jobj);
					}
				}
			}
		}
	}

	private void addDocuments(JSONArray eltRoot, String templateId, String catName) throws Exception {
		CTSCESDocAPI[] documents = ctsGetAttachedFiles();
		for (int k = 0; k < documents.length; k++) {
			File f = documents[k].getFile();
			if (f.exists()) {
				String ext = f.getName().substring(f.getName().lastIndexOf("."));
				if (ext.toLowerCase().equals(".doc") || ext.toLowerCase().equals(".docx")) {
					String docname = documents[k].getDocName();
					String getdocs = documents[k].getFile().getAbsolutePath();
					long size = documents[k].getLatestRevision().getFileSize();
					JSONObject Jobj = new JSONObject();
					Jobj.put("IsFile", "true");
					Jobj.put("Name", docname);
					Jobj.put("ParentId", "");
					Jobj.put("Path", getdocs);
					Jobj.put("TemplateId", templateId);
					Jobj.put("CategoryName",  clsStaticData.transKeyWord(catName, "AR") );
					eltRoot.put(Jobj);
				}
			}
		}
	}
	/**
	 * JMS
	 * @return
	 * @throws Exception
	 */
	public CTSCESDocAPI[] ctsGetAttachedFiles() throws Exception {

		Vector<CTSCESDocAPI> esdocs = new Vector<CTSCESDocAPI>();
		TableDesc tdesc = new TableDesc(getDBName(), getTableName());

		ESDocRecordAPI record = null;

		if (tdesc.isNumeric(tdesc.getUKField())) {
			record = new ESDocRecordAPI(getDBName(), getTableName(), getID());
		}

		ESDoc[] docs = ESDoc.fromRecord(record, null);

		String usercode = CurrentESSession.getUserCode();
		boolean hasRight = getAppearAll();
		for (ESDoc doc : docs) {
			CTSCESDocAPI esdoc1 = new CTSCESDocAPI(doc);
			ESDocRevision latestRevison = doc.getLatestRevision();
			if (getAppearAll() == false) {
				hasRight = getCTSCOneRight(usercode, doc, ESDocAPI.RIGHT_VIEW, latestRevison);
			}

			if (hasRight == false) {
				hasRight = getCTSCOneRight(usercode, doc, ESDocAPI.RIGHT_UPDATE, latestRevison);
			}

			if (hasRight == true) {
				esdocs.add(esdoc1);

			}
		}
		return esdocs.toArray(new CTSCESDocAPI[0]);

	}
	
	public CTSCESDocAPI[] ctsGetAttachedFiles(boolean securityCheck) throws Exception {

		Vector<CTSCESDocAPI> esdocs = new Vector<CTSCESDocAPI>();
		TableDesc tdesc = new TableDesc(getDBName(), getTableName());

		ESDocRecordAPI record = null;

		if (tdesc.isNumeric(tdesc.getUKField())) {
			record = new ESDocRecordAPI(getDBName(), getTableName(), getID());
		}

		ESDoc[] docs = ESDoc.fromRecord(record, null);

		String usercode = CurrentESSession.getUserCode();
		boolean hasRight = getAppearAll();
		for (ESDoc doc : docs) {
			CTSCESDocAPI esdoc1 = new CTSCESDocAPI(doc);
			ESDocRevision latestRevison = doc.getLatestRevision();
			
			if (getAppearAll() == false && securityCheck ) 
			{
				hasRight = getCTSCOneRight(usercode, doc, ESDocAPI.RIGHT_VIEW, latestRevison);
				if(hasRight)
				{
					esdocs.add(esdoc1);
				}
			}
			else
			{
				esdocs.add(esdoc1);
			}
		}
		return esdocs.toArray(new CTSCESDocAPI[0]);

	}

	/**
	 * JMS
	 * 
	 * @param usercode
	 * @param doc
	 * @param rightValue
	 * @param latestRevison
	 * @return
	 */
	public boolean getCTSCOneRight(String usercode, ESDoc doc, String rightValue, ESDocRevision latestRevison) {
		boolean hasright = false; /*
									 * getOneRight(ESDocAPI.RIGHT_VIEW,
									 * usercode);
									 */

		if (usercode.compareTo(clsStaticData.getAdminUserCode()) == 0) {
			hasright = true;
		} else {
			try {
				ESDB esdb = new ESDB(latestRevison.getRecord());
				ActionType type = ActionType.fromName(rightValue);
				Action action = new Action(esdb, latestRevison.getURIGETDOCS(), usercode, type);
				String id = latestRevison.getId() + "-" + latestRevison.getRank();

				String sDocURI = GETDOCS.toURI(new DocMapCSDOCS(clsStaticData.dPortalDBName), id);

				hasright = isActionAllowed(action, sDocURI);
			} catch (ClassNotFoundException | InstantiationException | IllegalAccessException ex) {
				clsStaticData.tra.error(ex.getMessage(), ex);
			} catch (Exception e) {
				clsStaticData.tra.error(e.getMessage(), e);
			}
		}

		return hasright;
	}

	/**
	 * JMS
	 * 
	 * @param action
	 * @return
	 * @throws Exception
	 */
	public boolean isActionAllowed(Action action, String sDocURI) throws Exception {
		ServiceManager serviceManager = clsStaticData._serviceManager;
		Service service = serviceManager.getService(ServiceManager.serviceList.STR_AIS);
		aisRight rightManager = (aisRight) service.getRightManager();

		// if exclusive mode, default is false
		// if not exclusive mode, default is true
		boolean allowed = false;

		Actor actor = new Actor(Actor.ActorType.STR_USER, action.getUsercode());

		RightItem item = new RightItem(ServiceManager.serviceList.STR_AIS, RightItem.STR_DEFAULT_VALUE,
				RightItem.STR_DEFAULT_VALUE, RightItem.L_DEFAULT_VALUE, sDocURI, new Boolean(true), //
				action.getActionTypeName(), new Boolean(true));

		// if there is a right defined get it
		if (rightManager.existActorRight(actor, item) != -1) {
			allowed = true;
			// item.setRightValue(new Boolean(true));
			// allowed = rightManager.isActorRightTrue(actor, item);
		}
		return allowed;
	}

	public static JSONArray getTemplatesforAType(String category) throws Exception {
		CTSObjectsFactory<CTSTemplate> fct = new CTSObjectsFactory<CTSTemplate>(CTSTemplate.class,
				CTSTemplate.Table.TableName);
		ObjectList<CTSTemplate> lst = fct.list("SELECT * FROM " + CTSTemplate.Table.TableName + " WHERE "
				+ category.toUpperCase() + "='true' AND IS_DYNAMIC ='false'");

		JSONArray Jarray=new JSONArray();
		
		for (CTSTemplate t : lst) {
			Hashtable<String,Object> templateHashTable = t.getAttributes();
			Object appearAll = templateHashTable.get("APPEAR_ALL");
			String  view_name = (String) templateHashTable.get("VIEW_NAME");
			 setViewName(view_name);
			 TableDesc tableDesc = new TableDesc("CTS",view_name);
			 setViewId(tableDesc.getTableKey());

			if(appearAll !=  null && appearAll.equals("true")){
				setAppearAll(true);
			}else{
				setAppearAll(false);		
			}
			t.addDocuments(Jarray);	
		}
		return Jarray;
	}

	public static JSONArray getTemplatesforATypeNew(String category, String istemplate) throws Exception {
		CTSObjectsFactory<CTSTemplate> fct = new CTSObjectsFactory<CTSTemplate>(CTSTemplate.class,
				CTSTemplate.Table.TableName);
		
		String roleName = CurrentESSession.getAttributeString("ctsDepartment", "");
		boolean security = false;
		
		StringBuffer sb = new StringBuffer();
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		
		sb.append(" SELECT distinct cd.* FROM "+ctsSchema+".CTS_DOCUMENT_CATEGORY cd , "+portalSchema+".csdocs cs ");
		sb.append(" where  cs.recordkey = cd.dkey  and cd."+category.toUpperCase()+" ='true' AND cd.IS_DYNAMIC ='false' AND cd.IS_TEMPLATE='" + istemplate + "'  "
				+ "and CS.TABLENAME='CTS_DOCUMENT_CATEGORY' and  ('getdocs:///DocMapCSDOCS.dPortal/'||cs.dkey||'-1' in  ");
		sb.append(" (select r_suppid from "+portalSchema+".csright_ais ca where ca.R_ACTORTYPE = 'role'  ");
		sb.append(" and ca.r_actor = '"+roleName+"' and ca.r_value = 'true' and ca.R_RULENAME = 'DOCUMENT.READ')  or cd.appear_all = 'true')");
		ObjectList<CTSTemplate> lst = fct.list(sb.toString());
//		ObjectList<CTSTemplate> lst = fct.list("SELECT * FROM " + CTSTemplate.Table.TableName + " WHERE "
//				+ category.toUpperCase() + "='true' AND IS_DYNAMIC ='false' AND IS_TEMPLATE='" + istemplate + "'");

		JSONArray Jarray=new JSONArray();
		
		for (CTSTemplate t : lst) {
			Hashtable<String,Object> templateHashTable = t.getAttributes();
			Object appearAll = templateHashTable.get("APPEAR_ALL");
			String  view_name = (String) templateHashTable.get("VIEW_NAME");
			 setViewName(view_name);
			 TableDesc tableDesc = new TableDesc("CTS",view_name);
			 setViewId(tableDesc.getTableKey());

			if(appearAll !=  null && appearAll.equals("true")){
				setAppearAll(true);
			}else{
				setAppearAll(false);		
			}
				t.addDocuments(Jarray,security);

		}
		return Jarray;
	}
	
	// mfd - get dynamic template
	public static JSONArray getDynamicTemplatesforAType(String category,String status) throws Exception {
		CTSObjectsFactory<CTSTemplate> fct = new CTSObjectsFactory<CTSTemplate>(CTSTemplate.class, CTSTemplate.Table.TableName);
		ObjectList<CTSTemplate> lst;
		/*if(category.equalsIgnoreCase("internal") && status.equalsIgnoreCase("inbox")){
			lst = fct.list("SELECT * FROM "+CTSTemplate.Table.TableName+" WHERE "+category.toUpperCase()+"='true' AND IS_DYNAMIC ='true' AND IS_MIGRATED = 'true' and IS_ISO_TEMPLATE = '"+CurrentESSession.getAttribute("IS_ISO_TEMPLATE")+"'");
		}else{
			lst = fct.list("SELECT * FROM "+CTSTemplate.Table.TableName+" WHERE "+category.toUpperCase()+"='true' AND IS_DYNAMIC ='true' and IS_ISO_TEMPLATE = '"+CurrentESSession.getAttribute("IS_ISO_TEMPLATE")+"'");
		}*/
		
		if(category.equalsIgnoreCase("internal") && status.equalsIgnoreCase("inbox")){
			lst = fct.list("SELECT * FROM "+CTSTemplate.Table.TableName+" WHERE Category_name like 'Template_Internal'");
		}else{
			lst = fct.list("SELECT * FROM "+CTSTemplate.Table.TableName+" WHERE Category_name like 'Template_Internal'");
		}
		JSONArray Jarray=new JSONArray();
//		int a = 0;
		for (CTSTemplate t : lst) {
			//related template
			Hashtable<String,Object> templateHashTable = t.getAttributes();
			Object templateId = templateHashTable.get("DKEY");
			//Object appearAll = templateHashTable.get("APPEAR_ALL");
			//if(appearAll.equals("true")){
				setAppearAll(true);
			//}else{
			//	setAppearAll(false);		
		//	}
			t.addDocuments(Jarray,templateId.toString(),templateHashTable.get("CATEGORY_NAME").toString());
//			t.addDocuments(Jarray);
//			JSONObject Jobj = new JSONObject();
//			Jobj.put("IsFile", "true");
//			Jobj.put("Name", a);
//			Jobj.put("ParentId", "");
//			Jobj.put("Path", "");
//			Jobj.put("TemplateId", templateId);
//			Jarray.put(Jobj);
//			a++;
		}
		return Jarray;
	}
	// related template
	public static JSONArray getTemplatesByID(String templateId) throws Exception {
		CTSObjectsFactory<CTSTemplate> fct = new CTSObjectsFactory<CTSTemplate>(CTSTemplate.class, CTSTemplate.Table.TableName);
		ObjectList<CTSTemplate> lst = fct.list("SELECT * FROM "+CTSTemplate.Table.TableName+" WHERE DKEY = '"+templateId+"'");
JSONArray Jarray=new JSONArray();
		
		for (CTSTemplate t : lst) {
			Hashtable<String,Object> templateHashTable = t.getAttributes();
			Object appearAll = templateHashTable.get("APPEAR_ALL");
			if(appearAll !=  null && appearAll.equals("true")){
				setAppearAll(true);
			}else{
				setAppearAll(false);		
			}
			if (templateId == null || templateId.equals(""))
				t.addDocuments(Jarray);
			else
				t.addDocuments(Jarray, templateId);
		}
		return Jarray;
	}
	
	//daf
	public static void UpdateTemplates(String data) throws Exception {
		
		JSONObject jsonObject = new JSONObject(data);
		String documentId = jsonObject.getJSONObject("document").getString("DocumentId");
		
		Folder f = new Folder(documentId);
		
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();
		String docName = "";
		
		try {
			if(CurrentESSession.getUserCode().equals(f.getStringAttribute("CREATED_BY"))){
	               
	        	   Attachment attachTemplURI = new Attachment();
	        	   List<Attachment> listAttachTemplURI = attachTemplURI.getTemplateURI(documentId);
	        	   if(listAttachTemplURI.size() > 0)
	        	   {
	        		   Attachment a= new Attachment();
	        		   a = listAttachTemplURI.get(0);
	        		   if(Attachment.checkUpdatable(a)){
	        			   ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname,Attachment.Table.TableName, a.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
	        			   String templateUri = a.getStringAttribute("TEMPLATE_URI", "");
	        			   GETDOCS docuri = new GETDOCS(templateUri);
	        			   File file = docuri.getFileObject();
	        			   HashtableParams allparams = new HashtableParams();
	        			   allparams.putAll(f.getAttributes());
//	        			   if (f.getItems().length > 0) {
//	        				   allparams.putAll(f.getMasterItem().getAttributes());
//	        			   }
	        			   for (ESDocAPI docSrc : srcdocs) /* one document existing */
	        			   {
	        				   docName = docSrc.getLatestRevision().getDocName();
	        			   }
	        			   BookmarkFiller bf = new BookmarkFiller(file);
	        			   //added for the new bookmarks filling ~MHA
	        			   allparams = new CTSBookmarks().returnParams(allparams, f.getStringAttribute("TYPE"));
	        			   File result = bf.fillBookmarks(allparams);
	        			   ESDocParams docparams = new ESDocParams(result);
	        			   docparams.setDocName(docName);
	        			   
	        			   ESDocAPI[] files= a.getAttachedFiles();
	        			   if(files.length==0){
	        				   a.attach(docparams);
	        			   }else{
	        				   files[0].lock();
	        				   files[0].addRevision(docparams);
	        				   files[0].unlock();
	        			   }
	        			   result.delete();
	        		   }
	        	   }
	        }
		} catch (Exception e) {
			e.printStackTrace();
			throw new ServletException("Updating document failed", e);	
		}
 }
	
	
//daf
	public static void UpdateTemplatesByDocId(String documentId) throws Exception {
		
		Folder f = new Folder(documentId);
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();
		String docName = "";
		
		try {
			if(CurrentESSession.getUserCode().equals(f.getStringAttribute("CREATED_BY"))){
	               
	        	   Attachment attachTemplURI = new Attachment();
	        	   List<Attachment> listAttachTemplURI = attachTemplURI.getTemplateURI(documentId);
	        	   if(listAttachTemplURI.size() > 0)
	        	   {
	        		   Attachment a= new Attachment();
	        		   a = listAttachTemplURI.get(0);
	        		   ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname,Attachment.Table.TableName, a.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
	        		   String templateUri = a.getStringAttribute("TEMPLATE_URI", "");
	        		   GETDOCS docuri = new GETDOCS(templateUri);
	        		   File file = docuri.getFileObject();
	        		   HashtableParams allparams = new HashtableParams();
	        		   allparams.putAll(f.getAttributes());
//	        		   if (f.getItems().length > 0) {
//	                       allparams.putAll(f.getMasterItem().getAttributes());
//	                   }
	        		   for (ESDocAPI docSrc : srcdocs) /* one document existing */
					   {
	        			   docName = docSrc.getLatestRevision().getDocName();
					   }
	        		   BookmarkFiller bf = new BookmarkFiller(file);
	        		   //added for the new bookmarks filling ~MHA
	        		   allparams = new CTSBookmarks().returnParams(allparams, f.getStringAttribute("TYPE"));
	                   File result = bf.fillBookmarks(allparams);
	                   ESDocParams docparams = new ESDocParams(result);
	                   docparams.setDocName(docName);
	                   
	                   ESDocAPI[] files= a.getAttachedFiles();
	                   if(files.length==0){
	                         a.attach(docparams);
	                   }else{
	                	     files[0].lock();
	                         files[0].addRevision(docparams);
	                         files[0].unlock();
	                   }
	                   result.delete();
	        	   }
	        }
		} catch (Exception e) {
			e.printStackTrace();
			throw new ServletException("Updating document failed", e);	
		}
 }
	
	//daf
	public static void UpdateTemplatesManually(String documentId, JSONArray keys, JSONArray values) throws Exception {
		
		Folder f = new Folder(documentId);
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();
		String docName = "";

		
//		Hashtable<String, String> folderRecod = new Hashtable<String, String>();
//		SqlTool.selectOneRecordToMap("CTS", "select * from CSFOLDER where dkey ="+documentId, folderRecod);
		
//		CTSObjectsFactory<CTSFolder> fct = new CTSObjectsFactory<CTSFolder>(CTSFolder.class, CTSFolder.Table.TableName);
//		ObjectList<CTSFolder> lst = fct.list("SELECT * FROM "+CTSFolder.Table.TableName+" WHERE DKEY = "+documentId);
//		CTSFolder csFolder = lst.get(0);
//		for (CTSFolder f : lst) {
//			//f.adD(Jarray);
//		}
		HashtableParams folderRecod = new HashtableParams();
		List<DBUtil.Field> lf = new ArrayList<DBUtil.Field>();
		lf.add(new DBUtil.Field("SOURCE"));
		lf.add(new DBUtil.Field("TARGET"));
		ESASQL objSearch = new ESASQL();
		TableDesc tdesc = new TableDesc("CTS", "CSFOLDER");
		result res = objSearch.SQL(tdesc, "SELECT * FROM "+tdesc.getDBTable()+" WHERE DKEY = "+documentId, lf);
		res.records().get(0);
		
		
//		ObjectList<T> result = new ObjectList<>();
//		ESASearch objSearch = new ESASearch();
//		TableDesc tdesc = new TableDesc(_dbname, _tableName);
//		result res = objSearch.SQLQuery(null, tdesc, sSQLQuery, tdesc.getAllFields(), 1, -1, true);
		for (record r : res.records()) {
			for (int i = 0; i < r.fields().size(); i++) {
				field fe = r.fields().get(i);
				folderRecod.put(fe.fieldName(), fe.fieldValue());
			}
		}
		
		try {
			if(CurrentESSession.getUserCode().equals(f.getStringAttribute("CREATED_BY"))){
	               
	        	   Attachment attachTemplURI = new Attachment();
	        	   List<Attachment> listAttachTemplURI = attachTemplURI.getTemplateURI(documentId);
	        	   if(listAttachTemplURI.size() > 0)
	        	   {
	        		   Attachment a= new Attachment();
	        		   a = listAttachTemplURI.get(0);
	        		   a.setAttribute(Attachment.Table.UPDATABLE, "false");
	        		   a.save();
	        		   ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname,Attachment.Table.TableName, a.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
	        		   String templateUri = a.getStringAttribute("TEMPLATE_URI", "");
	        		   GETDOCS docuri = new GETDOCS(templateUri);
	        		   File file = docuri.getFileObject();
	        		   HashtableParams allparams = new HashtableParams();
//	        		   allparams.putAll(f.getAttributes());
	        		   allparams = folderRecod;
	        		   //allparams.putAll(csFolder.getAttributes());
//	        		   if (f.getItems().length > 0) {
//	                       allparams.putAll(f.getMasterItem().getAttributes());
//	                   }
	        		   //Add missing bookmarks
	        		   for(int i=0 ; i<keys.length() ; i++){
	        			   String fieldName = CTSBookmarks.returnBookmarkValue(keys.getString(i), f.getStringAttribute("TYPE"));
	        			   if(allparams.containsKey(fieldName)){
	        				   allparams.remove(fieldName);
	        			   }
	        			   allparams.add(fieldName, values.getString(i));
	        		   }
	        		   
	        		   for (ESDocAPI docSrc : srcdocs) /* one document existing */
					   {
	        			   docName = docSrc.getLatestRevision().getDocName();
					   }
	        		   BookmarkFiller bf = new BookmarkFiller(file);
	        		   //added for the new bookmarks filling ~MHA
	        		   allparams = new CTSBookmarks().returnParams(allparams, f.getStringAttribute("TYPE"));
	                   File result = bf.fillBookmarks(allparams);
                   	   ESDocParams docparams = new ESDocParams(result);
                   	   String ext = docName.substring(docName.lastIndexOf("."));
                   	   if (ext.equalsIgnoreCase(".doc") || ext.equalsIgnoreCase(".docx")) {
                   		   docName = docName.replace(ext, ".pdf");
                   	   }
	                   docparams.setDocName(docName);
	                   String attachName = a.getAttribute(Attachment.Table.ATTACH_NAME).toString();
	                   String attachExt = attachName.substring(attachName.lastIndexOf("."));
	               	   if (attachExt.equalsIgnoreCase(".doc") || attachExt.equalsIgnoreCase(".docx")) {
	               		   attachName = attachName.replace(attachExt, ".pdf");
	                       a.setAttribute(Attachment.Table.ATTACH_NAME, attachName);
	            		   a.save();
	               	   }
	                   
	                   ESDocAPI[] files= a.getAttachedFiles();
	                   if(files.length==0){
	                         a.attach(docparams);
	                   }else{
	                	     files[0].lock();
	                         files[0].addRevision(docparams);
	                         files[0].unlock();
	                   }
	                   result.delete();
	        	   }
	        }
		} catch (Exception e) {
			e.printStackTrace();
			throw new ServletException("Updating document failed", e);	
		}
 }
	
	//daf
	public static void UpdateTemplatesManuallyFromTransfer(String documentId, JSONArray keys, JSONArray values, Attachment a) throws Exception {
		
		Folder f = new Folder(documentId);
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();
		String docName = "";
//		List<DBUtil.Field> lf = new ArrayList<DBUtil.Field>();
//		lf.add(new DBUtil.Field("SOURCE"));
//		CTSObjectsFactory<CTSFolder> fct = new CTSObjectsFactory<CTSFolder>(CTSFolder.class, CTSFolder.Table.TableName);
//		ObjectList<CTSFolder> lst = fct.list("SELECT * FROM "+CTSFolder.Table.TableName+" WHERE DKEY = "+documentId,lf);
//		CTSFolder csFolder = lst.get(0);
		//JSONArray Jarray=new JSONArray();
//		for (CTSFolder f : lst) {
//			f.adD(Jarray);
//		}
		
//		Hashtable<String, String> folderRecod = new Hashtable<String, String>();
//		SqlTool.selectOneRecordToMap("CTS", "select * from CSFOLDER where dkey ="+documentId, folderRecod);

		HashtableParams folderRecod = new HashtableParams();
		List<DBUtil.Field> lf = new ArrayList<DBUtil.Field>();
		//lf.add(new DBUtil.Field("SOURCE"));
		//lf.add(new DBUtil.Field("TARGET"));
		ESASQL objSearch = new ESASQL();
		TableDesc tdesc = new TableDesc("CTS", "CSFOLDER");
		result res = objSearch.SQL(tdesc, "SELECT * FROM "+tdesc.getDBTable()+" WHERE DKEY = "+documentId, lf);
		res.records().get(0);
		
		
//		ObjectList<T> result = new ObjectList<>();
//		ESASearch objSearch = new ESASearch();
//		TableDesc tdesc = new TableDesc(_dbname, _tableName);
//		result res = objSearch.SQLQuery(null, tdesc, sSQLQuery, tdesc.getAllFields(), 1, -1, true);
		for (record r : res.records()) {
			for (int i = 0; i < r.fields().size(); i++) {
				field fe = r.fields().get(i);
				folderRecod.put(fe.fieldName(), fe.fieldValue());
			}
		}

		try {
//			if(CurrentESSession.getUserCode().equals(f.getStringAttribute("CREATED_BY"))){ /*generate template sent closed*/
	               
        		   a.setAttribute(Attachment.Table.UPDATABLE, "false");
        		   a.save();
        		   ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname,Attachment.Table.TableName, a.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
        		   String templateUri = a.getStringAttribute("TEMPLATE_URI", "");
        		   GETDOCS docuri = new GETDOCS(templateUri);
        		   File file = docuri.getFileObject();
        		   HashtableParams allparams = new HashtableParams();
//        		   allparams.putAll(f.getAttributes());
        		   allparams = folderRecod;
//        		   allparams.putAll(csFolder.getAttributes());
//        		   if (f.getItems().length > 0) {
//                       allparams.putAll(f.getMasterItem().getAttributes());
//                   }
        		   //Add missing bookmarks
        		   for(int i=0 ; i<keys.length() ; i++){
        			   String fieldName = CTSBookmarks.returnBookmarkValue(keys.getString(i), f.getStringAttribute("TYPE"));
        			   if(allparams.containsKey(fieldName)){
        				   allparams.remove(fieldName);
        			   }
        			   allparams.add(fieldName, values.getString(i));
        		   }
        		   
        		   for (ESDocAPI docSrc : srcdocs) /* one document existing */
				   {
        			   docName = docSrc.getLatestRevision().getDocName();
				   }
        		   BookmarkFiller bf = new BookmarkFiller(file);
        		   //added for the new bookmarks filling ~MHA
        		   allparams = new CTSBookmarks().returnParams(allparams, f.getStringAttribute("TYPE"));
                   File result = bf.fillBookmarks(allparams);
                   //call the webservice 
                   String usingIISService = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "UsingIISService", "");
        	
                   
                   ESDocParams docparams=null;
                   
                   if(usingIISService.equalsIgnoreCase("yes")){
/*                	  	System.out.println("OUTPUTPDF Convertingggggggggg:  ");
           		ConvertDocToPDFLocator loc  = new ConvertDocToPDFLocator();
           		
           		byte[] fileBytes=FileUtils.readFileToByteArray(result);
           		System.out.println("Sending bytesssssssssssssssssssss:  "+fileBytes.length+"    "+fileBytes.toString());
           		byte[] newFile = loc.getConvertDocToPDFSoap().convertDocxToPdf(fileBytes);
           		
           	System.out.println("OUTPUTPDF issssssssssssssssssssssssssssssss:  "+newFile.length+"    "+newFile.toString());
           			
           			
           		
           		
           		String newFilenameBase = "dotnetConvertedPdf" + UUID.randomUUID().toString();
			   String newFilename = newFilenameBase + ".pdf";	
				
				String pathhh = result.getAbsolutePath();
				
			
				  String array1[]= pathhh.split("tmp");
			String filePath=	array1[0]+"tmp\\";
				
				File pdfConvertedFile = new File(filePath,newFilename);
				
           		
           		
           		FileUtils.writeByteArrayToFile(pdfConvertedFile, newFile);
           		
           		
           		
          
                    docparams = new ESDocParams(pdfConvertedFile);
                    
           		*/
           		
                   }else{
                	   
                	   docparams = new ESDocParams(result);
                	   
                   }
                   
                   //docparams.setDocName(docName);
                   String ext = docName.substring(docName.lastIndexOf("."));
					/*
					 * if (ext.equalsIgnoreCase(".doc") || ext.equalsIgnoreCase(".docx")) { docName
					 * = docName.replace(ext, ".pdf"); }
					 */
                  docparams.setDocName(docName);
                  String attachName = a.getAttribute(Attachment.Table.ATTACH_NAME).toString();
                  String attachExt = attachName.substring(attachName.lastIndexOf("."));
					/*
					 * if (attachExt.equalsIgnoreCase(".doc") ||
					 * attachExt.equalsIgnoreCase(".docx")) { attachName =
					 * attachName.replace(attachExt, ".pdf");
					 * a.setAttribute(Attachment.Table.ATTACH_NAME, attachName); a.save(); }
					 */
        		   a.save();
                   ESDocAPI[] files= a.getAttachedFiles();
                   if(files.length==0){
                         a.attach(docparams);
                   }else{
                	     files[0].lock();
                         files[0].addRevision(docparams);
                         files[0].unlock();
                   }
                   result.delete();
//	        }
		} catch (Exception e) {
			e.printStackTrace();
			throw new ServletException("Updating document failed", e);	
		}
 }
	
	public static String getfolderViewforTemplate(String trmplateID) throws Exception{
		
		String VIEW_NAME ="";
		String query="SELECT VIEW_NAME FROM "+CTSTemplate.Table.TableName+" WHERE dkey="+trmplateID;
		
		
		DBUtil db 				= null;
		ResultSet rs 			= null;
		try {
		
			db 				= new DBUtil("CTS");
			rs 			= db.execQuery(query);
			
			while(rs.next())
			{
				
				 VIEW_NAME  = rs.getString("VIEW_NAME");
				
			}
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		
		return VIEW_NAME;
	}
}
