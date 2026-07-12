package es.cls.ctsc.MOE.apps.ctsc.src.es.cls.ctsc.objects;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import com.aspose.cells.Workbook;
import com.aspose.cells.WorksheetCollection;
import com.aspose.pdf.Image;
import com.aspose.pdf.Page;
import com.aspose.pdf.PageCollection;
import com.aspose.pdf.PageSize;
import com.aspose.pdf.Rectangle;
import com.aspose.pdf.facades.PdfPageEditor;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESSimpleDateFormat;
//import es.cls.ctsc.MOE.apps.MOMRA.src.es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.AttachementHide;
import es.cls.ctsc.objects.Correspondence;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRevision;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;

public class Attachment
  extends ACTSDBObject
{
  public Attachment()
    throws Exception
  {
    super("CTS_ATTACHMENT");
  }
  
  public Attachment(String id)
    throws Exception
  {
    super("CTS_ATTACHMENT", id);
  }
  
  
  // here where it's filling ipad attachments
  public List<Attachment> getClassificationAttachements(String foldId, String transferId,String sUserCode)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql="";
    if(!"m.alhogail".equalsIgnoreCase(sUserCode)) {
     sql = " select * from CTS_ATTACHMENT where FOLDER_ID = '" + 
      foldId + 
     // "and " + "TAG" + " is null " + 
      "'  and " + "ATTACH_TYPE" + " = 'A' and TAG !='99S'" + 
      " and ( " + "TRANSFER_ID" + " is null or " + "TRANSFER_ID" + " = " + transferId + " ) " + 
      " and " + "DKEY" + " not in (select " + "ATTACHEMENT_ID" + " from " + "CTS_ATTACHMENT_HIDE" + " where " + "TRANSFER_ID" + " <= " + transferId + " and " + "FOLDER_ID" + " = " + foldId + ")";
    }else {
    	
    	sql = " select * from CTS_ATTACHMENT where FOLDER_ID = '" + 
    		      foldId + 
    		     // "and " + "TAG" + " is null " + 
    		      "'  and " + "ATTACH_TYPE" + " = 'A' and TAG !='99S' and TAG ='4S'" + 
    		      " and ( " + "TRANSFER_ID" + " is null or " + "TRANSFER_ID" + " = " + transferId + " ) " + 
    		      " and " + "DKEY" + " not in (select " + "ATTACHEMENT_ID" + " from " + "CTS_ATTACHMENT_HIDE" + " where " + "TRANSFER_ID" + " <= " + transferId + " and " + "FOLDER_ID" + " = " + foldId + ")";
    }
    List<Attachment> att = fct.list(sql);
    return att;
  }
  
  public List<Attachment> getClassificationAttachements(String foldId, String transferId)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    
    String sql = " select * from CTS_ATTACHMENT where FOLDER_ID = '" + 
      foldId + 
     // "and " + "TAG" + " is null " + 
      "'  and " + "ATTACH_TYPE" + " = 'A' and TAG !='99S'" + 
      " and ( " + "TRANSFER_ID" + " is null or " + "TRANSFER_ID" + " = " + transferId + " ) " + 
      " and " + "DKEY" + " not in (select " + "ATTACHEMENT_ID" + " from " + "CTS_ATTACHMENT_HIDE" + " where " + "TRANSFER_ID" + " <= " + transferId + " and " + "FOLDER_ID" + " = " + foldId + ")";
    List<Attachment> att = fct.list(sql);
    return att;
  }
  
  public List<Attachment> getattachmentByFileID(String fileId, String foldId,String fileName) throws Exception {
	  CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
	  String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '" + foldId + "' and DKEY = "+fileId;
	  List<Attachment> att = fct.list(sql);
	  return att;
	 }
//changed by mahmoud abdelsattar for new IPAD 
  public List<Attachment> getAttachementRecByTag(String foldId, String transferId, String tag)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    transferId = transferId == null || transferId.isEmpty()   ? "''" : transferId;
    foldId = foldId.isEmpty() ? "''" : foldId;
    
    String sql = " select * from CTS_ATTACHMENT where FOLDER_ID = '" + 
      foldId + 
      "' and " + "TAG" + " = '" + tag + 
      "' and " + "ATTACH_TYPE" + " = 'A' " + 
      " and ( " + "TRANSFER_ID" + " is null or " + "TRANSFER_ID" + " = " + transferId + " ) " + 
      " and " + "DKEY" + " not in (" + 
      "select " + "ATTACHEMENT_ID" + " from " + "CTS_ATTACHMENT_HIDE" + " where " + "TRANSFER_ID" + " <= " + transferId + " and " + "FOLDER_ID" + " = " + foldId + ")";
    List<Attachment> att = fct.list(sql);
    return att;
  }
