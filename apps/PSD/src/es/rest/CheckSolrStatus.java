package es.rest;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;

import ects.cls.solr.SolrFacet;

@Path("SolrStatus")
public class CheckSolrStatus {
	
	@GET
	@Path("Result")
	public String result(@QueryParam("result") String result) {
		
		SolrFacet.isSolrReady.set("true".equalsIgnoreCase(result) ? true : false);
		
		return "updated";
	
	}

}
