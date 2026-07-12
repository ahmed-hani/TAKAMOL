/**
 * 
 */
package es.filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;

/**
 * @author ara
 *
 */
public class DmsFilter implements Filter{

	@Override
	public void destroy() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
			throws IOException, ServletException {
		// TODO Auto-generated method stub
		
		String userCode = req.getParameter( "USER_NAME" );
		
		
		try {
			
			if(req.getParameter( "isRedirected" )!= null && req.getParameter( "isRedirected" ).equals( "true"))
			{
				return;
			}
			
			if(userCode == null || userCode.isEmpty())
			{
				throw new ESException( "MissingUSERCODE", null );
			}
			
			
			UserAPI user = new UserAPI(userCode.toLowerCase(),false,false);
            if (user.getUser().getUserStatus() != null && (user.getUser().getUserStatus().equals( UserAPI.UserStatus.INVALID.toString() ) || user.getUser().getUserStatus().equals( UserAPI.UserStatus.DISABLED.toString() ))) {
            	throw new ESException( "User blocked", null );
            }
            
            ESSession ess = null; 
            ess = CurrentESSession.createAndLoadUser(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_INTERACTIVE, ((HttpServletRequest) req).getSession(), user.getUser().getUserCode());
            CurrentESSession.set(ess);
            
		} catch (ESException e) {
			// TODO Auto-generated catch block
			clsStaticData.tra.fatal(e.getMessage(),e);
		}
		catch (Exception e) {
			// TODO Auto-generated catch block
			clsStaticData.tra.fatal(e.getMessage(),e);
		}
		finally{
			chain.doFilter(req, resp);
		}
	}

	@Override
	public void init(FilterConfig arg0) throws ServletException {
		// TODO Auto-generated method stub
		
	}

}
