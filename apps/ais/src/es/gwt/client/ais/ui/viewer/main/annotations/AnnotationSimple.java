package es.gwt.client.ais.ui.viewer.main.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.Style;
import com.google.gwt.dom.client.Style.FontWeight;
import com.google.gwt.dom.client.Style.TextDecoration;
import com.google.gwt.dom.client.Style.Unit;
import com.google.gwt.event.dom.client.ChangeEvent;
import com.google.gwt.event.dom.client.ChangeHandler;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.TextArea;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Font;
import es.gwt.shared.ais.Annotation.FontStyle;

public abstract class AnnotationSimple extends AbstractAnnotation {
    @UiField
    TextArea ta;

    private static AnnotationSimpleUiBinder uiBinder = GWT
            .create(AnnotationSimpleUiBinder.class);

    interface AnnotationSimpleUiBinder extends
            UiBinder<Widget, AnnotationSimple> {
    }

    public AnnotationSimple() {
        initWidget(uiBinder.createAndBindUi(this));
        ta.addChangeHandler(new ChangeHandler() {
            @Override
            public void onChange(ChangeEvent event) {
                onTextChange(getAnnotation(), ta.getText());
            }
        });
        
        
    }

    public abstract void onTextChange(Annotation annot, String text);

    @Override
    public void load(Annotation annot) {
        super.load(annot);
        this.getElement();
        ta.setText(annot.getText());
        Style taStyle = ta.getElement().getStyle();

        taStyle.setProperty("fontFamily", annot.getFont(Font.ARIAL).getLabel());
        taStyle.setFontSize(annot.getFontSize(12), Unit.PX);

        taStyle.clearFontWeight();
        taStyle.clearFontStyle();
        taStyle.setTextDecoration(TextDecoration.NONE);
        for (FontStyle style : annot.getStyles()) {
            switch (style) {
            case BOLD:
                taStyle.setFontWeight(FontWeight.BOLD);
                break;
            case ITALIC:
                taStyle.setFontStyle(com.google.gwt.dom.client.Style.FontStyle.ITALIC);
                break;
            case UNDERLINE:
                taStyle.setTextDecoration(TextDecoration.UNDERLINE);
                break;
            }
        }
        taStyle.setColor(annot.getColor());
        taStyle.setBackgroundColor("white");

    }
    
    @Override
    public void select(boolean b) {
        
        
        super.select(b);
        Style taStyle = ta.getElement().getStyle();
        String color = b ? "lightgrey" : "white";
        taStyle.setBackgroundColor(color);
        
        ta.setFocus(b);
        ta.setCursorPos(ta.getText().length());
        
    }
    
    
    

}
