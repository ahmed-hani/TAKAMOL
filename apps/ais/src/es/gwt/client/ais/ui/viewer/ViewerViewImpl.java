package es.gwt.client.ais.ui.viewer;

import java.util.List;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.NativeEvent;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.event.dom.client.DomEvent;
import com.google.gwt.resources.client.CssResource;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.ui.Anchor;
import com.google.gwt.user.client.ui.DeckLayoutPanel;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.client.ais.place.viewer.ViewerPlace.MODE;
import es.gwt.client.ais.ui.viewer.annotations.AnnotationsWidget;
import es.gwt.client.ais.ui.viewer.main.MainWidget;
import es.gwt.client.ais.ui.viewer.toolbar.Toolbar;
import es.gwt.client.ihm.ui.ESViewComposite;
import es.gwt.shared.ais.AisRights;
import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Properties;
import es.gwt.shared.ais.Annotation.Type;
import es.gwt.shared.ais.Document;
import es.gwt.shared.ais.Page;
import es.gwt.shared.ais.Stamp;
import es.gwt.shared.ais.Transformations;
import es.gwt.shared.ihm.rights.IRights;

public class ViewerViewImpl extends ESViewComposite implements ViewerView {

    interface Style extends CssResource {

        String main_document_large();

        String main_document_default();

        String main_annotation_open();

        String main_annotation_close();

    }

    private static ViewerViewUiBinder uiBinder = GWT
            .create(ViewerViewUiBinder.class);

    interface ViewerViewUiBinder extends UiBinder<Widget, ViewerViewImpl> {
    }

    ViewerView.Activity viewerActivity;

    
    
    @UiField
    FlowPanel mainToolbar;
    @UiField
    FlowPanel mainAnnotations;
    @UiField
    FlowPanel mainDocument;
    
    
    @UiField
    DeckLayoutPanel deck;
    
    @UiField
    FlowPanel notsupported;
    @UiField
    FlowPanel main;
    @UiField
    FlowPanel loading;
    @UiField
    FlowPanel error;
    @UiField
    Label errorMessage;
    
    @UiField
    Anchor downloadDocument;
    
    
    @UiField
    Style style;
    
    Toolbar toolbar;
    AnnotationsWidget aw;
    MainWidget mw;
    MODE mode;
    boolean annotsOpened;

    
    public ViewerViewImpl() {
        initWidget(uiBinder.createAndBindUi(this));
        deck.setAnimationDuration(200);
        
        
        
        
        toolbar = new Toolbar() {
            @Override
            public void zoomPlus() {
                mw.incrementZoom(25);
            }

            @Override
            public void zoomMinus() {
                mw.incrementZoom(-25);

            }

            @Override
            public void zoomDefault() {
                mw.setZoomDefault();
            }

            @Override
            public void rotateLeft() {
                viewerActivity.incRotation(Transformations.rotation_270);
            }

            @Override
            public void rotateRight() {
                viewerActivity.incRotation(Transformations.rotation_90);
            }

            @Override
            public void rotateFull() {
//                viewerActivity.razRotation();
            }

            @Override
            public void flipV() {
//                mw.setFullHeight();
                
                viewerActivity.toggleFlipV();
            }

            @Override
            public void flipH() {
//                mw.setFullWidth();
                //mw.setZoom(100);
                viewerActivity.toggleFlipH();
            }

            @Override
            public void toggleAnnots() {
                setVisibleAnnots(!annotsOpened);
            }

           

            @Override
            public void viewFull() {
                NativeEvent event = com.google.gwt.dom.client.Document.get()
                        .createKeyPressEvent(false, false, false, false, 122);
                DomEvent.fireNativeEvent(event, this);
            }

            @Override
            public void paginationFirst() {
                viewerActivity.loadFirstPage();

            }

            @Override
            public void paginationPrevious() {
                viewerActivity.previousPage();

            }

            @Override
            public void paginationNext() {
                viewerActivity.nextPage();

            }

            @Override
            public void paginationLast() {
                viewerActivity.lastPage();

            }

            @Override
            public void fitH() {
                mw.setFullHeight();
            }

            @Override
            public void fitW() {
                mw.setFullWidth();
            }
        };
        mainToolbar.add(toolbar);

        aw = new AnnotationsWidget() {
            @Override
            public void clickAnnotation(Annotation annotation) {
                viewerActivity.setCurrentAnnotation(annotation.getId());
            }

            @Override
            public void onSelectAnnotType(Type type) {
                viewerActivity.selectAnnotType(type);
            }

            @Override
            public void clickPage(int index) {
                viewerActivity.loadPage(index);
            }
        };
        
        mainAnnotations.add(aw);

        mw = new MainWidget() {
            @Override
            public void onCreateAnnotation(int x, int y) {
                viewerActivity.createAnnotation(x, y);
            }
            @Override
            public void onUpdateAnnotation(Annotation annot, boolean selected) {
                viewerActivity.updateAnnotation(annot, selected);
            }
            @Override
            public void onDeleteAnnotation(Annotation annot) {
                viewerActivity.deleteAnnotation(annot);
                
            }
            @Override
            public void onSelectAnnotation(String id) {
                viewerActivity.setCurrentAnnotation(id);
                
            }
            @Override
            public void onChangePage(int index) {
                viewerActivity.loadPage(index);
            }
            
            @Override
            public void onSlidePage(int index) {
                viewerActivity.loadThumbnail(index);
                
            }
            
            @Override
            public void onMoveAnnotation(String id, int x, int y) {
                viewerActivity.moveAnnotation(id, x, y);
                
            }
            @Override
            public void onResizeAnnotation(String id, int w, int h) {
                viewerActivity.resizeAnnotation(id, w, h);
            }
            @Override
            public void onNextPage() {
                viewerActivity.nextPage();
                
            }
            @Override
            public void onPrevPage() {
                viewerActivity.previousPage();
            }
            @Override
            public void setAnnotProperties(Properties props) {
                viewerActivity.setAnnotProperies(props);
            }
           
          
            
        };
        mainDocument.add(mw);

        setVisibleAnnots(false);
        toolbar.setVisibleAnnations(false);
    }
    
    
    @Override
    public void applyRights(IRights rights) {
        if (mode==MODE.UPDATE && rights.hasRight(AisRights.Action.ANNOTATE.name())) {
            
            setVisibleAnnots(true);
            toolbar.setVisibleAnnations(true);
        }
    }
    
    
    
