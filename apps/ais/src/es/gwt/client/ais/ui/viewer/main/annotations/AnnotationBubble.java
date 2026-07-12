package es.gwt.client.ais.ui.viewer.main.annotations;


import com.google.gwt.dom.client.Element;
import com.google.gwt.dom.client.Style;
import com.google.gwt.dom.client.Style.Cursor;
import com.google.gwt.dom.client.Style.Display;
import com.google.gwt.dom.client.Style.Position;
import com.google.gwt.dom.client.Style.Unit;
import com.google.gwt.event.dom.client.DragStartEvent;
import com.google.gwt.event.dom.client.DragStartHandler;
import com.google.gwt.event.dom.client.DropEvent;
import com.google.gwt.event.logical.shared.ResizeEvent;
import com.google.gwt.event.logical.shared.ResizeHandler;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.SimplePanel;

import es.gwt.client.ais.ui.viewer.main.MainWidget;
import es.gwt.client.ais.ui.viewer.main.annotations.canvas.ArrowWidget;
import es.gwt.shared.ais.Annotation;

public abstract class AnnotationBubble extends AnnotationSimple implements ResizeHandler {

    static public final String ARROW_HEAD_X = "arrowHeadX";
    static public final String ARROW_HEAD_Y = "arrowHeadY";
    
    
    
//    @UiField
    ArrowWidget arrow;
    
    @UiField
    SimplePanel resizeArrow;


    public AnnotationBubble() {
        super();
        arrow = new ArrowWidget();
        arrow.setMargin(10);
        arrow.getElement().getStyle().setPosition(Position.ABSOLUTE);
        
        annotContainer.getElement().insertFirst(arrow.getElement());
        //annotContainer.add(arrow);
    }

    public abstract void onTextChange(Annotation annot, String text);

    @Override
    public void load(Annotation annot) {
        super.load(annot);
        
        int X  = annot.getPropertyInt(ARROW_HEAD_X, -1);
        int Y = annot.getPropertyInt(ARROW_HEAD_Y, -1);
        if (X<0) {
            X =  annot.getClientX() + annot.getWidth() + 500;
        }
        if (Y<0) {
            Y =  annot.getClientY() + annot.getHeight() + 500;
        }
        
      
        
        Style sy = arrow.getElement().getStyle();
        
        double origX = getLeft()+30+((getWidth()-30)/2);
        double origY = getTop()+(getHeight()/2);
        double destX = (X*ratioX)-getLeft()+30;
        double destY = (Y*ratioY)-getTop();

        
//        int U,V;
        

        if (destY < 0) {
            origY = 0;
        }
        else if (destY > getHeight()) {
            origY = getHeight();
        }
        else {
            origY = (getHeight()/2);
        }
        
        if (destX < 30) {
            origX = 30;
        }
        else if (destX > (getWidth()-30)) {
            origX = getWidth();
        }
        else {
            origX = 30+((getWidth()-30)/2);
        }
        int marge = arrow.getMargin();

        
        int U = (int)(destX);
        int V = (int)(destY);
        
        resizeArrow.getElement().getStyle().setLeft(U-30-7, Unit.PX);
        resizeArrow.getElement().getStyle().setTop(V-7, Unit.PX);
        
      int W = (int)(U - origX);
      int H = (int)(V - origY);

      if ((W < 0) && (H < 0)) {
          arrow.setDir(ArrowWidget.DIR_NO);
          X = (int)destX;
          Y = (int)destY;
          W = -1*W;
          H = -1*H;
      }
      else if ((W < 0) && (H > 0)) {
          arrow.setDir(ArrowWidget.DIR_SO);
          X = (int)destX;
          Y = (int)origY;
          W = -1*W;
      }
      else if ((W > 0) && (H < 0)) {
          arrow.setDir(ArrowWidget.DIR_NE);
          X = (int)origX;
          Y = (int)destY;
          H = -1*H;
      }
      else {
          arrow.setDir(ArrowWidget.DIR_SE);
          X = (int)origX;
          Y = (int)origY;
      }

      sy.setLeft(X-marge, Unit.PX);
      sy.setTop(Y-marge, Unit.PX);
      arrow.setWidth(W+marge+marge);
      arrow.setHeight(H+marge+marge);
//        arrow.getElement().getStyle().setZIndex(-200);
        
      arrow.setColor(ownercolor);
    }
    
    @Override
    public void select(boolean b) {
        super.select(b);
        Style taStyle = ta.getElement().getStyle();
        String color = b ? "lightgrey" : "white";
        taStyle.setBackgroundColor(color);
    }


    public void onResize(ResizeEvent event) {
        //aaaaaaaaaaaaaaaaaaaaaaaaaaaa
        System.out.println("  " + event.getHeight() +"  " +  event.getWidth());
    }
    
    @Override
    public void createDraggable(boolean draggable) {
        super.createDraggable(draggable);
        
        
        resizeArrow = new SimplePanel();
        Style st = resizeArrow.getElement().getStyle(); 
        st.setPosition(Position.ABSOLUTE);
        st.setZIndex(5000);
        st.setDisplay(Display.NONE);
        st.setWidth(9, Unit.PX);
        st.setHeight(9, Unit.PX);
        annotContainer.add(resizeArrow);

        
        if (draggable) {
            resizeArrow.getElement().getStyle().setDisplay(Display.BLOCK);
            resizeArrow.addDomHandler(new DragStartHandler() {

                @Override
                public void onDragStart(DragStartEvent event) {
                    // required
                    event.setData("id", id);
                    event.setData("method", "resizeArrow");

                    // optinal: show copy of the image
//                    event.getDataTransfer().setDragImage(getElement(), 30, 0);
                }
            }, DragStartEvent.getType());
            
            resizeArrow.getElement().setDraggable(Element.DRAGGABLE_TRUE);
            resizeArrow.getElement().getStyle().setCursor(Cursor.CROSSHAIR);
        }
        
    }
    
    @Override
    public boolean onDrop(MainWidget mw, DropEvent event) {
        boolean processed = super.onDrop(mw, event);
        
        if (! processed) {
            int x = event.getNativeEvent().getClientX() - mw.getAnnotContainer().getAbsoluteLeft();
            int y = event.getNativeEvent().getClientY() - mw.getAnnotContainer().getAbsoluteTop();
            
            
           
            String method = event.getData("method");
            
            if (method.equalsIgnoreCase("resizeArrow")) {
                x = x * 10000 / mw.getDocument().getOffsetWidth();
                y = y * 10000 / mw.getDocument().getOffsetHeight();
                //Window.alert("save resizeArrowX : " + x + "\r\n     resizeArrowY : " + y );
                Annotation annotation = getAnnotation();
                annotation.setProperty(ARROW_HEAD_X, Integer.toString(x));
                annotation.setProperty(ARROW_HEAD_Y, Integer.toString(y));

                mw.onUpdateAnnotation(annotation, true);
                processed = true;
            }
        }
        return processed;
    }
}
