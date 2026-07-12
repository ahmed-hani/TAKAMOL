package ects.pdfjs.objects;

import java.util.List;

import org.codehaus.jackson.annotate.JsonProperty;

public class DataObject {
	/*
	 * @JsonProperty("Annotations") private Annotation annotation;
	 */
	/*
	 * @JsonProperty("PageInfo") private PageInfo pageInfo;
	 */
	@JsonProperty("Token")
	private String token;
	@JsonProperty("nodeId")
	private String nodeId;
	@JsonProperty("UserId")
	private String UserId;
	@JsonProperty("DelegateGctId")
	private String DelegateGctId;
	@JsonProperty("TransferId")
	private String TransferId;
	@JsonProperty("Language")
	private String Language;
	@JsonProperty("IsOriginalMail")
	private String IsOriginalMail;
	@JsonProperty("DocumentUrl")
	private String DocumentUrl;
	@JsonProperty("DocumentAnnotationsString")
	private String DocumentAnnotationsString;
	@JsonProperty("CorrespondenceId")
	private String CorrespondenceId;
	@JsonProperty("AttachmentId")
	private String AttachmentId;
	@JsonProperty("departmentId")
	private String departmentId;
	@JsonProperty("secLevel")
	private String secLevel;
	@JsonProperty("contactId")
	private String contactId;
	@JsonProperty("CsdocId")
	private String CsdocId;
	@JsonProperty("scale")
	private String scale;
	@JsonProperty("isSTCSignatureExist")
	private String isSTCSignatureExist;
	/*
	 * @JsonProperty("Signatures") private List<Signature> signatures;
	 */

	
	public String getAttachmentId() {
		return AttachmentId;
	}

	public String getIsSTCSignatureExist() {
		return isSTCSignatureExist;
	}

	public void setIsSTCSignatureExist(String isSTCSignatureExist) {
		this.isSTCSignatureExist = isSTCSignatureExist;
	}

	public String getCsdocId() {
		return CsdocId;
	}

	public void setCsdocId(String csdocId) {
		CsdocId = csdocId;
	}

	public String getCorrespondenceId() {
		return CorrespondenceId;
	}

	public void setCorrespondenceId(String correspondenceId) {
		CorrespondenceId = correspondenceId;
	}

	public String getDelegateGctId() {
		return DelegateGctId;
	}

	public void setDelegateGctId(String delegateGctId) {
		DelegateGctId = delegateGctId;
	}

	public void setAttachmentId(String attachmentId) {
		AttachmentId = attachmentId;
	}

	public String getDocumentAnnotationsString() {
		return DocumentAnnotationsString;
	}

	public void setDocumentAnnotationsString(String documentAnnotationsString) {
		DocumentAnnotationsString = documentAnnotationsString;
	}
	

	/*
	 * public List<Signature> getSignatures() { return signatures; }
	 * 
	 * public Annotation getAnnotation() { return annotation; }
	 * 
	 * public PageInfo getPageInfo() { return pageInfo; }
	 */

	public String getScale() {
		return scale;
	}

	public void setScale(String scale) {
		this.scale = scale;
	}

	public String getToken() {
		return token;
	}
	
	public String getNodeId() {
		return nodeId;
	}

	public void setNodeId(String nodeId) {
		this.nodeId = nodeId;
	}

	public static class Annotation {
		@JsonProperty("Notes")
		private List<Notes> notes;
		@JsonProperty("Highlights")
		private List<Highlights> highlights;
		@JsonProperty("PageInfo")
		private PageInfo pageInfo;
		@JsonProperty("Signatures")
		private List<Signature> signatures;

		/*
		 * public Note[] getNotes() { return notes; } public Highlights[]
		 * getHighlights() { return highlights; }
		 */
		public PageInfo getPageInfo() {
			return pageInfo;
		}

		public List<Notes> getNotes() {
			return notes;
		}

		public List<Highlights> getHighlights() {
			return highlights;
		}

		public List<Signature> getSignatures() {
			return signatures;
		}
	}

	public static class PageInfo {
		@JsonProperty("Size")
		private Size size;

		public Size getSize() {
			return size;
		}

	}

