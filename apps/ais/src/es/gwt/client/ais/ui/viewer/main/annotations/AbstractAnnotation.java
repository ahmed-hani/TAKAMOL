package es.gwt.client.ais.ui.viewer.main.annotations;

import com.google.gwt.event.dom.client.DropEvent;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.client.ais.ui.viewer.annotations.AnnotationColor;
import es.gwt.client.ais.ui.viewer.main.MainWidget;
import es.gwt.shared.ais.Annotation;

public abstract class AbstractAnnotation extends Composite implements
        IAnnotation {
   

    AnnotationContainer annotContainer;

    String id;
    double ratioX;
    double ratioY;
    double left;
    double top;
    double width;
    double height;
    String ownercolor;

    private Annotation annotation;
    
        
    @Override
    public String getId() {
        return id;
    }

    public AbstractAnnotation() {
        this(true, true);

    }

    public AbstractAnnotation(boolean hasBorder, boolean draggable) {
        super();
        annotContainer = new AnnotationContainer(hasBorder);
        createDraggable(draggable);
    }
    
    public AbstractAnnotation(boolean hasInitial, boolean hasBorder, boolean draggable) {
        super();
        annotContainer = new AnnotationContainer(hasInitial, hasBorder);
        createDraggable(draggable);
    }
    
    
    @Override
    protected void initWidget(Widget widget) {
        annotContainer.add(widget);
        super.initWidget(annotContainer);
    }
    

    @Override
    public void createDraggable( boolean draggable) {
        annotContainer.createDraggable(draggable);
    }

    @Override
    public boolean onDrop(MainWidget mw, DropEvent event) {
        boolean processed = false;
        int x = event.getNativeEvent().getClientX() - mw.getAnnotContainer().getAbsoluteLeft();
        int y = event.getNativeEvent().getClientY() - mw.getAnnotContainer().getAbsoluteTop();
        
        
       
        String method = event.getData("method");
        
        if (method.equalsIgnoreCase("resize")) {
            int top  = getElement().getOffsetTop();
            int left = (getElement().getOffsetLeft()+30);

            int h = (y - top ) * 10000 /  mw.getDocument().getOffsetHeight();
            int w = (x - left) * 10000 /  mw.getDocument().getOffsetWidth();
            if ((h > 0) && (w > 0)) {
                mw.onResizeAnnotation(getId(), w, h);
            }
            processed = true;
        }
        else if (method.equalsIgnoreCase("move")) {
            x = x * 10000 / mw.getDocument().getOffsetWidth();
            y = y * 10000 / mw.getDocument().getOffsetHeight();
            mw.onMoveAnnotation(event.getData("id"), x, y);
            processed = true;
        }
        return processed;
    }
    
    
    @Override
    public void setRatioX(double d) {
        ratioX = d;
    }

    @Override
    public void setRatioY(double d) {
        ratioY = d;
    }
    
    
    public double getRatioX() {
        return ratioX;
    }

    public double getRatioY() {
        return ratioY;
    }
    
    
    
    

    public String getOwnerColor() {
        return ownercolor; 
    }

    @Override
    public void load(Annotation annot) {
        initPositionAndColor(annot);
        id= annot.getId();
        annotContainer.initialize(annot, getOwnerColor(), getLeft(), getTop(), getWidth(), getHeight());
    }

    private void initPositionAndColor(Annotation annot) {
        this.annotation = annot;
        
        left = annot.getClientX()*ratioX;
        top = annot.getClientY()*ratioY;
        width = annot.getWidth()*ratioX;
        height = annot.getHeight()*ratioY;
        
        ownercolor = AnnotationColor.compute(annot);
    }

    public double getHeight() {
        return height;
    }

    public double getWidth() {
        return width;
    }

    public double getTop() {
        return top;
    }

    public double getLeft() {
        return left;
    }

    public AnnotationContainer getAnnotContainer() {
        return annotContainer;
    }

   
    public Annotation getAnnotation() {
        return annotation;
    }

    

    @Override
    public void select(boolean b) {
        annotContainer.select(b);
    }
    
   
    
    
    

   

}
