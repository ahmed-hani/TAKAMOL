package es.cls.dms.objects;

import java.io.File;
import java.util.List;

import org.json.JSONObject;

import com.objectspace.jgl.functions.SelectFirst;

import es.cls.dms.coreext.definitions.DBObject;
import es.cls.core.db.DBUtil;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.Attachment;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRevision;


public class Separator extends DBObject {
	public static final class Table {
		public static final String TableName = "DMS_ATTACHMENT";
		public static final String DKEY = "DKEY";
		public static final String FILENAME = "FILE_NAME";
		public static final String FILESIZE = "FILE_SIZE";
		public static final String MIGRATED = "MIGRATED";
		public static final String DOCID = "DOCID";
	}
	
	public Separator() throws Exception {
		super(Table.TableName,"");
	}
	
	public void addFile(ESDocParams ESdocparams){
		try {
			setAttribute(Separator.Table.FILENAME, "Separator.jpg");
			ESdocparams.getDestURI().toString();
			String sql = "select count(1) from " + Separator.Table.TableName + " where " + Separator.Table.FILENAME + " = 'Separator.jpg'";
			DBUtil dbUtil = new DBUtil("DMS");
			int count = SqlTool.selectOneInteger(dbUtil, sql);
			if(count>0) {
				deleteSeparator();
				SqlTool.execute(dbUtil, "delete from "+ Separator.Table.TableName +" where " + Separator.Table.FILENAME + " = 'Separator.jpg'");
			}
			save();
			attach(ESdocparams);
		} catch (Exception e){
			e.printStackTrace();
		}
	} 
	
	public void deleteSeparator() throws Exception{
		ObjectsFactory<Separator> fct = new ObjectsFactory<Separator>(Separator.class, "DMS", Separator.Table.TableName);
		String sql = "select * from " + Separator.Table.TableName + " where " + Separator.Table.FILENAME + " = 'Separator.jpg'";
		List<Separator> separatorList = fct.list(sql, null);
		Separator separator = null;
		for(int i=0; i<separatorList.size(); i++) {
			separator = separatorList.get(i);
			ESDocAPI[] docApi =  separator.getAttachedFiles();
			if(docApi.length>0) {
				for (ESDocRevision rev : docApi[0].getRevisions()) {
					rev.delete(true);
				}
			}
		}
	}
	
	public String getSeparator() throws Exception{
		String filePath = "";
		ObjectsFactory<Separator> fct = new ObjectsFactory<Separator>(Separator.class, "DMS", Separator.Table.TableName);
		String sql = "select * from " + Separator.Table.TableName + " where " + Separator.Table.FILENAME + " = 'Separator.jpg'";
		List<Separator> separatorList = fct.list(sql, null);
		Separator separator = separatorList.get(0);
		ESDocAPI[] docApi =  separator.getAttachedFiles();
		if(docApi.length>0) {
//			String filename = docApi[0].getLatestRevision().getDocName();
//			filePath = docApi[0].getLatestRevision().getDocPath() 
//					+ "/" + filename.split("\\.")[0] 
//					+ "." + docApi[0].getLatestRevision().getVersion() + "."
//					+ filename.split("\\.")[1];
//			filename = docApi[0].getLatestRevision().getDocPath();
			filePath = "AisManager?Action=ViewDoc&Location=getdocs:///DocMapCSDOCS.dPortal/"+docApi[0].getLatestRevision().getId();
			
		}
		return filePath;
	}
	public File getSeparatorFile() throws Exception{
		ObjectsFactory<Separator> fct = new ObjectsFactory<Separator>(Separator.class, "DMS", Separator.Table.TableName);
		String sql = "select * from " + Separator.Table.TableName + " where " + Separator.Table.FILENAME + " = 'Separator.jpg'";
		List<Separator> separatorList = fct.list(sql, null);
		Separator separator = separatorList.get(0);
		ESDocAPI[] docApi =  separator.getAttachedFiles();
		if(docApi.length>0) {
			return docApi[0].getFile();
		}
		return null;
	}
}
