package es.ipadCts.attachment.attachmentBO;

public class AttachmentVO
{
//	private Map Annotations ; 
	private String Annotations ; 
	private int AttachmentId;
	private String FolderId;
	private String TransferId;
	private int DocId;
	private String FileName;
	private boolean IsOriginalMail;
	private String ServerFileInfo;
	private int Status;
	private String URL;
	private String FileSize;
	private String[] SignatureRegionArray = new String[0];
	private String UploadTime = "";
	private String UploadedBy = "";
	private boolean ShowApproveButton;
	private int CsDocId;
	
	

	public String[] getSignatureRegionArray() {
		return SignatureRegionArray;
	}

	public void setSignatureRegionArray(String[] signatureRegionArray) {
		SignatureRegionArray = signatureRegionArray;
	}

	public String getUploadTime() {
		return UploadTime;
	}

	public void setUploadTime(String uploadTime) {
		UploadTime = uploadTime;
	}

	public String getUploadedBy() {
		return UploadedBy;
	}

	public void setUploadedBy(String uploadedBy) {
		UploadedBy = uploadedBy;
	}

	public String getFileSize() {
		return FileSize;
	}

	public void setFileSize(String fileSize) {
		FileSize = fileSize;
	}

	public String getFolderId()
	{
		return FolderId;
	}

	public void setFolderId(String folderId)
	{
		FolderId = folderId;
	}

	public String getTransferId()
	{
		return TransferId;
	}

	public void setTransferId(String transferId)
	{
		TransferId = transferId;
	}

	public int getDocId() {
		return DocId;
	}

	public void setDocId(int docId) {
		DocId = docId;
	}

	public int getStatus() {
		return Status;
	}

	public void setStatus(int status)
	{
		Status = status;
	}
//	public Map getAnnotations()
//	{
//		return Annotations;
//	}
//	public void setAnnotations(Map annotations)
//	{
//		Annotations = annotations;
//	}
	
	public int getAttachmentId()
	{
		return AttachmentId;
	}
	public String getAnnotations() {
		return Annotations;
	}

	public void setAnnotations(String annotations) {
		Annotations = annotations;
	}

	public void setAttachmentId(int attachmentId)
	{
		AttachmentId = attachmentId;
	}
//	public String getDocId()
//	{
//		return DocId;
//	}
//	public void setDocId(String docId)
//	{
//		DocId = docId;
//	}
	public String getFileName()
	{
		return FileName;
	}
	public void setFileName(String fileName)
	{
		FileName = fileName;
	}
	
	public boolean isIsOriginalMail()
	{
		return IsOriginalMail;
	}
	public void setIsOriginalMail(boolean isOriginalMail)
	{
		IsOriginalMail = isOriginalMail;
	}
	public String getServerFileInfo()
	{
		return ServerFileInfo;
	}
	public void setServerFileInfo(String serverFileInfo)
	{
		ServerFileInfo = serverFileInfo;
	}
	public String getURL()
	{
		return URL;
	}
	public void setURL(String uRL)
	{
		URL = uRL;
	}

	public boolean isShowApproveButton() {
		return ShowApproveButton;
	}

	public void setShowApproveButton(boolean showApproveButton) {
		ShowApproveButton = showApproveButton;
	}

	public int getCsDocId() {
		return CsDocId;
	}

	public void setCsDocId(int csDocId) {
		CsDocId = csDocId;
	}
	
	
}
