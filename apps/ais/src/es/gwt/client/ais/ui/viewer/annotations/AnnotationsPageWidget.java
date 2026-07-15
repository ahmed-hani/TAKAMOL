package es.gwt.client.ais.ui.viewer.annotations;

import java.util.List;

import com.google.gwt.core.client.GWT;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotations;
import es.gwt.shared.ais.Page;

public abstract class AnnotationsPageWidget extends Composite {

    private static ViewerAnnotationsUiBinder uiBinder = GWT
            .create(ViewerAnnotationsUiBinder.class);

    interface ViewerAnnotationsUiBinder extends
            UiBinder<Widget, AnnotationsPageWidget> {
    }

    int pageIndex;

    @UiField
    FlowPanel annotationsContainer;

    @UiField
    Label label;
    
    Annotations sortedAnnots; 

    public AnnotationsPageWidget(Page page) {
        initWidget(uiBinder.createAndBindUi(this));
        sortedAnnots = new Annotations();
        load(page);
        
        label.addClickHandler(new ClickHandler() {
            
            @Override
            public void onClick(ClickEvent event) {
                clickPage(pageIndex);
            }
        });
        
    }

    

    public void load(Page page) {
        sortedAnnots.clear();
        pageIndex = page.getIndex();
        
        List<Annotation> annots = page.getAnnotations();
        if (annots != null && annots.size() > 0) {
            
            setVisible(true);
            label.setText("Page " + (page.getIndex() + 1));
           
            
            sortedAnnots.addAll(annots);
            sortAndLoadAnnotations();
        }
        else {
            setVisible(false);
        }
    }

    private void sortAndLoadAnnotations() {
        sortedAnnots.sort2(Annotations.Comparators.POSITION);
        annotationsContainer.clear();
        for (final Annotation annotation : sortedAnnots) {
            AnnotationWidget aw = new AnnotationWidget(annotation) {
                @Override
                public void click() {
                    clickAnnotation(annotation);
                }
            };
            annotationsContainer.add(aw);

        }
    }

    public void refresh(Annotation annotation, boolean selected) {
        sortedAnnots.replaceAnnotation(annotation);
        
        /*AnnotationWidget aw = getAnnotationWidget(annotation);
        aw.load(annotation);
        if (selected) {
            
        }*/
        //refresh order if it's necessary
        sortAndLoadAnnotations(); 
        AnnotationWidget aw = getAnnotationWidget(annotation);
        if (aw != null) {
            aw.select(selected);
        }
    }

    private AnnotationWidget getAnnotationWidget(Annotation annotation) {
        AnnotationWidget found = null;

        int count = annotationsContainer.getWidgetCount();
        for (int i = 0; i < count; i++) {
            Widget w = annotationsContainer.getWidget(i);
            if (w instanceof AnnotationWidget) {
                AnnotationWidget aw = (AnnotationWidget) w;
                if (aw.getAnnotation().getId().equals(annotation.getId())) {
                    found = aw;
                    break;
                }
            }
        }
        return found;
    }

    public abstract void clickAnnotation(Annotation annotation);
    
    public abstract void clickPage(int idx);

    public int getPageIndex() {
        return pageIndex;
    }

    public void select(Annotation annotation, boolean selected) {
        AnnotationWidget aw = getAnnotationWidget(annotation);
        aw.select(selected);
    }

}
