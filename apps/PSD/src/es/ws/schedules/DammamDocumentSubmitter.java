package es.ws.schedules;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.rmi.RemoteException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.xml.rpc.ServiceException;

import org.apache.commons.io.FilenameUtils;
import org.tempuri.Attachment;
import org.tempuri.DocWebServiceLocator;

import es.cls.core.db.DBUtil;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRecord;

public class DammamDocumentSubmitter extends DocumentSubmitterBase {

	@Override
	public void submitDocument(Document document) {
		DammamDocument doc = null;
		try {
			doc = (DammamDocument) document;
			System.out.println("    DammamDocument  WEBSERVICE doc.getpReftyp  "+doc.getpReftyp() +"   doc.getpReftypn() "+doc.getpReftypn() +"  doc.getAttach() "+doc.getAttach().length );
 			DocWebServiceLocator sl = new DocWebServiceLocator();
			String ex_ref = sl.getDocWebServiceSoap().creatNewDoc(doc.getpDocdat(), doc.getpDocnat(), doc.getpSubject(),
					doc.getpNotes(), doc.getpCardno(), doc.getpLtrnat(), doc.getpRcvway(), doc.getpLtrtyp(),
					doc.getpReftyp(), doc.getpReftypn(), doc.getpMobno(), doc.getpLtrno(), doc.getpLtrdat(),
					doc.getpDeptno(), doc.getpRefDocBO(), doc.getAttach());
			if(isNumeric(ex_ref) == true){
			updateDocument(doc.getTransferID(), ex_ref, "");

			System.out.println(" DammamDocument  WEBSERVICE Document (" + doc.getTransferID()
					+ " )  has been submitted successfully    CODE " + ex_ref);
			}else{
				System.out.println(" Failed  DammamDocument  WEBSERVICE Document (" + doc.getTransferID()
				+ " )  has been submitted Failed    CODE " + ex_ref  );
			}
		} catch (ServiceException e) {
			e.printStackTrace();
			System.out.println(" DammamDocument Failed to submit document " + doc.getTransferID() + " '"
					+ doc.getpSubject() + "' due to the following error: " + e.getMessage());
		} catch (RemoteException e) {
			e.printStackTrace();
			System.out.println(" DammamDocument Failed to submit document " + doc.getTransferID() + " '"
					+ doc.getpSubject() + "' due to the following error: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println(" DammamDocument Failed to submit document " + doc.getTransferID() + " '"
					+ doc.getpSubject() + "' due to the following error: " + e.getMessage());
		}
	}

