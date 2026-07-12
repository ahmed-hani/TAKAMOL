/**
 * 
 */
package es.cls.dms.baseclass;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Vector;

import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools.Perm;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.FilteredTableDesc;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.coreext.definitions.ViewObject;
import es.cls.dms.coreext.definitions.ViewsFactory;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsNodeContentTypeDbObject;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.prf.prfProfileAPI;

/**
 * @author ara
 *
 */
public class DMSMigrationManager extends DMSBaseClass {
	
	private static final String MAPPING_FIELD_NAME = "NODEID";
	private static final String OLD_NODE_CONTENT_TYPE = "DMSNODE_CTTYPE";
	private static final String OLD_CONTENT_TYPE = "DMSCONTENTTYPE";
	
	public void migrateNodeContentType () throws DMSException
	{
		
		//Get all Node Content Type
		ViewsFactory<ViewObject> viewFactory = null;
		List<FilteredTableDesc> filteredList = new ArrayList<FilteredTableDesc>();
		ViewList<ViewObject> viewList = new ViewList<ViewObject>();
		ObjectList<DmsNodeContentTypeDbObject> nodeContentTypeList = new ObjectList<DmsNodeContentTypeDbObject>(); 
		DMSModifyFcts modifyFcts = null;
		String query = "SELECT DISTINCT NODEID, CSTABLENAME, CONTENTTYPEORDER  FROM DMSNODE_CTTYPE T1, DMSCONTENTTYPE T2 WHERE T1.CONTENTTYPEID = T2.DKEY";
		try
		{
			filteredList.add(new FilteredTableDesc(new TableDesc(DMSService.DBName, OLD_NODE_CONTENT_TYPE), null));
			filteredList.add(new FilteredTableDesc(new TableDesc(DMSService.DBName, OLD_CONTENT_TYPE ), null));
			viewFactory = new ViewsFactory<ViewObject>(ViewObject.class, DMSService.DBName);
			ObjectsFactory<DmsNodeContentTypeDbObject> contentTypeFactory = new ObjectsFactory<DmsNodeContentTypeDbObject>(DmsNodeContentTypeDbObject.class, DMSService.DBName, DmsNodeContentTypeDbObject.TABLE.TABLE_NAME );
			viewList = viewFactory.list(query, filteredList, new ArrayList<DBUtil.Field>(), null);
			ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
			modifyFcts = new DMSModifyFcts(arrerr);
			long lBegin = System.currentTimeMillis();
			if(null != viewList && !viewList.isEmpty())
			{
				for(ViewObject object : viewList)
				{
					DmsContentTypeObject tmpContentType = new DmsContentTypeObject();
					 
					DmsNodeContentTypeDbObject tmpObject = new DmsNodeContentTypeDbObject();
					//set node id
					tmpObject.setNODEID(object.getStringAttribute("NODEID",""));
					//clsStaticData.tra.error(object.getStringAttribute("NODEID",""));
					tmpObject.setCT_ORDER(object.getStringAttribute("CONTENTTYPEORDER",""));
					//clsStaticData.tra.error(object.getStringAttribute("CONTENTTYPEORDER",""));
					tmpObject.setVISIBLE("1");
					//clsStaticData.tra.error(object.getStringAttribute("CSTABLEID",""));
					tmpContentType = getContentTypeByNodeAndType(object.getStringAttribute("CSTABLENAME",""), DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD );
					
					if(null == tmpContentType)
					{
						continue;	
					}
					
					tmpObject.setCONTENTTYPE_ID(tmpContentType.getDkey());					
					tmpObject.setDESCRITION("");
					nodeContentTypeList.add(tmpObject);
				}
				
				contentTypeFactory.saveList(modifyFcts, nodeContentTypeList, Perm.insertPerm());
				modifyFcts.commitDBUtilPool();
				long lEnd = System.currentTimeMillis();
				modifyFcts.doJobOnCommit(lEnd - lBegin);
			}
		}
		catch (Exception ex)
		{
			try {
				if (modifyFcts != null)
				{
					modifyFcts.rollBackDBUtilPool();	
				}

				
			} catch (SQLException e) {
				clsStaticData.tra.fatal(DMS_ERROR.ERROR);
				throw new DMSException(DMS_ERROR.ERROR);

			}
		}
		finally
		{
			if (modifyFcts != null)
			{
				try {
					modifyFcts.close();
				} catch (Exception e) {
					// TODO Auto-generated catch block
					clsStaticData.tra.error(DMS_ERROR.ERROR);
					throw new DMSException(DMS_ERROR.ERROR);
				}	
			}
			clsStaticData.tra.info("End: migrateProfileDMS");

		}
		
		
	}
	
