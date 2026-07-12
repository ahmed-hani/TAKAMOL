package es.cls.ais.universalviewer;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.jdom.CDATA;
import org.jdom.Element;
import org.jdom.output.Format;
import org.jdom.output.XMLOutputter;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.ais.AisParams;
import es.cls.ais.AisService;
import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.ais.universalviewer.cache.Page;
import es.cls.ais.universalviewer.cache.ViewerFile;
import es.cls.ais.universalviewer.cache.ViewerFile.cacheStatus;
import es.cls.ais.universalviewer.signature.SignatureDBObj;
import es.cls.ais.universalviewer.signature.SignatureDBStore;
import es.cls.bam.BamToolsExt;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.barcode.BarcodeProviderImpl.BarcodeTypes;
import es.cls.core.barcode.BarcodeZxing;
import es.cls.core.barcode.BarcodeZxingExt;
import es.cls.core.container.ParamContainer.Param;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.Base64String;
import es.cls.core.tools.ESException;
import es.cls.coreext.documents.CoreExtDoc;
import es.cls.coreext.helper.DomHelper;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRevision;
import es.cls.pool.TmpFile;
import es.cls.uri.driver.ESDB;

/**
 * class used to dispatch the actions of the File Viewer client
 * 
 * @author EVER TEAM
 * 
 */
public class ViewerDispatcher {
    private clsParams params;

    private String    sCmd;

    private String    error;

    private Element   eltReturnFm;

    private boolean isFmProcess;
    
    private boolean isSentFile;

    /**
     * constructor with clsParams
     * 
     * @param params
     */
    public ViewerDispatcher(clsParams params) {
        this.params = params;
        this.sCmd = getParamS("Command", null);
        eltReturnFm = new Element("VIEWERFILE");
        isFmProcess=false;
        isSentFile = false;
    }

    /**
     * 
     * @return the current command
     */
    public String getCommand() {
        return sCmd;
    }
    
    public boolean getisFmProcess(){
        return isFmProcess;
    }
    
    public boolean getisSentFile(){
        return isSentFile;
    }
    

    /**
     * Obtain a String parameter
     * 
     * @param sParamName
     *            Parameter name
     * @param sDefaultValue
     *            Default value
     * @return parameter value
     */
    protected String getParamS(String sParamName, String sDefaultValue) {
        String sReturn = null;

        sReturn = params.getParam(sParamName);

        if (sReturn == null) {
            sReturn = sDefaultValue;
        }
        return sReturn;
    }
    
    /**
     * Obtain a Long parameter
     * 
     * 
     * @param sParamName
     *            Parameter name
     * @param lDefaultValue
     *            Default value
     * @return parameter value
     */
    protected long getParamL(String sParamName, long lDefaultValue) {
        return getParamL(sParamName, new Long(lDefaultValue)).longValue();
    }

    /**
     * Obtain a Long parameter
     * 
     * @param htParams
     *            hash parameters
     * @param sParamName
     *            Parameter name
     * @param lDefaultValue
     *            Default value
     * @return parameter value
     */
    private Long getParamL(String sParamName, Long lDefaultValue) {
        Long lReturn = null;

        String sValue = getParamS(sParamName, null);
        if (sValue != null) {
            try {
                lReturn = new Long(sValue);
            }
            catch (Exception e) {
                lReturn = null;
                clsStaticData.tra.info("Error on parsing " + sParamName + "=" + String.valueOf(lDefaultValue));
            }
        }

        if (lReturn == null) {
            lReturn = lDefaultValue;
        }
        return lReturn;
    }
    
    /**
	 * Obtain a boolean parameter
	 * 
	 * @param sParamName
	 *            Parameter name
	 * @param bDefaultValue
	 *            Default value
	 * @return parameter value
	 */
	protected boolean getParamB(String sParamName, boolean bDefaultValue) {
		boolean bReturn = bDefaultValue;
		if (params != null) {
			String val = params.getParam(sParamName);
			if (val != null) {
				bReturn = val.equalsIgnoreCase(String.valueOf(true));
			}

		}
		return bReturn;
	}
   