	public static class Signature {
		@JsonProperty("X")
		private float x;
		@JsonProperty("Y")
		private float y;
		@JsonProperty("Page")
		private int page;
		@JsonProperty("Width")
		private float width;
		@JsonProperty("Height")
		private float height;
		@JsonProperty("ImageByte")
		private String content;
		@JsonProperty("Id")
		private String id;
		@JsonProperty("ParentWidth")
		private String parentWidth;
		@JsonProperty("ParentHeight")
		private String parentHeight;
		@JsonProperty("ImageName")
		private String imageName;
		@JsonProperty("New")
		private boolean isNew;
		@JsonProperty("Hidden")
		private boolean hidden;
		@JsonProperty("Type")
		private String type;
		@JsonProperty("Readonly")
		private boolean readonly;
		@JsonProperty("DIV")
		private Object div;
		@JsonProperty("Saved")
		private boolean isSaved;
		
		@JsonProperty("PermittedUsers")
		private String permittedUsers;
		
		@JsonProperty("PermittedDepts")
		private String permittedDepts;

		
		@JsonProperty("PermissionOption")
		private String permissionOption;

		@JsonProperty("PermittedUsersArray")
		private String permittedUsersArray;
		
		@JsonProperty("PermittedDeptsArray")
		private String permittedDeptsArray;
		
		@JsonProperty("SignType")
		private String SignType;
		
		
		public String getSignType() {
			return SignType;
		}

		public void setSignType(String signType) {
			SignType = signType;
		}

		public String getPermittedUsersArray() {
			return permittedUsersArray;
		}

		public void setPermittedUsersArray(String permittedUsersArray) {
			this.permittedUsersArray = permittedUsersArray;
		}

		public String getPermittedDeptsArray() {
			return permittedDeptsArray;
		}

		public void setPermittedDeptsArray(String permittedDeptsArray) {
			this.permittedDeptsArray = permittedDeptsArray;
		}

		@JsonProperty("UserId")
		private String userId;
		
		

		public String getUserId() {
			return userId;
		}

		public void setUserId(String userId) {
			this.userId = userId;
		}

		public String getPermissionOption() {
			return permissionOption;
		}

		public void setPermissionOption(String permissionOption) {
			this.permissionOption = permissionOption;
		}

		public String getPermittedUsers() {
			return permittedUsers;
		}

		public void setPermittedUsers(String permittedUsers) {
			this.permittedUsers = permittedUsers;
		}

		public String getPermittedDepts() {
			return permittedDepts;
		}

		public void setPermittedDepts(String permittedDepts) {
			this.permittedDepts = permittedDepts;
		}

		public float getX() {
			return x;
		}

		public void setX(float x) {
			this.x = x;
		}

		public float getY() {
			return y;
		}

		public void setY(float y) {
			this.y = y;
		}

		public int getPage() {
			return page;
		}

		public void setPage(int page) {
			this.page = page;
		}

		public float getWidth() {
			return width;
		}

		public void setWidth(float width) {
			this.width = width;
		}

		public float getHeight() {
			return height;
		}

		public void setHeight(float height) {
			this.height = height;
		}

		public String getContent() {
			return content;
		}

		public void setContent(String content) {
			this.content = content;
		}

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

		public String getParentWidth() {
			return parentWidth;
		}

		public void setParentWidth(String parentWidth) {
			this.parentWidth = parentWidth;
		}

		public String getParentHeight() {
			return parentHeight;
		}

		public void setParentHeight(String parentHeight) {
			this.parentHeight = parentHeight;
		}

		public String getImageName() {
			return imageName;
		}

		public void setImageName(String imageName) {
			this.imageName = imageName;
		}
	}

	public static class Size {
		@JsonProperty("Height")
		private float height;
		@JsonProperty("Width")
		private float width;

		public float getHeight() {
			return height;
		}

		public float getWidth() {
			return width;
		}

	}
	public static class HandWritingMoveable {
		@JsonProperty("W")
		private float w;

		@JsonProperty("Z")
		private float z;

		@JsonProperty("X")
		private float x;

		@JsonProperty("Y")
		private float y;

		@JsonProperty("AnnotationId")
		private String annotationId;

		@JsonProperty("AttachmentId")
		private String attachementId;

		@JsonProperty("Page")
		private int page;

		@JsonProperty("Status")
		private String status;

		@JsonProperty("ParentWidth")
		private String parentWidth;
		@JsonProperty("ParentHeight")
		private String parentHeight;

		@JsonProperty("Width")
		private float width;
		@JsonProperty("Height")
		private float height;

		@JsonProperty("New")
		private boolean isNew;
		@JsonProperty("Hidden")
		private boolean hidden;

		@JsonProperty("Readonly")
		private boolean readonly;
		@JsonProperty("DIV")
		private Object div;
		@JsonProperty("Saved")
		private boolean isSaved;

