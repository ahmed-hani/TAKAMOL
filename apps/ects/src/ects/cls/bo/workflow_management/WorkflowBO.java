package ects.cls.bo.workflow_management;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.ArrayUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import backport.api.edu.emory.mathcs.backport.java.util.Arrays;
import ects.cls.bo.transfer.impl.TransferBOImpl;
import ects.cls.dao.TransferDAO;
import ects.cls.vo.transfer.TransferInsertVO;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.CTSWorkflow; 
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.UserAPI;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;

public class WorkflowBO {

	public static String saveWorkflow(String name, String name_ar, String workflowData) {
		String result = "true";
		try {
			Hashtable<String, Object> metadataObj = new Hashtable<String, Object>();
			metadataObj.put("NAME", name);
			metadataObj.put("NAME_AR", name_ar);
			metadataObj.put("DATA", workflowData);
			metadataObj.put("CREATED_BY", CurrentCTSPreferences.getCtsUser());
			
			Record record = new Record("CTS", "CTS_WORKFLOW");
			record.addRecord(metadataObj, new UpdateLinksAndFT());
			record.execute(new UpdateLinksAndFT());
		} catch (Exception e) {
			e.printStackTrace();
			result = "false";
		}
		return result;
	}
	
	public static void toggleWorkflowState(String workflowId) {
		SqlTool.execute("CTS", "update CTS_WORKFLOW set ENABLED = ~ENABLED & 1 WHERE DKEY = " + workflowId);

	}
	
	public static String editWorkflow(String workflowId, String name, String name_ar, String workflowData) {
		String result = "true";
		try {
			Hashtable<String, Object> metadataObj = new Hashtable<String, Object>();
			metadataObj.put("#ukvalue#", workflowId);
			metadataObj.put("NAME", name);
			metadataObj.put("NAME_AR", name_ar);
			metadataObj.put("DATA", workflowData);
			Record record = new Record("CTS", "CTS_WORKFLOW");
			record.addRecord(metadataObj, new UpdateLinksAndFT());
			record.execute(new UpdateLinksAndFT());
		} catch (Exception e) {
			e.printStackTrace();
			result = "false";
		}
		return result;
	}

