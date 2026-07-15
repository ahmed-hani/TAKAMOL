package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class EditedById  extends ACTSDBObject
{
	  public EditedById() throws Exception
	  {
	    super("CTS_FOLDER_EDITOR");
	  }
	  
	  public EditedById(String id) throws Exception
	  {
	    super("CTS_FOLDER_EDITOR", id);
	  }
	  
	  public static List<EditedById> getAllEditedByIds() throws Exception
	  {
	    CTSObjectsFactory<EditedById> fct = new CTSObjectsFactory(EditedById.class, "CTS_FOLDER_EDITOR");
	    return fct.list("select * from CTS_FOLDER_EDITOR");
	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "CTS_FOLDER_EDITOR";
	    public static final String DKEY 				= "DKEY";
	    public static final String CREATOR_NAME_EN 		= "EDITOR_NAME_EN";
	    public static final String CREATOR_NAME_AR 		= "EDITOR_NAME_AR";
	  }
}