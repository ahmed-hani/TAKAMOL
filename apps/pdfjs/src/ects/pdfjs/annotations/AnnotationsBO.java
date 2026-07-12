package ects.pdfjs.annotations;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.sql.Clob;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.axiom.util.base64.Base64Utils;
import org.apache.batik.swing.JSVGCanvas.RotateAction;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;
import org.json.JSONArray;

import org.w3c.dom.Element;

import com.aspose.pdf.Document;
import com.aspose.pdf.MarginInfo;
import com.aspose.pdf.Page;
import com.aspose.pdf.Rotation;
import com.aspose.pdf.facades.PdfFileInfo;
import com.aspose.pdf.operators.ConcatenateMatrix;
import com.aspose.pdf.operators.Do;
import com.aspose.pdf.operators.GRestore;
import com.aspose.pdf.operators.GSave;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.itextpdf.text.pdf.PRStream;
import com.itextpdf.text.pdf.PdfName;
import com.itextpdf.text.pdf.PdfNumber;
import com.itextpdf.text.pdf.PdfObject;
import com.itextpdf.text.pdf.parser.PdfImageObject;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.objectspace.jgl.functions.Print;
import com.sun.image.codec.jpeg.JPEGCodec;
import com.sun.image.codec.jpeg.JPEGEncodeParam;
import com.sun.image.codec.jpeg.JPEGImageEncoder;
import com.sun.jndi.toolkit.chars.BASE64Decoder;

import ects.pdfjs.doc.ESDocAPI;
import ects.pdfjs.objects.DataObject;
import ects.pdfjs.objects.DataObject.HandWritingMoveable;
import ects.pdfjs.objects.DataObject.Highlights;
import ects.pdfjs.objects.DataObject.Notes;
import ects.pdfjs.objects.DataObject.Signature;
import ects.pdfjs.objects.UserEntity;
import ects.pdfjs.objects.ViewerAnnots;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.fs.VFile;
import es.cls.core.inspect.AuditAPI.TempResult.TempFile;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.BarCode;
import es.cls.ctsc.objects.CTSGroups;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDoc;
import ects.pdfjs.doc.ESDocAPI;
import es.cls.doc.ESDocConstants;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRevision;
import es.cls.doc.ESDocRevisionRights;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.cls.uri.URISolver;
import ects.pdfjs.objects.DataObject;
import ects.pdfjs.objects.DataObject.HandWritingMoveable;
import ects.pdfjs.objects.DataObject.Highlights;
import ects.pdfjs.objects.DataObject.Notes;
import ects.pdfjs.objects.DataObject.Signature;
import ects.pdfjs.objects.UserEntity;
import ects.pdfjs.objects.ViewerAnnots;
import net.sf.jasperreports.engine.type.RotationEnum;



public class AnnotationsBO 
{

	protected Gson gson 	= new GsonBuilder().serializeNulls().create();

	private final String SIGNCERTIFICATE_TABLE_NAME = "CSSIGN";

	private final String CERTIFICATE_TABLE_NAME     = "CSCERTIFICATE";

	private final String ATTACHMENT_DESC_KEYSTORE   = "KEY_STORE";

