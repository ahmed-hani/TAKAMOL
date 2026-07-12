package es.gwt.client.ais.ui.viewer.main;

import java.util.Date;

import com.google.gwt.core.client.GWT;
import com.google.gwt.i18n.client.DateTimeFormat;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.client.ihm.locale.ESMessageManager;
import es.gwt.shared.ais.Annotation;

public class AnnotInfos extends Composite {

    @UiField
    FlowPanel container;
    
    @UiField
    Label annotOwner;
    
    @UiField
    Label annotDate;
    
    private static AnnotInfosUiBinder uiBinder = GWT
            .create(AnnotInfosUiBinder.class);

    interface AnnotInfosUiBinder extends UiBinder<Widget, AnnotInfos> {
    }

    public AnnotInfos() {
        initWidget(uiBinder.createAndBindUi(this));
    }
    
    
    

    public void setAnnotation(Annotation annot) {
        annotOwner.setText(ESMessageManager.getESMessages().infosUser(annot.getFullname()));
        
        Date date =  annot.getModifyDate();
        if (date!= null) {
            DateTimeFormat dtf = DateTimeFormat.getFormat("dd/MM/yyyy");
            annotDate.setText(ESMessageManager.getESMessages().infosDate(dtf.format(date)));
        }
    }

}
