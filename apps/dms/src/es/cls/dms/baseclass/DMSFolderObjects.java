package es.cls.dms.baseclass;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.common.base.Strings;
import com.sun.star.lang.IllegalArgumentException;
import es.cls.DMSGetData;
import es.cls.DmsPermissionHelper;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools.Perm;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.Record;
import es.cls.core.db.TableDesc;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.MultiValue;
import es.cls.core.tools.SqlTool;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.AlertMeDbObject;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.ContentTypeDBObject;
import es.cls.dms.dbo.ContentTypedDocument;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DefaultFolderCTDbObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsNodeContentTypeDbObject;
import es.cls.dms.dbo.DmsNodeContentTypeViewObject;
import es.cls.dms.dbo.DmsRecycleBinAction;
import es.cls.dms.dbo.DmsSessionVariables;
import es.cls.dms.dbo.FolderModificationDbObject;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.HdsNodeObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.dbo.PermissionLevelsDBObject;
import es.cls.dms.dbo.mappings.ContentType;
import es.cls.dms.dbo.mappings.NodeContentType;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.dms.dbo.utilities.DboUtilties;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.dms.utils.DmsNameTester;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ESDocRevision;
import es.cls.doc.RevisionDataSetManagerImpl.CSDOCS;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsNode.nodeSystAttr;
import es.cls.hds.hdsNodeRight;
import es.cls.hds.hdsObjectRight;
import es.cls.hds.hdsTools;
import es.cls.prf.prfProfileAPI;
import hdsext.hdsNodeRightExt;
import http.utils.multipartrequest.TempFile;

public class DMSFolderObjects extends DMSBaseClass {
	protected clsParams params;
	static HdsTrVw hdsTreeView;
	public static String dPortabDBName;
	String defaultContentType;

	public DMSFolderObjects(String dbName) {
		DMSFolderObjects.dPortabDBName = dbName;
		try {
			NODEDEFAULTCONTENTTYPETABLENAME = ManagerUtils.getTableNameFromContentTypeId(NODEDEFAULTCONTENTTYPEID, "");
		} catch (Exception e) {
			clsStaticData.tra.error("Error on DMSFolderObjects constructor: " + e.getMessage(), e);
		}
	}

	  public static String convertArabicNumbersToEnglish(String input) {
	        StringBuilder result = new StringBuilder();
	        for (char c : input.toCharArray()) {
	            // Check if the character is an Arabic numeral
	            if (c >= '٠' && c <= '٩') {
	                // Convert Arabic numeral to English numeral
	                result.append((char) (c - '٠' + '0'));
	            } else {
	                // Append non-numeric characters as is
	                result.append(c);
	            }
	        }
	        return result.toString();
	    }
	  
