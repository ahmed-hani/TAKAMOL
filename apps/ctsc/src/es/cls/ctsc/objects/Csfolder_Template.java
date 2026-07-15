package es.cls.ctsc.objects;

import com.aspose.cells.Workbook;
import com.aspose.cells.WorksheetCollection;
import com.aspose.pdf.Image;
import com.aspose.pdf.MarginInfo;
import com.aspose.pdf.Page;
import com.aspose.pdf.PageCollection;
import com.aspose.pdf.PageInfo;
import com.aspose.pdf.PageSize;
import com.aspose.pdf.Paragraphs;
import com.aspose.pdf.Rectangle;
import com.aspose.pdf.facades.PdfPageEditor;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESSimpleDateFormat;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ESDocRevision;
import es.cls.doc.ESDocVersion;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.driver.GETDOCS;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

public class Csfolder_Template
  extends ACTSDBObject
{
  public Csfolder_Template()
    throws Exception
  {
    super("CSFOLDER_TEMPLATE");
  }
  
  public Csfolder_Template(String id)
    throws Exception
  {
    super("CSFOLDER_TEMPLATE", id);
  }
  private  String createDraft(){
	  Csfolder_Template csfolder_Template; 
	  try {
			csfolder_Template = new Csfolder_Template();
		   csfolder_Template.save();
		   return csfolder_Template.getID();
	} catch (Exception e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}
	return null;
  }
  
 
  
  
  
  public String getCsfolder_Template(String TRANSFER_ID,String  Document_Category_Id)
    throws Exception
  {
    CTSObjectsFactory<Csfolder_Template> fct = new CTSObjectsFactory(Csfolder_Template.class, "CSFOLDER_TEMPLATE");
    String sql = "select DKEY from CSFOLDER_TEMPLATE where TRANSFER_ID = '" + TRANSFER_ID + "' and " + "Document_Category_Id = '" + Document_Category_Id+"'"   ;
    List<Csfolder_Template> att = fct.list(sql);
    if(att !=  null && att.size()>0){
    return	att.get(0).getStringAttribute("DKEY", "");
    }
    return "0";
  }
 
 
  
 
  
  public static final class Table
  {
    public static final String TableName = "CSFOLDER_TEMPLATE";
    public static final String DKEY = "DKEY";
    public static final String FOLDERID = "FOLDER_ID";
    public static final String TRANSFERID = "TRANSFER_ID";
    public static final String Document_Category_Id = "Document_Category_Id";
	public static String getTablename() {
		return TableName;
	}
	public static String getDkey() {
		return DKEY;
	}
	public static String getFolderid() {
		return FOLDERID;
	}
	public static String getTransferid() {
		return TRANSFERID;
	}
	public static String getDocumentCategoryId() {
		return Document_Category_Id;
	}
  
  }
  
  
 
}
