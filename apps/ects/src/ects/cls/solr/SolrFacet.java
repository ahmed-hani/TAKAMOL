package ects.cls.solr;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

import org.apache.commons.collections.map.HashedMap;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.response.FacetField.Count;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.SolrDocumentList;
import org.apache.solr.common.util.SimpleOrderedMap;
import org.hsqldb.lib.HashMap;
import org.json.JSONArray;
import org.json.JSONObject;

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
	public static AtomicBoolean isSolrReady = new AtomicBoolean(false);

	
	public SolrFacet() {

		client = SolrClientFactory.getClient();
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
		return isSolrReady.get();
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

		try
		{
			QueryResponse respose = client.query(DOCUMENT_NAME, solrQuery);
			List<Count> uniqueFacetFields = respose.getFacetFields().get(0).getValues();
			for (Count field : uniqueFacetFields) {
				result.put(field.getName(), field.getCount());
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
			if(ex.getCause() instanceof TimeoutException)
			{
				isSolrReady.set(false);
			}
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

		try
		{
			QueryResponse respose = client.query(DOCUMENT_NAME, solrQuery);

			SolrDocumentList documents = respose.getResults();
			for (SolrDocument document : documents) {
				result.put(document);
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
			if(ex.getCause() instanceof TimeoutException)
			{
				isSolrReady.set(false);
			}
		}
		
		return result;
	}	
	
	
	private SolrRespoInfo getFacetRangeResult(QueryResponse queryResp) throws Exception {
		
		
		SolrRespoInfo solrRespoInfo = new SolrRespoInfo();
		
		SimpleOrderedMap<Object> facet = (SimpleOrderedMap<Object>) queryResp.getResponse().get("facets");
		SimpleOrderedMap<Object> facetRange = (SimpleOrderedMap<Object>) facet.get("res");
		Integer count = (Integer) facet.get("count");
		
		if(facetRange != null){
			solrRespoInfo.setBuckets((ArrayList<Object>) facetRange.getAll("buckets").get(0));
		}
		
		if(count != null){
			solrRespoInfo.setCount(count);
		}
		
		return solrRespoInfo;

	}


	public Map<String, List<JSONObject>> getJsonResultForEnjazTransfers(String totalTransfersQ, String inboxTransfersQ, String totalElectronicQuery,String inboxSignQ,
			String inboxCompleteQ , String inboxDelayedQ,String field, String start, String end, String gap) throws Exception {

		Map<String, List<JSONObject>> res = new HashedMap();
		List<JSONObject> monthlyList = new ArrayList<>();
		List<JSONObject> monthlyList2 = new ArrayList<>();
		List<JSONObject> monthlyElectronicList = new ArrayList<>();

		LocalDate date = null;
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		
		
		SolrQuery totalQuery = createSolrQuery(totalTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:NOW/DAY-180DAYS,"
                + "end:NOW,gap:\"" + gap + "\",facet:{trxCount:\"unique(FOLDER_ID)\"}}}");

		SolrQuery totalElecQuery = createSolrQuery(totalElectronicQuery, "{res:{type:range,field:TRANSFER_DATE,start:NOW/DAY-180DAYS,"
                + "end:NOW,gap:\"" + gap + "\",facet:{trxCount:\"unique(FOLDER_ID)\"}}}");

		SolrQuery inboxQuery = createSolrQuery(inboxTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:NOW/DAY-180DAYS,"
                + "end:NOW,gap:\"" + gap + "\",facet:{trxCount:\"unique(FOLDER_ID)\"}}}");
		
		SolrQuery totalQuery2 = createSolrQuery(totalTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:NOW/DAY-180DAYS,"
                + "end:NOW,gap:\"" + gap + "\",facet:{trxCount:\"unique(FOLDER_ID)\"}}}");

		SolrQuery inboxQuery2 = createSolrQuery(inboxTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:NOW/DAY-180DAYS,"
                + "end:NOW,gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		SolrQuery inboxSignQuery = createSolrQuery(inboxSignQ, "{res:{type:range,field:TRANSFER_DATE,start:NOW/DAY-180DAYS,"
                + "end:NOW,gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		SolrQuery inboxCompleteQuery = createSolrQuery(inboxCompleteQ, "{res:{type:range,field:TRANSFER_DATE,start:NOW/DAY-180DAYS,"
                + "end:NOW,gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		SolrQuery inboxDelayedQuery = createSolrQuery(inboxDelayedQ, "{res:{type:range,field:TRANSFER_DATE,start:NOW/DAY-180DAYS,"
                + "end:NOW,gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		try
		{
			QueryResponse totalQueryResp = client.query(DOCUMENT_NAME, totalQuery);
			QueryResponse inboxQueryResp = client.query(DOCUMENT_NAME, inboxQuery);
			QueryResponse totalElectronicResp = client.query(DOCUMENT_NAME, totalElecQuery);
			
			QueryResponse totalQueryResp2 = client.query(DOCUMENT_NAME, totalQuery2);
			QueryResponse inboxQueryResp2 = client.query(DOCUMENT_NAME, inboxQuery2);
			QueryResponse inboxSignQueryResp2 = client.query(DOCUMENT_NAME, inboxSignQuery);
			QueryResponse inboxCompleteQueryResp2 = client.query(DOCUMENT_NAME, inboxCompleteQuery);
			QueryResponse inboxDelayedQueryResp2 = client.query(DOCUMENT_NAME, inboxDelayedQuery);
			
			int totalTransfers = 0;
			int inboxTransfers = 0;
			
			int totalTransfers2 = 0;
			int inboxTransfers2 = 0;
			int inboxSign = 0;
			int inboxNeedComplete = 0;
			int inboxDelayed = 0;

			int totalElectronic = 0;
			
			SolrRespoInfo totalQueryInfo = getFacetRangeResult(totalQueryResp);
			SolrRespoInfo inboxQueryInfo = getFacetRangeResult(inboxQueryResp);
			SolrRespoInfo totalElectronicInfo = getFacetRangeResult(totalElectronicResp);
			SolrRespoInfo totalQueryInfo2 = getFacetRangeResult(totalQueryResp2);
			SolrRespoInfo inboxQueryInfo2 = getFacetRangeResult(inboxQueryResp2);
			SolrRespoInfo inboxSignQueryInfo = getFacetRangeResult(inboxSignQueryResp2);
			SolrRespoInfo inboxCompleteQueryInfo = getFacetRangeResult(inboxCompleteQueryResp2);
			SolrRespoInfo inboxDelayedQueryInfo = getFacetRangeResult(inboxDelayedQueryResp2);
			
			
			ArrayList<Object> paramsT = totalQueryInfo.getBuckets();
			ArrayList<Object> paramsI = inboxQueryInfo.getBuckets();
			ArrayList<Object> paramsE = totalElectronicInfo.getBuckets() ;			
			ArrayList<Object> paramsT2 = totalQueryInfo2.getBuckets();
			ArrayList<Object> paramsI2 = inboxQueryInfo2.getBuckets();
			ArrayList<Object> paramsIS = inboxSignQueryInfo.getBuckets();
			ArrayList<Object> paramsC = inboxCompleteQueryInfo.getBuckets();
			ArrayList<Object> paramsD = inboxDelayedQueryInfo.getBuckets() ;
			
			
			SimpleOrderedMap<Object> objT = null;
			SimpleOrderedMap<Object> objI = null;
			SimpleOrderedMap<Object> objT2 = null;
			SimpleOrderedMap<Object> objI2 = null;
			SimpleOrderedMap<Object> objIS = null;
			SimpleOrderedMap<Object> objIC = null;
			SimpleOrderedMap<Object> objID = null;
			SimpleDateFormat formatter = new SimpleDateFormat("MM yyyy");			
			
			for (int i = 0; i < paramsD.size(); i++) {
				
				objT = paramsT.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsT.get(i) : new SimpleOrderedMap<Object>();
				objI = paramsI.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsI.get(i) : new SimpleOrderedMap<Object>();
				objT2 = paramsT2.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsT2.get(i) : new SimpleOrderedMap<Object>();
				objI2 = paramsI2.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsI2.get(i) : new SimpleOrderedMap<Object>();
				objIS = paramsIS.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsIS.get(i) : new SimpleOrderedMap<Object>();
				objIC = paramsC.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsC.get(i) : new SimpleOrderedMap<Object>();
				objID = paramsD.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsD.get(i) : new SimpleOrderedMap<Object>();
				

				Date d = (Date) objID.get("val");
				
				int trxCountT = objT.get("trxCount") != null ? (int)objT.get("trxCount"): 0;
				int trxCountI = objI.get("trxCount") != null ? (int)objI.get("trxCount"): 0;
				
				int trxCountT2 = objT2.get("trxCount") != null ? (int)objT2.get("trxCount"): 0;
				int trxCountI2 = objI2.get("trxCount") != null ? (int)objI2.get("trxCount"): 0;
				int trxCountIS = objIS.get("trxCount") != null ? (int)objIS.get("trxCount"): 0;
				int trxCountIC = objIC.get("trxCount") != null ? (int)objIC.get("trxCount"): 0;
				int trxCountID = objID.get("trxCount") != null ? (int)objID.get("trxCount"): 0;

				JSONObject obj2 = new JSONObject();
				obj2.put("label", formatter.format(d));
				obj2.put("closed", trxCountT - trxCountI);
				obj2.put("inbox",trxCountI);
				obj2.put("total", trxCountT);
				totalTransfers += trxCountT;
				inboxTransfers += trxCountI;
				inboxSign += trxCountIS;
				inboxNeedComplete += trxCountIC;
				inboxDelayed += trxCountID;
				
				monthlyList.add(obj2);
				
				JSONObject obj4 = new JSONObject();
				obj4.put("label", formatter.format(d));
				obj4.put("closed", trxCountT2 - trxCountI2);
				obj4.put("total", trxCountT2);
				obj4.put("sign", trxCountIS);
				obj4.put("inbox", trxCountI2);
				obj4.put("needComplete", trxCountIC);
				obj4.put("delayed", trxCountID);
				totalTransfers2 += trxCountT2;
				inboxTransfers2 += trxCountI2;

				monthlyList2.add(obj4);

			}
			
			res.put("monthlyStatistical", monthlyList);
			res.put("monthlyStatistical2", monthlyList2);

			
			SimpleOrderedMap<Object> objE = null;
			
			for (int i = 0; i < paramsE.size(); i++) {
				
				objE = paramsE.size() - 1 >= i ? (SimpleOrderedMap<Object>) paramsE.get(i) : new SimpleOrderedMap<Object>();

				Date d = (Date) objE.get("val");			
				int trxCountE = objE.get("trxCount") != null ? (int)objE.get("trxCount"): 0;

				JSONObject obj2 = new JSONObject();
				obj2.put("label", formatter.format(d));
				obj2.put("total", trxCountE);
				totalElectronic += trxCountE;

				monthlyElectronicList.add(obj2);

			}
			
			res.put("monthlyElectronicStatistical", monthlyElectronicList);
			
			JSONObject obj1 = new JSONObject();
			obj1.put("total", totalTransfers);
			obj1.put("inbox", inboxTransfers);
			obj1.put("sign", inboxSign);
			obj1.put("needComplete", inboxNeedComplete);
			obj1.put("delayed", inboxDelayed);
			obj1.put("closed", totalTransfers - inboxTransfers);
			res.put("correspondence", Arrays.asList(obj1));
			
			JSONObject obj3 = new JSONObject();
			obj3.put("total", totalTransfers2);
			obj3.put("inbox", inboxTransfers2);
			obj3.put("closed", totalTransfers2 - inboxTransfers2);
			res.put("transfers", Arrays.asList(obj3));

			JSONObject obj6 = new JSONObject();
			obj6.put("total", totalElectronic);
			res.put("totalElectronicCorrespondences", Arrays.asList(obj6));
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
			if(ex.getCause() instanceof TimeoutException)
			{
				isSolrReady.set(false);
			}
		}

		return res;
	}

	public Map<String, List<JSONObject>> getJsonResultForEnjazAndUnderProcessTransfers(String totalTransfersQ, String inboxTransfersQ, String closedWithDelayQ ,
			String field, Date start, Date end, String gap) throws Exception {
		
		Map<String, List<JSONObject>> res = new HashedMap();
		List<JSONObject> monthlyList = new ArrayList<>();
		
		SolrQuery totalQuery = createSolrQuery(totalTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + start + "T00:00:00.000Z\","
                + "end:\"" + end + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		SolrQuery inboxQuery = createSolrQuery(inboxTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + start + "T00:00:00.000Z\","
                + "end:\"" + end + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		SolrQuery closedWithDelayQuery = createSolrQuery(closedWithDelayQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + start + "T00:00:00.000Z\","
                + "end:\"" + end + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");
		closedWithDelayQuery.addFilterQuery("{!frange l=.0001}ms(TRANSFER_DATE,FOLDER_DUEDATE) ");

		try
		{
			QueryResponse totalQueryResp = client.query(DOCUMENT_NAME, totalQuery);
			QueryResponse inboxQueryResp = client.query(DOCUMENT_NAME, inboxQuery);
			QueryResponse closedWithDelayQueryResp = client.query(DOCUMENT_NAME, closedWithDelayQuery);

			int totalTransfers = 0;
			int inboxTransfers = 0;
			int closedWithDelay = 0;

			ArrayList<Object> paramsT = (ArrayList<Object>) getFacetRangeResult(totalQueryResp).getBuckets();
			ArrayList<Object> paramsI = (ArrayList<Object>) getFacetRangeResult(inboxQueryResp).getBuckets();
			ArrayList<Object> paramsC = (ArrayList<Object>) getFacetRangeResult(closedWithDelayQueryResp).getBuckets();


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
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
			if(ex.getCause() instanceof TimeoutException)
			{
				isSolrReady.set(false);
			}
		}

		return res;
	}
	
	public long getQueryCount(String countQuery) throws SolrServerException, IOException{
		
		SolrQuery totalQuery = createSolrQuery(countQuery, "");
		long count = 0;
		try
		{
			QueryResponse totalQueryResp = client.query(DOCUMENT_NAME, totalQuery);		
			count=totalQueryResp.getResults().getNumFound();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
			if(ex.getCause() instanceof TimeoutException)
			{
				isSolrReady.set(false);
			}
		}
		
		return count;
	}
	
	public Map<String, List<JSONObject>> getJsonResultForEnjazYearTransfers(String totalTransfersQ, String inboxTransfersQ,
			String field, String start, String end, String gap) throws Exception {

		Map<String, List<JSONObject>> res = new HashedMap();
		List<JSONObject> yearlyList = new ArrayList<>();
		List<JSONObject> yearlyList2 = new ArrayList<>();

		LocalDate date = null;
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		
		
		SolrQuery totalQuery = createSolrQuery(totalTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + start + "T00:00:00.000Z\","
				                                       + "end:\"" + end + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(FOLDER_ID)\"}}}");

		SolrQuery inboxQuery = createSolrQuery(inboxTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + start + "T00:00:00.000Z\","
                + "end:\"" + end + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(FOLDER_ID)\"}}}");
		
		SolrQuery totalQuery2 = createSolrQuery(totalTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + start + "T00:00:00.000Z\","
                + "end:\"" + end + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		SolrQuery inboxQuery2 = createSolrQuery(inboxTransfersQ, "{res:{type:range,field:TRANSFER_DATE,start:\"" + start + "T00:00:00.000Z\","
                + "end:\"" + end + "T11:59:00.000Z\",gap:\"" + gap + "\",facet:{trxCount:\"unique(TRANSFER_ID)\"}}}");

		try
		{
			QueryResponse totalQueryResp = client.query(DOCUMENT_NAME, totalQuery);
			QueryResponse inboxQueryResp = client.query(DOCUMENT_NAME, inboxQuery);
			
			QueryResponse totalQueryResp2 = client.query(DOCUMENT_NAME, totalQuery2);
			QueryResponse inboxQueryResp2 = client.query(DOCUMENT_NAME, inboxQuery2);


			int totalTransfers = 0;
			int inboxTransfers = 0;
			
			int totalTransfers2 = 0;
			int inboxTransfers2 = 0;


			SolrRespoInfo totalTransfersByMonth = getFacetRangeResult(totalQueryResp);
			SolrRespoInfo inboxTransfersByMonth = getFacetRangeResult(inboxQueryResp);
			
			SolrRespoInfo totalTransfersByMonth2 = getFacetRangeResult(totalQueryResp2);
			SolrRespoInfo inboxTransfersByMonth2 = getFacetRangeResult(inboxQueryResp2);


			ArrayList<Object> paramsT = totalTransfersByMonth.getBuckets();
			ArrayList<Object> paramsI = inboxTransfersByMonth.getBuckets();
			
			ArrayList<Object> paramsT2 = totalTransfersByMonth2.getBuckets();
			ArrayList<Object> paramsI2 = inboxTransfersByMonth2.getBuckets();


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
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
			if(ex.getCause() instanceof TimeoutException)
			{
				isSolrReady.set(false);
			}
		}

		return res;
	}

	public void closeSolrClient() throws Exception {

		if (client != null)
			client.close();
	}

	class SolrRespoInfo{
		
		private ArrayList<Object> buckets = new ArrayList<>();
		private Integer count = 0;
		public ArrayList<Object> getBuckets() {
			return buckets;
		}
		public int size() {
			// TODO Auto-generated method stub
			return 0;
		}
		public void setBuckets(ArrayList<Object> buckets) {
			this.buckets = buckets;
		}
		public Integer getCount() {
			return count;
		}
		public void setCount(Integer count) {
			this.count = count;
		}
		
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
