package es.ws.dms;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Vector;
import javax.activation.DataHandler;
import javax.servlet.http.HttpServletRequest;
import javax.xml.soap.SOAPBodyElement;
import javax.xml.soap.SOAPHeaderElement;
import org.apache.axis.MessageContext;
import org.apache.axis.transport.http.HTTPConstants;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;
import com.sun.star.lang.IllegalArgumentException;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESACommons;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.Base64String;
import es.cls.core.tools.SqlTool;
import es.cls.dms.baseclass.DMSWSManager;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.baseclass.DmsRecordManager;
import es.cls.dms.baseclass.DmsRecycleBinActionManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.datatable.DmsRecordQueryBuilder;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.doc.ESDocRecordExt;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.hds.HDSService;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsObjectRight;
import es.cls.hds.hdsTools;
import es.cls.pool.TmpFile;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.cls.uri.driver.GETDOCS;
import es.face.doc.ESADocument;
import es.face.record.ESAMngRecords;
import es.face.record.ESARecord;
import es.rest.WsUtils;
import es.ws.hds.WSESFolder;
import com.google.common.base.Strings;
import org.apache.commons.httpclient.auth.AuthenticationException;
/**
 * @author ara
 *
 */
public class WSESDms extends WSESFolder{
    public WSESDms() {
        super();
    }
    
    public Element formatRes(String sCommand, HashMap<String, String> hshArgs, boolean bOk, Exception e, String sMessage)
    {
         return getTools().formatRes(sCommand , hshArgs , bOk , e , sMessage , true);
    }
    
    private void setRcdAttributes(String sXmlAttributes, HashMap<String, String> hshmParams, ESAMngRecords objMngRcd)
    {
         ESACommons objCommons = new ESACommons();
         Element eltRootAttr = objCommons.xmlStringToJDOM(sXmlAttributes , false , true , false);
         List<Element> lstAttributes = eltRootAttr.getChildren();
         int iSize = lstAttributes.size();
         if (iSize > 0)
         {
              
              for (int i = 0; i < iSize; i++)
              {
                   Element eltAttr = (Element) lstAttributes.get(i);
                   String sAttrName = eltAttr.getName();
                   String sAttrValue = eltAttr.getText();
                   objMngRcd.setAttribute(sAttrName , sAttrValue);
                   hshmParams.put(sAttrName , sAttrValue);
              }
         }
    }    
    
    private TmpFile getTempFileFromDataHandler(DataHandler attachment, String sDocName) throws Exception
    {
         if ((sDocName == null) || (sDocName.length() <= 0))
         {
              throw new Exception("doc name cannot be null");
         }
         TmpFile tmp = TmpFile.createNew(sDocName , "" , true);
         OutputStream outputstream = new FileOutputStream(tmp.getFileObject());
         attachment.writeTo(outputstream);
         outputstream.flush();
         outputstream.close();
         return tmp;
    }    
    
    public String modifyRecord(String sProfileURI, String sXmlAttributes, String sUserCode, String sUserPwd)
    {
    	Element eltRes = JDOMModifyRecord(sProfileURI, sXmlAttributes, sUserCode, sUserPwd);
    	return getTools().jdomToXmlString(eltRes , true);
    }
    
    public String buildTree(String sUserCode, String sUserPwd)
    {
    	Element eltRes = JDOMBuildTree(sUserCode, sUserPwd);
    	return getTools().jdomToXmlString(eltRes, true);
    }
    
    public String getAttachmentsBulk(String sAttachmentsList, String sUserCode, String sUserPwd)
    {
    	Element eltRes = JDOMGetAttachmentsBulk(sAttachmentsList, sUserCode, sUserPwd);
    	return getTools().jdomToXmlString(eltRes, true);
    }
    
    protected Element JDOMBuildTree(String sUserCode, String sUserPwd)
    {
    	Element eltReturn = getTools().getRoot();
        HashMap<String, String> hshmParams = new HashMap<String, String>();
        try
        {
        	beginWs(hshmParams, sUserCode, sUserPwd);
        	DMSWSManager dMSWSManager = new DMSWSManager();
        	
        	eltReturn.addContent(formatRes("buildTree" , hshmParams , true , null , ""));
        	eltReturn.addContent(dMSWSManager.buildNodes(true));
        }
        catch (Exception e)
        {
             e.printStackTrace();
             eltReturn.addContent(formatRes("" , hshmParams , false , e , ""));
             
        }
        finally
        {
             
             end();
        }
        return eltReturn;
        
    }
    