    private void setError(String sError) {
        this.error = sError;
        eltReturnFm.removeContent();
        eltReturnFm.setAttribute("status", "error");
        eltReturnFm.setText(sError);

    }

    /**
     * @return the error
     */
    public String getError() {
        return error;
    }

    /**
     * @return true if the action has error
     */
    public boolean hasError() {
        return error != null && error.length() > 0;
    }
    
    /**
     * execute the Viewer command
     * 
     * @return JDOM Element representing the result to be sent to the client viewer
     */
    public Element executeTask() {

        try {
            if (sCmd == null || sCmd.length() == 0) {
                sCmd = "getStatus";
            }
            else {
                if (CurrentESSession.isGuestUser()) {
                    throw new ESException("AuthenticationFailed", null);
                }
            }
            clsStaticData.tra.debug("ESVIEWER>> Executing " + "cmd_" + sCmd.toLowerCase());
            Method mMeth = getClass().getDeclaredMethod("cmd_" + sCmd.toLowerCase(), (Class[]) null);
            mMeth.invoke(this, (Object[]) null);

        }
        catch (NoSuchMethodException nsme) {
            // unknown command
            setError("The '" + sCmd + "' action is not defined yet");

        }
        catch (SecurityException se) {
            // command unaccessible (should not happen since we have all rights
            // on this class)
            setError("The '" + sCmd + "' action is not available");

        }
        catch (IllegalAccessException iae) {
            // illegal access to command (should not happen)
            setError("The '" + sCmd + "' action is unaccessible");

        }
        catch (IllegalArgumentException iae) {
            // my mistake in that case
            setError("The developper made a mistake in his coding");

        }
        catch (InvocationTargetException ite) {
            // command generated an exception
            Throwable e = ite.getTargetException();
            String sEMessage = "";
            String sClassName = e.getClass().getName();

            e.printStackTrace();

            sEMessage = "(" + sClassName + ": " + e.getMessage() + ")";

            String sError = "Error while executing the '" + sCmd + "' command:  " + sEMessage;
            setError(sError);
        }
        catch (Exception e) {
            setError(e.getMessage());
        }

        return eltReturnFm;
    }
    private void auditTrail(String fileuri , String actionName)
    throws Exception
    {
    	ESDocAPI doc = new ESDocAPI(fileuri); 
        BamToolsExt.logActionViewer(actionName, doc.getLatestRevision().getURIGETDOCS(), "");
    }
    /*
     * #############################################################
     * EverSuite Viewer used actions
     * #############################################################
     */
    
    protected void cmd_loadfileinfo() throws Exception {
        String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        ESDocAPI doc = new ESDocAPI(fileuri); 
        if(doc.getRight(ESDocAPI.RIGHT_VIEW))
        {
            ViewerFile cache= new ViewerFile(fileuri);
            cacheStatus status = cache.getStatus();
                
            
            ESDocRevision docRev = doc.getLatestRevision();
            boolean isAlreadyLocked = false;
            if(docRev.isLocked()) 
            {
                if(docRev.getLockUser().equalsIgnoreCase(CurrentESSession.getUserCode()))
                {
                    isAlreadyLocked = true;
                }
            }
            if (status != cacheStatus.completed && status != cacheStatus.underconstruction)
            {
                cache.buildCache();
            } 
            else 
            {
                eltReturnFm.addContent(cache.getFileinfo().toJdom(false));
            }
            eltReturnFm.setAttribute("status", cache.getStatus().toString());
            eltReturnFm.setAttribute("isAlreadyLocked", String.valueOf(isAlreadyLocked));
        } 
        else
        {
            throw new Exception( clsStaticData.transKeyWord("RightDeniedForThisDocument", CurrentESSession.getPreferedUserLanguage()) + " : " + ESDocAPI.RIGHT_VIEW, null);
        }
    }
    
