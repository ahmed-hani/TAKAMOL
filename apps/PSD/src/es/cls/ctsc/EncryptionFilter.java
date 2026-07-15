package es.cls.ctsc;

import java.io.IOException;
import java.io.StringReader;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;


import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
import java.util.TreeMap;

import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.utilities.PSDUtils;
import es.cls.services.CTSCService;

public class EncryptionFilter implements   Filter{

private FilterConfig                 fc;

/* (non-Javadoc)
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
	if("admin".equals(CurrentESSession.getUserCode()))
	{
		arg2.doFilter(arg0, arg1);
	}
	
	else if((req.getParameter("TableName")== null || req.getParameter("DBName")==null) && req.getParameter("NodeId")!=null)
	{
		
		Map<String, String[]> modifyAddParamValueMap = new TreeMap<String, String[]>();
//		if(req.getParameter("Where")!= null && req.getParameter("Where").contains("FOLDER_ID"))
//		{
//			String where = req.getParameter("Where");
//			String key = where.substring(where.indexOf("FOLDER_ID"), where.indexOf("and"));
//			String initValue []=null;
//			String encryptedValue = null;
//			String decryptedValue = null;
//			if(key.contains(" = "))
//			{
//				initValue = key.split(" = ");
//				encryptedValue = initValue[1].substring(initValue[1].indexOf("'")+1, initValue[1].lastIndexOf("'"));
//				decryptedValue = MOMRAUtils.decrypt(encryptedValue);
//				
//			}
//			else if(key.contains(" <> "))
//			{
//				initValue = key.split(" <> ");
//				encryptedValue = initValue[1].substring(initValue[1].indexOf("'")+1, initValue[1].lastIndexOf("'"));
//				decryptedValue = MOMRAUtils.decrypt(encryptedValue);
//			}
//			
//			modifyAddParamValueMap.put("Where", new String[] {where.replaceAll(encryptedValue, decryptedValue)});
//		}
		
		if((req.getParameter("TableName")== null || req.getParameter("DBName")==null) && req.getParameter("NodeId")!=null)
		{
			org.json.simple.JSONObject obj=getQUeryFromNodeId(req.getParameter("NodeId"),req.getParameter("oneInbox"));
        	String strURLTableName=(String) obj.get("view");
        	System.out.println("--strURLTableName -- :"+strURLTableName);
        	String strDBName=(String) obj.get("dbName");
        	System.out.println("strDBName---:"+strDBName);
        	modifyAddParamValueMap.put("DBName", new String[] {strDBName});
        	modifyAddParamValueMap.put("TableName", new String[] {strURLTableName});
		}
//		if(req.getParameter("documentId")!= null)
//		modifyAddParamValueMap.put("documentId", new String[] {MOMRAUtils.decrypt(req.getParameter("documentId"))});
//		if(req.getParameter("transferId")!= null)
//		modifyAddParamValueMap.put("transferId", new String[] {MOMRAUtils.decrypt(req.getParameter("transferId"))});
//		if(req.getParameter("folderId")!= null)
//		modifyAddParamValueMap.put("folderId", new String[] {MOMRAUtils.decrypt(req.getParameter("folderId"))});
//		if(req.getParameter("DocumentId")!= null)
//			modifyAddParamValueMap.put("DocumentId", new String[] {MOMRAUtils.decrypt(req.getParameter("DocumentId"))});
//		if(req.getParameter("TransferId")!= null)
//			modifyAddParamValueMap.put("TransferId", new String[] {MOMRAUtils.decrypt(req.getParameter("TransferId"))});
		HttpServletRequest wrappedRequest = new AddModifyRequestParamValueWrappedRequest(req, modifyAddParamValueMap);
		arg2.doFilter(wrappedRequest, res);
	}
	else
	{
		arg2.doFilter(arg0, arg1);
	}
	/* Modifying redirect param value and also adding new parameter to request object*/
	
	
	
}

