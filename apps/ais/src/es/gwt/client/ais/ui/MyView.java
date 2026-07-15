package es.gwt.client.ais.ui;

import java.util.Date;

import es.gwt.client.ihm.ui.mvp.IMainView;

public interface MyView extends IMainView {
    void setName(String helloName);

    void setTime(Date result);

    void setActivity(Activity activity);

    public interface Activity  {
        void displayMorning();

        void displayEvening();
    }

}