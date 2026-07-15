package es.cls.ctsc.objects;

import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.fld.Folder;
import es.cls.services.CTSCService;

public class FolderLink
  extends ACTSDBObject
{
  public FolderLink()
    throws Exception
  {
    super("CTS_FOLDER_LINK");
  }
  
  public FolderLink(String id)
    throws Exception
  {
    super("CTS_FOLDER_LINK", id);
  }
  
  public void saveLinkedFolder(String selectedfolders, String folderId)
    throws Exception
  {
    String[] folder = selectedfolders.split(",");
    try
    {
      if (selectedfolders.length() > 0) {
        for (int i = 0; i < folder.length; i++)
        {
          FolderLink l = new FolderLink();
          l.setAttribute("FOLDER_ID", folderId);
          l.setAttribute("LINKED_FOLDER_ID", folder[i]);
          l.setAttribute("ISLINKED", 1);
          l.save();
        }
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public void deletelinkfolder(String selectedfolders)
    throws Exception
  {
    String[] folder = selectedfolders.split(",");
    DBUtil db = null;
    ResultSet rs = null;
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    try
    {
      db = new DBUtil(dbname);
      for (int i = 0; i < folder.length; i++)
      {
        String sql = "delete from CTS_FOLDER_LINK where DKEY = " + folder[i];
        rs = db.execQuery(sql);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.close(db);
    }
  }
  
  public List<FolderLink> getLinkedFolder(String foldId)
    throws Exception
  {
    CTSObjectsFactory<FolderLink> fct = new CTSObjectsFactory(FolderLink.class, "CTS_FOLDER_LINK");
    String sql = "select * from CTS_FOLDER_LINK where FOLDER_ID = '" + foldId + "'";
    List<FolderLink> link = fct.list(sql);
    return link;
  }
  
  public String addLinkedMail(String token, String currentDocumentId, JSONArray linkedDocumentId, String delegateFor)
    throws Exception
  {
    FolderTransfer foldTransfer = new FolderTransfer().getLatestFolderTransferFromDocId(currentDocumentId);
    String transferId = foldTransfer.getStringAttribute("TRANSFER_ID", "");
    for (int i = 0; i < linkedDocumentId.length(); i++)
    {
      String linkedDoc = linkedDocumentId.getString(i);
      CTSObjectsFactory<FolderLink> fct = new CTSObjectsFactory(FolderLink.class, "CTS_FOLDER_LINK");
      String sql = "select * from CTS_FOLDER_LINK where FOLDER_ID = '" + currentDocumentId + "' and " + "LINKED_FOLDER_ID" + " = '" + linkedDoc + "'";
      List<FolderLink> link = fct.list(sql);
      
      Date today = new Date();
      SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
      if (link.isEmpty())
      {
        FolderLink foldLink = new FolderLink();
        foldLink.setAttribute("FOLDER_ID", currentDocumentId);
        foldLink.setAttribute("LINKED_FOLDER_ID", linkedDoc);
        foldLink.setAttribute("LINKED_BY", token);
        foldLink.setAttribute("DATE_LINKED", dateFormat.format(today));
        foldLink.setAttribute("DELEGATE_FOR", delegateFor);
        foldLink.setAttribute("ORIGINAL_LINK_BY", currentDocumentId);
        
        foldLink.save();
      }
    }
    return transferId;
  }
  
  public boolean addLinkedMail(String token, String currentDocumentId, JSONArray linkedDocumentId, String delegateFor,String isLink)
		    throws Exception
		  {
		    FolderTransfer foldTransfer = new FolderTransfer().getLatestFolderTransferFromDocId(currentDocumentId);
		    String transferId = foldTransfer.getStringAttribute("TRANSFER_ID", "");
		    for (int i = 0; i < linkedDocumentId.length(); i++)
		    {
		      String linkedDoc = linkedDocumentId.getString(i);
		      CTSObjectsFactory<FolderLink> fct = new CTSObjectsFactory(FolderLink.class, "CTS_FOLDER_LINK");
		      String sql = "select * from CTS_FOLDER_LINK where FOLDER_ID = '" + currentDocumentId + "' and " 
		                  + "LINKED_FOLDER_ID" + " = '" + linkedDoc + "' and nvl(ISLINKED,0) = " +isLink;
		      List<FolderLink> link = fct.list(sql);
		      
		      Date today = new Date();
		      SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		      if (link.isEmpty())
		      {
		    	  Folder linkedFolder = new Folder(linkedDoc);
		    	  String type = linkedFolder.getStringAttribute("TYPE");
		    	  if(isLink != null && "1".equals(isLink) && !type.equalsIgnoreCase("Outgoing")){
			          // Check if last transfer of document is accepted
		    		  String lastTransferDkey = SqlTool.selectOneString("CTS", "select GET_DOCUMENT_LAST_TRANSFER(" + linkedDoc + ") from dual");
		    		  Transfer transfer = new Transfer(lastTransferDkey);
		    		  String accepted = transfer.getStringAttribute("ACCEPTED", "");
		    		  if(StringUtils.isEmpty(accepted) || accepted.equals("0"))
		    		  {
		    			  return false;
		    		  }
			        }
		    	  
		        FolderLink foldLink = new FolderLink();
		        foldLink.setAttribute("FOLDER_ID", currentDocumentId);
		        foldLink.setAttribute("LINKED_FOLDER_ID", linkedDoc);
		        foldLink.setAttribute("LINKED_BY", token);
		        foldLink.setAttribute("DATE_LINKED", dateFormat.format(today));
		        foldLink.setAttribute("DELEGATE_FOR", delegateFor);
		        foldLink.setAttribute("ORIGINAL_LINK_BY", currentDocumentId);
		        if(isLink != null && "1".equals(isLink)){
		        	foldLink.setAttribute("ISLINKED", isLink);
		        }
		        
		        foldLink.save();
		      }
		    }
		    return true;
		  }
  
  public void deletelinkfolder(String listFolderIds, String listLinkedFolderIds)
    throws Exception
  {
    DBUtil db = null;
    ResultSet rs = null;
    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
    String dbname = service.getDBName();
    try
    {
      db = new DBUtil(dbname);
      
      String sql = "delete from CTS_FOLDER_LINK where FOLDER_ID IN( " + listLinkedFolderIds + ") AND " + "LINKED_FOLDER_ID" + " IN( " + listFolderIds + ")";
      
      rs = db.execQuery(sql);
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.close(db);
    }
  }
  
  public void deletelinkfolder(String listFolderIds, String listLinkedFolderIds,String isLink) throws Exception
  {
	  DBUtil db = null;
	  ResultSet rs = null;
	  CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
	  String dbname = service.getDBName();
	  try
	  {
		  db = new DBUtil(dbname);
		  
		  String sql = "delete from CTS_FOLDER_LINK where FOLDER_ID IN( " + listLinkedFolderIds + ") AND " 
		                 + "LINKED_FOLDER_ID" + " IN( " + listFolderIds + ") and nvl(ISLINKED,0) ="+isLink;
		  
		  rs = db.execQuery(sql);
	  }
	  catch (Exception e)
	  {
		  e.printStackTrace();
	  }
	  finally
	  {
		  DBUtil.closeRS(rs);
		  DBUtil.close(db);
	  }
  }
  
  public static final class Table
  {
    public static final String TableName = "CTS_FOLDER_LINK";
    public static final String DKEY = "DKEY";
    public static final String FOLDERID = "FOLDER_ID";
    public static final String LINKEDFOLDER = "LINKED_FOLDER_ID";
    public static final String LINKED_BY = "LINKED_BY";
    public static final String DATE_LINKED = "DATE_LINKED";
    public static final String DELEGATE_FOR = "DELEGATE_FOR";
    public static final String ORIGINAL_LINK_BY = "ORIGINAL_LINK_BY";
    public static final String ISLINKED = "ISLINKED";
  }
}