	public static String workflowAccept(String folderId, String transferId) {
		String returnResult = "true";
		String fromOperator = "";
		String fromOperator3 = "";
		// String resultOperator = null;
		ArrayList<String> resultOperators = new ArrayList<>();
		ArrayList<String> startResultOperator = new ArrayList<>();
		HashMap<String, String> deptNames = new HashMap<String, String>();
		HashMap<String, String> deptCopy = new HashMap<String, String>();
		JSONObject mainObj = new JSONObject();
		JSONObject tranObj = new JSONObject();
		JSONArray arr = new JSONArray();
		boolean isEnd = false ;
		try {
			ArrayList<String> departmentNames = new ArrayList<>();
			ArrayList<String> departmentIds = new ArrayList<>();
			String isDeptCC = "";
			Map<String, String> data = new HashMap<>();
			SqlTool.selectOneRecordToMap("CTS", "select W.DATA WORKFLOW_DATA, F.WORKFLOW_CURRENT_OPERATORS, F.WORKFLOW_CURRENT_DEPARTMENTS, F.WORKFLOW_ID WORKFLOW_ID from csfolder F left join CTS_WORKFLOW W on F.WORKFLOW_ID = W.DKEY where F.dkey = " + folderId, data);
			
			String userDepartmentName = CurrentESSession.getAttributeString("ctsDepartment", "");
			
			JSONObject jsonWorkflow = new JSONObject(data.get("WORKFLOW_DATA"));
			List<String> currentOperators = new ArrayList(Arrays.asList(data.get("WORKFLOW_CURRENT_OPERATORS").split("/")));
			String currentDepartments = data.get("WORKFLOW_CURRENT_DEPARTMENTS");
			
			JSONObject operators = jsonWorkflow.getJSONObject("operators");
			
			Iterator<String> operatorsKeys = operators.keys();
			Iterator<String> endOperatorsKeys = operators.keys();
			
			while (operatorsKeys.hasNext()) {
				String operatorDynamicKey = operatorsKeys.next();
				JSONObject operator = operators.getJSONObject(operatorDynamicKey);
				String title = operator.getJSONObject("properties").getString("title");
				if(title.equals("End") || title.equals("النهاية")){
					isEnd = true ;
				}
				if(!title.contains("-"))
					continue;
				String deptName = title.substring(0).split("-")[0];
				String departmentname = title.substring(deptName.length() + 1, title.length());
//				String departmentname = title.split("-")[1];
				if(departmentname.equals(userDepartmentName) && currentOperators.contains(operatorDynamicKey)) {
					currentDepartments = currentDepartments.replace("/" + userDepartmentName + "/", "");
					String currentOperator = operatorDynamicKey;
					currentOperators.remove(currentOperator);
					if(currentDepartments.trim().equals("")) {
						JSONObject links = jsonWorkflow.getJSONObject("links");
				        Iterator<String> linksKeys = links.keys();
				        while (linksKeys.hasNext()) {
							String linkDynamicKey = linksKeys.next();
							JSONObject link = links.getJSONObject(linkDynamicKey);
							fromOperator = link.getString("fromOperator");
				        	if(fromOperator.equals(currentOperator)) {
				        		// resultOperator = link.getString("toOperator");
				        		if(link.has("type")){						
									String iscc = links.getJSONObject(linkDynamicKey).getString("type");
									deptCopy.put(link.getString("toOperator"), iscc);
								}else{
									deptCopy.put(link.getString("toOperator"), "TO");
								}
				        		resultOperators.add(link.getString("toOperator"));
				        	}
						}
				        if(!resultOperators.contains("operator2")){
				        	isEnd = false ;	
				        }
					}
					break;
				}
			}
			
			if(resultOperators.size() == 0 && !isEnd) {
				String currentDepartmentSlach =("/" + currentDepartments + "/");
				SqlTool.execute("CTS", "update csfolder set WORKFLOW_CURRENT_DEPARTMENTS = '" + currentDepartmentSlach + "', WORKFLOW_CURRENT_OPERATORS = '" + String.join("/", currentOperators) + "' where dkey = " + folderId);
			}
			if(!isEnd) {			
				if(!resultOperators.get(0).equals("operator2")){ // not End node
					for(int i = 0; i < resultOperators.size(); i++) {
						String resultOperator = resultOperators.get(i);
						Iterator<String> keys = operators.keys();
						while (keys.hasNext()) {
							String operatorDynamicKey = keys.next();
							if(operatorDynamicKey.equals(resultOperator)) {
								JSONObject operator = operators.getJSONObject(operatorDynamicKey);
								String title = operator.getJSONObject("properties").getString("title");
//							String departmentId = title.split("-")[1];
								String deptName = title.substring(0).split("-")[0];
								String departmentName = title.substring(deptName.length() + 1, title.length());
								deptNames.put(departmentName, operatorDynamicKey);
								departmentNames.add("/" + departmentName + "/");
							}
						}
					}
					JSONObject fromOperatordetails = operators.getJSONObject(fromOperator);
					String fromOperatorTitle = fromOperatordetails.getJSONObject("properties").getString("title");
					String fromOperatorDeptName = fromOperatorTitle.substring(0).split("-")[0];
					String fromOperatorDepartmentName = fromOperatorTitle.substring(fromOperatorDeptName.length() + 1, fromOperatorTitle.length());
					TransferBOImpl theBO = new TransferBOImpl();
					for(int j = 0; j < departmentNames.size(); j++){
						String currentDept = departmentNames.get(j);
						String currentDeptName = currentDept.replaceAll("/", "");
						long currentDeptID = new RoleAPI(currentDeptName).getRole().getRoleID();
						String currentOperator = deptNames.get(currentDeptName);
						isDeptCC = deptCopy.get(currentOperator);
						String currentDeptNameSlach ="";
						currentDeptNameSlach=("/" + currentDeptName + "/");
						if(isDeptCC.equals("TO")){
							SqlTool.execute("CTS", "update csfolder set WORKFLOW_CURRENT_DEPARTMENTS = '" + String.join("", currentDeptNameSlach) + "', WORKFLOW_CURRENT_OPERATORS = '" + String.join("/", currentOperator) + "' where dkey = " + folderId);
							departmentIds.add("/" + currentDeptID + "/");
							createTransfersAfterAction(folderId, transferId, 1, departmentIds);
						}
						else{
							mainObj = new JSONObject();
							tranObj = new JSONObject();
							mainObj.put("token", CurrentESSession.getUserCode());
							mainObj.put("document", folderId);
							mainObj.put("parentTransfer", transferId);
							mainObj.put("CConly", "false");
							mainObj.put("FromDep", new RoleAPI(fromOperatorDepartmentName).getRole().getRoleID());
							mainObj.put("menuMode", "Inbox");
							
							tranObj.put("CCed", "true");
							tranObj.put("PublicComment", "");
							tranObj.put("Comments", "");
							tranObj.put("Purpose", 1);
							tranObj.put("Priority", 1);
							tranObj.put("RecipientIsContact", "false");
							tranObj.put("RecipientIsGroup", "");
							tranObj.put("RecipientGctId", CurrentCTSPreferences.getCtsUserId());
							tranObj.put("genericId", CurrentESSession.getAttributeString("ctsDepartmentID", ""));
							tranObj.put("isExternal", "Outgoing".equals("Internal") || "OutgoingMulti".equals("Internal") ? "true" : "false");
							tranObj.put("menuMode", "Inbox");
							tranObj.put("isFollowUp", "false");
							tranObj.put("Accepted", 1);
							tranObj.put("genericId", new RoleAPI(currentDeptName).getRole().getRoleID());
							arr.put(tranObj);
							mainObj.put("transfers", arr);
							if ("acc".equals(CurrentESSession.getUserCode())) {
								theBO.CreateMultiTransfer(mainObj.toString(), true);
							} else {
								theBO.CreateMultiTransfer(mainObj.toString(), false);
							}
						}
					}
					
				}
			}else {
				  TransferBOImpl theBO = new TransferBOImpl();
				  while (endOperatorsKeys.hasNext()) {
				      String endOperatorDynamicKey = endOperatorsKeys.next();
				      JSONObject operator = operators.getJSONObject(endOperatorDynamicKey);
				      String title = operator.getJSONObject("properties").getString("title");
				      String deptName = title.substring(0).split("-")[0];
				      String currentOperator = endOperatorDynamicKey;
				      currentOperators.remove(currentOperator);
				      if (deptName.equals("البداية") || deptName.equals("Start")) {
				          JSONObject links = jsonWorkflow.getJSONObject("links");
				          Iterator < String > linksKeys = links.keys();
				          while (linksKeys.hasNext()) {
				              String linkDynamicKey = linksKeys.next();
				              JSONObject link = links.getJSONObject(linkDynamicKey);
				              fromOperator = link.getString("fromOperator");
				              if (fromOperator.equals(currentOperator)) {
				                  if (!link.has("type")) {
				                      startResultOperator.add(link.getString("toOperator"));
				                  }
				              }
				          }
				      }
				  }
				  	  String DepartmentnameSent = SqlTool.selectOneString("CTS", "select TRANSFER_FROM_DEPT from CTS_TRANSFER where folder_id = "+folderId+" and PARENT_TRANSFER is null");
//				  	  JSONObject firstOperator = operators.getJSONObject(startResultOperator.get(0));
//					  String firstOperatorTitle = firstOperator.getJSONObject("properties").getString("title");
//					  String firstDeptName = firstOperatorTitle.substring(0).split("-")[0];
//					  String firstDepartmentname = firstOperatorTitle.substring(firstDeptName.length()+1, firstOperatorTitle.length());
				  
					  mainObj = new JSONObject();
					  tranObj = new JSONObject();
					  mainObj.put("token", CurrentESSession.getUserCode());
					  mainObj.put("document", folderId);
					  mainObj.put("parentTransfer", transferId);
					  mainObj.put("CConly", "true");
					  mainObj.put("FromDep", new RoleAPI(userDepartmentName).getRole().getRoleID());
					  mainObj.put("menuMode","Inbox");
				  
					  tranObj.put("CCed", "true");
					  tranObj.put("PublicComment", "");
					  tranObj.put("Comments", "");
					  tranObj.put("Purpose", 1);
					  tranObj.put("Priority", 1);
					  tranObj.put("RecipientIsContact", "false");
					  tranObj.put("RecipientIsGroup", "");
					  tranObj.put("RecipientGctId", CurrentCTSPreferences.getCtsUserId());
					  tranObj.put("genericId", CurrentESSession.getAttributeString("ctsDepartmentID", ""));
					  tranObj.put("isExternal", "Outgoing".equals("Internal") || "OutgoingMulti".equals("Internal") ? "true" : "false");
					  tranObj.put("menuMode", "Inbox");
					  tranObj.put("isFollowUp", "false");
					  tranObj.put("Accepted", 1);
					  tranObj.put("genericId", new RoleAPI(DepartmentnameSent).getRole().getRoleID());
					  arr.put(tranObj);
					  mainObj.put("transfers", arr);
					  if ("acc".equals(CurrentESSession.getUserCode())) {
					      theBO.CreateMultiTransfer(mainObj.toString(), true);
					  } else {
					      theBO.CreateMultiTransfer(mainObj.toString(), false);
					  }
				
				SqlTool.execute("CTS", "update csfolder set WORKFLOW_ID = NULL, WORKFLOW_CURRENT_DEPARTMENTS = NULL, WORKFLOW_CURRENT_OPERATORS = NULL, ARCHIVED_WORKFLOW_ID = "+data.get("WORKFLOW_ID")+" where dkey = " + folderId);
				Transfer transfer = new Transfer(transferId);
				transfer.setAttribute("APPROVED", "0");
 				transfer.changeStatus("Closed", "", CurrentCTSPreferences.getCtsUserId());
			}
			
		}
		catch(Exception ex) {
			returnResult = "false";
			ex.printStackTrace();
		}

		return returnResult;
	}

