package es.ipadCts.annotations;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jettison.json.JSONObject;
import org.json.JSONArray;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.google.common.base.Strings;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.sun.jndi.toolkit.chars.BASE64Decoder;

import ects.cls.dao.TransferDAO;
import ects.cls.vo.transfer.TransferInsertVO;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.fs.VFile;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.ctsc.MOE.apps.ctsc.src.es.cls.ctsc.objects.transfer.Recepient;
import es.cls.ctsc.MOE.apps.ctsc.src.es.cls.ctsc.objects.transfer.TransferData;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.ipadCts.annotations.objects.DataObject.HandWritingMoveable;
import es.ipadCts.annotations.objects.DataObject.Highlights;
import es.ipadCts.annotations.objects.DataObject.Notes;
import es.ipadCts.annotations.objects.DataObject.Signature;
//import es.cls.cts.tabletV2.annotations.objects.Highlight;
//import es.cls.cts.tabletV2.annotations.objects.Note;
import es.ipadCts.attachment.attachmentBO.GetAttachmentBO;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.dbobjects.ViewerAnnots;
import es.ipadCts.result.ResultVO;
//changed by mahmoud abdelsattar for new IPAD
//token from nwc
public class AnnotationsBO extends BaseAction
{
	ESDocAPI[] srcdocs = null;
	String getDoc = null;
	int count1 = 0;
	Element parentElement;
	// new modify
	public Object saveAnnotation(AnnotationsReqVO annotationsReqVO, HttpServletRequest request,String userCode) throws Exception
	{ 
		
		List<Highlights> highlightList  = new ArrayList<Highlights>();
		List<Highlights> handwritingList  = new ArrayList<Highlights>();
		List<HandWritingMoveable> handwritingMoveableList  = new ArrayList<HandWritingMoveable>();
		
		List<Notes> notesList  = new ArrayList<Notes>();
		List<Signature> stampList  = new ArrayList<Signature>();
		List<Signature>      signList	 = new ArrayList<Signature>();
		String token 				    = userCode;
		String tokencode = "";
		Map    			objectMap		= new HashMap();
		GetAttachmentBO attach 		    = new GetAttachmentBO();
		DBUtil          dbutil 			= null;
		
		ResultSet  		rs 				= null;
		PreparedStatement prests = null;
		String			sql				= null;
		String 			folderId		= "0";
		String			    attachId		= "0";
		try 
		{
			String dportDb=clsStaticData.getServiceParamValue("ctsc", "DPORTALSCHEMANAME", "");
			dbutil        = new DBUtil("CTS");
			tokencode		  = annotationsReqVO.getToken();//json.getString("Token");

		    ObjectMapper objectMapper = new ObjectMapper();
		    String annotString = annotationsReqVO.getDocumentAnnotationsString();
		    if(annotString != null)
		    {
		    	annotString = annotString.replace("\\\"", "\"");
			    JSONObject jsonObj = new JSONObject(annotString);
			    if(jsonObj.keys() != null)
			    {
			    	Iterator jsonPages = jsonObj.keys();
			    	while(jsonPages.hasNext())
			    	{
			    	   String pageNum = (String)jsonPages.next();
			    	   org.codehaus.jettison.json.JSONArray annotationsPerPage = (org.codehaus.jettison.json.JSONArray) jsonObj.get(pageNum);
			 		   for(int i=0 ; i < annotationsPerPage.length(); i++)
			 		   {
			 			   JSONObject annotation = (JSONObject)annotationsPerPage.get(i);
			 			   String type = annotation.getString("Type");
			 			   
						 /*  if(type.equalsIgnoreCase("27"))
						   {
								//deleteAllannotations(dataObj.getCsdocId());
								// Handwriting new annotation
								HandWritingMoveable highlight = objectMapper.readValue(annotation.toString(), HandWritingMoveable.class);
								if(highlight.getShapes()==0 && !highlight.getCreated()){

								}else{
									handwritingMoveableList.add(highlight);
								}
						   }*/
						   
			 			   if(type.equalsIgnoreCase("2"))
			 			   {
			 				    // Highlight annotation
								Highlights highlight = objectMapper.readValue(annotation.toString(), Highlights.class);
								highlightList.add(highlight);
			 			   }
			 			   else
			 			   {
			 				   if(type.equalsIgnoreCase("3"))
			 				   {
			 					   // Note annotation
			 					   Notes note = objectMapper.readValue(annotation.toString(), Notes.class);
			 					   notesList.add(note);
			 				   }
			 				   else
			 				   {
			 					   if(type.equalsIgnoreCase("1"))
			 					   {
			 						   // Stamp annotation
			 						  Signature signature = objectMapper.readValue(annotation.toString(), Signature.class);
			 						  stampList.add(signature);
			 					   }
			 					   else
				 				   {
			 						   // Don't save barcode annotations and dummy signatures which are returned in the result of saveAnnotaion
				 					  if((type.equalsIgnoreCase("8") || type.equalsIgnoreCase("7")) && !annotation.getString("ImageName").endsWith("Barcode") && !annotation.getString("ImageName").endsWith("DummySign"))
						 			   {
				 						  // Signature annotation
						 				  Signature signature = objectMapper.readValue(annotation.toString(), Signature.class);
						 				  signList.add(signature);
						 			   }
				 				   }
			 				   }
			 				   
			 			   }
			 		   }
			    	}
			    }
		    }
		    
		    attachId = annotationsReqVO.getAttachmentId();
			sql = "select dkey from "+dportDb+".csdocs where recordkey = ? and tablename = 'CTS_ATTACHMENT' and current_version = 'true' order by dkey desc" ;
			prests = dbutil.getConnection().prepareStatement(sql);
			prests.setInt(1, Integer.parseInt(attachId));
			rs = prests.executeQuery();
			String dkey = "";
			while (rs != null && rs.next())
			{
				dkey = rs.getString("dkey");
			}
			deleteAllannotations(dkey);
			
			if(signList.size()>0)
			{
				String oldDkey=dkey;
				dkey = saveSign(signList,token,attachId, dkey);
				saveSignatureStamp(signList, token, dkey,attachId,"");
				updatePreviouseSignatureStamp(oldDkey,dkey);
			}
			
		    if(highlightList.size()>0)
			{
				 saveHighlightList(highlightList, token,attachId,dkey);
			}
		    
		    if(notesList.size() > 0)
		    {
		    	saveNotes(notesList, token, attachId,dkey);
		    }
		    
		    if(stampList.size() > 0)
		    {
		    	saveStamp(stampList, token, attachId,dkey);
		    }

			/*if(handwritingMoveableList.size()>0)
			{
				saveHandWritingMoveableList(handwritingMoveableList, token,dkey);
			}*/

	
			if("true".equals(annotationsReqVO.getIsReply()))
			{
				String transferId = annotationsReqVO.getTransferId();
				cmd_reply(transferId,null,null);
			}
				
			objectMap.put("DKEY", dkey);
			objectMap.put("ErrorMessage", null);
			objectMap.put("Status", 1);
			objectMap.put("Annotations", ""); //objectMap.put("Annotations", gson.toJson(annotations));
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			prests.close();
			DBUtil.close(dbutil);
			
		}
		/*rs.close();*/
		
		System.out.println("result ==> "+ gson.toJson(objectMap));
		return gson.toJson(objectMap);
	}

	
	
