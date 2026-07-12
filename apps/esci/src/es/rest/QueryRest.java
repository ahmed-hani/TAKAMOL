/*
 * Created on 5 mars 2014
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.rest;

import java.util.List;

import javax.ws.rs.DELETE;
import javax.ws.rs.FormParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import es.cls.core.clsMessage;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.qry.Query;
import es.cls.qry.QueryField;
import es.cls.qry.QueryImpl;
import es.cls.qry.QueryManager;
import es.cls.qry.QueryManagerImpl;

@Path("query")
public class QueryRest {

    @GET
    @Path("{id}")
    @Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON })
    public Query getQuery(@PathParam("id") int id) throws Exception {
        QueryManager manager = new QueryManagerImpl();
        return manager.get(id);
    }
    
    @GET
    @Path("{type}/list")
    @Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON })
    public List<QueryImpl> getQuery(@QueryParam("userCode") String userCode, @QueryParam("dbName") String dbName, 
                          @QueryParam("tableName") String tableName, @PathParam("type") String type) throws Exception {
        QueryManager manager = new QueryManagerImpl();
        return manager.list(userCode, dbName, tableName, type);
    }
    
    @GET
    @Path("{indexName}/{type}/list")
    @Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON })
    public List<QueryImpl> getQuery(@QueryParam("userCode") String userCode, @PathParam("indexName") String indexName, 
                          @PathParam("type") String type) throws Exception {
        QueryManager manager = new QueryManagerImpl();
        return manager.list(userCode, indexName, type);
    }
    
    @POST
    @Path("save")
    @Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON })
    public Message add(@FormParam("dbName") String dbName, @FormParam("tableName") String tableName, 
                   @FormParam("queryName") String queryName, @FormParam("type") String type, 
                   @FormParam("content") String content, @FormParam("indexName") String indexName, 
                   @FormParam("filters") String filters) throws Exception {
        String userCode = CurrentESSession.getUserCode();
        QueryManager manager = new QueryManagerImpl();
        int nk = manager.add(userCode, dbName, tableName, queryName, type, content, indexName, filters);
        Message msg = new Message("info", "New Key", nk);
        return msg;
    }
    
    @POST
    @Path("{id}/save")
    @Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON })
    public Message update(@PathParam("id") int id, @FormParam("dbName") String dbName, @FormParam("tableName") String tableName, 
                       @FormParam("queryName") String queryName, @FormParam("type") String type, @FormParam("content") String content, @FormParam("indexName") String indexName, @FormParam("filters") String filters) {
        String userCode = CurrentESSession.getUserCode();
        QueryManager manager = new QueryManagerImpl();
        Message msg = null;
        int val;
        try {
            val = manager.update(id, userCode, dbName, tableName, queryName, type, content, indexName, filters);
            msg = new Message("info", "Mod Number", val);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
            clsMessage message = new clsMessage();
            String msgText = message.decideMessageToDisplay(e.getMessage());
            msg = new Message("error", msgText, 0);
        }
        return msg;
    }
    
    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") int id) {
        QueryManager manager = new QueryManagerImpl();
        manager.delete(id);
    }
    
    @GET
    @Path("/esca/{coreName}/fieldList")
    @Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON })
    public List<QueryField> getFieldList(@PathParam("coreName") String coreName) {
        QueryManager manager = new QueryManagerImpl();
        return manager.getFieldList(coreName);
    }
    /*
    @GET
    @Path("{id}/text")
    @Produces(MediaType.TEXT_PLAIN)
    public String getQueryText(@PathParam("id") int id) throws Exception {
        QueryManager manager = new QueryManagerImpl();
        return manager.getQueryText(id);
    }
    */
}
