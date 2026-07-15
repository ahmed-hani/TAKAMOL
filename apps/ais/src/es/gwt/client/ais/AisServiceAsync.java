package es.gwt.client.ais;

import java.util.List;

import com.google.gwt.user.client.rpc.AsyncCallback;

import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Document;
import es.gwt.shared.ais.Page;
import es.gwt.shared.ais.Stamp;
import es.gwt.shared.ais.Transformations;
import es.gwt.shared.ihm.rights.IRights;

public interface AisServiceAsync {

    void getAisRights(AsyncCallback<IRights> callBack);

    void getDocument(String uri, AsyncCallback<Document> callback);

    void getPage(Document document, Page Page, Transformations withTransforamtion, AsyncCallback<Page> callback);

    void insertAnnotation(Document document, Annotation annot,
            AsyncCallback<Document> callback);
    
    void updateAnnotation(Document document, Annotation annot, boolean changeOwner,
            AsyncCallback<Annotation> callback);

    void deleteAnnotation(Annotation annot, AsyncCallback<Annotation> callback);

    void getStamps(AsyncCallback<List<Stamp>> asyncCallback);

}