    protected void cmd_loadremainingpages() throws Exception {
        String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        Long idx = getParamL("FromPage", 2);
        ViewerFile cache= new ViewerFile(fileuri);
        eltReturnFm.setAttribute("status", cache.getStatus().toString());
        eltReturnFm.addContent(cache.getFileinfo().getAvailablePages(idx.intValue()));
    }
    
    protected void cmd_lockdoc() throws Exception {
        String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        ESDocAPI doc = new ESDocAPI(fileuri); 
        BamToolsExt.logActionViewer(BamActionsViewer.Actions.CHECKOUT, doc.getLatestRevision().getURIGETDOCS(), "");
        String checkout = "";
        ESDocRevision docRev = doc.getLatestRevision();
        if(docRev.isLocked()) {
            checkout = "error";
            eltReturnFm.addContent(clsStaticData.transKeyWord("DocumentIsLockedBy", CurrentESSession.getPreferedUserLanguage()) + " " + docRev.getLockUser());
        } else {
            doc.lock();
            checkout = "locked";
        }
        eltReturnFm.setAttribute("checkout", checkout);
    }
    
    protected void cmd_unlockdoc() throws Exception {
        String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        ViewerFile cache= new ViewerFile(fileuri);
        cache.delete();
        ESDocAPI doc = new ESDocAPI(fileuri);     
        doc.unlock();
    }
    
    protected void cmd_rotate() throws Exception {
        String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        Long pageIndex = getParamL("PageIndex", 1);
        Long rotation = getParamL("Rotation", 0);
        ViewerFile cache= new ViewerFile(fileuri);
        eltReturnFm.addContent(cache.rotate(pageIndex.intValue(), rotation.intValue()));
    }
    protected void cmd_getocrvalue() throws Exception {
    	String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
    	String rtl = getParamS("rtl", "EN");
    	String annotParams = getParamS("annotation", "");
    	ViewerFile cache = new ViewerFile(fileuri);
    	JSONObject jsonObj = new JSONObject(annotParams);
    	String indexStr = getParamS("index", "-1");
    	jsonObj.put("rtl", rtl);
    	int index = Integer.parseInt(indexStr);
    	Map<String,Object> map = cache.doOcr(jsonObj,index);
/*    	byte[] imgBytes = cache.getAnnotationImage(jsonObj);
    	Base64String base64 = new Base64String(imgBytes);*/
    	if(map.containsKey("result"))
    		eltReturnFm.addContent(String.valueOf(map.get("result")));
    	
//    	FileOutputStream f = new FileOutputStream( new File("C:\\Users\\ikh\\Desktop\\b.txt"));
//    	f.write(String.valueOf(map.get("result")).getBytes("UTF-8"));
//    	f.close();
    }
    protected void cmd_reorder() throws Exception {
        String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        Long oldIndex = getParamL("OldIndex", -1);
        Long newIndex = getParamL("NewIndex", -1);
        ViewerFile cache= new ViewerFile(fileuri);
        cache.reorder(oldIndex.intValue(), newIndex.intValue());
    }
    protected void cmd_deletepage() throws Exception {
    	String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
    	auditTrail(fileuri, BamActionsViewer.Actions.DELETEPAGE);
    	String indexStr = getParamS("index", "-1");
    	int index = Integer.parseInt(indexStr);
    	ViewerFile cache= new ViewerFile(fileuri);
    	cache.deletePageAtIndex(index);
    }
    protected void cmd_moveattachedimgtofileviewer() throws Exception {
    	insertImageInTheViewer(false);
    }
	protected void cmd_replace() throws Exception {
		insertImageInTheViewer(true);
	}
	
