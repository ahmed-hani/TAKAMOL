package ects.srv.util;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.select.Elements;

import com.aspose.words.DocumentBuilder;
import com.google.common.base.Strings;

import ects.cls.bo.correspondence.CorrespondenceBO;
import es.cls.constants.CtsStaticData;
import es.cls.constants.LookupBean;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.list.ESList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.AddressBookVO;
import es.cls.ctsc.LinkVO;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import net.sourceforge.barbecue.Barcode;
import net.sourceforge.barbecue.BarcodeFactory;
import net.sourceforge.barbecue.BarcodeImageHandler;
import v441.org.apache.http.HttpResponse;
import v441.org.apache.http.client.HttpClient;
import v441.org.apache.http.client.config.RequestConfig;
import v441.org.apache.http.client.methods.HttpPost;
import v441.org.apache.http.entity.StringEntity;
import v441.org.apache.http.impl.client.HttpClientBuilder;

public class Utility {

	
	public JSONObject populateForm(JSONObject objInput) throws Exception{
		
		JSONObject returnObj=new JSONObject();
		
		String mainSection ="";
		String extraSection="";
		String linksSection="";
		String physAttachmentssection="";
		String folderView="";
		String dkey="";
		String documentCategory="";
		String viewMode="";
		
		if (objInput.has("mainsection")) {
			mainSection = objInput.getString("mainsection");
		}
		if (objInput.has("extrasection")) {
			extraSection = objInput.getString("extrasection");
		}

		if (objInput.has("linkssection")) {
			linksSection = objInput.getString("linkssection");
		}

		if (objInput.has("physAttachmentssection")) {
			physAttachmentssection = objInput.getString("physAttachmentssection");
		}
		if (objInput.has("folderView")) {
			folderView = objInput.getString("folderView");
		}
		if (objInput.has("dkey")) {
			dkey = objInput.getString("dkey");
		}

		if (objInput.has("category")) {
			documentCategory = objInput.getString("category");
		}

		if (objInput.has("ViewMode")) {
			viewMode = objInput.getString("ViewMode");
		}
		
		String[] mainSectionArr = mainSection.split("_");
		TableDesc mainTableDesc;
		if (StringUtils.isEmpty(folderView)) {
			mainTableDesc = new TableDesc(mainSectionArr[0]);
		} else {
			mainTableDesc = new TableDesc("CTS", folderView);
		}
    	
        JSONObject existingMetadata = new JSONObject();
        JSONArray existingLinks = null;
        JSONArray existingAttachments = null;
        JSONArray existingPersons = null;
        JSONArray existingCases = null;
        CorrespondenceBO correspondenceManager = new CorrespondenceBO();
        
        String transferId = "";
        if(StringUtils.isEmpty(dkey))
        {
        	// Insert mode
        	String tableName = mainTableDesc.getDBTable();
        	if(tableName.equalsIgnoreCase("CSFOLDER"))
        	{
        		// Create draft document
            	HashMap<String, String> htfolderdata = new HashMap<String, String>();
    			htfolderdata.put("TYPE", documentCategory);

    			String roleName = CurrentCTSPreferences.getUserDepartement();
    			RoleAPI rapi = new RoleAPI(roleName);
    			String orgId = String.valueOf(rapi.getRole().getRoleID());
    			if ((orgId != null) && (orgId.length() > 0)) {
    				if (documentCategory.equalsIgnoreCase("incoming")) {
    					 htfolderdata.put("TARGET_NAME", roleName);
    					 htfolderdata.put("TARGET", orgId);
    				} else{
    					 if(documentCategory.equalsIgnoreCase("internal"))
    					 {
    						 htfolderdata.put("SOURCE", orgId);
    						 htfolderdata.put("TARGET", orgId);
        					 htfolderdata.put("SOURCE_NAME", roleName);
        					 htfolderdata.put("TARGET_NAME", roleName);
    					 }
    					 else
    					 {
    						 htfolderdata.put("SOURCE", orgId);
    						 htfolderdata.put("SOURCE_NAME", roleName);
    					 }
    				}
    				
    				Calendar cal = Calendar.getInstance();
    				SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    				
    				String gregorianDate = dateFormat.format(cal.getTime());
    				String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
    				htfolderdata.put("CREATION_DATE", gregorianDate);
    				htfolderdata.put("RECEIVE_DATE", gregorianDate);
    				htfolderdata.put("FOLDER_DUEDATE", gregorianDate);
    				htfolderdata.put("CREATION_DATE_HIJRI", hijriDate);
    				htfolderdata.put("CREATED_BY", CurrentCTSPreferences.getCtsUser());
    				htfolderdata.put("STATUS", "Created");
    				
    				if(objInput.has("TEMPLATE_VIEW"))
    				{
    					htfolderdata.put("TEMPLATE_VIEW", objInput.getString("TEMPLATE_VIEW"));
    				}
    				
    				if(objInput.has("DOCUMENT_CATEGORY_ID"))
    				{
    					htfolderdata.put("DOCUMENT_CATEGORY_ID", objInput.getString("DOCUMENT_CATEGORY_ID"));
    				}
    				
    				JSONObject documentMetadata = correspondenceManager.createDraftCorrespondence(htfolderdata);
    				dkey = documentMetadata.getString("documentId");
    				transferId = documentMetadata.getString("transferId");
    				
    				existingMetadata = new JSONObject(htfolderdata);
    			}
        	}
        }
        else
        {
        	Collection<String> mainSectionFields = mainTableDesc.getAllFieldsCollection();
        	Iterator<String> iterator = mainSectionFields.iterator();
        	StringBuilder updateColumns = new StringBuilder();
			while (iterator.hasNext()) {
				String columnName = iterator.next();
				if (mainTableDesc.isUpdatable(columnName)) {
					if(updateColumns.length() > 0)
					{
						updateColumns.append(",");
					}
					updateColumns.append(columnName);
				}
			}
			
			if(mainTableDesc.getDBTable().equalsIgnoreCase("CSFOLDER"))
			{
				// Edit mode
            	JSONObject existingDocument = correspondenceManager.loadDocument(dkey, updateColumns.toString());
            	existingMetadata = existingDocument.getJSONObject("metadata");
            	
            	if (objInput.has("transferId")) {
            		transferId = objInput.getString("transferId");
        		}
            	
            	existingLinks = existingDocument.getJSONArray("links");
            	existingAttachments = existingDocument.getJSONArray("attachments");
            	existingPersons = existingDocument.getJSONArray("persons");
            	existingCases = existingDocument.getJSONArray("cases");
			}
			else
			{
				existingMetadata = correspondenceManager.loadRecord(dkey, mainTableDesc.getDBTable(), mainTableDesc.getDBName(), updateColumns.toString());
			}
        }
        
        Map<String, String> sections = new HashMap<String,String>();
        sections.put("main-section", mainSection);
        sections.put("extra-section", extraSection);
        sections.put("links-section", linksSection);
        sections.put("physAttachments-section", physAttachmentssection);
        
    	JSONObject fieldGroups = new JSONObject();
        for(Entry<String, String> sectionsEntry : sections.entrySet())
        {
        	String sectionName = sectionsEntry.getKey();
        	String sectionValue = sectionsEntry.getValue();
        	
        	if(!StringUtils.isEmpty(sectionValue) )
        	{
        		TableDesc tableDesc =null;
        		String requestedGroup = "";
        		if(sectionName.equals("main-section") && !StringUtils.isEmpty(folderView)){
        			tableDesc = new TableDesc("CTS",folderView);
        		}else{
        			String[] sectionIdSplit = sectionValue.split("_");
            		String sectionId = sectionIdSplit[0];
            		
            		if(sectionIdSplit.length == 2)
            		{
            			requestedGroup = sectionIdSplit[1];
            		}
					tableDesc = new TableDesc(sectionId);
        		}
        	
            	Hashtable<String, Hashtable<String, String>> fields = tableDesc.getFields();
            	for(Entry<String, Hashtable<String, String>> entry : fields.entrySet())
            	{
            		String fieldName = entry.getKey();
            		
            		Hashtable<String, String> fieldProperties = entry.getValue();
            		String isUpdatable = fieldProperties.get("update");
            		
            		if(isUpdatable.equalsIgnoreCase("checked"))
            		{
            			JSONObject field = new JSONObject();
            			
            			String groupName = fieldProperties.get("group");
            			if(StringUtils.isNotEmpty(requestedGroup) && !requestedGroup.equalsIgnoreCase(groupName))
            			{
            				continue;
            			}
            			
                		String isMandatory = fieldProperties.get("mandatory");
                		String label = fieldProperties.get("desc");
                		
                		String fieldType = tableDesc.getFieldProp(fieldName, "formType", "");
                		String controlType = fieldProperties.get("control");
                		
                		JSONArray groupItems = new JSONArray();
                		if(fieldGroups.has(sectionName))
                		{
                			groupItems = fieldGroups.getJSONArray(sectionName);
                		}
                		
                		String loadValues = "";
                		boolean isCombo = false;
                		boolean isLinkTable = false;
                		if(fieldType.equalsIgnoreCase("ES_HIDDEN") && controlType.length() > 0 && !controlType.startsWith("session"))
                		{
                			JSONObject obj = new JSONObject();
                			obj.put("fieldName", fieldName);
                			
                			prepareControlFormObj(obj,controlType,viewMode);
                			
                			JSONObject controlObj = new JSONObject();
                			String type = controlType;
                			
                			boolean isAutoComplete = controlType.startsWith("link") && obj.has("TemplateType") && String.valueOf(obj.get("TemplateType")).equalsIgnoreCase("autocomplete");
                			if(isAutoComplete)
                			{
                				fieldType = "ES_Combo";
                				isCombo = true;
                				String dbName = String.valueOf(obj.get("DBName"));
                    			String tableName = String.valueOf(obj.get("TableName"));
                    			String idField = String.valueOf(obj.get("ReturnField"));
                    			String srcFields = String.valueOf(obj.get("SrcFields"));
                    			if(srcFields.contains("${se.ctsUserLanguageForm}")) {
                    				srcFields = srcFields.replace("${se.ctsUserLanguageForm}", CurrentESSession.getAttributeString("ctsUserLanguageForm", ""));
                        		}
                        		if(srcFields.contains("${se.ctsUserLanguage}")) {
                        			srcFields = srcFields.replace("${se.ctsUserLanguage}", CurrentESSession.getAttributeString("ctsUserLanguage", ""));
                        		}
                    			String textField = srcFields;
//                    			String textField = String.valueOf(obj.get("SrcFields"));
//                    			textField = textField.replace("${se.language1}", CurrentESSession.getAttributeString("language1", "ar"))
//            							.replace("${se.language2}", CurrentESSession.getAttributeString("language2", "_AR"));
                    			type = "autocomplete";
                    			
                    			if(obj.has("filterOption"))
                    			{
                    				String filterOption = String.valueOf(obj.get("filterOption"));
                    				controlObj.put("filter", filterOption);
                    			}
                    			if(folderView.equalsIgnoreCase("CTS_ADVANCED_SEARCH_CRITERIA")) {
                        			controlObj.put("param1", dbName);
                        			controlObj.put("param2", tableName);
                    			}else {
                        			controlObj.put("DBName", dbName);
                        			controlObj.put("TableName", tableName);
                    			}
                    			controlObj.put("IdField", idField);
                    			controlObj.put("TextField", textField);
                    			
                    			if(obj.has("SendingRules") && String.valueOf(obj.get("SendingRules")).equalsIgnoreCase("true"))
                    			{
                    				controlObj.put("SendingRules", "true");
                    			}
                    			
                    			
                    			if(obj.has("Multiple") && String.valueOf(obj.get("Multiple")).equalsIgnoreCase("true"))
                    			{
                    				controlObj.put("multiple", true);
                    			}
                    			
                    			if(obj.has("values"))
            					{
            						field.put("values", obj.get("values"));
            					}
                			}
                			else
                			{
                				if(controlType.startsWith("list") || controlType.startsWith("cts_prioritylist") || controlType.startsWith("link"))
                				{
                					controlObj.put("values", String.valueOf(obj.get("values")));
                					if(obj.has("extraAttributes"))
                					{
                						controlObj.put("extraAttributes", String.valueOf(obj.get("extraAttributes")));
                					}
                					
                					if(obj.has("default"))
                					{
                						controlObj.put("defaultValue", obj.get("default"));
                					}
                					type = "combo";
                					fieldType = "ES_Combo";
                				}
                				else
                				{
                					if(controlType.startsWith("cts_date"))
                    				{
                    					controlObj.put("values", String.valueOf(obj.get("values")));
                    					fieldType = "ES_Date";
                    				}
                					else
                    				{
                    					if(controlType.startsWith("cts_htmlEditor"))
                        				{
                    						if(obj.has("values"))
                    						{
                    							JSONObject values = (JSONObject)obj.get("values");
                    							if(values.has("LINK_TABLE"))
                    							{
                    								isLinkTable = true;
                    							}
                    							controlObj.put("values", String.valueOf(values));
                    						}
                        					fieldType = "ES_HTMLEditor";
                        				}
                    					else
                    					{
                    						if(controlType.startsWith("cts_filingplan"))
                    						{
                    							fieldType = "ES_Filingplan";
                    						}
                    					}
                    				}
                				}
                			}
                			
                			controlObj.put("Type", type);
                			
                			field.put("controlObj", controlObj);
                		}
                		else
                		{
                			if(fieldType.equalsIgnoreCase("ES_HIDDEN"))
                			{
                				// hidden input
                				field.put("ishidden", true);
                				fieldType = "ES_Hidden";
                				if(controlType.startsWith("session"))
                				{
                					String [] session = controlType.split(":");
                					
                					JSONObject valueObj = new JSONObject();
                        			valueObj.put("value", CurrentESSession.getAttributeString(session[1].replace(";", ""), ""));
                        			field.put("values", valueObj);
                				}
                			}
                		}
                		
                		if(controlType.contains("readonly:mode=ALL"))
                		{
                			field.put("readonly", true);
                		}
                		
                		if(sectionName.equalsIgnoreCase("main-section") || sectionName.equalsIgnoreCase("extra-section"))
                		{
                			if(existingMetadata.has(fieldName))
                			{
                				if(existingMetadata.get(fieldName) != null && !existingMetadata.get(fieldName).equals("null"))
                				{
                					String value = String.valueOf(existingMetadata.get(fieldName));
                					value = value.replaceAll("'", "\"");//sss
                    				if(!isCombo)
                    				{
                            			if(isLinkTable)
                            			{
                            				JSONObject controlObj = field.getJSONObject("controlObj");
                            				JSONObject valuesObj = new JSONObject(controlObj.getString("values"));
                            				
                            				String linkTable = valuesObj.getString("LINK_TABLE");
                							String dbName = valuesObj.getString("DBNAME");
                							String valueField = valuesObj.getString("VALUE");
                							String key = valuesObj.getString("KEY");
                							
                							value =SqlTool.selectOneString(dbName, "select " + valueField + " from " + linkTable + " where " + key + " = " + dkey);
                							if(value==null){
                								value="";
                							}
                							value = value.replaceAll("'", "\"");
                            			}
                            			
                            			JSONObject valueObj = new JSONObject();
                            			if("RECIPIENT_ENTITIES".equals(fieldName))
                            			{
                            				int i = value.indexOf("style=\"");
                            				while (i > 0)
                            				{
                            					int endOf  = value.indexOf("\"", i+7);
                            					value = value.replace(value.substring(i, endOf+1), "") ;
                            					i = value.indexOf("style=\"");
                            				}
                            			}
                            			valueObj.put("value", value);
                            			
                            			field.put("values", valueObj);
                    				}
                    				else
                    				{
                    					if(StringUtils.isNotEmpty(value))
                    					{
                    						JSONObject controlObj = field.getJSONObject("controlObj");
                            				
                            				String dbName = String.valueOf(controlObj.get("DBName"));
                            				String tableName = String.valueOf(controlObj.get("TableName"));
                            				String textField = String.valueOf(controlObj.get("TextField"));
                            				String idField = String.valueOf(controlObj.get("IdField"));

                            				JSONArray valuesJsonArr = new JSONArray();

                            				String[] valueArr = value.split(",");
                            				for(String valueElement : valueArr)
                            				{
                            					String text = SqlTool.selectOneString(dbName, "select " + textField + " from " + tableName + " where "+idField+" = " + valueElement);
                            					
                            					JSONObject valueItem = new JSONObject();
                            					valueItem.put("value", valueElement);
                            					valueItem.put("text", text);
                            					
                            					valuesJsonArr.put(valueItem);
                            				}
                            				
                            				field.put("values", valuesJsonArr);
                    					}
                    				}
                				}
                			}
                		}
                		
                		if((fieldType.equalsIgnoreCase("ES_TextArea") || fieldType.equalsIgnoreCase("ES_TextBox")) && controlType.length() > 0) {
                			JSONObject obj = new JSONObject();
                			prepareControlFormObj(obj,controlType,viewMode);
                			if(obj.has("default"))
                				field.put("values", obj.get("default"));
                		}
                		
            			field.put("code", fieldName);
            			field.put("fieldType", fieldType);
            			field.put("loadValues", loadValues);
            			field.put("isMandatory", (isMandatory.equalsIgnoreCase("checked") ? "true" : "false"));
            			field.put("description", clsStaticData.transKeyWord(label, CurrentESSession.getPreferedUserLanguage()));
            			
            			if(controlType.contains("maxLength")) {
            				JSONObject obj = new JSONObject();
                			prepareControlFormObj(obj,controlType,viewMode);
                			field.put("maxLength", obj.get("maxLength"));
                		}
            			 
            			if(controlType.contains("onchange="))
                		{
                			String onchangeFunctionBlock = controlType.substring(controlType.indexOf("onchange="));
                			if(onchangeFunctionBlock.indexOf(";")!= -1)
                			{
                				String onChangeFunction = onchangeFunctionBlock.substring(onchangeFunctionBlock.indexOf("=") + 1, onchangeFunctionBlock.indexOf(";"));
                				field.put("onchange", onChangeFunction);
                			}
                		}
            			
            			int order = Integer.parseInt(fieldProperties.get("order"));
            			groupItems.put(order, field);
            			fieldGroups.put(sectionName, groupItems);
            		}
            	}
        	}
    	}
    	
		
        returnObj.put("existingLinks", existingLinks);
        returnObj.put("existingAttachments", existingAttachments);
        returnObj.put("existingPersons", existingPersons);
        returnObj.put("existingCases", existingCases);
        returnObj.put("dkey", dkey);
        returnObj.put("transferId", transferId);
        returnObj.put("sections", fieldGroups.toString());
		
		return returnObj;
	}  
	
	
	
