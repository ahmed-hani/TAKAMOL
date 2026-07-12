package es.gwt.client.ais;

import es.gwt.client.ais.ui.MyView;
import es.gwt.client.ais.ui.MyViewImpl;
import es.gwt.client.ais.ui.viewer.ViewerView;
import es.gwt.client.ais.ui.viewer.ViewerViewImpl;
import es.gwt.client.ihm.ui.AClientFactory;


public class AisClientFactoryImpl extends AClientFactory implements
       AisClientFactory {
    private static MyView myView;
    
    private static ViewerView viewer;

    @Override
    public MyView getMyView() {
        if ( myView == null) {
            myView = new MyViewImpl();
        }
        return myView;
    }

    //////////////////////////////////////////////////////////////////
    /////////////////////////// Samples //////////////////////////////
    //////////////////////////////////////////////////////////////////
    @Override
    public ViewerView getViewerView() {
        if ( viewer == null) {
            viewer = new ViewerViewImpl();
        }
        return viewer;
    }

}
    