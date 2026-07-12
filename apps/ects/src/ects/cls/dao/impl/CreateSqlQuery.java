package ects.cls.dao.impl;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.antlr.grammar.v3.ANTLRParser.throwsSpec_return;
import org.json.JSONArray;
import org.json.JSONObject;

import com.mysql.jdbc.StringUtils;

import ects.cls.dao.CreateQuery;
import ects.cls.util.SearchFields;
import ects.cls.util.TableDescInfo;
import ects.cls.util.UserCredtinals;
import ects.cls.vo.advancesearch.AdvancedSearchVO;
import ects.srv.util.Utility;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.db.rs.CachedResultSet;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.manager.PSDManager;
import es.cls.prf.prfProfileAPI;
import es.cls.services.CTSCService;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESPRF;

public class CreateSqlQuery implements CreateQuery {

	private DBUtil dbData = null;
	private final List<DBUtil.Field>  fields = new ArrayList<>();
	public CreateSqlQuery() {
	}

	@Override
	public String fillSearchFields(HashtableParams hsParam, SearchFields searchFields, UserCredtinals userCredtinals,
			TableDescInfo tableDescInfo) {

		String whereConditions = "";
		StringBuilder fileds = new StringBuilder();
		try {

		if (searchFields.getAdditionalFilter() != null && searchFields.getAdditionalFilter().length() > 0) {

			String searchValue = searchFields.getAdditionalFilter();
			 if( (searchValue.toUpperCase().contains("FROM") && searchValue.toUpperCase().contains("SELECT")) || (searchValue.toUpperCase().contains("WHERE")&& searchValue.toUpperCase().contains("AND"))
				||	 (searchValue.toUpperCase().contains("WHERE") && searchValue.toUpperCase().contains("=")) || (searchValue.toUpperCase().contains("AND") && searchValue.toUpperCase().contains("=")) )
			 {
				 
					throw new Exception();
				
			 }

			if (hsParam.getString("Where") != null && hsParam.getString("Where").length() > 0) {

				String strWheress = hsParam.getString("Where");
				whereConditions += " " + strWheress + " AND (";

			} else {

				whereConditions += " 1=1 AND (";
			}

			
			tableDescInfo.getTableDesc().getMinFields().forEach(field -> {

				String control = tableDescInfo.getTableDesc().getFieldProp(field.getName(), "control", "");
				if (!control.contains("dt:hide")) {
					String searchV = "%"+searchValue.replaceAll("'", "''").replaceAll("\"", " \"\" ")+"%";
					fileds.append("UPPER(" + field.getName() + ")" + " LIKE UPPER(?) OR ");
					fields.add(new Field(field.getName(), DBUtil.CMPOP_LIKE, searchV));
				}

			});

			whereConditions += fileds.toString() + " )";

			StringBuilder sb = new StringBuilder(whereConditions);
			whereConditions = sb.replace(sb.lastIndexOf("OR"), sb.lastIndexOf("OR") + 2, "").toString();
		
		}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return whereConditions;
	}

	@Override
	public String fillOrderType(HashtableParams hsParam) {

		String columnSortedOnKey = hsParam.getString("order[0][column]", "");
		String columnSortedOn = org.apache.commons.lang.StringUtils.EMPTY;
		String sortingType = hsParam.getString("order[0][dir]", "");
		String orderBy = org.apache.commons.lang.StringUtils.EMPTY;

		if (columnSortedOnKey != null && !StringUtils.isNullOrEmpty(columnSortedOnKey)
				&& !columnSortedOnKey.equals("0")) {
			columnSortedOn = hsParam.getString("columns[" + columnSortedOnKey + "][data]", "");
			if ("CREATION_DATE".equalsIgnoreCase(columnSortedOn) || "CREATION_DATE_HIJRI".equalsIgnoreCase(columnSortedOn)) {
			    columnSortedOn = "TRY_CAST(CONVERT(DATE, CREATION_DATE, 103) AS DATETIME)";
			}
			orderBy = columnSortedOn + " " + sortingType;
			return orderBy;
		} else if(hsParam.get("OrderBy", null) != null){
			return (String) hsParam.get("OrderBy", "");
		}
		return "";
	}

	@Override
	public String generateSearchWhereCondition(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		
		String transferCondition = "";
		String documentCondition = "";
		String where = "";

		if ((advancedSearchVO.getReferenceNumber() != null && !advancedSearchVO.getReferenceNumber().isEmpty())&& advancedSearchVO.getYear() != null) {
			
			if("true".equalsIgnoreCase(advancedSearchVO.getExactRefNum())){
				where += " REFERENCE_NUMBER = '" + advancedSearchVO.getReferenceNumber().trim() + "' ";
			}else{				
				String searchedRefNb = advancedSearchVO.getReferenceNumber().trim();
				where += " ( REFERENCE_NUMBER like '%" + searchedRefNb + "%'  )";
			}
		}else{
			where += " REFERENCE_NUMBER is not null ";
		}

		if (advancedSearchVO.getYear() != null && advancedSearchVO.getYear() > 0) {
			if(advancedSearchVO.getYear() > 2000) {
			if (where != "") {
				where += " and GREGORIAN_YEAR = " + advancedSearchVO.getYear();
			} else {
				where = " GREGORIAN_YEAR = " + advancedSearchVO.getYear();
			}
			}else {
				if (where != "") {
					where += " and YEAR = " + advancedSearchVO.getYear();
				} else {
					where = " YEAR = " + advancedSearchVO.getYear();
				}
			}
		}

		if (advancedSearchVO.getLabel() != null && !advancedSearchVO.getLabel().isEmpty()) {

			if (where != "") {
				if(advancedSearchVO.getReferenceNumber().trim().equals(advancedSearchVO.getLabel().trim())) {
				where += " OR LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
				}else
				where += " and LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
			} else {
				where = "  LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
			}
		}

		if (advancedSearchVO.getExternalReference() != null && !advancedSearchVO.getExternalReference().isEmpty()) {

			if (where != "") {
				where += " and  EXTERNAL_REFERENCE like '%" + advancedSearchVO.getExternalReference().trim() + "%'";
			} else {
				where = " EXTERNAL_REFERENCE like '%" + advancedSearchVO.getExternalReference().trim() + "'";
			}
		}

		if (advancedSearchVO.getRaselNationalId() != null && !advancedSearchVO.getRaselNationalId().isEmpty()) {

			if (where != "") {
				where += " and  NATIONAL_ID LIKE '%" + advancedSearchVO.getRaselNationalId().trim() + "%'";
			} else {
				where = " NATIONAL_ID LIKE '%" + advancedSearchVO.getRaselNationalId().trim() + "%'";
			}
		}
		
		if (advancedSearchVO.getType() != null) {

			if (where != "") {
				where += " and TYPE ='" + advancedSearchVO.getType() + "'";
			} else {
				where = " TYPE ='" + advancedSearchVO.getType() + "'";
			}
		}

		if (advancedSearchVO.getFromDate() != null) {

			if (where != "") {
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					where += " and CONVERT(DATE, CREATION_DATE, 103) >= CONVERT(DATE, '" + advancedSearchVO.getFromDate() + "', 103)";
				}
				else {
					where += " and TRUNC(TO_DATE(CREATION_DATE,'DD/MM/YYYY')) >= trunc(TO_DATE('" + advancedSearchVO.getFromDate()
							+ "','DD/MM/YYYY'))";
				}
			} else {
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					where = " and CONVERT(DATE, CREATION_DATE, 103) >= CONVERT(DATE, '" + advancedSearchVO.getFromDate() + "', 103)";
				}
				else {
					where = " TRUNC(TO_DATE(CREATION_DATE,'DD/MM/YYYY')) >= trunc(TO_DATE('" + advancedSearchVO.getFromDate()
							+ "','DD/MM/YYYY'))";
				}
			}
		}

