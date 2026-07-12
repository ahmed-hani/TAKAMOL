package ects.cls.dao.impl;

import java.io.IOException;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.commons.lang.StringUtils;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrQuery.ORDER;
import org.apache.solr.client.solrj.SolrQuery.SortClause;
import org.apache.solr.client.solrj.SolrRequest.METHOD;
import org.apache.solr.client.solrj.impl.CloudSolrClient;
import org.apache.solr.client.solrj.response.Group;
import org.apache.solr.client.solrj.response.GroupCommand;
import org.apache.solr.client.solrj.response.GroupResponse;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.SolrDocumentList;
import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.dao.CreateQuery;
import ects.cls.util.SearchFields;
import ects.cls.util.TableDescInfo;
import ects.cls.util.UserCredtinals;
import ects.cls.vo.advancesearch.AdvancedSearchVO;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;
import es.esci.tools.SolrClientFactory;

public class CreateSolrQuery implements CreateQuery{

	private static final CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	private static final String DOCUMENT_NAME = ctscService.getParam("SOLRDOCUMENTS").getValue();


	public CreateSolrQuery() {
	}

	@Override
	public String fillSearchFields(HashtableParams hsParam, SearchFields searchFields, UserCredtinals userCredtinals,
			TableDescInfo tableDescInfo) {

		StringBuilder whereConditions = new StringBuilder();

		try {

			if (searchFields.getAdditionalFilter() != null && searchFields.getAdditionalFilter().length() > 0) {

				String searchValue = searchFields.getAdditionalFilter();
				if ((searchValue.toUpperCase().contains("FROM") && searchValue.toUpperCase().contains("SELECT"))
						|| (searchValue.toUpperCase().contains("WHERE") && searchValue.toUpperCase().contains("AND"))
						|| (searchValue.toUpperCase().contains("WHERE") && searchValue.toUpperCase().contains("="))
						|| (searchValue.toUpperCase().contains("AND") && searchValue.toUpperCase().contains("="))) {

					throw new Exception();

				}

				tableDescInfo.getTableDesc().getMinFields().forEach(field -> {

					String control = tableDescInfo.getTableDesc().getFieldProp(field.getName(), "control", "");
					if (!control.contains("dt:hide")) {
						whereConditions.append( " OR "+field.getName()+":*" + searchValue + "* ");
					}
				});
				
				return "(" + whereConditions.toString().replaceFirst(" OR ", " ") + ")";
			}
		} catch (Exception e) {
			
			e.printStackTrace();
		}

		return "";
	}

	@Override
	public String fillOrderType(HashtableParams hsParam) {

		String columnSortedOnKey = hsParam.getString("order[0][column]", "");
		String columnSortedOn = org.apache.commons.lang.StringUtils.EMPTY;
		String sortingType = hsParam.getString("order[0][dir]", "");
		String orderBy = org.apache.commons.lang.StringUtils.EMPTY;

		if (columnSortedOnKey != null && !StringUtils.isEmpty(columnSortedOnKey)
				&& !columnSortedOnKey.equals("0")) {
			columnSortedOn = hsParam.getString("columns[" + columnSortedOnKey + "][data]", "");
			orderBy = columnSortedOn + " " + sortingType;
			return orderBy;
		}

		return "";

	}

