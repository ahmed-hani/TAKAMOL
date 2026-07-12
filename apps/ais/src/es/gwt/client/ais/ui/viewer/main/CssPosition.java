package es.gwt.client.ais.ui.viewer.main;

import java.io.Serializable;

import com.google.gwt.dom.client.Style.Unit;
import com.google.gwt.user.client.Element;

public class CssPosition implements Serializable {
    public static final String TOP = "top";
    public static final String LEFT = "left";
    public static final String MAX_WIDTH = "maxWidth";
    public static final String MAX_HEIGHT = "maxHeight";
    public static final String MIN_WIDTH = "minWidth";
    public static final String MIN_HEIGHT = "minHeight";
    public static final String WIDTH = "width";
    public static final String HEIGHT = "height";
    float top=-1;
    float left=-1;
    int width=-1;
    int height=-1;
    int maxWidth=-1;
    int maxHeight=-1;
    int minWidth=-1;
    int minHeight=-1;
    
    public CssPosition() {
    }
    
    public CssPosition(int width,
                       int height,
                       int maxWidth,
                       int maxHeight,
                       int minWidth,
                       int minHeight) {
        this.width = width;
        this.height = height;
        this.maxWidth = maxWidth;
        this.maxHeight = maxHeight;
        this.minWidth = minWidth;
        this.minHeight = minHeight;
    }
    
    public CssPosition(int maxWidth, int minWidth, int maxHeight, int minHeight) {
        this.maxWidth = maxWidth;
        this.minWidth = minWidth;
        this.maxHeight = maxHeight;
        this.minHeight = minHeight;
    }

    public CssPosition(CssPosition position) {
        this.height = position.getHeight();
        this.width = position.getWidth();
        this.maxHeight = position.getMaxHeight();
        this.maxWidth = position.getMaxWidth();
        this.minHeight = position.getMinHeight();
        this.minWidth = position.getMinWidth();
        this.left = position.getLeft();
        this.top = position.getTop();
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
    public int getMaxWidth() {
        return maxWidth;
    }
    public void setMaxWidth(int maxWidth) {
        this.maxWidth = maxWidth;
    }
    public int getMaxHeight() {
        return maxHeight;
    }
    public void setMaxHeight(int maxHeight) {
        this.maxHeight = maxHeight;
    }
    public int getMinWidth() {
        return minWidth;
    }
    public void setMinWidth(int minWidth) {
        this.minWidth = minWidth;
    }
    public int getMinHeight() {
        return minHeight;
    }
    public void setMinHeight(int minHeight) {
        this.minHeight = minHeight;
    }
    public float getTop() {
        return top;
    }
    public void setTop(float top) {
        this.top = top;
    }
    public float getLeft() {
        return left;
    }
    public void setLeft(float left) {
        this.left = left;
    }
    
    public void zoom(int zoom) {
        this.height = zoom;
        this.maxHeight = -1;
        this.maxWidth = -1;
        this.minHeight = -1;
        this.minWidth = -1;
    }
    
    public void copy(CssPosition position) {
        this.height = position.getHeight();
        this.width = position.getWidth();
        this.maxHeight = position.getMaxHeight();
        this.maxWidth = position.getMaxWidth();
        this.minHeight = position.getMinHeight();
        this.minWidth = position.getMinWidth();
        this.left = position.getLeft();
        this.top = position.getTop();
    }
    
    public void apply(Element element) {
        if (maxWidth!=-1) {
            element.getStyle().setProperty(CssPosition.MAX_WIDTH, maxWidth, Unit.PCT);
        }
        else {
            element.getStyle().clearProperty(CssPosition.MAX_WIDTH);
        }
        if (minWidth!=-1) {
            element.getStyle().setProperty(CssPosition.MIN_WIDTH, minWidth, Unit.PCT);
        }
        else {
            element.getStyle().clearProperty(CssPosition.MIN_WIDTH);
        }
        if (maxHeight!=-1) {
            element.getStyle().setProperty(CssPosition.MAX_HEIGHT, maxHeight, Unit.PCT);
        }
        else {
            element.getStyle().clearProperty(CssPosition.MAX_HEIGHT);
        }
        if (minHeight!=-1) {
            element.getStyle().setProperty(CssPosition.MIN_HEIGHT, minHeight, Unit.PCT);
        }
        else {
            element.getStyle().clearProperty(CssPosition.MIN_HEIGHT);
        }
        if (width!=-1) {
            element.getStyle().setProperty(CssPosition.WIDTH, width, Unit.PCT);
        }
        else {
            element.getStyle().clearProperty(CssPosition.WIDTH);
        }
        if (height!=-1) {
            element.getStyle().setProperty(CssPosition.HEIGHT, height, Unit.PCT);
        }
        else {
            element.getStyle().clearProperty(CssPosition.HEIGHT);
        }
        if (left!=-1) {
            element.getStyle().setProperty(CssPosition.LEFT, left, Unit.PX);
        }
        else {
            element.getStyle().clearProperty(CssPosition.LEFT);
        }
        if (top!=-1) {
            element.getStyle().setProperty(CssPosition.TOP, top, Unit.PX);
        }
        else {
            element.getStyle().clearProperty(CssPosition.TOP);
        }
    }

    public void clearHeightAndWidthInfos() {
        this.width = -1;
        this.height = -1;
        this.maxHeight = -1;
        this.maxWidth = -1;
        this.minHeight = -1;
        this.minWidth = -1;
    }
}
