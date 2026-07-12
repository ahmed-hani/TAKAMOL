package es.gwt.client.ais.ui.viewer.toolbar;

import java.util.List;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.Style.Cursor;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.resources.client.CssResource;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Anchor;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.FocusWidget;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Annotation;

public abstract class Toolbar extends Composite {

    private static ToolbarUiBinder uiBinder = GWT.create(ToolbarUiBinder.class);

    interface ToolbarUiBinder extends UiBinder<Widget, Toolbar> {
    }
    
    interface Style extends CssResource {
        String inactive();

        String active();
    }
    
    @UiField
    Style style;

    @UiField
    Anchor imgZoomPlus;

    @UiField
    Anchor imgZoomMinus;

    @UiField
    Anchor imgZoomDefault;

    @UiField
    Anchor imgRotateLeft;

    @UiField
    Anchor imgRotateRight;

    @UiField
    Anchor imgRotateFull;

    @UiField
    Anchor imgFlipV;

    @UiField
    Anchor imgFlipH;
    
    @UiField
    Anchor imgFitW;

    @UiField
    Anchor imgFitH;

    @UiField
    FlowPanel fpViewAnnot;

    /*@UiField
    Anchor imgViewFull;*/

    @UiField
    Anchor imgPaginationFirst;

    @UiField
    Anchor imgPaginationPrevious;

    @UiField
    Anchor imgPaginationNext;

    @UiField
    Anchor imgPaginationLast;
    
    @UiField
    TextBox paginationText;
    
    @UiField
    Label annotCount;

    public Toolbar() {
        initWidget(uiBinder.createAndBindUi(this));
        fpViewAnnot.setVisible(false);
        imgZoomPlus.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                zoomPlus();
            }
        });
        imgZoomMinus.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                zoomMinus();
            }
        });
        
        imgZoomDefault.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                zoomDefault();
            }
        });
        imgRotateLeft.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                if (imgRotateLeft.isEnabled()) {
                    rotateLeft();
                }
            }
        });
        imgRotateRight.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                if (imgRotateRight.isEnabled()) {
                    rotateRight();
                }
            }
        });
        imgRotateFull.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                if (imgRotateFull.isEnabled()) {
                    rotateFull();
                }
            }
        });
        imgFlipV.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                if (imgFlipV.isEnabled()) {
                    flipV();
                }
            }
        });
        imgFlipH.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                if (imgFlipH.isEnabled()) {
                    flipH();
                }
            }
        });
        fpViewAnnot.addDomHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                toggleAnnots();
            }
        }, ClickEvent.getType());

        /*imgViewFull.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                viewFull();
            }
        });*/
        imgPaginationFirst.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                paginationFirst();
            }
        });
        imgPaginationPrevious.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                
                paginationPrevious();
            }
        });
        imgPaginationNext.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                paginationNext();
            }
        });
        imgPaginationLast.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                paginationLast();
            }
        });

        imgFitH.addClickHandler(new ClickHandler() {
            
            @Override
            public void onClick(ClickEvent event) {
                fitH();
            }
        });
        
        imgFitW.addClickHandler(new ClickHandler() {
            
            @Override
            public void onClick(ClickEvent event) {
                fitW();
            }
        });
    }

    public abstract void zoomPlus();

    public abstract void zoomMinus();

    public abstract void zoomDefault();

    public abstract void rotateLeft();

    public abstract void rotateRight();

    public abstract void rotateFull();

    public abstract void flipV();

    public abstract void flipH();

    public abstract void toggleAnnots();

    public abstract void viewFull();

    public abstract void paginationFirst();

    public abstract void paginationPrevious();

    public abstract void paginationNext();

    public abstract void paginationLast();
    
    public abstract void fitH();
    
    public abstract void fitW();

    public void initPagination(int index, int count) {
        if (count>0) {
            paginationText.setText((index+1) + "/" + count);
        }
        else {
            paginationText.setText("");
        }
        
        boolean enabled = count>0;
        
        setEnabled(imgZoomPlus, enabled);
        setEnabled(imgZoomMinus, enabled);
        setEnabled(imgZoomDefault, enabled);
        setEnabled(imgFitW, enabled);
        setEnabled(imgFitH, enabled);

        
        enabled =  index>0;
        setEnabled(imgPaginationFirst, enabled);
        setEnabled(imgPaginationPrevious, enabled);
        
        enabled =  count>0 && index+1<count;
        setEnabled(imgPaginationNext, enabled);
        setEnabled(imgPaginationLast, enabled);
        
    }
    
  
    public void reset() {
        
        
        

        
    }
    

    public void loadAnnotations(List<Annotation> annotations) {
        annotCount.setText(String.valueOf(annotations.size()));
    }

    public void setVisibleAnnations(boolean visible) {
        fpViewAnnot.setVisible(visible);
        
    }
    
    public void setTransformationsEnabled(List<Annotation> annotations) {
        boolean enabled = (annotations!= null && annotations.size() == 0);
        setEnabled(imgFlipH, enabled);
        setEnabled(imgFlipV, enabled);
        setEnabled(imgRotateLeft, enabled);
        setEnabled(imgRotateRight, enabled);
    }
    
    
    private void setEnabled(FocusWidget w, boolean enabled) {
        w.setEnabled(enabled);
        com.google.gwt.dom.client.Style style = w.getElement().getStyle();
        if (enabled) {
            style.clearCursor();
            style.clearOpacity();
        }
        else {
            style.setCursor(Cursor.DEFAULT);
            style.setOpacity(0.3);
        }
       
        
    }

    

}
