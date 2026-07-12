package es.gwt.client.ais.ui.viewer;

import java.util.List;

import es.gwt.client.ais.place.viewer.ViewerPlace.MODE;
import es.gwt.client.ihm.ui.mvp.IMainView;
import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Properties;
import es.gwt.shared.ais.Annotation.Type;
import es.gwt.shared.ais.Document;
import es.gwt.shared.ais.Page;
import es.gwt.shared.ais.Stamp;
import es.gwt.shared.ais.Transformations;

public interface ViewerView extends IMainView {

    void setActivity(Activity activity);

    void init(Document document);
    
    void inloading();
    
    void showError(String message);

    void loadPage(Page page);
    
    void loadThumbnail(Page page);
    
    void initPagination(int index, int count);
    
    void refreshAnnotations(Document document);
    
    void refreshAnnotation(Annotation annot, boolean b);
    
    void selectAnnotType(Type selectedType, boolean b);
    
    void selectAnnotation(Annotation annot, boolean b);
    
    void setMode(MODE mode);
    
    void initStamps(List<Stamp> stamps);
    
    public interface Activity {

        void loadPage(int index);
        
        void loadThumbnail(int index);

        void incRotation(Transformations i);

//        void razRotation();

        void toggleFlipV();

        void toggleFlipH();

        void loadFirstPage();

        void previousPage();

        void nextPage();

        void lastPage();

        void selectAnnotType(Type type);

        void createAnnotation(int x, int y);

        void updateAnnotation(Annotation annot, boolean selected);

        void deleteAnnotation(Annotation annot);

        void setCurrentAnnotation(String id);

        void moveAnnotation(String annotationId, int x, int y);

        void resizeAnnotation(String annotationId, int w, int h);

        void setAnnotProperies(Properties props);

        void download(String uri);
    }

    

   

   

    


    


   


   


   

    

   

    

}