package ects.pdfjs.handwritingobj;

import java.util.HashMap;
import java.util.Map;

import org.codehaus.jackson.annotate.JsonIgnore;
import org.codehaus.jackson.annotate.JsonProperty;
import org.codehaus.jackson.annotate.JsonPropertyOrder;



@JsonPropertyOrder({
"primary",
"secondary",
"background"
})
public class Colors {

@JsonProperty("primary")
private String primary;
@JsonProperty("secondary")
private String secondary;
@JsonProperty("background")
private String background;


@JsonProperty("primary")
public String getPrimary() {
return primary;
}

@JsonProperty("primary")
public void setPrimary(String primary) {
this.primary = primary;
}

@JsonProperty("secondary")
public String getSecondary() {
return secondary;
}

@JsonProperty("secondary")
public void setSecondary(String secondary) {
this.secondary = secondary;
}

@JsonProperty("background")
public String getBackground() {
return background;
}

@JsonProperty("background")
public void setBackground(String background) {
this.background = background;
}


}