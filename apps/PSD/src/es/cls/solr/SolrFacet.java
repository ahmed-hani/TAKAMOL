package es.cls.solr;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.map.HashedMap;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.CloudSolrClient;
import org.apache.solr.client.solrj.request.SolrPing;
import org.apache.solr.client.solrj.response.FacetField.Count;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.client.solrj.response.SolrPingResponse;
import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.SolrDocumentList;
import org.apache.solr.common.cloud.SolrZkClient;
import org.apache.solr.common.util.SimpleOrderedMap;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.util.SystemPropertyUtils;

import es.cls.core.clsStaticData;
import es.cls.services.CTSCService;
import es.esci.tools.SolrClientFactory;

/**
 * 
 * @author Mahmoud Amer
 * 
 *         we use solr json facet
 */
public class SolrFacet {

	private SolrClient client;

	
	public SolrFacet() {
		System.out.println("Create Solr Client !!!!!!!!!");
		client = SolrClientFactory.getClient();
		System.out.println(client.toString());
		System.out.println(client.getClass());
		System.out.println("After create solr client");
	}

	private SolrQuery createSolrQuery(String fq, String jf) {

		SolrQuery solrQuery = new SolrQuery();
		solrQuery.setStart(0);
		solrQuery.setRows(0);

		solrQuery.setQuery(fq);

		if (jf != null)
			solrQuery.add("json.facet", jf);

		return solrQuery;
	}

	public boolean isSolrReady() throws Exception {
//
//		try {
//			
//			if (client != null) {
//				SolrPing ping = new SolrPing();
//				SolrPingResponse rsp = ping.process(client, DOCUMENT_NAME);
//				int status = rsp.getStatus();
//				if (status == 0)
//					return true;
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//			System.out.println(e.getMessage());
//			client.close();
//			return false;
//		}
//		client.close();
		return false;
	}
	
	public Map<String, Long> getFacet(String fq, String... fact) throws Exception {

		Map<String, Long> result = new HashedMap();

		SolrQuery solrQuery = new SolrQuery();
		solrQuery.set("q", "*");
		solrQuery.setStart(0);
		solrQuery.setRows(0);
		solrQuery.setFacet(true);
		solrQuery.addFacetField(fact);
		solrQuery.addFilterQuery(fq);

		QueryResponse respose = client.query(DOCUMENT_NAME, solrQuery);

		List<String> names = new ArrayList<>();
		List<Count> uniqueFacetFields = respose.getFacetFields().get(0).getValues();
		for (Count field : uniqueFacetFields) {
			result.put(field.getName(), field.getCount());
		}
		
		return result;
	}

	public JSONArray getDocumentList(String fq, String fl , int start , int rows) throws Exception {

		JSONArray result = new JSONArray();

		SolrQuery solrQuery = new SolrQuery();
		solrQuery.set("q", "*");
		solrQuery.setStart(start);
		solrQuery.setRows(rows);
		solrQuery.addFilterQuery(fq);
		solrQuery.addField(fl);

		QueryResponse respose = client.query(DOCUMENT_NAME, solrQuery);

		SolrDocumentList documents = respose.getResults();
		for (SolrDocument document : documents) {
			result.put(document);
		}
		return result;
	}	
	
	
	private ArrayList<Object> getFacetRangeResult(QueryResponse queryResp) throws Exception {

		SimpleOrderedMap<Object> facet = (SimpleOrderedMap<Object>) queryResp.getResponse().get("facets");
		SimpleOrderedMap<Object> facetRange = (SimpleOrderedMap<Object>) facet.get("res");
		
		if(facetRange != null){
			return (ArrayList<Object>) facetRange.getAll("buckets");
		}
		return new ArrayList<Object>();

	}


