package es.gwt.client.ais.ui.viewer.main;

import java.util.List;

import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.Style.Unit;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.event.dom.client.DragOverEvent;
import com.google.gwt.event.dom.client.DragOverHandler;
import com.google.gwt.event.dom.client.DropEvent;
import com.google.gwt.event.dom.client.DropHandler;
import com.google.gwt.event.dom.client.KeyCodes;
import com.google.gwt.event.dom.client.KeyDownEvent;
import com.google.gwt.event.dom.client.KeyDownHandler;
import com.google.gwt.event.dom.client.LoadEvent;
import com.google.gwt.event.dom.client.LoadHandler;
import com.google.gwt.event.dom.client.MouseDownEvent;
import com.google.gwt.event.dom.client.MouseDownHandler;
import com.google.gwt.event.dom.client.MouseMoveEvent;
import com.google.gwt.event.dom.client.MouseMoveHandler;
import com.google.gwt.event.dom.client.MouseUpEvent;
import com.google.gwt.event.dom.client.MouseUpHandler;
import com.google.gwt.event.dom.client.MouseWheelEvent;
import com.google.gwt.event.dom.client.MouseWheelHandler;
import com.google.gwt.event.logical.shared.ResizeEvent;
import com.google.gwt.event.logical.shared.ResizeHandler;
import com.google.gwt.event.logical.shared.ValueChangeEvent;
import com.google.gwt.event.logical.shared.ValueChangeHandler;
import com.google.gwt.resources.client.CssResource;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.Event;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.Window.ClosingEvent;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.HTMLPanel;
import com.google.gwt.user.client.ui.Image;
import com.google.gwt.user.client.ui.ResizeLayoutPanel;
import com.google.gwt.user.client.ui.Widget;

import es.gwt.client.ais.ui.viewer.main.annotations.HTMLAnnotationPanel;
import es.gwt.client.ais.ui.viewer.main.annotations.IAnnotation;
import es.gwt.client.ais.ui.viewer.slider.SliderBarVertical;
import es.gwt.client.ais.ui.viewer.slider.SliderBarVertical.SlideEvent;
import es.gwt.client.ais.ui.viewer.slider.SliderBarVertical.SlideHandler;
import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Font;
import es.gwt.shared.ais.Annotation.FontStyle;
import es.gwt.shared.ais.Annotation.Properties;
import es.gwt.shared.ais.Annotation.Type;
import es.gwt.shared.ais.Page;
import es.gwt.shared.ais.Stamp;

public abstract class MainWidget extends Composite {
    
    
   
    interface Style extends CssResource {
        String scrolling();
    }

    private static MainWidgetUiBinder uiBinder = GWT
            .create(MainWidgetUiBinder.class);

    interface MainWidgetUiBinder extends UiBinder<Widget, MainWidget> {
    }
    
  
    
    @UiField
    Image document;
    
    @UiField
    Style style;
    
    @UiField
    ResizeLayoutPanel resizeContainer;
    
    @UiField
    FlowPanel innercontainer;
    
    @UiField
    ExtendedContainer container;
    
    @UiField
    HTMLPanel annotsContainer;
    
    @UiField
    FlowPanel slideContainer;
    
    @UiField
    Thumbnail thumbnail;
    

    int zoom;
    
    CssPosition position;
        
    HTMLAnnotationPanel annotsPanel;
    
    Page page;
    
    Toolbar toolbar;
    
    SliderBarVertical sb;
    
    Annotation currentAnnotation;
      
    
    
    ColorPicker cp;
    
    StampSelector stp;
    
    AnnotInfos ai;
    
    
    
    boolean scroll;
    float origX, origY;
    float origLeft, origTop;
    static CssPosition fullHeightPosition = new CssPosition(-1, -1, 100, 100);
    static CssPosition fullWidthPosition = new CssPosition(100, 100, -1, -1);
    static CssPosition page100Position = new CssPosition(100, -1, 100, -1);

