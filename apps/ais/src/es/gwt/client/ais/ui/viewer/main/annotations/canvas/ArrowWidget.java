package es.gwt.client.ais.ui.viewer.main.annotations.canvas;

import com.google.gwt.canvas.dom.client.Context2d;
import com.google.gwt.event.logical.shared.ResizeHandler;
import com.google.gwt.touch.client.Point;

public class ArrowWidget extends CanvasWidget implements ResizeHandler {

    public static int DIR_SE     = 1;

    public static int DIR_SO     = 2;

    public static int DIR_NO     = 3;

    public static int DIR_NE     = 4;

    public static int HEAD_END   = 1;

    public static int HEAD_START = 2;

    public static int HEAD_BOTH  = 3;

    private Shape     arrow;

    private int       dir;

    private int       arrowWidth;

    private double    arrowHeadSize;

    private int       arrowHeadPosition;

    private int       margin;

    public ArrowWidget() {
        super(100,100);
        arrow = new Shape();
        arrow.add(new Point(-8, 0));
        arrow.add(new Point(-10, 4));
        arrow.add(new Point(0, 0));
        arrow.add(new Point(-10, -4));
        dir = DIR_SE;
        arrowHeadSize = 1.8;
        arrowWidth = 3;
        margin = 5;
        arrowHeadPosition = HEAD_END;
        initWidget(getCanvas());
        // ctx = canvas.getContext2d();
        paint();
    }

    public int getDir() {
        return dir;
    }

    public void setDir(int dir) {
        this.dir = dir;
        paint();
    }

    public int getArrowWidth() {
        return arrowWidth;
    }

    public void setArrowWidth(int arrowWidth) {
        this.arrowWidth = arrowWidth;
        paint();
    }

    public double getArrowHeadSize() {
        return arrowHeadSize;
    }

    public void setArrowHeadSize(double arrowHeadSize) {
        this.arrowHeadSize = arrowHeadSize;
        paint();
    }

    public int getMargin() {
        return margin;
    }

    public void setMargin(int margin) {
        this.margin = margin;
        paint();
    }

    public int getArrowHeadPosition() {
        return arrowHeadPosition;
    }

    public void setArrowHeadPosition(int arrowHeadPosition) {
        this.arrowHeadPosition = arrowHeadPosition;
        paint();
    }

    public void paint() {
        int w = getWidth() - margin;
        int h = getHeight() - margin;

        Context2d ctx = getCanvas().getContext2d();

        ctx.clearRect(0, 0, getWidth(), getHeight());
        if (dir == DIR_SE) {
            drawLineArrow(margin, margin, w, h);
        }
        if (dir == DIR_SO) {
            drawLineArrow(w, margin, margin, h);
        }
        if (dir == DIR_NE) {
            drawLineArrow(margin, h, w, margin);
        }
        if (dir == DIR_NO) {
            drawLineArrow(w, h, margin, margin);
        }
        

//         int imax = 27;
//         for(int i = 0; i < imax; i++) {
//         double x =(w/2)*Math.cos(i*2*Math.PI/imax);
//         double y =(w/2)*Math.sin(i*2*Math.PI/imax);
//        
//         drawLineArrow(getWidth()/2, getHeight()/2, (int)((getWidth()/2) + x), (int)((getHeight()/2) + y));
//        
//         }
        

    }

    private void drawLineArrow(int x1, int y1, int x2, int y2) {

        double ang = Math.atan2(y2 - y1, x2 - x1);
        Context2d ctx = getCanvas().getContext2d();
        Point start = new Point(x1, y1);
        Point end = new Point(x2, y2);

        ctx.setStrokeStyle(getColor());
        ctx.setFillStyle(getColor());

        if ((arrowHeadPosition & HEAD_END) != 0) {
            Shape s = arrow.stretch(arrowHeadSize).rotate(ang).translate(x2, y2);
            s.drawFilledPolygon(ctx);
            end = s.first();
        }

        if ((arrowHeadPosition & HEAD_START) != 0) {
            Shape s = arrow.stretch(arrowHeadSize).rotate(ang + Math.PI).translate(x1, y1);
            s.drawFilledPolygon(ctx);
            start = s.first();
        }

        ctx.beginPath();
        ctx.setLineWidth(arrowWidth);
        ctx.moveTo(start.getX(), start.getY());
        ctx.lineTo(end.getX(), end.getY());
        
        ctx.stroke();

    }

}
