package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class SubSubject  extends ACTSDBObject
{
	  public SubSubject() throws Exception
	  {
	    super("CTS_SUB_SUBJECT");
	  }
	  
	  public SubSubject(String id) throws Exception
	  {
	    super("CTS_SUB_SUBJECT", id);
	  }
	  
	  public static List<SubSubject> getAllSubSubjects() throws Exception
	  {
	    CTSObjectsFactory<SubSubject> fct = new CTSObjectsFactory(SubSubject.class, "CTS_SUB_SUBJECT");
	    return fct.list("select * from CTS_SUB_SUBJECT");
	  }
	  
//	  public static String getPrivacyNameById(String id)
//	    throws Exception
//	  {
//	    String name = "";
//	    CTSObjectsFactory<SubSubject> fct = new CTSObjectsFactory(SubSubject.class, "CTS_SUB_SUBJECT");
//	    List<SubSubject> SubSubject = fct.list("select * from CTS_SUB_SUBJECT WHERE DKEY = " + id);
//	    name = ((SubSubject)SubSubject.get(0)).getStringAttribute("PRIVACY_NAME_" + CurrentESSession.getPreferedUserLanguage(), ((SubSubject)SubSubject.get(0)).getStringAttribute("PRIVACY_NAME", ""));
//	    return name;
//	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "CTS_SUB_SUBJECT";
	    public static final String DKEY 				= "DKEY";
	    public static final String SUBJ_NAME_EN 		= "SUBJ_NAME_EN";
	    public static final String SUBJ_NAME_AR 		= "SUBJ_NAME_AR";
	    public static final String MAIN_SUBJECT			= "MAIN_SUBJECT";
	  }
	}