	public DmsContentTypeObject getContentTypeByNodeAndType(String tableName, String contentType )
	{
		List<Field> whereList = new ArrayList<DBUtil.Field>();
		ObjectsFactory<DmsContentTypeObject> ContentTypeFactory = new ObjectsFactory<DmsContentTypeObject>(DmsContentTypeObject.class,DMSService.DBName, DmsContentTypeObject.TABLE.TABLE_NAME);
		try
		{
			TableDesc tableDesc = new TableDesc(DMSService.DBName, tableName);
			whereList.add(new Field(DmsContentTypeObject.TABLE.TABLE_ID,tableDesc.getTableKey(),Types.VARCHAR));
			whereList.add(new Field(DmsContentTypeObject.TABLE.TYPE,contentType,Types.VARCHAR));
			
			return ContentTypeFactory.GetObject(whereList,null);
		}
		catch (Exception ex)
		{
			
		}
		return null;
	}
	
	public void migrateProfileDMS(String profileCode) throws DMSException
	{
		clsStaticData.tra.info("Start: migrateProfileDMS");
		//boolean result = false;
		DmsContentTypeManager contentTypeManager = null;
		DmsContentTypeObject contentType = null;
		String tableId = StringUtils.EMPTY;
		String tableName = StringUtils.EMPTY;
		HdsTrVwExt hdsTrVw = null;
		Long tmpNodeId = null; 
		String tmpName; 
		DMSModifyFcts modify = null;
		String dbTable = StringUtils.EMPTY;
		ArrayList<ArrayList<String>> arrerr = null;
		try
		{
			contentTypeManager = new DmsContentTypeManager();
			contentType = contentTypeManager.getContentTypeByProfile(profileCode);
			arrerr = new ArrayList<ArrayList<String>>();
			modify = new DMSModifyFcts(arrerr);
			long lBegin = System.currentTimeMillis();
			//get the tableId and table name 
			tableId = contentType.getTableId(); 
			//tableName = DmsStaticData.getInstance().getDmsTablesMap().get(tableId).getTableName();
			dbTable = DmsStaticData.getInstance().getDmsTablesMap().get(tableId).getDBTable();
			hdsTrVw = new HdsTrVwExt(CurrentESSession.getUserCode(), DMSService.DBName);
			//Get the profile in use
			prfProfileAPI prf = new prfProfileAPI(profileCode);
			ArrayList<Long> idList = new ArrayList<Long>();
			ArrayList<Vector<Long>> idVectorList = new ArrayList<Vector<Long>>();
			
			//get all the content of the profile in question
			ObjectsFactory<DBObject> contentsFactory = new ObjectsFactory<DBObject>(DBObject.class, DMSService.DBName, dbTable, profileCode);
			
			ObjectList<DBObject> contentsList = contentsFactory.listAll(modify);
			
			//loop on all the contentsList and add them in hdsDataLst
			if( null != contentsList && !contentsList.isEmpty())
			{
				for(DBObject object : contentsList)
				{
					Vector<Long> tmpVector = new Vector<Long>();
					long tmpHdsDataLstId = 0;
					tmpName = object.getID();
					
					tmpNodeId = object.getLongAttribute(MAPPING_FIELD_NAME, hdsDefaultRootId);
					tmpHdsDataLstId = hdsTrVw.addObjToNode(tmpNodeId , object.getURI() , prf.toURI().toString() , tmpName , false ,modify);
					//handleAttachmentDmsLink(tmpHdsDataLstId, modify);
					tmpVector.add(0, new Long(tmpHdsDataLstId));
					tmpVector.add(1, new Long(tmpName));
					idList.add(new Long(tmpHdsDataLstId));
					idVectorList.add(tmpVector);
				}
			}
			contentsList.clear();
			modify.commitDBUtilPool();
			long lEnd = System.currentTimeMillis();
			modify.doJobOnCommit(lEnd - lBegin);
			
			for(Vector<Long> vector: idVectorList)
			{
				clsStaticData.tra.fatal("handle attachment");
				//handleAttachmentDmsLink(test, modify);
				///TODO
				test(vector.get(0), dbTable, tmpNodeId,vector.get(1));
			}
			idList.clear();
			idVectorList.clear();
			modify.commitDBUtilPool();
			long lEnd2 = System.currentTimeMillis();
			modify.doJobOnCommit(lEnd2 - lEnd);


			
		}
		catch(Exception ex)
		{ex.printStackTrace();
				try {
					if (modify != null)
					{
						modify.rollBackDBUtilPool();	
					}

					
				} catch (SQLException e) {
					clsStaticData.tra.fatal(DMS_ERROR.ERROR);
					throw new DMSException(DMS_ERROR.ERROR);

				}
		}
		finally {
			if(hdsTrVw != null)
			{
				hdsTrVw.close();	
			}
			if (modify != null)
			{
				try {
					modify.close();
				} catch (Exception e) {
					// TODO Auto-generated catch block
					clsStaticData.tra.error(DMS_ERROR.ERROR);
					throw new DMSException(DMS_ERROR.ERROR);
				}	
			}
			clsStaticData.tra.info("End: migrateProfileDMS");
		}
		
	}
	
