package es.cls.ctsc.objects;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.services.CTSCService;

public class FolderLinkView extends ACTSDBObject {
	public static final class Table {
		public static final String TableName = "CTS_FOLDLINK_V";
		public static final String DKEY = "DKEY";
		public static final String FOLDERID = "FOLDER_ID";
		public static final String ISLINKED = "ISLINKED";
		public static final String LINKED_FOLDER_ID = "LINKED_FOLDER_ID";
		public static final String LINKED_BY = "LINKED_BY";
		public static final String DATE_LINKED = "DATE_LINKED";
		public static final String REFERENCE_NUMBER = "REFERENCE_NUMBER";
		public static final String TYPE = "TYPE";
		public static final String LABEL = "LABEL";
		// NVL(ISLINKED,0)
	}

	public FolderLinkView() throws Exception {
		super(FolderLinkView.Table.TableName);
	}

	public FolderLinkView(String id) throws Exception {
		super(FolderLinkView.Table.TableName, id);

	}

	public List<FolderLinkView> getLinkedFolder(String originalFoldId, String foldId) throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "select * from " + FolderLinkView.Table.TableName + " where " + FolderLinkView.Table.FOLDERID
				+ " = '" + foldId + "'";
		List<FolderLinkView> link = fct.list(sql);

		return link;
	}

	public List<FolderLinkView> getLinkedFolder(String originalFoldId, String foldId, String isLink) throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "select * from " + FolderLinkView.Table.TableName + " where " + FolderLinkView.Table.FOLDERID
				+ " = '" + foldId + "' " + "and NVL(" + FolderLinkView.Table.ISLINKED + ",0) = " + isLink;
		List<FolderLinkView> link = fct.list(sql);

		return link;
	}

	public List<FolderLinkView> getLinkedFolderChildren(String originalFoldId, String foldId) throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "select * from " + FolderLinkView.Table.TableName + " where " + FolderLinkView.Table.FOLDERID
				+ " = '" + foldId + "'";
		List<FolderLinkView> link = fct.list(sql);
		List<FolderLinkView> linkChildren = new ArrayList<FolderLinkView>();

		for (int i = 0; i < link.size(); i++) {
			FolderLinkView folderLink = link.get(i);
			String linkedFolderId = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "");
			List<FolderLinkView> linkChild = getLinkedFolder(originalFoldId, linkedFolderId);
			if (!linkChild.isEmpty()) {
				linkChildren.addAll(linkChild);
			}
			List<FolderLinkView> linkChildd = getLinkedFolderChildren(originalFoldId, linkedFolderId);
			if (!linkChildd.isEmpty()) {
				linkChildren.addAll(linkChildd);
			}
		}

		return linkChildren;
	}

	public List<FolderLinkView> getLinkedFolderChildren(String originalFoldId, String foldId, String isLink)
			throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "select * from " + FolderLinkView.Table.TableName + " where " + FolderLinkView.Table.FOLDERID
				+ " = '" + foldId + "' " + "and NVL(" + FolderLinkView.Table.ISLINKED + ",0) = " + isLink;
		List<FolderLinkView> link = fct.list(sql);
		List<FolderLinkView> linkChildren = new ArrayList<FolderLinkView>();

		for (int i = 0; i < link.size(); i++) {
			FolderLinkView folderLink = link.get(i);
			String linkedFolderId = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "");
			List<FolderLinkView> linkChild = getLinkedFolder(originalFoldId, linkedFolderId, isLink);
			if (!linkChild.isEmpty()) {
				linkChildren.addAll(linkChild);
			}
			List<FolderLinkView> linkChildd = getLinkedFolderChildren(originalFoldId, linkedFolderId, isLink);
			if (!linkChildd.isEmpty()) {
				linkChildren.addAll(linkChildd);
			}
		}

		return linkChildren;
	}

	public List<FolderLinkView> getLinkedFolderChildrenReverse(String originalFoldId, String foldId) throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "select * from " + FolderLinkView.Table.TableName + " where " + FolderLinkView.Table.FOLDERID
				+ " = '" + foldId + "'";
		List<FolderLinkView> link = fct.list(sql);
		List<FolderLinkView> linkChildren = new ArrayList<FolderLinkView>();

		for (int i = 0; i < link.size(); i++) {
			FolderLinkView folderLink = link.get(i);
			String linkedFolderId = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "");
			List<FolderLinkView> linkChildReverse = getLinkedFolderReverse(originalFoldId, linkedFolderId);
			if (!linkChildReverse.isEmpty()) {
				linkChildren.addAll(linkChildReverse);
			}
			List<FolderLinkView> linkChildReversee = getLinkedFolderChildrenReverse(originalFoldId, linkedFolderId);
			if (!linkChildReversee.isEmpty()) {
				linkChildren.addAll(linkChildReversee);
			}
		}

		return linkChildren;
	}

	public List<FolderLinkView> getLinkedFolderReverse(String originalFoldId, String foldId) throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "select * from " + FolderLinkView.Table.TableName + " where "
				+ FolderLinkView.Table.LINKED_FOLDER_ID + " = '" + foldId + "' and " + FolderLinkView.Table.ISLINKED
				+ " = 1 order by date_linked desc";
		List<FolderLinkView> link = fct.list(sql);

		return link;
	}

	public List<FolderLinkView> getLinkedFolderReverse(String originalFoldId) throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class, FolderLinkView.Table.TableName);
		String sql = "select * from cts_foldlink_v where LINKED_FOLDER_ID = "+originalFoldId;
		List<FolderLinkView> link = fct.list(sql);
		return link;
	}
	
	public List<FolderLinkView> getLinkingFolderReverse(String originalFoldId, String foldId) throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "select * from " + FolderLinkView.Table.TableName + " where "
				+ FolderLinkView.Table.FOLDERID + " = '" + foldId + "' and " + FolderLinkView.Table.ISLINKED
				+ " = 1 order by date_linked desc";
		List<FolderLinkView> link = fct.list(sql);

		return link;
	}

	public List<FolderLinkView> getLinkedFolderReverse(String originalFoldId, String foldId, String isLink)
			throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "select v.dkey,v.folder_id,v.linked_folder_id,v.linked_by,v.date_linked,tbl.reference_number,tbl.type type,tbl.label,v.original_link_by,v.islinked "
				+ "from CTS_FOLDLINK_V  v , (select f.reference_number,f.type type,f.label,f.dkey folder_id from csfolder f) tbl"
				+ " where tbl.folder_id = v.folder_id and v.LINKED_FOLDER_ID = '" + foldId
				+ "' and NVL(v.ISLINKED,0) = " + isLink;
		List<FolderLinkView> link = fct.list(sql);

		return link;
	}

	public List<FolderLinkView> getLinkedFolderChildsnew(String originalFoldId, String foldId, String isLink)
			throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "  SELECT distinct L.*  FROM CTS.Cts_Folder_Link  l join  CTS.Csfolder f  on f.dkey = L.Linked_Folder_Id START WITH l.FOLDER_ID = '" + foldId+ "'"
				+ " and l.ISLINKED ="+isLink+" CONNECT BY NOCYCLE PRIOR l.LINKED_FOLDER_ID = l.FOLDER_ID  and  NVL(ISLINKED,0) = "
				+ isLink;
		List<FolderLinkView> link = fct.list(sql);

		return link;
	}
	public List<FolderLinkView> getLinkedFolderChilds(String originalFoldId, String foldId, String isLink)
			throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "SELECT distinct * FROM CTS_FOLDLINK_V START WITH FOLDER_ID = '" + foldId
				+ "'  and ISLINKED ="+isLink+" CONNECT BY NOCYCLE PRIOR LINKED_FOLDER_ID = FOLDER_ID  and  NVL(ISLINKED,0) =  "
				+ isLink;
		List<FolderLinkView> link = fct.list(sql);

		return link;
	}

 
	public List<FolderLinkView> getLinkedFolderparentsnew(String originalFoldId, String foldId, String isLink)
			throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = " SELECT  distinct L.* FROM CTS.Cts_Folder_Link  l join  CTS.Csfolder f  on f.dkey = L.FOLDER_ID START WITH  l.LINKED_FOLDER_ID "
				+ "= " + foldId+ "   and l.ISLINKED = "+isLink+" CONNECT BY NOCYCLE PRIOR l.FOLDER_ID = l.LINKED_FOLDER_ID  and  NVL(ISLINKED,0) =  "
				+ isLink;
		List<FolderLinkView> link = fct.list(sql);

		return link;
	}
	public List<FolderLinkView> getLinkedFolderparents(String originalFoldId, String foldId, String isLink)
			throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class,
				FolderLinkView.Table.TableName);
		String sql = "SELECT distinct * FROM CTS_FOLDLINK_V START WITH LINKED_FOLDER_ID = '" + foldId
				+ "'  and ISLINKED =1 CONNECT BY NOCYCLE PRIOR FOLDER_ID = LINKED_FOLDER_ID  and  NVL(ISLINKED,0) =  "
				+ isLink;
		List<FolderLinkView> link = fct.list(sql);

		return link;
	}

	public List<FolderLinkView> getLinkedDocument(String linkedFolderId) throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class, FolderLinkView.Table.TableName);
		String sql = "select * from " + FolderLinkView.Table.TableName +" where " + FolderLinkView.Table.FOLDERID +" = '"+linkedFolderId+"'";
		List<FolderLinkView> link = fct.list(sql);
		return link;
	}
	
	public void deleteLinkedDocument(String linkedFolderId) throws Exception {
//		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class, FolderLinkView.Table.TableName);
		String sql = "DELETE FROM CTS_FOLDER_LINK WHERE " + FolderLinkView.Table.FOLDERID +" = '"+linkedFolderId+"' AND islinked = 1";
		DBUtil db = null;
	    ResultSet rs = null;
	    CTSCService service = (CTSCService)clsStaticData.getService("ctsc");
	    String dbname = service.getDBName();
	    try
	    {
	    	db = new DBUtil(dbname);
	    	rs = db.execQuery(sql);
	    	
	    }catch (Exception e)
	    {
	        e.printStackTrace();
	      }
	      finally
	      {
	        DBUtil.closeRS(rs);
	        DBUtil.close(db);
	      }
//		List<FolderLinkView> link = fct.list(sql);
//		return link;
	}

 }