	public String generateSearchWhereCondition(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals, String scripts) {
System.out.print(" *************  generateSearchWhereCondition :  ");

	DBUtil ctsDbutil = null;
		String transferCondition = "";
		String documentCondition = "";

		try {
			ctsDbutil = new DBUtil("CTS");
		documentCondition +=" -TRANSFER_STATUS:deleted AND (TRANSFER_STATUS:Inbox OR TRANSFER_STATUS:Closed OR TRANSFER_STATUS:InboxAll )  ";
		if ((advancedSearchVO.getReferenceNumber() != null && !advancedSearchVO.getReferenceNumber().isEmpty())) {
			String searchedRefNb = advancedSearchVO.getReferenceNumber().trim();
			if("true".equalsIgnoreCase(advancedSearchVO.getExactRefNum())){
				documentCondition += " AND REFERENCE_NUMBER:" + searchedRefNb ;
			}else{				
				documentCondition += " AND REFERENCE_NUMBER:*" + searchedRefNb + "* ";
			}
		}

		if (advancedSearchVO.getYear() != null) {

			if (documentCondition != "") {

				documentCondition += " AND YEAR:[" + advancedSearchVO.getYear()+" TO *]";
			} else {
				documentCondition = " YEAR:[" + advancedSearchVO.getYear()+" TO *]";
			}
		}

		if (advancedSearchVO.getLabel() != null && !advancedSearchVO.getLabel().isEmpty()) {
           String label=advancedSearchVO.getLabel().trim();
           label=label.replace(" ", "*");
			if (documentCondition != "") {

				documentCondition += " AND LABEL:*" + label + "*";
			} else {
				documentCondition = " LABEL:*" + label + "*";
			}
		}

		if (advancedSearchVO.getType() != null) {

			if (documentCondition != "") {

				documentCondition += " AND TYPE:" + advancedSearchVO.getType();
			} else {
				documentCondition = " TYPE:" + advancedSearchVO.getType();
			}
		}

		if (advancedSearchVO.getTransferType() != null) {

			if (documentCondition != "") {
				documentCondition += " AND TRANSFER_TYPE :" + advancedSearchVO.getTransferType() ;
			} else {
				documentCondition = " TRANSFER_TYPE :" + advancedSearchVO.getTransferType();
			}
		}
				
		if (advancedSearchVO.getExternalReference() != null && !advancedSearchVO.getExternalReference().isEmpty()) {

			if (documentCondition != "") {

				documentCondition += " AND EXTERNAL_REFERENCE:" + advancedSearchVO.getExternalReference().trim();
			} else {
				documentCondition = " EXTERNAL_REFERENCE:" + advancedSearchVO.getExternalReference().trim();
			}
		}



		if (advancedSearchVO.getFromDate() != null) {
			DateFormat originalFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH);
			DateFormat targetFormat = new SimpleDateFormat("yyyy-MM-dd");
			Date date;
			String formattedFromDate ="";
			try {
				date = originalFormat.parse(advancedSearchVO.getFromDate());
				formattedFromDate = targetFormat.format(date); 
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			if (documentCondition != "") {
				documentCondition += " AND CREATION_DATE :[" + formattedFromDate + "T00:00:00.000Z TO * ]";
			} else {
				documentCondition = " CREATION_DATE :[" + formattedFromDate + "T00:00:00.000Z TO * ]";
			}
		}

		if (advancedSearchVO.getToDate() != null) {
			
			DateFormat originalFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH);
			DateFormat targetFormat = new SimpleDateFormat("yyyy-MM-dd");
			Date date;
			String formattedToDate ="";
			try {
				date = originalFormat.parse(advancedSearchVO.getToDate());
				formattedToDate = targetFormat.format(date); 
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			if (documentCondition != "") {
				documentCondition += " AND CREATION_DATE :[ * TO  " + formattedToDate + "T00:00:00.000Z]";
			} else {
				documentCondition = "  CREATION_DATE :[ * TO  " + formattedToDate + "T00:00:00.000Z]";;
			}
		}
		
		if (advancedSearchVO.getFromInternal() != null && advancedSearchVO.getFromInternal() > 0) {

			//	String roles = getRoleList(String.valueOf(advancedSearchVO.getFromInternal()),ctsDbutil);

				if (documentCondition != "") {
					documentCondition += " AND TRANSFER_FROM_DEPT_ID : " + advancedSearchVO.getFromInternal();
				} else {
					documentCondition = " TRANSFER_FROM_DEPT_ID : " + advancedSearchVO.getFromInternal();
				}
			}

			if (advancedSearchVO.getToInternal() != null && advancedSearchVO.getToInternal() > 0) {

				//String roles = getRoleList(String.valueOf(advancedSearchVO.getToInternal()),ctsDbutil);

				if (documentCondition != "") {
					documentCondition += " AND ( ISEXTERNAL:0 AND TRANSFER_TO_DEPT_ID : " + advancedSearchVO.getToInternal()+") ";
				} else {
					documentCondition = " (ISEXTERNAL:0 AND TRANSFER_TO_DEPT_ID : " + advancedSearchVO.getToInternal()+") ";
				}
			}
			
		


		if (advancedSearchVO.getSource() != null && advancedSearchVO.getSource() > 0) {

			//String orgs = getExtOrgList(String.valueOf(advancedSearchVO.getSource()),ctsDbutil);

			if (documentCondition != "") {
				documentCondition += " AND SOURCE : " + advancedSearchVO.getSource();
			} else {
				documentCondition = " SOURCE : " + advancedSearchVO.getSource();
			}
		}

		if (advancedSearchVO.getTarget() != null && advancedSearchVO.getTarget() > 0) {

		//	String orgs = getExtOrgList(String.valueOf(advancedSearchVO.getTarget()),ctsDbutil);

			if (documentCondition != "") {
				documentCondition += " AND TARGET : " + advancedSearchVO.getTarget();
			} else {
				documentCondition = " TARGET : " + advancedSearchVO.getTarget();
			}
		}
		//MBA
		if (advancedSearchVO.getPersonNationalId() != null && !advancedSearchVO.getPersonNationalId().isEmpty()) {
	           String personNationalId =advancedSearchVO.getPersonNationalId().trim();
				if (documentCondition != "") {

					documentCondition += " AND CITIZEN_NATIONAL_ID:*" + personNationalId + "*";
				} else {
					documentCondition = " CITIZEN_NATIONAL_ID:*" + personNationalId + "*";
				}
			}
		//MBA
		if (advancedSearchVO.getPersonName() != null && !advancedSearchVO.getPersonName().isEmpty()) {
	           String personName =advancedSearchVO.getPersonName().trim();
				if (documentCondition != "") {

					documentCondition += " AND CITIZEN_NAME:*" + personName + "*";
				} else {
					documentCondition = " CITIZEN_NAME:*" + personName + "*";
				}
			}
		//MBA
		if (advancedSearchVO.getPersonMobile() != null && !advancedSearchVO.getPersonMobile().isEmpty()) {
	           String personMobileNum =advancedSearchVO.getPersonMobile().trim();
				if (documentCondition != "") {

					documentCondition += " AND CITIZEN_MOBILE_NUM:*" + personMobileNum + "*";
				} else {
					documentCondition = " CITIZEN_MOBILE_NUM:*" + personMobileNum + "*";
				}
			}
			   
		
		
		if (advancedSearchVO.getMainSubject() != null && advancedSearchVO.getMainSubject() != 0) {
			 
			if (documentCondition != "") {

				documentCondition += " AND MAIN_SUBJECT:" + advancedSearchVO.getMainSubject() + "";
			} else {
				documentCondition = " MAIN_SUBJECT:" + advancedSearchVO.getMainSubject() + "";
			}
		}
		
		
		if (advancedSearchVO.getSecrecy() != null && advancedSearchVO.getSecrecy() != 0) {
			if (documentCondition != "") {

				documentCondition += " AND SECRECY:" + advancedSearchVO.getSecrecy() + "";
			} else {
				documentCondition = " SECRECY:" + advancedSearchVO.getSecrecy() + "";
			}
		}
		
		if (advancedSearchVO.getPriority() != null && advancedSearchVO.getPriority() != 0) {
			if (documentCondition != "") {

				documentCondition += " AND PRIORITY:" + advancedSearchVO.getPriority() + "";
			} else {
				documentCondition = " PRIORITY:" + advancedSearchVO.getPriority() + "";
			}
		}
		
		if (advancedSearchVO.getImportance() != null && advancedSearchVO.getImportance() != 0) {

			if (documentCondition != "") {

				documentCondition += " AND IMPORTANCE:" + advancedSearchVO.getImportance() + "";
			} else {
				documentCondition = " IMPORTANCE:" + advancedSearchVO.getImportance() + "";
			}
		}
		
		if (advancedSearchVO.getDecisionReferenceNumber() != null && !advancedSearchVO.getDecisionReferenceNumber().isEmpty()) {

			String decisionReferenceNumber =advancedSearchVO.getDecisionReferenceNumber().trim();
			if (documentCondition != "") {

				documentCondition += " AND DECISION_REFERENCE_NUMBER:*" + decisionReferenceNumber + "*";
			} else {
				documentCondition = " DECISION_REFERENCE_NUMBER:*" + decisionReferenceNumber + "*";
			}
		}
		
		
		
		
		
		System.out.print(" \n\n\n *************  DocumentCodition 1 :  "+documentCondition);	
		

			if("true".equals(userCredtinals.getSearchAll())){
				
				
			if (advancedSearchVO.getPrivacy() != null && advancedSearchVO.getPrivacy()!=0) {
					if (documentCondition != "") {

						documentCondition += " AND PRIVACY:" + advancedSearchVO.getPrivacy() + "";
					} else {
						documentCondition = " PRIVACY:" + advancedSearchVO.getPrivacy() + "";
					}
					
				}else{
					
					
					
				}
				
			}else{
				
				String deptCondition="";
				if("true".equals(CurrentESSession.getAttributeString("cts_user_is_receiver", "")))
				{
					deptCondition="(ISEXTERNAL:0 AND TRANSFER_TO_DEPT_ID:"+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" AND ((*:* NOT TRANSFER_TO_ID:*) OR TRANSFER_TO_ID:"+userCredtinals.getUserId()+"))";
					//sb.append("(transfer_to_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_TO_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+" and (transfer_to_id is null or transfer_to_id ="+userCredtinals.getUserId()+"))");
				}
				else
				{
					deptCondition="(ISEXTERNAL:0 AND TRANSFER_TO_DEPT_ID:"+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" AND TRANSFER_TO_ID:"+userCredtinals.getUserId()+")";
					//sb.append("(transfer_to_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_TO_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+" and transfer_to_id = "+ userCredtinals.getUserId()+")");
				}
				
				
				if("true".equals(CurrentESSession.getAttributeString("cts_is_can_see_sentall", "")))
				{
					deptCondition+=" OR (TRANSFER_FROM_DEPT_ID:"+CurrentESSession.getAttributeString("ctsDepartmentID", "")+")";
					//sb.append(" OR (transfer_from_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_FROM_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+")");
					
				}else{
					
					deptCondition+=" OR (TRANSFER_FROM_DEPT_ID:"+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" AND  TRANSFER_FROM_ID:"+userCredtinals.getUserId()+")";
				}
				
				if("true".equals(CurrentESSession.getAttributeString("sendAllEmp", "")))
				{
					deptCondition+=" OR (TRANSFER_TO_ID:[* TO *] AND TRANSFER_FROM_ID:"+userCredtinals.getUserId()+" AND TRANSFER_FROM_DEPT_ID:"+CurrentESSession.getAttributeString("ctsDepartmentID", "")+")" ;
					//sb.append(" OR (transfer_to_id is not  null and transfer_from_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_FROM_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+" and transfer_from_id = "+ userCredtinals.getUserId()+")");
					
				}
				
				if("true".equals(CurrentESSession.getAttributeString("cts_is_can_see_closeall", "")))
				{
					deptCondition+=" OR (CLOSEDBY_ID:[* TO *] AND TRANSFER_TO_DEPT_ID:"+CurrentESSession.getAttributeString("ctsDepartmentID", "")+")" ;
					//sb.append(" OR (CLOSEDBY_ID is not null and transfer_to_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_TO_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+")");
					
				}
				


			
				String SearchdeptCondition="";
				
		String searchDepts = userCredtinals.getSearchDepts();
	if(searchDepts==null)
		searchDepts="";
	
		String serachDeptsArr[] = searchDepts.split(",");
		String TRANSFER_TO_DEPT_ID_Cond="";
		String TRANSFER_FROM_DEPT_ID_Cond="";
			System.out.print(" \n\n\n *************  searchDepts :  "+searchDepts);
			if(!searchDepts.isEmpty()){
			for(String searchDeptId : serachDeptsArr)
			{
				boolean contains = Arrays.stream(serachDeptsArr).anyMatch(searchDeptId::equals);
				if(contains){
				
				if(!TRANSFER_TO_DEPT_ID_Cond.isEmpty()){
					TRANSFER_TO_DEPT_ID_Cond+=" OR ";
				}
				TRANSFER_TO_DEPT_ID_Cond+="TRANSFER_TO_DEPT_ID:"+searchDeptId.trim();
				
				if(!TRANSFER_FROM_DEPT_ID_Cond.isEmpty()){
					TRANSFER_FROM_DEPT_ID_Cond+=" OR ";
				}
				TRANSFER_FROM_DEPT_ID_Cond+="TRANSFER_FROM_DEPT_ID:"+searchDeptId.trim();
				}
			}
			
			
			
			}
			
		String userPrivacyy=CurrentESSession.getAttributeString("ctsUserPrivacyLevel", "1");
if(!TRANSFER_TO_DEPT_ID_Cond.isEmpty()){
	
	SearchdeptCondition += " (( ISEXTERNAL:0 AND ("+TRANSFER_TO_DEPT_ID_Cond+")) AND PRIVACY:[0 TO "+userPrivacyy+"]) ";
			}

if(!TRANSFER_FROM_DEPT_ID_Cond.isEmpty()){
	SearchdeptCondition += " OR (("+TRANSFER_FROM_DEPT_ID_Cond+") AND PRIVACY:[0 TO "+userPrivacyy+"])";
			}


documentCondition +=" AND (( ";

if(!deptCondition.isEmpty()){	
	documentCondition+=" ( "+deptCondition+" ) ";
}		

String userDeaprtmentPrivacy = CurrentESSession.getAttributeString(CurrentCTSPreferences.P_USERDEPARTMENTPRIVACY, "1");
documentCondition +=	
 " AND PRIVACY:[0 TO "+userDeaprtmentPrivacy+"] ) "; 


if(!SearchdeptCondition.isEmpty()){	
	documentCondition+=" OR ("+SearchdeptCondition+")";
}	

String canSeeOld = CurrentESSession.getAttributeString("CAN_SEE_OLD", "");
if(canSeeOld.equalsIgnoreCase("true"))
{
	documentCondition += " OR (IS_OLD:1 ) ";
}


documentCondition +=	
" )";

         System.out.print(" \n\n\n *************  DocumentCodition 3 :  "+documentCondition);	

		
                       
                   	if (advancedSearchVO.getPrivacy() != null && advancedSearchVO.getPrivacy()!=0) {
    					if (documentCondition != "") {

    						documentCondition += " AND PRIVACY:" + advancedSearchVO.getPrivacy() + "";
    					} else {
    						documentCondition = " PRIVACY:" + advancedSearchVO.getPrivacy() + "";
    					}
    					
    				}
			}
			
			documentCondition +=	
								 "  AND HIJRI_YEAR: ["+advancedSearchVO.getYear()+" TO *]"; 
			
	    System.out.print(" \n\n\n *************  DocumentCodition Final :  "+documentCondition);
	}catch (Exception e) {
		e.printStackTrace();
	}finally {
		DBUtil.close(ctsDbutil);
	}
		return documentCondition ;
	}
	
	
	
	
private String getRolesId(String rolesName){
		
		String result = "";
		String query = " SELECT R.DKEY FROM CSROLE R WHERE R.NAME IN ("+rolesName+") ";          
		
		DBUtil db = null;
		ResultSet rs = null;

		try {
			
			db = new DBUtil("dPortal");
			rs = db.execQuery(query.toString());
			
			while (rs.next()){
				result += " OR " + rs.getString("DKEY") ;				
			}			
		} catch (Exception e) {
			result = null;
		}finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		
		if(result != null && result.contains(" OR "))
			result = result.replaceFirst(" OR", "( ") + " )";
		
		return result ;
	}



