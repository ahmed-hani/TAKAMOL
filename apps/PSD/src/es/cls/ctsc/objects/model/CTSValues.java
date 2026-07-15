package es.cls.ctsc.objects.model;

import java.sql.ResultSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.constants.CtsStaticData;
import es.cls.constants.LookupBean;
import es.cls.core.db.DBUtil;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.CSROLEVIEW;
import es.cls.ctsc.objects.CTSClassification;
import es.cls.ctsc.objects.CTSDocumentType;
import es.cls.ctsc.objects.CTSExternalOrganization;
import es.cls.ctsc.objects.CTSOtherAttachmentTypes;
import es.cls.ctsc.objects.ClassificationFolder;
import es.cls.ctsc.objects.CreatorId;
import es.cls.ctsc.objects.DeliveryType;
import es.cls.ctsc.objects.DirectResponsible;
import es.cls.ctsc.objects.DocumentIdType;
import es.cls.ctsc.objects.EditedById;
import es.cls.ctsc.objects.FolderPrivacy;
import es.cls.ctsc.objects.FolderType;
import es.cls.ctsc.objects.FollowUpStatus;
import es.cls.ctsc.objects.Instructions;
import es.cls.ctsc.objects.MainSubject;
import es.cls.ctsc.objects.PhysicalRecipient;
import es.cls.ctsc.objects.ServiceSubType;
import es.cls.ctsc.objects.ServiceType;
import es.cls.ctsc.objects.SideFlag;
import es.cls.ctsc.objects.SignedById;
import es.cls.ctsc.objects.SubSubject;
import es.cls.ctsc.objects.TransferPriority;
import es.cls.ctsc.objects.TransferPurpose;
import es.cls.ctsc.objects.TransferStatus;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.preference.CurrentCTSPreferences;

public class CTSValues
{
  private String Text;
  private String TextAr;
  private String Value;
  private String Value2;
  
  public CTSValues() {}
  
  public CTSValues(String text, String textAr, String value)
  {
    this.Text = text;
    this.TextAr = textAr;
    this.Value = value;
  }
  
  public CTSValues(TransferPriority priority)
  {
    String priorityTextEn = "";
    String priorityTextAr = "";
    String priorityText = "";
    String priorityId = "";
    try
    {
      priorityId = priority.getStringAttribute("DKEY", "");
      priorityText = priority.getStringAttribute("PRIORITY_NAME", "");
      priorityTextEn = priority.getStringAttribute("PRIORITY_NAME_EN", "");
      priorityTextAr = priority.getStringAttribute("PRIORITY_NAME_AR", "");
      
      priorityTextEn = (priorityTextEn.isEmpty()) || (priorityTextEn == null) ? priorityText : priorityTextEn;
      priorityTextAr = (priorityTextAr.isEmpty()) || (priorityTextAr == null) ? priorityText : priorityTextAr;
      
      this.Value = priorityId;
      this.Text = priorityText;
      this.TextAr = priorityTextAr;
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public static JSONArray getAllPriorities()
    throws Exception
  {
		JSONArray jsonRet = new JSONArray();
		Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
		if (ctsLookupMap != null && ctsLookupMap.get("PRIORITY") != null) {
			List<LookupBean> cachedLst = ctsLookupMap.get("PRIORITY");
			for (LookupBean lookupBean : cachedLst) {
			    CTSValues ctsValues = new CTSValues(lookupBean.getDescriptionEn(), lookupBean.getDescriptionAr(), String.valueOf(lookupBean.getId()));
				jsonRet.put(CTSUtilities.getJsonObjectData(ctsValues));
			}
		} else {
			List<TransferPriority> listPriorities = TransferPriority.getAllPriorities();
			for (int i = 0; i < listPriorities.size(); i++) {
				jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((TransferPriority) listPriorities.get(i))));
			}
		}
		return jsonRet;
  }
  
