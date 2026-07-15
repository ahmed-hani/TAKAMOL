package ects.srv.search;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;

import ects.cls.util.TableDescInfo;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.lang.HashMapCount;
import es.srv.core.ESServlet;

/**
 * created By @MahmoudAmer(2020-03-24)
 */
public class AdvancedSearchColumnsDef extends ESServlet {
       

    private static int   maxElementInCache = new Integer(clsStaticData.getCoreParamString("MaxLastModified",  "1000")).intValue();
    private static final HashMapCount<String, Long> hshBrowserCache   = new HashMapCount<String, Long>( maxElementInCache);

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
    
	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		clsParams params = null;

		JSONObject result = new JSONObject();
		try {

			params = new clsParams(request, response, getServletContext());
			if (params.checkTemplate() && params.initParams() && params.checkParams()) {

				TableDescInfo tableDescInfo = new TableDescInfo(request.getParameter("NodeId") , request.getParameter("NodeName"));
				List<JSONObject> a = tableDescInfo.getColumsDesc();
				for( int i = 0;i <a.size();i++)
				{
					JSONObject obj = a.get(i);
					obj.remove("control");
				}
				
				result.put("ColumnsDef", a);				
				response.setContentType("application/json");
				response.setCharacterEncoding("utf-8");
				
				PrintWriter out = response.getWriter();
				out.write(result.toString());
				out.close();

			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {

		}
	}

}
