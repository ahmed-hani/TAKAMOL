package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class ServiceSubType  extends ACTSDBObject
{
	  public ServiceSubType() throws Exception
	  {
	    super("CTS_DOCUMENT_SERVICE_SUBTYPE");
	  }
	  
	  public ServiceSubType(String id) throws Exception
	  {
	    super("CTS_DOCUMENT_SERVICE_SUBTYPE", id);
	  }
	  
	  public static List<ServiceSubType> getAllServiceSubTypes() throws Exception
	  {
	    CTSObjectsFactory<ServiceSubType> fct = new CTSObjectsFactory(ServiceSubType.class, "CTS_DOCUMENT_SERVICE_SUBTYPE");
	    return fct.list("select * from CTS_DOCUMENT_SERVICE_SUBTYPE");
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
	    public static final String TableName 				= "CTS_DOCUMENT_SERVICE_SUBTYPE";
	    public static final String DKEY 				= "DKEY";
	    public static final String NAME_AR 					= "NAME_AR";
	    public static final String NAME_EN 					= "NAME_EN";
	    public static final String DESCRIPTION				= "DESCRIPTION";
	    public static final String SERVICE_ID 				= "SERVICE_ID";
	  
	  }
	}