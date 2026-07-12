package es.gwt.client.ais.ui.viewer.main.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.Style.Display;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Annotation;

public class AnnotationRuler extends AbstractAnnotation {

    @UiField
    FlowPanel ruler;

    private static AnnotationHighLightUiBinder uiBinder = GWT
            .create(AnnotationHighLightUiBinder.class);

    interface AnnotationHighLightUiBinder extends
            UiBinder<Widget, AnnotationRuler> {
    }

    public AnnotationRuler() {
        initWidget(uiBinder.createAndBindUi(this));
    }

    @Override
    public void load(Annotation annot) {
        int lar = (int)(30/ratioX);
        annot.setClientX(lar);
        annot.setWidth(10000-lar);
        annot.setHeight(100);
        super.load(annot);
        ruler.getElement().getStyle().setBackgroundColor(ownercolor);
        
    }

    @Override
    public void createDraggable( boolean draggable) {
        super.createDraggable(draggable);
        annotContainer.resize.getElement().getStyle().setDisplay(Display.NONE);
    }
}
