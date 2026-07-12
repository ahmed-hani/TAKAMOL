package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class FolderType  extends ACTSDBObject
{
	  public FolderType() throws Exception
	  {
			super(Table.TableName);
	  }
	  
	  public FolderType(String id) throws Exception
	  {
			super(Table.TableName,id);
	  }
	  
	  public static List<FolderType> getAllFolderType() throws Exception
	  {
	    CTSObjectsFactory<FolderType> fct = new CTSObjectsFactory(FolderType.class, Table.TableName);
	    return fct.list("select * from CTS_FOLDER_TYPE");
	  }
	  
//	  public static String getPrivacyNameById(String id)
//	    throws Exception
//	  {
//	    String name = "";
//	    CTSObjectsFactory<MainSubject> fct = new CTSObjectsFactory(MainSubject.class, "CTS_MAIN_SUBJECT");
//	    List<MainSubject> MainSubject = fct.list("select * from CTS_MAIN_SUBJECT WHERE DKEY = " + id);
//	    name = ((MainSubject)MainSubject.get(0)).getStringAttribute("PRIVACY_NAME_" + CurrentESSession.getPreferedUserLanguage(), ((MainSubject)MainSubject.get(0)).getStringAttribute("PRIVACY_NAME", ""));
//	    return name;
//	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "CTS_FOLDER_TYPE";
	    public static final String DKEY 				= "DKEY";
	    public static final String TYPE_NAME 	    	= "TYPE_NAME";
	    public static final String TYPE_NAME_AR 		= "TYPE_NAME_AR";
	  }
	  
	  
	}