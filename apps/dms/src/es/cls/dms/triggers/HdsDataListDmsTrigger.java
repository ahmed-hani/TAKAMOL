package es.cls.dms.triggers;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;

import com.aspose.email.Attachment;
import com.aspose.email.MailMessage;

import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.db.trigger.ITrigger;
import es.cls.core.db.trigger.TriggerCommon;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.baseclass.DMSDocumentManager;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.dbo.ContentTypeAttachDbObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsAttachmentDBObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsLinkDBObject;
import es.cls.dms.dbo.DmsSessionVariables;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.doc.ESDocAPI;
import es.cls.hds.hdsTools;
import es.cls.pool.TmpFile;

public class HdsDataListDmsTrigger extends TriggerCommon implements ITrigger
{
     
     public static Map<String, List<String>> profileLinking = null;
     
     public static Map<String, String>       fieldProfile   = null;
     
     public HdsDataListDmsTrigger(String strDBName, String strTableName, String strRecordKey)
     {
          super(strDBName , strTableName , strRecordKey);
          
          profileLinking = new ConcurrentHashMap<String, List<String>>();
          fieldProfile = new ConcurrentHashMap<String, String>();
          
     }
     
     @Override
     public void handleInsert() throws Exception
     {
    	 handleAttachmentDmsLink();
     }
     
     private void handleOutlookHdsDmsCleaning() throws Exception
     {
/*          try
          { 
        	  HdsDataListDbObject newHdsList = new HdsDataListDbObject(getRecordKey());
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage());
               // throw new DMSException(e.getMessage());
          }*/
     }
     