  public static JSONArray getAllFollowUpStatusses()
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    List<FollowUpStatus> listFUStatus = FollowUpStatus.getAllFollowUpStatus();
    for (int i = 0; i < listFUStatus.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((FollowUpStatus)listFUStatus.get(i))));
    }
    return jsonRet;
  }
  
  public static JSONArray getInstructionsByUserId(Long userId)
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    List<Instructions> instructionsList = Instructions.getInstructionsByUserId(userId);
    for (int i = 0; i < instructionsList.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((Instructions)instructionsList.get(i))));
    }
    return jsonRet;
  }
  
  public static JSONArray getAllPurposes()
    throws Exception
  {
		JSONArray jsonRet = new JSONArray();
		JSONObject jsonObj = new JSONObject();
		Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
		if (ctsLookupMap != null && ctsLookupMap.get("TRANSFER_PURPOSE") != null) {
			List<LookupBean> cachedLst = ctsLookupMap.get("TRANSFER_PURPOSE");
			for (LookupBean lookupBean : cachedLst) {

				CTSValues ctsValues = new CTSValues(lookupBean.getDescriptionEn(), lookupBean.getDescriptionAr(), String.valueOf(lookupBean.getId()));
				jsonObj = CTSUtilities.getJsonObjectData(ctsValues);
				jsonObj.put("ExtraParams", "null");
				jsonRet.put(jsonObj);
			}
		} else {
			List<TransferPurpose> listPurposes = TransferPurpose.getAllPurposes();
			for (TransferPurpose transferPurpose : listPurposes) {
				jsonObj = CTSUtilities.getJsonObjectData(new CTSValues(transferPurpose));
				jsonObj.put("ExtraParams", "null");
				jsonRet.put(jsonObj);
			}
		}
		
		return jsonRet;
  }
  
  public CTSValues(TransferStatus status)
  {
    String statusTextEn = "";
    String statusTextAr = "";
    String statusId = "";
    try
    {
      statusId = status.getStringAttribute("DKEY", "");
      statusTextEn = status.getStringAttribute("TST_NAME", "");
      statusTextAr = status.getStringAttribute("TST_NAME_AR", "");
      
      this.Value = statusId;
      this.Text = statusTextEn;
      this.TextAr = statusTextAr;
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public static JSONArray getAllStatus()
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    
    List<TransferStatus> listStatus = TransferStatus.getUsedStatusses();
    for (int i = 0; i < listStatus.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((TransferStatus)listStatus.get(i))));
    }
    return jsonRet;
  }
  
  public CTSValues(FolderPrivacy privacy)
  {
    String privacyTextEn = "";
    String privacyTextAr = "";
    String privacyText = "";
    try
    {
      privacyText = privacy.getAttribute("PRIVACY_NAME").toString();
      privacyTextEn = privacy.getAttribute("PRIVACY_NAME_EN").toString();
      privacyTextAr = privacy.getAttribute("PRIVACY_NAME_AR").toString();
      
      this.Text = ((privacyTextEn.isEmpty()) || (privacyTextEn == null) ? privacyText : privacyTextEn);
      this.TextAr = ((privacyTextAr.isEmpty()) || (privacyTextAr == null) ? privacyText : privacyTextAr);
      this.Value = privacy.getAttribute("DKEY").toString();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public static JSONArray getAllPrivacies() throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    List<FolderPrivacy> listPrivacies = FolderPrivacy.getAllPrivacies();
    for (int i = 0; i < listPrivacies.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((FolderPrivacy)listPrivacies.get(i))));
    }
    return jsonRet;
  }
  
  public static JSONArray getAllDirectResponsibles() throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    DBUtil dbUtil = null;
    ResultSet rs  = null;
    try
    {
    	dbUtil     = new DBUtil("CTS");
    	String sql = "SELECT DKEY , RESP_NAME_AR , RESP_NAME_EN FROM CTS_DIRECT_RESPONSIBLE ";
    	rs= dbUtil.execQuery(sql);
    	while(rs.next())
    	{
    		JSONObject obj = new JSONObject();
    		obj.put("TextAr", rs.getString("RESP_NAME_AR"));
    		obj.put("Value", rs.getString("DKEY"));
    		obj.put("Text", rs.getString("RESP_NAME_AR"));
    		jsonRet.put(obj);
    	}
    }
    catch(Exception e)
    {
    	e.printStackTrace();
    }
    finally
    {
    	DBUtil.closeRS(rs);
    	DBUtil.close(dbUtil);
    }
    return jsonRet;
  }
  
  public static JSONArray getAllDeliveryTypes() throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<DeliveryType> listDeliveryTypes = DeliveryType.getAllDeliveryTypes();
	  for (int i = 0; i < listDeliveryTypes.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((DeliveryType)listDeliveryTypes.get(i))));
	  }
	  return jsonRet;
  }
  
  public static JSONArray getAllPhysicalRecipients() throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<PhysicalRecipient> listPhysicalRecipients = PhysicalRecipient.getAllPhysicalRecipients();
	  for (int i = 0; i < listPhysicalRecipients.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((PhysicalRecipient)listPhysicalRecipients.get(i))));
	  }
	  return jsonRet;
  }
  
  public static JSONArray getAllSideFlag() throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<SideFlag> listSideFlag = SideFlag.getAllSideFlags();
	  for (int i = 0; i < listSideFlag.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((SideFlag)listSideFlag.get(i))));
	  }
	  return jsonRet;
  }