	private void insertImageInTheViewer(boolean replace) throws Exception
	{
		ArrayList<Page> arr = new ArrayList();
		Element reslt = null;
		Page  page;
		XMLOutputter outputter = new XMLOutputter(Format.getPrettyFormat());
		
		String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
		String indexStr = getParamS("index", "-1");
		String fileMetadata = getParamS("fileMetadata", "{}");
		JSONObject jsonObject = new JSONObject(fileMetadata);
		int index = Integer.parseInt(indexStr);
		ViewerFile cache= new ViewerFile(fileuri);
		arr = cache.moveattachedimgtofileviewer(index,jsonObject,replace);

		for(int i = 0; i<arr.size();i++)
		{
			page = arr.get(i);
			reslt = page.toJdom(false);
			eltReturnFm.addContent(reslt);
		}
		/*
		String xmlString = outputter.outputString(eltReturnFm);
		System.out.println("viewerDispatcher/insertImageInTheViewer/eltReturnFm(after adding the content): \n"+xmlString);
		*/
	}
	
    protected void cmd_insertpage() throws Exception {
    	String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
    	auditTrail(fileuri, BamActionsViewer.Actions.ADDPAGE);
    	int index = Integer.parseInt(getParamS("index", "-1"));
    	ViewerFile cache= new ViewerFile(fileuri);
    	JSONObject imageMetadata = new JSONObject(getParamS("data", "{}"));
    	Element reslt = cache.insertpage(index,imageMetadata);
    	/*JSONArray arrJson = new JSONArray();
        arrJson.put(reslt);
        sendJsonObjectsToClient(arrJson);*/
    	eltReturnFm.addContent(reslt);
    }
    
    protected void cmd_download() throws Exception {
    	//bamTools.logActionViewer(BamActionsViewer.Actions.OPEN, doc.getLatestRevision().getURIGETDOCS(), ""); 
        String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        auditTrail(fileuri, BamActionsViewer.Actions.DOWNLOAD);
        String withAnnots = getParamS("WithAnnotation", "false");
        ViewerFile cache= new ViewerFile(fileuri);
        File file = cache.download(Boolean.valueOf(withAnnots));
        downloadFile(file);
    }
    
    protected void cmd_getannotationimage() throws Exception {
        String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        auditTrail(fileuri, BamActionsViewer.Actions.ADDANNOTATION);
        String annotParams = getParamS("annotation", "");
        ViewerFile cache = new ViewerFile(fileuri);
        JSONObject jsonObj = new JSONObject(annotParams);
        byte[] imgBytes = cache.getAnnotationImage(jsonObj);
        Base64String base64 = new Base64String(imgBytes);
        eltReturnFm.addContent(new CDATA(base64.toString()));
    }
    
    protected void cmd_saveannotations() throws Exception 
    {
        String fileuri 		= getParamS(AisParams.PARAM_LOCATION, "");
        String annotations 	= getParamS("annotations", null);
        String opperations 	= getParamS("opperations", "[]");
        if(annotations != null) 
        {
            JSONArray opperationsJson = (null == opperations || "".equals(opperations))? null:new JSONArray(opperations);
            JSONArray annotationsJson = new JSONArray(annotations);
            ViewerFile cache = new ViewerFile(fileuri);
            if(opperationsJson!=null)cache.saveOperations(opperationsJson,annotationsJson);
            cache.saveAnnotations(annotationsJson);
        }
    }
    protected void cmd_checkin() throws Exception 
    {
    	String filePath = null;
        String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        ESDocAPI doc = new ESDocAPI(fileuri); 
        BamToolsExt.logActionViewer(BamActionsViewer.Actions.CHECKIN, doc.getLatestRevision().getURIGETDOCS(), "");
        String annotations = getParamS("annotations", null);
        String checkInComments = getParamS("Comments", "");
        ViewerFile cache = new ViewerFile(fileuri);
        String newUri;
        if(annotations != null) 
        {
            JSONArray arrJson = new JSONArray(annotations);
            cache.saveAnnotations(arrJson);
            filePath = cache.saveSignatures(arrJson);
        }
        newUri = cache.checkInDocument(checkInComments, filePath,null);
        eltReturnFm.addContent(newUri);
    }
    