     private void handleAttachmentDmsLink() throws Exception
     {
          try
          {
        	  boolean isAttachment = true;
               HdsDataListDbObject newHdsList = new HdsDataListDbObject(getRecordKey());
               ConcurrentHashMap<String, TableDesc> dmsTableStaticData = DmsStaticData.getInstance().getDmsTablesMap();
               ConcurrentHashMap<String, DmsContentTypeObject> dmsContentTypeStaticData = DmsStaticData.getInstance()
                         .getDmsContentTypeProfileCodeMap();
               DmsContentTypeObject dmsCttObject = new DmsContentTypeObject(clsStaticData.getParamString(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1"));
               
               String profileCode = newHdsList.getObjTablename();
               
               DmsContentTypeObject contentType = dmsContentTypeStaticData.get(profileCode);
               
               if (contentType.getType().equals(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD))
               {
                    DMSObject object = new DMSObject(dmsTableStaticData.get(contentType.getTableId()).getTableName() , newHdsList.getObjDkey());
                    
                    ESDocAPI[] attachedFiles = object.getAttachedFiles();
                    if (attachedFiles.length > 0)
                    {
                         DMSObject dmsObj = null;
                         DmsLinkDBObject linkObj = null;
                         for (ESDocAPI docApi : attachedFiles)
                         {
                              dmsObj = new DMSObject(DmsStaticData.getInstance().getDmsTablesMap().get(dmsCttObject.getTableId()).getTableName() ,
                                        null);
                              dmsObj.save();
                              ContentTypeAttachDbObject singleObject = (ContentTypeAttachDbObject) new DMSDocumentManager().uploadFile(
                                        Long.valueOf(newHdsList.getNodeId()) , docApi.getFile() , true , "AddToRecord" ,
                                        clsStaticData.getParamString(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1") , dmsObj.getID(),isAttachment,null);
                              
                              linkObj = new DmsLinkDBObject();
                              linkObj.setTableId1(DmsStaticData.getInstance().getDmsTablesMap().get(hdsTools.T_HDSDATALST.TableName).getTableKey());
                              linkObj.setRecordId1(String.valueOf(getRecordKey()));
                              linkObj.setTableId2(DmsStaticData.getInstance().getDmsTablesMap().get(hdsTools.T_HDSDATALST.TableName).getTableKey());
                              linkObj.setRecordId2(singleObject.getHDS_DATALST_KEY());
                              
                              linkObj.save();
                              docApi.delete(true);
                              
                         }
                            
                    }
                    if (CurrentESSession.getAttribute(DmsSessionVariables.OUTLOOK_RELINK) != null)
                    {
                    	DmsLinkDBObject linkObj = null;
/*                         
                         
                         linkObj.setTableId1(DmsStaticData.getInstance().getDmsTablesMap().get(hdsTools.T_HDSDATALST.TableName).getTableKey());
                         linkObj.setRecordId1(String.valueOf(getRecordKey()));
                         linkObj.setTableId2(DmsStaticData.getInstance().getDmsTablesMap().get(hdsTools.T_HDSDATALST.TableName).getTableKey());
                         linkObj.setRecordId2((String) CurrentESSession.getAttribute(DmsSessionVariables.OUTLOOK_RELINK));
                         
                         linkObj.save();
*/                         
                         HdsDataListDbObject hdsObject = new HdsDataListDbObject(
                                   (String) CurrentESSession.getAttribute(DmsSessionVariables.OUTLOOK_RELINK));
                         
                         contentType = dmsContentTypeStaticData.get(hdsObject.getObjTablename());
                         
                         if (contentType.getType().equals(DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT))
                         {
                              ContentTypeAttachDbObject connectorObject = new ContentTypeAttachDbObject(hdsObject.getObjDkey());
                              if(connectorObject.getATTACHMENT_RECORDKEY() != null && !connectorObject.getATTACHMENT_RECORDKEY().isEmpty())
                              {
                                  DmsAttachmentDBObject attchObj = new DmsAttachmentDBObject(connectorObject.getATTACHMENT_RECORDKEY());
                                  
                                  attachedFiles = attchObj.getAttachedFiles();

                              }
                              else
                              {
                            	  attachedFiles = connectorObject.getAttachedFiles();
                            	  if(attachedFiles != null && attachedFiles.length == 1 && (("eml".equalsIgnoreCase(FilenameUtils.getExtension(attachedFiles[0].getFileName())) || "msg".equalsIgnoreCase(FilenameUtils.getExtension(attachedFiles[0].getFileName())))) )
                            	  {
                                	  connectorObject.setHDS_DATALST_KEY(hdsObject.getDkey());
                                	  DmsAttachmentDBObject attachment = new DmsAttachmentDBObject();
                                	  attachment.setFILE_NAME(attachedFiles[0].getFileName());
                                	  attachment.save();
                                	  connectorObject.setHDS_DATALST_KEY(hdsObject.getDkey());                            		  
                                	  connectorObject.setATTACHMENT_RECORDKEY(attachment.getID());
                                	  connectorObject.setATTACHMENT_TABLEID(DmsStaticData.getInstance().getDmsTablesMap().get(DmsAttachmentDBObject.TABLE.DB_TABLE_NAME).getTableKey());
                                	  connectorObject.save();
                            	  }

                              }
                              if (attachedFiles.length > 0)
                              {
                                   String extension = "";
                                   for (ESDocAPI docApi : attachedFiles)
                                   {
                                        extension = FilenameUtils.getExtension(docApi.getFileName());
                                        
                                        if ("eml".equals(extension) || "msg".equals(extension))
                                        {
                                        	
                                             MailMessage msgs = MailMessage.load(docApi.getFile().getAbsolutePath());
                                             
                                             for (int i = 0; i < msgs.getAttachments().size(); i++)
                                             {
                                                  Attachment att = (Attachment) msgs.getAttachments().get_Item(i);
                                                  System.out.println("Attachment Name: " + att.getName());
                                                  
                                                  DMSObject dmsObj = new DMSObject(DmsStaticData.getInstance().getDmsTablesMap()
                                                            .get(dmsCttObject.getTableId()).getTableName() , null);
                                                  dmsObj.save();
                                                  
                                                  TmpFile file = TmpFile.createNew("Mail" , FilenameUtils.getExtension(att.getName()) , true);
                                                  OutputStream outputStream = new FileOutputStream(file.getFileObject());
                                                  IOUtils.copy(att.getContentStream() , outputStream);
                                                  outputStream.close();
                                                  
                                                  ContentTypeAttachDbObject singleObject = (ContentTypeAttachDbObject) new DMSDocumentManager()
                                                            .uploadFile(Long.valueOf(newHdsList.getNodeId()) , file.getFileObject() , true ,
                                                                      "AddToRecord" ,
                                                                      clsStaticData.getParamString(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1") ,
                                                                      dmsObj.getID() , att.getName(), isAttachment,null);
                                                  
                                                  linkObj = new DmsLinkDBObject();
                                                  linkObj.setTableId1(DmsStaticData.getInstance().getDmsTablesMap()
                                                            .get(hdsTools.T_HDSDATALST.TableName).getTableKey());
                                                  linkObj.setRecordId1(String.valueOf(getRecordKey()));
                                                  linkObj.setTableId2(DmsStaticData.getInstance().getDmsTablesMap()
                                                            .get(hdsTools.T_HDSDATALST.TableName).getTableKey());
                                                  linkObj.setRecordId2(singleObject.getHDS_DATALST_KEY());
                                                  
                                                  linkObj.save();
                                                  // docApi.delete(true);
                                             }
                                             
                                             DMSObject dmsObj = new DMSObject(DmsStaticData.getInstance().getDmsTablesMap()
                                                       .get(dmsCttObject.getTableId()).getTableName() , null);
                                             dmsObj.save();
                                             
                                             ContentTypeAttachDbObject singleObject = (ContentTypeAttachDbObject) new DMSDocumentManager()
                                                       .uploadFile(Long.valueOf(newHdsList.getNodeId()) , docApi.getFile() , true ,
                                                                 "AddToRecord" ,
                                                                 clsStaticData.getParamString(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1") ,
                                                                 dmsObj.getID() , docApi.getFile().getName(), isAttachment,null);
                                             
                                             linkObj = new DmsLinkDBObject();
                                             linkObj.setTableId1(DmsStaticData.getInstance().getDmsTablesMap()
                                                       .get(hdsTools.T_HDSDATALST.TableName).getTableKey());
                                             linkObj.setRecordId1(String.valueOf(getRecordKey()));
                                             linkObj.setTableId2(DmsStaticData.getInstance().getDmsTablesMap()
                                                       .get(hdsTools.T_HDSDATALST.TableName).getTableKey());
                                             linkObj.setRecordId2(singleObject.getHDS_DATALST_KEY());
                                             
                                             linkObj.save();                                             
                                        }
                                        
                                   }
                                   
                              }
                              
                         }
                         CurrentESSession.setAttribute(DmsSessionVariables.OUTLOOK_RELINK , null);
                    }
               }
               else if(CurrentESSession.getAttributeString("FROM_OUTLOOK" , "").equalsIgnoreCase("true"))
               {
           		   CurrentESSession.setAttribute(DmsSessionVariables.OUTLOOK_RELINK , getRecordKey());
           		   CurrentESSession.setAttribute("FROM_OUTLOOK" , (Object)"false");
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage());
               // throw new DMSException(e.getMessage());
          }
     }
     
     private void handleRecordLinking() throws Exception
     {
     }
     
}