//changed by mahmoud abdelsattar for new IPAD
  public List<Attachment> getAttachementRecByTagForTree(String foldId, String transferId, String tag)
		    throws Exception
		  {
		    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
		    transferId = transferId == null || transferId.isEmpty() ? "' '" : transferId;
		    foldId = foldId.isEmpty() ? "' '" : foldId;
		    
		    String sql = " select * from CTS_ATTACHMENT where FOLDER_ID = '" + 
		      foldId + 
		      "' and " + "TAG" + " = '" + tag + 
		      "' and " + "ATTACH_TYPE" + " = 'A' " + 
		      
		      " and " + "DKEY" + " not in (" + 
		      "select " + "ATTACHEMENT_ID" + " from " + "CTS_ATTACHMENT_HIDE" + " where " + "TRANSFER_ID" + " <= " + transferId + " and " + "FOLDER_ID" + " = " + foldId + ")";
		    List<Attachment> att = fct.list(sql);
		    return att;
		  }
  
  public List<Attachment> getAttachementRecByTransfer(String foldId, String transfId)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and " + "ATTACH_TYPE" + " = 'A' ";
    if (transfId != "") {
      sql = sql + " and " + "TRANSFER_ID" + " = '" + transfId + "'";
    } else {
      sql = sql + " and " + "TRANSFER_ID" + " is null ";
    }
    List<Attachment> att = fct.list(sql);
    return att;
  }
  
  public List<Attachment> getAttachementByFoldId(String foldId, String transfId)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and (" + "TRANSFER_ID" + 
      " is null or " + "TRANSFER_ID" + " = " + transfId + " ) and " + "ATTACH_TYPE" + " = 'A' ";
    List<Attachment> att = fct.list(sql);
    return att;
  }
  
  // Called to get all attachement for specific folderId and transfer id /
	public List<Attachment> getAttachementByFoldIdOnly(String foldId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '" + foldId + "' order by dkey asc";
		List<Attachment> att = fct.list(sql);
		return att;
	}
	public List<Attachment> getNormalAttachementByFoldIdOnly(String foldId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where "+Attachment.Table.TAG+" in ('1S','2S') and " + Attachment.Table.FOLDERID + " = '" + foldId + "' order by dkey asc";
		List<Attachment> att = fct.list(sql);
		return att;
	}
  public List<Attachment> getTemplateURI(String foldId)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and " + "TEMPLATE_URI" + " is not null ";
    List<Attachment> att = fct.list(sql);
    return att;
  }
  
  public Element getSecurityAttachementByTransferId(String transfId)
    throws Exception
  {
    ESSimpleDateFormat sdftime = new ESSimpleDateFormat("HH:mm:ss");
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    AttachementHide AH = new AttachementHide();
    String sql = "select c.*  from CTS_ATTACHMENT c where FOLDER_ID in (select FOLDER_ID from CTS_FOLDER_TRANSFER where TRANSFER_ID = " + 
    

      transfId + ") and (" + "TRANSFER_ID" + " is null or " + "TRANSFER_ID" + " = " + transfId + 
      " ) and " + "ATTACH_TYPE" + " = 'A' " + 
      " and " + "DKEY" + " not in (select " + "ATTACHEMENT_ID" + " from " + "CTS_ATTACHMENT_HIDE" + " where " + "TRANSFER_ID" + " <= " + transfId + 
      " and " + "FOLDER_ID" + " = c." + "FOLDER_ID" + ")";
    
    List<Attachment> att = fct.list(sql);
    Element eltRoot = new Element("Attachements");
    for (int z = 0; z < att.size(); z++)
    {
      Element eltAtt = new Element("Attachement");
      Attachment a = (Attachment)att.get(z);
      ESDocAPI[] api = a.getAttachedFiles();
      ESDocRevision rev = api[0].getLatestRevision();
      
      Element elAttId = new Element("attachId");
      elAttId.setText(a.getID());
      eltAtt.addContent(elAttId);
      
      Element elId = new Element("fileRevId");
      elId.setText(rev.getId());
      eltAtt.addContent(elId);
      
      Element elName = new Element("fileName");
      elName.setText(rev.getDocName());
      eltAtt.addContent(elName);
      
      Element elUser = new Element("fileUser");
      elUser.setText(rev.getUser());
      eltAtt.addContent(elUser);
      
      Element elCreationDate = new Element("fileCreationDate");
      elCreationDate.setText(sdftime.format(rev.getCreationDate()));
      eltAtt.addContent(elCreationDate);
      
      Element elUri = new Element("fileGetDoc");
      elUri.setText(rev.getURIGETDOCS().toString());
      eltAtt.addContent(elUri);
      
      Element elPath = new Element("filePath");
      elPath.setText(rev.getDocPath());
      eltAtt.addContent(elPath);
      
      Element elOwner = new Element("fileOwner");
      elOwner.setText(a.getAttribute("ATTACH_OWNER").toString());
      eltAtt.addContent(elOwner);
      
      Element hidden = new Element("hidden");
      if (AH.checkIfHidden(a.getID()).booleanValue()) {
        hidden.setText(rev.getDocPath());
      } else {
        hidden.setText("");
      }
      eltAtt.addContent(hidden);
      
      eltRoot.addContent(eltAtt);
    }
    return eltRoot;
  }
  
  public List<Attachment> getCorrespondenceAttachements(String foldId)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and " + "ATTACH_TYPE" + " = 'C' AND TAG !='99S' ";
    List<Attachment> att = fct.list(sql);
    return att;
  }
  public List<Attachment> getCorrespondenceAttachements(String foldId,String usercode,Element elem)  throws Exception
		  {
	  String tagName = elem.getAttributeValue("id", "");
		    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
		    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and " + " TAG !='99S' and TAG = '"+tagName+"'";
		    List<Attachment> att = fct.list(sql);
		    return att;
		  }
  
  
  public List<Attachment> getCorrespondenceAttachements(String foldId,String usercode)
		    throws Exception
		  {
	  if(usercode.equalsIgnoreCase("m.alhogail")) {
		    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
		    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "'  AND TAG !='99S'  and  TAG ='4S'";
		    List<Attachment> att = fct.list(sql);
		    return att;
	  }else {
		  
		  CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
		    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and " + "ATTACH_TYPE" + " = 'C' AND TAG !='99S' ";
		    List<Attachment> att = fct.list(sql);
		    return att;
	  }
		  }
  
  
  public void addFile(String token, String folderId, String name, String documentId, ESDocParams ESdocparams, String attachtype, Boolean isTemplate)
  {
    try
    {
      setAttribute("ATTACH_NAME", name);
      
      setAttribute("FOLDER_ID", Integer.valueOf(Integer.parseInt(documentId)));
      
      setAttribute("TAG", folderId);
      setAttribute("ATTACH_TYPE", attachtype);
      setAttribute("SERVICE_TYPE",29);
      setAttribute("ROLEKEY", CurrentESSession.getAttributeString("ctsDepartmentID", ""));
      ESdocparams.getDestURI().toString();
      CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
      String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + documentId + "' and " + "TAG" + " = '" + folderId + "' and " + "ATTACH_NAME" + "='" + name + "'";
      List<Attachment> att = fct.list(sql);
      if (att.size() == 0)
      {
        save();
        attach(ESdocparams);
        if (isTemplate.booleanValue())
        {
          att = fct.list(sql);
          setAttribute("TEMPLATE_URI", ((Attachment)att.get(0)).getAttachedFiles()[0].getURI());
          save();
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public void addFile(String token, String folderId, String name, String documentId,String transferId, ESDocParams ESdocparams, String attachtype, Boolean isTemplate,String serviceType) throws Exception
  {
    try
    {
    	
      setAttribute("ATTACH_NAME", name);
      
      setAttribute("FOLDER_ID", Integer.valueOf(Integer.parseInt(documentId)));
      
      setAttribute("TAG", folderId);
      setAttribute("ATTACH_TYPE", attachtype);
      setAttribute("TRANSFER_ID", transferId);
      setAttribute("SERVICE_TYPE", serviceType);
      setAttribute("ROLEKEY", CurrentESSession.getAttributeString("ctsDepartmentID", ""));
      ESdocparams.getDestURI().toString();
      CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
      String userCode = CurrentESSession.getAttributeString("userkey", "");
      String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + documentId + "' and " + "TAG" + " = '" + folderId + "' and " + "ATTACH_NAME" + "='" + name + "' AND PERSON = '"+userCode+"' ";
      List<Attachment> att = fct.list(sql);
      if (att.size() == 0)
      {
        save();
        attach(ESdocparams);
        if (isTemplate.booleanValue())
        {
          att = fct.list(sql);
          setAttribute("TEMPLATE_URI", ((Attachment)att.get(0)).getAttachedFiles()[0].getURI());
          save();
        }
      }
    }
    catch (Exception e)
    {
    	String  attachedId  =getID() ;
    	if(attachedId != null){
			// TODO: handle exception
		      Attachment obj = new Attachment(attachedId);				 
			obj.setAttribute("TAG", "99S");
			obj.save();
		}
      e.printStackTrace();
      throw e;
    }
  } 
  public void reuploadFile(String name, ESDocParams docParams)
  {
    try
    {
      ESDocAPI[] docApi = getAttachedFiles();
      docParams.setUser(CurrentESSession.getUserCode());
      docParams.setRevisionType("MAJ");
      setAttribute("ATTACH_NAME", name);
      save();
      
      docApi[0].lock();
      docApi[0].addRevision(docParams);
      docApi[0].unlock();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public Element saveNewRevisionAndgetNewNode(String fileRelativePath, String getDoc)
    throws Exception
  {
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    
    ESDocAPI api = new ESDocAPI(getDoc);
    ESDocParams edp = new ESDocParams(fileRelativePath);
    api.lock();
    api.addRevision(edp);
    api.unlock();
    
    Element eltNodeAttach = null;
    ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname, "CTS_ATTACHMENT", api.getRecord().getRecordKey(), "DOCUMENT.READ");
    
    Element eltRoot = new Element("result");
    for (ESDocAPI docSrc : srcdocs)
    {
      eltNodeAttach = new Element("NODE");
      
      Element elId = new Element("ID");
      elId.setText(docSrc.getLatestRevision().getDocPath());
      eltNodeAttach.addContent(elId);
      
      Element elName = new Element("NAME");
      elName.setText(docSrc.getLatestRevision().getDocName());
      eltNodeAttach.addContent(elName);
      
      Element elLabel = new Element("LABEL");
      elLabel.setText(docSrc.getLatestRevision().getDocName());
      eltNodeAttach.addContent(elLabel);
      
      Element elPath = new Element("Path");
      elPath.setText(docSrc.getLatestRevision().getDocPath());
      eltNodeAttach.addContent(elPath);
      
      Element elGetDoc = new Element("getDoc");
      elGetDoc.setText(docSrc.getLatestRevision().getFileName(3));
      eltNodeAttach.addContent(elGetDoc);
      
      Element elDkey = new Element("idkey");
      elDkey.setText(api.getRecord().getRecordKey().toString());
      eltNodeAttach.addContent(elDkey);
      
      Attachment att = new Attachment(api.getRecord().getRecordKey());
      
      Element elTag = new Element("Tag");
      elTag.setText(att.getStringAttribute("TAG", ""));
      eltNodeAttach.addContent(elTag);
      
      Element elType = new Element("type");
      elType.setText("ATTACHEMENT");
      eltNodeAttach.addContent(elType);
      
      Element elAttType = new Element("ATTACH_TYPE");
      elAttType.setText(att.getStringAttribute("ATTACH_TYPE", ""));
      eltNodeAttach.addContent(elAttType);
    }
    eltRoot.addContent(eltNodeAttach);
    return eltRoot;
  }
  
  public List<Attachment> getAttachementByFolderIdOnly(String foldId)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' order by dkey desc";
    List<Attachment> att = fct.list(sql);
    return att;
  }
  
	/**
	 * Created by Osaid AT 2020/07/13 getFilesWithoutMergerd
	 */
  public List<Attachment> getAttachementByFolderIdWithoutMerged(String foldId)
		    throws Exception
		  {
		    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
		    String sql = "select * from CTS_ATTACHMENT where  TAG NOT IN ('3S','4S','5S','6S','99S') and FOLDER_ID = '" + foldId + "' order by dkey desc";
		    List<Attachment> att = fct.list(sql);
		    return att;
		  }
  
  
  public List<Attachment> getExistAttachementByFolderIdOnly(String foldId)
		    throws Exception
		  {
		    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
		    
		    
		    String tagsSql = "SELECT Dkey, parent_dkey \r\n" + 
		    		"  FROM ioms_momra.CTS_ATTACHMENT_TAG T \r\n" + 
		    		" WHERE     folder_id =   '" + foldId + "'"+
		    		"       AND (parent_dkey NOT LIKE '%S' OR parent_dkey IN ('1S', '2S'))";
		    
		 DBUtil dbUtil = null;
		 ResultSet res = null;
		 ArrayList<String> tags = new ArrayList<String>();
		 
		 tags.add("'1S'");
		 tags.add("'2S'");
		 try {
			 dbUtil = new DBUtil("CTS");
			 res = dbUtil.execQuery(tagsSql);
			 while(res.next()) {
				 	 
				if  (StringUtils.isNumeric(res.getString("parent_dkey"))) {
					if (checkParentFolder (res.getString("parent_dkey"))) {
						tags.add("'"+res.getString("Dkey")+"'");
					};
				}else if (res.getString("parent_dkey").equals("1S") || res.getString("parent_dkey").equals("2S")) {
					tags.add("'"+res.getString("Dkey")+"'");
				}
			 }		 
		 }catch (Exception e) {
			 	throw e;
		 }finally {
			 
		 }
		 String tagsWhere = tags.toString().replace("[", "").replace("]", "");
		 
			
		  //  String sql = "select * from CTS_ATTACHMENT where TAG <> '6S'   and TAG <> '99S'  and TAG NOT in ('6S','3S','4S','5S','99S') and  FOLDER_ID = '" + foldId + "'";

		 
		    String sql = "select * from CTS_ATTACHMENT where TAG <> '6S'   and TAG <> '99S'  and TAG  in ("+tagsWhere+") and  FOLDER_ID = '" + foldId + "'";
		    List<Attachment> att = fct.list(sql);
		    return att;
		  }
  
  private boolean checkParentFolder(String dkey) {
	    String tagsSql = "SELECT Dkey, parent_dkey \r\n" + 
	    		"  FROM ioms_momra.CTS_ATTACHMENT_TAG T \r\n" + 
	    		" WHERE    dkey =   '" + dkey + "'";
	    
	 DBUtil dbUtil = null;
	 ResultSet res = null;
	 
	 boolean value = false;
	 try {
		 dbUtil = new DBUtil("CTS");
		 res = dbUtil.execQuery(tagsSql);
		 if (res.next()) {
			 	 
			if  (StringUtils.isNumeric(res.getString("parent_dkey"))) {
				if (checkParentFolder (res.getString("parent_dkey"))) {
					return true;
				};
			}else if (res.getString("parent_dkey").equals("1S") || res.getString("parent_dkey").equals("2S")) {
				return true;
			}
		 }		 
	 }catch (Exception e) {
		 e.printStackTrace();
 	 }finally {
		 DBUtil.closeRS(res);
		 DBUtil.close(dbUtil);
	 }
	return false;
}

public List<Attachment> getAttachementForCorrespondences(String foldId)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID in (" + foldId + ")";
    List<Attachment> att = fct.list(sql);
    return att;
  }
  
  public Attachment getOriginalMailAttByFolderId(String foldId)
	throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and " + "TAG" + "='1S' ORDER BY DKEY DESC";
    Attachment att = (Attachment)fct.GetObject(sql);
    
    return att;
  }
  
  public Attachment getOriginalMailAttByFolderIdOrdered(String foldId)
			throws Exception
		  {
		    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
		    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and " + "TAG" + " <> '99S' ORDER BY DKEY DESC";
		    Attachment att = (Attachment)fct.GetObject(sql);
		    
		    return att;
		  }
  
  public List<Attachment> getAttachementByTAGOnly(String TAG)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where TAG = '" + TAG + "'";
    List<Attachment> att = fct.list(sql);
    return att;
  }
  
  public void prepareToSignature(String folderId, String generateMultiple)
    throws Exception
  {
    try
    {
      new Attachment().restoreAttach(folderId);
      CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
      String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + folderId + "' and " + "ATTACH_TYPE" + " = 'C'";
      List<Attachment> att = fct.list(sql);
      Attachment a = (Attachment)att.get(0);
      ESDocAPI[] docApi = a.getAttachedFiles();
      String getdocs = docApi[0].getFileName(3);
      

      String fileName = docApi[0].getFile().getName().toLowerCase();
      
      String noExtfileName = null;
      TmpFile tmpfile = null;
      JSONObject Jobj = null;
      int Recipients = 1;
      String isMultiple = "";
      if (generateMultiple.equalsIgnoreCase("true"))
      {
        String recipientList = "";
        Correspondence c = new Correspondence(folderId);
        recipientList = c.getAttribute("TARGET").toString();
        String[] recipientArr = recipientList.split(",");
        Recipients = recipientArr.length;
      }
      isMultiple = generateMultiple;
      if ((fileName.endsWith(".jpg")) || (fileName.endsWith(".jpeg")) || (fileName.endsWith(".gif")) || (fileName.endsWith(".bmp")) || (fileName.endsWith(".png")) || (fileName.endsWith(".tif")))
      {
        com.aspose.pdf.Document doc = new com.aspose.pdf.Document();
        Image imageDocument = new Image();
        BufferedImage image = ImageIO.read(new FileInputStream(docApi[0].getFile()));
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, docApi[0].getLatestRevision().getDocExtension(false), baos);
        baos.flush();
        InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());
        baos.close();
        
        noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0, docApi[0].getLatestRevision().getDocName().indexOf("."));
        tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
        
        imageDocument.setBufferedImage(image);
        doc = new com.aspose.pdf.Document();
        Page page = doc.getPages().add();
        PdfPageEditor pEdit = new PdfPageEditor();
        pEdit.bindPdf(doc);
        pEdit.setPageSize(new PageSize(imageDocument.getBufferedImage()
          .getWidth(), imageDocument.getBufferedImage()
          .getHeight()));
        page.setCropBox(new Rectangle(0.0D, 0.0D, 400.0D, 400.0D));
        pEdit.save(tmpfile.getFileObject().getAbsolutePath());
        page.addImage(new FileInputStream(
          docApi[0].getFile()), new Rectangle(0.0D, 0.0D, imageDocument
          .getBufferedImage().getWidth() * 1, imageDocument
          .getBufferedImage().getHeight() * 1));
        
        doc.save(tmpfile.getFileObject().getAbsolutePath());
        doc.dispose();
      }
      else if ((fileName.endsWith(".docs")) || (fileName.endsWith(".docx")) || (fileName.endsWith(".doc")))
      {
        com.aspose.words.Document wordDocument = new com.aspose.words.Document(docApi[0].getFile().getPath());
        noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0, docApi[0].getLatestRevision().getDocName().indexOf("."));
        tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
        if (isMultiple.equalsIgnoreCase("true")) {
          for (int i = 0; i < Recipients - 1; i++) {
            wordDocument.appendDocument(new com.aspose.words.Document(docApi[0].getFile().getPath()), 0);
          }
        }
        wordDocument.save(tmpfile.getFileObject().getPath());
      }
      else if ((fileName.endsWith(".xlsx")) || (fileName.endsWith(".xls")))
      {
        Workbook excelDocument = new Workbook(docApi[0].getFile().getPath());
        noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0, docApi[0].getLatestRevision().getDocName().indexOf("."));
        tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
        excelDocument.save(tmpfile.getFileObject().getPath());
      }
      ESDocParams docParams = new ESDocParams(tmpfile.getFileObject().getPath());
      docParams.setUser(CurrentESSession.getUserCode());
      docParams.setDocName(noExtfileName + ".pdf");
      
      docParams.setRevisionType("MAJ");
      setAttribute("ATTACH_NAME", noExtfileName + ".pdf");
      save();
      
      docApi[0].lock();
      docApi[0].addRevision(docParams);
      docApi[0].unlock();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public void prepareToSignatureForDocs(String folderId, String generateMultiple)
    throws Exception
  {
    try
    {
      CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
      String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + folderId + "' and " + "ATTACH_TYPE" + " = 'C'";
      List<Attachment> att = fct.list(sql);
      Attachment a = (Attachment)att.get(0);
      ESDocAPI[] docApi = a.getAttachedFiles();
      String getdocs = docApi[0].getFileName(3);
      
      String fileName = docApi[0].getFile().getName();
      String noExtfileName = null;
      TmpFile tmpfile = null;
      JSONObject Jobj = new JSONObject(generateMultiple);
      int Recipients = Jobj.getJSONObject("document").getJSONArray("Recipient").length();
      String isMultiple = Jobj.getString("generateMultiple");
      
      com.aspose.words.Document wordDocument = new com.aspose.words.Document(docApi[0].getFile().getPath());
      noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0, docApi[0].getLatestRevision().getDocName().indexOf("."));
      tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
      if (isMultiple.equalsIgnoreCase("true")) {
        for (int i = 0; i < Recipients - 1; i++) {
          wordDocument.appendDocument(new com.aspose.words.Document(docApi[0].getFile().getPath()), 0);
        }
      }
      wordDocument.save(tmpfile.getFileObject().getPath());
      

      ESDocParams docParams = new ESDocParams(tmpfile.getFileObject().getPath());
      docParams.setUser(CurrentESSession.getUserCode());
      docParams.setDocName(noExtfileName + ".pdf");
      
      docParams.setRevisionType("MAJ");
      setAttribute("ATTACH_NAME", noExtfileName + ".pdf");
      save();
      
      docApi[0].lock();
      docApi[0].addRevision(docParams);
      docApi[0].unlock();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public JSONArray getRevisions(String folderId)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where DKEY = '" + folderId + "'";
    List<Attachment> att = fct.list(sql);
    Attachment a = (Attachment)att.get(0);
    ESDocAPI[] docApi = a.getAttachedFiles();
    
    String getdocs = docApi[0].getFileName(3);
    String fileName = docApi[0].getFile().getName();
    

    JSONArray JARR = new JSONArray();
    
    ESDocAPI api = docApi[0];
    List<ESDocRevision> rev = api.getRevisions();
    for (int i = rev.size() - 1; i >= 0; i--)
    {
      JSONObject eltVersionJSON = new JSONObject();
      ESDocRevision temprev = (ESDocRevision)rev.get(i);
      
      eltVersionJSON.put("CheckInComment", "Checked In By CTS System Account");
      eltVersionJSON.put("CreatedBy", temprev.getUser());
      eltVersionJSON.put("CreatedDate", temprev.getCreationDate().getTime());
      eltVersionJSON.put("FileName", temprev.getDocName());
      eltVersionJSON.put("FileSize", temprev.getFileSize());
      eltVersionJSON.put("FileUrl", temprev.getDocPath());
      eltVersionJSON.put("ModifiedDate", temprev.getCreationDate().getTime());
      eltVersionJSON.put("VersionLabel", temprev.getVersion().toString());
      JARR.put(eltVersionJSON);
    }
    return JARR;
  }
  
  public Element restoreFileVersion(String folderId, String version)
    throws Exception
  {
    Element result = new Element("result");
    try
    {
      CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
      String sql = "select * from CTS_ATTACHMENT where DKEY = '" + folderId + "'";
      List<Attachment> att = fct.list(sql);
      Attachment a = (Attachment)att.get(0);
      ESDocAPI[] docApi = a.getAttachedFiles();
      
      String getdocs = docApi[0].getFileName(3);
      String fileName = docApi[0].getFile().getName();
      for (ESDocRevision rev : docApi[0].getRevisions()) {
        if (version.equalsIgnoreCase(rev.getVersion().toString()))
        {
          ESDocParams docParams = new ESDocParams(rev.getDocURI().toString());
          docParams.setUser(CurrentESSession.getUserCode());
          

          docParams.setDocName(rev.getDocName());
          docParams.setRevisionType("MAJ");
          

          a.setAttribute("ATTACH_NAME", rev.getDocName());
          docApi[0].lock();
          docApi[0].addRevision(docParams);
          docApi[0].unlock();
          
          a.save();
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
      result.setText(e.getMessage());
    }
    return result;
  }
  
  public String deleteFileVersion(String folderId, String version)
    throws Exception
  {
    String revName = "";
    
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where DKEY = '" + folderId + "'";
    List<Attachment> att = fct.list(sql);
    Attachment a = (Attachment)att.get(0);
    ESDocAPI[] docApi = a.getAttachedFiles();
    for (ESDocRevision rev : docApi[0].getRevisions()) {
      if (version.equalsIgnoreCase(rev.getVersion().toString()))
      {
        revName = rev.getDocName();
        rev.delete(true);
      }
    }
    return revName;
  }
  
  public Element restoreAttach(String folderId)
    throws Exception
  {
    Element result = new Element("result");
    try
    {
      CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
      String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + folderId + "' and " + "ATTACH_TYPE" + " = 'C'";
      List<Attachment> att = fct.list(sql);
      Attachment a = (Attachment)att.get(0);
      ESDocAPI[] docApi = a.getAttachedFiles();
      String getdocs = docApi[0].getFileName(3);
      String fileName = docApi[0].getFile().getName();
      
      String resultMessage = clsStaticData.transKeyWord("ThisDocumentIsNotPreparedForSignature", CurrentESSession.getPreferedUserLanguage());
      result.setText(resultMessage);
      if (fileName.endsWith(".pdf"))
      {
        List<ESDocRevision> revArr = docApi[0].getRevisions();
        if (revArr.size() > 1)
        {
          result.setText("true");
          for (ESDocRevision rev : docApi[0].getRevisions()) {
            if (!rev.getDocName().endsWith(".pdf"))
            {
              ESDocParams docParams = new ESDocParams(rev.getDocURI().toString());
              docParams.setUser(CurrentESSession.getUserCode());
              docParams.setDocName(rev.getDocName());
              docParams.setRevisionType("MAJ");
              a.setAttribute("ATTACH_NAME", rev.getDocName());
              docApi[0].lock();
              docApi[0].addRevision(docParams);
              docApi[0].unlock();
              a.save();
              break;
            }
          }
        }
        else
        {
          resultMessage = clsStaticData.transKeyWord("ThisDocumentHasNoEarlierRevisions", CurrentESSession.getPreferedUserLanguage());
          result.setText(resultMessage);
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
      result.setText(e.getMessage());
    }
    return result;
  }
  
  public String getAttachmentsCount(String transferId)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where ATTACH_TYPE= 'A' and FOLDER_ID in (SELECT FOLDER_ID FROM CTS_FOLDER_TRANSFER where TRANSFER_ID = " + 
    


      transferId + ") and ( " + 
      "TRANSFER_ID" + " is null or " + 
      "TRANSFER_ID" + " = " + transferId + " ) " + 
      " and " + "DKEY" + " not in (select " + 
      "ATTACHEMENT_ID" + " from " + 
      "CTS_ATTACHMENT_HIDE" + " where " + 
      "TRANSFER_ID" + " <= " + transferId + 
      ") and " + "FOLDER_ID" + " in (SELECT " + "FOLDER_ID" + " FROM " + 
      "CTS_FOLDER_TRANSFER" + " where " + "TRANSFER_ID" + 
      " = " + transferId + ")";
    List<Attachment> att = fct.list(sql);
    return String.valueOf(att.size());
  }
  
  public void generateMulti(String folderId, String target)
    throws Exception
  {
    try
    {
      String[] arr = target.split(",");
      CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
      String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + folderId + "' and " + "ATTACH_TYPE" + " = 'C'";
      List<Attachment> att = fct.list(sql);
      Attachment a = (Attachment)att.get(0);
      ESDocAPI[] docApi = a.getAttachedFiles();
      String getdocs = docApi[0].getFileName(3);
      
      String fileName = docApi[0].getFile().getName();
      TmpFile tmpfile = null;
      if ((fileName.endsWith(".jpg")) || (fileName.endsWith(".jpeg")) || (fileName.endsWith(".gif")) || (fileName.endsWith(".bmp")) || (fileName.endsWith(".png")) || (fileName.endsWith(".tif")))
      {
        com.aspose.pdf.Document doc = new com.aspose.pdf.Document();
        

        Page docPage = doc.getPages().add();
        BufferedImage originalImage = ImageIO.read(docApi[0].getFile());
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(originalImage, docApi[0].getLatestRevision().getDocExtension(false), baos);
        baos.flush();
        InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());
        baos.close();
        
        docPage.getPageInfo().getMargin().setBottom(10.0D);
        docPage.getPageInfo().getMargin().setTop(10.0D);
        docPage.getPageInfo().getMargin().setLeft(10.0D);
        docPage.getPageInfo().getMargin().setRight(10.0D);
        
        docPage.setCropBox(new Rectangle(0.0D, 0.0D, 400.0D, 400.0D));
        
        Image pdfImg = new Image();
        
        docPage.getParagraphs().add(pdfImg);
        
        pdfImg.setImageStream(inputStream);
        
        String noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0, docApi[0].getLatestRevision().getDocName().indexOf("."));
        tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
        if (arr.length > 1) {
          for (int i = 0; i < arr.length - 1; i++) {
            docPage.getParagraphs().add(pdfImg);
          }
        }
        doc.save(tmpfile.getFileObject().getAbsolutePath());
        doc.dispose();
      }
      else if ((fileName.endsWith(".docs")) || (fileName.endsWith(".docx")) || (fileName.endsWith(".doc")))
      {
        com.aspose.words.Document wordDocument = new com.aspose.words.Document(docApi[0].getFile().getPath());
        String noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0, docApi[0].getLatestRevision().getDocName().indexOf("."));
        tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
        com.aspose.words.Document doc = wordDocument.deepClone();
        for (int i = 1; i < arr.length; i++) {
          wordDocument.appendDocument(doc, 0);
        }
        wordDocument.save(tmpfile.getFileObject().getPath());
      }
      else if ((fileName.endsWith(".xlsx")) || (fileName.endsWith(".xls")))
      {
        Workbook excelDocument = new Workbook(docApi[0].getFile().getPath());
        String noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0, docApi[0].getLatestRevision().getDocName().indexOf("."));
        tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
        
        WorksheetCollection ws = excelDocument.getWorksheets();
        int count = ws.getCount();
        for (int i = 1; i < arr.length; i++) {
          for (int j = 0; j < count; j++) {
            ws.add(ws.get(j));
          }
        }
        excelDocument.save(tmpfile.getFileObject().getPath());
      }
      else if (fileName.endsWith(".pdf"))
      {
        com.aspose.pdf.Document doc = new com.aspose.pdf.Document(docApi[0].getFile().getPath());
        com.aspose.pdf.Document pdfDoc = new com.aspose.pdf.Document(docApi[0].getFile().getPath());
        String noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0, docApi[0].getLatestRevision().getDocName().indexOf("."));
        tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
        PageCollection pdfPages = pdfDoc.getPages();
        for (int i = 1; i < arr.length; i++) {
          doc.getPages().add(pdfPages);
        }
        doc.save(tmpfile.getFileObject().getPath());
      }
      ESDocParams docParams = new ESDocParams(tmpfile.getFileObject().getPath());
      docParams.setUser(CurrentESSession.getUserCode());
      docParams.setDocName(tmpfile.getFileObject().getName());
      docParams.setRevisionType("MAJ");
      





      docApi[0].lock();
      docApi[0].addRevision(docParams);
      docApi[0].unlock();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public List<Attachment> getCurrentUserAttachementsByFolderId(String foldId)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and " + "PERSON" + " = '" + CurrentESSession.getUserCode() + "'";
    List<Attachment> att = fct.list(sql);
    return att;
  }
  
  public List<Attachment> getTransferAttachements(String documentId, String ids)
    throws Exception
  {
    CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
    String sql = "select * from CTS_ATTACHMENT where FOLDER_ID in (" + documentId + ") ";
    if (!ids.equalsIgnoreCase("")) {
      sql = sql + " and DKEY not in (" + ids + ")";
    }
    List<Attachment> att = fct.list(sql);
    return att;
  }
  
  public void addGeneratedFile(String token, String folderId, String name, String documentId, ESDocParams ESdocparams,
			String attachtype, Boolean isTemplate) {
		try {
			// setAttribute(AttachmentTags.Table.ADDED_BY, token);
			// setAttribute(AttachmentTags.Table.PARENT_DKEY,
			// Integer.parseInt(parentFolder));
			setAttribute(Attachment.Table.ATTACH_NAME, name);
			// setAttribute(Attachment.Table.TAG_TYPE, TagType);
			setAttribute(Attachment.Table.FOLDERID, Integer.parseInt(documentId));

			setAttribute(Attachment.Table.TAG, folderId);
			setAttribute(Attachment.Table.ATTACH_TYPE, attachtype);

			ESdocparams.getDestURI().toString();

			save();
			attach(ESdocparams);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
  
  public static boolean checkUpdatable(Attachment attachment)
    throws Exception
  {
    boolean updatable = true;
    String result = attachment.getStringAttribute("UPDATABLE", "");
    if (result.equalsIgnoreCase("false")) {
      updatable = false;
    }
    return updatable;
  }
  
  public static final class Table
  {
    public static final String TableName = "CTS_ATTACHMENT";
    public static final String DKEY = "DKEY";
    public static final String FOLDERID = "FOLDER_ID";
    public static final String TRANSFERID = "TRANSFER_ID";
    public static final String SERIAL = "SERIAL";
    public static final String CREATION_DATE = "CREATION_DATE";
    public static final String DATEHIJRI = "DATEHIJRI";
    public static final String Source = "Source";
    public static final String PERSON = "PERSON";
    public static final String NOTES = "NOTES";
    public static final String TAG = "TAG";
    public static final String TAG_TYPE = "TAG_TYPE";
    public static final String TEMPLATE_URI = "TEMPLATE_URI";
    public static final String ATTACH_TYPE = "ATTACH_TYPE";
    public static final String ATTACH_OWNER = "ATTACH_OWNER";
    public static final String ATTACH_NAME = "ATTACH_NAME";
    public static final String UPDATABLE = "UPDATABLE";
    public static final String SERVICE_TYPE = "SERVICE_TYPE";
    public static final String ROLEKEY = "ROLEKEY";
    public static final String APPROVAL_STATUS = "APPROVAL_STATUS";
    
 // related template
		public static final String VIEW_NAME  = "VIEW_NAME";
 		public static final String DOCUMENT_CATEGORY_ID  = "DOCUMENT_CATEGORY_ID";
  }
  
  
	
	// related template >
		public void addFileforOriginalTransfer(String token, String folderId,String name, String documentId,String transferId,ESDocParams ESdocparams,String attachtype,Boolean isTemplate,String templateId){
		
			try{
				String ext = name.substring(name.lastIndexOf("."));
				if (ext.equalsIgnoreCase(".doc") || ext.equalsIgnoreCase(".docx")) {
					name = name.replace(ext, ".pdf");
				}
				
				setAttribute(Attachment.Table.ATTACH_NAME, name);
				setAttribute(Attachment.Table.FOLDERID, Integer.parseInt(documentId));
				setAttribute(Attachment.Table.TRANSFERID, Integer.parseInt(transferId));
				setAttribute(Attachment.Table.TAG,  folderId);
				setAttribute(Attachment.Table.ATTACH_TYPE, attachtype);
				setAttribute(Attachment.Table.DOCUMENT_CATEGORY_ID, templateId);
				setAttribute(Attachment.Table.SERVICE_TYPE, 29);
				setAttribute(Attachment.Table.ROLEKEY, CurrentESSession.getAttributeString("ctsDepartmentID", ""));
				ESdocparams.getDestURI().toString();
				CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
				String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '" + documentId + "' and " + Attachment.Table.TRANSFERID + " = '" + transferId + "' and "+Attachment.Table.TAG+" = '"+folderId+"' and "+Attachment.Table.ATTACH_NAME+"='"+name+"'";
				List<Attachment> att = fct.list(sql);
				if(att.size()==0){
					save();
					attach(ESdocparams);	
					if(isTemplate){
						att = fct.list(sql);
						setAttribute(Attachment.Table.TEMPLATE_URI, att.get(0).getAttachedFiles()[0].getURI());
						save();
					}
				}		else{
					
					Attachment dasd=att.get(0);
					
					String attachmentId=(String) dasd.getAttribute("DKEY");
					setAttribute(Attachment.Table.DKEY, attachmentId);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
	
		} 	
		
		
		
		
		public void addFileforOriginalTransfer(String token, String folderId,String name, String documentId,String transferId,ESDocParams ESdocparams,String attachtype,Boolean isTemplate,String templateId,String dkey){
			
			try{
				String ext = name.substring(name.lastIndexOf("."));
				if (ext.equalsIgnoreCase(".doc") || ext.equalsIgnoreCase(".docx")) {
					name = name.replace(ext, ".pdf");
				}
				
				setAttribute(Attachment.Table.ATTACH_NAME, name);
				setAttribute(Attachment.Table.FOLDERID, Integer.parseInt(documentId));
				setAttribute(Attachment.Table.TRANSFERID, Integer.parseInt(transferId));
				setAttribute(Attachment.Table.TAG,  folderId);
				setAttribute(Attachment.Table.ATTACH_TYPE, attachtype);
				setAttribute(Attachment.Table.DOCUMENT_CATEGORY_ID, templateId);
				setAttribute(Attachment.Table.SERIAL, dkey);
				ESdocparams.getDestURI().toString();
				CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
				String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '" + documentId + "' and " + Attachment.Table.TRANSFERID + " = '" + transferId + "' and "+Attachment.Table.TAG+" = '"+folderId+"' and "+Attachment.Table.ATTACH_NAME+"='"+name+"'";
				List<Attachment> att = fct.list(sql);
				if(att.size()==0){
					save();
					attach(ESdocparams);	
					if(isTemplate){
						att = fct.list(sql);
						setAttribute(Attachment.Table.TEMPLATE_URI, att.get(0).getAttachedFiles()[0].getURI());
						save();
					}
				}		else{
					
					Attachment dasd=att.get(0);
					
					String attachmentId=(String) dasd.getAttribute("DKEY");
					setAttribute(Attachment.Table.DKEY, attachmentId);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
	
		} 	
		
		// related template >
				public void addFileforOriginalFolder(String token, String folderId,String name, String documentId,String transferId,ESDocParams ESdocparams,String attachtype,Boolean isTemplate,String templateId){
				
					try{
						String ext = name.substring(name.lastIndexOf("."));
						if (ext.equalsIgnoreCase(".doc") || ext.equalsIgnoreCase(".docx")) {
							name = name.replace(ext, ".pdf");
						}
						
						String branchName =(String) CurrentESSession.getAttribute("P_BRANCH_NAME");
						String nameAR =(String) CurrentESSession.getAttribute("ctsDepartment_ar");
						SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy_HH:mm:ss");  
						Date date = new Date();  
						StringBuilder strBuilder = new StringBuilder();
						strBuilder.append(name);
						strBuilder.append("_");
						strBuilder.append(branchName);
						strBuilder.append("_");
						strBuilder.append(nameAR);
						strBuilder.append("_");
//						strBuilder.append(formatter.format(date));
						name = strBuilder.toString().replaceAll("\\s+","_") ;
						setAttribute(Attachment.Table.ATTACH_NAME, name);
						setAttribute(Attachment.Table.FOLDERID, Integer.parseInt(documentId));
						setAttribute(Attachment.Table.TRANSFERID, Integer.parseInt(transferId));
						System.out.println("TRansfer ID : " +Integer.parseInt(transferId));
						setAttribute(Attachment.Table.TAG,  folderId);
						setAttribute(Attachment.Table.ATTACH_TYPE, attachtype);
						setAttribute(Attachment.Table.DOCUMENT_CATEGORY_ID, templateId);
						setAttribute(Attachment.Table.SERVICE_TYPE, 29);
						setAttribute(Attachment.Table.ROLEKEY, CurrentESSession.getAttributeString("ctsDepartmentID", ""));
						ESdocparams.getDestURI().toString();
//						transferId=null;
						CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
						String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '" + documentId + "' and " +Attachment.Table.TAG+" = '"+folderId+"' and "+Attachment.Table.ATTACH_NAME+"='"+name+"' order by dkey desc";
						//String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '" + documentId + "' and "+Attachment.Table.TAG+" = '"+folderId+"' and "+Attachment.Table.ATTACH_NAME+"='"+name+"'";
						System.out.println("----------"+sql);
						List<Attachment> att = fct.list(sql);
						if(att.size()==0){
							save();
							attach(ESdocparams);	
							if(isTemplate){
								att = fct.list(sql);
								System.out.println("URI : "+att.get(0).getAttachedFiles()[0].getURI()+" isTemplate  :"+isTemplate);
								setAttribute(Attachment.Table.TEMPLATE_URI, att.get(0).getAttachedFiles()[0].getURI());
								save();
							}
						}		else{
							
							Attachment dasd=att.get(0);
							
							String attachmentId=(String) dasd.getAttribute("DKEY");
							setAttribute(Attachment.Table.DKEY, attachmentId);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
			
				} 	
				
				
				// related template >
				public void addFileforOriginalTransfer(String token, String folderId,String name, String documentId,String transferId,ESDocParams ESdocparams,String attachtype,Boolean isTemplate,String templateId,String dkey,String VIEW_NAME,String attachmentKey){
				
					try{
						String ext = name.substring(name.lastIndexOf("."));
						if (ext.equalsIgnoreCase(".doc") || ext.equalsIgnoreCase(".docx")) {
							name = name.replace(ext, ".pdf");
						}
						
						String branchName =(String) CurrentESSession.getAttribute("P_BRANCH_NAME");
						String nameAR =(String) CurrentESSession.getAttribute("ctsDepartment_ar");
						SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy_HH:mm:ss");  
						Date date = new Date();  
						StringBuilder strBuilder = new StringBuilder();
						strBuilder.append(name);
						strBuilder.append("_");
						strBuilder.append(branchName);
						strBuilder.append("_");
						strBuilder.append(nameAR);
						strBuilder.append("_");
//						strBuilder.append(formatter.format(date));
						name = strBuilder.toString().replaceAll("\\s+","_") ;
						setAttribute(Attachment.Table.ATTACH_NAME, name);
						setAttribute(Attachment.Table.FOLDERID, Integer.parseInt(documentId));
						setAttribute(Attachment.Table.TRANSFERID, Integer.parseInt(transferId));
						setAttribute(Attachment.Table.TAG,  folderId);
						setAttribute(Attachment.Table.ATTACH_TYPE, attachtype);
						setAttribute(Attachment.Table.DOCUMENT_CATEGORY_ID, templateId);
						setAttribute(Attachment.Table.SERIAL, dkey);
						setAttribute(Attachment.Table.VIEW_NAME, VIEW_NAME);
						setAttribute(Attachment.Table.SERVICE_TYPE, 29);
						setAttribute(Attachment.Table.ROLEKEY, CurrentESSession.getAttributeString("ctsDepartmentID", ""));
						ESdocparams.getDestURI().toString();
						CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
						String sql = "";
						System.out.println("--------"+attachmentKey);
						if(attachmentKey==null||attachmentKey.length()==0) {
							sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '" + documentId  + "' and "+Attachment.Table.TAG+" = '"+folderId  + "' and "+Attachment.Table.TRANSFERID+" = '"+transferId+ "' and "+Attachment.Table.ATTACH_NAME+"='"+name+"'";
						}else {
							 sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.DKEY + " = '" + attachmentKey  + "'";
						}						List<Attachment> att = fct.list(sql);
						System.out.println("---"+sql+"----- Size :" +att.size());
						if(att.size()==0){
							save();
							attach(ESdocparams);	
							if(isTemplate){
								att = fct.list(sql);
								setAttribute(Attachment.Table.TEMPLATE_URI, att.get(0).getAttachedFiles()[0].getURI());
								save();
							}
						}		else{
							System.out.println("ELSE---------------");
							Attachment dasd=att.get(0);
							
							String attachmentId=(String) dasd.getAttribute("DKEY");
							setAttribute(Attachment.Table.DKEY, attachmentId);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
			
				} 	

	public void addFileforOriginalFolderWithTransferId(String token, String folderId, String name, String documentId,
			String transferId, ESDocParams ESdocparams, String attachtype, Boolean isTemplate, String templateId) {

		try {
			String ext = name.substring(name.lastIndexOf("."));
			if (ext.equalsIgnoreCase(".doc") || ext.equalsIgnoreCase(".docx")) {
				name = name.replace(ext, ".pdf");
			}

			setAttribute(Attachment.Table.ATTACH_NAME, name);
			setAttribute(Attachment.Table.FOLDERID, Integer.parseInt(documentId));
			setAttribute(Attachment.Table.TRANSFERID, null);
			setAttribute(Attachment.Table.TAG, folderId);
			setAttribute(Attachment.Table.ATTACH_TYPE, attachtype);
			setAttribute(Attachment.Table.DOCUMENT_CATEGORY_ID, templateId);
			transferId = null;
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
			String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
					+ documentId + "' and " + Attachment.Table.TRANSFERID + " is null and " + Attachment.Table.TAG
					+ " = '" + folderId + "' and " + Attachment.Table.ATTACH_NAME + "='" + name
					+ "' order by dkey desc";

			save();
			attach(ESdocparams);
			if (isTemplate) {
				List<Attachment> att = fct.list(sql);
				setAttribute(Attachment.Table.TEMPLATE_URI, att.get(0).getAttachedFiles()[0].getURI());
				save();
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}
}