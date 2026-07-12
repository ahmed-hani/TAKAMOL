package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class SignedById  extends ACTSDBObject
{
	  public SignedById() throws Exception
	  {
	    super("CTS_FOLDER_SIGN");
	  }
	  
	  public SignedById(String id) throws Exception
	  {
	    super("CTS_FOLDER_SIGN", id);
	  }
	  
	  public static List<SignedById> getAllSignedByIds() throws Exception
	  {
	    CTSObjectsFactory<SignedById> fct = new CTSObjectsFactory(SignedById.class, "CTS_FOLDER_SIGN");
	    return fct.list("select * from CTS_FOLDER_SIGN");
	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "CTS_FOLDER_SIGN";
	    public static final String DKEY 				= "DKEY";
	    public static final String CREATOR_NAME_EN 		= "SIGN_NAME_EN";
	    public static final String CREATOR_NAME_AR 		= "SIGN_NAME_AR";
	  }
}