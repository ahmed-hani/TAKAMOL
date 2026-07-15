package es.srv.core.app;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.lang.HashMapCount;
import es.cls.core.list.ESList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.license.LicenseSameUserException;
import es.cls.services.CTSCService;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

/**
 * This servlet can find and use a template if the user has the permission to do it
 * 
 * <br/>$Revision: 1.13 $
 * <br/>$Date: 2015/09/17 12:26:57 $
 */
public class ShowTransferPage extends ESServlet {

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

    /**
     * Process the HTTP Post request.
     * 
     *@param request
     *            The http request object
     *@param response
     *            The http response object
     *@exception ServletException
     *                An Exception object
     *@exception IOException
     *                An Exception object
     */
    public void doPost(HttpServletRequest request, HttpServletResponse response)
                                                                                throws ServletException,
                                                                                IOException {
        clsParams params = null;
        try {
            params = new clsParams(request, response, getServletContext());
            // msg.setRespObj(response);
            if (params.checkTemplate() && params.initParams()) {
                try {
                    String strHtm = params.getTmplText();
                    String xml = params.getRequestParam("xmldata", "");

                    if (params.getRequestParam("UseFM", "").equalsIgnoreCase("yes")) {
                        SimpleHash shRoot = params.getFMRoot();
                        SimpleHash shReq = new SimpleHash();
                        for (Object strName : params.getParameterNames()) {
                            String strValue = params.getRequestParam(strName.toString(), "");
                            shReq.put(strName.toString(), strValue);
                        }
                        String obj="";
                        String menus="";
                        if(params.getRequestParam("UseDF", "").equalsIgnoreCase("yes"))
                        {
                        	 obj = buildDataForm(params);
                        }
                        shReq.put("data", obj);
                        shRoot.put("request", shReq);
                        fmProcess(params);
                    }
                    else if (!xml.equals("")) {
                        processXML(params, xml, "xmldata");
                    }
                    else {
                        PrintWriter out = params.getPrintWriter();
                        out.println(strHtm);
                    }

                    // out.close();
                }
                catch (Exception e) {
                    showMessage(params, e);
                }
            }
        }
        catch (RuntimeException r) {
            Throwable e = r.getCause();
            if (!(e instanceof LicenseSameUserException)) {
                if (e instanceof ESException) {
                    showMessage(params,
                                ((ESException) e).getMsgCode(),
                                ((ESException) e).getMsgArgs());
                }
                else if (e instanceof Exception) {
                    showMessage(params, (Exception) e);
                }
            }
        }
        catch (Exception e) {
            showMessage(params, e);
        }
        finally {
            clsParams.close(params);
        }
    }
    
    
    public String buildDataForm(clsParams param)throws Exception
    {
    	DBUtil db = null;
    	ResultSet res = null;
    	StringBuilder sb = null;
    	String documentId = param.getRequestParam("DocumentIds", "");
    	String transferId=param.getRequestParam("TransferIds", "");
    	JSONObject obj = new JSONObject();
    	JSONObject mainInfo = new JSONObject();
    	JSONObject purpose  = new JSONObject();
    	JSONObject priority  = new JSONObject();
    	JSONObject fav  = new JSONObject();
    	CTSCService ctscService = null;
    	try
    	{
    		String lng="AR";
    		if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("EN")) {
    			lng="EN";
    		}
    		ctscService = (CTSCService) clsStaticData.getService("ctsc");
    		String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

    		sb = new StringBuilder();
    		sb.append("SELECT REFERENCE_NUMBER , LABEL ,DECODE (f.TYPE,'Incoming', '????','Internal', '?????','Outgoing', '????','Internal_Draft', '????? ??????') AS TYPE,(SELECT PRIVACY_NAME_AR FROM CTS_PRIVACY WHERE DKEY = F. PRIVACY)AS PRIVACY , ");
    		sb.append("(SELECT PRIORITY_NAME_AR FROM CTS_TRANSFER_PRIORITY WHERE DKEY = F. PRIORITY) AS PRIORITY ,TO_CHAR(T.TRANSFER_DATE,'DD/MM/YYYY') TRANSFER_DATE  FROM CSFOLDER F , CTS_TRANSFER T ");
    		sb.append("WHERE T.FOLDER_ID = F.DKEY ");
    		sb.append(" AND T.DKEY =  ").append(transferId);
    		sb.append(" AND F.DKEY =").append(documentId);
    		db = new DBUtil("CTS");
//    		res = db.execQuery(sb.toString());
//    		if(res.next())
//    		{
//    			mainInfo.put("REFERENCE_NUMBER", res.getString("REFERENCE_NUMBER"));
//    			mainInfo.put("LABEL", res.getString("LABEL"));
//    			mainInfo.put("TYPE", res.getString("TYPE"));
//    			mainInfo.put("PRIVACY", res.getString("PRIVACY"));
//    			mainInfo.put("PRIORITY", res.getString("PRIORITY"));
//    			mainInfo.put("TRANSFER_DATE", res.getString("TRANSFER_DATE"));
//    		}
    		obj.put("MainForm",mainInfo);
//    		res.close();
    		sb = new StringBuilder();
    		sb.append("SELECT DKEY ,PURPOSE_NAME_EN, PURPOSE_NAME_AR FROM CTS_TRANSFER_PURPOSE");
    		res = db.execQuery(sb.toString());
    		while(res.next())
    		{
    			purpose.put(res.getString("DKEY"), res.getString("PURPOSE_NAME_"+lng));
    		}
    		obj.put("PurposeList",purpose);
    		res.close();
    		
    		sb = new StringBuilder();
    		sb.append("SELECT DKEY , PRIORITY_NAME_EN,PRIORITY_NAME_AR FROM cts_transfer_priority order by dkey");
    		res = db.execQuery(sb.toString());
    		while(res.next())
    		{
    			priority.put(res.getString("DKEY"), res.getString("PRIORITY_NAME_"+lng));
    		}
    		obj.put("PriorityList",priority);
    		res.close();
    		
    		sb = new StringBuilder();
    		sb.append("select cr.description_ar AS DESCRIPTION_AR ,cr.description as DESCRIPTION_EN,  cr.dkey as DKEY from CTS_USER_FAVORITE cf left join "+schema+".csrole cr on cf.favorite_name = cr.dkey  where cf.favorite_type = 'dept'");
    		sb.append(" and cf.user_code = '"+CurrentESSession.getUserCode()+"' order by cf.dkey asc");
    		res = db.execQuery(sb.toString());
    		while(res.next())
    		{
    			fav.put(res.getString("DKEY"), res.getString("DESCRIPTION_"+lng));
    		}
    		obj.put("FavoriteList",fav);
    		res.close();
    		
    	}
    	finally
    	{
    		DBUtil.closeRS(res);
    		DBUtil.close(db);
    	}
    	return obj.toString();
    }

    
   
    
   

    /**
     * Clean up resources.
     */
    public void destroy() {
        super.destroy();
    }
}
