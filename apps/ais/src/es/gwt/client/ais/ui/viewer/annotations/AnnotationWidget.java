package es.gwt.client.ais.ui.viewer.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.resources.client.ImageResource;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Image;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.client.ais.ui.viewer.main.annotations.Initial;
import es.gwt.client.ihm.locale.ESMessageManager;
import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Type;

public abstract class AnnotationWidget extends Composite {

    private static AnnotationUiBinder uiBinder = GWT
            .create(AnnotationUiBinder.class);

    interface AnnotationUiBinder extends UiBinder<Widget, AnnotationWidget> {
    }

    @UiField
    FlowPanel container;

    @UiField
    Initial  initial;

    @UiField
    Label userLabel;

    @UiField
    Label content;

    @UiField
    Image annotType;

    @UiField AnnotationWidgetResources res;
    
    Annotation annotation;

    
    public AnnotationWidget(Annotation annotation) {
        initWidget(uiBinder.createAndBindUi(this));

        res.style().ensureInjected();
        
        load(annotation);

        container.addDomHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                click();
            }
        }, ClickEvent.getType());

    }

    public void load(Annotation annotation) {
        this.annotation = annotation;
        
        setAuthor();
        String text = annotation.getText();
        if (text!=null && text.length()>30) {
            text = text.substring(0, 30);
            text += "...";
        }
        content.setText(text);
        setType(annotation.getType());

        
    }

    public abstract void click();

    private void setType(Type type) {
        ImageResource ir = null;
        if (type.equals(Type.BOOKMARK)) {
            ir = res.iconBookmark();
        }
        else if (type.equals(Type.BUBBLE)) {
            ir = res.iconBubble();
        }
        else if (type.equals(Type.SIMPLE)) {
            ir = res.iconSimple();
        }
        else if (type.equals(Type.STAMP)) {
            ir = res.iconStamp();
        }
        else if (type.equals(Type.UNDERLINE)) {
            ir = res.iconUnderline();
        }
        else if (type.equals(Type.RULER)) {
            ir = res.iconRuler();
        }
        if (ir != null) {
            annotType.setResource(ir);
        }

    }

    private void setAuthor() {
        userLabel.setText(ESMessageManager.getESMessages().byUser(annotation.getFullname()));

        String color = AnnotationColor.compute(annotation);
        initial.getElement().getStyle().setBackgroundColor(color);
        
        initial.setColor(color);
        initial.setName(annotation.getFullname().substring(0, 1).toUpperCase());
    }

    public Annotation getAnnotation() {
        return annotation;
    }

    
    public void select(boolean selected) {
        String bgcolor = "white";
        if (selected) {
            bgcolor = "lightgrey";
        }
        container.getElement().getStyle().setBackgroundColor(bgcolor);
        
    }

}
