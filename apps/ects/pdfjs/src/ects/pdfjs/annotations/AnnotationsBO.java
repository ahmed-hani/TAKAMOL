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
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Clob;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.axiom.util.base64.Base64Utils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.imgscalr.Scalr;
import org.imgscalr.Scalr.Mode;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;
import org.json.JSONArray;
import org.w3c.dom.Element;

import com.aspose.email.MailMessage;
import com.aspose.email.SaveOptions;
import com.aspose.pdf.Document;
import com.aspose.pdf.Field;
import com.aspose.pdf.Page;
import com.aspose.pdf.Rotation;
import com.aspose.pdf.SignatureField;
import com.aspose.pdf.facades.PdfFileInfo;
import com.aspose.pdf.operators.ConcatenateMatrix;
import com.aspose.pdf.operators.Do;
import com.aspose.pdf.operators.GRestore;
import com.aspose.pdf.operators.GSave;
import com.aspose.slides.Presentation;
import com.aspose.slides.SaveFormat;
import com.aspose.words.LoadFormat;
import com.aspose.words.LoadOptions;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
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
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.BarCode;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocConstants;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRevision;
import es.cls.doc.ESDocRevisionRights;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.cls.uri.URISolver;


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
	public Object saveAnnotation(JSONObject json,String usercode) throws Exception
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
		String trailType = "";
		String nodeId = "";
		ResultSet  		rs 				= null;
		String			sql				= null;

		String			    attachId		= "0";
		try 
		{
//			dbutil        = new DBUtil("CTS");
			//dbutil.setAutoCommit(false);
			token		  = usercode;//json.getString("Token");
			nodeId		  = json.getString("nodeId");
//			if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
//				token = CurrentESSession.getAttributeString("delegate_for", null);
//			}
			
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
								trailType = "HandWritingAnnotation";
								handwritingList.add(highlight);
							}
							if(type.equalsIgnoreCase("27"))
							{
								deleteAllannotations(dataObj.getCsdocId());
								// Handwriting new annotation
								HandWritingMoveable highlight = objectMapper.readValue(annotation.toString(), HandWritingMoveable.class);
								if(highlight.getShapes()==0 && !highlight.getCreated()){

								}else{
									trailType = "HandWritingAnnotation";
									handwritingMoveableList.add(highlight);
								}
							}
							if(type.equalsIgnoreCase("2"))
							{
								deleteAllannotations(dataObj.getCsdocId());
								// Highlight annotation
								trailType = "HighlightAnnotation";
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
									trailType = "NoteAnnotation";
									notesList.add(note);
								}
								else
								{
									if(type.equalsIgnoreCase("1"))
									{
										deleteAllannotations(dataObj.getCsdocId());
										// Stamp annotation
										Signature signature = objectMapper.readValue(annotation.toString(), Signature.class);
										trailType = "StampAnnotation";
										stampList.add(signature);
										
										/*
										 
										  String printPdf = "";
										  printPdf = newFilename;
										 String filePath = request.getServletContext().getRealPath("temp");
										 if (transferId != null && !transferId.isEmpty() && transferId != "" && withBarcode.equals("1")) {
											printPdf = filePath + "/" + printPdf;
											GenerateDocumentBarcode sdds = new GenerateDocumentBarcode();
											HashMap map = getTransferDetails(json.getString("transferId"));
											printPdf = sdds.process(map, printPdf, filePath, "bar_" + newFilename);
											printPdf = "/" + printPdf;
										}*/
										
										
										
									}
									else
									{
										// Don't save barcode annotations and dummy signatures which are returned in the result of saveAnnotaion
										if((type.equalsIgnoreCase("8") || type.equalsIgnoreCase("7")) && !annotation.getString("ImageName").endsWith("Barcode") && !annotation.getString("ImageName").endsWith("DummySign"))
										{
											// Signature annotation
											Signature signature = objectMapper.readValue(annotation.toString(), Signature.class);
											trailType = "SignatureAnnotation";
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

			ESDocAPI docApi = null;
//			if(!Strings.isNullOrEmpty(nodeId)){
//				docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey);
//	        	java.util.Hashtable<String, String> metadata = new java.util.Hashtable<String, String>();
//				metadata.put("NB_PAGES", SqlTool.selectOneString("dPortal", "select NB_PAGES from CSDOCS where dkey = " + docApi.getLatestRevision().getId()));
//				ESDocParams docParams = new ESDocParams(docApi.getLatestRevision().getDocURI().toString());
//				docParams.setDocName(docApi.getDocName());
//				docParams.setUser(CurrentESSession.getUserCode().equals("guest")?token:CurrentESSession.getUserCode());
//				docParams.setDescription(docApi.getDescription());
//				docParams.setMetadata(metadata);
//				docApi.lock();
//				docApi.addRevision(docParams);
//				docApi.unlock();
//			}

			String oldDkey=dkey;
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

//			if(!Strings.isNullOrEmpty(nodeId)){
//				dkey = docApi.getLatestRevision().getId();
//			}

			if(signList.size()>0)
			{
				dkey = saveSign(signList,token,attachId, dkey);
				saveSignatureStamp(signList, token, dkey,attachId,scale);
				updatePreviouseSignatureStamp(oldDkey,dkey);
				
			}



			// Add new revision of the attachment and copy barcode annotation to the new revision.
			//	ESDocAPI esDoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey);
			//ESDoc esDoc = new ESDoc(clsStaticData.dPortalDBName, dkey + "");
			//	dkey=addNewRevisionWithAnnots(attachId, dkey, token, esDoc.getFile().getAbsolutePath(), "Pdfjs annotation new revision");

			if(highlightList.size()>0)
			{
				saveHighlightList(highlightList, token,dkey,attachId);
			}

			if(notesList.size() > 0)
			{
				saveNotes(notesList, token, dkey,attachId);
			}

			if(stampList.size() > 0)
			{
				
			//	saveStamp(stampList, token, dkey,scale,attachId);
				if("true".equals(json.getString("isSTCSignatureExist"))){
				dkey = saveStampAsImage(stampList, token, dkey);
				}
				saveStamp(stampList, token, dkey, scale, attachId);

			}

			if(handwritingList.size()>0)
			{
				saveHandWritingList(handwritingList, token,dkey,attachId);
			}

			if(handwritingMoveableList.size()>0)
			{
				if("true".equals(json.getString("isSTCSignatureExist"))){
					long dkeyToLong=Long.parseLong(dkey);
					dkeyToLong++;
					dkey=dkeyToLong+"";
					}
				saveHandWritingMoveableList(handwritingMoveableList, token,dkey,attachId);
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

				try {
				    // Decode the base64 string
				    imageByte = Base64.getDecoder().decode(annotations.split(",")[1]);
				    ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
				    image = ImageIO.read(bis);
				    bis.close();
				} catch (Exception e) {
				    e.printStackTrace();
				}
				
				// write the image to a file
				TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
				ImageIO.write(image, "png", tmpfile.getFileObject());
				latestDkey = addSignatureImageToPDF(esDoc.getFile(), tmpfile.getFileObject(), dkey + "", tmpSign,
						token);
			if(latestDkey!=null && !latestDkey.isEmpty() ){
				saveAttachmentsSignatureLogs(attachmentId,latestDkey,token,tmpSign.getSignType(),tmpSign.getPage());
			}
			
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		return latestDkey;
	}
	
	private void saveStamp(List<Signature> stampList, String token, String dkey,String scale,String cst_attachment_id) throws Exception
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
				allparams.put(ViewerAnnots.Table.TableName + "." + "CSDOCID", dkey);
				allparams.put(ViewerAnnots.Table.TableName + "." + "ATTACHMENT_ID", cst_attachment_id);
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
	
	private String saveStampAsImage(List<Signature> stampList, String token, String dkey) throws Exception {
	    String latestDkey = dkey;

	    for (Signature stamp : stampList) {

	        // نفس فكرة signature
	        byte[] imageByte = Base64.getDecoder().decode(stamp.getContent().split(",")[1]);
	        ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
	        BufferedImage image = ImageIO.read(bis);

	        TmpFile tmpfile = TmpFile.createNew("stamp.png", "stamp.png", true);
	        ImageIO.write(image, "png", tmpfile.getFileObject());

	        ESDocAPI esDoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + latestDkey);

	        // reuse نفس الميثود
	    //   if(stamp.getImageName().contains("Baercoede")) {
	        latestDkey = addSignatureImageToPDF(
	                esDoc.getFile(),
	                tmpfile.getFileObject(),
	                latestDkey,
	                stamp,
	                token
	        ); //}
	    }

	    return latestDkey;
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
				
				String annotations 	= tmpStamp.getImageName();

				String xml = fillStampXml(annotations, "Sign",tmpStamp.getPermittedUsers(),tmpStamp.getPermittedDepts(),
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
	
	public void updatePreviouseSignatureStamp(String dkey,String latestkey) throws Exception{
		DBUtil db = null;
		try{
			db = new DBUtil(clsStaticData.dPortalDBName);
			db.executeUpdate( "update csviewer_annots  set CSDOCID="+latestkey +",docuri='getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "'  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "' and TYPE='SignatureStamp'");
		}
		finally
		{
			DBUtil.close(db);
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

	private void saveHighlightList(List highlightList, String token, String dkey,String cst_attachment_id) throws Exception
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
				allparams.put(ViewerAnnots.Table.TableName + "." + "ATTACHMENT_ID", cst_attachment_id);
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


	private void saveHandWritingList(List highlightList, String token, String dkey,String cst_attachment_id) throws Exception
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
				allparams.put(ViewerAnnots.Table.TableName + "." + "CSDOCID", dkey);
				allparams.put(ViewerAnnots.Table.TableName + "." + "ATTACHMENT_ID", cst_attachment_id);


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


	private void saveHandWritingMoveableList(List highlightList, String token, String dkey,String cst_attachment_id) throws Exception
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

				allparams.put(ViewerAnnots.Table.TableName + "." + "CSDOCID", dkey);
				allparams.put(ViewerAnnots.Table.TableName + "." + "ATTACHMENT_ID", cst_attachment_id);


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


	private void saveNotes(List<Notes> noteList, String token, String dkey,String cst_attachment_id ) throws Exception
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
				allparams.put(ViewerAnnots.Table.TableName + "." + "ATTACHMENT_ID", cst_attachment_id);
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
		String tableName = "", dbName = ""; String nbPages = "";

		try
		{
			db  = new DBUtil("dPortal");
			res = db.execQuery("SELECT RECORDKEY,TABLENAME,DBNAME,NB_PAGES FROM CSDOCS WHERE DKEY = "+dkey);
			while(res.next())
			{
				recordkey = res.getInt("RECORDKEY");
				tableName = res.getString("TABLENAME");
				dbName = res.getString("DBNAME");
				nbPages = res.getString("NB_PAGES");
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
			String descriptionSign = "DMS".equals(dbName)? "":"Signature";
			return addNewRevisionWithAnnots(String.valueOf(recordkey), dkey,usercode,originalPdfFileName,descriptionSign,tableName,dbName,nbPages);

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





	private String addNewRevisionWithAnnots(String attachmentId, String dkey, String usercode,String originalPdfFileName, String revDescription,String tableName,String dbName,String nbPages) throws Exception
	{
		DBUtil db = null;
		ResultSet res = null;
		try
		{
			if(tableName == null || "".equals(tableName))
				tableName = "CTS_ATTACHMENT";
			if(dbName == null || "".equals(dbName))
				dbName = "CTS";
			
			ESDocRecord  docRec  = new ESDocRecord(dbName,tableName,String.valueOf(attachmentId));
			ESDoc[] docs = ESDoc.fromRecord(docRec);

			ESDoc lastDoc = null;
			for(ESDoc esdoc : docs){
				lastDoc = esdoc;
			}
			ESDocAPI docAPI = new ESDocAPI("dPortal", lastDoc.getLatestRevision().getId());
			ESDocParams docParams = new ESDocParams(originalPdfFileName);
			docParams.setDocName(lastDoc.getDocName());
			String nbP = SqlTool.selectOneString("dPortal", "select NB_PAGES from CSDOCS where dkey = " + docAPI.getLatestRevision().getId());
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
			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = '"+ tableName +"' and current_version = 'true'");
			String lastestDkey = "";
			while(res.next())
			{
				lastestDkey = res.getString("dkey");
			}
			
			SqlTool.execute("dPortal", "update csdocs set NB_PAGES = "+  nbPages + " where dkey = " + lastestDkey);

			DBUtil.closeRS(res);
			res = db.execQuery("select 'getdocs:///DocMapCSDOCS.dPortal/" + lastestDkey + "' as docuri, page,type,posx,posy,width,height,zindex,createdby,creation_time,update_time,annotation_data,bgcolor,opacity,page_width,page_height,clientid, permissions  from csviewer_annots where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "' and type = 'barcode'");
			Record record = new Record("dPortal", ViewerAnnots.Table.TableName);
			while(res.next())
			{
				Hashtable<String, Object> allparams = new Hashtable<String, Object>();
				allparams.put(ViewerAnnots.Table.TableName + "." + ViewerAnnots.Table.TYPE, res.getString("type"));
				allparams.put(ViewerAnnots.Table.TableName + "." + "CSDOCID", lastestDkey);
				allparams.put(ViewerAnnots.Table.TableName + "." + "ATTACHMENT_ID", attachmentId);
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
			res = db.execQuery("Delete CSVIEWER_ANNOTS where DOCURI ='getdocs:///DocMapCSDOCS.dPortal/"+ attachmentId + "' and TYPE <> 'SignatureStamp'");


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


	public static TmpFile getAttachment(ESDocRevision docApi)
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

       java.io.FileInputStream fs = null;
       com.aspose.pdf.Document doc = null;
       try {
                     // resize image in point to fit A4 paper
                     BufferedImage readImage = ImageIO.read(docApi.getFile());
           double imgW = readImage.getWidth() * 0.75;
           double imgH = readImage.getHeight() * 0.75;
           double rateX =  595.0/imgW;
           double rateY = 842.0/imgH;
           double scale = Math.min(rateX, rateY);
           double width = imgW * scale;
           double height = imgH * scale;

                     doc = new com.aspose.pdf.Document();
                     com.aspose.pdf.Page page = doc.getPages().add();
                     page.getPageInfo().setWidth(595);
                     page.getPageInfo().setHeight(842);
                     page.getPageInfo().getMargin().setBottom(0);
                     page.getPageInfo().getMargin().setTop(0);
                     page.getPageInfo().getMargin().setLeft(0);
                     page.getPageInfo().getMargin().setRight(0);
                     page.setCropBox(new com.aspose.pdf.Rectangle(0, 0, 595, 842));

                     fs = new java.io.FileInputStream(docApi.getFile());
                     com.aspose.pdf.Image image1 = new com.aspose.pdf.Image();
                     image1.setImageStream(fs);
                     image1.setFixWidth(width);
                     image1.setFixHeight(height);
                     page.getParagraphs().add(image1);

                     noExtfileName   = docApi.getDocName().substring(0,docApi.getDocName().indexOf("."));
                     tmpfile         = TmpFile.createNew(noExtfileName, ".pdf", true);
                     doc.save(tmpfile.getFileObject().getAbsolutePath());
                  // fix the pdf with itext
                     byte[] pdfBytes = java.nio.file.Files.readAllBytes(tmpfile.getFileObject().toPath());
                     byte[] fixedPdfBytes = fixPdfWithIText(pdfBytes);
                     java.nio.file.Files.write(tmpfile.getFileObject().toPath(), fixedPdfBytes);
       } catch (Exception e) {
           e.printStackTrace();
       } finally {
           try { if (fs != null) fs.close(); } catch (Exception ex) { ex.printStackTrace(); }
           if (doc != null) doc.dispose();
       }
       
//   noExtfileName   = docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
//   tmpfile               = TmpFile.createNew(noExtfileName, ".pdf", true);
       
//    doc.save(tmpfile.getFileObject().getAbsolutePath());
//   doc.dispose();
}else if(fileName.toLowerCase().endsWith(".tiff") 
                    || fileName.toLowerCase().endsWith(".tif")){
	try
	{
		tmpfile=converttiffToPdf(docApi);
	}
	catch(Exception e)
	{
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
		
//		attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());
		doc.save(tmpfile.getFileObject().getAbsolutePath());
		doc.dispose();
	}

	
            } else if (fileName.toLowerCase().endsWith(".docs")
					|| fileName.toLowerCase().endsWith(".docx")
					|| fileName.toLowerCase().endsWith(".doc")
					|| fileName.toLowerCase().endsWith(".txt"))
			{
				com.aspose.words.Document wordDocument 	= new com.aspose.words.Document(docApi.getFile().getPath());
				noExtfileName 							= docApi.getDocName().substring(0,docApi.getDocName().indexOf("."));
				tmpfile 								= TmpFile.createNew(noExtfileName, ".pdf", true);

				
			    com.aspose.words.PdfSaveOptions options = new com.aspose.words.PdfSaveOptions();
			                options.setNumeralFormat(1);
			             //   wordDocument.getLayoutOptions().setTextShaperFactory(com.aspose.words.shaping.harfbuzz.HarfBuzzTextShaperFactory.getInstance());
			                wordDocument.save(tmpfile.getFileObject().getPath(),options);
			                //wordDocument.save(tmpfile.getFileObject().getPath());

			} 
			else if (fileName.toLowerCase().endsWith(".xlsx"))
			{
				String rootDirectoryUrl = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
		    	// Create a stream object containing the license file
		    	FileInputStream fstream = new FileInputStream(rootDirectoryUrl+"WEB-INF/" + "Aspose.Total.Product.Family.lic");
		    	com.aspose.cells.License licencecells=new com.aspose.cells.License();
		    	licencecells.setLicense(fstream);
				
				
				com.aspose.cells.Workbook excelDocument = new com.aspose.cells.Workbook(docApi.getFile().getPath());
				noExtfileName 							= docApi.getDocName().substring(0,docApi.getDocName().indexOf("."));

				//				attachmentVO.setStatus(AttachmentStatus.NOTPDF.ordinal());

				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);

				excelDocument.save(tmpfile.getFileObject().getPath());
			} 
			else if (fileName.toLowerCase().endsWith(".pdf"))
			{

			} 
//			else if(fileName.toLowerCase().endsWith(".mpp"))
//			{
//				Project project = new Project(docApi.getFile().getPath());
//				noExtfileName = fileName.substring(0,fileName.indexOf("."));
//				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
//				project.save(tmpfile.getFileObject().getPath(), SaveFileFormat.PDF);
//			}
//			else if(fileName.toLowerCase().endsWith(".vsdx"))
//			{
//				Diagram diagram = new Diagram(docApi.getFile().getPath());
//
//				// Options when saving a diagram into the PDF format
//				PdfSaveOptions options = new PdfSaveOptions();
//				// discard saving background pages of the Visio diagram
//				options.setSaveForegroundPagesOnly(true);
//				// specify the quality of JPEG compression for images (if JPEG compression is used). Default is 95.
//				options.setJpegQuality(100);
//				// specify default font name
//				options.setDefaultFont("Arial");
//				// conformance level for generated PDF document.
//				options.setCompliance(PdfCompliance.PDF_15);
//				PageSize pgSize = new PageSize(PaperSizeFormat.A_4);
//				options.setPageSize(pgSize);
//				
//				noExtfileName = fileName.substring(0,fileName.indexOf("."));
//				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
//				diagram.save(tmpfile.getFileObject().getPath(), options);
//			}
			else if(fileName.toLowerCase().endsWith(".pptx") || fileName.toLowerCase().endsWith(".ppt"))
			{
				   Presentation pres = new Presentation(docApi.getFile().getPath());
				   noExtfileName = fileName.substring(0,fileName.indexOf("."));
				   tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				   pres.save(tmpfile.getFileObject().getPath(), SaveFormat.Pdf);
			}
			else if(fileName.toLowerCase().endsWith(".msg")) {
				MailMessage eml = MailMessage.load(docApi.getFile().getPath());
				
				//Save the Message to output stream in MHTML format
				ByteArrayOutputStream emlStream = new ByteArrayOutputStream();
				eml.save(emlStream, SaveOptions.getDefaultMhtml());
				
				//Load the stream in Word document
				LoadOptions lo = new LoadOptions();
				lo.setLoadFormat(LoadFormat.MHTML);
				com.aspose.words.Document doc = new com.aspose.words.Document(new ByteArrayInputStream(emlStream.toByteArray()), lo);
				
				//Save to disc
				noExtfileName = docApi.getDocName().substring(0,docApi.getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				doc.save(tmpfile.getFileObject().getPath());
			}
//			else if(fileName.toLowerCase().endsWith(".dwg")){
//				String exportedFile = AutoCadFilesConversion.dwgToPdf(docApi.getFile().getPath());
//				tmpfile = TmpFile.createWith(exportedFile);
//			} 
//			else if(fileName.toLowerCase().endsWith(".dwf")){
//					String exportedFile = AutoCadFilesConversion.dwfToPdf(docApi.getFile().getPath());
//					tmpfile = TmpFile.createWith(exportedFile);
//			}
			
		} 
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return tmpfile;
	}

	
	private static byte[] fixPdfWithIText(byte[] pdfBytes) {
	    try {
	        com.itextpdf.text.pdf.PdfReader reader = new com.itextpdf.text.pdf.PdfReader(pdfBytes);
	        ByteArrayOutputStream baos = new ByteArrayOutputStream();
	        com.itextpdf.text.Document document = new com.itextpdf.text.Document();
	        com.itextpdf.text.pdf.PdfWriter writer = com.itextpdf.text.pdf.PdfWriter.getInstance(document, baos);
	        
	        document.open();
	        
	        int pages = reader.getNumberOfPages();
	        for (int i = 1; i <= pages; i++) {
	            com.itextpdf.text.pdf.PdfImportedPage page = writer.getImportedPage(reader, i);
	            document.newPage();
	            writer.getDirectContent().addTemplate(page, 0, 0);
	        }
	        
	        document.close();
	        reader.close();
	        
	        return baos.toByteArray();
	    } catch (Exception e) {
	        e.printStackTrace();
	        return pdfBytes;
	    }
	}

	public static TmpFile  converttiffToPdf(ESDocRevision docApi) throws Exception{
		
		
		InputStream isImage=null;
		com.aspose.imaging.fileformats.tiff.TiffImage imageTemp =null;
		Document doc=null;
		TmpFile tmpfile 		= null;
		try{
		 imageTemp = (com.aspose.imaging.fileformats.tiff.TiffImage)com.aspose.imaging.Image.load(docApi.getFile().getAbsolutePath());

		int framesCount = imageTemp.getFrames().length;
		
		int maxHeight = 0;
		int maxWidth = 0;
        String fileName 			= docApi.getFile().getName();;

		int defaultDPI = 72;    

		for (int i = 0; i < framesCount; i++) {
		   com.aspose.imaging.fileformats.tiff.TiffFrame frame = imageTemp.getFrames()[i];

		    if (frame.getHeight() > maxHeight) {
		       maxHeight = frame.getHeight();
		    }

		    if (frame.getWidth()> maxWidth) {
		       maxWidth = frame.getWidth();
		    } 
		}

		double verticalResolution = imageTemp.getVerticalResolution();
		if (verticalResolution == 0) {
		    verticalResolution = 300;
		}

		double horizontalResolution = imageTemp.getHorizontalResolution();
		if (horizontalResolution == 0) {
		    horizontalResolution = 300;
		}

		//System.out.println(maxHeight + " " + maxWidth);
		double scaledHeight = maxHeight * defaultDPI / verticalResolution ;
		double scaledWidth = maxWidth * defaultDPI / horizontalResolution;

		 doc = new Document();
		Page page = doc.getPages().add();
		com.aspose.pdf.Image image = new com.aspose.pdf.Image();
		page.getPageInfo().getMargin().setBottom(0);
		page.getPageInfo().getMargin().setTop(0);
		page.getPageInfo().getMargin().setLeft(0);
		page.getPageInfo().getMargin().setRight(0);

		//---  Same size in inches ---
		page.getPageInfo().setHeight(scaledHeight); 
		page.getPageInfo().setWidth(scaledWidth);

		//--- Or same size in pixels ---
		// page.getPageInfo().setHeight(maxHeight);
		// page.getPageInfo().setWidth(maxWidth);

		 isImage = new FileInputStream(docApi.getFile());
		image.setImageStream(isImage);
		page.getParagraphs().add(image);
		
		String noExtfileName 	= fileName.substring(0,fileName.indexOf("."));
		tmpfile 		= TmpFile.createNew(noExtfileName, ".pdf", true);
		doc.save(tmpfile.getFileObject().getAbsolutePath());
		doc.dispose();
		 isImage.close();
	      imageTemp.dispose();
		}finally {
			if(doc!=null)
				 doc.dispose();
				if(isImage!=null)
			      isImage.close();
				if(imageTemp!=null)
			      imageTemp.dispose();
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
			String isSTCSigned = SqlTool.selectOneString("CTS",
					" select IS_STC_SIGNED from CTS_ATTACHMENT ca " + 
					" left join TAKAMOL_PORTAL..CSDOCS cd on ca.DKEY=cd.RECORDKEY " + 
					" where cd.DKEY==  " + attachmentId );
			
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
	/*		sql 			="select * from csviewer_annots where DOCURI ='getdocs:///DocMapCSDOCS.dPortal/"+ attachmentId + "'"+" "
					+ "   createdby <> 'ali' "
					+ "    and TRY_CONVERT(datetime2, CREATION_TIME, 103) "
					+ "        > TRY_CONVERT(datetime2,'2026-01-08 14:04:54.333' ) "
					+ "  ) order by page, case when createdby <>  '"+token+"' then 1 else 5 end";
					*/

				sql 			="select * from csviewer_annots where DOCURI ='getdocs:///DocMapCSDOCS.dPortal/"+ attachmentId + "'"+" order by page, case when createdby <>  '"+token+"' then 1 else 5 end";
			//	sql 			= "select * from CSVIEWER_ANNOTS where DOCURI like '%"+ attachmentId + "'";//csdocsDkey.get(j)
			rs 				= db.execQuery(sql);
			while (rs != null && rs.next())
			{
				type 			= rs.getString("type");
				if(type.equals("SignatureStamp") ){
					
				}else{
				highlightsMap 	= new HashMap<>();
				notesMap 		= new HashMap<>();
				k 				= k + 100;
				annotMap 		= new HashMap();
				int isBarcode	=0;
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
					

					
					boolean HiddenOnlyy=false;
					
					if(PermissionOption == null) PermissionOption = "";
					if(PermissionOption.equals("all") || PermissionOption.isEmpty()){
						
						HiddenOnlyy=false;
						
						
						
					}else if(PermissionOption.equals("pagePermissionEveryoneExcept")){
						
						if(founduser && foundDept){
						
							HiddenOnlyy=true;
						}else {
							HiddenOnlyy=false;
						}
					}else if(PermissionOption.equals("pagePermissionNooneExcept")){
						
						if(founduser && foundDept){
						
							HiddenOnlyy=false;
						}else {
							HiddenOnlyy=true;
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
					if (imageName.contains("Baercoede")) {
						isBarcode=1;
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
							
							if(founduser && foundDept){
							
								HiddenOnlyy=true;
							}else {
								HiddenOnlyy=false;
							}
						}else if(PermissionOption.equals("pagePermissionNooneExcept")){
							
							if(founduser && foundDept){
							
								HiddenOnlyy=false;
							}else {
								HiddenOnlyy=true;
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
					if(isBarcode==1) {
						if(isSTCSigned!=null && isSTCSigned.equalsIgnoreCase("true")){							   
						continue;
						}
					}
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
		//String dsds=CurrentESSession.getUserCode();
		SignatureDBStore dbStore = new SignatureDBStore();
		List<SignatureDBObj> signatures = dbStore.getUserSignatures(sUserCode);
		for (SignatureDBObj item : signatures) {
			try{
			ESDocAPI docApi = new ESDocAPI(item.getImageURI().toString());
			jsonSignature = new JSONObject();
			jsonSignature.put("Url", "");
		
			jsonSignature.put("imageBase64", cmd_getsignaturedata(item.getdKey(),false));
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
		//String dsds=CurrentESSession.getUserCode();
		SignatureDBStore dbStore = new SignatureDBStore();
		List<SignatureDBObj> signatures = dbStore.getUserSignatures(sUserCode);
		for (SignatureDBObj item : signatures) {
			try{
				if(item.getSignType().equalsIgnoreCase("signature"))
				{
					ESDocAPI docApi = new ESDocAPI(item.getImageURI().toString());
					jsonSignature = new JSONObject();
					jsonSignature.put("Url", "");
				
					jsonSignature.put("imageBase64", cmd_getsignaturedata(item.getdKey(),true));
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

	public String cmd_getsignaturedata(String signatureId,boolean signatureResized) throws Exception {
		SignatureDBStore dbStore = new SignatureDBStore();
		ESDocRecord signatureRecord = new ESDocRecord(clsStaticData.dPortalDBName, "CSSIGN", signatureId);
		SignatureDBObj signature = dbStore.getSignatureById(signatureRecord);
		BufferedImage image = ImageIO.read(signature.getImageURI().getFileObject());
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		if(signatureResized) {
		 BufferedImage resizedImage = resizeAndCrop(image,130,100);
		ImageIO.write(resizedImage, "png", baos);
		}else {
			ImageIO.write(image, "png", baos);
		}
		baos.flush();
		byte[] imageInByte = baos.toByteArray();
		baos.close();
		return Base64Utils.encode(imageInByte);
	}

	public BufferedImage getresizedImage(BufferedImage image) {
		
		
		 BufferedImage resizedImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
		    Graphics2D graphics2D = resizedImage.createGraphics();
		    graphics2D.drawImage(image, 0, 0, 100, 100, null);
		    graphics2D.dispose();
		    
		    
		return resizedImage;
	}
	
	private BufferedImage resizeAndCrop(BufferedImage bufferedImage, Integer width, Integer height) {

	    Mode mode = (double) width / (double) height >= (double) bufferedImage.getWidth() / (double) bufferedImage.getHeight() ? Scalr.Mode.FIT_TO_WIDTH
	            : Scalr.Mode.FIT_TO_HEIGHT;

	    bufferedImage = Scalr.resize(bufferedImage, Scalr.Method.ULTRA_QUALITY, mode, width, height);

	    int x = 0;
	    int y = 0;

	    if (mode == Scalr.Mode.FIT_TO_WIDTH) {
	        y = (bufferedImage.getHeight() - height) / 2;
	    } else if (mode == Scalr.Mode.FIT_TO_HEIGHT) {
	        x = (bufferedImage.getWidth() - width) / 2;
	    }

//	    bufferedImage = Scalr.crop(bufferedImage, x, y, width, height);

	    return bufferedImage;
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


	public void saveAttachmentsPrintLogs(String CSDOC_ID,String userCode,String Print_Type,String watermark,String barcode) throws Exception
	{

		Hashtable <String,Object>allparams = new Hashtable<String,Object>();

		DBUtil dbUtil = null;
		try 
		{
			CTSCService ctscService = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
			dbUtil = new DBUtil(ctscService.getDBName());



			allparams.put("CTS_ATTACHMENTS_PRINT_LOGS" + "." + "CSDOC_ID", CSDOC_ID);
			allparams.put("CTS_ATTACHMENTS_PRINT_LOGS" + "." + "USERCODE", userCode);

			Calendar cal = Calendar.getInstance();
			Date date=cal.getTime();
			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
			String formattedDate=dateFormat.format(date);

			allparams.put("CTS_ATTACHMENTS_PRINT_LOGS" + "." + "CREATION_DATE", formattedDate);

			allparams.put("CTS_ATTACHMENTS_PRINT_LOGS" + "." + "PRINT_TYPE", Print_Type);
			allparams.put("CTS_ATTACHMENTS_PRINT_LOGS" + "." + "WATER_MARK", watermark);
			allparams.put("CTS_ATTACHMENTS_PRINT_LOGS" + "." + "BARCODE", barcode);



			dbUtil.updateRecord(new HashtableParams(), allparams, "CTS_ATTACHMENTS_PRINT_LOGS");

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
			allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "SIGN_TYPE", signType);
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

	/*		sql 			="select * from csviewer_annots where DOCURI ='getdocs:///DocMapCSDOCS.dPortal/"+ attachmentId + "'"+" "
					+ "   createdby <> 'ali' "
					+ "    and TRY_CONVERT(datetime2, CREATION_TIME, 103) "
					+ "        > TRY_CONVERT(datetime2,'2026-01-08 14:04:54.333' ) "
					+ "  ) order by page, case when createdby <>  '"+token+"' then 1 else 5 end";
					*/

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
	
	public String deletePdfPageById(String attachmentId,String dkey, int pageId,String userCode) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		ESDocAPI docApi =null;
		File f = null;
		try{

			 docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
			File filee=docApi.getFile();
			String ddd= filee.getAbsolutePath();
			Document pdfDocument1 = new Document(filee.getAbsolutePath());

			// Delete a page
			pdfDocument1.getPages().delete(pageId);

//			String newFilenameBase = "Fileafterdeletepage" + UUID.randomUUID().toString();
			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			f = new File(url+"tmp/"+"Fileafterdeletepage"+ UUID.randomUUID().toString()+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());


			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(userCode);
			docParams.setDescription("New Revision");

			docApi.lock();
			docApi.addRevision(docParams);
		//	docApi.getLatestRevision().changeDocPath(docApi.getLatestRevision().getDocURI().toString());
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
			docApi.unlock();
			f.delete();
		}

		return lastestDkey;
	}

	public String deletePdfPageById(String attachmentId,String dkey, int pageId,String userCode,String nodeId) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		File f = null;
		String lastestDkey = "";
		try{

			ESDocAPI docApi = new ESDocAPI(dkey);
			File filee=docApi.getFile();
			String ddd= filee.getAbsolutePath();
			Document pdfDocument1 = new Document(filee.getAbsolutePath());

			// Delete a page
			pdfDocument1.getPages().delete(pageId);

//			String newFilenameBase = "Fileafterdeletepage" + UUID.randomUUID().toString();
			String url = clsStaticData.getCoreParamString("DocJAIPrefix", "");
//			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			f = new File(url+"tmp/"+"Fileafterdeletepage"+ UUID.randomUUID().toString()+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());
			java.util.Hashtable<String, String> metadata = new java.util.Hashtable<String, String>();
			metadata.put("NB_PAGES", pdfDocument1.getPages().size()+"");
			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
//			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(userCode);
			docParams.setMetadata(metadata);
			docParams.setDescription(docApi.getDescription());

			docApi.lock();
			docApi.addRevision(docParams);
			docApi.unlock();

			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
			lastestDkey = /*"getdocs:///DocMapCSDOCS.dPortal/" +*/ docApi.getId();
			DBUtil.closeRS(res);
			deleteAnnotationsofPage(db,pageId,dkey);
			updateAnnotationsDocUri(db,dkey,lastestDkey);
			updateAnnotationsPageId(db,pageId,lastestDkey);
			callAuditTrail(dkey, DMSAuditTrailEnum.deletepage.toString(),nodeId,docApi);
//			saveAttachmentsContextMenuLogs(attachmentId+"", dkey+"",lastestDkey,userCode, pageId+"", "Deleted Page");
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
			f.delete();
		}

		return lastestDkey;
	}

	public String insertEmptyPdfPageById(String attachmentId,String dkey, int pageId,String key,String userCode) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		ESDocAPI docApi =null;
		File f = null;
		try{

		    docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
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


//			String newFilenameBase = "Fileafterinsertblankpage" + UUID.randomUUID().toString();
			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			f = new File(url+"tmp/"+"Fileafterinsertblankpage"+ UUID.randomUUID().toString()+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());


			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(userCode);
			docParams.setDescription("New Revision");

			docApi.lock();
			docApi.addRevision(docParams);
    	//	docApi.getLatestRevision().changeDocPath(docApi.getLatestRevision().getDocURI().toString());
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
			docApi.unlock();
			f.delete();
		}

		return lastestDkey;
	}

	public String insertEmptyPdfPageById(String attachmentId,String dkey, int pageId,String key,String userCode,String nodeId) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		File f = null;
		String lastestDkey = "";
		String auditTrailAction = "";
		try{

			ESDocAPI docApi = new ESDocAPI(dkey);
			File filee=docApi.getFile();
			String ddd= filee.getAbsolutePath();
			Document pdfDocument1 = new Document(filee.getAbsolutePath());


			if(key.equals("appendabove")){
				// insert a empty page above
				auditTrailAction = "insertblankabove";
				pdfDocument1.getPages().insert(pageId);
			}else{
				// insert a empty page below
				//pageId=pageId+1;
				pdfDocument1.getPages().insert(pageId+1);
				auditTrailAction = "insertblankbelow";
			}


//			String newFilenameBase = "Fileafterinsertblankpage" + UUID.randomUUID().toString();
			String url = clsStaticData.getCoreParamString("DocJAIPrefix", "");
			f = new File(url+"tmp/"+"Fileafterinsertblankpage"+ UUID.randomUUID().toString()+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());
			java.util.Hashtable<String, String> metadata = new java.util.Hashtable<String, String>();
			metadata.put("NB_PAGES", pdfDocument1.getPages().size()+"");
			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
//			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(userCode);
			docParams.setDescription(docApi.getDescription());
			docParams.setMetadata(metadata);
			docApi.lock();
			docApi.addRevision(docParams);
			docApi.unlock();

			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
//			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");
//
//			while(res.next())
//			{
//				lastestDkey = res.getString("dkey");
//			}
			lastestDkey = /*"getdocs:///DocMapCSDOCS.dPortal/" +*/ docApi.getId();;

			DBUtil.closeRS(res);
			updateAnnotationsDocUri(db,dkey,lastestDkey);
			updateAnnotationsPageIdAfterPAgeAddition(db,pageId,lastestDkey, key,1);
			callAuditTrail(dkey, auditTrailAction,nodeId,docApi);
//			saveAttachmentsContextMenuLogs(attachmentId+"",dkey+"", lastestDkey,userCode, pageId+"", key);
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
			f.delete();
		}

		return lastestDkey;
	}
	
	public String rotatePdfPageById(String attachmentId,String dkey, int pageId,String key,String userCode) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		ESDocAPI docApi =null;
		File f = null;
		try{

			 docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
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


//			String newFilenameBase = "Fileafterrotatepage" + UUID.randomUUID().toString();
			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			f = new File(url+"tmp/"+"Fileafterrotatepage"+ UUID.randomUUID().toString()+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());


			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(userCode);
			docParams.setDescription("New Revision");

			docApi.lock();
			docApi.addRevision(docParams);
		//	docApi.getLatestRevision().changeDocPath(docApi.getLatestRevision().getDocURI().toString());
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
			docApi.unlock();
			f.delete();
		}

		return lastestDkey;
	}
	
	public String rotatePdfPageById(String attachmentId,String dkey, int pageId,String key,String userCode, String nodeId) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		String auditTrailAction = "";
		File f = null;
		try{

			ESDocAPI docApi = new ESDocAPI(dkey);
			File filee=docApi.getFile();
			String ddd= filee.getAbsolutePath();
			Document pdfDocument1 = new Document(filee.getAbsolutePath());


			if(key.equals("rotate90")){
				pdfDocument1.getPages().get_Item(pageId).setRotate(Rotation.on90);
				auditTrailAction = DMSAuditTrailEnum.rotateright.toString();
			}else if(key.equals("rotate180")){
				pdfDocument1.getPages().get_Item(pageId).setRotate(Rotation.on180);
				auditTrailAction = DMSAuditTrailEnum.rotatedown.toString();
			}else if(key.equals("rotate270")){
				pdfDocument1.getPages().get_Item(pageId).setRotate(Rotation.on270);
				auditTrailAction = DMSAuditTrailEnum.rotateleft.toString();
			}else if(key.equals("rotatenone")){
				pdfDocument1.getPages().get_Item(pageId).setRotate(Rotation.None);
				auditTrailAction = DMSAuditTrailEnum.originalorientation.toString();
			}


//			String newFilenameBase = "Fileafterrotatepage" + UUID.randomUUID().toString();
			String url = clsStaticData.getCoreParamString("DocJAIPrefix", "");
			f = new File(url+"tmp/"+"Fileafterrotatepage"+ UUID.randomUUID().toString()+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());
			java.util.Hashtable<String, String> metadata = new java.util.Hashtable<String, String>();
			metadata.put("NB_PAGES", pdfDocument1.getPages().size()+"");
			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
//			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(userCode);
			docParams.setDescription(docApi.getDescription());
			docParams.setMetadata(metadata);
			docApi.lock();
			docApi.addRevision(docParams);
			docApi.unlock();

			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
//			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");
//
//			while(res.next())
//			{
//				lastestDkey = res.getString("dkey");
//			}
			lastestDkey = /*"getdocs:///DocMapCSDOCS.dPortal/" +*/ docApi.getId();
			DBUtil.closeRS(res);

			updateAnnotationsDocUri(db,dkey,lastestDkey);
			callAuditTrail(dkey, auditTrailAction,nodeId,docApi);
//			saveAttachmentsContextMenuLogs(attachmentId+"",dkey+"", lastestDkey+"",userCode, pageId+"", key);
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
			f.delete();
		}

		return lastestDkey;
	}
	
	
	
	public String changePositionPdfPageById(String attachmentId,String dkey, int pageId,int newPagenumber,String userCode) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		ESDocAPI docApi = null;
		File f = null;
		try{

			 docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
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
			
//			String newFilenameBase = "Fileafterrotatepage" + UUID.randomUUID().toString();
			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			f = new File(url+"tmp/"+"Fileafterrotatepage"+ UUID.randomUUID().toString()+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());


			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(userCode);
			docParams.setDescription("New Revision");

			docApi.lock();
			docApi.addRevision(docParams);
	//		docApi.getLatestRevision().changeDocPath(docApi.getLatestRevision().getDocURI().toString());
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
			docApi.unlock();
			f.delete();
		}

		return lastestDkey;
	}
	
	public String changePositionPdfPageById(String attachmentId,String dkey, int pageId,int newPagenumber,String userCode,String nodeId) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		File f = null;
		String lastestDkey = "";
		try{

			ESDocAPI docApi = new ESDocAPI(dkey);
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
			
//			String newFilenameBase = "Fileafterrotatepage" + UUID.randomUUID().toString();
			String url = clsStaticData.getCoreParamString("DocJAIPrefix", "");
			f = new File(url+"tmp/"+"Fileafterrotatepage"+ UUID.randomUUID().toString()+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());
			java.util.Hashtable<String, String> metadata = new java.util.Hashtable<String, String>();
			metadata.put("NB_PAGES", pdfDocument1.getPages().size()+"");
			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
//			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(userCode);
			docParams.setDescription(docApi.getDescription());
			docParams.setMetadata(metadata);
			docApi.lock();
			docApi.addRevision(docParams);
			docApi.unlock();

			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
//			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");
//
//			while(res.next())
//			{
//				lastestDkey = res.getString("dkey");
//			}
			lastestDkey = /*"getdocs:///DocMapCSDOCS.dPortal/" +*/ docApi.getId();;
			DBUtil.closeRS(res);

			updateAnnotationsDocUri(db,dkey,lastestDkey);
			
			updateAnnotationsAfterchangepositionofPage(db, pageId,lastestDkey,newPagenumber);
			callAuditTrail(dkey, DMSAuditTrailEnum.changeposition.toString(),nodeId,docApi);
//			saveAttachmentsContextMenuLogs(attachmentId+"", dkey+"",lastestDkey+"",userCode, newPagenumber+"", " Change Position");
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
			f.delete();
		}

		return lastestDkey;
	}
	
	public String insertFilePageById(String attachmentId,String dkey, int pageId,String key,String newfile,String userCode,String details) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		String lastestDkey = "";
		ESDocAPI docApi=null;
		File f = null;
		try{

		    docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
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


//			String newFilenameBase = "Fileafterinsertotherfile" + UUID.randomUUID().toString();
			String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
			f = new File(url+"tmp/"+"Fileafterinsertotherfile"+ UUID.randomUUID().toString()+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());


			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(userCode);
			docParams.setDescription("New Revision");

			docApi.lock();
			docApi.addRevision(docParams);
		//	docApi.getLatestRevision().changeDocPath(docApi.getLatestRevision().getDocURI().toString());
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
			docApi.unlock();
			f.delete();
		}

		return lastestDkey;
	}
	
	public String insertFilePageById(String attachmentId,String dkey, int pageId,String key,String newfile,String userCode,String details,String nodeId) throws Exception{
		DBUtil db = null;
		ResultSet res = null;
		File f = null;
		String lastestDkey = "";
		String actionType = "";
		try{

			ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey+"");
			File filee=docApi.getFile();
			String ddd= filee.getAbsolutePath();
			Document pdfDocument1 = new Document(filee.getAbsolutePath());
			Document pdfDocument2 = new Document(newfile);

			if(key.equals("appendfileabove")){
				pdfDocument1.getPages().insert(pageId,pdfDocument2.getPages());
				actionType = "insertfileabove";
			}else{
				//pageId=pageId+1;
				pdfDocument1.getPages().insert(pageId+1,pdfDocument2.getPages());
				actionType = "insertfilebelow";
			}


//			String newFilenameBase = "Fileafterinsertotherfile" + UUID.randomUUID().toString();
			String url = clsStaticData.getCoreParamString("DocJAIPrefix", "");
			f = new File(url+"tmp/"+"Fileafterinsertotherfile"+ UUID.randomUUID().toString()+".pdf");
			// Save the new PDF file
			pdfDocument1.save(f.getAbsolutePath());// Save the new PDF file
			java.util.Hashtable<String, String> metadata = new java.util.Hashtable<String, String>();
			metadata.put("NB_PAGES", pdfDocument1.getPages().size()+"");
			ESDocParams docParams = new ESDocParams(f);
			docParams.setDocName(docApi.getDocName());
//			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			docParams.setUser(userCode);
			docParams.setDescription(docApi.getDescription());
			docParams.setMetadata(metadata);
			docApi.lock();
			docApi.addRevision(docParams);
			docApi.unlock();

			callAuditTrail(dkey, actionType,nodeId,docApi);
			// Add existing annotations to the new revision
			db = new DBUtil("dPortal");
//			res = db.execQuery("select dkey from csdocs where recordkey = '" + attachmentId +"' and tablename = 'CTS_ATTACHMENT' and current_version = 'true'");
//
//			while(res.next())
//			{
//				lastestDkey = res.getString("dkey");
//			}
			lastestDkey = /*"getdocs:///DocMapCSDOCS.dPortal/" +*/ docApi.getId();;
			DBUtil.closeRS(res);

			updateAnnotationsDocUri(db,dkey,lastestDkey);
			
			updateAnnotationsPageIdAfterPAgeAddition(db,pageId,lastestDkey, key,pdfDocument2.getPages().size());
			
//			saveAttachmentsContextMenuLogs(attachmentId+"", dkey+"",lastestDkey+"",userCode, pageId+"", details+","+key+",TotalPages:"+pdfDocument2.getPages().size());
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
//			f.delete();
		}

		return lastestDkey;
	}
	
	public void deleteAnnotationsofPage(DBUtil db, int pageId,String dkey) throws Exception{
		//res = db.execQuery("select 'getdocs:///DocMapCSDOCS.dPortal/" + lastestDkey + "'   from csviewer_annots where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "' and type = 'barcode'");
		 db.executeUpdate( "delete from csviewer_annots where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "' and page='"+pageId+"'");

	}

	public void updateAnnotationsDocUri(DBUtil db,String dkey,String latestkey) throws Exception{
		//res = db.execQuery("select 'getdocs:///DocMapCSDOCS.dPortal/" + lastestDkey + "'   from csviewer_annots where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "' and type = 'barcode'");
		 db.executeUpdate( "update csviewer_annots  set CSDOCID="+latestkey +",docuri='getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "'  where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "'");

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
	

//	public JSONObject getAttachmentTagnadCreator(int AttachementId) throws Exception{
//		getAttachmentTagnadCreator(AttachementId+"");
//	}
	public JSONObject getAttachmentTagnadCreator(String AttachementId) throws Exception{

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
				rc = db.execQuery("select transfer_hijri_date ,reference_number from cts_folder_transfer_inbox where transfer_id="+transferId);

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
			
			

//			public JSONObject getTempFileIfeExist(int attachmentId,int docId,String sUserCode) throws Exception {
//				return getTempFileIfeExist(attachmentId+"", docId+"", sUserCode);
//			}
			public JSONObject getTempFileIfeExist(String attachmentId,String docId,String sUserCode) throws Exception {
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

				if(attachmentId == null || "".equals(attachmentId) || "0".equals(attachmentId))
					attachmentId = "-2";
				
				try {
					db = new DBUtil("CTS");
					if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
						rc = db.execQuery(" select * from CTS_ATTACHMENT_TEMP where ATTACHMENT_ID = " + attachmentId + " and CSDOC_ID = " + docId + 
										  " and DATEDIFF(day, CONVERT(DATETIME,SUBSTRING(CREATION_DATE, 1, 10),103), GETDATE()) < 60 order by dkey desc");
					}
					else {
						rc = db.execQuery("select * from CTS_ATTACHMENT_TEMP where ATTACHMENT_ID = "+attachmentId+" and CSDOC_ID="+docId
										+ " and trunc(sysdate - to_date( substr ( CREATION_DATE, 1, instr ( CREATION_DATE, ' ' ) - 1 ),'dd/MM/yyyy')) < 60 order by dkey desc");
					}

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

//			 public JSONObject saveTempFile(int attachmentId,int csdocId,String sUserCode) throws Exception{
//				 return saveTempFile(attachmentId+"",csdocId+"",sUserCode);
//			 }
			 public JSONObject saveTempFile(String attachmentId,String csdocId,String sUserCode) throws Exception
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
//						    csdocId=Integer.parseInt(newId);
						    csdocId= newId;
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
			 
			 
			 public JSONObject createFileintempCache(String attachmentId,String csdocId,String sUserCode) throws Exception{JSONObject obj=new JSONObject();
				//	  ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+csdocId+"");
			  ESDocRevision docApi=new ESDocRevision("getdocs:///DocMapCSDOCS.dPortal/"+csdocId+"");
			  File fffile=docApi.getFile();
	          
			  String mainExtension = FilenameUtils.getExtension(fffile.getName());
			  String encryption=	docApi.getEncryption();
			  
	          //  String originalPdfFileName = fffile.getAbsolutePath();
	            
	            String sharedUrlurl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
		      	sharedUrlurl=sharedUrlurl+"docs/CTS/CTSATTACHMENTS_TEMP/";
	            
		      	String newId=csdocId+"";
		      	
		        if(!"pdf".equals(mainExtension.toLowerCase()))
		        {
		        	String tableName="CTS_ATTACHMENT";
		        	String dbName = "CTS";
		        	if("-2".equals(attachmentId))
		        	{
		        		dbName = docApi.getRecord().getDBName();
		        		tableName = docApi.getRecord().getDBTable();
		        		attachmentId = docApi.getRecord().getRecordKey();
		        	}
		        	
		        	TmpFile tmp = getAttachment(docApi);
		            ESDocRecord  docRec  = new ESDocRecord(dbName,tableName,String.valueOf(attachmentId));
		    		ESDoc[] docs = ESDoc.fromRecord(docRec);
		    		
//		    		ESDoc lastDoc = null;
//		    		for(ESDoc esdoc : docs){
//		    			lastDoc = esdoc;
//		    		}
		    		ESDocAPI docAPI = new ESDocAPI("dPortal", /*lastDoc*/docApi.getId());
		    		ESDocParams docParams = new ESDocParams(tmp.getFileObject());
		    		
		        	java.util.Hashtable<String, String> metadata = new java.util.Hashtable<String, String>();
					metadata.put("NB_PAGES", SqlTool.selectOneString("dPortal", "select NB_PAGES from CSDOCS where dkey = " + docApi.getId()));
		    		String basename = FilenameUtils.getBaseName(/*lastDoc*/docApi.getDocName());
		    		String extension = FilenameUtils.getExtension(tmp.getFileObject().getName());
		    		docParams.setDocName(basename+"."+extension);
//		    		docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
		    		docParams.setUser(sUserCode);
//		    		docParams.setDescription("AnnotationPDF");
		    		docParams.setDescription(docApi.getDescription());
		    		docParams.setMetadata(metadata);
		    		try {
		    			docAPI.lock();
		        		docAPI.addRevision(docParams);
		        	//	docAPI.getLatestRevision().changeDocPath(docAPI.getLatestRevision().getDocURI().toString());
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
					
					String filepathh = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
					String newConvertedPDF=null;
					String fileCompletePath=filepathh + "tmp/" + fffile.getName();
				
					if(encryption==null){
						
						fileCompletePath=fffile.getAbsolutePath();
					}
					String isStcSigned = SqlTool.selectOneString("CTS","select IS_STC_SIGNED from TAKAMOL_CTS..CTS_ATTACHMENT where dkey="+attachmentId+" and IS_STC_SIGNED is not null AND IS_STC_SIGNED='true'");
					
					
					if(isStcSigned!=null && !isStcSigned.isEmpty()) {
					 newConvertedPDF = convertPdfToJpgPdfAndGet(filepathh, fffile.getName(),fffile.getAbsolutePath(),encryption, 300, 20);
					}
					/*
					 * else if(IsPdfSigned(fileCompletePath)){ newConvertedPDF =
					 * convertPdfToJpgPdfAndGet(filepathh,
					 * fffile.getName(),fffile.getAbsolutePath(),encryption, 300, 20);
					 * 
					 * }
					 */
				
					
					if (newConvertedPDF != null) {
						String convertedFilename=filepathh+"temp/"+newConvertedPDF;
						File convertedFile=new File(convertedFilename);
						 FileUtils.copyFile(convertedFile, dest);
					}else{
					    FileUtils.copyFile(fffile, dest);
					}
					
					
				
				
//				    Document doc = new Document(newFilePath);
//				    com.aspose.pdf.optimization.OptimizationOptions opt = new com.aspose.pdf.optimization.OptimizationOptions();
//				    opt.setRemoveUnusedObjects(false);
//				    opt.setLinkDuplcateStreams(false);
//				    opt.setRemoveUnusedStreams(false);
//				    // Enable image compression
//				    // Set the quality of images in PDF file
//				    opt.getImageCompressionOptions().setCompressImages(true);
//				    opt.getImageCompressionOptions().setImageQuality(10);
//				    doc.optimizeResources(opt);
//				    
				/* // Set RemoveUsedObject option
				    OptimizationOptions optimizeOptions = new OptimizationOptions();
				    optimizeOptions.setRemoveUnusedObjects(true);
				    optimizeOptions.setSubsetFonts(true);
				    // Optimize PDF document using OptimizationOptions
				    pdfDocument.optimizeResources(optimizeOptions);*/
				    
				    
//				    doc.optimize();
				    
//				    doc.save(newFilePath);
				    
				} catch (IOException e) {
				    e.printStackTrace();
				}
	            	
	        	
	        	
				obj.put("newId", newId);
				obj.put("newwfilename", newwfilename);
		      	
		      	
		      	
		 
				
	            return obj;
	         
			 }
			 
				
				
				public static boolean IsPdfSigned(String filePath) {
					com.aspose.pdf.facades.PdfFileSignature pdfSign = null;
					try {
						pdfSign = new com.aspose.pdf.facades.PdfFileSignature();
						pdfSign.bindPdf(filePath);
						boolean hasSignature = pdfSign.containsSignature();
						return hasSignature;
					} catch (Exception e) {
						e.printStackTrace();
						return false;
					} finally {
						if (pdfSign != null) {
							try {
								pdfSign.close();
							} catch (Exception e) { // Ignore close exceptions
							}
						}
					}
				}
				
			/*	
				public static boolean IsPdfSigned(String filePath) {
					 File file = new File(filePath);
				        try (FileInputStream fis = new FileInputStream(file);
				             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

				            byte[] buffer = new byte[8192]; // 8KB buffer
				            int bytesRead;
				            while ((bytesRead = fis.read(buffer)) != -1) {
				                baos.write(buffer, 0, bytesRead);
				            }

				            String content = new String(baos.toByteArray(), StandardCharsets.ISO_8859_1);
				           
				            return content.contains("/Sig") || content.contains("/SigFlags");

				        } catch (Exception e) {
				            e.printStackTrace();
				            return false;
				        }
				} 
						
				 
			 */
			 
			 
			 
		
			 
			 public static String convertPdfToJpgPdfAndGet(String filePath, String fileName, String completeFilePath,
				        String encryption, int imageDPI, int expiryInMinutes) {
				String newFileName = null;

				try {
				// Determine source path
				String sourceDir = (encryption == null) ? completeFilePath : filePath + "tmp/" + fileName;
				String destinationDir = filePath + "temp/";
				Files.createDirectories(Paths.get(destinationDir));

				String fileNameWithoutExtension = getFileNameWithoutExtension(fileName);
				newFileName = fileNameWithoutExtension + ".pdf";

				try (PDDocument document = Loader.loadPDF(new File(sourceDir))) {
				// Configure renderer to handle problematic PDFs
				PDFRenderer pdfRenderer = new PDFRenderer(document);
				pdfRenderer.setSubsamplingAllowed(true); // Enable subsampling for faster rendering
				int pageCount = document.getNumberOfPages();

				System.out.println("Converting PDF with " + pageCount + " pages at " + imageDPI + " DPI");

				// Use parallel processing for PDFs with more than 5 pages
				if (pageCount > 5) {
				System.out.println("Using PARALLEL processing");
				return convertPdfToJpgPdfParallel(pdfRenderer, pageCount, destinationDir, newFileName, imageDPI, new File(sourceDir));
				} else {
				System.out.println("Using SEQUENTIAL processing");
				return convertPdfToJpgPdfSequential(pdfRenderer, pageCount, destinationDir, newFileName, imageDPI);
				}
				}

				} catch (Exception e) {
				e.printStackTrace();
				return null;
				}
				}

				private static String convertPdfToJpgPdfSequential(PDFRenderer pdfRenderer, int pageCount,
				        String destinationDir, String newFileName, int imageDPI) throws Exception {
				try (PDDocument outputDocument = new PDDocument()) {
				for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
				// Render page as image in memory
				BufferedImage image = null;
				try {
				image = pdfRenderer.renderImageWithDPI(pageIndex, imageDPI);
				} catch (Exception e) {
				// Retry with lower DPI only on failure
				try {
				System.err.println("Retrying page " + pageIndex + " with lower DPI");
				image = pdfRenderer.renderImageWithDPI(pageIndex, 150);
				} catch (Exception e2) {
				System.err.println("Page " + pageIndex + " failed, creating blank page: " + e2.getMessage());
				// Create a blank white page as fallback
				image = new BufferedImage(
				    (int)(PDRectangle.A4.getWidth() * imageDPI / 72),
				    (int)(PDRectangle.A4.getHeight() * imageDPI / 72),
				    BufferedImage.TYPE_INT_RGB
				);
				Graphics2D g = image.createGraphics();
				g.setColor(Color.WHITE);
				g.fillRect(0, 0, image.getWidth(), image.getHeight());
				g.dispose();
				}
				}

				// Create PDF page (A4)
				PDPage newPage = new PDPage(PDRectangle.A4);
				outputDocument.addPage(newPage);

				// Convert image -> PDImageXObject using JPEG compression (much faster than lossless)
				PDImageXObject pdImage = JPEGFactory.createFromImage(outputDocument, image, 0.9f);

				// Draw image scaled to fit A4
				try (PDPageContentStream contents = new PDPageContentStream(outputDocument, newPage)) {
				float pageWidth = PDRectangle.A4.getWidth();
				float pageHeight = PDRectangle.A4.getHeight();

				float imgWidth = image.getWidth();
				float imgHeight = image.getHeight();

				// Scale to fit while keeping aspect ratio
				float scale = Math.min(pageWidth / imgWidth, pageHeight / imgHeight);
				float drawWidth = imgWidth * scale;
				float drawHeight = imgHeight * scale;

				float x = (pageWidth - drawWidth) / 2;
				float y = (pageHeight - drawHeight) / 2;

				contents.drawImage(pdImage, x, y, drawWidth, drawHeight);
				}
				}

				outputDocument.save(destinationDir + newFileName);
				}
				return newFileName;
				}

				private static String convertPdfToJpgPdfParallel(PDFRenderer pdfRenderer, int pageCount,
				        String destinationDir, String newFileName, int imageDPI, File sourceFile) throws Exception {
				// Determine optimal thread count
				int numThreads = Math.min(Runtime.getRuntime().availableProcessors(), Math.min(pageCount, 8));
				ExecutorService executor = Executors.newFixedThreadPool(numThreads);

				// Store rendered images with their page indices
				Map<Integer, BufferedImage> renderedImages = new ConcurrentHashMap<>(pageCount);
				List<Future<Void>> futures = new ArrayList<>(pageCount);

				long startTime = System.currentTimeMillis();

				try {
				// Render all pages in parallel - each thread gets its own PDDocument instance to avoid recursion issues
				for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
				final int currentPage = pageIndex;
				Future<Void> future = executor.submit(() -> {
				try {
				// Load document independently for this thread to avoid recursion issues
				try (PDDocument doc = Loader.loadPDF(sourceFile)) {
				PDFRenderer renderer = new PDFRenderer(doc);
				renderer.setSubsamplingAllowed(true);
				BufferedImage image = renderer.renderImageWithDPI(currentPage, imageDPI);
				renderedImages.put(currentPage, image);
				}
				} catch (Exception e) {
				// Only retry on failure with lower DPI
				try {
				try (PDDocument doc = Loader.loadPDF(sourceFile)) {
				PDFRenderer renderer = new PDFRenderer(doc);
				renderer.setSubsamplingAllowed(true);
				System.err.println("Retrying page " + currentPage + " with lower DPI");
				BufferedImage image = renderer.renderImageWithDPI(currentPage, 150);
				renderedImages.put(currentPage, image);
				}
				} catch (Exception e2) {
				System.err.println("Page " + currentPage + " failed, will create blank: " + e2.getMessage());
				}
				}
				return null;
				});
				futures.add(future);
				}

				// Wait for all rendering tasks to complete
				for (Future<Void> future : futures) {
				try {
				future.get();
				} catch (Exception e) {
				// Continue processing
				}
				}

				long renderTime = System.currentTimeMillis();
				System.out.println("Parallel rendering completed in " + (renderTime - startTime) + "ms");

				// Pre-create all PDF pages and compress images in parallel
				Map<Integer, PDImageXObject> compressedImages = new ConcurrentHashMap<>(pageCount);
				PDDocument outputDocument = new PDDocument();

				try {
				// Pre-compress all images in parallel for faster PDF assembly
				List<Future<Void>> compressionFutures = new ArrayList<>(pageCount);
				for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
				final int currentPage = pageIndex;
				Future<Void> future = executor.submit(() -> {
				try {
				BufferedImage image = renderedImages.get(currentPage);

				if (image == null) {
				// Create a blank white page for failed renders
				image = new BufferedImage(
				    (int)(PDRectangle.A4.getWidth() * imageDPI / 72),
				    (int)(PDRectangle.A4.getHeight() * imageDPI / 72),
				    BufferedImage.TYPE_INT_RGB
				);
				Graphics2D g = image.createGraphics();
				g.setColor(Color.WHITE);
				g.fillRect(0, 0, image.getWidth(), image.getHeight());
				g.dispose();
				}

				// Compress image to JPEG in parallel
				PDImageXObject pdImage = JPEGFactory.createFromImage(outputDocument, image, 0.85f);
				compressedImages.put(currentPage, pdImage);
				} catch (Exception e) {
				System.err.println("Error compressing page " + currentPage + ": " + e.getMessage());
				}
				return null;
				});
				compressionFutures.add(future);
				}

				// Wait for all compression to complete
				for (Future<Void> future : compressionFutures) {
				try {
				future.get();
				} catch (Exception e) {
				// Continue processing
				}
				}

				long compressionTime = System.currentTimeMillis();
				System.out.println("Image compression completed in " + (compressionTime - renderTime) + "ms");

				// Assemble PDF pages sequentially (must be sequential to maintain page order)
				for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
				PDImageXObject pdImage = compressedImages.get(pageIndex);
				if (pdImage == null) continue;

				BufferedImage image = renderedImages.get(pageIndex);
				if (image == null) {
				image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
				}

				// Create PDF page (A4)
				PDPage newPage = new PDPage(PDRectangle.A4);
				outputDocument.addPage(newPage);

				// Draw image scaled to fit A4
				try (PDPageContentStream contents = new PDPageContentStream(outputDocument, newPage)) {
				float pageWidth = PDRectangle.A4.getWidth();
				float pageHeight = PDRectangle.A4.getHeight();

				float imgWidth = image.getWidth();
				float imgHeight = image.getHeight();

				// Scale to fit while keeping aspect ratio
				float scale = Math.min(pageWidth / imgWidth, pageHeight / imgHeight);
				float drawWidth = imgWidth * scale;
				float drawHeight = imgHeight * scale;

				float x = (pageWidth - drawWidth) / 2;
				float y = (pageHeight - drawHeight) / 2;

				contents.drawImage(pdImage, x, y, drawWidth, drawHeight);
				}
				}

				long pdfBuildTime = System.currentTimeMillis();
				System.out.println("PDF assembly completed in " + (pdfBuildTime - compressionTime) + "ms");

				outputDocument.save(destinationDir + newFileName);

				long totalTime = System.currentTimeMillis();
				System.out.println("Total conversion time: " + (totalTime - startTime) + "ms for " + pageCount + " pages");

				return newFileName;

				} finally {
				try {
				outputDocument.close();
				} catch (Exception e) {
				// Ignore close errors
				}
				}

				} finally {
				executor.shutdown();
				try {
				if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
				executor.shutdownNow();
				}
				} catch (InterruptedException e) {
				executor.shutdownNow();
				Thread.currentThread().interrupt();
				}
				}
				}
			 private static String getFileNameWithoutExtension(String fileName) {
					int dotIndex = fileName.lastIndexOf('.');
					return (dotIndex == -1) ? fileName : fileName.substring(0, dotIndex);
				}
			 
			 public JSONObject getMaxmimDimentionsofAttachment(String fileName) throws JSONException{
				 
				 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
				 String sharedUrlurl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
				 sharedUrlurl=sharedUrlurl+"docs/CTS/CTSATTACHMENTS_TEMP/";
				 JSONObject obj=new JSONObject();
				 
				 double Pageheight=500.0;
					double Pagewidth=500.0;
			       PdfFileInfo info = new PdfFileInfo(sharedUrlurl+fileName);
try {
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
			       
			       info.clearInfo();
			       info.close();

	
} catch (Exception e) {
	e.printStackTrace();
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


				public String burnPreviousSignatures(String userCode, int attachmentId, int dkey,DBUtil db) throws Exception
				{
					Signature tmpSign = null;
					String latestDkey = "";
					List<Signature> signList=getSignatureStamps(attachmentId,db);
					try
					{
						for(int i=0;i<signList.size();i++)
						{
							tmpSign = new Signature();
							tmpSign = signList.get(i);

							ESDocAPI esDoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey);
							
							String annotations = tmpSign.getImageName();
							BufferedImage image = null;
							byte[] imageByte;

							BASE64Decoder decoder = new BASE64Decoder();
							String[] annArray=annotations.split(",");
                           if(annArray.length>1)
							imageByte =decoder.decodeBuffer(annotations.split(",")[1]);
                           else{
                        	   imageByte=decoder.decodeBuffer(annotations);
                           }
                           ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
							image = ImageIO.read(bis);
							bis.close();
							// write the image to a file
							TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
							ImageIO.write(image, "png", tmpfile.getFileObject());
							latestDkey = addSignatureImageToPDF(esDoc.getFile(), tmpfile.getFileObject(), dkey + "", tmpSign,
									userCode);
						}
					} catch (Exception e)
					{
						e.printStackTrace();
					}
					return latestDkey;
				}

public List<Signature> getSignatureStamps(int cts_attachemntId,DBUtil db) throws SQLException, Exception
{
	
	String sql 			= "";
	ResultSet rs 		= null;
	List<Signature>      signList	 = new ArrayList<Signature>();
	String type 		= null;
	Map annotMap 		= new HashMap();
	
	double tmpWidth;
	double tmpHeight;
	double tmpX;
	double tmpY;
	double tmpPageWidth;
	double tmpPageHeight;
	try
	{
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		sql 			="select * from "+portalSchema+".csviewer_annots where ATTACHMENT_ID ="+ cts_attachemntId + " and type='SignatureStamp' order by page desc";
		rs 				= db.execQuery(sql);
		while (rs != null && rs.next())
		{
			annotMap 		= new HashMap();
			tmpWidth 		= rs.getDouble("Width");
			tmpHeight 		= rs.getDouble("Height");
			tmpX 			= rs.getDouble("POSX");
			tmpY 			= rs.getDouble("POSY");
			tmpPageWidth 	= rs.getDouble("PAGE_WIDTH");
			tmpPageHeight 	= rs.getDouble("PAGE_HEIGHT");

				Signature tmpSign=new Signature();
				
				float height=(float)tmpHeight; 
				float width=(float)tmpWidth;
				String parentHeight= rs.getString("Page_HEIGHT");
				String parentWidth= rs.getString("Page_WIDTH");
				float x=(float)tmpX;
				float y=(float)tmpY;
				
				int page=Integer.parseInt(rs.getString("Page"));
				
				tmpSign.setHeight(height);
				tmpSign.setWidth(width);
				tmpSign.setParentHeight(parentHeight);
				tmpSign.setParentWidth(parentWidth);
				tmpSign.setX(x);
				tmpSign.setY(y);
				tmpSign.setPage(page);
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
				tmpSign.setImageName(imageBytes);
				signList.add(tmpSign);
			
		}
	} 
	catch (SQLException e)
	{
		e.printStackTrace();
	} 
	finally
	{
		DBUtil.closeRS(rs);
	}
return signList;	
}


public boolean getCheckSignaturePassword(String sUserCode ,String signId, String pin) throws SQLException, Exception {

	boolean result = false;
	DBUtil db = null;
	ResultSet rc = null;
	
	CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	String schemaCTS = ctscService.getParam("CTSSCHEMANAME").getValue();
	
	StringBuilder query = new StringBuilder();
	query.append("  SELECT * FROM "+this.SIGNCERTIFICATE_TABLE_NAME+" WHERE DKEY = ?");
	query.append(" AND PIN = ?  AND USERCODE = ? ");
	PreparedStatement preparedStatement = null;
	try {
		db = new DBUtil("dPortal");
		preparedStatement = db.getConnection().prepareStatement(query.toString());
		preparedStatement.setString(1, signId);
		preparedStatement.setString(2, pin);
		preparedStatement.setString(3, sUserCode);
		rc = preparedStatement.executeQuery();
	
		
		if(rc != null && rc.next())
			result = true;
	
	} finally {
		DBUtil.close(db);
		DBUtil.closeRS(rc);
		DBUtil.closePrepareStatement(preparedStatement);
	}

	return result;

}

public void updateAllAnnotationsAfterReply(String dkey,String latestkey,String attachmentId,DBUtil db) {
		 try {
				CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
				String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			db.executeUpdate( "update "+portalSchema+".csviewer_annots  set CSDOCID="+latestkey +",docuri='getdocs:///DocMapCSDOCS.dPortal/" + latestkey + "' , ATTACHMENT_ID="+attachmentId+" where docuri = 'getdocs:///DocMapCSDOCS.dPortal/" + dkey + "'");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
}

public void updateAttachmentApprovalStatus(String attachmentId,DBUtil db) {
		try {
			
			db.executeUpdate( "update CTS_ATTACHMENT  set APPROVAL_STATUS='true' where dkey=" + attachmentId );
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
}

public void addPeriviousSignatureLogs(String latestdocId,String latestattachmentId,String oldAttachmentId,DBUtil db) {

	ResultSet rc = null;
	CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	String schemaCTS = ctscService.getParam("CTSSCHEMANAME").getValue();
	StringBuilder query = new StringBuilder();
	query.append("  SELECT * FROM CTS_ATTACHMENTS_SIGNATURE_LOGS WHERE ATTACHMENT_ID = "+oldAttachmentId);
	try {
		rc = db.execQuery(query.toString());
		while (rc != null && rc.next())
		{
			
		//	String CSDOCS_ID=rc.getString("CSDOCS_ID");
			String USERCODE=rc.getString("USERCODE");
			String SIGN_TYPE=rc.getString("SIGN_TYPE");
			String CREATION_DATE=rc.getString("CREATION_DATE");
			String DELEGATED_BY=rc.getString("DELEGATED_BY");
			String PAGE=rc.getString("PAGE");
			savePreviousAttachmentsSignatureLogs(latestattachmentId, latestdocId, USERCODE, SIGN_TYPE, CREATION_DATE, DELEGATED_BY,db,PAGE);
		}
	
	} catch (Exception e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	} finally {
		
		DBUtil.closeRS(rc);
	}

}



public void savePreviousAttachmentsSignatureLogs(String ATTACHMENT_ID,String CSDOCS_ID,String userCode,String signType,String formattedDate,String delegatedByUserCode,DBUtil dbUtil,String page) throws Exception
{

	Hashtable <String,Object>allparams = new Hashtable<String,Object>();

		try 
	{
		allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "ATTACHMENT_ID", ATTACHMENT_ID);
		allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "CSDOCS_ID", CSDOCS_ID);
		allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "USERCODE", userCode);
		allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "SIGN_TYPE", signType);
		allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "CREATION_DATE", formattedDate);
		allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "PAGE", page);
		if(delegatedByUserCode!=null && !delegatedByUserCode.isEmpty())
		allparams.put("CTS_ATTACHMENTS_SIGNATURE_LOGS" + "." + "DELEGATED_BY", delegatedByUserCode);
		dbUtil.updateRecord(new HashtableParams(), allparams, "CTS_ATTACHMENTS_SIGNATURE_LOGS");
	}
	catch (Exception e )
	{
		e.printStackTrace();
	}
}

public static void deleteAllannotationsandSignatures(String attachmentId){
	DBUtil db = null;
	ResultSet res = null;
	try{

		db = new DBUtil("CTS");
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		
		 db.executeUpdate("Delete "+portalSchema+".CSVIEWER_ANNOTS where ATTACHMENT_ID="+attachmentId );
		 db.executeUpdate("Delete CTS_ATTACHMENTS_SIGNATURE_LOGS where ATTACHMENT_ID="+attachmentId );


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

public static void callAuditTrail(String itemId, String mode, String nodeId, ESDocAPI docApi) throws Exception {
	String hdsId = "-2";
	if(itemId.indexOf("DocMapCSDOCS.dPortal/") < 0)
		itemId = "getdocs:///DocMapCSDOCS.dPortal/" + itemId;
    String allowAudit = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "AllowViewerAuditTrail", "");
    
    if("true".equals(allowAudit))
    {
   	 	if(nodeId != null && !"".equals(nodeId)) {
   			hdsId = SqlTool.selectOneString("DMS", "select DKEY from HDSDATALST where OBJ_DBNAME = 'DMS' "
   				 + " and OBJ_DKEY = "+ docApi.getLatestRevision().getRecord().getMainRecordKey() + " and NODE_ID = '"+nodeId +"'");
   			AuditTrailDbObject.saveViewerActionsTrail(mode,nodeId, AuditTrailDbObject.getProfileUri(hdsId,null),itemId,null);
   	 	}
   	 	else {
   	 		AuditTrailDbObject.saveViewerActionsTrail(mode,hdsId, hdsId,itemId,null);
   	 	}
    }
}


public static org.codehaus.jettison.json.JSONObject getStcSignPosition(JSONObject json) throws Exception
{ 
	
	List<Signature> stampList  = new ArrayList<Signature>();
	org.codehaus.jettison.json.JSONObject respObj=new org.codehaus.jettison.json.JSONObject();
	String imageBytess="";
	try 
	{
//		
		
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
						
								if(type.equalsIgnoreCase("111") )
								{
									String imageByte = annotation.getString("ImageByte");
									imageBytess=imageByte.split(",")[1];
									Signature signature = objectMapper.readValue(annotation.toString(), Signature.class);
								
									stampList.add(signature);
								}
								

						}
					}
				
			}
		}

		String dkey = dataObj.getCsdocId();
	

		if(stampList.size()>0)
		{
			
			Signature tmpSign = null;
			tmpSign = new Signature();
			tmpSign = stampList.get(0);
			ESDocAPI esDoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey);
		
			//String annotations = tmpSign.getImageName();
		
			//String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
		//	File barcodeImgFile=new File(url+"apps/ects/pdfjs/web/AnnotationImages/stc-sign-stamp.png");
			
			
			Signature signature=tmpSign;
			File pdfFile=esDoc.getFile();
			
			
			VFile pdfFile1 = new VFile(pdfFile.getAbsoluteFile());
			PdfReader reader = null;
			InputStream in = null;
			try {
				
				try {
					in = pdfFile1.getInputStream();
					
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
			

				
			//	Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());
				System.out.println("Total Pagessssssssssssssssssssss: "+n);
				System.out.println("signature.getPage(): "+signature.getPage());

				int i = signature.getPage();
				
				float x = 0f, y = 0f;
				

				

				com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
				// Converting: Width, height , X,Y based on the PDF page size, while they're received based on the viewer page size.

				
				float pdfHeight = pageSize.getHeight();
				float pdfWidth = pageSize.getWidth();
				float viewerPageHeight = Float.valueOf(signature.getParentHeight());
				float viewerPageWidth = Float.valueOf(signature.getParentWidth());

				float pdfSignatureHeight = signature.getHeight() * pdfHeight / viewerPageHeight;
				float pdfSignatureWidth = signature.getWidth() * pdfWidth / viewerPageWidth;

				
				float viewerSignatureY = Float.valueOf(signature.getY());
				float pdfSignatureY = (viewerSignatureY + signature.getHeight()) * pdfHeight / viewerPageHeight;

				float viewerSignatureX = Float.valueOf(signature.getX());
				float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
				x = pdfSignatureX;
				if(x<0)
					x=1;
				// Since the Y ordinate coming from IPAD starts at the upper left position, while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
				// Since coordinate system of the viewer starts from the top left, while iTextPDF coordinate system starts from the lower left.
				y = pdfHeight - pdfSignatureY;
				//img.setAbsolutePosition(x, y);
				if(y<0)
					y=1;
				System.out.println("\n\n\n Addign STC SIGN: "+i);
				System.out.println("\n pdfSignatureHeight: "+pdfSignatureHeight);
				System.out.println("\n pdfSignatureWidth: "+pdfSignatureWidth);
				System.out.println("\n viewerSignatureY: "+viewerSignatureY);
				System.out.println("\n pdfSignatureY: "+pdfSignatureY);
				System.out.println("\n viewerSignatureX: "+viewerSignatureX);
				System.out.println("\n pdfSignatureX: "+pdfSignatureX);
				System.out.println("\n y: "+y);
				System.out.println("\n pdfHeight: "+pdfHeight+"\n\n\n\n\n ");
				
				
				respObj.put("pdfSignatureHeight", pdfSignatureHeight+"");
				respObj.put("pdfSignatureWidth", pdfSignatureWidth+"");
				respObj.put("pdfSignatureY", y+"");
				respObj.put("pdfSignatureX", x+"");
				respObj.put("page", signature.getPage()+"");
				respObj.put("imageBytess", imageBytess);
				
				
				
			} finally {
				if (reader != null) {
					reader.close();
				}
				
				
			}
		
		
		}




	}
	catch(Exception e)
	{
		e.printStackTrace();
	}
	

	return respObj;
}





}
