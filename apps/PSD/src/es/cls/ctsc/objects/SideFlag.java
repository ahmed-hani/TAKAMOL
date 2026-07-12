package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class SideFlag  extends ACTSDBObject
{
	  public SideFlag() throws Exception
	  {
	    super("LKP_SIDE_FLAG");
	  }
	  
	  public SideFlag(String id) throws Exception
	  {
	    super("LKP_SIDE_FLAG", id);
	  }
	  
	  public static List<SideFlag> getAllSideFlags() throws Exception
	  {
	    CTSObjectsFactory<SideFlag> fct = new CTSObjectsFactory(SideFlag.class, "LKP_SIDE_FLAG");
	    return fct.list("select * from LKP_SIDE_FLAG");
	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "LKP_SIDE_FLAG";
	    public static final String DKEY 				= "DKEY";
	    public static final String REC_NAME_AR 	    	= "DESCRIPTION_AR";
	    public static final String REC_NAME_EN 		    = "DESCRIPTION_EN";
	  }
	}