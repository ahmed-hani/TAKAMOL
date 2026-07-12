package es.gwt.client.ais.place;

import es.gwt.client.ihm.place.ESPlace;
import es.gwt.client.ihm.place.desc.PlaceDesc;
import es.gwt.client.ais.place.MyPlace;

public class MyPlace extends ESPlace {

    public class Properties {

        public static final String param1 = "param1";

    }
    
    /* (non-Javadoc)
     * @see es.gwt.client.ihm.place.ESPlace#completePlaceDesc(es.gwt.client.ihm.place.desc.PlaceDesc)
     */
    @Override
    protected void completePlaceDesc(PlaceDesc placeDesc) {
        placeDesc.addParamText(Properties.param1, "label param1", "defvalue");
    }

    public MyPlace() {
        this("noname");
    }

    public MyPlace(String name) {
        super();
        setParam1(name);
    }

    public MyPlace(ESPlace currentPlace) {
        super(currentPlace);
    }

    public String getParam1() {
        return getProperties().get(Properties.param1);
    }

    public void setParam1(String value) {
        getProperties().put(Properties.param1, value);
    }

    public static class Tokenizer extends ESPlace.Tokenizer<MyPlace> {

        @Override
        public MyPlace getInstance() {
            return new MyPlace();
        }

    }

}