    protected void cmd_loadpageannotations() throws Exception {
        String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        Long pageIndex = getParamL("PageIndex", -1);
        ViewerFile cache = new ViewerFile(fileuri);
        Vector<IAnnotation> vAnnotations = cache.getPageAnnotations(pageIndex.intValue());
        JSONArray arrJson = new JSONArray();
        for (int i = 0; i < vAnnotations.size(); i++) {
            arrJson.put(vAnnotations.get(i).getJsonObj());
        }
        sendJsonObjectsToClient(arrJson);
    }
    
    protected void cmd_getallfonts() throws Exception {
        Element eltFont = null;
        Element eltFontName = null;
        GraphicsEnvironment e = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Font[] fonts = e.getAllFonts(); // Get the fonts
        for (Font f : fonts) {
            eltFont = new Element("FONT");
            
            eltFontName = new Element("NAME");
            eltFontName.setContent(new CDATA(f.getFontName()));
            eltFont.addContent(eltFontName);
            eltReturnFm.addContent(eltFont);
        }
    }
    
    protected void cmd_getbarcodetypes() {
        Element eltBcode = null;
        Element eltBcodeName = null;
        BarcodeZxingExt bcodeProv = (BarcodeZxingExt) new BarcodeZxing();        
        Vector<BarcodeTypes> vBcodeTypes = bcodeProv.getSupportedBarcodeTypes();
        for (BarcodeTypes bcodetype : vBcodeTypes) {
            eltBcode = new Element("BCODETYPE");

            eltBcodeName = new Element("NAME");
            eltBcodeName.setContent(new CDATA(bcodetype.toString()));
            eltBcode.addContent(eltBcodeName);
            eltReturnFm.addContent(eltBcode);
        }
    }
    
    protected void cmd_loadsignatures() throws Exception
    {
    	Element eltret = new Element("SAIFDOCS");
    	Element eltDoc = null;
    	CoreExtDoc doc = null;
        SignatureDBStore dbStore = new SignatureDBStore();
        List<SignatureDBObj> signatures = dbStore.getUserSignatures(CurrentESSession.getUserCode());
        for (SignatureDBObj item : signatures) {
            ESDocAPI docApi = new ESDocAPI(item.getImageURI().toString());
            ESDocRecord record = docApi.getRecord();
            ESDB esdb = new ESDB(record);
            doc = new CoreExtDoc(esdb.toString(), docApi);
            eltDoc = doc.toJdom();
            DomHelper.addElement(eltDoc, "SHOWTITLE", String.valueOf(item.isShowTitle()));
            DomHelper.addElement(eltDoc, "TITLE", item.getTitle());
            DomHelper.addElement(eltDoc, "SIGNNAME", item.getName());
            eltret.addContent(eltDoc);
        }
       
		eltReturnFm.addContent(eltret);
    }
    
protected void cmd_addnewsignature() throws Exception {
		
	    Element eltStatus = null;
	    SignatureDBObj signatureDBObj = new SignatureDBObj();
		SignatureDBStore store 	 = new SignatureDBStore();
		String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        ESDocAPI doc = new ESDocAPI(fileuri); 
        BamToolsExt.logActionViewer(BamActionsViewer.Actions.ADDSIGNATURE, doc.getLatestRevision().getURIGETDOCS(), "");
		String uploadedText      = getParamS("uploadedText", "");
		String uploadedTextPath  = clsStaticData.getContextPath() + "/" + uploadedText;
		String certificateText   = "";
		String certificatePwd    = getParamS("certificatePwd", "");
		String title             = getParamS("titles", "");
		String name              = getParamS("name" , "");
		String userCode          = CurrentESSession.getUserCode();
		File keyStoreFile        = null;
		boolean showTitle        = getParamB("showLabel", false);
		File signatureImage      = new File(uploadedTextPath);
		eltStatus                = new Element("STATUS");
	    signatureDBObj = store.getCertificate(userCode);
		if(signatureDBObj == null)
		{
			eltStatus.addContent("failure");
		}
		else
		{
			eltStatus.addContent("success");
			certificatePwd  = signatureDBObj.getKeyStorePassword();
			certificateText = signatureDBObj.getKeyStoreURI().getFileObject().getPath();
			keyStoreFile        = new File(certificateText);
			store.addSignature(CurrentESSession.getUserCode(), certificatePwd, title, showTitle, "dummy", signatureImage, keyStoreFile,name,uploadedText);
		}
		
		eltReturnFm.addContent(eltStatus);
	}
	
