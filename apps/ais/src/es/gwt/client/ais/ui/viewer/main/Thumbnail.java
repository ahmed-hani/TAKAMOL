package es.gwt.client.ais.ui.viewer.main;

import com.google.gwt.core.client.GWT;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.Image;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.shared.ais.Page;

public class Thumbnail extends Composite  {

    private static ThumbnailUiBinder uiBinder = GWT
            .create(ThumbnailUiBinder.class);

    interface ThumbnailUiBinder extends UiBinder<Widget, Thumbnail> {
    }

    @UiField
    Image thumbnail;
    
    @UiField
    Label pageNumber;
    
    public Thumbnail() {
        initWidget(uiBinder.createAndBindUi(this));
    }

    
    public void load(Page page) {
        thumbnail.setUrl(page.getThumbUri());
        pageNumber.setText("Page" + " " + (page.getIndex()+1));
    }

    
   
}
