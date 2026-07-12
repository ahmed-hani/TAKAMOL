package es.ws.cms;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Resource;
import javax.jws.WebMethod;
import javax.jws.WebService;
import javax.security.auth.Subject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.xml.ws.WebServiceContext;
import javax.xml.ws.handler.MessageContext;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.codehaus.groovy.syntax.Types;

import com.aspose.words.SaveFormat;

import es.cls.core.CoreService;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.TableDesc;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.security.login.PrincipalUserCode;
import es.cls.core.security.login.callback.CallbackHandlerFactory;
import es.cls.core.security.login.callback.CallbackHandlerImpl;
import es.cls.core.security.login.replace.LoginContext;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.tools.SqlTool;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRevision;
import es.cls.pool.TmpFile;

@WebService(endpointInterface = "es.ws.cms.DMSService")
public class DMSServiceImpl implements DMSService {

	@Resource
    private WebServiceContext wsContext;
    
    private String userName = StringUtils.EMPTY;
    private String password = StringUtils.EMPTY;
    
    private static final String DPORTAL_DBNAME = "dPortal";
    private static final String DMS_CONTENTTYPE = "DMSCONTENTTYPE";
    
    
	

	@Override
	public boolean updateTemplateDocument(String docId, byte[] docBytes, String fileName) {
		try {
			File f = new File(docId);
			FileUtils.writeByteArrayToFile(f, docBytes);
			
			// Convert word file to pdf
			// Convert the word to pdf
			FileOutputStream fout = null;
			TmpFile tpFile = TmpFile.createNew(f.getName(), ".pdf", true);
			fout = new FileOutputStream(tpFile.getFileObject());
			com.aspose.words.Document wordDocument = new com.aspose.words.Document(f.getPath());
			wordDocument.save(fout, SaveFormat.PDF);
			fout.close();
			
			
			 ESDocRecord  docRec  = new ESDocRecord("CTS","CTS_ATTACHMENT",String.valueOf(docId));
		      ESDoc[] docs = ESDoc.fromRecord(docRec);
		      ESDoc lastDoc = null;
		      for(ESDoc esdoc : docs){
		       lastDoc = esdoc;
		      }
		      ESDocAPI docAPI = new ESDocAPI("dPortal", lastDoc.getLatestRevision().getId());
			ESDocParams doc = new  ESDocParams(tpFile.getFileObject());
			//String basename = "miled";//FilenameUtils.getBaseName(lastDoc.getDocName());
			doc.setDocName(tpFile.getFileObject().getName());
			doc.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			doc.setUser("admin");
			doc.setDescription("Edit in Word");
		      
		      docAPI.lock();
		      docAPI. addRevision(doc);
		      docAPI.unlock();
//		      newId = docAPI.getLatestRevision().getId();			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return true;
	}
	
}