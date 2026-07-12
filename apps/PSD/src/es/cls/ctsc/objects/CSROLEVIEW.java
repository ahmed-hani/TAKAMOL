package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class CSROLEVIEW  extends ACTSDBObject
{
	  public CSROLEVIEW() throws Exception
	  {
	    super(Table.TableName);
	  }
	  
	  public CSROLEVIEW(String id) throws Exception
	  {
	    super(Table.TableName, id);
	  }
	  
	  public static List<CSROLEVIEW> getAllCsRoles() throws Exception
	  {
	    CTSObjectsFactory<CSROLEVIEW> fct = new CTSObjectsFactory(CSROLEVIEW.class,Table.TableName);
	    return fct.list("select * from   CSROLEVIEW where   Agency_Code  is  not  null");
	  }
	  
 
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "CSROLEVIEW";
	    public static final String DKEY 				= "DKEY";
	    public static final String NAME 		= "NAME";
	    public static final String DESCRIPTION 		= "DESCRIPTION";
	    public static final String DESCRIPTION_AR			= "DESCRIPTION_AR";
	    public static final String AGENCY_CODE			= "AGENCY_CODE";
	  }
	}