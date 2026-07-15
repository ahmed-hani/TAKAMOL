package es.gwt.client.ais.ui.viewer.main.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.Element;
import com.google.gwt.dom.client.Style;
import com.google.gwt.dom.client.Style.BorderStyle;
import com.google.gwt.dom.client.Style.Cursor;
import com.google.gwt.dom.client.Style.Unit;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.event.dom.client.DragStartEvent;
import com.google.gwt.event.dom.client.DragStartHandler;
import com.google.gwt.event.dom.client.MouseDownEvent;
import com.google.gwt.event.dom.client.MouseDownHandler;
import com.google.gwt.event.dom.client.MouseOutEvent;
import com.google.gwt.event.dom.client.MouseOutHandler;
import com.google.gwt.event.dom.client.MouseOverEvent;
import com.google.gwt.event.dom.client.MouseOverHandler;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.FocusPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.SimplePanel;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Annotation;

public class AnnotationContainer extends Composite  {

    private static AnnotationSimpleUiBinder uiBinder = GWT
            .create(AnnotationSimpleUiBinder.class);

    interface AnnotationSimpleUiBinder extends
            UiBinder<Widget, AnnotationContainer> {
    }

    @UiField
    Initial initial;

    @UiField
    FocusPanel focusContainer;
    
    @UiField
    FlowPanel container;
    
    @UiField
    Label tooltip;
    
    @UiField
    SimplePanel resize;
    
   
    String id;
    boolean hasborder;
    boolean hasInitial;

    public AnnotationContainer() {
        initWidget(uiBinder.createAndBindUi(this));
    }

    public void createDraggable( boolean draggable) {
        if (draggable) {
            Widget w = container;
            if (hasInitial) {
                w = initial;
            }
            
            w.addDomHandler(new DragStartHandler() {
                
                @Override
                public void onDragStart(DragStartEvent event) {
                    // required
                    event.setData("id", id);
                    event.setData("method", "move");

                    // optinal: show copy of the image
                    event.getDataTransfer().setDragImage(getElement(), 30, 0);
                }
            }, DragStartEvent.getType());
            
            w.getElement().setDraggable(Element.DRAGGABLE_TRUE);
            w.getElement().getStyle().setCursor(Cursor.MOVE);
            
            
            resize.setVisible(true);
            resize.addDomHandler(new DragStartHandler() {

                @Override
                public void onDragStart(DragStartEvent event) {
                    // required
                    event.setData("id", id);
                    event.setData("method", "resize");

                    // optinal: show copy of the image
//                    event.getDataTransfer().setDragImage(getElement(), 30, 0);
                }
            }, DragStartEvent.getType());
            
            resize.getElement().setDraggable(Element.DRAGGABLE_TRUE);
            resize.getElement().getStyle().setCursor(Cursor.SE_RESIZE);
            
        }
    }

    public AnnotationContainer(boolean hasborder ) {
        this();
        build(hasborder, true);
    }
    
    public AnnotationContainer(boolean hasInitial, boolean hasBorder) {
        this();
        build(hasBorder, hasInitial);
    }

    private void build(boolean hasborder, boolean hasInitial) {
        this.hasborder = hasborder;
        this.hasInitial = hasInitial;
        
        Widget w = container;
        if (hasInitial) {
            w = initial;
        }
        else {
            initial.setVisible(false);
            // shift of the tooltip since the initial does not appear
            tooltip.getElement().getStyle().setLeft(30, Unit.PX);
            tooltip.getElement().getStyle().setTop(0, Unit.PX);
        }

        tooltip.addMouseOverHandler(new MouseOverHandler() {
            
            @Override
            public void onMouseOver(MouseOverEvent event) {
                tooltip.setVisible(true);
            }
        });
        
        tooltip.addMouseOutHandler(new MouseOutHandler() {
            
            @Override
            public void onMouseOut(MouseOutEvent event) {
                tooltip.setVisible(false);
            }
        });
        
        w.addDomHandler(new MouseOverHandler() {
            
            @Override
            public void onMouseOver(MouseOverEvent event) {
                tooltip.setVisible(true);
            }
        }, MouseOverEvent.getType());
        
        w.addDomHandler(new MouseOutHandler() {
            
            @Override
            public void onMouseOut(MouseOutEvent event) {
                tooltip.setVisible(false);
            }
        }, MouseOutEvent.getType());
        
        this.addDomHandler(new MouseDownHandler() {
            
            @Override
            public void onMouseDown(MouseDownEvent event) {
                event.stopPropagation();
            }
        }, MouseDownEvent.getType());
    }

    public void add(Widget w) {
        container.add(w);
    }

    public void initialize(Annotation annot, String ownerColor, double left,
            double top, double width, double height) {
        this.id = annot.getId();
        
        int initialSize = 30;
        if (hasInitial) {
            initial.setColor(ownerColor);
            initial.setName(annot.getFullname().substring(0, 1).toUpperCase());
        }
        
        tooltip.setText(annot.getFullname());
        
        getElement().getStyle().setWidth(width + initialSize, Unit.PX);
        getElement().getStyle().setHeight(height, Unit.PX);
        getElement().getStyle().setLeft(left - initialSize, Unit.PX);
        getElement().getStyle().setTop(top, Unit.PX);

        if (hasborder) {
            Style style = container.getElement().getStyle();
            style.setBorderStyle(BorderStyle.SOLID);
            style.setBorderColor(ownerColor);
            style.setBorderWidth(2, Unit.PX);
        }

    }

    public void addClickHandler(ClickHandler clickHandler) {
        initial.addDomHandler(clickHandler, ClickEvent.getType());
        container.addDomHandler(clickHandler, ClickEvent.getType());
        
        addDomHandler(new ClickHandler() {
            
            @Override
            public void onClick(ClickEvent event) {
                event.stopPropagation();
                
            }
        }, ClickEvent.getType());
    }

    public void select(boolean b) {
        focusContainer.setFocus(b);
        
        Style style = getElement().getStyle();
        
        if (b) {
            style.setZIndex(500);
        }
        else {
            style.clearZIndex();
        }
    }

   

}
