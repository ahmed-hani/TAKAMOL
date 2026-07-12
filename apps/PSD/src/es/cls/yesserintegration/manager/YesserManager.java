package es.cls.yesserintegration.manager;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
//import org.apache.commons.lang3.time.DateUtils;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.Correspondence;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.cls.yesserintegration.entities.RecieveIncomingAttachment;
import es.cls.yesserintegration.entities.RecieveIncomingRequest;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.CSIAgencyOutboundServicesPortLocator;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.RejectOutbound;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.RejectOutboundResponse;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutbound;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRec;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecAttachmentRec;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecOutboundInfo;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecRoutingInfo;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundResponse;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.StatusInquiry;
import es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.StatusInquiryResponse;
import es.cls.yesserintegration.utilities.YesserLog;

public class YesserManager {

	public YesserManager() {

	}

	/**
	 * This function is used to receive an incoming document from Yesser.
	 * 
	 * @param request
	 */
	public String recieveIncoming(RecieveIncomingRequest request) {
		String status = "";
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		try {
			Date sysdate = new Date();
			String outboundPriority = this.getMappingId(request.getPriority(), "outboundPriority");
			String outboundPrivacy = this.getMappingId(request.getPrivacy(), "outboundSecrecy");
			String outboundType = this.getMappingId(request.getServiceType(), "outboundType");
			String outboundFrom = this.getMappingId(request.getSource(), "outboundOrganizations");// outboundOrganizations
			String outboundTo = this.getMappingId(request.getTo(), "outboundOrganizations");// outboundOrganizations

			Hashtable<String, Object> metadata = new Hashtable<String, Object>();

			String trasferFromDept = "";
			DBUtil db = null;
			ResultSet rs = null;
			StringBuffer sb = new StringBuffer();
			sb.append(
					"select name from "+portalSchema+".csrole where dkey in (select mapping_id from "+ctsSchema+".yesser_organizations_lkp where organization_id = "
							+ request.getTo() + ")");

			db = new DBUtil();
			rs = db.execQuery(sb.toString());
			if (rs.next()) {
				trasferFromDept = rs.getString("name");
			}
			// Insert data to csFolder
			Record csFolderRecord = new Record("CTS", "CSFOLDER");

			metadata.put("TYPE", "Incoming");
			metadata.put("LABEL", request.getLabel());
			metadata.put("SOURCE", outboundFrom); // from ext. org.

			// TODO Change this to ittisalet idareye
			// metadata.put("TARGET", "2770");
			metadata.put("TARGET", outboundTo); // to internal dept
			metadata.put("EXTERNAL_REFERENCE", request.getExternal_reference());
			metadata.put("EXTERNAL_REF_DATE",
					"null".equalsIgnoreCase(request.getExternal_ref_date()) ? "" : request.getExternal_ref_date());
			// metadata.put("EXTERNAL_REF_DATE", currentDate);
			metadata.put("EXTERNAL_REF_DATE_HIJRI", request.getExternal_ref_date_hijri());
			metadata.put("PRIVACY", outboundPrivacy);
			metadata.put("PRIORITY", outboundPriority);
			// TODO outboundType
			metadata.put("SERVICE_TYPE", outboundType);
			metadata.put("STATUS", "Created");
			metadata.put("YESSER_INCOMING_STATUS", 1);

			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
			String gregorianDate = dateFormat.format(cal.getTime());
			String hijriDate = PSDManager.getHijriDate(sysdate, "dd/mm/yyyy");
			String year_ = PSDManager.getHijriDate(sysdate, "yyyy");
			metadata.put("RECEIVE_DATE", gregorianDate);
			metadata.put("CREATION_DATE", "");
			metadata.put("CREATION_DATE", gregorianDate);
			metadata.put("CREATION_DATE_HIJRI", hijriDate);
			metadata.put("YEAR", year_);
			metadata.put("CREATED_BY", "yesser_user");

			csFolderRecord.addRecord(metadata, new UpdateLinksAndFT());
			int isInsertedFolder = csFolderRecord.execute(new UpdateLinksAndFT());

			// Insert data to ctsTransfer
			metadata = new Hashtable<String, Object>();
			Record csTransferRecord = new Record("CTS", "CTS_TRANSFER");
			// String documentId = "";
			// if(isUpdated == 1){
			metadata.put("FOLDER_ID", csFolderRecord.getFirstKey());
			// documentId = csFolderRecord.getFirstKey();
			// System.out.println("FOLDER_ID =====>>>> "+ documentId);
			// }

			// TODO Change this to ittisalet idareye
			// metadata.put("TRANSFER_FROM_DEPT", "2770");
			metadata.put("TRANSFER_FROM_DEPT", trasferFromDept);

			// TODO insert transfer to dept
			// metadata.put("TRANSFER_TO_DEPT", "null");
			metadata.put("TRANSFER_FROM", "yesser_user");
			metadata.put("TRANSFER_TO", "yesser_user");
			// metadata.put("TRANSFER_FROM", "terek");
			// metadata.put("TRANSFER_TO", "terek");
			// TODO set sys_date
			metadata.put("TRANSFER_DATE", sysdate);
			metadata.put("TRANSFER_PRIORITY", "1");
			metadata.put("TRANSFER_TYPE", "1");
			metadata.put("TRANSFER_STATUS", "Created");

			csTransferRecord.addRecord(metadata, new UpdateLinksAndFT());
			int isInsertedTransfer = csTransferRecord.execute(new UpdateLinksAndFT());

			int attachmentCounter = 0;
			// Insert attachments
			List<RecieveIncomingAttachment> attachments = request.getAttachments();
			for (RecieveIncomingAttachment attachment : attachments) {
				String fileName = attachment.getAttachmentFileName() == null ? "Yesser-Integration"
						: attachment.getAttachmentFileName();

				// String type = attachment.getAttachmentType().toLowerCase();
				String type = attachment.getAttachmentContentType().toLowerCase();

				TmpFile tmpFile = TmpFile.createNew(fileName, "." + type, true);
				byte[] data = attachment.getAttachment_64();
				try (OutputStream stream = new FileOutputStream(tmpFile.getFileObject())) {
					stream.write(data);
				}

				ESDocParams esParams = new ESDocParams(tmpFile.getFileObject());
				Attachment attach = new Attachment();
				attach.addFile("yesser_user", "1S", fileName + "." + type, csFolderRecord.getFirstKey(), esParams, "C",
						Boolean.valueOf(false));

				DBUtil dbUtil = null;
				try {
					dbUtil = new DBUtil("CTS");
					dbUtil.executeUpdate("update CTS_ATTACHMENT set PERSON = 'yesser_user' WHERE FOLDER_ID = "
							+ csFolderRecord.getFirstKey());

				} catch (Exception ex) {
					ex.printStackTrace();
				} finally {
					DBUtil.close(dbUtil);
				}

				attachmentCounter++;
			}
			if (isInsertedFolder == 1 && isInsertedTransfer == 1 && attachmentCounter != 0) {
				status = "Success";
			} else {
				status = "Failed";
			}

		} catch (Exception ex) {
			status = "Failed";
			ex.printStackTrace();
		}
		return status;
	}

