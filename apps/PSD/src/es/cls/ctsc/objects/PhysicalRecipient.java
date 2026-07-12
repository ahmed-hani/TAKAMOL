package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class PhysicalRecipient  extends ACTSDBObject
{
	  public PhysicalRecipient() throws Exception
	  {
	    super("CTS_PHYSICAL_RECIPIENT");
	  }
	  
	  public PhysicalRecipient(String id) throws Exception
	  {
	    super("CTS_PHYSICAL_RECIPIENT", id);
	  }
	  
	  public static List<PhysicalRecipient> getAllPhysicalRecipients() throws Exception
	  {
	    CTSObjectsFactory<PhysicalRecipient> fct = new CTSObjectsFactory(PhysicalRecipient.class, "CTS_PHYSICAL_RECIPIENT");
	    return fct.list("select * from CTS_PHYSICAL_RECIPIENT");
	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "CTS_PHYSICAL_RECIPIENT";
	    public static final String DKEY 				= "DKEY";
	    public static final String REC_NAME_AR 	    	= "REC_NAME_AR";
	    public static final String REC_NAME_EN 		    = "REC_NAME_EN";
	  }
	}