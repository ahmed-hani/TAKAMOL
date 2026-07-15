package es.cls.dms.baseclass;

import java.io.File;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import com.sun.star.lang.IllegalArgumentException;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.ocr.IOcr;
import es.cls.core.ocr.IOcr.OcrLang;
import es.cls.core.ocr.api.OcrAPI;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.MiscTool;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.FilteredTableDesc;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.coreext.definitions.ViewObject;
import es.cls.dms.coreext.definitions.ViewsFactory;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.ContentTypeAttachDbObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsAttachmentDBObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsMetaSearchDbObject;
import es.cls.dms.dbo.DmsRecycleBinAction;
import es.cls.dms.dbo.DmsSessionVariables;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.dbo.mappings.DmsDocInfo;
import es.cls.dms.dbo.mappings.UploadResult;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.dms.doc.ESDocRecordExt;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.dms.utils.DmsJavaUtils;
import es.cls.dms.utils.SessionFile;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRevision;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNodeRight;
import es.cls.hds.hdsObjectRight.infoRightsObject;
import es.cls.hds.hdsTools;
import es.cls.prf.prfProfileAPI;
import es.cls.sis.IncIndexManager;
import es.cls.uri.ESURIException;
import es.cls.uri.URISolver;
import es.cls.uri.driver.GETDOCS;
import hdsext.hdsNodeRightExt;

public class DmsDocumentManagerExt
{
     public static class CSDOCSExt
     {
          public static final String FILESIZE = "FILESIZE";
     }
     
     public enum LOCK_STATUS {
          BYUSER, LOCKED, UNLOCKED
     }
     
     public DmsDocumentManagerExt()
     {
     }
     
     public DMSObject addSingleDocument(Long nodeId, DmsContentTypeObject contentType, File attachment, String docName, String description, DMSObject metadata, boolean isFilingRule, DMSModifyFcts modify) throws Exception
     {
    	 //add object to node
    	 //attach attachment to object

    	 HdsTrVwExt hdsDmsTree = null;
    	 DBUtil dbUtil = null;
    	 hdsNodeRightExt nodeRight = null;
    	 
    	 prfProfileAPI profile = null;
    	 
    	 try
    	 {
    		 hdsDmsTree = new HdsTrVwExt(CurrentESSession.getUserCode() , DMSService.DBName);
    		 dbUtil = new DBUtil(DMSService.DBName);
    		 nodeRight = new hdsNodeRightExt(dbUtil , null);
    		 Long hdsObjectId = null;
    		 
			if (!nodeRight.getArrayRights(String.valueOf(nodeId), false)[hdsNodeRight.infoRightsNode._cstNumLinkObject]
					|| !nodeRight.getArrayRights(String.valueOf(nodeId),
							false)[hdsNodeRight.infoRightsNode._cstNumWrite])
             {
                  throw new DMSException(DMS_ERROR.PERMISSON_ERROR , DMSException.CreateErrorMessage(""));
             }
			
			if(contentType == null)
			{
				throw new IllegalArgumentException();
			}
			
			if(metadata == null || !metadata.exists())
			{
				throw new IllegalArgumentException();
			}
			
			profile = new prfProfileAPI(contentType.getHdsprofile());
			
			if(!isFilingRule)
			{
				if(docName == null || docName.isEmpty())
				{
					docName = metadata.getID();
				}
				
				hdsObjectId = hdsDmsTree.addObjToNode(nodeId , metadata.getURI() , profile.toURI().toString() , docName , false ,
                        modify);
				
				if(hdsObjectId == -1L)
				{
					throw new DMSException(DMS_ERROR.CANT_UPLOAD);
				}

				uploadFile(docName, description, attachment, metadata, modify);
			}
    	 }
    	 catch(Exception ex)
    	 {
    		 throw ex;
    	 }
    	 finally
    	 {
    		 if(hdsDmsTree != null)
    		 {
    			 hdsDmsTree.close();
    		 }
    		 if(dbUtil != null)
    		 {
    			 dbUtil.close();
    		 }
    	 }

    	 return metadata;
     }
     
     public ESDocAPI uploadFile(String docName, String description, File attachment, DMSObject object, DMSModifyFcts modify) throws Exception
     {
			if(attachment == null || !attachment.exists())
			{
				throw new DMSException(DMS_ERROR.FILE_EXIST);
			}
			ESDocParams docParams = new ESDocParams(attachment);
			docParams.setDocName(docName);
			docParams.setDescription(description);
			
			ESDocAPI[] docAPIList = object.getAttachedFiles(modify);
			ESDocAPI docAPI = null;
			
			if(docAPIList.length == 0)
			{
				object.attach(docParams, modify);
			}
			else if(docAPIList.length == 1)
			{
				docAPI = docAPIList[0];
				ESDocRecordExt doc;
				docAPI.lock();
				docAPI.addRevision(docParams);
				docAPI.unlock();
			}
			
    	 return object.getAttachedFiles(modify)[0];
     }

