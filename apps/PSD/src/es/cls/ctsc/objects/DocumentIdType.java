package es.cls.ctsc.objects;

import java.util.List;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class DocumentIdType  extends ACTSDBObject
{
	  public DocumentIdType() throws Exception
	  {
	    super("CTS_DOCUMENT_TYPE");
	  }
	  
	  public DocumentIdType(String id) throws Exception
	  {
	    super("CTS_DOCUMENT_TYPE", id);
	  }
	  
	  public static List<DocumentIdType> getAllDocumentIdTypes() throws Exception
	  {
	    CTSObjectsFactory<DocumentIdType> fct = new CTSObjectsFactory(DocumentIdType.class, "CTS_DOCUMENT_TYPE");
	    return fct.list("select * from CTS_DOCUMENT_TYPE");
	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "CTS_DOCUMENT_TYPE";
	    public static final String DKEY 				= "DKEY";
	    public static final String DOC_NAME_EN 			= "DOC_NAME_EN";
	    public static final String DOC_NAME_AR 			= "DOC_NAME_AR";
	  }
}