/*
 *
 */
package es.cls.core.sysobjects;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.StringUtil;
import es.cls.sis.FTFactory;
import es.cls.sis.FTPhysIndex;
import es.cls.sis.SisService;

/**
 * </br>
 * $Revision: 1.35.2.3 $ </br>
 * $Date: 2016/04/14 11:58:03 $
 */
public class Filter extends ObjectStore {
	public static final String STR_FILTER_TYPE_SQL = "SQL";

	public static final String STR_FILTER_TYPE_FT = "FT";

	/**
	 * Constructor
	 */
	public Filter() {
		super();
		strObjName = "Filter";
		strCodeField = "FILTERNAME";
		strTableName = "CSFILTER";
		strSql = "Select * From CSFILTER";
		sFList = new String[] { "DKEY", "FILTERNAME", "FILTERTYPE", "ROLENAME", "USERCODE", "DBNAME", "TABLENAME",
				"FILTERTEXT", "INDEXNAME" };
		sDFList = new String[] { "DKEY", "FILTERNAME", "FILTERTYPE", "ROLENAME", "USERCODE", "DBNAME", "TABLENAME",
				"FILTERTEXT", "INDEXNAME" };

		bCheckAccess = false;
		strURIPrefix = "esdb://" + clsStaticData.dPortalDBName + "/CSFILTER/";

		try {
			load();
		} catch (Exception e) {
			clsStaticData.tra.error("Error", e);
		}
	}

	/**
	 * Add filter to the filter objectstore
	 * 
	 * @param sDBName
	 *            Database Name
	 * @param sTableName
	 *            TableName
	 * @param sUserCode
	 *            User Code
	 * @param sRoleName
	 *            Role Name
	 * @param sFilterName
	 *            Filter
	 * @param sFilterText
	 *            Filter Text
	 * @param sFilterType
	 *            SQL/FT
	 */
	public void putFilter(String sDBName, String sTableName, String sUserCode, String sRoleName, String sFilterName,
			String sFilterText, String sFilterType) {
		Hashtable<String, Object> ht;
		ht = new Hashtable<String, Object>();
		ht.put("USERCODE", sUserCode);
		ht.put("TABLENAME", sTableName);
		ht.put("ROLENAME", sRoleName);
		ht.put("FILTERTYPE", sFilterType);
		ht.put("FILTERTEXT", sFilterText);
		ht.put("DBNAME", sDBName);
		ht.put("FILTERNAME", sFilterName);
		lstRecs.add(ht);
		htRecs.put(sFilterName, ht);

	}

	/**
	 * Add the prepared filter for a user/role to the given SQL query
	 * 
	 * @param query
	 *            The initial SQL query
	 * @param dbName
	 *            The database logical name
	 * @param tableName
	 *            The table name
	 * @return The modified SQL query
	 * @throws Exception
	 */
	public String addSqlFilter(String userCode, String query, String dbName, String tableName) throws Exception {
		String strFilter = getSQLFilter(userCode, dbName, tableName);
		StringBuffer buf = new StringBuffer(query);
		if (!strFilter.trim().equals("")) {
			query = query.toLowerCase();
			int intWhere = query.indexOf("where");
			int intOrdGrp = query.indexOf("order by");
			if (intOrdGrp == -1) {
				intOrdGrp = query.indexOf("group by");
			}
			if (intWhere == -1) {
				strFilter = "Where " + strFilter;
			} else {
				strFilter = "And " + strFilter;
			}
			if (intOrdGrp == -1) {
				buf.append(" " + strFilter + " ");
			} else {
				buf.insert(intOrdGrp, " " + strFilter + " ");
			}
		}
		return buf.toString();
	}

	/**
	 * Add the prepared filter for a user/role to the given Full Text query
	 * 
	 * @param query
	 *            The full text query
	 * @param dbName
	 *            The database name (may be an empty string)
	 * @param tableName
	 *            The table name (may be an empty string)
	 * @return The modified full text query
	 * @throws Exception
	 */
	public String addFTFilter(String userCode, String query, String dbName, String tableName) throws Exception {
		String strQuery = query;
		String strFilter = getFTFilter(userCode, dbName, tableName);
		if (!strFilter.equals("")) {
			if (strQuery.equals("")) {
				strQuery = strFilter;
			} else {
				strQuery = parenthesize(strQuery) + " AND (" + strFilter + ")";
			}
		}
		return strQuery;
	}
    public String addFTFilter(String userCode, String query, String indexName) {
        return addFTFilterIdxNameTBname(userCode, query, indexName, null, null);
    }