	public static String workflowReject(String folderId, String transferId) {
		String returnResult = "true";
		ArrayList<String> resultOperators = new ArrayList<>();
		try {
			ArrayList<String> departmentIds = new ArrayList<>();
			ArrayList<String> departmentNames = new ArrayList<>();
			HashMap<String, String> deptNames = new HashMap<String, String>();
			Map<String, String> data = new HashMap<>();
			SqlTool.selectOneRecordToMap("CTS", "select W.DATA WORKFLOW_DATA, F.WORKFLOW_CURRENT_OPERATORS, F.WORKFLOW_CURRENT_DEPARTMENTS, F.WORKFLOW_ID WORKFLOW_ID from csfolder F left join CTS_WORKFLOW W on F.WORKFLOW_ID = W.DKEY where F.dkey = " + folderId, data);
			
			String userDepartmentId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
			String userDepartmentName = CurrentESSession.getAttributeString("ctsDepartment", "");
			
			JSONObject jsonWorkflow = new JSONObject(data.get("WORKFLOW_DATA"));
			List<String> currentOperators = new ArrayList(Arrays.asList(data.get("WORKFLOW_CURRENT_OPERATORS").split("/")));
			
			JSONObject operators = jsonWorkflow.getJSONObject("operators");
			
			Iterator<String> operatorsKeys = operators.keys();
			
			while (operatorsKeys.hasNext()) {
				String operatorDynamicKey = operatorsKeys.next();
				JSONObject operator = operators.getJSONObject(operatorDynamicKey);
				String title = operator.getJSONObject("properties").getString("title");
				if(!title.contains("-"))
					continue;
//				String departmentId = title.split("-")[1];
				String deptName = title.substring(0).split("-")[0];
				String departmentname = title.substring(deptName.length() + 1, title.length());
				if(departmentname.equals(userDepartmentName) && currentOperators.contains(operatorDynamicKey)) {
					String currentOperator = operatorDynamicKey;
					JSONObject links = jsonWorkflow.getJSONObject("links");
			        Iterator<String> linksKeys = links.keys();
			        while (linksKeys.hasNext()) {
						String linkDynamicKey = linksKeys.next();
						JSONObject link = links.getJSONObject(linkDynamicKey);
						String toOperator = link.getString("toOperator");
			        	if(toOperator.equals(currentOperator)) {
			        		// resultOperator = link.getString("fromOperator");
			        		resultOperators.add(link.getString("fromOperator"));
			        	}
					}
			        break;
				}
			}
			
			if(!resultOperators.get(0).equals("operator1")){ // not Start node 
				for(int i = 0; i < resultOperators.size(); i++) {
					String resultOperator = resultOperators.get(i);
					Iterator<String> keys = operators.keys();
					while (keys.hasNext()) {
						String operatorDynamicKey = keys.next();
						if(operatorDynamicKey.equals(resultOperator)) {
							JSONObject operator = operators.getJSONObject(operatorDynamicKey);
							String title = operator.getJSONObject("properties").getString("title");
							String deptName = title.substring(0).split("-")[0];
							String departmentname = title.substring(deptName.length() + 1, title.length());
//							String departmentId = title.split("-")[1];
							departmentNames.add("/" + departmentname + "/");
							deptNames.put(departmentname, operatorDynamicKey);
						}
					}
				}
				for(int j = 0; j < departmentNames.size(); j++){
					String currentDept = departmentNames.get(j);
					String currentDeptName = currentDept.replaceAll("/", "");
					long currentDeptID = new RoleAPI(currentDeptName).getRole().getRoleID();
					String currentOperator = deptNames.get(currentDeptName);
					departmentIds.add("/" + currentDeptID + "/");
					SqlTool.execute("CTS", "update csfolder set WORKFLOW_CURRENT_DEPARTMENTS = '" + String.join("", currentDept) + "', WORKFLOW_CURRENT_OPERATORS = '" + String.join("/", currentOperator) + "' where dkey = " + folderId);	
					}
			}
			else {
				SqlTool.execute("CTS", "update csfolder set WORKFLOW_ID = NULL, WORKFLOW_CURRENT_DEPARTMENTS = NULL, WORKFLOW_CURRENT_OPERATORS = NULL, ARCHIVED_WORKFLOW_ID = "+data.get("WORKFLOW_ID")+" where dkey = " + folderId);
			}
			
			createTransfersAfterAction(folderId, transferId, 0, departmentIds);
		}
		catch(Exception ex) {
			returnResult = "false";
			ex.printStackTrace();
		}

		return returnResult;
	}
	