    public void cleanupCsDocs() throws Exception
    {
    	Map<String, Vector<String>> csDocsObjectMap = SqlTool.selectToMapOfVectors("dPortal", "SELECT DKEY, DBNAME, TABLENAME, RECORDKEY FROM CSDOCS", new HashMap<String, Vector<String>>());
    	ArrayList<Integer> keyListToDelete = new ArrayList<Integer>();
    	
    	for(Map.Entry<String, Vector<String>> entry : csDocsObjectMap.entrySet())
    	{
    		if(null != keyListToDelete && keyListToDelete.size() > 0 && keyListToDelete.size()%999 == 0)
    		{
				SqlTool.deleteRecords("dPortal", "CSDOCS", "DKEY",
						ArrayUtils.toPrimitive(keyListToDelete.toArray(new Integer[keyListToDelete.size()])));
    			keyListToDelete.clear();
    			keyListToDelete = new ArrayList<Integer>();
    		}
    		
    		try
    		{
        		DBObject temp = new DBObject(entry.getValue().get(1), entry.getValue().get(2), entry.getValue().get(3), false,null);
        		
        		if(!(null != temp && temp.getID() != null))
        		{
        			clsStaticData.tra.error("adding toe delete lise");
        			keyListToDelete.add(new Integer(entry.getKey()));
        		}    			
    		}
    		catch(Exception ex)
    		{
       			clsStaticData.tra.error("adding toe delete lise");
    			keyListToDelete.add(new             Integer(entry.getKey()));
    		}

    	}
    	
		SqlTool.deleteRecords("dPortal", "CSDOCS", "DKEY",
				ArrayUtils.toPrimitive(keyListToDelete.toArray(new Integer[keyListToDelete.size()])));
		keyListToDelete.clear();
		keyListToDelete = new ArrayList<Integer>();
    	
    	clsStaticData.tra.error("end clean up csdocs");
    	clsStaticData.tra.error("end clean up csdocs");
    	clsStaticData.tra.error("end clean up csdocs");
    	clsStaticData.tra.error("end clean up csdocs");
    	clsStaticData.tra.error("end clean up csdocs");
    	clsStaticData.tra.error("end clean up csdocs");
    }

