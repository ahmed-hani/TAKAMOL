package ects.pdfjs.Servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import es.cls.core.clsMessage;
import es.cls.core.clsParams;

import ects.pdfjs.annotations.PdfjsViewerConnectorActions;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

@SuppressWarnings("serial")
@WebServlet("/EctsPdfjsViewerConnector")
public class EctsPdfjsViewerConnector extends ESServlet {
	
	public final static java.lang.String SAIF_csRevision = "$Revision: 1.1 $";

	public final static java.lang.String SAIF_csDate = "$Date: 2017/06/21 09:46:24 $";

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		clsParams params = null;
		try {
			params = new clsParams(request, response, getServletContext());

			if (params.checkTemplate() && params.initParams() && params.checkParams()) {

				String sCmd = params.getRequestParam("C", "");
				if (sCmd == null || sCmd.length() == 0) {
					SimpleHash shRoot = params.getFMRoot();
					SimpleHash shReq = new SimpleHash();
					
					for (Object strName : params.getParameterNames()) {
						String strValue = params.getRequestParam(strName.toString(), "");
						shReq.put(strName.toString(), strValue);
					}
					shRoot.put("request", shReq);
					fmProcess(params);

				}
				else 
				{
					PdfjsViewerConnectorActions viewerActions = new PdfjsViewerConnectorActions();
					viewerActions.executeTask(params);
				}

			}

		} catch (Exception e) {
			e.printStackTrace();
			//params.getMessage().showMessage(e.toString(), null, clsMessage.ErrMessage, clsMessage.ForceMessage);
			params.getMessage().showMessage(e.toString(), null, clsMessage.ERR_MESSAGE, clsMessage.FORCE_MESSAGE);
		} finally {
			if (params != null) {
				params.close();
			}
		}
	}
	
	
}