public static JSONArray getAllServiceSubTypes() throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    List<ServiceSubType> listServiceSubTypes = ServiceSubType.getAllServiceSubTypes();
    for (int i = 0; i < listServiceSubTypes.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((ServiceSubType)listServiceSubTypes.get(i))));
    }
    return jsonRet;
  }

public static JSONArray getAllServiceTypes() throws Exception
{
  JSONArray jsonRet = new JSONArray();
  List<ServiceType> listServiceTypes = ServiceType.getAllServiceTypes();
  for (int i = 0; i < listServiceTypes.size(); i++) {
    jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((ServiceType)listServiceTypes.get(i))));
  }
  return jsonRet;
}


public static JSONArray getAllAttachmentServiceTypes() throws Exception
{
  JSONArray jsonRet = new JSONArray();
  List<ServiceType> listServiceTypes = ServiceType.getAllAttachmentServiceTypes();
  for (int i = 0; i < listServiceTypes.size(); i++) {
    jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((ServiceType)listServiceTypes.get(i))));
  }
  return jsonRet;
}


public static JSONArray getAllCsRoles() throws Exception
{
  JSONArray jsonRet = new JSONArray();
  List<CSROLEVIEW> csroles = CSROLEVIEW.getAllCsRoles();
  for (int i = 0; i < csroles.size(); i++) {
    jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues(csroles.get(i))));
  }
  return jsonRet;
}

