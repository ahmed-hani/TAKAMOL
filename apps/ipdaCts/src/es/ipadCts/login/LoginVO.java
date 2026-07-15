package es.ipadCts.login;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import es.ipadCts.transfer.TransferVO;
public class LoginVO
{
	private String     		   FirstName;
	private String     		   LastName;
	private String     		   ErrorMessage;
	private int	       		   Status;
	private ArrayList<String>  CustomActions;
	private ArrayList<String>  AnnotationsTemplate;
	private CorrespondenceVO   Inbox;
	private String    		   Logo;
	private String    		   ServiceType;
	private String    		   Token;
	private String		       Signature;
	private String		       SignatureId;
	private TransferVO         TransferData;
	private List<HashMap<String, Object>> Sections;
//	private List<HashMap<String, Object>> Recipients;
	private List<HashMap<String, Object>> SearchRecipients;
	private String			   UserDetails;
	private int 			   UserId;
	private String 			   DepartmentName;
	private String             VoiceNoteMaximumDuration;
	private String             VisualTrackingURL;
	private String             UserGctId;
	private String             StructureId;
	private String             InboxesOrder;
	private String             InboxesType;
	private String             BAMUrl;
	private boolean 			   showDelegation;
	private boolean 			   showOffline;
	private boolean 			   showReports;
	private boolean 			   showBAM;
	private String 			   AdvancedSearchString;
	private AdvancedSearchInboxType 	AdvancedSearchInboxType;
	private List<HashMap<String, String>> departmentsList;
	private ArrayList<Object> signatures;
	private HashMap<String, ArrayList<HashMap<String, String>>> AllDynamicImages;
	private boolean 			canPrint;
	private String             trackingReport;
	private String             pdfUrl;


	
	
	public final ArrayList<Object> getSignatures() {
		return signatures;
	}
	public final void setSignatures(ArrayList<Object> signatures) {
		this.signatures = signatures;
	}
	public boolean isShowDelegation() {
		return showDelegation;
	}
	public void setShowDelegation(boolean showDelegation) {
		this.showDelegation = showDelegation;
	}
	public boolean isShowOffline() {
		return showOffline;
	}
	public void setShowOffline(boolean showOffline) {
		this.showOffline = showOffline;
	}
	public boolean isShowReports() {
		return showReports;
	}
	public void setShowReports(boolean showReports) {
		this.showReports = showReports;
	}
	public boolean isShowBAM() {
		return showBAM;
	}
	public void setShowBAM(boolean showBAM) {
		this.showBAM = showBAM;
	}
	public ArrayList<String> getAnnotationsTemplate() {
		return AnnotationsTemplate;
	}
	public void setAnnotationsTemplate(ArrayList<String> annotationsTemplate) {
		AnnotationsTemplate = annotationsTemplate;
	}
	public ArrayList<String> getCustomActions() {
		return CustomActions;
	}
	public void setCustomActions(ArrayList<String> customActions) {
		CustomActions = customActions;
	}
	public String getLogo() {
		return Logo;
	}
	public void setLogo(String logo) {
		Logo = logo;
	}
	public List<HashMap<String, Object>> getSearchRecipients() {
		return SearchRecipients;
	}
	public void setSearchRecipients(List<HashMap<String, Object>> searchRecipients) {
		SearchRecipients = searchRecipients;
	}
//	public String getLogoOnline()
//	{
//		return LogoOnline;
//	}
//	public void setLogoOnline(String logoOnline)
//	{
//		LogoOnline = logoOnline;
//	}
//	public String getLogoOffline()
//	{
//		return LogoOffline;
//	}
//	public void setLogoOffline(String logoOffline)
//	{
//		LogoOffline = logoOffline;
//	}
	public String getDepartmentName()
	{
		return DepartmentName;
	}
	public void setDepartmentName(String departmentName)
	{
		DepartmentName = departmentName;
	}
	public String getUserDetails()
	{
		return UserDetails;
	}
	public void setUserDetails(String userDetails)
	{
		UserDetails = userDetails;
	}
	
	public int getUserId()
	{
		return UserId;
	}
	public void setUserId(int userId)
	{
		UserId = userId;
	}
	public List<HashMap<String, Object>> getSections()
	{
		return Sections;
	}
//	public List<HashMap<String, Object>> getRecipients()
//    {
//        return Recipients;
//    }
	public void setSections(List<HashMap<String, Object>> sections)
	{
		Sections = sections;
	}
	
	

