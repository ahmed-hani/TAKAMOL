package es.gwt.client.ais.ui.viewer.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.resources.client.CssResource;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Anchor;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Annotation;

public abstract class Toolbar extends Composite {

    private static ToolbarUiBinder uiBinder = GWT.create(ToolbarUiBinder.class);

    interface ToolbarUiBinder extends UiBinder<Widget, Toolbar> {
    }
    
    interface Style extends CssResource {
        public String type_ruler_active(); 
        
        public String type_bookmark_active(); 
        
        public String type_bubble_active();
        
        public String type_simple_active();
        
        public String  type_underline_active();
        
        public String type_stamp_active();
    }
    
    @UiField
    Style style;

    @UiField
    Anchor imgBubble;
    
    @UiField
    Anchor imgSimple;
    
    @UiField
    Anchor imgUnderline;
    
    @UiField
    Anchor imgBookmark;
    
    @UiField
    Anchor imgRuler;
    
    @UiField
    Anchor imgStamp;
    
    
    public Toolbar() {
        initWidget(uiBinder.createAndBindUi(this));
       
        imgBubble.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                onSelectAnnotType(Annotation.Type.BUBBLE);
            }
            
        });
        
        imgSimple.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                onSelectAnnotType(Annotation.Type.SIMPLE);
                
            }
        });
        
        imgUnderline.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                onSelectAnnotType(Annotation.Type.UNDERLINE);
                
            }
        });
        
        imgBookmark.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                onSelectAnnotType(Annotation.Type.BOOKMARK);
                
            }
        });
        
        imgRuler.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                onSelectAnnotType(Annotation.Type.RULER);
                
            }
        });
        
        imgStamp.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                onSelectAnnotType(Annotation.Type.STAMP);
            }
        });
    }

    
    
    public abstract void onSelectAnnotType(Annotation.Type type);
    
    public void selectAnnotType(Annotation.Type type, boolean selected) {
        Anchor img = null;
        String styleName = null;
        switch (type) {
            case BOOKMARK :
                img = imgBookmark;
                styleName = style.type_bookmark_active();
                break;  
            case RULER :
                img = imgRuler;
                styleName = style.type_ruler_active();
                break;  
            case BUBBLE:
                img = imgBubble;
                styleName = style.type_bubble_active();
                break;
            case SIMPLE :
                img = imgSimple;
                styleName = style.type_simple_active();
                break;
            case STAMP :
                img = imgStamp;
                styleName = style.type_stamp_active();
                break;
            case UNDERLINE :
                img = imgUnderline;
                styleName = style.type_underline_active();
                break;
                
        }
         if (img != null) {
             if (selected) {
                 img.addStyleName(styleName);
             }
             else {
                 img.removeStyleName(styleName);
             }
         }
        
    }
}
