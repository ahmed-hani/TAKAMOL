package es.cls.ctsc.bookmark;

import java.io.File;

import org.json.JSONObject;

import com.aspose.words.Bookmark;
import com.aspose.words.BookmarkCollection;
import com.aspose.words.Document;
import com.aspose.words.DocumentBuilder;

import ects.srv.util.Utility;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.Template;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import net.sourceforge.barbecue.Barcode;
import net.sourceforge.barbecue.BarcodeFactory;
import net.sourceforge.barbecue.BarcodeImageHandler;

public class BookmarkFiller {

	private File myfile;

	public BookmarkFiller(File file) {
		this.myfile = file;
	}

	public File fillBookmarks(HashtableParams allparams) throws Exception {

		File ret = myfile;
		String ext = myfile.getPath().substring(myfile.getPath().lastIndexOf("."));
		
	//	String usingIISService = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "UsingIISService", "");
    	
        
      
		
		if (ext.equalsIgnoreCase(".doc") || ext.equalsIgnoreCase(".docx")) {
			TmpFile tmp=null;
			//  if(usingIISService.equalsIgnoreCase("yes")){
			 tmp = TmpFile.createNew("bookmark", ".docx", false);
			//  }else{
				  
			//		 tmp = TmpFile.createNew("bookmark", ".pdf", false);
			//  }
			Document doc = null;
			try 
			{
				doc = new Document(myfile.getPath());
				DocumentBuilder builder = new DocumentBuilder(doc);
				BookmarkCollection bookmarks = doc.getRange().getBookmarks();
				if (bookmarks.getCount() > 0) {
					
					for (Bookmark bookmark : bookmarks) {
						String name = bookmark.getName();
						Utility.addBookmarkValueToBuilder(builder, name, allparams.getString(name));
					}
					
					doc.save (tmp.getFileObject().getPath());
					ret = tmp.getFileObject();
				}
			} 
			finally {
				if (doc != null) {
					doc = null;// to close
				}
			}
		}
		return ret;
	}
	
	public String returnValue(String name, String val,String docType,String type)
	{
		val = replaceCharacters(val);
		return val;
	}
	
	public String replaceCharacters(String param){
		return param.replaceAll("0","\\\u0660").replaceAll("1","\\\u0661").replaceAll("2","\\\u0662")
				.replaceAll("3","\\\u0663").replaceAll("4","\\\u0664").replaceAll("5","\\\u0665")
				.replaceAll("6","\\\u0666").replaceAll("7","\\\u0667").replaceAll("8","\\\u0668")
				.replaceAll("9","\\\u0669");
	}
}