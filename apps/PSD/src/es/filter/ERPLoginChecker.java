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
import javax.servlet.http.HttpSession;

import es.cls.core.clsStaticData;
import es.cls.core.security.login.AttrName;
import es.cls.core.security.login.module.LoginModuleCSUSER;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.tools.HashMapES;

public class ERPLoginChecker implements Filter{

	@Override
	public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
			throws IOException, ServletException {
		
		LoginModuleCSUSER loginModule = new LoginModuleCSUSER();
		try {
			String username = req.getParameter("username");
			String password = req.getParameter("password");
			HashMapES<String, Object> options = new HashMapES<String, Object>();
			options.put("UserCaseSensitive", false);
			loginModule.authenticate(username, null, password, options);
			
			// Do create a new session
			HttpServletRequest request = (HttpServletRequest) req;
            HttpSession newsession = request.getSession( true );
            
            ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_INTERACTIVE, newsession);
            CurrentESSession.set(ess);

            // Add user and user's role information
            CurrentESSession.loadUserInfo(username);
			
			// Read query parameters and set them as post
			Enumeration<String> parameters = request.getParameterNames();
			String queryString = "";
			while(parameters.hasMoreElements())
			{
				String parameter = parameters.nextElement();
				if(!parameter.equalsIgnoreCase("username") && !parameter.equalsIgnoreCase("password"))
				{
					queryString += queryString.isEmpty() ? "?" : "&";
					queryString += parameter + "=" + request.getParameter(parameter);
				}
			}
			
			// send redirect to DMSERP servlet.
			HttpServletResponse response = (HttpServletResponse) resp;
			response.sendRedirect(request.getServletContext().getContextPath() + "/DMSERP" + queryString);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public void init(FilterConfig arg0) throws ServletException {
		// TODO Auto-generated method stub
		
	}
	
	@Override
	public void destroy() {
		// TODO Auto-generated method stub
		
	}
}