	protected void cmd_modifysignature() throws Exception {
		SignatureDBStore store 	 = new SignatureDBStore();
		String name      = getParamS("name", "");
		String dkey      = getParamS("dkey", "");
		store.modifySignature(dkey,name);
	}
	
	protected void cmd_checkcertificatexist() throws Exception {
		Element eltStatus = null;
		
		SignatureDBStore store 	 = new SignatureDBStore();
		String userCode          = CurrentESSession.getUserCode();
		 Object obj              = store.getCertificate(userCode);
		 eltStatus               = new Element("STATUS");
		 
		 if(obj == null)
		 {
			 eltStatus.addContent("failure");
		 }
		 else
		 {
			 eltStatus.addContent("success");
		 }
		 eltReturnFm.addContent(eltStatus);
	}
	
	public void cmd_uploadcertificate() throws Exception {
		
		SignatureDBStore store 	 = new SignatureDBStore();
		
		String certificateText   = getParamS("certificateText", "");
		String certificatePwd    = getParamS("certificatePwd", "");
		String userCode          = getParamS("userCode", "");
		
		File keyStoreFile        = new File(certificateText);
		store.addCertificate(certificatePwd,userCode, keyStoreFile);
	}
	
	
	public void cmd_deletesignature() throws Exception {
		String signature = getParamS("GetDocs", "");
		String fileuri = getParamS(AisParams.PARAM_LOCATION, "");
        ESDocAPI doc = new ESDocAPI(fileuri); 
        BamToolsExt.logActionViewer(BamActionsViewer.Actions.REMOVESIGNATURE, doc.getLatestRevision().getURIGETDOCS(), "");
		SignatureDBStore store 	 = new SignatureDBStore();
		store.deleteSignature(signature);
	}
	
	public void cmd_deletegridsignature() throws Exception {
		String dkey = getParamS("dkey", "");
		String arrdkey[] = dkey.split(",");
		for(int i=0; i<arrdkey.length; i++)
		{
			SignatureDBStore store 	 = new SignatureDBStore();
			store.deleteGridSignature(arrdkey[i]);
		}
		
		
	}
	
