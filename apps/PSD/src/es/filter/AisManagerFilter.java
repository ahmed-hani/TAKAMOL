package es.filter;

import java.io.IOException;
import java.util.HashMap;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import es.cls.ais.AisParams;
import es.cls.core.clsStaticData;
import es.cls.core.tools.SqlTool;
import es.cls.doc.ESDocAPI;
import es.cls.services.CTSCService;
import es.ux.stamp.GenerateDocumentBarcode;

public class AisManagerFilter implements Filter
{

	@Override
	public void destroy() 
	{
		
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException 
	{
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse resp = (HttpServletResponse) response;	
		HashMap map1 = null;
		String docURI = ""; 
		int hasBarcode;
		int tmpDocUri=0;
		String newUrl = "";
		String url = req.getRequestURL().toString();
		
		try 
		{			
			ESDocAPI docAPINew = new ESDocAPI(req.getParameter(AisParams.PARAM_LOCATION));
			
			if(docAPINew.getDoc().getRecord().getDBName().equals("CTS") && docAPINew.getDoc().getRecord().getTableName().equals("CTS_ATTACHMENT")) {
				
				map1 = getDocumentData(docAPINew.getRecord().getRecordKey());
				if(map1.get("REFERENCE_NUMBER") != null && !map1.get("REFERENCE_NUMBER").toString().isEmpty())
				{
					String absolutePath = docAPINew.getFile().getAbsolutePath();
	
					if (req.getPathInfo() != null) {
						url = url + req.getPathInfo();
					}
					if (((HttpServletRequest) request).getQueryString() != null) {
						url = url + "?" + req.getQueryString();
					}
					
					tmpDocUri = SqlTool.selectOneInteger("dPortal", "select count(1) from csdocs where BARCODE_ADDED = 'true' and  dkey = "+docAPINew.getLatestRevision().getId());
					hasBarcode = SqlTool.selectOneInteger("dPortal", "select count(1) from csdocs where BARCODE_ADDED = 'true' and  recordkey = "+docAPINew.getRecord().getRecordKey());
					
					if(absolutePath.substring(absolutePath.lastIndexOf(".")).toLowerCase().equals(".pdf") && hasBarcode==0)
					{
						GenerateDocumentBarcode gds = new GenerateDocumentBarcode();
						docURI = gds.process(docAPINew,map1);	
						  
						String[] paramArr = url.split("&");
						for (int i = 0; i < paramArr.length; i++) {
							if(paramArr[i].startsWith("Location=getDocs")) {
								newUrl += (paramArr[i].split("="))[0]+"="+docURI+"&";
							}else {
								newUrl += paramArr[i]+"&";
							}
						}
					}else if (hasBarcode>0 && tmpDocUri>0 && !docAPINew.getLatestRevision().getURIGETDOCS().toString().equals(req.getParameter(AisParams.PARAM_LOCATION))) {
						String[] paramArr = url.split("&");
						for (int i = 0; i < paramArr.length; i++) {
							if(paramArr[i].startsWith("Location=getDocs")) {
								newUrl += (paramArr[i].split("="))[0]+"="+docAPINew.getLatestRevision().getURIGETDOCS()+"&";
							}else {
								newUrl += paramArr[i]+"&";
							}
						}
					}
				}
		}
			
			
			
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		}
		if(newUrl.isEmpty())
			chain.doFilter(req, response);
		else
			resp.sendRedirect(newUrl.substring(0, newUrl.length()-1));
			
	}
	
	
	private HashMap getDocumentData(String docRecordKey) {
		HashMap map = new HashMap();
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		SqlTool.selectOneRecordToMap("CTS", "select f.REFERENCE_NUMBER, f.CREATION_DATE_HIJRI,f.CREATION_DATE, f.ATTACHMENT_DESCRIPTION "
				+ "from "+ctsSchema+".CTS_ATTACHMENT at, CTS.csfolder f where at.folder_id = f.dkey and at.dkey ="+docRecordKey,map);
		return map;
	}

	@Override
	public void init(FilterConfig arg0) throws ServletException 
	{
		// TODO Auto-generated method stub
	}

}