/**
 * 
 */
package es.cls.dms.dbo.utilities;

import java.text.MessageFormat;
import java.util.ArrayList;

import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.MiscTool;

/**
 * @author ara
 *
 */
public class ContentSearchHelper {
	
	String uniqueIdentifier;
	String nodeId;
	String profileCode;
	String profileDescription;
	String profileId;
	String nodeName;
	String tableName;
	ArrayList<String> filteredList;
	String filter;
	String ukFieldName;
	String viewId;
	int index;
	Integer count = 0;
	Double percentage = 0d;
	boolean isRecycleBin = false;
	static final String FILTER_TEMPLATE= "<CRITERIA>"
			+ "<INTRAOPERATOR>OR</INTRAOPERATOR>"
			+ "<CRITERION>"
			+ "<FIELD>{0}</FIELD>"
			+ "<OPERATOR><![CDATA[IN ({1})]]></OPERATOR>"
			+ "<VALUE>"
			+ "<FROM>"
			+ "<REAL><![CDATA[]]></REAL>"
			+ "<VISIBLE><![CDATA[]]></VISIBLE>"
			+ "</FROM>"
			+ "</VALUE>"
			+ "<INTEROPERATOR><![CDATA[AND]]></INTEROPERATOR>"
			+ "</CRITERION>"
			+ "</CRITERIA>";
	
	static final String[] COLOR = {  "#1f77b4", "#aec7e8",
	                                 "#ff7f0e", "#ffbb78",
	                                 "#2ca02c", "#98df8a",
	                                 "#d62728", "#ff9896",
	                                 "#9467bd", "#c5b0d5",
	                                 "#8c564b", "#c49c94",
	                                 "#e377c2", "#f7b6d2",
	                                 "#7f7f7f", "#c7c7c7",
	                                 "#bcbd22", "#dbdb8d",
	                                 "#17becf", "#9edae5",
	                                 "#393b79", "#5254a3", "#6b6ecf", "#9c9ede",
	                                 "#637939", "#8ca252", "#b5cf6b", "#cedb9c",
	                                 "#8c6d31", "#bd9e39", "#e7ba52", "#e7cb94",
	                                 "#843c39", "#ad494a", "#d6616b", "#e7969c",
	                                 "#7b4173", "#a55194", "#ce6dbd", "#de9ed6",
	                                 "#3182bd", "#6baed6", "#9ecae1", "#c6dbef",
	                                 "#e6550d", "#fd8d3c", "#fdae6b", "#fdd0a2",
	                                 "#31a354", "#74c476", "#a1d99b", "#c7e9c0",
	                                 "#756bb1", "#9e9ac8", "#bcbddc", "#dadaeb",
	                                 "#636363", "#969696", "#bdbdbd", "#d9d9d9",
	                                 "#1f77b4", "#ff7f0e", "#2ca02c", "#d62728", "#9467bd",
	                                 "#8c564b", "#e377c2", "#7f7f7f", "#bcbd22", "#17becf"
	                                 };

	public ContentSearchHelper(String uniqueIdentifier, String nodeId, String profileCode, String profileDescription,
			String nodeName, String filter) {
		super();
		filteredList = new ArrayList<String>();
		this.uniqueIdentifier = uniqueIdentifier;
		this.nodeId = nodeId;
		this.profileCode = profileCode;
		this.profileDescription = profileDescription;
		this.nodeName = nodeName;
		this.filter = filter;
	}
	
	public ContentSearchHelper() {
		// TODO Auto-generated constructor stub
		filteredList = new ArrayList<String>();
	}

