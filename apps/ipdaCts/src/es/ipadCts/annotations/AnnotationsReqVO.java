package es.ipadCts.annotations;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.codehaus.jackson.annotate.JsonProperty;
//changed by mahmoud abdelsattar for new IPAD
//token from nwc
@XmlRootElement
public class AnnotationsReqVO {
	@XmlElement
	private String Token;
	@XmlElement
	private String UserId;
	@XmlElement
	private String DelegateGctId;
	@XmlElement
	private String TransferId;
	@XmlElement
	private String Language;
	@XmlElement
	private String IsOriginalMail;
	@XmlElement
	private String DocumentUrl;
	@XmlElement
	private String DocumentAnnotationsString;
	@XmlElement
	private String CorrespondenceId;
	@XmlElement
	private String Unsign;
	@XmlElement
	private String Action;
	
	
	
	public String getAction() {
		return Action;
	}



	public void setAction(String action) {
		Action = action;
	}



	public String getTransferId() {
		return TransferId;
	}



	public void setTransferId(String transferId) {
		TransferId = transferId;
	}

	@XmlElement
	private String AttachmentId;
	@XmlElement
	private String isReply;


	public String getAttachmentId() {
		return AttachmentId;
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
	
	public String getIsReply() {
		return isReply;
	}

	public void setIsReply(String isReply) {
		this.isReply = isReply;
	}

	public String getToken() {
		return Token;
	}
	

	public String getUnsign() {
		return Unsign;
	}


	public String getUserId() {
		return UserId;
	}



	public void setUserId(String userId) {
		UserId = userId;
	}



	public String getLanguage() {
		return Language;
	}



	public void setLanguage(String language) {
		Language = language;
	}



	public String getIsOriginalMail() {
		return IsOriginalMail;
	}



	public void setIsOriginalMail(String isOriginalMail) {
		IsOriginalMail = isOriginalMail;
	}



	public String getDocumentUrl() {
		return DocumentUrl;
	}



	public void setDocumentUrl(String documentUrl) {
		DocumentUrl = documentUrl;
	}



	public String getCorrespondenceId() {
		return CorrespondenceId;
	}



	public void setCorrespondenceId(String correspondenceId) {
		CorrespondenceId = correspondenceId;
	}



	public void setToken(String token) {
		Token = token;
	}



	public void setUnsign(String unsign) {
		Unsign = unsign;
	}


	public static class Annotation {
		@XmlElement
		private List<Notes> Notes;
		@XmlElement
		private List<Highlights> Highlights;
		@XmlElement
		private PageInfo PageInfo;
		@XmlElement
		private List<Signature> Signatures;

		public PageInfo getPageInfo() {
			return PageInfo;
		}

		public List<Notes> getNotes() {
			return Notes;
		}

		public List<Highlights> getHighlights() {
			return Highlights;
		}

		public List<Signature> getSignatures() {
			return Signatures;
		}
	}

	public static class PageInfo {
		@XmlElement
		private Size Size;

		public Size getSize() {
			return Size;
		}

	}

	public static class Signature {
		@XmlElement
		private float X;
		@XmlElement
		private float Y;
		@XmlElement
		private int Page;
		@XmlElement
		private float Width;
		@XmlElement
		private float Height;
		@XmlElement
		private String ImageByte;
		@XmlElement
		private String Id;
		@XmlElement
		private String ParentWidth;
		@XmlElement
		private String ParentHeight;
		@XmlElement
		private String ImageName;
		@XmlElement
		private boolean New;
		@XmlElement
		private boolean Hidden;
		@XmlElement
		private String Type;
		@XmlElement
		private boolean Readonly;
		@XmlElement
		private Object DIV;
		@XmlElement
		private boolean Saved;
		@XmlElement
		private String Text;

		public float getX() {
			return X;
		}

		public void setX(float x) {
			this.X = x;
		}

		public float getY() {
			return Y;
		}

		public void setY(float y) {
			this.Y = y;
		}

		public int getPage() {
			return Page;
		}

		public void setPage(int page) {
			this.Page = page;
		}

		public float getWidth() {
			return Width;
		}

		public void setWidth(float width) {
			this.Width = width;
		}

		public float getHeight() {
			return Height;
		}

		public void setHeight(float height) {
			this.Height = height;
		}

		public String getImageByte() {
			return ImageByte;
		}

		public void setImageByte(String content) {
			this.ImageByte = content;
		}

		public String getId() {
			return Id;
		}

		public void setId(String id) {
			this.Id = id;
		}

		public String getParentWidth() {
			return ParentWidth;
		}

		public void setParentWidth(String parentWidth) {
			this.ParentWidth = parentWidth;
		}

		public String getParentHeight() {
			return ParentHeight;
		}

		public void setParentHeight(String parentHeight) {
			this.ParentHeight = parentHeight;
		}

		public String getImageName() {
			return ImageName;
		}

		public void setImageName(String imageName) {
			this.ImageName = imageName;
		}

		public String getText() {
			return Text;
		}

		public void setText(String text) {
			Text = text;
		}
		
		
	}

	public static class Size {
		@XmlElement
		private float Height;
		@XmlElement
		private float Width;

		public float getHeight() {
			return Height;
		}

		public float getWidth() {
			return Width;
		}

	}

	public static class Highlights {
		@XmlElement
		private float W;

		@XmlElement
		private float Z;

		@XmlElement
		private float X;

		@XmlElement
		private float Y;

		@XmlElement
		private String AnnotationId;

		@XmlElement
		private String AttachmentId;

		@XmlElement
		private int Page;

		@XmlElement
		private String Status;

		@XmlElement
		private String ParentWidth;
		@XmlElement
		private String ParentHeight;

		@XmlElement
		private float Width;
		@XmlElement
		private float Height;

		@XmlElement
		private boolean New;
		@XmlElement
		private boolean Hidden;

		@XmlElement
		private boolean Readonly;
		@XmlElement
		private Object DIV;
		@XmlElement
		private boolean Saved;

		@XmlElement
		private String Id;
		@XmlElement
		private String ImageByte;
		@XmlElement
		private String Type;
		@XmlElement
		private String ImageName;
		
		public String getImageName() {
			return ImageName;
		}

		public void setImageName(String imageName) {
			this.ImageName = imageName;
		}

		public String getImageByte() {
			return ImageByte;
		}

		public void setImageByte(String imageByte) {
			this.ImageByte = imageByte;
		}

		public String getType() {
			return Type;
		}

		public void setType(String type) {
			this.Type = type;
		}

		public String getId() {
			return Id;
		}

		public void setId(String id) {
			this.Id = id;
		}

		public boolean New() {
			return New;
		}

		public void setNew(boolean New) {
			this.New = New;
		}

		public boolean Hidden() {
			return Hidden;
		}

		public void setHidden(boolean Hidden) {
			this.Hidden = Hidden;
		}

		public boolean Readonly() {
			return Readonly;
		}

		public void setReadonly(boolean Readonly) {
			this.Readonly = Readonly;
		}

		public Object getDiv() {
			return DIV;
		}

		public void setDiv(Object Div) {
			this.DIV = Div;
		}

		public boolean Saved() {
			return Saved;
		}

		public void setSaved(boolean isSaved) {
			this.Saved = isSaved;
		}

		public float getWidth() {
			return Width;
		}

		public void setWidth(float width) {
			this.Width = width;
		}

		public float getHeight() {
			return Height;
		}

		public void setHeight(float height) {
			this.Height = height;
		}

		public String getParentWidth() {
			return ParentWidth;
		}

		public void setParentWidth(String parentWidth) {
			this.ParentWidth = parentWidth;
		}

		public String getParentHeight() {
			return ParentHeight;
		}

		public void setParentHeight(String parentHeight) {
			this.ParentHeight = parentHeight;
		}

		public void setW(float w) {
			this.W = w;
		}

		public void setZ(float z) {
			this.Z = z;
		}

		public void setAnnotationId(String annotationId) {
			this.AnnotationId = annotationId;
		}

		public void setAttachementId(String attachementId) {
			this.AttachmentId = attachementId;
		}

		public void setPage(int page) {
			this.Page = page;
		}

		public void setStatus(String status) {
			this.Status = status;
		}

		public float getW() {
			return W;
		}

		public float getZ() {
			return Z;
		}

		public float getX() {
			return X;
		}

		public void setX(float x) {
			this.X = x;
		}

		public float getY() {
			return Y;
		}

		public void setY(float y) {
			this.Y = y;
		}

		public String getAnnotationId() {
			return AnnotationId;
		}

		public String getAttachementId() {
			return AttachmentId;
		}

		public int getPage() {
			return Page;
		}

		public String getStatus() {
			return Status;
		}
	}

	public static class Notes {

		@XmlElement
		private float X;
		@XmlElement
		private float Y;
		@XmlElement
		private float Z;
		@XmlElement
		private String AnnotationId;
		@XmlElement
		private String AttachmentId;
		@XmlElement
		private int Page;
		@XmlElement
		private String Status;
		@XmlElement
		private float Width;
		@XmlElement
		private float Height;
		@XmlElement
		private String Text;
		@XmlElement
		private String ParentWidth;
		@XmlElement
		private String ParentHeight;
		
		@XmlElement
		private boolean New;
		@XmlElement
		private boolean Hidden;

		@XmlElement
		private boolean Readonly;
		@XmlElement
		private Object DIV;
		@XmlElement
		private boolean Saved;

		@XmlElement
		private String Id;
		@XmlElement
		private String ImageByte;
		@XmlElement
		private String ImageName;
		@XmlElement
		private String Type;
		@XmlElement
		private String FontSize;
		@XmlElement
		private String Owner;
		@XmlElement
		private String UserName;

		public boolean New() {
			return New;
		}

		public void setNew(boolean isNew) {
			this.New = isNew;
		}

		public boolean isHidden() {
			return Hidden;
		}

		public void setHidden(boolean hidden) {
			this.Hidden = hidden;
		}

		public boolean isReadonly() {
			return Readonly;
		}

		public void setReadonly(boolean readonly) {
			this.Readonly = readonly;
		}

		public Object getDiv() {
			return DIV;
		}

		public void setDiv(Object div) {
			this.DIV = div;
		}

		public boolean isSaved() {
			return Saved;
		}

		public void setSaved(boolean isSaved) {
			this.Saved = isSaved;
		}

		public String getId() {
			return Id;
		}

		public void setId(String id) {
			this.Id = id;
		}

		public String getImageByte() {
			return ImageByte;
		}

		public void setImageByte(String imageByte) {
			this.ImageByte = imageByte;
		}

		public String getImageName() {
			return ImageName;
		}

		public void setImageName(String imageName) {
			this.ImageName = imageName;
		}

		public String getType() {
			return Type;
		}

		public void setType(String type) {
			this.Type = type;
		}

		public String getFontSize() {
			return FontSize;
		}

		public void setFontSize(String fontSize) {
			this.FontSize = fontSize;
		}

		public String getOwner() {
			return Owner;
		}

		public void setOwner(String owner) {
			this.Owner = owner;
		}

		public String getUserName() {
			return UserName;
		}

		public void setUserName(String userName) {
			this.UserName = userName;
		}

		public String getParentWidth() {
			return ParentWidth;
		}

		public void setParentWidth(String parentWidth) {
			this.ParentWidth = parentWidth;
		}

		public String getParentHeight() {
			return ParentHeight;
		}

		public void setParentHeight(String parentHeight) {
			this.ParentHeight = parentHeight;
		}

		public void setZ(float z) {
			this.Z = z;
		}

		public void setAnnotationId(String annotationId) {
			this.AnnotationId = annotationId;
		}

		public void setAttachementId(String attachementId) {
			this.AttachmentId = attachementId;
		}

		public void setPage(int page) {
			this.Page = page;
		}

		public void setStatus(String status) {
			this.Status = status;
		}

		public void setText(String text) {
			this.Text = text;
		}

		public float getX() {
			return X;
		}

		public float getY() {
			return Y;
		}

		public float getZ() {
			return Z;
		}

		public String getAnnotationId() {
			return AnnotationId;
		}

		public String getAttachementId() {
			return AttachmentId;
		}

		public int getPage() {
			return Page;
		}

		public String getStatus() {
			return Status;
		}

		public float getWidth() {
			return Width;
		}

		public float getHeight() {
			return Height;
		}

		public String getText() {
			return Text;
		}

		public void setX(float x) {
			this.X = x;
		}

		public void setHeight(float height) {
			this.Height = height;
		}

		public void setWidth(float width) {
			this.Width = width;
		}

		public void setY(float y) {
			this.Y = y;
		}
	}
}
