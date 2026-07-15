package es.rest;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Vector;

import javax.activation.DataHandler;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.XML;

 import com.aspose.words.Document;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.star.lang.IllegalArgumentException;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESACommons;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.token.es.ESToken;
import es.cls.core.tools.Base64String;
import es.cls.core.tools.ESException;
import es.cls.core.tools.HexString;
import es.cls.core.tools.SqlTool;
import es.cls.dms.baseclass.DMSDocumentManager;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.baseclass.DmsLinkManager;
import es.cls.dms.baseclass.DmsRecordManager;
import es.cls.dms.baseclass.DmsRecycleBinActionManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.datatable.DmsGetDataManager;
import es.cls.dms.datatable.DmsRecordQueryBuilder;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.mappings.DataTablesParam;
import es.cls.dms.doc.ESDocRecordExt;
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
import es.rest.request.Attachment;
import es.rest.request.Attributes;
import es.rest.request.RecordAndAttachObj;
import es.ws.dms.WSESDms;

public class WsUtils {
	
	
	static  String insertToWSLogsReq(String functionName ,String userCode,String request,String nodeId,String prfileuri,String id1)   {
		DBUtil db = null;
		return "";
 
//		String id = "";
//		try {
//			
//			if (StringUtils.isEmpty(id1)) {
//				UUID uuid = UUID.randomUUID();
//				
//				
//				id =  uuid.toString() ;
//			}else {
//				id = id1;
//			}
//
//			db = new DBUtil("DMS");
//			nodeId = StringUtils.isBlank(nodeId)?"0":nodeId;
// 			 db.execInsert(String.format("INSERT INTO WS_INCOMING_REQUESTS_LOGS (UUID,FUNCTION_NAME,USERCODE,REQUEST,REQUEST_DATE,NODE_ID,PROFILEURI) values ('%s','%s','%s','%s',sysdate,'%s','%s')", id,functionName,userCode,request,nodeId,prfileuri));
//			db.commit();
//			
//		} catch (Exception e) {
//			e.printStackTrace();
//			System.out.println("Failed to execute insert log statement due to the following error: " + e.getMessage());
// 
//		}finally {
//			DBUtil.close(db);
//		} 
//		return id;
	}
	
	
	static  void insertToWSLogsRes(String id ,String response,String SUCCESS_STATUS,String functionName)   {
		DBUtil db = null;
		try {
			db = new DBUtil("DMS");
			System.out.println();
 			db.execInsert(String.format("update WS_INCOMING_REQUESTS_LOGS set RESPONSE = '%s',RESPONSE_DATE = sysdate, SUCCESS_STATUS = '%s' where UUID = '%s' and FUNCTION_NAME = '%s' ", response.replaceAll("'", "--") ,SUCCESS_STATUS, id,functionName));
			db.commit();
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Failed to execute insert log statement due to the following error: " + e.getMessage());
 
		}finally {
			DBUtil.close(db);
		} 
		
	}
	
	/**
	 * Validate Token
	 * 
	 * @param token
	 * @param object
	 * @return usercode
	 * @throws Exception
	 */
	public static String validateToken(String token, JSONObject object) throws Exception {
		ESToken esToken = null;
		String usercode = null;
		try {
			esToken = new ESToken(new HexString(token));
			usercode = esToken.getUsercode();

		} catch (Exception e) {
			e.printStackTrace();
			object.put("isSuccess", "false");
			object.put("errorDescription", "Invalid Token.Please generate a new token");
		}
		return usercode;
	}

