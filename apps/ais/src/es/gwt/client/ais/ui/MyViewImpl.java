package es.gwt.client.ais.ui;

import java.util.Date;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.SpanElement;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.i18n.client.DateTimeFormat;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.uibinder.client.UiHandler;
import com.google.gwt.user.client.ui.Anchor;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.client.ihm.ui.ESViewComposite;
import es.gwt.client.ais.ui.MyView;
import es.gwt.client.ais.ui.MyViewImpl;

public class MyViewImpl extends ESViewComposite implements MyView {
    private static ModuleViewImplUiBinder uiBinder = GWT
            .create(ModuleViewImplUiBinder.class);

    interface ModuleViewImplUiBinder extends UiBinder<Widget, MyViewImpl> {
    }

    @UiField
    SpanElement nameSpan;
    @UiField
    SpanElement dateSpan;
    @UiField
    Anchor goodevening;
    @UiField
    Anchor goodmorning;
    private Activity activity;

    public MyViewImpl() {
        initWidget(uiBinder.createAndBindUi(this));
    }

    @Override
    public void setName(String name) {
        nameSpan.setInnerText(name);
    }

    @UiHandler("goodmorning")
    void onClickGoodMorning( @SuppressWarnings("unused") ClickEvent e) {
        activity.displayMorning();
    }

    @UiHandler("goodevening")
    void onClickGoodEvening( @SuppressWarnings("unused") ClickEvent e) {
        activity.displayEvening();
    }

    @Override
    public void setTime(Date result) {
        DateTimeFormat dtf = DateTimeFormat
                .getFormat(DateTimeFormat.PredefinedFormat.HOUR24_MINUTE_SECOND);
        dateSpan.setInnerText(dtf.format(result));
    }

    @Override
    public void setActivity(Activity activity) {
        this.activity = activity;
    }



    @Override
	public void initContextPanel() {
    }

}
