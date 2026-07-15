package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class DeliveryType  extends ACTSDBObject
{
	  public DeliveryType() throws Exception
	  {
	    super("CTS_DELIVERY_TYPE");
	  }
	  
	  public DeliveryType(String id) throws Exception
	  {
	    super("CTS_DELIVERY_TYPE", id);
	  }
	  
	  public static List<DeliveryType> getAllDeliveryTypes() throws Exception
	  {
	    CTSObjectsFactory<DeliveryType> fct = new CTSObjectsFactory(DeliveryType.class, "CTS_DELIVERY_TYPE");
	    return fct.list("select * from CTS_DELIVERY_TYPE");
	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "CTS_DELIVERY_TYPE";
	    public static final String DKEY 				= "DKEY";
	    public static final String DEL_NAME_AR 		    = "DEL_NAME_AR";
	    public static final String DEL_NAME_EN   		= "DEL_NAME_EN";
	  }
	}