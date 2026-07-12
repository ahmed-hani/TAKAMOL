package ects.pdfjs.handwritingobj;

import java.util.HashMap;
import java.util.Map;

import org.codehaus.jackson.annotate.JsonProperty;
import org.codehaus.jackson.annotate.JsonPropertyOrder;



@JsonPropertyOrder({
"x",
"y"
})
public class Position {

@JsonProperty("x")
private Integer x;
@JsonProperty("y")
private Integer y;


@JsonProperty("x")
public Integer getX() {
return x;
}

@JsonProperty("x")
public void setX(Integer x) {
this.x = x;
}

@JsonProperty("y")
public Integer getY() {
return y;
}

@JsonProperty("y")
public void setY(Integer y) {
this.y = y;
}



}