	protected Element JDOMCreateRecord(String sProfileURI, String sXmlAttributes, String sNodeId, String sUserCode,String id) throws Exception {
		ESACommons esaCommons = new ESACommons();
		Element eltReturn =  esaCommons.getRoot();

		
		HashMap<String, String> hshmParams = new HashMap<String, String>();
		hshmParams.put("ProfileURI", sProfileURI);
		// hshmParams.put("TableNameURI" , sTableNameURI);
		hshmParams.put("NodeId", sNodeId);
		hshmParams.put("XmlAttributes", sXmlAttributes);
		HdsTrVwExt hdsTreeView = null;
		DMSModifyFcts modify = null;
		DBUtil dbSys = null;
		DBUtil dbData = null;
 		
		hdsNode node = null;
		
		boolean bAutoCommitData = true;
		boolean bAutoCommitSys = true;
		 id = WsUtils.insertToWSLogsReq("JDOMCreateRecord", sUserCode,sXmlAttributes,sNodeId,sProfileURI,id)	;

		
		try {

			ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
			modify = new DMSModifyFcts(arrerr);

			DmsContentTypeObject contentType = null;
			String currentUser = CurrentESSession.getUserCode();
			String dbName = StringUtils.EMPTY;
			String tableName = StringUtils.EMPTY;
			String tableNameURI = StringUtils.EMPTY;
			TableDesc tdesc = null;
			ESPRF esprf = new ESPRF(sProfileURI);
			HDSService hdsService = (HDSService) clsStaticData.getService(serviceList.STR_HDS);
			dbName = hdsService.getHdsDBName();
			dbData = modify.getFromDBUtilPool(dbName);
			 
			
			dbSys = modify.getFromDBUtilPool(DMSService.DBdPortalName);
			bAutoCommitData = dbData.getAutoCommit();
			dbData.setAutoCommit(false);
			bAutoCommitSys = dbSys.getAutoCommit();
			dbSys.setAutoCommit(false);
			
			hdsTreeView = new HdsTrVwExt(currentUser, dbName);
			String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD)) {
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());
				tableNameURI = ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), StringUtils.EMPTY);
				node = new hdsNode(new Long(sNodeId), dbSys, dbData, currentUser);
				if (node.get().getAttr().NodeID() != -1) {
					hshmParams.put("TableNameURI", tableNameURI);
					ESAMngRecords objMngRcds = new ESAMngRecords(tableNameURI, sProfileURI);
					setRcdAttributes(sXmlAttributes, hshmParams, objMngRcds);
//					ESARecord objRecord = objMngRcds.addRecord(dbData,dbSys);
					ESARecord objRecord = objMngRcds.addRecord();

				//	hdsTreeView.addObjectToNode(new Long(sNodeId), objRecord.esdbURI().toString(),
				//			objRecord.esprfURI().toString(), objRecord.code(), false,dbData,dbSys);
					
					
					hdsTreeView.addObjToNode(new Long(sNodeId), objRecord.esdbURI().toString(),
							objRecord.esprfURI().toString(), objRecord.code(), false, modify);
					
					Element eltReturnValue = new Element("newRecordURI");
					
					
					eltReturnValue.addContent(objRecord.esprfURI().toString()+ objRecord.code());

					eltReturn.addContent(eltReturnValue);
					WsUtils.insertToWSLogsRes(id, objRecord.esprfURI().toString()+ objRecord.code(), "SUCCESS","JDOMCreateRecord");

				} else {
					throw new IllegalArgumentException();
				}
			} else {
				throw new IllegalArgumentException();
			}

			
			dbData.commit();
			dbSys.commit();
			

		} catch (Exception e) {
			WsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","JDOMCreateRecord");

			e.printStackTrace();
			
			//eltReturn.addContent(esaCommons.formatRes("createObject", hshmParams, false, e, ""));
			
			if (dbData != null) {
				try {
					dbData.rollback();
				} catch (Exception e2) {
					clsStaticData.tra.error(e2.getMessage(), e2);
				 
				}
			}
			if (dbSys != null) {
				try {
					dbSys.rollback();
				} catch (Exception e2) {
					clsStaticData.tra.error(e2.getMessage(), e2);
				 
				}
			}

			throw e;
		} finally {
			hdsTreeView.close();
			if (node != null) {
				node.close();
			}
			if (modify != null) {
				try {
					modify.close();
					modify.closeDBUtilPool();
				} catch (Exception e) {
					e.printStackTrace();
					 
				//	eltReturn.addContent(esaCommons.formatRes("createObject", hshmParams, false, e, ""));
				}

			}

			if (dbData != null) {
				dbData.setAutoCommit(bAutoCommitData);
			}
			if (dbSys != null) {
				dbSys.setAutoCommit(bAutoCommitSys);
			}
			DBUtil.close(dbData);
			DBUtil.close(dbSys);
			
			// end();
		}
		return eltReturn;
	}

	protected Element JDOMInsertRecordAndAttachBase64(String sProfileURI, String sXmlAttributes, String sNodeId,
			List<Attachment> attachments, String sUserCode ,HttpServletRequest request,String id) throws Exception {
		  WsUtils.insertToWSLogsReq("JDOMInsertRecordAndAttachBase64", sUserCode,sXmlAttributes,sNodeId,sProfileURI,id)	;

		ESACommons esaCommons = new ESACommons();

		Element eltReturn =  esaCommons.getRoot();
		HashMap<String, String> hshmParams = new HashMap();

		hshmParams.put("ProfileURI", sProfileURI);
		hshmParams.put("NodeId", sNodeId);
		hshmParams.put("XmlAttributes", sXmlAttributes);
		// hshmParams.put("DocName" , sDocName);
		// hshmParams.put("Description" , sDescription);
		HdsTrVwExt hdsTreeView = null;
		DMSModifyFcts modify = null;
		DBUtil dbSys = null;
		DBUtil dbData = null;
		hdsNode node = null;
		ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
		boolean isOK = true;
		DmsContentTypeObject contentType = null;
		TmpFile tmp = null;
		
		boolean bAutoCommitData = true;
		boolean bAutoCommitSys = true;
		// try
		try {

			// beginWs(hshmParams, sUserCode, sUserPwd);
			Long lBegin = System.currentTimeMillis();
			modify = new DMSModifyFcts(arrerr);

			String currentUser = CurrentESSession.getUserCode();
			String dbName = StringUtils.EMPTY;
			String tableName = StringUtils.EMPTY;
			String tableNameURI = StringUtils.EMPTY;
			TableDesc tdesc = null;
			ESPRF esprf = new ESPRF(sProfileURI);
			HDSService hdsService = (HDSService) clsStaticData.getService(serviceList.STR_HDS);
			dbName = hdsService.getHdsDBName();
			dbData = modify.getFromDBUtilPool(dbName);
			dbSys = modify.getFromDBUtilPool(DMSService.DBdPortalName);
			
			
			bAutoCommitData = dbData.getAutoCommit();
			dbData.setAutoCommit(false);
			bAutoCommitSys = dbSys.getAutoCommit();
			dbSys.setAutoCommit(false);
			
			hdsTreeView = new HdsTrVwExt(currentUser, dbName);
			String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD)) {
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());
				tableNameURI = ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), StringUtils.EMPTY);
				node = new hdsNode(new Long(sNodeId), dbSys, dbData, currentUser);

				String documentUri = "";

				if (node.get().getAttr().NodeID() != -1) {
					hshmParams.put("TableNameURI", tableNameURI);
					ESAMngRecords objMngRcds = new ESAMngRecords(tableNameURI, sProfileURI);
					setRcdAttributes(sXmlAttributes, hshmParams, objMngRcds);

//					ESARecord objRecord = objMngRcds.addRecord(dbData,dbSys);
					ESARecord objRecord = objMngRcds.addRecord();
 
					hdsTreeView.addObjToNode(new Long(sNodeId), objRecord.esdbURI().toString(),
							objRecord.esprfURI().toString(), objRecord.code(), false, modify);

			
					
					sProfileURI = ESPRF.toURI(dbName, prfCode, objRecord.code());
					hshmParams.put("ProfileURI", sProfileURI);

					
					
					Element eltDocuments = new Element("Documents");
					for (Attachment att : attachments) {
						tmp = TmpFile.createWith(att.getsDocName());
						tmp = base64ToTmpFile(tmp, att.getsBase64Content());

						
						 int pc = 1;
						 //osaid
						 String fileExt = tmp.getFileObject().getAbsolutePath().substring(tmp.getFileObject().getAbsolutePath().lastIndexOf(".")).toLowerCase();
						
						 if (fileExt.equals(".pdf")) {
							 PDDocument pd = Loader.loadPDF(tmp.getFileObject());
 							pc = pd.getPages().getCount();
	   					
						 }
						 
						 //osaid
						 if (fileExt.equals(".doc") || fileExt.equals(".docx")) {
							 Document doc = new Document(tmp.getFileObject().getAbsolutePath());
	    					  pc = doc.getPageCount();
						 }
			    		 Hashtable<String, String> metadata = new Hashtable<String, String>();

						
						 metadata.put("NB_PAGES", new Integer(pc).toString());
						
						
						
						ESDocParams docParams = new ESDocParams(tmp.getFileObject());
						docParams.setMetadata(metadata);

						
						docParams.setDescription(att.getsDescription());
						docParams.setDocName(att.getsDocName());

						ESDocRecordExt esdocRecord = new ESDocRecordExt(objRecord.dbname(), objRecord.tablename(),
								objRecord.code(), false, dbSys, dbData);
						ESDoc esDoc = esdocRecord.attachDoc(docParams);

						//documentUri += esDoc.getLatestRevision().getURIGETDOCS() + " , ";
						
						
						
						
						dbData.commit();
						dbSys.commit();
						Element eltDocument = new Element("Document");
						Element eltURI = new Element("URI");
						Element extURI = new Element("extURI");
						String url=esDoc.getLatestRevision().getURIGETDOCS().toString();
						eltURI.setText(url);
						
						ESDocAPI docAPI = new ESDocAPI(url);
						File attachment = docAPI.getFile();
						 String ext = FilenameUtils.getExtension(attachment.getAbsolutePath()) ;
						 if(ext == null  || ext.trim().equalsIgnoreCase("")){
							 ext ="pdf";
						 }
						 ext=new String(".").concat(ext);
						
						TmpFile tmpfile = TmpFile.createNew(FilenameUtils.getBaseName(attachment.getName()), ext, true);
						FileUtils.copyFile(attachment, tmpfile.getFileObject());
						
						String ip 		= InetAddress.getLocalHost().getHostAddress();
						
						int port;
						String ctxtPath;
						ip 				= InetAddress.getLocalHost().getHostAddress();
						port 			= request.getServerPort();
						ctxtPath 		= request.getContextPath();
						String DMSAppLink = clsStaticData.getParamString("DMSAppLink");
						
						String tmpUrl 	= "http://" + ip + ":" + port + "" + ctxtPath + "/tmp/"+ tmpfile.getFileObject().getName();

						
						if (StringUtils.isNotBlank(DMSAppLink)) {
							  tmpUrl 	= DMSAppLink+ "" + ctxtPath + "/tmp/"+ tmpfile.getFileObject().getName();

						}

						extURI.setText(tmpUrl);

						eltDocument.addContent(eltURI);
						eltDocument.addContent(extURI);
						
						 
 						Element eltFile = new Element("File");
						Element eltName = new Element("Name");
						eltName.setText(esDoc.getDocName());
						Element eltDescription = new Element("Description");
						eltDescription.setText(esDoc.getDescription());

						Element eltExtension = new Element("Extension");
						eltExtension.setText(FilenameUtils.getExtension(esDoc.getDocName()));

						Element eltSize = new Element("Size");
						eltSize.setText(new Long(esDoc.getLatestRevision().getFileSize()).toString());
						eltFile.addContent(eltName);
						eltFile.addContent(eltDescription);
						eltFile.addContent(eltExtension);
						eltFile.addContent(eltSize);
						eltDocument.addContent(eltFile);
						
						eltDocuments.addContent(eltDocument);
					}

					Long lEnd = System.currentTimeMillis();
					modify.doSignJob();
					modify.commitDBUtilPool();
					modify.doJobOnCommit(lEnd - lBegin);
					// String documentUri =
					// esDoc.getLatestRevision().getURIGETDOCS().toURI(objRecord.dbname(),
					// objRecord.code());
					// hshmParams.put("Documents" , );
				//	Element eltDocument = new Element("Document");
				//	Element eltURI = new Element("URI");
				//	eltURI.setText(documentUri);
				//	eltDocument.addContent(eltURI);
					
					
					Element eltReturnVal = new Element("newRecordURI");
					eltReturnVal.addContent(sProfileURI);
					eltReturn.addContent(eltReturnVal);
					eltReturn.addContent(eltDocuments);
					//eltReturn.addContent(esaCommons.formatRes("InsertRecordAndAttachH", hshmParams, true, null, objRecord.uri()));
				//	eltReturn.addContent(eltDocument);
					
					
					WsUtils.insertToWSLogsRes(id, sProfileURI, "SUCCESS","JDOMInsertRecordAndAttachBase64");

				} else {
					WsUtils.insertToWSLogsRes(id, "IllegalArgumentException 1", "FAILED","JDOMInsertRecordAndAttachBase64");

					throw new IllegalArgumentException();

				}
			} else {
				WsUtils.insertToWSLogsRes(id, "IllegalArgumentException 2", "FAILED","JDOMInsertRecordAndAttachBase64");

				throw new IllegalArgumentException();
			}
			
			dbData.commit();
			dbSys.commit();
		}

		catch (Exception e) {
			WsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","JDOMInsertRecordAndAttachBase64");

		 
			isOK = false;
			if (modify != null) {
				try {
					modify.rollBackDBUtilPool();
				} catch (SQLException e1) {
					eltReturn.addContent(esaCommons.formatRes("InsertRecordAndAttachH", hshmParams, false, e1, ""));
					e1.printStackTrace();
				}
			}
			e.printStackTrace();
			eltReturn.addContent(esaCommons.formatRes("InsertRecordAndAttachH", hshmParams, false, e, ""));

			
			
			if (dbData != null) {
				try {
					dbData.rollback();
				} catch (Exception e2) {
					clsStaticData.tra.error(e2.getMessage(), e2);
				 
				}
			}
			if (dbSys != null) {
				try {
					dbSys.rollback();
				} catch (Exception e2) {
					clsStaticData.tra.error(e2.getMessage(), e2);
				 
				}
			}

			throw e;
			
		} finally {
 
			if (null != hdsTreeView)
				hdsTreeView.close();
			if (node != null) {
				node.close();
			}
			if (modify != null) {
				try {
					modify.close();
					modify.closeDBUtilPool();
				} catch (Exception e) {
					e.printStackTrace();
					eltReturn.addContent(esaCommons.formatRes("InsertRecordAndAttachH", hshmParams, false, e, ""));
				}

			}

			// end();
		}
		
		

		return eltReturn;

	}

	protected Element JDOMAddAttachmentBase64(String sProfileURI, List<Attachment> attachments, String sUserCode,String id) {
		 WsUtils.insertToWSLogsReq("JDOMAddAttachmentBase64", sUserCode,sProfileURI,"",sProfileURI,id)	;

		ESACommons esaCommons = new ESACommons();

 		Element eltReturn =  esaCommons.getRoot();
		
		HashMap<String, String> hshmParams = new HashMap<String, String>();
		// hshmParams.put("DocName" , sDocName);
		// hshmParams.put("Description" , sDescription);
		hshmParams.put("ProfileURI", sProfileURI);
		TmpFile tmp = null;
		try {
			// beginWs(hshmParams, sUserCode, sUserPwd );

			ESPRF esprf = new ESPRF(sProfileURI);
			String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
			String dkey = esprf.getPart(ESPRF.PART_PRFLISTID);
			DMSObject recordObject = null;
			String tableName = StringUtils.EMPTY;
			String docURI = StringUtils.EMPTY;
			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD)) {
				tableName = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getTableId();
				recordObject = new DMSObject(
						DmsStaticData.getInstance().getDmsTablesMap().get(tableName).getTableName(), dkey);

				for (Attachment attachment : attachments) {
					tmp = TmpFile.createWith(attachment.getsDocName());
					tmp = base64ToTmpFile(tmp, attachment.getsBase64Content());

					
					 int pc = 1;
					 //osaid
					 String fileExt = tmp.getFileObject().getAbsolutePath().substring(tmp.getFileObject().getAbsolutePath().lastIndexOf(".")).toLowerCase();
					
					 if (fileExt.equals(".pdf")) {
						 PDDocument pd = Loader.loadPDF(tmp.getFileObject());
							pc = pd.getPages().getCount();
					 }
					 
					 //osaid
					 if (fileExt.equals(".doc") || fileExt.equals(".docx")) {
						 Document doc = new Document(tmp.getFileObject().getAbsolutePath());
    					  pc = doc.getPageCount();
					 }
		    		 Hashtable<String, String> metadata = new Hashtable<String, String>();

					
					 metadata.put("NB_PAGES", new Integer(pc).toString());
					ESDocParams docParams = new ESDocParams(tmp.getFileObject());
					
					docParams.setMetadata(metadata);
					docParams.setDescription(attachment.getsDescription());
					docParams.setDocName(attachment.getsDocName());
					docURI += recordObject.attach(docParams) + ",";
					
					
					Element eltReturnValue = new Element("attachmentsURIs"); 
					eltReturnValue.addContent(docURI);
					eltReturn.addContent(eltReturnValue);
					//eltReturn.addContent(esaCommons.formatRes("addAttachment", hshmParams, true, null, docURI));
					WsUtils.insertToWSLogsRes(id, docURI, "SUCCESS","JDOMAddAttachmentBase64");

				}

			} else {
				WsUtils.insertToWSLogsRes(id, "IllegalArgumentException", "FAILED","AddAttachmentBase64");

				throw new IllegalArgumentException();
			}

		} catch (Exception e) {
			WsUtils.insertToWSLogsRes(id, e.getMessage(), "FAILED","JDOMAddAttachmentBase64");

			e.printStackTrace();
			eltReturn.addContent(esaCommons.formatRes("addAttachment", hshmParams, false, e, ""));

		} finally {
			// end();
		}
		return eltReturn;
	}

	protected Element JDOMAddVersionBase64(String sProfileURI, String sBase64, String sDocName, String sDescription,
			String sUserCode) {

		ESACommons esaCommons = new ESACommons();

		 Element eltReturn = esaCommons.getRoot();
		
		HashMap<String, String> hshmParams = new HashMap();
		hshmParams.put("DocName", sDocName);
		hshmParams.put("Description", sDescription);
		hshmParams.put("ProfileURI", sProfileURI);
		TmpFile tmp = null;
		try {
			// beginWs(hshmParams, sUserCode, sUserPwd);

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
			
			
			Element eltReturnValue = new Element("newAttachmentURI"); 
			
			ESDocAPI newobjdoc = new ESDocAPI( new GETDOCS(docURI));
			eltReturnValue.addContent(newobjdoc.getURI()) ;
			eltReturn.addContent(eltReturnValue);
			//eltReturn.addContent(esaCommons.formatRes("addVersion", hshmParams, true, null, newURI));

		} catch (Exception e) {
			e.printStackTrace();
			eltReturn.addContent(esaCommons.formatRes("addAttachment", hshmParams, false, e, ""));

		} finally {
			// end();
		}
		return eltReturn;
	}

	protected Element JDOMdeleteAttachment(String sProfileURI, String sUserCode) {

		ESACommons esaCommons = new ESACommons();
		 Element eltReturn = esaCommons.getRoot();
		
		 
		HashMap<String, String> hshmParams = new HashMap<String, String>();
		hshmParams.put("ProfileURI", sProfileURI);
		try {
			// beginWs(hshmParams, sUserCode, sUserPwd);
			String docURI = sProfileURI;

			ESDoc doc = new ESDoc(docURI);
			Element eltReturnMessage = new Element("message");
			if (doc != null && doc.exists()) {
				doc.delete(true);
				
				eltReturnMessage.addContent("Attachment Deleted Successfully");
				//eltReturn.addContent(esaCommons.formatRes("deleteAttachment", hshmParams, true, null, ""));
			} else {
				
				eltReturnMessage.addContent("Attachment not found");
				//eltReturn.addContent( esaCommons.formatRes("deleteAttachment", hshmParams, false, null, "Attachment not found"));
			}
			eltReturn.addContent(eltReturnMessage);
		} catch (Exception e) {
			e.printStackTrace();
			eltReturn.addContent(esaCommons.formatRes("deleteAttachment", hshmParams, false, e, ""));
		} finally {
			// end();
		}
		return eltReturn;
	}

	protected Element JDOMdeleteRecord(String sProfileURI, String sUserCode) {

		ESACommons esaCommons = new ESACommons();
		Element eltReturn = esaCommons.getRoot();
		 
		HashMap<String, String> hshmParams = new HashMap();
		hshmParams.put("ProfileURI", sProfileURI);
		DMSModifyFcts modify = null;
		boolean isOk = true;
		Long lBegin = 0L;
		Long lEnd = 0L;
		HdsTrVwExt hdsTreeView = null;
		try {
			// beginWs(hshmParams, sUserCode, sUserPwd);
			String currentUser = CurrentESSession.getUserCode();
			HDSService hdsService = (HDSService) clsStaticData.getService(serviceList.STR_HDS);
			String dbName = hdsService.getHdsDBName();// TODO
			ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
			modify = new DMSModifyFcts(arrerr);
			hdsTreeView = new HdsTrVwExt(currentUser, dbName);
			DmsRecycleBinActionManager recycleBinManager = new DmsRecycleBinActionManager();

			ESPRF esprf = new ESPRF(sProfileURI);
			String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
			String dkey = esprf.getPart(ESPRF.PART_PRFLISTID);
			HdsDataListDbObject hdsDataLstObj = HdsDataListDbObject.getHdsDataLstByObjectId(prfCode, dkey);
			Element eltReturnMessage = new Element("message");
			if (hdsDataLstObj.exists()) {
				String nodeId = hdsDataLstObj.getNodeId();
				String objectKey = hdsDataLstObj.getDkey();
				lBegin = System.currentTimeMillis();
				recycleBinManager.permaDeleteSubObject(new hdsObjectRight(HdsDataListDbObject.getDMSDBName()),
						hdsTreeView, objectKey, nodeId, modify);
				lEnd = System.currentTimeMillis();
				modify.commitDBUtilPool();
				modify.doJobOnCommit(lEnd - lBegin);
				eltReturnMessage.addContent("Record Deleted Successfully");
				
			//	eltReturn.addContent(esaCommons.formatRes("deleteRecord", hshmParams, isOk, null, ""));
			} else {
				isOk = false;
				eltReturnMessage.addContent("Record doesn't exist");
				//eltReturn.addContent( esaCommons.formatRes("deleteRecord", hshmParams, isOk, null, "Record doesn't exist"));
			}
			eltReturn.addContent(eltReturnMessage);

			
		} catch (Exception e) {
			isOk = false;
			e.printStackTrace();
			try {
				modify.rollBackDBUtilPool();
			} catch (SQLException e1) {
				e1.printStackTrace();
				eltReturn.addContent(esaCommons.formatRes("deleteRecord", hshmParams, false, e, ""));
			}
			eltReturn.addContent(esaCommons.formatRes("deleteRecord", hshmParams, false, e, ""));
		} finally {
			try {
				if (null != modify) {
					modify.close();
					modify.closeDBUtilPool();
				}
				if (null != hdsTreeView) {
					hdsTreeView.close();
				}

				// end();
			} catch (Exception e) {
				eltReturn.addContent(esaCommons.formatRes("deleteRecord", hshmParams, false, e, ""));
				e.printStackTrace();
			}

		}
		return eltReturn;
	}

	protected Element JDOMgetAttachmentBase64(String sProfileURI, String sUserCode,String id) {
		ESACommons esaCommons = new ESACommons();
		Element eltReturn = esaCommons.getRoot();
		HashMap<String, String> hshmParams = new HashMap();
		hshmParams.put("ProfileURI", sProfileURI);
  insertToWSLogsReq("JDOMgetAttachmentBase64", sUserCode,sProfileURI,"",sProfileURI,id)	;

		try {
			// beginWs(hshmParams, sUserCode, sUserPwd);

			String docUri = sProfileURI;
			ESADocument objdoc = new ESADocument(docUri);
			eltReturn = objdoc.obtainBase64Content();
			
			//eltReturn.addContent(esaCommons.formatRes("getAttachmentBase64", hshmParams, true, null, ""));
		} catch (Exception e) {
			insertToWSLogsRes(id, e.getMessage(), "FAILED","JDOMgetAttachmentBase64");

			e.printStackTrace();
			System.out.println("JDOMgetAttachmentBase64 -- sProfileURI : "+sProfileURI+" --  Error occured when trying to Retrieve Data " + e.getMessage());

			eltReturn.addContent(esaCommons.formatRes("getAttachmentBase64", hshmParams, false, e, e.toString()));
		} finally {

			// end();
		}
		insertToWSLogsRes(id, "SUCCESS", "SUCCESS","JDOMgetAttachmentBase64");

		return eltReturn;
	}

	protected Element JDOMGetRecord(String sProfileURI, String sUserCode) {

		ESACommons esaCommons = new ESACommons();
		Element eltWithoutModif = esaCommons.getRoot();
		Element eltReturn = esaCommons.getRoot();
		HashMap<String, String> hshmParams = new HashMap();
		hshmParams.put("ProfileURI", sProfileURI);

		// hshmParams.put("ObjectURI" , sObjectURI);
		DmsContentTypeObject contentType = null;
		String objectUri = StringUtils.EMPTY;
		TableDesc tdesc = null;
		try {
			// beginWs(hshmParams, sUserCode, sUserPwd);
			ESPRF esprf = new ESPRF(sProfileURI);
			String modifiedProfileURI = esprf.toURI(esprf.getPart(ESPRF.PART_PRFDBNAME),
					esprf.getPart(ESPRF.PART_PRFCODE), StringUtils.EMPTY);
			String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
			String dkey = esprf.getPart(ESPRF.PART_PRFLISTID);
			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD)) {
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());
				objectUri = ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), dkey);
				ESARecord objRcd = new ESARecord(objectUri, modifiedProfileURI);
				if (1 == 1) {
					eltWithoutModif = objRcd.get(true, false);
					Element eltRecords = eltWithoutModif.getChild("Records");
					Element eltInformation = eltWithoutModif.getChild("information");

					eltRecords.detach();
					eltInformation.detach();
					eltReturn.addContent(eltRecords);
					eltReturn.addContent(getAttachmentPrfUris(prfCode, dkey));
				//	eltReturn.addContent(eltInformation);
				} else {
					eltReturn.addContent(esaCommons.formatRes("Connect", hshmParams, false, null, "NoRights"));
				}
			} else {
				throw new IllegalArgumentException();
			}

		} catch (Exception e) {
			e.printStackTrace();
			eltReturn.addContent(esaCommons.formatRes("getRecord", hshmParams, false, e, ""));

		} finally {

			// end();
		}
		return eltReturn;
	}

	protected Element JDOMModifyRecord(String sProfileURI, String sXmlAttributes, String sUserCode) {
		ESACommons esaCommons = new ESACommons();
		Element eltReturn = esaCommons.getRoot();
		HashMap<String, String> hshmParams = new HashMap();
		hshmParams.put("ProfileURI", sProfileURI);
		hshmParams.put("XmlAttributes", sXmlAttributes);
		DmsContentTypeObject contentType = null;
		TableDesc tdesc = null;
		String sObjectURI = StringUtils.EMPTY;
		try {
			// beginWs(hshmParams, sUserCode, sUserPwd);
			ESPRF esprf = new ESPRF(sProfileURI);
			String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
			String dkey = esprf.getPart(ESPRF.PART_PRFLISTID);
			if (DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().containsKey(prfCode)
					&& DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode).getType()
							.equalsIgnoreCase(DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD)) {
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());
				sObjectURI = ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), dkey);
				ESARecord objRcd = new ESARecord(sObjectURI, sProfileURI);
				if (1 == 1) {
					setRcdAttributes(sXmlAttributes, hshmParams, objRcd);
					boolean bRes = objRcd.modifyRecord();
					 
					Element eltReturnMessage = new Element("message");
					eltReturnMessage.addContent("Record Modified Successfully");
					eltReturn.addContent(eltReturnMessage);
				//	eltReturn.addContent(esaCommons.formatRes("modifyRecord", hshmParams, bRes, null, ""));

				} else {

					eltReturn.addContent(esaCommons.formatRes("Connect", hshmParams, false, null, "NoRights"));
				}
			} else {
				throw new IllegalArgumentException();
			}

		} catch (Exception e) {
			e.printStackTrace();
			eltReturn.addContent(esaCommons.formatRes("", hshmParams, false, e, ""));

		} finally {

			// end();
		}
		return eltReturn;
	}
	
	public Element JDOMgetUserDepartments(String usercode) {
		UserAPI userAPI;
		
		ESACommons esaCommons = new ESACommons();
		Element eltReturn = esaCommons.getRoot();
		
	 
		Element eltRoles = null;
		
		Element eltRoleKey = null;
		Element eltRoleNameAR =null;
		Element RoleNameEN = null;
		try {
			userAPI = new UserAPI(usercode);

			Vector<RoleAPI> r = userAPI.getRoles();
	 
			for (RoleAPI roleAPI : r) {

				if (StringUtils.isNotBlank(roleAPI.getRole().getRoleAppName())) {
//					if (roleAPI.getRole().getRoleAppName().equals("DMS")) {
						 
						  eltRoleKey = new Element("RoleKey");
						  eltRoleKey.addContent(roleAPI.getRole().getRoleID()+"");
						  eltRoleNameAR = new Element("RoleNameAR");
						  eltRoleNameAR.addContent(roleAPI.getRole().getRoleDescr());
						  RoleNameEN = new Element("RoleNameEN");
						  RoleNameEN.addContent(roleAPI.getRole().getRoleName());
						
						  
						  eltRoles = new Element("roles");
						  eltRoles.addContent(eltRoleKey);
						  eltRoles.addContent(eltRoleNameAR);
						  eltRoles.addContent(RoleNameEN);
						  
						 
						  eltReturn.addContent(eltRoles);
//					}
				}
			}
			
			
			
		} catch (ESException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return eltReturn;
	}

	private TmpFile base64ToTmpFile(TmpFile tmpFile, String sBase64) throws IOException, Exception {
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

	private void setRcdAttributes(String sXmlAttributes, HashMap<String, String> hshmParams, ESAMngRecords objMngRcd) {
		ESACommons objCommons = new ESACommons();
		Element eltRootAttr = objCommons.xmlStringToJDOM(sXmlAttributes, false, true, false);
		List<Element> lstAttributes = eltRootAttr.getChildren();
		int iSize = lstAttributes.size();
		if (iSize > 0) {

			for (int i = 0; i < iSize; i++) {
				Element eltAttr = (Element) lstAttributes.get(i);
				String sAttrName = eltAttr.getName();
				String sAttrValue = eltAttr.getText();
				objMngRcd.setAttribute(sAttrName, sAttrValue);
				hshmParams.put(sAttrName, sAttrValue);
			}
		}
	}

	private Element getAttachmentPrfUris(String prfCode, String dkey) throws Exception {
		ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
		DMSModifyFcts modify = null;
		DBObject attachmentObj = null;
		Element eltDocuments = new Element("Documents");
		List<ESDocAPI> attachmentsList = new ArrayList<ESDocAPI>();
		try {

			modify = new DMSModifyFcts(arrerr);
			HdsDataListDbObject recordDataLstObj = HdsDataListDbObject.getHdsDataLstByObjectId(prfCode, dkey, modify);
			if (recordDataLstObj.getID() != null) {
				attachmentsList = new DmsRecordManager().getRecordDocs(hdsTools.T_HDSDATALST.NAME,
						recordDataLstObj.getID(), modify);
				if (attachmentsList != null && !attachmentsList.isEmpty()) {
					for (ESDocAPI doc : attachmentsList) {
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
						eltSize.setText(new Long(doc.getLatestRevision().getFileSize()).toString());
						eltFile.addContent(eltName);
						eltFile.addContent(eltDescription);
						eltFile.addContent(eltExtension);
						eltFile.addContent(eltSize);
						eltDocument.addContent(eltFile);
						eltDocuments.addContent(eltDocument);
					}

				}

			}

		} finally {
			if (null != modify) {
				modify.close();
				modify.closeDBUtilPool();
			}
		}
		return eltDocuments;

	}

	private void setRcdAttributes(String sXmlAttributes, HashMap<String, String> hshmParams, ESARecord objRcd) {
		ESACommons objCommons = new ESACommons();
		Element eltRootAttr = objCommons.xmlStringToJDOM(sXmlAttributes, false, true, false);
		List<Element> lstAttributes = eltRootAttr.getChildren();
		int iSize = lstAttributes.size();
		if (iSize > 0) {

			for (int i = 0; i < iSize; i++) {
				Element eltAttr = (Element) lstAttributes.get(i);
				String sAttrName = eltAttr.getName();
				String sAttrValue = eltAttr.getText();
				objRcd.setAttribute(sAttrName, sAttrValue);
				hshmParams.put(sAttrName, sAttrValue);
			}
		}
	}

	public Element JDOMgetrecordsByFieldsSearch(RecordAndAttachObj recordSearchObj,String id) {

		JSONObject jsonWhere;

		Element eltDocuments = new Element("SearchRecords");

		DBUtil db = null;
		ResultSet rs = null;
		
		   insertToWSLogsReq("JDOMgetrecordsByFieldsSearch", "",recordSearchObj.getCriteria().replaceAll("'", ""),recordSearchObj.getsNodeId(),recordSearchObj.getsProfileURI(),id)	;

		try {
		 
			jsonWhere = new JSONObject(recordSearchObj.getCriteria());
			
			// osaid
			DmsRecordQueryBuilder qb = null;

			qb = new DmsRecordQueryBuilder(hdsTools.T_HDSDATALST.TableName,
					String.valueOf(recordSearchObj.getsNodeId()), null,null);

			

				Map<String, String> tablesMap = new HashMap<String, String>();

				TableDesc tdesc = null;
				DmsContentTypeObject contentType = null;
				ESPRF esprf = new ESPRF(recordSearchObj.getsProfileURI());
				String prfCode = esprf.getPart(ESPRF.PART_PRFCODE);
				contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(prfCode);
				tdesc = new TableDesc(contentType.getTableId());

				String searchContentTypeTable = tdesc.getTableName();
				String searchContentTypeDbTable = tdesc.getDBTable();
				String WhereClause = "";
				if (jsonWhere.has("CRITERIA")) {// osaid
					JSONObject CRITERIA = jsonWhere.getJSONObject("CRITERIA");
					Object CRITERIONS = CRITERIA.get("CRITERION");
					WhereClause = "";

					if (CRITERIONS instanceof JSONArray) {
						JSONArray obj = (JSONArray) CRITERIONS;
						for (int i = 0; i < obj.length(); i++) {
							JSONObject jsonObj = obj.getJSONObject(i);

							if (jsonObj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL").isEmpty())
								continue;
							WhereClause += searchContentTypeDbTable + "." + jsonObj.getString("FIELD") + " "
									+ jsonObj.getString("OPERATOR") + " " + "'"
									+ jsonObj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL") + "'";
							if (i != obj.length() - 1)
								WhereClause += " " + jsonObj.getString("INTEROPERATOR") + " ";

						}
						if (!WhereClause.isEmpty())
							tablesMap.put(searchContentTypeTable, WhereClause);
					} else if (CRITERIONS instanceof JSONObject) {
						JSONObject obj = (JSONObject) CRITERIONS;
						if ("IS NOT NULL".equalsIgnoreCase(obj.getString("OPERATOR"))
								|| "IS NULL".equalsIgnoreCase(obj.getString("OPERATOR"))
								|| obj.getString("OPERATOR").contains("IN")) {
							WhereClause = searchContentTypeDbTable + "." + obj.getString("FIELD") + " "
									+ obj.getString("OPERATOR");
						} else {
							WhereClause = searchContentTypeTable + "." + obj.getString("FIELD") + " "
									+ obj.getString("OPERATOR") + " " + "'"
									+ (obj.getString("OPERATOR").equalsIgnoreCase("LIKE") ? "%" : "")
									+ obj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL")
									+ (obj.getString("OPERATOR").equalsIgnoreCase("LIKE") ? "%" : "") + "'";

						}
						/*
						 * if
						 * (!obj.getJSONObject("VALUE").getJSONObject("FROM").getString("REAL").isEmpty(
						 * ))
						 */
						tablesMap.put(searchContentTypeTable, WhereClause);

					}

					qb.setTablesWhereClause(tablesMap);

					db = new DBUtil("DMS");
					rs = db.execQuery(qb.buildQuery(null));

					while (rs.next()) {
						Element x = JDOMGetRecord(recordSearchObj.getsProfileURI() + rs.getString("HDT_OBJ_DKEY"),
								CurrentESSession.getUserCode());

						eltDocuments.addContent(x);
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
				insertToWSLogsRes(id, e.getMessage(), "FAILED","JDOMgetrecordsByFieldsSearch");

				try {
					throw e;
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
				System.out.println(" -- JDOMgetrecordsByFieldsSearch -- Error occured when trying to Retrieve Data");
				System.out.println(" -- recordSearchObj.getCriteria() :  " + recordSearchObj.getCriteria());
				System.out.println(" -- recordSearchObj.getsNodeId() :  " + recordSearchObj.getsNodeId());
				System.out.println(" -- recordSearchObj.getsProfileURI() :  " + recordSearchObj.getsProfileURI());
				System.out.println(" -- ERROR -- : " + e.getMessage() );

				
			}finally {
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
		insertToWSLogsRes(id, "SUCCESS", "SUCCESS","JDOMgetrecordsByFieldsSearch");


		return eltDocuments;
	}


}
