package es.ipadCts.annotations.objects;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
@XmlRootElement()
public class SignatureDetails extends BaseAnnotation
{
	@XmlElement
        private String URL ;
	@XmlElement
        private String ImageName ;
		public String getURL()
		{
			return URL;
		}
		public void setURL(String uRL)
		{
			URL = uRL;
		}
		public String getImageName()
		{
			return ImageName;
		}
		public void setImageName(String imageName)
		{
			ImageName = imageName;
		}
}
