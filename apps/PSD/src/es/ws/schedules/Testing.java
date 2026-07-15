package es.ws.schedules;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

import javax.xml.rpc.ServiceException;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.datacontract.schemas._2004._07.DocSystem_Bll.AttachmentInfo;
import org.datacontract.schemas._2004._07.DocSystem_Bll.DocWebNewReuest;
import org.datacontract.schemas._2004._07.DocSystem_Bll.DocWebResponse;
import org.tempuri.AmarahServiceLocator;
import org.tempuri.CreateNewDocWebLocator;
import org.tempuri.DocWebServiceLocator;
import org.tempuri.GetDocvMomraHistory;
import org.tempuri.GetDocvMomraHistoryResponse;
import org.tempuri.GetDocvMomraHistoryResponseGetDocvMomraHistoryResult;

import es.ws.Attachment;
import es.ws.ServiceResponse;
import es.ws.schedules.DocumentSubmitterBase.Document;
public class Testing {
	private static GetDocvMomraHistoryResponseGetDocvMomraHistoryResult getDocvMomraHistoryResult;
	public static void main(String[] args) {
		
			DocWebServiceLocator sl = new DocWebServiceLocator();
			try {
				 
 				getDocvMomraHistoryResult = sl.getDocWebServiceSoap().getDocvMomraHistory("41083038");
 				 getDocvMomraHistoryResult.get_any();
 				
 			} catch (RemoteException | ServiceException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
 	   // System.out.println(isNumeric("111"));
		// submitDocument();
//		AlriyadDocumentSubmitter submitter = new AlriyadDocumentSubmitter();
//		submitter.submitDocuments();
//		String filename = "C:/projects/MOMRA01/Print.pdf.jpg";
//
//		try{
//			encodeFileToBase64Binary(filename);
//
//		}catch(Exception  e){}
//		String  name = "2/3/1440";
//		String  nam = "";
//	      if(name  != null || !name.equalsIgnoreCase("")){
//	    	   String [] names =  name.split("/") ;
//	    	    String  f=names[2];
//	    	    String  s=names[1];
//	    	    if(s.length()<2)
//	    	    	 s=   ("0").concat(s);
//	    	    String  t=names[0];
//	    	    if(t.length()<2)
//	    	    	t=  ("0").concat(t);
// 		    	  nam=  nam.concat(t+"/") .concat(s+"/") .concat(f) ;
// 	      }
//	      System.out.print(nam);
		
	}
	
//	private static String encodeFileToBase64Binary(String fileName ) throws IOException {
//	    File file = new File(fileName);
//	    String ext = FilenameUtils.getExtension(file.getAbsolutePath()) ;
//	    ext=new String(".").concat(ext);
//	    System.out.println(ext);
//	    		// returns "exe"
// 	   // byte[] encoded = Base64.encodeBase64(FileUtils.readFileToByteArray(file));
//	  	//System.out.println(encoded);;
//	   //   String name =  new String(encoded, StandardCharsets.US_ASCII);
//	    
//  		return "";
//	}
	public static boolean isNumeric(String str) {
		  return str.matches("-?\\d+(\\.\\d+)?");  //match a number with optional '-' and decimal.
		}
 	public static void submitDocument() {
 		try {
// 			ServiceResponse sr = loc.getAmarahServiceSoap().incomingDocument("momra", "QAm65NVA",
//					doc.getDocInfo(), doc.getAttachments()); 
// 			
// 		 
// 			  String ex_ref=	sl.getDocWebServiceSoap().creatNewDoc(
 			  
 			List<AttachmentInfo> attachmentsList = new ArrayList<AttachmentInfo>();
 			AttachmentInfo[] attachmentsArray = null;
  		//	String filename = "C:/projects/MOMRA01/Print.pdf.jpg";
  			String filename = "C:/Users/user/Pictures/ahmed_1.jpg";

			File f =    new File(filename) ;

 			  if(f.exists()){
 				 AttachmentInfo a = new AttachmentInfo();
           	 
				 String ext = FilenameUtils.getExtension(f.getAbsolutePath()) ;
				    ext=new String(".").concat(ext);
					a.setFileExt(ext);
				byte[] fileBytes = Files.readAllBytes(f.toPath());
				a.setAtachmentByte(fileBytes);
				attachmentsList.add(a);
              }
 			  
 			attachmentsArray = new AttachmentInfo[attachmentsList.size()];
			attachmentsArray = attachmentsList.toArray(attachmentsArray);
 			CreateNewDocWebLocator sl = new CreateNewDocWebLocator();
 			DocWebNewReuest  doc  =  new   DocWebNewReuest();
 		 	 doc.setAttachmentsInfo(attachmentsArray);
// 		 	doc.setIn_FROM_DEPT(910000122);
//				doc.setIn_DEPT(910000122);
//				doc.setIn_DOCNAT(0);
// 		doc.setIn_REFTYPN("ضض");
// 			doc.setIn_SUBJECT("ssss");
// 			doc.setIn_ltrdat("14410615");
// 			doc.setIn_ltrno("1");
//				doc.setIn_LTRTYP(1);
				
				
				doc.setIn_DOCNAT(0);
  				doc.setIn_SUBJECT("ssss");
  				doc.setIn_NOTES("no");
  				doc.setIn_FROM_DEPT(910000122);
  				doc.setIn_DEPT(910000122);
  				doc.setIn_CARDNO("no");
  				doc.setIn_LTRTYP(1);
  				doc.setIn_REFTYPN("no");
  				doc.setIn_ltrno("410013078/1");
  				doc.setIn_ltrdat("14410615");
  				doc.setIn_olddoc(41029128);
  				

 		DocWebResponse sr =sl.getBasicHttpBinding_ICreateNewDocWeb().insertNewDocWeb(doc);
 	  //DocWebResponse sr =sl.getws
   
 			String err =sr.getStats();
 			String errq =sr.getV_doc() ;
 			System.out.println(err   +"   "+errq);
		 
 
 		} catch (ServiceException e) {
			e.printStackTrace();
 		} catch (RemoteException e) {
			e.printStackTrace();
 		} catch (Exception e) {
			e.printStackTrace();
 		}
	}
}
