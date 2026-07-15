package es.gwt.client.ais.ui.viewer.main;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.Element;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Widget;

public abstract class ColorPicker extends Composite {

    private static ColorPickerUiBinder uiBinder = GWT
            .create(ColorPickerUiBinder.class);

    interface ColorPickerUiBinder extends UiBinder<Widget, ColorPicker> {
    }

    @UiField
    FlowPanel container;

    @UiField
    FlowPanel innerContainer;

    public ColorPicker() {
        initWidget(uiBinder.createAndBindUi(this));

        int size = innerContainer.getWidgetCount();
        for (int i = 0; i < size; i++) {
            innerContainer.getWidget(i).addDomHandler(new ClickHandler() {

                @Override
                public void onClick(ClickEvent event) {
                    Object source = event.getSource();
                    if (source instanceof FlowPanel) {
                        FlowPanel fp = (FlowPanel) source;
                        onSelectColor(getStyleProperty(fp.getElement(),
                                "backgroundColor"));
                       
                    }

                }

            }, ClickEvent.getType());
        }

    }

    

    public abstract void onSelectColor(String color);

    public static native String getStyleProperty(Element el, String prop) /*-{
        var computedStyle;
        if (document.defaultView && document.defaultView.getComputedStyle) { // standard (includes ie9)
            computedStyle = document.defaultView.getComputedStyle(el, null)[prop];

        } else if (el.currentStyle) { // IE older
            computedStyle = el.currentStyle[prop];

        } else { // inline style
            computedStyle = el.style[prop];
        }
        return computedStyle;
    }-*/;

}
