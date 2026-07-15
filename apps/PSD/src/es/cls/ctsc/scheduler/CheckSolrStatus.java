package es.cls.ctsc.scheduler;

import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.request.SolrPing;
import org.apache.solr.client.solrj.response.SolrPingResponse;

import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.api.client.WebResource;

import ects.cls.solr.SolrFacet;
import es.cls.core.clsStaticData;
import es.cls.core.schedule.ITask;
import es.cls.services.CTSCService;
import es.esci.tools.SolrClientFactory;

public class CheckSolrStatus implements ITask {

	private static final CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	private static final String DOCUMENT_NAME = ctscService.getParam("SOLRDOCUMENTS").getValue();
	private static final String SOLRURL = ctscService.getParam("SOLRURLS").getValue();

	public static boolean PREVIOUS_SOLR_STATUS;

	@Override
	public void callFromScheduler(String[] arg0) {
		try {

			boolean isReady = isSolrReady();
			SolrFacet.isSolrReady.set(isReady);

			if (PREVIOUS_SOLR_STATUS != isReady) {

				PREVIOUS_SOLR_STATUS = isReady;

				// send request to all servers to update isSolrReady
				//updateSolrStatusOnServers();
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public boolean isSolrReady() throws Exception {
		if(1==1)
		return false;

		SolrClient client = null;
		try {
			client = SolrClientFactory.getClient();
			if (client != null) {
				SolrPing ping = new SolrPing();
				SolrPingResponse rsp = ping.process(client, DOCUMENT_NAME);
				int status = rsp.getStatus();
				if (status == 0)
					return true;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		} finally {
			client.close();
		}

		return false;
	}

	private void updateSolrStatusOnServers() {

		Client client = null;
		WebResource webResource = null;
		ClientResponse response = null;

		String urls[] = SOLRURL.split(",");

		for (int index = 0; index < urls.length; index++) {

			client = Client.create();
			webResource = client.resource(urls[index] + "?result=" + PREVIOUS_SOLR_STATUS);
			response = webResource.accept("application/json").get(ClientResponse.class);

			if (response.getStatus() != 200) {
				throw new RuntimeException(
						"Failed : HTTP error code : " + response.getStatus() + "URL : " + urls[index]);
			}
		}
	}

	@Override
	public void cancel() {
		// TODO Auto-generated method stub

	}

	@Override
	public String getIdentity() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getName() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getResult() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setArguments(String[] arg0) {
		// TODO Auto-generated method stub

	}

}
