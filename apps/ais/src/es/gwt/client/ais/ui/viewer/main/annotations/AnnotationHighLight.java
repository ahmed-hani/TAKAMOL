package es.gwt.client.ais.ui.viewer.main.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Annotation;

public class AnnotationHighLight extends AbstractAnnotation {

    @UiField
    FlowPanel underline;

    private static AnnotationHighLightUiBinder uiBinder = GWT
            .create(AnnotationHighLightUiBinder.class);

    interface AnnotationHighLightUiBinder extends
            UiBinder<Widget, AnnotationHighLight> {
    }

    public AnnotationHighLight() {
        initWidget(uiBinder.createAndBindUi(this));
    }

    @Override
    public void load(Annotation annot) {
        super.load(annot);
        
        String color = annot.getColor();
        if (color == null || color.length()==0) {
            color = "yellow";
        }
        
        underline.getElement().getStyle().setBackgroundColor(annot.getColor());
    }

    @Override
    public void select(boolean b) {
        super.select(b);
        double opacity = b?0.5:0.3;
        underline.getElement().getStyle().setOpacity(opacity);

    }

}