		@JsonProperty("Id")
		private String id;
		@JsonProperty("ImageByte")
		private String imageByte;
		@JsonProperty("Type")
		private String type;
		@JsonProperty("ImageName")
		private String imageName;
		
		@JsonProperty("HandWriting")
		private ects.pdfjs.handwritingobj.HandWriting HandWriting;
		
		@JsonProperty("HandWritingImageByte")
		private String HandWritingImageByte;
		
		@JsonProperty("Created")
		private boolean Created;
		
		@JsonProperty("Shapes")
		private int Shapes;
		
		@JsonProperty("UserId")
		private String userId;
		
		
		
		
		
		public String getUserId() {
			return userId;
		}

		public void setUserId(String userId) {
			this.userId = userId;
		}

		public int getShapes() {
			return Shapes;
		}

		public void setShapes(int shapes) {
			Shapes = shapes;
		}

		public boolean getCreated() {
			return Created;
		}

		public void setCreated(boolean created) {
			Created = created;
		}

		public String getHandWritingImageByte() {
			return HandWritingImageByte;
		}

		public void setHandWritingImageByte(String handWritingImageByte) {
			HandWritingImageByte = handWritingImageByte;
		}

		public ects.pdfjs.handwritingobj.HandWriting getHandWriting() {
			return HandWriting;
		}

		public void setHandWriting(ects.pdfjs.handwritingobj.HandWriting handWriting) {
			HandWriting = handWriting;
		}

		public String getImageName() {
			return imageName;
		}

		public void setImageName(String imageName) {
			this.imageName = imageName;
		}

		public String getImageByte() {
			return imageByte;
		}

		public void setImageByte(String imageByte) {
			this.imageByte = imageByte;
		}

		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

		public boolean isNew() {
			return isNew;
		}

		public void setNew(boolean isNew) {
			this.isNew = isNew;
		}

		public boolean isHidden() {
			return hidden;
		}

		public void setHidden(boolean hidden) {
			this.hidden = hidden;
		}

		public boolean isReadonly() {
			return readonly;
		}

		public void setReadonly(boolean readonly) {
			this.readonly = readonly;
		}

		public Object getDiv() {
			return div;
		}

		public void setDiv(Object div) {
			this.div = div;
		}

		public boolean isSaved() {
			return isSaved;
		}

		public void setSaved(boolean isSaved) {
			this.isSaved = isSaved;
		}

		public float getWidth() {
			return width;
		}

		public void setWidth(float width) {
			this.width = width;
		}

		public float getHeight() {
			return height;
		}

		public void setHeight(float height) {
			this.height = height;
		}

		public String getParentWidth() {
			return parentWidth;
		}

		public void setParentWidth(String parentWidth) {
			this.parentWidth = parentWidth;
		}

		public String getParentHeight() {
			return parentHeight;
		}

		public void setParentHeight(String parentHeight) {
			this.parentHeight = parentHeight;
		}

		public void setW(float w) {
			this.w = w;
		}

		public void setZ(float z) {
			this.z = z;
		}

		public void setAnnotationId(String annotationId) {
			this.annotationId = annotationId;
		}

		public void setAttachementId(String attachementId) {
			this.attachementId = attachementId;
		}

		public void setPage(int page) {
			this.page = page;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public float getW() {
			return w;
		}

		public float getZ() {
			return z;
		}

		public float getX() {
			return x;
		}

		public void setX(float x) {
			this.x = x;
		}

		public float getY() {
			return y;
		}

		public void setY(float y) {
			this.y = y;
		}

		public String getAnnotationId() {
			return annotationId;
		}

		public String getAttachementId() {
			return attachementId;
		}

		public int getPage() {
			return page;
		}

		public String getStatus() {
			return status;
		}
	}
	public static class Highlights {
		@JsonProperty("W")
		private float w;

		@JsonProperty("Z")
		private float z;

		@JsonProperty("X")
		private float x;

		@JsonProperty("Y")
		private float y;

		@JsonProperty("AnnotationId")
		private String annotationId;

		@JsonProperty("AttachmentId")
		private String attachementId;

		@JsonProperty("Page")
		private int page;

		@JsonProperty("Status")
		private String status;

		@JsonProperty("ParentWidth")
		private String parentWidth;
		@JsonProperty("ParentHeight")
		private String parentHeight;

		@JsonProperty("Width")
		private float width;
		@JsonProperty("Height")
		private float height;

		@JsonProperty("New")
		private boolean isNew;
		@JsonProperty("Hidden")
		private boolean hidden;

