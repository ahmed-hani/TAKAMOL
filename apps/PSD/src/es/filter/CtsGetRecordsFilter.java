package es.filter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;

import com.google.common.base.Strings;

import es.cls.constants.CtsStaticData;
import es.cls.core.clsParams;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.template.Template;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.dbo.mapping.CtsMenu;

public class CtsGetRecordsFilter implements Filter {

	private FilterConfig fc;
	private String nodeId = "";

	/*
	 * (non-Javadoc)
	 * 
	 * @see javax.servlet.Filter#init(javax.servlet.FilterConfig)
	 */
	public void init(FilterConfig config) throws ServletException {
		fc = config;
	}

	@Override
	public void destroy() {
		// TODO Auto-generated method stub

	}

@Override
public void doFilter(ServletRequest arg0, ServletResponse arg1, FilterChain arg2) throws IOException, ServletException {
	// TODO Auto-generated method stub
	
	HttpServletRequest req = (HttpServletRequest)arg0;
	HttpServletResponse res = (HttpServletResponse)arg1;
	clsParams params = new clsParams(req, res, null);
	
	if(params.checkTemplate() && params.initParams() && params.checkParams()){
		if(Strings.isNullOrEmpty(req.getParameter("TableName")) 
				&& (!Strings.isNullOrEmpty(req.getParameter("NodeId")) || !Strings.isNullOrEmpty(req.getParameter("NodeName")))){
	    	try {
				Boolean hasAccess = false;
				LinkedHashMap<String, CtsMenu> treeMenus = null;
				LinkedHashMap<String, CtsMenu> contextMenu = null;
				LinkedHashMap<String, CtsMenu> otherMenu = null;
				nodeId = req.getParameter("NodeId");
				CtsMenu menu = null;
				//if(Strings.isNullOrEmpty(req.getParameter("delegationGctId"))) {
				if(true) {
					if(!hasAccess){
						treeMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE);
						hasAccess = checkAccess(treeMenus,req);
					}
					if(!hasAccess) {
						otherMenu = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_OTHER_MENU);
						hasAccess = checkAccess(otherMenu,req);
					}
					if(!hasAccess) {
						contextMenu = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT);
						hasAccess = checkAccess(contextMenu,req);
					}
					if(!hasAccess) {
						contextMenu = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_CONTEXT_NEW);
						hasAccess = checkAccess(contextMenu,req);
					}
					if(hasAccess){
						String dbName = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
			    		String tableName = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
			    		Template tmp = new Template();
			    		if(tableName.contains("$")) {
				    		tableName = tmp.fillParamsSession(tableName);
			    		}
			    		String orderBy = params.getRequestParam("OrderBy", "");
			    		String folderView = "";
			    		if(CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ORDER_BY)!=null){
			    			
			    			// If request holds OrderBy paramter, then takes it from request, otherwise take it from node.
			    			if(StringUtils.isEmpty(orderBy))
			    			{
			    				orderBy = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ORDER_BY);
			    			}
			    		}
			    		if(CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FOLDER_VIEW)!=null){
			    			folderView = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FOLDER_VIEW);
				    		folderView = tmp.fillParamsSession(folderView);
			    		}
			    		Map<String, String[]> modifyAddParamValueMap = new TreeMap<String, String[]>();
			        	modifyAddParamValueMap.put("DBName", new String[] {dbName});
						modifyAddParamValueMap.put("TableName", new String[] {tableName});
						if(StringUtils.isNotEmpty(orderBy)) {
							modifyAddParamValueMap.put("OrderBy", new String[] {orderBy});
						}
						if(!folderView.equals("")) {
							modifyAddParamValueMap.put("folderView", new String[] {folderView});
						}
			    		if(!Strings.isNullOrEmpty(req.getParameter("pageSize")) && !Strings.isNullOrEmpty(req.getParameter("pageNumber"))){
			    			int startPage = ((Integer.parseInt(req.getParameter("pageNumber")) - 1) * Integer.parseInt(req.getParameter("pageSize")));
			    			modifyAddParamValueMap.put("start", new String[] {String.valueOf(startPage)});
			    		}
				    	HttpServletRequest wrappedRequest = new AddModifyRequestParamValueWrappedRequest(req, modifyAddParamValueMap);
						arg2.doFilter(wrappedRequest, res);
					}
				}else{
					String delegationGctId = req.getParameter("delegationGctId");
			    	String delegatedDepartment = req.getParameter("delegatedDepartment");
			    	
			    	if(!Strings.isNullOrEmpty(delegationGctId) && !Strings.isNullOrEmpty(delegatedDepartment)){
						String delegationGctCode = new CoreDao().getUserByDkey(Long.parseLong(delegationGctId)).getUsercode();
					    List<UserDelegation> userDelegationList = UserDelegation.getDelegation(delegationGctId);
					    if (userDelegationList.size() > 0){
					    	UserDelegation userDelegation = (UserDelegation)userDelegationList.get(0);
							treeMenus = CtsStaticData.getInstance().getFilteredMenus(CurrentCTSPreferences.getCtsUserMenus(), CtsStaticData.CTS_MENU_CONSTANTS.CTS_MAIN_PARENT_TREE_DELEGATION);
							hasAccess = checkAccess(treeMenus,req);
							if(hasAccess){
								String dbName = CtsStaticData.getInstance().getCtsDelegationTreeMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
					    		String tableName = CtsStaticData.getInstance().getCtsDelegationTreeMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
					    		Template tmp = new Template();
					    		tableName = tmp.fillParamsSession(tableName);
					    		String orderBy = CtsStaticData.getInstance().getCtsDelegationTreeMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_ORDER_BY);
					    		String folderView = CtsStaticData.getInstance().getCtsDelegationTreeMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_FOLDER_VIEW);
					    		folderView = tmp.fillParamsSession(folderView);
					    		
					    		TableDesc tdesc = new TableDesc(dbName, tableName);
					  		  	String filter = ESASQL.getFilteredSQLQuery(null,
						  	    			tdesc.getDBName(),
						  	                tdesc.getTableName(),
						  	                String.format("select * from %s ", tdesc.getDBTable(), tdesc.getDBTable()),
						  	                null,
						  	                null);
						        if(filter.contains("{dl.transferTo}")) {
					  		  		filter = filter.replace("{dl.transferTo}", delegationGctCode);
					  		  	}
						  		if(filter.contains("{dl.transferFrom}")) {
						  			filter = filter.replace("{dl.transferFrom}", delegationGctCode);
						  		}
						  		if(filter.contains("{dl.maxUserPrivacyDelegation}")) {
						  			filter = filter.replace("{dl.maxUserPrivacyDelegation}", CurrentCTSPreferences.getMaxUserPrivacyDelegation(delegationGctCode,delegatedDepartment));
						  		}
						  		if(filter.contains("{dl.userDefaultDepartmentPrivacy}")) {
						  			filter = filter.replace("{dl.userDefaultDepartmentPrivacy}", CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(delegationGctCode,delegatedDepartment));
						  		}
						        if(filter.contains("{dl.ctsDepartment}")) {
					  		  		filter = filter.replace("{dl.ctsDepartment}", delegatedDepartment);
					  		  	}
					    		
					    		Map<String, String[]> modifyAddParamValueMap = new TreeMap<String, String[]>();
					        	modifyAddParamValueMap.put("DBName", new String[] {dbName});
								modifyAddParamValueMap.put("TableName", new String[] {tableName});
								modifyAddParamValueMap.put("OrderBy", new String[] {orderBy});
								modifyAddParamValueMap.put("folderView", new String[] {folderView});
								modifyAddParamValueMap.put("command", new String[] {filter});
								modifyAddParamValueMap.put("ApplySQLFilter", new String[] {"false"});
						    	HttpServletRequest wrappedRequest = new AddModifyRequestParamValueWrappedRequest(req, modifyAddParamValueMap);
								arg2.doFilter(wrappedRequest, res);
							}
					    }
			    	}
				}
	    	} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
}
public Boolean checkAccess(LinkedHashMap<String, CtsMenu> menus,HttpServletRequest req) {
	CtsMenu menu = null;
	Boolean hasAccess = false;
	for(String i: menus.keySet()){
    	  menu = menus.get(i);
    	  if(!Strings.isNullOrEmpty(req.getParameter("NodeId"))) {
	    	  if(String.valueOf(menu.getMenu().getMenu().getMenuID()).equals(req.getParameter("NodeId"))){
	    		  hasAccess = true;
	    		  break;
	    	  }
    	  }
    	  if(!Strings.isNullOrEmpty(req.getParameter("NodeName"))) {
	    	  if(String.valueOf(menu.getMenu().getMenu().getMenuName()).equals(req.getParameter("NodeName"))){
	    		  hasAccess = true;
	    		  nodeId = String.valueOf(menu.getMenu().getMenu().getMenuID());
	    		  break;
	    	  }
    	  }
	}
	return hasAccess;
}

	class AddModifyRequestParamValueWrappedRequest extends HttpServletRequestWrapper {
		private final Map<String, String[]> modifiableParameters;
		private Map<String, String[]> allParameters = null;

		/**
		 * Create a new request wrapper that will merge additional parameters into the
		 * request object without prematurely reading parameters from the original
		 * request.
		 *
		 * @param request
		 * @param additionalParams
		 */
		public AddModifyRequestParamValueWrappedRequest(final HttpServletRequest request,
				final Map<String, String[]> additionalParams) {
			super(request);
			modifiableParameters = new TreeMap<String, String[]>();
			modifiableParameters.putAll(additionalParams);
		}

		@Override
		public String getParameter(final String name) {

			String[] strings = getParameterMap().get(name);
			if (strings != null) {
				return strings[0];

			}

			return super.getParameter(name);
		}

		@Override
		public Map<String, String[]> getParameterMap() {
			if (allParameters == null) {
				allParameters = new TreeMap<String, String[]>();
				allParameters.putAll(super.getParameterMap());
				allParameters.putAll(modifiableParameters);
			}
			// Return an unmodifiable collection because we need to uphold the interface
			// contract.
			return Collections.unmodifiableMap(allParameters);
		}

		@Override
		public Enumeration<String> getParameterNames() {
			return Collections.enumeration(getParameterMap().keySet());
		}

		@Override
		public String[] getParameterValues(final String name) {
			return getParameterMap().get(name);
		}
	}

}
