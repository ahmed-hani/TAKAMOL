package es.srv.ctsMob;


import java.io.IOException;
import java.security.Key;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import es.cls.core.clsMessage;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.ctsMob.CTSMobConnectorActions;
import es.cls.ctsc.exception.CTSException;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;
import sun.misc.BASE64Decoder;

public class CTSMOB extends ESServlet {

	/**
	 * Variables et Mentions obligatoires pour la gestion des versions EverSuite
	 */
	public final static java.lang.String SAIF_csRevision = "$Revision: 1.1 $";
	public final static java.lang.String SAIF_csDate = "$Date: 2017/12/14 15:13:45 $";
    private static final String ALGO = "AES";
    private static final byte[] keyValue = new byte[] { 'T', 'h', 'e', 'B', 'e', 's', 't', 'S', 'e', 'c', 'r','e', 't', 'K', 'e', 'y' };

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		clsParams params = null;
		try {
      		  params = new clsParams(request, response, getServletContext());
      		  if (params.checkTemplate() && params.initParams() && params.checkParams()) {
	      		  String sCmd = params.getRequestParam("C", "");
				  if (sCmd == null || sCmd.length() == 0) {
					  CurrentCTSPreferences.process();
					  String userCode =  CurrentESSession.getUserCode();
					  CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(userCode, null);
					  //CurrentESSession.setAttribute("Lang", "EN");
					  // in case all rights exists, redirect to CTS
					  params.setTemplate("apps/ctsMob/templates/MobHome.html");
						
					  SimpleHash shRoot = params.getFMRoot();
					  SimpleHash shReq = new SimpleHash();
						
					  for (Object strName : params.getParameterNames()) {
						  String strValue = params.getRequestParam(strName.toString(), "");
						  shReq.put(strName.toString(), strValue);
					  }
						
					  shRoot.put("request", shReq);
					  fmProcess(params);
				  } else {
					  CurrentCTSPreferences.validate();
					  CTSMobConnectorActions connActions = new CTSMobConnectorActions();
					  connActions.executeTask(params);
				  }
			  }

		} catch (Exception e) {
			e.printStackTrace();
			params.getMessage().showMessage(e.toString(), null, clsMessage.ERR_MESSAGE, clsMessage.FORCE_MESSAGE);
		} finally {
			if (params != null) {
				params.close();
			}
		}
	}
}