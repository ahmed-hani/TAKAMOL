package es.gwt.client.ais.ui.viewer.main.annotations.canvas;

import java.util.Vector;

import com.google.gwt.canvas.dom.client.Context2d;
import com.google.gwt.touch.client.Point;


class Shape extends Vector<Point> {
    private static final long serialVersionUID = 8208812378175481697L;

    public Shape translate(int x, int y) {
        Shape ret = new Shape();
        for (Point p : this)
            ret.add(new Point(p.getX() + x, p.getY() + y));
        return ret;
    }

    public Shape rotate(double ang) {
        Shape ret = new Shape();
        for (Point p : this) {
            ret.add(rotatePoint(ang, p));
        }
        return ret;
    }

    public Shape stretch(double ratio) {
        Shape ret = new Shape();
        for (Point p : this) {
            ret.add(new Point(p.getX() * ratio, p.getY() * ratio));
        }
        return ret;
    }

    private Point rotatePoint(double ang, Point p) {
        return new Point(
                (p.getX() * Math.cos(ang)) - (p.getY() * Math.sin(ang)),
                (p.getX() * Math.sin(ang)) + (p.getY() * Math.cos(ang)));
    }
    
    public Point last() {
        return isEmpty() ? null : get(size()-1);
    }

    public Point first() {
        return isEmpty() ? null : get(0);
    }

    public void drawFilledPolygon(Context2d ctx) {
        ctx.beginPath();
        ctx.moveTo(get(0).getX(), get(0).getY());

        for (Point p : this) {
            ctx.lineTo(p.getX(), p.getY());
        }

        ctx.lineTo(get(0).getX(), get(0).getY());
        ctx.fill();
    }

}