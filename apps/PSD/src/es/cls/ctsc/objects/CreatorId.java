package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class CreatorId  extends ACTSDBObject
{
	  public CreatorId() throws Exception
	  {
	    super("CTS_FOLDER_CREATOR");
	  }
	  
	  public CreatorId(String id) throws Exception
	  {
	    super("CTS_FOLDER_CREATOR", id);
	  }
	  
	  public static List<CreatorId> getAllCreatorIds() throws Exception
	  {
	    CTSObjectsFactory<CreatorId> fct = new CTSObjectsFactory(CreatorId.class, "CTS_FOLDER_CREATOR");
	    return fct.list("select * from CTS_FOLDER_CREATOR");
	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "CTS_FOLDER_CREATOR";
	    public static final String DKEY 				= "DKEY";
	    public static final String CREATOR_NAME_EN 		= "CREATOR_NAME_EN";
	    public static final String CREATOR_NAME_AR 		= "CREATOR_NAME_AR";
	  }
}