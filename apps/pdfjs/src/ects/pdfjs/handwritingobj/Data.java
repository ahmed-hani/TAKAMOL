package ects.pdfjs.handwritingobj;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.codehaus.jackson.annotate.JsonProperty;
import org.codehaus.jackson.annotate.JsonPropertyOrder;


@JsonPropertyOrder({
"order",
"tailSize",
"smooth",
"pointCoordinatePairs",
"smoothedPointCoordinatePairs",
"pointSize",
"pointColor"
})
public class Data {

@JsonProperty("order")
private Integer order;
@JsonProperty("tailSize")
private Integer tailSize;
@JsonProperty("smooth")
private Boolean smooth;
@JsonProperty("pointCoordinatePairs")
private List<List<Double>> pointCoordinatePairs = null;
@JsonProperty("smoothedPointCoordinatePairs")
private List<List<Double>> smoothedPointCoordinatePairs = null;
@JsonProperty("pointSize")
private Integer pointSize;
@JsonProperty("pointColor")
private String pointColor;


@JsonProperty("order")
public Integer getOrder() {
return order;
}

@JsonProperty("order")
public void setOrder(Integer order) {
this.order = order;
}

@JsonProperty("tailSize")
public Integer getTailSize() {
return tailSize;
}

@JsonProperty("tailSize")
public void setTailSize(Integer tailSize) {
this.tailSize = tailSize;
}

@JsonProperty("smooth")
public Boolean getSmooth() {
return smooth;
}

@JsonProperty("smooth")
public void setSmooth(Boolean smooth) {
this.smooth = smooth;
}

@JsonProperty("pointCoordinatePairs")
public List<List<Double>> getPointCoordinatePairs() {
return pointCoordinatePairs;
}

@JsonProperty("pointCoordinatePairs")
public void setPointCoordinatePairs(List<List<Double>> pointCoordinatePairs) {
this.pointCoordinatePairs = pointCoordinatePairs;
}

@JsonProperty("smoothedPointCoordinatePairs")
public List<List<Double>> getSmoothedPointCoordinatePairs() {
return smoothedPointCoordinatePairs;
}

@JsonProperty("smoothedPointCoordinatePairs")
public void setSmoothedPointCoordinatePairs(List<List<Double>> smoothedPointCoordinatePairs) {
this.smoothedPointCoordinatePairs = smoothedPointCoordinatePairs;
}

@JsonProperty("pointSize")
public Integer getPointSize() {
return pointSize;
}

@JsonProperty("pointSize")
public void setPointSize(Integer pointSize) {
this.pointSize = pointSize;
}

@JsonProperty("pointColor")
public String getPointColor() {
return pointColor;
}

@JsonProperty("pointColor")
public void setPointColor(String pointColor) {
this.pointColor = pointColor;
}



}