    private void prepareControlFormObj(JSONObject obj , String strctrl, String ViewMode) throws Exception
    {
    	strctrl = strctrl.replace("\"", "");
		if(strctrl.contains("readonly"))
		{
			String rdO 		= strctrl.substring(strctrl.indexOf("readonly"));
			String[] lrdO 	= null;
				
			if(rdO.indexOf(";")!= -1)
			{
				lrdO = rdO.substring(rdO.indexOf("readonly"),rdO.indexOf(";")).split(":");
			}
			else
			{
				lrdO = rdO.split(":");
			}
			if(lrdO[1].contains("="))
			{
				if("mode".equalsIgnoreCase(lrdO[1].split("=")[0]))
				{
					if("All".equalsIgnoreCase(lrdO[1].split("=")[1]))
					{
						obj.put("readOnly", "true");
					}
				}
				else if("js".equals(lrdO[1].split("=")[0]))
				{
					
				}
			}
			
		}
		
		if(ViewMode.equalsIgnoreCase("yes")) obj.put("readOnly", "true");
		
		if(strctrl.contains("link"))
		{
			String [] ctrlParam;
			obj.put("ctrltype", "link");
//			obj.put("ctrltype", "Combo");
			
			strctrl			=	strctrl.substring(5,strctrl.length());
			String [] link 	= strctrl.split(";");
			LinkVO theVO  	= new  LinkVO();
			boolean isAutoComplete = false;
			
			for(int k=0; k< link.length ;k++)
			{
				if(link[k].indexOf(":")!=-1)
				{
				 ctrlParam = link[k].split(":");
				}
				else
				{
					ctrlParam  = link[k].split("=", 2);
				}
				
				if("DBName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setDBName(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("SendingRules".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setSendingRules(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}	
				else if("TableName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setTableName(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}	
				else if("SrcFields".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setSrcFields(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}	
				else if("ReturnField".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setReturnField(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("TemplateType".equalsIgnoreCase(ctrlParam[0]))
				{
					if("autocomplete".equalsIgnoreCase(ctrlParam[1]))
					{
						isAutoComplete = true;
					}
					obj.put("TemplateType", ctrlParam[1]);
				}
				else if("Multiple".equalsIgnoreCase(ctrlParam[0]))
				{
					obj.put("Multiple", ctrlParam[1]);
				}
				else if("default".equalsIgnoreCase(ctrlParam[0]))
				{
					if(isAutoComplete)
					{
						getTheLinkCombo(obj,theVO,ctrlParam[1]);
						obj.put("default", obj.get("values"));	
					}
					else
					{
						obj.put("default", ctrlParam[1]);	
					}
					
				}
				else if("SearchFilter".equalsIgnoreCase(ctrlParam[0]))
				{
					//SearchFilter=javascript.ControlLink.getFilterCriterion('DKEY', 'IN', 'PRIORITY');
					String filter 		= ctrlParam[1];
					if(filter.contains("getFilterCriterion"))
					{
						String linkField 	= "";
						String operator 	= "";
						String mainField 	= "";
						
						filter = filter.substring(filter.indexOf("(") + 1);
						filter = filter.substring(0, filter.indexOf(")"));
						
						String[] filterArray 	= filter.split(",");
						JSONObject map 			= new JSONObject();
						
						for (int i = 0; i < filterArray.length; i++) 
						{
							if(i == 0)
							{
								linkField = filterArray[i].replace("'","");
								map.put("linkField", linkField.replace(" ",""));
							}
							else if(i == 1)
							{
								operator = filterArray[i].replace("'","");
								map.put("operator", operator.replace(" ",""));
							}						
							else if(i == 2)
							{
								mainField = filterArray[i].replace("'","");
								map.put("mainField", mainField.replace(" ",""));
							}
						}
						obj.put("filterOption", map);
					}
					else
					{
						 boolean found = true;
						 int intStart = 0;
						  while (found) {
							  int p1 = filter.indexOf("${se.", intStart);
							  int p2 = filter.indexOf("}", p1);
							  if ((p1 > -1) && (p2 > p1)) {
					                String strArg = filter.substring(p1 + 5, p2);
					                String strDef = "";
				                        String strValue = CurrentESSession.getAttributeString(strArg,"");
				                        filter = filter.substring(0, p1) + strValue + filter.substring(p2 + 1);
					                intStart = p1 + 2;
					            }
					            else {
					                found = false;
					            }
						  }
						filter  = filter.replaceAll("@", " ");
						obj.put("filterQuery", filter);
					}
				
				}
			}
			
			if(!obj.get("TemplateType").equals("autocomplete"))
			{
				getTheLinkCombo(obj,theVO,"");
			}
		}
		else if(strctrl.contains("list") && !strctrl.contains("cts_prioritylist"))
		{
			obj.put("ctrltype", "list");
			strctrl			=	strctrl.substring(5,strctrl.length());
			String [] link 	= strctrl.split(";");
			LinkVO theVO  	= new  LinkVO();
			
			for(int k=0; k< link.length ;k++)
			{
				String [] ctrlParam;
				if(link[k].contains("="))
					ctrlParam = link[k].split("=");
				else
					ctrlParam = link[k].split(":");
				if("DBName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setDBName(ctrlParam[1]); 
				}	
				else if("ListName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setListName(ctrlParam[1]);
				}
				else if("default".equalsIgnoreCase(ctrlParam[0]))
				{
					obj.put("default", ctrlParam[1]);
				}
				
			}
			getTheListCombo(obj,theVO);
		}
		else if(strctrl.contains("cts_prioritylist"))
		{
			obj.put("ctrltype", "cts_prioritylist");
			strctrl			= strctrl.substring(17,strctrl.length());
			String [] link 	= strctrl.split(";");
			LinkVO theVO  	= new  LinkVO();
			
			for(int k=0; k< link.length ;k++)
			{
				String [] ctrlParam;
				if(link[k].contains("="))
					ctrlParam = link[k].split("=");
				else
					ctrlParam = link[k].split(":");
				if("DBName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setDBName(ctrlParam[1]); 
				}	
				else if("TableName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setTableName(ctrlParam[1]);
				}
				else if("ValueField".equals(ctrlParam[0]))
				{
					theVO.setValueField(ctrlParam[1]);
				}
				else if("DisplayField".equals(ctrlParam[0]))
				{
					theVO.setDisplayField(ctrlParam[1]);
				}
				else if("FieldToCalculateDateFrom".equals(ctrlParam[0]))
				{
					theVO.setFieldToCalculateDateFrom(ctrlParam[1]);
				}
				else if("DateFieldToAdjust".equals(ctrlParam[0]))
				{
					theVO.setDateFieldToAdjust(ctrlParam[1]);
				}
				else if("HijriDateFieldToAdjust".equals(ctrlParam[0]))
				{
					theVO.setHijriDateFieldToAdjust(ctrlParam[1]);
				}
				else if("default".equalsIgnoreCase(ctrlParam[0]))
				{
					obj.put("default", ctrlParam[1]);
				}
				
			}
			getPriorityList(obj,theVO);
			
		}
		else if(strctrl.contains("cts_addressbook"))
		{
			obj.put("ctrltype", "cts_addressbook");
			strctrl			= strctrl.substring(16,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				map.put(ctrlParam[0], ctrlParam[1]);
				if("IsInternal".equals(ctrlParam[0]))
				{
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("DefaultDepartment".equals(ctrlParam[0]))
				{
					if("true".equals(ctrlParam[1]))
					{
						HashMap InternalMap = new HashMap();
						String defaultDep 	= CurrentESSession.getAttributeString("ctsUserDefaultDepartment", "");
						AddressBookVO theVO = new AddressBookVO();
						theVO.setFieldName(obj.get("name")+"");
						theVO.setValue(defaultDep);
						theVO.setMapopj(obj);
	   	        		if(!StringUtils.isEmpty(defaultDep) && defaultDep!=null && defaultDep!="null")
	   	        		{
	   	        			 InternalMap.put(obj.get("name")+"", theVO);
	   	        			 getInternalStructure(InternalMap);
	   	        		}
					}
				}
				else if("ShowContacts".equals(ctrlParam[0]))
				{
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
			}
			obj.put("values", map);
		}
		else  if(strctrl.contains("cts_date"))
		{
			obj.put("ctrltype", "cts_date");
			strctrl			= strctrl.substring(9,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				if(ctrlParam.length == 2)
				{
					map.put(ctrlParam[0], ctrlParam[1]);
				}
				else
				{
					map.put(ctrlParam[0], "");
				}
			}
			obj.put("values", map);
		}
		else  if(strctrl.contains("cts_htmlEditor"))
		{
			obj.put("ctrltype", "cts_htmlEditor");
			strctrl			= strctrl.substring(15,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				map.put(ctrlParam[0], ctrlParam[1]);
			}
			obj.put("values", map);
		}
		else  if(strctrl.contains("display:"))
		{
			obj.put("ctrltype", "display");
			strctrl			= strctrl.substring(8,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				map.put(ctrlParam[0], ctrlParam[1]);
			}
			obj.put("values", map);
		}
		else if(strctrl.length() == 0 && "ES_Hidden".equals(obj.getString("formType")))
		{
			obj.put("ctrltype", "hidden");
		}
		else if(strctrl.contains("cts_filingplan"))
		{
			obj.put("ctrltype", "cts_filingplan");
		}
		else
		{
			obj.put("ctrltype", "text");
			
			if(strctrl.contains("maxLength"))
			{
				String rdO 		= strctrl.substring(strctrl.indexOf("maxLength"));
				String[] lrdO 	= null;
					
				if(rdO.indexOf(";")!= -1)
				{
					lrdO = rdO.substring(rdO.indexOf("maxLength"), rdO.indexOf(";")).split(":");
				}
				else
				{
					lrdO = rdO.split(":");
				}
				
				obj.put(lrdO[0], lrdO[1]);
			}
			
			if(!strctrl.contains("date") && strctrl.contains("default"))
			{
				String rdO 		= strctrl.substring(strctrl.indexOf("default"));
				String[] lrdO 	= null;
					
				if(rdO.indexOf(";")!= -1)
				{
					lrdO = rdO.substring(rdO.indexOf("default"), rdO.indexOf(";")).split(":");
				}
				else
				{
					lrdO = rdO.split(":");
				}
				JSONObject values = new JSONObject();
				values.put("value", lrdO[1]);
				obj.put(lrdO[0], values);
			}
		}
    }
	
    
    private static void getTheListCombo(JSONObject arr , LinkVO theVO) throws Exception
    {
    		ESList list =  clsStaticData.getList(theVO.getDBName(), theVO.getListName());
    		LinkedHashMap map =  list.getItems();
    		JSONObject obj = new JSONObject();
    		for ( Object key : map.keySet())
        	{ 
    			String value = list.get((String) key).getValue();
    			String label = clsStaticData.transKeyWord(list.get((String) key).getLabel().toString(), CurrentESSession.getAttributeString("language1", "AR"));
    			obj.put(value, label);
        	}
    		arr.put("values", obj);
    }
    
    
    private static void getPriorityList(JSONObject arr , LinkVO theVO) throws Exception
    {
    	JSONObject map = new JSONObject();
		JSONObject extraAttributes = new JSONObject();
		
    	Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
    	if(ctsLookupMap != null && ctsLookupMap.get("PRIORITY") != null)
    	{
    		List<LookupBean> cachedLst = ctsLookupMap.get("PRIORITY");
    		for(LookupBean lookupBean : cachedLst)
    		{
    			
    			map.put(String.valueOf(lookupBean.getId()), "AR".equals(CurrentESSession.getAttributeString("language1", "AR")+"")?lookupBean.getDescriptionAr():lookupBean.getDescriptionEn());
    			
    			JSONObject attributesObj = new JSONObject();
    			attributesObj.put("nbdays", lookupBean.getExtraParams().get("NUMBEROFDAYS"));
    			extraAttributes.put(String.valueOf(lookupBean.getId()), attributesObj);
    		}
    	}
    	else
    	{
    		DBUtil db     = null;
        	ResultSet res = null;
        	try
        	{
        	    db = new DBUtil(theVO.getDBName());
        		StringBuffer sb = new StringBuffer();
        		TableDesc desc = new TableDesc(theVO.getDBName(), theVO.getTableName());
        	    String tableName = desc.getDBTable();
        	    
        	    String SrcFields = theVO.getDisplayField();
        	    if(SrcFields.contains("${se.ctsUserLanguageForm}")) {
        			SrcFields = SrcFields.replace("${se.ctsUserLanguageForm}", CurrentESSession.getAttributeString("ctsUserLanguageForm", ""));
        		}
        		if(SrcFields.contains("${se.ctsUserLanguage}")) {
        			SrcFields = SrcFields.replace("${se.ctsUserLanguage}", CurrentESSession.getAttributeString("ctsUserLanguage", ""));
        		}
        		
//        		sb.append("SELECT ").append(theVO.getValueField()).append(","+theVO.getDisplayField()).append(" ,"+theVO.getFieldToCalculateDateFrom()).append(" from").append(" "+tableName);
        		sb.append("SELECT ").append(theVO.getValueField()).append(","+SrcFields).append(" ,"+theVO.getFieldToCalculateDateFrom()).append(" from").append(" "+tableName);
        		res = db.execQuery(sb.toString());
        		while(res.next())
        		{
//        			map.put(res.getString(theVO.getValueField()), res.getString(theVO.getDisplayField()));
        			map.put(res.getString(theVO.getValueField()), res.getString(SrcFields));
        			
        			JSONObject attributesObj = new JSONObject();
        			attributesObj.put("nbdays", res.getString("NUMBEROFDAYS"));
        			extraAttributes.put(res.getString(theVO.getValueField()), attributesObj);
        		}
        	}
        	finally
        	{
        		DBUtil.close(db);
        		DBUtil.closeRS(res);
        	}
    	}
    	
    	arr.put("values", map);
		arr.put("extraAttributes", extraAttributes);
		arr.put("DateFieldToAdjust", theVO.getDateFieldToAdjust());
		arr.put("HijriDateFieldToAdjust", theVO.getHijriDateFieldToAdjust());
    }
    
    private void getTheLinkCombo(JSONObject arr , LinkVO theVO,String filter) throws Exception
    {
    	String descLang = "";
    	JSONObject map = new JSONObject();
    	String fieldName = arr.getString("fieldName");
    	Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
    	if(ctsLookupMap != null && ctsLookupMap.get(fieldName) != null)
    	{
    		List<LookupBean> cachedLst = ctsLookupMap.get(fieldName);
    		for(LookupBean lookupBean : cachedLst)
    		{
    			if(!filter.equals(""))
    			{
    				descLang = "AR".equals(CurrentESSession.getAttributeString("language1", "AR")+"")?lookupBean.getDescriptionAr():lookupBean.getDescriptionEn();
    				if(!descLang.contains(filter))
    				{
    					continue;
    				}
    			}
//    			map.put(String.valueOf(lookupBean.getId()), lookupBean.getDescriptionAr());
    			map.put(String.valueOf(lookupBean.getId()), "AR".equals(CurrentESSession.getAttributeString("language1", "AR")+"")?lookupBean.getDescriptionAr():lookupBean.getDescriptionEn());
    		}
    	}
    	else
    	{
    		DBUtil db     = null;
        	ResultSet res = null;
        	try
        	{
        	    db = new DBUtil(theVO.getDBName());
        	  
        	    String tableName=theVO.getTableName();
        	    
        		String SrcFields = theVO.getSrcFields();
        		if(SrcFields.contains("${se.ctsUserLanguageForm}")) {
        			SrcFields = SrcFields.replace("${se.ctsUserLanguageForm}", CurrentESSession.getAttributeString("ctsUserLanguageForm", ""));
        		}
        		if(SrcFields.contains("${se.ctsUserLanguage}")) {
        			SrcFields = SrcFields.replace("${se.ctsUserLanguage}", CurrentESSession.getAttributeString("ctsUserLanguage", ""));
        		}
        	    
        	    TableDesc desc = new TableDesc(theVO.getDBName(), theVO.getTableName());
        	    tableName = desc.getDBTable();
        		StringBuffer sb = new StringBuffer();
//        		sb.append("SELECT ").append(theVO.getReturnField()).append(","+theVO.getSrcFields());
        		sb.append("SELECT ").append(theVO.getReturnField()).append(","+SrcFields);
        		sb.append(" from").append(" "+tableName);
        		
        		if(!filter.equals(""))
        			sb.append(" where ").append(" "+theVO.getReturnField() +" = "+filter);
        		
        		res = db.execQuery(sb.toString());
        		while(res.next())
        		{
        			map.put(res.getString(theVO.getReturnField()), res.getString(SrcFields));
//        			map.put(res.getString(theVO.getReturnField()), res.getString(theVO.getSrcFields()));
        		}
        	}
        	finally
        	{
        		DBUtil.close(db);
        		DBUtil.closeRS(res);
        	}
    	}
    	
    	arr.put("values", map);
    }
    
    private void getInternalStructure(HashMap map) throws Exception
    {
    	if(map.size() ==0)
    		return;
    	StringBuffer keyBuffer = new StringBuffer();
    	keyBuffer.append("SELECT DKEY AS KEY , DESCRIPTION_AR AS VALUE FROM CSROLE WHERE DKEY IN ");
    	keyBuffer.append("(");
    	DBUtil dbUtil = null;
    	ResultSet res = null;
    	int cp = 0;
    	for ( Object key : map.keySet())
    	{
    	
    		AddressBookVO theVO = (AddressBookVO) map.get(key);
    		if(cp == 0)
    		{
    			keyBuffer.append(theVO.getValue());
    		}
    		else
    		{
    			keyBuffer.append(",").append(theVO.getValue());
    		}
    		cp++;
    	}
    	keyBuffer.append(")");
    	try
    	{
    		dbUtil = new DBUtil("dPortal");
    		res = dbUtil.execQuery(keyBuffer.toString());
    		JSONObject object = new JSONObject();
    		while(res.next())
    		{
    			String key  = res.getString("KEY");
    			object.put(key, res.getString("VALUE"));
    		}
    		
    		for ( Object a : map.keySet())
	    	{
				AddressBookVO theVO = (AddressBookVO) map.get(a);
				JSONArray arra = new JSONArray();
				JSONObject ob1 = null;
				if(theVO.getValue().contains(","))
				{
					String[] key = theVO.getValue().split(",");
					
					for(int i = 0 ;i < key.length;i++)
					{
						 ob1 = new JSONObject();
						ob1.put("KEY", key[i]);
						ob1.put("VALUE", object.get(key[i]));
						arra.put(ob1);
					}
					theVO.getMapopj().put("filleddata", arra);
				}
				else
				{
					 ob1 = new JSONObject();
					ob1.put("KEY", theVO.getValue());
					ob1.put("VALUE", object.get(theVO.getValue()));
					arra.put(ob1);
					theVO.getMapopj().put("filleddata", arra);
				}
				
	    	}
    	}
    	finally
    	{
    		
    		DBUtil.closeRS(res);
    		DBUtil.close(dbUtil);
    	}
    }
    
    public static void addBookmarkValueToBuilder(DocumentBuilder builder, String name, String val)
    {
    	try
    	{
    		if(!name.equalsIgnoreCase("GENERAL_DEPT_TEXT"))
    		{
    			String language = CurrentESSession.getAttributeString("language1", "AR");
    			if((name.equalsIgnoreCase("BODY") || name.equalsIgnoreCase("RECIPIENT_ENTITIES")) && language.equalsIgnoreCase("AR"))
    			{
    				val = "<div dir='rtl'>" + val + "</div>";
    			}	
    			
    			if("barcode".equalsIgnoreCase(name))
    			{
    				try{
    					File barcodeFile = new File(TmpFile.getTempDirPath()+File.separator+"barcodeGen.jpg");
    					if(!barcodeFile.exists())
    						barcodeFile.createNewFile();
    					//generate barcode
    					Barcode barcode = BarcodeFactory.createCode128(val);
    					barcode.setDrawingText(false);
    					BarcodeImageHandler.savePNG(barcode, barcodeFile);
    					builder.moveToBookmark("BARCODE");
    					builder.insertImage(barcodeFile.getAbsolutePath(),165, 20);
    				}catch(Exception e){
    					e.printStackTrace();
    				}
    				
    			}
    			else if(name.toLowerCase().contains("hijri") && val != null)
    			{
    				String[] parts = val.split("/");
    				if(parts.length>2)
    				{
    					String part1 = parts[0]; 
    					String part2 = parts[1]; 
    					String part3 = parts[2]; 
    					val=part3+"/"+part2+"/"+part1;
    				}
//    				val = replaceCharacters(val);
    				builder.moveToBookmark(name);
    				builder.insertHtml(val,true);
    			}
    			else
    			{
    				if (val != null) 
    				{
    					if(!name.equalsIgnoreCase("RECIPIENT_ENTITIES"))
    					{
    						if(name.equalsIgnoreCase("BODY"))
    						{
    							Document doc = Jsoup.parse(val);
    							
    							Elements elements = doc.body().select("body");
    							Element entry = elements.get(0);
    							entry.attr("dir","rtl");
    						    Elements tags = entry.getAllElements();
    						    for (Element tag : tags) {
    						        for (Node child : tag.childNodes()) {
    						            if (child instanceof TextNode && !((TextNode) child).isBlank()) {
    						                TextNode childNode = (TextNode) child;
//    						                childNode.text(replaceCharacters(childNode.text()));
    						            }
    						        }
    						    }
    						    
    						    // Add borders to table tag
    						    Elements tableElements = doc.body().select("table");
    						    if(tableElements.size() > 0)
    						    {
    						    	for(Element tableElement : tableElements)
    						    	{
    						    		tableElement.attr("style", tableElement.attr("style") + "border: 1px solid; border-collapse: collapse;");
    						    	}
    						    }
    							
    							// Add borders to td tag
    						    Elements tdElements = doc.body().select("td");
    						    if(tdElements.size() > 0)
    						    {
    						    	for (Element tdElem : tdElements) {
        						    	tdElem.attr("style", tdElem.attr("style") + "border: 1px solid; border-collapse: collapse;");
        						    }
    						    }
    							val = doc.toString();
    						}
    						else
    						{
//    							val = replaceCharacters(val);
    						}
    					}
    					else
    					{
    						val = "<div dir='rtl'>" + val + "</div>";
    					}
    					
    					builder.moveToBookmark(name);
    					builder.insertHtml(val,true);
    				}
    			}
    		}
    		else
    		{
    			JSONObject generalDeptObj = CurrentCTSPreferences.getGeneralDeptOfCurrentDept();
    			String generalDeptText = generalDeptObj.getString("description");
    			
    			builder.moveToBookmark(name);
    			builder.insertHtml(generalDeptText,true);
    		}
    	}
    	catch(Exception ex)
    	{
    		ex.printStackTrace();
    	}
    }
    
    public static StringBuilder generateCheckPermissionQuery(String docId, String token) throws Exception
    {
    	StringBuilder sb  = new StringBuilder();
		sb.append("select dkey From csfolder where dkey = " + docId + " and (");
			
		String searchAllBranch = CurrentESSession.getAttributeString(CurrentCTSPreferences.SEARCH_ALL_BRANCH, "false");
		if (searchAllBranch != null && "true".equalsIgnoreCase(searchAllBranch)) {
			String branchId = (String) CurrentESSession.getAttribute("branch_id");
			sb.append("(dkey in (select folder_id from cts_transfer where folder_id = " + docId + " and (transfer_from_branch_id = "+branchId+" OR transfer_to_branch_id = "+branchId+")))");
		}
		else
		{
			JSONArray deps = CTSTransferEntity.getAllRolesByUserCode(token);
			List<String> depsLst = new ArrayList<String>();
			for (int i = 0; i < deps.length(); i++) {
				JSONObject dep = (JSONObject) deps.get(i);
				String depName = dep.getString("RoleKey");
				depsLst.add("'" + depName + "'");
			}

			String depCommSep = StringUtils.join(depsLst, ',');
			sb.append(" (dkey in (select folder_id from cts_transfer where folder_id = " + docId);
			sb.append(" and (transfer_from_dept in (" + depCommSep + ") or transfer_to_dept in (" + depCommSep + "))))");
			
			String searchDepts = CurrentESSession.getAttributeString("ctsUserSearchDepart", "");
			if(org.apache.commons.lang.StringUtils.isNotEmpty(searchDepts) && !searchDepts.equalsIgnoreCase("' '"))
			{
				sb.append(" OR (dkey in (select folder_id from cts_transfer where folder_id = " + docId + " and (transfer_from_dept in ("+searchDepts+") or transfer_to_dept in ("+searchDepts+"))))");
			}
			
			String searchAllGenDept = CurrentESSession.getAttributeString(CurrentCTSPreferences.SEARCH_ALL_GEN_DEPT, "false");
			if(searchAllGenDept.equalsIgnoreCase("true"))
			{
				try
				{
					JSONObject genDeptObj = CurrentCTSPreferences.getGeneralDeptOfCurrentDept();
					String genDeptCode = genDeptObj.getString("code");
					if(!genDeptCode.isEmpty())
					{
						sb.append(" OR (dkey in (select folder_id from cts_transfer where folder_id = " + docId + " and (transfer_from_dept in (select ROLE_NAME from cts_role_org START WITH ROLE_NAME = '"+genDeptCode+"' CONNECT BY PRIOR ROLE_NAME = PARENT_ROLE) "
								+ " OR transfer_to_dept in (select ROLE_NAME from cts_role_org START WITH ROLE_NAME = '"+genDeptCode+"' CONNECT BY PRIOR ROLE_NAME = PARENT_ROLE))))");
					}
				}
				catch(Exception ex)
				{
					ex.printStackTrace();
				}
			}
		}
		sb.append(" )");
		
		return sb;
    }
    
    private static String replaceCharacters(String param){
    	
    	StringBuilder result = new StringBuilder();
    	String[] words = param.split("\\s+");
    	for (int i = 0; i < words.length; i++) {
    		
    		String word = words[i];
    		String regex = "[\\d/\\\\همس]+";
    		if(word.matches(regex))
    		{
    			word = word.replaceAll("0","\\\u0660").replaceAll("1","\\\u0661").replaceAll("2","\\\u0662")
    					.replaceAll("3","\\\u0663").replaceAll("4","\\\u0664").replaceAll("5","\\\u0665")
    					.replaceAll("6","\\\u0666").replaceAll("7","\\\u0667").replaceAll("8","\\\u0668")
    					.replaceAll("9","\\\u0669");
    		}
    		
    		result.append(word);
    		result.append(" ");
    	}
    	
    	return result.toString();
	}
    
	public static String convertToEnglishDigits(String value) {
		String newValue ="";
		if(value!=null){
		 newValue = value.replace("\u0661", "\u0031").replace("\u0662", "\u0032").replace("\u0663", "\u0033").replace("\u0664", "\u0034")
				.replace("\u0665", "\u0035").replace("\u0666", "\u0036").replace("\u0667", "\u0037").replace("\u0668", "\u0038").replace("\u0669", "\u0039")
				.replace("\u0660", "\u0030");
		}
		return newValue;
	}
	
	// m3amer set correspondence place
	public static String getCorrespondencePlace(Object transfer) throws Exception 
	{

		String CorresPlace = null;

		String toUser = "";
		String acceptOriginal = "";
		String transferStatus = null;
		String closedById = null;

		if (transfer instanceof JSONObject) {

			JSONObject jsonTransfer = (JSONObject) transfer;
			toUser = jsonTransfer.has("TRANSFER_TO") ? jsonTransfer.getString("TRANSFER_TO") : "";
			acceptOriginal = jsonTransfer.has("ACCEPT_ORIGINAL") ? jsonTransfer.getString("ACCEPT_ORIGINAL") : "";
			transferStatus = jsonTransfer.has("TRANSFER_STATUS") ? jsonTransfer.getString("TRANSFER_STATUS") : null;
			closedById = jsonTransfer.has("CLOSEDBY_ID") && !jsonTransfer.getString("CLOSEDBY_ID").isEmpty()? jsonTransfer.getString("CLOSEDBY_ID") : null;
		
		}else if(transfer instanceof Transfer){
			
			Transfer transferObj = (Transfer) transfer;
			toUser = !transferObj.getToUser().isEmpty() ? transferObj.getToUser() : "";
			acceptOriginal = (String) transferObj.getAttributes().get("ACCEPT_ORIGINAL") ;
			transferStatus = !transferObj.getStatus().isEmpty() ? transferObj.getStatus() : null;
			closedById = ((String) transferObj.getAttributes().get("CLOSEDBY_ID")).isEmpty()?null: (String) transferObj.getAttributes().get("CLOSEDBY_ID");
		}

		if (transferStatus != null) {

			if (transferStatus.equalsIgnoreCase("Withdrawn")) {

				CorresPlace = "WITHDRAWN";

			} else if (transferStatus.equalsIgnoreCase("Closed")) {
				
				if (closedById == null || closedById.equalsIgnoreCase("0")) {
					CorresPlace = "SENT_PLACE";
				} else {
					CorresPlace = "CLOSED_PLACE";
				}
		
			} else if (transferStatus.equalsIgnoreCase("Created")) {
			
				CorresPlace = "DRAFT_PLACE";
			
			} else if (transferStatus.equalsIgnoreCase("Inbox")) {
				
				if (acceptOriginal != null && (acceptOriginal.equalsIgnoreCase("1") || acceptOriginal.equalsIgnoreCase("true"))) {
					CorresPlace = "ATTACHED_PLACE";
				} else {

					if (toUser != null && !toUser.isEmpty()) {
						CorresPlace = "MYINBOX_PLACE";
					} else {
						CorresPlace = "DEPTINBOX_PLACE";
					}
				}
			}
		} else {

			CorresPlace = "UNDEFINED";
		}

		return clsStaticData.transKeyWord(CorresPlace, CurrentESSession.getAttributeString("language1", "AR"));
	}
	
	
	
	public void sendSMSOld(String text, JSONArray ToNumber)
	{
			CTSCService ctscService = null;
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String urlService = ctscService.getParam("URLWEBSERVICESMS").getValue();
			String username = ctscService.getParam("Username_Credentials").getValue();
			String password = ctscService.getParam("Password_Credentials").getValue();
			JSONObject requestbody = new JSONObject();
			JSONObject Tolist = new JSONObject();

			try {
				requestbody.put("Sender","MOE");
				requestbody.put("IsArabic", true);
				requestbody.put("CheckActivation", false);
				requestbody.put("Text", URLEncoder.encode(text, "UTF-8") );
				Tolist.put("ToNumber",(Object)ToNumber);
				requestbody.put("ToList",Tolist);
				String json = requestbody.toString();
			    HttpPost request = new HttpPost(urlService);
			    StringEntity params = new StringEntity(json);
			    request.addHeader("content-type", "application/json ; charset=UTF-8");
			    request.addHeader("UserName", username);
			    request.addHeader("Password", password);
			    request.setEntity(params);
			    RequestConfig.Builder requestBuilder = RequestConfig.custom();
			    requestBuilder.setConnectTimeout(3000);
			    requestBuilder.setConnectionRequestTimeout(3000);

			    HttpClientBuilder builder = HttpClientBuilder.create();     
			    builder.setDefaultRequestConfig(requestBuilder.build());
			    HttpClient client = builder.build();
			    HttpResponse response = client.execute(request);
			    int statusCode = response.getStatusLine().getStatusCode();  
			    if (statusCode != 200) {
					throw new RuntimeException("Failed : HTTP error code : "
							+ statusCode);
				}
			} 
			catch (Exception ex) 
			{
			     ex.printStackTrace();
			} 
			finally 
			{
//				conn.disconnect();
			}
		
	}
	
	public void sendSMSOther(String text, String ToNumber)
	{
			CTSCService ctscService = null;
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String urlService = ctscService.getParam("URLWEBSERVICESMS").getValue();
			String username = ctscService.getParam("Username_Credentials").getValue();
			String password = ctscService.getParam("Password_Credentials").getValue();
			JSONObject requestbody = new JSONObject();
			System.out.print("\n\n\n\n To Number:  "+ToNumber+ "     text:  "+text);

			try {
				requestbody.put("Sender","UB-TAWASUL");
				requestbody.put("Username", username);
				requestbody.put("Password", password);
				requestbody.put("Text", text);
				requestbody.put("Number",ToNumber);
				String json = requestbody.toString();
			    HttpPost request = new HttpPost(urlService);
			    StringEntity params = new StringEntity(json);
			    request.addHeader("Content-Type", "application/json ; charset=UTF-8");
			    request.addHeader("UserName", username);
			    request.addHeader("Password", password);
			    request.setEntity(params);
			    RequestConfig.Builder requestBuilder = RequestConfig.custom();
			    requestBuilder.setConnectTimeout(3000);
			    requestBuilder.setConnectionRequestTimeout(3000);

			    HttpClientBuilder builder = HttpClientBuilder.create();     
			    builder.setDefaultRequestConfig(requestBuilder.build());
			    HttpClient client = builder.build();
			    HttpResponse response = client.execute(request);
			    int statusCode = response.getStatusLine().getStatusCode();  
			    if (statusCode != 200) {
					throw new RuntimeException("Failed : HTTP error code : "
							+ statusCode);
				}
			} 
			catch (Exception ex) 
			{
			     ex.printStackTrace();
			} 
			finally 
			{
//				conn.disconnect();
			}
		
	}
	
	public  void sendSMS(String text, String ToNumber) throws Exception {
		CTSCService ctscService = null;
		ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String urlService = ctscService.getParam("URLWEBSERVICESMS").getValue();
		String username = ctscService.getParam("Username_Credentials").getValue();
		String password = ctscService.getParam("Password_Credentials").getValue();
		text=URLEncoder.encode(text, "UTF-8");
		URL urlObj = new URL("https://xservices.rich.sa/RiCHClientServiceREST.svc/SendSmsGet?username="+username+"&password="+password
				+ "&Sender=UB-TAWASUL&Text="+text+"&number="+ToNumber );
		
		HttpURLConnection conn = (HttpURLConnection) urlObj.openConnection();
		
		conn.setDoOutput(true);
		conn.setRequestMethod("GET");
		//conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
	//	conn.setRequestProperty("Content-Type", "application/json ; charset=UTF-8");
		conn.setRequestProperty("Accept-Charset", "UTF-8");
		conn.setRequestProperty("Content-Type", "text/html;charset=utf-8");
      System.out.println("RESPONSE SMS \n\n\n\n\n "+conn.getResponseCode() + " " + conn.getResponseMessage());
      conn.disconnect();

	}
	
	// fix preferences -->
		public Boolean saveDefaultDepartment(String usercode, String defaultDepartment) throws SQLException {
			DBUtil db = null;
			PreparedStatement ps = null;
			Boolean ret = false;
			try {
				db = new DBUtil("CTS");
				db.setAutoCommit(false);
				if(!Strings.isNullOrEmpty(usercode) && !Strings.isNullOrEmpty(defaultDepartment)) {
					String sql = "delete from cts_preferences where user_name = ? ";
					ps = db.getConnection().prepareStatement(sql);
					ps.setString(1, usercode);
					ps.execute();
					sql = "insert into cts_preferences (user_name, default_department) values (?, ?)";
					ps = db.getConnection().prepareStatement(sql);
					ps.setString(1, usercode);
					ps.setString(2, defaultDepartment);
					ps.execute();
					ret = true;
					db.commit();
				}
			}catch (Exception e) {
				db.rollback();
				e.printStackTrace();
				// TODO: handle exception
			}finally {
				db.setAutoCommit(true);
				DBUtil.closePrepareStatement(ps);
				DBUtil.close(db);
			}
			return ret;
		}
		public JSONObject getDefaultDepartment(String userId) throws SQLException {
			DBUtil db = null;
			PreparedStatement ps = null;
			ResultSet rs = null;
			JSONObject ret =  null;
			String ctsSchema = "";
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			try {
				ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();	
				ret = new JSONObject();
				db = new DBUtil();
				db.setAutoCommit(false);
				if(!Strings.isNullOrEmpty(userId)) {
					String sql = "select DEFAULT_DEPARTMENT dept " + 
									"from "+ctsSchema+".CTS_PREFERENCES p " + 
									"inner join csrole r " + 
									"on r.name = p.DEFAULT_DEPARTMENT " + 
									"inner join csuser u " + 
									"on u.USERCODE = p.USER_NAME " + 
									"inner join CSUSERROLES ur " + 
									"on ur.userkey = u.dkey and ur.rolekey = r.dkey " + 
									"where ur.ACTIVE in ('true', '1') and r.IS_ACTIVE = 1  " + 
									"and u.dkey = ? and r.name not in ('MMSRole', 'TMSRole', 'Admin') and r.APPNAME not in ( 'ES-DMS')  " ;
					ps = db.getConnection().prepareStatement(sql);
					ps.setInt(1, Integer.parseInt(userId));
					rs = ps.executeQuery();
					if (rs.next()) {
						ret.put("savePreferences", false);
						ret.put("defaultDepartment", rs.getString("dept"));
					}else {
						sql = "select name dept from csrole  " + 
								"where dkey in ( " + 
								"select rolekey  " + 
								"from csuserroles ur " + 
								"inner join csrole r " + 
								"on r.dkey = ur.rolekey " + 
								"where ur.ACTIVE in ('true', '1') " + 
								"and r.IS_ACTIVE = 1 " + 
								"and ur.userkey = ? and r.name not in ('MMSRole', 'TMSRole', 'Admin') and r.APPNAME not in ( 'ES-DMS') " + 
							") " ;
						DBUtil.closeRS(rs);
						DBUtil.closePrepareStatement(ps);
						ps = db.getConnection().prepareStatement(sql);
						ps.setInt(1, Integer.parseInt(userId));
						rs = ps.executeQuery();
						if (rs.next()) {
							ret.put("savePreferences", true);
							ret.put("defaultDepartment", rs.getString("dept"));
						}
					}
				}
			}catch (Exception e) {
				db.rollback();
				e.printStackTrace();
				// TODO: handle exception
			}finally {
				db.setAutoCommit(true);
				DBUtil.closePrepareStatement(ps);
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
			return ret;
		}
		// fix preferences <--
		public static void clearCookies(HttpServletRequest request, HttpServletResponse response) {
			Cookie[] cookies = request.getCookies();
			String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
			if (cookies != null && userCode != null && !userCode.equalsIgnoreCase("")) {
				String userAgent = request.getHeader("User-Agent");
				String session = SqlTool.selectOneString("dPortal","select STATUS from cssession_users where user_code ='" + userCode + "'");
				for (Cookie cookie : cookies) {
					String keytool = "";
					if(cookie.getName().equals("JSESSIONID")) {
						keytool = cookie.getValue() + "__"+userAgent+"__"+userCode; 
					}
					if (null != session && "" != session) {
						if(!keytool.equals(session) && session.contains(cookie.getValue())) {
							cookie.setMaxAge(0);
							cookie.setPath("/");
							response.addCookie(cookie);	
							request.getSession(false).invalidate();
							SqlTool.execute("dPortal", "DELETE FROM CSSESSION_USERS WHERE USER_CODE='"+userCode+"'");
						}else {
							SqlTool.execute("dPortal", "UPDATE CSSESSION_USERS SET STATUS='"+keytool+"' WHERE USER_CODE='"+userCode+"'");
						}
					}else {
						SqlTool.execute("dPortal", "INSERT INTO CSSESSION_USERS (SESSION_ID,STATUS,USER_CODE)VALUES((SELECT COALESCE(MAX(ID)+1, 1) FROM CSSESSION_USERS),'"+keytool+"','"+userCode+"')");
					}
				}
			}
		}
}
