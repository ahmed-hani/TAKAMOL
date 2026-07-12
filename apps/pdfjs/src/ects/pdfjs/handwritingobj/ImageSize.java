package ects.pdfjs.handwritingobj;

import java.util.HashMap;
import java.util.Map;

import org.codehaus.jackson.annotate.JsonProperty;
import org.codehaus.jackson.annotate.JsonPropertyOrder;



@JsonPropertyOrder({
"width",
"height"
})
public class ImageSize {

@JsonProperty("width")
private String width;
@JsonProperty("height")
private String height;


@JsonProperty("width")
public String getWidth() {
return width;
}

@JsonProperty("width")
public void setWidth(String width) {
this.width = width;
}

@JsonProperty("height")
public String getHeight() {
return height;
}

@JsonProperty("height")
public void setHeight(String height) {
this.height = height;
}


}