	public void cmd_adddrawingtext() throws Exception {
		
        String drawingText = getParamS("htmlEditorValue", null);
        Element eltFile = null;
        Element eltFiles = null;
        try {

            /* 
            * Setup a JEditorPane 
            */
            JEditorPane pane = new JEditorPane();
            pane.setEditable(false);
            pane.setContentType("text/html");
            pane.setText(drawingText);
            pane.setSize(pane.getPreferredSize());
            /* 
            * Create a BufferedImage 
            */

            BufferedImage image = new BufferedImage(pane.getWidth(), pane.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            /**
             * JEditorPane Problems
             * http://www.coderanch.com/t/337889/GUI/java/JEditorPane-problems
             */
            /* 
            * Have the image painted by SwingUtilities 
            */

            JPanel container = new JPanel();
            SwingUtilities.paintComponent(g, pane, container, 0, 0, image.getWidth(), image.getHeight());
            g.dispose();
            TmpFile tmpfile = TmpFile.createNew("drawingText", ".png", true);
            ImageIO.write(image, "png", tmpfile.getFileObject());

            eltFile = new Element("FILE");

            String fileName = tmpfile.getFileObject().getName();
            String fileFullPath = tmpfile.getFileObject().getAbsolutePath();
            String fileRelativePath = fileFullPath.substring(clsStaticData.getContextPath().length() + 1);
            fileRelativePath = fileRelativePath.replaceAll("\\\\", "/");

            eltFile.setAttribute("NAME", fileName);
            eltFile.setAttribute("PATH", fileRelativePath);
            eltFile.setAttribute("FULLPATH", fileFullPath);

            eltFiles = new Element("FILES");

            eltFiles.addContent(eltFile);
            eltReturnFm.addContent(eltFiles);

        }
        catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("Parsing files upload failed.", e);
        }
    }
	
    protected void sendImageToClient(byte[] imgBytes) throws Exception {
        String headerStr = "attachment;";
        HttpServletResponse response = params.getRespObj();
        response.setContentType("image/jpg");
        response.setHeader("Content-Disposition", headerStr);
        response.setContentLength(imgBytes.length);
        ServletOutputStream out = response.getOutputStream();
        out.write(imgBytes);
        out.close();
        isSentFile = true;
    }
    public void cmd_barcodeannotation() throws Exception{

	try {
          String json = getParamS("barcodeAnnotationData", "");

          //AisService serv = (AisService) clsStaticData.getService(serviceList.strAis);
          AisService serv = (AisService) clsStaticData.getService(serviceList.STR_AIS);
          Param param = serv.getParam("barcodeConfiguration");
          if (param != null) {
                if (!json.equals(param.getValue())) {
                      param.setValue(json);
                      if (!param.hasPriority()) 
                      {
                            param.saveToDB();
                      }
                }
          }
          
    } catch (Exception e) {
          e.printStackTrace();
    }

	}
    private void sendJsonObjectsToClient(JSONArray arrJson) throws Exception {
        HttpServletResponse response = params.getRespObj();
        response.setContentType("application/json");
        response.setCharacterEncoding(clsStaticData.getDefaultEncoding());
        PrintWriter out = response.getWriter();
        out.write(arrJson.toString());
        out.close();
        isSentFile = true;
    }
    
    private void downloadFile(File file) throws Exception {
        FileInputStream fileDownloaded = new FileInputStream(file);
        HttpServletResponse response = params.getRespObj();
        ServletOutputStream outStream = response.getOutputStream();
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");
        response.setHeader("Content-Disposition", "attachment;filename=" + file.getName());

        byte[] buffer = new byte[1024];
        int n = 0;
        while ((n = fileDownloaded.read(buffer)) != -1) {
            outStream.write(buffer, 0, n);
        }
        outStream.flush();
        fileDownloaded.close();
        outStream.close();
        isSentFile = true;
    }
    
