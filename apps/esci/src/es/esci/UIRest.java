
package es.esci;

import java.util.List;

import javax.ws.rs.Consumes;
import javax.ws.rs.FormParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import es.cls.qry.QueryField;
import es.cls.qry.QueryManager;
import es.cls.qry.QueryManagerImpl;
import es.esci.qry.EscaQueryManager;
import es.esci.tools.IndexList;
import es.esci.tools.DocHighlighter;
import es.esci.tools.LabelTranslator;

@Path("/esci")
public class UIRest {

    @GET
    @Path("{coreName}/trans")
    @Produces(MediaType.TEXT_PLAIN)
    public String translate(@PathParam("coreName") String coreName) {
        LabelTranslator translator = new LabelTranslator();
        return translator.translate(coreName).toString();
    }

    @GET
    @Path("{coreName}/fieldList")
    @Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON })
    public List<QueryField> getFieldList(@PathParam("coreName") String coreName) {
        QueryManager manager = new QueryManagerImpl();
        return manager.getFieldList(coreName);
    }
    
    @GET
    @Path("query/{id}/text")
    @Produces(MediaType.TEXT_PLAIN)
    public String getQueryText(@PathParam("id") int id) throws Exception {
        QueryManager manager = new EscaQueryManager();
        return manager.getQueryText(id);
    }

    @GET
    @Path("first-index")
    @Produces(MediaType.TEXT_PLAIN)
    public String getFirstIndex() {
        IndexList indexList = new IndexList();
        return indexList.getFirstIndexName();
    }

    @GET
    @Path("{coreName}/hlightest")
    @Produces({ MediaType.TEXT_PLAIN + ";charset=utf-8" })
    public String highlightest(
                               @PathParam("coreName") String coreName,
                               @QueryParam("csuid") String csuid,
                               @QueryParam("query") String query,
                               @QueryParam("addFields") String addfields,
                               @QueryParam("hlFields") String hlfields,
                               @QueryParam("lang") String lang,
                               @QueryParam("tokenize") boolean sentTokenize) {
        DocHighlighter dh = new DocHighlighter();
        return dh.highlight(coreName, csuid, query, addfields, hlfields, lang, sentTokenize);
    }

    @POST
    @Path("{coreName}/hlight")
    @Consumes("application/x-www-form-urlencoded")
    @Produces({ MediaType.TEXT_PLAIN + ";charset=utf-8" })
    public String highlight(
                            @PathParam("coreName") String coreName,
                            @FormParam("csuid") String csuid,
                            @FormParam("query") String query,
                            @FormParam("addFields") String addfields,
                            @FormParam("hlFields") String hlfields,
                            @FormParam("lang") String lang,
                            @FormParam("tokenize") boolean sentTokenize) {
        DocHighlighter dh = new DocHighlighter();
        return dh.highlight(coreName, csuid, query, addfields, hlfields, lang, sentTokenize);
    }
}
