package es.gwt.client.ais.ui.viewer.annotations;

import com.google.gwt.core.client.GWT;
import com.google.gwt.resources.client.ClientBundle;
import com.google.gwt.resources.client.CssResource;
import com.google.gwt.resources.client.ImageResource;

public interface AnnotationWidgetResources extends ClientBundle {
    public interface Style extends CssResource {
      
        
        String userAnnotInnerContainer();
        
        String userAnnotTypeIcon();
        
        String userAnnotType();
        
        String userAnnotImg();
        
        String userAnnot();
        
        String userAnnotLabel();
        
        String userAnnotOwner();
           
    }

    AnnotationWidgetResources INSTANCE = GWT
            .create(AnnotationWidgetResources.class);

    @Source("icon_userAnnotRuler.png")
    ImageResource iconRuler();

    @Source("icon_userAnnotBookmark.png")
    ImageResource iconBookmark();

    @Source("icon_userAnnotInfobulle.png")
    ImageResource iconBubble();

    @Source("icon_userAnnotSimple.png")
    ImageResource iconSimple();

    @Source("icon_userAnnotSurlignage.png")
    ImageResource iconUnderline();

    @Source("icon_userAnnotTampon.png")
    ImageResource iconStamp();

    /**
     * The Css.
     * 
     * @return the resource
     */
    @Source("AnnotationWidget.css")
    Style style();
}