	@Override
	protected ArrayList<Document> getDocumentsToSubmit() {
		ArrayList<Document> docs = new ArrayList<Document>();
		DBUtil db = null;
		ResultSet rs = null;
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(getQuery());
			while (rs.next()) {
				DammamDocument doc = new DammamDocument();

				 //String correspondenceDate = rs.getString("Creation_Date");
				String correspondenceDateHijri = rs.getString("Creation_Date_Hijri");
				// correspondenceDate =getDate(correspondenceDate);
				correspondenceDateHijri = getDate(correspondenceDateHijri);
				BigDecimal privacy = rs.getBigDecimal("Privacy");
				privacy = new BigDecimal(3);

				String subject = rs.getString("Label");
				String note = rs.getString("NOTE");
				String National_Id = rs.getString("National_Id");
				String Attachment_Description = rs.getString("Attachment_Description");
				String Phone_Number = rs.getString("Phone_Number");
				String REFERENCE_NUMBER = rs.getString("Reference_Number");
				String EXTERNAL_REFERENCE = rs.getString("EXTERNAL_REFERENCE");
				BigDecimal targetDepartmentId = new BigDecimal(422040500);

				doc.setpDocdat(correspondenceDateHijri);
				doc.setpDocnat(privacy);
				doc.setpSubject(subject);
				doc.setpNotes(note);
				doc.setpCardno(National_Id);
				BigDecimal priority = new BigDecimal(rs.getString("PRIORITY"));
				doc.setpLtrnat(priority);
				BigDecimal recievingWay = new BigDecimal(8);
				doc.setpRcvway(recievingWay);
				BigDecimal pLtrtyp = new BigDecimal(1);
				doc.setpLtrtyp(pLtrtyp);
				doc.setpMobno(Phone_Number);
				doc.setpLtrno(REFERENCE_NUMBER);
				doc.setpLtrdat(correspondenceDateHijri);
				doc.setpDeptno(targetDepartmentId);
				try {
					String EXTERNAL_REFERENC = rs.getString("EXTERNAL_REFERENCE");
					String Target = rs.getString("Target");

					if (EXTERNAL_REFERENC != null && Target != null  && Target.equalsIgnoreCase("7730")) {
 						doc.setpRefDocBO(EXTERNAL_REFERENCE);
					}
				}catch(Exception e){
  					e.printStackTrace();
  				}
				String folderId = rs.getString("folder_id");
				String transferID = rs.getString("transfer_ID");
				doc.setFolderID(folderId);
				doc.setTransferID(transferID);
				doc.setAttach(getDocumentAttachments(folderId));
				int numAttachments = 0;
				if (doc.getAttach() != null) {
					numAttachments = doc.getAttach().length;

					BigDecimal noOfAttachments = new BigDecimal(numAttachments);
					doc.setpReftyp(noOfAttachments);
					if(Attachment_Description == null || Attachment_Description.trim().equalsIgnoreCase("")){
						doc.setpReftypn("file "+numAttachments);

					}
					if (numAttachments > 0) {
						docs.add(doc);
					}
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			System.out.println(
					"Failed to get docuents to submit to Dammam due to the following error: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println(
					"Failed to get docuents to submit to Dammam due to the following error: " + e.getMessage());
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		return docs;
	}

	protected String getQuery() {
		StringBuilder query = new StringBuilder(1000);
		query.append("SELECT  f.Label,f.Privacy,f.Priority,f.Phone_Number ,f.Target , f.dkey as folder_id, t.dkey as transfer_ID,\n");
		query.append(" f.Service_Type,f.Reference_Number,f.EXTERNAL_REFERENCE,f.Creation_Date,f.Creation_Date_Hijri \n");
		query.append(" ,Note,National_Id,Attachment_Description \n");
		query.append("FROM CSFOLDER f join     Cts_Transfer  t  on t.Folder_Id = f.dkey  and PARENT_TRANSFER is  not null  \n");
	    query.append( "WHERE  YEAR  >=1441 and t.EXTERNAL_REFERENCE is null AND TYPE = 'Outgoing'    AND  Privacy <= 2  AND trunc(to_date(creation_date,'dd/mm/yyyy')) "
	    		+ "  >=  trunc(to_date('22/03/2020','dd/mm/yyyy'))  AND Transfer_To_Dept ='7730'  and  Isexternal =1 AND REFERENCE_NUMBER IS NOT NULL");
		System.out.println("damam  query " + query.toString()); 
		return query.toString();
	}

	protected Attachment[] getDocumentAttachments(String folderId) {

		List<Attachment> attachmentsList = new ArrayList<Attachment>();
		Attachment[] attachmentsArray = null;
		try {
			ESDocAPI esdoc = null;
			ESDoc documentESDoc = null;
			List<es.cls.ctsc.objects.Attachment> listAttachment = new es.cls.ctsc.objects.Attachment()
					.getExistAttachementByFolderIdOnly(folderId);

			for (int i = 0; i < listAttachment.size(); i++) {
				ESDocRecord record = new ESDocRecord("CTS", "CTS_ATTACHMENT", listAttachment.get(i).getID());
				ESDoc[] docs = ESDoc.fromRecord(record);

				for (int j = 0; j < docs.length; j++) {
					documentESDoc = docs[j];

					esdoc = new ESDocAPI(
							"getdocs:///DocMapCSDOCS.dPortal/" + documentESDoc.getLatestRevision().getId());
					File f = esdoc.getFile();
					System.out.println("damam  query  getAbsolutePath " + f.getAbsolutePath());

					if (f.exists()) {
						Attachment a = new Attachment();
						String ext = FilenameUtils.getExtension(f.getAbsolutePath());
						ext = new String(".").concat(ext);
						a.setFileName(ext);
						byte[] fileBytes = Files.readAllBytes(f.toPath());
						a.setContent(fileBytes);
						attachmentsList.add(a);
					}
				}
			}
			attachmentsArray = new Attachment[attachmentsList.size()];
			attachmentsArray = attachmentsList.toArray(attachmentsArray);
		} catch (Exception e) {
			System.out.println("Failed to prcocess resultset data due to the following error: " + e.getMessage());
		}
		return attachmentsArray;
	}
	public static boolean isNumeric(String str) {
		  return str.matches("-?\\d+(\\.\\d+)?");  //match a number with optional '-' and decimal.
		}
	private String getDate(String correspondenceDate) {
		String nam = "";
		if (correspondenceDate != null || !correspondenceDate.equalsIgnoreCase("")) {
			String[] names = correspondenceDate.split("/");
			String f = names[2];
			String s = names[1];
			if (s.length() < 2)
				s = ("0").concat(s);
			String t = names[0];
			if (t.length() < 2)
				t = ("0").concat(t);
			correspondenceDate = nam.concat(f).concat(s).concat(t);
		}
		return correspondenceDate;

	}

	private class DammamDocument extends Document {

		private String pDocdat; // Hijri Date FormatMask YYYMMD Ex. 14410414
		private BigDecimal pDocnat = new BigDecimal(1); // Privacy >> Fixed
														// value
		private String pSubject; // Subject
		private String pNotes; // Notes
		private String pCardno; // ID Number
		private BigDecimal pLtrnat; // Priority
		private BigDecimal pRcvway; // TODO fixed value
		private BigDecimal pLtrtyp; // TODO fixed value
		private BigDecimal pReftyp; // number of attachments
		private String pReftypn; // attachments type
		private String pMobno; // Mobile number
		private String pLtrno; // MOMRA reference number
		private String pLtrdat; // Hijri date of MOMRA correspondence FormatMask
		private String pRefDocBO; // Hijri date of MOMRA correspondence FormatMask
								// YYYMMD Ex. 14410414
		private BigDecimal pDeptno; // target department number > fixed
		private org.tempuri.Attachment[] attach; // list of attachments
													// Attachment: {String
													// FileName (documentation
													// says this is the file
													// extension), ByteArray
													// content}

		public String getpDocdat() {
			return pDocdat;
		}

		public void setpDocdat(String pDocdat) {
			this.pDocdat = pDocdat;
		}

		public BigDecimal getpDocnat() {
			return pDocnat;
		}

		public void setpDocnat(BigDecimal pDocnat) {
			this.pDocnat = pDocnat;
		}

		public String getpSubject() {
			return pSubject;
		}

		public void setpSubject(String pSubject) {
			this.pSubject = pSubject;
		}

		public String getpNotes() {
			return pNotes;
		}

		public void setpNotes(String pNotes) {
			this.pNotes = pNotes;
		}

		public String getpCardno() {
			return pCardno;
		}

		public void setpCardno(String pCardno) {
			this.pCardno = pCardno;
		}

		public BigDecimal getpLtrnat() {
			return pLtrnat;
		}

		public void setpLtrnat(BigDecimal pLtrnat) {
			this.pLtrnat = pLtrnat;
		}

		public BigDecimal getpRcvway() {
			return pRcvway;
		}

		public void setpRcvway(BigDecimal pRcvway) {
			this.pRcvway = pRcvway;
		}

		public BigDecimal getpLtrtyp() {
			return pLtrtyp;
		}

		public void setpLtrtyp(BigDecimal pLtrtyp) {
			this.pLtrtyp = pLtrtyp;
		}

		public BigDecimal getpReftyp() {
			return pReftyp;
		}

		public void setpReftyp(BigDecimal pReftyp) {
			this.pReftyp = pReftyp;
		}

		public String getpReftypn() {
			return pReftypn;
		}

		public void setpReftypn(String pReftypn) {
			this.pReftypn = pReftypn;
		}

		public String getpMobno() {
			return pMobno;
		}

		public void setpMobno(String pMobno) {
			this.pMobno = pMobno;
		}

		public String getpLtrno() {
			return pLtrno;
		}

		public void setpLtrno(String pLtrno) {
			this.pLtrno = pLtrno;
		}

		public String getpLtrdat() {
			return pLtrdat;
		}

		public void setpLtrdat(String pLtrdat) {
			this.pLtrdat = pLtrdat;
		}

		public BigDecimal getpDeptno() {
			return pDeptno;
		}

		public void setpDeptno(BigDecimal pDeptno) {
			this.pDeptno = pDeptno;
		}

		public org.tempuri.Attachment[] getAttach() {
			return attach;
		}

		public void setAttach(org.tempuri.Attachment[] attach) {
			this.attach = attach;
		}

		public String getpRefDocBO() {
			return pRefDocBO;
		}

		public void setpRefDocBO(String pRefDocBO) {
			this.pRefDocBO = pRefDocBO;
		}
		
	}

}
