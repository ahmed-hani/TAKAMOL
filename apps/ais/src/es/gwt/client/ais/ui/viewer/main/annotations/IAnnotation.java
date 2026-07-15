package es.gwt.client.ais.ui.viewer.main.annotations;

import com.google.gwt.event.dom.client.DropEvent;
import com.google.gwt.user.client.ui.IsWidget;

import es.gwt.client.ais.ui.viewer.main.MainWidget;
import es.gwt.shared.ais.Annotation;

public interface IAnnotation extends IsWidget {
    String getId();

    

    void load(Annotation annot);

    void select(boolean b);



    void setRatioX(double f);
    void setRatioY(double f);

    public void createDraggable(boolean draggable);
    
    public boolean onDrop(MainWidget mw, DropEvent event);

}
