package es.srv.core;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.common.base.Strings;

import es.cls.constants.CtsStaticData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.lang.HashMapCount;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.license.LicenseSameUserException;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;
import freemarker.template.SimpleSequence;

/**
 * This servlet can find and use a template if the user has the permission to do it
 * 
 * <br/>$Revision: 1.13 $
 * <br/>$Date: 2015/09/17 12:26:57 $
 */
public class ShowPageCustom extends ESServlet {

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
                        String dbName = "";
                        String tableName = "";
                        String nodeId = "";
                        if(request.getParameter("NodeId")!=null) {
                        	nodeId = request.getParameter("NodeId");
                        }
                        String nodeName = "";
                        if(request.getParameter("NodeName")!=null) {
                            nodeName = request.getParameter("NodeName");
                        }
        				if(!nodeId.equals("")) {
                            dbName = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
    			    		tableName = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
        				}else if(!nodeName.equals("")){
                            dbName = CtsStaticData.getInstance().getCtsMenusMapNAME().get(nodeName).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
    			    		tableName = CtsStaticData.getInstance().getCtsMenusMapNAME().get(nodeName).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
        				}
                		tableName = tableName.replace("${se.language1}", CurrentESSession.getPreferedUserLanguage());
                    	TableDesc tableDesc = new TableDesc(dbName,tableName);
                    	
                    	SimpleSequence columnsSeq = new SimpleSequence();
                    	List<EsDbField> fields = tableDesc.getMinFields();
                    	for(EsDbField field : fields)
                    	{
                    		String control = tableDesc.getFieldProp(field.getName(), "control");
                    		String Show = tableDesc.getFieldProp(field.getName(), "Show");
                    		if(!control.contains("dt:hide"))
                    		{
                    			SimpleHash column = new SimpleHash();
                    			column.put("Name", field.getName());
                    			column.put("Description", clsStaticData.transKeyWord(field.getDesc(),CurrentESSession.getPreferedUserLanguage()));
                    			column.put("control", control);
                    			columnsSeq.add(column);
                    		}
                    	}
                        
                        shRoot.put("FieldDesc2", columnsSeq);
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

    /**
     * Clean up resources.
     */
    public void destroy() {
        super.destroy();
    }
}