		@JsonProperty("Readonly")
		private boolean readonly;
		@JsonProperty("DIV")
		private Object div;
		@JsonProperty("Saved")
		private boolean isSaved;

		@JsonProperty("Id")
		private String id;
		@JsonProperty("ImageByte")
		private String imageByte;
		@JsonProperty("Type")
		private String type;
		@JsonProperty("ImageName")
		private String imageName;
		
		@JsonProperty("HandWriting")
		private ects.pdfjs.handwritingobj.HandWriting HandWriting;
		
		@JsonProperty("UserName")
		private String UserName;
		
		@JsonProperty("UserId")
		private String userId;

		
		
		public String getUserId() {
			return userId;
		}

		public void setUserId(String userId) {
			this.userId = userId;
		}

		public String getUserName() {
			return UserName;
		}

		public void setUserName(String userName) {
			UserName = userName;
		}

		public ects.pdfjs.handwritingobj.HandWriting getHandWriting() {
			return HandWriting;
		}

		public void setHandWriting(ects.pdfjs.handwritingobj.HandWriting handWriting) {
			HandWriting = handWriting;
		}

		public String getImageName() {
			return imageName;
		}

		public void setImageName(String imageName) {
			this.imageName = imageName;
		}

		public String getImageByte() {
			return imageByte;
		}

		public void setImageByte(String imageByte) {
			this.imageByte = imageByte;
		}

		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

		public boolean isNew() {
			return isNew;
		}

		public void setNew(boolean isNew) {
			this.isNew = isNew;
		}

		public boolean isHidden() {
			return hidden;
		}

		public void setHidden(boolean hidden) {
			this.hidden = hidden;
		}

		public boolean isReadonly() {
			return readonly;
		}

		public void setReadonly(boolean readonly) {
			this.readonly = readonly;
		}

		public Object getDiv() {
			return div;
		}

		public void setDiv(Object div) {
			this.div = div;
		}

		public boolean isSaved() {
			return isSaved;
		}

		public void setSaved(boolean isSaved) {
			this.isSaved = isSaved;
		}

		public float getWidth() {
			return width;
		}

		public void setWidth(float width) {
			this.width = width;
		}

		public float getHeight() {
			return height;
		}

		public void setHeight(float height) {
			this.height = height;
		}

		public String getParentWidth() {
			return parentWidth;
		}

		public void setParentWidth(String parentWidth) {
			this.parentWidth = parentWidth;
		}

		public String getParentHeight() {
			return parentHeight;
		}

		public void setParentHeight(String parentHeight) {
			this.parentHeight = parentHeight;
		}

		public void setW(float w) {
			this.w = w;
		}

		public void setZ(float z) {
			this.z = z;
		}

		public void setAnnotationId(String annotationId) {
			this.annotationId = annotationId;
		}

		public void setAttachementId(String attachementId) {
			this.attachementId = attachementId;
		}

		public void setPage(int page) {
			this.page = page;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public float getW() {
			return w;
		}

		public float getZ() {
			return z;
		}

		public float getX() {
			return x;
		}

		public void setX(float x) {
			this.x = x;
		}

		public float getY() {
			return y;
		}

		public void setY(float y) {
			this.y = y;
		}

		public String getAnnotationId() {
			return annotationId;
		}

		public String getAttachementId() {
			return attachementId;
		}

		public int getPage() {
			return page;
		}

		public String getStatus() {
			return status;
		}
	}

	public static class Notes {

		@JsonProperty("X")
		private float x;
		@JsonProperty("Y")
		private float y;
		@JsonProperty("Z")
		private float z;
		@JsonProperty("AnnotationId")
		private String annotationId;
		@JsonProperty("AttachmentId")
		private String attachementId;
		@JsonProperty("Page")
		private int page;
		@JsonProperty("Status")
		private String status;
		@JsonProperty("Width")
		private float width;
		@JsonProperty("Height")
		private float height;
		@JsonProperty("Text")
		private String text;
		@JsonProperty("ParentWidth")
		private String parentWidth;
		@JsonProperty("ParentHeight")
		private String parentHeight;
		
		@JsonProperty("New")
		private boolean isNew;
		@JsonProperty("Hidden")
		private boolean hidden;

		@JsonProperty("Readonly")
		private boolean readonly;
		@JsonProperty("DIV")
		private Object div;
		@JsonProperty("Saved")
		private boolean isSaved;

