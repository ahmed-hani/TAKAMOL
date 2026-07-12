package es.ipadCts.correspondence.correspondenceBO;

import java.util.Date;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import org.apache.axiom.util.base64.Base64Utils;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.util.SystemOutLogger;
import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.template.Template;
import es.cls.core.tools.SqlTool;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.MOMRAUtils;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.correspondence.ControlListVO;

public class GetCorrespondenceBO extends BaseAction {
	private int _total;
	private int _totalNew;

	public static enum correspondenceTypes {
		INCOMING, OUTGOING, INTERNAL, Internal_inc
	}

	private enum correspondenceStatus {
		CREATED, INBOX, SENT
	}

	public int getTotalNew() {
		return _totalNew;
	}

	public int get_total() {
		return _total;
	}

	public void set_total(int _total) {
		this._total = _total;
	}
	//changed by mahmoud abdelsattar for new IPAD
	@SuppressWarnings("rawtypes")
	public List<HashMap> correspondences(String inboxId, String sUserCode, String language, String index,
			String pageSize,String additionalFilter) throws Exception
	// public List<HashMap> correspondences(String inboxId, String sUserCode,
	// HttpServletRequest request) throws Exception
	{
		List<HashMap> correspondences = new ArrayList<HashMap>();
		ControlListVO controlListVO = new ControlListVO();
		// FolderTransfer folderTransfer = new FolderTransfer();
		List<HashMap> gridInfoList = null;
		HashMap gridInfoHashMap = null;
		String folderId = null;
		String transferType = null;
		String transferId = null;
		List<EsDbField> fields = null;
		String field = null;
		FolderTransfer f = null;
	
		String fromUser = "";
		String priorityID = "";
		String PrivacyId = "";
		String creationDate = null;
		String creationDateHijri = null;
		String elapsedTimeSinceCreation = "";
		String transferDate = "";
		String transferDateHijri = "";
		Boolean IsCC = false;
		ObjectList<FolderTransfer> list = null;
		Boolean isLocked = false;
		Boolean isNew = false;
		String lockedBy = "";
		// List<HashMap> customToolbarItemsList = null;
		List<HashMap> ToolbarItemsList = null;
		Map<String, String> typeMap = null;
		// String isNew = null;
		String tableName = StringUtils.EMPTY;
		String isDraft = "";
		String isClosed = "";
		String isSent = "";
		String transType = "";
		String attachmentsCount = "";

		try {
			// System.out.println("inboxId["+inboxId+"]");
			typeMap = getType(inboxId);

			// tableName = SqlTool.selectOneString("CTS", "SELECT TABLENAME FROM
			// IPAD_TYPE_STATUS_TABLENAME WHERE TYPE =
			// '"+typeMap.get("Type").toString()+"' AND STATUS =
			// '"+typeMap.get("Status")+"' ");
			tableName = typeMap.get("tableName").toString();

			_total = getTotal(sUserCode, typeMap, false);
			_totalNew = _total;//getTotal(sUserCode, typeMap, true);
			String filter = getFilter(typeMap, sUserCode, false);
			list = this.getCorrespondences(filter, index, pageSize, inboxId,additionalFilter);
			if (typeMap.get("Type").equals("Internal_draft")) {
				typeMap.put("Type", correspondenceTypes.INCOMING.toString());
				isDraft = "1";
			} else if (typeMap.get("name").equals("Closed")) {
				isClosed = "1";
			} else if (typeMap.get("name").equals("Sent"))
				isSent = "1";

			for (int i = 0; i < list.size(); i++) {
				// customToolbarItemsList = new ArrayList();
				ToolbarItemsList = new ArrayList();
				controlListVO = new ControlListVO();

				gridInfoList = new ArrayList<HashMap>();
				f = list.get(i);
				
				String transfer_id = f.getStringAttribute("TRANSFER_ID", "");
				String workflowId = f.getStringAttribute("WORKFLOW_ID", "");
				workflowId = StringUtils.trimToNull(workflowId) == null ? "0" : workflowId;
				// System.out.println("wfd: " + workflowId + " transfer_id: " + transfer_id);
				
				transferType = f.getStringAttribute(FolderTransfer.Table.TRANSFER_TYPE, "");
				folderId = f.getStringAttribute(FolderTransfer.Table.FOLDERCODE, "");
				transferId = f.getStringAttribute(FolderTransfer.Table.TRASNFERCODE, "");
				fromUser = f.getStringAttribute(FolderTransfer.Table.TRANSFER_FROM, "");
				priorityID = f.getStringAttribute("PRIORITY", "");
				PrivacyId = f.getStringAttribute("PRIVACY", "");
				transType = f.getStringAttribute("TYPE", "");
				// getDelayed Correspondences Task
				// added by mahmoud
				transferDate = f.getStringAttribute(FolderTransfer.Table.TRANSFER_DATE, "");
				//transferDateHijri = CTSUtilities.convertDateToHijri(transferDate);
				transferDateHijri = f.getStringAttribute("TRANSFER_HIJRI_DATE", "");
				transferDateHijri = transferDateHijri.replace('-', '/');
				creationDate = f.getStringAttribute(FolderTransfer.Table.DATECRE, "");
				String acceptedBy = f.getStringAttribute("ACCEPTED_BY_ID", "");
				String transferToDeptAr = f.getStringAttribute("TRANSFER_TO_DEPT_AR", "");
				
				// Date d = CTSUtilities.converStringDate(creationDate);
				Date firstTransferDate = MOMRAUtils.getFirstTransferDate(folderId);
				Date currentDate = new Date();

				creationDateHijri = CTSUtilities.convertDateToHijri(creationDate);
				elapsedTimeSinceCreation = MOMRAUtils.diffBetweenDates(currentDate, firstTransferDate);

				if (f.getStringAttribute(FolderTransfer.Table.IS_NEW, "").equals("1")) {
					isNew = true;
				}

			//	if (language.equals("ar"))
			//		lockedBy = f.getStringAttribute("LOCKEDNAME_AR", "");
			//	else
			//		lockedBy = f.getStringAttribute("LOCKEDNAME_EN", "");
				tableName = "CTS_FOLDER_TRANSFER";
				TableDesc tDesc = new TableDesc("CTS", tableName);

				fields = tDesc.getMinFields();

				for (int j = 0; j < fields.size(); j++) {
					field = fields.get(j).getName();
					// GridInfo

					if (typeMap.get("Type").toString()
							.compareToIgnoreCase(correspondenceTypes.INCOMING.toString()) == 0) {

						if (typeMap.get("Status").toString()
								.compareToIgnoreCase(correspondenceStatus.CREATED.toString()) == 0) {
							if (field.equalsIgnoreCase("reference_number") || field.equalsIgnoreCase("LABEL")
									|| field.equalsIgnoreCase("TRANSFER_FROM")
									|| field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
								if (field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")) {
									field += "_NAME";
								}

								String fieldValue = f.getStringAttribute(field, "");

								gridInfoHashMap = new HashMap();
								gridInfoHashMap.put("Label",
										clsStaticData.transKeyWord(getFieldToTranslate(field), language.toUpperCase()));

								if (field.equalsIgnoreCase("reference_number")) {
									gridInfoHashMap.put("Label", "Ref#");
								} else if (field.equalsIgnoreCase("LABEL")) {
									gridInfoHashMap.put("Label", "Subject");
								}
								if (field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
									gridInfoHashMap.put("Label", "Instructions To Receiver");
								} else if (field.equalsIgnoreCase("TRANSFER_FROM")) {
									gridInfoHashMap.put("Label", "From User");
								}
								// else
								// if(field.equalsIgnoreCase("target_name"))
								// {
								// gridInfoHashMap.put("Label","Sender");
								// }

								gridInfoHashMap.put("Value", fieldValue + " ");
								gridInfoList.add(gridInfoHashMap);
								// }
							}
						} else if (typeMap.get("Status").toString()
								.compareToIgnoreCase(correspondenceStatus.INBOX.toString()) == 0) {
							if (field.equalsIgnoreCase("reference_number") || field.equalsIgnoreCase("LABEL")
									|| field.equalsIgnoreCase("TRANSFER_FROM")
									|| field.equalsIgnoreCase("transfer_from_dept")
									|| field.equalsIgnoreCase("TRANSFER_DATE")
									|| field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
								if (field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")) {
									field += "_NAME";
								}

								if (field.equalsIgnoreCase("TRANSFER_FROM")) {
									field += "_" + language.toUpperCase();
								}
								if (field.equalsIgnoreCase("transfer_from_dept")) {
									if (language.equals("ar"))
										field += "_AR";
									else
										field += "_EN";
										
								}
								
								// language
								String fieldValue = f.getStringAttribute(field, "");
								if (fieldValue != null && !fieldValue.isEmpty()) {
									gridInfoHashMap = new HashMap();
									gridInfoHashMap.put("Label", clsStaticData.transKeyWord(getFieldToTranslate(field),
											language.toUpperCase()));

									if (
											 field.equalsIgnoreCase("transfer_from_dept_ar")
											|| field.equalsIgnoreCase("transfer_from_dept_EN")) {
										gridInfoHashMap.put("Label", "Sender");
									} else if (field.equalsIgnoreCase("TRANSFER_FROM")
											|| field.equalsIgnoreCase("TRANSFER_FROM_ar")
											|| field.equalsIgnoreCase("TRANSFER_FROM_EN")) {
										gridInfoHashMap.put("Label", "From User");
									}
									if (field.equalsIgnoreCase("reference_number")) {
										gridInfoHashMap.put("Label", "Ref#");
									} else if (field.equalsIgnoreCase("LABEL")) {
										gridInfoHashMap.put("Label", "Subject");
									}
									if (field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
										gridInfoHashMap.put("Label", "Instructions To Receiver");
									} else if (field.equalsIgnoreCase("TRANSFER_DATE")) {
										gridInfoHashMap.put("Label", "Date");
									}

									gridInfoHashMap.put("Value", fieldValue);
									gridInfoList.add(gridInfoHashMap);
								}
							}
						} else if (typeMap.get("Status").toString()
								.compareToIgnoreCase(correspondenceStatus.SENT.toString()) == 0
								|| typeMap.get("Status").toString().compareToIgnoreCase("Closed") == 0) {
							if (field.equalsIgnoreCase("reference_number") || field.equalsIgnoreCase("label")
									|| field.equalsIgnoreCase("transfer_from")
									|| field.equalsIgnoreCase("transfer_subject")) {

								if (field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")) {
									field += "_NAME";
								}

								String fieldValue = f.getStringAttribute(field, "");
								if (fieldValue != null && !fieldValue.isEmpty()) {
									gridInfoHashMap = new HashMap();
									if (field.equalsIgnoreCase("reference_number")) {
										gridInfoHashMap.put("Label", "Ref#");
									} else if (field.equalsIgnoreCase("LABEL")) {
										gridInfoHashMap.put("Label", "Subject");
									}
									if (field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
										gridInfoHashMap.put("Label", "Instructions To Receiver");
									} else if (field.equalsIgnoreCase("TRANSFER_FROM")) {
										gridInfoHashMap.put("Label", "From User");
									}
									// gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
									gridInfoHashMap.put("Value", fieldValue);
									gridInfoList.add(gridInfoHashMap);
								}
							}
						}

					} else if (typeMap.get("Type").toString()
							.compareToIgnoreCase(correspondenceTypes.INTERNAL.toString()) == 0
							|| typeMap.get("Type").toString()
									.compareToIgnoreCase(correspondenceTypes.Internal_inc.toString()) == 0) {
						if (typeMap.get("Status").toString()
								.compareToIgnoreCase(correspondenceStatus.CREATED.toString()) == 0) {
							if (field.equalsIgnoreCase("reference_number") || field.equalsIgnoreCase("LABEL")
									|| field.equalsIgnoreCase("TRANSFER_FROM")
									|| field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
								if (field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")) {
									field += "_NAME";
								}

								String fieldValue = f.getStringAttribute(field, "");
								if (fieldValue != null && !fieldValue.isEmpty()) {
									gridInfoHashMap = new HashMap();

									if (field.equalsIgnoreCase("reference_number")) {
										gridInfoHashMap.put("Label", "Ref#");
									} else if (field.equalsIgnoreCase("LABEL")) {
										gridInfoHashMap.put("Label", "Subject");
									}
									if (field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
										gridInfoHashMap.put("Label", "Instructions To Receiver");
									} else if (field.equalsIgnoreCase("TRANSFER_FROM")) {
										gridInfoHashMap.put("Label", "From User");
									}
									// gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
									// gridInfoHashMap.put("Label",field);
									gridInfoHashMap.put("Value", fieldValue);
									gridInfoList.add(gridInfoHashMap);
								}
							}
						} else if (typeMap.get("Status").toString()
								.compareToIgnoreCase(correspondenceStatus.INBOX.toString()) == 0) {
							if (field.equalsIgnoreCase("reference_number") || field.equalsIgnoreCase("LABEL")
									|| field.equalsIgnoreCase("TRANSFER_FROM")
									|| field.equalsIgnoreCase("transfer_from_dept")
									|| field.equalsIgnoreCase("RECEIVE_DATE")
									|| field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
								if (field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")) {
									field += "_NAME";
								}

								if (field.equalsIgnoreCase("TRANSFER_FROM")) {
									field += "_" + language.toUpperCase();
								}
								if (field.equalsIgnoreCase("transfer_from_dept")) {
									if (language.equals("ar"))
										field += "_AR";
								}
								// language
								String fieldValue = f.getStringAttribute(field, "");
								if (fieldValue != null && !fieldValue.isEmpty()) {
									gridInfoHashMap = new HashMap();
									gridInfoHashMap.put("Label", clsStaticData.transKeyWord(getFieldToTranslate(field),
											language.toUpperCase()));

									if (
											 field.equalsIgnoreCase("transfer_from_dept_ar")
											|| field.equalsIgnoreCase("transfer_from_dept_EN")) {
										gridInfoHashMap.put("Label", "Sender");

									} else if (field.equalsIgnoreCase("TRANSFER_FROM")
											|| field.equalsIgnoreCase("TRANSFER_FROM_ar")
											|| field.equalsIgnoreCase("TRANSFER_FROM_EN")) {
										gridInfoHashMap.put("Label", "From User");
									}
									if (field.equalsIgnoreCase("reference_number")) {
										gridInfoHashMap.put("Label", "Ref#");
									} else if (field.equalsIgnoreCase("LABEL")) {
										gridInfoHashMap.put("Label", "Subject");
									}
									if (field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
										gridInfoHashMap.put("Label", "Instructions To Receiver");
									} else if (field.equalsIgnoreCase("RECEIVE_DATE")) {
										gridInfoHashMap.put("Label", "Date");
									}

									gridInfoHashMap.put("Value", fieldValue);
									gridInfoList.add(gridInfoHashMap);
								}
							}
						} else if (typeMap.get("Status").toString()
								.compareToIgnoreCase(correspondenceStatus.SENT.toString()) == 0
								|| typeMap.get("Status").toString().compareToIgnoreCase("Closed") == 0) {
							if (field.equalsIgnoreCase("reference_number") || field.equalsIgnoreCase("label")
									|| field.equalsIgnoreCase("transfer_from")
									|| field.equalsIgnoreCase("transfer_subject")) {
								if (field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")) {
									field += "_NAME";
								}

								String fieldValue = f.getStringAttribute(field, "");
								if (fieldValue != null && !fieldValue.isEmpty()) {
									gridInfoHashMap = new HashMap();
									if (field.equalsIgnoreCase("reference_number")) {
										gridInfoHashMap.put("Label", "Ref#");
									} else if (field.equalsIgnoreCase("LABEL")) {
										gridInfoHashMap.put("Label", "Subject");
									}
									if (field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
										gridInfoHashMap.put("Label", "Instructions To Receiver");
									} else if (field.equalsIgnoreCase("TRANSFER_FROM")) {
										gridInfoHashMap.put("Label", "From User");
									}
									// gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
									gridInfoHashMap.put("Value", fieldValue);
									gridInfoList.add(gridInfoHashMap);
								}
							}
						}
					} else if (typeMap.get("Type").toString()
							.compareToIgnoreCase(correspondenceTypes.OUTGOING.toString()) == 0) {
						if (typeMap.get("Status").toString()
								.compareToIgnoreCase(correspondenceStatus.CREATED.toString()) == 0) {
							if (field.equalsIgnoreCase("reference_number") || field.equalsIgnoreCase("LABEL")
									|| field.equalsIgnoreCase("TRANSFER_FROM")) {
								if (field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")) {
									field += "_NAME";
								}

								String fieldValue = f.getStringAttribute(field, "");
								gridInfoHashMap = new HashMap();

								if (field.equalsIgnoreCase("reference_number")) {
									gridInfoHashMap.put("Label", "Ref#");
								} else if (field.equalsIgnoreCase("LABEL")) {
									gridInfoHashMap.put("Label", "Subject");
								} else if (field.equalsIgnoreCase("TRANSFER_FROM")) {
									gridInfoHashMap.put("Label", "From User");
								}

								// if(fieldValue != null &&
								// !fieldValue.isEmpty()){

								// gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
								gridInfoHashMap.put("Value", fieldValue);
								gridInfoList.add(gridInfoHashMap);
								// }
							}
						} else if (typeMap.get("Status").toString()
								.compareToIgnoreCase(correspondenceStatus.INBOX.toString()) == 0) {
							if (field.equalsIgnoreCase("reference_number") || field.equalsIgnoreCase("LABEL")
									|| field.equalsIgnoreCase("TRANSFER_FROM")
									|| field.equalsIgnoreCase("transfer_from_dept")
									|| field.equalsIgnoreCase("RECEIVE_DATE")
									|| field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
								if (field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")) {
									field += "_NAME";
								}

								if (field.equalsIgnoreCase("TRANSFER_FROM")) {
									field += "_" + language.toUpperCase();
								}
								if (field.equalsIgnoreCase("transfer_from_dept")) {
									if (language.equals("ar"))
										field += "_AR";
								}
								// language
								String fieldValue = f.getStringAttribute(field, "");
								if (fieldValue != null && !fieldValue.isEmpty()) {
									gridInfoHashMap = new HashMap();
									gridInfoHashMap.put("Label", clsStaticData.transKeyWord(getFieldToTranslate(field),
											language.toUpperCase()));

									if (
											 field.equalsIgnoreCase("transfer_from_dept_ar")
											|| field.equalsIgnoreCase("transfer_from_dept_EN")) {
										gridInfoHashMap.put("Label", "Sender");

									} else if (field.equalsIgnoreCase("TRANSFER_FROM")
											|| field.equalsIgnoreCase("TRANSFER_FROM_ar")
											|| field.equalsIgnoreCase("TRANSFER_FROM_EN")) {
										gridInfoHashMap.put("Label", "From User");
									}
									if (field.equalsIgnoreCase("reference_number")) {
										gridInfoHashMap.put("Label", "Ref#");
									} else if (field.equalsIgnoreCase("LABEL")) {
										gridInfoHashMap.put("Label", "Subject");
									}
									if (field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
										gridInfoHashMap.put("Label", "Instructions To Receiver");
									} else if (field.equalsIgnoreCase("RECEIVE_DATE")) {
										gridInfoHashMap.put("Label", "Date");
									}

									gridInfoHashMap.put("Value", fieldValue);
									gridInfoList.add(gridInfoHashMap);
								}
							}
						} else if (typeMap.get("Status").toString()
								.compareToIgnoreCase(correspondenceStatus.SENT.toString()) == 0
								|| typeMap.get("Status").toString().compareToIgnoreCase("Closed") == 0) {
							if (field.equalsIgnoreCase("reference_number") || field.equalsIgnoreCase("label")
									|| field.equalsIgnoreCase("transfer_from")
									|| field.equalsIgnoreCase("transfer_subject")) {
								if (field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")) {
									field += "_NAME";
								}

								String fieldValue = f.getStringAttribute(field, "");
								if (fieldValue != null && !fieldValue.isEmpty()) {
									gridInfoHashMap = new HashMap();
									if (field.equalsIgnoreCase("reference_number")) {
										gridInfoHashMap.put("Label", "Ref#");
									} else if (field.equalsIgnoreCase("LABEL")) {
										gridInfoHashMap.put("Label", "Subject");
									}
									if (field.equalsIgnoreCase("TRANSFER_SUBJECT")) {
										gridInfoHashMap.put("Label", "Instructions To Receiver");
									} else if (field.equalsIgnoreCase("TRANSFER_FROM")) {
										gridInfoHashMap.put("Label", "From User");
									}
									// gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
									gridInfoHashMap.put("Value", fieldValue);
									gridInfoList.add(gridInfoHashMap);
								}
							}
						}
					}

				}
				// ToolbarItems
				// isLocked = checkIfLocked(transferId);
				// IsCC
				IsCC = getIsCC(transferType);
				if (isDraft.equals("1")) {
					// customToolbarItemsList =
					// getCustomToolbarItemsCC(language);
					ToolbarItemsList = getoolbarItemsDraft();
					// ToolbarItemsList = getoolbarItems();
					// controlListVO.setCustomToolbarItems(null);
					// controlListVO.setToolbarItems(ToolbarItemsList);
				} 
				// TODO add workflow actions

				else if (!"0".equalsIgnoreCase(workflowId)) {
					// ToolbarItems
					ToolbarItemsList = getoolbarItemsWorkflow();

					// TODO if the customer does not have a permission for end or reject we move it as the below

					Map<String, String> workflowPermissions = getWorkflowActionPermissions(sUserCode);
					String workflowEnd = workflowPermissions.get("WORKFLOW_END");
					String workflowReject = workflowPermissions.get("WORKFLOW_REJECT");
					
//					 System.err.println("workflowEnd = " + workflowEnd);
//					 System.err.println("workflowReject = " + workflowReject);
					
					if (!"true".equalsIgnoreCase(workflowEnd)) {
						ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("End_Workflow"));
					}

					if (!"true".equalsIgnoreCase(workflowReject)) {
						ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Reject_Workflow"));
					}
					
					// System.err.println("ToolbarItemsList.isEmpty() " + ToolbarItemsList.isEmpty());
					
					// Integer ctsUserId = Integer.valueOf(CurrentCTSPreferences.getCtsUserId());
					// Integer ctsP_CTSDEPARTMENT_IDId = Integer.valueOf(CurrentCTSPreferences.getDefaultDepartmentByUser(ctsUserId));
					
					// ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Reject"));
					// ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Complete"));
				}
				
				else if (isClosed.equals("1")) {
					// ToolbarItems
					ToolbarItemsList = getoolbarItemsCC();
					
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("CustomizeTransfer"));
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Transfer"));
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Reject"));
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Complete"));
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Recall"));
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Redirect"));
					// controlListVO.setCustomToolbarItems(null);
					// controlListVO.setToolbarItems(ToolbarItemsList);
					// List<HashMap> customToolbarItemsList =
					// getCustomToolbarItems(language);
					// customToolbarItemsList = getCustomToolbarItems(language);
				} else if (isSent.equals("1")) {
					// ToolbarItems
					
					ToolbarItemsList = getoolbarItemsCC();
					
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("CustomizeTransfer"));
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Transfer"));
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Reject"));
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Complete"));

					
					// controlListVO.setCustomToolbarItems(null);
					// controlListVO.setToolbarItems(ToolbarItemsList);
					// List<HashMap> customToolbarItemsList =
					// getCustomToolbarItems(language);
					// customToolbarItemsList = getCustomToolbarItems(language);
				} else if (IsCC) {
					ToolbarItemsList = getoolbarItemsCC();
//					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("CustomizeTransfer"));
//					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Transfer"));
//					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Recall"));
//					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Redirect"));
//					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Reject"));
					
				} else {
					
					ToolbarItemsList = getoolbarItems();
					if (acceptedBy != null && !acceptedBy.isEmpty())
						ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Reject"));
						ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Recall"));
						ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Redirect"));
				}
				// Correspondence
				// controlListVO.setCustomToolbarItems(customToolbarItemsList);
				HashMap additionGridInfo = new HashMap();
				if (typeMap.get("Status").toString()
						.compareToIgnoreCase(correspondenceStatus.SENT.toString()) == 0){
					additionGridInfo.put("Label", clsStaticData.transKeyWord("TRANSFER_RECIPIENT_AR", language.toUpperCase()));
					additionGridInfo.put("Value", transferToDeptAr);
					gridInfoList.add(additionGridInfo);
				}
				additionGridInfo = new HashMap();
				additionGridInfo.put("Label", clsStaticData.transKeyWord("Transfer_date", language.toUpperCase()));
				additionGridInfo.put("Value", transferDateHijri);
				gridInfoList.add(additionGridInfo);
				if (typeMap.get("Status").toString()
						.compareToIgnoreCase(correspondenceStatus.INBOX.toString()) == 0){
				//additionGridInfo = new HashMap();
				//additionGridInfo.put("Label", "����� �������");
				//additionGridInfo.put("Value", creationDateHijri + "   " + "����� ������� " + elapsedTimeSinceCreation);
				//gridInfoList.add(additionGridInfo);
				if (IsCC){
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Recall"));
					ToolbarItemsList.removeIf(entries -> entries.get("Name").equals("Redirect"));
				}
				}

