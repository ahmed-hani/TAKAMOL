package es.ipadCts.uploadAttachment;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement()
public class AttachmentInfo
{
	@XmlElement
	private String Token ;
	@XmlElement
	private String CorrespondenceId;
	@XmlElement
	private String FileName;
	@XmlElement
	private String FileContent;
	@XmlElement
	private List<String> FileContentParts;
	@XmlElement
	private String Language;
	
	public String getToken()
	{
		return Token;
	}
	public void setToken(String token)
	{
		Token = token;
	}
	public String getCorrespondenceId()
	{
		return CorrespondenceId;
	}
	public void setCorrespondenceId(String correspondenceId)
	{
		CorrespondenceId = correspondenceId;
	}
	public String getFileName()
	{
		return FileName;
	}
	public void setFileName(String fileName)
	{
		FileName = fileName;
	}
	public void setFileContent(String fileContent)
	{
		FileContent = fileContent;
	}
	
	  public String getFileContent() { return FileContent; }
	 
	
/*	 public String getFileContent() {

        if ((FileContent == null || FileContent.isEmpty())
                && FileContentParts != null
                && !FileContentParts.isEmpty()) {

            StringBuilder sb = new StringBuilder();
            for (String part : FileContentParts) {
                sb.append(part);
            }
            FileContent = sb.toString(); // cache
        }

        return FileContent;
    }*/
	
	public String getLanguage()
	{
		return Language;
	}
	public void setLanguage(String language)
	{
		Language = language;
	}
	 public List<String> getFileContentParts() {
	        return FileContentParts;
	    }

	    public void setFileContentParts(List<String> fileContentParts) {
	        FileContentParts = fileContentParts;
	    }
	
}
