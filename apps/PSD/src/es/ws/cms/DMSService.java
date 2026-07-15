package es.ws.cms;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;
import javax.jws.soap.SOAPBinding.Style;

//Service Endpoint Interface
//wsdlLocation = "http://localhost:8085/ECRA/ESCMSService?wsdl"
@WebService()
@SOAPBinding(style = Style.RPC)
public interface DMSService {

	@WebMethod
	public boolean updateTemplateDocument(String docId, byte[] docBytes, String fileName);

	// ~

}
