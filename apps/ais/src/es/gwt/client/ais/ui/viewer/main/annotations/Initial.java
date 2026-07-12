package es.gwt.client.ais.ui.viewer.main.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.Style.Unit;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.Widget;

public class Initial extends Composite {

    private static InitialUiBinder uiBinder = GWT.create(InitialUiBinder.class);

    interface InitialUiBinder extends UiBinder<Widget, Initial> {
    }

    public Initial() {
        initWidget(uiBinder.createAndBindUi(this));
    }

    @UiField
    Label initial;

    @UiField
    FlowPanel container;

    public void setName(String name) {
        initial.setText(name);
    }

    public void setColor(String color) {
        container.getElement().getStyle().setBackgroundColor(color);
    }

    public void setPixelSize(int size) {
        container.setPixelSize(size, size);
        initial.getElement().getStyle().setFontSize(size-3, Unit.PX);
    }

}
