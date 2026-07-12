// 
// Decompiled by Procyon v0.5.30
// 

package es.srv.core.app;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.lang.HashMapCount;
import es.cls.core.tools.ESException;
import es.cls.license.LicenseSameUserException;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

public class ShowPage extends ESServlet
{
    private static final long serialVersionUID = 3256440296232596277L;
    private static int maxElementInCache;
    private static final HashMapCount<String, Long> hshBrowserCache;
    
    public static final void clearJsPageCache() {
        synchronized (ShowPage.hshBrowserCache) {
            ShowPage.hshBrowserCache.clear();
        }
    }
    
    protected long getLastModified(final HttpServletRequest request) {
        final String activeCache = clsStaticData.getCoreParamString("LastModified", "false");
        if (activeCache.equalsIgnoreCase("true")) {
            String strQuery = request.getQueryString();
            long uLastTime;
            if (strQuery.endsWith(".js")) {
                strQuery += ESServlet.getCookie(request, "JSESSIONID");
                Long lastTime;
                synchronized (ShowPage.hshBrowserCache) {
                    lastTime = ShowPage.hshBrowserCache.get(strQuery);
                }
                if (lastTime == null) {
                    lastTime = new Long(new Date().getTime());
                    synchronized (ShowPage.hshBrowserCache) {
                        ShowPage.hshBrowserCache.put(strQuery, lastTime);
                    }
                }
                uLastTime = lastTime;
            }
            else {
                uLastTime = super.getLastModified(request);
            }
            return uLastTime;
        }
        return super.getLastModified(request);
    }
    
    @Override
    public void doPost(final HttpServletRequest request, final HttpServletResponse response) throws ServletException, IOException {
        clsParams params = null;
        try {
        	if(request.getParameter("Template").indexOf("TTFunctions.js")!=-1)
        	{
        		// System.out.println("ShowPage - Template Index !- -1 ");
        	}
            params = new clsParams(request, response, this.getServletContext());
            if (params.checkTemplate() && params.initParams()) {
                try {
                    final String strHtm = params.getTmplText();
                    final String xml = params.getRequestParam("xmldata", "");
                    if (params.getRequestParam("UseFM", "").equalsIgnoreCase("yes")) {
                        final SimpleHash shRoot = params.getFMRoot();
                        final SimpleHash shReq = new SimpleHash();
                        for (final Object strName : params.getParameterNames()) {
                            final String strValue = params.getRequestParam(strName.toString(), "");
                            shReq.put(strName.toString(), (Object)strValue);
                        }
                        shRoot.put("request", (Object)shReq);
                        this.fmProcess(params);
                    }
                    else if (!xml.equals("")) {
                        this.processXML(params, xml, "xmldata");
                    }
                    else {
                        final PrintWriter out = params.getPrintWriter();
                        out.println(strHtm);
                    }
                }
                catch (Exception e) {
                    this.showMessage(params, e);
                }
            }
        }
        catch (RuntimeException r) {
            final Throwable e2 = r.getCause();
            if (!(e2 instanceof LicenseSameUserException)) {
                if (e2 instanceof ESException) {
                    this.showMessage(params, ((ESException)e2).getMsgCode(), ((ESException)e2).getMsgArgs());
                }
                else if (e2 instanceof Exception) {
                    this.showMessage(params, (Exception)e2);
                }
            }
        }
        catch (Exception e) {
            this.showMessage(params, e);
        }
        finally {
            clsParams.close(params);
        }
    }
    
    public void destroy() {
        super.destroy();
    }
    
    static {
        ShowPage.maxElementInCache = new Integer(clsStaticData.getCoreParamString("MaxLastModified", "1000"));
        hshBrowserCache = new HashMapCount<String, Long>(ShowPage.maxElementInCache);
    }
}
