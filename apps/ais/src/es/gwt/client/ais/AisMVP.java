package es.gwt.client.ais;

import com.google.gwt.core.client.GWT;
import com.google.gwt.place.shared.Place;

import es.gwt.client.ais.mvp.ActivityMapperContext;
import es.gwt.client.ais.mvp.ActivityMapperMain;
import es.gwt.client.ais.mvp.AisPlaceHistoryMapper;
import es.gwt.client.ais.place.viewer.ViewerPlace;
import es.gwt.client.ihm.ui.ESActivityMapperContext;
import es.gwt.client.ihm.ui.ESActivityMapperMain;
import es.gwt.client.ihm.ui.mvp.AMVP;
import es.gwt.client.ihm.ui.mvp.ESPlaceHistoryMapper;

public class AisMVP extends AMVP<AisClientFactory> {

    private Place defaultPlace = new ViewerPlace("getdocs:///DocMapCSDOCS.dPortal/40");

    @Override
    public Place getDefaultPlace() {
        return defaultPlace;
    }

    @Override
    public AisClientFactory getClientFactory() {
        return GWT.create(AisClientFactory.class);
    }

    @Override
    public ESPlaceHistoryMapper getPlaceHistoryMapper() {
        return GWT.create(AisPlaceHistoryMapper.class);
    }

    @Override
    public ESActivityMapperMain<AisClientFactory> getActivityMapperMain() {
        return GWT.create(ActivityMapperMain.class);
    }

    @Override
    public ESActivityMapperContext<AisClientFactory> getActivityMapperContext() {
        return GWT.create(ActivityMapperContext.class);
    }

}
