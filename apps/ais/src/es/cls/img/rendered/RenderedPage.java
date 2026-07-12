package es.cls.img.rendered;

import java.util.List;

public class RenderedPage {

    public int    number;

    public String title;

    public String mimeType;

    public int    width;

    public int    height;

    public byte[] hash;

    public List<String>    pageTransform;


    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public byte[] getHash() {
        return hash;
    }

    public void setHash(byte[] hash) {
        this.hash = hash;
    }

    public List<String> getPageTransform() {
        return pageTransform;
    }

    public void setPageTransform(List<String> pageTransform) {
        this.pageTransform = pageTransform;
    }


}