		@JsonProperty("Id")
		private String id;
		@JsonProperty("ImageByte")
		private String imageByte;
		@JsonProperty("ImageName")
		private String imageName;
		@JsonProperty("Type")
		private String type;
		@JsonProperty("FontSize")
		private String fontSize;
		@JsonProperty("Owner")
		private String owner;
		@JsonProperty("UserName")
		private String userName;
		
		@JsonProperty("UserId")
		private String userId;

		@JsonProperty("PermittedUsers")
		private String permittedUsers;
		
		@JsonProperty("PermittedDepts")
		private String permittedDepts;
		
		@JsonProperty("PermissionOption")
		private String permissionOption;
		
		@JsonProperty("PermittedUsersArray")
		private String permittedUsersArray;
		
		@JsonProperty("PermittedDeptsArray")
		private String permittedDeptsArray;
		
		
		
		public String getPermittedUsersArray() {
			return permittedUsersArray;
		}

		public void setPermittedUsersArray(String permittedUsersArray) {
			this.permittedUsersArray = permittedUsersArray;
		}

		public String getPermittedDeptsArray() {
			return permittedDeptsArray;
		}

		public void setPermittedDeptsArray(String permittedDeptsArray) {
			this.permittedDeptsArray = permittedDeptsArray;
		}

		public String getPermissionOption() {
			return permissionOption;
		}

		public void setPermissionOption(String permissionOption) {
			this.permissionOption = permissionOption;
		}

		public String getPermittedDepts() {
			return permittedDepts;
		}

		public void setPermittedDepts(String permittedDepts) {
			this.permittedDepts = permittedDepts;
		}

		public String getPermittedUsers() {
			return permittedUsers;
		}

		public void setPermittedUsers(String permittedUsers) {
			this.permittedUsers = permittedUsers;
		}

		public String getUserId() {
			return userId;
		}

		public void setUserId(String userId) {
			this.userId = userId;
		}

		public boolean isNew() {
			return isNew;
		}

		public void setNew(boolean isNew) {
			this.isNew = isNew;
		}

		public boolean isHidden() {
			return hidden;
		}

		public void setHidden(boolean hidden) {
			this.hidden = hidden;
		}

		public boolean isReadonly() {
			return readonly;
		}

		public void setReadonly(boolean readonly) {
			this.readonly = readonly;
		}

		public Object getDiv() {
			return div;
		}

		public void setDiv(Object div) {
			this.div = div;
		}

		public boolean isSaved() {
			return isSaved;
		}

		public void setSaved(boolean isSaved) {
			this.isSaved = isSaved;
		}

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

		public String getImageByte() {
			return imageByte;
		}

		public void setImageByte(String imageByte) {
			this.imageByte = imageByte;
		}

		public String getImageName() {
			return imageName;
		}

		public void setImageName(String imageName) {
			this.imageName = imageName;
		}

		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

		public String getFontSize() {
			return fontSize;
		}

		public void setFontSize(String fontSize) {
			this.fontSize = fontSize;
		}

		public String getOwner() {
			return owner;
		}

		public void setOwner(String owner) {
			this.owner = owner;
		}

		public String getUserName() {
			return userName;
		}

		public void setUserName(String userName) {
			this.userName = userName;
		}

		public String getParentWidth() {
			return parentWidth;
		}

		public void setParentWidth(String parentWidth) {
			this.parentWidth = parentWidth;
		}

		public String getParentHeight() {
			return parentHeight;
		}

		public void setParentHeight(String parentHeight) {
			this.parentHeight = parentHeight;
		}

		public void setZ(float z) {
			this.z = z;
		}

		public void setAnnotationId(String annotationId) {
			this.annotationId = annotationId;
		}

		public void setAttachementId(String attachementId) {
			this.attachementId = attachementId;
		}

		public void setPage(int page) {
			this.page = page;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public void setText(String text) {
			this.text = text;
		}

		public float getX() {
			return x;
		}

		public float getY() {
			return y;
		}

		public float getZ() {
			return z;
		}

		public String getAnnotationId() {
			return annotationId;
		}

		public String getAttachementId() {
			return attachementId;
		}

		public int getPage() {
			return page;
		}

		public String getStatus() {
			return status;
		}

		public float getWidth() {
			return width;
		}

		public float getHeight() {
			return height;
		}

		public String getText() {
			return text;
		}

		public void setX(float x) {
			this.x = x;
		}

		public void setHeight(float height) {
			this.height = height;
		}

		public void setWidth(float width) {
			this.width = width;
		}

		public void setY(float y) {
			this.y = y;
		}
	}
}
