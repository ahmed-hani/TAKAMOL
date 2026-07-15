package org.tempuri;

import org.datacontract.schemas._2004._07.activedirectory.UserInfo;
import org.datacontract.schemas._2004._07.activedirectory.UserInfoInBoth;

public class Client {
	
	public static void main(String[] args)
	{
		Service service = new Service();
		HeaderHandlerResolver handlerResolver = new HeaderHandlerResolver();
		service.setHandlerResolver(handlerResolver);
		
		IService port = service.getBasicHttpBindingIService();
		UserInfo auth =  port.getUserInfoByUserNameForMOE("mbayssari");//("mbayssari", "Az123456");
		System.out.println(auth.getEmployeeNumber().getValue());
		System.out.println(auth.getDisplayName().getValue());
	}
}
