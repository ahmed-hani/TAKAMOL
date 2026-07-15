package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class DirectResponsible  extends ACTSDBObject
{
	  public DirectResponsible() throws Exception
	  {
	    super("CTS_DOCUMENT_SERVICE_TYPE");
	  }
	  
	  public DirectResponsible(String id) throws Exception
	  {
	    super("CTS_DOCUMENT_SERVICE_TYPE", id);
	  }
	  
	  public static List<DirectResponsible> getAllDirectResponsibles() throws Exception
	  {
	    CTSObjectsFactory<DirectResponsible> fct = new CTSObjectsFactory(DirectResponsible.class, "CTS_DIRECT_RESPONSIBLE");
	    return fct.list("select * from CTS_DIRECT_RESPONSIBLE");
	  }
	  
//	  public static String getPrivacyNameById(String id)
//	    throws Exception
//	  {
//	    String name = "";
//	    CTSObjectsFactory<ServiceType> fct = new CTSObjectsFactory(ServiceType.class, "CTS_DOCUMENT_SERVICE_TYPE");
//	    List<ServiceType> ServiceType = fct.list("select * from CTS_DOCUMENT_SERVICE_TYPE WHERE DKEY = " + id);
//	    name = ((ServiceType)ServiceType.get(0)).getStringAttribute("PRIVACY_NAME_" + CurrentESSession.getPreferedUserLanguage(), ((ServiceType)ServiceType.get(0)).getStringAttribute("PRIVACY_NAME", ""));
//	    return name;
//	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 		= "CTS_DIRECT_RESPONSIBLE";
	    public static final String DKEY 			= "DKEY";
	    public static final String RESP_NAME_AR 	= "RESP_NAME_AR";
	    public static final String RESP_NAME_EN 	= "RESP_NAME_EN";
	  }
	}