	public JSONObject addCabinet(String cabinetName, String fileVersionHistory, String isContentTypeAllowed,
			String isNeedCheckOut, String userCode, String allowMultiContentType, String defaultCabCttId,String iscontent,
			String cabinetNewNameAR,String parentNode,String retention, String relatedColumn)
			throws Exception { 
		JSONObject retVal = new JSONObject();
		cabinetName = convertArabicNumbersToEnglish(cabinetName);
		String DMSRootFolder = String.valueOf(hdsDefaultRootId);
		if(parentNode != null && !"null".equals(parentNode) && !"".equals(parentNode) && !"1".equals(parentNode))
		{
			DMSRootFolder = parentNode;
		}
		
		try {
			hdsTreeView = new HdsTrVw(userCode, dPortabDBName);
			openConnection(dPortabDBName);
			String countNewNameAr = SqlTool.selectOneString("DMS", "SELECT count(1) FROM HDSNODE S, HDSNODE F WHERE S.FATHER_ID = F.DKEY "
					+ "AND S.FATHER_ID = "+DMSRootFolder+" AND S.NAME_AR = '"+cabinetNewNameAR+"' ");
			if (hdsTreeView.getNodeByInfos(null, DMSRootFolder, cabinetName, null, null, null, null).getContent().size() == 0 && "0".equals(countNewNameAr)) 
			{
				Element e = hdsTreeView.addNode(hdsDefaultRootId, cabinetName, hdsNodeRight.getFullRight(), 0, -1, -1,cabinetNewNameAR);
				if (e.getName().equals("Node")) 
				{
					SqlTool.execute("DMS", "update HDSNODE set RETENTIONID = " + retention + " where dkey = " + e.getAttributeValue("Id"));
					if(parentNode != null && !"null".equals(parentNode) && !"".equals(parentNode) && !"1".equals(parentNode))
					{
						SqlTool.execute("DMS", "update HDSNODE set FATHER_ID = " + parentNode + " where dkey = " + e.getAttributeValue("Id"));
					}
					
					if (addNodeDefaultContentType(e.getAttributeValue("Id"), allowMultiContentType, defaultCabCttId,"")) 
					{
						/*
						 * if
						 * (createProfileRecordForNode(e.getAttributeValue("Id")
						 * )) {
						 */
						new DMSCabinetProp().setNodeProperties(e.getAttributeValue("Id"), fileVersionHistory,
								isContentTypeAllowed, isNeedCheckOut, null, allowMultiContentType, "Cabinet", "",iscontent, relatedColumn);
						DefaultFolderCTDbObject.addDeafultFolderContentType(e.getAttributeValue("Id"), cabinetName);
						retVal = new JSONObject().put("d", "");
						AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.manipulatecabinet.toString(), e.getAttributeValue("Id"), modify);
						/*
						 * } else { hdsTreeView.deleteFolder(Long.valueOf(e.
						 * getAttributeValue("Id"))); retVal = new
						 * JSONObject().put("d" , "Exist"); }
						 */
					} else {
						hdsTreeView.deleteFolder(Long.valueOf(e.getAttributeValue("Id")), modify);

						retVal = new JSONObject().put("d", "Exist");
					}
				} else {
					hdsTreeView.deleteFolder(Long.valueOf(e.getAttributeValue("Id")), modify);
					retVal = new JSONObject().put("d", "Exist");
				}

			} else {
				retVal = new JSONObject().put("d", "Exist");
			}
			modify.commitDBUtilPool();
		} catch (Exception ex) {
			modify.rollBackDBUtilPool();
			clsStaticData.tra.error("Error in DMSFolderObject addCabinet: " + ex.getMessage());
			throw new DMSException(ex.getMessage());
		} finally {
			closeConnection();
			hdsTreeView.close();
		}
		return retVal;
	}

	public JSONObject editCabinet(String cabinetName, String newCabinetName, String fileVersionHistory, String userCode,
			String allowMultiContentType,String defaultCabCtt,String iscontent,String cabinetNewNameAR,
			String parentNode,String cabinetNameAR,String retention, String relatedColumn) throws Exception {
		String existAlert = "false";
		JSONObject retVal = null;
		Element elt_curCabinet = null;
		Element elt_newCab = null;
		String countNewNameAr = null;
//		String DMSRootFolder = String.valueOf(hdsDefaultRootId); // got From params xml
		String eltId = "";
		retVal = new JSONObject().put("d", "Exist");
		try {
			hdsTreeView = new HdsTrVw(userCode, dPortabDBName);
			elt_curCabinet = hdsTreeView.getNodeByInfos(null, parentNode, cabinetName, null, null, null, null);
			if (elt_curCabinet.getContent().size() == 1) {
				eltId = ((Element) elt_curCabinet.getChildren().get(0)).getAttributeValue("DKEY");
				SqlTool.execute("DMS", "update HDSNODE set RETENTIONID = " + retention + " where dkey = " + eltId);

				if (!newCabinetName.equals(cabinetName)) {
					elt_newCab = hdsTreeView.getNodeByInfos(null, parentNode, newCabinetName, null, null, null, null);
					if (elt_newCab.getContent().size() == 0)
					{
						hdsTreeView.renameNode(Long.valueOf(eltId), newCabinetName);
						existAlert = "true";
					}
					/* else throw new DMSException(DMS_ERROR.CABINET_ALREADY_EXIST); */
				}
				else{
					existAlert = "true";
				}
				//sh added to update content type
				if(!"".equals(defaultCabCtt) && !"null".equals(defaultCabCtt)){
					String contentTypeNodeDkey = SqlTool.selectOneString("DMS", "SELECT DKEY FROM DMSNODE_CTTYPE2 WHERE NODE_ID = "+eltId+" and CONTENTTYPE_ID <> 1");
					SqlTool.execute("DMS", "update DMSNODE_CTTYPE2 set CONTENTTYPE_ID = " + defaultCabCtt 
							+ ", DESCRITION = (select CT_DESCRIPTION from DMS_CTTYPE2 where dkey = "+defaultCabCtt+")"
							+ " where dkey = " + contentTypeNodeDkey);
				}
				if (!cabinetNewNameAR.equals(cabinetNameAR) && "true".equals(existAlert)) {
					countNewNameAr = SqlTool.selectOneString("DMS", "SELECT count(1) FROM HDSNODE S, HDSNODE F WHERE S.FATHER_ID = F.DKEY AND S.FATHER_ID = "+parentNode+" AND S.NAME_AR = '"+cabinetNewNameAR+"' ");
					if ("0".equals(countNewNameAr))
					{
						hdsTreeView.updateNodeNameAr(Long.valueOf(eltId), cabinetNewNameAR);
						existAlert = "true";
					}
					else{
						existAlert = "false";
					}
				}

				if("true".equals(existAlert)){
					if (new DMSCabinetProp().setNodeProperties(eltId, fileVersionHistory, null, null, null,allowMultiContentType, "Cabinet", "",iscontent, relatedColumn))
						retVal = new JSONObject().put("d", "");
				}
				AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.manipulatecabinet.toString(), eltId, modify);
			}
		} catch (Exception e) {
			clsStaticData.tra.error(e.getStackTrace().toString());
			throw e;

		} finally {
			hdsTreeView.close();
		}

		return retVal;

	}

	public JSONObject getCabinet(String cabinetId, String userCode) throws Exception {
		JSONObject retVal = new JSONObject();
		JSONObject tmpJo = new DMSCabinetProp().getNodeProperties(cabinetId, false);
		HdsTrVw hdsTreeView = new HdsTrVw(userCode, dPortabDBName);
		String contentTypeName = SqlTool.selectFirstColumnToString(DMSService.DBName, "select ct2.dkey from dms_cttype2 ct2, dmsnode_cttype2 ct "
				+ " where ct2.dkey = ct.contenttype_id and ct2.CT_NAME not in ('FOLDER','REC') and ct.NODE_ID = " + cabinetId, ",");
		Element e = hdsTreeView.getNodeByInfos(cabinetId, null, null, null, null, null, null);

		retVal.put("cabnName", ((Element) e.getChildren().get(0)).getAttributeValue("NAME"));
		retVal.put("cabnNameAR", ((Element) e.getChildren().get(0)).getAttributeValue("NAME_AR"));
		retVal.put("retention", ((Element) e.getChildren().get(0)).getAttributeValue("RETENTIONID"));
		retVal.put("allowContent", tmpJo.getString("CONTENTTYPES"));
		retVal.put("requiredCheckOut", tmpJo.getString("REQUIRECHECKOUT"));
		retVal.put("allowMultiContentType", tmpJo.getString("ISADOCUMENT"));
		retVal.put("verTypeHist", tmpJo.getString("VERSIONING"));
		retVal.put("contentTypeName", contentTypeName);
		retVal.put("iscontent", tmpJo.getString("ISCONTENT"));
		retVal.put("relatedColumn", tmpJo.getString("RELATED_COLUMN"));
		hdsTreeView.close();

		return new JSONObject().put("d", retVal);
	}

	/**
	 * 
	 * @param folderName
	 * @param parentFolderId
	 * @param userCode
	 * @param allowMultiContentType
	 * @param right
	 * @return
	 * @throws DMSException
	 */
	public JSONObject addFolder(String folderName, String parentFolderId, String userCode, String allowMultiContentType,
			String right,String iscontent,String folderNameAR) throws DMSException {
		JSONObject retVal = null;
		boolean inheritSuccess = true;
		Element Node = null;

		JSONObject nodeProps = null;
		String parentIsDocumentContentType;

		ObjectsFactory<DmsNodeContentTypeDbObject> objectFactory = null;
		DmsContentTypeManager dmsContentTypeManagerObject = null;
		Element e = null;
		try {
			hdsTreeView = new HdsTrVw(userCode, dPortabDBName);
			Node = hdsTreeView.getNodeByInfos(null, parentFolderId, folderName, null, null, null, null);
			if (Node.getContent().size() == 0) {
				if (right.equals("inherit"))
				// hdsTreeView.setRightAddMode(false);
				{
					hdsTreeView.setRightAddMode(true);
					e = hdsTreeView.addNode(Long.valueOf(parentFolderId), folderName, hdsNodeRight.getFullRight(), 0,
							-1, -1,folderNameAR);
				} else {
					// hdsTreeView.setRightAddMode(true);\
					hdsTreeView.setRightAddMode(true);
					e = hdsTreeView.addNode(Long.valueOf(parentFolderId), folderName,
							PermissionLevelsDBObject.getDefaultNodeDmsPermissionRights(), 0, -1, -1,folderNameAR);
				}

				if (e.getName().equals("Node")) {
					/*
					 * Add default content type for the new folder created,
					 * default content type is specified from the CSPARAMS
					 * (nodeDefaultContentTypeId)
					 */
					nodeProps = new DMSCabinetProp().getNodeProperties(parentFolderId, false);
					parentIsDocumentContentType = nodeProps.getString(NodePropertiesDBObject.TABLE.ISADOCUMENT);
					// TODO ALI

					ObjectList<DmsNodeContentTypeDbObject> listContenType = new ObjectList<DmsNodeContentTypeDbObject>();
					DmsNodeContentTypeDbObject nodeContentType = null;
					dmsContentTypeManagerObject = new DmsContentTypeManager();
					for (DmsNodeContentTypeViewObject contentType : dmsContentTypeManagerObject
							.getNodeContenTypeSelected(parentFolderId)) {
						nodeContentType = new DmsNodeContentTypeDbObject();

						nodeContentType.setNODEID(e.getAttributeValue("Id"));
						nodeContentType.setCONTENTTYPE_ID(contentType.getContenttypeId());
						nodeContentType.setCT_ORDER(contentType.getCtOrder());
						nodeContentType.setDESCRITION(contentType.getDescription());
						nodeContentType.setVISIBLE(contentType.getVISIBLE());

						listContenType.add(nodeContentType);

					}
					objectFactory = new ObjectsFactory<DmsNodeContentTypeDbObject>(DmsNodeContentTypeDbObject.class,
							DMSService.DBName, DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);
					objectFactory.saveList(listContenType, Perm.insertPerm());

					/*
					 * if (parentIsDocumentContentType) { if
					 * ("1".equals(allowMultiContentType)) { contentTypesIds =
					 * NodeContentTypeDBObject.getAllNodeContentTypeIds(
					 * parentFolderId); } else { contentTypesIds = new
					 * ArrayList<String>(); contentTypesIds.add("8"); } } else {
					 * if ("1".equals(allowMultiContentType)) {
					 * 
					 * contentTypesIds = new ArrayList<String>();
					 * contentTypesIds.add("1"); } else { contentTypesIds =
					 * NodeContentTypeDBObject.getAllNodeContentTypeIds(
					 * parentFolderId); } }
					 * 
					 * for (String id : contentTypesIds) { if (inheritSuccess)
					 * inheritSuccess = addContentType(e.getAttributeValue("Id")
					 * , id , allowMultiContentType); else break; }
					 */
					if (inheritSuccess) {
						/*
						 * if
						 * (createProfileRecordForNode(e.getAttributeValue("Id")
						 * )) {
						 */
						new DMSCabinetProp().setNodeProperties(e.getAttributeValue("Id"), "NoVersionning", "Yes", "No",
								null, parentIsDocumentContentType, "Folder", parentFolderId, iscontent, "");
						// new
						// DMSCabinetProp().setNodeProperties(e.getAttributeValue("Id")
						// , "NoVersionning" , "Yes" , "No" , null ,
						// allowMultiContentType , "Folder" , parentFolderId);
						DefaultFolderCTDbObject.addFolderContentTypeFromParent(parentFolderId,
								e.getAttributeValue("Id"), folderName);
						retVal = new JSONObject().put("d", "1");
						retVal.put("childNodeId", e.getAttributeValue("Id"));
						/*
						 * } else { hdsTreeView.deleteFolder(Long.valueOf(e.
						 * getAttributeValue("Id"))); retVal = new
						 * JSONObject().put("d" , "Exist"); }
						 */
					} else {
						hdsTreeView.deleteFolder(Long.valueOf(e.getAttributeValue("Id")),modify);
						retVal = new JSONObject().put("d", "Exist");
					}

				} else {
					hdsTreeView.deleteFolder(Long.valueOf(e.getAttributeValue("Id")),modify);

					retVal = new JSONObject().put("d", "Exist");
				}

				if (retVal.getString("d").equals("1") && !(right.equals("inherit")))
					DMSPermissions.setDepartmentRights(e.getAttributeValue("Id"), right);
				AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.savefolder.toString(), e.getAttributeValue("Id"), modify);

			} else {
				Element child = (Element) Node.getChildren().get(0);
				retVal = new JSONObject();
				child.getAttributes();
				child.getAttributeValue("DKEY");
				retVal.put("d", "Exists");
				retVal.put("existNodeId", child.getAttributeValue("DKEY"));
				/*
				 * if (RecycleBinRecordDBObject.containsFolderOrCabinet(child.
				 * getAttributeValue("DKEY"))) retVal.put("d" , "Exist")
				 * retVal.put(arg0 , arg1).put(arg0 , arg1); else retVal = new
				 * JSONObject().put("d" , "ExistRecycleBin");
				 */

			}
		} catch (Exception ex) {
			clsStaticData.tra.error("Error in addFolder in DMSFolderObjects: " + ex.getMessage(), ex);
			throw new DMSException(ex.getMessage());
		} finally {
			hdsTreeView.close();
		}
		return retVal;
	}
	
	public void addFolderFromRules(String folderName, String parentFolderId, String userCode, String right,String iscontent, String newNodeId) throws DMSException {
		JSONObject retVal = null;
		boolean inheritSuccess = true;
		Element Node = null;

		JSONObject nodeProps = null;
		String parentIsDocumentContentType;

		ObjectsFactory<DmsNodeContentTypeDbObject> objectFactory = null;
		DmsContentTypeManager dmsContentTypeManagerObject = null;
		try {
			hdsTreeView = new HdsTrVw(userCode, dPortabDBName);
			Node = hdsTreeView.getNodeByInfos(null, parentFolderId, folderName, null, null, null, null);
			if (Node.getContent().size() == 0) {

				/*
				 * Add default content type for the new folder created,
				 * default content type is specified from the CSPARAMS
				 * (nodeDefaultContentTypeId)
				 */
				nodeProps = new DMSCabinetProp().getNodeProperties(parentFolderId, false);
				parentIsDocumentContentType = nodeProps.getString(NodePropertiesDBObject.TABLE.ISADOCUMENT);
				// TODO ALI

				ObjectList<DmsNodeContentTypeDbObject> listContenType = new ObjectList<DmsNodeContentTypeDbObject>();
				DmsNodeContentTypeDbObject nodeContentType = null;
				dmsContentTypeManagerObject = new DmsContentTypeManager();
				for (DmsNodeContentTypeViewObject contentType : dmsContentTypeManagerObject
						.getNodeContenTypeSelected(parentFolderId)) {
					nodeContentType = new DmsNodeContentTypeDbObject();

					nodeContentType.setNODEID(newNodeId);
					nodeContentType.setCONTENTTYPE_ID(contentType.getContenttypeId());
					nodeContentType.setCT_ORDER(contentType.getCtOrder());
					nodeContentType.setDESCRITION(contentType.getDescription());
					nodeContentType.setVISIBLE(contentType.getVISIBLE());

					listContenType.add(nodeContentType);

				}
				objectFactory = new ObjectsFactory<DmsNodeContentTypeDbObject>(DmsNodeContentTypeDbObject.class,
						DMSService.DBName, DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);
				objectFactory.saveList(listContenType, Perm.insertPerm());

				if (inheritSuccess) {
					new DMSCabinetProp().setNodeProperties(newNodeId, "NoVersionning", "Yes", "No",
							null, parentIsDocumentContentType, "Folder", parentFolderId, iscontent, "");
					
					DefaultFolderCTDbObject.addFolderContentTypeFromParent(parentFolderId, newNodeId, folderName);
					retVal = new JSONObject().put("d", "1");
					retVal.put("childNodeId", newNodeId);
				} else {
					hdsTreeView.deleteFolder(Long.valueOf(newNodeId),modify);
					retVal = new JSONObject().put("d", "Exist");
				}

				AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.savefolderfromrules.toString(), newNodeId, modify);

			} 
			
		} catch (Exception ex) {
			clsStaticData.tra.error("Error in addFolder from rules in DMSFolderObjects: " + ex.getMessage(), ex);
			throw new DMSException(ex.getMessage());
		} finally {
			hdsTreeView.close();
		}
	}

	public JSONObject copyFolder(String folderName, String parendFolderId, String userCode,
			List<NodeContentType> copiedContentTypes) throws DMSException {
		JSONObject retVal = null;
		Element folderNode = null;
		try {
			folderNode = hdsTreeView.getNodeByInfos(null, parendFolderId, folderName, null, null, null, null);
			hdsTreeView = new HdsTrVw(userCode, dPortabDBName);

			if (folderNode.getContent().size() == 0) {
				Element e = hdsTreeView.addNode(Long.valueOf(parendFolderId), folderName, hdsNodeRight.getFullRight(),
						0, -1, -1,folderName);

				if (e.getName().equals("Node"))

				{
					if (addNodeNewContentTypes(e.getAttributeValue("Id"), copiedContentTypes)) {
						/*
						 * if
						 * (createProfileRecordForNode(e.getAttributeValue("Id")
						 * )) {
						 */
						retVal = new JSONObject().put("d", "1");
						/*
						 * } else { hdsTreeView.deleteFolder(Long.valueOf(e.
						 * getAttributeValue("Id"))); retVal = new
						 * JSONObject().put("d" , "Exist"); }
						 */
					} else {
						hdsTreeView.deleteFolder(Long.valueOf(e.getAttributeValue("Id")),modify);
						retVal = new JSONObject().put("d", "Exist");
					}

				} else {
					hdsTreeView.deleteFolder(Long.valueOf(e.getAttributeValue("Id")),modify);
					retVal = new JSONObject().put("d", "Exist");
				}

			} else {
				retVal = new JSONObject().put("d", "Exist");
			}
		} catch (Exception e) {
			clsStaticData.tra.error("Error in copyFolder in DMSFolderObjects: " + e.getMessage(), e);
			throw new DMSException("Error in copyFolder in DMSFolderObjects: " + e.getMessage());
		} finally {
			hdsTreeView.close();
		}

		return retVal;
	}

	public JSONObject deleteFolder(long folderId, String userCode) throws Exception {

		JSONObject retVal = new JSONObject();
		try {
			retVal.put("d", "FailedToDeleteFiles");
			
			
			
			hdsTreeView = new HdsTrVw(CurrentESSession.getUserCode(), dPortabDBName);
			
			deleteNodeRelatedInfo(folderId, userCode);

			int deleteResult = hdsTreeView.deleteFolder(folderId, modify);
			if (deleteResult == hdsTools.infoReturn._lOk) {
				AlertMeDbObject.deleteFolderAlert(String.valueOf(folderId));
				retVal.put("d", "success");
				modify.commitDBUtilPool();
			}

			else {
				modify.rollBackDBUtilPool();
				throw new DMSException("");
			}

		} catch (Exception ex) {
			try {
				clsStaticData.tra.error("error in deleteFolder of DMSFolderObjects: " + ex.getMessage(), ex);
				modify.rollBackDBUtilPool();
				throw new DMSException(ex.getMessage());
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				throw new DMSException(e.getMessage());
			}
		} finally {
			hdsTreeView.close();
			closeConnection();
		}
		return retVal;
	}

	public int setContentType(String folderId, MultiValue<Object> contentTypeIds) throws Exception {
		DmsNodeContentTypeDbObject nodeContentType = new DmsNodeContentTypeDbObject();
		DmsContentTypeManager contentTypeManager = new DmsContentTypeManager();
		int returnResult = 0;
		String contentTypeDkey;
		try {

			contentTypeManager.deleteNodeContenType(folderId);// for Delete all
																// ContentType
																// For Node...

			DMSObject contentTypeObject = null;
			int order = 1;
			if (contentTypeIds.size() > 0) {
				for (int j = 0; j < contentTypeIds.size(); j++) {
					nodeContentType = new DmsNodeContentTypeDbObject();
					contentTypeDkey = String.valueOf(contentTypeIds.get(j));
					nodeContentType.setCONTENTTYPE_ID(contentTypeDkey);
					nodeContentType.setNODEID(folderId);

					contentTypeObject = new DMSObject(DmsContentTypeObject.TABLE.TABLE_NAME, contentTypeDkey);

					nodeContentType.setDESCRITION(
							(String) contentTypeObject.getAttribute(DmsContentTypeObject.TABLE.DESCRIPTION));
					nodeContentType.setCT_ORDER(String.valueOf(order++));
					nodeContentType.setVISIBLE("1");
					nodeContentType.save();
					AuditTrailDbObject.saveContentTypeTrail(DMSAuditTrailEnum.setcontenttype.toString(), folderId,
							contentTypeDkey, null);					
				}
				returnResult = 1;
			} else {

				returnResult = 2;
			}
		} catch (Exception ex) {
			clsStaticData.tra.error("error in setContentType of DMSFolderObjects: " + ex.getMessage(), ex);
			throw new DMSException(DMS_ERROR.SET_CONTENT_TYPE_ERROR, ex);

		}

		return returnResult;
	}

	public JSONObject renameFolder(long folderId, String newName, String oldName, String userCode) throws DMSException {
		JSONObject retVal = null;
		boolean Success = false;
		boolean nameExist = false;
		JSONArray jarray = null;
		hdsNode node = null;
		// JSONObject nodeProps = null;
		DBUtil dbUtil = null;
		userCode = CurrentESSession.getUserCode();
		String language = CurrentESSession.getUserCode();

		try {
			dbUtil = new DBUtil(DMSService.DBName);
			hdsTreeView = new HdsTrVw(userCode, dPortabDBName);
			node = new hdsNode(folderId, dbUtil, dbUtil, userCode);
			retVal = new JSONObject();
			jarray = new JSONArray();

			JSONObject retValChild = new JSONObject();
			// nodeProps = DMSFolderObjects.getTableNameForNode(String.valueOf(folderId));
			Vector<String> Nodes = hdsTreeView.getChildren(node.get().getAttr().FatherID());
			for (String nodeId : Nodes) {
				try {
					node = new hdsNode(Long.valueOf(nodeId), dbUtil, dbUtil, userCode);
					AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.renamecontainer.toString(), new Long( nodeId).toString(), null);
					
					if("AR".equalsIgnoreCase(CurrentESSession.getPreferedUserLanguage())){
						if(SqlTool.selectOneString("DMS", "SELECT NAME_AR FROM HDSNODE WHERE DKEY = " + nodeId).equals(newName))
							nameExist = true;
					}
					else{
						if(node.get().getAttr().Name().equals(newName))
							nameExist = true;
					}
					
					if (nameExist) {
						if (!DmsRecycleBinAction.containsFolderOrCabinet(nodeId)) {
							retValChild.put("Key", "ExistInRecycleBin");
							retValChild.put("nodeId", folderId);
							retValChild.put("Value", clsStaticData.transKeyWord("RenameExistingRecycleBin", language));

							jarray.put(retValChild);
							if (!Success)
								DefaultFolderCTDbObject.renameInContetType(folderId, oldName);
							else
								DefaultFolderCTDbObject.renameInContetType(folderId, newName);

							return retVal.put("d", jarray);
						}

						retValChild.put("Key", "Exist");
						retValChild.put("nodeId", folderId);
						retValChild.put("Value", clsStaticData.transKeyWord("RenameExist", language));

						jarray.put(retValChild);
						if (!Success)
							DefaultFolderCTDbObject.renameInContetType(folderId, oldName);
						else
							DefaultFolderCTDbObject.renameInContetType(folderId, newName);
						return retVal.put("d", jarray);
					}
				} catch (Exception e) {
				} finally {
					hdsNode.closeNodeCnx(node);
				}

			}
			Element elt = null;
			/*sh added in order to update name or name_ar of the folder*/
			if("AR".equalsIgnoreCase(CurrentESSession.getPreferedUserLanguage())){
				elt = hdsTreeView.updateNodeNameAr(folderId, newName);
			}
			else{
				elt = hdsTreeView.renameNode(folderId, newName);
			}
			
			retValChild.put("Key", "folderId");
			retValChild.put("Value", String.valueOf(folderId));
			jarray.put(retValChild);

			retValChild = new JSONObject();
			retValChild.put("Key", "newName");
			retValChild.put("Value", newName);
			jarray.put(retValChild);
			retValChild = new JSONObject();
			if (elt.getName().equals("Node")) {
				retValChild.put("Key", "NODE");
				retValChild.put("Value", newName);
				jarray.put(retValChild);

				retValChild.put("Key", "TabelName");
				/*
				 * if(nodeProps.has("d")) retValChild.put("Value" ,
				 * nodeProps.getString("d")); else
				 */
				retValChild.put("Value", "CSTABLES"); // must fix all function

				Success = true;
				jarray.put(retValChild);
			} else {
				if (elt.getName().equals("ERROR")) {
					retValChild.put("Key", "ERROR");
					retValChild.put("Value", "Error");
					if (!Success)
						DefaultFolderCTDbObject.rollBackRename(folderId, oldName);
					else
						DefaultFolderCTDbObject.renameInContetType(folderId, newName);
					jarray.put(retValChild);
				}
			}
			if (!Success)
				DefaultFolderCTDbObject.rollBackRename(folderId, oldName);
			else
				DefaultFolderCTDbObject.renameInContetType(folderId, newName);
			return retVal.put("d", jarray);

		} catch (Exception e) {
			clsStaticData.tra.error(e.getStackTrace().toString());
			throw new DMSException(e.getMessage());
		} finally {
			DBUtil.close(dbUtil);
			hdsNode.closeNodeCnx(node);
			hdsTreeView.close();
		}

	}

	public boolean updateContentTypeOrder(String folderId, String contentTypeNewOrder) throws DMSException {
		String newOrder, NodeContentTypeDKEY, visibleValue, contentTypeDkey;
		boolean returnResult = false;
		try {

			// retVal.put("d" , "1");
			openConnection(DMSService.DBName);
			JSONArray contentOrder = new JSONArray(contentTypeNewOrder);
			DMSObject contentTypeObject = null;
			JSONObject tmpJo;
			for (int i = 0; i < contentOrder.length(); i++) {
				tmpJo = contentOrder.getJSONObject(i);

				contentTypeDkey = tmpJo.getString(DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID);

				newOrder = tmpJo.getString(DmsNodeContentTypeDbObject.TABLE.CT_ORDER);
				NodeContentTypeDKEY = tmpJo.getString(DmsNodeContentTypeDbObject.TABLE.DKEY);
				visibleValue = (tmpJo.getString(DmsNodeContentTypeDbObject.TABLE.VISIBLE).equals("true")) ? "1" : "0";

				DmsNodeContentTypeDbObject nodeContentType = new DmsNodeContentTypeDbObject(NodeContentTypeDKEY);
				contentTypeObject = new DMSObject(DmsContentTypeObject.TABLE.TABLE_NAME, contentTypeDkey);
				nodeContentType.setDESCRITION((String) contentTypeObject.getAttribute(DmsContentTypeObject.TABLE.NAME));

				nodeContentType.setCT_ORDER(String.valueOf(newOrder));
				nodeContentType.setVISIBLE(String.valueOf(visibleValue));
				nodeContentType.save();
				returnResult = true;

			}

		} catch (Exception ex) {
			clsStaticData.tra.error("Error in updateContentTypeOrder DMSFoderObject", ex);
			throw new DMSException(ex.getMessage());
		} finally {
			// closeConnection();
		}

		return returnResult;
	}

	public static JSONArray getAllContentTypes(String contenttypestype) throws Exception {
		JSONObject jsonObject = null;
		JSONArray retJsonArray = new JSONArray();
		TableDesc tableDesc = null;
		for (ContentType contentType : ContentTypeDBObject.getAllContentTypes(contenttypestype)) {
			jsonObject = new JSONObject();

			jsonObject.put("Id", contentType.getDKey());
			jsonObject.put("Name", contentType.getName());
			jsonObject.put("Title", contentType.getDescription());
			tableDesc = new TableDesc(contentType.getCsTableId());
			jsonObject.put("TableName", tableDesc.getTableName());
			jsonObject.put("Group", "Document");

			retJsonArray.put(jsonObject);
		}

		return retJsonArray;
	}

	public boolean addFolderPattern(String parentNodeId, String nodeName, Element eltRoot, HdsTrVw hdsTreeView
			)
			throws Exception {
		DmsNodeContentTypeDbObject nodeContentType = null;
		DmsContentTypeManager dmsContentTypeManagerObject = null;
		JSONObject retValJson = null;
		boolean success = false;
		String contentTypeDkey, nodeDKEY = parentNodeId;
		NodePropertiesDBObject nodeProp = null;
		DmsPermissionHelper permHelper = null;
		try {
			permHelper = new DmsPermissionHelper();
			nodeProp = new DMSFolderObjects(DMSService.DBName).getNodeProperties(parentNodeId);

			if (eltRoot.getName().equals("Node")) {
				List<Element> nodes = eltRoot.getChildren();
				eltRoot.getAttributes();

				if(!Strings.isNullOrEmpty(nodeName) ) {
					List<Element> ele = hdsTreeView.getNodeByInfos(null , parentNodeId , nodeName , null , null , null , null).getContent();
					if(ele.size() == 0) {
						DMSFolderObjects addfolder = new DMSFolderObjects(DMSService.DBName);
						retValJson = addfolder.addFolder(nodeName, parentNodeId, userCode, nodeProp.getISADOCUMENT(), "inherit",nodeProp.getISCONTENT(),nodeName);

						nodeDKEY = retValJson.getString("childNodeId");
						dmsContentTypeManagerObject = new DmsContentTypeManager();

						dmsContentTypeManagerObject.deleteNodeContenType(nodeDKEY);// for Delete all ContentType For Node...
						DMSObject contentTypeObject = null;
						int order = 1;
						for (DmsNodeContentTypeViewObject contentType : dmsContentTypeManagerObject
								.getNodeContenTypeSelected(eltRoot.getAttributeValue("Id"))) {
							nodeContentType = new DmsNodeContentTypeDbObject();
							contentTypeDkey = contentType.getStringAttribute("DKEYCT", "").toString();

							nodeContentType.setCONTENTTYPE_ID(contentTypeDkey);
							nodeContentType.setNODEID(nodeDKEY);
							nodeContentType.setVISIBLE("1");

							contentTypeObject = new DMSObject(DmsContentTypeObject.TABLE.TABLE_NAME, contentTypeDkey);
							nodeContentType
									.setDESCRITION((String) contentTypeObject.getAttribute(DmsContentTypeObject.TABLE.NAME));

							nodeContentType.setCT_ORDER(String.valueOf(order++));
							nodeContentType.save();
						}
//						permHelper.copyNodeRights(eltRoot.getAttributeValue("Id"), nodeDKEY);
						hdsTreeView.setObjMode(false);
					}else {
						nodeDKEY = ele.get(0).getAttributeValue("DKEY");
					}
				}
				for (Element e : nodes) {
					if (!e.getName().equals("Node")) {
						break;
					}
					addFolderPattern(nodeDKEY, e.getAttributeValue("Label"),
							hdsTreeView.getOneLevelNode(Long.valueOf(e.getAttributeValue("Id"))), hdsTreeView);
				}
				success = true;
			}
		} catch (Exception e) {
			throw new DMSException(DMS_ERROR.ERROR, e);
		} finally {
			hdsTreeView.close();
		}
		return success;
	}

	public void deleteNodeRelatedInfo(long nodeId, String userCode) throws Exception {
		String tableName = StringUtils.EMPTY;

		// String id = StringUtils.EMPTY;
		openConnection(dPortabDBName);
		DBUtil dbUtil = modify.getFromDBUtilPool(dPortabDBName);
		dbUtil.setAutoCommit(false);
		// JSONArray availableCnt =
		// getContentTypesArrayOfFolder(String.valueOf(nodeId),
		// dbUtil).getJSONArray("arrCurrentContentTypes");
		List<String> availableCnt = DmsNodeContentTypeDbObject.getAllNodeContentTypeIds(String.valueOf(nodeId));
		List<Field> whereFieldList = new ArrayList<DBUtil.Field>();
		for (String contentType : availableCnt) {
			// id = availableCnt.getJSONObject(i).getString("Id");
			tableName = ManagerUtils.getTableNameFromContentTypeId(contentType, String.valueOf(nodeId));

			/*
			 * Delete all documents for this specific node from CSDOCS
			 */
			TableDesc tDesc = new TableDesc(DMSService.DBName, tableName);
			String keys = SqlTool.selectFirstColumnToString(DMSService.DBName,
					"SELECT " + tDesc.getUKField() + " FROM " + tableName + " WHERE NODEID=" + nodeId, ",");

			if (null != keys && !keys.isEmpty()) {
				String query = "DELETE FROM CSDOCS WHERE TABLENAME = '" + tableName + "' AND RECORDKEY IN ( " + keys
						+ ")";
				dbUtil.execModify(query);
			}
			/*
			 * delete all records for this nodeId from the table
			 */
			whereFieldList.add(new Field("NODEID", nodeId));
			dbUtil.execDeletePrepareStatement(tableName, whereFieldList);

		}

		/*
		 * delete all content types related for this node
		 */

		dbUtil.execDeletePrepareStatement(DMSNODE_CTTYPE, whereFieldList);

		/*
		 * delete from PRFHDS and PRFPROFILES
		 */
		whereFieldList = new ArrayList<DBUtil.Field>();
		whereFieldList.add(new Field("PLKPRFCODE", NODEDEFAULTPROFILEPREFIXNAME + "_" + nodeId));
		dbUtil.execDeletePrepareStatement("PRFHDS", whereFieldList);
		whereFieldList = new ArrayList<DBUtil.Field>();
		whereFieldList.add(new Field("PRFCODE", NODEDEFAULTPROFILEPREFIXNAME + "_" + nodeId));
		dbUtil.execDeletePrepareStatement("PRFPROFILES", whereFieldList);
	}

	public static String getNodePRFTblName(long prfID, DBUtil _dbUtil) throws SQLException, Exception {
		// if(dbUtil == null){
		// dbUtil = new DBUtil(dPortabDBName);
		// dbUtil.connect();
		// }
		boolean closeCon = false;
		if (_dbUtil == null) {
			_dbUtil = new DBUtil();
			closeCon = true;
		}

		ResultSet rs = null;
		String tbleName = "";
		try {
			/*
			 * rs = _dbUtil.execQueryPrepareStatement("PRFHDS",
			 * "SELECT PLKTBNAME FROM PRFHDS WHERE PRFHDS.PLKDKEY = " +
			 * String.valueOf(prfID) + "", null,
			 * ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
			 */
			rs = _dbUtil.execQuery("SELECT PLKTBNAME FROM PRFHDS WHERE PRFHDS.PLKDKEY = " + String.valueOf(prfID) + "");

			rs.next();

			tbleName = _dbUtil.getFieldValue(rs, 1);

		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			// DBUtil.close(dbUtil);
			//
			if (closeCon) {
				DBUtil.close(_dbUtil);
				closeCon = false;
			}
		}

		return tbleName;
	}

	public JSONObject getFolderHeirarchy(String itemId) throws Exception {

		JSONObject retVal = new JSONObject();
		JSONObject tmpRet = new JSONObject();
		String[] tmpSplit;
		String nodeId = "";

		HdsTrVw hds = null;
		hdsNode node = null;
		hdsNode tmpNode = null;
		try {
			if (itemId.contains(DMSGetData.recordSeparator)) {
				/*
				 * if (itemId.split(DMSGetData.recordSeparator).length == 3) {
				 * tmp = itemId.split(DMSGetData.recordSeparator)[2]; } else {
				 * tmp = itemId.split("_")[1].split(DMSGetData.recordSeparator
				 * )[0]; } itemId = tmp;
				 */
				tmpSplit = itemId.split(DMSGetData.recordSeparator);
				nodeId = new ContentTypedDocument(tmpSplit[0], tmpSplit[1]).getNodeId();
			} else if (null != itemId && !itemId.isEmpty()) {
				nodeId = itemId;
			} else {
				return retVal;
			}

			openConnection(DMSService.DBName);
			DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
			dbUtil.setAutoCommit(false);
			String parentId = "0";

			hds = new HdsTrVw(CurrentESSession.getUserCode(), DMSService.DBName);

			node = new hdsNode(Long.valueOf(nodeId), dbUtil, dbUtil, CurrentESSession.getUserCode());

			String[] path;

			tmpNode = node;
			while (Long.valueOf(parentId) != hdsDefaultRootId) {
				path = node.getPathFromRoot(false).split("/");

				parentId = ((Element) hds.getNodeByInfos(null, null, path[path.length - 1], null, null, null, null)
						.getChildren().get(0)).getAttributeValue("DKEY");
				tmpNode = new hdsNode(Long.valueOf(parentId), dbUtil, dbUtil, CurrentESSession.getUserCode());
				tmpRet.put("Id", String.valueOf(node.SystAttr().NodeID()));
				tmpRet.put("Name", node.SystAttr().Name());
				tmpRet.put("ParentId", parentId);

				node.close();
				hdsNode.closeNodeCnx(node);
				node = tmpNode;
				tmpNode.close();
				hdsNode.closeNodeCnx(tmpNode);
				retVal.append("d", tmpRet);
				tmpRet = new JSONObject();
				node.close();
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			if (node != null)
				node.close();
			if (tmpNode != null)
				tmpNode.close();
			if (hds != null)
				hds.close();
			closeConnection();
		}
		return retVal;

	}

	/* mka */
	public JSONObject pasteAction(String nodeDkeyTo, List<String> itm, String ACTION_TYPE, String typePasteAction,
			String emptyClipboard, boolean isAttachment) throws Exception 
	{
		String DBName, userCode, FolderType, nodeIdFrom = null, prfCode, object;
		long nodeId, nodeIdTo;
		HdsTrVw hdsTreeView = null;
		DBUtil dbUtil = null;
		hdsNodeRightExt nodeRight = null;
		DBObject objectList = null;
		List<String> nodeIdParent = new ArrayList<String>();
		if ((CurrentESSession.getAttribute(DmsSessionVariables.NODEDPARENT)) instanceof List<?>) {
			nodeIdParent = (List<String>) CurrentESSession.getAttribute(DmsSessionVariables.NODEDPARENT);// [100,290,69,...]
		}
		
		try 
		{
			DBName = DMSService.DBName;
			openConnection(dPortabDBName);
			dbUtil = new DBUtil(DBName);
			nodeRight = new hdsNodeRightExt(dbUtil, null);
			//objectRight = new hdsObjectRight(DBName);
			userCode = CurrentESSession.getUserCode();
			hdsTreeView = new HdsTrVw(userCode, DBName);
			
			for (int i = 0; i < itm.size(); i++) 
			{
				object = itm.get(i);
				FolderType = CurrentESSession.getAttribute(DmsSessionVariables.FOLDER_TYPE).toString();
				
				if (FolderType.equals(DmsSessionVariables.FOLDER_TYPE_VALUE)) // if it is paste for a folder
				{
					nodeId = Long.parseLong(object);
					nodeIdTo = Long.parseLong(nodeDkeyTo);
					nodeIdFrom = nodeIdParent.get(i);
					if (ACTION_TYPE.equals(DmsSessionVariables.ACTION_COPY)) {// Copy Folder Create New Method
						if (nodeRight.getArrayRights(object.toString(),
								false)[hdsNodeRight.infoRightsNode._cstNumCopy]) {
							copyFolderAction(object.toString(), nodeDkeyTo, nodeIdFrom, typePasteAction,isAttachment);
						}
					} 
					else if (ACTION_TYPE.equals(DmsSessionVariables.ACTION_CUT)) 
					{
						if (nodeId == nodeIdTo) {
							throw new DMSException(DMS_ERROR.CUT_ERROR, "CannotCutFolderIntoSameFolder");
						}
						if (nodeRight.getArrayRights(object.toString(), false)[hdsNodeRight.infoRightsNode._cstNumMove]) 
						{
							hdsNode toCutNode = null;
							try 
							{
								hdsNode singleNode = new hdsNode(nodeId, dbUtil, dbUtil, CurrentESSession.getUserCode());

								if (hdsTreeView.getNodeByInfos(null, String.valueOf(nodeIdTo),singleNode.get().getAttr().Name(), null, null, null, null).getAttribute("NB").getValue().equals("0"))
									hdsTreeView.moveNode(nodeId, nodeIdTo);
								else
									throw new DMSException(DMS_ERROR.CUT_ERROR_ALREADY_EXIST, "CannotCutFolderFolderAlreadyExist");
							} finally {
								hdsNode.closeNodeCnx(toCutNode);
							}
						}
					}
					AuditTrailDbObject.transferTrail(DMSAuditTrailEnum.pasteactions.toString(), nodeIdFrom, object,
							null, nodeDkeyTo, null, null, null);

				} 
				else if (FolderType.equals(DmsSessionVariables.DOCUMENT_TYPR_VALUE)) // it is paste for a record
				{ 
					nodeIdFrom = CurrentESSession.getAttribute(DmsSessionVariables.NODEDEST).toString();
					objectList = new DMSObject(hdsTools.T_HDSDATALST.TableName, object);
					prfCode = objectList.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME).toString();

					if (ACTION_TYPE.equals(DmsSessionVariables.ACTION_COPY)) { // Copy Object Action In Method
						if (/*objectRight.getArrayRights(DBName, prfCode,
								(String) objectList.getAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY),
								false)[hdsObjectRight.infoRightsObject._cstNumCopy]*/true) {

							// Test if is Document or Record ContentType
							if (CurrentESSession.getAttribute(DmsSessionVariables.CONTENT_TYPE).equals(DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT)) {
								copyObjectAction(object, nodeDkeyTo, typePasteAction, isAttachment);
							} else if (CurrentESSession.getAttribute(DmsSessionVariables.CONTENT_TYPE).equals(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD)) {
								copyObjectActionRecord(object, nodeDkeyTo, typePasteAction);
							}
						}
					}
					else if (ACTION_TYPE.equals(DmsSessionVariables.ACTION_CUT)) 
					{ // Cut Object Action In Method
						if (/*objectRight.getArrayRights(DBName, prfCode,
								(String) objectList.getAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY),
								false)[hdsNodeRight.infoRightsNode._cstNumLinkObject]*/true) {

							// Test if is Document or Record ContentType
							if (CurrentESSession.getAttribute(DmsSessionVariables.CONTENT_TYPE).equals(DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT)) {
								cutObjectAction(object, nodeDkeyTo, nodeIdFrom, typePasteAction,isAttachment);
							} else if (CurrentESSession.getAttribute(DmsSessionVariables.CONTENT_TYPE).equals(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD)) {
								cutRecordObjectAction(object, nodeDkeyTo, nodeIdFrom, typePasteAction);
							}
						}
					}
					AuditTrailDbObject.transferTrail(DMSAuditTrailEnum.pasteactions.toString(), nodeIdFrom, AuditTrailDbObject.getProfileUri(object,null),
							null, nodeDkeyTo, null, null, null);
				}
			}

			if (ACTION_TYPE.equals(DmsSessionVariables.ACTION_CUT) || "true".equals(emptyClipboard))
				emptyClipBoard();
			JSONObject retJson = new JSONObject();
			retJson.put("d", "1");
			retJson.put("fromNode", nodeIdFrom);
			return retJson;
		}

		catch (DMSException demExp) {
			throw demExp;
		}

		catch (Exception e) {
			throw new DMSException(DMS_ERROR.PARSE_DATA_ERROR, e);
		} finally {
			DBUtil.close(dbUtil);
			nodeRight.close();
			if (hdsTreeView != null)
				hdsTreeView.close();

		}

	}

	public void emptyClipBoard() {
		CurrentESSession.setAttribute("itemId", null);

		CurrentESSession.setAttribute(DmsSessionVariables.ITEMID_NAME, null);
		CurrentESSession.setAttribute(DmsSessionVariables.ACTION_COPY, null);
		CurrentESSession.setAttribute(DmsSessionVariables.ACTION_CUT, null);
		CurrentESSession.setAttribute(DmsSessionVariables.ACTION_DELETE, null);
		CurrentESSession.setAttribute(DmsSessionVariables.DOCUMENT_ACTION_TYPE, null);
		CurrentESSession.setAttribute(DmsSessionVariables.DOCUMENT_TYPR_VALUE, null);
		CurrentESSession.setAttribute(DmsSessionVariables.FOLDER_TYPE, null);
		CurrentESSession.setAttribute(DmsSessionVariables.FOLDER_TYPE_VALUE, null);
		CurrentESSession.setAttribute(DmsSessionVariables.NODEDEST, null);
		CurrentESSession.setAttribute(DmsSessionVariables.NODEDPARENT, null);
		CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_COMMENT, null);
		CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_FILE_PATH, null);
		CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_NV_CHECK, null);
	}

	/* ajd Cut a Record */
	private void cutRecordObjectAction(String object, String nodeDkeyTo, String nodeIdFrom, String typePasteAction) {
		HdsTrVw hdsTreeView = null;
		try {
			hdsTreeView = new HdsTrVw(CurrentESSession.getUserCode(), DMSService.DBName);

			hdsTreeView.moveObject(Long.parseLong(nodeIdFrom), Long.parseLong(nodeDkeyTo), Long.parseLong(object), -1);

		} catch (Exception e) {
			throw e;
		} finally {
			if (hdsTreeView != null)
				hdsTreeView.close();
		}

	}

	/* ajd Copy a Record */
	private void copyObjectActionRecord(String object, String nodeDkeyTo, String typePasteAction) throws Exception 
	{
		DMSFolderObjects dmsFolderObjects = new DMSFolderObjects(DMSService.DBName);
		NodePropertiesDBObject nodePropNode = dmsFolderObjects.getNodeProperties(nodeDkeyTo);

		if (!NodePropertiesDBObject.FOLDER_TYPE.RECORD.equals(nodePropNode.getISADOCUMENT())) {
			throw new DMSException(DMS_ERROR.DIFFERENTTYPEFOLDERS);
		}

		DmsLinkManager dmslnkMngr = new DmsLinkManager();
		HdsDataListDbObject dbObject = new HdsDataListDbObject(object);
		DmsContentTypeObject contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(dbObject.getObjTablename());
		TableDesc tableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(contentType.getTableId());
		DMSObject oldLinkObject = new DMSObject(tableDesc.getTableName(), dbObject.getObjDkey());
		
		String tableToId = SqlTool.selectFirstColumnToString(DMSService.DBName, "SELECT ct2.TABLE_ID "
				+ "from dmsnode_cttype2 ct, dms_cttype2 ct2 "
				+ "where ct2.dkey = ct.contenttype_id and NODE_ID in ("+ nodeDkeyTo +") and CONTENTTYPE_ID not in (1,2)", ",");
		if(!tableToId.equals(contentType.getTableId())){//to check if it's the same table
			throw new DMSException(DMS_ERROR.CONTENT_TYPE_ORDER_DATATABLE_ERROR);
		}
		
		DBObject newLink = DboUtilties.duplicateRecordWithOutAttachments(oldLinkObject, contentType.getHdsprofile());
		long createdObje = dmslnkMngr.saveNewLinkPrepare(nodeDkeyTo, newLink.getID(), tableDesc.getTableName(),
				contentType.getID(),"copiedFrom");
		ArrayList<ESDocParams> docParamsArray = new ArrayList<ESDocParams>();
		for(ESDocAPI docAPI : oldLinkObject.getAttachedFiles())
		{
			ESDocParams objDocParams = new ESDocParams();
            ESDocRecordAPI recAPI = new ESDocRecordAPI(newLink.getDBName(), newLink.getTableName(), newLink.getID());
            docAPI.duplicate(recAPI, objDocParams);
		}
	}

	/* mka */
	private void copyObjectAction(String objectDKEY, String nodeDKEYTo, String typePasteAction, boolean isAttahcment) throws DMSException {
		String userCode, DBName, numberOldName, lastInName, fileExtension, fileName, fileNameInNode,
				fileExtensionInNode, currentChange = null, theFinalFileFname = StringUtils.EMPTY;
		long currentCount = 0, copyLocalC = 0, listAO = 0;

		HdsTrVw hdsTreeView = null;
		DmsDocumentManagerExt docMngr = null;
		ESDocAPI[] attachments;
		prfProfileAPI profileApi = null;
		TableDesc at_table = null;
		TableDesc ct_table = null;
		ESDocAPI attachment = null;
		

		try {
			DMSFolderObjects dmsFolderObjects = new DMSFolderObjects(DMSService.DBName);
			NodePropertiesDBObject nodePropNode = dmsFolderObjects.getNodeProperties(nodeDKEYTo);

			if (!NodePropertiesDBObject.FOLDER_TYPE.DOCUMENT.equals(nodePropNode.getISADOCUMENT())) {
				throw new DMSException(DMS_ERROR.DIFFERENTTYPEFOLDERS);
			}
			userCode = CurrentESSession.getUserCode();
			docMngr = new DmsDocumentManagerExt();
			DBName = DMSService.DBName;
			hdsTreeView = new HdsTrVw(userCode, DBName);
			String profileCode = StringUtils.EMPTY;
			DMSObject object = new DMSDocumentManager().getObjectFromHds(objectDKEY, profileCode);
			HdsDataListDbObject hdsObject = new HdsDataListDbObject(objectDKEY);
			if (null == object || !object.exists())
				throw new DMSException(DMS_ERROR.COPY_ERROR,
						" Error in Copy :: hdsDataLst-ContenType-Attachment Database records Problem");

			attachments = object.getAttachedFiles();
			if (attachments.length != 1)
				throw new DMSException(DMS_ERROR.COPY_ERROR, " Error in Copy :: NO-Attcmehment or >1  attachments");
			profileCode = hdsObject.getObjTablename();
			profileApi = new prfProfileAPI(DBName, profileCode);

			attachment = attachments[0];

			DmsContentTypeObject contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
					.get(profileCode);
			ct_table = DmsStaticData.getInstance().getDmsTablesMap().get(contentType.getTableId());
			switch (typePasteAction) {
			case "0": // New Version
			{

				fileName = FilenameUtils.getBaseName(attachment.getDocName());
				fileExtension = FilenameUtils.getExtension(attachment.getDocName());
				listAO = 0;
				for (String docName : getAllObjectInNode(nodeDKEYTo, fileName)) {
					if (attachment.getDocName().equals(docName)) {
						listAO++;
					}
				}
				if (listAO == 0) {
					for (int i = 0; i < attachments.length; i++) {
						for (ESDocRevision revision : attachments[i].getRevisions())
						{
							docMngr.addSingleDocument(Long.valueOf(nodeDKEYTo), contentType, revision.getFile(), attachment.getDocName(), 
									"Paste Action For Copy File", object,false, null);
						}

					}
				} else
				{
					
					docMngr.addSingleDocument(Long.valueOf(nodeDKEYTo), contentType, attachment.getFile(), attachment.getDocName(), 
							"Paste Action For Copy File", object,false, null);					
				}


			}

				break;
			case "1": // Keep Both Versions
			{
				fileName = FilenameUtils.getBaseName(attachment.getDocName());
				fileExtension = FilenameUtils.getExtension(attachment.getDocName());
				/*
				 * if ( getAllObjectInNode(nodeIdTo,fileName)==null) {
				 * 
				 * }
				 */
				for (String docName : getAllObjectInNode(nodeDKEYTo, fileName)) {
					fileNameInNode = FilenameUtils.getBaseName(docName);
					fileExtensionInNode = FilenameUtils.getExtension(docName);
					if (fileExtensionInNode.equals(fileExtension)) {

						// String
						// nameObject=StringUtils.substringAfterLast(fileName,
						// "*") ;
						lastInName = StringUtils.substringAfterLast(fileNameInNode, fileName);

						if (DmsNameTester.testNameObject(lastInName)) {
							numberOldName = StringUtils.substringAfterLast(lastInName, "_");
							currentCount = Long.valueOf(numberOldName);
							if (currentCount > copyLocalC)
								copyLocalC = currentCount;
							copyLocalC++;
							listAO++;
						}
						if (lastInName.isEmpty()) {
							copyLocalC++;
						}
					}

				}

				if (copyLocalC != 0)
					theFinalFileFname = fileName + "_" + copyLocalC + "." + fileExtension;
				else
					theFinalFileFname = attachment.getDocName();

				for (int i = 0; i < attachments.length; i++) {

					for (int j = 0; j < attachments[i].getRevisions().size(); j++) {

						ESDocRevision revision = attachments[i].getRevisions().get(j);
						if (j != 0) {
							ESDocRevision prevRevision = attachment.getRevisions().get(j - 1);
							if ((Long.valueOf(revision.getVersion().getVersionMAJ())
									- Long.valueOf(prevRevision.getVersion().getVersionMAJ())) == 0)
								currentChange = ESDocParams.REVISION_TYPE_MIN;
							else
								currentChange = ESDocParams.REVISION_TYPE_MAJ;
						}

						docMngr.addSingleDocument(Long.valueOf(nodeDKEYTo), contentType, revision.getFile(), theFinalFileFname, 
								"Paste Action For Copy File", object,false, null);						
					}

				}
				/*
				 * if (listAO == 0) { for (int i = 0; i < attachmentObj.size();
				 * i++) { for (ESDocRevision revision :
				 * attachment.getRevisions())
				 * docMngr.createObjectWithAttachment(DBName , nodeIdTo ,
				 * profileApi , revision.getFile() , attachment.getDocName() ,
				 * ct_table , at_table , "Paste Action For Copy File" , true); }
				 * } else { listAO++; for (int i = 0; i < attachmentObj.size();
				 * i++) {
				 * 
				 * 
				 * if ( DmsNameTester.testNameObject(nameObject)) {
				 * docMngr.createObjectWithAttachment(DBName , nodeIdTo ,
				 * profileApi , attachment.getFile() , fileName +
				 * listAO+"."+fileExtension , ct_table , at_table ,
				 * "Paste Action For Copy File" , true);
				 * 
				 * } for (ESDocRevision revision : attachment.getRevisions())
				 * docMngr.createObjectWithAttachment(DBName , nodeIdTo ,
				 * profileApi , revision.getFile() ,
				 * fileName+"_Copy_"+listAO+"."+fileExtension , ct_table ,
				 * at_table , "Paste Action For Copy File" , true); } }
				 */

			}

				break;
			case "2":// Do Nothing
			{

				listAO = 0;
				fileName = FilenameUtils.getBaseName(attachment.getDocName());
				fileExtension = FilenameUtils.getExtension(attachment.getDocName());
				for (String docName : getAllObjectInNode(nodeDKEYTo, fileName)) {
					if (attachment.getDocName().equals(docName)) {
						listAO++;
					}
				}
				if (listAO == 0) {
					for (int i = 0; i < attachments.length; i++) {
						for (ESDocRevision revision : attachments[i].getRevisions())
							docMngr.addSingleDocument(Long.valueOf(nodeDKEYTo), contentType, revision.getFile(), attachment.getDocName(), 
									"Paste Action For Copy File", object,false, null);						
					}
				}

			}

				break;

			}

		} catch (DMSException dmsexp) {
			throw dmsexp;
		} catch (Exception e) {
			throw new DMSException(DMS_ERROR.PARSE_DATA_ERROR, e);
		} finally {
			if (hdsTreeView != null)
				hdsTreeView.close();

		}
	}

	/* mka */
	private void cutObjectAction(String objectDKEY, String nodeDKEYTo, String nodeDKEYFrom, String typePasteAction, boolean isAttachment)
			throws DMSException {
		String userCode, DBName, numberOldName, lastInName, fileExtension, fileName, fileNameInNode,
				fileExtensionInNode, objDKEY, recordDKEY;
		long currentCount = 0, copyLocalC = 0, listAO = 0, objectId, nodeIdTo, nodeIdFrom;

		HdsTrVw hdsTreeView = null;
		String profileCode = StringUtils.EMPTY;

		DmsDocumentManagerExt docMngr = null;
		ESDocAPI[] attachments;
		prfProfileAPI profileApi = null;
		TableDesc at_table = null;
		/* TableDesc ct_table = null; */
		ESDocAPI attachment = null;
		DMSObject object = null;

		DBObject hdsDataListObject;
		try {
			userCode = CurrentESSession.getUserCode();
			docMngr = new DmsDocumentManagerExt();
			DBName = DMSService.DBName;
			hdsTreeView = new HdsTrVw(userCode, DBName);

			objectId = Long.parseLong(objectDKEY);
			nodeIdTo = Long.parseLong(nodeDKEYTo);
			nodeIdFrom = Long.valueOf(nodeDKEYFrom);

			// Query To Get ...

			object = new DMSDocumentManager().getObjectFromHds(objectDKEY, profileCode);
			
			

			if (object== null || !object.exists())
				throw new DMSException(DMS_ERROR.COPY_ERROR,
						" Error in Copy :: hdsDataLst-ContenType-Attachment Database records Problem");
			attachments = object.getAttachedFiles();
			if (attachments.length != 1)
				throw new DMSException(DMS_ERROR.COPY_ERROR, " Error in Copy :: NO-Attcmehment or >1  attachments");

			profileApi = new prfProfileAPI(DBName, clsStaticData.getParamString(ParameterNames.DEFAULT_PROFILE));

			attachment = attachments[0];


			switch (typePasteAction) {
			case "0": // New Version
			{
				fileName = FilenameUtils.getBaseName(attachment.getDocName());
				fileExtension = FilenameUtils.getExtension(attachment.getDocName());
				listAO = 0;

				for (String docName : getAllObjectInNode(nodeDKEYTo, fileName)) {
					if (attachment.getDocName().equals(docName)) {
						listAO++;
					}
				}
				if (listAO == 0) {

					/*
					 * long objectId = Long.valueOf("104"); long nodeIdTo =
					 * Long.valueOf("38"); long nodeIdFrom= Long.valueOf("45");
					 */

					hdsTreeView.moveObject(nodeIdFrom, nodeIdTo, objectId, -1);
				}

				else {
					HdsDataListDbObject hdsObj = new HdsDataListDbObject(String.valueOf(objectId));
					DmsContentTypeObject contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
							.get(hdsObj.getObjTablename());
					
					// ct_table =
					// DmsStaticData.getInstance().getDmsTablesMap().get(contentType.getTableId());
					docMngr.addSingleDocument(Long.valueOf(nodeDKEYTo), contentType, attachment.getFile(), attachment.getDocName(), 
							"Paste Action For Copy File", object,false, null);
				}
			}

				break;
			case "1": // Keep Both Versions
			{
				fileName = FilenameUtils.getBaseName(attachment.getDocName());
				fileExtension = FilenameUtils.getExtension(attachment.getDocName());
				/*
				 * if ( getAllObjectInNode(nodeIdTo,fileName)==null) {
				 * 
				 * }
				 */
				for (String docName :  getAllObjectInNode(nodeDKEYTo, fileName)) {
					fileNameInNode = FilenameUtils.getBaseName(docName);
					fileExtensionInNode = FilenameUtils.getExtension(docName);
					if (fileExtensionInNode.equals(fileExtension)) {

						// String
						// nameObject=StringUtils.substringAfterLast(fileName,
						// "*") ;
						lastInName = StringUtils.substringAfterLast(fileNameInNode, fileName);

						if (DmsNameTester.testNameObject(lastInName)) {
							numberOldName = StringUtils.substringAfterLast(lastInName, "_");
							currentCount = Long.valueOf(numberOldName);
							if (currentCount > copyLocalC)
								copyLocalC = currentCount;
							copyLocalC++;
							listAO++;
						}
						if (lastInName.isEmpty()) {
							copyLocalC++;
						}
					}

				}
				String theFinalFileFname = StringUtils.EMPTY;

				if (copyLocalC != 0) {
					theFinalFileFname = fileName + "_" + copyLocalC + "." + fileExtension;

					hdsDataListObject = new DBObject(DBName, hdsTools.T_HDSDATALST.TableName, objectDKEY, false,null);
					objDKEY = (String) hdsDataListObject.getAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY);
					hdsDataListObject.setAttribute(hdsTools.T_HDSDATALST.NAME, theFinalFileFname);
					hdsDataListObject.save();

				}

				hdsTreeView.moveObject(nodeIdFrom, nodeIdTo, objectId, -1);

				// theFinalFileFname = originName;

			}

				break;
			case "2":// Do Nothing
			{

				listAO = 0;
				fileName = FilenameUtils.getBaseName(attachment.getDocName());
				fileExtension = FilenameUtils.getExtension(attachment.getDocName());
				for (String docName : getAllObjectInNode(nodeDKEYTo, fileName)) {
					if (attachment.getDocName().equals(docName)) {
						listAO++;
					}
				}
				if (listAO == 0) {
					hdsTreeView.moveObject(nodeIdFrom, nodeIdTo, objectId, -1);
				}

			}

				break;

			}

		} catch (Exception e) {
			throw new DMSException(DMS_ERROR.PARSE_DATA_ERROR, e);
		} finally {
			if (hdsTreeView != null)
				hdsTreeView.close();

		}
	}

	public int copyFolderAction(JSONArray folderList) throws Exception {
		DBUtil dbUtil = null;
		hdsNodeRightExt nodeRights = null;
		int notCopy = 0;
		try {
			openConnection(dPortabDBName);
			dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
			dbUtil.setAutoCommit(false);
			nodeRights = new hdsNodeRightExt(dbUtil, null);
			List<String> folderId = new ArrayList<String>();
			List<String> parentFolderId = new ArrayList<String>();
			JSONObject rec = new JSONObject();

			// nodeRightsArray = nodeRights.getArrayRights(arg0 ,
			// arg1)(Long.valueOf(folderParent) ,
			// CurrentESSession.getUserCode());
			for (int i = 0; i < folderList.length(); i++) {
				rec = folderList.getJSONObject(i);

				if (nodeRights.getArrayRights(rec.getString("id"), false)[hdsNodeRight.infoRightsNode._cstNumCopy]) {
					folderId.add(rec.getString("id"));
					parentFolderId.add(rec.getString("parent"));
					AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.copyfolder.toString(), rec.getString("id"), modify);
				} else {
					notCopy++;
				}
			}

			CurrentESSession.setAttribute(DmsSessionVariables.ITEMID_NAME, folderId);
			CurrentESSession.setAttribute(DmsSessionVariables.DOCUMENT_ACTION_TYPE, DmsSessionVariables.ACTION_COPY);
			CurrentESSession.setAttribute(DmsSessionVariables.FOLDER_TYPE, DmsSessionVariables.FOLDER_TYPE_VALUE);
			CurrentESSession.setAttribute(DmsSessionVariables.NODEDPARENT, parentFolderId);
			modify.commitDBUtilPool();
			return notCopy;

		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_cutDocumentAction DmsDocumentManager");
			throw new DMSException(DMS_ERROR.ERROR);
		} finally {
			closeConnection();
			if (nodeRights != null)
				nodeRights.close();
		}

	}

	/* mka */
	private void copyFolderAction(String nodeDKEY, String nodeDKEYTo, String nodeDKEYParent, String typePasteAction, boolean isAttachment)
			throws Exception {
		String userCode, DBName, nodeName, nodeIdNew;
		int nbnodechilds = 0;
		HdsTrVw hdsTreeView = null;
		NodePropertiesDBObject nodeProperties = null;
		DMSObject nodeObject;
		JSONObject folderNew;
		ArrayList<String> nodeObjects, nodeChilds;
		List<Element> nodes, allObjects;
		hdsNode newParent = null;
		DBUtil hdsDbUtil = null;
		DMSFolderObjects dmsFolderObjects;
		try {
			
			dmsFolderObjects = new DMSFolderObjects(DMSService.DBName);
			NodePropertiesDBObject nodePropNode = dmsFolderObjects.getNodeProperties(nodeDKEY);
			NodePropertiesDBObject nodePropTo = dmsFolderObjects.getNodeProperties(nodeDKEYTo);

			if (!nodePropTo.getISADOCUMENT().equals(nodePropNode.getISADOCUMENT())) {
				throw new DMSException(DMS_ERROR.DIFFERENTTYPEFOLDERS);
			}
			userCode = CurrentESSession.getUserCode();
			DBName = DMSService.DBName;
			openConnection(DBName);
			hdsDbUtil = modify.getFromDBUtilPool(DBName);
			hdsDbUtil.setAutoCommit(false);
			hdsTreeView = new HdsTrVw(userCode, DBName);
			newParent = new hdsNode(Long.valueOf(nodeDKEYTo), hdsDbUtil, hdsDbUtil, userCode);

			String idRootPath = newParent.getIDPathFromRoot();
			if (idRootPath.contains("/" + nodeDKEY + "/") || idRootPath.contains("/" + nodeDKEY)
					|| idRootPath.contains("/" + nodeDKEY + "/") || nodeDKEY == nodeDKEYTo) {
				throw new DMSException(DMS_ERROR.SUBFOLDEROFPARENT);
			}
			// Query To Get ...

			nodeObject = new DMSObject(hdsTools.T_HDSNODE.TableName, nodeDKEY, false);

			nodeName = (String) nodeObject.getAttribute(hdsTools.T_HDSNODE.NAME);

			nodeProperties = getNodeProperties(nodeDKEY);

			folderNew = new DMSFolderObjects(DBName).addFolder(nodeName, nodeDKEYTo, userCode,
					nodeProperties.getISADOCUMENT(), "inherit",nodeProperties.getISCONTENT(),nodeName);

			if (!folderNew.has("childNodeId")) {
				throw new DMSException(DMS_ERROR.FOLDERCOPY_EXIST);
			}
			nodeIdNew = folderNew.getString("childNodeId");

			nodeObjects = new ArrayList<String>();
			nodeChilds = new ArrayList<String>();

			Element eltNodes = hdsTreeView.getLevelNodePage(Long.valueOf(nodeDKEY), 0, 99999, true, true, 0);
			nodes = eltNodes.getChildren();

			allObjects = null;
			for (int i = 0; i < nodes.size(); i++) {
				if (nodes.get(i).getName().equals("Node")) {
					nodeChilds.add(nodes.get(i).getAttribute("NodeId").getValue());
					nbnodechilds++;

				} else if (nodes.get(i).getName().equals("Objects")) {

					allObjects = nodes.get(i).getChildren();
					for (int j = 0; j < allObjects.size(); j++) {
						nodeObjects.add(allObjects.get(j).getAttribute("LinkId").getValue());

					}
				}
			}

			for (int i = 0; i < nbnodechilds; i++) {

				copyFolderAction(nodeChilds.get(i), nodeIdNew, nodeDKEY, typePasteAction, isAttachment);
			}
			/*
			 * for (String nodeId : nodeChilds) {
			 * 
			 * copyFolderAction(nodeId , nodeIdNew , nodeDKEY ,
			 * typePasteAction);
			 * 
			 * 
			 * }
			 */
			for (String objectID : nodeObjects) {

				copyObjectAction(objectID, nodeIdNew, typePasteAction, isAttachment);

			}
			modify.commitDBUtilPool();

		} catch (DMSException dmsExp) {
			modify.rollBackDBUtilPool();
			throw dmsExp;
		} catch (Exception e) {
			throw new DMSException(DMS_ERROR.PARSE_DATA_ERROR, e);
		} finally {
			if (hdsTreeView != null)
				hdsTreeView.close();
			closeConnection();

		}
	}

	/* mka */
	public NodePropertiesDBObject getNodeProperties(String nodeDKEY) throws DMSException {
		String DBName;
		NodePropertiesDBObject nodePropertiesList = null;
		List<Field> vFieldsWhereNodeId;
		try {
			DBName = DMSService.DBName;
			vFieldsWhereNodeId = new ArrayList<>();
			vFieldsWhereNodeId.add(new Field(NodePropertiesDBObject.TABLE.NODEID, nodeDKEY, Types.INTEGER));

			ObjectsFactory<NodePropertiesDBObject> objectFactory = new ObjectsFactory<NodePropertiesDBObject>(
					NodePropertiesDBObject.class, DBName, NodePropertiesDBObject.TABLE.TABLE_NAME);

			nodePropertiesList = objectFactory.GetObject(vFieldsWhereNodeId,null);

			return nodePropertiesList;
		} catch (Exception e) {
			// TODO Auto-generated catch block

			e.printStackTrace();
			throw new DMSException(DMS_ERROR.COPY_ERROR, e);
		}
		// return
		// attachmentRecords.get(0).getStringAttribute("ATTACHMENT_RECORDKEY" ,
		// "");
	}

	/* mka */
	public Vector<String> getAllObjectInNode(String nodeId, String likeClause) throws DMSException {
		List<Field> vFieldsWhereNodeId;
		DBUtil dbUtil = null;
		try {
			String schema = StringUtils.EMPTY;

			vFieldsWhereNodeId = new ArrayList<>();
			DmsNodeContentTypeViewObject contentTypeViewObject = new DmsContentTypeManager()
					.getNodeContenTypeRecordSelected(nodeId, null, DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT);
			
			if(contentTypeViewObject == null)
			{
				throw new IllegalArgumentException();
			}
			vFieldsWhereNodeId.add(new Field(hdsTools.T_HDSDATALST.NODE_ID, nodeId, Types.NVARCHAR));
			vFieldsWhereNodeId.add(new Field(hdsTools.T_HDSDATALST.OBJ_TABLENAME, contentTypeViewObject.getHdsprofile(), Types.NVARCHAR));
			
			TableDesc tableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(contentTypeViewObject.getTableId());
			try
			{
				dbUtil = new DBUtil(tableDesc.getDocsDBName());
				if(dbUtil.getJDBCDriverInfo().isOracle())
				{
					schema = dbUtil.getDBShema();
				}
				else{
					schema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dmsSchema", "")+".";
				}
			}
			catch(Exception ex)
			{
				throw ex;
			}
			finally {
				dbUtil.close();
			}
			String filteredSql = DmsQueries.OPENING_BRACKET
					+ ESASQL.getFilteredSQLQuery(params, tableDesc.getDBName(), tableDesc.getTableName(),
							String.format("SELECT * FROM %s ", tableDesc.getDBTable(), tableDesc.getDBTable()),
							new prfProfileAPI(tableDesc.getDBName(), contentTypeViewObject.getHdsprofile()), "hds")
					+ DmsQueries.CLOSING_BRACKET + tableDesc.getTableName();
			
			StringBuffer queryBuffer = new StringBuffer();

			queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,
					CSDOCS.TABLENAME, CSDOCS.DOCNAME));

			queryBuffer.append(DmsQueries.FROM_EXPRESSION);
			queryBuffer.append(filteredSql);

			queryBuffer.append(DmsQueries.INNER_JOIN);
			queryBuffer.append(hdsTools.T_HDSDATALST.TableName);
			queryBuffer.append(DmsQueries.ON_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,
					hdsTools.T_HDSDATALST.TableName, hdsTools.T_HDSDATALST.OBJ_TABLENAME));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append("'"+contentTypeViewObject.getHdsprofile()+"'");
			queryBuffer.append(DmsQueries.AND_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSDATALST.TableName,
					hdsTools.T_HDSDATALST.OBJ_DKEY));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,
					tableDesc.getTableName(), tableDesc.getUKField()));

			queryBuffer.append(DmsQueries.INNER_JOIN);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,
					schema, CSDOCS.TABLENAME));			
			
			queryBuffer.append(DmsQueries.ON_EXPRESSION);
			
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,
					CSDOCS.TABLENAME, CSDOCS.TABLE_NAME));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append("'"+tableDesc.getDBTable()+"'");
			queryBuffer.append(DmsQueries.AND_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,
					CSDOCS.TABLENAME, CSDOCS.RECORDKEY));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,
					tableDesc.getTableName(), tableDesc.getUKField()));
			queryBuffer.append(DmsQueries.AND_EXPRESSION);
			queryBuffer.append("LOWER("+MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,
					CSDOCS.TABLENAME, CSDOCS.CURRENT_VERSION)+")");
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append("'true'");			
			
			queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSDATALST.TableName,
					hdsTools.T_HDSDATALST.NODE_ID));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
			queryBuffer.append(nodeId);	

			queryBuffer.append(DmsQueries.AND_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,
					CSDOCS.TABLENAME, CSDOCS.DOCNAME));

			queryBuffer.append(DmsQueries.LIKE);
			queryBuffer.append("'" + likeClause + "%'");

			Vector<String> docNamesVector = SqlTool.selectFirstColumnToVector("DMS", queryBuffer.toString());

			if(docNamesVector == null)
				docNamesVector = new Vector<String>();
			return docNamesVector;
		} catch (Exception e) {

			clsStaticData.tra.error(e.getMessage(),e);
			throw new DMSException(DMS_ERROR.ERROR, e);
		}
	}

	/*
	 * New Functions to change DMS Behavior
	 */

	public boolean addNodeDefaultContentType(String nodeId, String allowMultiContentType, String defaultCabCttId,
			String isRecord) throws Exception {
		boolean retVal = false;
		DmsNodeContentTypeDbObject nodeContentType = null;

		String contentTypeDkey;
		DMSObject contentTypeObject = null;
		// String NODEDEFAULTCONTENTTYPEID
		// =clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME
		// ,ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1");

		String NODEDEFAULTCONTENTTYPEID;

		if (defaultCabCttId == null)
			NODEDEFAULTCONTENTTYPEID = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME,
					ParameterNames.NODE_DEFAULT_CONTENT_TYPE, "1");
		else
			NODEDEFAULTCONTENTTYPEID = defaultCabCttId;

		if (isRecord.equals("0")) {
			DmsContentTypeManager dmMngr = new DmsContentTypeManager();
			ObjectList<DmsContentTypeObject> allContentTypes = dmMngr.getAllRecordContentTypes();

			if (allContentTypes.size() >= 0) {
				NODEDEFAULTCONTENTTYPEID = allContentTypes.get(0).getID();
			}
		}

		String NODEDEFAULT_FOLDER_CONTENTTYPEID = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME,
				ParameterNames.NODE_DEFAULT_FOLDER_CONTENT_TYPE, "1");

		try {
			contentTypeDkey = String.valueOf(NODEDEFAULTCONTENTTYPEID);
			nodeContentType = new DmsNodeContentTypeDbObject();
			nodeContentType.setCONTENTTYPE_ID(contentTypeDkey);
			nodeContentType.setNODEID(nodeId);

			contentTypeObject = new DMSObject(DmsContentTypeObject.TABLE.TABLE_NAME, contentTypeDkey);
			nodeContentType
					.setDESCRITION((String) contentTypeObject.getAttribute(DmsContentTypeObject.TABLE.DESCRIPTION));

			nodeContentType.setCT_ORDER("1");
			nodeContentType.setVISIBLE("1");
			nodeContentType.save();

			contentTypeDkey = String.valueOf(NODEDEFAULT_FOLDER_CONTENTTYPEID);
			nodeContentType = new DmsNodeContentTypeDbObject();
			nodeContentType.setCONTENTTYPE_ID(contentTypeDkey);
			nodeContentType.setNODEID(nodeId);

			contentTypeObject = new DMSObject(DmsContentTypeObject.TABLE.TABLE_NAME, contentTypeDkey);
			nodeContentType
					.setDESCRITION((String) contentTypeObject.getAttribute(DmsContentTypeObject.TABLE.DESCRIPTION));

			nodeContentType.setCT_ORDER("2");
			nodeContentType.setVISIBLE("1");
			nodeContentType.save();

			retVal = true;
		} catch (Exception e) {
			throw new DMSException(DMS_ERROR.SET_CONTENT_TYPE_ERROR, e);

		}

		return retVal;
	}

	public boolean addNodeNewContentTypes(String nodeId, List<NodeContentType> copiedContentTypes) throws Exception {
		boolean retVal = false;
		Hashtable<String, Object> ht = new Hashtable<String, Object>();
		int insertSuccess = 0;

		try {
			for (NodeContentType nodeContentType : copiedContentTypes) {
				Record rec = new Record(dPortabDBName, DMSNODE_CTTYPE);

				ht.put("NODEID", nodeId);
				ht.put("CONTENTTYPEID", nodeContentType.getId());
				ht.put("CONTENTTYPEORDER", nodeContentType.getOrder());

				rec.addRecord(ht, new UpdateLinksAndFT());
				insertSuccess = rec.execute(new UpdateLinksAndFT());

				if (insertSuccess != 0) {
					retVal = true;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}

		return retVal;
	}

	public int cutFolderAction(JSONArray folderList) throws Exception {
		DBUtil dbUtil = null;
		hdsNodeRightExt nodeRights = null;

		int notCut = 0;
		try {
			openConnection(DMSService.DBName);
			dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
			dbUtil.setAutoCommit(false);
			nodeRights = new hdsNodeRightExt(dbUtil, null);
			List<String> folderId = new ArrayList<String>();
			List<String> parentFolderId = new ArrayList<String>();
			JSONObject rec = new JSONObject();

			// nodeRightsArray = nodeRights.getRights(Long.valueOf(folderParent)
			// , CurrentESSession.getUserCode());

			for (int i = 0; i < folderList.length(); i++) {
				rec = folderList.getJSONObject(i);

				if (nodeRights.getArrayRights(rec.getString("id"), false)[hdsNodeRight.infoRightsNode._cstNumMove]) {
					folderId.add(rec.getString("id"));
					parentFolderId.add(rec.getString("parent"));
					AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.cutfolder.toString(), rec.getString("id"), modify);
				} else {
					notCut++;
				}
			}

			if (notCut < folderList.length()) {
				CurrentESSession.setAttribute(DmsSessionVariables.ITEMID_NAME, folderId);
				CurrentESSession.setAttribute(DmsSessionVariables.DOCUMENT_ACTION_TYPE, DmsSessionVariables.ACTION_CUT);
				CurrentESSession.setAttribute(DmsSessionVariables.FOLDER_TYPE, DmsSessionVariables.FOLDER_TYPE_VALUE);
				CurrentESSession.setAttribute(DmsSessionVariables.NODEDPARENT, parentFolderId);

			}
			modify.commitDBUtilPool();
			return notCut;

		} catch (Exception e) {
			modify.rollBackDBUtilPool();
			clsStaticData.tra.error("TRANSLATED :ERROR IN cmd_cutDocumentAction DmsDocumentManager");
			throw new DMSException(DMS_ERROR.ERROR);
		} finally {
			DBUtil.close(dbUtil);
			if (nodeRights != null)
				nodeRights.close();
			closeConnection();
		}

	}

	public static void AlertOnFolder(String nodeId, String alertOn, String alertWhen, String dayOfWeek,
			String hourOfDay, String frequency, String name) throws Exception {
		AlertMeDbObject alertObject = new AlertMeDbObject(null);
		alertObject.setNodeId(nodeId);
		alertObject.setAlertOn(alertOn);
		alertObject.setAlertWhen(alertWhen);
		alertObject.setName(name);
		alertObject.setFrequency(frequency);
		alertObject.setDailyHour(hourOfDay);
		alertObject.setWeekDay(dayOfWeek);
		alertObject.setCreateDate(String.valueOf(new Date().getTime()));
		alertObject.setUserCode(CurrentESSession.getUserCode());

		alertObject.save();
		FolderModificationDbObject.createModification(FolderModificationDbObject.AlertOn.Add, nodeId, nodeId,
				HdsNodeObject.TABLE.TABLE_NAME);

	}
	
	/*
	 * This function returns if the maximum number of Nodes Created is exceeded
	 * IF YES return true IF NO return false
	 * 
	 * 
	 * NOTE : The query should be changed later on to work on SQL SERVER as well
	 * !
	 */
	public JSONObject isMaxNumberOfFoldersExceeded(Long ParentId) {
		JSONObject retVal = new JSONObject();
		String dmsStartingNode = StringUtils.EMPTY;
		String maxNumberOfNode = StringUtils.EMPTY;
		HdsTrVw hdsTrVw = null;

		try {
			maxNumberOfNode = clsStaticData.getParamString(ParameterNames.MAX_FOLDER_NUMBER);
			dmsStartingNode = clsStaticData.getParamString(ParameterNames.DMS_ROOT_FOLDER);

			if (maxNumberOfNode != null && StringUtils.isNotEmpty(maxNumberOfNode) && dmsStartingNode != null
					&& StringUtils.isNotEmpty(dmsStartingNode)) {
				/*
				 * String nodesCount =
				 * SqlTool.selectOneString(DMSService.DBName,
				 * "SELECT COUNT(1) FROM HDSNODE START WITH DKEY = "
				 * +dmsStartingNode+" " +
				 * "CONNECT BY PRIOR   DKEY = FATHER_ID ");
				 */

				hdsTrVw = new HdsTrVw(CurrentESSession.getUserCode(), DMSService.DBName);

				if (Integer.valueOf(hdsTrVw.getChildren(ParentId).size()) >= Integer.valueOf(maxNumberOfNode)) {
					retVal.put("d", "true");
				} else {
					retVal.put("d", "false");
				}
			}
			// If parameters not set no restriction is applied
			else {
				retVal.put("d", "false");
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			hdsTrVw.close();
		}

		return retVal;
	}
	

	/*
	 * This function returns if the maximum number of Nodes Created is exceeded
	 * IF YES return true IF NO return false
	 * 
	 * 
	 * NOTE : The query should be changed later on to work on SQL SERVER as well
	 * !
	 */
	public boolean isMaxNumberFoldersExceeded(Long ParentId) {
		boolean retVal = false;
		String dmsStartingNode = StringUtils.EMPTY;
		String maxNumberOfNode = StringUtils.EMPTY;
		HdsTrVw hdsTrVw = null;

		try {
			maxNumberOfNode = clsStaticData.getParamString(ParameterNames.MAX_FOLDER_NUMBER);
			dmsStartingNode = clsStaticData.getParamString(ParameterNames.DMS_ROOT_FOLDER);

			if (maxNumberOfNode != null && StringUtils.isNotEmpty(maxNumberOfNode) && dmsStartingNode != null
					&& StringUtils.isNotEmpty(dmsStartingNode)) {
				/*
				 * String nodesCount =
				 * SqlTool.selectOneString(DMSService.DBName,
				 * "SELECT COUNT(1) FROM HDSNODE START WITH DKEY = "
				 * +dmsStartingNode+" " +
				 * "CONNECT BY PRIOR   DKEY = FATHER_ID ");
				 */

				hdsTrVw = new HdsTrVw(CurrentESSession.getUserCode(), DMSService.DBName);

				if (Integer.valueOf(hdsTrVw.getChildren(ParentId).size()) >= Integer.valueOf(maxNumberOfNode)) {
					retVal = true;
				} else {
					retVal = false;
				}
			}
			// If parameters not set no restriction is applied
			else {
				retVal = false;
			}
		} catch (Exception e) {
			retVal = true;
			e.printStackTrace();
			
		} finally {
			hdsTrVw.close();
		}

		return retVal;
	}

	
	
	public JSONObject getNodeProps(String nodeId) throws Exception {
		JSONObject nodeProps = null;
		JSONObject retVal = null;
		hdsNode node = null;
		try {
			openConnection(dPortabDBName);
			nodeProps = new DMSCabinetProp().getNodeProperties(nodeId, false);
			DBUtil dbutilHds = modify.getFromDBUtilPool(dPortabDBName);
			dbutilHds.setAutoCommit(false);
			retVal = new JSONObject();
			retVal.put("type", nodeProps.getString(NodePropertiesDBObject.TABLE.NODETYPE));
			node = new hdsNode(Long.valueOf(nodeId), dbutilHds, dbutilHds, CurrentESSession.getUserCode());
			retVal.put("name", node.get().getAttr().Name());

		} catch (Exception e) {
			clsStaticData.tra.error(e.getStackTrace().toString());
		} finally {
			closeConnection();
			hdsNode.closeNodeCnx(node);
		}

		return retVal;
	}

	public static JSONArray getFolderPath(String folderId) {
		DBUtil dbUtil = null;
		hdsNode node = null;
		JSONArray retValPathNames = new JSONArray();
		JSONObject folder = new JSONObject();
		try {
			dbUtil = new DBUtil(DMSService.DBName);

			node = new hdsNode(Long.valueOf(folderId), dbUtil, dbUtil, CurrentESSession.getUserCode());

			nodeSystAttr nodeAttr = node.get().getAttr();
			if("AR".equalsIgnoreCase(CurrentESSession.getPreferedUserLanguage()))
				folder.put("Name", SqlTool.selectOneString("DMS", "SELECT NAME_AR FROM HDSNODE WHERE DKEY = " + nodeAttr.NodeID()));
			else
				folder.put("Name", nodeAttr.Name());
			folder.put("Id", nodeAttr.NodeID());
			folder.put("parentId", nodeAttr.FatherID());
			String path = node.getIDPathFromRoot();
			String[] paths = null;
			JSONObject pathJSON = null;
			if (path != null && !StringUtils.isEmpty(path))
				paths = path.split("/");

			if (paths != null)
				for (int i = 0; i < paths.length; i++) {

					node = new hdsNode(Long.valueOf(paths[i]), dbUtil, dbUtil, CurrentESSession.getUserCode());
					pathJSON = new JSONObject();
					nodeAttr = node.get().getAttr();
					if (i == 0) {
						pathJSON.put("Name", clsStaticData.transKeyWord(nodeAttr.Name(), CurrentESSession.getPreferedUserLanguage()));
					} else {
						if("AR".equalsIgnoreCase(CurrentESSession.getPreferedUserLanguage()))
							pathJSON.put("Name", SqlTool.selectOneString("DMS", "SELECT NAME_AR FROM HDSNODE WHERE DKEY = " + nodeAttr.NodeID()));
						else
							pathJSON.put("Name", nodeAttr.Name());
					}
					pathJSON.put("Id", nodeAttr.NodeID());
					pathJSON.put("parentId", nodeAttr.FatherID());
					retValPathNames.put(pathJSON);
					node.close();
					hdsNode.closeNodeCnx(node);
				}
			retValPathNames.put(folder);

		} catch (Exception e) {
			clsStaticData.tra.error(e.getStackTrace().toString());
		} finally {
			DBUtil.close(dbUtil);
		}

		return retValPathNames;
	}

	public File dowloadFolderAsZip(String folderId) {
		DBUtil dbUtil = null;
		HdsTrVw tree = null;
		hdsNode node = null;
		String userCode = CurrentESSession.getUserCode();
		File zipfile = null;
		try {
			zipfile = TempFile.createTempFile("tmp", "zip", new File(""));
			dbUtil = new DBUtil(DMSService.DBName);
			tree = new HdsTrVw(userCode, DMSService.DBName);
			node = new hdsNode(Long.valueOf(folderId), dbUtil, dbUtil, userCode);

			ZipOutputStream out = new ZipOutputStream(new FileOutputStream(zipfile));
			out = putIntoZip(out, folderId, tree, dbUtil, node.get().getAttr().Name());
			out.closeEntry();
			out.close();
			return zipfile;

		} catch (Exception e) {
			clsStaticData.tra.error(e.getStackTrace().toString());
		} finally {
			hdsNode.closeNodeCnx(node);
			DBUtil.close(dbUtil);
			if (tree != null)
				tree.close();
		}
		return null;

	}

	private ZipOutputStream putIntoZip(ZipOutputStream out, String folderId, HdsTrVw tree, DBUtil dbUtil, String name) {
		Vector<String> children = tree.getChildren(Long.valueOf(folderId));
		List<File> files;

		hdsNode node = null;
		try {
			files = getNodeFiles(folderId, dbUtil);
			hdsNode.closeNodeCnx(node);

			for (File file : files) {
				byte[] buf = new byte[1024];

				FileInputStream in = new FileInputStream(File.separator + file.getCanonicalFile());
				out.putNextEntry(new ZipEntry(name + File.separator + file.getName()));
				int len;
				while ((len = in.read(buf)) > 0) {
					out.write(buf, 0, len);
				}

				in.close();

			}

			if (children.size() <= 0)
				return out;

			for (String child : children) {
				node = new hdsNode(Long.valueOf(child), dbUtil, dbUtil, userCode);
				out = putIntoZip(out, child, tree, dbUtil, name + File.separator + node.get().getAttr().Name());
			}

		} catch (Exception e) {
			clsStaticData.tra.error(e.getStackTrace().toString());
		} finally {
			hdsNode.closeNodeCnx(node);
		}

		return out;

	}

	private List<File> getNodeFiles(String child, DBUtil dbUtil) throws Exception {
		List<File> files = new ArrayList<File>();
		File oldFile = null;
		String itmeId = null;
		File newFile = null;
		String profileCode = null;

		// ArrayList<String> nodeObjects = new ArrayList<String>();
		ESDocAPI[] esDocs = null;

		HdsTrVwExt hdsTrVw = null;
		try {
			hdsTrVw = new HdsTrVwExt(CurrentESSession.getUserCode(), DMSService.DBName);
			Element eltNodes = hdsTrVw.getLevelNodePage(Long.valueOf(child), 0, -1, false, true, 0);
			List<Element> nodes = eltNodes.getChildren();
			DMSObject dmsObject = null;
			for (Element node : nodes) {
				List<Element> allObjects = node.getChildren();
				for (Element object : allObjects) {
					itmeId = object.getAttribute("LinkId").getValue();
					dmsObject = new DMSDocumentManager().getObjectFromHds(itmeId, profileCode);
					esDocs = dmsObject.getAttachedFiles();

					for (ESDocAPI esDoc : esDocs) {

						oldFile = esDoc.getLatestRevision().getFile();

						newFile = new File("tempForDownload\\" + esDoc.getDocName());
						FileUtils.copyFile(oldFile, newFile);
						files.add(newFile);
					}
				}
			}

		} catch (Exception e) {
			throw new DMSException(DMS_ERROR.QUERY_BUILD_ERROR, e);
		} finally {
			if (hdsTrVw != null)
				hdsTrVw.close();
		}
		return files;

	}

	public List<Long> getRecursiveFolderList(Long folderId, HdsTrVw hdsTreeView, DMSModifyFcts modify) throws IOException {
		ArrayList<Long> folderList = new ArrayList<Long>();
		if (folderList.isEmpty()) {
			folderList.add(folderId);
		}

		Element rootElement = hdsTreeView.getLevelNodePage(Long.valueOf(folderId), 0, -1, true, false, 0, modify);
		for (Object child : rootElement.getChildren()) {
			Element childElement = (Element) child;
			folderList.addAll(getRecursiveFolderList(new Long(childElement.getAttributeValue("Id")), hdsTreeView, modify));

		}
		return folderList;
	}
	
	public List<Long> getObjectList(Long folderId, HdsTrVw hdsTreeView) throws IOException {
		ArrayList<Long> objectList = new ArrayList<Long>();
		Element rootElement = hdsTreeView.getLevelNodePage(Long.valueOf(folderId), 0, -1, false, true, 0);
		if(null != rootElement.getChild("Objects") )
		for (Object child : rootElement.getChild("Objects").getChildren()) {
			Element childElement = (Element) child;
			objectList.addAll(getRecursiveFolderList(new Long(childElement.getAttributeValue("LinkId")), hdsTreeView, null));

		}
		return objectList;
	}
}