    protected void cmd_downloadastxt() throws Exception
    {
		TmpFile tmpfile = null;
		String text = URLDecoder.decode(getParamS("text",""), "UTF-8");
		tmpfile = TmpFile.createNew("OCR_", ".txt", true);
		File file = tmpfile.getFileObject();
		PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8), true);
		writer.println(text);
		writer.close();
		downloadFile(file);

    }
    
    protected void cmd_generatecertificate() throws Exception
    {
    	JSONObject certificationMetadata = new JSONObject(getParamS("data", "{}"));
    	JSONObject objectToSend			 = new JSONObject();
    	File certificateFile			 = null;
    	
    	String firstName	= certificationMetadata.getString("fname");
    	String lastName		= certificationMetadata.getString("lname");
    	String orgUnit		= certificationMetadata.getString("organizationUnit");
    	String org			= certificationMetadata.getString("organization");
    	String city			= certificationMetadata.getString("city");
    	String state		= certificationMetadata.getString("state");
    	String twoLetter	= certificationMetadata.getString("twoLetterCC");
    	String password		= certificationMetadata.getString("pswd");
    	String validity		= certificationMetadata.getString("validity");
    	String filename		= certificationMetadata.getString("filename");
    	
    	// Check exsisting key store file
    	certificateFile	= new File(System.getProperty("user.home")+"\\Desktop\\"+filename+".pfx");
    	
    	if(certificateFile.exists() && certificateFile.isFile())
    	{
    		objectToSend.put("success", false);
    	}
    	else
    	{
    		// Execute command tool existing in JRE
    		ProcessBuilder builder = new ProcessBuilder("keytool","-genkeypair","-alias","my_certificate" + (new Date()).getTime(), "-keystore", System.getProperty("user.home")+"\\Desktop\\"+filename+".pfx", "-storepass", password, "-validity", validity, "-keyalg", "RSA", "-keysize" , "2048", "-storetype" , "pkcs12");
    		builder.redirectErrorStream(true);
    		Process p = builder.start();
    		
    		// Open a stream to write the answers to the questions asked from the tool
    		BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(p.getOutputStream()));
    		writer.write(firstName + lastName + "\n");
    		writer.write(orgUnit + "\n");
    		writer.write(org + "\n");
    		writer.write(city + "\n");
    		writer.write(state + "\n");
    		writer.write(twoLetter + "\n");
    		writer.write("yes \n");
    		writer.close();
    		
    		objectToSend.put("success", true);
    		objectToSend.put("path",System.getProperty("user.home")+"\\Desktop\\"+filename+".pfx");
    	}
    	
        // Sending the success in order to handle after form submission
        HttpServletResponse response = params.getRespObj();
        response.setContentType("application/json");
        response.setCharacterEncoding(clsStaticData.getDefaultEncoding());
        PrintWriter out = response.getWriter();
        out.write(objectToSend.toString());
        out.close();
    }
    
    protected void cmd_downloadpfx() throws Exception
    {
    	String path	= getParamS("path", "");
    	File file	= new File(path);
    	
    	while(!file.exists()){}
    	Thread.sleep(1500);	// Even if the file exists, it's still in its incomplete form of data (private keys not written yet)
    	
    	BufferedInputStream fileDownloaded = new BufferedInputStream(new FileInputStream(file));
        HttpServletResponse response = params.getRespObj();
        ServletOutputStream outStream = response.getOutputStream();
        
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");
        response.setHeader("Content-Disposition", "attachment;filename=" + file.getName());

        byte[] buffer = new byte[1024];
        int n = 0;
        while ((n = fileDownloaded.read(buffer)) != -1)
        {
            outStream.write(buffer, 0, n);
        }
        outStream.flush();
        fileDownloaded.close();
        outStream.close();
        isSentFile = true;
        file.delete();
    }
    
    protected void cmd_downloadimagebytes() throws Exception
    {
    	String fullPath	= getParamS("fullPath", "");
    	sun.misc.BASE64Decoder decoder = new sun.misc.BASE64Decoder();
    	fullPath = new String(decoder.decodeBuffer(fullPath),"UTF-8");
    	File file	= new File(fullPath);
    	if(!file.exists())return;
    	
    	
    	 HttpServletResponse response  = params.getRespObj();
         ServletOutputStream outStream = response.getOutputStream();
         
         
    	FileInputStream fi = new FileInputStream(file) ;
    	byte[] buffer = new byte[fi.available()];
    	fi.read(buffer);
    	
    	//response.setHeader("Set-Cookie", "fileDownload=true; path=/");
    	 response.setHeader("Content-Disposition", "inline;");
    	 response.setContentType("image/png");
    	 
    	 fi.close();
    	 outStream.write(buffer);
         outStream.flush();
         outStream.close();
         isSentFile = true;
     
    }
}