				controlListVO.setCustomToolbarItems(null);
				controlListVO.setToolbarItems(ToolbarItemsList);
				HashMap correspHashMap = new HashMap();
				correspHashMap.put("ClickableLock", true);
				correspHashMap.put("ControlList", controlListVO);
				correspHashMap.put("CorrespondenceId", folderId);
				correspHashMap.put("GridInfo", gridInfoList);
				correspHashMap.put("IsCC", IsCC);
				correspHashMap.put("IsHighPriority", true);
				correspHashMap.put("IsLocked", isLocked);
				correspHashMap.put("IsNew", isNew);
				correspHashMap.put("Metadata", gridInfoList);
				correspHashMap.put("ShowLock", false);
				correspHashMap.put("Status", 0);
				correspHashMap.put("ThumbnailUrl", null);
				correspHashMap.put("TransferId", transferId);
				correspHashMap.put("Type", transType);
				correspHashMap.put("PriorityId", priorityID);
				correspHashMap.put("PrivacyId", PrivacyId);
				correspHashMap.put("CategoryId", inboxId);
				correspHashMap.put("FromUser", fromUser);
				correspHashMap.put("IsTransferredToContact", false);
				correspHashMap.put("LockedBy", lockedBy);
				correspondences.add(correspHashMap);
//				if (nextDocument != null){
//					correspHashMap.put("nextTransferId",nextDocument.getStringAttribute("TRANSFER_ID", ""));
//					correspHashMap.put("nextFolderId",nextDocument.getStringAttribute("FOLDER_ID", ""));
//				}else
//				{
//					correspHashMap.put("nextTransferId","");
//					correspHashMap.put("nextFolderId","");
//				}
//				if (prevDocument != null){
//					correspHashMap.put("previousTransferId",prevDocument.getStringAttribute("TRANSFER_ID", ""));
//					correspHashMap.put("previousFolderId",prevDocument.getStringAttribute("FOLDER_ID", ""));
//				}else{
//					correspHashMap.put("previousTransferId","");
//					correspHashMap.put("previousFolderId","");
//				}