public org.json.simple.JSONObject getQUeryFromNodeId(String strWhere,String oneInbox){
	   
	   String newQuery="1=2";
	   String dbName="CTS";
	   String view="";
	   
	   
	   org.json.simple.JSONObject obj=new org.json.simple.JSONObject();
	String nodeId=strWhere;
	  String inboxType = oneInbox;
	String nodeRoot = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "CTSEXTREEFORQURIES", "");
	
	 org.w3c.dom.Document doc = convertStringToXMLDocument( nodeRoot );
  NodeList childNodes=doc.getChildNodes();
  for(int rr=0;rr<childNodes.getLength();rr++){
  	
  	Node childnode=childNodes.item(rr);
  	
  	String nodename=childnode.getNodeName();
  	NodeList childnodes2=childnode.getChildNodes();
  	 for(int rrw=0;rrw<childnodes2.getLength();rrw++){
       	
       	Node childnode2=childnodes2.item(rrw);
       	
       	
       	short dsds=childnode2.getNodeType();
      	
      	
      	if (childnode2.getNodeType() == Node.ELEMENT_NODE)
          {
      		org.w3c.dom.Element element = (org.w3c.dom.Element) childnode2;

             
              String xmlNodeIdd=getTagValue(element,"nodeId");
              String xmlinboxType=getTagValue(element,"inboxType");
              if(nodeId.equals(xmlNodeIdd) && inboxType.equals(xmlinboxType)){
               newQuery=getTagValue(element,"filter");
              
               String variables=getTagValue(element,"variables");
               String[] variablesArray = variables.split(",");
               for(int ere=0;ere<variablesArray.length;ere ++){
              	 
              	 String sessionvalueee = CurrentESSession.getAttributeString(variablesArray[ere],"");
              	  newQuery = newQuery.replace(variablesArray[ere], sessionvalueee);
               }
           	 
                dbName=getTagValue(element,"DBName");
                view=getTagValue(element,"view");
               String ctsUserLanguage = CurrentESSession.getAttributeString("ctsUserLanguage","AR");
               view = view.replace("ctsUserLanguage", ctsUserLanguage);
               break;
              }
          }
       
       	
  	 }
  }
  
  obj.put("dbName", dbName);
  obj.put("view", view);
  obj.put("newQuery", newQuery);
  
  return obj;
}  

private static org.w3c.dom.Document convertStringToXMLDocument(String xmlString)
{
    //Parser that produces DOM object trees from XML content
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
     
    //API to obtain DOM Document instance
    DocumentBuilder builder = null;
    try
    {
        //Create DocumentBuilder with default configuration
        builder = factory.newDocumentBuilder();
         
        //Parse the content to Document object
        org.w3c.dom.Document doc = builder.parse(new InputSource(new StringReader(xmlString)));
        return doc;
    }
    catch (Exception e)
    {
        e.printStackTrace();
    }
    return null;
}
private static String getTagValue(final org.w3c.dom.Element element,String tagAttribute)
{
    System.out.println(element.getTagName() + " has attributes: " + element.hasAttributes());

    if (element.getTagName().startsWith("NODE"))
    {
        return element.getAttribute(tagAttribute);

    }
    else
    {
        return element.getNodeValue();
    }
}
class AddModifyRequestParamValueWrappedRequest extends HttpServletRequestWrapper
{
private final Map<String, String[]> modifiableParameters;
private Map<String, String[]> allParameters = null;

/**
* Create a new request wrapper that will merge additional parameters into
* the request object without prematurely reading parameters from the
* original request.
*
* @param request
* @param additionalParams
*/
public AddModifyRequestParamValueWrappedRequest(final HttpServletRequest request,
final Map<String, String[]> additionalParams)
{
super(request);
modifiableParameters = new TreeMap<String, String[]>();
modifiableParameters.putAll(additionalParams);
}

@Override
public String getParameter(final String name)
{

String[] strings = getParameterMap().get(name);
if (strings != null)
{
return strings[0];

}

return super.getParameter(name);
}

@Override
public Map<String, String[]> getParameterMap()
{
if (allParameters == null)
{
allParameters = new TreeMap<String, String[]>();
allParameters.putAll(super.getParameterMap());
allParameters.putAll(modifiableParameters);
}
//Return an unmodifiable collection because we need to uphold the interface contract.
return Collections.unmodifiableMap(allParameters);
}

@Override
public Enumeration<String> getParameterNames()
{
return Collections.enumeration(getParameterMap().keySet());
}

@Override
public String[] getParameterValues(final String name)
{
return getParameterMap().get(name);
}
}

}
