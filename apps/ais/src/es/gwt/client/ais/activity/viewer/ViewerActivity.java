package es.gwt.client.ais.activity.viewer;



import java.util.List;

import com.google.gwt.core.client.GWT;
import com.google.gwt.event.shared.EventBus;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.AcceptsOneWidget;

import es.gwt.client.ais.AisClientFactory;
import es.gwt.client.ais.AisService;
import es.gwt.client.ais.AisServiceAsync;
import es.gwt.client.ais.place.viewer.ViewerPlace;
import es.gwt.client.ais.ui.viewer.ViewerView;
import es.gwt.client.ihm.ESAsyncCallback;
import es.gwt.client.ihm.activity.AMainViewActivity;
import es.gwt.client.ihm.ui.mvp.ESPlaceHistoryMapper;
import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Properties;
import es.gwt.shared.ais.Annotation.Type;
import es.gwt.shared.ais.Document;
import es.gwt.shared.ais.Page;
import es.gwt.shared.ais.Stamp;
import es.gwt.shared.ais.Transformations;
import es.gwt.shared.ihm.ais.DocLocation;
import es.gwt.shared.ihm.doc.ESDoc;
import es.gwt.shared.ihm.rights.IRights;

public class ViewerActivity extends AMainViewActivity implements ViewerView.Activity {
    ViewerPlace viewerplace;
    ViewerView view;
    
    Document document;
    
    Annotation.Type selectedType;
    
    private AisServiceAsync aisService = GWT.create(AisService.class);
    private es.gwt.client.ihm.ui.mvp.AisServiceAsync ihmServiceAIS = GWT.create(es.gwt.client.ihm.ui.mvp.AisService.class);
    
    private Page lastPageAsked;
    
    private Annotation.Properties annotProperties;
    
    private int thumbnailIndex;
    
    public ViewerActivity(ViewerPlace place, AisClientFactory clientFactory,
            ESPlaceHistoryMapper placeHistoryMapper) {
        super(place, clientFactory, placeHistoryMapper);
        this.viewerplace = place;
        this.view = clientFactory.getViewerView();
        this.annotProperties = new Annotation.Properties();
        this.thumbnailIndex = -1;
    }

    @Override
    public void start(AcceptsOneWidget panel, EventBus eventBus) {
        view.setActivity(this);
        view.inloading();
        init(panel, view);

        aisService.getStamps(new ESAsyncCallback<List<Stamp>>() {
            @Override
            public void onSuccess(List<Stamp> result) {
                view.initStamps(result);
            }
        });
        
        view.setMode(viewerplace.getMode());
        
        aisService.getDocument(viewerplace.getUri(), new AsyncCallback<Document>() {
            @Override
            public void onFailure(Throwable caught) {
                view.showError(caught.getMessage());
            }

            @Override
            public void onSuccess(Document result) {
                document = result;
                view.init(result);
            }
        });
        
        
        
    }

    @Override
    public void getRights(AsyncCallback<IRights> callBack) {
        aisService.getAisRights(callBack);
    }

     

    @Override
    public void loadPage(int pageIndex) {
        Page cp = document.getCurrentPage();
        if (cp == null || cp.getIndex() != pageIndex  ) {
            resetCurrentAnnotation();
            Page page = document.getPage(pageIndex);
            document.setCurrentPage(page);
            loadPage(page);
        }
        
        
    }
    
    @Override
    public void loadThumbnail(int pageIndex) {
        if (pageIndex != thumbnailIndex) {
        
            Page page = document.getPage(pageIndex);
            loadPage(page, new PageLoader() {
                @Override
                public void loadPage(Page page) {
                    view.loadThumbnail(page);
                }
    
              
            });
            thumbnailIndex = pageIndex;
        }
        
    }
    private void loadPage(Page page) {
        final ViewerActivity self = this;
        loadPage(page, new PageLoader() {
            @Override
            public void loadPage(Page page) {
                self.loadReadyPage(page);
            }
        });
    }
    
    private void loadPage(Page page, final PageLoader handler) {
        if (page != null) {
            if (page.isTemporary()) {
                lastPageAsked = page;
                aisService.getPage(document, page, Transformations.none, new AsyncCallback<Page>() {
                    @Override
                    public void onFailure(Throwable caught) {
                        System.out.println(caught.getMessage());
                    }
                    @Override
                    public void onSuccess(Page result) {
                        
                        if (lastPageAsked.getIndex() == result.getIndex()) {
                            lastPageAsked.setTemporary(false);
                            handler.loadPage(result);
                           
                        }
                    }
                });
            }
            handler.loadPage(page);
            
        }
    }
    
    
    static public abstract  class   PageLoader {
        public abstract void loadPage(Page page);
    }
    
    

    private void loadReadyPage(Page result) {
        view.loadPage(result);
        view.initPagination(result.getIndex(), document.getCount());
    }
    

    @Override
    public void incRotation(Transformations rotation) {
        final Page cp = document.getCurrentPage();
        aisService.getPage(document, cp, rotation, new ESAsyncCallback<Page>() {
            @Override
            public void onSuccess(Page result) {
                cp.setUri(result.getUri());
                view.loadPage(result);
            }
        });
        
    }

    @Override
    public void toggleFlipV() {
        final Page cp = document.getCurrentPage();
        aisService.getPage(document, cp, Transformations.flip_vertical, new ESAsyncCallback<Page>() {
            @Override
            public void onSuccess(Page result) {
                cp.setUri(result.getUri());
                view.loadPage(result);
            }
        });
        
    }

