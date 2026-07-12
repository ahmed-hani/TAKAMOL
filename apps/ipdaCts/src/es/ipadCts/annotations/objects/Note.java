package es.ipadCts.annotations.objects;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
@XmlRootElement()
public class Note extends BaseAnnotation
{ 
		@XmlElement
        public String Text ;

		public String getText()
		{
			return Text;
		}

		public void setText(String text)
		{
			Text = text;
		}
}