	public String addFTFilterIdxNameTBname(String userCode, String query, String indexName, String sDBName, String sTBName) {
		String strQry = query;
		String strFilter = getFTFilter(userCode, indexName, sDBName, sTBName);
		if (!strFilter.equals("")) {
			if (strQry.equals("")) {
				strQry = strFilter;
			} else {
				strQry = "(" + strQry + ") AND (" + strFilter + ")";
			}
		}
		return strQry;
	}

	/**
	 * Get the filter string according to the given function arguments
	 * 
	 * @param filterType
	 *            The filter type (SQL or FT)
	 * @param dbName
	 *            The database name (may be an empty string)
	 * @param tableName
	 *            The table name (may be an empty string)
	 * @return The filter string
	 * @throws Exception
	 */
	public String getFilter(String userCode, String filterType, String dbName, String tableName) throws Exception {
		String strFilter = "";
		if (filterType.equals(Filter.STR_FILTER_TYPE_FT)) {
		//	strFilter = getFTFilter(userCode, dbName, tableName);
			strFilter = getFTFilterStringOnly(userCode, dbName, tableName);
		} else if (filterType.equals(Filter.STR_FILTER_TYPE_SQL)) {
			strFilter = getSQLFilter(userCode, dbName, tableName);
		} else {
			clsStaticData.tra.error("No such filter type defined: '" + filterType + "'");
		}
		return strFilter;
	}

	/**
	 * @param dbName
	 * @param tableName
	 * @return the SQL filter as a String
	 * @throws Exception
	 *             <p>
	 *             Driven by the values of dbName and tableName which can't be
	 *             null or empty, the appropriate SQL filter is returned
	 *             depending on the equality of dbName/tableName of the query
	 *             and of the CSFILTER (SQL) declared filter(s).
	 *             </p>
	 *             <p>
	 *             This means that <b>NO</b> general filters (where
	 *             CSFILTER.DBNAME and CSFILTER.TABLENAME would be unspecified)
	 *             will be taken into account. (One could think of a general SQL
	 *             filter of the form
	 *             <i>CommonToAllTablesColumn=aSpecificValue</i>, forget it
	 *             then)
	 *             </p>
	 *             <p>
	 *             if at least one of the user roles is not subject to a filter
	 *             then no filter is taken into account
	 *             </p>
	 */
	public String getSQLFilter(String strUserCode, String dbName, String tableName) throws Exception {

		StringBuffer sbfFilter = new StringBuffer(128);
		Vector<RoleAPI> userRoles = new Vector<RoleAPI>();
		try {
			userRoles = new UserAPI(strUserCode).getRoles();
		} catch (ESException e1) {
			es.cls.core.clsStaticData.tra.error(e1.getMessage(),e1);
		}
		List<String> userRoleNames = new ArrayList<String>(userRoles.size());
		Iterator<RoleAPI> itr = userRoles.iterator();
		while (itr.hasNext()) {
			RoleAPI rapi = itr.next();
			String rname = rapi.getRole().getRoleName();
			userRoleNames.add(rname);
		}

		List<String> unusedRoles = new ArrayList<String>(userRoleNames);
		// on ne peut (interroger en SQL et donc) adjoindre un/des filtre/s que
		// si
		// DBName et TableName sont connus
		if (!"".equals(dbName) && !"".equals(tableName)) {

			Iterator<Hashtable<String, Object>> it = lstRecs.iterator();
			while (it.hasNext()) {

				Hashtable<String, Object> ht = it.next();
				String sFType = (String) ht.get("FILTERTYPE");
				if (sFType.equalsIgnoreCase(Filter.STR_FILTER_TYPE_SQL)) {

					String filterRoleName = (String) ht.get("ROLENAME");
					String filterUserCode = (String) ht.get("USERCODE");

					// this filter concerns another user
					if (!"".equals(filterUserCode) && !filterUserCode.equals(strUserCode))
						continue;
					// this filter concerns another role than the connected user
					// roles
					if (!"".equals(filterRoleName) && !userRoleNames.contains(filterRoleName))
						continue;

					// if this filter doesn't specify a role then it's for any
					// role then there's no more "unused" roles
					if (filterRoleName == null || filterRoleName.equals("")) {
						unusedRoles.clear();
					} else {
						unusedRoles.remove(filterRoleName);
					}

					String sDBName = (String) ht.get("DBNAME");
					String sTableName = (String) ht.get("TABLENAME");

					if (dbName.equals(sDBName) && tableName.equals(sTableName)) {
						if (sbfFilter.length() > 0) {
							sbfFilter.append(" OR ");
						}
						sbfFilter.append("(");
						sbfFilter.append(ht.get("FILTERTEXT"));
						sbfFilter.append(")");
					}
				}
			}
		}
		String strFilter = sbfFilter.toString();

		if (!strFilter.trim().equals("") && htParams != null) {
			Template tmpl = new Template();
			strFilter = tmpl.getTransContent(htParams, strFilter);
		}

		// if at least one of the user roles is not subject to a filter then no
		// filter is taken into account
		if (unusedRoles.size() > 0
				&& ((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_CORE)))
						.getParamValue("NonFilteredRoleSupercedesFilters", "no").equalsIgnoreCase("yes")) {
			strFilter = "";
		}