public static JSONArray getAllExternalOrganizations() throws Exception
{
  JSONArray jsonRet = new JSONArray();
  List<CTSExternalOrganization> ctsExternalOrganizations = CTSExternalOrganization.getAllExternalOrganizations();
  for (int i = 0; i < ctsExternalOrganizations.size(); i++) {
    jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((CTSExternalOrganization)ctsExternalOrganizations.get(i))));
  }
  return jsonRet;
}
public static JSONObject getAllExternalOrganizationsByDkey(int dkey) throws Exception
{
	JSONObject jsonRet = new JSONObject();
  List<CTSExternalOrganization> ctsExternalOrganizations = CTSExternalOrganization.getAllExternalOrganizationsByDkey(dkey);
  for (int i = 0; i < ctsExternalOrganizations.size(); i++) {
	  jsonRet= CTSUtilities.getJsonObjectData(new CTSValues((CTSExternalOrganization)ctsExternalOrganizations.get(i)));
  }
  return jsonRet;
}
  
  public static JSONArray getAllIDTypes() throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<DocumentIdType> listIDTypes = DocumentIdType.getAllDocumentIdTypes();
	  for (int i = 0; i < listIDTypes.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((DocumentIdType)listIDTypes.get(i))));
	  }
	  return jsonRet;
  }
  
  public static JSONArray getAllCreatorIds() throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<CreatorId> listCreatorIds = CreatorId.getAllCreatorIds();
	  for (int i = 0; i < listCreatorIds.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((CreatorId)listCreatorIds.get(i))));
	  }
	  return jsonRet;
  }
  
  public static JSONArray getAllSignedByIds() throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<SignedById> listSignedByIds = SignedById.getAllSignedByIds();
	  for (int i = 0; i < listSignedByIds.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((SignedById)listSignedByIds.get(i))));
	  }
	  return jsonRet;
  }
  
  public static JSONArray getAllEditedByIds() throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<EditedById> listEditedByIds = EditedById.getAllEditedByIds();
	  for (int i = 0; i < listEditedByIds.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((EditedById)listEditedByIds.get(i))));
	  }
	  return jsonRet;
  }
  
  public static JSONArray getAllFolderType() throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<FolderType> listMainSubjects = FolderType.getAllFolderType();
	  for (int i = 0; i < listMainSubjects.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((FolderType)listMainSubjects.get(i))));
	  }
	  return jsonRet;
  }
  
  public static JSONArray getAllMainSubjects() throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<MainSubject> listMainSubjects = MainSubject.getAllMainSubjects();
	  for (int i = 0; i < listMainSubjects.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((MainSubject)listMainSubjects.get(i))));
	  }
	  return jsonRet;
  }
  
  public static JSONArray getAllClassificationFolders(String agencyId) throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<ClassificationFolder> listClassificationFolders = ClassificationFolder.getAllClassificationFolders(agencyId);
	  for (int i = 0; i < listClassificationFolders.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((ClassificationFolder)listClassificationFolders.get(i))));
	  }
	  return jsonRet;
  }
  
  public static JSONArray getAllSubSubjects() throws Exception
  {
	  JSONArray jsonRet = new JSONArray();
	  List<SubSubject> lisSubSubjects = SubSubject.getAllSubSubjects();
	  for (int i = 0; i < lisSubSubjects.size(); i++) {
		  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((SubSubject)lisSubSubjects.get(i))));
	  }
	  return jsonRet;
  }
  
  public static JSONArray getRequiredPrivacyNames(String requiredPrivacyIds)
  {
    JSONArray jsonRet = null;
    String[] privacyIds = requiredPrivacyIds.split(",");
    try
    {
      jsonRet = new JSONArray();
      for (String privacyId : privacyIds)
      {
        FolderPrivacy folderPrivacy = new FolderPrivacy(privacyId);
        jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues(folderPrivacy)));
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonRet;
  }
  
  public CTSValues(CTSClassification ctsClassification)
  {
    this.Value = ctsClassification.getStringAttribute("DKEY", "");
    this.Text = ctsClassification.getStringAttribute("CLAS_NAME", "");
    this.TextAr = ctsClassification.getStringAttribute("CLAS_NAME_AR", "");
  }
  
  public CTSValues(ServiceType serviceType)
  {
	  this.Value = serviceType.getStringAttribute("SERVICE_ID", "");
	  this.Value2 = serviceType.getStringAttribute("DOCTYPE_ID", "");
	  this.Text = serviceType.getStringAttribute("NAME_AR", "");
	  this.TextAr = serviceType.getStringAttribute("NAME_EN", "");
  }
  
  
  public CTSValues(ServiceSubType serviceSubType)
  {
	  this.Value = serviceSubType.getStringAttribute("DKEY", "");
	  this.Text = serviceSubType.getStringAttribute("NAME_AR", "");
	  this.TextAr = serviceSubType.getStringAttribute("NAME_EN", "");
  }
  
  public CTSValues(DocumentIdType documentIdType)
  {
	  this.Value = documentIdType.getStringAttribute("DKEY", "");
	  this.Text = documentIdType.getStringAttribute("DOC_NAME_EN", "");
	  this.TextAr = documentIdType.getStringAttribute("DOC_NAME_AR", "");
  }
  
  public CTSValues(SideFlag sideFlag)
  {
	  this.Value = sideFlag.getStringAttribute("DKEY", "");
	  this.Text = sideFlag.getStringAttribute("DESCRIPTION_EN", "");
	  this.TextAr = sideFlag.getStringAttribute("DESCRIPTION_AR", "");
  }
  
  public CTSValues(DirectResponsible directResponsible)
  {
	  this.Value = directResponsible.getStringAttribute("DKEY", "");
	  this.Text = directResponsible.getStringAttribute("RESP_NAME_EN", "");
	  this.TextAr = directResponsible.getStringAttribute("RESP_NAME_AR", "");
  }
  
  public CTSValues(DeliveryType deliveryType)
  {
	  this.Value = deliveryType.getStringAttribute("DKEY", "");
	  this.Text = deliveryType.getStringAttribute("DEL_NAME_EN", "");
	  this.TextAr = deliveryType.getStringAttribute("DEL_NAME_AR", "");
  }
  
  public CTSValues(PhysicalRecipient physicalRecipient)
  {
	  this.Value = physicalRecipient.getStringAttribute("DKEY", "");
	  this.Text = physicalRecipient.getStringAttribute("REC_NAME_EN", "");
	  this.TextAr = physicalRecipient.getStringAttribute("REC_NAME_AR", "");
  }
  
  public CTSValues(CreatorId creatorId)
  {
	  this.Value = creatorId.getStringAttribute("DKEY", "");
	  this.Text = creatorId.getStringAttribute("CREATOR_NAME_EN", "");
	  this.TextAr = creatorId.getStringAttribute("CREATOR_NAME_AR", "");
  }
  
  public CTSValues(SignedById signedById)
  {
	  this.Value = signedById.getStringAttribute("DKEY", "");
	  this.Text = signedById.getStringAttribute("SIGN_NAME_EN", "");
	  this.TextAr = signedById.getStringAttribute("SIGN_NAME_AR", "");
  }
  
  public CTSValues(EditedById editedById)
  {
	  this.Value = editedById.getStringAttribute("DKEY", "");
	  this.Text = editedById.getStringAttribute("EDITOR_NAME_EN", "");
	  this.TextAr = editedById.getStringAttribute("EDITOR_NAME_AR", "");
  }
  
  public CTSValues(MainSubject mainSubject)
  {
	  this.Value = mainSubject.getStringAttribute("DKEY", "");
	  this.Text = mainSubject.getStringAttribute("SUBJ_NAME_EN", "");
	  this.TextAr = mainSubject.getStringAttribute("SUBJ_NAME_AR", "");
  }
  
  public CTSValues(FolderType folderType)
  {
	  this.Value = folderType.getStringAttribute("DKEY", "");
	  this.Text = folderType.getStringAttribute("TYPE_NAME", "");
	  this.TextAr = folderType.getStringAttribute("TYPE_NAME_AR", "");
  }
  
  
  public CTSValues(ClassificationFolder classificationFolder)
  {
	  this.Value = classificationFolder.getStringAttribute("DKEY", "");
	  this.Text = classificationFolder.getStringAttribute("DESCRIPTION", "");
	  this.TextAr = classificationFolder.getStringAttribute("DESCRIPTION_AR", "");
  }
  
  public CTSValues(SubSubject subSubject)
  {
	  this.Value = subSubject.getStringAttribute("DKEY", "");
	  this.Text = subSubject.getStringAttribute("SUBJ_NAME_EN", "");
	  this.TextAr = subSubject.getStringAttribute("SUBJ_NAME_AR", "");
  }
  public CTSValues(CSROLEVIEW csroleview)
  {
	  this.Value = csroleview.getStringAttribute("DKEY", "");
	  this.Text = csroleview.getStringAttribute("DESCRIPTION", "");
	  this.TextAr = csroleview.getStringAttribute("DESCRIPTION_AR", "");
  }
  public CTSValues(CTSExternalOrganization ctsExternalOrganization)
  {
	  this.Value = ctsExternalOrganization.getStringAttribute("DKEY", "");
	  this.Text = ctsExternalOrganization.getStringAttribute("ORG_NAME", "");
	  this.TextAr = ctsExternalOrganization.getStringAttribute("ORG_NAME_AR", "");
  }
  
  public static JSONArray getAllClassifications()
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    List<CTSClassification> listClassifications = new CTSClassification().getAllClassifications();
    for (int i = 0; i < listClassifications.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((CTSClassification)listClassifications.get(i))));
    }
    return jsonRet;
  }
  
  public CTSValues(CTSDocumentType ctsDocumentType)
  {
    this.Value = ctsDocumentType.getStringAttribute("SERVICE_ID", "");
    this.Text = ctsDocumentType.getStringAttribute("NAME_EN", "");
    this.TextAr = ctsDocumentType.getStringAttribute("NAME_AR", "");
  }
  
  public static JSONArray getAllDocumentTypes()
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    List<CTSDocumentType> listDocumentTypes = new CTSDocumentType().getAllDocumentTypes();
    for (int i = 0; i < listDocumentTypes.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSValues((CTSDocumentType)listDocumentTypes.get(i))));
    }
    return jsonRet;
  }
  
  public CTSValues(TransferPurpose purpose)
  {
    String purposeTextEn = "";
    String purposeTextAr = "";
    String purposeText = "";
    try
    {
      purposeText = purpose.getAttribute("PURPOSE_NAME").toString();
      purposeTextEn = purpose.getAttribute("PURPOSE_NAME_EN").toString();
      purposeTextAr = purpose.getAttribute("PURPOSE_NAME_AR").toString();
      
      this.Text = ((purposeTextEn.isEmpty()) || (purposeTextEn == null) ? purposeText : purposeTextEn);
      this.TextAr = ((purposeTextAr.isEmpty()) || (purposeTextAr == null) ? purposeText : purposeTextAr);
      this.Value = purpose.getAttribute("DKEY").toString();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public CTSValues(FollowUpStatus FUstatus)
  {
    String statusTextEn = "";
    String statusTextAr = "";
    String statusText = "";
    try
    {
      statusText = FUstatus.getAttribute("STATUSCODE").toString();
      statusTextEn = FUstatus.getAttribute("STATUS").toString();
      statusTextAr = FUstatus.getAttribute("STATUS_AR").toString();
      
      this.Text = ((statusTextEn.isEmpty()) || (statusTextEn == null) ? statusText : statusTextEn);
      this.TextAr = ((statusTextAr.isEmpty()) || (statusTextAr == null) ? statusText : statusTextAr);
      this.Value = FUstatus.getAttribute("DKEY").toString();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public CTSValues(Instructions instructions)
  {
    String instructionName = "";
    String instructionDesc = "";
    try
    {
      instructionName = instructions.getAttribute("INS_NAME").toString();
      instructionDesc = instructions.getAttribute("INS_DESCRIPTION").toString();
      
      this.Text = instructionName;
      
      this.Value = instructions.getAttribute("DKEY").toString();
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public static JSONArray getAllAttachmentTypes()
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    JSONObject jsonObj = new JSONObject();
    List<CTSOtherAttachmentTypes> listAttach = CTSOtherAttachmentTypes.getAllAttachmentTypes();
    for (CTSOtherAttachmentTypes attachmentType : listAttach)
    {
      jsonObj = CTSUtilities.getJsonObjectData(new CTSValues(attachmentType));
      jsonObj.put("ExtraParams", "null");
      jsonRet.put(jsonObj);
    }
    return jsonRet;
  }
  
  public CTSValues(CTSOtherAttachmentTypes attachmentType)
  {
    String attachmentTypeTextAr = "";
    String attachmentTypeText = "";
    String attachmentTypeId = "";
    try
    {
      attachmentTypeId = attachmentType.getStringAttribute("DKEY", "");
      attachmentTypeText = attachmentType.getStringAttribute("OTHERATTACHMENTNAME", "");
      attachmentTypeTextAr = attachmentType.getStringAttribute("OTHERATTACHMENTNAMEAR", "");
      
      attachmentTypeTextAr = (attachmentTypeTextAr.isEmpty()) || (attachmentTypeTextAr == null) ? attachmentTypeText : attachmentTypeTextAr;
      
      this.Value = attachmentTypeId;
      this.Text = attachmentTypeText;
      this.TextAr = attachmentTypeTextAr;
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
  }
  
  public static JSONArray getDepartmentsForUser(String delegateToId)
  {
    JSONArray jsonRet = new JSONArray();
    JSONObject jsonObj = new JSONObject();
    RoleAPI role = null;
    try
    {
      HashMap<String, String> userDepartments = CurrentCTSPreferences.getUserDepartementsRoleAPI(delegateToId);
      for (Entry<String, String> department : userDepartments.entrySet())
      {
        jsonObj = new JSONObject();
        role = new RoleAPI((String)department.getKey());
        jsonObj.put("Value", department.getKey());
        jsonObj.put("Text", role.getRole().getRoleDescr());
        
        String roleNameAR = SqlTool.selectOneString("dPortal", "SELECT DESCRIPTION_AR FROM CSROLE WHERE NAME='" + (String)department.getKey() + "'");
        jsonObj.put("TextAr", roleNameAR);
        jsonRet.put(jsonObj);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonRet;
  }
  
  public static JSONArray getSavedDelegatedDepartmentsForUser(String delegatedId)
  {
    JSONArray jsonRet = new JSONArray();
    JSONObject jsonObj = new JSONObject();
    try
    {
      UserDelegation userDelegation = new UserDelegation(delegatedId);
      String delegatedDepartments = userDelegation.getDelegatedDepartments();
      for (String department : delegatedDepartments.split(","))
      {
        jsonObj = new JSONObject();
        jsonObj.put("Value", department);
        jsonObj.put("Text", department);
        jsonObj.put("TextAr", department);
        jsonRet.put(jsonObj);
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    return jsonRet;
  }
  
  
 
}
