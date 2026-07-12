package es.gwt.client.ais.ui.viewer.main.annotations.canvas;

import com.google.gwt.canvas.client.Canvas;
import com.google.gwt.event.logical.shared.ResizeEvent;
import com.google.gwt.event.logical.shared.ResizeHandler;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.Widget;

public abstract class CanvasWidget extends Composite implements ResizeHandler {
    private Canvas canvas = Canvas.createIfSupported();

    private int    width;

    private int    height;

    private String color;

    public CanvasWidget() {
        this(100, 100);
    }

    public CanvasWidget(int w, int h) {
        resize(w, h);
        color = "#000000";
    }

    
    @Override
    protected void initWidget(Widget widget) {
        super.initWidget(widget);
        getElement().getStyle().setProperty("pointerEvents", "none");
    }

    @Override
    public void onResize(ResizeEvent event) {
        resize(event.getWidth(), event.getHeight());
        paint();
    }

    void resize(int w, int h) {
        width = w;
        height = h;
        canvas.setPixelSize(width, height);
        canvas.setCoordinateSpaceWidth(width);
        canvas.setCoordinateSpaceHeight(height);
    }

    abstract void paint();

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        resize(width, getHeight());
        paint();
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        resize(getWidth(), height);
        paint();
    }

    public Canvas getCanvas() {
        return canvas;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
        paint();
    }

}
