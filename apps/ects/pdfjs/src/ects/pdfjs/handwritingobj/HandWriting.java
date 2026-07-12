package ects.pdfjs.handwritingobj;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.codehaus.jackson.annotate.JsonProperty;
import org.codehaus.jackson.annotate.JsonPropertyOrder;



@JsonPropertyOrder({
"colors",
"position",
"scale",
"shapes",
"backgroundShapes",
"imageSize"
})
public class HandWriting {

@JsonProperty("colors")
private Colors colors;
@JsonProperty("position")
private Position position;
@JsonProperty("scale")
private Integer scale;
@JsonProperty("shapes")
private List<Shape> shapes = null;
@JsonProperty("backgroundShapes")
private List<Object> backgroundShapes = null;
@JsonProperty("imageSize")
private ImageSize imageSize;


@JsonProperty("colors")
public Colors getColors() {
return colors;
}

@JsonProperty("colors")
public void setColors(Colors colors) {
this.colors = colors;
}

@JsonProperty("position")
public Position getPosition() {
return position;
}

@JsonProperty("position")
public void setPosition(Position position) {
this.position = position;
}

@JsonProperty("scale")
public Integer getScale() {
return scale;
}

@JsonProperty("scale")
public void setScale(Integer scale) {
this.scale = scale;
}

@JsonProperty("shapes")
public List<Shape> getShapes() {
return shapes;
}

@JsonProperty("shapes")
public void setShapes(List<Shape> shapes) {
this.shapes = shapes;
}

@JsonProperty("backgroundShapes")
public List<Object> getBackgroundShapes() {
return backgroundShapes;
}

@JsonProperty("backgroundShapes")
public void setBackgroundShapes(List<Object> backgroundShapes) {
this.backgroundShapes = backgroundShapes;
}

@JsonProperty("imageSize")
public ImageSize getImageSize() {
return imageSize;
}

@JsonProperty("imageSize")
public void setImageSize(ImageSize imageSize) {
this.imageSize = imageSize;
}



}