	public String getUniqueIdentifier() {
		return uniqueIdentifier;
	}
	public void setUniqueIdentifier(String uniqueIdentifier) {
		this.uniqueIdentifier = uniqueIdentifier;
	}
	public String getNodeId() {
		return nodeId;
	}
	public void setNodeId(String nodeId) {
		this.nodeId = nodeId;
	}
	public String getProfileCode() {
		return profileCode;
	}
	public void setProfileCode(String profileCode) {
		this.profileCode = profileCode;
	}
	public String getProfileDescription() {
		return profileDescription;
	}
	public void setProfileDescription(String profileDescription) {
		this.profileDescription = profileDescription;
	}
	public String getNodeName() {
		if(!nodeName.equals("RecycleBin"))
		{
			return nodeName;	
		}
		else
		{
			isRecycleBin = true;
			return clsStaticData.transKeyWord(nodeName, CurrentESSession.getPreferedUserLanguage());
		}
		
	}
	public void setNodeName(String nodeName) {
		this.nodeName = nodeName;
	}
	public String getFilter() {
		return filter;
	}
	public void setFilter(String filter) {
		this.filter = filter;
	}

	public ArrayList<String> getFilteredList() {
		return filteredList;
	}

	public void setFilteredList(ArrayList<String> filteredList) {
		this.filteredList = filteredList;
	}

	public String getUkFieldName() {
		return ukFieldName;
	}

	public void setUkFieldName(String ukFieldName) {
		this.ukFieldName = ukFieldName;
	}
	
	public String getProfileId() {
		return profileId;
	}

	public void setProfileId(String profileId) {
		this.profileId = profileId;
	}

	public String getTableName() {
		return tableName;
	}

	public void setTableName(String tableName) {
		this.tableName = tableName;
	}
	
	public String getViewId() {
		return viewId;
	}

	public void setViewId(String viewId) {
		this.viewId = viewId;
	}

	public Integer getCount() {
		return count;
	}

	public void setCount(Integer count) {
		this.count = count;
	}

	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}

	public Double getPercentage() {
		return percentage;
	}

	public void setPercentage(Double percentage) {
		this.percentage = percentage;
	}

	public void buildFilter()
	{
	 	String filter = MiscTool.collectionToString(filteredList, ",");
	 	int lastCommaIndex  = 0;
//	 	if(filter.length() > 1000000)
//	 	{
//		 	lastCommaIndex = filter.indexOf(",", 1000000);
//		 	if(lastCommaIndex != -1)
//		 	{
//		 		filter = filter.substring(0,lastCommaIndex);
//		 	}
//	 	}
	 	if(filter.length() > 100000)
	 	{
		 	lastCommaIndex = filter.indexOf("),", 100000);
		 	if(lastCommaIndex != -1)
		 	{
		 		filter = filter.substring(0,lastCommaIndex+1);
		 	}
	 	}

		if(!nodeName.equals("RecycleBin"))
		{
			setFilter(MessageFormat.format(FILTER_TEMPLATE, getUkFieldName() ,filter ));
			
		}
		else
		{
			setFilter(MessageFormat.format("NODENAME IN ({0}) AND TYPE = 3 ", filter));
		}
		
	}
		
    public JSONObject getJson() throws Exception
    {
    	JSONObject json = new JSONObject();
    	json.put("UKID", getUniqueIdentifier());
    	json.put("NODE_ID", getNodeId());
    	json.put("NODE_NAME", getNodeName());
    	if(!isRecycleBin)
    	{
        	json.put("PROFILE_CODE", getProfileCode());	
        	json.put("PROFILE_DESC", getProfileDescription());
        	json.put("PROFILE_ID", getProfileId());
        	json.put("PROFILE_TABLE", getTableName());
        	json.put("name",getProfileDescription()+" - "+getNodeName());
        	json.put("text",getProfileDescription()+" - "+getNodeName()+" ("+getCount()+")");
        	json.put("VIEW_ID",getViewId());
    	}
    	else
    	{
        	json.put("name",getNodeName());
        	json.put("text",getNodeName()+" ("+getCount()+")");    		
    	}

    	json.put("FILTER",getFilter());
    	
    	json.put("size",getPercentage());
    	json.put("color",COLOR[getIndex()%COLOR.length]);
    	
    	
    	return json;
    }
}