     private void copyContentAttributesOfContents(DBObject oldCtObject, DBObject newCtObject) throws DMSException
     {
          TableDesc tableDesc;
          try
          {
               tableDesc = new TableDesc(oldCtObject.getDBName() , newCtObject.getTableName());
               
               String allFieldsString = tableDesc.getAllFields("update");
               
               Vector<String> allFields = MiscTool.stringToVector(allFieldsString , ",");
               
               for (String field : allFields)
               {
                    if (!field.equals(tableDesc.getUKField()))
                    {
                         newCtObject.setAttribute(field , oldCtObject.getStringAttribute(field , ""));
                    }
               }
               
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.ERROR);
          }
          
     }
     
	private UploadResult getNewAttachmentObject(String DBName, Long nodeId, File attachmentOld, String docName,
			String comment, boolean override_CreateNewVersion, DMSModifyFcts modify, String spatialTypeVersion, boolean isAttachment)
			throws DMSException {

		List<Field> vFieldsWhere = null;
		List<FilteredTableDesc> filteredList = null;
		List<Field> vFieldsWhereNodeId = null;
		ViewsFactory<ViewObject> viewFactory = null;
		NodePropertiesDBObject nodeProperties = null;
		NodePropertiesDBObject parentCabProperties = null;
		String Versioning = StringUtils.EMPTY, sChossenName = StringUtils.EMPTY;
		UploadResult uploadResult = null;

		try {

			sChossenName = docName;
			if (StringUtils.isEmpty(docName)) {
				sChossenName = attachmentOld.getName();

			}
			if (spatialTypeVersion == null) {

				vFieldsWhereNodeId = new ArrayList<>();
				vFieldsWhereNodeId.add(new Field(NodePropertiesDBObject.TABLE.NODEID, nodeId, Types.VARCHAR));
				nodeProperties = new ObjectsFactory<NodePropertiesDBObject>(NodePropertiesDBObject.class, DBName,
						NodePropertiesDBObject.TABLE.TABLE_NAME).GetObject(vFieldsWhereNodeId,null);

				/*
				 * vFieldsWhereNodeId = new ArrayList<>();
				 * vFieldsWhereNodeId.add(new
				 * Field(NodePropertiesDBObject.TABLE.NODEID ,
				 * nodeProperties.getNODEID() , Types.VARCHAR));
				 * parentCabProperties = new
				 * ObjectsFactory<NodePropertiesDBObject>(NodePropertiesDBObject
				 * .class , DBName ,
				 * NodePropertiesDBObject.TABLE.TABLE_NAME).GetObject(
				 * vFieldsWhereNodeId);
				 */
				if (nodeProperties.getNODETYPE().equals(NodePropertiesDBObject.NODE_TYPE.CABINET))
					Versioning = nodeProperties.getVERSIONING();
				else {
					//parentCabProperties = new NodePropertiesDBObject(nodeProperties.getPARENT_CAB_PROP());
					ArrayList<Field> fieldList = new ArrayList<DBUtil.Field>();
					fieldList.add(new Field(NodePropertiesDBObject.TABLE.NODEID, nodeProperties.getPARENT_CAB_PROP(), Types.VARCHAR)); 
					parentCabProperties  = new ObjectsFactory<NodePropertiesDBObject>(NodePropertiesDBObject.class, DMSService.DBName, NodePropertiesDBObject.TABLE.TABLE_NAME).GetObject(fieldList,null);
					Versioning = parentCabProperties.getVERSIONING();
				}
			} else
				Versioning = spatialTypeVersion;

			filteredList = new ArrayList<FilteredTableDesc>();
			vFieldsWhere = new ArrayList<>();

			FilteredTableDesc ctTypeAttchTbl = new FilteredTableDesc(
					new TableDesc(DBName, ContentTypeAttachDbObject.TABLE.TABLE_NAME), null);
			FilteredTableDesc attchTble = new FilteredTableDesc(
					new TableDesc(DBName, DmsAttachmentDBObject.TABLE.DB_TABLE_NAME), null);
			FilteredTableDesc hdsDataList = new FilteredTableDesc(
					new TableDesc(DBName, hdsTools.T_HDSDATALST.TableName), null);

			filteredList.add(attchTble);
			filteredList.add(ctTypeAttchTbl);
			filteredList.add(hdsDataList);

			vFieldsWhere.add(new Field(hdsTools.T_HDSDATALST.NODE_ID, nodeId, Types.VARCHAR));
			vFieldsWhere.add(new Field("FILE_NAME", sChossenName, Types.VARCHAR)); // TODO
																					// MUST
																					// BE
																					// SAME
																					// AS
																					// THE
																					// ONE
																					// IN
																					// CSDOCS

			String query = "SELECT DMS_ATTACHMENT.DKEY AS ATTACH_RECORD ," + ContentTypeAttachDbObject.TABLE.TABLE_NAME
					+ ".DKEY AS CTTYPE_ATTACH_RECORD , HDSDATALST.DKEY AS HDSDATALIST_RECORD " + "FROM HDSDATALST,"
					+ ContentTypeAttachDbObject.TABLE.TABLE_NAME + ",DMS_ATTACHMENT "
					+ "WHERE HDSDATALST.NODE_ID = ? AND " + ContentTypeAttachDbObject.TABLE.TABLE_NAME
					+ ".DKEY = HDSDATALST.OBJ_DKEY " + " AND " + ContentTypeAttachDbObject.TABLE.TABLE_NAME
					+ ".ATTACHMENT_RECORDKEY = DMS_ATTACHMENT.DKEY AND DMS_ATTACHMENT.FILE_NAME= ?";// TODO

			viewFactory = new ViewsFactory<ViewObject>(ViewObject.class, DBName);

			ViewList<ViewObject> attachmentRecords = viewFactory.list(query, filteredList, vFieldsWhere, modify);
			ESDocAPI docApi = null;
			if (!isAttachment && attachmentRecords.size() >= 1 && (docApi = evaluateUploadCondition(attachmentRecords.get(0)))!= null) {
				//xoxo
				String attachmentId = attachmentRecords.get(0).getStringAttribute("ATTACH_RECORD", "");// TODO
				String connetorId = attachmentRecords.get(0).getStringAttribute("CTTYPE_ATTACH_RECORD", "");// TODO
				String hdsDataListId = attachmentRecords.get(0).getStringAttribute("HDSDATALIST_RECORD", "");// TODO
				DmsAttachmentDBObject attachObj = new DmsAttachmentDBObject(attachmentId);

				uploadResult = new UploadResult();
				if (override_CreateNewVersion) {

					// TODO Check Duplication --------------------
					// Create new Method to doing (Keep Both,New Version--)

					if (docApi.getRight(ESDocAPI.RIGHT_UPDATE)) {
						if (!docApi.getLatestRevision().isLocked()) {
							ESDocParams esDocParam = new ESDocParams(attachmentOld);
							esDocParam.setDocName(sChossenName);
							esDocParam.setDescription(comment);
							docApi.lock();

							switch (Versioning) {
							case ESDocParams.REVISION_TYPE_REPLACE:
								uploadResult.setVersionState(UploadResult.VERION_STATE.RELACE_VERSION);
								docApi.replaceRevision(esDocParam);
								break;
							case ESDocParams.REVISION_TYPE_MAJ:
								esDocParam.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
								uploadResult.setVersionState(UploadResult.VERION_STATE.MAJOR_VERSION);
								docApi.addRevision(esDocParam);
								break;
							case ESDocParams.REVISION_TYPE_MIN:
								esDocParam.setRevisionType(ESDocParams.REVISION_TYPE_MIN);
								uploadResult.setVersionState(UploadResult.VERION_STATE.MINOR_VERSION);
								docApi.addRevision(esDocParam);
								break;

							}

							docApi.unlock();
							// For Ocr Attach
							String allowSignature = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME,
									ParameterNames.OCR_ATTACHED_ELEMENTS, "false");
							IOcr ocr = OcrAPI.getOrcEngine();
							if ("true".equalsIgnoreCase(allowSignature)
									&& ocr.canDoOcr((GETDOCS) URISolver.resolve(docApi.getFileName(3)))) {
	/*							try {
									docApi.ocrAndAttach(OcrLang.EN);
								} catch (Exception e) {
									e.printStackTrace();
								}
	*/							try {
									docApi.ocrAndAttach(OcrLang.AR);
								} catch (Exception e) {
									e.printStackTrace();
								}
	/*							try {
									docApi.ocrAndAttach(OcrLang.FR);
								} catch (Exception e) {
									e.printStackTrace();
								}*/
/*								try {
									docApi.ocrAndAttach(OcrLang.AUTO);
								} catch (Exception e) {
									e.printStackTrace();
								}*/
							}
							attachObj.setAttribute("FILE_SIZE", docApi.getLatestRevision().getFileSize());// TODO
							attachObj.save(modify);

							uploadResult.setAttachmentObject(attachObj);
							uploadResult.setHdsDataLstId(hdsDataListId);
							uploadResult.setConnectorId(connetorId);

							return uploadResult;

						} else {
							throw new DMSException(DMS_ERROR.FILE_LOCKED);
						}
					} else {

						throw new DMSException(DMS_ERROR.NO_RIGHT);

					}

				} else {
					throw new DMSException(DMS_ERROR.FILE_EXIST);
				}

			}

			else {

				if (isAttachment || attachmentRecords.size() == 0) {
					uploadResult = new UploadResult();

					DmsAttachmentDBObject newAttachObj = new DmsAttachmentDBObject();

					ESDocParams esDocParam = new ESDocParams(attachmentOld);
					esDocParam.setDocName(sChossenName);
					esDocParam.setDescription(comment);
					newAttachObj.setAttribute("FILE_NAME", sChossenName);// TODO

					newAttachObj.save(modify);
					try {
						// newAttachObj.attach(new ESDocParams(attachmentOld));
						//ESDocParams docParams = new ESDocParams(attachmentOld);
						esDocParam.setRevisionType(ESDocParams.REVISION_TYPE_NEWRCD);
						docApi = newAttachObj.attach(esDocParam, modify);
						
						newAttachObj.setAttribute("FILE_SIZE",
								docApi.getLatestRevision().getFileSize());// TODO
						newAttachObj.save(modify);

						// For Ocr Attach
						String allowSignature = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME,
								ParameterNames.OCR_ATTACHED_ELEMENTS, "false");
						IOcr ocr = OcrAPI.getOrcEngine();
						if ("true".equalsIgnoreCase(allowSignature)
								&& ocr.canDoOcr((GETDOCS) URISolver.resolve(docApi.getLatestRevision().getFileName(3)))) {
/*							try {
								docApi.ocrAndAttach(OcrLang.EN);
							} catch (Exception e) {
								e.printStackTrace();
							}
*/							try {
								docApi.ocrAndAttach(OcrLang.AR);
							} catch (Exception e) {
								e.printStackTrace();
							}
/*							try {
								docApi.ocrAndAttach(OcrLang.FR);
							} catch (Exception e) {
								e.printStackTrace();
							}*/
/*							try {
								docApi.ocrAndAttach(OcrLang.AUTO);
							} catch (Exception e) {
								e.printStackTrace();
							}*/
						}
						newAttachObj.save(modify);

						/*
						 * UpdateLinksAndFT majLTI = new UpdateLinksAndFT(); //
						 * majLTI.addDetails1NAndLinkTiJobs(DMSService.DBName ,
						 * "DMS_ATTACHMENT_CS" , newAttachObj.getID());
						 * 
						 * IncIndexManager.Operation strOp =
						 * (!newAttachObj.getID().equals("")) ?
						 * IncIndexManager.Operation.Insertion :
						 * IncIndexManager.Operation.Modification;
						 * majLTI.addLinksJob(new TableDesc("DMS" ,
						 * "DMS_ATTACHMENT_CS"), dbProc, newAttachObj.getID());
						 * majLTI.addTIJob(dbProc, "DMS", "DMS_ATTACHMENT_CS",
						 * newAttachObj.getID(), strOp, null);
						 * 
						 * majLTI.doLinksJob(); majLTI.doTIJob(dbsys);
						 * majLTI.doReverseLinksJob(dbsys);
						 */

					} catch (Exception e) {
						clsStaticData.tra.fatal("Error in attachments");
						
						throw e;
					} 
					uploadResult.setAttachmentObject(newAttachObj);
					uploadResult.setVersionState(UploadResult.VERION_STATE.NEW_VERSION);

					return uploadResult;

				} else {
					throw new DMSException(DMS_ERROR.ATTACH_PROBLEM);
				}

			}

		} catch (DMSException dmsEx) {
			throw dmsEx;
		} catch (Exception e) {
			throw new DMSException(DMS_ERROR.ERROR);
		}
	}
          
     public void checkOutRecord(String sHdsUniqueId, String sDbName, prfProfileAPI profileApi, DMSObject customContentTypeObj, DMSModifyFcts modify) throws Exception
     {
          
          ArrayList<ArrayList<String>> arrerr = null;
          
          DmsMetaSearchDbObject metaSearch = null;
          boolean commitImmediate = false;
          long lBegin = System.currentTimeMillis();
          try
          {
               
               arrerr = new ArrayList<ArrayList<String>>();
               if(modify == null)
               {
            	   commitImmediate = true;
            	   modify = new DMSModifyFcts(arrerr);   
               }
               
               DmsContentTypeObject contentObject = null;
               
               
               HdsDataListDbObject hdsDataList = HdsDataListDbObject.getObject(sHdsUniqueId, modify);
               if (profileApi == null)
               {
                    profileApi = new prfProfileAPI(String.valueOf(hdsDataList.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME)));
                     
               }
               contentObject = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(profileApi.profile().getProfileCode());
               TableDesc contentTableDesc = new TableDesc(contentObject.getTableId());
               
               
               DMSObject ctdboBJObject = new DMSObject(contentTableDesc.getTableName() , hdsDataList.getStringAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY, StringUtils.EMPTY) , false);
               
               ESDocAPI[] attachedFiles = ctdboBJObject.getAttachedFiles(modify);
               String LockedBy;
               if (attachedFiles.length >= 1)
               {
                    ESDocAPI docApi = attachedFiles[0];
                    
                    LockedBy = docApi.getLatestRevision().getLockUser();
                    if (!docApi.getLatestRevision().isLocked() || LockedBy.equals ( CurrentESSession .getUserCode()))
                    {
                         if(!docApi.getLatestRevision().isLocked() )
                         {
                        	 docApi.lock();	 
                         }
                                                                                                    
                        //For Ocr Attach 
                         String oCRAllowed = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , "DoOcrOnAttachedDocuments" , "false");
                         if("true".equalsIgnoreCase(oCRAllowed)){
                              //try{ docForOcr.ocrAndAttach(OcrLang.EN);}catch (Exception e){e.printStackTrace();}
                              //stry{ docForOcr.ocrAndAttach(OcrLang.AR);}catch (Exception e){e.printStackTrace();}
                              //try{ docForOcr.ocrAndAttach(OcrLang.FR);}catch (Exception e){e.printStackTrace();}
                              //try{ docForOcr.ocrAndAttach(OcrLang.AUTO);}catch (Exception e){e.printStackTrace();}
                         }
                                                  
                         ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
                         fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY , sHdsUniqueId));
                         metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(DmsMetaSearchDbObject.class , DmsMetaSearchDbObject.getDMSDBName() ,
                                   DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME).GetObject(fieldList,null);
                         if (!(null != metaSearch && null != metaSearch.getDKEY() && !metaSearch.getDKEY().isEmpty() && metaSearch.exists()))
                         {
                              metaSearch = new DmsMetaSearchDbObject();
                         }
                         metaSearch.setHDSLST_DKEY(sHdsUniqueId);
                         metaSearch.setCHKIN_METADATA(ctdboBJObject.getFullSearchJson().toString());
                         metaSearch.save(modify);
                         
                         if(commitImmediate)
                         {
                        	 long lEnd = System.currentTimeMillis();
                             modify.commitDBUtilPool();
                             modify.doSignJob();
                             modify.doJobOnCommit(lEnd - lBegin);                        	 
                         }

                    }
                    else
                    {                  
                         throw new DMSException(DMS_ERROR.FILE_LOCKED , LockedBy);
                    }
                    
               }
               else
               {
                         
                throw new DMSException(DMS_ERROR.CHKIN_ERROR);
               }
               
          }
          catch (DMSException dmsExp)
          {
          	if(commitImmediate)
          	{
          		modify.rollBackDBUtilPool();	
          	}                         
               throw dmsExp;
          }
          catch (Exception e)
          {
          	if(commitImmediate)
          	{
          		modify.rollBackDBUtilPool();	
          	}                         
            throw new DMSException(DMS_ERROR.CHKIN_ERROR);
          }
          finally
          {
          	if(commitImmediate)
          	{
                modify.close();
            }                         

               
          }
          
     }
     
     public void discardcheckout(String sHdsUniqueId, String sDbName, prfProfileAPI profileApi, DBObject customContentTypeObj) throws Exception
     {
          HdsDataListDbObject hdsDataList;
          DmsMetaSearchDbObject metaSearch = null;
          DMSModifyFcts modify = null;
          DmsContentTypeObject contentObject = null;
          DMSObject object = null;
          TableDesc contentTableDesc = null;
          long lBegin = System.currentTimeMillis();
          try
          {
        	   ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
  			   modify = new DMSModifyFcts(arrerr);
               hdsDataList = HdsDataListDbObject.getObject(sHdsUniqueId, modify);
               if (profileApi == null)
               {
                    profileApi = new prfProfileAPI(String.valueOf(hdsDataList.getObjTablename()));
               }
               
               contentObject = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(profileApi.profile().getProfileCode());
               contentTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(contentObject.getTableId());
               object = new DMSObject(contentTableDesc.getTableName(), hdsDataList.getObjDkey());

               ESDocAPI[] attachedFiles = object.getAttachedFiles(modify);
               
               if (attachedFiles.length >= 1)
               {
                    ESDocAPI docApi = attachedFiles[0];
                    
                    if (docApi.getLatestRevision().isLocked() && docApi.getLatestRevision().getLockUser().equals(CurrentESSession .getUserCode())) 
                    {
                         docApi.unlock();
                    }
                    
                    ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
                    fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY , new Long(sHdsUniqueId).toString()));
                    metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(DmsMetaSearchDbObject.class , DmsMetaSearchDbObject.getDMSDBName() ,
                              DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME).GetObject(fieldList,modify);
                    if (!(null != metaSearch && null != metaSearch.getDKEY() && !metaSearch.getDKEY().isEmpty() && metaSearch.exists()))
                    {
                         metaSearch = new DmsMetaSearchDbObject();
                    }
                    
                    metaSearch.setCHKOUT_METADATA(object.getFullSearchJson().toString());
                    metaSearch.setSEARCH_METADATA(object.getFullSearchString());
                    metaSearch.setCHKIN_METADATA(StringUtils.EMPTY);
                    metaSearch.save(modify);
               }
               else
               {
                    throw new DMSException(DMS_ERROR.CHKIN_ERROR);
               }
               
   			modify.commitDBUtilPool();
   			long lEnd = System.currentTimeMillis();
   			modify.doJobOnCommit(lEnd - lBegin);
               
          }
          catch (DMSException dmsExp)
          {
        	  modify.rollBackDBUtilPool();
               throw new DMSException(DMS_ERROR.CHKIN_ERROR , dmsExp);
          }
          catch (Exception e)
          {
        	  modify.rollBackDBUtilPool();
               e.printStackTrace();
               throw new DMSException(DMS_ERROR.CHKIN_ERROR , e);
          }
          finally {
			if(null != modify)
			{
				modify.close();
			}
		}
          
     }
     
     public void checkInRecord(String sHdsUniqueId, String sDbName, prfProfileAPI profileApi, String versionAs, String Comment, DMSModifyFcts modify) throws Exception
     {
          ArrayList<ArrayList<String>> arrerr = null;
          boolean commitImmediate = false;
          
          String LockedBy = StringUtils.EMPTY;
          DmsMetaSearchDbObject metaSearch = null;
          long lBegin = System.currentTimeMillis();
          DMSObject object = null;
          TableDesc contentTableDesc = null;
          DmsContentTypeObject contentObject = null;
          try
          {
               
               arrerr = new ArrayList<ArrayList<String>>();
               if(null == modify)
               {
            	   commitImmediate = true;
            	   modify = new DMSModifyFcts(arrerr);   
               }
               
               HdsDataListDbObject hdsDataList = HdsDataListDbObject.getObject(sHdsUniqueId, modify);
               if (profileApi == null)
               {
                    profileApi = new prfProfileAPI(String.valueOf(hdsDataList.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME)));
               }
               
               contentObject = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(profileApi.profile().getProfileCode());
               contentTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(contentObject);
               object = new DMSObject(contentTableDesc.getTableName(), hdsDataList.getObjDkey());
               
               ESDocAPI[] attachments = object.getAttachedFiles(modify);
               
               if (attachments[0].getLatestRevision().getLockUser().equals(CurrentESSession.getUserCode()))
               {
                    switch (versionAs) {
                         case "Major/Minor":
                                                            
                              if (attachments.length >= 1)
                              {
                                   ESDocAPI docApi = attachments[0];
                                   
                                   LockedBy = docApi.getLatestRevision().getLockUser();
                                   
                                   if (docApi.getLatestRevision().isLocked() && LockedBy.equals(CurrentESSession.getUserCode()))
                                   {
                                        ESDocParams esDocParams = new ESDocParams(docApi.getLatestRevision().getFile());
                                        esDocParams.setDocName(docApi.getLatestRevision().getDocName());
                                        
                                        esDocParams.setDescription(Comment);
                                        esDocParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
                                        docApi.addRevision(esDocParams);
                                        docApi.unlock();

                                        ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
                                        fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY , sHdsUniqueId));
                                        
                                        metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(DmsMetaSearchDbObject.class ,
                                                  DmsMetaSearchDbObject.getDMSDBName() , DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME)
                                                            .GetObject(fieldList,modify);
                                        if (!(null != metaSearch && null != metaSearch.getDKEY() && !metaSearch.getDKEY().isEmpty()))
                                        {
                                             metaSearch = new DmsMetaSearchDbObject();
                                        }
                                        metaSearch.setHDSLST_DKEY(sHdsUniqueId);
                                        metaSearch.setCHKOUT_METADATA(object.getFullSearchJson().toString());
                                        metaSearch.setSEARCH_METADATA(object.getFullSearchString());
                                        metaSearch.setCHKIN_METADATA(StringUtils.EMPTY);
                                        metaSearch.save(modify);
                                   }
                                   else
                                   {    
                                        throw new DMSException(DMS_ERROR.FILE_LOCKED , LockedBy);
                                   }
                              }
                              else
                              {

                                   throw new DMSException(DMS_ERROR.ATTACH_PROBLEM);
                              }
                              
                              break;
                         
                         case "Discard":
                              
                        	 ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
                              fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY , sHdsUniqueId));
                              
                              metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(DmsMetaSearchDbObject.class ,
                                        DmsMetaSearchDbObject.getDMSDBName() , DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME).GetObject(fieldList,modify);
                              metaSearch.setCHKIN_METADATA("");
                              metaSearch.save(modify);
                              break;
                    }
                    if(commitImmediate)
                    {
                    	long lEnd = System.currentTimeMillis();
                        modify.commitDBUtilPool();
                        modify.doSignJob();
                        modify.commitDBUtilPool();
                        modify.doJobOnCommit(lEnd - lBegin);
                    }

                    
               }
               else
               {
                    throw new DMSException(DMS_ERROR.FILE_LOCKED , attachments[0].getLatestRevision().getLockUser());
               }
               
          }
          catch (DMSException dmsExp)
          {
        	  if(commitImmediate)
        	  {
        		  modify.rollBackDBUtilPool();  
        	  }
               
               throw dmsExp;
          }
          catch (Exception e)
          {
        	  if(commitImmediate)
        	  {
        		  modify.rollBackDBUtilPool();  
        	  }
               throw new DMSException(DMS_ERROR.CHKOUT_ERROR);
          }
          finally
          {
        	  if(commitImmediate)
        	  {
                  modify.close();        		  
        	  }               
          }
          
     }
     
     public void checkInRecordViewer(String sHdsUniqueId, String sDbName, prfProfileAPI profileApi, String versionAs, String Comment,
               ESDocAPI fileAPI) throws Exception
     {
          

          
          ArrayList<ArrayList<String>> arrerr = null;
          DMSModifyFcts modify = null;
          String LockedBy = StringUtils.EMPTY;
          DmsMetaSearchDbObject metaSearch = null;
          DmsContentTypeObject contentTypeObject = null;
          TableDesc contentTableDesc = null;
          DMSObject object = null;
          try
          {
               long lBegin = System.currentTimeMillis();
               arrerr = new ArrayList<ArrayList<String>>();
               modify = new DMSModifyFcts(arrerr);
               
               HdsDataListDbObject hdsDataList = HdsDataListDbObject.getObject(sHdsUniqueId, modify);
               if (profileApi == null)
               {
                    profileApi = new prfProfileAPI(String.valueOf(hdsDataList.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME)));
               }
               contentTypeObject = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(profileApi.profile().getProfileCode());
               contentTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(contentTypeObject.getTableId());
               object = new DMSObject(contentTableDesc.getTableName(), hdsDataList.getObjDkey());
               
               ESDocAPI[] attachments = object.getAttachedFiles(modify);
               
               if (attachments[0].getLatestRevision().getLockUser().equals(CurrentESSession.getUserCode()))
               {

                    switch (versionAs) {
                         case "Major/Minor":
                              
                              if (attachments.length >= 1)
                              {
                                   ESDocAPI docApi = fileAPI;
                                   
                                   LockedBy = docApi.getLatestRevision().getLockUser();
                                   
                                   if (docApi.getLatestRevision().isLocked() && LockedBy.equals(CurrentESSession.getUserCode()))
                                   {
                                        ESDocParams esDocParams = new ESDocParams(docApi.getFile());
                                        esDocParams.setDocName(docApi.getDocName());
                                        
                                        esDocParams.setDescription(Comment);
                                        esDocParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
                                        attachments[0].addRevision(esDocParams);
                                        

                                        docApi.unlock();
                                        // Fix Permissions as persmissions are done on the Obj/TablName
                                        
                                        ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
                                        fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY , sHdsUniqueId));
                                        metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(DmsMetaSearchDbObject.class ,
                                                  DmsMetaSearchDbObject.getDMSDBName() , DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME)
                                                            .GetObject(fieldList,null);
                                        if (!(null != metaSearch && null != metaSearch.getDKEY() && !metaSearch.getDKEY().isEmpty()))
                                        {
                                             metaSearch = new DmsMetaSearchDbObject();
                                        }
                                        metaSearch.setHDSLST_DKEY(sHdsUniqueId);
                                        metaSearch.setCHKOUT_METADATA(object.getFullSearchJson().toString());
                                        metaSearch.setSEARCH_METADATA(object.getFullSearchString());
                                        metaSearch.setCHKIN_METADATA("");
                                        metaSearch.save(modify);
                                   }
                                   else
                                   {
                                        throw new DMSException(DMS_ERROR.FILE_LOCKED , LockedBy);
                                   }
                              }
                              else
                              {
                                   throw new DMSException(DMS_ERROR.ATTACH_PROBLEM);
                              }
                              
                              break;
                         
                         case "Discard":
                              ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
                              fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY , sHdsUniqueId));
                              metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(DmsMetaSearchDbObject.class ,
                                        DmsMetaSearchDbObject.getDMSDBName() , DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME).GetObject(fieldList,null);
                              if (!(null != metaSearch && null != metaSearch.getDKEY() && !metaSearch.getDKEY().isEmpty()))
                              {
                                   metaSearch = new DmsMetaSearchDbObject();
                              }
                              metaSearch.setCHKIN_METADATA("");
                              metaSearch.save(modify);
                              
                              break;
                    }
                    long lEnd = System.currentTimeMillis();
                    modify.commitDBUtilPool();
                    modify.doJobOnCommit(lEnd - lBegin);
                    
               }
               else
               {
                    throw new DMSException(DMS_ERROR.FILE_LOCKED , fileAPI.getLatestRevision().getLockUser());
               }
               
          }
          catch (DMSException dmsExp)
          {
               modify.rollBackDBUtilPool();
               throw dmsExp;
          }
          catch (Exception e)
          {
               modify.rollBackDBUtilPool();
               throw new DMSException(DMS_ERROR.CHKOUT_ERROR);
          }
          finally
          {
               modify.close();
          }
          
     }
          
     // ----------------------Document Actions---------------------
     
     /*
      * mka
      */
     
     public void setRecycleBinAction(String nodeFrom, String nodeTo, String nodeType, String nodeId, String userCode) throws DMSException
     {
    	 DBUtil dbUtil = null;
    	 UpdateLinksAndFT mOmaj = null;
          
          try
          {
        	  mOmaj = new UpdateLinksAndFT();
               DmsRecycleBinAction dmsRecycleBinAction = new DmsRecycleBinAction();
               
               dmsRecycleBinAction.setNODEID(nodeId);
               dmsRecycleBinAction.setNODETYPE(nodeType);
               
               dmsRecycleBinAction.setNODE_FROM(nodeFrom);
               dmsRecycleBinAction.setNODE_TO(nodeTo);
               dmsRecycleBinAction.setUSERCODE(userCode);
               dmsRecycleBinAction.save();
               
               mOmaj.addTIJob("DMS", "DMS_RECORD_CS", nodeId, IncIndexManager.Operation.Modification);
        		dbUtil = new DBUtil();
        		mOmaj.doTIJob(dbUtil);
               
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error("TRANSLATED :ERROR IN Save  ");
               throw new DMSException(DMS_ERROR.DELETE_ERROR);
          }
          finally {
    		if(null != dbUtil)
    			dbUtil.close();
          }                    
          
     }
     
     public Boolean cutDocumentAction(Long nodeId, List<String> itemsList) throws Exception
     {
          DBUtil dbUtil = null;
          hdsNodeRight nodeRights = null;
          boolean[] nodeRightsArray;
          try
          {
               dbUtil = new DBUtil(DMSService.DBName);
               nodeRights = new hdsNodeRight(dbUtil , null);
               nodeRightsArray = nodeRights.getRights(nodeId , CurrentESSession.getUserCode());
               
               if (nodeRightsArray[infoRightsObject._cstNumMove])
               {
                    
                    CurrentESSession.setAttribute(DmsSessionVariables.ITEMID_NAME , itemsList);
                    CurrentESSession.setAttribute(DmsSessionVariables.DOCUMENT_ACTION_TYPE , DmsSessionVariables.ACTION_CUT);
                    CurrentESSession.setAttribute(DmsSessionVariables.FOLDER_TYPE , DmsSessionVariables.DOCUMENT_TYPR_VALUE);
                    CurrentESSession.setAttribute(DmsSessionVariables.NODEDEST , nodeId);
                    for(String tmp:itemsList)
                    {
                    	AuditTrailDbObject.transferTrail(DMSAuditTrailEnum.cutdocument.toString(),String.valueOf(nodeId) , AuditTrailDbObject.getProfileUri(tmp,null), null, null, null, null, null);
                    }                    
                    return true;
                    
               }
               else
               {
                    throw new DMSException(DMS_ERROR.NO_RIGHT);
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_cutDocumentAction DmsDocumentManager");
               throw new DMSException(DMS_ERROR.ERROR);
          }
          finally
          {
               DBUtil.close(dbUtil);
               if (nodeRights != null)
                    nodeRights.close();
          }
          
     }
     

     

     
     public boolean deleteDocumentAction(String nodeIdFrom, String nodeIdTo, List<String> itemsList, String type) throws Exception
     {
          
          String dPortabDBName;
          
          String currentUser;
          long objectId;
          boolean success = false;
          try
          {
               dPortabDBName = DMSService.DBName;
               for (String object : itemsList)
               {
                    
                    objectId = Long.valueOf(object.toString());
                    
                    /*
                     * long objectId = Long.valueOf("104"); long nodeIdTo = Long.valueOf("38"); long nodeIdFrom= Long.valueOf("45");
                     */
                    currentUser = CurrentESSession.getUserCode();
                    
                    HdsTrVw hdsTreeView = new HdsTrVw(currentUser , dPortabDBName);
                    if(hdsTreeView.moveObject(Long.valueOf(nodeIdFrom) , Long.valueOf(nodeIdTo) , objectId , -1)!= 0L)
                    {
                    	throw new DMSException(DMS_ERROR.ERROR);                    	
                    }
                    
                    hdsTreeView.close();
                    if ("document".equals(type))
                         new DmsDocumentManagerExt().setRecycleBinAction(nodeIdFrom , nodeIdTo , "0" , object.toString() , currentUser);
                    else if ("record".equals(type))
                         new DmsDocumentManagerExt().setRecycleBinAction(nodeIdFrom , nodeIdTo , "3" , object.toString() , currentUser);
                    AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.softdeleterecords.toString(), nodeIdFrom, AuditTrailDbObject.getProfileUri(object,null) , null, null);

               }
               success = true;
               
          }
          catch (Exception e)
          {
               
               clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_cutDocumentAction DmsDocumentManager");
               throw new DMSException(DMS_ERROR.ERROR);
               
          }
          return success;
     }
     
     public boolean copyDocumentAction(Long nodeId, List<String> itemsList) throws Exception
     {
          
          DBUtil dbUtil = null;
          hdsNodeRightExt nodeRights = null;
          boolean[] nodeRightsArray;
          try
          {
               dbUtil = new DBUtil(DMSService.DBName);
               nodeRights = new hdsNodeRightExt(dbUtil , null);
               nodeRightsArray = nodeRights.getArrayRights(String.valueOf(nodeId) , false);
               
               if (nodeRightsArray[infoRightsObject._cstNumCopy])
               {
                    
                    CurrentESSession.setAttribute(DmsSessionVariables.ITEMID_NAME , itemsList);
                    CurrentESSession.setAttribute(DmsSessionVariables.DOCUMENT_ACTION_TYPE , DmsSessionVariables.ACTION_COPY);
                    CurrentESSession.setAttribute(DmsSessionVariables.FOLDER_TYPE , DmsSessionVariables.DOCUMENT_TYPR_VALUE);
                    CurrentESSession.setAttribute(DmsSessionVariables.NODEDEST , nodeId);
                    for(String tmp:itemsList)
                    {
                    	AuditTrailDbObject.transferTrail(DMSAuditTrailEnum.copydocument.toString(),String.valueOf(nodeId) , AuditTrailDbObject.getProfileUri(tmp,null), null, null, null, null, null);
                    }
                    return true;
                    
               }
               else
               {
                    throw new DMSException(DMS_ERROR.NO_RIGHT);
               }
               
               
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_cutDocumentAction DmsDocumentManager");
               throw new DMSException(DMS_ERROR.ERROR);
          }
          finally
          {
               DBUtil.close(dbUtil);
               if (nodeRights != null)
                    nodeRights.close();
          }
          
     }
     
     public boolean deleteNodeAction(long nodeId, long nodeIdFrom, String nodeIdTO, String nodeType) throws Exception
     {
          String dPortabDBName , userCode;
          HdsTrVw hdsTreeView = null;
          
          long nodeIdTo;
          boolean success = false;
          try
          {
               dPortabDBName = DMSService.DBName;
               userCode = CurrentESSession.getUserCode();
               hdsTreeView = new HdsTrVw(userCode , dPortabDBName);
               
               nodeIdTo = Long.parseLong(nodeIdTO);
               
               Element elt = hdsTreeView.moveNode(nodeId , Long.valueOf(nodeIdTo));
               if (!elt.getName().equals("ERROR")) {
            	                      new DmsDocumentManagerExt().setRecycleBinAction(String.valueOf(nodeIdFrom) , String.valueOf(nodeIdTo) , nodeType ,
                              String.valueOf(nodeId) , userCode); 
            	                      success = true;
               }else {
                   success = false;
               }

               
               /*
                * retValChild.put("Key" , "tree"); jarray.put(retValChild); retValChild = new JSONObject();
                */
     
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.DELETE_ERROR , e);
          }
          finally
          {
               if (hdsTreeView != null)
                    hdsTreeView.close();
          }
          return success;
          
          // return new JSONObject().put("d" , jarray);
          
     }
     
     public LOCK_STATUS hdsLockedStatus(String hdsObjectDkey) throws DMSException
     {
          DMSObject object = null;
          ESDocAPI docApi = null;
          String lockUser = StringUtils.EMPTY;
          String profileCode = StringUtils.EMPTY;
          try
          {
        	  object = new DMSDocumentManager().getObjectFromHds(hdsObjectDkey,profileCode);
        	  
        	  if(object != null && object.exists())
        	  {
        		 docApi = object.getAttachedFiles()[0];
        		 
        		 lockUser = docApi.getLatestRevision().getLockUser(); 
        		 if(lockUser != null && lockUser.equals(CurrentESSession.getUserCode()))
        		 {
        			 return LOCK_STATUS.BYUSER;
        		 }
        		 else
        		 {
        			 return LOCK_STATUS.UNLOCKED; 
        		 }
        	  }
        	  else
        	  {
        		  throw new IllegalArgumentException();
        	  }
               
          }
          catch (DMSException dmsExp)
          {
               throw dmsExp;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.GET_INFO , e);
          }
          
     }
     
     public DmsDocInfo getDocumentLockedInfo(String hdsObjectDkey) throws DMSException
     {
          
          DmsDocInfo docInfo = null;
          DMSObject object = null;
          String profileCode = StringUtils.EMPTY;
          try
          {
               
               docInfo = new DmsDocInfo();
               object = new DMSDocumentManager().getObjectFromHds(hdsObjectDkey,profileCode);
               if(object != null && object.exists())
               {
                   docInfo.setContentTypeTableName(object.getTableName());
                   docInfo.setContentTypeRecordKey(object.getID());
                   docInfo.setContentTypeId(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(profileCode).getID());

               }
               
               else
               {
            	   throw new IllegalArgumentException();
               }
               
               
               return docInfo;
               
          }
          catch (DMSException dmsExp)
          {
               throw dmsExp;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.GET_INFO , e);
          }
          
     }
     
     public JSONArray getUploadedFilesFromSessionPrepare() throws Exception
     {
          
          JSONArray jsonArray = null;
          JSONObject jsonObject = null;
          
          jsonObject = new JSONObject();
          jsonArray = new JSONArray();
          Object sessionFiles = CurrentESSession.getAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES);
          if (sessionFiles != null)
          {
               if (sessionFiles instanceof List<?>)
               {
                    for (SessionFile obj : (List<SessionFile>) sessionFiles)
                    {
                         jsonObject = new JSONObject();
                         jsonObject.put("FILE_NAME" , FilenameUtils.getBaseName(obj.getFileName()));
                         jsonObject.put("DKEY" , DmsJavaUtils.getMD5(obj.getFileName()));
                         jsonObject.put("ICON" , FilenameUtils.getExtension(obj.getFileName()));
                         
                         jsonArray.put(jsonObject);
                         
                    }
                    
                    return jsonArray;
               }
               else
               {
                    throw new DMSException(DMS_ERROR.MULTI_UPLOAD_ERROR , "SESSION_DATA_FAIL");
               }
          }
          return jsonArray;
          
     }
     
     public void removeRecordFromFilesSessionPrepare(String objectKey) throws DMSException
     {
          
          Object sessionFiles = CurrentESSession.getAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES);
          List<SessionFile> newList = null;
          if (sessionFiles != null)
          {
               if (sessionFiles instanceof List<?>)
               {
                    newList = new ArrayList<SessionFile>();
                    for (SessionFile obj : (List<SessionFile>) sessionFiles)
                    {
                         if (!objectKey.equals(DmsJavaUtils.getMD5(obj.getFileName())))
                         {
                              newList.add(obj);
                              
                         }
                    }
                    CurrentESSession.setAttribute(DmsSessionVariables.MULTI_UPLOAD_FILES , newList);
                    
               }
               else
               {
                    throw new DMSException(DMS_ERROR.MULTI_UPLOAD_ERROR , "SESSION_DATA_FAIL");
               }
          }
          else
          {
               throw new DMSException(DMS_ERROR.MULTI_UPLOAD_ERROR , "SESSION_DATA_FAIL");
          }
          
     }

     public void testContainsDocuemntWithSameName(String nodeId,String objectDkey) throws Exception
     {
    	 String profileCode = StringUtils.EMPTY;
         DMSObject object = new DMSDocumentManager().getObjectFromHds(objectDkey, profileCode);
         ESDocAPI[] attachmentsList = null;
         es.cls.dms.baseclass.DMSFolderObjects folderObjects = new es.cls.dms.baseclass.DMSFolderObjects("DMS");
         Vector<String> similarNames = new Vector<String>();
         if(object != null && object.exists())
         {
        	 attachmentsList = object.getAttachedFiles();
        	 for(ESDocAPI attachment : attachmentsList )
        	 {
        		 similarNames = folderObjects.getAllObjectInNode(nodeId, attachment.getDocName());
        		 for(String name : similarNames )
        		 {
        			 if(name.equals(attachment.getDocName()))
        			 {
        				 throw new DMSException(DMS_ERROR.FILE_EXIST_RESTORE , DMSException.CreateErrorMessage(attachment.getDocName()));
        			 }
        		 }
        	 }
        	 
         }

     }
     
     private ESDocAPI evaluateUploadCondition(ViewObject attachmentRecord) throws Exception{
    	 
    	 ESDocAPI result = null;
    	 
		String attachmentId = attachmentRecord.getStringAttribute("ATTACH_RECORD", "");// TODO

		DmsAttachmentDBObject attachObj = new DmsAttachmentDBObject(attachmentId);
		
		if(null != attachObj && attachObj.getAttachedFiles() != null && attachObj.getAttachedFiles().length > 0)
		{
			result = attachObj.getAttachedFiles()[0];
		}

		return result;

    	 
     }
     
     private String getNodeVersioning(String nodeId) throws Exception
     {
    	 List<Field> vFieldsWhereNodeId = null;
    	 vFieldsWhereNodeId = new ArrayList<>();
    	 NodePropertiesDBObject nodeProperties = null;
         NodePropertiesDBObject parentCabProperties = null;
         String dmsDbName = DMSService.DBName;
         String versioning = StringUtils.EMPTY;
         
         ObjectsFactory<NodePropertiesDBObject> nodePropObjectFactory = new ObjectsFactory<NodePropertiesDBObject>(NodePropertiesDBObject.class , dmsDbName,
                 NodePropertiesDBObject.TABLE.TABLE_NAME);

    	 vFieldsWhereNodeId.add(new Field(NodePropertiesDBObject.TABLE.NODEID , nodeId , Types.VARCHAR));
         nodeProperties = nodePropObjectFactory.GetObject(vFieldsWhereNodeId,null);
       
         
         if (nodeProperties.getNODETYPE().equals(NodePropertiesDBObject.NODE_TYPE.CABINET))
        	 versioning = nodeProperties.getVERSIONING();
         else
         {
				ArrayList<Field> fieldList = new ArrayList<DBUtil.Field>();
				fieldList.add(new Field(NodePropertiesDBObject.TABLE.NODEID, nodeProperties.getPARENT_CAB_PROP(), Types.VARCHAR)); 
				parentCabProperties  = nodePropObjectFactory.GetObject(fieldList,null);
				versioning = parentCabProperties.getVERSIONING();
         }
         
         

    	 return versioning;
     }
     
     private String checkNameDocumentMode(String nodeId, String profileCode, String documentName, DMSModifyFcts modify)
     {
    	 String dmsDbName = DMSService.DBName;
    	 String exists = null;
    	 try
    	 {
    		 
    		 ObjectsFactory<HdsDataListDbObject> hdsDataLstFactory = new ObjectsFactory<HdsDataListDbObject>(HdsDataListDbObject.class , dmsDbName,
                     hdsTools.T_HDSDATALST.TableName);
    		 ArrayList<Field> fieldList = new ArrayList<DBUtil.Field>();
    		 fieldList.add(new Field(hdsTools.T_HDSDATALST.NODE_ID, nodeId, Types.NUMERIC));
    		 fieldList.add(new Field(hdsTools.T_HDSDATALST.OBJ_TABLENAME, profileCode, Types.VARCHAR));
    		 fieldList.add(new Field(hdsTools.T_HDSDATALST.OBJ_DBNAME, dmsDbName, Types.VARCHAR));
    		 fieldList.add(new Field(hdsTools.T_HDSDATALST.NAME, documentName, Types.VARCHAR));
    		 HdsDataListDbObject hdsObject = hdsDataLstFactory.GetObject(fieldList,modify);
    		 if(hdsObject != null && hdsObject.exists())
    		 {
    			 exists = hdsObject.getID();
    		 }
    		 
    	 }
    	 catch(Exception ex)
    	 {
    		 clsStaticData.tra.error(ex.getMessage());
    		 exists = null;
    	 }
    	 
    	 return exists;
     }
     
     public DMSObject getObjectByProfileDkey(String dkey, String contentTypeKey) throws Exception
     {
    	 DMSObject dmsObject = null;
    	 DmsContentTypeObject contentTypeObject = new DmsContentTypeObject(contentTypeKey);
    	 
    	 if(contentTypeObject!= null && contentTypeObject.exists())
    	 {
    		TableDesc contentTable = DmsStaticData.getInstance().getDmsTablesMap().get(contentTypeObject.getTableId());
    		dmsObject = new DMSObject(contentTable.getTableName(), dkey);
    		
    		
    	 }
    	 
    	 return dmsObject;
     }
     
     public prfProfileAPI getProfileFromCttype(String contentTypeKey) throws Exception
     {
    	 
    	 prfProfileAPI profile = null;
    	 DmsContentTypeObject contentTypeObject = new DmsContentTypeObject(contentTypeKey);
    	 
    	 profile = new prfProfileAPI(contentTypeObject.getHdsprofile());
    	 
    	 return profile;
     }
     
     private void handleOcr (ESDocAPI docAPI) throws ESURIException, Exception
     {
    	 String allowOcr = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME,
					ParameterNames.OCR_ATTACHED_ELEMENTS, "false");
    	 IOcr ocr = OcrAPI.getOrcEngine();
			if ("true".equalsIgnoreCase(allowOcr)
					&& ocr.canDoOcr((GETDOCS) URISolver.resolve(docAPI.getLatestRevision().getFileName(3)))) {
				try{
					docAPI.ocrAndAttach(OcrLang.AR);
				}
				catch (Exception e) {
					e.printStackTrace();
				}

				try {
					docAPI.ocrAndAttach(OcrLang.FR);
				} catch (Exception e) {
					e.printStackTrace();
				}
				
				try {
					docAPI.ocrAndAttach(OcrLang.AUTO);
				} catch (Exception e) {
					e.printStackTrace();
				}				
			}
     }
     
     private DMSObject updateValueWithVersion (DMSObject oldObject, DMSObject newObject, String versioning, DMSModifyFcts modify) throws Exception
     {
    	 
    	 if(oldObject == null || newObject == null || !oldObject.exists() || !newObject.exists())
    	 {
    		 throw new IllegalArgumentException();
    	 }
    	 
    	 DMSObject updatedObject = new DMSObject(oldObject.getTableName(), oldObject.getID(), versioning);
    	 
    	 if(!oldObject.getTDesc().getTableKey().equals(newObject.getTDesc().getTableKey()))
    	 {
    		 throw new IllegalArgumentException();
    	 }
    	 
    	 TableDesc tableDesc = oldObject.getTDesc();
    	 
    	 for(String field : tableDesc.getAllFieldsCollection())
    	 {
    		 if(!tableDesc.getUKField().equalsIgnoreCase(field))
    		 {
    			 updatedObject.setAttribute(field, newObject.getAttribute(field));
    		 }
    	 }
    	 updatedObject.save(modify);
    	 
    	 return updatedObject;
     }
     
     private DMSObject getObjectFromHdsDatalst (String hdsdatalstKey) throws Exception
     {
    	 HdsDataListDbObject hdsObject = new HdsDataListDbObject(hdsdatalstKey);
    	 DmsContentTypeObject contentType = new DmsContentTypeObject();
    	 String profileCode = StringUtils.EMPTY;
    	 String objectKey = StringUtils.EMPTY;
    	 TableDesc table = null;
    	 
    	 DMSObject object = null;   
    	 
    	 if(hdsObject == null || !hdsObject.exists())
    	 {
    		 throw new IllegalArgumentException();
    	 }
    	 else
    	 {
    		 objectKey = hdsObject.getObjDkey();
    		 profileCode = hdsObject.getObjTablename();
    		 
    		 contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(profileCode);
    		 
    		 if(contentType != null && contentType.exists())
    		 {
    			 table = DmsStaticData.getInstance().getDmsTablesMap().get(contentType.getTableId());
    		 }
    		 
    		 object = new DMSObject(table.getTableName(), objectKey);
    	 }
    	 return object;
     }
     
     
     public DMSObject uploadFile(String nodeId, DMSObject object, File attach, prfProfileAPI profile, TableDesc contentTypeTable, String comment, boolean createNewVersion, String[] hdsDataLstKey) throws Exception
     {
    	 String versioning = StringUtils.EMPTY;
    	 HdsTrVwExt hdsDmsTree = null;
    	 String dmsDbName = DMSService.DBName;
    	 String chosenDocName = StringUtils.EMPTY;
    	 ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
    	 DMSModifyFcts modify = null;
    	 String documentExists = null;
    	 DBUtil dbUtil = null;
    	 hdsNodeRightExt nodeRight = null;
    	 long objectAddedResult = -1;
    	 DmsMetaSearchDbObject metaSearch = null;
    	 try
    	 {
    		 versioning = getNodeVersioning(nodeId);
    		 hdsDmsTree = new HdsTrVwExt(CurrentESSession.getUserCode() , dmsDbName);
    		 modify = new DMSModifyFcts(arrerr);
             dbUtil = new DBUtil(dmsDbName);
             nodeRight = new hdsNodeRightExt(dbUtil , null);
             
             if (!nodeRight.getArrayRights(String.valueOf(nodeId) , false)[hdsNodeRight.infoRightsNode._cstNumLinkObject])
             {
                  throw new DMSException(DMS_ERROR.PERMISSON_ERROR , DMSException.CreateErrorMessage(""));
             }
             
    		 if(attach.exists())
    		 {
    			 chosenDocName = attach.getName();
    		 }
    		 
    		 //Check if attachment exists with same name
    		 documentExists = checkNameDocumentMode(nodeId,profile.profile().getProfileCode(),chosenDocName,modify);
    		 Hashtable<String, String> metadata = new Hashtable<String, String>();
    		 if(documentExists != null)
    		 {
 
    			 long lBegin = System.currentTimeMillis();
    			 
    			 DMSObject updatedObject = updateValueWithVersion(getObjectFromHdsDatalst(documentExists),object,versioning,modify);
    			 //object.delete(modify);
    			 ESDocParams docParam = new ESDocParams(attach);
    			 String count = "1";
    			 if(chosenDocName.toLowerCase().contains(".pdf")){
	    			 PDDocument docS = Loader.loadPDF(attach);
					 count = docS.getNumberOfPages()+"";
    			 }
    			 metadata.put("NB_PAGES",count);
    			 docParam.setMetadata(metadata);
    			 docParam.setRevisionType(versioning);
    			 ESDocAPI docAPI = updatedObject.getAttachedFiles(modify)[0];
    			 docAPI.lock(); 
    			 docAPI.addRevision(docParam);
    			 docAPI.unlock();
    			 docAPI = updatedObject.getAttachedFiles(modify)[0];
    			 if(docAPI != null)
    			 {
    				 handleOcr(docAPI);
    			 }
    			 
    			 
    			 
                 ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
                 fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY , documentExists));
                 metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(DmsMetaSearchDbObject.class , DmsMetaSearchDbObject.getDMSDBName() ,
                           DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME).GetObject(fieldList,modify);
                 if (!(null != metaSearch && null != metaSearch.getDKEY() && !metaSearch.getDKEY().isEmpty()))
                 {
                      metaSearch = new DmsMetaSearchDbObject();
                 }
                 metaSearch.setCHKOUT_METADATA(updatedObject.getFullSearchJson().toString());
                 metaSearch.setCHKIN_METADATA("");
                 metaSearch.setSEARCH_METADATA(updatedObject.getFullSearchString());
                 metaSearch.save(modify);
    			 modify.commitDBUtilPool();
    			 modify.doSignJob();
    			 long lEnd = System.currentTimeMillis();
    			 modify.doJobOnCommit(lEnd - lBegin);
    			 hdsDataLstKey[0]+=documentExists;
    			 object.delete();
    			 object = updatedObject;
    		 }
    		 else
    		 {
    			 //new file 
    			 //check permission
    			 //TODO add checking for automatic plan
    			 ESDocAPI attachedDoc = null;
    			 long lBegin = System.currentTimeMillis();
    			 objectAddedResult = hdsDmsTree.addObjToNode(new Long(nodeId) , object.getURI() , profile.toURI().toString() , chosenDocName , false ,
                         modify);
    			 if(objectAddedResult == -1l)
    			 {
    				 throw new DMSException(DMS_ERROR.ATTACH_Error , DMSException.CreateErrorMessage(""));
    			 }
    			 
    			 ESDocParams docParam = new ESDocParams(attach);
    			 
    			 String count = "1";
    			 if(chosenDocName.toLowerCase().contains(".pdf")){
    			
	    			 PDDocument docS = Loader.loadPDF(attach);
					 count = docS.getNumberOfPages()+"";
    			 }
    			 metadata.put("NB_PAGES",count);
    			 docParam.setMetadata(metadata);
    			 attachedDoc = object.attach(docParam,modify);
    			 if(attachedDoc != null)
    			 {
    				 handleOcr(attachedDoc); 
    			 }
    			 else
    			 {
    				 throw new DMSException(DMS_ERROR.ATTACH_Error , DMSException.CreateErrorMessage(""));
    			 }
    			 
    			 //METASEARCH
    			 metaSearch = new DmsMetaSearchDbObject();
    			 metaSearch.setHDSLST_DKEY(new Long( objectAddedResult).toString());
    			 metaSearch.setCHKOUT_METADATA(object.getFullSearchJson().toString());
    			 metaSearch.setSEARCH_METADATA(object.getFullSearchString());
    			 metaSearch.save(modify);
    			 long lEnd = System.currentTimeMillis();
    			 modify.commitDBUtilPool();
    			 modify.doSignJob();
    			 modify.doJobOnCommit(lEnd - lBegin);
    			 hdsDataLstKey[0]+=objectAddedResult;
    			 
    		 }
    		 return object;
    	 }
    	 catch(Exception ex)
    	 {
    		 modify.rollBackDBUtilPool();
    		 if(object.exists())
    		 {
    			 object.delete();
    		 }
    		 clsStaticData.tra.fatal(ex.getMessage());
    		 throw ex;
    	 }
    	 finally {
    		 if(hdsDmsTree != null)
    		 {
    			 hdsDmsTree.close();
    		 }
    		 if(nodeRight!= null)
    		 {
    			 nodeRight.close();	 
    		 }
    		 
    		 if(dbUtil != null)
    		 {
    			 dbUtil.close();
    		 }
    		 if(modify != null)
    		 {
    			 try {
					modify.close();
				} catch (Exception e) {
					clsStaticData.tra.fatal(e.getMessage());
				}
    		 }
    		 
		}
     }

}
