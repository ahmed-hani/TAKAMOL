package es.ipadCts.annotations;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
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
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.lowagie.text.DocumentException;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.sun.jndi.toolkit.chars.BASE64Decoder;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.fs.VFile;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.transfer.Recepient;
import es.cls.ctsc.objects.transfer.TransferData;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.pool.TmpFile;
import es.ipadCts.annotations.objects.DataObject.Highlights;
import es.ipadCts.annotations.objects.DataObject.Notes;
import es.ipadCts.annotations.objects.DataObject.Signature;
//import es.cls.cts.tabletV2.annotations.objects.Highlight;
//import es.cls.cts.tabletV2.annotations.objects.Note;
import es.ipadCts.attachment.attachmentBO.GetAttachmentBO;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.dbobjects.ViewerAnnots;

public class AnnotationsBO extends BaseAction
{
	ESDocAPI[] srcdocs = null;
	String getDoc = null;
	int count1 = 0;
	Element parentElement;
	public Object saveAnnotation(AnnotationsReqVO annotationsReqVO, HttpServletRequest request) throws Exception
	{ 
		List<Highlights> highlightList  = new ArrayList<Highlights>();
		List<Notes> notesList  = new ArrayList<Notes>();
		List<Signature> stampList  = new ArrayList<Signature>();
		List<Signature>      signList	 = new ArrayList<Signature>();
		String token 				    = null;
		Map    			objectMap		= new HashMap();
		GetAttachmentBO attach 		    = new GetAttachmentBO();
		DBUtil          dbutil 			= null;
		DBUtil          dbIpad 			= null;
		ResultSet  		rs 				= null;
		String			sql				= null;
		String 			folderId		= "0";
		String			    attachId		= "0";
		try 
		{
			dbutil        = new DBUtil(clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", ""));
			dbIpad        = new DBUtil();
			token		  = annotationsReqVO.getToken();//json.getString("Token");
			
		    ObjectMapper objectMapper = new ObjectMapper();
//		    DataObject dataObj = objectMapper.readValue(json.toString(), DataObject.class);
		    token = annotationsReqVO.getToken();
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
			sql = "select dkey from "+dbIpad.getDBShema()+".csdocs where recordkey = "+attachId +" and tablename = 'CTS_ATTACHMENT' and current_version = 'true'";
			rs = dbutil.execQuery(sql);
			String dkey = "";
			while (rs != null && rs.next())
			{
				dkey = rs.getString("dkey");
			}
			
			if(signList.size()>0)
			{
				dkey = saveSign(signList,token,attachId, dkey);
			}
			
			// Add new revision of the attachment and copy barcode annotation to the new revision.
			ESDoc esDoc = new ESDoc(clsStaticData.dPortalDBName, dkey + "");
			addNewRevisionWithAnnots(attachId, dkey, token, esDoc.getFile().getAbsolutePath(), "IPAD new revision");
		    
		    if(highlightList.size()>0)
			{
				 saveHighlightList(highlightList, token,attachId);
			}
		    
		    if(notesList.size() > 0)
		    {
		    	saveNotes(notesList, token, attachId);
		    }
		    
		    if(stampList.size() > 0)
		    {
		    	saveStamp(stampList, token, attachId);
		    }
		    
		    DBUtil.closeRS(rs);
		    sql = "select "+Attachment.Table.FOLDERID+" as folderId from "+Attachment.Table.TableName+" where "+Attachment.Table.DKEY+" = "+attachId;
			rs = dbutil.execQuery(sql);
			
			while (rs.next())
			{
				folderId = rs.getString("folderId");
			}
			Map annotations = attach.getAnnotations(folderId, request, "", Integer.parseInt(attachId),null, token);
			
			// Add signatures to the annotations map in order to be shown to the user without the need to refresh his attachment.
			for(Signature sign : signList)
			{
				int page = sign.getPage();
				List annotsPerPage = new ArrayList();
				if(annotations.get("'" + String.valueOf(page)+ "'") != null)
				{
					annotsPerPage = (List)annotations.get("'" + String.valueOf(page)+ "'");
				}
				
				Map annotMap = new HashMap();
				annotMap.put("Id", sign.getId());
				annotMap.put("Type", "8");
				annotMap.put("Page", sign.getPage());
				annotMap.put("X", Double.valueOf(sign.getX())/Double.valueOf(sign.getParentWidth()));
				annotMap.put("Y", Double.valueOf(sign.getY())/Double.valueOf(sign.getParentHeight()));
				annotMap.put("Width", Double.valueOf(sign.getWidth())/Double.valueOf(sign.getParentWidth()));
				annotMap.put("Height", Double.valueOf(sign.getHeight())/Double.valueOf(sign.getParentHeight()));
				annotMap.put("ParentWidth", sign.getParentWidth());
				annotMap.put("ParentHeight", sign.getParentHeight());
				annotMap.put("ImageByte", sign.getContent().replaceAll("\r", "").replaceAll("\n", "").replaceAll("\t", ""));
				annotMap.put("ImageName", "DummySign");
				annotMap.put("Hidden", false);
				annotMap.put("Readonly", true);
				
				annotsPerPage.add(annotMap);
				annotations.put("'" + String.valueOf(page)+ "'", annotsPerPage);
			}
			
			if("true".equals(annotationsReqVO.getIsReply()))
			{
				String transferId = annotationsReqVO.getTransferId();
				cmd_reply(transferId);
			}
			objectMap.put("ErrorMessage", null);
			objectMap.put("Status", 1);
			objectMap.put("Annotations", gson.toJson(annotations));
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.close(dbutil);
			DBUtil.close(dbIpad);
		}
		/*rs.close();*/
		
		return gson.toJson(objectMap);
	}

	
	
	public void cmd_reply(String transferId) throws Exception 
	{

			replyToUser(transferId, "", null, null);
	}
	
	 public void replyToUser(String transferId, String note, String delegateUser, String delegateDept)
	  {
	    ArrayList<Recepient> rec = new ArrayList();
	    Transfer transfer = null;
	    try
	    {
	      transfer = new Transfer(transferId);
	      



	      String to = transfer.getStringAttribute("TRANSFER_FROM", "");
	      Recepient toRec = new Recepient(Recepient.ActorType.USER, to, Recepient.TransferType.TO);
	      rec.add(toRec);
	      
	      String purpose = transfer.getStringAttribute("TRANSFER_PURPOSE", "");
	      String subject = transfer.getStringAttribute("TRANSFER_SUBJECT", "");
	      
	      String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
	      String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : transfer.getStringAttribute("TRANSFER_FROM_DEPT", "");
	      
	      TransferData transferData = new TransferData(transfer, rec, purpose, subject, note);
	      transferData.createTransfers(user, department);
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

				imageByte = decoder.decodeBuffer(annotations.split(",")[1]);
				ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
				image = ImageIO.read(bis);
				bis.close();
				// write the image to a file
				TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
				ImageIO.write(image, "png", tmpfile.getFileObject());
				latestDkey = addSignatureImageToPDF2nd(esDoc.getFile(), tmpfile.getFileObject(), dkey + "", tmpSign,
						token);
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		return latestDkey;
	}
	
	private void saveStamp(List<Signature> stampList, String token, String attachmentId) throws Exception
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
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (int) tmpStamp.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (int) (tmpStamp.getY()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, (int) (tmpStamp.getWidth()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, (int) (tmpStamp.getHeight()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, token);
				DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date 	date = new Date();
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME, dateFormat.format(date).toString());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, Math.round((Double.valueOf((tmpStamp.getParentHeight())))));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, Math.round((Double.valueOf((tmpStamp.getParentWidth())))));
				
				dbUtil.updateRecord(new HashtableParams(), allparams, ViewerAnnots.Table.TableName);
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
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
			imageName = imageName.substring(imageName.lastIndexOf("/")+1);
			imageName = imageName.split("\\.")[0];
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
	
	private void saveHighlightList(List highlightList, String token, String attachmentId) throws Exception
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
				xml = fillImageXml(highlight.getImageByte(),token);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ANNOTATION_DATA,xml);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.BGCOLOR, "166");
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.OPACITY, 1.0);
				
				srcdocs = ESDocAPI.fromRecord(clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", ""), es.cls.ctsc.objects.Attachment.Table.TableName,attachmentId, ESDocAPI.RIGHT_VIEW);
				
				for (ESDocAPI docSrc : srcdocs)
				{
					getDoc = docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS);
				}

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, getDoc);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE, highlight.getPage());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (int) highlight.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (int) (highlight.getY()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, (int) (highlight.getWidth()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, (int) (highlight.getHeight()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, token);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME, dateFormat.format(date).toString());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, Math.round((Double.valueOf((highlight.getParentHeight())))));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, Math.round((Double.valueOf((highlight.getParentWidth())))));
				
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
	
	private void saveNotes(List<Notes> noteList, String token, String attachmentId ) throws Exception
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
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (int) tmpNote.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (int) (tmpNote.getY()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ZINDEX, (int)(tmpNote.getZ()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, (int) (tmpNote.getWidth()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, (int) (tmpNote.getHeight()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, token);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME, dateFormat.format(date).toString());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, Math.round((Double.valueOf((tmpNote.getParentHeight())))));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, Math.round((Double.valueOf((tmpNote.getParentWidth())))));
				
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
				//while (i < n) {
				//	i++;
				//	if(i != n)continue;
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
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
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
			
			docAPI.lock();
			docAPI.addRevision(docParams);
			docAPI.unlock();
			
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
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (int) res.getInt("posx"));
//				highlightListMap.put("X", baseannot.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (int) res.getInt("posy"));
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

}
