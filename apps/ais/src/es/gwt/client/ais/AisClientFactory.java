package es.gwt.client.ais;

import es.gwt.client.ais.ui.MyView;
import es.gwt.client.ais.ui.viewer.ViewerView;
import es.gwt.client.ihm.ui.ClientFactory;


public interface AisClientFactory extends ClientFactory {
	public MyView getMyView() ;
	
	
    //////////////////////////////////////////////////////////////////
    /////////////////////////// Samples //////////////////////////////
    //////////////////////////////////////////////////////////////////
	public ViewerView getViewerView() ;
	
}
