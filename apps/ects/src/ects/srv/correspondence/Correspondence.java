package ects.srv.correspondence;

import java.io.IOException;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.bo.correspondence.CorrespondenceBO;
import ects.cls.bo.correspondence.CorrespondenceConnectorActions;
import ects.srv.audit.Audit;
import ects.srv.util.Utility;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.lang.HashMapCount;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

public class Correspondence extends ESServlet {

    private static final long                       serialVersionUID  = 3256440296232596277L;



    private static int                              maxElementInCache = new Integer(
                                                                              clsStaticData.getCoreParamString("MaxLastModified",
                                                                                                               "1000")).intValue();
    
    private static final HashMapCount<String, Long> hshBrowserCache   = new HashMapCount<String, Long>(
                                                                              maxElementInCache);

    public static final void clearJsPageCache() {
        synchronized (hshBrowserCache) {
            hshBrowserCache.clear();
        }
    }

    protected long getLastModified(HttpServletRequest request) {
        String activeCache = clsStaticData.getCoreParamString("LastModified", "false");
        if (activeCache.equalsIgnoreCase("true")) {
            String strQuery;
            long uLastTime;

            strQuery = request.getQueryString();
            if (strQuery.endsWith(".js")) {
                Long lastTime;
                strQuery = strQuery + getCookie(request, "JSESSIONID");
                synchronized (hshBrowserCache) {
                    lastTime = hshBrowserCache.get(strQuery);
                }
                if (lastTime == null) {
                    lastTime = new Long(new Date().getTime());
                    synchronized (hshBrowserCache) {
                        hshBrowserCache.put(strQuery, lastTime);
                    }
                }
                uLastTime = lastTime.longValue();
            }
            else {
                uLastTime = super.getLastModified(request);
            }

            return uLastTime;
        }
        else {
            return (super.getLastModified(request));
        }
    }
    
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	
    	clsParams params = null;
        try {
            params = new clsParams(request, response, getServletContext());
            if (params.checkTemplate() && params.initParams()) {

            	SimpleHash shRoot = params.getFMRoot();
                SimpleHash shReq = new SimpleHash();
                for (Object strName : params.getParameterNames()) {
                    String strValue = params.getRequestParam(strName.toString(), "");
                    shReq.put(strName.toString(), strValue);
                }
                
            	boolean editMode = !params.getParam("status").equalsIgnoreCase("Created");
            	shReq.put("editMode", editMode);
           
              
            	 
            	Utility utl=new Utility();
            	
            	 JSONObject objjInput=new JSONObject();
            	 
           	  objjInput.put("mainsection", params.getParam("main-section"));
           	objjInput.put("extrasection", params.getParam("extra-section"));	
          	 objjInput.put("linkssection", params.getParam("links-section"));	
          	 objjInput.put("physAttachmentssection", params.getParam("physAttachments-section"));	
          	 
           	  objjInput.put("folderView", params.getParam("folderView"));
           	  objjInput.put("dkey", params.getParam("dkey"));
           	  objjInput.put("category", params.getParam("category"));	
           	objjInput.put("ViewMode", params.getParam("ViewMode"));
           	
           	if(params.getParam("transferId") != null)
           	{
           		objjInput.put("transferId", params.getParam("transferId"));
           	}
           	
           	if(params.getParam("folderView") != null)
           	{
           		objjInput.put("TEMPLATE_VIEW", params.getParam("folderView"));
           	}
           	
           	if(params.getParam("documentCategoryId") != null)
           	{
           		objjInput.put("DOCUMENT_CATEGORY_ID", params.getParam("documentCategoryId"));
           	}
           	
            JSONObject objj=	utl.populateForm(objjInput);
            	
            JSONArray existingLinks = null;
            JSONArray existingAttachments = null;
            JSONArray existingPersons = null;
            JSONArray existingCases = null;
            String dkey="";
            String transferId="";
            String sections="";
            
            if (objj.has("existingLinks")) {
            	existingLinks=objj.getJSONArray("existingLinks");
            	}
            
            if (objj.has("existingAttachments")) {
            	existingAttachments=objj.getJSONArray("existingAttachments");
            	}
            
            if (objj.has("existingPersons")) {
            	existingPersons=objj.getJSONArray("existingPersons");
            }
            
            if (objj.has("existingCases")) {
            	existingCases=objj.getJSONArray("existingCases");
            }
           
            if (objj.has("dkey")) {
            	dkey=(String) objj.get("dkey");
            	}
           
            if (objj.has("transferId")) {
            	transferId=(String) objj.get("transferId");
            	}
           
            if (objj.has("sections")) {
            	sections=(String) objj.get("sections");
            	}
            shReq.put("existingLinks",existingLinks );
            shReq.put("existingAttachments", existingAttachments);
            shReq.put("existingPersons", existingPersons);
            shReq.put("existingCases", existingCases);
            shReq.put("documentId", dkey);
            shReq.put("transferId", transferId);
        	shReq.put("sections", sections);
        	shReq.put("folderView", params.getParam("folderView"));
        	response.addHeader("documentId", dkey);            
        	response.addHeader("transferId", transferId);
        	
        	// M3amer -- get AtatchmentType , GetPurpose , GetPriorties -- tom decrease ajax calls also db Connections        
        	CorrespondenceBO  correspondenceBO = new CorrespondenceBO();
        	Map<String, JSONArray> res = correspondenceBO.getAllLookupsOnCreateCorrespondence(true , true , true , true);
        	res.forEach((k, v) -> shReq.put(k, v));
        	// End -- M3amer
                
        	shRoot.put("request", shReq);            
        	fmProcess(params);
                               
        	
           
            }        
        }
        catch(Exception ex)
        {
        	ex.printStackTrace();
        }
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	
    	clsParams params = null;
		try {
			params = new clsParams(request, response, getServletContext());
			if (params.checkTemplate() && params.initParams() && params.checkParams()) {
				String sCmd = params.getRequestParam("C", "");
				if (!StringUtils.isEmpty(sCmd)) {
					BaseDispatcher dispatcher = new CorrespondenceConnectorActions();
					dispatcher.executeTask(params);

					/* start >> for Audit **/

					String ip = request.getRemoteAddr();
					String machineName = request.getRemoteHost();

					String transferId = params.getParam("transferId");
					String docId = params.getParam("documentId");
					String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
					String userKey = (String) request.getSession().getAttribute("ctsUserId");
					String department = (String) request.getSession().getAttribute("ctsDepartment");					

					BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext().getAttribute("auditQueue");
					queue.put(Audit.getAudit(docId, transferId, sCmd, userCode, userKey, department , Audit.getComment(params) , ip , machineName));

					/* End audit **/
				}
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
    }
    
    /**
     * Clean up resources.
     */
    public void destroy() {
        super.destroy();
    }

    
   
}