    private void setVisibleAnnots(boolean visible) {
        annotsOpened = visible;
        mw.displayToolbar(visible);
        if (!visible) {
            mainAnnotations.removeStyleName(style
                    .main_annotation_open());
            mainDocument.removeStyleName(style.main_document_default());

            mainAnnotations.addStyleName(style.main_annotation_close());
            mainDocument.addStyleName(style.main_document_large());
        } else {
           
            mainAnnotations.removeStyleName(style
                    .main_annotation_close());
            mainDocument.removeStyleName(style.main_document_large());

            mainAnnotations.addStyleName(style.main_annotation_open());
            mainDocument.addStyleName(style.main_document_default());
        }
    }
    

    @Override
    public void init(Document document) {
        
        int size =  document.getPages().size();
        mw.initSlider(size);
        loadAnnotations(document);
        if (size >0) {
            deck.showWidget(main);
            viewerActivity.loadPage(document.getBookMarkedPage().getIndex());
        }
        else {
            final String uri = document.getUri();
            deck.showWidget(notsupported);
            downloadDocument.addClickHandler(new ClickHandler() {
                @Override
                public void onClick(ClickEvent event) {
                    viewerActivity.download(uri);
                }
            });
        }
        
    }
    
    


    @Override
    public void loadPage(Page page) {
       
        mw.loadImage(page);
        //mw.refreshAnnotations(page);
        Annotation ca = page.getCurrentAnnotation();
        if (ca != null) {
            selectAnnotation(ca, true);
        }
        toolbar.setTransformationsEnabled(page.getAnnotations());
        
    }
    
    @Override
    public void loadThumbnail(Page page) {
        mw.loadThumbnail(page);
    }


    private void loadAnnotations(Document document) {
        aw.loadAnnotations(document);
        toolbar.loadAnnotations(document.getAnnotations());
    }

    @Override
    public void initContextPanel() {
        //

    }

    @Override
    public void setActivity(Activity activity) {
        viewerActivity = activity;

    }

    @Override
    public void initPagination(int index, int count) {
        toolbar.initPagination(index, count);
        mw.initPagination(index);
    }

    @Override
    public void refreshAnnotations(Document doc) {
        aw.refreshAnnotations(doc);
        Page cp = doc.getCurrentPage();
        mw.refreshAnnotations(cp);
        toolbar.loadAnnotations(doc.getAnnotations());
        toolbar.setTransformationsEnabled(cp.getAnnotations());
    }
    
    @Override
    public void refreshAnnotation(Annotation annot, boolean selected) {
        aw.refreshAnnotation(annot, selected);
        mw.refreshAnnotation(annot, selected);
    }

    @Override
    public void selectAnnotType(Type selectedType, boolean selected) {
        aw.selectAnnotType(selectedType, selected);
        mw.selectAnnotType(selectedType, selected);
    }

    @Override
    public void selectAnnotation(Annotation annot, boolean selected) {
        aw.selectAnnotation(annot, selected);
        mw.selectAnnotation(annot, selected);
    }


    @Override
    public void setMode(MODE mode) {
        this.mode = mode; 
        
    }

    @Override
    public void initStamps(List<Stamp> stamps) {
        mw.initStamps(stamps);
    }


    @Override
    public void inloading() {
       deck.showWidget(loading);
    }


    @Override
    public void showError(String message) {
        deck.showWidget(error);
        errorMessage.setText(message);
    }


   

    


}
