package es.gwt.client.ais.ui.viewer.main.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.Element;
import com.google.gwt.dom.client.Style;
import com.google.gwt.resources.client.ClientBundle;
import com.google.gwt.resources.client.ImageResource;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.HTMLPanel;
import com.google.gwt.user.client.ui.Image;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Stamp;

public abstract class AnnotationStamp extends AbstractAnnotation {
    
    
    @UiField
    HTMLPanel panel;
    
    private static AnnotationStampUiBinder uiBinder = GWT
            .create(AnnotationStampUiBinder.class);

    interface AnnotationStampUiBinder extends
            UiBinder<Widget, AnnotationStamp> {
    }
    
    interface Resources extends ClientBundle {
        @Source("stamp_nopreview.png")
        ImageResource noPreview();
    }

    Resources resources = GWT.create(Resources.class);

    public AnnotationStamp() {
        super(false, false, true);
        initWidget(uiBinder.createAndBindUi(this));
    }

    @Override
    public void load(Annotation annot) {
        super.load(annot);
        onLoadAnnotation(annot.getProperty(Stamp.Properties.ID.name()));
    }
    
    public abstract void onLoadAnnotation(String stampId);

    public void loadStamp(Stamp stamp) {
        panel.clear();
        if (stamp != null) {
            panel.getElement().setInnerHTML(stamp.getHtml());
            Element child = (Element) panel.getElement().getFirstChild();
            child.getStyle().setProperty("height", height+"px");
            child.getStyle().setProperty("width", width+"px");
        }
        else {
            Image img = new Image(resources.noPreview());
            Style style = img.getElement().getStyle();
            style.setProperty("height", height+"px");
            style.setProperty("width", width+"px");
            style.setProperty("backgroundSize", "100% 100%");
            panel.add(img);
        }
    }

    @Override
    public void select(boolean b) {
        super.select(b);
        if (b) {
            annotContainer.container.getElement().getStyle().setBackgroundColor("lightgrey");
            annotContainer.container.getElement().getStyle().setOpacity(0.7);
        }
        else {
            annotContainer.container.getElement().getStyle().clearBackgroundColor();
            annotContainer.container.getElement().getStyle().clearOpacity();
        }
    }

}
