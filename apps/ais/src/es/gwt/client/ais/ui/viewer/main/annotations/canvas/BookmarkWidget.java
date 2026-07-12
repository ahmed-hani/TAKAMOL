package es.gwt.client.ais.ui.viewer.main.annotations.canvas;

import com.google.gwt.canvas.dom.client.Context2d;
import com.google.gwt.event.logical.shared.ResizeHandler;

public class BookmarkWidget extends CanvasWidget implements ResizeHandler {

    public BookmarkWidget() {
        super(40,100);
        initWidget(getCanvas());
        setColor("#777777");
    }

    @Override
    void paint() {

        Context2d ctx = getCanvas().getContext2d();
        int x1 = getWidth() / 2;
        int y1 = getHeight() - (getWidth() / 2);

        ctx.clearRect(0, 0, getWidth(), getHeight());
        ctx.beginPath();
        ctx.moveTo(0, 0);
        ctx.lineTo(getWidth(), 0);
        ctx.lineTo(getWidth(), getHeight());
        ctx.lineTo(x1, y1);
        ctx.lineTo(0, getHeight());
        ctx.lineTo(0, 0);

        ctx.setFillStyle(getColor());
        ctx.fill();
    }

}
