package es.gwt.client.ais.ui.viewer.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Type;
import es.gwt.shared.ais.Document;
import es.gwt.shared.ais.Page;

public abstract class AnnotationsWidget extends Composite {

    private static AnnotationsUiBinder uiBinder = GWT
            .create(AnnotationsUiBinder.class);

    interface AnnotationsUiBinder extends UiBinder<Widget, AnnotationsWidget> {
    }

    @UiField 
    FlowPanel annotList;
    
    @UiField 
    FlowPanel innercontainer;
    
    Toolbar toolbar;
    
    public AnnotationsWidget() {
        
        final AnnotationsWidget self = this;
        
        initWidget(uiBinder.createAndBindUi(this));
        
        toolbar=new Toolbar() {
            @Override
            public void onSelectAnnotType(Annotation.Type type) {
                self.onSelectAnnotType(type);
            }
        };
        innercontainer.add(toolbar);
    }

    public void loadAnnotations(Document document) {
        annotList.clear();
        final AnnotationsWidget self = this;
        for (Page page : document.getPages()) {
            
            AnnotationsPageWidget apw = new AnnotationsPageWidget(page) {
                @Override
                public void clickAnnotation(Annotation annotation) {
                    self.clickAnnotation(annotation);
                    
                }

                @Override
                public void clickPage(int idx) {
                    self.clickPage(idx);
                    
                }
            };
            annotList.add(apw);
        }
    }
    
    
    public void refreshAnnotations(Document document) {
        for (Page page : document.getPages()) {
            refreshAnnotations(page);
        }
    }
    
    
    protected void refreshAnnotations(Page page) {
        
        int pageIndex = page.getIndex();  
        AnnotationsPageWidget found = getAnnotationsPageWidget(pageIndex);
                
        if (found != null) {
            found.load(page);
        }
    }

    private AnnotationsPageWidget getAnnotationsPageWidget (int pageIndex) {
        AnnotationsPageWidget found = null;
        
        int count = annotList.getWidgetCount();
        for (int i=0; i<count; i++) {
            Widget w = annotList.getWidget(i);
            if (w instanceof AnnotationsPageWidget) {
                AnnotationsPageWidget apw = (AnnotationsPageWidget) w;
                if(apw.getPageIndex() == pageIndex) {
                    found = apw;
                }
            }
        }
        return found;
    }
    
    
    public void refreshAnnotation(Annotation annot, boolean selected) {
        int pageIndex = annot.getPageIndex();  
        AnnotationsPageWidget found = getAnnotationsPageWidget(pageIndex);
        if (found != null) {
            found.refresh(annot, selected);
        }
        
    }
    
    
    
    

    public abstract void clickAnnotation(Annotation annotation);
    
    public abstract void clickPage(int idx);
    
    public abstract void onSelectAnnotType(Annotation.Type type);

    public void selectAnnotType(Type type, boolean selected) {
        toolbar.selectAnnotType(type, selected);
        
    }

    public void selectAnnotation(Annotation annot, boolean selected) {
        int pageIndex = annot.getPageIndex();  
        AnnotationsPageWidget found = getAnnotationsPageWidget(pageIndex);
        if (found != null) {
            found.select(annot, selected);
        }
        
    }

  
    

    
    
   
    
    

}
