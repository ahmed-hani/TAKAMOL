package ects.cls.dao.impl;

import org.json.JSONException;
import org.json.JSONObject;

import ects.cls.solr.SolrFacet;

public class AdvancedSearchDao {

	private boolean isSolrReady;

	private String sqlQuery;
	private String solrQuery;

	private String searchAll;
	private Long branch_id;
	private Long userId;
	private String depts;
	private String searchAllPrivate;

	private JSONObject searchCriteria;

	public AdvancedSearchDao(JSONObject searchCriteria) {
		
		this.searchCriteria = searchCriteria;

		try {
			isSolrReady = SolrFacet.isSolrReady.get();
		} catch (Exception e) {

			isSolrReady = false;
			e.printStackTrace();
		}
	}

	
	
	private String generateSqlWhereCondition() throws JSONException {

		String transferCondition = "";
		String documentCondition = "";

		if (searchCriteria.has("REFERENCE_NUMBER") && searchCriteria.get("REFERENCE_NUMBER") != null
				&& searchCriteria.has("YEAR") && searchCriteria.get("YEAR") != null) {
			String searchedRefNb = searchCriteria.get("YEAR") + "/" + searchCriteria.get("REFERENCE_NUMBER");

			documentCondition += " ( REFERENCE_NUMBER like '%" + searchedRefNb + "%' OR (REFERENCE_NUMBER = '"
					+ searchCriteria.get("REFERENCE_NUMBER") + "' and YEAR = " + searchCriteria.get("YEAR") + ")  )";
		}

		if (searchCriteria.has("YEAR") && searchCriteria.get("YEAR") != null) {

			if (documentCondition != "") {
				documentCondition += " and YEAR = " + searchCriteria.get("YEAR");
			} else {
				documentCondition = " YEAR = " + searchCriteria.get("YEAR");
			}
		}

		if (searchCriteria.has("LABEL") && searchCriteria.get("LABEL") != null) {

			if (documentCondition != "") {
				documentCondition += " and LOWER(REMARK) like LOWER('" + searchCriteria.get("LABEL") + "')";
			} else {
				documentCondition = "  LOWER(REMARK) like LOWER('" + searchCriteria.get("LABEL") + "')";
			}
		}

		if (searchCriteria.has("EXTERNAL_REFERENCE") && searchCriteria.get("EXTERNAL_REFERENCE") != null) {

			if (documentCondition != "") {
				documentCondition += " and  EXTERNAL_REFERENCE = '" + searchCriteria.get("EXTERNAL_REFERENCE") + "'";
			} else {
				documentCondition = " EXTERNAL_REFERENCE = '" + searchCriteria.get("EXTERNAL_REFERENCE") + "'";
			}
		}

		if (searchCriteria.has("TYPE") && searchCriteria.get("TYPE") != null) {

			if (documentCondition != "") {
				documentCondition += " and TYPE ='" + searchCriteria.get("TYPE") + "'";
			} else {
				documentCondition = " TYPE ='" + searchCriteria.get("TYPE") + "'";
			}
		}

		if (searchCriteria.has("TRANSFER_TYPE") && searchCriteria.get("TRANSFER_TYPE") != null) {

			if (documentCondition != "") {
				documentCondition += " and TRANSFER_TYPE ='" + searchCriteria.get("TRANSFER_TYPE") + "'";
			} else {
				documentCondition = " TRANSFER_TYPE ='" + searchCriteria.get("TRANSFER_TYPE") + "'";
			}
		}

		if (searchCriteria.has("ACCEPTED")) {

			if (documentCondition != "") {
				if (searchCriteria.get("ACCEPTED") != null)
					documentCondition += " and ACCEPTED ='" + searchCriteria.get("ACCEPTED") + "'";
				else
					documentCondition += " and ACCEPTED IS NULL ";
			} else {
				if (searchCriteria.get("ACCEPTED") != null)
					documentCondition += "  ACCEPTED ='" + searchCriteria.get("ACCEPTED") + "'";
				else
					documentCondition += "  ACCEPTED IS NULL ";
			}
		}

		if (searchCriteria.has("FROMDATE") && searchCriteria.get("FROMDATE") != null) {

			if (transferCondition != "") {
				transferCondition += " and trunc(TRANSFER_DATE) >= trunc(TO_DATE('" + searchCriteria.get("FROMDATE")
						+ "','DD/MM/YYYY'))";
			} else {
				transferCondition = " trunc(TRANSFER_DATE) >= trunc(TO_DATE('" + searchCriteria.get("FROMDATE")
						+ "','DD/MM/YYYY'))";
			}
		}

		if (searchCriteria.has("TODATE") && searchCriteria.get("TODATE") != null) {

			if (transferCondition != "") {
				transferCondition += " and trunc(TRANSFER_DATE) >= trunc(TO_DATE('" + searchCriteria.get("TODATE")
						+ "','DD/MM/YYYY'))";
			} else {
				transferCondition = " trunc(TRANSFER_DATE) >= trunc(TO_DATE('" + searchCriteria.get("TODATE")
						+ "','DD/MM/YYYY'))";
			}
		}

		if (searchCriteria.has("FROMINTERNAL") && searchCriteria.get("FROMINTERNAL") != null) {

			String mainCondition = " transfer_from_dept IN (select role_name from cts_role_org"
					+ " connect by prior role_name = parent_role start with role_name ='"
					+ searchCriteria.get("FROMINTERNAL") + "') ";

			if (transferCondition != "") {
				transferCondition += " and " + mainCondition;
			} else {
				transferCondition = mainCondition;
			}
		}

		if (searchCriteria.has("TOINTERNAL") && searchCriteria.get("TOINTERNAL") != null) {

			String mainCondition = " transfer_to_dept IN (select role_name from cts_role_org"
					+ " connect by prior role_name = parent_role start with role_name ='"
					+ searchCriteria.get("TOINTERNAL") + "') ";
			if (transferCondition != "") {
				transferCondition += " and " + mainCondition;
			} else {
				transferCondition = mainCondition;
			}
		}

		if (searchCriteria.has("SOURCE") && searchCriteria.get("SOURCE") != null) {

			String mainCondition = " SOURCE IN (select dkey from cts_ext_organization where parent_org = '"
					+ searchCriteria.get("SOURCE") + "')";

			if (documentCondition != "") {
				documentCondition += " and " + mainCondition;
			} else {
				documentCondition = mainCondition;
			}
		}

		if (searchCriteria.has("TARGET") && searchCriteria.get("TARGET") != null) {

			String mainCondition = " TARGET IN (select dkey from cts_ext_organization where parent_org = '"
					+ searchCriteria.get("TARGET") + "')";

			if (documentCondition != "") {
				documentCondition += " and " + mainCondition;
			} else {
				documentCondition = mainCondition;
			}
		}

		if (searchCriteria.has("PRIVACY") && searchCriteria.get("PRIVACY") != null) {

			if (documentCondition != "") {
				documentCondition += " and  privacy =" + searchCriteria.get("PRIVACY");
			} else {
				documentCondition = " privacy =" + searchCriteria.get("PRIVACY");
			}

			documentCondition += " and ( ";
		}

		if (searchAllPrivate == "1" || searchAllPrivate == "true") {
			if (searchCriteria.get("PRIVACY") != null) {
				if (searchCriteria.get("ACCESSALL") == "true") {
					documentCondition += " 1=1 ";
				} else {
					documentCondition += " (dkey in (select folder_id from cts_transfer where (transfer_from_branch_id = "
							+ branch_id + " or transfer_to_branch_id = " + branch_id + ") AND HIJRI_YEAR >="
							+ searchCriteria.get("YEAR") + "))";
				}
			}
		} else {
			documentCondition += "(";
			if (searchAll == "1" || searchAll == "true") {
				if (searchCriteria.get("ACCESSALL") != null) {
					if (searchCriteria.get("ACCESSALL") == "true") {
						documentCondition += " privacy = 1 ";
					} else {
						documentCondition += " (privacy = 1  and dkey in  (select folder_id from cts_transfer where (transfer_from_branch_id = "
								+ branch_id + " or transfer_to_branch_id = " + branch_id + ") AND HIJRI_YEAR >="
								+ searchCriteria.get("YEAR") + " ))";
					}
				} else {
					documentCondition += " (privacy = 1  and dkey in  (select folder_id from cts_transfer where (transfer_from_branch_id = "
							+ branch_id + " or transfer_to_branch_id = " + branch_id + ") AND HIJRI_YEAR >="
							+ searchCriteria.get("YEAR") + " ))";
				}
				documentCondition += " OR ";
			}

			documentCondition += " dkey in (select folder_id from cts_transfer where ( (transfer_from_dept in (" + depts
					+ ") AND TRANSFER_FROM_BRANCH_ID = " + branch_id + ") or ( transfer_to_dept in (" + depts
					+ ")  AND TRANSFER_TO_BRANCH_ID = " + branch_id + " )) AND HIJRI_YEAR >= "
					+ searchCriteria.get("YEAR") + " )";

			documentCondition += ")";
		}

		documentCondition += ")";

		String where = documentCondition;
		if (transferCondition != "") {
			where += " and dkey in (select folder_id from cts_transfer where " + transferCondition + ")";
		}

		return where;
	}
	
	private String generateSolrWhereCondition() throws JSONException {
		
		return "";
	}
}
