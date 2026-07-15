package es.cls.ais.helper;

import java.io.IOException;
import java.io.StringReader;

import org.jdom.Element;
import org.jdom.JDOMException;

import es.cls.ais.AisParams;
import es.cls.ais.AisService;

/**
 * <br/>
 * $Revision: 1.1 $
 * <br/>
 * $Date: 2017/06/21 08:12:09 $
 */
public class aisHelper {

    private AisService aisservice;

    public aisHelper(AisService service) {
        aisservice = service;
    }
    
    

    public AisService getAisservice() {
        return aisservice;
    }



    public void setAisservice(AisService aisservice) {
        this.aisservice = aisservice;
    }



    public Element getCopyrightConfig() throws JDOMException, IOException {
        String copyright = aisservice.getParamValue(AisParams.CSPARAM_AIS_COPYRIGHT);

        org.jdom.input.SAXBuilder builder;
        org.jdom.Document doc;
        builder = new org.jdom.input.SAXBuilder();
        StringReader reader = new StringReader(copyright);
        doc = builder.build(reader);
        Element eltRoot = doc.getRootElement();

        return (Element) eltRoot.clone();

    }

    public Element setCopyrightConfig(String copyrightXML) throws JDOMException, IOException {
        aisservice.setParamValue(AisParams.CSPARAM_AIS_COPYRIGHT, copyrightXML);
        return getCopyrightConfig();
    }

}
