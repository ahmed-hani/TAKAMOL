package es.gwt.client.ais.mvp;

import com.google.gwt.activity.shared.Activity;
import com.google.gwt.place.shared.Place;

import es.gwt.client.ais.AisClientFactory;
import es.gwt.client.ais.activity.MyActivity;
import es.gwt.client.ais.activity.viewer.ViewerActivity;
import es.gwt.client.ais.place.MyPlace;
import es.gwt.client.ais.place.viewer.ViewerPlace;
import es.gwt.client.ihm.ui.ESActivityMapperMain;

public class ActivityMapperMain<T extends AisClientFactory> extends ESActivityMapperMain<T>  {

    /**
     * Map each Place to its corresponding Activity. This would be a great use
     * for GIN.
     */
    @Override
    public Activity getSpecificActivity(Place place) {
        // This is begging for GIN
        Activity activity = null;
        if (place instanceof MyPlace) {
            activity = new MyActivity(
                    (MyPlace) place,
                    clientFactory,
                    placeHistoryMapper);
        }
        
        //////////////////////////////////////////////////////////////////
        /////////////////////////// Samples //////////////////////////////
        //////////////////////////////////////////////////////////////////
        
        
        
        else if (place instanceof ViewerPlace) {
            activity = new ViewerActivity((ViewerPlace) place, clientFactory, placeHistoryMapper);
        }
        
       
        return activity;
    }

}
