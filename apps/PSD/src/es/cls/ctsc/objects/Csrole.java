package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class Csrole  extends ACTSDBObject
{
	  public Csrole() throws Exception
	  {
	    super(Table.TableName);
	  }
	  
	  public Csrole(String id) throws Exception
	  {
	    super(Table.TableName, id);
	  }
	  
	  public static List<Csrole> getAllCsRoles() throws Exception
	  {
	    CTSObjectsFactory<Csrole> fct = new CTSObjectsFactory(Csrole.class,Table.TableName);
	    return fct.list("select * from   CSROLE where   Agency_Code  is  not  null");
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
	    public static final String TableName 			= "CSROLE";
	    public static final String DKEY 				= "DKEY";
	    public static final String NAME 		= "NAME";
	    public static final String DESCRIPTION 		= "DESCRIPTION";
	    public static final String DESCRIPTION_AR			= "DESCRIPTION_AR";
	    public static final String AGENCY_CODE			= "AGENCY_CODE";
	  }
	}