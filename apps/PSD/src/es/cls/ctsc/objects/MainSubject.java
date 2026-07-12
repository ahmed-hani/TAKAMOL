package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class MainSubject  extends ACTSDBObject
{
	  public MainSubject() throws Exception
	  {
	    super("CTS_MAIN_SUBJECT");
	  }
	  
	  public MainSubject(String id) throws Exception
	  {
	    super("CTS_MAIN_SUBJECT", id);
	  }
	  
	  public static List<MainSubject> getAllMainSubjects() throws Exception
	  {
	    CTSObjectsFactory<MainSubject> fct = new CTSObjectsFactory(MainSubject.class, "CTS_MAIN_SUBJECT");
	    return fct.list("select * from CTS_MAIN_SUBJECT");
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
	    public static final String TableName 			= "CTS_MAIN_SUBJECT";
	    public static final String DKEY 				= "DKEY";
	    public static final String SUBJ_NAME_EN 		= "SUBJ_NAME_EN";
	    public static final String SUBJ_NAME_AR 		= "SUBJ_NAME_AR";
	  }
	}