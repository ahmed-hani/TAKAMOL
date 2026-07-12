package ects.pdfjs.handwritingobj;

import java.util.HashMap;
import java.util.Map;

import org.codehaus.jackson.annotate.JsonProperty;
import org.codehaus.jackson.annotate.JsonPropertyOrder;



@JsonPropertyOrder({
"className",
"data",
"id"
})
public class Shape {

@JsonProperty("className")
private String className;
@JsonProperty("data")
private Data data;
@JsonProperty("id")
private String id;


@JsonProperty("className")
public String getClassName() {
return className;
}

@JsonProperty("className")
public void setClassName(String className) {
this.className = className;
}

@JsonProperty("data")
public Data getData() {
return data;
}

@JsonProperty("data")
public void setData(Data data) {
this.data = data;
}

@JsonProperty("id")
public String getId() {
return id;
}

@JsonProperty("id")
public void setId(String id) {
this.id = id;
}



}