	/**
	 * This function is used to accept an incoming document from Yesser.
	 * 
	 * @param documentId
	 */
	public void acceptIncoming(String documentId) {
		try {
			System.out.println("documentId ---->  " + documentId);
			Hashtable<String, Object> metadata = new Hashtable<String, Object>();

			// Insert data to csFolder
			Correspondence.saveRegistrationData(documentId, "", "");

			Record csFolderRecord = new Record("CTS", "CSFOLDER");
			//
			metadata.put("#ukvalue#", documentId);
			metadata.put("CREATED_BY", CurrentESSession.getUserCode());
			metadata.put("YESSER_INCOMING_STATUS", 2);
			//
			csFolderRecord.addRecord(metadata, new UpdateLinksAndFT());
			csFolderRecord.execute(new UpdateLinksAndFT());

			// Insert data to ctsTransfer
			DBUtil dbUtil = null;
			try {
				dbUtil = new DBUtil("CTS");
				dbUtil.executeUpdate("update cts_transfer set transfer_from = '" + CurrentESSession.getUserCode()
						+ "', transfer_to = '" + CurrentESSession.getUserCode() + "' where folder_id = " + documentId);
				System.out
						.println("=====>>>>   " + CurrentESSession.getUserCode() + "' where folder_id = " + documentId);
			} catch (Exception ex) {
				ex.printStackTrace();
			} finally {
				DBUtil.close(dbUtil);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	/**
	 * This function is used to reject an incoming document and inform the
	 * adapter.
	 * 
	 * @param documentId
	 * @param rejectedReason
	 */
	public void rejectIncoming(String documentId, String rejectedReason) {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		try {
			System.out.println("documentId ===========>" + documentId);
			CSIAgencyOutboundServicesPortLocator locator = new CSIAgencyOutboundServicesPortLocator();
			BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub stub = (BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub) locator
					.getCSIAgencyOutboundServicesPort();
			RejectOutbound rejectOutbound = new RejectOutbound();

			String from = "";
			String to = "";
			String externalNo = "";

			DBUtil db = null;
			ResultSet rs = null;
			StringBuffer sb = new StringBuffer();
			sb.append(
					"select external_reference EXTERNAL_REFERENCE, s.organization_id as SOURCE,o.organization_id as TARGET "
							+ "from "+ctsSchema+".csfolder F JOIN "+ctsSchema+".yesser_organizations_lkp s ON F.source = s.mapping_id "
							+ "JOIN  "+ctsSchema+".yesser_organizations_lkp o ON F.target = o.mapping_id where dkey = "
							+ documentId);

			db = new DBUtil();
			rs = db.execQuery(sb.toString());
			if (rs.next()) {
				from = rs.getString("TARGET");
				to = rs.getString("SOURCE");
				externalNo = rs.getString("EXTERNAL_REFERENCE");
			}
			//
			// Map<String, String> metadata = new HashMap<String, String>();
			// SqlTool.selectOneRecordToMap("CTS",
			// "select external_reference EXTERNAL_REFERENCE, s.organization_id
			// as SOURCE,o.organization_id as TARGET "
			// + "from IOMS_MOMRA.csfolder F JOIN
			// IOMS_MOMRA.yesser_organizations_lkp s ON F.source = s.mapping_id
			// "
			// + "JOIN IOMS_MOMRA.yesser_organizations_lkp o ON F.target =
			// o.mapping_id where dkey = "
			// + documentId,
			// metadata);
			//
			// System.out.println("TARGET =============> " +
			// metadata.get("TARGET"));
			// TODO Change this to ID of MOMRA in Yesser
			// rejectOutbound.setFrom("266000");
			rejectOutbound.setFrom(from);

			// rejectOutbound.setTo(metadata.get("SOURCE"));
			// TODO Change this to ID of external org. in Yesser
			// rejectOutbound.setTo("277000"); // MOJ
			rejectOutbound.setTo(to); // MOJ
			rejectOutbound.setOutboundDocumentNumber(externalNo);

			// SimpleDateFormat sdf = new
			// SimpleDateFormat("YYYY-MM-DDTHH:mm:ss");
			// String dateStr = sdf.format(new Date());
			//
			// Date date = sdf.parse(dateStr);
			// Calendar cal = Calendar.getInstance();
			// cal.setTime(date);
			//
			// SimpleDateFormat sdf = new
			// SimpleDateFormat("YYYY-MM-DD'T'HH:mm:ss");
			// Date dd= new Date("2019/09/18");
			// Calendar cal = Calendar.getInstance();
			// String date = sdf.format(dd);
			// cal.setTime(sdf.parse(date));

			// XMLGregorianCalendar g ;
			// SimpleDateFormat sdf = new
			// SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
			// Date date= new Date("2019/09/18");
			//
			// GregorianCalendar gcal = new GregorianCalendar();
			// gcal.setTime(new Date());
			// XMLGregorianCalendar gdate =
			// DatatypeFactory.newInstance().newXMLGregorianCalendar(gcal);
			// String pattern ="yyyy-MM-dd'T'HH:mm:ss";
			// DateFormat dateFormat = new SimpleDateFormat( pattern);
			// XMLGregorianCalendar gdate1 =
			// DatatypeFactory.newInstance().newXMLGregorianCalendar(dateFormat.format(date));
			//
			// Calendar cal = Calendar.getInstance();
			// XMLGregorianCalendar gdate2 =
			// DatatypeFactory.newInstance().newXMLGregorianCalendar(
			// cal.get(Calendar.YEAR),
			// cal.get(Calendar.MONTH)+1,
			// cal.get(Calendar.DAY_OF_MONTH),
			// cal.get(Calendar.HOUR_OF_DAY),
			// cal.get(Calendar.MINUTE),
			// cal.get(Calendar.SECOND),DatatypeConstants.FIELD_UNDEFINED,DatatypeConstants.FIELD_UNDEFINED);

			LocalDateTime nowa = LocalDateTime.now();
			DateTimeFormatter dtf = DateTimeFormatter.ISO_DATE_TIME;
			nowa.truncatedTo(ChronoUnit.SECONDS);

			// rejectOutbound.setRejectionDate(nowa);
			rejectOutbound.setRejectionReason(rejectedReason);
//			rejectOutbound.setRejectionCode("REJECTED");
			rejectOutbound.setRejectionCode("X00123");
			rejectOutbound.setRejectionDate("2019-09-16T16:10:37");// 2019-09-16T16:10:37
			System.out.println("rejectedReason ===========>" + rejectedReason);

			RejectOutboundResponse response = stub.outboundReject(rejectOutbound);
			String status = response.getStatus();

			System.out.println("status ===========>" + status);

			System.out.println("err Code ===========>" + response.getErrorCode());

			System.out.println("errr Message ===========>" + response.getErrorMessage());
			if (status.equalsIgnoreCase("success")) {
				// remove Document with attachments
				Correspondence correspondence = new Correspondence(documentId);
				correspondence.delete(true);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	/**
	 * This function is used to send outgoing document to the adapter.
	 * 
	 * @param documentId
	 */
	public void sendOutgoing(String documentId) {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
			CSIAgencyOutboundServicesPortLocator locator = new CSIAgencyOutboundServicesPortLocator();
			BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub stub = (BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub) locator.getCSIAgencyOutboundServicesPort();
			SendOutbound sendOutbound = new SendOutbound();
			SendOutboundOutboundRec sendOutboundOutboundRec = new SendOutboundOutboundRec();
			System.out.println("sendOutgoing documentId ======> " + documentId);
			// call send outgoing service of adapter
			dbUtil = new DBUtil("CTS");
			StringBuffer sb = new StringBuffer();
			sb.append(
					"SELECT  f.reference_number, NVL((select type_id from  "+ctsSchema+".yesser_outbound_types_lkp where f.service_type = mapping_id and rownum = 1),'10') SERVICE_TYPE,");
			sb.append(
					" f.creation_date, to_char(to_date(f.creation_date_hijri,'dd/mm/yyyy'),'yyyy/mm/dd') as creation_date_hijri,  f.label,  f.remark  ,o.organization_id  AS target ,s.organization_id AS source ,NVL(p.secrecy_code,'N') PRIVACY ");
			sb.append(
					" ,NVL(( select priority_code from  "+ctsSchema+".yesser_priority_lkp pp where f.priority = pp.priority_id and rownum = 1),'L') AS priority, f.yesser_outgoing_status AS OutgoingStatus ");
			sb.append(
					" FROM "+ctsSchema+".csfolder   f JOIN  "+ctsSchema+".yesser_secrecy_level_lkp  p ON f.privacy = p.mapping_id  JOIN  "+ctsSchema+".yesser_organizations_lkp  o ON f.target = o.mapping_id ");
			sb.append(" JOIN "+ctsSchema+".yesser_organizations_lkp s ON f.source = s.mapping_id ");
			sb.append(" WHERE type = 'Outgoing' and f.DKEY = ").append(documentId);
			System.out.println("sendOutgoing documentId ======> " + sb);
			rs = dbUtil.execQuery(sb.toString());
			System.out.println("sb " + sb);
			String outboundDocNo = "";
			String outboundType = "";
			String outboundGDate = "";
			String outboundHDate = "";
			String outboundSubject = "";
			String outboundCategory = "";
			String outboundRemarks = "";
			String outboundClassification = "";
			String target = "";
			String privacy = "";
			String priority = "";
			String source = "";
			if (rs.next()) {
				outboundDocNo = rs.getString("REFERENCE_NUMBER");
				outboundType = rs.getString("SERVICE_TYPE");
				outboundGDate = rs.getString("CREATION_DATE");
				outboundHDate = rs.getString("CREATION_DATE_HIJRI");
				outboundSubject = rs.getString("LABEL") == null ? "" : rs.getString("LABEL");
				outboundCategory = "Management";
				outboundRemarks = rs.getString("REMARK") == null ? "" : rs.getString("REMARK");
				outboundClassification = "Original";
				target = rs.getString("TARGET");
				privacy = rs.getString("PRIVACY");
				priority = rs.getString("PRIORITY");
				source = rs.getString("source");
				try {

					SendOutboundOutboundRecOutboundInfo outboundInfo = new SendOutboundOutboundRecOutboundInfo();
					outboundInfo.setOutboundDocNo(outboundDocNo);
					outboundInfo.setOutboundType(outboundType);

					SimpleDateFormat sdf = new SimpleDateFormat("YYYY-MM-DD'T'HH:mm:ss");
					Date dd = new Date(outboundGDate);
					Calendar cal = Calendar.getInstance();
					sdf.format(cal.getTime());
					String date = sdf.format(dd);

					cal.setTime(sdf.parse(date));
					outboundInfo.setOutboundGDate(cal);// 2019-07-23T13:20:00

					outboundInfo.setOutboundHDate(outboundHDate);
					// outboundInfo.setOutboundGDate("2019-07-23T13:20:00");
					outboundInfo.setOutboundSubject(outboundSubject);
					outboundInfo.setOutboundCategory(outboundCategory);
					outboundInfo.setOutboundRemarks(outboundRemarks);
					outboundInfo.setOutboundClassification(outboundClassification);
					sendOutboundOutboundRec.setOutboundInfo(outboundInfo);
				} catch (Exception e) {
					e.printStackTrace();
				}

				SendOutboundOutboundRecRoutingInfo routingInfo = new SendOutboundOutboundRecRoutingInfo();
				// TODO Change this to MOMRA id in yesser
				// routingInfo.setFrom("266000");
				routingInfo.setFrom(source);
				// TODO set this target from csfolder
				// routingInfo.setTo("277000");// MOJ
				routingInfo.setTo(target);
				routingInfo.setSecrecyLevel(privacy);
				routingInfo.setPriority(priority);
				routingInfo.setDeliveryType("E");
				routingInfo.setSenderType("GOVT");

				sendOutboundOutboundRec.setRoutingInfo(routingInfo);
			}
			List<Attachment> allAtt = new Attachment().getAttachementByFolderIdOnly(documentId);
			SendOutboundOutboundRecAttachmentRec[] attachmentRecs = new SendOutboundOutboundRecAttachmentRec[allAtt
					.size()];
			int i = 0;
			for (Attachment attachment : allAtt) {
				ESDocAPI[] docs = attachment.getAttachedFiles();
				for (ESDocAPI doc : docs) {
					SendOutboundOutboundRecAttachmentRec attachmentRec = new SendOutboundOutboundRecAttachmentRec();
					attachmentRec.setAttachmentId(doc.getDoc().getRecord().getRecordKey());

					byte[] fileContent = FileUtils.readFileToByteArray(doc.getFile());
					attachmentRec.setAttachmentBase64(fileContent);
					attachmentRec.setAttachementType("MAIN");

					String fileExtension = FilenameUtils.getExtension(doc.getFile().getName());
					attachmentRec.setAttachmentContentType(fileExtension.toUpperCase());
					attachmentRec.setAttachmentFileName(doc.getDocName());
					attachmentRec.setIsObject(false);
					attachmentRec.setContentClassification("01");
					attachmentRecs[i++] = attachmentRec;
				}
			}

			sendOutboundOutboundRec.setAttachmentRec(attachmentRecs);
			sendOutbound.setOutboundRec(sendOutboundOutboundRec);

			SendOutboundResponse response = stub.outboundSend(sendOutbound);
			YesserLog log = new YesserLog();

			String status = response.getStatus();
			String errorCode = response.getErrorCode() == null ? "" : response.getErrorCode();
			String errorMsg = response.getErrorMessage() == null ? "" : response.getErrorMessage();

			System.out.println("status ===========> " + status);
			System.out.println("errorCode ===========> " + errorCode);
			System.out.println("errorMsg ===========> " + errorMsg);

			if (status.equalsIgnoreCase("success")) {
				Hashtable<String, Object> metadata = new Hashtable<String, Object>();
				Record csFolderRecord = new Record("CTS", "CSFOLDER");

				metadata.put("#ukvalue#", documentId);
				metadata.put("YESSER_OUTGOING_STATUS", 1);

				csFolderRecord.addRecord(metadata, new UpdateLinksAndFT());
				csFolderRecord.execute(new UpdateLinksAndFT());
			} else {
				Hashtable<String, Object> metadata = new Hashtable<String, Object>();
				Record csFolderRecord = new Record("CTS", "CSFOLDER");

				metadata.put("#ukvalue#", documentId);
				metadata.put("YESSER_OUTGOING_STATUS", -1);

				csFolderRecord.addRecord(metadata, new UpdateLinksAndFT());
				csFolderRecord.execute(new UpdateLinksAndFT());
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}

	/**
	 * The adapter will call this method to notify you that your outgoing
	 * document is rejected by the destination.
	 * 
	 * @param referenceNumber
	 * @param rejectReason
	 */
	public void recieveOutgoingReject(String referenceNumber, String rejectReason) {
		System.out.println("referenceNumber=================> " + referenceNumber);
		System.out.println("rejectReason=================> " + rejectReason);
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil("CTS");
			dbUtil.executeUpdate(
					"update "+ctsSchema+".csfolder set YESSER_OUTGOING_STATUS = 3, YESSER_REJECT_REASON = '" + rejectReason
							+ "' where REFERENCE_NUMBER = '" + referenceNumber + "' and YESSER_OUTGOING_STATUS = 2");
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.close(dbUtil);
		}
	}

	public String checkOutgoingStatus(String documentNumber) {
		String status = "";
		DBUtil dbUtil = null;
		ResultSet rs = null;
		boolean isFound = false;
		String incomingStatus = "";
		try {
			System.out.println("documentNumber ====> " + documentNumber);
			CSIAgencyOutboundServicesPortLocator locator = new CSIAgencyOutboundServicesPortLocator();
			BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub stub = (BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub) locator
					.getCSIAgencyOutboundServicesPort();
			StatusInquiry statusInquiry = new StatusInquiry();

			String from = statusInquiry.getFrom();
			String to = statusInquiry.getTo();
			String outboundDocumentNumber = statusInquiry.getOutboundDocumentNumber();

			statusInquiry.setFrom("266000");//
			statusInquiry.setTo("277000");
			statusInquiry.setOutboundDocumentNumber(documentNumber);

			StatusInquiryResponse response = new StatusInquiryResponse();
			status = response.getStatus();

			System.out.println("status ====> " + status);
			System.out.println("outboundDocumentNumber ====> " + outboundDocumentNumber);

		} catch (Exception ex) {
			status = "Failed";
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}

		return status;
	}

	/**
	 * The adapter calls this method to check the status of the Incoming
	 * document
	 */
	public String checkIncomingStatus(String externalRefNo, String source, String target) {
		// public String checkIncomingStatus(String externalRefNo){
		String status = "";
		DBUtil dbUtil = null;
		ResultSet rs = null;
		boolean isFound = false;
		String incomingStatus = "";
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		try {
			CSIAgencyOutboundServicesPortLocator locator = new CSIAgencyOutboundServicesPortLocator();
			BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub stub = (BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub) locator
					.getCSIAgencyOutboundServicesPort();
			StatusInquiry statusInquiry = new StatusInquiry();

			String from = statusInquiry.getFrom();
			String to = statusInquiry.getTo();
			String outboundDocumentNumber = statusInquiry.getOutboundDocumentNumber();

			// Convert the receieved source to MOMRA source

			SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
			Date currentDate = new Date();
			String currentHijriDate = PSDManager.convertDateToHijri(format.format(currentDate));
			String currentHijriYear = currentHijriDate;

			dbUtil = new DBUtil("CTS");
			rs = dbUtil.execQuery("select YESSER_INCOMING_STATUS from "+ctsSchema+".csfolder where EXTERNAL_REFERENCE = '"
					+ externalRefNo
					+ "' AND SOURCE in (select mapping_id from "+ctsSchema+".yesser_organizations_lkp where organization_id = "
					+ source + ")"
					+ " AND TARGET in (select mapping_id from "+ctsSchema+".yesser_organizations_lkp where organization_id = "
					+ target + ")");// and year = '" + currentHijriYear
			// + "'");
			// rs = dbUtil.execQuery("select YESSER_INCOMING_STATUS from
			// csfolder where dkey = " + externalRefNo);

			StatusInquiryResponse receiveStatusInquiry = new StatusInquiryResponse();
			receiveStatusInquiry.setStatus("");

			if (rs.next()) {
				incomingStatus = rs.getString("YESSER_INCOMING_STATUS");
				isFound = true;
			}

			if (!isFound) {
				status = "NotFound";
			} else {
				if (incomingStatus.equals("1"))
					status = "Pending";
				else {
					if (incomingStatus.equals("2")) {
						status = "Accepted";
					} else {
						status = "Rejected";
					}
				}
			}
		} catch (Exception ex) {
			status = "Failed";
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}

		return status;
	}

	/**
	 * The adapter will send notification to our system that our outgoing
	 * document is received by the destination.
	 * 
	 * @param externalRefNo
	 * @param externalRefDate
	 * @param source
	 * @return
	 */
	public boolean confirmOutgoingReceive(String referenceNumber, String target, String source) {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		boolean isUpdateSuccess = false;
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		try {
			dbUtil = new DBUtil("CTS");

			String sql = "update "+ctsSchema+".csfolder set YESSER_OUTGOING_STATUS = 2 where reference_number = '"
					+ referenceNumber
					+ "' and TARGET in (select mapping_id from "+ctsSchema+".yesser_organizations_lkp where organization_id = "
					+ target + ")"
					+ "' SOURCE in (select mapping_id from "+ctsSchema+".yesser_organizations_lkp where organization_id = "
					+ source + ")";
			int updatedRows = dbUtil.executeUpdate(sql);
			System.out.println("updatedRows " + updatedRows);
			if (updatedRows == 1) {
				isUpdateSuccess = true;
			} else {
				isUpdateSuccess = false;
			}
		} catch (Exception ex) {
			isUpdateSuccess = false;
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return isUpdateSuccess;
	}

	public int updateExternalOrganizations(String organizationId, String organizationArName) {
		DBUtil dbUtil = null;
		ResultSet selectRS = null;
		ResultSet updateRS = null;
		ResultSet insertRS = null;
		boolean isFound = false;
		int executed = 0;
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		try {
			dbUtil = new DBUtil("CTS");

			String selectSQL = "select * from "+ctsSchema+".yesser_organizations_lkp where organization_id = '"
					+ organizationId + "'";
			String updateSQL = "UPDATE "+ctsSchema+".yesser_organizations_lkp set organization_id = '" + organizationId
					+ "' , organization_name = '" + organizationArName + "' WHERE organization_id = '" + organizationId
					+ "'";
			String insertSQL = "insert into "+ctsSchema+".yesser_organizations_lkp (organization_id, organization_name) values('"
					+ organizationId + "' , '" + organizationArName + "')";

			selectRS = dbUtil.execQuery(selectSQL);
			if (selectRS.next()) {
				isFound = true;
			}

			if (isFound) {
				executed = dbUtil.executeUpdate(updateSQL);
			} else {
				executed = dbUtil.execInsert(insertSQL);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(selectRS);
			DBUtil.closeRS(updateRS);
			DBUtil.closeRS(insertRS);
			DBUtil.close(dbUtil);
		}
		return executed;
	}

	public String getMappingId(String code, String target) {
		System.out.println("target ===========> " + target);
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String result = "-1";
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		try {
			dbUtil = new DBUtil("CTS");

			String selectTypes = "select MAPPING_ID from "+ctsSchema+".yesser_outbound_types_lkp where type_id = '" + code
					+ "'";
			String selectPriority = "select MAPPING_ID from "+ctsSchema+".yesser_priority_lkp where priority_code like '%"
					+ code + "%' ";
			String selectSecrecy = "select MAPPING_ID from "+ctsSchema+".yesser_secrecy_level_lkp where secrecy_code  like '%"
					+ code + "%' ";
			String selectOutboundOrganizations = "select MAPPING_ID from "+ctsSchema+".yesser_organizations_lkp where organization_id = '"
					+ code + "' ";

			switch (target) {
			case ("outboundType"):
				rs = dbUtil.execQuery(selectTypes);
				if (rs.next()) {
					result = rs.getString("MAPPING_ID");
				}
				break;
			case ("outboundPriority"):
				rs = dbUtil.execQuery(selectPriority);
				if (rs.next()) {
					result = rs.getString("MAPPING_ID");
				}
				break;
			case ("outboundSecrecy"):
				rs = dbUtil.execQuery(selectSecrecy);
				if (rs.next()) {
					result = rs.getString("MAPPING_ID");
				}
				break;
			case ("outboundOrganizations"):
				rs = dbUtil.execQuery(selectOutboundOrganizations);
				if (rs.next()) {
					result = rs.getString("MAPPING_ID");
				}
				break;
			default:
				result = "-1";
				break;
			}

			// if("outboundType".equalsIgnoreCase(target)){
			// rs = dbUtil.execQuery(selectTypes);
			// if(rs.next()){
			// result = rs.getString("MAPPING_ID");
			// }
			// }
			// else if("outboundPriority".equalsIgnoreCase(target)){
			// rs = dbUtil.execQuery(selectPriority);
			// if(rs.next()){
			// result = rs.getString("MAPPING_ID");
			// }
			// }
			// else if("outboundSecrecy".equalsIgnoreCase(target)){
			// rs = dbUtil.execQuery(selectSecrecy);
			// if(rs.next()){
			// result = rs.getString("MAPPING_ID");
			// }
			// }else if("outboundOrganizations".equalsIgnoreCase(target)){
			// rs = dbUtil.execQuery(selectOutboundOrganizations);
			// if(rs.next()){
			// result = rs.getString("MAPPING_ID");
			// }
			// }
		} catch (Exception ex) {

		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return result;
	}

}