	public void test(Long hdsDataLstKey, String tableName, Long nodeId, Long recordKey) throws Exception {
		
	String oldcsdocsQuery = java.text.MessageFormat.format("select DKEY,DBNAME,TABLENAME,RECORDKEY,CREDATE,CREUSER,DOCPATH,DOCNAME,DESCRIPTION,STATUS,VERSION_MAJ,VERSION_MIN,CURRENT_VERSION,LOCKUSER,FIRST_VERSION,VERSION_MDF,FILESIZE,SIGNATURE,RANK,CATEGORY,ENCRYPTION from csdocs where tablename = ''{0}'' and recordkey = {1}", tableName, recordKey.toString()) ;
	Map<String, Vector<String>> csDocsObjectMap = new HashMap<String, Vector<String>>();
	SqlTool.selectToMapOfVectors("dPortal", oldcsdocsQuery, csDocsObjectMap);
	String attachProfile = clsStaticData.getParamString("attachProfile");
	String attachTable = clsStaticData.getParamString("attachTable");
	
	
	
	int dmsAttachmentKey = SqlTool.selectOneInteger("DMS", "SELECT COALESCE(MAX(DKEY),0)+1 FROM DMS_ATTACHMENT ");;
	int dmsCtTypeAttach = SqlTool.selectOneInteger("DMS", "SELECT COALESCE(MAX(DKEY),0)+1 FROM DMS_CTTYPE_ATTACH ");
	int hdsDatalstKey = SqlTool.selectOneInteger("DMS", "SELECT COALESCE(MAX(DKEY),0)+1 FROM HDSDATALST ")+SqlTool.selectOneInteger("DMS", "SELECT COALESCE(COUNT(1),0) FROM HDSDATALST2 ");
	int numOrder = 1;
	int dmsdoc = SqlTool.selectOneInteger("DMS", "SELECT COALESCE(MAX(DKEY),0)+1 FROM "+attachTable);
	String hdsDataLstId = DmsStaticData.getInstance().getDmsTablesMap().get("HDSDATALST").getTableKey();
	String dmsDocId = DmsStaticData.getInstance().getDmsTablesMap().get(attachTable).getTableKey();
	String dmsAttachmentId = DmsStaticData.getInstance().getDmsTablesMap().get("DMS_ATTACHMENT").getTableKey();
	//for (int i = 0; i<csDocsObjectMap.size() ; i++)
	for(Entry<String , Vector<String>> entry : csDocsObjectMap.entrySet())
	{
		
		SqlTool.execute("DMS", "INSERT INTO "+attachTable+"(DKEY) VALUES("+new Long(dmsdoc).toString()+") ");
		SqlTool.execute("DMS", java.text.MessageFormat.format("INSERT INTO DMS_ATTACHMENT(DKEY, FILE_NAME, FILE_SIZE) VALUES({0},N''{1}'',''{2}'')", new Long( dmsAttachmentKey).toString(), entry.getValue().get(7), entry.getValue().get(16)));
		
		
		SqlTool.execute("dPortal", java.text.MessageFormat.format("INSERT INTO CSDOCS(DBNAME,TABLENAME,RECORDKEY,CREDATE,CREUSER,DOCPATH,DOCNAME,DESCRIPTION,STATUS,VERSION_MAJ,VERSION_MIN,CURRENT_VERSION,LOCKUSER,FIRST_VERSION,VERSION_MDF,FILESIZE,SIGNATURE,RANK,CATEGORY,ENCRYPTION) VALUES (''{0}'',''{1}'',{2},''{3}'',''{4}'',N''{5}'',N''{6}'',N''{7}'',''{8}'',{9},{10},''{11}'',''{12}'',''{13}'',{14},''{15}'',''{16}'',''{17}'',''{18}'',''{19}'')", 
				"DMS", "DMS_ATTACHMENT", new Long(dmsAttachmentKey).toString(), entry.getValue().get(4), entry.getValue().get(5), entry.getValue().get(6),entry.getValue().get(7),entry.getValue().get(8), entry.getValue().get(9), entry.getValue().get(10),entry.getValue().get(11),entry.getValue().get(12),entry.getValue().get(13), entry.getValue().get(14),entry.getValue().get(15),entry.getValue().get(16), entry.getValue().get(17), entry.getValue().get(18),entry.getValue().get(19),entry.getValue().get(20)));
		
		SqlTool.execute("DMS",java.text.MessageFormat.format(
					"INSERT INTO DMS_CTTYPE_ATTACH (DKEY,CONTENT_TYPE_TABLEID,CONTENT_TYPE_RECORDKEY,ATTACHMENT_TABLEID,ATTACHMENT_RECORDKEY,HDS_DATALST_KEY,VERSION_MAJ,VERSION_MIN,CURRENT_VERSION,FIRST_VERSION,LOCKED_BY,MODIFIED_BY) "
					+ 					"	VALUES ({0},{1},{2},{3},{4},{5},''{6}'',''{7}'',''{8}'',''{9}'',N''{10}'',N''{11}'')",
												new Long(dmsCtTypeAttach).toString(),new Long(dmsDocId).toString(),new Long(dmsdoc).toString(), new Long(dmsAttachmentId).toString(), new Long(dmsAttachmentKey).toString(), new Long(hdsDatalstKey).toString() , entry.getValue().get(10),entry.getValue().get(11),entry.getValue().get(12),entry.getValue().get(14),entry.getValue().get(13),"admin"));
		
		SqlTool.execute("DMS", java.text.MessageFormat.format("INSERT INTO HDSDATALST2(DKEY, NAME,OBJ_DBNAME,OBJ_TABLENAME,OBJ_DKEY,NODE_ID,USERCREAT,DATECREAT,DATEMODIF,NUMORDER) VALUES ({0},N''{1}'',''{2}'',''{3}'',{4},{5},''{6}'',''{7}'',''{8}'',{9})",
				new Long(hdsDatalstKey).toString(), entry.getValue().get(7), "DMS", attachProfile,new Long(dmsdoc).toString(),nodeId.toString(), "admin", "20180317","20180317",new Long(numOrder).toString() ));
		
			SqlTool.execute("DMS",
					java.text.MessageFormat.format(
							"INSERT INTO DMS_LINKS_TABLE(TABLE_ID_1,TABLE_RECORD_KEY_1,TABLE_ID_2,TABLE_RECORD_KEY_2) VALUES (''{0}'',''{1}'',''{2}'',''{3}'')",
							new Long (hdsDataLstId).toString(), new Long (hdsDataLstKey).toString(),new Long (hdsDataLstId).toString(), new Long (hdsDatalstKey).toString()));
			
		
		dmsAttachmentKey++;
		dmsdoc++;
		dmsCtTypeAttach++;
		numOrder++;
		hdsDatalstKey++;
		
	}
	
	}

}