	public ResultVO cmd_reply(String transferId,String notes,String purposeId) throws Exception 
	{
		replyToPreviousUser(transferId,notes,purposeId);
		ResultVO resultVO = new ResultVO();
		resultVO.setStatus(1);
		resultVO.setErrorMessage("");
		return resultVO;
			//replyToUser(transferId, "", null, null);
	}
	
	
	
	
	public void replyToPreviousUser(String transferId,String notes,String purposeId)throws Exception
	{
		DBUtil db  = null;
		try
		{
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			int dkey     = Integer.valueOf(transferId);
			HashMap<String, Object> hash = new HashMap<>();
			TransferDAO dao = new TransferDAO(db);
			boolean  success  = dao.getTransferDetails(hash, dkey);
			if(success)
			{
				TransferInsertVO theNVO = prepareRejectionObject(hash);
				theNVO.setREJECTED(0);
				theNVO.setPARENT_TRANSFER(dkey+"");
				theNVO.setTRANSFER_SUBJECT("");
				
				if(notes !=null && !notes.isEmpty())
				theNVO.setTRANSFER_SUBJECT(notes);
				if(purposeId !=null && !purposeId.isEmpty())
				theNVO.setTRANSFER_PURPOSE(purposeId);
				
				List<TransferInsertVO> a = new ArrayList();
				a.add(theNVO);
				dao.createOneTransfers(a);
				TransferInsertVO theVO = new TransferInsertVO(); 
				theVO.setTRANSFER_STATUS("Closed");
				dao.updateOneTransfers(theVO, dkey);
			}
			//int newTransferId = replyToUsersRejection(dkey,rejectReason);
			//updateCurrentTransfer(Integer.valueOf(dkey),newTransferId);
			//callAuditTrail("", dkey, "", "", "", "cmd_rejecttransfers");
		}
		catch(Exception e)
		{
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		}
		finally
		{
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
		
	}
	
	public TransferInsertVO prepareRejectionObject(HashMap<String, Object> theVO) throws Exception
	{
		
		TransferInsertVO theNVO = new TransferInsertVO();
		theNVO.setTRANSFER_FROM(CurrentESSession.getUserCode());
		theNVO.setTRANSFER_FROM_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
		theNVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentESSession.getAttributeString("userkey", "")));
		theNVO.setTRANSFER_FROM_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
		theNVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(CurrentESSession.getAttributeString("branch_id", "")));
		
		theNVO.setTRANSFER_TO((String)theVO.get("TRANSFER_FROM"));
		theNVO.setTRANSFER_TO_ID((String)theVO.get("TRANSFER_FROM_ID"));
		theNVO.setTRANSFER_TO_DEPT((String) theVO.get("TRANSFER_FROM_DEPT"));
		theNVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf((String) theVO.get("TRANSFER_FROM_DEPT_ID")) );
		theNVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf( (String)theVO.get("TRANSFER_FROM_BRANCH_ID")));
		theNVO.setTRANSFER_BY(CurrentESSession.getUserCode());
		
		theNVO.setISEXTERNAL(Integer.valueOf((String)theVO.get("ISEXTERNAL")));
		theNVO.setIS_ELECTRONIC((String)theVO.get("IS_ELECTRONIC"));
		theNVO.setTRANSFER_TYPE((String)theVO.get("TRANSFER_TYPE"));
		
		 DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		 Calendar cal = Calendar.getInstance();
		 Date sysdate = new Date(cal.getTimeInMillis());
		 String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
		 theNVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
		 theNVO.setTRANSFER_HIJRI_DATE(hijri_date);
		 theNVO.setHIJRI_YEAR(Integer.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-")+1,hijri_date.length())));
		 theNVO.setIS_NEW("1");
		 theNVO.setTRANSFER_STATUS((String)theVO.get("TRANSFER_STATUS"));
		 theNVO.setTRANSFER_PURPOSE((String)theVO.get("TRANSFER_PURPOSE"));
		 theNVO.setTRANSFER_PRIORITY((String)theVO.get("TRANSFER_PRIORITY"));
		 theNVO.setFOLDER_ID(Integer.valueOf((String) theVO.get("FOLDER_ID")));
		return theNVO;
	}
	
	
	//mofified by mahmoud
	 public void replyToUser(String transferId, String note, String delegateUser, String delegateDept)
	  {
	    ArrayList<Recepient> rec = new ArrayList();
	    Transfer transfer = null;
	    try
	    {
	      transfer = new Transfer(transferId);
	      String to = transfer.getStringAttribute("TRANSFER_FROM", "");
	      String 	  toDept 	= StringUtils.isNotBlank(delegateDept) ? delegateDept : transfer.getStringAttribute("TRANSFER_FROM_DEPT", "");
	      
	      Recepient toRec = null;
	      if(!transfer.getStringAttribute("TRANSFER_FROM_DEPT", "").equalsIgnoreCase(transfer.getStringAttribute("TRANSFER_TO_DEPT", ""))) {
	    	  
	    	  toRec = new Recepient(Recepient.ActorType.ROLE, to,toDept, Recepient.TransferType.TO);
	    	  
	      }else {
	       toRec = new Recepient(Recepient.ActorType.USER, to,toDept, Recepient.TransferType.TO);
	      }
	      rec.add(toRec);
	      
	      String purpose = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
	      String subject = transfer.getStringAttribute("TRANSFER_SUBJECT", "");
	      
	      String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
	      UserAPI userObj = new UserAPI(user);
			String userId = String.valueOf(userObj.getUser().getUserID());
	      String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : CurrentCTSPreferences.getDefaultDepartmentByUser(userId);
	      
	      TransferData transferData = new TransferData(transfer, rec, purpose, subject, note);
	      transferData.createTransfersReplyIPAD(user, department);
//		 ArrayList<Recepient> rec = new ArrayList();
//		    Transfer transfer = null;
//		    try
//		    {
//		      transfer = new Transfer(transferId);
//
//		      String to = transfer.getStringAttribute("TRANSFER_FROM", "");
//		      Recepient toRec = new Recepient(Recepient.ActorType.USER, to, Recepient.TransferType.TO);
//		      rec.add(toRec);
//		      
//		      String purpose = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
//		      String subject = transfer.getStringAttribute("TRANSFER_SUBJECT", "");
//		      
//		      String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
//		      String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : transfer.getStringAttribute("TRANSFER_FROM_DEPT", "");
//		      
//		      TransferData transferData = new TransferData(transfer, rec, purpose, subject, note);
//		      transferData.createTransfers(user, department);
	    	
	    }
	    catch (Exception e)
	    {
	      e.printStackTrace();
	    }
	  }
	
	/**
	 * 
	 * @param path
	 */
	public void deleteDirectory(String path,String docDkey)
	{
		try
		{
			path = path.substring(0, path.lastIndexOf('\\'));
			File file = new File(path);
			if (file.list().length == 0)
			{
				return;
			}
			String[] names = file.list();
			String[] pathes = new String[names.length];
			int i = 0;
			for (String name : names)
			{
				if (name.contains(docDkey))
				{
					pathes[i] = path + "\\" + name;
					i++;
				}
			}
			// for security purpose doing again the loop
			for (int j = 0; j < pathes.length; j++)
			{
				if (pathes[j] != null && pathes[j].contains("DocMap"))
				{
					file = new File(pathes[j]);
					FileUtils.cleanDirectory(file);
					FileUtils.forceDelete(file);
				}
			}
		} 
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	private String saveSign(List<Signature> signList, String token, String attachmentId, String dkey) throws Exception
	{
		Signature tmpSign = null;
		String latestDkey = "";
		try
		{
			for(int i=0;i<signList.size();i++)
			{
				tmpSign = new Signature();
				tmpSign = signList.get(i);
				
				ESDoc esDoc = new ESDoc(clsStaticData.dPortalDBName, dkey + "");
				getDoc = esDoc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS);

				String annotations = tmpSign.getContent();
				BufferedImage image = null;
				byte[] imageByte;

				BASE64Decoder decoder = new BASE64Decoder();

//				imageByte = decoder.decodeBuffer(annotations.split(",")[1]);
				imageByte = decoder.decodeBuffer(annotations);
				ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
				image = ImageIO.read(bis);
				bis.close();
				// write the image to a file
				TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
				ImageIO.write(image, "png", tmpfile.getFileObject());
				latestDkey = addSignatureImageToPDF2nd(esDoc.getFile(), tmpfile.getFileObject(), dkey + "", tmpSign,
						token);
			
				if(latestDkey!=null && !latestDkey.isEmpty() ){
					String signType=tmpSign.getSignType();
					saveAttachmentsSignatureLogs(attachmentId,latestDkey,token,signType,tmpSign.getPage());//tmpSign.getSignType()
				}
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		return latestDkey;
	}
	
	private void saveStamp(List<Signature> stampList, String token, String attachmentId,String dkey) throws Exception
	{
		DBUtil dbUtil =null;
		Hashtable<String, Object> allparams = null;
		Signature tmpStamp = null;
		try
		{
			for(int i=0;i<stampList.size();i++)
			{
				tmpStamp = stampList.get(i);
				allparams = new Hashtable<String,Object>();
				dbUtil = new DBUtil(clsStaticData.dPortalDBName);
				
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE, "image");
				allparams.put(ViewerAnnots.Table.TableName + "." + "CSDOCID", dkey);
				allparams.put(ViewerAnnots.Table.TableName + "." + "ATTACHMENT_ID", attachmentId);
				String annotations 	= tmpStamp.getContent();
				
				String xml = fillStampXml(annotations, tmpStamp.getImageName(), token);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ANNOTATION_DATA, xml);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.OPACITY, 1.0);
				
				srcdocs = ESDocAPI.fromRecord(clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", ""), es.cls.ctsc.objects.Attachment.Table.TableName,attachmentId, ESDocAPI.RIGHT_VIEW);
				for (ESDocAPI docSrc : srcdocs)
				{
					getDoc = docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS);
				}

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, getDoc);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE, tmpStamp.getPage());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (double) tmpStamp.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (double) (tmpStamp.getY()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, (double) (tmpStamp.getWidth()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, (double) (tmpStamp.getHeight()));
				String createdBy=token;
				if(tmpStamp.getUserId()!=null){
					createdBy=tmpStamp.getUserId();
				}
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, createdBy);
				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date 	date = new Date();
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME, dateFormat.format(date).toString());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, (Double.valueOf((tmpStamp.getParentHeight()))));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, (Double.valueOf((tmpStamp.getParentWidth()))));
				
				dbUtil.updateRecord(new HashtableParams(), allparams, ViewerAnnots.Table.TableName);
				DBUtil.close(dbUtil);
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			if(dbUtil!=null)
			DBUtil.close(dbUtil);
		}
	}
	private String fillImageXml(String content, String token)
	{
		StringWriter writer = new StringWriter();
		org.jdom.Element root = null;
		
		try 
		{
			DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder docBuilder 		  = docFactory.newDocumentBuilder();
			Document doc 		= docBuilder.newDocument();
			Element rootElement = doc.createElement("ANNOTATION_DATA");
			doc.appendChild(rootElement);
			Element text = doc.createElement("image");
			text.appendChild(doc.createCDATASection(content));
			rootElement.appendChild(text);
			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			Transformer transformer = transformerFactory.newTransformer();
			transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
			
			transformer.transform(new DOMSource(doc), new StreamResult(writer));
			String str =  writer.getBuffer().toString().replaceAll("\n|\r", "");
			 root = ESATools.xmlStringToJDOM(str, true);
			
		}catch(Exception e)
		{
			e.printStackTrace();
		}
		
		return  ESATools.jdomToXmlString(root, true);
	}
	
	private String fillStampXml(String content,String imageName, String token)
	{
		StringWriter writer = new StringWriter();
		org.jdom.Element root = null;
		
		try 
		{
			DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder docBuilder 		  = docFactory.newDocumentBuilder();
			Document doc 		= docBuilder.newDocument();
			Element rootElement = doc.createElement("ANNOTATION_DATA");
			doc.appendChild(rootElement);
			Element imageBytes = doc.createElement("imageBytes");
			imageBytes.appendChild(doc.createCDATASection(content));
			rootElement.appendChild(imageBytes);
			
			Element imageNameElt = doc.createElement("image");
			
			// i.e imageName = ../../Images/Revised_ar.png
			if(imageName!=null && imageName.lastIndexOf("/")>-1) {
				imageName = imageName.substring(imageName.lastIndexOf("/")+1);
				imageName = imageName.split("\\.")[0];
			}else {
				imageName = "missingName.png";
			}
			imageNameElt.appendChild(doc.createCDATASection(imageName));
			rootElement.appendChild(imageNameElt);
			
			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			Transformer transformer = transformerFactory.newTransformer();
			transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
			
			transformer.transform(new DOMSource(doc), new StreamResult(writer));
			String str =  writer.getBuffer().toString().replaceAll("\n|\r", "");
			root = ESATools.xmlStringToJDOM(str, true);
			
		}catch(Exception e)
		{
			e.printStackTrace();
		}
		
		return  ESATools.jdomToXmlString(root, true);
	}
	
	private void saveHighlightList(List highlightList, String token, String attachmentId,String dkey) throws Exception
	{
		DBUtil dbUtil =null;
		Hashtable<String, Object> allparams = null;
		Highlights highlight = null;
		ResultSet rset = null;
		try 
		{
			String xml = null;
			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date 	date = new Date();
			dbUtil = new DBUtil(clsStaticData.dPortalDBName);
			for(int i =0;i<highlightList.size();i++)
			{
				highlight =  (Highlights) highlightList.get(i);
				allparams = new Hashtable<>();
				
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ZINDEX, (int)(highlight.getZ()));
				
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE,"highlight");
				allparams.put(ViewerAnnots.Table.TableName + "." + "CSDOCID", dkey);
				allparams.put(ViewerAnnots.Table.TableName + "." + "ATTACHMENT_ID", attachmentId);
//				xml = fillImageXml(highlight.getImageByte(),token);
//				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ANNOTATION_DATA,xml);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.BGCOLOR, "166");
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.OPACITY, 1.0);
				
				srcdocs = ESDocAPI.fromRecord(clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", ""), es.cls.ctsc.objects.Attachment.Table.TableName,attachmentId, ESDocAPI.RIGHT_VIEW);
				
				for (ESDocAPI docSrc : srcdocs)
				{
					getDoc = docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS);
				}

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, getDoc);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE, highlight.getPage());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (double) highlight.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (double) (highlight.getY()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, (double) (highlight.getWidth()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, (double) (highlight.getHeight()));
				String createdBy=token;
				if(highlight.getUserId()!=null){
					createdBy=highlight.getUserId();
				}
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, createdBy);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME, dateFormat.format(date).toString());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, (Double.valueOf((highlight.getParentHeight()))));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, (Double.valueOf((highlight.getParentWidth()))));
				
				dbUtil.updateRecord(new HashtableParams(), allparams, ViewerAnnots.Table.TableName);
				
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			dbUtil.close();	
		}
	}
	
	private void saveNotes(List<Notes> noteList, String token, String attachmentId,String dkey ) throws Exception
	{
		Notes tmpNote 	    		 	   = null;
		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
		Date 	date = new Date();
		Hashtable <String,Object>allparams = new Hashtable<String,Object>();
		String xml = null;
		DBUtil dbUtil = null;
		try 
		{
			dbUtil    = new DBUtil(clsStaticData.dPortalDBName);
			for (int i = 0; i < noteList.size(); i++)
			{
				tmpNote = new Notes();
				tmpNote = noteList.get(i);
				
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE, "text");
				allparams.put(ViewerAnnots.Table.TableName + "." + "CSDOCID", dkey);
				allparams.put(ViewerAnnots.Table.TableName + "." + "ATTACHMENT_ID", attachmentId);
				xml = fillAnnotationData(tmpNote);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ANNOTATION_DATA, xml);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.BGCOLOR, "85");
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.OPACITY, 1.0);
				srcdocs = ESDocAPI.fromRecord(clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", ""), es.cls.ctsc.objects.Attachment.Table.TableName,attachmentId, ESDocAPI.RIGHT_VIEW);
				
				for (ESDocAPI docSrc : srcdocs)
				{
					getDoc = docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS);
				}

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, getDoc);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE, tmpNote.getPage());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (double) tmpNote.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (double) (tmpNote.getY()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ZINDEX, (double)(tmpNote.getZ()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, (double) (tmpNote.getWidth()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, (double) (tmpNote.getHeight()));
				String createdBy=token;
				if(tmpNote.getUserId()!=null){
					createdBy=tmpNote.getUserId();
				}
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, createdBy);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME, dateFormat.format(date).toString());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, (Double.valueOf((tmpNote.getParentHeight()))));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, (Double.valueOf((tmpNote.getParentWidth()))));
				
				dbUtil.updateRecord(new HashtableParams(), allparams, ViewerAnnots.Table.TableName);
			}
		}
		catch (Exception e )
		{
			e.printStackTrace();
		}
		finally
		{
			dbUtil.close();
		}
	}
	private String fillAnnotationData(Notes tmpNote)
	{
		StringWriter writer = new StringWriter();
		org.jdom.Element root = null;
		try 
		{
			DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder docBuilder 		  = docFactory.newDocumentBuilder();

			// root elements
			Document doc 		= docBuilder.newDocument();
			Element rootElement = doc.createElement("ANNOTATION_DATA");
			doc.appendChild(rootElement);
			
			Element text = doc.createElement("text");
			text.appendChild(doc.createCDATASection(tmpNote.getText()));
			rootElement.appendChild(text);
			
			Element font = doc.createElement("font");
			text.appendChild(doc.createCDATASection(""));
			rootElement.appendChild(text);
			
			Element fontSize = doc.createElement("fontSize");
			text.appendChild(doc.createCDATASection(""));
			rootElement.appendChild(text);
			
			Element fontColor = doc.createElement("fontColor");
			text.appendChild(doc.createCDATASection(""));
			
			
			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			Transformer transformer = transformerFactory.newTransformer();
			transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
			
			transformer.transform(new DOMSource(doc), new StreamResult(writer));
			String str =  writer.getBuffer().toString().replaceAll("\n|\r", "");
			 root = ESATools.xmlStringToJDOM(str, true);
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return ESATools.jdomToXmlString(root, true);
	}
	private String fillDefaultAnnot()
	{
		StringWriter writer = new StringWriter();
		org.jdom.Element root = null;
		try 
		{
			DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder docBuilder 		  = docFactory.newDocumentBuilder();
			
			// root elements
			Document doc 		= docBuilder.newDocument();
			Element rootElement = doc.createElement("ANNOTATION_DATA");
			doc.appendChild(rootElement);
			
			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			Transformer transformer = transformerFactory.newTransformer();
			transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
			
			transformer.transform(new DOMSource(doc), new StreamResult(writer));
			String str =  writer.getBuffer().toString().replaceAll("\n|\r", "");
			root = ESATools.xmlStringToJDOM(str, true);
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return ESATools.jdomToXmlString(root, true);
	}
	
	public String addSignatureImageToPDF2nd(File pdfFile, File barcodeImgFile, String dkey, Signature signature, String usercode)
			throws Exception {
		
		String originalPdfFileName = pdfFile.getAbsolutePath();
		//		boolean renamed = pdfFile.renameTo(new File(originalPdfFileName+ ".old"));
		boolean renamed = pdfFile.renameTo(new File(originalPdfFileName+ ".old"));
		//		if (!renamed) {
		//			return;
		//		}
		String imagePosition = null;
		System.out.println("originalPdfFileName................ "+originalPdfFileName);
		pdfFile = new File(originalPdfFileName + ".old");

		DBUtil db     = null;
		ResultSet res = null;
		int recordkey=0;

		try
		{
			db  = new DBUtil("dPortal");
			res = db.execQuery("SELECT RECORDKEY FROM CSDOCS WHERE DKEY = "+dkey);
			while(res.next())
			{
				recordkey = res.getInt("RECORDKEY");
			}

		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);

		}
		System.out.println("pdfFile.getAbsoluteFile()................ "+pdfFile.getAbsoluteFile());
		VFile pdfFile1 = new VFile(pdfFile.getAbsoluteFile());
		PdfReader reader = null;
		PdfStamper stamp = null;
		VFile newPdfFile = null;
		InputStream in = null;
		OutputStream out = null;
		//	FileOutputStream out = null;
		try {
			newPdfFile = new VFile(originalPdfFileName);
			try {
				in = pdfFile1.getInputStream();
				out = newPdfFile.getOutputStream();
			} catch (NumberFormatException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			//	reader = new PdfReader(pdfFile.getAbsolutePath());
			reader = new PdfReader(in);
			int n = reader.getNumberOfPages();
			//	out = new FileOutputStream(newPdfFile);
			stamp = new PdfStamper(reader, out);

			PdfContentByte over;
			Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());
			System.out.println("Total Pagessssssssssssssssssssss: "+n);
			System.out.println("signature.getPage(): "+signature.getPage());

			int i = signature.getPage();
			
			float x = 0f, y = 0f;
			over = stamp.getOverContent(i);

			

			com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
			// Converting: Width, height , X,Y based on the PDF page size, while they're received based on the viewer page size.
	
			
			float pdfHeight = pageSize.getHeight();
			float pdfWidth = pageSize.getWidth();
			float viewerPageHeight = Float.valueOf(signature.getParentHeight());
			float viewerPageWidth = Float.valueOf(signature.getParentWidth());

			float pdfSignatureHeight = signature.getHeight() * pdfHeight / viewerPageHeight;
			float pdfSignatureWidth = signature.getWidth() * pdfWidth / viewerPageWidth;

			img.scaleAbsoluteWidth(pdfSignatureWidth);
			img.scaleAbsoluteHeight(pdfSignatureHeight);

			if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
				img.scaleToFit(reader.getPageSize(i).getWidth(),
						img.getScaledHeight());
				// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
			}

			float viewerSignatureY = Float.valueOf(signature.getY());
			float pdfSignatureY = (viewerSignatureY + signature.getHeight()) * pdfHeight / viewerPageHeight;

			float viewerSignatureX = Float.valueOf(signature.getX());
			float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
			x = pdfSignatureX;
			// Since the Y ordinate coming from IPAD starts at the upper left position, while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
			// Since coordinate system of the viewer starts from the top left, while iTextPDF coordinate system starts from the lower left.
			y = pdfHeight - pdfSignatureY;
			img.setAbsolutePosition(x, y);
			System.out.println("Addign imageeeee: "+i);
			over.addImage(img);
			//}
			stamp.close();
			reader.close();

			reader = null;
			stamp = null;
			return addNewRevisionWithAnnots(String.valueOf(recordkey), dkey,usercode,originalPdfFileName,"Signature");
		} catch (DocumentException de) {
			newPdfFile.delete();
			pdfFile.renameTo(new File(originalPdfFileName));
			throw new IOException(de.getMessage());
		} finally {
			IOUtils.closeQuietly(out);
			if (reader != null) {
				reader.close();
			}
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		/*}*/
	}
	
	public String addSignatureImageToPDF(File pdfFile, File barcodeImgFile, String dkey, Signature signature, String usercode)
			throws Exception {

		String originalPdfFileName = pdfFile.getAbsolutePath();
//		boolean renamed = pdfFile.renameTo(new File(originalPdfFileName+ ".old"));
		boolean renamed = pdfFile.renameTo(new File(originalPdfFileName+ ".old"));
//		if (!renamed) {
//			return;
//		}
		String imagePosition = null;

		pdfFile = new File(originalPdfFileName + ".old");
		
		 DBUtil db     = null;
			ResultSet res = null;
			DBUtil dbUtil = null;
			ResultSet rs = null;
			int recordkey = 0; 
			
			try
			{
				db  = new DBUtil("dPortal");
				res = db.execQuery("SELECT RECORDKEY FROM CSDOCS WHERE DKEY = "+dkey);
				while(res.next())
				{
					recordkey = res.getInt("RECORDKEY");
				}
				
			}
			catch(Exception e)
			{
				e.printStackTrace();
			}
			finally
			{
				DBUtil.closeRS(res);
				DBUtil.close(db);
			
			}
		
			VFile pdfFile1 = new VFile(pdfFile.getAbsoluteFile());
			PdfReader reader = null;
			PdfStamper stamp = null;
			VFile newPdfFile = null;
			InputStream in = null;
			OutputStream out = null;
		//	FileOutputStream out = null;
			try {
				newPdfFile = new VFile(originalPdfFileName);
				try {
					in = pdfFile1.getInputStream();
					out = newPdfFile.getOutputStream();
				} catch (NumberFormatException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			//	reader = new PdfReader(pdfFile.getAbsolutePath());
				reader = new PdfReader(in);
				int n = reader.getNumberOfPages();
			//	out = new FileOutputStream(newPdfFile);
				stamp = new PdfStamper(reader, out);
				
				PdfContentByte over;
				Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());
				
				int i = 0;
				while (i < n) {
					i++;
					if(i != n)continue;
					float x = 0f, y = 0f;
					over = stamp.getOverContent(i);
					
					if ("TL".equals(imagePosition)) {
						y = reader.getPageSize(i).getHeight()
								- img.getScaledHeight();
					} else if ("TC".equals(imagePosition)) {
						x = (reader.getPageSize(i).getWidth() / 2)
								- (img.getScaledWidth() / 2);
						y = reader.getPageSize(i).getHeight()
								- img.getScaledHeight();
					} else if ("TR".equals(imagePosition)) {
						x = reader.getPageSize(i).getWidth() - img.getScaledWidth();
						y = reader.getPageSize(i).getHeight()
								- img.getScaledHeight();
					} else if ("ML".equals(imagePosition)) {
						y = (reader.getPageSize(i).getHeight() / 2)
								- (img.getScaledHeight() / 2);
					} else if ("MC".equals(imagePosition)) {
						x = (reader.getPageSize(i).getWidth() / 2)
								- (img.getScaledWidth() / 2);
						y = (reader.getPageSize(i).getHeight() / 2)
								- (img.getScaledHeight() / 2);
					} else if ("MR".equals(imagePosition)) {
						x = reader.getPageSize(i).getWidth() - img.getScaledWidth();
						y = (reader.getPageSize(i).getHeight() / 2)
								- (img.getScaledHeight() / 2);
					} else if ("BL".equals(imagePosition)) {
						y = img.getScaledHeight();
					} else if ("BC".equals(imagePosition)) {
						x = (reader.getPageSize(i).getWidth() / 2)
								- (img.getScaledWidth() / 2);
						y = img.getScaledHeight();
					} else if ("BR".equals(imagePosition)) {
						x = reader.getPageSize(i).getWidth() - img.getScaledWidth();
						y = img.getScaledHeight();
					}
					
					com.lowagie.text.Rectangle pageSize = reader.getPageSize(i);
					// Converting: Width, height , X,Y based on the PDF page size, while they're received based on the viewer page size.
					float pdfHeight = pageSize.getHeight();
					float pdfWidth = pageSize.getWidth();
					float viewerPageHeight = Float.valueOf(signature.getParentHeight());
					float viewerPageWidth = Float.valueOf(signature.getParentWidth());
					
					float pdfSignatureHeight = signature.getHeight() * pdfHeight / viewerPageHeight;
					float pdfSignatureWidth = signature.getWidth() * pdfWidth / viewerPageWidth;
					
					img.scaleAbsoluteWidth(pdfSignatureWidth);
					img.scaleAbsoluteHeight(pdfSignatureHeight);
					
					if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
						img.scaleToFit(reader.getPageSize(i).getWidth(),
								img.getScaledHeight());
						// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
					}
					
					float viewerSignatureY = Float.valueOf(signature.getY());
					float pdfSignatureY = (viewerSignatureY + signature.getHeight()) * pdfHeight / viewerPageHeight;
					
					float viewerSignatureX = Float.valueOf(signature.getX());
					float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
					x = pdfSignatureX;
					// Since the Y ordinate coming from IPAD starts at the upper left position, while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
					// Since coordinate system of the viewer starts from the top left, while iTextPDF coordinate system starts from the lower left.
					y = pdfHeight - pdfSignatureY;
					img.setAbsolutePosition(x, y);
					over.addImage(img);
				}
				stamp.close();
				reader.close();

				reader = null;
				stamp = null;
				return addNewRevisionWithAnnots(String.valueOf(recordkey), dkey,usercode,originalPdfFileName,"Signature");

			} catch (DocumentException de) {
				newPdfFile.delete();
				pdfFile.renameTo(new File(originalPdfFileName));
				throw new IOException(de.getMessage());
			} finally {
				IOUtils.closeQuietly(out);
				if (reader != null) {
					reader.close();
				}
				DBUtil.closeRS(res);
				DBUtil.close(db);
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}
		/*}*/
	}
	
	private String addNewRevisionWithAnnots(String attachmentId, String dkey, String usercode,String originalPdfFileName, String revDescription) throws Exception
	{
		DBUtil db = null;
		ResultSet res = null;
		try
		{
			ESDocRecord  docRec  = new ESDocRecord("CTS","CTS_ATTACHMENT",String.valueOf(attachmentId));
			ESDoc[] docs = ESDoc.fromRecord(docRec);
			
			ESDoc lastDoc = null;
			for(ESDoc esdoc : docs){
				lastDoc = esdoc;
			}
			ESDocAPI docAPI = new ESDocAPI("dPortal", lastDoc.getLatestRevision().getId());
			ESDocParams docParams = new ESDocParams(originalPdfFileName);
			docParams.setDocName(lastDoc.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(usercode);
			docParams.setDescription(revDescription);

			try {
	    			docAPI.lock();
	        		docAPI.addRevision(docParams);
	        	//	docAPI.getLatestRevision().changeDocPath(docAPI.getLatestRevision().getDocURI().toString());
	        		docAPI.unlock();
				} catch (Exception e) {
					e.printStackTrace();
				}finally {
					docAPI.unlock();
				}
			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");
			String lastestDkey = "";
			while(res.next())
			{
				lastestDkey = res.getString("dkey");
			}
			
			DBUtil.closeRS(res);
			res = db.execQuery("select 'getdocs:///DocMapCSDOCS.dPortal/" + lastestDkey + "' as docuri, page,type,posx,posy,width,height,zindex,createdby,creation_time,update_time,annotation_data,bgcolor,opacity,page_width,page_height,clientid, permissions  from csviewer_annots where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "' and type = 'barcode'");
			Record record = new Record("dPortal", ViewerAnnots.Table.TableName);
			while(res.next())
			{
				Hashtable<String, Object> allparams = new Hashtable<String, Object>();
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE, res.getString("type"));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ANNOTATION_DATA, res.getString("annotation_data"));
				if(res.getString("bgcolor") != null)
				{
					allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.BGCOLOR, res.getString("bgcolor"));
				}
				
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.OPACITY, res.getString("opacity"));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, res.getString("docuri"));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE, res.getString("page"));
//				highlightListMap.put("Page", baseannot.getPage());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (double) res.getInt("posx"));
//				highlightListMap.put("X", baseannot.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (double) res.getInt("posy"));
//				highlightListMap.put("Y", baseannot.getY());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, Integer.parseInt(res.getString("width")));
//				highlightListMap.put("Width", baseannot.getWidth());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, Integer.parseInt(res.getString("height")));
//				highlightListMap.put("Height", baseannot.getHeight());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, res.getString("createdby"));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME,res.getString("creation_time"));
//				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, );
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, res.getString("page_height"));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, res.getString("page_width"));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PERMISSIONS, res.getString("permissions"));
				
				record.addRecord(allparams, new UpdateLinksAndFT());
			}
			record.execute(new UpdateLinksAndFT());
			
			return lastestDkey;
			
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
	}
	

	private void saveHandWritingMoveableList(List highlightList, String token, String dkey) throws Exception
	{
		DBUtil dbUtil =null;
		Hashtable<String, Object> allparams = null;
		HandWritingMoveable highlight = null;
		ResultSet rset = null;
		try 
		{
			String xml = null;
			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date 	date = new Date();
			dbUtil = new DBUtil(clsStaticData.dPortalDBName);
			for(int i =0;i<highlightList.size();i++)
			{
				highlight =  (HandWritingMoveable) highlightList.get(i);
				allparams = new Hashtable<>();

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ZINDEX, (int)(highlight.getZ()));

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE,"handWritingMoveable");




				xml = fillImageXml(highlight.getHandWritingImageByte(),token);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ANNOTATION_DATA,xml);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.BGCOLOR, "166");
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.OPACITY, 1.0);

				//	srcdocs = ESDocAPI.fromRecord(clsStaticData.getServiceParamValue(serviceList.STR_CTSC, "CTSEXTDBNAME", ""), es.cls.ctsc.objects.Attachment.Table.TableName,attachmentId, ESDocAPI.RIGHT_VIEW);

				/*	srcdocs = ESDocAPI.fromRecord("dPortal", "CSDOCS",attachmentId, ESDocAPI.RIGHT_VIEW);

				for (ESDocAPI docSrc : srcdocs)
				{
					getDoc = docSrc.getLatestRevision().getFileName(ESDocAPI.FILENAMETYPE_GETDOCS);
				}
				 */         
				getDoc="getdocs:///DocMapCSDOCS.dPortal/"+dkey;
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, getDoc);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE, highlight.getPage());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (double) highlight.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (double) (highlight.getY()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, (double) (highlight.getWidth()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, (double) (highlight.getHeight()));
				String createdBy=token;
				if(highlight.getUserId()!=null){
					createdBy=highlight.getUserId();
				}
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, createdBy);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME, dateFormat.format(date).toString());
				/*allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, Math.round((Double.valueOf((highlight.getParentHeight())))));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, Math.round((Double.valueOf((highlight.getParentWidth())))));*/

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, Double.valueOf((highlight.getParentHeight()))  )   ;
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, Double.valueOf((highlight.getParentWidth()))   );

				dbUtil.updateRecord(new HashtableParams(), allparams, ViewerAnnots.Table.TableName);

			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
		DBUtil.close(dbUtil);
		}
	}
	
	public void deleteAllannotations(String attachmentId){
		DBUtil db = null;
		
		try{

			db = new DBUtil("dPortal");
		db.executeUpdate("Delete CSVIEWER_ANNOTS where DOCURI ='getdocs:///DocMapCSDOCS.dPortal/"+ attachmentId + "'"
					+ " and (TYPE='highlight' or TYPE='image' or TYPE='text' )");


		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		finally
		{
			
			DBUtil.close(db);
		}
	}
	
	public void saveAttachmentsSignatureLogs(String ATTACHMENT_ID,String CSDOCS_ID,String userCode,String signType,int page) throws Exception
	{

		Hashtable <String,Object>allparams = new Hashtable<String,Object>();

		DBUtil dbUtil = null;
		try 
		{
			CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			dbUtil = new DBUtil(ctscService.getDBName());



			allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "ATTACHMENT_ID", ATTACHMENT_ID);
			allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "CSDOCS_ID", CSDOCS_ID);
			allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "USERCODE", userCode);
			allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "SIGN_TYPE", Strings.isNullOrEmpty(signType) ? "stampsign" : signType);
			allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "PAGE", page);
			Calendar cal = Calendar.getInstance();
			Date date=cal.getTime();
			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
			String formattedDate=dateFormat.format(date);

			allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "CREATION_DATE", formattedDate);
			
			if(CurrentCTSPreferences.isDelegationMode() == true) {
				String delegatedByUserId = CurrentESSession.getAttributeString("delegate_for", "");
//				String delegatedByUserCode = new UserAPI(Long.valueOf(delegatedByUserId)).getUser().getUserCode();
				allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "DELEGATED_BY", delegatedByUserId);
			}

			dbUtil.updateRecord(new HashtableParams(), allparams, "CTS_ATTACHMENTS_SIGNATURE_LOGS");

		}
		catch (Exception e )
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.close(dbUtil);
		}

	}
	
	private void saveSignatureStamp(List<Signature> stampList, String token, String dkey,String cst_attachment_id,String scale) throws Exception
	{
		DBUtil dbUtil =null;
		Hashtable<String, Object> allparams = null;
		Signature tmpStamp = null;
		try
		{
			dbUtil = new DBUtil(clsStaticData.dPortalDBName);
			for(int i=0;i<stampList.size();i++)
			{
				tmpStamp = stampList.get(i);
				allparams = new Hashtable<String,Object>();


				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE, "SignatureStamp");
				allparams.put(ViewerAnnots.Table.TableName + "." + "CSDOCID", dkey);
				allparams.put(ViewerAnnots.Table.TableName + "." + "ATTACHMENT_ID", cst_attachment_id);
				
				String annotations 	= tmpStamp.getContent();

				String xml = fillStampXml(annotations, tmpStamp.getImageName(), token);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ANNOTATION_DATA, xml);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.OPACITY, 1.0);

				getDoc="getdocs:///DocMapCSDOCS.dPortal/"+dkey;
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, getDoc);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE, tmpStamp.getPage());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (double) tmpStamp.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (double) (tmpStamp.getY()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, (double) (tmpStamp.getWidth()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, (double) (tmpStamp.getHeight()));
				String createdBy=token;
				if(tmpStamp.getUserId()!=null){
					createdBy=tmpStamp.getUserId();
				}
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, createdBy);
				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date 	date = new Date();
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME, dateFormat.format(date).toString());
				/*double height = Double.valueOf(tmpStamp.getParentHeight())* Double.valueOf(scale);
				double width = Double.valueOf(tmpStamp.getParentWidth())* Double.valueOf(scale);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, Math.round((height)));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, Math.round((width)));
				 */

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, Double.valueOf((tmpStamp.getParentHeight()))  )   ;
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, Double.valueOf((tmpStamp.getParentWidth()))   );

				dbUtil.updateRecord(new HashtableParams(), allparams, ViewerAnnots.Table.TableName);
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}finally
		{
			DBUtil.close(dbUtil);

		}
	}
	
	public void updatePreviouseSignatureStamp(String dkey,String latestkey) throws Exception{
		DBUtil db = null;
		try{
			db = new DBUtil(clsStaticData.dPortalDBName);
			db.executeUpdate( "update csviewer_annots  set CSDOCID="+latestkey +",docuri='getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "'  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "' ");
		}
		finally
		{
			DBUtil.close(db);
		}
	}

}
