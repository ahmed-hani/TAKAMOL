package es.gwt.client.ais.ui.viewer.main.annotations;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.google.gwt.dom.client.Style.Position;
import com.google.gwt.dom.client.Style.Unit;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.user.client.ui.FlowPanel;

import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotations;
import es.gwt.shared.ais.Stamp;

public abstract class HTMLAnnotationPanel extends FlowPanel {

    // final FlowPanel rootGroup;
    float width;
    float height;
    float left;
    float top;

    Comparator<Annotation> comparator;
    
    Annotations sortedAnnots; 
    List<Stamp> stamps; 

    public HTMLAnnotationPanel() {
        super();
        sortedAnnots = new Annotations();
        comparator = Annotations.Comparators.POSITION;
        stamps = new ArrayList<Stamp>();
        
        getElement().getStyle().setPosition(Position.ABSOLUTE);
        getElement().getStyle().setBottom(0, Unit.PX);
        getElement().getStyle().setTop(0, Unit.PX);
        getElement().getStyle().setRight(0, Unit.PX);

        // add(rootGroup);
    }

    public void setSize(float _left, float _top, float _width, float _height) {
        this.left = _left;
        getElement().getStyle().setLeft(left, Unit.PX);
        this.top = _top;
        getElement().getStyle().setTop(top, Unit.PX);
        this.width = _width;
        getElement().getStyle().setWidth(width, Unit.PX);
        this.height = _height;
        getElement().getStyle().setHeight(height, Unit.PX);
    }

    public void createAnnotation(Annotation annot) {
        final HTMLAnnotationPanel self = this;
        final AbstractAnnotation annotation;

        switch (annot.getType()) {
        case BUBBLE:
            annotation = new AnnotationBubble() {
                
                @Override
                public void onTextChange(Annotation annot, String text) {
                    self.onTextChange(annot, text);
                }
            };
            break;
        case BOOKMARK:
            annotation = new AnnotationBookmark();
            break;
        case RULER:
            annotation = new AnnotationRuler();
            break;
        case UNDERLINE:
            annotation = new AnnotationHighLight();
            break;
        case STAMP:
            annotation = new AnnotationStamp() {
                
                @Override
                public void onLoadAnnotation(String stampId) {
                    Stamp stamp = getStampFromId(stampId);
                    this.loadStamp(stamp);
                }
            };
            break;
        case SIMPLE:
        default:
            annotation = new AnnotationSimple() {
                @Override
                public void onTextChange(Annotation annot, String text) {
                    self.onTextChange(annot, text);
                }
            };
            break;
        }

        annotation.setRatioX(width / 10000);
        annotation.setRatioY(height / 10000);
        annotation.load(annot);

        annotation.getAnnotContainer().addDomHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                event.stopPropagation();
                onSelectAnnotation(annotation);
            }
        }, ClickEvent.getType());
        add(annotation);
    }

    protected abstract void onTextChange(Annotation annot, String text);

    public abstract void onSelectAnnotation(IAnnotation annotation);

    public void selectAnnotation(Annotation annot, boolean selected) {
        if (annot != null) {
            IAnnotation found = search(annot);
            if (found != null) {
                found.select(selected);
                //init current annotation
                if (selected) {
                    sortedAnnots.setCurrentAnnotation(annot);
                }
                else {
                    sortedAnnots.setCurrentAnnotation(null); 
                }
            }
            
        }
    }   

    public IAnnotation search(Annotation annot) {
        IAnnotation found = null;
        for (int i = 0; i < getWidgetCount(); i++) {
            Object child = getWidget(i);
            if (child instanceof IAnnotation) {
                IAnnotation iAnnot = (IAnnotation) child;
                if (iAnnot.getId().equals(annot.getId())) {
                    found = iAnnot;
                    break;
                }
            }
        }
        return found;
    }

    public IAnnotation search(String id) {
        IAnnotation found = null;
        for (int i = 0; i < getWidgetCount(); i++) {
            Object child = getWidget(i);
            if (child instanceof IAnnotation) {
                IAnnotation iAnnot = (IAnnotation) child;
                if (iAnnot.getId().equals(id)) {
                    found = iAnnot;
                    break;
                }
            }
        }
        return found;
    }

    public void refresh(Annotation annot) {
        sortedAnnots.replaceAnnotation(annot);
        sortedAnnots.sort2(comparator);
        
        IAnnotation found = search(annot);
        if (found != null) {
            found.load(annot);
        }

    }

    public void applyZoom(int zoom) {
            getElement().getStyle().setProperty("transform",
                    "scale(" + (float) (zoom) / 100 + ")");
            getElement().getStyle().setProperty("transformOrigin", "0px 0px");
    }

    public void createAnnotations(List<Annotation> annots) {
        sortedAnnots.clear();
        if (annots != null) {
            sortedAnnots.addAll(annots);
            sortedAnnots.sort2(comparator);
            for (Annotation annot : sortedAnnots) {
                createAnnotation(annot);
            }
        }
    }

    

    public Annotation prevAnnotation(boolean rollover) {
        return sortedAnnots.getPrevAnnotation(rollover);
    }

    public Annotation nextAnnotation(boolean rollover) {
        return sortedAnnots.getNextAnnotation(rollover);
    }

    public void initStamps(List<Stamp> stamps) {
        this.stamps = stamps;
    }
    
    private Stamp getStampFromId(String stampId) {
        Stamp res = null;
        for (Stamp stamp:stamps) {
            if (stamp.getId().equals(stampId)) {
                res= stamp;
                break;
            }
        }
        return res;
    }

}