    @Override
    public void toggleFlipH() {
        final Page cp = document.getCurrentPage();
        aisService.getPage(document, cp, Transformations.flip_horizontal, new ESAsyncCallback<Page>() {
            @Override
            public void onSuccess(Page result) {
                cp.setUri(result.getUri());
                view.loadPage(result);
                
            }
        });
        
    }

    @Override
    public void loadFirstPage() {
        resetCurrentAnnotation();
        Page page = document.getFirstPage();
        loadPage(page);
    }

    @Override
    public void previousPage() {
        resetCurrentAnnotation();
        Page page = document.getPreviousPage();
        loadPage(page);
    }

    @Override
    public void nextPage() {
        resetCurrentAnnotation();
        Page page = document.getNextPage();
        loadPage(page);        
    }

    @Override
    public void lastPage() {
        resetCurrentAnnotation();
        Page page = document.getLastPage();
        loadPage(page);        
    }

    @Override
    public void selectAnnotType(Type type) {
        annotProperties.clear();
        if (selectedType != null) {
            view.selectAnnotType(selectedType, false);
        }
        if (type != selectedType) {
            resetCurrentAnnotation();
            selectedType = type;
            view.selectAnnotType(selectedType, true);
            if (selectedType == Annotation.Type.BOOKMARK ) {
                createAnnotation(0,0);
            }
        }
        else {
            selectedType = null;
        }
    }

    @Override
    public void createAnnotation(int x, int y) {
        Page page = document.getCurrentPage();
        if (page != null) {
            Annotation ca = page.getCurrentAnnotation();
            
            if (selectedType != null) {
                Annotation annot = new Annotation();
                annot.setText(" ");
                annot.setType(selectedType);
                annot.setClientX(x);
                annot.setClientY(y);
                annot.setHeight(1000);
                annot.setWidth(2000);
                annot.setPageIndex(document.getCurrentPage().getIndex());
                
                annot.addAllProperties(annotProperties);
                
                aisService.insertAnnotation(document, annot, new ESAsyncCallback<Document>() {
                    @Override
                    public void onSuccess(Document result) {
                        document = result;
                        
                        view.refreshAnnotations(document);
                        view.selectAnnotType(selectedType, false);
                        annotProperties.clear();
                        selectedType = null;
                        
                        
                    }
                });
                
                
            }
            else if (ca!=null) {
              page.setCurrentAnnotation(null);
              view.selectAnnotation(ca, false);
            }
        }
        
    }

    

    
    public void updateAnnotation(Annotation annot, boolean changeOwner, final boolean selected) {
        setCurrentAnnotation(annot);
        aisService.updateAnnotation(document, annot, changeOwner, new ESAsyncCallback<Annotation>() {
            @Override
            public void onSuccess(Annotation result) {
                
                document.replaceAnnotation(result);
                view.refreshAnnotation(result, selected);
                
            }
        });
        
    }
    
    @Override
    public void updateAnnotation(Annotation annot, final boolean selected) {
        updateAnnotation(annot, true, selected) ;
        
    }

    @Override
    public void deleteAnnotation(Annotation annot) {
        
        aisService.deleteAnnotation(annot, new ESAsyncCallback<Annotation>() {
            @Override
            public void onSuccess(Annotation result) {
                Page cp = document.getPage(result.getPageIndex()); 
                cp.removeAnnotation(result);
                cp.setCurrentAnnotation(null);
                view.refreshAnnotations(document);
            }
        });
        
    }

    @Override
    public void setCurrentAnnotation(String annotId) {
        Annotation annot = document.getAnnotation(annotId);
        setCurrentAnnotation(annot);
    }
    
    private void resetCurrentAnnotation() {
        Page page = document.getCurrentPage();
        if (page != null) {
            Annotation ca = page.getCurrentAnnotation();
            if (ca != null) {
                view.selectAnnotation(ca, false);
                page.setCurrentAnnotation(null);
            }
        }
    }
        
    private void setCurrentAnnotation(Annotation annot) {
        
        Page page = document.getCurrentPage();
       
        if (annot.getPageIndex() != page.getIndex()) {
            changePageAnnotation(annot);
        }
        else {
            Annotation ca = page.getCurrentAnnotation();
            if (annot!= null && !annot.equals(ca)) {
                if (ca != null) {
                    view.selectAnnotation(ca, false);
                }
                page.setCurrentAnnotation(annot);
                view.selectAnnotation(annot, true);
            }
        }
    }
    
    

    private void changePageAnnotation(Annotation annot) {
        resetCurrentAnnotation();
        Page page = document.getPage(annot.getPageIndex());
        document.setCurrentPage(page);
        page.setCurrentAnnotation(annot);
        loadPage(page);
    }

    @Override
    public void moveAnnotation(String id, int x, int y) {
        setCurrentAnnotation(id); 
        
        Page page = document.getCurrentPage();
        Annotation annot = page.getAnnotation(id);
        annot.setClientX(x);
        annot.setClientY(y);
        updateAnnotation(annot, false, true);
        
        
    }

    @Override
    public void resizeAnnotation(String id, int w, int h) {
        setCurrentAnnotation(id); 
        
        Page page = document.getCurrentPage();
        Annotation annot = page.getAnnotation(id);
        annot.setWidth(w);
        annot.setHeight(h);
        updateAnnotation(annot, false, true);
    }

    @Override
    public void setAnnotProperies(Properties props) {
        annotProperties.putAll(props);
    }

    @Override
    public void download(String uri) {
        ihmServiceAIS.loadDoc(new ESDoc(uri, null, null, null, false), new ESAsyncCallback<DocLocation>() {
            @Override
            public void onSuccess(DocLocation result) {
                Window.open(result.getURL(), "download", "");
            }
        });
        
    }
    

    

    


}
