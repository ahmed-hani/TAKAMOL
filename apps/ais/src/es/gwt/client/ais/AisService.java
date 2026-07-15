package es.gwt.client.ais;

import java.util.List;

import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Document;
import es.gwt.shared.ais.Page;
import es.gwt.shared.ais.Stamp;
import es.gwt.shared.ais.Transformations;
import es.gwt.shared.ihm.exceptions.GWTException;
import es.gwt.shared.ihm.rights.IRights;


/*

Don't forget in  WEB.xml

    <servlet-mapping>
        <servlet-name>DemoServlet</servlet-name>
        <url-pattern>/gwt/mymodule/mymoduleservlet</url-pattern>
    </servlet-mapping>

    <servlet>
        <servlet-name>DemoServlet</servlet-name>
        <servlet-class>es.gwt.mymodule.server.MyModuleServiceImpl</servlet-class>
    </servlet>
*/





@RemoteServiceRelativePath("aismanager")
public interface AisService extends RemoteService {
      
    public IRights getAisRights();
    
    /**
     * @param uri
     * @return Document information from cache
     */
    Document getDocument(final String p0, final String p1, final String p2) throws GWTException;

    /**
     * @param document
     * @param Page
     * @param withTransformation
     * @return page information from cache
     * @throws Exception
     */
    Page getPage(Document document, Page Page, Transformations withTransformation) throws GWTException;
        
    Document insertAnnotation(Document document, Annotation annot) throws GWTException;
    
    Annotation updateAnnotation(Document document, Annotation annot, boolean changeOwner) throws GWTException;

    Annotation deleteAnnotation(Annotation annot) throws GWTException;
    
    List<Stamp> getStamps() throws GWTException;

}