		if (strFilter.length() > 0) {
			clsStaticData.tra.debug("Using SQL filter : " + strFilter);
		}

		return strFilter;
	}

	/**
	 * @param dbName
	 * @param tableName
	 * @return The FT filter as a string
	 * @throws Exception
	 *             Table specific filters AND index table specific filters AND
	 *             generic filters will constitute the filter-query returned
	 */
	public String getFTFilter(String userCode, String dbName, String tableName) throws Exception {

		StringBuffer sbfFilter = new StringBuffer(128), sbfFilterG = new StringBuffer(128);

		Vector<RoleAPI> userRoles = new Vector<RoleAPI>();
		try {
			userRoles = new UserAPI(userCode).getRoles();
		} catch (ESException e1) {
			sbfFilterG.append("(foo:bar)");
			clsStaticData.tra.error(e1.getMessage(),e1);
		}
		List<String> userRoleNames = new ArrayList<String>(userRoles.size());
		Iterator<RoleAPI> itr = userRoles.iterator();
		while (itr.hasNext()) {
			RoleAPI rapi = itr.next();
			String rname = rapi.getRole().getRoleName();
			userRoleNames.add(rname);
		}

		List<String> unusedRoles = new ArrayList<String>(userRoleNames);

		Iterator<Hashtable<String, Object>> it = lstRecs.iterator();
		while (it.hasNext()) {

			Hashtable<String, Object> ht = it.next();
			if (ht.get("FILTERTYPE").toString().equalsIgnoreCase(Filter.STR_FILTER_TYPE_FT)) {

				String filterRoleName = (String) ht.get("ROLENAME");
				String filterUserCode = (String) ht.get("USERCODE");

				// this filter concerns another user
				if (!"".equals(filterUserCode) && !filterUserCode.equals(userCode))
					continue;
				// this filter concerns another role than the connected user
				// roles
				if (!"".equals(filterRoleName) && !userRoleNames.contains(filterRoleName))
					continue;

				// if this filter doesn't specify a role then it's for any role
				// then there's no more "unused" roles
				if (filterRoleName == null || filterRoleName.equals("")) {
					unusedRoles.clear();
				} else {
					unusedRoles.remove(filterRoleName);
				}

				String filterDBName = (String) ht.get("DBNAME");
				String filterTableName = (String) ht.get("TABLENAME");
				String filterIndexName = (String) ht.get("INDEXNAME");

				if ("".equals(filterDBName) && "".equals(filterTableName)
						&& (filterIndexName == null || filterIndexName.equals(""))) {
					// generic filter (all tables and all indexes)
					if (sbfFilterG.length() > 0) {
						sbfFilterG.append(" AND ");
					}
					sbfFilterG.append(" (cs_type:(" + FTPhysIndex.DocType.db + " OR "
							+ StringUtil.join(getNonDbTypes(), " OR ") + ")");
					sbfFilterG.append(" AND " + parenthesize((String) ht.get("FILTERTEXT")) + ")");

				} else // a filter specific to a table
					if ((dbName.equals("") && tableName.equals(""))
							|| (dbName.equals(filterDBName) && tableName.equals(filterTableName))) {
					if (sbfFilter.length() > 0) {
						sbfFilter.append(" OR ");
					}
					sbfFilter.append("(" + FTPhysIndex.CS_TYPE + ":" + FTPhysIndex.DocType.db + " AND DBName:"
							+ filterDBName + " AND TableName:");
					TableDesc tdesc = new TableDesc(dbName, tableName);
					if (!tdesc.getTableName().equals(tdesc.getDBTable())) {
						sbfFilter.append(tdesc.getDBTable());
					} else {
						sbfFilter.append(tdesc.getTableName());
					}

					sbfFilter.append(" AND ");
					sbfFilter.append(parenthesize((String) ht.get("FILTERTEXT")));
					sbfFilter.append(")");
				}
			}
		}

		String strFilter = "";
		if (sbfFilter.length() > 0 && sbfFilterG.length() > 0) {
			strFilter = "(" + sbfFilter.toString() + " \n AND " + sbfFilterG.toString() + ")";
		} else if (sbfFilter.length() > 0) {
			strFilter = sbfFilter.toString();
		} else if (sbfFilterG.length() > 0) {
			strFilter = sbfFilterG.toString();
		}

		if (!strFilter.trim().equals("") && htParams != null) {
			Template tmpl = new Template();
			try {
				strFilter = tmpl.getTransContent(htParams, strFilter);
			} catch (Exception e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			}
		}
		// if at least one of the user roles is not subject to a filter then no
		// filter is taken into account
		if (unusedRoles.size() > 0
				&& clsStaticData.getParamString("NonFilteredRoleSupercedesFilters", "no").equalsIgnoreCase("yes")) {
			strFilter = "";
		}

		if (strFilter.length() > 0) {
			clsStaticData.tra.debug("Using FullText filter :\n" + strFilter + "\n");
		}

		return strFilter;
	}

	public String getFTFilterStringOnly(String userCode, String dbName, String tableName) throws Exception {

		StringBuffer sbfFilter = new StringBuffer(128), sbfFilterG = new StringBuffer(128);

		Vector<RoleAPI> userRoles = new Vector<RoleAPI>();
		try {
			userRoles = new UserAPI(userCode).getRoles();
		} catch (ESException e1) {
			sbfFilterG.append("(foo:bar)");
			clsStaticData.tra.error(e1.getMessage(),e1);
		}
		List<String> userRoleNames = new ArrayList<String>(userRoles.size());
		Iterator<RoleAPI> itr = userRoles.iterator();
		while (itr.hasNext()) {
			RoleAPI rapi = itr.next();
			String rname = rapi.getRole().getRoleName();
			userRoleNames.add(rname);
		}

		List<String> unusedRoles = new ArrayList<String>(userRoleNames);

		Iterator<Hashtable<String, Object>> it = lstRecs.iterator();
		while (it.hasNext()) {

			Hashtable<String, Object> ht = it.next();
			if (ht.get("FILTERTYPE").toString().equalsIgnoreCase(Filter.STR_FILTER_TYPE_FT)) {

				String filterRoleName = (String) ht.get("ROLENAME");
				String filterUserCode = (String) ht.get("USERCODE");

				// this filter concerns another user
				if (!"".equals(filterUserCode) && !filterUserCode.equals(userCode))
					continue;
				// this filter concerns another role than the connected user
				// roles
				if (!"".equals(filterRoleName) && !userRoleNames.contains(filterRoleName))
					continue;

				// if this filter doesn't specify a role then it's for any role
				// then there's no more "unused" roles
				if (filterRoleName == null || filterRoleName.equals("")) {
					unusedRoles.clear();
				} else {
					unusedRoles.remove(filterRoleName);
				}

				String filterDBName = (String) ht.get("DBNAME");
				String filterTableName = (String) ht.get("TABLENAME");
				String filterIndexName = (String) ht.get("INDEXNAME");

				if ("".equals(filterDBName) && "".equals(filterTableName)
						&& (filterIndexName == null || filterIndexName.equals(""))) {
					
					sbfFilterG.append((String) ht.get("FILTERTEXT"));

				} else // a filter specific to a table
					if ((dbName.equals("") && tableName.equals(""))
							|| (dbName.equals(filterDBName) && tableName.equals(filterTableName))) {
				
	
				
					sbfFilter.append((String) ht.get("FILTERTEXT"));
				
				}
			}
		}

		String strFilter = "";
		if (sbfFilter.length() > 0 && sbfFilterG.length() > 0) {
			strFilter = "(" + sbfFilter.toString() + " \n AND " + sbfFilterG.toString() + ")";
		} else if (sbfFilter.length() > 0) {
			strFilter = sbfFilter.toString();
		} else if (sbfFilterG.length() > 0) {
			strFilter = sbfFilterG.toString();
		}

		if (!strFilter.trim().equals("") && htParams != null) {
			Template tmpl = new Template();
			try {
				strFilter = tmpl.getTransContent(htParams, strFilter);
			} catch (Exception e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			}
		}
		// if at least one of the user roles is not subject to a filter then no
		// filter is taken into account
		if (unusedRoles.size() > 0
				&& clsStaticData.getParamString("NonFilteredRoleSupercedesFilters", "no").equalsIgnoreCase("yes")) {
			strFilter = "";
		}

		if (strFilter.length() > 0) {
			clsStaticData.tra.debug("Using FullText filter :\n" + strFilter + "\n");
		}

		return strFilter;
	}
	
	
	private String parenthesize(String strFilter) {
		if (strFilter.matches("^ *\\(.+\\) *$") || strFilter.matches("^ *NOT[ (].+$"))
			return strFilter;
		else
			return "(" + strFilter + ")";
	}

    /**
     * 
     * @param indexName
     * @return Index specific filters AND table specific filters (for this  index) AND generic filters will constitute the filter-query returned
     */

    public String getFTFilter(String userCode, String indexName) {
        return getFTFilter(userCode, indexName, null, null);
    }
	/**
	 * 
	 * @param indexName
	 * @return Index specific filters AND table specific filters (for this  index) AND generic filters will constitute the filter-query returned
	 */

	private String getFTFilter(String userCode, String indexName, String sDBName, String sTBName) {
		StringBuffer sbfFilter = new StringBuffer(128), sbfFilterG = new StringBuffer(128);

		Vector<RoleAPI> userRoles = new Vector<RoleAPI>();
		try {
			userRoles = new UserAPI(userCode).getRoles();
		} catch (ESException e1) {
			sbfFilterG.append("(foo:bar)");
			es.cls.core.clsStaticData.tra.error(e1.getMessage(),e1);
		}
		// user's roles
		List<String> userRoleNames = new ArrayList<String>(userRoles.size());
		Iterator<RoleAPI> itr = userRoles.iterator();
		while (itr.hasNext()) {
			RoleAPI rapi = itr.next();
			String rname = rapi.getRole().getRoleName();
			userRoleNames.add(rname);
		}

		// IndexName 's tables
		SisService sisServ = (SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS);
		FTFactory ftf = sisServ.getFTFactory();
		List<TableDesc> tables = new ArrayList<TableDesc>();
		try {
			tables = ftf.getIndex(indexName).getTableList();
		} catch (Exception e1) {

			es.cls.core.clsStaticData.tra.error(e1);
		}

		List<TableDesc> usedTables = new ArrayList<TableDesc>();

		List<String> unusedRoles = new ArrayList<String>(userRoleNames);

		Iterator<Hashtable<String, Object>> it = lstRecs.iterator();
		while (it.hasNext()) {

			Hashtable<String, Object> ht = it.next();
			String sFType = (String) ht.get("FILTERTYPE");
			String filterIndexName = (String) ht.get("INDEXNAME");
			String filterDBName = (String) ht.get("DBNAME");
			String filterTableName = (String) ht.get("TABLENAME");

			if (sFType.equalsIgnoreCase(Filter.STR_FILTER_TYPE_FT)) {
				String filterRoleName = (String) ht.get("ROLENAME");
				String filterUserCode = (String) ht.get("USERCODE");

				// this filter concerns another user
				if (!"".equals(filterUserCode) && !filterUserCode.equals(userCode))
					continue;
				// this filter concerns another role than the connected user
				// roles
				if (!"".equals(filterRoleName) && !userRoleNames.contains(filterRoleName))
					continue;

				TableDesc tdesc = null;
				if ((filterDBName == null || "".equals(filterDBName))
						&& (filterTableName == null || "".equals(filterTableName)) && (filterIndexName.equals(indexName)
								|| filterIndexName == null || filterIndexName.equals(""))) {
					String op = "\n AND "; // general filter (valid for all tables and all indexes)
					if (filterIndexName.equals(indexName)) {
						op = "\n OR "; // same index name -> OR
					}

					if (sbfFilterG.length() > 0) {
						sbfFilterG.append(op);
					}
					sbfFilterG.append(" (cs_type:(" + FTPhysIndex.DocType.db + " OR " + StringUtil.join(getNonDbTypes(), " OR ") + ")");
					sbfFilterG.append(" AND " + parenthesize((String) ht.get("FILTERTEXT")) + ")");
				}
				else if ((sDBName == null || sTBName == null || sDBName.isEmpty() || sTBName.isEmpty()) && (tdesc = getIndexedTableDesc(tables, filterDBName, filterTableName)) != null) {
					if (sbfFilter.length() > 0) {
						sbfFilter.append("\n OR ");
					}
					// a filter specific to a table related to that index
					sbfFilter.append("(" + FTPhysIndex.CS_TYPE + ":" + FTPhysIndex.DocType.db + " AND DBName:" + filterDBName + " AND TableName:");

					if (!tdesc.getTableName().equals(tdesc.getDBTable())) {
						sbfFilter.append(tdesc.getDBTable());
					} else {
						sbfFilter.append(tdesc.getTableName());
					}

					sbfFilter.append(" AND " + parenthesize((String) ht.get("FILTERTEXT")) + ")");

					usedTables.add(tdesc);

				}

				// if this filter doesn't specify a role then it's for any
				// role
				// then there's no more "unused" roles
				if (filterRoleName == null || filterRoleName.equals("")) {
					unusedRoles.clear();
				} else {
					unusedRoles.remove(filterRoleName);
				}

			}

		}

		if (sbfFilter.length() > 0) {
			sbfFilter.append("\n OR (");

			int i = 0;
			for (TableDesc tableDesc : tables) {
				if (!usedTables.contains(tableDesc)) {
					if (i > 0)
						sbfFilter.append(" OR ");
					sbfFilter.append("(cs_type:" + FTPhysIndex.DocType.db + " AND DBName:" + tableDesc.getDBName()
							+ " AND TableName:");
					if (!tableDesc.getTableName().equals(tableDesc.getDBTable())) {
						sbfFilter.append(tableDesc.getDBTable());
					} else {
						sbfFilter.append(tableDesc.getTableName());
					}
					sbfFilter.append(")");
					i++;
				}
			}
			if (i > 0)
				sbfFilter.append(" OR ");
			sbfFilter.append(" (cs_type:(" + StringUtil.join(getNonDbTypes(), " OR ") + "))");

			sbfFilter.append(")");

		}

		String strFilter = "";
		if (sbfFilter.length() > 0 && sbfFilterG.length() > 0) {
			strFilter = "((" + sbfFilter.toString() + ") \n AND (" + sbfFilterG.toString() + "))";
		} else if (sbfFilter.length() > 0) {
			strFilter = sbfFilter.toString();
		} else if (sbfFilterG.length() > 0) {
			strFilter = sbfFilterG.toString();
		}

		if (!strFilter.trim().equals("") && htParams != null) {
			Template tmpl = new Template();
			try {
				strFilter = tmpl.getTransContent(htParams, strFilter);
			} catch (Exception e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			}
		}
		// if at least one of the user roles is not subject to a filter then no
		// filter is taken into account
		if (unusedRoles.size() > 0
				&& clsStaticData.getParamString("NonFilteredRoleSupercedesFilters", "no").equalsIgnoreCase("yes")) {
			strFilter = "";
		}

		if (strFilter.length() > 0) {
			clsStaticData.tra.debug("Using FullText filter :\n" + strFilter + "\n");
		}

		return strFilter;
	}

	private List<String> getNonDbTypes() {
		List<String> types = new ArrayList<String>();
		es.cls.sis.FTPhysIndex.DocType[] allTypes = FTPhysIndex.DocType.values();
		for (es.cls.sis.FTPhysIndex.DocType docType : allTypes) {
			if (docType != FTPhysIndex.DocType.db) {
				types.add(docType.toString());
			}
		}
		return types;
	}

	private TableDesc getIndexedTableDesc(List<TableDesc> tables, String filterDBName, String filterTableName) {
		TableDesc tdesc = null;
		for (TableDesc td : tables) {
			if (td.getDBName().equals(filterDBName) && td.getTableName().equals(filterTableName)) {
				tdesc = td;
				break;
			}
		}
		if (tdesc == null) {
			// get filtertablename tdesc
			try {
				TableDesc tdo = new TableDesc(filterDBName, filterTableName);

				String dbtable = tdo.getDBTable();
				for (TableDesc td : tables) {
					if (td.getDBName().equals(filterDBName) && td.getTableName().equals(dbtable)) {
						tdesc = td;
						break;
					}
				}
			} catch (Exception e) {

				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			}
		}
		return tdesc;
	}

	public String addFTFilter(String userCode, String query) {
		String strQry = query;
		String strFilter = getFTFilter(userCode);
		if (!strFilter.equals("")) {
			if (strQry.equals("")) {
				strQry = strFilter;
			} else {
				strQry = "(" + strQry + ") AND " + strFilter;
			}
		}
		return strQry;
	}

	/**
	 * Generic filters only will constitute the filter-query returned
	 * 
	 * @return FT query filter
	 */
	private String getFTFilter(String userCode) {
		// this is for taking generic filters only into account
		StringBuffer sbfFilter = new StringBuffer(128);

		Vector<RoleAPI> userRoles = new Vector<RoleAPI>();
		try {
			userRoles = new UserAPI(userCode).getRoles();
		} catch (ESException e1) {
			sbfFilter.append("(foo:bar)");
			clsStaticData.tra.error(e1.getMessage());
			es.cls.core.clsStaticData.tra.error(e1);
		}
		List<String> userRoleNames = new ArrayList<String>(userRoles.size());
		Iterator<RoleAPI> itr = userRoles.iterator();
		while (itr.hasNext()) {
			RoleAPI rapi = itr.next();
			String rname = rapi.getRole().getRoleName();
			userRoleNames.add(rname);
		}

		List<String> unusedRoles = new ArrayList<String>(userRoleNames);

		Iterator<Hashtable<String, Object>> it = lstRecs.iterator();
		while (it.hasNext()) {

			Hashtable<String, Object> ht = it.next();
			String sFType = (String) ht.get("FILTERTYPE");
			String filterIndexName = (String) ht.get("INDEXNAME");
			String filterTableName = (String) ht.get("TABLENAME");

			if (sFType.equalsIgnoreCase(Filter.STR_FILTER_TYPE_FT)
					&& (filterTableName == null || filterTableName.equals(""))
					&& (filterIndexName == null || filterIndexName.equals(""))) {
				String filterRoleName = (String) ht.get("ROLENAME");
				String filterUserCode = (String) ht.get("USERCODE");

				// this filter concerns another user
				if (!"".equals(filterUserCode) && !filterUserCode.equals(userCode))
					continue;
				// this filter concerns another role than the connected user
				// roles
				if (!"".equals(filterRoleName) && !userRoleNames.contains(filterRoleName))
					continue;

				// if this filter doesn't specify a role then it's for any role
				// then there's no more "unused" roles
				if (filterRoleName == null || filterRoleName.equals("")) {
					unusedRoles.clear();
				} else {
					unusedRoles.remove(filterRoleName);
				}

				if (sbfFilter.length() > 0) {
					sbfFilter.append(" OR ");
				}
				sbfFilter.append(parenthesize((String) ht.get("FILTERTEXT")));
			}
		}

		String strFilter = "";

		strFilter = sbfFilter.toString();

		if (!strFilter.trim().equals("") && htParams != null) {
			Template tmpl = new Template();
			try {
				strFilter = tmpl.getTransContent(htParams, strFilter);
			} catch (Exception e) {

				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			}
		}
		// if at least one of the user roles is not subject to a filter then no
		// filter is taken into account
		if (unusedRoles.size() > 0
				&& clsStaticData.getParamString("NonFilteredRoleSupercedesFilters", "no").equalsIgnoreCase("yes")) {
			strFilter = "";
		}

		if (strFilter.length() > 0) {
			clsStaticData.tra.debug("Using FullText filter : " + strFilter);
		}

		return strFilter;
	}
}