				correspHashMap.put("nextTransferId", f.getStringAttribute("TRANSFER_ID_NEXT", ""));

				correspHashMap.put("previousTransferId", f.getStringAttribute("TRANSFER_ID_PREV", ""));
				correspHashMap.put("previousFolderId", f.getStringAttribute("DOCUMENT_ID_PREV", ""));
				correspHashMap.put("nextFolderId", f.getStringAttribute("DOCUMENT_ID_NEXT", ""));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return correspondences;
	}

	private Map<String, String> getWorkflowActionPermissions(String sUserCode) {
		String sqlDefaultDepartment = "SELECT DEFAULT_DEPARTMENT FROM CTS_PREFERENCES WHERE USER_NAME = '"
				+ sUserCode + "'";
		// System.out.println("sqlDefaultDepartment = " + sqlDefaultDepartment);
		String defaultDepartment = SqlTool.selectOneString("CTS", sqlDefaultDepartment);
		Map<String, String> data = new HashMap<>();
		String sqlRoles = "SELECT ISNULL(WORKFLOW_END, 'false') AS WORKFLOW_END, ISNULL(WORKFLOW_REJECT, 'false') AS WORKFLOW_REJECT"
				+ " FROM CSUSERROLES WHERE ROLEKEY = " + defaultDepartment
				+ " AND USERKEY = (SELECT DKEY FROM CSUSER WHERE USERCODE = '" + sUserCode + "')";
		// System.out.println("sqlRoles = " + sqlRoles);
		SqlTool.selectOneRecordToMap("dPortal", sqlRoles, data);
		return data;
	}
	
	//changed by mahmoud abdelsattar for new IPAD
	public ObjectList<FolderTransfer> getCorrespondences(String filter, String index, String pageSize, String inboxId,String additionalFilter)
			throws Exception {

		int intIndex = Integer.parseInt(index);
		int intPageSize = Integer.parseInt(pageSize);
		intPageSize = intIndex + intPageSize;
		String tablename = "";
		CTSObjectsFactory<FolderTransfer> fct = new CTSObjectsFactory<FolderTransfer>(FolderTransfer.class,
				FolderTransfer.Table.TableName);
		intIndex++;
		if (intPageSize == 0) {
			intPageSize++;
		}
		// String sql = "SELECT t.*,rownum FROM (select rownum as
		// rn,"+FolderTransfer.Table.TRANSFER_TYPE+","+FolderTransfer.Table.FOLDERCODE+","+FolderTransfer.Table.TRASNFERCODE+","+FolderTransfer.Table.LABEL+","+FolderTransfer.Table.TRANSFER_SUBJECT+","+FolderTransfer.Table.TRANSFER_FROM+","+FolderTransfer.Table.REFERENCE_NUMBER+"
		// from " + FolderTransfer.Table.TableName + " WHERE " + filter+"order
		// by "+FolderTransfer.Table.FOLDERCODE+" desc ) t ";//between
		// "+intIndex+" and "+intPageSize;
		// if(inboxId.equals("10") || inboxId.equals("11") )
		tablename = "CTS_FOLDER_TRANSFER_INBOX";
		// else
		// tablename = "CTS_FOLDER_TRANSFER_IPAD_INBOX";
			if("1".equalsIgnoreCase(additionalFilter)){
				additionalFilter = " t.priority DESC ";
			}else if("2".equalsIgnoreCase(additionalFilter)){
				additionalFilter=FolderTransfer.Table.TRANSFER_DATE+" desc ";
			}else if("3".equalsIgnoreCase(additionalFilter)){
				additionalFilter=FolderTransfer.Table.TRANSFER_DATE+" ASC ";
			}else{
				additionalFilter=FolderTransfer.Table.TRANSFER_DATE+" desc ";
			}
		
			
		String sql = "select * from ( " 
	    		+ " select row_number() over (ORDER BY t.TRANSFER_DATE  desc ) line_number,"
	    		+ " LAG(transfer_id, 1, 0) OVER (ORDER BY transfer_id desc ) AS TRANSFER_ID_PREV , "
	            + " Lead(transfer_id, 1, 0) OVER (ORDER BY transfer_id desc ) AS TRANSFER_ID_NEXT ,"
	            + " LAG(FOLDER_ID, 1, 0) OVER (ORDER BY transfer_id desc ) AS DOCUMENT_ID_PREV ,"
	            + " Lead(FOLDER_ID, 1, 0) OVER (ORDER BY transfer_id desc ) AS DOCUMENT_ID_NEXT"
	    		+ " ,t.* from "+ tablename +" t where "+filter + " " +  " "
//	    		+ " and  (closedby_id  is null or closedby_id <> 'null') "
	    	//	+ " order by "+ additionalFilter +" ) "//between "+intIndex+" and "+intPageSize;
	    	+ "  )ss "
	    		+ " where line_number between "+intIndex+" and "+intPageSize;
	        System.out.println("\n\n\n\n\n\n query"+sql+"\n\n\n\n");
			return fct.list(sql);
		
		
		
		
		
		
//		String sql = "select * from " + tablename + " where " + filter + " order by "
//				+ FolderTransfer.Table.TRANSFER_DATE 
//				+ " desc  ";// between
																	// "+intIndex+"
																	// and
																	// "+intPageSize;
//		System.out.println("\n\n\n\n\n\n query" + sql + "\n\n\n\n");
//		return fct.list(sql);
	}

	@SuppressWarnings("rawtypes")
	public List<HashMap> getCustomToolbarItems(String language) {
		List<HashMap> customToolbarItemslist = new ArrayList<HashMap>();
		HashMap customToolbarHashMap = new HashMap();
		try {
			customToolbarHashMap.put("Children", null);
			customToolbarHashMap.put("Display", true);
			customToolbarHashMap.put("Label", clsStaticData.transKeyWord("Close", language.toUpperCase()));
			customToolbarHashMap.put("QuickAction", true);
			customToolbarHashMap.put("ReturnHome", true);
			customToolbarHashMap.put("ShowPopup", true);
			customToolbarHashMap.put("ShowInOfflineMode", false);
			customToolbarHashMap.put("Name", "Complete");
			customToolbarItemslist.add(customToolbarHashMap);
			customToolbarHashMap = new HashMap();

			/*
			 * customToolbarHashMap.put("Children" , null);
			 * customToolbarHashMap.put("Display" , true);
			 * customToolbarHashMap.put("Label" ,
			 * clsStaticData.transKeyWord("Follow Up",language.toUpperCase()));
			 * customToolbarHashMap.put("QuickAction" , false);
			 * customToolbarHashMap.put("ReturnHome" , true);
			 * customToolbarHashMap.put("ShowPopup" , false);
			 * customToolbarHashMap.put("Name" ,"Followup");
			 * customToolbarItemslist.add(customToolbarHashMap);
			 * customToolbarHashMap = new HashMap();
			 * 
			 * customToolbarHashMap.put("Children" , null);
			 * customToolbarHashMap.put("Display" , true);
			 * customToolbarHashMap.put("Label" ,
			 * clsStaticData.transKeyWord("onHold",language.toUpperCase()));
			 * customToolbarHashMap.put("QuickAction" , false);
			 * customToolbarHashMap.put("ReturnHome" , true);
			 * customToolbarHashMap.put("ShowPopup" , true);
			 * customToolbarHashMap.put("Name" ,"onHold");
			 * customToolbarItemslist.add(customToolbarHashMap);
			 * customToolbarHashMap = new HashMap();
			 */
			/*
			 * customToolbarHashMap.put("Children" , null);
			 * customToolbarHashMap.put("Display" , true);
			 * customToolbarHashMap.put("Label" ,
			 * clsStaticData.transKeyWord("Dismiss",language.toUpperCase()));
			 * customToolbarHashMap.put("QuickAction" , true);
			 * customToolbarHashMap.put("ReturnHome" , true);
			 * customToolbarHashMap.put("ShowPopup" , true);
			 * customToolbarHashMap.put("Name" , "Dismiss");
			 * customToolbarItemslist.add(customToolbarHashMap);
			 */
		} catch (Exception e) {
			e.printStackTrace();
		}
		return customToolbarItemslist;
	}

	@SuppressWarnings("rawtypes")
	private List<HashMap> getCustomToolbarItemsCC(String language) {
		List<HashMap> customToolbarItemslist = new ArrayList<HashMap>();
		HashMap customToolbarHashMap = new HashMap();
		try {
			customToolbarHashMap.put("Children", null);
			customToolbarHashMap.put("Display", true);
			customToolbarHashMap.put("Label", clsStaticData.transKeyWord("Complete", language.toUpperCase()));
			customToolbarHashMap.put("QuickAction", true);
			customToolbarHashMap.put("ReturnHome", true);
			customToolbarHashMap.put("ShowPopup", true);
			customToolbarHashMap.put("Name", "Complete");
			customToolbarItemslist.add(customToolbarHashMap);

			customToolbarHashMap = new HashMap();
			customToolbarHashMap.put("Children", null);
			customToolbarHashMap.put("Display", true);
			customToolbarHashMap.put("Label", clsStaticData.transKeyWord("ActionsLog", language.toUpperCase()));
			customToolbarHashMap.put("QuickAction", true);
			customToolbarHashMap.put("ReturnHome", true);
			customToolbarHashMap.put("ShowPopup", true);
			customToolbarHashMap.put("Name", "ActionsLog");
			customToolbarItemslist.add(customToolbarHashMap);
			customToolbarHashMap = new HashMap();

			// customToolbarHashMap.put("Children" , null);
			// customToolbarHashMap.put("Display" , true);
			// customToolbarHashMap.put("Label" ,
			// clsStaticData.transKeyWord("Dismiss",language.toUpperCase()));
			// customToolbarHashMap.put("QuickAction" , true);
			// customToolbarHashMap.put("ReturnHome" , true);
			// customToolbarHashMap.put("ShowPopup" , true);
			// customToolbarHashMap.put("Name" , "Dismiss");
			// customToolbarItemslist.add(customToolbarHashMap);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return customToolbarItemslist;
	}
	

	@SuppressWarnings("rawtypes")
	public List<HashMap> getoolbarItemsDraft() throws Exception {
		List<HashMap> toolbarItemsList = new ArrayList<HashMap>();
		HashMap toolbarHashMap = null;
		List<HashMap> toolbarItemsListChi = new ArrayList<HashMap>();
		HashMap toolbarHashMapChi = null;
		HashMap controlHashMap = null;

		// XML CTSMobileConfig Param
		String param = clsStaticData.getServiceParamValue("ctsc", "CTSMobileConfigDraft", "");
		Template template = new Template();
		// param = template.fillESVariables(param);
		List<Element> eltRoot = new clsJDOM(param).getRootElement().getChildren();
		List<Element> eltChildName = null;
		String name = null;
		String children = null;
		String label = null;
		HashMap childrenInput = null;
		String nameChildren = null;
		Boolean display;
		Boolean quickAction;
		Boolean showInOfflineMode;
		try {
			for (Element eltAction : eltRoot) {
				childrenInput = null;
				toolbarHashMap = new HashMap();
				name = eltAction.getAttributeValue("Name");
				children = eltAction.getAttributeValue("Children");
				if (children.equals("true")) {
					controlHashMap = new HashMap();
					controlHashMap.put("CustomToolbarItems", null);
					eltChildName = eltAction.getChildren("NODE");
					for (Element eltNames : eltChildName) {
						toolbarHashMapChi = new HashMap();
						nameChildren = eltNames.getAttributeValue("Name");
						children = eltAction.getAttributeValue("Children");
						display = Boolean.valueOf(eltAction.getAttributeValue("Display"));
						label = eltAction.getAttributeValue("Label");
						quickAction = Boolean.valueOf(eltNames.getAttributeValue("QuickAction"));
						showInOfflineMode = Boolean.valueOf(eltNames.getAttributeValue("ShowInOfflineMode"));
						toolbarHashMapChi.put("Children", null);
						toolbarHashMapChi.put("Display", display);
						toolbarHashMapChi.put("Label", label);
						toolbarHashMapChi.put("Name", nameChildren);
						toolbarHashMapChi.put("QuickAction", quickAction);
						// toolbarHashMapChi.put("ShowInOfflineMode" ,
						// showInOfflineMode);
						toolbarItemsListChi.add(toolbarHashMapChi);
						controlHashMap.put("ToolbarItems", toolbarItemsListChi);
						childrenInput = controlHashMap;
					}
				}
				display = Boolean.valueOf(eltAction.getAttributeValue("Display"));
				label = eltAction.getAttributeValue("Label");
				quickAction = Boolean.valueOf(eltAction.getAttributeValue("QuickAction"));
				showInOfflineMode = Boolean.valueOf(eltAction.getAttributeValue("ShowInOfflineMode"));
				toolbarHashMap.put("Children", childrenInput);
				toolbarHashMap.put("Display", display);
				toolbarHashMap.put("Label", label);
				toolbarHashMap.put("Name", name);
				toolbarHashMap.put("QuickAction", quickAction);
				// toolbarHashMap.put("ShowInOfflineMode" , showInOfflineMode);
				toolbarItemsList.add(toolbarHashMap);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return toolbarItemsList;
	}

	@SuppressWarnings("rawtypes")
	public List<HashMap> getoolbarItems() throws Exception {
		List<HashMap> toolbarItemsList = new ArrayList<HashMap>();
		HashMap toolbarHashMap = null;
		List<HashMap> toolbarItemsListChi = new ArrayList<HashMap>();
		HashMap toolbarHashMapChi = null;
		HashMap controlHashMap = null;

		// XML CTSMobileConfig Param
		String param = clsStaticData.getServiceParamValue("ctsc", "CTSMobileConfig", "");
		Template template = new Template();
		// param = template.fillESVariables(param);
		List<Element> eltRoot = new clsJDOM(param).getRootElement().getChildren();
		List<Element> eltChildName = null;
		String name = null;
		String children = null;
		String label = null;
		String icon = null;
		HashMap childrenInput = null;
		String nameChildren = null;
		Boolean display;
		Boolean quickAction;
		String imageUrl = "";
		Boolean showInOfflineMode;
		try {
			for (Element eltAction : eltRoot) {
				childrenInput = null;
				toolbarHashMap = new HashMap();
				name = eltAction.getAttributeValue("Name");
				children = eltAction.getAttributeValue("Children");
				if (children.equals("true")) {
					controlHashMap = new HashMap();
					controlHashMap.put("CustomToolbarItems", null);
					eltChildName = eltAction.getChildren("NODE");
					for (Element eltNames : eltChildName) {
						toolbarHashMapChi = new HashMap();
						nameChildren = eltNames.getAttributeValue("Name");
						children = eltAction.getAttributeValue("Children");
						display = Boolean.valueOf(eltAction.getAttributeValue("Display"));
						label = eltAction.getAttributeValue("Label");
						quickAction = Boolean.valueOf(eltNames.getAttributeValue("QuickAction"));
						showInOfflineMode = Boolean.valueOf(eltNames.getAttributeValue("ShowInOfflineMode"));
						toolbarHashMapChi.put("Children", null);
						toolbarHashMapChi.put("Display", display);
						toolbarHashMapChi.put("Label", label);
						toolbarHashMapChi.put("Name", nameChildren);
						toolbarHashMapChi.put("QuickAction", quickAction);
						// toolbarHashMapChi.put("ShowInOfflineMode" ,
						// showInOfflineMode);
						toolbarItemsListChi.add(toolbarHashMapChi);
						controlHashMap.put("ToolbarItems", toolbarItemsListChi);
						childrenInput = controlHashMap;
					}
				}
				display = Boolean.valueOf(eltAction.getAttributeValue("Display"));
				label = eltAction.getAttributeValue("Label");
				quickAction = Boolean.valueOf(eltAction.getAttributeValue("QuickAction"));
				// icon = eltAction.getAttributeValue("icon");
				//
				// if (icon != null && !icon.equalsIgnoreCase("") &&
				// !icon.isEmpty()){
				// String filePath = clsStaticData.getContextPath()+ icon;
				// imageUrl = base64Image(filePath);
				// }
				//
				// toolbarHashMap.put("ImageUrl", imageUrl);
				showInOfflineMode = Boolean.valueOf(eltAction.getAttributeValue("ShowInOfflineMode"));
				toolbarHashMap.put("Children", childrenInput);
				toolbarHashMap.put("Display", display);
				toolbarHashMap.put("Label", label);
				toolbarHashMap.put("Name", name);
				toolbarHashMap.put("QuickAction", quickAction);
				// toolbarHashMap.put("ShowInOfflineMode" , showInOfflineMode);
				toolbarItemsList.add(toolbarHashMap);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return toolbarItemsList;
	}
	
	public List<HashMap> getoolbarItemsWorkflow() throws Exception {
		List<HashMap> toolbarItemsList = new ArrayList<HashMap>();
		HashMap toolbarHashMap = null;
		List<HashMap> toolbarItemsListChi = new ArrayList<HashMap>();
		HashMap toolbarHashMapChi = null;
		HashMap controlHashMap = null;
		String param = clsStaticData.getServiceParamValue("ctsc", "CTSMobileWorkflowConfig", "");
		Template template = new Template();
		List<Element> eltRoot = new clsJDOM(param).getRootElement().getChildren();
		List<Element> eltChildName = null;
		String name = null;
		String children = null;
		String label = null;
		String icon = null;
		HashMap childrenInput = null;
		String nameChildren = null;
		Boolean display;
		Boolean quickAction;
		String imageUrl = "";
		Boolean showInOfflineMode;
		try {
			for (Element eltAction : eltRoot) {
				childrenInput = null;
				toolbarHashMap = new HashMap();
				name = eltAction.getAttributeValue("Name");
				children = eltAction.getAttributeValue("Children");
				display = Boolean.valueOf(eltAction.getAttributeValue("Display"));
				label = eltAction.getAttributeValue("Label");
				quickAction = Boolean.valueOf(eltAction.getAttributeValue("QuickAction"));
				showInOfflineMode = Boolean.valueOf(eltAction.getAttributeValue("ShowInOfflineMode"));
				toolbarHashMap.put("Children", childrenInput);
				toolbarHashMap.put("Display", display);
				toolbarHashMap.put("Label", label);
				toolbarHashMap.put("Name", name);
				toolbarHashMap.put("QuickAction", quickAction);
				toolbarItemsList.add(toolbarHashMap);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return toolbarItemsList;
	}
	
	public List<HashMap> getoolbarItemsCC() throws Exception {
		List<HashMap> toolbarItemsList = new ArrayList<HashMap>();
		HashMap toolbarHashMap = null;
		List<HashMap> toolbarItemsListChi = new ArrayList<HashMap>();
		HashMap toolbarHashMapChi = null;
		HashMap controlHashMap = null;

		// XML CTSMobileConfig Param
		String param = clsStaticData.getServiceParamValue("ctsc", "CTSMobileConfig", "");
		Template template = new Template();
		// param = template.fillESVariables(param);
		List<Element> eltRoot = new clsJDOM(param).getRootElement().getChildren();
		List<Element> eltChildName = null;
		String name = null;
		String children = null;
		String label = null;
		String icon = null;
		HashMap childrenInput = null;
		String nameChildren = null;
		Boolean display;
		Boolean quickAction;
		String imageUrl = "";
		Boolean showInOfflineMode;
		try {
			for (Element eltAction : eltRoot) {
				childrenInput = null;
				toolbarHashMap = new HashMap();
				name = eltAction.getAttributeValue("Name");
				children = eltAction.getAttributeValue("Children");
				if (children.equals("true")) {
					controlHashMap = new HashMap();
					controlHashMap.put("CustomToolbarItems", null);
					eltChildName = eltAction.getChildren("NODE");
					for (Element eltNames : eltChildName) {
						toolbarHashMapChi = new HashMap();
						nameChildren = eltNames.getAttributeValue("Name");
						if (nameChildren.equalsIgnoreCase("AddNew"))
							continue;
						children = eltAction.getAttributeValue("Children");
						display = Boolean.valueOf(eltAction.getAttributeValue("Display"));
						label = eltAction.getAttributeValue("Label");
						quickAction = Boolean.valueOf(eltNames.getAttributeValue("QuickAction"));
						showInOfflineMode = Boolean.valueOf(eltNames.getAttributeValue("ShowInOfflineMode"));
						toolbarHashMapChi.put("Children", null);
						toolbarHashMapChi.put("Display", display);
						toolbarHashMapChi.put("Label", label);
						toolbarHashMapChi.put("Name", nameChildren);
						toolbarHashMapChi.put("QuickAction", quickAction);
						// toolbarHashMapChi.put("ShowInOfflineMode" ,
						// showInOfflineMode);
						toolbarItemsListChi.add(toolbarHashMapChi);
						controlHashMap.put("ToolbarItems", toolbarItemsListChi);
						childrenInput = controlHashMap;
					}
				}
				display = Boolean.valueOf(eltAction.getAttributeValue("Display"));
				label = eltAction.getAttributeValue("Label");
				quickAction = Boolean.valueOf(eltAction.getAttributeValue("QuickAction"));
				// icon = eltAction.getAttributeValue("icon");
				//
				// if (icon != null && !icon.equalsIgnoreCase("") &&
				// !icon.isEmpty()){
				// String filePath = clsStaticData.getContextPath()+ icon;
				// imageUrl = base64Image(filePath);
				// }
				//
				// toolbarHashMap.put("ImageUrl", imageUrl);
				showInOfflineMode = Boolean.valueOf(eltAction.getAttributeValue("ShowInOfflineMode"));
				toolbarHashMap.put("Children", childrenInput);
				toolbarHashMap.put("Display", display);
				toolbarHashMap.put("Label", label);
				toolbarHashMap.put("Name", name);
				toolbarHashMap.put("QuickAction", quickAction);
				// toolbarHashMap.put("ShowInOfflineMode" , showInOfflineMode);
				toolbarItemsList.add(toolbarHashMap);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return toolbarItemsList;
	}
	//changed by mahmoud abdelsattar for new IPAD
	private String base64Image(String imagePath) throws Exception {
		File f = new File(imagePath);
		BufferedImage image = ImageIO.read(f);
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "png", baos);
		baos.flush();
		byte[] imageInByte = baos.toByteArray();
		baos.close();
		return Base64Utils.encode(imageInByte);
	}

	@SuppressWarnings("rawtypes")
//	public List<HashMap> getoolbarItemsCC() throws Exception {
//		List<HashMap> toolbarItemsList = new ArrayList<HashMap>();
//		HashMap toolbarHashMap = null;
//		List<HashMap> toolbarItemsListChi = new ArrayList<HashMap>();
//		HashMap toolbarHashMapChi = null;
//		HashMap controlHashMap = null;
//		HashMap childrenInput = null;
//
//		// XML CTSMobileConfig Param
//
//		try {
//			toolbarHashMap = new HashMap();
//			toolbarHashMap.put("Children", null);
//			toolbarHashMap.put("Display", true);
//			toolbarHashMap.put("Label", "");
//			toolbarHashMap.put("Name", "MetaData");
//			toolbarHashMap.put("QuickAction", false);
//			toolbarHashMap.put("ShowInOfflineMode", true);
//			///////////////////////////////////////////////
//			toolbarItemsList.add(toolbarHashMap);
//
//			toolbarHashMap = new HashMap();
//			controlHashMap = new HashMap();
//			controlHashMap.put("CustomToolbarItems", null);
//			// begin of the loop
//			toolbarHashMapChi = new HashMap();
//			toolbarHashMapChi.put("Children", null);
//			toolbarHashMapChi.put("Display", true);
//			toolbarHashMapChi.put("Label", "");
//			toolbarHashMapChi.put("Name", "ShowAttachments");
//			toolbarHashMapChi.put("QuickAction", false);
//			toolbarHashMapChi.put("ShowInOfflineMode", true);
//			toolbarItemsListChi.add(toolbarHashMapChi);
//			controlHashMap.put("ToolbarItems", toolbarItemsListChi);
//			childrenInput = controlHashMap;
//
//			toolbarHashMap = new HashMap();
//			toolbarHashMap.put("RChildren", childrenInput);
//			toolbarHashMap.put("Display", true);
//			toolbarHashMap.put("Label", "");
//			toolbarHashMap.put("Name", "Attachments");
//			toolbarHashMap.put("QuickAction", false);
//			toolbarHashMap.put("ShowInOfflineMode", true);
//			toolbarItemsList.add(toolbarHashMap);
//			///////////////////////////////////////////////
//
//			toolbarHashMap = new HashMap();
//			toolbarHashMap.put("Children", null);
//			toolbarHashMap.put("Display", true);
//			toolbarHashMap.put("Label", "");
//			toolbarHashMap.put("Name", "Dismiss");
//			toolbarHashMap.put("QuickAction", true);
//			toolbarHashMap.put("ShowInOfflineMode", false);
//			///////////////////////////////////////////////
//			toolbarItemsList.add(toolbarHashMap);
//
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return toolbarItemsList;
//	}

	/*
	 * public int getTotalCorrespondences(String sUserCode, String inboxId) {
	 * DBUtil db = null; String sql = null; ResultSet rs = null; try { db = new
	 * DBUtil(clsStaticData.getServiceParamValue(serviceList.strCTSEXT,
	 * "CTSEXTDBNAME", "")); sql =
	 * "select count(*) total from cts_folder_transfer where typye = 'inbox'"
	 * 
	 * }catch(Exception e) { e.printStackTrace(); } }
	 */
	public String getDepartments(String userCode) throws Exception {
		StringBuffer strBufRoles = new StringBuffer();
		ObjectList<RoleOrg> departments = CurrentCTSPreferences.getUserDepartements(userCode);
		for (int i = 0; i < departments.size(); i++) {
			strBufRoles.append("'");
			strBufRoles.append(departments.get(i).getRoleName().toString());
			strBufRoles.append("'");
			if (i != departments.size() - 1) {
				strBufRoles.append(",");
			}
		}
		return strBufRoles.toString();
	}

	public static String getFieldToTranslate(String field) {
		String retVal = field;

		switch (StringUtils.upperCase(field)) {
		case "TRANSFER_SUBJECT":
			retVal = "Direction";
			break;

		default:
			break;
		}

		return retVal;
	}
}
