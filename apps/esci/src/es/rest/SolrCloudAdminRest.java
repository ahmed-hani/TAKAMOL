package es.rest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.FormParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.json.JSONObject;
import org.json.simple.JSONArray;
import org.json.simple.parser.ParseException;

import es.cls.core.ClsReturn;
import es.cls.core.clsMessage;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager;
import es.cls.dynapi.annot.Description;
import es.cls.dynapi.annot.Required;
import es.cls.sis.SisService;
import es.esci.admin.CollectionName;
import es.esci.admin.DataSource;
import es.esci.admin.FieldsImport;
import es.esci.admin.IndexManager;
import es.esci.admin.SolrCloudAdmin;
import es.esci.admin.TableField;
import es.esci.tools.RestException;

@Path("collections")
@Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN })
public class SolrCloudAdminRest {

    private SisService service = (SisService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_SIS);

	@GET
	public List<CollectionName> getCollections() {
		SolrCloudAdmin admin = new SolrCloudAdmin();
		return admin.getCollectionList();
	}
	
	@GET
    @Path("{name}/schema")
    @Produces(MediaType.TEXT_PLAIN)
	public String getSchema(@PathParam("name") String name) {
		SolrCloudAdmin admin = new SolrCloudAdmin();
		return admin.getSchema(name);
	}

    @POST
    @Path("{collName}")
    public List<CollectionName> addCollection(
                                              @PathParam("collName") String collName,
                                              @FormParam("confName") String confName,
                                              @FormParam("nbrOfShards") int nbrOfShards,
                                              @FormParam("repFactor") int repFactor) {
        if (!service.userHasRight(SisService.RIGHT_CREATE, "")) {
            throw new WebApplicationException(403);
        }
        SolrCloudAdmin admin = new SolrCloudAdmin();
        return admin.addCollection(collName, confName, nbrOfShards, repFactor, repFactor);
    }
	
	@PUT
    @Path("{collName}")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes("application/x-www-form-urlencoded")
    public String saveCore(@PathParam("collName") String collName, @FormParam("js") String js, @FormParam("cmds") String cmds) {
        if (!service.userHasRight(SisService.RIGHT_CREATE, "")) {
            throw new WebApplicationException(403);
        }
        SolrCloudAdmin admin = new SolrCloudAdmin();
        String ret = admin.saveCollection(collName, js, cmds);
        if (ret == null || !ret.contains("error")) {
            ret = clsMessage.buildMessageString("SaveOK", null); 
        }
        return ret;
    }

	
    @DELETE
    @Path("{collNames}")
    public String deleteIndex(@PathParam("collNames") String collNames) {
        if (!service.userHasRight(SisService.RIGHT_DELETE, "")) {
            throw new WebApplicationException(403);
        }
        SolrCloudAdmin admin = new SolrCloudAdmin();
        admin.deleteCollection(collNames);
        
        String[] names = collNames.split(",");
        IndexManager indexManager = new IndexManager();
        for (String name: names) {
            try {
                indexManager.removeIndex(name);
            }
            catch (Exception e) {
                throw new RestException(e.getMessage());
            }
        }
        
        return "done";
    }
    
    @GET
    @Path("{coreName}/ds")
    @Produces(MediaType.TEXT_PLAIN)
    public String getAllSources(@PathParam("coreName") String coreName) {
        DataSource ds = new DataSource();
        HashMap<String, List<?>> dsMap = ds.getAllSources(coreName);
        JSONObject json = new JSONObject(dsMap);
        return json.toString();
    }
    
    @PUT
    @Path("{coreName}/ds")
    @Consumes("application/x-www-form-urlencoded")
    @Produces(MediaType.TEXT_PLAIN)
    public String setAllSources(@PathParam("coreName") String coreName, @FormParam("json") String data) throws ParseException {
        if (!service.userHasRight(SisService.RIGHT_CREATE, "")) {
            throw new WebApplicationException(403);
        }
        DataSource ds = new DataSource();
        ds.setAllSources(coreName, data);
        return "Data sources saved with success";
    }

    @GET
    @Path("{coreName}/impfields")
    // @Produces(MediaType.TEXT_PLAIN)
    public List<TableField> importFields(@PathParam("coreName") String coreName) {
        FieldsImport fieldsImport = new FieldsImport();
        List<TableField> list = fieldsImport.getFields(coreName);
        return list;
    }
    
    @GET
    @Path("{collName}/{source}/index")
    @Produces(MediaType.TEXT_PLAIN)
    public String index(@Required @Description("Index Name") @PathParam("collName") String collName, @PathParam("source") String source) {
        if (!service.userHasRight(SisService.RIGHT_CREATE, "") && !service.userHasRight(SisService.RIGHT_BUILD, collName)) {
            throw new WebApplicationException(403);
        }
        DataSource ds = new DataSource();
        Vector<ClsReturn> ret = null;
        try {
            ret = ds.index(collName, source);
        }
        catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return JSONArray.toJSONString(ret);
    }
    
    private Response doAction(String collName, String handler, HttpServletRequest req) {
        if (!service.userHasRight(SisService.RIGHT_SEARCH, collName)) {
            throw new WebApplicationException(403);
        }
        Response response = null;
        
        Map<String, String[]> params = req.getParameterMap();
        SolrCloudAdmin admin = new SolrCloudAdmin();
        String respString = admin.search(collName, handler, params);

        String wt = req.getParameter("wt");
        if (wt != null && wt.equals("excel")) {
            response = Response.ok(respString)
                                .type("application/excel; charset=ISO-8859-1")
                                .header("Content-Disposition", "inline;filename=data.csv")
                                .build();
        }
        else {
            response = Response.ok(respString).build();
        }
        return response;
    }

    @GET
    @Path("{collName}/{handler: select|terms|clustering|export|spell|suggest}")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_PLAIN + "; charset=utf-8")
    public Response search(@PathParam("collName") String collName, @PathParam("handler") String handler, @Context HttpServletRequest req) {
        return doAction(collName, handler, req);
    }

    @POST
    @Path("{collName}/{handler: select|terms|clustering|export|spell|suggest}")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_PLAIN + "; charset=utf-8")
    public Response psearch(@PathParam("collName") String collName, @PathParam("handler") String handler, @Context HttpServletRequest req) {
        return doAction(collName, handler, req);
    }

    @GET
    @Path("{collName}/action")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_PLAIN)
    public String doOtherAction(@PathParam("collName") String collName, @QueryParam("action") String action) {
        if (!service.userHasRight(SisService.RIGHT_CREATE, "")) {
            throw new WebApplicationException(403);
        }
        SolrCloudAdmin admin = new SolrCloudAdmin();
        if (action.equals("download")) {
            admin.downloadConfig(collName);
        }
        else if (action.equals("upload")) {
            admin.uploadConfig(collName);
        }
        else {
            return "Unknown action : " + action;
        }
        return "Action Done : " + action;
    }
    

}
