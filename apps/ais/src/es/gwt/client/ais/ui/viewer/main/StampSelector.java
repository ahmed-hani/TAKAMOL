package es.gwt.client.ais.ui.viewer.main;

import java.util.List;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.Element;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.resources.client.ClientBundle;
import com.google.gwt.resources.client.ImageResource;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Image;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Stamp;

public abstract class StampSelector extends Composite {

    private static final double STAMPSELECTOR_WIDTH = 200;
    private static StampSelectorUiBinder uiBinder = GWT
            .create(StampSelectorUiBinder.class);

    interface StampSelectorUiBinder extends UiBinder<Widget, StampSelector> {
    }
    
    interface Resources extends ClientBundle {
        @Source("stamp_notfound.png")
        ImageResource noStampsFound();
    }

    Resources resources = GWT.create(Resources.class);
    
    @UiField
    FlowPanel container;


    public StampSelector() {
        initWidget(uiBinder.createAndBindUi(this));
        
    }
    
    public void initStamps(List<Stamp> stamps) {
        if (stamps!=null && stamps.size()>0) {
            for (Stamp stamp : stamps) {
                FlowPanel fp = new FlowPanel();
                fp.setLayoutData(stamp);
                
                fp.getElement().setInnerHTML(stamp.getHtml());
                Element child = (Element) fp.getElement().getFirstChild();
                child.getStyle().setProperty("height", getThumbnailHeight(stamp)+"px");
    
                fp.getElement().getStyle().setProperty("border", "3px solid #292a2b");
                fp.addDomHandler(new ClickHandler() {
    
                    @Override
                    public void onClick(ClickEvent event) {
                        Object source = event.getSource();
                        if (source instanceof FlowPanel) {
                            FlowPanel fp = (FlowPanel) source;
                            Stamp stp = (Stamp)fp.getLayoutData();
                            onSelectStamp(stp);
                            event.stopPropagation();
                        }
    
                    }
    
                }, ClickEvent.getType());
                container.add(fp);
            }
        }
        else {
            FlowPanel fp = new FlowPanel();
            Image img = new Image(resources.noStampsFound());
            fp.add(img);
            container.add(fp);
        }
    }
    
    
    
    public double getThumbnailHeight(Stamp stamp) {
        return stamp.getHeight()/stamp.getWidth() * STAMPSELECTOR_WIDTH;
    }

    public abstract void onSelectStamp(Stamp stamp);

}