		if (advancedSearchVO.getToDate() != null) {

			if (where != "") {
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					where += " and CONVERT(DATE, CREATION_DATE, 103) <= CONVERT(DATE, '" + advancedSearchVO.getToDate() + "', 103)";
				}
				else {
					where += " and TRUNC(TO_DATE(CREATION_DATE,'DD/MM/YYYY')) <= trunc(TO_DATE('" + advancedSearchVO.getToDate()
							+ "','DD/MM/YYYY'))";
				}
			} else {
				if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
					where = " and CONVERT(DATE, CREATION_DATE, 103) <= CONVERT(DATE, '" + advancedSearchVO.getToDate() + "', 103)";
				}
				else {
					where = " TRUNC(TO_DATE(CREATION_DATE,'DD/MM/YYYY')) <= trunc(TO_DATE('" + advancedSearchVO.getToDate()
							+ "','DD/MM/YYYY'))";
				}
			}
		}

		if (advancedSearchVO.getFromInternal() != null && advancedSearchVO.getFromInternal() > 0) {

			String mainCondition = "dkey in (select folder_id from cts_transfer where  transfer_from_dept_id = "+advancedSearchVO.getFromInternal()+")";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getToInternal() != null && advancedSearchVO.getToInternal() > 0) {

			String mainCondition = "dkey in (select folder_id from cts_transfer where  transfer_to_dept_id = "+advancedSearchVO.getToInternal()+" )";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getTransferType() != null) {

			String mainCondition = "dkey in (select folder_id from cts_transfer where transfer_type = '"+advancedSearchVO.getTransferType()+"' AND GREGORIAN_YEAR >= "+advancedSearchVO.getYear()+" )";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getAttachmentContent() != null && !advancedSearchVO.getAttachmentContent().isEmpty()) {
			String attachemntContent=advancedSearchVO.getAttachmentContent();
			attachemntContent=attachemntContent.trim();
			attachemntContent=attachemntContent.replaceAll("\\s", "%");
			String mainCondition = " dkey in  (select FOLDER_ID from TAKAMOL_CTS..CTS_ATTACHMENTS_OCR with (nolock) "
							+ " where OCR_STATUS=2 and ATTACH_TAG!='99S' and ocr_text like N'%"+attachemntContent+"%')";
			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		
		if (advancedSearchVO.getSource() != null && advancedSearchVO.getSource() > 0) {

//			String mainCondition = " SOURCE IN (select dkey from cts_ext_organization where parent_org = '"
//					+ advancedSearchVO.getSource() + "')";

			String mainCondition = " SOURCE = " + advancedSearchVO.getSource();

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getTarget() != null && advancedSearchVO.getTarget() > 0) {

/*			String mainCondition = " TARGET IN (select dkey from cts_ext_organization where parent_org = '"
					+ advancedSearchVO.getTarget() + "')";
*/
			String mainCondition = " TARGET = " + advancedSearchVO.getTarget() ;

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getNationality() != null && !advancedSearchVO.getNationality().isEmpty()) {
			String mainCondition = "dkey in (select p.folder_id from cts_persons p join cts_citizens c on P.CITIZEN_ID = C.DKEY where C.CITIZEN_NATIONALITY = '" + advancedSearchVO.getNationality() + "')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getNationalId() != null && !advancedSearchVO.getNationalId().isEmpty()) {

			if (where != "") {
				where += " and NATIONAL_ID = " + advancedSearchVO.getNationalId();
			} else {
				where = " NATIONAL_ID = " + advancedSearchVO.getNationalId();
			}
		}
		
		if (advancedSearchVO.getPersonNationalId() != null && !advancedSearchVO.getPersonNationalId().isEmpty()) {

			String mainCondition = "dkey in (select p.folder_id from cts_persons p join cts_citizens c on P.CITIZEN_ID = C.DKEY where C.CITIZEN_NATIONAL_ID = '" + advancedSearchVO.getPersonNationalId() + "')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getPersonName() != null && !advancedSearchVO.getPersonName().isEmpty()) {

			String mainCondition = "dkey in (select p.folder_id from cts_persons p join cts_citizens c on P.CITIZEN_ID = C.DKEY where C.CITIZEN_NAME like '%" + advancedSearchVO.getPersonName() + "%')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getPersonMobile() != null && !advancedSearchVO.getPersonMobile().isEmpty()) {

			String mainCondition = "dkey in (select p.folder_id from cts_persons p join cts_citizens c on P.CITIZEN_ID = C.DKEY where C.CITIZEN_MOBILE_NUM = '" + advancedSearchVO.getPersonMobile() + "')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getMainSubject() != null && advancedSearchVO.getMainSubject() != 0) {
			String mainCondition = " MAIN_SUBJECT = '" + advancedSearchVO.getMainSubject() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getSecrecy() != null && advancedSearchVO.getSecrecy() != 0) {
			String mainCondition = " SECRECY = '" + advancedSearchVO.getSecrecy() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getPriority() != null && advancedSearchVO.getPriority() != 0) {
			String mainCondition = " PRIORITY = '" + advancedSearchVO.getPriority() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getServiceType() != null && advancedSearchVO.getServiceType() != 0) {
			String mainCondition = " SERVICE_TYPE = '" + advancedSearchVO.getServiceType() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getImportance() != null && advancedSearchVO.getImportance() != 0) {
			String mainCondition = " IMPORTANCE = '" + advancedSearchVO.getImportance() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getPrivacy() != null && advancedSearchVO.getPrivacy() != 0) {
			
			
			String mainCondition = " privacy <= "+CurrentESSession.getAttributeString("ctsUserDepartmentPrivacy", "")+" and  PRIVACY = '" + advancedSearchVO.getPrivacy() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getDecisionReferenceNumber() != null && !advancedSearchVO.getDecisionReferenceNumber().isEmpty()) {
			String mainCondition = " DECISION_REFERENCE_NUMBER = '" + advancedSearchVO.getDecisionReferenceNumber() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getCaseNumber() != null && !advancedSearchVO.getCaseNumber().isEmpty()) {

			String mainCondition = "dkey in (select folder_id from cts_cases where CASE_NUMBER = '" + advancedSearchVO.getCaseNumber() + "')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getCaseSubject() != null && !advancedSearchVO.getCaseSubject().isEmpty()) {

			String mainCondition = "dkey in (select folder_id from cts_cases where CASE_SUBJECT like '%" + advancedSearchVO.getCaseSubject() + "%')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getCaseDate() != null && !advancedSearchVO.getCaseDate().isEmpty()) {
			String mainCondition = "dkey in (select folder_id from cts_cases where CASE_DATE = '" + advancedSearchVO.getCaseDate() + "' )";
			
			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getCreatedBy() != null) {
			String mainCondition = " CREATED_BY = '" + advancedSearchVO.getCreatedBy() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		
	//where += " and dkey not in ( select folder_id from cts_Transfer where PARENT_TRANSFER is  null AND TRANSFER_STATUS='Closed' ) ";
		
		where +=" and ";

		String depts = userCredtinals.getDepts();
		String secretDepts = null;
//		if(advancedSearchVO.getPrivacy() > 1)
//		{
//			secretDepts = advancedSearchVO.getUserDepts();
//		}
		
		if("true".equals(userCredtinals.getSearchAllPrivate()))
		{
			where+= " 1 = 1 ";
			return where;
		}
		
		
		if(where.contains("PRIVACY = ") ){
			if(where.contains("PRIVACY =") && "true".equals(userCredtinals.getSearchAll())){
				where+= " PRIVACY <= '" + advancedSearchVO.getPrivacy() + "'";
				return where;
			}else{
				
			}
		}else
		if("true".equals(userCredtinals.getSearchAll()))
		{
			where+= " 1=1 ";
			return where;
		}
		
		/*
		
		StringBuffer sb = new StringBuffer();
		sb.append("(( dkey in ( select folder_id from cts_Transfer where(");

		if (advancedSearchVO.getFromInternal() != null && advancedSearchVO.getFromInternal() > 0) {

			String mainCondition = "dkey in (select folder_id from cts_transfer where  transfer_from_dept_id = "
					+ advancedSearchVO.getFromInternal() + ")";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getToInternal() != null && advancedSearchVO.getToInternal() > 0) {

			String mainCondition = "dkey in (select folder_id from cts_transfer where  transfer_to_dept_id = "
					+ advancedSearchVO.getToInternal() + " )";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getTransferType() != null) {

			String mainCondition = "dkey in (select folder_id from cts_transfer where transfer_type = '"
					+ advancedSearchVO.getTransferType() + "' AND HIJRI_YEAR >= " + advancedSearchVO.getYear() + " )";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getToInternal() == null && advancedSearchVO.getToInternal() == 0) {

			if ("true".equals(CurrentESSession.getAttributeString("cts_user_is_receiver", ""))) {
				sb.append("(transfer_to_dept_id  =" + CurrentESSession.getAttributeString("ctsDepartmentID", "")
						+ " and TRANSFER_TO_BRANCH_ID  =" + CurrentESSession.getAttributeString("branch_id", "")
						+ " and (transfer_to_id is null or transfer_to_id =" + userCredtinals.getUserId() + "))");
			} else {
				sb.append("(transfer_to_dept_id  =" + CurrentESSession.getAttributeString("ctsDepartmentID", "")
						+ " and TRANSFER_TO_BRANCH_ID  =" + CurrentESSession.getAttributeString("branch_id", "")
						+ " and transfer_to_id = " + userCredtinals.getUserId() + ")");
			}
		}
		if (advancedSearchVO.getFromInternal() == null && advancedSearchVO.getFromInternal() == 0) {
			if ("true".equals(CurrentESSession.getAttributeString("cts_user_is_sender", ""))) { //
				sb.append("OR (transfer_from_dept_id  =" + CurrentESSession.getAttributeString("ctsDepartmentID", "")
						+ " and TRANSFER_FROM_BRANCH_ID  =" + CurrentESSession.getAttributeString("branch_id", "")
						+ " and transfer_from_id = " + userCredtinals.getUserId() + ")");

			} else {
				sb.append("OR (transfer_from_dept_id  =" + CurrentESSession.getAttributeString("ctsDepartmentID", "")
						+ " and TRANSFER_FROM_BRANCH_ID  =" + CurrentESSession.getAttributeString("branch_id", "")
						+ " and transfer_from_id = " + userCredtinals.getUserId() + ")");
			}
		}
		sb.append(" )  ) and privacy <= " + CurrentESSession.getAttributeString("ctsUserDepartmentPrivacy", "") + ")");

		where += sb.toString();*/
		 
		
		
		
		
		
		
		StringBuffer sb = new StringBuffer();
		sb.append("(( dkey in ( select folder_id from cts_Transfer where ");
		boolean hasCondition = false;

		if (advancedSearchVO.getFromInternal() != null && advancedSearchVO.getFromInternal() > 0) {
		    sb.append(" transfer_from_dept_id = ").append(advancedSearchVO.getFromInternal());
		    hasCondition = true;
		}

		if (advancedSearchVO.getToInternal() != null && advancedSearchVO.getToInternal() > 0) {
		    if (hasCondition) sb.append(" and ");
		    sb.append(" transfer_to_dept_id = ").append(advancedSearchVO.getToInternal());
		    hasCondition = true;
		}

		if (advancedSearchVO.getTransferType() != null) {
		    if (hasCondition) sb.append(" and ");
		    sb.append(" transfer_type = '").append(advancedSearchVO.getTransferType())
		      .append("' AND GREGORIAN_YEAR >= ").append(advancedSearchVO.getYear());
		    hasCondition=true;
		}

		List<String> defaultConditions = new ArrayList<>();
		String deptId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
		String branchId = CurrentESSession.getAttributeString("branch_id", "");
		String userId = String.valueOf(userCredtinals.getUserId());

		// FromInternal null
		if (advancedSearchVO.getFromInternal() == null || advancedSearchVO.getFromInternal() == 0) {
		    defaultConditions.add("(transfer_from_dept_id = " + deptId +
		            " AND TRANSFER_FROM_BRANCH_ID = " + branchId +
		            " AND transfer_from_id = " + userId + ")");
		}

		// ToInternal null
		if (advancedSearchVO.getToInternal() == null || advancedSearchVO.getToInternal() == 0) {
		    if ("true".equals(CurrentESSession.getAttributeString("cts_user_is_receiver", ""))) {
		        defaultConditions.add("(transfer_to_dept_id = " + deptId +
		                " AND TRANSFER_TO_BRANCH_ID = " + branchId +
		                " AND (transfer_to_id IS NULL OR transfer_to_id = " + userId + "))");
		    } else {
		        defaultConditions.add("(transfer_to_dept_id = " + deptId +
		                " AND TRANSFER_TO_BRANCH_ID = " + branchId +
		                " AND transfer_to_id = " + userId + ")");
		    }
		}

		// Append default conditions with OR if exist
		if (!defaultConditions.isEmpty()) {
		    if (hasCondition) sb.append(" AND ");
		    sb.append("(").append(String.join(" OR ", defaultConditions)).append(")");
		    hasCondition = true;
		}

		// Add privacy condition
		if (hasCondition) {
		    sb.append(" ) ) AND privacy <= ").append(CurrentESSession.getAttributeString("ctsUserDepartmentPrivacy", "")).append(")");
		} else {
		    sb.setLength(0);
		    sb.append("privacy <= ").append(CurrentESSession.getAttributeString("ctsUserDepartmentPrivacy", ""));
		}

		// Append to final where
		where += (where.isEmpty() ? "" : " ") + sb.toString();

		
	

		
		
		
		
		
		// Add user search departments
		String searchDepts = userCredtinals.getSearchDepts();
		if(org.apache.commons.lang.StringUtils.isNotEmpty(searchDepts) && !searchDepts.equalsIgnoreCase("' '"))
		{
			where += " OR (dkey in (select folder_id from cts_transfer where (transfer_from_dept in ("+searchDepts+") or transfer_to_dept in ("+searchDepts+")) AND GREGORIAN_YEAR = "+advancedSearchVO.getYear()+") and privacy = 1)";
		}
		
		if (!where.trim().endsWith(")")) {
		    where += ")";
		}

		return where;
	}

	@Override
	public JSONObject getSearchResult(clsParams params, HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
			SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {

		JSONObject result = new JSONObject();

		DBUtil dbData = null;
		ResultSet useRs = null;

		int intMaxRows = 100;
		int currentPage = 1;
		boolean doBasicPaging = true;
		int maxRows = 100;
		int intAbs = 0;
		boolean getReCount = false;

		String strAction = hsParam.getString("Action", "");
		boolean distinct = hsParam.getBoolean("Distinct", false);

		TableDesc tdesc = tableDescInfo.getTableDesc();

		String strCompView = tdesc.getTableName();
		String strPhTable = tdesc.getDBTable();

		if (!strAction.equals("")) {
			Integer intPos = new Integer(0);
			if (strAction.equalsIgnoreCase("next")) {
				intPos = hsParam.getInt("LastRec");
			} else if (strAction.equalsIgnoreCase("previous")) {
				intPos = hsParam.getInt("FirstRec");
				if (intMaxRows > intPos.intValue()) {
					intPos = new Integer(0);
				} else {
					intPos = new Integer(intPos.intValue() - intMaxRows);
				}
			} else if (strAction.equalsIgnoreCase("this")) {
				intPos = hsParam.getInt("FirstRec");
			}
			intAbs = intPos.intValue();
			if (strAction.equalsIgnoreCase("next")) {
				intAbs--;
			}
		}

		if (tdesc.getRecordsPaging().equals("no")) {
			doBasicPaging = false;
		}

		if (tdesc != null) {
			maxRows = tdesc.getQueryMaxRows();
		}
		String strMaxRows = hsParam.getString("MaxRows", "");
		if (!strMaxRows.equals("") && !strMaxRows.equalsIgnoreCase("${MaxRows}")) {
			maxRows = new Integer(strMaxRows).intValue();
		}

		if (hsParam.getString("PageToDisplay", null) == null) {

			currentPage = ((int) Math.ceil(intAbs / 100)) + 1;
			doBasicPaging = true;

		} else {

			currentPage = new Integer(hsParam.getString("PageToDisplay", "1"));
		}

		hsParam.put(TAG_INTMAXROWS, new Integer(maxRows));

		try {

			// prepare DB connection object
			dbData = new DBUtil(tableDescInfo.getDbName());
			 hsParam.put(TAG_DBDATA, dbData);

			// create script
			StringBuilder script = new StringBuilder();
			script.append(" SELECT ");
			script.append(tableDescInfo.getTableDesc().getIdentFields());
			script.append(" FROM ");
			script.append(tableDescInfo.getTableDesc().getDBTable());

			String condition = generateSearchWhereCondition(advancedSearchVO, userCredtinals);

			String search = fillSearchFields(hsParam, searchFields, userCredtinals, tableDescInfo);

			if (search != null && search != "") {
				condition += " AND ";
				condition += search;
			}

			script.append(" WHERE ");
			script.append(condition);
			String scriptOrder = "";
			String orderBy = tableDescInfo.getOrderBy(); // e.g., "CREATION_DATE DESC"
			String columnName = "";
			String sortDirection = "ASC"; // default

			if (orderBy != null && !orderBy.trim().isEmpty()) {
			    String[] parts = orderBy.trim().split("\\s+");
			    columnName = parts[0];
			    
			    if (parts.length > 1) {
			        String dir = parts[1].toUpperCase();
			        if ("DESC".equals(dir) || "ASC".equals(dir)) {
			            sortDirection = dir;
			        }
			    }
			}
			if ("CREATION_DATE".equalsIgnoreCase(columnName) || "CREATION_DATE_HIJRI".equalsIgnoreCase(columnName)) {
				scriptOrder = "  ORDER BY  "+"TRY_CAST(CONVERT(DATE, CREATION_DATE, 103) AS DATETIME) "+sortDirection+"";
			}else
			 scriptOrder = "  ORDER BY  " + tableDescInfo.getOrderBy();

			String order = fillOrderType(hsParam);

			if (order != null && order != "") {
				//scriptOrder += " , " + order;
				scriptOrder = " ORDER BY " + order;
			}

			String strCommand = script.toString();

			dbData.checkQuery(strCommand);

			useRs = prepareAndExecuteQuery(strCommand + scriptOrder, dbData, tableDescInfo.getTableName());

			// Record count
			if (distinct) {
				try {
					int iNbRows;
					useRs.last();
					iNbRows = useRs.getRow();
					hsParam.put(TAG_RECCOUNT, new Integer(iNbRows));
					useRs.beforeFirst();
				} catch (Exception e) {
					clsStaticData.tra.error(e.getMessage(), e);
				}
			} else {

				Integer intNbrOfParams = (Integer) hsParam.get("NbrOfParams");
				Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);

				if ((currentPage == 1 & doBasicPaging) || hsParam.getString("Where") != null) {

					intRecCount = getRecCount(dbData, strPhTable, condition);

					result.put("iTotalRecords", intRecCount);
					result.put("iTotalDisplayRecords", intRecCount);
					result.put("totalDataTableRecords", intRecCount);

					hsParam.put(TAG_RECCOUNT, new Integer(intRecCount));

				} else {
					result.put("iTotalRecords", hsParam.get("totalDataTableRecords"));
					result.put("iTotalDisplayRecords", hsParam.get("totalDataTableRecords"));
					result.put("totalDataTableRecords", hsParam.get("totalDataTableRecords"));

				}
			}

			if (useRs == null) {
				return null;
			}

			// if paging actived and next or previous action, go to the absolute
			// position
			if (doBasicPaging && !strAction.equals("")) {

				if (intAbs > 0) {
					useRs.absolute(intAbs);

				}
				if (useRs.isLast()) {
					useRs.beforeFirst();
				}
			}

			result.put("aaData", prepJson(params, hsParam, useRs, tdesc));

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(useRs);
			DBUtil.close(dbData);
		}

		return result;
	}

	@Override
	public JSONObject getSubSearchResult(clsParams params ,HashtableParams hsParam, TableDescInfo tableDescInfo , UserCredtinals userCredtinals, Long folderId) {

		JSONObject result = new JSONObject();

		DBUtil dbData = null;
		ResultSet useRs = null;

		int intMaxRows = 100;
		int currentPage = 1;
		boolean doBasicPaging = true;
		int maxRows = 100;
		int intAbs = 0;
		boolean getReCount = false;

		String strAction = hsParam.getString("Action", "");
		boolean distinct = hsParam.getBoolean("Distinct", false);

		TableDesc tdesc = tableDescInfo.getTableDesc();

		String strCompView = tdesc.getTableName();
		String strPhTable = tdesc.getDBTable();

		if (!strAction.equals("")) {
			Integer intPos = new Integer(0);
			if (strAction.equalsIgnoreCase("next")) {
				intPos = hsParam.getInt("LastRec");
			} else if (strAction.equalsIgnoreCase("previous")) {
				intPos = hsParam.getInt("FirstRec");
				if (intMaxRows > intPos.intValue()) {
					intPos = new Integer(0);
				} else {
					intPos = new Integer(intPos.intValue() - intMaxRows);
				}
			} else if (strAction.equalsIgnoreCase("this")) {
				intPos = hsParam.getInt("FirstRec");
			}
			intAbs = intPos.intValue();
			if (strAction.equalsIgnoreCase("next")) {
				intAbs--;
			}
		}

		if (tdesc.getRecordsPaging().equals("no")) {
			doBasicPaging = false;
		}

		if (tdesc != null) {
			maxRows = tdesc.getQueryMaxRows();
		}
		String strMaxRows = hsParam.getString("MaxRows", "");
		if (!strMaxRows.equals("") && !strMaxRows.equalsIgnoreCase("${MaxRows}")) {
			maxRows = new Integer(strMaxRows).intValue();
		}

		if (hsParam.getString("PageToDisplay", null) == null) {

			currentPage = ((int) Math.ceil(intAbs / 100)) + 1;
			doBasicPaging = true;

		} else {

			currentPage = new Integer(hsParam.getString("PageToDisplay", "1"));
		}

		hsParam.put(TAG_INTMAXROWS, new Integer(maxRows));

		try {

			// prepare DB connection object
			dbData = new DBUtil(tableDescInfo.getDbName());
			  hsParam.put(TAG_DBDATA, dbData);
			
			StringBuilder condition = new StringBuilder();
			condition.append(" FOLDER_ID = "+ folderId );
			condition.append(" AND PARENT_TRANSFER IS NOT NULL ");
			
			// create script
			StringBuilder script = new StringBuilder();
			script.append(" SELECT ");
			script.append(tableDescInfo.getTableDesc().getIdentFields());
			script.append(" FROM ");
			script.append(tableDescInfo.getTableDesc().getDBTable());
			script.append(" WHERE ");
			script.append(condition.toString());

			String scriptOrder = "";
			
			if (tableDescInfo.getOrderBy() != null)
				scriptOrder = tableDescInfo.getOrderBy();

			String order = fillOrderType(hsParam);


				if(scriptOrder != null && !scriptOrder.isEmpty() && order != null && !order.isEmpty()){
					scriptOrder += "," + order;
				}else if(scriptOrder == null && order != null){
					scriptOrder = order;
				}
				
				script.append(" ORDER BY " + scriptOrder);
			
				
			String strCommand = script.toString();

			dbData.checkQuery(strCommand);

			useRs = prepareAndExecuteQuery(strCommand , dbData, tableDescInfo.getTableName());

			// Record count
			if (distinct) {
				try {
					int iNbRows;
					useRs.last();
					iNbRows = useRs.getRow();
					hsParam.put(TAG_RECCOUNT, new Integer(iNbRows));
					useRs.beforeFirst();
				} catch (Exception e) {
					clsStaticData.tra.error(e.getMessage(), e);
				}
			} else {

				Integer intNbrOfParams = (Integer) hsParam.get("NbrOfParams");
				Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);

				if ((currentPage == 1 & doBasicPaging) || hsParam.getString("Where") != null) {

					intRecCount = getRecCount(dbData, strPhTable, condition.toString());

					result.put("iTotalRecords", intRecCount);
					result.put("iTotalDisplayRecords", intRecCount);
					result.put("totalDataTableRecords", intRecCount);

					hsParam.put(TAG_RECCOUNT, new Integer(intRecCount));

				} else {
					result.put("iTotalRecords", hsParam.get("totalDataTableRecords"));
					result.put("iTotalDisplayRecords", hsParam.get("totalDataTableRecords"));
					result.put("totalDataTableRecords", hsParam.get("totalDataTableRecords"));

				}
			}

			if (useRs == null) {
				return null;
			}

			// if paging actived and next or previous action, go to the absolute
			// position
			if (doBasicPaging && !strAction.equals("")) {

				if (intAbs > 0) {
					useRs.absolute(intAbs);

				}
				if (useRs.isLast()) {
					useRs.beforeFirst();
				}
			}

			result.put("aaData", prepJson(params, hsParam, useRs, tdesc));

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(useRs);
			DBUtil.close(dbData);
		}

		return result;

	}
	
	
	
	private ResultSet prepareAndExecuteQuery(String sqlCommand,DBUtil dbData, String tableName)
			throws Exception {

		return dbData.execQueryPrepareStatement(tableName, sqlCommand, fields, ResultSet.TYPE_SCROLL_INSENSITIVE,
				ResultSet.CONCUR_READ_ONLY);
	}

	private JSONArray prepJson(clsParams params, HashtableParams hsParam, ResultSet rs, TableDesc tdesc) throws Exception {

		JSONObject jGlobal = new JSONObject();

		
        String strLinkType = params.getAParam(hsParam, "LinkType", "key");
        String strFillParams = params.getAParam(hsParam, "FillParams", "");

		HashMap<String, String> hshCache = new HashMap<String, String>();
		int intMaxRows = ((Integer) hsParam.get(TAG_INTMAXROWS)).intValue();
		int intFirstRec = rs.getRow();
		int intLastRec = 0;

		DBUtil dbData = (DBUtil) hsParam.get(TAG_DBDATA);
		String strMode = hsParam.getString("Mode", TAG_QUERY);
		ResultSetMetaData rsmd = rs.getMetaData();
		int nbr = rsmd.getColumnCount();
		boolean blnProps = false;

		if (hsParam.getString("FieldProps", "no").equalsIgnoreCase("yes")) {
			blnProps = true;
		}

		int ctr = 0;
		int intRecNbr = 0;

		boolean getScores = false;

		if (rs instanceof CachedResultSet) {
			getScores = ((CachedResultSet) rs).hasScore();
		}

		JSONArray jsonArray = new JSONArray();

		while ((rs.next()) && (ctr < intMaxRows)) {

			boolean blnUKField = false;
			ctr++;
			intRecNbr++;

			int total_rows = rs.getMetaData().getColumnCount();
			JSONObject obj = new JSONObject();
			for (int i = 1; i <= total_rows; i++) {
				
				String strValue = dbData.getFieldValue(rs, rsmd, i, tdesc);
                String strFName = rsmd.getColumnLabel(i);
                String strUName = strFName;

                String strControl = tdesc.getFieldProp(strFName, TAG_CONTROL);
				
                String strNewVal = "";
                
                // get the values from the linked tables
                if ((strLinkType.equals("both") || strLinkType.equals(TAG_VALUE)) && (strControl.startsWith("link") || strControl.startsWith("thes") || strControl.startsWith("tm") || strControl.startsWith("typoAtt"))) {
                    strNewVal = clsStaticData.getInstance().getKeyValues(tdesc,  strFName,
                                                                         strValue,
                                                                         params.getUserLang(),
                                                                         hshCache,
                                                                         false, params.getTransFields().containsKey(strFName.toUpperCase()));
                    strValue = strNewVal;
                }

                if ((strLinkType.equals("both") || strLinkType.equals(TAG_VALUE)) && strControl.startsWith("list")) {
                    strNewVal = clsStaticData.getCodedListValues(tdesc, strFName, strValue);
                    strValue = strNewVal;
                }
                if ((strLinkType.equals("both") || strLinkType.equals(TAG_VALUE)) && strControl.startsWith("prf")) {
                    try {
                        ESPRF esprf = (ESPRF) URISolver.resolve(strValue);
                        prfProfileAPI prfProfile = new prfProfileAPI(esprf);
                        strNewVal = prfProfile.profile().getProfileLabel();
                        strValue = strNewVal;
                    }
                    catch (Exception e) {
                        clsStaticData.tra.error(e.getMessage(), e);
                    }

                }
                
				obj.put(strFName , strValue);
			}
			jsonArray.put(obj);

		}

		Integer intNbrOfParams = (Integer) hsParam.get("NbrOfParams");
		Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);

		try {
			if (!rs.isAfterLast()) {
				intLastRec = rs.getRow();
			}
		} catch (Exception e) {
			clsStaticData.tra.error("isAfterLast() : " + e.getMessage(), e);
		}

		return jsonArray;
	}

	private int getRecCount(DBUtil dbData, String tableName, String whereCondition) {

		StringBuilder countScript = new StringBuilder();
		countScript.append(" SELECT COUNT(*) ");
		countScript.append(" FROM ");
		countScript.append(tableName);
		countScript.append(" WHERE ");
		countScript.append(whereCondition);

		ResultSet rsCnt = null;

		try {

			rsCnt = dbData.execQueryPrepareStatement(tableName, countScript.toString(), fields);

			while (rsCnt != null && rsCnt.next()) {
				return rsCnt.getInt(1);
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rsCnt);
		}

		return 0;
	}

	@Override
	public JSONObject getEnjazDashboardInfo(List<Long> depts, String fromDate, String toDate,Long userKey, 
			String structReveiver, String branchId) throws Exception {

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		
		
		 DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		 Calendar cal = Calendar.getInstance();
		 Date sysdate = new Date(cal.getTimeInMillis());
		String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
		String currentYear = hijri_date.substring(hijri_date.lastIndexOf("-")+1,hijri_date.length());
		
		JSONObject result = new JSONObject();

		int totalTransfers = 0;
		int inboxTransfers = 0;

		int totalFolders = 0;
		int inboxFolders = 0;
		int totalFolderSign = 0;
		int totalFolderNeedComplete = 0;
		int totalFolderDelayed = 0;
		
		int totalElectronics = 0;

		StringBuilder total = new StringBuilder();
		DBUtil db = null;
		ResultSet res = null;

		List<JSONObject> monthlyList = new ArrayList<>();
		List<JSONObject> monthlyList2 = new ArrayList<>();
		List<JSONObject> monthlyElectronicList = new ArrayList<>();
		String privacy = CurrentESSession.getAttributeString("ctsUserDepartmentPrivacy", "1") ; //"ctsUserPrivacyLevel"

		try {
			db = new DBUtil();
	
			if(CurrentESSession.getAttributeString("cts_db_type", db.getJDBCDriverInfo().getDBType().getType()).equalsIgnoreCase("sqlserver")) {
				total.append(" SELECT  SUM(FOLDER_TOTAL_COUNT) AS FOLDER_TOTAL_COUNT , SUM(TRANSFER_TOTAL_COUNT) AS TRANSFER_TOTAL_COUNT , ");
				total.append(" SUM(FOLDER_INBOX_COUNT) AS FOLDER_INBOX_COUNT , SUM(TRANSFER_INBOX_COUNT) AS TRANSFER_INBOX_COUNT  , SUM(TOTAL_ELECTRONIC_COUNT) AS TOTAL_ELECTRONIC_COUNT , SUM(TOTAL_FOLDER_SIGN_COUNT) AS TOTAL_FOLDER_SIGN_COUNT , SUM(TOTAL_FOLDER_COMPLETE_COUNT) AS TOTAL_FOLDER_COMPLETE_COUNT , SUM(TOTAL_FOLDER_DELAYED_COUNT) AS TOTAL_FOLDER_DELAYED_COUNT, LABEL FROM ( ");
				total.append(" SELECT COUNT( DISTINCT FOLDER_ID)   AS FOLDER_TOTAL_COUNT ,");
				total.append(" 0 AS TRANSFER_TOTAL_COUNT, 0 AS FOLDER_INBOX_COUNT,0 AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT , 0 AS TOTAL_FOLDER_SIGN_COUNT ,  0 AS TOTAL_FOLDER_COMPLETE_COUNT , 0 AS TOTAL_FOLDER_DELAYED_COUNT  , FORMAT(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE = 'TO'  AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') and COALESCE(privacy,'0') <= '"+privacy+"' AND REFERENCE_NUMBER IS NOT NULL AND parent_transfer is not null ");
				//ALGAZAR  GET ALL FOLDER WHICH CLOSED AND INBOX NOT SENT  
				total.append(" AND ((STATUS = 'Closed' AND CLOSEDBY_ID IS NOT NULL )OR (STATUS <> 'Closed' AND TRANSFER_STATUS <> 'Closed')) ");
				if(userKey==0){
					total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " ))");
				}else{
					total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to_id = "+userKey+"))");
				}
				
				
				total.append(" AND TRANSFER_DATE >= CONVERT(DATETIME,'" + fromDate + " ', 102) ");
				total.append(" AND TRANSFER_DATE <= CONVERT(DATETIME, '" + toDate + " 23:59:00:000' , 102) ");
				total.append(" GROUP BY FORMAT(TRANSFER_DATE, 'yyyy-MM') ");
				
				total.append(" UNION ");
				
				total.append(" SELECT 0 AS FOLDER_TOTAL_COUNT, COUNT(folder_id) AS TRANSFER_TOTAL_COUNT, 0 AS FOLDER_INBOX_COUNT ,");
				total.append(" 0 AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT, 0 AS TOTAL_FOLDER_SIGN_COUNT ,  0 AS TOTAL_FOLDER_COMPLETE_COUNT , 0 AS TOTAL_FOLDER_DELAYED_COUNT  , FORMAT(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE = 'TO' AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') and COALESCE(privacy,'0') <= '"+privacy+"'  AND REFERENCE_NUMBER IS NOT NULL ");
				total.append(" AND parent_transfer is not null  ");
				if(userKey==0){
					total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" ))");
				}else{
				total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to_id = "+userKey+"))");
				}
				total.append(" AND TRANSFER_DATE >= CONVERT(DATETIME, '" + fromDate + "' , 102) ");
				total.append(" AND TRANSFER_DATE <= CONVERT(DATETIME, '" + toDate + " 23:59:00:000' , 102) ");
				total.append(" GROUP BY FORMAT(TRANSFER_DATE, 'yyyy-MM') ");
				
				total.append(" UNION ");
		
				total.append(" SELECT 0 AS FOLDER_TOTAL_COUNT, 0 AS TRANSFER_TOTAL_COUNT, COUNT( DISTINCT FOLDER_ID)   AS FOLDER_INBOX_COUNT ,");
				total.append(" COUNT( DISTINCT TRANSFER_ID )     AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT, 0 AS TOTAL_FOLDER_SIGN_COUNT ,  0 AS TOTAL_FOLDER_COMPLETE_COUNT , 0 AS TOTAL_FOLDER_DELAYED_COUNT  , FORMAT(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE = 'TO' AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') and COALESCE(privacy,'0') <= '"+privacy+"'  AND REFERENCE_NUMBER IS NOT NULL ");
				total.append(" AND TRANSFER_STATUS  = 'Inbox' AND STATUS != 'Closed' ");
				if(userKey==0){
					total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" ))");
				}else{
				total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to_id = "+userKey+"))");
				}
				total.append(" AND TRANSFER_DATE >= CONVERT(DATETIME, '" + fromDate + "' , 102) ");
				total.append(" AND TRANSFER_DATE <= CONVERT(DATETIME, '" + toDate + " 23:59:00:000' , 102) ");
				total.append(" GROUP BY FORMAT(TRANSFER_DATE, 'yyyy-MM') ");
		
				total.append(" UNION ");
		
				total.append(" SELECT 0 AS FOLDER_TOTAL_COUNT, 0 AS TRANSFER_TOTAL_COUNT, 0   AS FOLDER_INBOX_COUNT ,");
				total.append(" 0 AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT, COUNT(DISTINCT TRANSFER_ID) AS TOTAL_FOLDER_SIGN_COUNT ,  0 AS TOTAL_FOLDER_COMPLETE_COUNT , 0 AS TOTAL_FOLDER_DELAYED_COUNT  , FORMAT(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE = 'TO' AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' and COALESCE(privacy,'0') <= '"+privacy+"'  AND REFERENCE_NUMBER IS NOT NULL ");
				total.append(" AND TRANSFER_STATUS  = 'Inbox' AND TRANSFER_PURPOSE = 6  ");
				if(userKey==0){
					total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" ))");
				}else{
				total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to_id = "+userKey+"))");
				}
				total.append(" AND TRANSFER_DATE >= CONVERT(DATETIME, '" + fromDate + "' , 102) ");
				total.append(" AND TRANSFER_DATE <= CONVERT(DATETIME, '" + toDate + " 23:59:00:000' , 102) ");
				total.append(" GROUP BY FORMAT(TRANSFER_DATE, 'yyyy-MM') ");
		
				total.append(" UNION ");
		
				total.append("  SELECT 0 AS FOLDER_TOTAL_COUNT, 0  AS TRANSFER_TOTAL_COUNT, 0 AS FOLDER_INBOX_COUNT , 0 AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT, 0 AS TOTAL_FOLDER_SIGN_COUNT , COUNT(DISTINCT TRANSFER_ID) AS TOTAL_FOLDER_COMPLETE_COUNT , ");
				total.append(" 0  AS TOTAL_FOLDER_DELAYED_COUNT , FORMAT(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE   = 'TO' AND TYPE IN ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' and COALESCE(privacy,'0') <= '"+privacy+"'  AND REFERENCE_NUMBER IS NOT NULL AND TRANSFER_STATUS   = 'Inbox' ");
				if(userKey==0){
					total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" ))");	
				}else{
					total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to_id = "+userKey+"))");	
				}
				
				total.append(" AND CAST(DUEDATE AS DATE) = CAST(GETDATE() AS DATE)  GROUP BY FORMAT(TRANSFER_DATE, 'yyyy-MM') ");
		
				total.append(" UNION ");
		
				total.append("  SELECT 0 AS FOLDER_TOTAL_COUNT, 0  AS TRANSFER_TOTAL_COUNT, 0 AS FOLDER_INBOX_COUNT , 0 AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT, 0 AS TOTAL_FOLDER_SIGN_COUNT , 0 AS TOTAL_FOLDER_COMPLETE_COUNT , ");
				total.append(" COUNT(DISTINCT TRANSFER_ID)  AS TOTAL_FOLDER_DELAYED_COUNT , FORMAT(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE   = 'TO' AND TYPE IN ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' and COALESCE(privacy,'0') <= '"+privacy+"'  AND REFERENCE_NUMBER IS NOT NULL AND TRANSFER_STATUS   = 'Inbox' ");
				if(userKey==0){
					total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " ))");
				}else{
					total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to_id = "+userKey+"))");
				}
				
				total.append(" AND CAST(DUEDATE AS DATE) < CAST(GETDATE() AS DATE)  GROUP BY FORMAT(TRANSFER_DATE, 'yyyy-MM') ");

				
				total.append(" UNION ");
						
				total.append(" SELECT 0 AS FOLDER_TOTAL_COUNT ,");
				total.append(" 0  AS TRANSFER_TOTAL_COUNT, 0 AS FOLDER_INBOX_COUNT,0 AS TRANSFER_INBOX_COUNT,  ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT  , 0 AS TOTAL_FOLDER_SIGN_COUNT ,  0 AS TOTAL_FOLDER_COMPLETE_COUNT , 0 AS TOTAL_FOLDER_DELAYED_COUNT  , FORMAT(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE = 'TO' AND TYPE = 'Outgoing' AND REFERENCE_NUMBER IS NOT NULL AND  IS_ELECTRONIC = 'true' ");
				total.append(" AND TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")"));
				total.append(" AND TRANSFER_DATE >= CONVERT(DATETIME, '" + fromDate + "' , 102) ");
				total.append(" AND TRANSFER_DATE <= CONVERT(DATETIME, '" + toDate + " 23:59:00:000' , 102) ");
				total.append(" GROUP BY FORMAT(TRANSFER_DATE, 'yyyy-MM')) AS RESULT GROUP BY LABEL ORDER BY LABEL ");
			}
			else {
				total.append(" SELECT  SUM(FOLDER_TOTAL_COUNT) AS FOLDER_TOTAL_COUNT , SUM(TRANSFER_TOTAL_COUNT) AS TRANSFER_TOTAL_COUNT , ");
				total.append(" SUM(FOLDER_INBOX_COUNT) AS FOLDER_INBOX_COUNT , SUM(TRANSFER_INBOX_COUNT) AS TRANSFER_INBOX_COUNT  , SUM(TOTAL_ELECTRONIC_COUNT) AS TOTAL_ELECTRONIC_COUNT , SUM(TOTAL_FOLDER_SIGN_COUNT) AS TOTAL_FOLDER_SIGN_COUNT , SUM(TOTAL_FOLDER_COMPLETE_COUNT) AS TOTAL_FOLDER_COMPLETE_COUNT , SUM(TOTAL_FOLDER_DELAYED_COUNT) AS TOTAL_FOLDER_DELAYED_COUNT, LABEL FROM ( ");
				total.append(" SELECT COUNT( DISTINCT FOLDER_ID)   AS FOLDER_TOTAL_COUNT ,");
				total.append(" COUNT( case when parent_transfer is null then 1 end )     AS TRANSFER_TOTAL_COUNT, 0 AS FOLDER_INBOX_COUNT,0 AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT , 0 AS TOTAL_FOLDER_SIGN_COUNT ,  0 AS TOTAL_FOLDER_COMPLETE_COUNT , 0 AS TOTAL_FOLDER_DELAYED_COUNT  , TO_CHAR(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE = 'TO' AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed'  AND REFERENCE_NUMBER IS NOT NULL ");
				total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to_id = "+userKey+"))");
				total.append(" AND TRANSFER_DATE >= TO_DATE('" + fromDate + "' , 'yyyy-MM-DD') ");
				total.append(" AND TRANSFER_DATE <= TO_DATE('" + toDate + " 23:59:00:000' , 'yyyy-MM-DD') ");
				total.append(" GROUP BY TO_CHAR(TRANSFER_DATE, 'yyyy-MM') ");
				
				total.append(" UNION ");
		
				total.append(" SELECT 0 AS FOLDER_TOTAL_COUNT, 0 AS TRANSFER_TOTAL_COUNT, COUNT( DISTINCT FOLDER_ID)   AS FOLDER_INBOX_COUNT ,");
				total.append(" COUNT( DISTINCT TRANSFER_ID )     AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT, 0 AS TOTAL_FOLDER_SIGN_COUNT ,  0 AS TOTAL_FOLDER_COMPLETE_COUNT , 0 AS TOTAL_FOLDER_DELAYED_COUNT  , TO_CHAR(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE = 'TO' AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') AND REFERENCE_NUMBER IS NOT NULL ");
				total.append(" AND TRANSFER_STATUS  = 'Inbox' AND STATUS != 'Closed' ");
				total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to_id = "+userKey+"))");
				total.append(" AND TRANSFER_DATE >= TO_DATE('" + fromDate + "' , 'yyyy-MM-DD') ");
				total.append(" AND TRANSFER_DATE <= TO_DATE('" + toDate + " 23:59:00:000' , 'yyyy-MM-DD') ");
				total.append(" GROUP BY TO_CHAR(TRANSFER_DATE, 'yyyy-MM') ");
		
				total.append(" UNION ");
		
				total.append(" SELECT 0 AS FOLDER_TOTAL_COUNT, 0 AS TRANSFER_TOTAL_COUNT, 0   AS FOLDER_INBOX_COUNT ,");
				total.append(" 0 AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT, COUNT(DISTINCT TRANSFER_ID) AS TOTAL_FOLDER_SIGN_COUNT ,  0 AS TOTAL_FOLDER_COMPLETE_COUNT , 0 AS TOTAL_FOLDER_DELAYED_COUNT  , TO_CHAR(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE = 'TO' AND TYPE in ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' AND REFERENCE_NUMBER IS NOT NULL ");
				total.append(" AND TRANSFER_STATUS  = 'Inbox' AND TRANSFER_PURPOSE = 6  ");
				total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to_id = "+userKey+"))");
				total.append(" AND TRANSFER_DATE >= TO_DATE('" + fromDate + "' , 'yyyy-MM-DD') ");
				total.append(" AND TRANSFER_DATE <= TO_DATE('" + toDate + " 23:59:00:000'' , 'yyyy-MM-DD') ");
				total.append(" GROUP BY TO_CHAR(TRANSFER_DATE, 'yyyy-MM') ");
		
				total.append(" UNION ");
		
				total.append("  SELECT 0 AS FOLDER_TOTAL_COUNT, 0  AS TRANSFER_TOTAL_COUNT, 0 AS FOLDER_INBOX_COUNT , 0 AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT, 0 AS TOTAL_FOLDER_SIGN_COUNT , COUNT(DISTINCT TRANSFER_ID) AS TOTAL_FOLDER_COMPLETE_COUNT , ");
				total.append(" 0  AS TOTAL_FOLDER_DELAYED_COUNT , TO_CHAR(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE   = 'TO' AND TYPE IN ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' AND REFERENCE_NUMBER IS NOT NULL AND TRANSFER_STATUS   = 'Inbox' ");
				total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") +" and transfer_to_id = "+userKey+"))");
				total.append(" AND TO_CHAR(DUEDATE, 'yyyy-MM-DD')  = TO_CHAR(SYSDATE , 'yyyy-MM-DD')  GROUP BY TO_CHAR(TRANSFER_DATE, 'yyyy-MM') ");
		
				total.append(" UNION ");
		
				total.append("  SELECT 0 AS FOLDER_TOTAL_COUNT, 0  AS TRANSFER_TOTAL_COUNT, 0 AS FOLDER_INBOX_COUNT , 0 AS TRANSFER_INBOX_COUNT, ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT, 0 AS TOTAL_FOLDER_SIGN_COUNT , 0 AS TOTAL_FOLDER_COMPLETE_COUNT , ");
				total.append(" COUNT(DISTINCT TRANSFER_ID)  AS TOTAL_FOLDER_DELAYED_COUNT , TO_CHAR(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE   = 'TO' AND TYPE IN ('Incoming','Internal','Outgoing','Internal_Draft') AND STATUS  != 'Closed' AND REFERENCE_NUMBER IS NOT NULL AND TRANSFER_STATUS   = 'Inbox' ");
				total.append(" AND ((TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to is null and '"+structReveiver+"'='true') or ( TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")") + " and transfer_to_id = "+userKey+"))");
				total.append(" AND TO_CHAR(DUEDATE, 'yyyy-MM-DD')  < TO_CHAR(SYSDATE , 'yyyy-MM-DD')   GROUP BY TO_CHAR(TRANSFER_DATE, 'yyyy-MM') ");		
				
				total.append(" UNION ");
						
				total.append(" SELECT 0 AS FOLDER_TOTAL_COUNT ,");
				total.append(" 0  AS TRANSFER_TOTAL_COUNT, 0 AS FOLDER_INBOX_COUNT,0 AS TRANSFER_INBOX_COUNT,  ");
				total.append(" 0 AS TOTAL_ELECTRONIC_COUNT  , 0 AS TOTAL_FOLDER_SIGN_COUNT ,  0 AS TOTAL_FOLDER_COMPLETE_COUNT , 0 AS TOTAL_FOLDER_DELAYED_COUNT  , TO_CHAR(TRANSFER_DATE, 'yyyy-MM') AS LABEL FROM "+ctsSchema+".CTS_FOLDER_TRANSFER_INBOX ");
				total.append(" WHERE TRANSFER_TYPE = 'TO' AND TYPE = 'Outgoing' AND REFERENCE_NUMBER IS NOT NULL AND  IS_ELECTRONIC = 'true' ");
				total.append(" AND TRANSFER_TO_DEPT_ID IN " + depts.toString().replace("[", "(").replace("]", ")"));
				total.append(" AND TRANSFER_DATE >= TO_DATE('" + fromDate + "' , 'yyyy-MM-DD') ");
				total.append(" AND TRANSFER_DATE <= TO_DATE('" + toDate + "' , 'yyyy-MM-DD') ");
				total.append(" GROUP BY TO_CHAR(TRANSFER_DATE, 'yyyy-MM')) GROUP BY LABEL ORDER BY LABEL ");
			}

			res = db.execQuery(total.toString());

			while (res.next()) {

				int trxCountTF = res.getInt("FOLDER_TOTAL_COUNT");
				trxCountTF = trxCountTF > 0 ? trxCountTF : 0;
				
				int trxCountTT = res.getInt("TRANSFER_TOTAL_COUNT");
				trxCountTT = trxCountTT > 0 ? trxCountTT : 0;
				
				int trxCountIF = res.getInt("FOLDER_INBOX_COUNT");
				trxCountIF = trxCountIF > 0 ? trxCountIF : 0;
				
				int trxCountIT = res.getInt("TRANSFER_INBOX_COUNT");
				trxCountIT = trxCountIT > 0 ? trxCountIT : 0;
				
				int trxCountE = res.getInt("TOTAL_ELECTRONIC_COUNT");
				trxCountE = trxCountE > 0 ? trxCountE : 0;
				
				int trxCountAF = res.getInt("TOTAL_FOLDER_SIGN_COUNT");
				trxCountAF = trxCountAF > 0 ? trxCountAF : 0;
				
				int trxCountFC = res.getInt("TOTAL_FOLDER_COMPLETE_COUNT");
				trxCountFC = trxCountFC > 0 ? trxCountFC : 0;
				
				int trxCountFD = res.getInt("TOTAL_FOLDER_DELAYED_COUNT");
				trxCountFD = trxCountFD > 0 ? trxCountFD : 0;
				
				String label = res.getString("LABEL");

				JSONObject obj2 = new JSONObject();
				obj2.put("label", label);
				obj2.put("closed", (trxCountTF - trxCountIF) > 0 ? trxCountTF - trxCountIF : 0);
				obj2.put("inbox", trxCountIF);				
				obj2.put("total",trxCountTF);
				
				JSONObject obj4 = new JSONObject();
				obj4.put("label", label);
				obj4.put("closed", (trxCountTT - trxCountIT) > 0 ? trxCountTT - trxCountIT : 0);
				obj4.put("total", trxCountTT);
				obj4.put("sign", trxCountAF);
				obj4.put("needComplete", trxCountFC);
				obj4.put("delayed", trxCountFD);
				
				JSONObject obj6 = new JSONObject();
				obj6.put("label", label);
				obj6.put("total", trxCountE);
				
				totalFolders += trxCountTF;
				inboxFolders += trxCountIF;
				
				totalTransfers += trxCountTT;
				inboxTransfers +=trxCountIT;
				totalFolderSign += trxCountAF;
				totalFolderNeedComplete += trxCountFC;
				totalFolderDelayed += trxCountFD;
				
				totalElectronics += trxCountE;
						
				monthlyList.add(obj2);
				monthlyList2.add(obj4);
				monthlyElectronicList.add(obj6);

			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		result.put("monthlyStatistical", monthlyList);
		result.put("monthlyStatistical2", monthlyList2);
		result.put("monthlyElectronicStatistical", monthlyElectronicList);

		JSONObject obj1 = new JSONObject();
		obj1.put("total", totalFolders);
		obj1.put("inbox", inboxFolders);
		obj1.put("closed", (totalFolders - inboxFolders) > 0 ? totalFolders - inboxFolders : 0);
		obj1.put("sign", totalFolderSign);
		obj1.put("needComplete", totalFolderNeedComplete);
		obj1.put("delayed", totalFolderDelayed);
		result.put("correspondence", Arrays.asList(obj1));

		JSONObject obj3 = new JSONObject();
		obj3.put("total", totalTransfers);
		obj3.put("inbox", inboxTransfers);
		obj3.put("closed", (totalTransfers - inboxTransfers) > 0 ? totalTransfers - inboxTransfers : 0);
		result.put("transfers", Arrays.asList(obj3));

		JSONObject obj6 = new JSONObject();
		obj6.put("total", totalElectronics);
		result.put("totalElectronicCorrespondences", Arrays.asList(obj6));

		JSONObject jsonObject = new JSONObject();
		jsonObject.put("enjazTrx", result);
		
		return jsonObject;
	}
	
	@Override
	public JSONObject getSearchResultForMultipleTransfers(clsParams params, HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
			SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {

		JSONObject result = new JSONObject();

		DBUtil dbData = null;
		ResultSet useRs = null;

		int intMaxRows = 100;
		int currentPage = 1;
		boolean doBasicPaging = true;
		int maxRows = 100;
		int intAbs = 0;
		boolean getReCount = false;

		String strAction = hsParam.getString("Action", "");
		boolean distinct = hsParam.getBoolean("Distinct", false);

		TableDesc tdesc = tableDescInfo.getTableDesc();

		String strCompView = tdesc.getTableName();
		String strPhTable = tdesc.getDBTable();

		if (!strAction.equals("")) {
			Integer intPos = new Integer(0);
			if (strAction.equalsIgnoreCase("next")) {
				intPos = hsParam.getInt("LastRec");
			} else if (strAction.equalsIgnoreCase("previous")) {
				intPos = hsParam.getInt("FirstRec");
				if (intMaxRows > intPos.intValue()) {
					intPos = new Integer(0);
				} else {
					intPos = new Integer(intPos.intValue() - intMaxRows);
				}
			} else if (strAction.equalsIgnoreCase("this")) {
				intPos = hsParam.getInt("FirstRec");
			}
			intAbs = intPos.intValue();
			if (strAction.equalsIgnoreCase("next")) {
				intAbs--;
			}
		}

		if (tdesc.getRecordsPaging().equals("no")) {
			doBasicPaging = false;
		}

		if (tdesc != null) {
			maxRows = tdesc.getQueryMaxRows();
		}
		String strMaxRows = hsParam.getString("MaxRows", "");
		if (!strMaxRows.equals("") && !strMaxRows.equalsIgnoreCase("${MaxRows}")) {
			maxRows = new Integer(strMaxRows).intValue();
		}

		if (hsParam.getString("PageToDisplay", null) == null) {

			currentPage = ((int) Math.ceil(intAbs / 100)) + 1;
			doBasicPaging = true;

		} else {

			currentPage = new Integer(hsParam.getString("PageToDisplay", "1"));
		}

		hsParam.put(TAG_INTMAXROWS, new Integer(maxRows));

		try {

			// prepare DB connection object
			dbData = new DBUtil(tableDescInfo.getDbName());
			 hsParam.put(TAG_DBDATA, dbData);

			// create script
			StringBuilder script = new StringBuilder();
			script.append(" SELECT ");
			script.append(tableDescInfo.getTableDesc().getIdentFields());
			script.append(" FROM ");
			script.append(tableDescInfo.getTableDesc().getDBTable());

			String condition = generateSearchWhereConditionForMultipleTransfers(advancedSearchVO, userCredtinals);

			String search = fillSearchFields(hsParam, searchFields, userCredtinals, tableDescInfo);

			if (search != null && search != "") {
				condition += " AND ";
				condition += search;
			}

			script.append(" WHERE ");
			script.append(condition);

			String scriptOrder = "  ORDER BY  " + tableDescInfo.getOrderBy();

			String order = fillOrderType(hsParam);

			if (order != null && order != "") {
				scriptOrder += " , " + order;
			}

			String strCommand = script.toString();

			dbData.checkQuery(strCommand);

			useRs = prepareAndExecuteQuery(strCommand + scriptOrder, dbData, tableDescInfo.getTableName());

			// Record count
			if (distinct) {
				try {
					int iNbRows;
					useRs.last();
					iNbRows = useRs.getRow();
					hsParam.put(TAG_RECCOUNT, new Integer(iNbRows));
					useRs.beforeFirst();
				} catch (Exception e) {
					clsStaticData.tra.error(e.getMessage(), e);
				}
			} else {

				Integer intNbrOfParams = (Integer) hsParam.get("NbrOfParams");
				Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);

				if ((currentPage == 1 & doBasicPaging) || hsParam.getString("Where") != null) {

					intRecCount = getRecCount(dbData, strPhTable, condition);

					result.put("iTotalRecords", intRecCount);
					result.put("iTotalDisplayRecords", intRecCount);
					result.put("totalDataTableRecords", intRecCount);

					hsParam.put(TAG_RECCOUNT, new Integer(intRecCount));

				} else {
					result.put("iTotalRecords", hsParam.get("totalDataTableRecords"));
					result.put("iTotalDisplayRecords", hsParam.get("totalDataTableRecords"));
					result.put("totalDataTableRecords", hsParam.get("totalDataTableRecords"));

				}
			}

			if (useRs == null) {
				return null;
			}

			// if paging actived and next or previous action, go to the absolute
			// position
			if (doBasicPaging && !strAction.equals("")) {

				if (intAbs > 0) {
					useRs.absolute(intAbs);

				}
				if (useRs.isLast()) {
					useRs.beforeFirst();
				}
			}

			result.put("aaData", prepJson(params, hsParam, useRs, tdesc));

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(useRs);
			DBUtil.close(dbData);
		}

		return result;
	}

	@Override
	public String generateSearchWhereConditionForMultipleTransfers(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		String transferCondition = "";
		String documentCondition = "";
		String where = "";

		if ((advancedSearchVO.getReferenceNumber() != null && !advancedSearchVO.getReferenceNumber().isEmpty())&& advancedSearchVO.getYear() != null) {
			String searchedRefNb = advancedSearchVO.getYear() + "/" + advancedSearchVO.getReferenceNumber().trim();

			where += " ( REFERENCE_NUMBER like '%" + searchedRefNb + "%' OR (REFERENCE_NUMBER = '"
					+ advancedSearchVO.getReferenceNumber().trim() + "' and YEAR = " + advancedSearchVO.getYear() + "))";
		}else{
			where += " 1 = 1 ";
		}

		if (advancedSearchVO.getYear() != null && advancedSearchVO.getYear() > 0) {

			if (where != "") {
				where += " and YEAR = " + advancedSearchVO.getYear();
			} else {
				where = " YEAR = " + advancedSearchVO.getYear();
			}
		}

		if (advancedSearchVO.getLabel() != null && !advancedSearchVO.getLabel().isEmpty()) {

			if (where != "") {
				where += " and LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
			} else {
				where = "  LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
			}
		}

		if (advancedSearchVO.getExternalReference() != null && !advancedSearchVO.getExternalReference().isEmpty()) {

			if (where != "") {
				where += " and  EXTERNAL_REFERENCE = '" + advancedSearchVO.getExternalReference().trim() + "'";
			} else {
				where = " EXTERNAL_REFERENCE = '" + advancedSearchVO.getExternalReference().trim() + "'";
			}
		}
		
		where +=" and ( ";
		
		String depts = userCredtinals.getDepts();
		
		where += " dkey in (select folder_id from cts_transfer where ( transfer_to_dept in (" + depts + ") AND TRANSFER_TO_BRANCH_ID = " + userCredtinals.getBranch_id() +" ) AND HIJRI_YEAR >= "+advancedSearchVO.getYear()+" and transfer_status = 'Inbox')";
		
		where += ")";

		return where;

	}
	
	@Override
	public JSONObject getGeneralSearchResult(clsParams params, HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
			SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {

		JSONObject result = new JSONObject();

		DBUtil dbData = null;
		ResultSet useRs = null;

		int intMaxRows = 100;
		int currentPage = 1;
		boolean doBasicPaging = true;
		int maxRows = 100;
		int intAbs = 0;
		boolean getReCount = false;

		String strAction = hsParam.getString("Action", "");
		boolean distinct = hsParam.getBoolean("Distinct", false);

		TableDesc tdesc = tableDescInfo.getTableDesc();

		String strCompView = tdesc.getTableName();
		String strPhTable = tdesc.getDBTable();

		if (!strAction.equals("")) {
			Integer intPos = new Integer(0);
			if (strAction.equalsIgnoreCase("next")) {
				intPos = hsParam.getInt("LastRec");
			} else if (strAction.equalsIgnoreCase("previous")) {
				intPos = hsParam.getInt("FirstRec");
				if (intMaxRows > intPos.intValue()) {
					intPos = new Integer(0);
				} else {
					intPos = new Integer(intPos.intValue() - intMaxRows);
				}
			} else if (strAction.equalsIgnoreCase("this")) {
				intPos = hsParam.getInt("FirstRec");
			}
			intAbs = intPos.intValue();
			if (strAction.equalsIgnoreCase("next")) {
				intAbs--;
			}
		}

		if (tdesc.getRecordsPaging().equals("no")) {
			doBasicPaging = false;
		}

		if (tdesc != null) {
			maxRows = tdesc.getQueryMaxRows();
		}
		String strMaxRows = hsParam.getString("MaxRows", "");
		if (!strMaxRows.equals("") && !strMaxRows.equalsIgnoreCase("${MaxRows}")) {
			maxRows = new Integer(strMaxRows).intValue();
		}

		if (hsParam.getString("PageToDisplay", null) == null) {

			currentPage = ((int) Math.ceil(intAbs / 100)) + 1;
			doBasicPaging = true;

		} else {

			currentPage = new Integer(hsParam.getString("PageToDisplay", "1"));
		}

		hsParam.put(TAG_INTMAXROWS, new Integer(maxRows));

		try {

			// prepare DB connection object
			dbData = new DBUtil(tableDescInfo.getDbName());
			 hsParam.put(TAG_DBDATA, dbData);

			// create script
			StringBuilder script = new StringBuilder();
			script.append(" SELECT ");
			script.append(tableDescInfo.getTableDesc().getIdentFields());
			script.append(" FROM ");
			script.append(tableDescInfo.getTableDesc().getDBTable());

			String condition = generateGeneralSearchWhereCondition(advancedSearchVO, userCredtinals);

			String search = fillSearchFields(hsParam, searchFields, userCredtinals, tableDescInfo);

			if (search != null && search != "") {
				condition += " AND ";
				condition += search;
			}

			script.append(" WHERE ");
			script.append(condition);
			String scriptOrder = "";
			String orderBy = tableDescInfo.getOrderBy(); // e.g., "CREATION_DATE DESC"
			String columnName = "";
			String sortDirection = "ASC"; // default

			if (orderBy != null && !orderBy.trim().isEmpty()) {
			    String[] parts = orderBy.trim().split("\\s+");
			    columnName = parts[0];
			    
			    if (parts.length > 1) {
			        String dir = parts[1].toUpperCase();
			        if ("DESC".equals(dir) || "ASC".equals(dir)) {
			            sortDirection = dir;
			        }
			    }
			}
			if ("CREATION_DATE".equalsIgnoreCase(columnName) || "CREATION_DATE_HIJRI".equalsIgnoreCase(columnName)) {
				scriptOrder = "  ORDER BY  "+"TRY_CAST(CONVERT(DATE, CREATION_DATE, 103) AS DATETIME) "+sortDirection+"";
			}else
			 scriptOrder = "  ORDER BY  " + tableDescInfo.getOrderBy();

			String order = fillOrderType(hsParam);

			if (order != null && order != "") {
				//scriptOrder += " , " + order;
				scriptOrder = " ORDER BY " + order;
			}


			String strCommand = script.toString();

			dbData.checkQuery(strCommand);

			useRs = prepareAndExecuteQuery(strCommand + scriptOrder, dbData, tableDescInfo.getTableName());

			// Record count
			if (distinct) {
				try {
					int iNbRows;
					useRs.last();
					iNbRows = useRs.getRow();
					hsParam.put(TAG_RECCOUNT, new Integer(iNbRows));
					useRs.beforeFirst();
				} catch (Exception e) {
					clsStaticData.tra.error(e.getMessage(), e);
				}
			} else {

				Integer intNbrOfParams = (Integer) hsParam.get("NbrOfParams");
				Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);

				if ((currentPage == 1 & doBasicPaging) || hsParam.getString("Where") != null) {

					intRecCount = getRecCount(dbData, strPhTable, condition);

					result.put("iTotalRecords", intRecCount);
					result.put("iTotalDisplayRecords", intRecCount);
					result.put("totalDataTableRecords", intRecCount);

					hsParam.put(TAG_RECCOUNT, new Integer(intRecCount));

				} else {
					result.put("iTotalRecords", hsParam.get("totalDataTableRecords"));
					result.put("iTotalDisplayRecords", hsParam.get("totalDataTableRecords"));
					result.put("totalDataTableRecords", hsParam.get("totalDataTableRecords"));

				}
			}

			if (useRs == null) {
				return null;
			}

			// if paging actived and next or previous action, go to the absolute
			// position
			if (doBasicPaging && !strAction.equals("")) {

				if (intAbs > 0) {
					useRs.absolute(intAbs);

				}
				if (useRs.isLast()) {
					useRs.beforeFirst();
				}
			}

			result.put("aaData", prepJson(params, hsParam, useRs, tdesc));

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(useRs);
			DBUtil.close(dbData);
		}

		return result;
	}
	
	@Override
	public String generateGeneralSearchWhereCondition(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {
		String where = "";

		if ((advancedSearchVO.getReferenceNumber() != null && !advancedSearchVO.getReferenceNumber().isEmpty())&& advancedSearchVO.getYear() != null) {
			String searchedRefNb = advancedSearchVO.getReferenceNumber().trim();

			where += " REFERENCE_NUMBER like '%" + searchedRefNb + "%'";
		}else{
			where += " 1 = 1 ";
		}
		
//		if (advancedSearchVO.getYear() != null && advancedSearchVO.getYear() > 0) {
//
//			if (where != "") {
//				where += " and YEAR = " + advancedSearchVO.getYear();
//			} else {
//				where = " YEAR = " + advancedSearchVO.getYear();
//			}
//		}

		if (advancedSearchVO.getLabel() != null && !advancedSearchVO.getLabel().isEmpty()) {

			if (where != "") {
				where += " and LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
			} else {
				where = "  LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
			}
		}

		if (advancedSearchVO.getExternalReference() != null && !advancedSearchVO.getExternalReference().isEmpty()) {

			if (where != "") {
				where += " and  EXTERNAL_REFERENCE = '" + advancedSearchVO.getExternalReference().trim() + "'";
			} else {
				where = " EXTERNAL_REFERENCE = '" + advancedSearchVO.getExternalReference().trim() + "'";
			}
		}
		
		if (advancedSearchVO.getType() != null && !advancedSearchVO.getType().isEmpty()) {
			
			if (where != "") {
				where += " and  TYPE = '" + advancedSearchVO.getType().trim() + "'";
			} else {
				where = " TYPE = '" + advancedSearchVO.getType().trim() + "'";
			}
		}
		
		if (advancedSearchVO.getPersonNationalId() != null && !advancedSearchVO.getPersonNationalId().isEmpty()) {

			String mainCondition = "dkey in (select p.folder_id from cts_persons p join cts_citizens c on P.CITIZEN_ID = C.DKEY where C.CITIZEN_NATIONAL_ID = '" + advancedSearchVO.getPersonNationalId() + "')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		
		where +=" and privacy <= 2 ";/*sss*/
		
		return where;
	}
	
	@Override
	public String generateSearchInDeptsWhereCondition(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		
		String transferCondition = "";
		String documentCondition = "";
		String where = "";

		if ((advancedSearchVO.getReferenceNumber() != null && !advancedSearchVO.getReferenceNumber().isEmpty())&& advancedSearchVO.getYear() != null) {
			String searchedRefNb = advancedSearchVO.getYear() + "/" + advancedSearchVO.getReferenceNumber().trim();

			where += " ( REFERENCE_NUMBER like '%" + searchedRefNb + "%' OR (REFERENCE_NUMBER = '"
					+ advancedSearchVO.getReferenceNumber().trim() + "' and YEAR = " + advancedSearchVO.getYear() + "))";
		}else{
			where += " 1 = 1 ";
		}

		if (advancedSearchVO.getYear() != null && advancedSearchVO.getYear() > 0) {

			if (where != "") {
				where += " and YEAR = " + advancedSearchVO.getYear();
			} else {
				where = " YEAR = " + advancedSearchVO.getYear();
			}
		}

		if (advancedSearchVO.getLabel() != null && !advancedSearchVO.getLabel().isEmpty()) {

			if (where != "") {
				where += " and LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
			} else {
				where = "  LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
			}
		}

		if (advancedSearchVO.getExternalReference() != null && !advancedSearchVO.getExternalReference().isEmpty()) {

			if (where != "") {
				where += " and  EXTERNAL_REFERENCE = '" + advancedSearchVO.getExternalReference().trim() + "'";
			} else {
				where = " EXTERNAL_REFERENCE = '" + advancedSearchVO.getExternalReference().trim() + "'";
			}
		}

		if (advancedSearchVO.getType() != null) {

			if (where != "") {
				where += " and TYPE ='" + advancedSearchVO.getType() + "'";
			} else {
				where = " TYPE ='" + advancedSearchVO.getType() + "'";
			}
		}

		if (advancedSearchVO.getFromDate() != null) {

			if (where != "") {
				where += " and TRUNC(TO_DATE(CREATION_DATE,'DD/MM/YYYY')) >= trunc(TO_DATE('" + advancedSearchVO.getFromDate()
						+ "','DD/MM/YYYY'))";
			} else {
				where = " TRUNC(TO_DATE(CREATION_DATE,'DD/MM/YYYY')) >= trunc(TO_DATE('" + advancedSearchVO.getFromDate()
						+ "','DD/MM/YYYY'))";
			}
		}

		if (advancedSearchVO.getToDate() != null) {

			if (where != "") {
				where += " and TRUNC(TO_DATE(CREATION_DATE,'DD/MM/YYYY')) <= trunc(TO_DATE('" + advancedSearchVO.getToDate()
						+ "','DD/MM/YYYY'))";
			} else {
				where = " TRUNC(TO_DATE(CREATION_DATE,'DD/MM/YYYY')) <= trunc(TO_DATE('" + advancedSearchVO.getToDate()
						+ "','DD/MM/YYYY'))";
			}
		}

		if (advancedSearchVO.getFromInternal() != null && advancedSearchVO.getFromInternal() > 0) {

			String mainCondition = "dkey in (select folder_id from cts_transfer where  transfer_from_dept IN (select role_name from cts_role_org connect by prior"
					       + " role_name = parent_role START WITH role_name = (SELECT R.NAME FROM "+DportalSchema+".CSROLE R WHERE R.DKEY = '"+advancedSearchVO.getFromInternal()+"')) )";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getToInternal() != null && advancedSearchVO.getToInternal() > 0) {

			String mainCondition = "dkey in (select folder_id from cts_transfer where  transfer_to_dept IN (select role_name from cts_role_org connect by prior"
					+ " role_name = parent_role START WITH role_name = (SELECT R.NAME FROM "+DportalSchema+".CSROLE R WHERE R.DKEY = '"+advancedSearchVO.getToInternal()+"')) )";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getTransferType() != null) {

			String mainCondition = "dkey in (select folder_id from cts_transfer where transfer_type = '"+advancedSearchVO.getTransferType()+"' )";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		
		if (advancedSearchVO.getSource() != null && advancedSearchVO.getSource() > 0) {

//			String mainCondition = " SOURCE IN (select dkey from cts_ext_organization where parent_org = '"
//					+ advancedSearchVO.getSource() + "')";

			String mainCondition = " SOURCE = " + advancedSearchVO.getSource();

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getTarget() != null && advancedSearchVO.getTarget() > 0) {

/*			String mainCondition = " TARGET IN (select dkey from cts_ext_organization where parent_org = '"
					+ advancedSearchVO.getTarget() + "')";
*/
			String mainCondition = " TARGET = " + advancedSearchVO.getTarget() ;

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}

		if (advancedSearchVO.getNationality() != null && !advancedSearchVO.getNationality().isEmpty()) {
			String mainCondition = "dkey in (select p.folder_id from cts_persons p join cts_citizens c on P.CITIZEN_ID = C.DKEY where C.CITIZEN_NATIONALITY = '" + advancedSearchVO.getNationality() + "')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getNationalId() != null && !advancedSearchVO.getNationalId().isEmpty()) {

			if (where != "") {
				where += " and NATIONAL_ID = " + advancedSearchVO.getNationalId();
			} else {
				where = " NATIONAL_ID = " + advancedSearchVO.getNationalId();
			}
		}
		
		if (advancedSearchVO.getPersonNationalId() != null && !advancedSearchVO.getPersonNationalId().isEmpty()) {

			String mainCondition = "dkey in (select p.folder_id from cts_persons p join cts_citizens c on P.CITIZEN_ID = C.DKEY where C.CITIZEN_NATIONAL_ID = '" + advancedSearchVO.getPersonNationalId() + "')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getPersonName() != null && !advancedSearchVO.getPersonName().isEmpty()) {

			String mainCondition = "dkey in (select p.folder_id from cts_persons p join cts_citizens c on P.CITIZEN_ID = C.DKEY where C.CITIZEN_NAME like '%" + advancedSearchVO.getPersonName() + "%')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getPersonMobile() != null && !advancedSearchVO.getPersonMobile().isEmpty()) {

			String mainCondition = "dkey in (select p.folder_id from cts_persons p join cts_citizens c on P.CITIZEN_ID = C.DKEY where C.CITIZEN_MOBILE_NUM = '" + advancedSearchVO.getPersonMobile() + "')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getMainSubject() != null && advancedSearchVO.getMainSubject() != 0) {
			String mainCondition = " MAIN_SUBJECT = '" + advancedSearchVO.getMainSubject() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getSecrecy() != null && advancedSearchVO.getSecrecy() != 0) {
			String mainCondition = " SECRECY = '" + advancedSearchVO.getSecrecy() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getPriority() != null && advancedSearchVO.getPriority() != 0) {
			String mainCondition = " PRIORITY = '" + advancedSearchVO.getPriority() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getImportance() != null && advancedSearchVO.getImportance() != 0) {
			String mainCondition = " IMPORTANCE = '" + advancedSearchVO.getImportance() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getDecisionReferenceNumber() != null && !advancedSearchVO.getDecisionReferenceNumber().isEmpty()) {
			String mainCondition = " DECISION_REFERENCE_NUMBER = '" + advancedSearchVO.getDecisionReferenceNumber() + "'";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getCaseNumber() != null && !advancedSearchVO.getCaseNumber().isEmpty()) {

			String mainCondition = "dkey in (select folder_id from cts_cases where CASE_NUMBER = '" + advancedSearchVO.getCaseNumber() + "')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getCaseSubject() != null && !advancedSearchVO.getCaseSubject().isEmpty()) {

			String mainCondition = "dkey in (select folder_id from cts_cases where CASE_SUBJECT like '%" + advancedSearchVO.getCaseSubject() + "%')";

			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		if (advancedSearchVO.getCaseDate() != null && !advancedSearchVO.getCaseDate().isEmpty()) {
			String mainCondition = "dkey in (select folder_id from cts_cases where CASE_DATE = '" + advancedSearchVO.getCaseDate() + "' )";
			
			if (where != "") {
				where += " and " + mainCondition;
			} else {
				where = mainCondition;
			}
		}
		
		where +=" and privacy = "+advancedSearchVO.getPrivacy()+" and ";
		
		String depts = getUserSearchDepartments(userCredtinals);
		/*if(advancedSearchVO.getPrivacy() > 1)
		{
			depts = " SELECT R.NAME FROM "+DportalSchema+".CSUSERROLES US INNER JOIN "+DportalSchema+".CSROLE R  ";
			depts += " ON R.DKEY = US.ROLEKEY AND US.USERKEY = " +userCredtinals.getUserId()+" AND US.PRIVACY = " + advancedSearchVO.getPrivacy();
		}*/	
		
		where += " dkey in (select folder_id from cts_transfer where ( "
				+ "	(transfer_from_dept in ("+depts+") and exists (select 1 from "+DportalSchema+".CSUSERROLES where rolekey = transfer_from_dept_id and userkey = "+userCredtinals.getUserId()+" and struc_receiver = 'true')) "
				+ " OR (transfer_from_dept in ("+depts+") and TRANSFER_FROM_ID = " + userCredtinals.getUserId() + ")"
				+ " OR (transfer_to_dept in ("+depts+") and exists (select 1 from "+DportalSchema+".CSUSERROLES where rolekey = transfer_to_dept_id and userkey = "+userCredtinals.getUserId()+" and struc_receiver = 'true')) "
				+ " OR (transfer_to_dept in ("+depts+") and transfer_to_id = " + userCredtinals.getUserId() + ")"
				+ ") AND HIJRI_YEAR = "+advancedSearchVO.getYear()+" )";

		return where;
	}


	@Override
	public JSONObject getSearchInDeptsResult(clsParams params, HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
			SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {

		JSONObject result = new JSONObject();

		DBUtil dbData = null;
		ResultSet useRs = null;

		int intMaxRows = 100;
		int currentPage = 1;
		boolean doBasicPaging = true;
		int maxRows = 100;
		int intAbs = 0;
		boolean getReCount = false;

		String strAction = hsParam.getString("Action", "");
		boolean distinct = hsParam.getBoolean("Distinct", false);

		TableDesc tdesc = tableDescInfo.getTableDesc();

		String strCompView = tdesc.getTableName();
		String strPhTable = tdesc.getDBTable();

		if (!strAction.equals("")) {
			Integer intPos = new Integer(0);
			if (strAction.equalsIgnoreCase("next")) {
				intPos = hsParam.getInt("LastRec");
			} else if (strAction.equalsIgnoreCase("previous")) {
				intPos = hsParam.getInt("FirstRec");
				if (intMaxRows > intPos.intValue()) {
					intPos = new Integer(0);
				} else {
					intPos = new Integer(intPos.intValue() - intMaxRows);
				}
			} else if (strAction.equalsIgnoreCase("this")) {
				intPos = hsParam.getInt("FirstRec");
			}
			intAbs = intPos.intValue();
			if (strAction.equalsIgnoreCase("next")) {
				intAbs--;
			}
		}

		if (tdesc.getRecordsPaging().equals("no")) {
			doBasicPaging = false;
		}

		if (tdesc != null) {
			maxRows = tdesc.getQueryMaxRows();
		}
		String strMaxRows = hsParam.getString("MaxRows", "");
		if (!strMaxRows.equals("") && !strMaxRows.equalsIgnoreCase("${MaxRows}")) {
			maxRows = new Integer(strMaxRows).intValue();
		}

		if (hsParam.getString("PageToDisplay", null) == null) {

			currentPage = ((int) Math.ceil(intAbs / 100)) + 1;
			doBasicPaging = true;

		} else {

			currentPage = new Integer(hsParam.getString("PageToDisplay", "1"));
		}

		hsParam.put(TAG_INTMAXROWS, new Integer(maxRows));

		try {

			// prepare DB connection object
			dbData = new DBUtil(tableDescInfo.getDbName());
			 hsParam.put(TAG_DBDATA, dbData);

			// create script
			StringBuilder script = new StringBuilder();
			script.append(" SELECT ");
			script.append(tableDescInfo.getTableDesc().getIdentFields());
			script.append(" FROM ");
			script.append(tableDescInfo.getTableDesc().getDBTable());

			String condition = generateSearchInDeptsWhereCondition(advancedSearchVO, userCredtinals);

			String search = fillSearchFields(hsParam, searchFields, userCredtinals, tableDescInfo);

			if (search != null && search != "") {
				condition += " AND ";
				condition += search;
			}

			script.append(" WHERE ");
			script.append(condition);

			String scriptOrder = "  ORDER BY  " + tableDescInfo.getOrderBy();

			String order = fillOrderType(hsParam);

			if (order != null && order != "") {
				scriptOrder += " , " + order;
			}

			String strCommand = script.toString();

			dbData.checkQuery(strCommand);

			useRs = prepareAndExecuteQuery(strCommand + scriptOrder, dbData, tableDescInfo.getTableName());

			// Record count
			if (distinct) {
				try {
					int iNbRows;
					useRs.last();
					iNbRows = useRs.getRow();
					hsParam.put(TAG_RECCOUNT, new Integer(iNbRows));
					useRs.beforeFirst();
				} catch (Exception e) {
					clsStaticData.tra.error(e.getMessage(), e);
				}
			} else {

				Integer intNbrOfParams = (Integer) hsParam.get("NbrOfParams");
				Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);

				if ((currentPage == 1 & doBasicPaging) || hsParam.getString("Where") != null) {

					intRecCount = getRecCount(dbData, strPhTable, condition);

					result.put("iTotalRecords", intRecCount);
					result.put("iTotalDisplayRecords", intRecCount);
					result.put("totalDataTableRecords", intRecCount);

					hsParam.put(TAG_RECCOUNT, new Integer(intRecCount));

				} else {
					result.put("iTotalRecords", hsParam.get("totalDataTableRecords"));
					result.put("iTotalDisplayRecords", hsParam.get("totalDataTableRecords"));
					result.put("totalDataTableRecords", hsParam.get("totalDataTableRecords"));

				}
			}

			if (useRs == null) {
				return null;
			}

			// if paging actived and next or previous action, go to the absolute
			// position
			if (doBasicPaging && !strAction.equals("")) {

				if (intAbs > 0) {
					useRs.absolute(intAbs);

				}
				if (useRs.isLast()) {
					useRs.beforeFirst();
				}
			}

			result.put("aaData", prepJson(params, hsParam, useRs, tdesc));

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(useRs);
			DBUtil.close(dbData);
		}

		return result;
	}

	private String getUserSearchDepartments(UserCredtinals userCredtinals) {
		DBUtil db = null;
		ResultSet rs = null;
		String departments = "''";
		try {
			db = new DBUtil("CTS");
			String query = "select ROLE_NAME from cts_user_search where user_id = " + userCredtinals.getUserId();
			rs = db.execQuery(query);
			ArrayList<String> roles = new ArrayList<String>();
			while (rs.next()) {
				roles.add("'" + rs.getString("ROLE_NAME") + "'");
			}
			if(roles.size() > 0)
				departments = String.join(",", roles);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			if(db != null) {
				DBUtil.close(db);
				DBUtil.closeRS(rs);
			}
		}
		return departments;
	}
	

	@Override
	public JSONObject getGeneralSearchResultForLinks(clsParams params, HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
			SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {

		JSONObject result = new JSONObject();

		DBUtil dbData = null;
		ResultSet useRs = null;

		int intMaxRows = 100;
		int currentPage = 1;
		boolean doBasicPaging = true;
		int maxRows = 100;
		int intAbs = 0;
		boolean getReCount = false;

		String strAction = hsParam.getString("Action", "");
		boolean distinct = hsParam.getBoolean("Distinct", false);

		TableDesc tdesc = tableDescInfo.getTableDesc();

		String strCompView = tdesc.getTableName();
		String strPhTable = tdesc.getDBTable();

		if (!strAction.equals("")) {
			Integer intPos = new Integer(0);
			if (strAction.equalsIgnoreCase("next")) {
				intPos = hsParam.getInt("LastRec");
			} else if (strAction.equalsIgnoreCase("previous")) {
				intPos = hsParam.getInt("FirstRec");
				if (intMaxRows > intPos.intValue()) {
					intPos = new Integer(0);
				} else {
					intPos = new Integer(intPos.intValue() - intMaxRows);
				}
			} else if (strAction.equalsIgnoreCase("this")) {
				intPos = hsParam.getInt("FirstRec");
			}
			intAbs = intPos.intValue();
			if (strAction.equalsIgnoreCase("next")) {
				intAbs--;
			}
		}

		if (tdesc.getRecordsPaging().equals("no")) {
			doBasicPaging = false;
		}

		if (tdesc != null) {
			maxRows = tdesc.getQueryMaxRows();
		}
		String strMaxRows = hsParam.getString("MaxRows", "");
		if (!strMaxRows.equals("") && !strMaxRows.equalsIgnoreCase("${MaxRows}")) {
			maxRows = new Integer(strMaxRows).intValue();
		}

		if (hsParam.getString("PageToDisplay", null) == null) {

			currentPage = ((int) Math.ceil(intAbs / 100)) + 1;
			doBasicPaging = true;

		} else {

			currentPage = new Integer(hsParam.getString("PageToDisplay", "1"));
		}

		hsParam.put(TAG_INTMAXROWS, new Integer(maxRows));

		try {

			// prepare DB connection object
			dbData = new DBUtil(tableDescInfo.getDbName());
			 hsParam.put(TAG_DBDATA, dbData);

			// create script
			StringBuilder script = new StringBuilder();
			script.append(" SELECT ");
			script.append(tableDescInfo.getTableDesc().getIdentFields());
			script.append(" FROM ");
			script.append(tableDescInfo.getTableDesc().getDBTable());

			String condition = generateGeneralSearchWhereConditionForLinks(advancedSearchVO, userCredtinals);

			String search = fillSearchFields(hsParam, searchFields, userCredtinals, tableDescInfo);

			if (search != null && search != "") {
				condition += " AND ";
				condition += search;
			}

			script.append(" WHERE ");
			script.append(condition);

			String scriptOrder = "  ORDER BY  " + tableDescInfo.getOrderBy();

			String order = fillOrderType(hsParam);

			if (order != null && order != "") {
				scriptOrder += " , " + order;
			}

			String strCommand = script.toString();

			dbData.checkQuery(strCommand);

			useRs = prepareAndExecuteQuery(strCommand + scriptOrder, dbData, tableDescInfo.getTableName());

			// Record count
			if (distinct) {
				try {
					int iNbRows;
					useRs.last();
					iNbRows = useRs.getRow();
					hsParam.put(TAG_RECCOUNT, new Integer(iNbRows));
					useRs.beforeFirst();
				} catch (Exception e) {
					clsStaticData.tra.error(e.getMessage(), e);
				}
			} else {

				Integer intNbrOfParams = (Integer) hsParam.get("NbrOfParams");
				Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);

				if ((currentPage == 1 & doBasicPaging) || hsParam.getString("Where") != null) {

					intRecCount = getRecCount(dbData, strPhTable, condition);

					result.put("iTotalRecords", intRecCount);
					result.put("iTotalDisplayRecords", intRecCount);
					result.put("totalDataTableRecords", intRecCount);

					hsParam.put(TAG_RECCOUNT, new Integer(intRecCount));

				} else {
					result.put("iTotalRecords", hsParam.get("totalDataTableRecords"));
					result.put("iTotalDisplayRecords", hsParam.get("totalDataTableRecords"));
					result.put("totalDataTableRecords", hsParam.get("totalDataTableRecords"));

				}
			}

			if (useRs == null) {
				return null;
			}

			// if paging actived and next or previous action, go to the absolute
			// position
			if (doBasicPaging && !strAction.equals("")) {

				if (intAbs > 0) {
					useRs.absolute(intAbs);

				}
				if (useRs.isLast()) {
					useRs.beforeFirst();
				}
			}

			result.put("aaData", prepJson(params, hsParam, useRs, tdesc));

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(useRs);
			DBUtil.close(dbData);
		}

		return result;
	}

	@Override
	public String generateGeneralSearchWhereConditionForLinks(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		String where = "";
		String userTasdedAll = (String) CurrentESSession.getAttribute("USER_TASDED_ALL");
		String userTasdedAllPrivate = (String) CurrentESSession.getAttribute("USER_TASDED_ALL_PRIVATE");
		if ((advancedSearchVO.getReferenceNumber() != null && !advancedSearchVO.getReferenceNumber().isEmpty())&& advancedSearchVO.getYear() != null) {
			String searchedRefNb = advancedSearchVO.getReferenceNumber().trim();

			where += " REFERENCE_NUMBER like '%" + searchedRefNb + "%'";
		}else{
			where += " 1 = 1 ";
		}
		
		if (advancedSearchVO.getYear() != null && advancedSearchVO.getYear() > 0) {
			
			if(advancedSearchVO.getYear() > 2000) {
				if (where != "") {
					where += " and GREGORIAN_YEAR = " + advancedSearchVO.getYear();
				} else {
					where = " GREGORIAN_YEAR = " + advancedSearchVO.getYear();
				}
			}else {

			if (where != "") {
				where += " and YEAR = " + advancedSearchVO.getYear();
			} else {
				where = " YEAR = " + advancedSearchVO.getYear();
			}
			}
		}

		if (advancedSearchVO.getLabel() != null && !advancedSearchVO.getLabel().isEmpty()) {

			if (where != "") {
				where += " and LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
			} else {
				where = "  LOWER(LABEL) like LOWER('%" + advancedSearchVO.getLabel().trim() + "%')";
			}
		}

		if (advancedSearchVO.getExternalReference() != null && !advancedSearchVO.getExternalReference().isEmpty()) {

			if (where != "") {
				where += " and  EXTERNAL_REFERENCE = '" + advancedSearchVO.getExternalReference().trim() + "'";
			} else {
				where = " EXTERNAL_REFERENCE = '" + advancedSearchVO.getExternalReference().trim() + "'";
			}
		}
		
		if (advancedSearchVO.getType() != null && !advancedSearchVO.getType().isEmpty()) {
			
			if (where != "") {
				where += " and  TYPE = '" + advancedSearchVO.getType().trim() + "'";
			} else {
				where = " TYPE = '" + advancedSearchVO.getType().trim() + "'";
			}
		}
		
		if (advancedSearchVO.getSource() != null && advancedSearchVO.getSource() != 0) {
			
			if (where != "") {
				where += " and  SOURCE = '" + advancedSearchVO.getSource() + "'";
			} else {
				where = " SOURCE = '" + advancedSearchVO.getSource() + "'";
			}
		}
		
		if (advancedSearchVO.getTarget() != null && advancedSearchVO.getTarget() != 0) {
			
			if (where != "") {
				where += " and  TARGET = '" + advancedSearchVO.getTarget() + "'";
			} else {
				where = " getTarget = '" + advancedSearchVO.getTarget() + "'";
			}
		}
		if("true".equals(userTasdedAllPrivate)) {
			where +=" and privacy <= 4";
		}else {
		where +=" and privacy <= " + advancedSearchVO.getPrivacy();
		}
		String depts = userCredtinals.getDepts();

		
		StringBuffer sb = new StringBuffer();
		if(!"true".equals(userTasdedAllPrivate)&&!"true".equals(userTasdedAll)) {
		sb.append(" and ( dkey in ( select folder_id from cts_Transfer where");
		
		if (advancedSearchVO.getYear() != null && advancedSearchVO.getYear() > 0) {
			if(advancedSearchVO.getYear() > 2000) {
				sb.append(" GREGORIAN_YEAR =" + advancedSearchVO.getYear()+" AND");
			}else {

			sb.append(" HIJRI_YEAR =" + advancedSearchVO.getYear()+" AND");
			}
		}
		sb.append(" ( ");
		
		if("true".equals(CurrentESSession.getAttributeString("cts_user_is_receiver", "")))
		{
			sb.append("(transfer_to_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_TO_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+" and (transfer_to_id is null or transfer_to_id ="+userCredtinals.getUserId()+"))");
		}
		else
		{
			sb.append("(transfer_to_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_TO_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+" and transfer_to_id = "+ userCredtinals.getUserId()+")");
		}
		
		if("true".equals(CurrentESSession.getAttributeString("cts_user_is_sender", "")))
		{
			sb.append(" OR (transfer_from_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_FROM_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+")");
		}
		else
		{
			sb.append("OR (transfer_from_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_FROM_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+" and transfer_from_id = "+ userCredtinals.getUserId()+")");
		}
		
		sb.append(" )  ) )");
		}
		where+=sb.toString();
		
		
		return where;
	}
	

	@Override
	public String generateHomeSearchWhereCondition(AdvancedSearchVO advancedSearchVO, UserCredtinals userCredtinals) {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		
		String transferCondition = "";
		String documentCondition = "";
		String where = "";
        String encoded = advancedSearchVO.getReferenceNumber().trim();
        String encodedLabel= advancedSearchVO.getLabel().trim();

        String decodedLabel = "";
        String decoded = "";
        
        try {
			 decodedLabel = URLDecoder.decode(encodedLabel, StandardCharsets.UTF_8.toString());
			 decoded = URLDecoder.decode(encoded, StandardCharsets.UTF_8.toString());
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        decoded=Utility.convertToEnglishDigits(decoded);

		where += " (REFERENCE_NUMBER like N'%" + decoded + "%' ";
	
		where += " or LABEL like N'%" + decodedLabel + "%' )";
		
		where +=" and ";

		String depts = userCredtinals.getDepts();
		String secretDepts = null;
	/*	if(advancedSearchVO.getPrivacy() > 1)
		{
			secretDepts = advancedSearchVO.getUserDepts();
		}*/
		
		StringBuffer sb = new StringBuffer();
		sb.append("(( dkey in ( select folder_id from cts_Transfer where(");
		
		if("true".equals(CurrentESSession.getAttributeString("cts_user_is_receiver", "")))
		{
			sb.append("(transfer_to_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_TO_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+" and (transfer_to_id is null or transfer_to_id ="+userCredtinals.getUserId()+"))");
		}
		else
		{
			sb.append("(transfer_to_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_TO_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+" and transfer_to_id = "+ userCredtinals.getUserId()+")");
		}
		
		if("true".equals(CurrentESSession.getAttributeString("cts_user_is_sender", "")))
		{
			sb.append(" OR (transfer_from_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_FROM_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+")");
		}
		else
		{
			sb.append("OR (transfer_from_dept_id  ="+CurrentESSession.getAttributeString("ctsDepartmentID", "")+" and TRANSFER_FROM_BRANCH_ID  ="+CurrentESSession.getAttributeString("branch_id", "")+" and transfer_from_id = "+ userCredtinals.getUserId()+")");
		}
		if (advancedSearchVO.getYear() != null && advancedSearchVO.getYear() > 0) {
			if(advancedSearchVO.getYear() > 2000) {			
					sb.append(" ) AND GREGORIAN_YEAR >= "+advancedSearchVO.getYear()+" ) and privacy <= "+CurrentESSession.getAttributeString("ctsUserDepartmentPrivacy", "")+")");
			}else {				
				sb.append(" ) AND YEAR >= "+advancedSearchVO.getYear()+" ) and privacy <= "+CurrentESSession.getAttributeString("ctsUserDepartmentPrivacy", "")+")");			
			}
		}
	//	sb.append(" ) AND YEAR >= "+advancedSearchVO.getYear()+" ) and privacy <= "+CurrentESSession.getAttributeString("ctsUserDepartmentPrivacy", "")+")");
	
		where+=sb.toString();
		
		
		
		// Add user search departments
		String searchDepts = userCredtinals.getSearchDepts();
		if(org.apache.commons.lang.StringUtils.isNotEmpty(searchDepts) && !searchDepts.equalsIgnoreCase("' '"))
		{
			where += " OR (dkey in (select folder_id from cts_transfer where (transfer_from_dept in ("+searchDepts+") or transfer_to_dept in ("+searchDepts+")) AND HIJRI_YEAR >= "+advancedSearchVO.getYear()+") and privacy = 1)";
		}
		
		where += ")";

		return where;
	}

	@Override
	public JSONObject getHomeSearchResult(clsParams params, HashtableParams hsParam, AdvancedSearchVO advancedSearchVO,
			SearchFields searchFields, UserCredtinals userCredtinals, TableDescInfo tableDescInfo) {

		JSONObject result = new JSONObject();

		DBUtil dbData = null;
		ResultSet useRs = null;

		int intMaxRows = 100;
		int currentPage = 1;
		boolean doBasicPaging = true;
		int maxRows = 100;
		int intAbs = 0;
		boolean getReCount = false;

		String strAction = hsParam.getString("Action", "");
		boolean distinct = hsParam.getBoolean("Distinct", false);

		TableDesc tdesc = tableDescInfo.getTableDesc();

		String strCompView = tdesc.getTableName();
		String strPhTable = tdesc.getDBTable();

		if (!strAction.equals("")) {
			Integer intPos = new Integer(0);
			if (strAction.equalsIgnoreCase("next")) {
				intPos = hsParam.getInt("LastRec");
			} else if (strAction.equalsIgnoreCase("previous")) {
				intPos = hsParam.getInt("FirstRec");
				if (intMaxRows > intPos.intValue()) {
					intPos = new Integer(0);
				} else {
					intPos = new Integer(intPos.intValue() - intMaxRows);
				}
			} else if (strAction.equalsIgnoreCase("this")) {
				intPos = hsParam.getInt("FirstRec");
			}
			intAbs = intPos.intValue();
			if (strAction.equalsIgnoreCase("next")) {
				intAbs--;
			}
		}

		if (tdesc.getRecordsPaging().equals("no")) {
			doBasicPaging = false;
		}

		if (tdesc != null) {
			maxRows = tdesc.getQueryMaxRows();
		}
		String strMaxRows = hsParam.getString("MaxRows", "");
		if (!strMaxRows.equals("") && !strMaxRows.equalsIgnoreCase("${MaxRows}")) {
			maxRows = new Integer(strMaxRows).intValue();
		}

		if (hsParam.getString("PageToDisplay", null) == null) {

			currentPage = ((int) Math.ceil(intAbs / 100)) + 1;
			doBasicPaging = true;

		} else {

			currentPage = new Integer(hsParam.getString("PageToDisplay", "1"));
		}

		hsParam.put(TAG_INTMAXROWS, new Integer(maxRows));

		try {

			// prepare DB connection object
			dbData = new DBUtil(tableDescInfo.getDbName());
			 hsParam.put(TAG_DBDATA, dbData);

			// create script
			StringBuilder script = new StringBuilder();
			script.append(" SELECT ");
			script.append(tableDescInfo.getTableDesc().getIdentFields());
			script.append(" FROM ");
			script.append(tableDescInfo.getTableDesc().getDBTable());

			String condition = generateHomeSearchWhereCondition(advancedSearchVO, userCredtinals);

			String search = fillSearchFields(hsParam, searchFields, userCredtinals, tableDescInfo);

			if (search != null && search != "") {
				condition += " AND ";
				condition += search;
			}

			script.append(" WHERE ");
			script.append(condition);

			String scriptOrder = "  ORDER BY  " + tableDescInfo.getOrderBy();

			String order = fillOrderType(hsParam);

			if (order != null && order != "") {
				scriptOrder += " , " + order;
			}

			String strCommand = script.toString();

			dbData.checkQuery(strCommand);

			useRs = prepareAndExecuteQuery(strCommand + scriptOrder, dbData, tableDescInfo.getTableName());

			// Record count
			if (distinct) {
				try {
					int iNbRows;
					useRs.last();
					iNbRows = useRs.getRow();
					hsParam.put(TAG_RECCOUNT, new Integer(iNbRows));
					useRs.beforeFirst();
				} catch (Exception e) {
					clsStaticData.tra.error(e.getMessage(), e);
				}
			} else {

				Integer intNbrOfParams = (Integer) hsParam.get("NbrOfParams");
				Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);

				if ((currentPage == 1 & doBasicPaging) || hsParam.getString("Where") != null) {

					intRecCount = getRecCount(dbData, strPhTable, condition);

					result.put("iTotalRecords", intRecCount);
					result.put("iTotalDisplayRecords", intRecCount);
					result.put("totalDataTableRecords", intRecCount);

					hsParam.put(TAG_RECCOUNT, new Integer(intRecCount));

				} else {
					result.put("iTotalRecords", hsParam.get("totalDataTableRecords"));
					result.put("iTotalDisplayRecords", hsParam.get("totalDataTableRecords"));
					result.put("totalDataTableRecords", hsParam.get("totalDataTableRecords"));

				}
			}

			if (useRs == null) {
				return null;
			}

			// if paging actived and next or previous action, go to the absolute
			// position
			if (doBasicPaging && !strAction.equals("")) {

				if (intAbs > 0) {
					useRs.absolute(intAbs);

				}
				if (useRs.isLast()) {
					useRs.beforeFirst();
				}
			}

			result.put("aaData", prepJson(params, hsParam, useRs, tdesc));

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(useRs);
			DBUtil.close(dbData);
		}

		return result;
	}

}