	public static String deleteWorkflow(String workflowId) throws Exception {
		String result = "true";
		DBUtil db = null;
		CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
		String dbname = service.getDBName();
		try {
			db = new DBUtil(dbname);
			String sql = "delete from CTS_WORKFLOW where DKEY = " + workflowId;
			db.executeUpdate(sql);
		} catch (Exception e) {
			e.printStackTrace();
			result = "false";
		} finally {
			DBUtil.close(db);
		}
		return result;
	}
	
	public static JSONArray getAllWorkflowsByUser(String search) {
		String sql = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		JSONArray array = new JSONArray();
		try {
			dbUtil = new DBUtil("CTS");
			// sql = "SELECT DKEY, NAME FROM CTS_WORKFLOW WHERE CREATED_BY = '" + CurrentESSession.getUserCode() + "' AND NAME LIKE '%" + search + "%'";
			sql = "SELECT DKEY, NAME FROM CTS_WORKFLOW WHERE CREATED_BY = '" + CurrentESSession.getUserCode() + "'"; // WHERE NAME LIKE '%" + search + "%'";
			rs = dbUtil.execQuery(sql);
			while (rs.next()) {
				JSONObject obj = new JSONObject();
				obj.put("DKEY", rs.getString("DKEY"));
				obj.put("NAME", rs.getString("NAME"));
				array.put(obj);
			}			
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return array;
	}
	
	public static JSONArray getAllWorkflowsByUserEnabled(String search) {
		String sql = null;
		ResultSet rs = null;
		DBUtil dbUtil = null;
		JSONArray array = new JSONArray();
		
		String language = CurrentESSession.getAttributeString("language1", "AR");
		
		try {
			dbUtil = new DBUtil("CTS");
			// sql = "SELECT DKEY, NAME FROM CTS_WORKFLOW WHERE ENABLED = 1 AND CREATED_BY = '" + CurrentESSession.getUserCode() + "' AND NAME LIKE '%" + search + "%'";
			sql = "SELECT DKEY, NAME, NAME_AR  FROM CTS_WORKFLOW WHERE ENABLED = 1 AND CREATED_BY = '" + CurrentESSession.getUserCode() + "' AND ( NAME LIKE '%" + search + "%' OR NAME_AR LIKE N'%" + search + "%' )";
			rs = dbUtil.execQuery(sql);
			while (rs.next()) {
				JSONObject obj = new JSONObject();
				obj.put("DKEY", rs.getString("DKEY"));
				if(language.equalsIgnoreCase("AR")){
					obj.put("NAME", rs.getString("NAME_AR"));
				}else{
					obj.put("NAME", rs.getString("NAME"));	
				}
				array.put(obj);
			}			
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return array;
	}

	public static JSONObject getWorkflowById(String id) {
		JSONObject result = null;
		HashMap<String, String> map = new HashMap<>();
		try {
			String query = "select * from cts_workflow where dkey = " + id;
			SqlTool.selectOneRecordToMap("CTS", query, map);
			result = new JSONObject(map);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}
	
	public static JSONObject getCorrespondenceWorkflowById(String folderId) {
		JSONObject result = null;
		String id = "" ;
		HashMap<String, String> map = new HashMap<>();
		HashMap<String, String> currentDeptMap = new HashMap<>();
		try {
			id =  SqlTool.selectOneString("CTS", "select WORKFLOW_ID from csfolder where dkey = " + folderId);
			String query = "select * from cts_workflow where dkey = " + id;
			SqlTool.selectOneRecordToMap("CTS", query, map);
			result = new JSONObject();
			
			result.put("workflow", map);
			
			Map<String, String> data = new HashMap<>();
			SqlTool.selectOneRecordToMap("CTS", "select W.DATA WORKFLOW_DATA, F.WORKFLOW_CURRENT_OPERATORS, F.WORKFLOW_CURRENT_DEPARTMENTS from csfolder F left join CTS_WORKFLOW W on F.WORKFLOW_ID = W.DKEY where F.dkey = " + folderId, data);
			List<String> currentOperators = new ArrayList(Arrays.asList(data.get("WORKFLOW_CURRENT_OPERATORS").split("/")));
			result.put("currentOperators", currentOperators);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}
	
	public static String sendWorkflow(String folderId, String transferId, String workflowId) {
		DBUtil db = null;
		JSONObject jret;
		String type = "";
		String target = "";
		String source = "";
		ResultSet res = null;
		JSONObject mainObj = new JSONObject();
		JSONObject tranObj = new JSONObject();
		PreparedStatement preparedStatement = null;
		String result = "true";
		ArrayList<String> firstDepartments = new ArrayList<>();
		ArrayList<String> firstOperators = new ArrayList<>();
		ArrayList<String> toDepartments = new ArrayList<>();
		ArrayList<String> toOperators = new ArrayList<>();
		String toDeptId = "";
		String isDeptCC = "";
		String isCConly = "";
		HashMap<String, String> deptCopy = new HashMap<String, String>();
		HashMap<String, String> deptId = new HashMap<String, String>();
		HashMap<String, String> deptIdCopy = new HashMap<String, String>();

		try {
			String workflowData = SqlTool.selectOneString("CTS", "SELECT DATA FROM CTS_WORKFLOW WHERE DKEY = " + workflowId);
			JSONObject data = new JSONObject(workflowData);
			
			JSONObject links = data.getJSONObject("links");
			Iterator<String> linksKeys = links.keys();
			while (linksKeys.hasNext()) {
				String currentDynamicKey = linksKeys.next();
				JSONObject link = links.getJSONObject(currentDynamicKey);
				String fromOperator = link.getString("fromOperator");
				if(fromOperator.equals("operator1")) {
					String toOperator = link.getString("toOperator");
					if(link.has("type")){						
						String iscc = links.getJSONObject(currentDynamicKey).getString("type");
						deptCopy.put(toOperator, iscc);
					}else{
						deptCopy.put(toOperator, "TO");
					}
					firstOperators.add(toOperator);
				}
			}
			
			JSONObject operators = data.getJSONObject("operators");
			Iterator<String> operatorsKeys = operators.keys();
			while (operatorsKeys.hasNext()) {
				String currentDynamicKey = operatorsKeys.next();
				if(firstOperators.contains(currentDynamicKey)) {
					JSONObject operator = operators.getJSONObject(currentDynamicKey);
//					String departmentId = operator.getJSONObject("properties").getString("title").split("-")[1];
  					String title = operator.getJSONObject("properties").getString("title");
					String deptName = title.substring(0).split("-")[0];
					String departmentId = title.substring(deptName.length() + 1, title.length());
					firstDepartments.add("/" + departmentId + "/");
					deptId.put(departmentId, currentDynamicKey);
				}
			}

			
			db = new DBUtil("CTS");
			String sqlQuery = "SELECT cf.dkey as FOLDERID ,cf.type TYPE , ct.dkey as TRANSFERID , cf.target as TARGET, cf.source SOURCE FROM CSFOLDER CF , CTS_TRANSFER CT WHERE CF.DKEY = CT.FOLDER_ID AND  CF.DKEY = ? AND CT.DKEY = ?  AND CT.PARENT_TRANSFER IS NULL ";
			preparedStatement = db.getConnection().prepareStatement(sqlQuery);
			preparedStatement.setString(1, folderId);
			preparedStatement.setString(2, transferId);

			res = preparedStatement.executeQuery();
			while (res.next()) {
				target = res.getString("TARGET");
				type = res.getString("TYPE");
				source = res.getString("SOURCE");
			}
			TransferBOImpl theBO = new TransferBOImpl();
			JSONArray arr = new JSONArray();
			for(int i = 0; i < firstDepartments.size(); i++){
				toDeptId = firstDepartments.get(i).replaceAll("/", "");
				String deptName= deptId.get(toDeptId);
				isDeptCC = deptCopy.get(deptName);
				if(isDeptCC.equals("CC")){
					isCConly = "true";
				}else{
					isCConly = "false";
				}
				mainObj = new JSONObject();
				tranObj = new JSONObject();
				mainObj.put("token", CurrentESSession.getUserCode());
				mainObj.put("document", folderId);
				mainObj.put("parentTransfer", transferId);
				mainObj.put("CConly", "false");
				mainObj.put("FromDep", source);
				mainObj.put("menuMode", "Inbox");
				
				tranObj.put("CCed", isCConly);
				tranObj.put("PublicComment", "");
				tranObj.put("Comments", "");
				tranObj.put("Purpose", 1);
				tranObj.put("Priority", 1);
				tranObj.put("RecipientIsContact", "false");
				tranObj.put("RecipientIsGroup", "");
				tranObj.put("RecipientGctId", CurrentCTSPreferences.getCtsUserId());
				tranObj.put("genericId", CurrentESSession.getAttributeString("ctsDepartmentID", ""));
				tranObj.put("isExternal", "Outgoing".equals(type) || "OutgoingMulti".equals(type) ? "true" : "false");
				tranObj.put("menuMode", "Inbox");
				tranObj.put("isFollowUp", "false");
				tranObj.put("Accepted", 1);
				tranObj.put("genericId", new RoleAPI(toDeptId).getRole().getRoleID());
				arr.put(tranObj);
			}
			mainObj.put("transfers", arr);
			if ("acc".equals(CurrentESSession.getUserCode())) {
				theBO.CreateMultiTransfer(mainObj.toString(), true);
			} else {
				theBO.CreateMultiTransfer(mainObj.toString(), false);
			}
			for(int j = 0; j < firstDepartments.size(); j++){
				String currentDept = firstDepartments.get(j);
				String currentDeptId = currentDept.replaceAll("/", "");
				String currentOperator = deptId.get(currentDeptId);
				isDeptCC = deptCopy.get(currentOperator);
				if(isDeptCC.equals("TO")){
					toDepartments.add(currentDept);
					toOperators.add(currentOperator);
					SqlTool.execute("CTS", "UPDATE CSFOLDER SET WORKFLOW_ID = '" + workflowId + "', WORKFLOW_CURRENT_DEPARTMENTS = '" + 
							String.join("", toDepartments) + "', WORKFLOW_CURRENT_OPERATORS = '" + String.join("/", toOperators) + "' WHERE DKEY = " + folderId);
				}
			}
			
//			SqlTool.execute("CTS", "UPDATE CSFOLDER SET WORKFLOW_ID = '" + workflowId + "', WORKFLOW_CURRENT_DEPARTMENTS = '" + 
//					String.join("", firstDepartments) + "', WORKFLOW_CURRENT_OPERATORS = '" + String.join("/", firstOperators) + "' WHERE DKEY = " + folderId);
			
//			String firstDepartment = initiateWorkflow(folderId, workflowId);
//			RoleAPI firstDepartmentApi = new RoleAPI(firstDepartment);
//			SqlTool.execute("CTS", "update cts_transfer set TRANSFER_TO_DEPT = '" + firstDepartment + "', TRANSFER_TO_DEPT_ID = " + firstDepartmentApi.getRole().getRoleID() + " where folder_id = " + folderId + " and parent_transfer = " + transferId);
		} catch(Exception ex) {
			ex.printStackTrace();
			result = "false";
		} finally {
			DBUtil.closeRS(res);
			DBUtil.closePrepareStatement(preparedStatement);
			DBUtil.close(db);
		}
		return result;
	}
	
	private static String initiateWorkflow(String folderId, String workflowId) {
		ArrayList<String> firstDepartments = new ArrayList<>();
		ArrayList<String> firstOperators = new ArrayList<>();
		try {
			String workflowData = SqlTool.selectOneString("CTS", "SELECT DATA FROM CTS_WORKFLOW WHERE DKEY = " + workflowId);
			JSONObject data = new JSONObject(workflowData);
			
			
			JSONObject links = data.getJSONObject("links");
			Iterator<String> linksKeys = links.keys();
			while (linksKeys.hasNext()) {
				String currentDynamicKey = linksKeys.next();
				JSONObject link = links.getJSONObject(currentDynamicKey);
				String fromOperator = link.getString("fromOperator");
				if(fromOperator.equals("operator1")) {
					String toOperator = link.getString("toOperator");
					firstOperators.add(toOperator);
				}
			}
			
			JSONObject operators = data.getJSONObject("operators");
			Iterator<String> operatorsKeys = operators.keys();
			while (operatorsKeys.hasNext()) {
				String currentDynamicKey = operatorsKeys.next();
				if(firstOperators.contains(currentDynamicKey)) {
					JSONObject operator = operators.getJSONObject(currentDynamicKey);
					String departmentId = operator.getJSONObject("properties").getString("title").split("-")[1];
					firstDepartments.add("/" + departmentId + "/");
				}
			}
			
			SqlTool.execute("CTS", "UPDATE CSFOLDER SET WORKFLOW_ID = '" + workflowId + "', WORKFLOW_CURRENT_DEPARTMENTS = '" + 
					String.join("", firstDepartments) + "', WORKFLOW_CURRENT_OPERATORS = '" + String.join("/", firstOperators) + "' WHERE DKEY = " + folderId);
		}
		catch(Exception ex) {
			ex.printStackTrace();
		}
		return firstDepartments.get(0).replaceAll("/", "");
	}

	private static void createTransfersAfterAction(String folderId, String transferId, int accept, ArrayList<String> toDepartmentIds) throws Exception {
		List<TransferInsertVO> transfers  = new ArrayList<TransferInsertVO>();
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			TransferDAO dao = new TransferDAO(db);
			
			Transfer transfer = new Transfer(transferId);
			if(toDepartmentIds.size() > 0) {
				for(int i=0; i < toDepartmentIds.size(); i++) {
					String toDepartmentId = toDepartmentIds.get(i).replaceAll("/", "");
					
					TransferInsertVO theVO = new TransferInsertVO();
					
					RoleAPI userDept = new RoleAPI(Long.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
					RoleAPI toDept = new RoleAPI(Long.valueOf(toDepartmentId));
					
					theVO.setFOLDER_ID(Integer.valueOf(folderId));
					theVO.setPARENT_TRANSFER(transferId);
					
					theVO.setIS_ELECTRONIC("0");
					theVO.setACCEPT_ORIGINAL(0);
					theVO.setHIJRI_YEAR(transfer.getIntAttribute("HIJRI_YEAR", 0));
					theVO.setTRANSFER_FOLLOWUP(transfer.getStringAttribute("TRANSFER_FOLLOWUP", ""));
					
					DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
					Calendar cal = Calendar.getInstance();
					Date sysdate = new Date(cal.getTimeInMillis());
					String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
					theVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
					theVO.setTRANSFER_HIJRI_DATE(hijri_date);
					theVO.setIS_NEW("1");
					theVO.setACCEPTED(1);
					theVO.setTRANSFER_STATUS("Inbox");
					theVO.setTRANSFER_TYPE("TO");
					theVO.setTRANSFER_SUBJECT(transfer.getStringAttribute("TRANSFER_SUBJECT", ""));
					theVO.setTRANSFER_PURPOSE(transfer.getStringAttribute("TRANSFER_PURPOSE", ""));
					theVO.setTRANSFER_PRIORITY(transfer.getStringAttribute("TRANSFER_PRIORITY", ""));
					theVO.setISCONTACT(0);
					
					theVO.setTRANSFER_FROM(transfer.getStringAttribute("TRANSFER_FROM", ""));
					theVO.setTRANSFER_FROM_ID(transfer.getIntAttribute("TRANSFER_FROM_ID", 0));
					
					theVO.setTRANSFER_FROM_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
					theVO.setTRANSFER_FROM_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
					theVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(userDept.getRole().getsRoleBranchID()+""));
					
					theVO.setTRANSFER_TO_DEPT(toDept.getRole().getRoleName());
					theVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf(toDepartmentId));
					theVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf(toDept.getRole().getsRoleBranchID()+""));
					
					theVO.setTRANSFER_BY(transfer.getStringAttribute("TRANSFER_BY", ""));
					
					theVO.setISEXTERNAL(0);
					
					if(accept == 1) {
						theVO.setWORKFLOW_ACCEPTED(1);
					}
					else {
						theVO.setWORKFLOW_REJECTED(1);
					}
					theVO.setWORKFLOW_ACTION_BY(Integer.valueOf(CurrentCTSPreferences.getCtsUserId()));
					
					transfers.add(theVO);
				}
			}
			else {
				TransferInsertVO theVO = new TransferInsertVO();
				
				RoleAPI userDept = new RoleAPI(Long.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
				
				theVO.setFOLDER_ID(Integer.valueOf(folderId));
				theVO.setPARENT_TRANSFER(transferId);
				
				theVO.setIS_ELECTRONIC("0");
				theVO.setACCEPT_ORIGINAL(0);
				theVO.setHIJRI_YEAR(transfer.getIntAttribute("HIJRI_YEAR", 0));
				theVO.setTRANSFER_FOLLOWUP(transfer.getStringAttribute("TRANSFER_FOLLOWUP", ""));
				
				DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
				Calendar cal = Calendar.getInstance();
				Date sysdate = new Date(cal.getTimeInMillis());
				String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
				theVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
				theVO.setTRANSFER_HIJRI_DATE(hijri_date);
				theVO.setIS_NEW("1");
				theVO.setACCEPTED(1);
				theVO.setTRANSFER_STATUS("Inbox");
				theVO.setTRANSFER_TYPE("TO");
				theVO.setTRANSFER_SUBJECT(transfer.getStringAttribute("TRANSFER_SUBJECT", ""));
				theVO.setTRANSFER_PURPOSE(transfer.getStringAttribute("TRANSFER_PURPOSE", ""));
				theVO.setTRANSFER_PRIORITY(transfer.getStringAttribute("TRANSFER_PRIORITY", ""));
				theVO.setISCONTACT(1);
				
				theVO.setTRANSFER_FROM(CurrentCTSPreferences.getCtsUser());
				theVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentCTSPreferences.getCtsUserId()));
				HashMap<String, String> transferFromData = new HashMap<>();
				SqlTool.selectOneRecordToMap("CTS", "select TRANSFER_FROM, TRANSFER_FROM_ID from cts_transfer where folder_id = " + folderId + " and parent_transfer is null", transferFromData);
				theVO.setTRANSFER_TO(transferFromData.get("TRANSFER_FROM"));
				theVO.setTRANSFER_TO_ID(transferFromData.get("TRANSFER_FROM_ID"));
				
				theVO.setTRANSFER_FROM_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
				theVO.setTRANSFER_FROM_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
				theVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(userDept.getRole().getsRoleBranchID()+""));
				
				theVO.setTRANSFER_TO_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
				theVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
				theVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf(userDept.getRole().getsRoleBranchID()+""));
				
				theVO.setTRANSFER_BY(CurrentCTSPreferences.getCtsUser());
				
				theVO.setISEXTERNAL(0);
				
				if(accept == 1) {
					theVO.setWORKFLOW_ACCEPTED(1);
				}
				else {
					theVO.setWORKFLOW_REJECTED(1);
				}
				theVO.setWORKFLOW_ACTION_BY(Integer.valueOf(CurrentCTSPreferences.getCtsUserId()));
				
				transfers.add(theVO);
			}
			
			dao.createTransfers(transfers, "false", null);
		} catch (Exception e) {
			db.getConnection().rollback();
			e.printStackTrace();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}
}
