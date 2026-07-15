package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class ServiceType  extends ACTSDBObject
{
	  public ServiceType() throws Exception
	  {
	    super("CTS_DOCUMENT_SERVICE_TYPE");
	  }
	  
	  public ServiceType(String id) throws Exception
	  {
	    super("CTS_DOCUMENT_SERVICE_TYPE", id);
	  }
	  
	  public static List<ServiceType> getAllServiceTypes() throws Exception
	  {
	    CTSObjectsFactory<ServiceType> fct = new CTSObjectsFactory(ServiceType.class, "CTS_DOCUMENT_SERVICE_TYPE");
	    return fct.list("select * from CTS_DOCUMENT_SERVICE_TYPE");
	  }
	  
	  public static List<ServiceType> getAllAttachmentServiceTypes() throws Exception
	  {
	    CTSObjectsFactory<ServiceType> fct = new CTSObjectsFactory(ServiceType.class, "CTS_DOCUMENT_SERVICE_TYPE");
	    return fct.list("select * from CTS_ATT_DOCTYPE where IS_ACTIVE =1");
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
	    public static final String TableName 				= "CTS_DOCUMENT_SERVICE_TYPE";
	    public static final String SERVICE_ID 				= "SERVICE_ID";
	    public static final String DOCTYPE_ID 				= "DOCTYPE_ID";
	    public static final String NAME_AR 					= "NAME_AR";
	    public static final String NAME_EN 					= "NAME_EN";
	    public static final String DESCRIPTION				= "DESCRIPTION";
	    public static final String PARENT_ID 				= "PARENT_ID";
	    public static final String CODE 					= "CODE";
	    public static final String DEPARTMENT_ID 			= "DEPARTMENT_ID";
	    public static final String DEFAULT_SUBJECT_AR 		= "DEFAULT_SUBJECT_AR";
	    public static final String DEFAULT_SUBJECT_EN 		= "DEFAULT_SUBJECT_EN";
	    public static final String LABEL_NAME         		= "LABEL_NAME";
	    public static final String TRANSFER_ACTION_ID 		= "TRANSFER_ACTION_ID";
	    public static final String REQUIRED_PAPERS    		= "REQUIRED_PAPERS";
	    public static final String IS_ACTIVE                = "IS_ACTIVE";
	    public static final String LAST_MODIFIED_BY_USER_ID = "LAST_MODIFIED_BY_USER_ID";
	    public static final String LAST_MODIFIED_DATE 		= "LAST_MODIFIED_DATE";
	    public static final String CREATED_BY_USER_ID 		= "CREATED_BY_USER_ID";
	    public static final String CREATION_DATE 			= "CREATION_DATE";
	    public static final String LBL_NAME 				= "LBL_NAME";
	  }
	}