	@Override
	public JSONObject getSearchResult(clsParams params , HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
			SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {

		
		JSONObject result = new JSONObject();
		
		SolrClient client = null;
		
		int start = Integer.parseInt(hsParam.getString("LastRec"))-1;  
		int end = Integer.parseInt(hsParam.getString("MaxRows"));
		
		try {
			
			String condition = generateSearchWhereCondition(advancedSearchVO, userCredtinals,"");
			
			String search = fillSearchFields(hsParam, searchFields, userCredtinals, tableDescInfo);
			
			if(search != null && !search.isEmpty()){
				
				if(condition != null && !condition.isEmpty()){
					
					condition += " AND " + search;
				
				}else{
					
					condition = search;
				}
			}
			
			// Setting the pagination
			SolrQuery solrQuery = new SolrQuery();
			 solrQuery.setStart(start);
			 solrQuery.setRows(end);

			 String orderBy = fillOrderType(hsParam);
			 
			 if(orderBy == null || orderBy == ""){

				 SortClause sortClause = new SortClause("FOLDER_ID", ORDER.desc);
				 solrQuery.setSort(sortClause);
				 
			 }else{
				 
				 String [] orderPart = orderBy.split(" ");
				 
				 SortClause sortClause = new SortClause(orderPart[0], orderPart[1]);
				 solrQuery.setSort(sortClause);
			 }			
			
			solrQuery.set("group", "true");
			solrQuery.set("group.field", "FOLDER_ID");					
			//solrQuery.set("group.ngroups", false);
			solrQuery.set("json.facet", "{x:\"hll(FOLDER_ID)\"}");
			String sqlFilter = condition;
			solrQuery.setQuery(sqlFilter);
			
			//For OCR Data
			if(advancedSearchVO.getAttachmentContent()!=null && !advancedSearchVO.getAttachmentContent().isEmpty()){
				 String ocrText=advancedSearchVO.getAttachmentContent().trim();
			//	 ocrText=ocrText.replace(" ", "*");
				 ocrText=ocrText.trim();
				 String[] splitedtext = ocrText.split("\\s+");
				 String conditionn="";
				 for(int r=0;r<splitedtext.length;r++){
					 if(r>0){
						 conditionn=conditionn+" AND "; 
					 }
					 conditionn=conditionn+"(OCR_TEXT:*\"" + splitedtext[r] + "\"*)";
				 }
				// ocrText=ocrText.replace("\\", "*");
				String fq="{!join method=\"crossCollection\" from=FOLDER_ID to=FOLDER_ID fromIndex=SOLR_ATTACHMENTS}("+conditionn+")";
				solrQuery.addFilterQuery(fq);
				}
			
			// Reading the data from a collection named CTS_DOCUMENTS
			client = new CloudSolrClient(SolrClientFactory.zkHost);
			QueryResponse queryResp = client.query(DOCUMENT_NAME, solrQuery, METHOD.POST);
			GroupResponse results = queryResp.getGroupResponse();
			
			System.out.print("\n\n\n    **************sqlFilter********************** "+sqlFilter);
			System.out.print("\n\n  **************solrQuery********************** "+solrQuery.toQueryString());
			long pageCount = 0;
			
			String facetes = queryResp.getResponse().get("facets").toString().replaceAll("\\{","").replaceAll("\\}", "");
			
			String facetsArr[]=facetes.split(",");
			
		if(facetsArr.length>1){
			pageCount =  Long.parseLong(facetsArr[1].split("=")[1]);
		}
			
		
			
			JSONArray metadataArr = new JSONArray();
			// Read all data from SOLR
			
	        for (GroupCommand gc : results.getValues()) {
	       // 	int ngroups = gc.getNGroups();
	        //	pageCount=ngroups;
	        	
	            for (Group g : gc.getValues()) {
	                for (SolrDocument d : g.getResult()) {
	                	d.put("DKEY",d.getFieldValue("FOLDER_ID"));
	                	
	                	for(JSONObject obj : tableDescInfo.getColumsDesc()){
	                		if(!d.containsKey(obj.get("Name")))
	                			d.put(obj.get("Name").toString() , "");
	                	}

	                	metadataArr.put(d);
	                }
	            }
	        }

	        result.put("iTotalDisplayRecords", pageCount);
	        result.put("iTotalRecords", pageCount);
	        result.put("totalDataTableRecords", pageCount);
			result.put("aaData", metadataArr);

		} catch (Exception e) {

			e.printStackTrace();
		}finally
		{
			 closeClient(client);
		}

		return result;
	}

	public Long getCount(String fq) throws Exception {

		Long total = new Long(0);

		SolrQuery solrQuery = new SolrQuery();
		//solrQuery.set("q", "*");
		solrQuery.setStart(0);
		solrQuery.setRows(0);
		//solrQuery.setFacet(true);
		//solrQuery.addFilterQuery(fq);
		
		solrQuery.setQuery(fq);
		
		
		CloudSolrClient client = null;
		try
		{
			  client = new CloudSolrClient(SolrClientFactory.zkHost);

		QueryResponse respose = client.query(DOCUMENT_NAME, solrQuery,METHOD.POST);

		total = respose.getResults().getNumFound();
		}
		catch(Exception ex)
		{
		ex.printStackTrace();
		}finally {
			
			closeClient(client);
		}
		return total;
		}
	
	@Override
	public JSONObject getSubSearchResult(clsParams params, HashtableParams hsParam, TableDescInfo tableDescInfo, UserCredtinals userCredtinals, Long folderId) {

		JSONObject result = new JSONObject();
		
		SolrClient client = null;
		
		int start = Integer.parseInt(hsParam.getString("LastRec"))-1;  
		int end = Integer.parseInt(hsParam.getString("MaxRows"));
		
		try {
			
			String dept = userCredtinals.getDepts().replace(","," OR ");
			
			StringBuilder condition = new StringBuilder();
			condition.append(" (FOLDER_ID : "+ folderId +" AND TRANSFER_TO_DEPT IS NOT NULL ");
			condition.append(" AND (TRANSFER_TO_DEPT:" + dept.replaceAll("'"," ") +" ");
			condition.append(" OR TRANSFER_FROM_DEPT:" + dept.replaceAll("'"," ") + ") ");
			
			if( "admin".equalsIgnoreCase(userCredtinals.getDepts()) || "admin".equalsIgnoreCase(userCredtinals.getDepts()))
			{
				condition.append(" OR (FOLDER_ID : "+ folderId +" AND TRANSFER_TO_DEPT: [* TO *]) ");
			}

			Long transferId = getLastTransferId(folderId);
			
			if(transferId != null && transferId != 0)
				condition.append(" OR (TRANSFER_ID : "+ transferId +")))");

			
			// Setting the pagination
			SolrQuery solrQuery = new SolrQuery();
			 solrQuery.setStart(start);
			 solrQuery.setRows(end);

			 String orderBy = fillOrderType(hsParam);
			 
			 if(orderBy == null || orderBy == ""){

				 SortClause sortClause1 = new SortClause("TRANSFER_DATE", ORDER.desc);
				 SortClause sortClause2 = new SortClause("TRANSFER_TIME", ORDER.desc);
				 solrQuery.setSorts(Arrays.asList(sortClause1 , sortClause2));
				 
			 }else{
				 
				 String [] orderPart = orderBy.split(" ");
				 
				 SortClause sortClause = new SortClause(orderPart[0], orderPart[1]);
				 solrQuery.setSort(sortClause);
			 }			
			
			solrQuery.set("group", "true");
			solrQuery.set("group.field", "FOLDER_ID");					
			solrQuery.set("group.ngroups", true);
			String sqlFilter = condition.toString();
			solrQuery.setQuery(sqlFilter);

			// Reading the data from a collection named CTS_DOCUMENTS
			client = new CloudSolrClient(SolrClientFactory.zkHost);
			QueryResponse queryResp = client.query(DOCUMENT_NAME, solrQuery);
			GroupResponse results = queryResp.getGroupResponse();
			long pageCount = 0;

			JSONArray metadataArr = new JSONArray();
			// Read all data from SOLR
			
			 for (GroupCommand gc : results.getValues()) {
		        	int ngroups = gc.getNGroups();
		        	pageCount=ngroups;
		        	
		            for (Group g : gc.getValues()) {
		                for (SolrDocument d : g.getResult()) {
		                	d.put("DKEY",d.getFieldValue("FOLDER_ID"));
		                	
		                	for(JSONObject obj : tableDescInfo.getColumsDesc()){
		                		if(!d.containsKey(obj.get("Name")))
		                			d.put(obj.get("Name").toString() , "");
		                	}

		                	metadataArr.put(d);
		                }
		            }
		        }

	        result.put("iTotalDisplayRecords", pageCount);
	        result.put("iTotalRecords", pageCount);
	        result.put("totalDataTableRecords", pageCount);
			result.put("aaData", metadataArr);

		} catch (Exception e) {

			e.printStackTrace();
		}

		return result;
	}

	
	private String getRoleList(String parentRole, DBUtil ctsDbUtil){
		
		String result = "";
		String query = " SELECT ROLE_NAME FROM CTS_ROLE_ORG CONNECT BY PRIOR ROLE_NAME = PARENT_ROLE START WITH ROLE_NAME =  '" + parentRole + "'";
		
	//	DBUtil db = null;
		ResultSet rs = null;

		try {
			
	//		db = new DBUtil("CTS");
			rs = ctsDbUtil.execQuery(query);
			
			while (rs.next()){
				result += " OR " + rs.getString("NAME") ;				
			}			
		} catch (Exception e) {
			result = null;
		}finally {
			DBUtil.closeRS(rs);
	//		DBUtil.close(db);
		}
		
		if(result != null && result.contains(" OR "))
			result = result.replaceFirst(" OR", "( ") + " )";
		
		return result ;
	}
	
private String getRoleIdsByName	(String names, DBUtil dbUtil){
		
		String result = "";
		String query = " SELECT DKEY FROM PSD_PORTAL.CSROLE where name in ("+names+")";
		
	//	DBUtil db = null;
		ResultSet rs = null;

		try {
			
	//		db = new DBUtil("CTS");
			rs = dbUtil.execQuery(query);
			
			while (rs.next()){
				result += "," + rs.getString("DKEY") ;				
			}			
		} catch (Exception e) {
			result = null;
		}finally {
			DBUtil.closeRS(rs);
	//		DBUtil.close(db);
		}
		
		if(result != null && result.contains(","))
			result = result.replaceFirst(" ,", " ") ;
		
		return result ;
	}
	
	private String getExtOrgList(String parentOrg, DBUtil ctsDbUtil){
		
		String result = "";
		String query = " SELECT DKEY FROM CTS_EXT_ORGANIZATION WHERE PARENT_ORG = '" + parentOrg + "'";
		
		//DBUtil db = null;
		ResultSet rs = null;

		try {
			
		//	db = new DBUtil("CTS");
			rs = ctsDbUtil.execQuery(query);
			
			while (rs.next()){
				result += " OR " + rs.getString("DKEY") ;				
			}			
		} catch (Exception e) {
			result = null;
		}finally {
			DBUtil.closeRS(rs);
		//	DBUtil.close(db);
		}
		
		if(result != null && result.contains(" OR "))
			result = result.replaceFirst(" OR", "( ") + " )";
		
		return result ;
	}
	
	private Long getLastTransferId(Long folderId) {

		DBUtil db = null;
		ResultSet rs = null;

		String query = " SELECT GET_DOCUMENT_LAST_TRANSFER(GET_DOCUMENT_LAST_TASDEED(" + folderId + ")) FROM DUAL ";

		try {

			rs = db.execQuery(query);

			while (rs != null && rs.next()) {
				return rs.getLong(1);
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}

		return null;
	}

	
	
	@Override
	public JSONObject getSearchResultForMultipleTransfers(clsParams params , HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
			SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {

		
		JSONObject result = new JSONObject();
		
		SolrClient client = null;
		
		int start = Integer.parseInt(hsParam.getString("LastRec"))-1;  
		int end = Integer.parseInt(hsParam.getString("MaxRows"));
		
		try {
			
			String condition = generateSearchWhereConditionForMultipleTransfers(advancedSearchVO, userCredtinals);
			
			// Setting the pagination
			SolrQuery solrQuery = new SolrQuery();
			 solrQuery.setStart(start);
			 solrQuery.setRows(end);

			 String orderBy = fillOrderType(hsParam);
			 
			 if(orderBy == null || orderBy == ""){

				 SortClause sortClause = new SortClause("FOLDER_ID", ORDER.desc);
				 solrQuery.setSort(sortClause);
				 
			 }else{
				 
				 String [] orderPart = orderBy.split(" ");
				 
				 SortClause sortClause = new SortClause(orderPart[0], orderPart[1]);
				 solrQuery.setSort(sortClause);
			 }			
			
			solrQuery.set("group", "true");
			solrQuery.set("group.field", "FOLDER_ID");					
			solrQuery.set("group.ngroups", true);
			String sqlFilter = condition;
			solrQuery.setQuery(sqlFilter);

			// Reading the data from a collection named CTS_DOCUMENTS
			client = new CloudSolrClient(SolrClientFactory.zkHost);
			QueryResponse queryResp = client.query(DOCUMENT_NAME, solrQuery);
			GroupResponse results = queryResp.getGroupResponse();
			long pageCount = 0;

			JSONArray metadataArr = new JSONArray();
			// Read all data from SOLR
			
			 for (GroupCommand gc : results.getValues()) {
		        	int ngroups = gc.getNGroups();
		        	pageCount=ngroups;
		        	
		            for (Group g : gc.getValues()) {
		                for (SolrDocument d : g.getResult()) {
		                	d.put("DKEY",d.getFieldValue("FOLDER_ID"));
		                	
		                	for(JSONObject obj : tableDescInfo.getColumsDesc()){
		                		if(!d.containsKey(obj.get("Name")))
		                			d.put(obj.get("Name").toString() , "");
		                	}

		                	metadataArr.put(d);
		                }
		            }
		        }

	        result.put("iTotalDisplayRecords", pageCount);
	        result.put("iTotalRecords", pageCount);
	        result.put("totalDataTableRecords", pageCount);
			result.put("aaData", metadataArr);

		} catch (Exception e) {

			e.printStackTrace();
		}

		return result;
	}
	
	@Override
	public String generateSearchWhereConditionForMultipleTransfers(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {

		String transferCondition = "";
		String documentCondition = "";

		if ((advancedSearchVO.getReferenceNumber() != null && !advancedSearchVO.getReferenceNumber().isEmpty())&& advancedSearchVO.getYear() != null) {
			String searchedRefNb = advancedSearchVO.getYear() + "/" + advancedSearchVO.getReferenceNumber().trim();

			documentCondition = " ( REFERENCE_NUMBER:*" + searchedRefNb + "* OR (REFERENCE_NUMBER:"+advancedSearchVO.getReferenceNumber().trim()+" AND YEAR:"+advancedSearchVO.getYear()+")  )";
		}

		if (advancedSearchVO.getYear() != null) {

			if (documentCondition != "") {

				documentCondition += " AND YEAR:" + advancedSearchVO.getYear();
			} else {
				documentCondition = " YEAR:" + advancedSearchVO.getYear();
			}
		}

		if (advancedSearchVO.getLabel() != null && !advancedSearchVO.getLabel().isEmpty()) {
	           String label=advancedSearchVO.getLabel().trim();
	           label=label.replace(" ", "*");
				if (documentCondition != "") {

					documentCondition += " AND LABEL:*" + label + "*";
				} else {
					documentCondition = " LABEL:*" + label + "*";
				}
			}

		if (advancedSearchVO.getExternalReference() != null && !advancedSearchVO.getExternalReference().isEmpty()) {

			if (documentCondition != "") {

				documentCondition += " AND EXTERNAL_REFERENCE:" + advancedSearchVO.getExternalReference().trim();
			} else {
				documentCondition = " EXTERNAL_REFERENCE:" + advancedSearchVO.getExternalReference().trim();
			}
		}
		
	    documentCondition += " AND ";
	    
				
		String dept = userCredtinals.getDepts().replace(","," OR ");
		
		documentCondition +=  " ( TRANSFER_TO_DEPT : " + dept.replaceAll("'"," ") + " TRANSFER_STATUS : 'Inbox') ";
		
		documentCondition += ")";
	    
	    String where = documentCondition;
	   
	    if(transferCondition != "") {
	    	where += " AND " + transferCondition;
	    }
	    
		return where;
	}
	
	@Override
	public String generateGeneralSearchWhereCondition(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {

		String transferCondition = "";
		String documentCondition = "";

		if ((advancedSearchVO.getReferenceNumber() != null && !advancedSearchVO.getReferenceNumber().isEmpty())) {
		//	String searchedRefNb = advancedSearchVO.getYear() + "/" + advancedSearchVO.getReferenceNumber().trim();
			String searchedRefNb = advancedSearchVO.getReferenceNumber().trim();
			documentCondition = " REFERENCE_NUMBER:*" + searchedRefNb + "* ";
		}

		if (advancedSearchVO.getYear() != null) {

			if (documentCondition != "") {

				documentCondition += " AND YEAR:" + advancedSearchVO.getYear();
			} else {
				documentCondition = " YEAR:" + advancedSearchVO.getYear();
			}
		}

		if (advancedSearchVO.getLabel() != null && !advancedSearchVO.getLabel().isEmpty()) {
	           String label=advancedSearchVO.getLabel().trim();
	           label=label.replace(" ", "*");
				if (documentCondition != "") {

					documentCondition += " AND LABEL:*" + label + "*";
				} else {
					documentCondition = " LABEL:*" + label + "*";
				}
			}

		if (advancedSearchVO.getExternalReference() != null && !advancedSearchVO.getExternalReference().isEmpty()) {

			if (documentCondition != "") {

				documentCondition += " AND EXTERNAL_REFERENCE:" + advancedSearchVO.getExternalReference().trim();
			} else {
				documentCondition = " EXTERNAL_REFERENCE:" + advancedSearchVO.getExternalReference().trim();
			}
		}

		if (advancedSearchVO.getType() != null && !advancedSearchVO.getType().isEmpty()) {
			
			if (documentCondition != "") {
				documentCondition += " AND TYPE:" + advancedSearchVO.getType().trim();
			} else {
				documentCondition = " TYPE:" + advancedSearchVO.getType().trim();
			}
		}
		
		documentCondition +=" AND PRIVACY: 1 ";
		documentCondition +=" AND -PARENT_TRANSFER:[* TO *] ";

		return documentCondition;
	}
	
	@Override
	public JSONObject getGeneralSearchResult(clsParams params , HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
			SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {
		Calendar cal = Calendar.getInstance();
		Date date=cal.getTime();
		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
		String formattedDate=dateFormat.format(date);
System.out.print("\n\n\n "+formattedDate+  "   **************In getGeneralSearchResult********************** ");
		JSONObject result = new JSONObject();
		
		//SolrClient client = null;
		 SolrClient client = SolrClientFactory.getClient();
		int start = Integer.parseInt(hsParam.getString("LastRec"))-1;  
		int end = Integer.parseInt(hsParam.getString("MaxRows"));
		
		try {
			
			String condition = generateGeneralSearchWhereCondition(advancedSearchVO, userCredtinals);
						
			String search = fillSearchFields(hsParam, searchFields, userCredtinals, tableDescInfo);
			
			if(search != null && !search.isEmpty()){
				
				if(condition != null && !condition.isEmpty()){
					
					condition += " AND " + search;
				
				}else{
					
					condition = search;
				}
			}

			
			// Setting the pagination
			SolrQuery solrQuery = new SolrQuery();
			 solrQuery.setStart(start);
			 solrQuery.setRows(end);

			 String orderBy = fillOrderType(hsParam);
			 
			 if(orderBy == null || orderBy == ""){

				 SortClause sortClause = new SortClause("FOLDER_ID", ORDER.desc);
				 solrQuery.setSort(sortClause);
				 
			 }else{
				 
				 String [] orderPart = orderBy.split(" ");
				 
				 SortClause sortClause = new SortClause(orderPart[0], orderPart[1]);
				 solrQuery.setSort(sortClause);
			 }			
			
			//solrQuery.set("group", "true");
			//solrQuery.set("group.field", "FOLDER_ID");					
			//solrQuery.set("group.ngroups", false);
			String sqlFilter = condition;
			solrQuery.setQuery(sqlFilter);
			cal = Calendar.getInstance();
			 date=cal.getTime();
			
			 formattedDate=dateFormat.format(date);
System.out.print("\n\n\n "+formattedDate+  "   **************sqlFilter********************** "+sqlFilter);
System.out.print("\n\n "+formattedDate+  " **************solrQuery********************** "+solrQuery.toQueryString());
			// Reading the data from a collection named CTS_DOCUMENTS
			client = new CloudSolrClient(SolrClientFactory.zkHost);
			QueryResponse queryResp = client.query(DOCUMENT_NAME, solrQuery);
			
		SolrDocumentList 	results=queryResp.getResults();
		//	GroupResponse results = queryResp.getGroupResponse();
			long pageCount = 10;
			
			long numFound= results.getNumFound();
		
			pageCount=numFound;
			System.out.print("\n\n "+formattedDate+  " **************numFound********************** "+pageCount);
			
			JSONArray metadataArr = new JSONArray();
			// Read all data from SOLR
			
			// for (GroupCommand gc : results.getValues()) {
		        	//int ngroups = gc.getNGroups();
		        	//pageCount=10;
		        	
		           // for (Group g : gc.getValues()) {
		                for (SolrDocument d : results) {
		                	d.put("DKEY",d.getFieldValue("FOLDER_ID"));
		                	
		                	for(JSONObject obj : tableDescInfo.getColumsDesc()){
		                		if(!d.containsKey(obj.get("Name")))
		                			d.put(obj.get("Name").toString() , "");
		                	}

		                	metadataArr.put(d);
		                }
		           // }
		       // }
			 cal = Calendar.getInstance();
			 date=cal.getTime();
			 formattedDate=dateFormat.format(date);
			System.out.print("\n\n "+formattedDate+  " **************Returning REsult********************** ");
	        result.put("iTotalDisplayRecords", pageCount);
	        result.put("iTotalRecords", pageCount);
	        result.put("totalDataTableRecords", pageCount);
			result.put("aaData", metadataArr);

		} catch (Exception e) {

			e.printStackTrace();
		}
		finally
		{
			 closeClient(client);
		}

		return result;
	}
	  private void closeClient(SolrClient client) {
	        try {
	            client.close();
	        }
	        catch (IOException e) {
	            clsStaticData.tra.error(e);
	        }
	    }
	
	@Override
	public String generateSearchInDeptsWhereCondition(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {
		DBUtil ctsDbutil = null;
		String transferCondition = "";
		String documentCondition = "";
		String where = "";
try {
	ctsDbutil = new DBUtil("CTS");
		if ((advancedSearchVO.getReferenceNumber() != null && !advancedSearchVO.getReferenceNumber().isEmpty())&& advancedSearchVO.getYear() != null) {
			String searchedRefNb = advancedSearchVO.getYear() + "/" + advancedSearchVO.getReferenceNumber().trim();

			documentCondition = " ( REFERENCE_NUMBER:*" + searchedRefNb + "* OR (REFERENCE_NUMBER:"+advancedSearchVO.getReferenceNumber().trim()+" AND YEAR:"+advancedSearchVO.getYear()+")  )";
		}

		if (advancedSearchVO.getYear() != null) {

			if (documentCondition != "") {

				documentCondition += " AND YEAR:" + advancedSearchVO.getYear();
			} else {
				documentCondition = " YEAR:" + advancedSearchVO.getYear();
			}
		}

		if (advancedSearchVO.getLabel() != null && !advancedSearchVO.getLabel().isEmpty()) {
           String label=advancedSearchVO.getLabel().trim();
           label=label.replace(" ", "*");
			if (documentCondition != "") {

				documentCondition += " AND LABEL:*" + label + "*";
			} else {
				documentCondition = " LABEL:*" + label + "*";
			}
		}

		if (advancedSearchVO.getExternalReference() != null && !advancedSearchVO.getExternalReference().isEmpty()) {

			if (documentCondition != "") {

				documentCondition += " AND EXTERNAL_REFERENCE:" + advancedSearchVO.getExternalReference().trim();
			} else {
				documentCondition = " EXTERNAL_REFERENCE:" + advancedSearchVO.getExternalReference().trim();
			}
		}

		if (advancedSearchVO.getType() != null) {

			if (documentCondition != "") {

				documentCondition += " AND TYPE:" + advancedSearchVO.getType();
			} else {
				documentCondition = " TYPE:" + advancedSearchVO.getType();
			}
		}

		if (advancedSearchVO.getTransferType() != null) {

			if (documentCondition != "") {
				documentCondition += " AND TRANSFER_TYPE :" + advancedSearchVO.getTransferType() ;
			} else {
				documentCondition = " TRANSFER_TYPE :" + advancedSearchVO.getTransferType();
			}
		}

		if (advancedSearchVO.getFromDate() != null) {

			if (transferCondition != "") {
				transferCondition += " AND CREATION_DATE :[" + advancedSearchVO.getFromDate() + "T00:00:00.000Z TO * ]";
			} else {
				transferCondition = " CREATION_DATE :[" + advancedSearchVO.getFromDate() + "T00:00:00.000Z TO * ]";
			}
		}

		if (advancedSearchVO.getToDate() != null) {

			if (transferCondition != "") {
				transferCondition += " AND CREATION_DATE [ * TO  " + advancedSearchVO.getToDate() + "T00:00:00.000Z]";
			} else {
				transferCondition = "  CREATION_DATE [ * TO  " + advancedSearchVO.getToDate() + "T00:00:00.000Z]";;
			}
		}

		if (advancedSearchVO.getFromInternal() != null && advancedSearchVO.getFromInternal() > 0) {

		//	String roles = getRoleList(String.valueOf(advancedSearchVO.getFromInternal()),ctsDbutil);

			if (transferCondition != "") {
				transferCondition += " AND TRANSFER_FROM_DEPT_ID : " + advancedSearchVO.getFromInternal();
			} else {
				transferCondition = " TRANSFER_FROM_DEPT_ID : " + advancedSearchVO.getFromInternal();
			}
		}

		if (advancedSearchVO.getToInternal() != null && advancedSearchVO.getToInternal() > 0) {

			//String roles = getRoleList(String.valueOf(advancedSearchVO.getToInternal()),ctsDbutil);

			if (transferCondition != "") {
				transferCondition += " AND TRANSFER_TO_DEPT_ID : " + advancedSearchVO.getToInternal();
			} else {
				transferCondition = " TRANSFER_TO_DEPT_ID : " + advancedSearchVO.getToInternal();
			}
		}

		if (advancedSearchVO.getSource() != null && advancedSearchVO.getSource() > 0) {

		//	String orgs = getExtOrgList(String.valueOf(advancedSearchVO.getSource()),ctsDbutil);

			if (documentCondition != "") {
				documentCondition += " AND SOURCE : " + advancedSearchVO.getSource();
			} else {
				documentCondition = " SOURCE : " + advancedSearchVO.getSource();
			}
		}

		if (advancedSearchVO.getTarget() != null && advancedSearchVO.getTarget() > 0) {

		//	String orgs = getExtOrgList(String.valueOf(advancedSearchVO.getTarget()),ctsDbutil);

			if (documentCondition != "") {
				documentCondition += " AND TARGET : " + advancedSearchVO.getTarget();
			} else {
				documentCondition = " TARGET : " + advancedSearchVO.getTarget();
			}
		}

	    String privacyQuery = "";
	    
	    if(documentCondition == "")
	    	privacyQuery = " PRIVACY :[0 TO " + advancedSearchVO.getPrivacy() + "] ";
	    else
	    	privacyQuery +=" AND PRIVACY :[0 TO " + advancedSearchVO.getPrivacy() + "]  ";
	    
	    documentCondition += " AND ";
	    
	    if ("1".equalsIgnoreCase(userCredtinals.getSearchAllPrivate()) || "true".equalsIgnoreCase(userCredtinals.getSearchAllPrivate())) {
	    
	    	documentCondition += " (TRANSFER_FROM_BRANCH : "+ userCredtinals.getBranch_id() +" or TRANSFER_TO_BRANCH = "+ userCredtinals.getBranch_id() +")";
		
	    }else{
			documentCondition += "(";
			if("1".equalsIgnoreCase(userCredtinals.getSearchAll()) || "true".equalsIgnoreCase(userCredtinals.getSearchAll()))
			{
				privacyQuery +=" AND PRIVACY : 1 ";
				documentCondition += "  (TRANSFER_FROM_BRANCH : "+ userCredtinals.getBranch_id() +" or TRANSFER_TO_BRANCH = "+ userCredtinals.getBranch_id() +")";
				documentCondition += " OR ";
			}
				
			String dept = userCredtinals.getDepts().replace(","," OR ");
			
			documentCondition +=  " ( TRANSFER_FROM_DEPT : " + dept.replaceAll("'"," ") + " OR TRANSFER_TO_DEPT : " + dept.replaceAll("'"," ") + ") ";
			
			documentCondition += ")";
		}
	    
	      where = documentCondition + privacyQuery;
	   
	     if(transferCondition != "")
	    {
	    	where += " AND " + transferCondition;
	    }
	}catch (Exception e) {
		e.printStackTrace();
	}finally {
		DBUtil.close(ctsDbutil);
	}
		return where;
	}
	
	@Override
	public JSONObject getSearchInDeptsResult(clsParams params , HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
			SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {

		
		JSONObject result = new JSONObject();
		
		SolrClient client = null;
		
		int start = Integer.parseInt(hsParam.getString("LastRec"))-1;  
		int end = Integer.parseInt(hsParam.getString("MaxRows"));
		
		try {
			
			String condition = generateSearchWhereCondition(advancedSearchVO, userCredtinals, "");
			
			// Setting the pagination
			SolrQuery solrQuery = new SolrQuery();
			 solrQuery.setStart(start);
			 solrQuery.setRows(end);

			 String orderBy = fillOrderType(hsParam);
			 
			 if(orderBy == null || orderBy == ""){

				 SortClause sortClause = new SortClause("FOLDER_ID", ORDER.desc);
				 solrQuery.setSort(sortClause);
				 
			 }else{
				 
				 String [] orderPart = orderBy.split(" ");
				 
				 SortClause sortClause = new SortClause(orderPart[0], orderPart[1]);
				 solrQuery.setSort(sortClause);
			 }			
			
			solrQuery.set("group", "true");
			solrQuery.set("group.field", "FOLDER_ID");					
			solrQuery.set("group.ngroups", true);
			String sqlFilter = condition;
			solrQuery.setQuery(sqlFilter);

			// Reading the data from a collection named CTS_DOCUMENTS
			client = new CloudSolrClient(SolrClientFactory.zkHost);
			QueryResponse queryResp = client.query(DOCUMENT_NAME, solrQuery);
			GroupResponse results = queryResp.getGroupResponse();
			long pageCount = 0;

			JSONArray metadataArr = new JSONArray();
			// Read all data from SOLR
			
	        for (GroupCommand gc : results.getValues()) {
	        	int ngroups = gc.getNGroups();
	        	pageCount=ngroups;
	        	
	            for (Group g : gc.getValues()) {
	                for (SolrDocument d : g.getResult()) {
	                	d.put("DKEY",d.getFieldValue("FOLDER_ID"));
	                	
	                	for(JSONObject obj : tableDescInfo.getColumsDesc()){
	                		if(!d.containsKey(obj.get("Name")))
	                			d.put(obj.get("Name").toString() , "");
	                	}

	                	metadataArr.put(d);
	                }
	            }
	        }

	        result.put("iTotalDisplayRecords", pageCount);
	        result.put("iTotalRecords", pageCount);
	        result.put("totalDataTableRecords", pageCount);
			result.put("aaData", metadataArr);

		} catch (Exception e) {

			e.printStackTrace();
		}

		return result;
	}
	


private String getuserRoleIdswithPrivacy(String userId,int privacy, DBUtil dbUtil){
		

	String result = "";
	CTSCService ctscService = null;
	ctscService = (CTSCService) clsStaticData.getService("ctsc");
	String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();

	String delDepts= CurrentESSession.getAttributeString("delegation_departments_id", "");


	String query = "select r.dkey from " + schemaportal + ".csuserroles  us join " + schemaportal
			+ ".Csrole   r  on r.DKEY = us.ROLEKEY where  us.USERKEY   =  " + userId+" and Us.Privacy >=  "+privacy ;
	
	if (StringUtils.isNotBlank(delDepts)) {
		query += " and r.dkey in ("+delDepts+") ";
	}
	
//	DBUtil db = null;
	ResultSet rs = null;

	try {
		
//		db = new DBUtil("CTS");
		rs = dbUtil.execQuery(query);
		
		while (rs.next()){
			result += "," + rs.getString("DKEY") ;				
		}			
	} catch (Exception e) {
		result = null;
	}finally {
		DBUtil.closeRS(rs);
//		DBUtil.close(db);
	}
	
	if(result != null && result.contains(","))
		result = result.replaceFirst(" ,", " ") ;
	
	return result ;
	}

private String getuserRoleIdswithoutPrivacy(String userId, DBUtil dbUtil){
	

	String result = "";
	CTSCService ctscService = null;
	ctscService = (CTSCService) clsStaticData.getService("ctsc");
	String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();

	String delDepts= CurrentESSession.getAttributeString("delegation_departments_id", "");


	String query = "select r.dkey from " + schemaportal + ".csuserroles  us join " + schemaportal
			+ ".Csrole   r  on r.DKEY = us.ROLEKEY where  us.USERKEY   =  " + userId ;
	
	if (StringUtils.isNotBlank(delDepts)) {
		query += " and r.dkey in ("+delDepts+") ";
	}
	
//	DBUtil db = null;
	ResultSet rs = null;

	try {
		
//		db = new DBUtil("CTS");
		rs = dbUtil.execQuery(query);
		
		while (rs.next()){
			result += "," + rs.getString("DKEY") ;				
		}			
	} catch (Exception e) {
		result = null;
	}finally {
		DBUtil.closeRS(rs);
//		DBUtil.close(db);
	}
	
	if(result != null && result.contains(","))
		result = result.replaceFirst(" ,", " ") ;
	
	return result ;
	}

@Override
public String generateSearchWhereCondition(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {
	// TODO Auto-generated method stub
	return null;
}

@Override
public String generateHomeSearchWhereCondition(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {
	// TODO Auto-generated method stub
	return null;
}

@Override
public String generateGeneralSearchWhereConditionForLinks(AdvancedSearchVO advancedSearchVO,
		UserCredtinals userCredtinals) {
	// TODO Auto-generated method stub
	return null;
}

@Override
public JSONObject getHomeSearchResult(clsParams params, HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
		SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {
	// TODO Auto-generated method stub
	return null;
}

@Override
public JSONObject getEnjazDashboardInfo(List<Long> depts, String fromDate, String toDate, Long userKey,
		String structReceiver, String branchId) throws Exception {
	// TODO Auto-generated method stub
	return null;
}

@Override
public JSONObject getGeneralSearchResultForLinks(clsParams params, HashtableParams hsParam,
		AdvancedSearchVO advancedSearchVO, SearchFields searchFields, UserCredtinals userCredtinals,
		TableDescInfo tableDescInfo) {
	// TODO Auto-generated method stub
	return null;
}

private String getUserAlldeptIdswithStructreciever(String userId, String strucreciever,DBUtil dbUtil){
	
	String structRecieverDepts = "";
	String query = " select ROLEKEY from REMAT_PORTAL..csuserroles with (nolock) where userkey ="+userId+"  ";
		if(strucreciever.equals("false")){
			query+= " and (STRUC_RECEIVER is null or STRUC_RECEIVER='false') ";
		}else{
			
			query+= " and STRUC_RECEIVER='"+strucreciever+"'";
			
		}
		
			
	

	ResultSet rs = null;

	try {
		
		rs = dbUtil.execQuery(query);
		
		while (rs.next()){
			 String rolekey = rs.getString("rolekey");
				if(!structRecieverDepts.isEmpty())
					structRecieverDepts+=",";
				
				 structRecieverDepts+=rolekey;
		}			
	} catch (Exception e) {
		structRecieverDepts = null;
	}finally {
		DBUtil.closeRS(rs);

	}
	
	return structRecieverDepts ;
}


}
