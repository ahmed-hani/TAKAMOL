package es.cls.img.rendered;

import java.util.HashMap;

public class Annotation {

    String                  uriDocument;

    int                     pageNumber;

    String                  author;

    Double                  posX;

    Double                  posY;

    Double                  width;

    Double                  height;

    String                  color;

    String                  Id;

    HashMap<String, String> extras;

    public String getUriDocument() {
        return uriDocument;
    }

    public void setUriDocument(String uriDocument) {
        this.uriDocument = uriDocument;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Double getPosX() {
        return posX;
    }

    public void setPosX(Double posX) {
        this.posX = forceRange(posX, 0, 10_000);
    }

    public Double getPosY() {
        return posY;
    }

    public void setPosY(Double posY) {
        this.posY = forceRange(posY, 0, 10_000);
    }

    public Double getWidth() {
        return width;
    }

    public void setWidth(Double width) {
        this.width = forceRange(width, 0, 10_000);
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = forceRange(height, 0, 10_000);
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getId() {
        return Id;
    }

    public void setId(String id) {
        Id = id;
    }

    public HashMap<String, String> getExtras() {
        return extras;
    }

    public void setExtras(HashMap<String, String> extras) {
        this.extras = extras;
    }

    public Double forceRange(Double val, int minV, int maxV) {
        if (val >= maxV) {
            return (double) (maxV - 1);
        }
        if (val < minV) {
            return (double) minV;
        }
        return val;

    }

}
