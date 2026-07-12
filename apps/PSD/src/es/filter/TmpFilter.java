package es.filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;

public class TmpFilter implements Filter {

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
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		
		HttpServletRequest req = (HttpServletRequest)request;
		HttpServletResponse res = (HttpServletResponse)response;
		
		boolean isIpad = req.getHeader("User-Agent") != null && req.getHeader("User-Agent").indexOf("iPad") != -1;
		if(!isIpad)
		{
			String currentUser = "";
			HttpSession session = req.getSession(false);
	        if (session != null) {
	            currentUser = (String) session.getAttribute(CurrentESSession.USERCODEID);
	        }
	        
	        if(currentUser != null)
	        {
	        	String tmpUrl = req.getRequestURL().toString();
	    		String tmpFileName = tmpUrl.substring(tmpUrl.lastIndexOf("/") + 1);
	    		
	    		String creator = SqlTool.selectOneString("CTS", "select CREATOR from TMP_FILE_CREATOR where FILE_NAME = '" + tmpFileName + "'");
	    		if(creator != null && creator.equalsIgnoreCase(currentUser))
	    		{
	    			chain.doFilter(request, response);
	    		}
	    		else
	    		{
	    			res.sendError(HttpServletResponse.SC_FORBIDDEN);
	    		}
	        }
	        else
	        {
	        	res.sendError(HttpServletResponse.SC_FORBIDDEN);
	        }
		}
		else
		{
			// Bypass authorization when request is coming from Ipad (browser or web view)
			chain.doFilter(request, response);
		}
	}
}
