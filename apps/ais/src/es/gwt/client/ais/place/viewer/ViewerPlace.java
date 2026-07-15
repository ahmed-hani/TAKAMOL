package es.gwt.client.ais.place.viewer;



import es.gwt.client.ihm.place.ESPlace;
import es.gwt.client.ihm.place.desc.PlaceDesc;
import es.gwt.client.ais.place.viewer.ViewerPlace;

public class ViewerPlace extends ESPlace {
    public class Properties {
        public static final String URI = "uri";
        public static final String MODE = "mode";
    }
    
    public static enum MODE {
        VIEW,
        UPDATE;
    }
    
    public ViewerPlace() {
        super();
    }
    
    public ViewerPlace(String uri) {
        super();
        this.setUri(uri);
    }

    public ViewerPlace(ESPlace currentPlace) {
        super(currentPlace);
    }
    

    @Override
    protected void completePlaceDesc(PlaceDesc placeDesc) {
        placeDesc.addParamText(Properties.URI, 
                "document uri", "file://");
        placeDesc.addParamList(Properties.MODE, 
                "viewer mode", MODE.values() , MODE.UPDATE);
    }
    
    public String getUri() {
        return getProperty(Properties.URI);        
    }
    
    public void setUri(String uri) {
        setProperty(Properties.URI, uri);
    }
    
    
    public MODE getMode() {
        MODE mode = MODE.UPDATE;
        String sMode =  getProperty(Properties.MODE);
        if (sMode != null) {
            mode = MODE.valueOf(sMode);
        }
        return mode;
    }
    
    public void setMode(MODE mode) {
        setProperty(Properties.MODE, mode.name());
    }
    
    
    
    public static class Tokenizer extends ESPlace.Tokenizer<ViewerPlace> {
        @Override
        public ViewerPlace getInstance() {
            return new ViewerPlace();
        }
    }

    

}
