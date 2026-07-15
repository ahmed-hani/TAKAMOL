package es.cls.core.webservice;

import java.io.IOException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.token.es.ESToken;
import es.cls.core.webservice.DocumentDetails.Transfer;
import es.cls.services.CTSCService;
import es.rest.CheckUserConnect;
import es.ws.WSESCommon;

public class GetBranchDocumentDetailsPortal extends WSESCommon
{
	
	public GetBranchDocumentDetailsPortal(){
		super();
	}
	
	@SuppressWarnings("deprecation")
	public String getBranchDocumentDetails(String userName, String password,String referenceNumber, String year, String type,String phoneNumber,String external_ref  ,String source) throws IOException
	{
		DBUtil dbDocument = null;
		ResultSet resultsetDocument = null;
		DocumentDetails documentDetails = new DocumentDetails();
		Gson gson = new GsonBuilder().serializeNulls().create();

		try {
			CheckUserConnect.Authenticate(userName, password);
			ESToken token = new ESToken(userName, -1, 20, true, null);
			token.toString();
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println(e.getLocalizedMessage());
			System.out.println(e.getMessage());
			documentDetails.setScucess(false);
			documentDetails.setMessage("Invalid account");
			String json = gson.toJson(documentDetails);
	 		return json;
		}
			try {
			CTSCService ctscService = null;
			String fullRefNumber = year + "/" + referenceNumber;
			String typeStr = type.equals("1") ? "Incoming" : type.equals("2") ? "Internal" : "Outgoing";
			
			List<DocumentDetails.Document> documents = new ArrayList<DocumentDetails.Document>();			
			documentDetails.setScucess(true);
			documentDetails.setMessage("");
			int branch = getbranchUser(userName);
			
			if(branch == 0){
;				throw  new Exception() ;
			}
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			dbDocument = new DBUtil("CTS");
			resultsetDocument = dbDocument.execQuery("select unique(F.Folder_Id),f.REFERENCE_NUMBER,f.TYPE_NAME_AR,f.LABEL,f.NOTE,f.CREATION_DATE,f.creation_Date_Hijri,f.privacy"
					+ "  ,f.priority,f.attachment_Description,f.creation_Date_Hijri,f.NATIONAL_ID,f.PHONE_NUMBER,f.EXTERNAL_REFERENCE,f.EXTERNAL_REF_DATE,f.EXTERNAL_REF_DATE_HIJRI  "
					+ " from  CTS_FOLDER_TRANSFER f where   (TRANSFER_FROM_BRANCH_ID = "+branch+" or TRANSFER_TO_BRANCH_ID =" +branch+")"  + 
					"  and  ((f.EXTERNAL_REFERENCE = '"+external_ref+"' and ( f.Phone_Number ='"+phoneNumber+"' or f.SOURCE ='"+source+"'  ) )  or (  f.Reference_Number ='"+fullRefNumber+"' or f.Reference_Number ='"+referenceNumber+"'   )  and f.type = '"+typeStr+"' ) and HIJRI_YEAR ="+year);
		        while (resultsetDocument.next()) 
		        {		        
		        	es.cls.core.webservice.DocumentDetails.Document document  =   documentDetails.new Document(); 
		        	document.setFolder_Id(resultsetDocument.getString("FOLDER_ID"));
		        	document.setReference_Number(resultsetDocument.getString("REFERENCE_NUMBER"));
		        	document.setType(resultsetDocument.getString("TYPE_NAME_AR"));
		        	document.setSubject(resultsetDocument.getString("LABEL"));
		        	document.setNote(resultsetDocument.getString("NOTE"));
		        	document.setCreation_Date(resultsetDocument.getString("CREATION_DATE"));
		        	document.setCreation_Date_Hijri(resultsetDocument.getString("creation_Date_Hijri"));
		        	document.setPrivacy(resultsetDocument.getString("privacy"));
		        	document.setPriority(resultsetDocument.getString("priority"));
		        	document.setAttachment_Description(resultsetDocument.getString("attachment_Description"));
		        	document.setNational_Id(resultsetDocument.getString("NATIONAL_ID"));
		        	document.setPhone_Number(resultsetDocument.getString("PHONE_NUMBER"));
		        	document.seteXTERNAL_REFERENCE(resultsetDocument.getString("EXTERNAL_REFERENCE"));
		        	document.seteXTERNAL_REF_DATE(resultsetDocument.getString("EXTERNAL_REF_DATE"));
		        	document.seteXTERNAL_REF_DATE_HIJRI(resultsetDocument.getString("EXTERNAL_REF_DATE_HIJRI"));
                    
		       	    DBUtil dbTransfer = null;
		     		ResultSet resultsetTransfer = null;	
		         	List<Transfer> transfers =  new  ArrayList<DocumentDetails.Transfer>();
		         try{ 
		     		dbTransfer = new DBUtil("CTS");
		     		resultsetTransfer = dbTransfer.execQuery("select * from "+ctsSchema+".CTS_FOLDER_TRANSFER f where FOLDER_ID ='"+document.getFolder_Id()+"' and HIJRI_YEAR ="+year+"   and  (TRANSFER_FROM_BRANCH_ID = "+branch+" or TRANSFER_TO_BRANCH_ID =" +branch+")" ) ;
 			        while (resultsetTransfer.next()) 
			        {		        
			        
			        	es.cls.core.webservice.DocumentDetails.Transfer transfer  =   documentDetails.new Transfer(); 
			        	transfer.setTransfer_Id(resultsetTransfer.getString("TRANSFER_ID"));
			        	transfer.setTRANSFER_TYPE(resultsetTransfer.getString("TRANSFER_TYPE_TEXT"));
			        	transfer.setTRANSFER_FROM_DEPT(resultsetTransfer.getString("TRANSFER_FROM_DEPT_AR"));
			        	transfer.setTRANSFER_TO_DEPT(resultsetTransfer.getString("TRANSFER_TO_DEPT_AR"));
			        	transfer.setTRANSFER_SUBJECT(resultsetTransfer.getString("TRANSFER_SUBJECT"));
			        	transfer.setTRANSFER_STATUS(resultsetTransfer.getString("TRANSFER_STATUS"));
			        	transfer.setACCEPTED(resultsetTransfer.getString("ACCEPTED"));
			        	transfer.setPARENT_TRANSFER(resultsetTransfer.getString("PARENT_TRANSFER"));
			        	transfer.setTRANSFER_FROM(resultsetTransfer.getString("TRANSFER_FROM_AR"));
			        	transfer.setTRANSFER_TO(resultsetTransfer.getString("TRANSFER_TO_AR"));
			        	transfer.setTRANSFER_DATE(resultsetTransfer.getString("EXTERNAL_REF_DATE"));
			        	transfer.setTRANSFER_HIJRI_DATE(resultsetTransfer.getString("TRANSFER_HIJRI_DATE")); 
			        	transfer.setEXTERNAL_REFERENCE(resultsetTransfer.getString("T_EXTERNAL_REFERENCE"));
			        	transfers.add(transfer);
			         }
		         }catch (Exception e) { 
			        	e.printStackTrace();
 		 	        }
				finally {
					DBUtil.closeRS(resultsetTransfer);
		   			DBUtil.close(dbTransfer);				
		   			}
		        	document.setTransfers(transfers);
	 				documents.add(document);

		        }

		        documentDetails.setScucess(true);
		    	documentDetails.setMessage(""+documents.size());
		    	documentDetails.setDocuments(documents);
	        } catch (Exception e) { 
	        	e.printStackTrace();
 	        	System.out.println(e.getLocalizedMessage());
	        	System.out.println(e.getMessage());
	        	documentDetails.setScucess(false);
	        	documentDetails.setMessage(e.getMessage());
 	        }
		finally {
			DBUtil.closeRS( resultsetDocument);
   			DBUtil.close(dbDocument);				
   			}
    		String json = gson.toJson(documentDetails);
 		return json;	
	}
	
	  public int getbranchUser(String userName)
			    throws Exception
		{
		  DBUtil dbUtil = null;
			ResultSet rs = null;
			int branch =0 ;
			try {				
				dbUtil = new DBUtil();
				String strSQL = "SELECT  BRANCH_ID From CSUSER WHERE POSITION ='Searcher'  and  USERCODE = '"+userName+"'";
				rs = dbUtil.execQuery(strSQL);
				while (rs.next()) {
					branch = rs.getInt("BRANCH_ID");
				}


			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}

			return branch;
		}
}