	public Map<String, List<JSONObject>> getJsonResultForEnjazTransfers(String totalTransfersQ, String inboxTransfersQ,
			String field, Date start, Date end, String gap) throws Exception {

		Map<String, List<JSONObject>> res = new HashedMap();
		List<JSONObject> monthlyList = new ArrayList<>();
		List<JSONObject> monthlyList2 = new ArrayList<>();

		LocalDate date = null;
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		
		
		SolrQuery totalQuery = createSolrQuery(totalTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
				                                       + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(FOLDER_ID)\"}}}");

		SolrQuery inboxQuery = createSolrQuery(inboxTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
                + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(FOLDER_ID)\"}}}");
		
		SolrQuery totalQuery2 = createSolrQuery(totalTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
                + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		SolrQuery inboxQuery2 = createSolrQuery(inboxTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
                + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");


		QueryResponse totalQueryResp = client.query(DOCUMENT_NAME, totalQuery);
		QueryResponse inboxQueryResp = client.query(DOCUMENT_NAME, inboxQuery);
		
		QueryResponse totalQueryResp2 = client.query(DOCUMENT_NAME, totalQuery2);
		QueryResponse inboxQueryResp2 = client.query(DOCUMENT_NAME, inboxQuery2);


		int totalTransfers = 0;
		int inboxTransfers = 0;
		
		int totalTransfers2 = 0;
		int inboxTransfers2 = 0;

		
		ArrayList<Object> paramsT = getFacetRangeResult(totalQueryResp).size() > 0 ? (ArrayList<Object>) getFacetRangeResult(totalQueryResp).get(0) : new ArrayList<Object>();
		ArrayList<Object> paramsI = getFacetRangeResult(inboxQueryResp).size() > 0 ? (ArrayList<Object>) getFacetRangeResult(inboxQueryResp).get(0): new ArrayList<Object>();
		
		ArrayList<Object> paramsT2 = getFacetRangeResult(totalQueryResp2).size() > 0 ? (ArrayList<Object>) getFacetRangeResult(totalQueryResp2).get(0): new ArrayList<Object>();
		ArrayList<Object> paramsI2 = getFacetRangeResult(inboxQueryResp2).size() > 0 ?(ArrayList<Object>) getFacetRangeResult(inboxQueryResp2).get(0): new ArrayList<Object>();

		SimpleOrderedMap<Object> objT = null;
		SimpleOrderedMap<Object> objI = null;
		SimpleOrderedMap<Object> objT2 = null;
		SimpleOrderedMap<Object> objI2 = null;
		SimpleDateFormat formatter = new SimpleDateFormat("MM yyyy");
		
		for (int i = 0; i < paramsT.size(); i++) {
			
			objT = paramsT.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsT.get(i) : new SimpleOrderedMap<Object>();
			objI = paramsI.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsI.get(i) : new SimpleOrderedMap<Object>();
			objT2 = paramsT2.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsT2.get(i) : new SimpleOrderedMap<Object>();
			objI2 = paramsI2.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsI2.get(i) : new SimpleOrderedMap<Object>();
			

			Date d = (Date) objT.get("val");
			
			int trxCountT = objT.get("trxCount") != null ? (int)objT.get("trxCount"): 0;
			int trxCountI = objI.get("trxCount") != null ? (int)objI.get("trxCount"): 0;
			
			int trxCountT2 = objT2.get("trxCount") != null ? (int)objT2.get("trxCount"): 0;
			int trxCountI2 = objI2.get("trxCount") != null ? (int)objI2.get("trxCount"): 0;

			JSONObject obj2 = new JSONObject();
			obj2.put("label", formatter.format(d));
			obj2.put("closed", trxCountT - trxCountI);
			obj2.put("total", trxCountT);
			totalTransfers += trxCountT;
			inboxTransfers += trxCountI;
			
			monthlyList.add(obj2);
			
			JSONObject obj4 = new JSONObject();
			obj4.put("label", formatter.format(d));
			obj4.put("closed", trxCountT2 - trxCountI2);
			obj4.put("total", trxCountT2);
			totalTransfers2 += trxCountT2;
			inboxTransfers2 += trxCountI2;

			monthlyList2.add(obj4);

		}
		
		res.put("monthlyStatistical", monthlyList);
		res.put("monthlyStatistical2", monthlyList2);


		JSONObject obj1 = new JSONObject();
		obj1.put("total", totalTransfers);
		obj1.put("inbox", inboxTransfers);
		obj1.put("closed", totalTransfers - inboxTransfers);
		res.put("correspondence", Arrays.asList(obj1));
		
		JSONObject obj3 = new JSONObject();
		obj3.put("total", totalTransfers2);
		obj3.put("inbox", inboxTransfers2);
		obj3.put("closed", totalTransfers2 - inboxTransfers2);
		res.put("transfers", Arrays.asList(obj3));

		return res;
	}

	public Map<String, List<JSONObject>> getJsonResultForEnjazAndUnderProcessTransfers(String totalTransfersQ, String inboxTransfersQ, String closedWithDelayQ ,
			String field, Date start, Date end, String gap) throws Exception {

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		
		Map<String, List<JSONObject>> res = new HashedMap();
		List<JSONObject> monthlyList = new ArrayList<>();
		
		SolrQuery totalQuery = createSolrQuery(totalTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
                + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		SolrQuery inboxQuery = createSolrQuery(inboxTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
                + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		SolrQuery closedWithDelayQuery = createSolrQuery(closedWithDelayQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
                + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");
		closedWithDelayQuery.addFilterQuery("{!frange l=.0001}ms(TRANSFER_DATE,FOLDER_DUEDATE) ");

		QueryResponse totalQueryResp = client.query(DOCUMENT_NAME, totalQuery);
		QueryResponse inboxQueryResp = client.query(DOCUMENT_NAME, inboxQuery);
		QueryResponse closedWithDelayQueryResp = client.query(DOCUMENT_NAME, closedWithDelayQuery);


		int totalTransfers = 0;
		int inboxTransfers = 0;
		int closedWithDelay = 0;

		ArrayList<Object> paramsT = (ArrayList<Object>) getFacetRangeResult(totalQueryResp).get(0);
		ArrayList<Object> paramsI = (ArrayList<Object>) getFacetRangeResult(inboxQueryResp).get(0);
		ArrayList<Object> paramsC = (ArrayList<Object>) getFacetRangeResult(closedWithDelayQueryResp).get(0);


		SimpleOrderedMap<Object> objT = null;
		SimpleOrderedMap<Object> objI = null;
		SimpleOrderedMap<Object> objC= null;
		SimpleDateFormat formatter = new SimpleDateFormat("MM yyyy");

		
		for (int i = 0; i < paramsT.size(); i++) {
			objT = (SimpleOrderedMap<Object>) paramsT.get(i);
			objI = (SimpleOrderedMap<Object>) paramsI.get(i);
			objC = (SimpleOrderedMap<Object>) paramsC.get(i);
			
			Date d = (Date) objT.get("val");
			
			int trxCountT = objT.get("trxCount") != null ? (int)objT.get("trxCount"): 0;
			int trxCountI = objI.get("trxCount") != null ? (int)objI.get("trxCount"): 0;
			
			int trxCountC = objC.get("trxCount") != null ? (int)objC.get("trxCount"): 0;
			
			JSONObject obj2 = new JSONObject();
			obj2.put("label", formatter.format(d));
			obj2.put("closed", trxCountT - trxCountI);
			obj2.put("inbox", trxCountI);
			obj2.put("total",trxCountT);
			obj2.put("closedWithDelay", trxCountC);
			monthlyList.add(obj2);
			
		}
		
		res.put("monthlyStatistical", monthlyList);
		
		JSONObject obj3 = new JSONObject();
		obj3.put("total", totalTransfers);
		obj3.put("inbox", inboxTransfers);
		obj3.put("closed", totalTransfers - inboxTransfers);
		obj3.put("closedWithDelay", closedWithDelay);
		res.put("transfers", Arrays.asList(obj3));

		return res;
	}
	
	public Map<String, List<JSONObject>> getJsonResultForEnjazYearTransfers(String totalTransfersQ, String inboxTransfersQ,
			String field, Date start, Date end, String gap) throws Exception {

		Map<String, List<JSONObject>> res = new HashedMap();
		List<JSONObject> yearlyList = new ArrayList<>();
		List<JSONObject> yearlyList2 = new ArrayList<>();

		LocalDate date = null;
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		
		
		SolrQuery totalQuery = createSolrQuery(totalTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
				                                       + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(FOLDER_ID)\"}}}");

		SolrQuery inboxQuery = createSolrQuery(inboxTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
                + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(FOLDER_ID)\"}}}");
		
		SolrQuery totalQuery2 = createSolrQuery(totalTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
                + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		SolrQuery inboxQuery2 = createSolrQuery(inboxTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + dateFormat.format(start) + "T00:00:00.000Z\","
                + "end:\"" + dateFormat.format(end) + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		QueryResponse totalQueryResp = client.query(DOCUMENT_NAME, totalQuery);
		QueryResponse inboxQueryResp = client.query(DOCUMENT_NAME, inboxQuery);
		
		QueryResponse totalQueryResp2 = client.query(DOCUMENT_NAME, totalQuery2);
		QueryResponse inboxQueryResp2 = client.query(DOCUMENT_NAME, inboxQuery2);


		int totalTransfers = 0;
		int inboxTransfers = 0;
		
		int totalTransfers2 = 0;
		int inboxTransfers2 = 0;


		ArrayList<Object> totalTransfersByMonth = getFacetRangeResult(totalQueryResp);
		ArrayList<Object> inboxTransfersByMonth = getFacetRangeResult(inboxQueryResp);
		
		ArrayList<Object> totalTransfersByMonth2 = getFacetRangeResult(totalQueryResp2);
		ArrayList<Object> inboxTransfersByMonth2 = getFacetRangeResult(inboxQueryResp2);


		ArrayList<Object> paramsT = totalTransfersByMonth.size() > 0 ? (ArrayList<Object>) totalTransfersByMonth.get(0) : new ArrayList<>();
		ArrayList<Object> paramsI = inboxTransfersByMonth.size() > 0 ? (ArrayList<Object>) inboxTransfersByMonth.get(0) : new ArrayList<>();
		
		ArrayList<Object> paramsT2 = totalTransfersByMonth2.size() > 0 ? (ArrayList<Object>) totalTransfersByMonth2.get(0) : new ArrayList<>();
		ArrayList<Object> paramsI2 = inboxTransfersByMonth2.size() > 0 ? (ArrayList<Object>) inboxTransfersByMonth2.get(0) : new ArrayList<>();


		SimpleOrderedMap<Object> objT = null;
		SimpleOrderedMap<Object> objI = null;
		SimpleOrderedMap<Object> objT2 = null;
		SimpleOrderedMap<Object> objI2 = null;
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy");
		
		for (int i = 0; i < paramsT.size(); i++) {
			
			objT = paramsT.size() - 1  >= i ? (SimpleOrderedMap<Object>) paramsT.get(i) : new SimpleOrderedMap<Object>();
			objI = paramsI.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsI.get(i) : new SimpleOrderedMap<Object>();
			objT2 = paramsT2.size() - 1  >= i ? (SimpleOrderedMap<Object>) paramsT2.get(i) : new SimpleOrderedMap<Object>();
			objI2 = paramsI2.size() - 1  >= i ? (SimpleOrderedMap<Object>) paramsI2.get(i) : new SimpleOrderedMap<Object>();
			

			Date d = (Date) objT.get("val");
			
			int trxCountT = objT.get("trxCount") != null ? (int)objT.get("trxCount"): 0;
			int trxCountI = objI.get("trxCount") != null ? (int)objI.get("trxCount"): 0;
			
			int trxCountT2 = objT2.get("trxCount") != null ? (int)objT2.get("trxCount"): 0;
			int trxCountI2 = objI2.get("trxCount") != null ? (int)objI2.get("trxCount"): 0;

			JSONObject obj2 = new JSONObject();
			obj2.put("label", formatter.format(d));
			obj2.put("closed", trxCountT - trxCountI);
			obj2.put("total", trxCountT);
			totalTransfers += trxCountT;
			inboxTransfers += trxCountI;
			
			yearlyList.add(obj2);
			
			JSONObject obj4 = new JSONObject();
			obj4.put("label", formatter.format(d));
			obj4.put("closed", trxCountT2 - trxCountI2);
			obj4.put("total", trxCountT2);
			totalTransfers2 += trxCountT2;
			inboxTransfers2 += trxCountI2;

			yearlyList2.add(obj4);

		}
		
		res.put("yearlyStatistical", yearlyList);
		res.put("yearlyStatistical2", yearlyList2);

		return res;
	}

	public void closeSolrClient() throws Exception {

		if (client != null)
			client.close();
	}

	private static final CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	private static final String DOCUMENT_NAME = ctscService.getParam("SOLRDOCUMENTS").getValue();
	public static final String INTERNAL = "Internal";
	public static final String OUTGOING = "Outgoing";
	public static final String INCOMING = "Incoming";

	public static String FACETS = "facets";
	public static String CATEGORIES = "categories";
	public static String BUCKETS = "buckets";
}