    public MainWidget() {
    	 Window.addWindowClosingHandler(new Window.ClosingHandler()
         {
          @Override
          public void onWindowClosing(ClosingEvent event)
          {
        	  if (currentAnnotation != null) {
        		  selectAnnotation(currentAnnotation, false);
        		  event.setMessage("");
        	  }
         }
         });
    	
    	
    	
    	
    	
//        HTMLPanel hp = uiBinder.createAndBindUi(this);
        initWidget(uiBinder.createAndBindUi(this));
        position = new CssPosition(page100Position);
        
        final MainWidget self = this;
        toolbar = new Toolbar() {
            @Override
            public void toggleFontStyle(Annotation annot, FontStyle style) {
                self.toggleFontStyle(annot, style);
            }
            
           

            @Override
            public void onDeleteAnnotation(Annotation annot) {
                self.onDeleteAnnotation(annot);
            }

           
            @Override
            public void onChangeFontAnnotation(Annotation annot, Font font) {
                annot.setFont(font);
                onUpdateAnnotation(annot, true);
            }

            @Override
            public void onChangeFontSizeAnnotation(Annotation annot, String size) {
                annot.setFontSize(Integer.parseInt(size));
                onUpdateAnnotation(annot, true);
                
            }

           



            @Override
            public void toggleColorPicker() {
                setColorPickerVisible(!cp.isVisible());
                
            }

            @Override
            public void toggleStamp() {
                setStampVisible(!stp.isVisible());
            }
            
            @Override
            public void toggleInfos() {
                setInfosVisible(!ai.isVisible());
            }

            



            @Override
            public void onSelectStamp(Annotation annotation, Stamp stamp) {
                //
                
            }

        };
        innercontainer.add(toolbar);
        annotsPanel = new HTMLAnnotationPanel() {
            
            @Override
            public void onSelectAnnotation(IAnnotation annotation) {
                self.onSelectAnnotation(annotation.getId());
            }
            
            @Override
            public void onTextChange(Annotation  annot, String text) {
                annot.setText(text);
                self.onUpdateAnnotation(annot, false);
            }
            
            
            
        };
        annotsContainer.add(annotsPanel);
        
        
        
        annotsContainer.addDomHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                int x = event.getX() * 10000 / document.getOffsetWidth();
                int y = event.getY() * 10000 / document.getOffsetHeight();
                onCreateAnnotation(x, y);
            }
        }, ClickEvent.getType());
        
        document.addLoadHandler(new LoadHandler() {
            @Override
            public void onLoad(LoadEvent event) {
                shiftImgAndAnnotsPosition();
                refreshZoom();
                centerImgDocument();
                
                refreshAnnotations(page); 
                if (sb != null) {
                    sb.onResize();
                }   
            }
        });
        
        resizeContainer.addResizeHandler(new ResizeHandler() {
            @Override
            public void onResize(ResizeEvent event) {
                refreshAnnotations(page); 
                if (sb != null) {
                    sb.onResize();
                }
            }
        });
        
        
        
        // required: you must add dragoverhandler to create a target
        annotsContainer.addDomHandler(new DragOverHandler() {
            @Override
            public void onDragOver(DragOverEvent event) {
                
            }
        }, DragOverEvent.getType());

        // add drop hanlder
        annotsContainer.addDomHandler(new DropHandler() {
            @Override
            public void onDrop(DropEvent event) {
                // prevent the native text drop
                event.preventDefault();
                String id = event.getData("id");
                IAnnotation iannot =  annotsPanel.search(id);
                if (iannot != null) {
                    iannot.onDrop(self,  event);
                }
            }
        }, DropEvent.getType());
        
        
        scroll = false;
        
        container.addDomHandler(new MouseDownHandler() {
            
            @Override
            public void onMouseDown(MouseDownEvent event) {
                scroll = true;
                container.addStyleName(style.scrolling());
                origX = event.getClientX();
                origY = event.getClientY();
                // Call to DOM.getStyleAttribute is better than document.getElement().getStyle()...
                // for debug in GWT2.5 but is deprecated in GWT2.6 
//                origLeft = getFloatValueFromCss(DOM.getStyleAttribute(document.getElement(), "left"));
//                origTop = getFloatValueFromCss(DOM.getStyleAttribute(document.getElement(), "top"));
                origLeft = getFloatValueFromCss(document.getElement().getStyle().getLeft());
                origTop = getFloatValueFromCss(document.getElement().getStyle().getTop());
            }
        }, MouseDownEvent.getType());
        
        container.addDomHandler(new MouseMoveHandler() {
            
            @Override
            public void onMouseMove(MouseMoveEvent event) {
                if (scroll) {
                    float x = event.getClientX() - origX;
                    float y = event.getClientY() - origY;
                    checkCoordinatesAndUpdate(origLeft+x, origTop+y);
                }
            }
        }, MouseMoveEvent.getType());
        
        container.addDomHandler(new MouseUpHandler() {
            
            @Override
            public void onMouseUp(MouseUpEvent event) {
                if (scroll) {
                    refreshAnnotations(page);
                    container.removeStyleName(style.scrolling());
                }
                scroll = false;
            }
        }, MouseUpEvent.getType());
        
        container.addDomHandler(new KeyDownHandler() {
            
            @Override
            public void onKeyDown(KeyDownEvent event) {
                float x = 0,y = 0;
                switch (event.getNativeKeyCode()) {
                    case KeyCodes.KEY_UP:
                        y=-10;
                        break;
                    case KeyCodes.KEY_DOWN:
                        y=10;
                        break;
                    case KeyCodes.KEY_LEFT:
                        x=-10;
                        break;
                    case KeyCodes.KEY_RIGHT:
                        x=10;
                        break;
                    case KeyCodes.KEY_PAGEDOWN:
                        onNextPage();
                        break;
                    case KeyCodes.KEY_PAGEUP:
                        onPrevPage();
                        break;
                    case KeyCodes.KEY_TAB:
                        event.preventDefault();
                        event.stopPropagation();
                        if(event.isShiftKeyDown()) {
                            Annotation pa = annotsPanel.prevAnnotation(true);
                            onSelectAnnotation(pa.getId());
                        }
                        else {
                            Annotation na = annotsPanel.nextAnnotation(true);
                            onSelectAnnotation(na.getId());
                        }
                        
                        break;
                }
                if (currentAnnotation == null && (x!=0 || y!=0)) {
                    // Call to DOM.getStyleAttribute is better than document.getElement().getStyle()...
                    // for debug in GWT2.5 but is deprecated in GWT2.6
//                        origLeft = getFloatValueFromCss(DOM.getStyleAttribute(document.getElement(), "left"));
//                        origTop = getFloatValueFromCss(DOM.getStyleAttribute(document.getElement(), "top"));
                    origLeft = getFloatValueFromCss(document.getElement().getStyle().getLeft());
                    origTop = getFloatValueFromCss(document.getElement().getStyle().getTop());
                    checkCoordinatesAndUpdate(origLeft+x, origTop+y);
                }
            }
        }, KeyDownEvent.getType());
        
       
        container.addMouseWheelHandler(new MouseWheelHandler() {
            
            @Override
            public void onMouseWheel(MouseWheelEvent event) {
                sb.onWheelEvent((Event) event.getNativeEvent());
            }
        });
        
        
        
        
        cp = new ColorPicker() {
            @Override
            public void onSelectColor(String color) {
                currentAnnotation.setColor(color);
                onUpdateAnnotation(currentAnnotation, true);
            }
        };
        innercontainer.add(cp);
        
        
        
        stp = new StampSelector() {
            @Override
            public void onSelectStamp(Stamp stamp) {
                Annotation.Properties props = new Annotation.Properties();
                props.put(Stamp.Properties.ID.name(), stamp.getId());
                if (currentAnnotation==null) {
                    self.setAnnotProperties(props);
                }
                else {
                    currentAnnotation.addAllProperties(props);
                    onUpdateAnnotation(currentAnnotation, true);
                }
            }
        };
        innercontainer.add(stp);
        
        
        ai = new AnnotInfos();
        innercontainer.add(ai);
        
    }
    
    
    
   
    




    private void checkCoordinatesAndUpdate(float x, float y) {
        float minx,maxx,miny,maxy;
        float ctHeight = container.getOffsetHeight();
        float ctWidth  = container.getOffsetWidth();
        minx = Math.min(ctWidth - document.getOffsetWidth() - 10, 10);
        maxx = Math.max(ctWidth - document.getOffsetWidth() - 10, 10);
        miny = Math.min(ctHeight - document.getOffsetHeight() - 10, 10);
        maxy = Math.max(ctHeight - document.getOffsetHeight() - 10, 10);
        
        float finalx = Math.max(minx, x);
        finalx = Math.min(finalx, maxx);
        
        float finaly = Math.max(miny, y);
        finaly = Math.min(finaly, maxy);
        
//        System.out.println(minx + ":" + x + ":" + maxx + ":" + finalx);
//        System.out.println(miny + ":" + y + ":" + maxy + ":" + finaly);
        position.setLeft(finalx);
        position.setTop(finaly);
        shiftImgAndAnnotsPosition();
    }



    public void toggleFontStyle(Annotation annot, FontStyle style) {
        annot.toggleFontStyle(style);
        onUpdateAnnotation(annot, true);
    }


    public abstract void onUpdateAnnotation(Annotation annot, boolean selected);
    
    public abstract void onMoveAnnotation(String id, int x, int y);

    public abstract void onResizeAnnotation(String id, int x, int y);

    public abstract void onSelectAnnotation(String id);
    
    public abstract void setAnnotProperties(Properties props);
    
    
    public void incrementZoom(int inc) {
        int z = zoom + inc;
        initZoom(z);
    }

    public void setZoom(int z) {
        initZoom(z);
    }
    
    public void setFullWidth() {
        position.copy(fullWidthPosition);
        shiftImgAndAnnotsPosition();
        refreshZoom();
        centerImgDocument();
        refreshAnnotations(page); 
        
    }





    public void setFullHeight() {
        position.copy(fullHeightPosition);
        shiftImgAndAnnotsPosition();
        refreshZoom();
        centerImgDocument();
        refreshAnnotations(page); 
    }

    public void setZoomDefault() {
        position.clearHeightAndWidthInfos();
        shiftImgAndAnnotsPosition();
        refreshZoom();
        refreshAnnotations(page);
    }
    
    
    private void initZoom(int z) {
        if (z>0) {
            zoom  = z;
        
            position.zoom(zoom);
            shiftImgAndAnnotsPosition();
            refreshAnnotations(page);
        }
    }

    public void loadImage(Page page) {
        annotsPanel.clear();
        this.page = page;
        document.setUrl(page.getUri());
        
        //sb.setCurrentValue(page.getIndex()*10, false);
        thumbnail.setVisible(false);
    }
    
    
    public void resetImage() {
        annotsPanel.clear();
        document.setUrl("");
        
    }
   
    
    public void loadThumbnail(Page page) {
        thumbnail.setVisible(true);
        thumbnail.load(page);
    }
  



    public void refreshAnnotations(Page page) {
        if (page != null) {
            this.page = page;
            annotsPanel.clear();
            
            if (toolbar.isVisible()) {
                annotsPanel.setSize(0, 0, document.getOffsetWidth(), document.getOffsetHeight());
                
                initAnnotContainer();
                
                List<Annotation> annots = page.getAnnotations();
                
                
                if (annots != null && annots.size()>0 ) {
                    annotsPanel.createAnnotations(annots);
                    
                    Annotation currentAnnot = page.getCurrentAnnotation();
                    selectAnnotation(currentAnnot, true);
                    
                    
                    
                }
            }

        }
    }





    private void initAnnotContainer() {
        // Call to DOM.getStyleAttribute is better than document.getElement().getStyle()...
        // for debug in GWT2.5 but is deprecated in GWT2.6
//        DOM.setStyleAttribute(annotsContainer.getElement(), "height", document.getOffsetHeight()+"px");
//        DOM.setStyleAttribute(annotsContainer.getElement(), "width", document.getOffsetWidth()+"px");
        
        annotsContainer.getElement().getStyle().setHeight(document.getOffsetHeight(), Unit.PX);
        annotsContainer.getElement().getStyle().setWidth(document.getOffsetHeight(), Unit.PX);
                
//        DOM.setStyleAttribute(annotsContainer.getElement(), "left", 
//                              DOM.getStyleAttribute(document.getElement(), "left"));
//        DOM.setStyleAttribute(annotsContainer.getElement(), "top", 
//                              DOM.getStyleAttribute(document.getElement(), "top"));
        
        annotsContainer.getElement().getStyle().setProperty("left", document.getElement().getStyle().getLeft());
        annotsContainer.getElement().getStyle().setProperty("top", document.getElement().getStyle().getTop());
        
    }

    
    
    
    public abstract void onCreateAnnotation(int x, int y);   
    
    public abstract void onDeleteAnnotation(Annotation annot);   
    
    
    
    public void refreshAnnotation(Annotation annot, boolean selected) {
        initToolbar(annot);
        annotsPanel.refresh(annot);
        annotsPanel.selectAnnotation(annot, selected);
    }




    private void initToolbar(Annotation annot) {
        toolbar.init(annot);
        ai.setAnnotation(annot);
        resetEditionWidgets();
    }









    private void resetEditionWidgets() {
        setColorPickerVisible(false);
        setStampVisible(false);
        setInfosVisible(false);
    }
    
    
   
    private void setColorPickerVisible(boolean visible) {
        cp.setVisible(visible);
        toolbar.setColorPickerActive(visible);
    }

    protected void setStampVisible(boolean visible) {
        stp.setVisible(visible);
        toolbar.setStampActive(visible);
    }
    
    protected void setInfosVisible(boolean visible) {
        ai.setVisible(visible);
        toolbar.setInfosActive(visible);
      
        
    }
    

    public void selectAnnotType(Type selectedType, boolean selected) {
        if (selectedType.equals(Annotation.Type.STAMP)) {
            setStampVisible(selected);
        }
    }


    public void selectAnnotation(Annotation annot, boolean selected) {
        if (selected && annot != null) {
            initToolbar(annot);
            currentAnnotation = annot;
        }
        else {
            resetEditionWidgets();
            toolbar.reset();
            currentAnnotation = null;
        }
        annotsPanel.selectAnnotation(annot, selected);
    }
    
    

    public void displayToolbar(boolean b) {
        
        int top = 0;
        if (b) {
            top = 25;
        }
        resizeContainer.getElement().getStyle().setTop(top, Unit.PX);
        container.getElement().getStyle().setMarginBottom(top, Unit.PX);
        toolbar.setVisible(b);
        slideContainer.getElement().getStyle().setTop(top, Unit.PX);
    }





    public void initSlider(int size) {
        slideContainer.clear();
        
        sb = new SliderBarVertical(0, size*10, 0, 10);
        slideContainer.add(sb);
        
        
        sb.addValueChangeHandler(new ValueChangeHandler<Double>() {
            @Override
            public void onValueChange(ValueChangeEvent<Double> event) {
                thumbnail.setVisible(false);
                Double dv = (event.getValue()+1)/10;
                int pageIndex = dv.intValue();
                if (pageIndex>0) {
                    pageIndex -= 1;
                }
                onChangePage(pageIndex);
            }
        });
        
        
        sb.addSlideHandler(new SlideHandler() {
            
            @Override
            public void onSlideMessage(SlideEvent event) {
                Double dv = (event.getValue()+1)/10;
                int pageIndex = dv.intValue();
                if (pageIndex>0) {
                    pageIndex -= 1;
                }
                onSlidePage(dv.intValue()-1);
            }
        });
        
    }

    public abstract void onChangePage(int index);
    
    public abstract void onSlidePage(int index);


    public abstract void onNextPage();
    
    public abstract void onPrevPage();


    public void initPagination(int index) {
        sb.setValue((double) (index+1)*10, false);
    }


    private void shiftImgAndAnnotsPosition() {
        position.apply(document.getElement());
        position.apply(annotsContainer.getElement());
    }
    
    private float getFloatValueFromCss(String cssValue){
        float ret = 0;
        if (cssValue!=null && !cssValue.isEmpty()) {
            int unit = cssValue.indexOf("px");
            String value = cssValue;
            if (unit>-1) {
                value = cssValue.substring(0, unit);
            }
            ret = Float.parseFloat(value);
        }
        return ret;
    }
    

    private void refreshZoom() {
        float docHeight = document.getOffsetHeight();
        float contHeight = container.getOffsetHeight();
        zoom = (int) (docHeight / contHeight * 100);
    }

    private void centerImgDocument() {
        float left = (container.getOffsetWidth()- document.getOffsetWidth())/2;
        if (left<0) {
            left = 0;
        }
        float top = (container.getOffsetHeight()- document.getOffsetHeight())/2;
        if (top<0) {
            top = 0;
        }
        position.setLeft(left);
        position.setTop(top);
        document.getElement().getStyle().setLeft(left, Unit.PX);
        document.getElement().getStyle().setTop(top, Unit.PX);
        annotsContainer.getElement().getStyle().setLeft(left, Unit.PX);
        annotsContainer.getElement().getStyle().setTop(top, Unit.PX);
    }

    public int getZoom() {
        return zoom;
    }

    public HTMLPanel getAnnotContainer() {
        return annotsContainer;
    }

    public Image getDocument() {
        return document;
    }
   

    public void initStamps(List<Stamp> stamps) {
        stp.initStamps(stamps);
        annotsPanel.initStamps(stamps);
    }









    
    
}