	public List<HashMap<String, String>> getDepartmentsList() {
		return departmentsList;
	}
	public void setDepartmentsList(List<HashMap<String, String>> departmentsList) {
		this.departmentsList = departmentsList;
	}
	//	public void setRecipients(List<HashMap<String, Object>> recipients)
//    {
//        Recipients = recipients;
//    }
	public TransferVO getTransferData()
	{
		return TransferData;
	}
	public void setTransferData(TransferVO transferData)
	{
		TransferData = transferData;
	}
	public String getSignature()
	{
		return Signature;
	}
	public void setSignature(String signature)
	{
		Signature = signature;
	}
	public String getSignatureId()
	{
		return SignatureId;
	}
	public void setSignatureId(String signatureId)
	{
		SignatureId = signatureId;
	}
	public String getServiceType()
	{
		return ServiceType;
	}
	public void setServiceType(String serviceType)
	{
		ServiceType = serviceType;
	}
	public String getToken()
	{
		return Token;
	}
	public void setToken(String token)
	{
		Token = token;
	}
//	public String getLogo()
//	{
//		return Logo;
//	}
//	public void setLogo(String logo)
//	{
//		Logo = logo;
//	}
	public CorrespondenceVO getInbox()
	{
		return Inbox;
	}
	public void setInbox(CorrespondenceVO inbox)
	{
		Inbox = inbox;
	}
	public String getFirstName()
	{
		return FirstName;
	}
	public void setFirstName(String firstName)
	{
		FirstName = firstName;
	}
	public String getLastName()
	{
		return LastName;
	}
	public void setLastName(String lastName)
	{
		LastName = lastName;
	}
	public String getErrorMessage()
	{
		return ErrorMessage;
	}
	public void setErrorMessage(String errorMessage)
	{
		ErrorMessage = errorMessage;
	}
	public int getStatus()
	{
		return Status;
	}
	public void setStatus(int status)
	{
		Status = status;
	}
//	public ArrayList<String> getCustomActions()
//	{
//		return CustomActions;
//	}
//	public void setCustomActions(ArrayList<String> customActions)
//	{
//		CustomActions = customActions;
//	}
	public String getVoiceNoteMaximumDuration() {
		return VoiceNoteMaximumDuration;
	}
	public void setVoiceNoteMaximumDuration(String voiceNoteMaximumDuration) {
		VoiceNoteMaximumDuration = voiceNoteMaximumDuration;
	}
	public String getVisualTrackingURL() {
		return VisualTrackingURL;
	}
	public void setVisualTrackingURL(String visualTrackingURL) {
		VisualTrackingURL = visualTrackingURL;
	}
	public String getUserGctId() {
		return UserGctId;
	}
	public void setUserGctId(String userGctId) {
		UserGctId = userGctId;
	}
	public String getStructureId() {
		return StructureId;
	}
	public void setStructureId(String structureId) {
		StructureId = structureId;
	}
	public String getInboxesOrder() {
		return InboxesOrder;
	}
	public void setInboxesOrder(String inboxesOrder) {
		InboxesOrder = inboxesOrder;
	}
	public String getInboxesType() {
		return InboxesType;
	}
	public void setInboxesType(String inboxesType) {
		InboxesType = inboxesType;
	}
	public String getBAMUrl() {
		return BAMUrl;
	}
	public void setBAMUrl(String bAMUrl) {
		BAMUrl = bAMUrl;
	}
	public String getAdvancedSearchString() {
		return AdvancedSearchString;
	}
	public void setAdvancedSearchString(String advancedSearchString) {
		AdvancedSearchString = advancedSearchString;
	}
	public AdvancedSearchInboxType getAdvancedSearchInboxType() {
		return AdvancedSearchInboxType;
	}
	public void setAdvancedSearchInboxType(AdvancedSearchInboxType advancedSearchInboxType) {
		AdvancedSearchInboxType = advancedSearchInboxType;
	}
	public HashMap<String, ArrayList<HashMap<String, String>>> getAllDynamicImages() {
		return AllDynamicImages;
	}
	public void setAllDynamicImages(HashMap<String, ArrayList<HashMap<String, String>>> allDynamicImages) {
		AllDynamicImages = allDynamicImages;
	}
	public boolean isCanPrint() {
		return canPrint;
	}
	public void setCanPrint(boolean canPrint) {
		this.canPrint = canPrint;
	}

	public String getTrackingReport() {
		return trackingReport;
	}
	public void setTrackingReport(String trackingReport) {
		this.trackingReport = trackingReport;
	}
	public String getPdfUrl() {
		return pdfUrl;
	}
	public void setPdfUrl(String pdfUrl) {
		this.pdfUrl = pdfUrl;
	}
}
