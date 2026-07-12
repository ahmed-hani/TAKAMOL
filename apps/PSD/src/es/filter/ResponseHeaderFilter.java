/*
 * Created on 5 d�c. 2003
 */
package es.filter;

import java.io.IOException;
import java.util.Enumeration;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * </br>
 * $Revision: 1.5 $
 * </br>
 * $Date: 2015/09/16 14:31:25 $
 */
public class ResponseHeaderFilter implements Filter {

    private FilterConfig                 fc;

    /* (non-Javadoc)
     * @see javax.servlet.Filter#init(javax.servlet.FilterConfig)
     */
    public void init(FilterConfig config) throws ServletException {
        fc = config;
    }

    /* (non-Javadoc)
     * @see javax.servlet.Filter#doFilter(javax.servlet.ServletRequest, javax.servlet.ServletResponse, javax.servlet.FilterChain)
     */
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
                                                                                     throws IOException,
                                                                                     ServletException {
        HttpServletResponse response = (HttpServletResponse) resp;
        Enumeration<String> enumObj = fc.getInitParameterNames();
        boolean addHeader = true;
        
        String[] jsPaths = fc.getInitParameter("jsEnableFilterPath").split(",");
        String[] cssPaths = fc.getInitParameter("cssEnableFilterPath").split(",");
        HttpServletRequest request = (HttpServletRequest) req;
        
        
//        if(request.getRequestURI().indexOf(".js")>-1 && jsPaths.length>0) {
//        	addHeader = false;
//        	for (int i = 0; i < jsPaths.length; i++) {
//				if(request.getRequestURI().indexOf(jsPaths[i])>-1)
//					addHeader = true;
//			}
//        }
//        
//        if(request.getRequestURI().indexOf(".css")>-1 && cssPaths.length>0) {
//        	addHeader = false;
//        	for (int i = 0; i < cssPaths.length; i++) {
//        		if(request.getRequestURI().indexOf(cssPaths[i])>-1)
//        			addHeader = true;
//        	}
//        }
        
        if(addHeader)
	        while (enumObj.hasMoreElements()) {
	            String hdrName = enumObj.nextElement();
	            if(!hdrName.equals("jsEnableFilterPath") && !hdrName.equals("cssEnableFilterPath") ) {
		            response.setHeader(hdrName, fc.getInitParameter(hdrName));
		            response.setHeader("Pragma", "");
	            }
	        }
        else
        	while (enumObj.hasMoreElements()) {
        		String hdrName = enumObj.nextElement();
        		if(hdrName.equals("Cache-Control-min")) {
        			response.setHeader("Cache-Control", fc.getInitParameter(hdrName));
        			response.setHeader("Pragma", "");
        		}
        	}
        
        chain.doFilter(req, response);
    }

    /* (non-Javadoc)
     * @see javax.servlet.Filter#destroy()
     */
    public void destroy() {
        fc = null;
    }

}
