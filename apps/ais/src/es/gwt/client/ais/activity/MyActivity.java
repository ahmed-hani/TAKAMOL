package es.gwt.client.ais.activity;

import com.google.gwt.core.client.GWT;
import com.google.gwt.event.shared.EventBus;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.AcceptsOneWidget;

import es.gwt.client.ais.AisClientFactory;
import es.gwt.client.ais.AisService;
import es.gwt.client.ais.AisServiceAsync;
import es.gwt.client.ais.place.MyPlace;
import es.gwt.client.ais.ui.MyView;
import es.gwt.client.ihm.activity.AMainViewActivity;
import es.gwt.client.ihm.ui.mvp.ESPlaceHistoryMapper;
import es.gwt.shared.ihm.rights.IRights;

public class MyActivity extends AMainViewActivity implements MyView.Activity {
    MyView myview;

    private AisServiceAsync AisService = GWT.create(AisService.class);

    public MyActivity(MyPlace place, AisClientFactory clientFactory, ESPlaceHistoryMapper placeHistoryMapper) {
        super(place, clientFactory, placeHistoryMapper);
        this.myview = clientFactory.getMyView();
    }


    @Override
    public void start(AcceptsOneWidget panel, EventBus eventBus) {
        MyPlace currentPlace =  (MyPlace) place;

        myview.setName(currentPlace.getParam1());
        myview.setActivity(this);
        init(panel, myview);

    }


    @Override
    public void displayMorning() {
        MyPlace mp = new MyPlace();
        mp.setParam1("morning");
        goTo(mp);
    }


    @Override
    public void displayEvening() {
        MyPlace mp = new MyPlace();
        mp.setParam1("evening");
        goTo(mp);
    }


	@Override
	public void getRights(AsyncCallback<IRights> callBack) {
		// use stub Rights
		// callBack.onSuccess(IRights.ALL);
		// or call server method
		AisService.getAisRights(callBack);
	}




}