	private final String ATTACHMENT_DESC_SIGNATURE  = "SIGNATURE";
	ESDocAPI[] srcdocs = null;
	String getDoc = null;
	int count1 = 0;
	Element parentElement;
	public Object saveAnnotation(JSONObject json, HttpServletRequest request) throws Exception
	{ 
		List<Highlights> highlightList  = new ArrayList<Highlights>();
		List<Highlights> handwritingList  = new ArrayList<Highlights>();
		List<HandWritingMoveable> handwritingMoveableList  = new ArrayList<HandWritingMoveable>();
		List<Notes> notesList  = new ArrayList<Notes>();
		List<Signature> stampList  = new ArrayList<Signature>();
		List<Signature>      signList	 = new ArrayList<Signature>();
		String token 				    = null;
		Map    			objectMap		= new HashMap();
		//	GetAttachmentBO attach 		    = new GetAttachmentBO();
		DBUtil          dbutil 			= null;
		ResultSet  		rs 				= null;
		String			sql				= null;

		String			    attachId		= "0";
		try 
		{
//			dbutil        = new DBUtil("CTS");
			//dbutil.setAutoCommit(false);
			token		  = json.getString("Token");
			
			if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
				token = CurrentESSession.getAttributeString("delegate_for", null);
			}
			
			ObjectMapper objectMapper = new ObjectMapper();
			DataObject dataObj = objectMapper.readValue(json.toString(), DataObject.class);
			//token = dataObj.getToken();
			String annotString = dataObj.getDocumentAnnotationsString();
			String scale = dataObj.getScale();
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
							System.out.println("Typeeeeeeeeeeeeeeeeeeeeeeeeee: "+type);
							if(type.equalsIgnoreCase("26"))
							{
								deleteAllannotations(dataObj.getCsdocId());
								// Handwriting new annotation
								Highlights highlight = objectMapper.readValue(annotation.toString(), Highlights.class);

								handwritingList.add(highlight);
							}
							if(type.equalsIgnoreCase("27"))
							{
								deleteAllannotations(dataObj.getCsdocId());
								// Handwriting new annotation
								HandWritingMoveable highlight = objectMapper.readValue(annotation.toString(), HandWritingMoveable.class);
								if(highlight.getShapes()==0 && !highlight.getCreated()){

								}else{
									handwritingMoveableList.add(highlight);
								}
							}
							if(type.equalsIgnoreCase("2"))
							{
								deleteAllannotations(dataObj.getCsdocId());
								// Highlight annotation

								Highlights highlight = objectMapper.readValue(annotation.toString(), Highlights.class);
								highlightList.add(highlight);
							}
							else
							{
								if(type.equalsIgnoreCase("3"))
								{
									deleteAllannotations(dataObj.getCsdocId());
									// Note annotation
									Notes note = objectMapper.readValue(annotation.toString(), Notes.class);
									notesList.add(note);
								}
								else
								{
									if(type.equalsIgnoreCase("1"))
									{
										deleteAllannotations(dataObj.getCsdocId());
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
			}else{
				deleteAllannotations(dataObj.getCsdocId());
			}


			String dkey = dataObj.getCsdocId();

			DBUtil db     = null;
			ResultSet res = null;
			DBUtil dbUtil = null;



			try
			{
				db  = new DBUtil("dPortal");
				res = db.execQuery("SELECT RECORDKEY FROM CSDOCS WHERE DKEY = "+dkey);
				while(res.next())
				{
					attachId = res.getString("RECORDKEY");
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



			if(signList.size()>0)
			{
				dkey = saveSign(signList,token,attachId, dkey);
			}



			// Add new revision of the attachment and copy barcode annotation to the new revision.
			//	ESDocAPI esDoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey);
			//ESDoc esDoc = new ESDoc(clsStaticData.dPortalDBName, dkey + "");
			//	dkey=addNewRevisionWithAnnots(attachId, dkey, token, esDoc.getFile().getAbsolutePath(), "Pdfjs annotation new revision");

			if(highlightList.size()>0)
			{
				saveHighlightList(highlightList, token,dkey);
			}

			if(notesList.size() > 0)
			{
				saveNotes(notesList, token, dkey);
			}

			if(stampList.size() > 0)
			{
				saveStamp(stampList, token, dkey,scale);
			}

			if(handwritingList.size()>0)
			{
				saveHandWritingList(handwritingList, token,dkey);
			}

			if(handwritingMoveableList.size()>0)
			{
				saveHandWritingMoveableList(handwritingMoveableList, token,dkey);
			}



			objectMap.put("DKEY", dkey);
			objectMap.put("ErrorMessage", null);
			objectMap.put("Status", 1);
			objectMap.put("Annotations", "");//	objectMap.put("Annotations", gson.toJson(annotations));
			//	dbutil.commit();
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.close(dbutil);
			DBUtil.closeRS(rs);
		}
		/*rs.close();*/

		return gson.toJson(objectMap);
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
					pathes[i] = path + "/" + name;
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

				ESDocAPI esDoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey);
				//getDoc = esDoc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS);
				//	getDoc="getdocs:///DocMapCSDOCS.dPortal/"+attachmentId;
				//System.out.println("getDoccccccccccccccccccccccccccccccc: "+getDoc);
				String annotations = tmpSign.getImageName();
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
				latestDkey = addSignatureImageToPDF(esDoc.getFile(), tmpfile.getFileObject(), dkey + "", tmpSign,
						token);
			if(latestDkey!=null && !latestDkey.isEmpty() ){
				saveAttachmentsSignatureLogs(attachmentId,latestDkey,token,tmpSign.getSignType());
			}
			
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		return latestDkey;
	}

	private void saveStamp(List<Signature> stampList, String token, String dkey,String scale) throws Exception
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


				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE, "image");
				String annotations 	= tmpStamp.getContent();

				String xml = fillStampXml(annotations, tmpStamp.getImageName(),tmpStamp.getPermittedUsers(),tmpStamp.getPermittedDepts(),
						tmpStamp.getPermissionOption(),tmpStamp.getPermittedUsersArray(),tmpStamp.getPermittedDeptsArray(), token);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ANNOTATION_DATA, xml);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.OPACITY, 1.0);

				//	srcdocs = ESDocAPI.fromRecord(clsStaticData.getServiceParamValue(serviceList.STR_CTSC, "CTSEXTDBNAME", ""), es.cls.ctsc.objects.Attachment.Table.TableName,attachmentId, ESDocAPI.RIGHT_VIEW);

				//				
				//				srcdocs = ESDocAPI.fromRecord(clsStaticData.getServiceParamValue(serviceList.STR_CTSC, "CTSEXTDBNAME", ""), "DOCUMENTS_ACL",attachmentId, ESDocAPI.RIGHT_VIEW);
				//				
				//				
				//				for (ESDocAPI docSrc : srcdocs)
				//				{
				//					getDoc = docSrc.getLatestRevision().getFileName(ESDocAPI.FILENAMETYPE_GETDOCS);
				//				}
				getDoc="getdocs:///DocMapCSDOCS.dPortal/"+dkey;
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, getDoc);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE, tmpStamp.getPage());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (double) tmpStamp.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (double) (tmpStamp.getY()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, (double) (tmpStamp.getWidth()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, (double) (tmpStamp.getHeight()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, tmpStamp.getUserId());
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
	private String fillImageXml(String content, String token)
	{
		StringWriter writer = new StringWriter();
		org.jdom.Element root = null;

		try 
		{
			DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder docBuilder 		  = docFactory.newDocumentBuilder();
			org.w3c.dom.Document doc 		= docBuilder.newDocument();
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



	private String fillStampXml(String content,String imageName,String PermittedUsers,String PermittedDepts,
			String PermissionOption,String PermittedUsersArray,String PermittedDeptsArray, String token)
	{
		StringWriter writer = new StringWriter();
		org.jdom.Element root = null;

		
		if(PermittedUsers==null)
	PermittedUsers="";
        if(PermittedDepts==null)
	PermittedDepts="";
        if(PermissionOption==null)
	PermissionOption="";
        if(PermittedUsersArray==null)
        	PermittedUsersArray="";
        if(PermittedDeptsArray==null)
        	PermittedDeptsArray="";	

        
        
        try {
			JSONObject obj= GetListOfDepartmentsandUsersforSelect(PermittedUsers, PermittedDepts);
			PermittedUsersArray=(String) obj.get("carbonCopyNamesPermittedUsers");
			PermittedDeptsArray=(String) obj.get("carbonCopyNamesPermittedDepts");
			
		} catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

		try 
		{
			DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder docBuilder 		  = docFactory.newDocumentBuilder();
			org.w3c.dom.Document doc 		= docBuilder.newDocument();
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

			Element PermittedUsersElt = doc.createElement("PermittedUsers");
			// i.e PermittedUsers=admin,12333,guest

			PermittedUsersElt.appendChild(doc.createCDATASection(PermittedUsers));
			rootElement.appendChild(PermittedUsersElt);

			
			Element PermittedDeptsElt = doc.createElement("PermittedDepts");
			// i.e PermittedUsers=admin,12333,guest

			PermittedDeptsElt.appendChild(doc.createCDATASection(PermittedDepts));
			rootElement.appendChild(PermittedDeptsElt);
			
			Element PermissionOptionElt = doc.createElement("PermissionOption");
			// i.e PermittedUsers=admin,12333,guest

			PermissionOptionElt.appendChild(doc.createCDATASection(PermissionOption));
			rootElement.appendChild(PermissionOptionElt);
			
			Element PermittedUsersArrayElt = doc.createElement("PermittedUsersArray");
		

			PermittedUsersArrayElt.appendChild(doc.createCDATASection(PermittedUsersArray));
			rootElement.appendChild(PermittedUsersArrayElt);
			
			Element PermittedDeptsArrayElt = doc.createElement("PermittedDeptsArray");
			

			PermittedDeptsArrayElt.appendChild(doc.createCDATASection(PermittedDeptsArray));
			rootElement.appendChild(PermittedDeptsArrayElt);
			
			
			
			
			
			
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

	private void saveHighlightList(List highlightList, String token, String dkey) throws Exception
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
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, highlight.getUserId());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME, dateFormat.format(date).toString());
				/*	allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, Math.round((Double.valueOf((highlight.getParentHeight())))));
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


	private void saveHandWritingList(List highlightList, String token, String dkey) throws Exception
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

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE,"handWriting");


				Gson gson = new Gson();
				String json = gson.toJson(highlight.getHandWriting());

				xml = fillImageXml(json,token);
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
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, highlight.getUserName());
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
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, highlight.getUserId());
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


	private void saveNotes(List<Notes> noteList, String token, String dkey ) throws Exception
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
				//	srcdocs = ESDocAPI.fromRecord(clsStaticData.getServiceParamValue(serviceList.STR_CTSC, "CTSEXTDBNAME", ""), es.cls.ctsc.objects.Attachment.Table.TableName,attachmentId, ESDocAPI.RIGHT_VIEW);
				/*srcdocs = ESDocAPI.fromRecord(clsStaticData.getServiceParamValue(serviceList.STR_CTSC, "CTSEXTDBNAME", ""), "DOCUMENTS_ACL",attachmentId, ESDocAPI.RIGHT_VIEW);


				for (ESDocAPI docSrc : srcdocs)
				{
					getDoc = docSrc.getLatestRevision().getFileName(ESDocAPI.FILENAMETYPE_GETDOCS);
				}*/
				getDoc="getdocs:///DocMapCSDOCS.dPortal/"+dkey;

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.DOCURI, getDoc);
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE, tmpNote.getPage());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSX, (double) tmpNote.getX());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.POSY, (double) (tmpNote.getY()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.ZINDEX, (double)(tmpNote.getZ()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.WIDTH, (double) (tmpNote.getWidth()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.HEIGHT, (double) (tmpNote.getHeight()));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATEDBY, tmpNote.getUserId());
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.CREATION_TIME, dateFormat.format(date).toString());
				/*allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, Math.round((Double.valueOf((tmpNote.getParentHeight())))));
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, Math.round((Double.valueOf((tmpNote.getParentWidth())))));*/

				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_HEIGHT, Double.valueOf((tmpNote.getParentHeight()))  )   ;
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.PAGE_WIDTH, Double.valueOf((tmpNote.getParentWidth()))   );

				dbUtil.updateRecord(new HashtableParams(), allparams, ViewerAnnots.Table.TableName);
			}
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
	private String fillAnnotationData(Notes tmpNote)
	{
		StringWriter writer = new StringWriter();
		org.jdom.Element root = null;
		String PermittedUsers=tmpNote.getPermittedUsers();
		String PermittedDepts=tmpNote.getPermittedDepts();
		String PermissionOption=tmpNote.getPermissionOption();
		String PermittedUsersArray=tmpNote.getPermittedUsersArray();
		String PermittedDeptsArray=tmpNote.getPermittedDeptsArray();
		
		if(PermittedUsers==null)
			PermittedUsers="";
		        if(PermittedDepts==null)
			PermittedDepts="";
		        if(PermissionOption==null)
			PermissionOption="";
		
		        if(PermittedUsersArray==null)
		        	PermittedUsersArray="";
		        if(PermittedDeptsArray==null)
		        	PermittedDeptsArray="";	

		        
		        
		        try {
					JSONObject obj= GetListOfDepartmentsandUsersforSelect(PermittedUsers, PermittedDepts);
					PermittedUsersArray=(String) obj.get("carbonCopyNamesPermittedUsers");
					PermittedDeptsArray=(String) obj.get("carbonCopyNamesPermittedDepts");
					
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
		        
		
		try 
		{
			DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder docBuilder 		  = docFactory.newDocumentBuilder();

			// root elements
			org.w3c.dom.Document doc 		= docBuilder.newDocument();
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

			Element PermittedUsersElt = doc.createElement("PermittedUsers");
			// i.e PermittedUsers=admin,12333,guest

			PermittedUsersElt.appendChild(doc.createCDATASection(PermittedUsers));
			rootElement.appendChild(PermittedUsersElt);
			
			Element PermittedDeptsElt = doc.createElement("PermittedDepts");
			// i.e PermittedUsers=admin,12333,guest

			PermittedDeptsElt.appendChild(doc.createCDATASection(PermittedDepts));
			rootElement.appendChild(PermittedDeptsElt);
			

			Element PermissionOptionElt = doc.createElement("PermissionOption");
			// i.e PermittedUsers=admin,12333,guest

			PermissionOptionElt.appendChild(doc.createCDATASection(PermissionOption));
			rootElement.appendChild(PermissionOptionElt);
			
			
			Element PermittedUsersArrayElt = doc.createElement("PermittedUsersArray");
			

			PermittedUsersArrayElt.appendChild(doc.createCDATASection(PermittedUsersArray));
			rootElement.appendChild(PermittedUsersArrayElt);
			
			Element PermittedDeptsArrayElt = doc.createElement("PermittedDeptsArray");
			

			PermittedDeptsArrayElt.appendChild(doc.createCDATASection(PermittedDeptsArray));
			rootElement.appendChild(PermittedDeptsArrayElt);
			
			
			
			
			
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
			org.w3c.dom.Document doc 		= docBuilder.newDocument();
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

	public String addSignatureImageToPDF(File pdfFile, File barcodeImgFile, String dkey, Signature signature, String usercode)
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
        		docAPI.getLatestRevision().changeDocPath(docAPI.getLatestRevision().getDocURI().toString());
        		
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





	public void deleteAllannotations(String attachmentId){
		DBUtil db = null;
		ResultSet res = null;
		try{

			db = new DBUtil("dPortal");
			res = db.execQuery("Delete CSVIEWER_ANNOTS where DOCURI ='getdocs:///DocMapCSDOCS.dPortal/"+ attachmentId + "'");


		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
	}


	public TmpFile getAttachment(ESDocAPI docApi)
	{
		String fileName;
		TmpFile tmpfile 		= null;
		String noExtfileName 	= null;
		String url 				= "";
		try
		{
			fileName 			= docApi.getFile().getName();

            if (fileName.toLowerCase().endsWith(".jpg")
                    || fileName.toLowerCase().endsWith(".jpeg")
                    || fileName.toLowerCase().endsWith(".gif")
                    || fileName.toLowerCase().endsWith(".bmp")
                    || fileName.toLowerCase().endsWith(".png")
                    /*
                                                                                                                                                                           * ||
                                                                                                                                                                           * fileName.endsWith
                                                                                                                                                                           * (".xls")
                                                                                                                                                                           */)
{

       /**
       * ROY
       */
       try {
           /**
            * Common
            */
                    // resize image in point to fit A4 paper
                     BufferedImage readImage = ImageIO.read(docApi.getFile());
           double height = readImage.getHeight() * 0.75;
           double width = readImage.getWidth() * 0.75;//                                                             595 � 842
           double rateX =  595.0/width;
           double rateY = 842.0/height;
           if (rateX>rateY){
                         width=(width*rateY);
               height=(height*rateY);
           }
           else{
                         width=(width*rateX);
               height=(height*rateX);
           }
                     com.aspose.pdf.Document doc = new com.aspose.pdf.Document();
                     com.aspose.pdf.Page page = doc.getPages().add();
                     java.io.FileInputStream fs = new java.io.FileInputStream(docApi.getFile());
                     page.getPageInfo().getMargin().setBottom(0);
                     page.getPageInfo().getMargin().setTop(0);
                     page.getPageInfo().getMargin().setLeft(0);
                     page.getPageInfo().getMargin().setRight(0);                       
                    // Set coordinates
                    int lowerLeftX = 0;
                    int lowerLeftY = 0;
                    int upperRightX = 595;
                    int upperRightY = 842;
                     com.aspose.pdf.Rectangle rectangle = new com.aspose.pdf.Rectangle(lowerLeftX, lowerLeftY, upperRightX, upperRightY);
                    // Set Page Size
                     page.setCropBox(rectangle);
                    /**
            * First Way
            */
//                 Image image1 = new Image();
//                 page.getParagraphs().add(image1);
//                 image1.setImageStream(fs);
           /**
            * Second Way
            */
                    // Add an image to the Images collection of the page resources
                     page.getResources().getImages().add(fs);
                    // Using the GSave operator: this operator saves current graphics state
                     page.getContents().add(new GSave());
                    // Create Rectangle and Matrix objects
//                 Matrix matrix = new Matrix(new double[] { rectangle.getURX() - rectangle.getLLX(), 0, 0, rectangle.getURY() - rectangle.getLLY(), rectangle.getLLX(), rectangle.getLLY() });
                     com.aspose.pdf.Matrix matrix = new com.aspose.pdf.Matrix(new double[] { width, 0, 0, height, rectangle.getLLX(), upperRightY - height });
                    // Using ConcatenateMatrix (concatenate matrix) operator: defines how image must be placed
                     page.getContents().add(new ConcatenateMatrix(matrix));
                     com.aspose.pdf.XImage ximage = page.getResources().getImages().get_Item(page.getResources().getImages().size());
                    // Using Do operator: this operator draws image
                     page.getContents().add(new Do(ximage.getName()));
                    // Using GRestore operator: this operator restores graphics state
                     page.getContents().add(new GRestore());
                    /**
            * Common
            */
                    // Save
                     noExtfileName   = docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
                    tmpfile               = TmpFile.createNew(noExtfileName, ".pdf", true);
                     doc.save(tmpfile.getFileObject().getAbsolutePath());
                     doc.dispose();
                   // Close image stream
                    fs.close();
       } catch (Exception e) {
       }
       
//   noExtfileName   = docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
//   tmpfile               = TmpFile.createNew(noExtfileName, ".pdf", true);
       
//    doc.save(tmpfile.getFileObject().getAbsolutePath());
//   doc.dispose();
}else if(fileName.toLowerCase().endsWith(".tiff") 
                    || fileName.toLowerCase().endsWith(".tif")){

            /*noExtfileName   = docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
                  tmpfile               = TmpFile.createNew(noExtfileName, ".pdf", true);
                  	
            	File pdfFile = new File(tmpfile.getFileObject().getAbsolutePath());
    		    try
    		    {
    		    	com.itextpdf.text.pdf.RandomAccessFileOrArray myTiffFile = new com.itextpdf.text.pdf.RandomAccessFileOrArray(docApi.getFile().getCanonicalPath());
    		        // Find number of images in Tiff file
    		        int numberOfPages = com.itextpdf.text.pdf.codec.TiffImage.getNumberOfPages(myTiffFile);
    		        com.itextpdf.text.Document TifftoPDF = new  com.itextpdf.text.Document();
    		        com.itextpdf.text.pdf.PdfWriter pdfWriter = com.itextpdf.text.pdf.PdfWriter.getInstance(TifftoPDF, new FileOutputStream(pdfFile));
    		        pdfWriter.setStrictImageSequence(true);
    		        TifftoPDF.open();
    		        com.itextpdf.text.Image tempImage;
    		        // Run a for loop to extract images from Tiff file
    		        // into a Image object and add to PDF recursively
    		        for (int i = 1; i <= numberOfPages; i++) {
    		 
    		            tempImage = com.itextpdf.text.pdf.codec.TiffImage.getTiffImage(myTiffFile, i);
    		            com.itextpdf.text.Rectangle pageSize = new com.itextpdf.text.Rectangle(tempImage.getWidth(), tempImage.getHeight());
    		            TifftoPDF.setPageSize(pageSize);
    		            TifftoPDF.newPage();
    		            TifftoPDF.add(tempImage);
    		        }
    		        TifftoPDF.close();
    		    }
    		    catch(Exception ex)
    		    {
    		        ex.printStackTrace();
    		    }*/
            	
       
	// Instantiate Document Object
	Document doc = new Document();
	// Add a page to pages collection of document
	Page page = doc.getPages().add();
	// Load the source image file to Stream object
	java.io.FileInputStream fs = new java.io.FileInputStream(docApi.getFile());
	// Set margins so image will fit, etc.
	page.getPageInfo().getMargin().setBottom(0);
	page.getPageInfo().getMargin().setTop(0);
	page.getPageInfo().getMargin().setLeft(0);
	page.getPageInfo().getMargin().setRight(0);
	page.setCropBox(new com.aspose.pdf.Rectangle(0, 0, 400, 400));
	// Create an image object
	com.aspose.pdf.Image image1 = new com.aspose.pdf.Image();
	// Add the image into paragraphs collection of the section
	page.getParagraphs().add(image1);
	// Set the image file stream
	image1.setImageStream(fs);
	// Save resultant PDF file
	noExtfileName 	= fileName.substring(0,fileName.indexOf("."));
	tmpfile 		= TmpFile.createNew(noExtfileName, ".pdf", true);
	
//	attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());
	doc.save(tmpfile.getFileObject().getAbsolutePath());
	doc.dispose();
	
            } else if (fileName.toLowerCase().endsWith(".docs")
					|| fileName.toLowerCase().endsWith(".docx")
					|| fileName.toLowerCase().endsWith(".doc"))
			{
				com.aspose.words.Document wordDocument 	= new com.aspose.words.Document(docApi.getFile().getPath());
				noExtfileName 							= docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile 								= TmpFile.createNew(noExtfileName, ".pdf", true);

				//				attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());
				wordDocument.save(tmpfile.getFileObject().getPath());
			} 
			else if (fileName.toLowerCase().endsWith(".xlsx"))
			{
				com.aspose.cells.Workbook excelDocument = new com.aspose.cells.Workbook(docApi.getFile().getPath());
				noExtfileName 							= docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));

				//				attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());

				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);

				excelDocument.save(tmpfile.getFileObject().getPath());
			} 
			else if (fileName.toLowerCase().endsWith(".pdf"))
			{
				//				com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(docApi.getFile().getPath());
				//				noExtfileName 						= docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
				//				tmpfile 							= TmpFile.createNew(noExtfileName, ".pdf", true);
				//				
				////				attachmentVO.setStatus(AttachmentStatus.ALL.ordinal());
				//				pdfDocument.save(tmpfile.getFileObject().getPath());

			} 
			/*else if(fileName.toLowerCase().endsWith(".dwg"))
			{
				String exportedFile = AutoCadFilesConversion.dwgToPdf(docApi.getFile().getPath());
				tmpfile = TmpFile.createWith(exportedFile);
			} 
			else if(fileName.toLowerCase().endsWith(".dwf"))
			{
					String exportedFile = AutoCadFilesConversion.dwfToPdf(docApi.getFile().getPath());
					tmpfile = TmpFile.createWith(exportedFile);
			} */
			


		} 
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return tmpfile;
	}





	public Map getAnnotations(HttpServletRequest request, int attachmentId,String filePath, String token,int folderId,String ctsDepartmentID,String ctsUserId) throws SQLException, Exception
	{

		DBUtil db 			= null;
		String sql 			= "";
		ResultSet rs 		= null;
		// List ctsAttachDkey = new ArrayList();
		List csdocsDkey 	= new ArrayList();
		String type 		= null;
		int signNumb 		= 0;
		List Notes 			= new ArrayList();
		List Highlights 	= new ArrayList();
		List Signatures 	= new ArrayList();
		Map notesMap 		= new HashMap();
		Map annotMap 		= new HashMap();
		Map highlightsMap 	= new HashMap();
		Map signatureMap 	= new HashMap();

		double tmpWidth;
		double tmpHeight;
		double tmpX;
		double tmpY;
		double tmpPageWidth;
		double tmpPageHeight;
		/*System.out.println("fileNamefileNamefileNamefileNamefileNamev:  "+fileName);
		System.out.println("filePathfilePathfilePathfilePath:  "+filePath);
		System.out.println("tokentoken:  "+token);*/
		// System.out.println("attachmentIdattachmentId:  "+attachmentId);
		Map tmpPosMap 					= null;
		Map<String, Object> annotsPos 	= null;

		Map<String,Object> annotationsResult = new HashMap<String,Object>();
		ObjectMapper objectMapper = new ObjectMapper();
		try
		{
			db 			= new DBUtil();
			//	sql 		= "select dkey from ioms_momra." + Attachment.Table.TableName+ " where " + Attachment.Table.FOLDERID + " = " + folderId;//CTS_ATTACHMENT
			//	rs 			= db.execQuery(sql);
			csdocsDkey 	= new ArrayList();
			Highlights 	= new ArrayList();
			//sql 		= "select dkey from csdocs where recordkey = " + folderId+ " AND TABLENAME = 'DOCUMENTS' and current_version = 'true'";
			//rs 			= db.execQuery(sql);
			int k 		= 100;
			//while (rs != null && rs.next())
			//{
			//	csdocsDkey.add(rs.getString("dkey"));
			//}
			//for (int j = 0; j < csdocsDkey.size(); j++)
			//{
			signatureMap 	= new HashMap();
			highlightsMap 	= new HashMap();
			notesMap 		= new HashMap();
			annotsPos 		= new HashMap();
			tmpPosMap 		= new HashMap();
			sql 			="select * from csviewer_annots where DOCURI ='getdocs:///DocMapCSDOCS.dPortal/"+ attachmentId + "'"+" order by page, case when createdby <>  '"+token+"' then 1 else 5 end";
			//	sql 			= "select * from CSVIEWER_ANNOTS where DOCURI like '%"+ attachmentId + "'";//csdocsDkey.get(j)
			rs 				= db.execQuery(sql);
			while (rs != null && rs.next())
			{


				highlightsMap 	= new HashMap<>();
				notesMap 		= new HashMap<>();
				k 				= k + 100;
				annotMap 		= new HashMap();
				type 			= rs.getString("type");
				tmpWidth 		= rs.getDouble("Width");
				tmpHeight 		= rs.getDouble("Height");
				tmpX 			= rs.getDouble("POSX");
				tmpY 			= rs.getDouble("POSY");
				tmpPageWidth 	= rs.getDouble("PAGE_WIDTH");
				tmpPageHeight 	= rs.getDouble("PAGE_HEIGHT");

				tmpPosMap.put("tmpWidth", tmpWidth);
				tmpPosMap.put("tmpHeight", tmpHeight);
				tmpPosMap.put("tmpX", tmpX);
				tmpPosMap.put("tmpY", tmpY);
				tmpPosMap.put("type", type);
				tmpPosMap.put("tmpPageWidth", tmpPageWidth);
				tmpPosMap.put("tmpPageHeight", tmpPageHeight);
				tmpPosMap.put("FilePath", filePath);

				System.out.println("Page number: "+rs.getString("PAGE")+" Type: "+type+" UserNAme: "+rs.getString("CREATEDBY"));
				annotsPos = annotationsCalculations(tmpPosMap);



				if (type.equals("handWritingMoveable"))
				{
					annotMap.put("Id", Integer.parseInt(rs.getString("dkey")));
					annotMap.put("Type", 27);
					annotMap.put("Created", true);
					annotMap.put("Height", annotsPos.get("Height"));
					annotMap.put("Page",rs.getString("Page"));
					annotMap.put("X", annotsPos.get("X"));
					annotMap.put("Y", annotsPos.get("Y"));
					annotMap.put("Width", annotsPos.get("Width"));
					annotMap.put("ParentWidth", rs.getString("Page_WIDTH"));
					annotMap.put("ParentHeight", rs.getString("Page_HEIGHT"));
					/*annotMap.put("Text", "");*/
					annotMap.put("UserId", rs.getString("createdby"));
					Clob dsdsd=rs.getClob("ANNOTATION_DATA");
					String handWritingImageByte = "";
					if(dsdsd!=null){
						StringBuilder str = new StringBuilder();
						String strng;
						BufferedReader bufferRead = new BufferedReader(dsdsd.getCharacterStream());

						while ((strng=bufferRead.readLine())!=null)
							str.append(strng);


						List<org.jdom.Element> eltTree = getXMLElements(str.toString(), "image");

						for (int z = 0; z < eltTree.size(); z++)
						{
							handWritingImageByte=eltTree.get(z).getValue();//annotMap.put("HandWriting", eltTree.get(z).getValue());
						}



						annotMap.put("handWritingImageByte", handWritingImageByte);
						annotMap.put("ImageByte", "");
					}
					annotMap.put("ImageName", "");
					annotMap.put("Hidden", false);

					String creatingUser = rs.getString("createdby");
					annotMap.put("Readonly", !creatingUser.equalsIgnoreCase(token));//!creatingUser.equalsIgnoreCase(token)


				}else if (type.equals("handWriting"))
				{
					annotMap.put("Id", Integer.parseInt(rs.getString("dkey")));
					annotMap.put("Type", 26);
					annotMap.put("Height", annotsPos.get("Height"));
					annotMap.put("Page",rs.getString("Page"));
					annotMap.put("X", annotsPos.get("X"));
					annotMap.put("Y", annotsPos.get("Y"));
					annotMap.put("Width", annotsPos.get("Width"));
					annotMap.put("ParentWidth", rs.getString("Page_WIDTH"));
					annotMap.put("ParentHeight", rs.getString("Page_HEIGHT"));
					/*annotMap.put("Text", "");*/
					annotMap.put("UserId", rs.getString("createdby"));
					annotMap.put("UserName", rs.getString("createdby"));
					Clob dsdsd=rs.getClob("ANNOTATION_DATA");
					if(dsdsd!=null){
						StringBuilder str = new StringBuilder();
						String strng;
						BufferedReader bufferRead = new BufferedReader(dsdsd.getCharacterStream());

						while ((strng=bufferRead.readLine())!=null)
							str.append(strng);


						List<org.jdom.Element> eltTree = getXMLElements(str.toString(), "image");
						Object handWriting = null;
						for (int z = 0; z < eltTree.size(); z++)
						{
							handWriting=eltTree.get(z).getValue();//annotMap.put("HandWriting", eltTree.get(z).getValue());
						}

						Gson gson = new Gson();
						String json = gson.toJson(handWriting);

						annotMap.put("HandWriting", json);
						annotMap.put("ImageByte", "");
					}
					annotMap.put("ImageName", "");
					annotMap.put("Hidden", false);

					String creatingUser = rs.getString("createdby");
					annotMap.put("Readonly", !creatingUser.equalsIgnoreCase(token));


				}else if (type.equals("highlight"))
				{
					annotMap.put("Id", Integer.parseInt(rs.getString("dkey")));
					annotMap.put("Type", 2);
					annotMap.put("Height", annotsPos.get("Height"));
					annotMap.put("Page",rs.getString("Page"));
					annotMap.put("X", annotsPos.get("X"));
					annotMap.put("Y", annotsPos.get("Y"));
					annotMap.put("Width", annotsPos.get("Width"));
					annotMap.put("ParentWidth", rs.getString("Page_WIDTH"));
					annotMap.put("ParentHeight", rs.getString("Page_HEIGHT"));
					/*annotMap.put("Text", "");*/
					annotMap.put("UserId", rs.getString("createdby"));
					Clob dsdsd=rs.getClob("ANNOTATION_DATA");
					if(dsdsd!=null){
						StringBuilder str = new StringBuilder();
						String strng;
						BufferedReader bufferRead = new BufferedReader(dsdsd.getCharacterStream());

						while ((strng=bufferRead.readLine())!=null)
							str.append(strng);


						List<org.jdom.Element> eltTree = getXMLElements(str.toString(), "image");
						String imageBytes = null;
						for (int z = 0; z < eltTree.size(); z++)
						{
							imageBytes = eltTree.get(z).getValue();
						}
						annotMap.put("ImageByte", imageBytes);
					}
					annotMap.put("ImageName", "apps/pdfjs/web/AnnotationImages/"+"Highlight.png");
					annotMap.put("Hidden", false);

					String creatingUser = rs.getString("createdby");
					annotMap.put("Readonly", !creatingUser.equalsIgnoreCase(token));


				} 
				else if (type.equals("text"))
				{
					annotMap.put("Id", Integer.parseInt(rs.getString("dkey")));
					annotMap.put("Type", 3);
					annotMap.put("Height", annotsPos.get("Height"));
					annotMap.put("Page",rs.getString("Page"));
					annotMap.put("X", annotsPos.get("X"));
					annotMap.put("Y", annotsPos.get("Y"));
					annotMap.put("Width", annotsPos.get("Width"));
					annotMap.put("ParentWidth", rs.getString("Page_WIDTH"));
					annotMap.put("ParentHeight", rs.getString("Page_HEIGHT"));
					/*annotMap.put("Text", "");*/

					annotMap.put("UserId", rs.getString("createdby"));
					Clob dsdsd=rs.getClob("ANNOTATION_DATA");

					StringBuilder str = new StringBuilder();
					String strng;
					BufferedReader bufferRead = new BufferedReader(dsdsd.getCharacterStream());

					while ((strng=bufferRead.readLine())!=null)
						str.append(strng);



					List<org.jdom.Element> eltTree = getXMLElements(str.toString(), "text");
					String text = null;
					for (int z = 0; z < eltTree.size(); z++)
					{
						text = eltTree.get(z).getValue();
					}
					annotMap.put("ImageByte", "");
					annotMap.put("ImageName", "");
					
					String creatingUser = rs.getString("createdby");
					
					
					
					List<org.jdom.Element> PermittedUsersElt = getXMLElements(str.toString(), "PermittedUsers");
					String PermittedUsers = null;
					for (int z = 0; z < PermittedUsersElt.size(); z++)
					{
						PermittedUsers = PermittedUsersElt.get(z).getValue();
					}

					annotMap.put("PermittedUsers", PermittedUsers);
					
					String[] PermittedUsersArray=null;
					boolean founduser =false;
					if(PermittedUsers==null){

					}else{
						PermittedUsersArray = PermittedUsers.split(",");
						founduser = Arrays.asList( PermittedUsersArray ).contains( ctsUserId );
					}
					
					List<org.jdom.Element> PermittedDeptsElt = getXMLElements(str.toString(), "PermittedDepts");
					String PermittedDepts = null;
					for (int z = 0; z < PermittedDeptsElt.size(); z++)
					{
						PermittedDepts = PermittedDeptsElt.get(z).getValue();
					}

					annotMap.put("PermittedDepts", PermittedDepts);
					

					
					String[] PermittedDeptsArray=null;
					boolean foundDept=false;
					if(PermittedDepts==null){

					}else{
						PermittedDeptsArray = PermittedDepts.split(",");
						foundDept = Arrays.asList( PermittedDeptsArray ).contains( ctsDepartmentID );
					}
					
					
					

					List<org.jdom.Element> PermissionOptionElt = getXMLElements(str.toString(), "PermissionOption");
					String PermissionOption = null;
					for (int z = 0; z < PermissionOptionElt.size(); z++)
					{
						PermissionOption = PermissionOptionElt.get(z).getValue();
					}

					annotMap.put("PermissionOption", PermissionOption);
					
					
					
				
					List<org.jdom.Element> PermittedUsersArrayElt = getXMLElements(str.toString(), "PermittedUsersArray");
					String PermittedUsersArrayList = null;
					for (int z = 0; z < PermittedUsersArrayElt.size(); z++)
					{
						PermittedUsersArrayList = PermittedUsersArrayElt.get(z).getValue();
					}

					annotMap.put("PermittedUsersArray", PermittedUsersArrayList);
					
					
					
					

					List<org.jdom.Element> PermittedDeptsArrayElt = getXMLElements(str.toString(), "PermittedDeptsArray");
					String PermittedDeptsArrayList = null;
					for (int z = 0; z < PermittedDeptsArrayElt.size(); z++)
					{
						PermittedDeptsArrayList = PermittedDeptsArrayElt.get(z).getValue();
					}

					annotMap.put("PermittedDeptsArray", PermittedDeptsArrayList);
					
					
					
					
					
					
					
					
					
					
					
					
					boolean HiddenOnlyy=true;
					
					if(PermissionOption == null) PermissionOption = "";
					if(PermissionOption.equals("all") || PermissionOption.isEmpty()){
						
						HiddenOnlyy=false;
						
						
						
					}else if(PermissionOption.equals("pagePermissionEveryoneExcept")){
						
						if(founduser || foundDept){
						
							HiddenOnlyy=true;
						}
					}else if(PermissionOption.equals("pagePermissionNooneExcept")){
						
						if(founduser || foundDept){
						
							HiddenOnlyy=false;
						}
					}
					
					
					if(creatingUser.equalsIgnoreCase(token) ){

						HiddenOnlyy=false;
					}

					annotMap.put("Hidden", HiddenOnlyy);
					
					
					
					annotMap.put("Readonly", !creatingUser.equalsIgnoreCase(token));
					getNotesText(annotMap, str.toString());

				} else if (type.equals("image") )
				{
					annotMap.put("Id", rs.getString("dkey"));
					annotMap.put("Type", "1");
					annotMap.put("Page", rs.getString("Page"));
					annotMap.put("X", annotsPos.get("X"));
					annotMap.put("Y", annotsPos.get("Y"));
					annotMap.put("Width", annotsPos.get("Width"));
					annotMap.put("Height", annotsPos.get("Height"));
					annotMap.put("ParentWidth", rs.getString("Page_WIDTH"));
					annotMap.put("ParentHeight", rs.getString("Page_HEIGHT"));
					/*annotMap.put("Text", "");*/
					annotMap.put("UserId", rs.getString("createdby"));
					Clob dsdsd=rs.getClob("ANNOTATION_DATA");

					StringBuilder str = new StringBuilder();
					String strng;
					BufferedReader bufferRead = new BufferedReader(dsdsd.getCharacterStream());

					while ((strng=bufferRead.readLine())!=null)
						str.append(strng);


					List<org.jdom.Element> eltTree = getXMLElements(str.toString(), "imageBytes");
					String imageBytes = null;
					for (int z = 0; z < eltTree.size(); z++)
					{
						imageBytes = eltTree.get(z).getValue();
					}
					imageBytes = imageBytes.replaceAll("\r", "").replaceAll("\n", "").replaceAll("\t", "");

					List<org.jdom.Element> imageNameElt = getXMLElements(str.toString(), "image");
					String imageName = null;
					for (int z = 0; z < imageNameElt.size(); z++)
					{
						imageName = imageNameElt.get(z).getValue();
					}

					annotMap.put("ImageByte", imageBytes);

					if(imageName.isEmpty() || imageName.equals("")){

						annotMap.put("ImageName",imageName);
					}else{
						
							annotMap.put("ImageName", "apps/pdfjs/web/AnnotationImages/"+imageName+".png");
						//annotMap.put("ImageName",imageName);
					}

				//	annotMap.put("Hidden", false);
					
					

					String creatingUser = rs.getString("createdby");
					if(imageName.contains("Hide")){
						
					
						
						List<org.jdom.Element> PermittedUsersElt = getXMLElements(str.toString(), "PermittedUsers");
						String PermittedUsers = null;
						for (int z = 0; z < PermittedUsersElt.size(); z++)
						{
							PermittedUsers = PermittedUsersElt.get(z).getValue();
						}

						annotMap.put("PermittedUsers", PermittedUsers);
						
						String[] PermittedUsersArray=null;
						boolean founduser =false;
						if(PermittedUsers==null){

						}else{
							PermittedUsersArray = PermittedUsers.split(",");
							founduser = Arrays.asList( PermittedUsersArray ).contains( ctsUserId );
						}
						
						List<org.jdom.Element> PermittedDeptsElt = getXMLElements(str.toString(), "PermittedDepts");
						String PermittedDepts = null;
						for (int z = 0; z < PermittedDeptsElt.size(); z++)
						{
							PermittedDepts = PermittedDeptsElt.get(z).getValue();
						}

						annotMap.put("PermittedDepts", PermittedDepts);
						

						
						String[] PermittedDeptsArray=null;
						boolean foundDept=false;
						if(PermittedDepts==null){

						}else{
							PermittedDeptsArray = PermittedDepts.split(",");
							foundDept = Arrays.asList( PermittedDeptsArray ).contains( ctsDepartmentID );
						}
						
						
						

						List<org.jdom.Element> PermissionOptionElt = getXMLElements(str.toString(), "PermissionOption");
						String PermissionOption = null;
						for (int z = 0; z < PermissionOptionElt.size(); z++)
						{
							PermissionOption = PermissionOptionElt.get(z).getValue();
						}

						annotMap.put("PermissionOption", PermissionOption);
						
						
						
						List<org.jdom.Element> PermittedUsersArrayElt = getXMLElements(str.toString(), "PermittedUsersArray");
						String PermittedUsersArrayList = null;
						for (int z = 0; z < PermittedUsersArrayElt.size(); z++)
						{
							PermittedUsersArrayList = PermittedUsersArrayElt.get(z).getValue();
						}

						annotMap.put("PermittedUsersArray", PermittedUsersArrayList);
						
						
						
						

						List<org.jdom.Element> PermittedDeptsArrayElt = getXMLElements(str.toString(), "PermittedDeptsArray");
						String PermittedDeptsArrayList = null;
						for (int z = 0; z < PermittedDeptsArrayElt.size(); z++)
						{
							PermittedDeptsArrayList = PermittedDeptsArrayElt.get(z).getValue();
						}

						annotMap.put("PermittedDeptsArray", PermittedDeptsArrayList);
						
						
						
						
						
						
						boolean HiddenOnlyy=false;
						
						if(PermissionOption != null){
						if(PermissionOption.equals("all") || PermissionOption.isEmpty()){
							
							HiddenOnlyy=false;
							
							
							
						}else if(PermissionOption.equals("pagePermissionEveryoneExcept")){
							
							if(founduser || foundDept){
							
								HiddenOnlyy=true;
							}
						}else if(PermissionOption.equals("pagePermissionNooneExcept")){
							
							if(founduser || foundDept){
							
								HiddenOnlyy=false;
							}
						}
					}
						
						if(creatingUser.equalsIgnoreCase(token) ){

							HiddenOnlyy=false;
						}

						annotMap.put("Hidden", HiddenOnlyy);
						
						
						
					

						
					}else{
						annotMap.put("Hidden", false);
					}
					
					
					
					
					annotMap.put("Readonly", !creatingUser.equalsIgnoreCase(token));
				}
				else
				{
					if (type.equals("barcode") )
					{
						annotMap.put("Id", rs.getString("dkey"));
						annotMap.put("Type", "9");
						annotMap.put("Page", rs.getString("Page"));
						annotMap.put("X", annotsPos.get("X"));
						annotMap.put("Y", annotsPos.get("Y"));
						annotMap.put("Width", annotsPos.get("Width"));
						annotMap.put("Height", annotsPos.get("Height"));
						annotMap.put("ParentWidth", rs.getString("Page_WIDTH"));
						annotMap.put("ParentHeight", rs.getString("Page_HEIGHT"));
						/*annotMap.put("Text", "");*/
						annotMap.put("UserId", rs.getString("createdby"));
						Clob dsdsd=rs.getClob("ANNOTATION_DATA");

						StringBuilder str = new StringBuilder();
						String strng;
						BufferedReader bufferRead = new BufferedReader(dsdsd.getCharacterStream());

						while ((strng=bufferRead.readLine())!=null)
							str.append(strng);


						List<org.jdom.Element> eltTree = getXMLElements(str.toString(), "imageBytes");
						String imageBytes = null;
						for (int z = 0; z < eltTree.size(); z++)
						{
							imageBytes = eltTree.get(z).getValue();
						}
						imageBytes = imageBytes.replaceAll("\r", "").replaceAll("\n", "").replaceAll("\t", "");

						List<org.jdom.Element> imageNameElt = getXMLElements(str.toString(), "image");
						String imageName = null;
						for (int z = 0; z < imageNameElt.size(); z++)
						{
							imageName = imageNameElt.get(z).getValue();
						}

					
						annotMap.put("ImageByte", imageBytes);

						if(imageName.isEmpty() || imageName.equals("")){

							annotMap.put("ImageName",imageName);
						}else{
							
								annotMap.put("ImageName", getbarcodeImage(folderId+""));
							
						}

						annotMap.put("Hidden", false);

					



						String creatingUser = rs.getString("createdby");
						boolean readOnlyy=true;
						if(creatingUser.equalsIgnoreCase(token) ){

							readOnlyy=false;
						}

						annotMap.put("Readonly", readOnlyy);
					}
				}

				List annotsPerPage = new ArrayList();
				if(annotationsResult.get("'" + rs.getString("Page")+ "'") != null)
				{
					annotsPerPage = (List)annotationsResult.get("'" + rs.getString("Page")+ "'");
				}
				annotsPerPage.add(annotMap);
				annotationsResult.put("'" + rs.getString("Page")+ "'", annotsPerPage);
			}
			/*}*/
			// extractSignatureFromPDFImage(path,Signatures,attachmentId);
			//exctractSign(filePath, Signatures, attachmentId, request);

			/*annotHash.put("Highlights", Highlights);
			annotHash.put("Notes", Notes);
			annotHash.put("Signatures", Signatures);
			annotHash.put("PageInfo", null);*/
		} 
		catch (SQLException e)
		{
			e.printStackTrace();
		} 
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return annotationsResult;
	}








	private Map annotationsCalculations(Map<String, Object> tmpPosMap)
	{
		Map annotsPos = new HashMap();
		double X;
		double Y;
		double width;
		double height;

		double pageHeight 					= Double.valueOf(tmpPosMap.get("tmpPageHeight").toString());
		double pageWidth 					= Double.valueOf(tmpPosMap.get("tmpPageWidth").toString());

		width = (Double) tmpPosMap.get("tmpWidth") / pageWidth;
		height = (Double) tmpPosMap.get("tmpHeight") / pageHeight;
		X = (Double) tmpPosMap.get("tmpX") / pageWidth;
		Y = (Double) tmpPosMap.get("tmpY") / pageHeight;
		annotsPos.put("X",X);
		annotsPos.put("Y", Y);
		annotsPos.put("Width", width);
		annotsPos.put("Height", height);

		return annotsPos;
	}

	protected List<org.jdom.Element> getXMLElements(String strXML, String rootElt) throws JDOMException, IOException 
	{
		SAXBuilder builder  = new SAXBuilder();
		org.jdom.Document doc	    = builder.build(new StringReader(strXML));
		org.jdom.Element rootElement = doc.getRootElement();
		List<org.jdom.Element> fld   = rootElement.getChildren(rootElt);
		return fld;
	}
	private void getNotesText(Map notesMap, String string)
	{
		try
		{
			List<org.jdom.Element> eltTree = getXMLElements(string, "text");

			for (int z = 0; z < eltTree.size(); z++)
			{
				notesMap.put("Text", eltTree.get(z).getValue());
			}
		} 
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}


	public byte[] convertTextToImage(String text,float absheight,float abswidth,String filePathtemp,float ratioo){


		byte[] imageInByte =null;
		/*
	           Because font metrics is based on a graphics context, we need to create
	           a small, temporary image so we can ascertain the width and height
	           of the final image
		 */
		System.out.println("Ratiooooooooooooooooooooooooooooooooo: "+ratioo);
		int dds=Math.round(15*ratioo);
		BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = img.createGraphics();
		Font font = new Font("Arial", Font.PLAIN, dds);
		g2d.setFont(font);
		FontMetrics fm = g2d.getFontMetrics();
		int width = Math.round(abswidth);//fm.stringWidth(text);
		int height = Math.round(absheight);//fm.getHeight();
		System.out.println("zzzzzzzzzzzzzzzzzzzzzzzzzzxxxxxx");
		g2d.dispose();

		img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		g2d = img.createGraphics();
		g2d.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
		g2d.setRenderingHint(RenderingHints.KEY_DITHERING, RenderingHints.VALUE_DITHER_ENABLE);
		g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		g2d.setFont(font);
		fm = g2d.getFontMetrics();
		g2d.setColor(Color.BLACK);
		g2d.setBackground(Color.YELLOW);
		System.out.println("Widthhhhhhhhhhhh: "+width);

		int y=29;
		int j=0;
		for (String line : text.split("\n")){
			//   g.drawString(line, x, y += g2d.getFontMetrics().getHeight());
			//if(j==0){
			//	g2d.drawString(line, 0,  y );

			if(fm.stringWidth(line) < width) {
				g2d.drawString(line, 0,  y );
				System.out.println("1Drawinggggggggg: "+line);
			}else{



				String[] words = line.split(" ");//.split("(?!^)");
				String currentLine = words[0];
				for(int i = 1; i < words.length; i++) {
					if(fm.stringWidth(currentLine+words[i]) < width) {
						currentLine +=" "+ words[i];
					} else {
						g2d.drawString(currentLine, 0, y);
						System.out.println("2Drawinggggggggg: "+currentLine);
						y += fm.getHeight()+5;
						currentLine = words[i];
					}
				}

				if(currentLine.trim().length() > 0) {
					g2d.drawString(currentLine, 0, y);
					System.out.println("3Drawinggggggggg: "+currentLine);
				}

			}


			//}else{
			//g2d.drawString(line, 0,  y += g2d.getFontMetrics().getHeight());


			//	}


			y += fm.getHeight();

			j++;
		}

		//  g2d.drawString(text, 0, 29);
		g2d.dispose();
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write( img, "png", baos );
			baos.flush();

			imageInByte = baos.toByteArray();
			baos.close();
			// bis.close();


			//  ImageIO.write(img, "png", new File(filePathtemp,"Text.png"));
		} catch (IOException ex) {
			ex.printStackTrace();
		}

		return imageInByte;









	}



	public JSONArray getAllSignaturesES(String sUserCode) throws SQLException, Exception {
		JSONArray jsonAllSignatures = new JSONArray();
		JSONObject jsonSignature = null;
		//SignatureDBStore dbStore = new SignatureDBStore();
		String dsds=CurrentESSession.getUserCode();
		SignatureDBStore dbStore = new SignatureDBStore();
		List<SignatureDBObj> signatures = dbStore.getUserSignatures(sUserCode);
		for (SignatureDBObj item : signatures) {
			try{
			ESDocAPI docApi = new ESDocAPI(item.getImageURI().toString());
			jsonSignature = new JSONObject();
			jsonSignature.put("Url", "");
		
			jsonSignature.put("imageBase64", cmd_getsignaturedata(item.getdKey()));
			jsonSignature.put("Id", item.getdKey());
			jsonSignature.put("Name", item.getName());
			jsonSignature.put("KeyStorePassword", item.getKeyStorePassword());
			jsonSignature.put("Pin", item.getPin());
			jsonSignature.put("SignType", item.getSignType());
			jsonSignature.put("AnnotationWidth", "400");
			jsonSignature.put("AnnotationHeight", "200");
			jsonSignature.put("floatPositionX", "0");
			jsonSignature.put("floatPositionY", "0");
			jsonSignature.put("OriginalImageHeight", "400");
			jsonSignature.put("OriginalImageWidth", "400");
			jsonAllSignatures.put(jsonSignature);
			}catch (Exception e) {
				e.printStackTrace();
			}
		}

		return jsonAllSignatures;
	}
	
	public JSONArray getAllSignaturesWithoutStamps(String sUserCode) throws SQLException, Exception {
		JSONArray jsonAllSignatures = new JSONArray();
		JSONObject jsonSignature = null;
		//SignatureDBStore dbStore = new SignatureDBStore();
		String dsds=CurrentESSession.getUserCode();
		SignatureDBStore dbStore = new SignatureDBStore();
		List<SignatureDBObj> signatures = dbStore.getUserSignatures(sUserCode);
		for (SignatureDBObj item : signatures) {
			try{
				if(item.getSignType().equalsIgnoreCase("signature"))
				{
					ESDocAPI docApi = new ESDocAPI(item.getImageURI().toString());
					jsonSignature = new JSONObject();
					jsonSignature.put("Url", "");
				
					jsonSignature.put("imageBase64", cmd_getsignaturedata(item.getdKey()));
					jsonSignature.put("Id", item.getdKey());
					jsonSignature.put("Name", item.getName());
					jsonSignature.put("KeyStorePassword", item.getKeyStorePassword());
					jsonSignature.put("Pin", item.getPin());
					jsonSignature.put("SignType", item.getSignType());
					jsonSignature.put("AnnotationWidth", "400");
					jsonSignature.put("AnnotationHeight", "200");
					jsonSignature.put("floatPositionX", "0");
					jsonSignature.put("floatPositionY", "0");
					jsonSignature.put("OriginalImageHeight", "400");
					jsonSignature.put("OriginalImageWidth", "400");
					jsonAllSignatures.put(jsonSignature);
				}
			}catch (Exception e) {
				e.printStackTrace();
			}
		}

		return jsonAllSignatures;
	}

	public String cmd_getsignaturedata(String signatureId) throws Exception {
		SignatureDBStore dbStore = new SignatureDBStore();
		ESDocRecord signatureRecord = new ESDocRecord(clsStaticData.dPortalDBName, "CSSIGN", signatureId);
		SignatureDBObj signature = dbStore.getSignatureById(signatureRecord);
		BufferedImage image = ImageIO.read(signature.getImageURI().getFileObject());
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "png", baos);
		baos.flush();
		byte[] imageInByte = baos.toByteArray();
		baos.close();
		return Base64Utils.encode(imageInByte);
	}

	public List<SignatureDBObj> getUserSignatures(String userCode) throws Exception {
		DBUtil db = null;
		ResultSet rc = null;
		List<SignatureDBObj> signatures = new ArrayList<SignatureDBObj>();
		String prePath="";
		try {
			db = new DBUtil();
			rc = db.execQuery("select * from " + this.SIGNCERTIFICATE_TABLE_NAME + " WHERE USERCODE = '" + userCode + "'order by dkey asc");

			while (rc.next()) {
				String recordKey = Integer.toString(rc.getInt("DKEY"));

				SignatureDBObj obj = new SignatureDBObj();
				obj.setdKey(recordKey);
				obj.setTitle(rc.getString("TITLE"));
				obj.setShowTitle(Boolean.parseBoolean(rc.getString("SHOWTITLE")));
				obj.setName(rc.getString("NAME"));
				obj.setPath(rc.getString("PATH"));
				obj.setPin(rc.getString("PIN"));
				obj.setKeyStorePassword(rc.getString("KEYSTORE_PASS"));
				//AEM (Setting permanent path)
				//D:/webServer/tomcat7/temp/01247b8638efbe524d57d3623cd2a3138210daf1f43420d20739151de734d9a0/sign1.png
				if(rc.getString("PATH").contains("temp"))
				{
					prePath="";
					prePath="signatures"+rc.getString("PATH").split("temp")[1];

				}


				/*String[] permanentPathArray = rc.getString("PATH").split("/");
                String permanentPath = "signatures/" + permanentPathArray[1] + "/" + permanentPathArray[2];
                obj.setPermanentPath(permanentPath);*/
				obj.setPermanentPath(rc.getString("PATH"));

				ESDocAPI[] attachments = ESDocAPI.fromRecord(clsStaticData.dPortalDBName, this.SIGNCERTIFICATE_TABLE_NAME, recordKey, ESDocRevisionRights.RIGHT_VIEW);
//				if (attachments.length >= 1) {
//					// TODO: check if there is a better way to know which
//					// attachment is it
					for (ESDocAPI item : attachments) {
						ESDocRevision rev = item.getLatestRevision();
						if (rev.getDescription().equals(this.ATTACHMENT_DESC_SIGNATURE)) {
							obj.setImageURI(URISolver.resolve(item.getLatestRevision().getFileName(ESDocConstants.FILENAMETYPE_GETDOCS)));
							signatures.add(obj);
							break;
						}
					}

//				}

			}
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rc);
		}

		return signatures;
	}

	public JSONArray getAllUsersList(){



		DBUtil db     = null;
		ResultSet res = null;
		DBUtil dbUtil = null;

		JSONArray jsonAllUsers = new JSONArray();


		try
		{
			db  = new DBUtil("dPortal");
			res = db.execQuery("SELECT uu.USERCODE,uu.FIRSTNAME_AR,uu.LASTNAME_AR FROM CSUSER uu ");
			while(res.next())
			{
				JSONObject jsonUser = null;
				String USERCODE = res.getString("USERCODE");
				String FIRST_NAME_AR = res.getString("FIRSTNAME_AR");
				String LAST_NAME_AR = res.getString("LASTNAME_AR");
				if(FIRST_NAME_AR==null)
					FIRST_NAME_AR="";

				if(LAST_NAME_AR==null)
					LAST_NAME_AR="";




				jsonUser = new JSONObject();
				jsonUser.put("USERCODE", USERCODE);
				jsonUser.put("FIRST_NAME_AR", FIRST_NAME_AR);
				jsonUser.put("LAST_NAME_AR", LAST_NAME_AR);

				jsonAllUsers.put(jsonUser);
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






		return jsonAllUsers;


	}




	public byte[] createWatermarkImage( String watermarkText,int width,int height) {
		// create graphics context and enable anti-aliasing
		byte[] imageInByte =null;
		BufferedImage original = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = original.createGraphics();
		g2d.scale(1, 1);
		g2d.addRenderingHints(
				new RenderingHints(RenderingHints.KEY_ANTIALIASING,
						RenderingHints.VALUE_ANTIALIAS_ON));
		g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
				RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		// create watermark text shape for rendering
		Font font = new Font(Font.SANS_SERIF, Font.ITALIC, 13);
		GlyphVector fontGV = font.createGlyphVector(g2d.getFontRenderContext(), watermarkText);
		Rectangle size = fontGV.getPixelBounds(g2d.getFontRenderContext(), 0, 0);
		Shape textShape = fontGV.getOutline();
		double textWidth = size.getWidth();
		double textHeight = size.getHeight();
		AffineTransform rotate45 = AffineTransform.getRotateInstance(Math.PI / 4d);
		Shape rotatedText = rotate45.createTransformedShape(textShape);

		// use a gradient that repeats 4 times
		g2d.setPaint(new GradientPaint(0, 0,
				new Color(0f, 0f, 0f, 0.3f),
				original.getWidth() / 2, original.getHeight() / 2,
				new Color(1f, 1f, 1f, 0.3f)));
		g2d.setStroke(new BasicStroke(0.5f));

		// step in y direction is calc'ed using pythagoras + 5 pixel padding
		double yStep = Math.sqrt(textWidth * textWidth / 2) + 15;

		// step over image rendering watermark text
		for (double x = -textHeight * 3; x < original.getWidth(); x += (textHeight * 3)) {
			double y = -yStep;
			for (; y < original.getHeight(); y += yStep) {
				g2d.draw(rotatedText);
				g2d.fill(rotatedText);
				g2d.translate(0, yStep);
			}
			g2d.translate(textHeight * 3, -(y + yStep));
		}



		try {
			//	 ByteArrayOutputStream baos = new ByteArrayOutputStream();
			//  ImageIO.write( original, "png", baos );
			//   baos.flush();

			//     imageInByte = baos.toByteArray();
			//     baos.close();
			// bis.close();




			ByteArrayOutputStream baos = new ByteArrayOutputStream((int) ((float) original.getWidth() * original.getHeight() / 4));
			JPEGImageEncoder encoder = JPEGCodec.createJPEGEncoder(baos);
			JPEGEncodeParam param = encoder.getDefaultJPEGEncodeParam(original);
			int  quality = Math.max(0, Math.min(90, 100));
			param.setQuality((float) quality / 100.0f, false);
			encoder.setJPEGEncodeParam(param);
			encoder.encode(original);
			imageInByte = baos.toByteArray();
			baos.close();








			//  ImageIO.write(img, "png", new File(filePathtemp,"Text.png"));
		} catch (IOException ex) {
			ex.printStackTrace();
		}

		return imageInByte;
	}


	public void saveAttachmentsPrintLogs(String ATTACHMENT_ID,String userCode) throws Exception
	{

		Hashtable <String,Object>allparams = new Hashtable<String,Object>();

		DBUtil dbUtil = null;
		try 
		{
			CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			dbUtil = new DBUtil(ctscService.getDBName());



			allparams.put("CTS_ATTACHMENTS_PRINT_LOGS" + "." + "ATTACHMENT_ID", ATTACHMENT_ID);
			allparams.put("CTS_ATTACHMENTS_PRINT_LOGS" + "." + "USERCODE", userCode);

			Calendar cal = Calendar.getInstance();
			Date date=cal.getTime();
			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
			String formattedDate=dateFormat.format(date);

			allparams.put("CTS_ATTACHMENTS_PRINT_LOGS" + "." + "CREATION_DATE", formattedDate);

			//	allparams.put("CTS_ATTACHMENTS_PRINT_LOGS" + "." + "REFERENCE_NUMBER", LABEL);



//			dbUtil.updateRecord(new HashtableParams(), allparams, "CTS_ATTACHMENTS_PRINT_LOGS");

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

	public void saveAttachmentsSignatureLogs(String ATTACHMENT_ID,String CSDOCS_ID,String userCode,String signType) throws Exception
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
			allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "SIGN_TYPE", signType);
			Calendar cal = Calendar.getInstance();
			Date date=cal.getTime();
			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
			String formattedDate=dateFormat.format(date);

			allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "CREATION_DATE", formattedDate);

			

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
	
	public void saveAttachmentsContextMenuLogs(String ATTACHMENT_ID,String CSDOCS_ID,String NEW_CSDOCS_ID,String userCode,String PAGE_NO,String ACTION_NAME) throws Exception
	{

		Hashtable <String,Object>allparams = new Hashtable<String,Object>();

		DBUtil dbUtil = null;
		try 
		{
			CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			dbUtil = new DBUtil(ctscService.getDBName());



			allparams.put("CTS_ATTACHMENTS_CONMENU_LOGS" + "." + "ATTACHMENT_ID", ATTACHMENT_ID);
			allparams.put("CTS_ATTACHMENTS_CONMENU_LOGS" + "." + "CSDOCS_ID", CSDOCS_ID);
			allparams.put("CTS_ATTACHMENTS_CONMENU_LOGS" + "." + "NEW_CSDOCS_ID", NEW_CSDOCS_ID);
			allparams.put("CTS_ATTACHMENTS_CONMENU_LOGS" + "." + "USERCODE", userCode);
			allparams.put("CTS_ATTACHMENTS_CONMENU_LOGS" + "." + "PAGE_NO", PAGE_NO);
			allparams.put("CTS_ATTACHMENTS_CONMENU_LOGS" + "." + "ACTION_NAME", ACTION_NAME);

			Calendar cal = Calendar.getInstance();
			Date date=cal.getTime();
			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
			String formattedDate=dateFormat.format(date);

			allparams.put("CTS_ATTACHMENTS_CONMENU_LOGS" + "." + "CREATION_DATE", formattedDate);

			

			dbUtil.updateRecord(new HashtableParams(), allparams, "CTS_ATTACHMENTS_CONMENU_LOGS");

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


	public Map getAnnotationsWithNoPermissionToEdit(HttpServletRequest request, int attachmentId,String filePath, String token,String documentMode,String ctsDepartmentID,String ctsUserId) throws SQLException, Exception
	{

		DBUtil db 			= null;
		String sql 			= "";
		ResultSet rs 		= null;
		// List ctsAttachDkey = new ArrayList();
		List csdocsDkey 	= new ArrayList();
		String type 		= null;
		int signNumb 		= 0;
		List Notes 			= new ArrayList();
		List Highlights 	= new ArrayList();
		List Signatures 	= new ArrayList();
		Map notesMap 		= new HashMap();
		Map annotMap 		= new HashMap();
		Map highlightsMap 	= new HashMap();
		Map signatureMap 	= new HashMap();

		double tmpWidth;
		double tmpHeight;
		double tmpX;
		double tmpY;
		double tmpPageWidth;
		double tmpPageHeight;


		Map tmpPosMap 					= null;
		Map<String, Object> annotsPos 	= null;

		Map<String,Object> annotationsResult = new HashMap<String,Object>();
		ObjectMapper objectMapper = new ObjectMapper();
		try
		{
			db 			= new DBUtil();

			csdocsDkey 	= new ArrayList();
			Highlights 	= new ArrayList();

			int k 		= 100;

			signatureMap 	= new HashMap();
			highlightsMap 	= new HashMap();
			notesMap 		= new HashMap();
			annotsPos 		= new HashMap();
			tmpPosMap 		= new HashMap();
			sql 			="select * from csviewer_annots where DOCURI ='getdocs:///DocMapCSDOCS.dPortal/"+ attachmentId + "'"+" order by page, case when createdby <>  '"+token+"' then 1 else 5 end";

			rs 				= db.execQuery(sql);
			while (rs != null && rs.next())
			{


				highlightsMap 	= new HashMap<>();
				notesMap 		= new HashMap<>();
				k 				= k + 100;
				annotMap 		= new HashMap();
				type 			= rs.getString("type");
				tmpWidth 		= rs.getDouble("Width");
				tmpHeight 		= rs.getDouble("Height");
				tmpX 			= rs.getDouble("POSX");
				tmpY 			= rs.getDouble("POSY");
				tmpPageWidth 	= rs.getDouble("PAGE_WIDTH");
				tmpPageHeight 	= rs.getDouble("PAGE_HEIGHT");

				tmpPosMap.put("tmpWidth", tmpWidth);
				tmpPosMap.put("tmpHeight", tmpHeight);
				tmpPosMap.put("tmpX", tmpX);
				tmpPosMap.put("tmpY", tmpY);
				tmpPosMap.put("type", type);
				tmpPosMap.put("tmpPageWidth", tmpPageWidth);
				tmpPosMap.put("tmpPageHeight", tmpPageHeight);
				tmpPosMap.put("FilePath", filePath);

				System.out.println("Page number: "+rs.getString("PAGE")+" Type: "+type+" UserNAme: "+rs.getString("CREATEDBY"));
				annotsPos = annotationsCalculations(tmpPosMap);

				if (type.equals("image") )
				{
					annotMap.put("Id", rs.getString("dkey"));
					annotMap.put("Type", "1");
					annotMap.put("Page", rs.getString("Page"));
					annotMap.put("X", annotsPos.get("X"));
					annotMap.put("Y", annotsPos.get("Y"));
					annotMap.put("Width", annotsPos.get("Width"));
					annotMap.put("Height", annotsPos.get("Height"));
					annotMap.put("ParentWidth", rs.getString("Page_WIDTH"));
					annotMap.put("ParentHeight", rs.getString("Page_HEIGHT"));
					/*annotMap.put("Text", "");*/
					annotMap.put("UserId", rs.getString("createdby"));
					Clob dsdsd=rs.getClob("ANNOTATION_DATA");

					StringBuilder str = new StringBuilder();
					String strng;
					BufferedReader bufferRead = new BufferedReader(dsdsd.getCharacterStream());

					while ((strng=bufferRead.readLine())!=null)
						str.append(strng);


					List<org.jdom.Element> eltTree = getXMLElements(str.toString(), "imageBytes");
					String imageBytes = null;
					for (int z = 0; z < eltTree.size(); z++)
					{
						imageBytes = eltTree.get(z).getValue();
					}
					imageBytes = imageBytes.replaceAll("\r", "").replaceAll("\n", "").replaceAll("\t", "");

					List<org.jdom.Element> imageNameElt = getXMLElements(str.toString(), "image");
					String imageName = null;
					for (int z = 0; z < imageNameElt.size(); z++)
					{
						imageName = imageNameElt.get(z).getValue();
					}

					annotMap.put("ImageByte", imageBytes);

					if(imageName.isEmpty() || imageName.equals("")){

						annotMap.put("ImageName",imageName);
					}else{
						
							annotMap.put("ImageName", "apps/pdfjs/web/AnnotationImages/"+imageName+".png");
						//annotMap.put("ImageName",imageName);
					}
					
					


					annotMap.put("Hidden", false);


					String creatingUser = rs.getString("createdby");
				
					boolean readOnlyy=true;
					
					
					
					
					if( imageName.contains("Hide")){
					
					
					
					

					List<org.jdom.Element> PermittedUsersElt = getXMLElements(str.toString(), "PermittedUsers");
					String PermittedUsers = null;
					for (int z = 0; z < PermittedUsersElt.size(); z++)
					{
						PermittedUsers = PermittedUsersElt.get(z).getValue();
					}

					annotMap.put("PermittedUsers", PermittedUsers);
					
					String[] PermittedUsersArray=null;
					boolean founduser =false;
					if(PermittedUsers==null){

					}else{
						PermittedUsersArray = PermittedUsers.split(",");
						founduser = Arrays.asList( PermittedUsersArray ).contains( ctsUserId );
					}
					
					List<org.jdom.Element> PermittedDeptsElt = getXMLElements(str.toString(), "PermittedDepts");
					String PermittedDepts = null;
					for (int z = 0; z < PermittedDeptsElt.size(); z++)
					{
						PermittedDepts = PermittedDeptsElt.get(z).getValue();
					}

					annotMap.put("PermittedDepts", PermittedDepts);
					

					
					String[] PermittedDeptsArray=null;
					boolean foundDept=false;
					if(PermittedDepts==null){

					}else{
						PermittedDeptsArray = PermittedDepts.split(",");
						foundDept = Arrays.asList( PermittedDeptsArray ).contains( ctsDepartmentID );
					}
					
					
					

					List<org.jdom.Element> PermissionOptionElt = getXMLElements(str.toString(), "PermissionOption");
					String PermissionOption = null;
					for (int z = 0; z < PermissionOptionElt.size(); z++)
					{
						PermissionOption = PermissionOptionElt.get(z).getValue();
					}

					annotMap.put("PermissionOption", PermissionOption);
					
					
					List<org.jdom.Element> PermittedUsersArrayElt = getXMLElements(str.toString(), "PermittedUsersArray");
					String PermittedUsersArrayList = null;
					for (int z = 0; z < PermittedUsersArrayElt.size(); z++)
					{
						PermittedUsersArrayList = PermittedUsersArrayElt.get(z).getValue();
					}

					annotMap.put("PermittedUsersArray", PermittedUsersArrayList);
					
					
					
					

					List<org.jdom.Element> PermittedDeptsArrayElt = getXMLElements(str.toString(), "PermittedDeptsArray");
					String PermittedDeptsArrayList = null;
					for (int z = 0; z < PermittedDeptsArrayElt.size(); z++)
					{
						PermittedDeptsArrayList = PermittedDeptsArrayElt.get(z).getValue();
					}

					annotMap.put("PermittedDeptsArray", PermittedDeptsArrayList);
					
					
					if(PermissionOption != null)
					{
						
					
					if(PermissionOption.equals("all") || PermissionOption.isEmpty()){
						
						readOnlyy=true;
						
						
						
					}else if(PermissionOption.equals("pagePermissionEveryoneExcept")){
						
						if(founduser || foundDept){
						
							readOnlyy=false;
						}
					}else if(PermissionOption.equals("pagePermissionNooneExcept")){
						
						if(founduser || foundDept){
						
							readOnlyy=true;
						}
					}
					}
					
					if(creatingUser.equalsIgnoreCase(token) ){

						readOnlyy=false;
					}

				
					
					
					if((creatingUser.equalsIgnoreCase(token) || !readOnlyy) &&( !documentMode.equals("Sent"))){

						readOnlyy=false;
					}

					annotMap.put("Readonly", readOnlyy);
					
					
if(readOnlyy ){


						
						List annotsPerPage = new ArrayList();
						if(annotationsResult.get("'" + rs.getString("Page")+ "'") != null)
						{
							annotsPerPage = (List)annotationsResult.get("'" + rs.getString("Page")+ "'");
						}
						annotsPerPage.add(annotMap);
						annotationsResult.put("'" + rs.getString("Page")+ "'", annotsPerPage);




					}
				}
					


				}



			}

		} 
		catch (SQLException e)
		{
			e.printStackTrace();
		} 
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return annotationsResult;
	}

	public String getbarcodeImage(String documentId ) throws Exception {
		
		String ServerImagePath="";
		BarCode bc = new BarCode().getBarCodeByFolderId(documentId);
		if (bc != null) {
			es.cls.doc.ESDocAPI[] esdoc = bc.getAttachedFiles();

			org.json.JSONObject Job = new org.json.JSONObject();
			String local = clsStaticData.getContextPath();
			String path = local.replace("/", "\\");
			String filepath = esdoc[0].getFile().getPath();
			String fileName = esdoc[0].getFile().getName();

			String pathsss = local.replace("/", "\\");
			TmpFile tmpImageFile = TmpFile.createNew("image_", fileName, true);
			tmpImageFile.attach(filepath);
			String tmppath = tmpImageFile.getFileObject().getCanonicalPath();
			 ServerImagePath = tmppath.replace(pathsss + "\\", "").replace("\\", "/");

			

			
		} 
		
		return ServerImagePath;
	}
	
	public String deletePdfPageById(int attachmentId,int dkey, int pageId,String userCode) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		try{

			ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
			File filee=docApi.getFile();
			String ddd= filee.getAbsolutePath();
			Document pdfDocument1 = new Document(filee.getAbsolutePath());

			// Delete a page
			pdfDocument1.getPages().delete(pageId);

			String newFilenameBase = "Fileafterdeletepage" + UUID.randomUUID().toString();
			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			File f = new File(url+"tmp/"+"Fileafterdeletepage"+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());


			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setDescription("New Revision");

			docApi.lock();
			docApi.addRevision(docParams);
			docApi.getLatestRevision().changeDocPath(docApi.getLatestRevision().getDocURI().toString());
			docApi.unlock();

			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");

			while(res.next())
			{
				lastestDkey = res.getString("dkey");
			}

			DBUtil.closeRS(res);

			deleteAnnotationsofPage(db,pageId,dkey);
			
			updateAnnotationsDocUri(db,dkey,lastestDkey);
			
			updateAnnotationsPageId(db,pageId,lastestDkey);
			
			saveAttachmentsContextMenuLogs(attachmentId+"", dkey+"",lastestDkey,userCode, pageId+"", "Deleted Page");
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return lastestDkey;
	}



	public String insertEmptyPdfPageById(int attachmentId,int dkey, int pageId,String key,String userCode) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		try{

			ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
			File filee=docApi.getFile();
			String ddd= filee.getAbsolutePath();
			Document pdfDocument1 = new Document(filee.getAbsolutePath());


			if(key.equals("appendabove")){
				// insert a empty page above

				pdfDocument1.getPages().insert(pageId);
			}else{
				// insert a empty page below
				//pageId=pageId+1;
				pdfDocument1.getPages().insert(pageId+1);

			}


			String newFilenameBase = "Fileafterinsertblankpage" + UUID.randomUUID().toString();
			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			File f = new File(url+"tmp/"+"Fileafterinsertblankpage"+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());


			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setDescription("New Revision");

			docApi.lock();
			docApi.addRevision(docParams);
    		docApi.getLatestRevision().changeDocPath(docApi.getLatestRevision().getDocURI().toString());
			docApi.unlock();

			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");

			while(res.next())
			{
				lastestDkey = res.getString("dkey");
			}

			DBUtil.closeRS(res);

			updateAnnotationsDocUri(db,dkey,lastestDkey);
			
			updateAnnotationsPageIdAfterPAgeAddition(db,pageId,lastestDkey, key,1);
			
			saveAttachmentsContextMenuLogs(attachmentId+"",dkey+"", lastestDkey,userCode, pageId+"", key);
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return lastestDkey;
	}


	public String rotatePdfPageById(int attachmentId,int dkey, int pageId,String key,String userCode) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		try{

			ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
			File filee=docApi.getFile();
			String ddd= filee.getAbsolutePath();
			Document pdfDocument1 = new Document(filee.getAbsolutePath());


			if(key.equals("rotate90")){
				
				pdfDocument1.getPages().get_Item(pageId).setRotate(Rotation.on90);
			
			}else if(key.equals("rotate180")){
				
				pdfDocument1.getPages().get_Item(pageId).setRotate(Rotation.on180);
			
			}else if(key.equals("rotate270")){
				
				pdfDocument1.getPages().get_Item(pageId).setRotate(Rotation.on270);
			
		
			}else if(key.equals("rotatenone")){
			
			pdfDocument1.getPages().get_Item(pageId).setRotate(Rotation.None);
		
			}


			String newFilenameBase = "Fileafterrotatepage" + UUID.randomUUID().toString();
			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			File f = new File(url+"tmp/"+"Fileafterrotatepage"+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());


			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setDescription("New Revision");

			docApi.lock();
			docApi.addRevision(docParams);
			docApi.getLatestRevision().changeDocPath(docApi.getLatestRevision().getDocURI().toString());
			docApi.unlock();

			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");

			while(res.next())
			{
				lastestDkey = res.getString("dkey");
			}

			DBUtil.closeRS(res);

			updateAnnotationsDocUri(db,dkey,lastestDkey);
			
			saveAttachmentsContextMenuLogs(attachmentId+"",dkey+"", lastestDkey+"",userCode, pageId+"", key);
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return lastestDkey;
	}
	
	public String changePositionPdfPageById(int attachmentId,int dkey, int pageId,int newPagenumber,String userCode) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		try{

			ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
			File filee=docApi.getFile();
			String ddd= filee.getAbsolutePath();
			Document pdfDocument1 = new Document(filee.getAbsolutePath());


			Page originalPage=pdfDocument1.getPages().get_Item(pageId);
				
		
			
			
			if(newPagenumber > pageId){
				pdfDocument1.getPages().insert(newPagenumber+1,originalPage);
				pdfDocument1.getPages().delete(pageId);

			}else{
				
				pdfDocument1.getPages().insert(newPagenumber,originalPage);
				pdfDocument1.getPages().delete(pageId+1);
			}
			
			String newFilenameBase = "Fileafterrotatepage" + UUID.randomUUID().toString();
			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			File f = new File(url+"tmp/"+"Fileafterrotatepage"+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());


			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setDescription("New Revision");

			docApi.lock();
			docApi.addRevision(docParams);
			docApi.getLatestRevision().changeDocPath(docApi.getLatestRevision().getDocURI().toString());
			docApi.unlock();

			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");

			while(res.next())
			{
				lastestDkey = res.getString("dkey");
			}

			DBUtil.closeRS(res);

			updateAnnotationsDocUri(db,dkey,lastestDkey);
			
			updateAnnotationsAfterchangepositionofPage(db, pageId,lastestDkey,newPagenumber);
					
			saveAttachmentsContextMenuLogs(attachmentId+"", dkey+"",lastestDkey+"",userCode, newPagenumber+"", " Change Position");
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return lastestDkey;
	}
	
	public String insertFilePageById(int attachmentId,int dkey, int pageId,String key,String newfile,String userCode,String details) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		try{

			ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
			File filee=docApi.getFile();
			String ddd= filee.getAbsolutePath();
			Document pdfDocument1 = new Document(filee.getAbsolutePath());

			Document pdfDocument2 = new Document(newfile);

			

			if(key.equals("appendfileabove")){
				
				pdfDocument1.getPages().insert(pageId,pdfDocument2.getPages());
				
			}else{
				
				//pageId=pageId+1;
				pdfDocument1.getPages().insert(pageId+1,pdfDocument2.getPages());
				

			}


			String newFilenameBase = "Fileafterinsertotherfile" + UUID.randomUUID().toString();
			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			File f = new File(url+"tmp/"+"Fileafterinsertotherfile"+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());


			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setDescription("New Revision");

			docApi.lock();
			docApi.addRevision(docParams);
			docApi.getLatestRevision().changeDocPath(docApi.getLatestRevision().getDocURI().toString());
			docApi.unlock();

			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");

			while(res.next())
			{
				lastestDkey = res.getString("dkey");
			}

			DBUtil.closeRS(res);

			updateAnnotationsDocUri(db,dkey,lastestDkey);
			
			updateAnnotationsPageIdAfterPAgeAddition(db,pageId,lastestDkey, key,pdfDocument2.getPages().size());
			
			saveAttachmentsContextMenuLogs(attachmentId+"", dkey+"",lastestDkey+"",userCode, pageId+"", details+","+key+",TotalPages:"+pdfDocument2.getPages().size());
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return lastestDkey;
	}
	
	
	
	public void deleteAnnotationsofPage(DBUtil db, int pageId,int dkey) throws Exception{
		//res = db.execQuery("select 'getdocs:///DocMapCSDOCS.dPortal/" + lastestDkey + "'   from csviewer_annots where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "' and type = 'barcode'");
		 db.executeUpdate( "delete from csviewer_annots where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "' and page='"+pageId+"'");

	}

	public void updateAnnotationsDocUri(DBUtil db,int dkey,String latestkey) throws Exception{
		//res = db.execQuery("select 'getdocs:///DocMapCSDOCS.dPortal/" + lastestDkey + "'   from csviewer_annots where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "' and type = 'barcode'");
		 db.executeUpdate( "update csviewer_annots  set docuri='getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "'  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "'");

	}


	public void updateAnnotationsPageId(DBUtil db,int pageId,String latestkey) throws Exception{




		 db.executeUpdate( "update csviewer_annots  set page=page-1  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "' and page >"+ pageId);




	}

	public void updateAnnotationsPageIdAfterPAgeAddition(DBUtil db,int pageId,String latestkey,String key,int totalnewpages) throws Exception{

	
		if(key.equals("appendabove") || key.equals("appendfileabove")){

			 db.executeUpdate( "update csviewer_annots  set page=page+"+totalnewpages+"  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "' and page >="+ pageId);



		}else{

			 db.executeUpdate( "update csviewer_annots  set page=page+"+totalnewpages+"  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "' and page >"+ pageId);



		}

	}
	
	
	public void updateAnnotationsAfterchangepositionofPage(DBUtil db,int pageId,String latestkey,int newPagenumber) throws Exception{

		 db.executeUpdate( "update csviewer_annots  set page='109089'  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "' and page ="+pageId );

		if(pageId > newPagenumber){
			
			
			 db.executeUpdate( "update csviewer_annots  set page=page+1 where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "' and page!='109089' and page <"+ pageId + " and page >="+ newPagenumber );
			 db.executeUpdate( "update csviewer_annots  set page="+newPagenumber+"  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "' and page ='109089'");

			
		}else{
			
			db.executeUpdate( "update csviewer_annots  set page=page-1 where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "' and page!='109089' and page <="+ newPagenumber +" and page>"+pageId);
			 db.executeUpdate( "update csviewer_annots  set page="+newPagenumber+"  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "' and page ='109089'");

		}
		
			
			
		
			
	}
	
	public String getAttachmentTag(int AttachementId) throws Exception{


		DBUtil db = null;
		ResultSet res = null;
		String tag = "";
		try{

			db = new DBUtil("CTS");
			res = db.execQuery( "select tag from CTS_ATTACHMENT where dkey=" + AttachementId );


			while(res.next())
			{
				tag = res.getString("tag");
			}

	

		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return tag;
		

	}
	
	
	public JSONObject getAttachmentTagnadCreator(int AttachementId) throws Exception{

		  JSONObject obj=new JSONObject();
		DBUtil db = null;
		ResultSet res = null;
		String tag = "";
		String person="";
		try{

			db = new DBUtil("CTS");
			res = db.execQuery( "select tag,person from CTS_ATTACHMENT where dkey=" + AttachementId );


			while(res.next())
			{
				tag = res.getString("tag");
				person = res.getString("person");
			}

			obj.put("person", person);
			obj.put("tag", tag);

		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return obj;
		

	}
	
	
	 public void saveToFile(InputStream inStream, String target)
				throws IOException {
			OutputStream out = null;
			int read = 0;
			byte[] bytes = new byte[1024];
			out = new FileOutputStream(new File(target));
			while ((read = inStream.read(bytes)) != -1) {
				out.write(bytes, 0, read);
			}
			out.flush();
			out.close();
		}
	 
		public TmpFile converttoPdffile(String fileName,String filepath)
		{
		
			TmpFile tmpfile 		= null;
			String noExtfileName 	= null;
			String url 				= "";
			 String mainExtension = FilenameUtils.getExtension(fileName);
			 File file=new File(filepath);
			
			try
			{
			
				
				if (fileName.toLowerCase().endsWith(".jpg")
						|| fileName.toLowerCase().endsWith(".jpeg")
						|| fileName.toLowerCase().endsWith(".gif")
						|| fileName.toLowerCase().endsWith(".bmp")
						|| fileName.toLowerCase().endsWith(".png")
						|| fileName.toLowerCase().endsWith(".tiff") /*
																	 * ||
																	 * fileName.endsWith
																	 * (".xls")
																	 */)
				{
					com.aspose.pdf.Document doc = new com.aspose.pdf.Document();
					com.aspose.pdf.Page docPage = doc.getPages().add();
					BufferedImage originalImage = ImageIO.read(file);
					ByteArrayOutputStream baos 	= new ByteArrayOutputStream();
					
					ImageIO.write(originalImage, mainExtension, baos);
					
					baos.flush();
					
					InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());
					
					baos.close();
					
					// Set margins so image will fit, etc.
					docPage.getPageInfo().getMargin().setBottom(10);
					docPage.getPageInfo().getMargin().setTop(10);
					docPage.getPageInfo().getMargin().setLeft(10);
					docPage.getPageInfo().getMargin().setRight(10);
					docPage.setCropBox(new com.aspose.pdf.Rectangle(0, 0, 2560,1600));
					
					// Create an image object
					com.aspose.pdf.Image pdfImg = new com.aspose.pdf.Image();
					// Add the image into paragraphs collection of the section
					docPage.getParagraphs().add(pdfImg);
					// Set the image file stream
					pdfImg.setImageStream(inputStream);
					
					noExtfileName 	= fileName.substring(0,fileName.indexOf("."));
					tmpfile 		= TmpFile.createNew(noExtfileName, ".pdf", true);
					
//					attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());
					doc.save(tmpfile.getFileObject().getAbsolutePath());
					doc.dispose();
				} else if (fileName.toLowerCase().endsWith(".docs")
						|| fileName.toLowerCase().endsWith(".docx")
						|| fileName.toLowerCase().endsWith(".doc"))
				{
					com.aspose.words.Document wordDocument 	= new com.aspose.words.Document(file.getPath());
					noExtfileName 							= fileName.substring(0,fileName.indexOf("."));
					tmpfile 								= TmpFile.createNew(noExtfileName, ".pdf", true);
					
//					attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());
					wordDocument.save(tmpfile.getFileObject().getPath());
				} 
				else if (fileName.toLowerCase().endsWith(".xlsx"))
				{
					com.aspose.cells.Workbook excelDocument = new com.aspose.cells.Workbook(file.getPath());
					noExtfileName 							= fileName.substring(0,fileName.indexOf("."));
					
//					attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());
					
					tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
					
					excelDocument.save(tmpfile.getFileObject().getPath());
				} 
				else if (fileName.toLowerCase().endsWith(".pdf"))
				{
//					com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(docApi.getFile().getPath());
//					noExtfileName 						= docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
//					tmpfile 							= TmpFile.createNew(noExtfileName, ".pdf", true);
//					
////					attachmentVO.setStatus(AttachmentStatus.ALL.ordinal());
//					pdfDocument.save(tmpfile.getFileObject().getPath());
					
				} 
				else
				{
//					attachmentVO.setStatus(AttachmentStatus.NOTSUPPORTED.ordinal());
				}
				
				// System.out.println(request.getSession().getId());
				// request.getSession().setAttribute("Path",
				// tmpfile.getFileObject().getAbsolutePath());
				// setPath(tmpfile.getFileObject().getAbsolutePath());

				// TestClass.filePath .put(1,request.getSession());
//				TestClass.filePath.put(sUserCode, tmpfile.getFileObject().getAbsolutePath());

				// System.out.println(request.getSession().getId());

				// TestClass.filePath.re =
				// tmpfile.getFileObject().getAbsolutePath();
			} 
			catch (Exception e)
			{
				e.printStackTrace();
			}
			return tmpfile;
		}
		
		
		
		
		
		
		public JSONObject GetListOfDepartmentsandUsersforSelect(String PermittedUsers, String PermittedDepts) throws Exception 
		 {
			  JSONObject obj=new JSONObject();
			
			  AnnotationsBO annotationsBO = new AnnotationsBO();
				String carbonCopyNamesPermittedUsers="";
				String carbonCopyNamesPermittedDepts="";
				
				String[] ccArrayPermittedUsers = PermittedUsers.split("\\s*,\\s*");
				String ccfinalArrayPermittedUsers="";
				int rrr=0;
				for(int rr=0;rr<ccArrayPermittedUsers.length;rr++){
					String dsdsd=ccArrayPermittedUsers[rr];
					if(!dsdsd.isEmpty()){
						
						if(rrr==0)
						ccfinalArrayPermittedUsers=ccArrayPermittedUsers[rr];
						else
							ccfinalArrayPermittedUsers=ccfinalArrayPermittedUsers+","+ccArrayPermittedUsers[rr];
						
						rrr++;
					}
					
				}
				if(!ccfinalArrayPermittedUsers.isEmpty()){
					
						carbonCopyNamesPermittedUsers=getAllUsersNamesinOptions(ccfinalArrayPermittedUsers);	
				
				}
			  
			  //For Departmentssssssssssssssssssssssss
				
				String[] ccArrayPermittedDepts = PermittedDepts.split("\\s*,\\s*");
				String ccfinalArrayPermittedDepts="";
				int rrrd=0;
				for(int rrd=0;rrd<ccArrayPermittedDepts.length;rrd++){
					String dsdsd=ccArrayPermittedDepts[rrd];
					if(!dsdsd.isEmpty()){
						
						if(rrrd==0)
						ccfinalArrayPermittedDepts=ccArrayPermittedDepts[rrd];
						else
							ccfinalArrayPermittedDepts=ccfinalArrayPermittedDepts+","+ccArrayPermittedDepts[rrd];
						
						rrrd++;
					}
					
				}
				if(!ccfinalArrayPermittedDepts.isEmpty()){
					
						carbonCopyNamesPermittedDepts=getAllDepartmentsNamesinOptions(ccfinalArrayPermittedDepts);	
				
				}
			  
			  
			  
			  obj.put("carbonCopyNamesPermittedUsers", carbonCopyNamesPermittedUsers);
			  obj.put("carbonCopyNamesPermittedDepts", carbonCopyNamesPermittedDepts);
		     
		   
		     
		 	
		return obj;
		 }
			
		public String getAllDepartmentsNamesinOptions(String ids) throws Exception{
			
			String names="";
			
			DBUtil db = null;
			ResultSet rs = null;
			try
			{
				db = new DBUtil("dPortal");
				String query = "select DKEY,DESCRIPTION_AR from csrole where dkey in ("+ids+") ";
						
				rs = db.execQuery(query);
				
				while(rs.next())
				{
					String DESCRIPTION_AR  = rs.getString("DESCRIPTION_AR");
					String DKEY  = rs.getString("DKEY");
					names=names+"<option selected value='"+DKEY+"'>"+DKEY+"</option>";
				}
				
			}
			finally
			{
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
		
			
			return names;
			
		}
		
		

		public String getAllUsersNamesinOptions(String ids) throws Exception{
			
			String names="";
			
			DBUtil db = null;
			ResultSet rs = null;
			try
			{
				db = new DBUtil("dPortal");
				String query = "SELECT u.dkey USERKEY, u.USERCODE, " + 
						"  u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR, " + 
						"  u.FIRSTNAME||' '|| u.LASTNAME FULL_NAME_EN " + 
						"FROM  CSUSER u where dkey in ("+ids+") ";
						
				rs = db.execQuery(query);
				
				while(rs.next())
				{
					String DESCRIPTION_AR  = rs.getString("FULL_NAME_AR");
					String DKEY  = rs.getString("USERKEY");
					names=names+"<option selected value='"+DKEY+"'>"+DKEY+"</option>";
				}
				
			}
			finally
			{
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
		
			
			return names;
			
		}
		
		public static JSONArray getAllDepartments(String filter) throws Exception {
			CTSCService ctscService = null;
			DBUtil dbUtil = null;
			
			ResultSet rs = null;
			
			JSONArray jsonRet = null;
			String department = "";
			boolean parentGroup = true;
			String UserRoleVariable = "";
			String isSender = "";
			String sqlQuery = "";
			String sqlQueryFilter = "";
			String parentRoleId = "";
			String roleId = "";
			String fullNameAr = "";
			String receivingDep = "";
			String branchId ="";
			try {
				ctscService = (CTSCService) clsStaticData.getService("ctsc");
				dbUtil = new DBUtil("dPortal");
				jsonRet = new JSONArray();
				
					sqlQuery =
							"select DKEY,DESCRIPTION, DESCRIPTION_AR, NAME, ROLE_NUMBER,BRANCH_ID from csrole csr ";
				if(!filter.isEmpty()) 
					sqlQueryFilter = " where (upper(csr.DESCRIPTION_AR) like upper('%"+filter+"%') "
							+ "or (upper(csr.NAME) like upper('%"+filter+"%') and LENGTH(csr.NAME)>5)"
							+ "or upper(csr.DESCRIPTION) like upper('%"+filter+"%') or upper(csr.ROLE_NUMBER) like upper('%"+filter+"%'))";
				
				
				rs = dbUtil.execQuery(sqlQuery + sqlQueryFilter);
				
				
				while (rs.next()) {
					parentRoleId = "";
					roleId = rs.getString("DKEY");
					fullNameAr = rs.getString("DESCRIPTION_AR");
					branchId=rs.getString("BRANCH_ID");
					if(roleId!=null && !roleId.isEmpty()){
						RoleAPI roleRec = new RoleAPI(Long.valueOf(roleId));
						String roleNumber = roleRec.getRole().getSuppField("ROLE_NUMBER");
							jsonRet.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(roleId, receivingDep, fullNameAr , parentRoleId, "false", roleNumber,branchId)));
						}
				}
				
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.close(dbUtil);
				
				DBUtil.closeRS(rs);
			
			}
			return jsonRet;
		}
		
		public static JSONArray getAllUsers(String filter) throws Exception {
			CTSCService ctscService = null;
			DBUtil dbUtil = null;
			
			ResultSet rs = null;
		
			JSONArray jsonRet = null;
			String department = "";
			boolean parentGroup = true;
			String UserRoleVariable = "";
			String isSender = "";
			String sqlQuery = "";
			String sqlQueryFilter = "";
			String parentRoleId = "";
			String roleId = "";
			String fullNameAr = "";
			String receivingDep = "";
			try {
				ctscService = (CTSCService) clsStaticData.getService("ctsc");
				dbUtil = new DBUtil("dPortal");
				jsonRet = new JSONArray();
				
				sqlQuery = "SELECT u.dkey USERKEY, u.USERCODE, " + 
						"  u.FIRSTNAME_AR||' '|| u.LASTNAME_AR FULL_NAME_AR, " + 
						"  u.FIRSTNAME||' '|| u.LASTNAME FULL_NAME_EN " + 
						"FROM  CSUSER u";
				if(!filter.isEmpty()) {
					sqlQueryFilter += " where (upper(u.USERCODE) like upper('%"+filter+"%') "
							+ "or upper(u.LASTNAME) like upper('%"+filter+"%') "
							+ "or upper(u.LASTNAME_AR) like upper('%"+filter+"%') "
							+ "or upper(u.FIRSTNAME) like upper('%"+filter+"%') "
							+ "or upper(u.FIRSTNAME_AR) like upper('%"+filter+"%')) ";
				}
				
				rs = dbUtil.execQuery(sqlQuery + sqlQueryFilter);
				
				
				while (rs.next()) {
					if(rs.getString("USERCODE")!="admin" && rs.getString("USERCODE")!="guest") {
						jsonRet.put(CTSUtilities.getJsonObjectData(new UserEntity(rs,"") ));
					}
				}
				
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.close(dbUtil);
				
				DBUtil.closeRS(rs);
			
			}
			return jsonRet;
		}
		
		

		public HashMap getTransferDetails(String transferId) throws Exception {
			DBUtil db = null;
			ResultSet rc = null;
			 HashMap map 	= new HashMap();
		       
			String transfer_hijri_date="";
			String reference_number="";
			try {
				db = new DBUtil("CTS");
				rc = db.execQuery("select transfer_hijri_date ,reference_number from cts_folder_transfer where transfer_id="+transferId);

				while (rc.next()) {
					transfer_hijri_date = rc.getString("transfer_hijri_date");
					reference_number = rc.getString("reference_number");
				
				}
				
				
			        map.put("TRANSFER_DATE_HIJRI", transfer_hijri_date);
			        map.put("REFERENCE_NUMBER", reference_number);
				
			} finally {
				DBUtil.close(db);
				DBUtil.closeRS(rc);
			}

			return map;
		}
		
          
		public JSONObject getWaterMarkIfeExistforCsdocs(int width,int height,String usercode) throws Exception {
			DBUtil db = null;
			ResultSet rc = null;
			 JSONObject jobj=new JSONObject();
		       
			String DKEY="null";
			
			try {
				db = new DBUtil("CTS");
			
				rc = db.execQuery("SELECT * FROM (select DKEY from CTS_USER_WATERMARKS where usercode like '"+usercode+"' and WATERMARK_HEIGHT>="+height +" order by WATERMARK_HEIGHT asc) WHERE ROWNUM = 1");

				while (rc.next()) {
					DKEY = rc.getString("DKEY");
					
				
				}
				
				
				jobj.put("DKEY", DKEY);
			      
				
			} finally {
				DBUtil.close(db);
				DBUtil.closeRS(rc);
			}

			return jobj;
		}
		
		 public int saveUserWaterMark(String userCode,double width,double height,String name) throws Exception
			{
	      int dkeyy=0;
				Hashtable <String,Object>allparams = new Hashtable<String,Object>();

				DBUtil dbUtil = null;
				try 
				{
					CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
					dbUtil = new DBUtil(ctscService.getDBName());



				
					allparams.put("CTS_USER_WATERMARKS" + "." + "USERCODE", userCode);
					allparams.put("CTS_USER_WATERMARKS" + "." + "WATERMARK_WIDTH", width);
					allparams.put("CTS_USER_WATERMARKS" + "." + "WATERMARK_HEIGHT", height);
					allparams.put("CTS_USER_WATERMARKS" + "." + "ATTACHMENT_NAME", name);
				

					

					 dkeyy=dbUtil.updateRecord(new HashtableParams(), allparams, "CTS_USER_WATERMARKS");

				}
				catch (Exception e )
				{
					e.printStackTrace();
				}
				finally
				{
					DBUtil.close(dbUtil);
				}
	return dkeyy;
			}
			
			public JSONObject getWaterMarkIfeExist(int width,int height,String usercode) throws Exception {
				DBUtil db = null;
				ResultSet rc = null;
				 JSONObject jobj=new JSONObject();
			       
				String DKEY="null";
				
				try {
					db = new DBUtil("CTS");
				
					rc = db.execQuery("SELECT * FROM (select ATTACHMENT_NAME from CTS_USER_WATERMARKS where usercode like '"+usercode+"' and WATERMARK_HEIGHT>="+height +" order by WATERMARK_HEIGHT asc) WHERE ROWNUM = 1");

					while (rc.next()) {
						DKEY = rc.getString("ATTACHMENT_NAME");
						
					
					}
					
					
					jobj.put("WATERMARK_PATH", DKEY);
				      
					
				} finally {
					DBUtil.close(db);
					DBUtil.closeRS(rc);
				}

				return jobj;
			}
			
			
			public JSONObject getTempFileIfeExist(int attachmentId,int docId,String sUserCode) throws Exception {
				DBUtil db = null;
				ResultSet rc = null;
				 JSONObject obj=new JSONObject();
			       
				String DKEY="";
				String TEMP_PATH="null";
				String FILE_NAME="null";
				String CREATION_DATE="null";
				String TAG="null";
				String CREATOR_NAME="null";
				String MAX_WIDTH="null";
				String MAX_HEIGHT="null";
				
				try {
					db = new DBUtil("CTS");
				
					rc = db.execQuery("select * from CTS_ATTACHMENT_TEMP where ATTACHMENT_ID = "+attachmentId+" and CSDOC_ID="+docId
							+" and trunc(sysdate - to_date( substr ( CREATION_DATE, 1, instr ( CREATION_DATE, ' ' ) - 1 ),'dd/MM/yyyy')) < 60 order by dkey desc");

					while (rc.next()) {
						DKEY = rc.getString("DKEY");
						TEMP_PATH = rc.getString("TEMP_PATH");
						FILE_NAME = rc.getString("FILE_NAME");
						CREATION_DATE = rc.getString("CREATION_DATE");
						TAG = rc.getString("TAG");
						CREATOR_NAME = rc.getString("CREATOR_NAME");
						MAX_WIDTH = rc.getString("MAX_WIDTH");
						MAX_HEIGHT = rc.getString("MAX_HEIGHT");
					
					}
					
					
					if(DKEY.isEmpty()){
						
						obj=saveTempFile(attachmentId,docId,sUserCode);
						
						
						
						
					}else{
						

						obj.put("DKEY", DKEY+"");
						obj.put("ATTACHMENT_ID", attachmentId);
						obj.put("CSDOC_ID", docId+"");
						obj.put("TEMP_PATH", TEMP_PATH);
						obj.put("FILE_NAME", FILE_NAME);
						obj.put("CREATION_DATE", CREATION_DATE);
						obj.put("TAG", TAG);
						obj.put("CREATOR_NAME", CREATOR_NAME);
						obj.put("MAX_WIDTH", MAX_WIDTH);
						
						obj.put("MAX_HEIGHT", MAX_HEIGHT);
						
						
						
						
					}
					
					
				} finally {
					DBUtil.close(db);
					DBUtil.closeRS(rc);
				}

				return obj;
			}
			
			 public JSONObject saveTempFile(int attachmentId,int csdocId,String sUserCode) throws Exception
				{
				 JSONObject obj=new JSONObject();
					Hashtable <String,Object>allparams = new Hashtable<String,Object>();

					DBUtil dbUtil = null;
					try 
					{
						CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
						dbUtil = new DBUtil(ctscService.getDBName());

						JSONObject result= getAttachmentTagnadCreator(attachmentId);
						  String creator = result.getString("person");
						  String tag = result.getString("tag");
					
						  

							Calendar cal = Calendar.getInstance();
							Date date=cal.getTime();
							DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
							String formattedDate=dateFormat.format(date);
						  
							
							JSONObject result2=createFileintempCache(attachmentId,csdocId,sUserCode);
							String fileName=result2.getString("newwfilename");
						    String newId=result2.getString("newId");
						    csdocId=Integer.parseInt(newId);
							JSONObject result3=getMaxmimDimentionsofAttachment(fileName);
						  
							String Pagewidth=result3.getString("Pagewidth");
							String Pageheight=result3.getString("Pageheight");
							
							
						allparams.put("ATTACHMENT_ID", attachmentId);
						allparams.put("CSDOC_ID", csdocId);
						allparams.put("TEMP_PATH", "docs/CTS/CTSATTACHMENTS_TEMP/");
						allparams.put( "FILE_NAME", fileName);
						
						allparams.put("CREATION_DATE", formattedDate);
						allparams.put("TAG", tag);
						allparams.put("CREATOR_NAME", creator);
						allparams.put( "MAX_WIDTH", Pagewidth+"");
						allparams.put("MAX_HEIGHT", Pageheight+"");
						
						Record rec = new Record("CTS","CTS_ATTACHMENT_TEMP");

						rec.addRecord(allparams, new UpdateLinksAndFT());
						System.out.println("-------------------------------------------- dkeyy    = ");
						rec.execute(new UpdateLinksAndFT());
						System.out.println("-------------------------------------------- dkeyy    = ");
						String dkeyy=rec.getFirstKey();
//						int dkeyy=dbUtil.updateRecord(new HashtableParams(), allparams, "CTS_ATTACHMENT_TEMP");

						System.out.println("-------------------------------------------- dkeyy    = "+dkeyy);
						obj.put("DKEY", dkeyy);
						obj.put("ATTACHMENT_ID", attachmentId);
						obj.put("CSDOC_ID", csdocId+"");
						obj.put("TEMP_PATH", "docs/CTS/CTSATTACHMENTS_TEMP/");
						obj.put("FILE_NAME", fileName);
						obj.put("CREATION_DATE", formattedDate);
						obj.put("TAG", tag);
						obj.put("CREATOR_NAME", creator);
						obj.put("MAX_WIDTH", Pagewidth);
						
						obj.put("MAX_HEIGHT", Pageheight);
						
						
					}
					catch (Exception e )
					{
						e.printStackTrace();
					}
					finally
					{
						DBUtil.close(dbUtil);
					}
		return obj;
				}
			 
			 
			 public JSONObject createFileintempCache(int attachmentId,int csdocId,String sUserCode) throws Exception{
				 
				 JSONObject obj=new JSONObject();
				  ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+csdocId+"");
				 
				  File fffile=docApi.getFile();
		          
				  String mainExtension = FilenameUtils.getExtension(fffile.getName());
				  
				  
		          //  String originalPdfFileName = fffile.getAbsolutePath();
		            
		            String sharedUrlurl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
			      	sharedUrlurl=sharedUrlurl+"docs/CTS/CTSATTACHMENTS_TEMP/";
		            
			      	String newId=csdocId+"";
			      	
			        if(!"pdf".equals(mainExtension.toLowerCase()))
			        {
			        	String tableName="CTS_ATTACHMENT";
			        	
			        	
			        	TmpFile tmp = getAttachment(docApi);
			            ESDocRecord  docRec  = new ESDocRecord("CTS",tableName,String.valueOf(attachmentId));
			    		ESDoc[] docs = ESDoc.fromRecord(docRec);
			    		
			    		ESDoc lastDoc = null;
			    		for(ESDoc esdoc : docs){
			    			lastDoc = esdoc;
			    		}
			    		ESDocAPI docAPI = new ESDocAPI("dPortal", lastDoc.getLatestRevision().getId());
			    		ESDocParams docParams = new ESDocParams(tmp.getFileObject());
			    		
			    		String basename = FilenameUtils.getBaseName(lastDoc.getDocName());
			    		String extension = FilenameUtils.getExtension(tmp.getFileObject().getName());
			    		docParams.setDocName(basename+"."+extension);
			    		docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			    		docParams.setUser(sUserCode);
			    		docParams.setDescription("AnnotationPDF");
			    		try {
			    			docAPI.lock();
			        		docAPI.addRevision(docParams);
			        		docAPI.getLatestRevision().changeDocPath(docAPI.getLatestRevision().getDocURI().toString());
			        		
						} catch (Exception e) {
							e.printStackTrace();
						}finally {
							docAPI.unlock();
						}
			    	
			    		newId = docAPI.getLatestRevision().getId();
			    		fffile=docAPI.getFile();
			      
			        
			        
			        }else{
			        	
			         	
				      	
			           
			        }
			      	
			      	
			        String newwfilename = "tempFile" + UUID.randomUUID().toString()+csdocId+".pdf";
		            
		            String newFilePath=sharedUrlurl+"/"+newwfilename;
		            
		          
		        	
			        
		            File dest = new File(newFilePath);
					try {
					    FileUtils.copyFile(fffile, dest);
					
//					    Document doc = new Document(newFilePath);
//					    com.aspose.pdf.optimization.OptimizationOptions opt = new com.aspose.pdf.optimization.OptimizationOptions();
//					    opt.setRemoveUnusedObjects(false);
//					    opt.setLinkDuplcateStreams(false);
//					    opt.setRemoveUnusedStreams(false);
//					    // Enable image compression
//					    // Set the quality of images in PDF file
//					    opt.getImageCompressionOptions().setCompressImages(true);
//					    opt.getImageCompressionOptions().setImageQuality(10);
//					    doc.optimizeResources(opt);
//					    
					/* // Set RemoveUsedObject option
					    OptimizationOptions optimizeOptions = new OptimizationOptions();
					    optimizeOptions.setRemoveUnusedObjects(true);
					    optimizeOptions.setSubsetFonts(true);
					    // Optimize PDF document using OptimizationOptions
					    pdfDocument.optimizeResources(optimizeOptions);*/
					    
					    
//					    doc.optimize();
					    
//					    doc.save(newFilePath);
					    
					} catch (IOException e) {
					    e.printStackTrace();
					}
		            	
		        	
		        	
					obj.put("newId", newId);
					obj.put("newwfilename", newwfilename);
			      	
			      	
			      	
			 
					
		            return obj;
		            
			 }
			 public JSONObject getMaxmimDimentionsofAttachment(String fileName) throws JSONException{
				 
				 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
				 String sharedUrlurl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
				 sharedUrlurl=sharedUrlurl+"docs/CTS/CTSATTACHMENTS_TEMP/";
				 JSONObject obj=new JSONObject();
				 
				 double Pageheight=500.0;
					double Pagewidth=500.0;
			       PdfFileInfo info = new PdfFileInfo(sharedUrlurl+fileName);

			       for(int rr=1;rr<=info.getNumberOfPages();rr++){
			          	
			          double currentHeightt=info.getPageHeight(rr);
			          double currentWidthh=info.getPageWidth(rr);
			         
			      	double xx=info.getPageXOffset(rr);
			      	double yy=info.getPageYOffset(rr);
			      
			      	currentHeightt=currentHeightt+yy;
			          	if(currentHeightt>Pageheight)
			          	Pageheight=currentHeightt;
			          	
			          	currentWidthh=currentWidthh+xx;
			          	if(currentWidthh>Pagewidth)
			          		Pagewidth=currentWidthh;
			   			 
			          }
			  
			       
			       obj.put("Pageheight", (int)Pageheight+"");
			       obj.put("Pagewidth", (int)Pagewidth+"");
			       return obj;
			 }
			 
				public String getAttachmentOriginalName(int AttachementId) throws Exception{


					DBUtil db = null;
					ResultSet res = null;
					String attachmentOriginalName = "";
					try{

						db = new DBUtil("CTS");
						res = db.execQuery( "select ATTACH_NAME from CTS_ATTACHMENT where dkey=" + AttachementId );


						while(res.next())
						{
							attachmentOriginalName = res.getString("ATTACH_NAME");
						}

				

					}
					finally
					{
						DBUtil.closeRS(res);
						DBUtil.close(db);
					}

					attachmentOriginalName=	attachmentOriginalName.replace("/", "-");
					attachmentOriginalName=	attachmentOriginalName.replace("\\", "-");
					attachmentOriginalName=	attachmentOriginalName.replace(":", "-");
					return attachmentOriginalName;
					

				}
}
