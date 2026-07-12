package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyInboundServices.version._0_1;

import javax.jws.WebMethod;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;
import javax.jws.soap.SOAPBinding.Style;

@WebService
@SOAPBinding(style = Style.RPC)
public interface YesserService {

	@WebMethod
	public boolean updateTemplateDocument(String docId, byte[] docBytes, String fileName);

	// ~

}
