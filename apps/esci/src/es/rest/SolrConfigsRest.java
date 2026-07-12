package es.rest;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import es.esci.admin.SolrCloudAdmin;

@Path("solr-config")
@Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN })

public class SolrConfigsRest {
	@GET
	@Path("models")
	@Produces(MediaType.TEXT_PLAIN)
	public String getConfigModels() {
		SolrCloudAdmin admin = new SolrCloudAdmin();
		return admin.getConfigs();
	}
}