    protected Element JDOMModifyRecord(String sProfileURI, String sXmlAttributes, String sUserCode, String sUserPwd)
    {
         Element eltReturn = getTools().getRoot();
         HashMap<String, String> hshmParams = new HashMap();
         hshmParams.put("ProfileURI" , sProfileURI);
         hshmParams.put("XmlAttributes" , sXmlAttributes);
         DmsContentTypeObject contentType = null;
         TableDesc tdesc = null; 
         String sObjectURI = StringUtils.EMPTY;
         try
         {
              beginWs(hshmParams, sUserCode, sUserPwd);
           	ESPRF esprf = new ESPRF(sProfileURI) ;
           	String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
           	String dkey = esprf.getPart(ESPRF.PART_PRFLISTID);    
			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
			{
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());
				sObjectURI = ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), dkey);
	              ESARecord objRcd = new ESARecord(sObjectURI , sProfileURI);
	              if (1==1)
	              {
	                   setRcdAttributes(sXmlAttributes , hshmParams , objRcd);
	                   boolean bRes = objRcd.modifyRecord();
	                   eltReturn.addContent(formatRes("modifyRecord" , hshmParams , bRes , null , ""));
	                   callAuditTrail(null, sProfileURI, "ModifyRecord", null, null);
	              }
	              else
	              {
	                   
	                   eltReturn.addContent(formatRes("Connect" , hshmParams , false , null , "NoRights"));
	              }
			}
			else
			{
				throw new IllegalArgumentException();
			}

              
         }
         catch (Exception e)
         {
              e.printStackTrace();
              eltReturn.addContent(formatRes("" , hshmParams , false , e , ""));
              
         }
         finally
         {
              
              end();
         }
         return eltReturn;
    }
    
    private void setRcdAttributes(String sXmlAttributes, HashMap<String, String> hshmParams, ESARecord objRcd)
    {
         ESACommons objCommons = new ESACommons();
         Element eltRootAttr = objCommons.xmlStringToJDOM(sXmlAttributes , false , true , false);
         List<Element> lstAttributes = eltRootAttr.getChildren();
         int iSize = lstAttributes.size();
         if (iSize > 0)
         {
              
              for (int i = 0; i < iSize; i++)
              {
                   Element eltAttr = (Element) lstAttributes.get(i);
                   String sAttrName = eltAttr.getName();
                   String sAttrValue = eltAttr.getText();
                   objRcd.setAttribute(sAttrName , sAttrValue);
                   hshmParams.put(sAttrName , sAttrValue);
              }
         }
    }
    
    public String getRecord(String sProfileURI, String sUserCode, String sUserPwd)
    {
    	Element eltRes = JDOMGetRecord(sProfileURI, sUserCode, sUserPwd,"getRecord");
    	return getTools().jdomToXmlString(eltRes , true);
    }
    
    public String getAttachmentBase64(String sProfileURI, String sUserCode, String sUserPwd)
    {
    	//Get Connector
    	//
    	//Get DMS_ATTACHMENT record
    	//Get Latest revision of the file
    	//get the docUri
    	// call the getDocumtBase64
    	Element eltRes = JDOMgetAttachmentBase64(sProfileURI, sUserCode, sUserPwd);
    	return getTools().jdomToXmlString(eltRes , true);
    	//return new WSESFolder().getDocumentBase64(sDocUri); 
    }
    
    public String deleteAttachment(String sProfileURI, String sUserCode, String sUserPwd)
    {
    	//get Profile code
    	//get the HdsDatalstRecord
    	//DmsRecycleBinActionManager.permaDeleteSubObject
    	Element eltRes = JDOMdeleteAttachment(sProfileURI, sUserCode, sUserPwd);
    	return getTools().jdomToXmlString(eltRes , true);
    }
    
    public String deleteRecord(String sProfileURI, String sUserCode, String sUserPwd)
    {
    	//get Profile code
    	//get the HdsDatalstRecord
    	//DmsRecycleBinActionManager.permaDeleteSubObject
    	Element eltRes = JDOMdeleteRecord(sProfileURI, sUserCode, sUserPwd);
    	return getTools().jdomToXmlString(eltRes , true);
    }
    
    public String addAttachment(String sProfileURI, DataHandler attachment, String sDocName, String sDescription, String sUserCode, String sUserPwd)
    {
         Element eltRes = JDOMAddAttachment(sProfileURI , attachment, sDocName, sDescription, sUserCode, sUserPwd);
         
         return getTools().jdomToXmlString(eltRes , true);
    }
    
    public String addAttachmentBase64(String sProfileURI, String sBase64, String sDocName, String sDescription, String sUserCode, String sUserPwd)
    {
         Element eltRes = JDOMAddAttachmentBase64(sProfileURI , sBase64, sDocName, sDescription, sUserCode, sUserPwd);
         
         return getTools().jdomToXmlString(eltRes , true);
    }
    
    public String addVersionBase64(String sProfileURI, String sBase64, String sDocName, String sDescription, String sUserCode, String sUserPwd)
    {
         Element eltRes = JDOMAddVersionBase64(sProfileURI , sBase64, sDocName, sDescription, sUserCode, sUserPwd);
         
         return getTools().jdomToXmlString(eltRes , true);
    }
    
    public String createRecord(String sProfileURI, String sXmlAttributes, String sNodeId, String sUserCode, String sUserPwd)
    {
         Element eltRes = JDOMCreateRecord(sProfileURI , sXmlAttributes, sNodeId, sUserCode, sUserPwd);
         
         return getTools().jdomToXmlString(eltRes , true);
    }
    
    public String insertRecordAndAttachH(String sProfileURI, DataHandler attachment, String sNodeId, String sDocName, String sDescription, String sXmlAttributes, String sUserCode, String sUserPwd )
    {
         Element eltRes = JDOMInsertRecordAndAttachH(sProfileURI , sXmlAttributes, sNodeId, attachment , sDocName , sDescription, sUserCode, sUserPwd);
         return getTools().jdomToXmlString(eltRes , true);
    }
    
    public String insertRecordAndAttachBase64(String sProfileURI, String sBase64, String sNodeId, String sDocName, String sDescription, String sXmlAttributes, String sUserCode, String sUserPwd )
    {
         Element eltRes = JDOMInsertRecordAndAttachBase64(sProfileURI , sXmlAttributes, sNodeId, sBase64 , sDocName , sDescription, sUserCode, sUserPwd);
         return getTools().jdomToXmlString(eltRes , true);
    }
    
    public String searchRecord(String sNodeId, String sProfileURI, String sSearchValue, String sStart, String sLength, String sUserCode, String sUserPwd )
    {
		DBUtil db = null;
		DmsRecordQueryBuilder qb = null;
		Element eltReturn = null;
		JSONObject xmlJSONObj = null;
		Element eltReturnList = getTools().getRoot();
		String usercode = "";
		String urlProfile = "";
		JSONArray elementArray = new JSONArray();
		clsParams params = new clsParams();
		WsUtils wsUtils = new WsUtils();
		Map<String, String> orderMap = new HashMap<String, String>();
		Map<String, Vector<String>> map = new HashMap<String, Vector<String>>();
		int i = 0 ;
		int start = 0;
		int length = 25;
        HashMap<String, String> hshmParams = new HashMap();
        hshmParams.put("ProfileURI" , sProfileURI);
        ESACommons esaCommons = new ESACommons();
        
		try 
		{
			beginWs(hshmParams, sUserCode, sUserPwd);
			
			if(sStart != null && !"".equals(sStart) && !"null".equals(sStart) && isNumeric(sStart))
				start = Integer.parseInt(sStart);
			if(sLength != null && !"".equals(sLength) && !"null".equals(sLength))
				length = Integer.parseInt(sLength);
		
			qb = new DmsRecordQueryBuilder(hdsTools.T_HDSDATALST.TableName, String.valueOf(sNodeId), null,"");
			qb.setOrderFields(orderMap);
			qb.setSearchAllValue(sSearchValue);
			map = SqlTool.selectToMapOfVectors("DMS", qb.buildQuery(params), map);
			
			for(Entry<String , Vector<String> > object : map.entrySet())
			{
				if(start <= i && i < length)
				{
					i++;
					urlProfile = sProfileURI + object.getValue().get(4);
					eltReturn = JDOMGetRecord(urlProfile, sUserCode, sUserPwd,"SearchRecord");
//					xmlJSONObj = XML.toJSONObject(esaCommons.jdomToXmlString(eltReturn, true));
//					elementArray.put(getTools().jdomToXmlString(eltReturn , true));//getTools().jdomToXmlString(eltReturn , true)
					eltReturnList.addContent(eltReturn);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			eltReturn.addContent(formatRes("searchRecord" , hshmParams , false , e , ""));
			return eltReturn.toString();
		} finally {
			DBUtil.close(db);
		}
    	return getTools().jdomToXmlString(eltReturnList , true);
    }
        
    protected Element JDOMInsertRecordAndAttachH(String sProfileURI, String sXmlAttributes, String sNodeId, DataHandler attachment, String sDocName, String sDescription , String sUserCode, String sUserPwd)
    {
        Element eltReturn = getTools().getRoot();
        HashMap<String, String> hshmParams = new HashMap();
        
        hshmParams.put("ProfileURI" , sProfileURI);
        hshmParams.put("NodeId" , sNodeId);
        hshmParams.put("XmlAttributes" , sXmlAttributes);
        hshmParams.put("DocName" , sDocName);
        hshmParams.put("Description" , sDescription);
        HdsTrVwExt hdsTreeView = null;
        DMSModifyFcts modify = null;
        DBUtil dbSys = null;
        DBUtil dbData = null;
        hdsNode node = null;
        ArrayList <ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
        boolean isOK = true;
        DmsContentTypeObject contentType = null;
        TmpFile tmp = null;
        //try
        try
        {
        	beginWs(hshmParams, sUserCode, sUserPwd);
        	Long lBegin = System.currentTimeMillis(); 
        	modify = new DMSModifyFcts(arrerr);
        	tmp = getTempFileFromDataHandler(attachment , sDocName);
        	String currentUser = CurrentESSession.getUserCode();
        	String dbName = StringUtils.EMPTY;
            String tableName = StringUtils.EMPTY;
            String tableNameURI = StringUtils.EMPTY;
            TableDesc tdesc = null;
            ESPRF esprf = new ESPRF(sProfileURI) ;        	
            HDSService hdsService = (HDSService) clsStaticData.getService(serviceList.STR_HDS);
            dbName = hdsService.getHdsDBName();
            dbData = modify.getFromDBUtilPool(dbName);
            dbSys = modify.getFromDBUtilPool(DMSService.DBdPortalName);
            hdsTreeView = new HdsTrVwExt(currentUser ,dbName);
            String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
			{
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());
				tableNameURI = ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), StringUtils.EMPTY);
				node = new hdsNode(new Long(sNodeId), dbSys, dbData, currentUser);
				if(node.get().getAttr().NodeID() != -1)
				{
					hshmParams.put("TableNameURI" , tableNameURI);
					ESAMngRecords objMngRcds = new ESAMngRecords(tableNameURI , sProfileURI);
					setRcdAttributes(sXmlAttributes , hshmParams , objMngRcds);
					
					ESARecord objRecord = objMngRcds.addRecord();
					callAuditTrail(null, objRecord.esprfURI() + objRecord.code(), "InsertRecordAndAttachBase64" , null, null);
					hdsTreeView.addObjToNode(new Long(sNodeId), objRecord.esdbURI().toString(), objRecord.esprfURI().toString(), objRecord.code(), false, modify);

					sProfileURI = ESPRF.toURI(dbName, prfCode, objRecord.code());
			        hshmParams.put("ProfileURI" , sProfileURI);
			        ESDocParams docParams = new ESDocParams(tmp.getFileObject());
			        docParams.setDescription(sDescription);
			        docParams.setDocName(sDocName);
			        

			    	ESDocRecordExt esdocRecord = new ESDocRecordExt(objRecord.dbname() , objRecord.tablename() , objRecord.code(), false, dbSys, dbData);
			    	ESDoc esDoc = esdocRecord.attachDoc(docParams); 
			    	callAuditTrail(esDoc.getLatestRevision().getURIGETDOCS().toString(), null, "InsertRecordAndAttachBase64", null, null);
	                Long lEnd = System.currentTimeMillis();
	                modify.doSignJob();
	                modify.commitDBUtilPool();
	                modify.doJobOnCommit(lEnd - lBegin);
	                String documentUri = esDoc.getLatestRevision().getURIGETDOCS().toURI(objRecord.dbname(), objRecord.code());
	                //hshmParams.put("Documents" , );
	                Element eltDocument = new Element("Document");
	                Element eltURI = new Element("URI");
	                eltURI.setText(documentUri);
	                eltDocument.addContent(eltURI);
	                eltReturn.addContent(formatRes("InsertRecordAndAttachH" , hshmParams , true , null , objRecord.uri()));					
	                eltReturn.addContent(eltDocument);
				}
				else
				{
					throw new IllegalArgumentException();
				}
			}
			else
			{
				throw new IllegalArgumentException();
			}
        }

        catch (Exception e)
        {
        	isOK = false; 
        	if(modify != null)
        	{
        		try {
					modify.rollBackDBUtilPool();
				} catch (SQLException e1) {
					eltReturn.addContent(formatRes("InsertRecordAndAttachH" , hshmParams , false , e1 , ""));
					e1.printStackTrace();
				}        		
        	}        	
             e.printStackTrace();
             eltReturn.addContent(formatRes("InsertRecordAndAttachH" , hshmParams , false , e , ""));
             
        }
        finally
        {
        	if(null != hdsTreeView)
        	hdsTreeView.close();
        	if(node != null)
        	{
        		node.close();
        	}
        	if(modify != null)
        	{
            	try {
					modify.close();
					modify.closeDBUtilPool();    
				} catch (Exception e) {
					e.printStackTrace();
					eltReturn.addContent(formatRes("InsertRecordAndAttachH" , hshmParams , false , e , ""));
				}
            	    		
        	}

             end();
        }
        
        return eltReturn;
    
    }
    
    protected Element JDOMInsertRecordAndAttachBase64(String sProfileURI, String sXmlAttributes, String sNodeId, String sBase64, String sDocName, String sDescription, String sUserCode, String sUserPwd)
    {
        Element eltReturn = getTools().getRoot();
        HashMap<String, String> hshmParams = new HashMap();
        
        hshmParams.put("ProfileURI" , sProfileURI);
        hshmParams.put("NodeId" , sNodeId);
        hshmParams.put("XmlAttributes" , sXmlAttributes);
        hshmParams.put("DocName" , sDocName);
        hshmParams.put("Description" , sDescription);
        HdsTrVwExt hdsTreeView = null;
        DMSModifyFcts modify = null;
        DBUtil dbSys = null;
        DBUtil dbData = null;
        hdsNode node = null;
        ArrayList <ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
        boolean isOK = true;
        DmsContentTypeObject contentType = null;
        TmpFile tmp = null;
        //try
        try
        {
        	beginWs(hshmParams, sUserCode, sUserPwd);
        	Long lBegin = System.currentTimeMillis(); 
        	modify = new DMSModifyFcts(arrerr);
        	tmp = TmpFile.createWith(sDocName);
        	tmp = base64ToTmpFile(tmp, sBase64);
        	String currentUser = CurrentESSession.getUserCode();
        	String dbName = StringUtils.EMPTY;
            String tableName = StringUtils.EMPTY;
            String tableNameURI = StringUtils.EMPTY;
            TableDesc tdesc = null;
            ESPRF esprf = new ESPRF(sProfileURI) ;        	
            HDSService hdsService = (HDSService) clsStaticData.getService(serviceList.STR_HDS);
            dbName = hdsService.getHdsDBName();
            dbData = modify.getFromDBUtilPool(dbName);
            dbSys = modify.getFromDBUtilPool(DMSService.DBdPortalName);
            hdsTreeView = new HdsTrVwExt(currentUser ,dbName);
            String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
			{
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());
				tableNameURI = ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), StringUtils.EMPTY);
				node = new hdsNode(new Long(sNodeId), dbSys, dbData, currentUser);
				if(node.get().getAttr().NodeID() != -1)
				{
					hshmParams.put("TableNameURI" , tableNameURI);
					ESAMngRecords objMngRcds = new ESAMngRecords(tableNameURI , sProfileURI);
					setRcdAttributes(sXmlAttributes , hshmParams , objMngRcds);
					
					ESARecord objRecord = objMngRcds.addRecord();
					
					hdsTreeView.addObjToNode(new Long(sNodeId), objRecord.esdbURI().toString(), objRecord.esprfURI().toString(), objRecord.code(), false, modify);
										
					sProfileURI = ESPRF.toURI(dbName, prfCode, objRecord.code());
			        hshmParams.put("ProfileURI" , sProfileURI);

			        ESDocParams docParams = new ESDocParams(tmp.getFileObject());
			        docParams.setDescription(sDescription);
			        docParams.setDocName(sDocName);
			        

			    	ESDocRecordExt esdocRecord = new ESDocRecordExt(objRecord.dbname() , objRecord.tablename() , objRecord.code(), false, dbSys, dbData);
			    	ESDoc esDoc = esdocRecord.attachDoc(docParams); 
			    	 
			    	
	                Long lEnd = System.currentTimeMillis();
	                modify.doSignJob();
	                modify.commitDBUtilPool();
	                modify.doJobOnCommit(lEnd - lBegin);
//	                String documentUri = esDoc.getLatestRevision().getURIGETDOCS().toURI(objRecord.dbname(), objRecord.code());
	                String documentUri = esDoc.getLatestRevision().getURIGETDOCS().toString();
	                //hshmParams.put("Documents" , );
	                Element eltDocument = new Element("Document");
	                Element eltURI = new Element("URI");
	                eltURI.setText(documentUri);
	                eltDocument.addContent(eltURI);
	                eltReturn.addContent(formatRes("InsertRecordAndAttachH" , hshmParams , true , null , objRecord.uri()));					
	                eltReturn.addContent(eltDocument);
				}
				else
				{
					throw new IllegalArgumentException();
				}
			}
			else
			{
				throw new IllegalArgumentException();
			}
        }

        catch (Exception e)
        {
        	isOK = false; 
        	if(modify != null)
        	{
        		try {
					modify.rollBackDBUtilPool();
				} catch (SQLException e1) {
					eltReturn.addContent(formatRes("InsertRecordAndAttachH" , hshmParams , false , e1 , ""));
					e1.printStackTrace();
				}        		
        	}        	
             e.printStackTrace();
             eltReturn.addContent(formatRes("InsertRecordAndAttachH" , hshmParams , false , e , ""));
             
        }
        finally
        {
        	if(null != hdsTreeView)
        	hdsTreeView.close();
        	if(node != null)
        	{
        		node.close();
        	}
        	if(modify != null)
        	{
            	try {
					modify.close();
					modify.closeDBUtilPool();    
				} catch (Exception e) {
					e.printStackTrace();
					eltReturn.addContent(formatRes("InsertRecordAndAttachH" , hshmParams , false , e , ""));
				}
            	    		
        	}

             end();
        }
        
        return eltReturn;
    
    }    
    
    protected Element JDOMCreateRecord(String sProfileURI, String sXmlAttributes, String sNodeId, String sUserCode, String sUserPwd)
    {
        Element eltReturn = getTools().getRoot();
        HashMap<String, String> hshmParams = new HashMap();
        hshmParams.put("ProfileURI" , sProfileURI);
        //hshmParams.put("TableNameURI" , sTableNameURI);
        hshmParams.put("NodeId" , sNodeId);
        hshmParams.put("XmlAttributes" , sXmlAttributes);
        HdsTrVwExt hdsTreeView = null;
        DMSModifyFcts modify = null;
        DBUtil dbSys = null;
        DBUtil dbData = null;
        hdsNode node = null;
        try
        {
             beginWs(hshmParams, sUserCode, sUserPwd);
             ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
             modify = new DMSModifyFcts(arrerr);
              
             DmsContentTypeObject contentType = null;
             String currentUser = CurrentESSession.getUserCode();
             String dbName = StringUtils.EMPTY;
             String tableName = StringUtils.EMPTY;
             String tableNameURI = StringUtils.EMPTY;
             TableDesc tdesc = null;
             ESPRF esprf = new ESPRF(sProfileURI) ;
             HDSService hdsService = (HDSService) clsStaticData.getService(serviceList.STR_HDS);
             dbName = hdsService.getHdsDBName();
             dbData = modify.getFromDBUtilPool(dbName);
             dbSys = modify.getFromDBUtilPool(DMSService.DBdPortalName);
             hdsTreeView = new HdsTrVwExt(currentUser ,dbName);
             String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
             {
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());
				tableNameURI = ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), StringUtils.EMPTY);
				node = new hdsNode(new Long(sNodeId), dbSys, dbData, currentUser);
				if(node.get().getAttr().NodeID() != -1)
				{
					hshmParams.put("TableNameURI" , tableNameURI);
					ESAMngRecords objMngRcds = new ESAMngRecords(tableNameURI , sProfileURI);
					setRcdAttributes(sXmlAttributes , hshmParams , objMngRcds);
					ESARecord objRecord = objMngRcds.addRecord();
					callAuditTrail(null, objRecord.esprfURI() + objRecord.code(), "CreateRecord", null, null);
					hdsTreeView.addObjectToNode(new Long(sNodeId), objRecord.esdbURI().toString(), objRecord.esprfURI().toString(), objRecord.code(), false);
					eltReturn.addContent(formatRes("CreateRecord" , hshmParams , objRecord != null , null , objRecord.uri()));					
				}
				else
				{
					throw new IllegalArgumentException();
				}
             }
			else
			{
				throw new IllegalArgumentException();
			}

             
        }
        catch (Exception e)
        {
             
             e.printStackTrace();
             eltReturn.addContent(formatRes("createObject" , hshmParams , false , e , ""));
             
        }
        finally
        {
        	hdsTreeView.close();
        	if(node != null)
        	{
        		node.close();
        	}
        	if(modify != null)
        	{
            	try {
					modify.close();
					modify.closeDBUtilPool();    
				} catch (Exception e) {
					e.printStackTrace();
					eltReturn.addContent(formatRes("createObject" , hshmParams , false , e , ""));
				}
            	    		
        	}

             end();
        }
        return eltReturn;
    }
    
    protected Element JDOMAddAttachment(String sProfileURI, DataHandler attachment, String sDocName, String sDescription, String sUserCode, String sUserPwd)
    {
        Element eltReturn = getTools().getRoot();
        HashMap<String, String> hshmParams = new HashMap();
        hshmParams.put("DocName" , sDocName);
        hshmParams.put("Description" , sDescription);
        hshmParams.put("ProfileURI" , sProfileURI);
        TmpFile tmp = null;

        try
        {
             beginWs(hshmParams, sUserCode, sUserPwd); 
            tmp = getTempFileFromDataHandler(attachment , sDocName);
         	ESPRF esprf = new ESPRF(sProfileURI) ;
         	String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
         	String dkey = esprf.getPart(ESPRF.PART_PRFLISTID);    
         	String tableName = StringUtils.EMPTY;
         	DMSObject recordObject = null;
         	String docURI = StringUtils.EMPTY;
 			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
 			{
				tableName = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getTDesc().getTableName();
				recordObject = new DMSObject(tableName, dkey);
                ESDocParams docParams = new ESDocParams(tmp.getFileObject());
                docParams.setDescription(sDescription);
                docParams.setDocName(sDocName);
                docURI = recordObject.attach(docParams);
                callAuditTrail(docURI, sProfileURI, "AddAttachment", null, null);
                eltReturn.addContent(formatRes("addAttachment" , hshmParams , true , null , docURI));
                
 			}
 			else
 			{
 				throw new IllegalArgumentException();
 			}
             
        }
        catch (Exception e)
        {
        	clsStaticData.tra.error(e.getMessage(), e);
             eltReturn.addContent(formatRes("addAttachment" , hshmParams , false , e , ""));
             
        }
        finally
        {             
             end();
        }
        return eltReturn;
    }
    
    protected Element JDOMAddAttachmentBase64(String sProfileURI, String sBase64, String sDocName, String sDescription, String sUserCode, String sUserPwd)
    {
        Element eltReturn = getTools().getRoot();
        HashMap<String, String> hshmParams = new HashMap<String, String>();
        hshmParams.put("DocName" , sDocName);
        hshmParams.put("Description" , sDescription);
        hshmParams.put("ProfileURI" , sProfileURI);
        TmpFile tmp = null;
        try
        {
             beginWs(hshmParams, sUserCode, sUserPwd ); 
            tmp = TmpFile.createWith(sDocName);
            tmp = base64ToTmpFile(tmp , sBase64);
         	ESPRF esprf = new ESPRF(sProfileURI) ;
         	String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
         	String dkey = esprf.getPart(ESPRF.PART_PRFLISTID);
         	DMSObject recordObject = null;
         	String tableName = StringUtils.EMPTY;
         	String docURI = StringUtils.EMPTY;
 			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
 			{
				tableName = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getTableId();
				recordObject = new DMSObject(DmsStaticData.getInstance().getDmsTablesMap().get(tableName).getTableName(), dkey);
                ESDocParams docParams = new ESDocParams(tmp.getFileObject());
                docParams.setDescription(sDescription);
                docParams.setDocName(sDocName);
                docURI = recordObject.attach(docParams);
                callAuditTrail(docURI, sProfileURI, "AddAttachmentBase64", null, null);
                eltReturn.addContent(formatRes("addAttachment" , hshmParams , true , null , docURI));   
 			}
 			else
 			{
 				throw new IllegalArgumentException();
 			}
             
        }
        catch (Exception e)
        {
        	
             e.printStackTrace();
             eltReturn.addContent(formatRes("addAttachment" , hshmParams , false , e , ""));
             
        }
        finally
        {
             end();
        }
        return eltReturn;
    }    
    
	protected Element JDOMAddVersionBase64(String sProfileURI, String sBase64, String sDocName, String sDescription,
			String sUserCode, String sUserPwd) {
		Element eltReturn = getTools().getRoot();
		HashMap<String, String> hshmParams = new HashMap();
		hshmParams.put("DocName", sDocName);
		hshmParams.put("Description", sDescription);
		hshmParams.put("ProfileURI", sProfileURI);
		TmpFile tmp = null;
		try {
			beginWs(hshmParams, sUserCode, sUserPwd);

			tmp = TmpFile.createWith(sDocName);
			tmp = base64ToTmpFile(tmp, sBase64);
			String docURI = sProfileURI;
			String newURI = StringUtils.EMPTY;
			ESDocParams docParam = new ESDocParams(tmp.getFileObject());
			docParam.setRevisionType(ESDocParams.REVISION_TYPE_AUTO);
			docParam.setDescription(sDescription);
			docParam.setDocName(sDocName);
			ESDoc objdoc = new ESDoc(new GETDOCS(docURI));
			objdoc.lock(CurrentESSession.getUserCode());
			newURI = objdoc.addRevision(CurrentESSession.getUserCode(), docParam);
			objdoc.unlock(CurrentESSession.getUserCode());
			eltReturn.addContent(formatRes("addVersion", hshmParams, true, null, newURI));
			callAuditTrail(objdoc.getLatestRevision().getURIGETDOCS().toString(), null, "AddVersionBase64", null, null);

		} catch (Exception e) {
			e.printStackTrace();
			eltReturn.addContent(formatRes("addAttachment", hshmParams, false, e, ""));

		} finally {
			end();
		}
		return eltReturn;
	}
    
    protected Element JDOMdeleteRecord(String sProfileURI, String sUserCode, String sUserPwd)
    {
        Element eltReturn = getTools().getRoot();
        HashMap<String, String> hshmParams = new HashMap();
        hshmParams.put("ProfileURI" , sProfileURI);
        DMSModifyFcts modify = null;
        boolean isOk = true;
        Long lBegin = 0L;
        Long lEnd = 0L;
        HdsTrVwExt hdsTreeView = null;
        try
        {
        	beginWs(hshmParams, sUserCode, sUserPwd);
        	String currentUser = CurrentESSession.getUserCode();
        	HDSService hdsService = (HDSService) clsStaticData.getService(serviceList.STR_HDS);
        	String dbName = hdsService.getHdsDBName();//TODO
        	ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
        	modify = new DMSModifyFcts(arrerr);
        	hdsTreeView = new HdsTrVwExt(currentUser , dbName);
        	DmsRecycleBinActionManager recycleBinManager = new DmsRecycleBinActionManager();

        	ESPRF esprf = new ESPRF(sProfileURI) ;
        	String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
        	String dkey = esprf.getPart(ESPRF.PART_PRFLISTID);
        	HdsDataListDbObject hdsDataLstObj = HdsDataListDbObject.getHdsDataLstByObjectId(prfCode, dkey);
        	if(hdsDataLstObj.exists())
        	{
            	String nodeId = hdsDataLstObj.getNodeId();
            	String objectKey = hdsDataLstObj.getDkey();
            	lBegin = System.currentTimeMillis();
            	recycleBinManager.permaDeleteSubObject(new hdsObjectRight(HdsDataListDbObject.getDMSDBName()), hdsTreeView, objectKey, nodeId,
                       modify );
            	lEnd = System.currentTimeMillis();
            	modify.commitDBUtilPool();
            	modify.doJobOnCommit(lEnd-lBegin);
            	eltReturn.addContent(formatRes("deleteRecord" , hshmParams , isOk , null , ""));
            	callAuditTrail(null,sProfileURI, "deleteRecord", null, null);
        	}
        	else
        	{
        		isOk = false;
        		eltReturn.addContent(formatRes("deleteRecord" , hshmParams , isOk , null , "Record doesn't exist"));
        	}
        	
        }
        catch (Exception e)
        {
        	isOk = false;
             e.printStackTrace();
             try {
				modify.rollBackDBUtilPool();
			} catch (SQLException e1) {
				e1.printStackTrace();
				eltReturn.addContent(formatRes("deleteRecord" , hshmParams , false , e , ""));
			}
             eltReturn.addContent(formatRes("deleteRecord" , hshmParams , false , e , ""));
        }
        finally
        {
    		try {
            	if(null != modify)
            	{
            		modify.close();
            		modify.closeDBUtilPool();
            	}
            	if(null != hdsTreeView)
            	{
            		hdsTreeView.close();
            	}
            	
                 end();    			
    		}
    		 catch (Exception e) {
    			 eltReturn.addContent(formatRes("deleteRecord" , hshmParams , false , e , ""));
					e.printStackTrace();
				}

             
        }
        return eltReturn;        
    }    
    
    protected Element JDOMdeleteAttachment(String sProfileURI, String sUserCode, String sUserPwd)
    {
        Element eltReturn = getTools().getRoot();
        HashMap<String, String> hshmParams = new HashMap<String, String>();
        hshmParams.put("ProfileURI" , sProfileURI);
        try
        {
        	beginWs(hshmParams, sUserCode, sUserPwd);
        	String docURI = sProfileURI;
        	
        	
        	ESDoc doc = new ESDoc(docURI);
        	if(doc!= null && doc.exists())
        	{
            	doc.delete(true);    
            	callAuditTrail(docURI, null, "deleteAttachment", null, null);
            	eltReturn.addContent(formatRes("deleteAttachment" , hshmParams , true , null , ""));        		
        	}
        	else
        	{
        		eltReturn.addContent(formatRes("deleteAttachment" , hshmParams , false , null , "Attachment not found"));
        	}

        }
        catch (Exception e)
        {
             eltReturn.addContent(formatRes("deleteAttachment" , hshmParams , false , e , ""));
        }
        finally
        {
             end();    			
        }
        return eltReturn;        
    }
    
    protected Element JDOMgetAttachmentBase64(String sProfileURI, String sUserCode, String sUserPwd)
    {
        Element eltReturn = getTools().getRoot();
        HashMap<String, String> hshmParams = new HashMap();
        hshmParams.put("ProfileURI" , sProfileURI);
        try
        {
            beginWs(hshmParams, sUserCode, sUserPwd);

        	 String docUri = sProfileURI;
            ESADocument objdoc = new ESADocument(docUri);
            eltReturn = objdoc.obtainBase64Content();
            eltReturn.addContent(formatRes("getAttachmentBase64" , hshmParams , true , null , "")); 
            callAuditTrail(sProfileURI,null, "getAttachmentBase64", null, null);
        }
        catch (Exception e)
        {
             
             e.printStackTrace();
             eltReturn.addContent(formatRes("getAttachmentBase64" , hshmParams , false , e , e.toString()));
             
        }
        finally
        {
             
             end();
        }
        return eltReturn;
    }
    
    protected Element JDOMGetAttachmentsBulk(String sAttachmentsList, String sUserCode, String sUserPwd)
    {
         Element eltReturn = getTools().getRoot();
         HashMap<String, String> hshmParams = new HashMap();
         hshmParams.put("ProfileURI" , sAttachmentsList);
         Element eltDocuments = new Element("Documents");
         try
         {
        	 boolean isOk = true;
              beginWs(hshmParams, sUserCode, sUserPwd);
              if(sAttachmentsList == null || sAttachmentsList.isEmpty())
              {
            	  throw new IllegalArgumentException("list is empty");
              }
              
         	 String[] idList = sAttachmentsList.split(",");
         	 List<String> idArray = new ArrayList<String>();
         	 
         	 if(idList != null && idList.length > 0)
         	 {
         		 idArray = Arrays.asList(idList);

				for(String id: idArray)
				{
					Element eltDocument = new Element("Document");
					Element eltURI = new Element("URI");
					eltDocument.addContent(eltURI);
					eltURI.setText(id);
					Element eltExists = new Element("Exists");
					eltDocument.addContent(eltExists);
					ESDoc doc = new ESDoc(id);
					if(doc.exists())
					{
						eltExists.setText("true");
						Element eltFile = new Element("File");
						Element eltName = new Element("Name");
						eltName.setText(doc.getDocName());
						Element eltDescription = new Element("Description");
						eltDescription.setText(doc.getDescription());
						Element eltExtension = new Element("Extension");
						eltExtension.setText(FilenameUtils.getExtension(doc.getDocName()));
						Element eltSize = new Element("Size");
						eltSize.setText(new Long( doc.getLatestRevision().getFileSize()).toString());
						eltFile.addContent(eltName);
						eltFile.addContent(eltDescription);
		            	eltFile.addContent(eltExtension);
		            	eltFile.addContent(eltSize);
		            	eltDocument.addContent(eltFile);
		            	callAuditTrail(id,null, "getAttachmentBulk", null, null);
					}
					else
					{
						eltExists.setText("false");
					}					
					eltDocuments.addContent(eltDocument);

					
				}
				eltReturn.addContent(eltDocuments);
             	 
         	 }
  			else
  			{
  				isOk = false;
  			}
         	if(!isOk)
         	{
         		throw new DMSException(DMS_ERROR.ATTACH_Error);
         	}
              
         }
         catch (Exception e)
         {
              
              e.printStackTrace();
              eltReturn.addContent(formatRes("getAttachmentsBulk" , hshmParams , false , e , ""));
              
         }
         finally
         {
              
              end();
         }
         return eltReturn;
    }
    
    protected Element JDOMGetRecord(String sProfileURI, String sUserCode, String sUserPwd, String callingMethod)
    {
        Element eltWithoutModif = getTools().getRoot();
        Element eltReturn = getTools().getRoot();
        HashMap<String, String> hshmParams = new HashMap();
        hshmParams.put("ProfileURI" , sProfileURI);
        
        //hshmParams.put("ObjectURI" , sObjectURI);
        DmsContentTypeObject contentType = null;
        String objectUri = StringUtils.EMPTY;
        TableDesc tdesc = null;
        try
        {
             beginWs(hshmParams, sUserCode, sUserPwd);
         	 ESPRF esprf = new ESPRF(sProfileURI) ;
         	 String modifiedProfileURI = esprf.toURI(esprf.getPart(ESPRF.PART_PRFDBNAME), esprf.getPart(ESPRF.PART_PRFCODE), StringUtils.EMPTY);
         	 String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
         	 String dkey = esprf.getPart(ESPRF.PART_PRFLISTID);
 			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
			{
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());
				objectUri = ESDB.toURI(tdesc.getDBName(), tdesc.getDBName(), dkey);/*tdesc.getTableName()*/
				ESARecord objRcd = new ESARecord(objectUri , modifiedProfileURI);
	             if (1==1)
	             {
	            	 eltWithoutModif = objRcd.get(true , false);
	            	 Element eltRecords = eltWithoutModif.getChild("Records");
	            	 Element eltInformation = eltWithoutModif.getChild("information");
	            	 
	            	 eltRecords.detach();
	            	 eltInformation.detach();
	                 eltReturn.addContent(eltRecords);
	                 eltReturn.addContent(getAttachmentPrfUris(prfCode, dkey));
	                 eltReturn.addContent(eltInformation);
	                 callAuditTrail(null,sProfileURI, callingMethod, null, null);
	             }
	             else
	             {
	                  eltReturn.addContent(formatRes("Connect" , hshmParams , false , null , "NoRights"));
	             }
			}
 			else
 			{
 				throw new IllegalArgumentException();
 			}
        }
        catch (Exception e)
        {
             e.printStackTrace();
             eltReturn.addContent(formatRes("getRecord" , hshmParams , false , e , ""));
             
        }
        finally
        {
             
             end();
        }
        return eltReturn;
    }
    
    private boolean canRead(ESARecord objRcd)
    {
         return hasRight(objRcd , 0);
    }
    
    private boolean hasRight(ESARecord objRcd, int iRightNum)
    {
         boolean bReturn = true;
         if (objRcd.prfCode().length() > 0)
         {
              bReturn = false;
              hdsObjectRight hdsObjectRights = new hdsObjectRight(objRcd.dbname());
              boolean[] tabRights = hdsObjectRights.getRights(objRcd.prfSysDBName() , objRcd.prfCode() , objRcd.code() , getUsercode());
              
              if (tabRights[iRightNum])
              {
                   bReturn = true;
              }
              else
              {
                   bReturn = false;
              }
         }
         return bReturn;
    }
    
    private Element getAttachmentPrfUris(String prfCode, String dkey) throws Exception
    {
    	ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
    	DMSModifyFcts modify = null;
        DBObject attachmentObj = null;
        Element eltDocuments = new Element("Documents");
        List<ESDocAPI> attachmentsList = new ArrayList<ESDocAPI>(); 
    	try
    	{
    		
    		modify = new DMSModifyFcts(arrerr);
    		HdsDataListDbObject recordDataLstObj = HdsDataListDbObject.getHdsDataLstByObjectId(prfCode, dkey, modify);
    		if(recordDataLstObj.getID() != null)
    		{
    			attachmentsList = new DmsRecordManager().getRecordDocs(hdsTools.T_HDSDATALST.NAME, recordDataLstObj.getID(), modify);
    			if(attachmentsList != null && !attachmentsList.isEmpty())
    			{
    				for(ESDocAPI doc : attachmentsList)
    				{
    					Element eltDocument = new Element("Document");
    					Element eltURI = new Element("URI");
    					eltDocument.addContent(eltURI);
    					eltURI.setText(doc.getURI());
		            	Element eltFile = new Element("File");
		            	Element eltName = new Element("Name");
		            	eltName.setText(doc.getDocName());
		            	Element eltDescription = new Element("Description");
		            	eltDescription.setText(doc.getDescription());
		            	   
		            	Element eltExtension = new Element("Extension");
		            	eltExtension.setText(FilenameUtils.getExtension(doc.getDocName()));
		            	   
		            	Element eltSize = new Element("Size");
		            	eltSize.setText(new Long( doc.getLatestRevision().getFileSize()).toString());
		            	eltFile.addContent(eltName);
		            	eltFile.addContent(eltDescription);
		            	eltFile.addContent(eltExtension);
		            	eltFile.addContent(eltSize);
		            	eltDocument.addContent(eltFile);
		            	eltDocuments.addContent(eltDocument);
    				}

    			}
    			
    		}
    		 
    	}
    	finally {
			if(null != modify)
			{
				modify.close();
				modify.closeDBUtilPool();
			}
		}
    	return eltDocuments;
    	
    }
    
    private TmpFile base64ToTmpFile(TmpFile tmpFile, String sBase64) throws IOException, Exception
    {
         byte[] decodedPage = new Base64String(sBase64).decode();
         File fileBase64 = new File(tmpFile.getFileObject().getAbsolutePath());
         FileOutputStream fos = new FileOutputStream(fileBase64);
         BufferedOutputStream bops = new BufferedOutputStream(fos);
         bops.write(decodedPage);
         bops.flush();
         bops.close();
         fos.close();
         return tmpFile;
    }
    
    private boolean beginWs(HashMap<String, String> hshmParams,String sUserName, String sUserPwd) throws Exception
    {
    	HttpServletRequest srvreq = (HttpServletRequest)MessageContext.getCurrentContext().getProperty(HTTPConstants.MC_HTTP_SERVLETREQUEST);
    	
    	boolean encryptionFound = false;
    	String username = (String)MessageContext.getCurrentContext().getProperty(javax.xml.rpc.Stub.USERNAME_PROPERTY);
    	String encryptedPassword = (String)MessageContext.getCurrentContext().getProperty(javax.xml.rpc.Stub.PASSWORD_PROPERTY);
    	//MessageContext.getCurrentContext().getProperty(javax.xml.rpc.Stub.PASSWORD_PROPERTY)
    	clsStaticData.tra.fatal("========================"+CST_USERCODE+"======================="+sUserName);
    	clsStaticData.tra.fatal("========================"+CST_USERPWD+"======================="+sUserPwd);
        if(Strings.isNullOrEmpty(sUserName) || Strings.isNullOrEmpty(sUserPwd)){
        	clsStaticData.tra.fatal((Object)"No credentials found in context", (Throwable) new AuthenticationException("No credentials found in context"));
        	throw new AuthenticationException("No credentials found in context");
        }
    	if(sUserName != null && !sUserName.isEmpty()
    			&& sUserPwd != null && !sUserPwd.isEmpty())
    	{
			MessageContext.getCurrentContext().getSession().set(CST_USERCODE, sUserName);
			MessageContext.getCurrentContext().getSession().set(CST_USERPWD, sUserPwd);
			String passToAuthenticate = "";
            if (sUserPwd != null && sUserPwd.length() > 0) {
                byte[] bPwd = new Base64String(sUserPwd).decode();
                passToAuthenticate = new String(bPwd).trim();
            }

            if (sUserName != null && sUserName.length() > 0 && sUserName != null) {
                connect(sUserName, passToAuthenticate);
            }			
			encryptionFound = true;
    	}
    	
    	if(username != null && !username.isEmpty()
    			&& encryptedPassword != null && !encryptedPassword.isEmpty() && !encryptionFound)
    	{
			MessageContext.getCurrentContext().getSession().set(CST_USERCODE, username);
			MessageContext.getCurrentContext().getSession().set(CST_USERPWD, encryptedPassword);
			encryptionFound = true;
    	}
    	if(!encryptionFound)
    	{
    		try
    		{
        		username = ((SOAPBodyElement) (MessageContext.getCurrentContext().getCurrentMessage().getSOAPBody().getElementsByTagName("credentials").item(0))).getElementsByTagName(CST_USERCODE).item(0).getChildNodes().item(0).toString();
        		encryptedPassword = ((SOAPBodyElement) (MessageContext.getCurrentContext().getCurrentMessage().getSOAPBody().getElementsByTagName("credentials").item(0))).getElementsByTagName(CST_USERPWD).item(0).getChildNodes().item(0).toString();
            	if(username != null && !username.isEmpty()
            			&& encryptedPassword != null && !encryptedPassword.isEmpty())
            	{
        			MessageContext.getCurrentContext().getSession().set(CST_USERCODE, username);
        			MessageContext.getCurrentContext().getSession().set(CST_USERPWD, encryptedPassword);
        			encryptionFound = true;
            	}    			
    		}
    		catch(Exception e)
    		{
    			clsStaticData.tra.fatal("minor error",e);
    		}    		
    	}

    	
    	if (srvreq != null && !encryptionFound) {
    		
    		if(srvreq.getHeader(CST_USERCODE) != null && !srvreq.getHeader(CST_USERCODE).isEmpty() && srvreq.getHeader(CST_USERPWD)!= null && !srvreq.getHeader(CST_USERPWD).isEmpty())
    		{
    			MessageContext.getCurrentContext().getSession().set(CST_USERCODE, srvreq.getHeader(CST_USERCODE));
    			MessageContext.getCurrentContext().getSession().set(CST_USERPWD, srvreq.getHeader(CST_USERPWD));
    			encryptionFound = true;
    		}
    		
    		
    	}
    	
    	if(!encryptionFound)
    	{
    		try
    		{
    			clsStaticData.tra.fatal(MessageContext.getCurrentContext().getCurrentMessage().getSOAPHeader().getElementsByTagName("credentials").item(0).toString());
    			clsStaticData.tra.fatal(((SOAPHeaderElement) (MessageContext.getCurrentContext().getCurrentMessage().getSOAPHeader().getElementsByTagName("credentials").item(0))).getElementsByTagName(CST_USERCODE).item(0).toString());
    			clsStaticData.tra.fatal(((SOAPHeaderElement) (MessageContext.getCurrentContext().getCurrentMessage().getSOAPHeader().getElementsByTagName("credentials").item(0))).getElementsByTagName(CST_USERPWD).item(0).toString());
        		username = ((SOAPHeaderElement) (MessageContext.getCurrentContext().getCurrentMessage().getSOAPHeader().getElementsByTagName("credentials").item(0))).getElementsByTagName(CST_USERCODE).item(0).getChildNodes().item(0).toString();
        				//getElementsByTagName(CST_USERCODE).item(0).getChildNodes().item(0).toString();
        		//encryptedPassword = MessageContext.getCurrentContext().getCurrentMessage().getSOAPHeader().getElementsByTagName(CST_USERPWD).item(0).getChildNodes().item(0).toString();
        		encryptedPassword = ((SOAPHeaderElement) (MessageContext.getCurrentContext().getCurrentMessage().getSOAPHeader().getElementsByTagName("credentials").item(0))).getElementsByTagName(CST_USERPWD).item(0).getChildNodes().item(0).toString();
            	if(username != null && !username.isEmpty()
            			&& encryptedPassword != null && !encryptedPassword.isEmpty())
            	{
        			MessageContext.getCurrentContext().getSession().set(CST_USERCODE, username);
        			MessageContext.getCurrentContext().getSession().set(CST_USERPWD, encryptedPassword);
        			encryptionFound = true;
            	}    			
    		}
    		catch(Exception e)
    		{
    			clsStaticData.tra.fatal("minor error",e);
    		}

    	}
    	
    	
    	if(begin(hshmParams)){
    		filldefaultdepartmentsession();
    		return true;
    	}	
    	else
    		return false;
    }
    
    public void filldefaultdepartmentsession() throws Exception
	{
		UserAPI userAPI = new UserAPI(CurrentESSession.getUserCode());		
		Vector<RoleAPI> r = userAPI.getRoles();
		JSONArray jsonRet = new JSONArray();
		int cntRole = 0;
		DBUtil dbUtil = null;
		try{
			dbUtil = new DBUtil();
			String defaultDeptexist = "false";
			String defaultDept = SqlTool.selectOneString("dPortal", "select DMS_DEFAULT_DEPT from csuser where usercode = '"+ CurrentESSession.getUserCode()+"'");
			if(defaultDept != null && !"".equals(defaultDept) && !"null".equals(defaultDept))
				defaultDeptexist = SqlTool.selectOneString("dPortal", "select case when count(1) > 0 then 'true' else 'false' end as defaultexist "
					+ "from csuser u, csuserroles ur where ur.userkey = u.dkey and u.USERCODE = '"+ CurrentESSession.getUserCode()+"' and ur.ROLEKEY = " +defaultDept);
			
			RoleAPI roleAPI =null;
			if(defaultDept != null && !"".equals(defaultDept) && !"null".equals(defaultDept) && "true".equals(defaultDeptexist)){
				roleAPI = new RoleAPI(Long.parseLong(defaultDept));
			}
//			else if(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId") != null 
//					&& !"".equals(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString())
//					&& !"null".equals(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString()) && "true".equals(defaultDeptexist))
//			{
//				roleAPI = new RoleAPI(Long.parseLong(CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString()));
//			}
			else{
				String integrationCts = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "Permission_Integrated_CTS", "");
				for (RoleAPI RoleAPI1  : r) {
					if (StringUtils.isNotBlank(RoleAPI1.getRole().getRoleAppName())) {
						if("true".equals(integrationCts))
						{
							cntRole = SqlTool.selectOneInteger("CTS", "select count(1) from CTS_ROLE_ORG where ROLE_NAME = '" + RoleAPI1.getRole().getRoleName() + "'"
									+ " and exists (select 1 from "+dbUtil.getDBShema()+".csuserroles where rolekey = " + roleAPI.getRole().getRoleName() 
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
					CurrentESSession.setAttribute("dmsUserDefaultDepartment", roleAPI.getRole().getRoleID());
					CurrentESSession.setAttribute("dmsUserDefaultDepartmentId", (new RoleAPI(Long.parseLong(roleAPI.getRole().getRoleID()+""))).getRole().getRoleID());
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
	}
    
	public static boolean isNumeric(String strNum) 
	{
		if (strNum == null) {
			return false;
		}
	    try {
	        double d = Double.parseDouble(strNum);
	    } catch (NumberFormatException nfe) {
	        return false;
	    }
	    return true;
	}
	
	 public static void callAuditTrail(String itemId, String recordUri, String actionName, String nodeId, ESDocAPI docApi) throws Exception 
	 {
		 if(itemId != null && itemId.indexOf("DocMapCSDOCS.dPortal/") < 0)
			 itemId = "getdocs:///DocMapCSDOCS.dPortal/" + itemId;
			
	     String allowAudit = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "AllowViewerAuditTrail", "");
	     if("true".equals(allowAudit))
	     {
	     	AuditTrailDbObject.saveWebServiceTrail(actionName,nodeId, recordUri,itemId,null,"SOAP");
	     }
	}
}