// Decompiled by Procyon v0.5.30
package esnet.cls.sync;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import java.util.Vector;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.codehaus.jettison.json.JSONObject;
import org.jdom.Content;
import org.jdom.Element;
import org.xml.sax.InputSource;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfWriter;

import ects.pdfjs.annotations.AnnotationsBO;
import es.cls.core.CoreService;
import es.cls.core.HashtableParams;
import es.cls.core.clsMessage;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.ModifyFcts;
import es.cls.core.db.RecordManager;
import es.cls.core.db.RecordSigner;
import es.cls.core.db.TableDesc;
import es.cls.core.security.check.Check;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Dico;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.SqlTool;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.core.url.PermalinkAPI;
import es.cls.core.url.PermalinkEncoderBase64;
import es.cls.core.url.Url;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.service.DMSService;
import es.cls.doc.DocMap;
import es.cls.doc.DocMapCSDOCS;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ESDocRevision;
import es.cls.doc.RecordSetter;
import es.cls.doc.RecordSetterFactory;
import es.cls.dts.DTSException;
import es.cls.dts.job.def.DefJob;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsObject;
import es.cls.hds.hdsTools;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.pool.TmpFile;
import es.cls.prf.prfFactory;
import es.cls.prf.prfMngProfileService;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfProfileServiceAPI;
import es.cls.prf.prfTools;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.cls.uri.driver.GETDOCS;
import es.cls.uri.driver.HDS;
import es.face.hds.ESAFolders;
import esnet.cls.ESNETService;
import esnet.cls.namespace.NSparams;
import esnet.cls.sync.log.HDSJournal;
import esnet.cls.sync.objects.CFDoc;
import esnet.cls.sync.objects.CFDocAttr;
import esnet.cls.sync.objects.CFFolder;
import esnet.cls.sync.objects.CFFolderAttr;
import esnet.cls.sync.objects.CFPageInfo;

public class CFDispatcher extends CFAPI
{
    private clsParams params;
    private HashtableParams hsParam;
    private String sCmd;
    private Element eltReturnFm;
    private Date beginDate;
    private String error;
    private ESNETService service;
    static Hashtable<String, Vector<String>> htParams;
    static Hashtable<String, Object> htMetaData;
    private File fileToSend;
    private static Dico dico;
    private static String lang;
    private static String defaultVersioning;
    private boolean isFmProcess;
    private boolean isProcessXML;
    
    public CFDispatcher(final clsParams params) throws Exception {
        CFDispatcher.lang = CurrentESSession.getPreferedUserLanguage();
        CFDispatcher.dico = clsStaticData.getDico();
        this.service = (ESNETService)clsStaticData.getService("esnet");
        CFDispatcher.defaultVersioning = this.service.getDefaultVersioningType();
        this.params = params;
        this.error = null;
        this.beginDate = new Date();
        this.fileToSend = null;
        this.isFmProcess = false;
        this.isProcessXML = false;
        this.eltReturnFm = new Element("ActionResponse");
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        this.loadParams();
    }
    
    private void loadParams() throws Exception {
        final String requestType = this.getParamS("requesttype", "actionrequest").replace("\r\n", "");
        this.sCmd = this.getParamS("action", null);
        this.isProcessXML = this.getParamB("isProcessXML", "false");
        this.hsParam = this.params.getVector().firstElement();
        if (!requestType.equals("")) {
            if (requestType.equals("actionrequest")) {
                this.loadParameters();
            }
            else if (requestType.equalsIgnoreCase("downloadfiles")) {
                this.sCmd = "downloadfiles";
            }
            else {
                final String metadata = this.getParamS("metadatafields", "");
                this.sCmd = "uploadfiles";
                this.loadMetaData(metadata);
            }
        }
    }
    
    protected String getParamS(final String sParamName, final String sDefaultValue) {
        String sReturn = null;
        sReturn = this.params.getParam(sParamName);
        if (sReturn == null) {
            sReturn = sDefaultValue;
        }
        return sReturn;
    }
    
    protected Boolean getParamB(final String sParamName, final String sDefaultValue) {
        String sReturn = null;
        sReturn = this.params.getParam(sParamName);
        if (sReturn == null) {
            sReturn = sDefaultValue;
        }
        return sReturn.equalsIgnoreCase("true");
    }
    
    private void loadParameters() throws Exception {
        final HashtableParams htClsParams = new HashtableParams();
        CFDispatcher.htParams = new Hashtable<String, Vector<String>>();
        Iterator<Element> itParam = null;
        Iterator<Element> itValue = null;
        String action = this.getParamS("action", "");
        action = action.substring(action.indexOf("<?xml"));
        final StringReader sr = new StringReader(action);
        Check.xml(new InputSource(sr));
        final clsJDOM cls = new clsJDOM(action);
        this.sCmd = cls.getRootElement().getChild("ActionName").getText();
        final Element eltRoot = cls.getRootElement();
        if (eltRoot != null && eltRoot.getChild("Parameters") != null) {
            itParam = eltRoot.getChild("Parameters").getChildren().iterator();
        }
        if (itParam != null) {
            while (itParam.hasNext()) {
                final Element eltParam = itParam.next();
                final String name = eltParam.getChildText("ParameterName");
                Element eltValue = eltParam.getChild("ParameterValues");
                final List<Element> list = (List<Element>)eltValue.getChildren();
                if (list != null) {
                    itValue = list.iterator();
                }
                final Vector<String> vValues = new Vector<String>();
                while (itValue.hasNext()) {
                    eltValue = itValue.next();
                    final String sValue = eltValue.getText();
                    if (!htClsParams.containsKey((Object)name)) {
                        htClsParams.put(name, sValue);
                    }
                    else {
                        String values = (String)htClsParams.get((Object)name);
                        values = values.concat("¤").concat(sValue);
                        htClsParams.put(name, values);
                    }
                    vValues.add(this.decodeUTF8(sValue));
                }
                CFDispatcher.htParams.put(name.toLowerCase(), vValues);
            }
            this.params.checkServletParams(htClsParams);
        }
    }
    
    private void loadMetaData(final String xmlToLoad) throws Exception {
        Iterator<Element> itParam = null;
        final HashtableParams htClsParams = new HashtableParams();
        CFDispatcher.htMetaData = new Hashtable<String, Object>();
        final clsJDOM cls = new clsJDOM(xmlToLoad);
        final Element eltRoot = cls.getRootElement();
        if (eltRoot != null) {
            if (eltRoot.getName().equalsIgnoreCase("Metadata")) {
                itParam = eltRoot.getChildren().iterator();
            }
            else {
                final Iterator<Element> itParameters = eltRoot.getChildren().iterator();
                itParam = eltRoot.getChild("Metadata").getChildren().iterator();
                while (itParameters.hasNext()) {
                    final Element eltParam = itParameters.next();
                    if (!eltParam.getName().equalsIgnoreCase("Metadata")) {
                        CFDispatcher.htMetaData.put(this.decodeUTF8(eltParam.getName()), this.decodeUTF8(eltParam.getText()));
                    }
                }
            }
            while (itParam.hasNext()) {
                final Element eltParam2 = itParam.next();
                final String name = eltParam2.getChildText("FieldName");
                final String value = this.decodeUTF8(eltParam2.getChildText("FieldValue"));
                CFDispatcher.htMetaData.put(name, value);
                htClsParams.put(name, value);
            }
            this.params.checkServletParams(htClsParams);
        }
    }
    
    public Element executeTask() {
        try {
            if (this.sCmd == null || this.sCmd.length() == 0) {
                this.sCmd = "login";
            }
            else if (CurrentESSession.isGuestUser()) {
                throw new ESException("AuthenticationFailed", (Object[])null);
            }
            clsStaticData.tra.debug((Object)("Executing cmd_" + this.sCmd.toLowerCase()));
            final Method mMeth = this.getClass().getDeclaredMethod("cmd_" + this.sCmd.toLowerCase(), (Class<?>[])null);
            mMeth.invoke(this, (Object[])null);
        }
        catch (NoSuchMethodException nsme) {
            this.setError("The '" + this.sCmd + "' action is not defined yet", false);
        }
        catch (SecurityException se) {
            this.setError("The '" + this.sCmd + "' action is not available", false);
        }
        catch (IllegalAccessException iae) {
            this.setError("The '" + this.sCmd + "' action is unaccessible", false);
        }
        catch (IllegalArgumentException iae2) {
            this.setError("The developper made a mistake in his coding", false);
        }
        catch (InvocationTargetException ite) {
            Boolean isRecordUnicity = true;
            final Throwable e = ite.getTargetException();
            String sEMessage = "";
            final String sClassName = e.getClass().getName();
            e.printStackTrace();
            sEMessage = "(" + sClassName + ": " + e.getMessage() + ")";
            String sError = "Error while executing the '" + this.sCmd + "' command:  " + sEMessage;
            if (!(e instanceof RecordSigner.RecordUnicityException)) {
                sError = new clsMessage().securityCheckMessage(sError);
                isRecordUnicity = false;
            }
            this.setError(sError, isRecordUnicity);
        }
        catch (Exception e2) {
            this.setError(e2.getMessage(), false);
        }
        return this.eltReturnFm;
    }
    
    private void setError(String sError, final Boolean isRecordUnicity) {
        this.error = sError;
        if (!isRecordUnicity) {
            sError = new clsMessage().securityCheckMessage(sError);
        }
        this.eltReturnFm.removeContent();
        this.eltReturnFm.setAttribute("status", "error");
        this.eltReturnFm.setText(sError);
    }
    
    public String getError() {
        return this.error;
    }
    
    public boolean getisFmProcess() {
        return this.isFmProcess;
    }
    
    public boolean getisShowTemplate() {
        return this.isProcessXML;
    }
    
    private Vector<String> getMandatoryParam(final String paramName) throws CFException {
        Vector<String> vParamValue = null;
        final String paramNameLower = paramName.toLowerCase();
        if (!CFDispatcher.htParams.containsKey(paramNameLower)) {
            throw new CFException("CF001", new Object[] { paramName });
        }
        if (!CFDispatcher.htParams.get(paramNameLower).equals("")) {
            vParamValue = CFDispatcher.htParams.get(paramNameLower);
            return vParamValue;
        }
        throw new CFException("CF002", new Object[] { paramName });
    }
    
    private String getMandatoryMetaData(final String paramName) throws CFException {
        String paramValue = null;
        if (!CFDispatcher.htMetaData.containsKey(paramName)) {
            throw new CFException("CF001", new Object[] { paramName });
        }
        if (!CFDispatcher.htMetaData.get(paramName).equals("")) {
            paramValue = (String) htMetaData.get(paramName);
            return paramValue;
        }
        throw new CFException("CF002", new Object[] { paramName });
    }
    
    public String decodeUTF8(final String param) throws UnsupportedEncodingException {
        final byte[] ptext = param.getBytes();
        final String value = new String(ptext, "UTF-8");
        return value;
    }
    
    private void processError(final Exception e) {
        String message = e.toString();
        clsStaticData.tra.error((Object)e.getMessage(), (Throwable)e);
        message = new clsMessage().securityCheckMessage(e, message);
        this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), false, message);
    }
    
    private void processError(String error) {
        clsStaticData.tra.error((Object)error);
        error = new clsMessage().securityCheckMessage(error);
        this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), false, error);
    }
    
    protected void cmd_login() {
        this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
        final Element eltResult = new Element("Result");
        final HttpSession httpsession = (HttpSession)CurrentESSession.getClientObject();
        final int timeout = httpsession.getMaxInactiveInterval();
        CFAPI.addElement(eltResult, "SessionTimeOut", timeout / 60);
        CFAPI.addElement(eltResult, "Referer", CoreService.getInstance().getParamValue("core-contexturl", ""));
        this.eltReturnFm.addContent((Content)eltResult);
    }
    
    protected void cmd_getserverspecifications() throws CFException {
        final Element eltServerSpecs = new Element("ServerSpecifications");
        final Vector<String> vMethodName = this.getMandatoryParam("MethodName");
        String profileName = null;
        if (vMethodName.firstElement().equalsIgnoreCase("GetEmailContentType")) {
            profileName = this.service.getOutlookEmailDefaultProfile();
        }
        CFAPI.addElement(eltServerSpecs, "ContentType", profileName);
        CFAPI.addElement(eltServerSpecs, "ChangeContentType", false);
        CFAPI.addElement(eltServerSpecs, "HasFavorites", false);
        CFAPI.addElement(eltServerSpecs, "HasMyFolders", false);
        CFAPI.addElement(eltServerSpecs, "HasListView", false);
        CFAPI.addElement(eltServerSpecs, "AutomaticUnlock", this.service.getAutomaticUnlock());
        CFAPI.addElement(eltServerSpecs, "FileOpenerType", "Download");
        CFAPI.addElement(eltServerSpecs, "AllowDuplication", true);
        CFAPI.addElement(eltServerSpecs, "ServerVersion", String.valueOf(5) + "." + String.valueOf(2) + "." + String.valueOf(16));
        CFAPI.addElement(eltServerSpecs, "ServerLinkGeneration", true);
        CFAPI.addElement(eltServerSpecs, "SupportMappings", true);
        this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
        final Element eltResult = new Element("Result");
        eltResult.addContent((Content)eltServerSpecs);
        this.eltReturnFm.addContent((Content)eltResult);
    }
    
    protected void cmd_isonline() {
        this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
    }
    
    protected void cmd_downloadfilebytesbychunks() {
    	TmpFile tmpfile = null;
        try {
            final Vector<String> vFileUri = this.getMandatoryParam("FileURLorID");
            final Vector<String> vVersion = this.getMandatoryParam("VersionId");
            final Long versionID = Long.valueOf(vVersion.firstElement());
            final String docURI = vFileUri.firstElement();
            final ESURI fileURI = URISolver.resolve(docURI);
            if (!(fileURI instanceof GETDOCS)) {
                throw new CFException("CF005", fileURI.toString(), new Object[] { "GETDOCS" });
            }
            final ESDoc doc = new ESDoc(docURI);
            File fileTosend = null;

            if (versionID == 0L) {
                final ESDocRevision latestRev = doc.getLatestRevision();
                if (latestRev == null) {
                    throw new Exception("File having as  id " + docURI + "no longer exists on server");
                }
                fileTosend = latestRev.getFile();
                
                String extension = fileTosend.getName().substring(fileTosend.getName().lastIndexOf(".") +1);
                System.out.println("sdasdsd");
                if("pdf".equalsIgnoreCase(extension)){
	                AnnotationsBO annotationsBO = new AnnotationsBO();
	                JSONObject result=annotationsBO.getTempFileIfeExist(null,docURI,CurrentESSession.getUserCode());
	                String filename=(String) result.get("FILE_NAME");
	                String folderPath=(String) result.get("TEMP_PATH");
		            String sharedUrl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
		            tmpfile = TmpFile.createNew("", ".pdf", true);
		            PdfReader reader = new PdfReader(sharedUrl+folderPath+filename);
					PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(tmpfile.getFileObject()));
					int n = reader.getNumberOfPages();
					PdfContentByte over = null;
					
					PdfGState gs1 = new PdfGState();
					gs1.setFillOpacity(0.2f);
					
					Font font = new Font(Font.BOLDITALIC, 13);
					com.lowagie.text.Paragraph pp = new com.lowagie.text.Paragraph(CurrentESSession.getUserCode());
					pp.setFont(font);
					Rectangle pageSize;
					float h;
					float w;
					float xnb = 7;
					float ynb = 8;
					for (int p = 1; p <= n; p++) {
						pageSize = reader.getPageSizeWithRotation(p);
						// getting height
						h = pageSize.getHeight();
						w = pageSize.getWidth();
						// getting the canvas covering the existing content
						over = stamper.getOverContent(p);
						over.saveState();
						over.setGState(gs1);
						
						for(int i=1; i<=xnb; i++){
							for (int j = 1; j <= ynb; j++) {
								ColumnText.showTextAligned(over, com.custom.lowagie.text.Element.ALIGN_RIGHT, pp, 
										(float) (w/ynb)*j, (float) (h/xnb)*i, -45,PdfWriter.RUN_DIRECTION_RTL,PdfWriter.RUN_DIRECTION_RTL);
							}
						}
						over.restoreState();
					}
					stamper.close();
					reader.close();
					FileUtils.copyFile(new File(tmpfile.getPathName()), fileTosend/*new File(url+"temp/"+sUserCode+filename)*/);
					tmpfile.delete();
            	}
            }
            else {
                final ESDocRevision[] arr$;
                final ESDocRevision[] revisions = arr$ = doc.getRevisionsList();
                for (final ESDocRevision esDocRevision : arr$) {
                    final Long revID = Long.valueOf(esDocRevision.getId());
                    if (revID.equals(versionID)) {
                        fileTosend = esDocRevision.getFile();
                    }
                }
            }
            if (fileTosend != null) {
                this.sendFile(fileTosend);
            }
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    private void sendFileToClient(final String file, final String displayName, final clsParams params) throws Exception {
        final File tbsent = new File(file);
        final String headerStr = "attachment;fileSize=" + tbsent.length() + ";filename=" + displayName;
        final HttpServletResponse response = params.getRespObj();
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", headerStr);
        response.setContentLength(Integer.parseInt(tbsent.length()+""));
//        response.setContentLength((int)(Object)new Long(tbsent.length()));
        final ServletOutputStream out = response.getOutputStream();
        final InputStream in = new FileInputStream(tbsent);
        final byte[] b = new byte[4096];
        int ByteRead = 0;
        while ((ByteRead = in.read(b, 0, 4096)) != -1) {
            out.write(b, 0, ByteRead);
        }
        in.close();
        out.close();
    }
    
    private void sendFile(final File file) {
        this.fileToSend = file;
    }
    
    public void sendFile() throws Exception {
        if (this.fileToSend != null) {
            this.sendFileToClient(this.fileToSend.getPath(), this.fileToSend.getName(), this.params);
        }
    }
    
    public boolean hasFileToSend() {
        return this.fileToSend != null;
    }
    
    protected void cmd_getlistsbynames() {
        this.cmd_getlists();
    }
    
    protected void cmd_getlists() {
        final Vector<String> vLists = CFDispatcher.htParams.get("listNames".toLowerCase());
        final Vector<String> vp = CFDispatcher.htParams.get("pattern".toLowerCase());
        final String pattern = (vp != null && vp.size() > 0) ? vp.firstElement() : null;
        this.helper_getLists(vLists, pattern);
    }
    
    private void helper_getLists(final Vector<String> vListNames, final String pattern) {
    	setDefaultDMSDepartment();
        hdsNode node = null;
        DBUtil hdsdb = null;
        DBUtil sysdb = null;
        DBUtil esnetdb = null;
        final ResultSet rs = null;
        try {
            hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
            esnetdb = new DBUtil(((ESNETService)clsStaticData.getService("esnet")).getESnetDBName());
            sysdb = new DBUtil();
            final Element eltResult = new Element("Result");
            final Element eltArrayOfList = new Element("ArrayOfList");
            final NSparams ns = new NSparams();
            final Vector<NSparams.NSparam> vNSParam = ns.getUserConfig(CurrentESSession.getUserCode());
//            for (final NSparams.NSparam nSparam : vNSParam) {
            if(vNSParam.size() > 0) {
            	NSparams.NSparam nSparam = vNSParam.get(0);
                final Vector<Long> vRootFolders = new Vector<Long>();
//                vRootFolders.addAll(nSparam.HdsParam.HDSRootFolders);
                
                String hdNodeId = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.DMS_ROOT_FOLDER , "");
                Vector<String> nodeVector = SqlTool.selectFirstColumnToVector("DMS", "select h.dkey "
                		+ " from HDSNODE h, HDSNODERIGHT hr where h.DKEY = hr.HNR_NODEID "
                		+ " and h.FATHER_ID = " + hdNodeId
                		+ " and ((hr.HNR_ACTORTYPE = 0 and hr.HNR_ACTORID = "+CurrentESSession.getAttribute("userkey")+" ) "
                		+ " OR (hr.HNR_ACTORTYPE = 1 and hr.HNR_ACTORID = "+CurrentESSession.getAttribute("dmsUserDIDepartmentId") +"))");
                for(int k =0; k < nodeVector.size(); k++){
                	vRootFolders.add(Long.parseLong(nodeVector.get(k)));
                }
               
                for (final Long rootId : vRootFolders) {
                    try {
                        final ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                        final Long rID = objFolders.getRootID();
                        if (rootId == rID) {
                            continue;
                        }
                        node = new hdsNode((long)rootId, sysdb, hdsdb, CurrentESSession.getUserCode());
                        if (node.SystAttr().NodeID() == -1L || (vListNames != null && !vListNames.contains(node.SystAttr().Name())) || (pattern != null && !pattern.equals("*") && node.SystAttr().Name().indexOf(pattern) <= -1)) {
                            continue;
                        }
                        eltArrayOfList.addContent((Content)this.hdsNodeToRootJdom(node, nSparam, "List"));
                    }
                    finally {
                        hdsNode.closeNodeCnx(node);
                    }
                }
            }
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
            eltResult.addContent((Content)eltArrayOfList);
            this.eltReturnFm.addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(sysdb);
            DBUtil.close(hdsdb);
            DBUtil.close(esnetdb);
        }
    }
    
    protected void cmd_checkinfile() {
        try {
            final Vector<String> vItemID = this.getMandatoryParam("fileID");
            final String id = vItemID.firstElement();
            final ESDoc doc = new ESDoc(id);
            doc.unlock(CurrentESSession.getUserCode());
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.successDescCheckin);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_checkoutfile() {
        try {
            final Vector<String> vItemID = this.getMandatoryParam("fileID");
            final String user = CurrentESSession.getUserCode();
            Boolean bSuccess = true;
            String desc = cfParams.successDescCheckout;
            final String id = vItemID.firstElement();
            final ESDoc doc = new ESDoc(id);
            if (doc.getLatestRevision().isLocked() && !doc.getLatestRevision().getLockUser().equals(user)) {
                desc = cfParams.failureDescCheckout + doc.getLatestRevision().getLockUser();
                bSuccess = false;
            }
            else {
                doc.lock(user);
            }
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), bSuccess, desc);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_checkoutitem() {
        this.cmd_checkoutfile();
    }
    
    protected void cmd_uploadfiles() {
        try {
        	setDefaultDMSDepartment();
        	CurrentESSession.setAttribute("FROM_OUTLOOK", (Object)"true");
            final String actionType = (String) htMetaData.get("Action");
            final Vector<File> vFiles = this.getuploadedFiles(this.params);
            CFDoc doc = null;
            if (actionType != null) {
                if (actionType.equalsIgnoreCase("doInput")) {
                    this.cmd_doinput();
                }
                else if (actionType.equalsIgnoreCase("doCapture")) {
                    this.cmd_docapture();
                }
                else if (actionType.equalsIgnoreCase("doRecordMan")) {
                    this.cmd_dorecordman();
                }
                else {
                    final String fileID = (String) htMetaData.get("Id");
                    final String prfID = (String) htMetaData.get("mID");
                    final String listID = (String) htMetaData.get("ListId");
                    ESURI uri = null;
                    if (fileID != null && !fileID.equals("")) {
                        uri = URISolver.resolve(fileID);
                    }
                    if (uri instanceof GETDOCS) {
                        final String checkInComments = (String) htMetaData.get("CheckinComments");
                        final String versioningType = (String) htMetaData.get("VersioningType");
                        final version versionType = version.valueOf(versioningType);
                        String version = versionType.getVersionType();
                        if (version.equalsIgnoreCase("Auto")) {
                            version = this.service.getNsParams().getNSparamForCurrentUser().IhmParam.VersionDocDefault;
                        }
                        for (final File file : vFiles) {
                            final ESDocAPI docAPI = new ESDocAPI(fileID);
                            final ESDocParams docParams = new ESDocParams(file);
                            docParams.setUser(CurrentESSession.getUserCode());
                            docParams.setDescription(checkInComments);
                            docParams.setDocName(docAPI.getLatestRevision().getDocName());
                            docParams.setRevisionType(version);
                            docAPI.lock();
                            docAPI.addRevision(docParams);
                        }
                        final GETDOCS docURI = (GETDOCS)URISolver.resolve(fileID);
                        ESPRF prfURI = null;
                        if (prfID != null && !prfID.equals("")) {
                            prfURI = (ESPRF)URISolver.resolve(prfID);
                        }
                        doc = new CFDoc(docURI, prfURI, null, true);
                    }
                    else {
                        final String folderURI = this.getMandatoryMetaData("FolderId");
                        final Long folderID = Long.valueOf(folderURI);
//                        final String profileID = (String) htMetaData.get("ContentTypeId");
//                        final prfProfileAPI prf = new prfProfileAPI((long)Long.valueOf(profileID));
                        final String profileID = SqlTool.selectFirstColumnToString(DMSService.DBName, "select ct2.HDSPROFILE from dms_cttype2 ct2, dmsnode_cttype2 ct "
            					+ " where ct2.dkey = ct.contenttype_id and ct2.CT_NAME not in ('FOLDER','REC') and ct.NODE_ID = " + folderID, ",");
                        final prfProfileAPI prf = new prfProfileAPI(profileID);
                        final ESPRF profile = prf.toURI();
                        final Hashtable<String, Object> htSourcefields = this.getFields(prf);
                        for (final File file2 : vFiles) {
                            doc = this.uploadNewDocumentTOHDS(profile, file2.getName(), folderID, htSourcefields, file2);
                        }
                    }
                    final Element eltDoc = doc.toJdom();
                    CFAPI.addElement(eltDoc, "ListID", listID);
                    final Element eltResult = new Element("Result");
                    eltResult.addContent((Content)eltDoc);
                    (this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success)).addContent((Content)eltResult);
                }
            }
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    public static void setDefaultDMSDepartment(){
		int cntRole = 0;
		DBUtil dbUtil = null;
		try{
			dbUtil = new DBUtil();
			UserAPI userAPI = new UserAPI(CurrentESSession.getUserCode());		
			Vector<RoleAPI> r = userAPI.getRoles();
			String defaultDeptexist = "false";
			String defaultDept = SqlTool.selectOneString("dPortal", "select DMS_DEFAULT_DEPT from csuser where usercode = '"+ CurrentESSession.getUserCode()+"'");
			if(defaultDept != null && !"".equals(defaultDept) && !"null".equals(defaultDept))
				defaultDeptexist = SqlTool.selectOneString("dPortal", "select case when count(1) > 0 then 'true' else 'false' end as defaultexist "
					+ "from csuser u, csuserroles ur where ur.userkey = u.dkey and u.USERCODE = '"+ CurrentESSession.getUserCode()+"' and ur.ROLEKEY = " +defaultDept);
			
			RoleAPI roleAPI =null;
			if(defaultDept != null && !"".equals(defaultDept) && !"null".equals(defaultDept) && "true".equals(defaultDeptexist)){
				roleAPI = new RoleAPI(Long.parseLong(defaultDept));
			}
			else{
				String integrationCts = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "Permission_Integrated_CTS", "");
				for (RoleAPI RoleAPI1  : r) {
					if (StringUtils.isNotBlank(RoleAPI1.getRole().getRoleAppName())) {
						if("true".equals(integrationCts))
						{
							cntRole = SqlTool.selectOneInteger("CTS", "select count(1) from CTS_ROLE_ORG where ROLE_NAME = '" + RoleAPI1.getRole().getRoleName() + "'"
									+ " and exists (select 1 from "+dbUtil.getDBShema()+".csuserroles where rolekey = " + roleAPI.getRole().getRoleName() 
									+ " and userkey = "+ userAPI.getUser().getUserID() +" and DMS_ACCESS in ('1','true','TRUE'))");
							if (cntRole > 0) {
								roleAPI = RoleAPI1;
								continue;
							}
						}
						else{
							if (RoleAPI1.getRole().getRoleAppName().equals("DMS")) {
								roleAPI = RoleAPI1;
								continue;
							}
						}
					}
				}
			}
				
			if (roleAPI != null) {
				CurrentESSession.setAttribute("dmsUserDefaultDepartmentId", roleAPI.getRole().getRoleID());
			}
			CurrentESSession.setAttribute("dmsUserDIDepartmentId", SqlTool.selectOneString("dPortal", "select DI_DEFAULT_DEPT from csuser where usercode = '"+CurrentESSession.getUserCode()+"'"));
		}
		catch ( Exception e ){
			e.printStackTrace();
		} 
		finally
		{
			if(null!=dbUtil)
			{
				dbUtil.close();
			}
		}
    }
    
    protected void cmd_pastefile() throws Exception {
        this.cmd_uploadfiles();
    }
    
    protected void cmd_publishfile() {
        try {
            final Vector<String> vFileID = this.getMandatoryParam("fileID");
            for (final String id : vFileID) {
                final ESDoc doc = new ESDoc(id);
                doc.unlock(CurrentESSession.getUserCode());
                final ESDocAPI docAPI = new ESDocAPI(id);
                final ESDocRevision docRevision = new ESDocRevision((DocMap)new DocMapCSDOCS(hdsTools.getHDSService().getHdsDBName()), id);
                final ESDocParams docParams = new ESDocParams(docRevision.getFile());
                docAPI.addRevision(docParams);
                this.eltReturnFm.addContent((Content)this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.successDescCheckin));
            }
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_getlistitemchangessincetoken() {
        hdsNode rootNode = null;
        DBUtil hdsdb = null;
        DBUtil sysdb = null;
        Boolean isFolder = false;
        Long rootID = null;
        try {
            hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
            sysdb = new DBUtil();
            final Vector<String> vToken = CFDispatcher.htParams.get("tokenString".toLowerCase());
            final String token = (vToken != null && !vToken.isEmpty()) ? vToken.firstElement() : null;
            String hdsUri = null;
            Long sID = null;
            String sDate = null;
            final Vector<String> vListTitle = this.getMandatoryParam("listTitle");
            rootID = Long.valueOf(vListTitle.firstElement());
            if (token != null && token.length() > 0) {
                final String[] tokenInfo = token.split(",");
                if (tokenInfo.length != 2) {
                    throw new CFException("CF003", new Object[] { token });
                }
                hdsUri = tokenInfo[0];
                sDate = tokenInfo[1];
            }
            else {
                if (vListTitle == null || vListTitle.isEmpty()) {
                    throw new CFException("CF002", new Object[] { "listTitle" });
                }
                hdsUri = vListTitle.firstElement();
                hdsUri = HDS.toURI(hdsTools.getHDSService().getHdsDBName(), true, (long)new Long(hdsUri));
            }
            final Vector<String> vFolderID = this.getMandatoryParam("folderID");
            if (!vFolderID.firstElement().equals("")) {
                final Long folderID = Long.valueOf(vFolderID.firstElement());
                hdsUri = HDS.toURI(hdsTools.getHDSService().getHdsDBName(), true, (long)folderID);
                isFolder = true;
            }
            final HDS uri = (HDS)URISolver.resolve(hdsUri);
            sID = new Long(uri.getPart(5));
            final Element eltResult = new Element("Result");
            final Element eltChange = new Element("Change");
            final Element eltDeletedItems = new Element("DeletedItems");
            final Element eltFolders = new Element("Folders");
            final Element eltFiles = new Element("Files");
            rootNode = new hdsNode((long)sID, sysdb, hdsdb, CurrentESSession.getUserCode());
            eltChange.addContent((Content)this.hdsNodeToRootJdom(rootNode, null, "ChangeList"));
            final Element eltToken = new Element("TokenString");
            final SimpleDateFormat tokenformat = new SimpleDateFormat("yyyyMMddHHmmss");
            final String newtoken = hdsUri.concat("," + tokenformat.format(new Date()));
            eltToken.setText(newtoken);
            eltChange.addContent((Content)eltToken);
            final Vector<CFFolderAttr> vFolders = new Vector<CFFolderAttr>();
            Vector<CFFolderAttr> vReturnedFolders = new Vector<CFFolderAttr>();
            final Vector<CFDocAttr> vFiles = new Vector<CFDocAttr>();
            if (sDate != null && sDate.length() > 0) {
                final Vector<HDSJournal> vHDSJournal = this.getJournalsByToken(hdsdb, hdsUri, sDate, isFolder);
                for (final HDSJournal hdsJournal : vHDSJournal) {
                    if (hdsJournal.isForDocument()) {
                        if (hdsJournal.isDeleteAction()) {
                            final Element eltFile = new Element("file");
                            eltFile.setText(hdsJournal.getsItemURI().toString());
                            eltDeletedItems.addContent((Content)eltFile);
                        }
                        else {
                            final ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                            final HDS parentURI = (HDS)URISolver.resolve(hdsJournal.getParenturi());
                            final Long parentID = Long.valueOf(parentURI.getPart(5));
                            final ESPRF uriESPRF = (ESPRF)hdsJournal.getRecordURI();
                            final GETDOCS itemURI = (GETDOCS)hdsJournal.getItemURI();
                            final ESAFolders.node nParent = objFolders.getNode((long)parentID, -1L, 1L);
                            if (nParent != null) {
                                vFiles.add(new CFDocAttr(itemURI, uriESPRF, rootID, true));
                            }
                            else {
                                clsStaticData.tra.info((Object)("could not find uri " + hdsJournal.getParenturi() + ". maybe it was deleted later"));
                            }
                        }
                    }
                    if (hdsJournal.isForFolder()) {
                        if (hdsJournal.isDeleteAction()) {
                            final Element eltFold = new Element("folder");
                            final HDS fldURI = (HDS)URISolver.resolve(hdsJournal.getsItemURI());
                            eltFold.setText(fldURI.getPart(5));
                            eltDeletedItems.addContent((Content)eltFold);
                        }
                        else {
                            final ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                            final String rightClause = hdsTools.getNodeClauseRight(CurrentESSession.getUserCode());
                            final HDS folderuri = (HDS)hdsJournal.getItemURI();
                            final ESAFolders.node n = objFolders.getNode((long)Long.valueOf(folderuri.getPart(5)), -1L, 1L);
                            if (n == null) {
                                throw new Exception("node deleted previously");
                            }
                            final hdsNode hdsnode = new hdsNode(n.getId(), hdsTools.getHDSService().getHdsDBName(), CurrentESSession.getUserCode(), rightClause);
                            vFolders.add(new CFFolderAttr(n, hdsnode, true));
                            vReturnedFolders = vFolders;
                        }
                    }
                }
            }
            else {
                final ESAFolders objFolders2 = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                final ESAFolders.node rootFolder = objFolders2.getNode((long)sID, -1L, 1L);
                if (rootFolder == null) {
                    throw new Exception("The List with id " + sID + " is no longer available");
                }
                final CFFolderAttr root = new CFFolderAttr(rootFolder, rootNode, true);
                vReturnedFolders = this.getFolders(sID, true, true);
                vFolders.add(root);
                vFolders.addAll(vReturnedFolders);
                vFiles.addAll(this.getFoldersDocs(vFolders, null, rootID, true));
            }
            final HashMap<String, Element> hmFields = new HashMap<String, Element>();
            for (final CFFolderAttr fold : vReturnedFolders) {
                eltFolders.addContent((Content)fold.toESNetJDOM());
            }
            if (vReturnedFolders.size() > 0) {
                final CFFolderAttr fld = vReturnedFolders.get(0);
                if (fld.getHmFields() != null) {
                    hmFields.putAll(fld.getHmFields());
                }
            }
            for (final CFDocAttr obj : vFiles) {
                eltFiles.addContent((Content)obj.toESNetJDOM());
            }
            if (vFiles.size() > 0) {
                final CFDocAttr doc = vFiles.get(0);
                if (doc.getHmFields() != null) {
                    hmFields.putAll(doc.getHmFields());
                }
            }
            final Element eltFields = new Element("Fields");
            final Set<String> set = hmFields.keySet();
            final Iterator<String> it = set.iterator();
            for (int i = 0; i < set.size(); ++i) {
                final String key = it.next();
                final Element eltField = hmFields.get(key);
                eltField.detach();
                eltFields.addContent((Content)eltField);
            }
            eltChange.addContent((Content)eltFields);
            eltChange.addContent((Content)eltFiles);
            eltChange.addContent((Content)eltFolders);
            eltChange.addContent((Content)eltDeletedItems);
            eltResult.addContent((Content)eltChange);
            (this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success)).addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
        finally {
            hdsNode.closeNodeCnx(rootNode);
            DBUtil.close(sysdb);
            DBUtil.close(hdsdb);
        }
    }
    
    protected void cmd_getlistcontenttypes() throws Exception {
        try {
        	setDefaultDMSDepartment();
            final Element eltResult = new Element("Result");
            final Element eltChange = new Element("Change");
            final Element eltContentTypes = new Element("ContentTypes");
            final prfMngProfileService objMngPrfSrv = prfFactory.getMngProfileServiceInstance(prfTools.getPRFService().getPrfDBName(), "hds");
            final HashMap<String, Element> hmProfileFields = new HashMap<String, Element>();
            final Vector<prfProfileServiceAPI> vPrf = (Vector<prfProfileServiceAPI>)objMngPrfSrv.getProfilesService();
            for (final prfProfileServiceAPI prf : vPrf) {
                eltContentTypes.addContent((Content)this.getProfiles(prf));
                hmProfileFields.putAll(this.getFieldsOfPrf(prf));
            }
            final Element eltFields = new Element("Fields");
            final Set<String> set = hmProfileFields.keySet();
            final Iterator<String> it = set.iterator();
            for (int i = 0; i < set.size(); ++i) {
                final String key = it.next();
                final Element eltField = hmProfileFields.get(key);
                eltField.detach();
                eltFields.addContent((Content)eltField);
            }
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
            eltChange.addContent((Content)eltFields);
            eltChange.addContent((Content)eltContentTypes);
            eltResult.addContent((Content)eltChange);
            this.eltReturnFm.addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_getsitecontenttype() throws Exception {
        this.cmd_getlistcontenttypes();
    }
    
    protected void cmd_getcontenttypes() throws Exception {
        this.cmd_getlistcontenttypes();
    }
    
    protected void cmd_getfolderslist() {
        try {
            final Vector<String> vID = this.getMandatoryParam("listIDs");
            final Vector<String> vPattern = CFDispatcher.htParams.get("pattern".toLowerCase());
            final Vector<String> vRecursive = CFDispatcher.htParams.get("recursive".toLowerCase());
            final Element eltArrayOfFolder = new Element("ArrayOfFolder");
            final Element eltResult = new Element("Result");
            final Vector<CFFolderAttr> vFolders = new Vector<CFFolderAttr>();
            final boolean brecursive = vRecursive != null && vRecursive.size() > 0 && vRecursive.firstElement().equalsIgnoreCase("true");
            for (final String id : vID) {
                vFolders.addAll(this.getFolders(new Long(id), vPattern.get(0), brecursive, true));
            }
            for (final CFFolderAttr fold : vFolders) {
                eltArrayOfFolder.addContent((Content)fold.toESNetJDOM());
            }
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
            eltResult.addContent((Content)eltArrayOfFolder);
            this.eltReturnFm.addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_getversions() {
        try {
            final Vector<String> vItemID = this.getMandatoryParam("ItemID");
            final Vector<String> vVersionID = CFDispatcher.htParams.get("VersionID".toLowerCase());
            final Element eltArrayOfVersion = new Element("ArrayOfVersion");
            final String itemUri = vItemID.firstElement();
            final ESURI itemGETDOCS = URISolver.resolve(itemUri);
            if (!(itemGETDOCS instanceof GETDOCS)) {
                throw new CFException("CF005", itemUri, new Object[] { "GETDOCS" });
            }
            final ESDoc doc = new ESDoc(itemUri);
            final ESDocRevision[] arr$;
            final ESDocRevision[] revisions = arr$ = doc.getRevisionsList();
            for (final ESDocRevision revision : arr$) {
                if (vVersionID != null) {
                    final String versionID = vVersionID.firstElement();
                    if (revision.getId().equals(versionID)) {
                        eltArrayOfVersion.addContent((Content)this.versionToJDOM(revision));
                    }
                }
                else {
                    eltArrayOfVersion.addContent((Content)this.versionToJDOM(revision));
                }
            }
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
            final Element eltResult = new Element("Result");
            eltResult.addContent((Content)eltArrayOfVersion);
            this.eltReturnFm.addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_doversionaction() {
        try {
            final Vector<String> vItemID = this.getMandatoryParam("ItemID");
            final Vector<String> vVersionID = this.getMandatoryParam("VersionID");
            final Vector<String> vActionName = this.getMandatoryParam("ActionName");
            final String itemUri = vItemID.firstElement();
            final ESDoc doc = new ESDoc(itemUri);
            final ESDocRevision[] revisions = doc.getRevisionsList();
            final String actionName = vActionName.firstElement();
            for (final ESDocRevision revision : revisions) {
                if (actionName.equalsIgnoreCase("Delete")) {
                    if (revision.getId().equals(vVersionID.firstElement())) {
                        revision.delete(true);
                        this.cmd_getversions();
                    }
                }
                else if (actionName.equalsIgnoreCase("Delete All")) {
                    revision.delete(true);
                    this.cmd_getversions();
                }
                else if (actionName.equalsIgnoreCase("Restore") && revision.getId().equals(vVersionID.firstElement())) {
                    final File filetoUpload = revision.getFile();
                    final ESDocAPI docAPI = new ESDocAPI(revision.getFileName(3));
                    docAPI.lock();
                    final ESDocParams docParams = new ESDocParams(filetoUpload);
                    docAPI.addRevision(docParams);
                    this.cmd_getversions();
                }
            }
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_getitem() {
        try {
            final Vector<String> vItemID = this.getMandatoryParam("ItemID");
            final Vector<String> vRecordID = this.getMandatoryParam("mID");
            final Vector<String> vListID = this.getMandatoryParam("listID");
            final Vector<String> vParentID = this.getMandatoryParam("ParentId");
            final Long rootId = Long.valueOf(vListID.firstElement());
            final Long parentId = Long.valueOf(vParentID.firstElement());
            Element eltChange = new Element("Change");
            final Element eltResult = new Element("Result");
            for (final String id : vItemID) {
                final ESURI uri = URISolver.resolve(id);
                if (uri instanceof GETDOCS) {
                    eltChange = this.processGetDocs(uri, vRecordID.firstElement(), eltChange, rootId, parentId);
                }
                else {
                    eltChange = this.processHdsFolder(id, eltChange);
                }
            }
            CFAPI.addElement(eltChange, "HasNext", false);
            CFAPI.addElement(eltChange, "HasPrevious", false);
            CFAPI.addElement(eltChange, "NextPageRequest", 0);
            CFAPI.addElement(eltChange, "PreviousPageRequest", 0);
            CFAPI.addElement(eltChange, "NextPageInfo", "");
            CFAPI.addElement(eltChange, "TotalItemCount", 0);
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
            eltResult.addContent((Content)eltChange);
            this.eltReturnFm.addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_updateitem() {
        try {
            final long lBegin = System.currentTimeMillis();
            final Vector<String> vRecordID = this.getMandatoryParam("mID");
            final Vector<String> vMetaData = this.getMandatoryParam("Metadata");
            final Vector<String> vNewItem = this.getMandatoryParam("CheckInOverwrite");
            final Boolean bNewItem = vNewItem.firstElement().equalsIgnoreCase("true");
            this.loadMetaData(vMetaData.get(0));
            final prfProfileAPI newPrfapi = new prfProfileAPI((long)Long.valueOf((String) htMetaData.get("ContentTypeId")));
            CFDoc doc = null;
            Element eltDoc = null;
            for (final String id : vRecordID) {
                final ESURI uri = URISolver.resolve(id);
                if (!(uri instanceof ESPRF)) {
                    throw new CFException("CF005", uri.toString(), new Object[] { "GETDOCS" });
                }
                final String context = "HDS,Tree";
                final prfProfileAPI prfapi = new prfProfileAPI((ESPRF)uri);
                CFDispatcher.htMetaData.remove("ContentType");
                CFDispatcher.htMetaData.remove("ContentTypeId");
                eltDoc = new Element("File");
                final String newTableName = newPrfapi.profile().getProfileDBTable();
                if (newTableName.equalsIgnoreCase(prfapi.profile().getProfileDBTable()) || !bNewItem) {
                    final TableDesc tdesc = new TableDesc(prfapi.profile().getProfileDBName(), prfapi.profile().getProfileDBTable());
                    CFDispatcher.htMetaData.put("#ukvalue#", uri.getPart(5));
                    CFDispatcher.htMetaData.remove(tdesc.getUKField());
                    final Hashtable<String, Object> htmetadata = this.getMetadataFromHT(CFDispatcher.htMetaData, tdesc, true);
                    final ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
                    final ModifyFcts modify = new ModifyFcts((ArrayList)arrerr);
                    final Vector<Hashtable<String, Object>> vRecord = new Vector<Hashtable<String, Object>>();
                    vRecord.add(htmetadata);
                    String recordkey = null;
                    try {
                        recordkey = modify.modifyOneTable(prfapi, context, prfapi.profile().getProfileDBName(), prfapi.profile().getProfileDBTable(), true, "", (Vector)vRecord)[1];
                        modify.commitDBUtilPool();
                        final long lEnd = System.currentTimeMillis();
                        modify.doJobOnCommit(lEnd - lBegin);
                    }
                    catch (Exception e) {
                        modify.rollBackDBUtilPool();
                        throw e;
                    }
                    finally {
                        if (modify != null) {
                            try {
                                modify.close();
                            }
                            catch (Exception e2) {
                                e2.printStackTrace();
                            }
                        }
                    }
                    if (recordkey == null) {
                        throw new Exception("record was not inserted");
                    }
                    continue;
                }
                else {
                    if (!bNewItem) {
                        continue;
                    }
                    final Vector<String> vParentID = this.getMandatoryParam("parentItemId");
                    final Vector<String> vItemID = this.getMandatoryParam("ItemID");
                    final String itemURI = vItemID.firstElement();
                    final Long parentId = Long.valueOf(vParentID.firstElement());
                    final ESDoc esDoc = new ESDoc(itemURI);
                    final String prfURI = ESPRF.toURI(newPrfapi.prfDBName(), newPrfapi.profile().getProfileCode(), "");
                    final ESPRF profileURI = (ESPRF)URISolver.resolve(prfURI);
                    final GETDOCS docURI = (GETDOCS)URISolver.resolve(itemURI);
                    doc = this.changeDocumentRecord(profileURI, esDoc.getDocName(), parentId, CFDispatcher.htMetaData, docURI, true);
                    final Vector<String> vmID = this.getMandatoryParam("mID");
                    final ESPRF oldPrfURI = (ESPRF)URISolver.resolve((String)vmID.firstElement());
                    final prfProfileAPI prf = new prfProfileAPI(prfURI);
                    final prfProfileHDSAPI prfHDS = new prfProfileHDSAPI("hds", oldPrfURI.getPart(4));
                    final String objURI = ESDB.toURI(prf.profile().getProfileDBName(), prf.profile().getProfileDBTable(), oldPrfURI.getPart(5));
                    final ESDB objESDB = (ESDB)URISolver.resolve(objURI);
                    final hdsObject obj = new hdsObject(prf.profile().getProfileDBName(), objESDB, (hdsObject)null, prfHDS);
                    obj.deleteObject();
                    if (doc == null) {
                        this.processError("Upload failed");
                    }
                    eltDoc = doc.toJdom();
                }
            }
            final Element eltResult = new Element("Result");
            eltResult.addContent((Content)eltDoc);
            (this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success)).addContent((Content)eltResult);
        }
        catch (Exception e3) {
            this.processError(e3);
        }
    }
    
    protected void cmd_deleteitem() throws Exception {
        try {
            final Vector<String> vID = this.getMandatoryParam("ItemID");
            final Vector<String> vmID = this.getMandatoryParam("mID");
            final String id = vID.firstElement();
            final ESURI uri = URISolver.resolve(id);
            if (uri instanceof GETDOCS) {
                final ESDoc doc = new ESDoc(id);
                doc.delete(true);
                final ESPRF prfURI = (ESPRF)URISolver.resolve((String)vmID.firstElement());
                final prfProfileAPI prf = new prfProfileAPI(prfURI);
                final prfProfileHDSAPI prfHDS = new prfProfileHDSAPI("hds", prfURI.getPart(4));
                String dbName = null;
                String tbName = null;
                String recordKey = null;
                if (prf != null) {
                    dbName = prf.profile().getProfileDBName();
                    tbName = prf.profile().getProfileDBTable();
                    recordKey = prfURI.getPart(5);
                }
                final ESDocAPI[] docs = ESDocAPI.fromRecord(dbName, tbName, recordKey, "DOCUMENT.DELETE");
                if (docs.length == 0 && this.service.getDeleteRecOnDeleteDoc()) {
                    final String objURI = ESDB.toURI(dbName, tbName, recordKey);
                    final ESDB objESDB = (ESDB)URISolver.resolve(objURI);
                    final hdsObject obj = new hdsObject(dbName, objESDB, (hdsObject)null, prfHDS);
                    obj.deleteObject();
                }
            }
            else {
                final ESAFolders fld = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                fld.deleteNode((long)Long.valueOf(id));
            }
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_execservermethod() {
        try {
            final Vector<String> vMethodName = this.getMandatoryParam("MethodName");
            String version = "";
            if (vMethodName.firstElement().equalsIgnoreCase("GetVersioningType")) {
                final Boolean isauto = this.service.getNsParams().getNSparamForUser(CurrentESSession.getUserCode()).IhmParam.isAuto();
                version = "AskForVersion";
                if (isauto) {
                    version = "AutoVersion";
                }
            }
            final Element eltResult = new Element("Result");
            final Element eltString = new Element("string");
            eltString.setText(version);
            eltResult.addContent((Content)eltString);
            (this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success)).addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_getsiteid() {
        try {
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
            final Element eltResult = new Element("Result");
            this.eltReturnFm.addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_createfolder() {
        try {
            final Vector<String> vParentURI = this.getMandatoryParam("pathURL");
            final Vector<String> vFolderName = this.getMandatoryParam("folderName");
            final ESURI parentURI = URISolver.resolve((String)vParentURI.firstElement());
            ESAFolders.node fld = null;
            if (!(parentURI instanceof HDS)) {
                throw new CFException("CF005", parentURI.toString(), new Object[] { "HDS" });
            }
            final ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
            final Long parentID = Long.valueOf(parentURI.getPart(5));
            fld = objFolders.addNode((String)vFolderName.firstElement(), (long)parentID);
            if (fld.getId() > -1L) {
                this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.folderCreated);
                final Element eltResult = new Element("Result");
                final CFFolder folder = new CFFolder(fld);
                eltResult.addContent((Content)folder.toJdom());
                this.eltReturnFm.addContent((Content)eltResult);
            }
            else {
                this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), false, cfParams.folderNotCreated);
            }
        }
        catch (Exception e) {
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), false, cfParams.folderNotCreated);
        }
    }
    
    protected void cmd_getitems() {
        DBUtil hdsdb = null;
        DBUtil sysdb = null;
        try {
        	setDefaultDMSDepartment();
            final Vector<String> vRootID = this.getMandatoryParam("ListGuid");
            final Vector<String> vfolderID = this.getMandatoryParam("folderID");
            final Vector<String> vNumberItems = this.getMandatoryParam("NumberItems");
            final Vector<String> vItemType = this.getMandatoryParam("ItemType");
            final String folderID = vfolderID.firstElement();
            final long lFolderID = Long.valueOf(folderID);
            final Long rootID = Long.valueOf(vRootID.firstElement());
            Vector<CFFolderAttr> vFolders = new Vector<CFFolderAttr>();
            Vector<CFDocAttr> vFiles = new Vector<CFDocAttr>();
            final Element eltResult = new Element("Result");
            final Element eltChange = new Element("Change");
            hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
            sysdb = new DBUtil();
            final Long numOfItems = Long.valueOf(vNumberItems.firstElement());
            CFPageInfo pageInfo = null;
            final Element eltFiles = new Element("Files");
            final Element eltFolders = new Element("Folders");
            final String itemType = vItemType.firstElement();
            final HashMap<String, Element> hmFields = new HashMap<String, Element>();
            if (itemType.equalsIgnoreCase("File")) {
                pageInfo = this.getNodeFiles(lFolderID, numOfItems, rootID);
                vFiles = pageInfo.getvFiles();
            }
            else if (itemType.equalsIgnoreCase("Folder")) {
                pageInfo = this.getNodeFolders(lFolderID, numOfItems);
                vFolders = pageInfo.getvFolders();
            }
            else {
                vFiles = this.getNodeFiles(lFolderID, rootID, Boolean.valueOf(false));
                vFolders = this.getNodeFolders(lFolderID, false);
            }
            for (final CFDocAttr obj : vFiles) {
                eltFiles.addContent((Content)obj.toESNetJDOM());
            }
            if (vFiles.size() > 0) {
                final CFDocAttr doc = vFiles.get(0);
                if (doc.getHmFields() != null) {
                    hmFields.putAll(doc.getHmFields());
                }
            }
            for (final CFFolderAttr fold : vFolders) {
                eltFolders.addContent((Content)fold.toESNetJDOM());
            }
            if (vFolders.size() > 0) {
                final CFFolderAttr fld = vFolders.get(0);
                if (fld.getHmFields() != null) {
                    hmFields.putAll(fld.getHmFields());
                }
            }
            final Element eltFields = new Element("Fields");
            final Set<String> set = hmFields.keySet();
            final Iterator<String> it = set.iterator();
            for (int i = 0; i < set.size(); ++i) {
                final String key = it.next();
                final Element eltField = hmFields.get(key);
                eltField.detach();
                eltFields.addContent((Content)eltField);
            }
            eltChange.addContent((Content)eltFields);
            eltChange.addContent((Content)eltFiles);
            eltChange.addContent((Content)eltFolders);
            if (pageInfo != null) {
                CFAPI.addElement(eltChange, "HasNext", pageInfo.hasNext());
                CFAPI.addElement(eltChange, "HasPrevious", pageInfo.hasPrev());
                CFAPI.addElement(eltChange, "NextPageRequest", pageInfo.getNextPosition());
                CFAPI.addElement(eltChange, "PreviousPageRequest", pageInfo.getPrevPosition());
                CFAPI.addElement(eltChange, "NextPageInfo", "");
                CFAPI.addElement(eltChange, "TotalItemCount", pageInfo.getTotalItemsCount());
                CFAPI.addElement(eltChange, "TokenString", "");
            }
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, "");
            eltResult.addContent((Content)eltChange);
            this.eltReturnFm.addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
        finally {
            DBUtil.close(sysdb);
            DBUtil.close(hdsdb);
        }
    }
    
    protected void cmd_itemexists() throws Exception {
        try {
            final Vector<String> vParentID = this.getMandatoryParam("parentID");
            final Vector<String> vItemName = this.getMandatoryParam("itemName");
            final Vector<String> vItemType = this.getMandatoryParam("ItemType");
            final String itemType = vItemType.firstElement();
            final String itemName = vItemName.firstElement();
            final Long parentID = Long.valueOf(vParentID.firstElement());
            final ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
            final ESAFolders.node parentNode = objFolders.getNode((long)parentID, -1L, 1L);
            boolean bExists = false;
            if (itemType.equalsIgnoreCase("File")) {
                bExists = this.checkDocExists(parentNode, itemName);
            }
            else if (itemType.equalsIgnoreCase("Folder")) {
                bExists = this.checkFldExists(parentNode, itemName);
            }
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), bExists, "");
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_getsubitems() {
        try {
        	setDefaultDMSDepartment();
            final Vector<String> vItemType = this.getMandatoryParam("ItemType");
            final Vector<String> vFolderID = this.getMandatoryParam("folderID");
            final Vector<String> vRootID = this.getMandatoryParam("ListGuid");
            final Long rootId = Long.valueOf(vRootID.firstElement());
            final String itemType = vItemType.firstElement();
            final long folderID = Long.valueOf(vFolderID.firstElement());
            Element eltFiles = null;
            Element eltFolders = null;
            Vector<CFDocAttr> vFiles = new Vector<CFDocAttr>();
            Vector<CFFolderAttr> vFolders = new Vector<CFFolderAttr>();
            eltFiles = new Element("Files");
            eltFolders = new Element("Folders");
            final HashMap<String, Element> hmFields = new HashMap<String, Element>();
            if (itemType.equalsIgnoreCase("File")) {
                vFiles = this.getNodeFiles(folderID, rootId, Boolean.valueOf(true));
            }
            else if (itemType.equalsIgnoreCase("Folder")) {
                vFolders = this.getNodeFolders(folderID, true);
            }
            else {
                vFiles = this.getNodeFiles(folderID, rootId, Boolean.valueOf(true));
                vFolders = this.getNodeFolders(folderID, true);
            }
            for (final CFDocAttr obj : vFiles) {
                eltFiles.addContent((Content)obj.toESNetJDOM());
            }
            if (vFiles.size() > 0) {
                final CFDocAttr doc = vFiles.get(0);
                if (doc.getHmFields() != null) {
                    hmFields.putAll(doc.getHmFields());
                }
            }
            for (final CFFolderAttr fold : vFolders) {
                eltFolders.addContent((Content)fold.toESNetJDOM());
            }
            if (vFolders.size() > 0) {
                final CFFolderAttr fld = vFolders.get(0);
                if (fld.getHmFields() != null) {
                    hmFields.putAll(fld.getHmFields());
                }
            }
            final Element eltChange = new Element("Change");
            final Element eltFields = new Element("Fields");
            final Set<String> set = hmFields.keySet();
            final Iterator<String> it = set.iterator();
            for (int i = 0; i < set.size(); ++i) {
                final String key = it.next();
                final Element eltField = hmFields.get(key);
                eltField.detach();
                eltFields.addContent((Content)eltField);
            }
            eltChange.addContent((Content)eltFields);
            eltChange.addContent((Content)eltFiles);
            eltChange.addContent((Content)eltFolders);
            CFAPI.addElement(eltChange, "HasNext", false);
            CFAPI.addElement(eltChange, "HasPrevious", false);
            CFAPI.addElement(eltChange, "NextPageRequest", 0);
            CFAPI.addElement(eltChange, "PreviousPageRequest", 0);
            CFAPI.addElement(eltChange, "TotalItemCount", 0);
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, "");
            final Element eltResult = new Element("Result");
            eltResult.addContent((Content)eltChange);
            this.eltReturnFm.addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_getspecificitem() {
        this.cmd_getitem();
    }
    
    protected void cmd_getlistinformation() {
    	setDefaultDMSDepartment();
        DBUtil hdsdb = null;
        DBUtil sysdb = null;
        ResultSet rs = null;
        hdsNode rootNode = null;
        try {
            final Vector<String> vListID = this.getMandatoryParam("ListId");
            final Vector<String> vConfigID = this.getMandatoryParam("FolderConfigId");
            final long listId = Long.valueOf(vListID.firstElement());
            final String configId = vConfigID.firstElement();
            hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
            sysdb = new DBUtil();
            rootNode = new hdsNode(listId, sysdb, hdsdb, CurrentESSession.getUserCode());
            final Vector<DBUtil.Field> vfields = new Vector<DBUtil.Field>();
            vfields.add(new DBUtil.Field("CONFIG_VALUE"));
            vfields.add(new DBUtil.Field("CONFIG_NAME"));
            final Vector<DBUtil.Field> vfieldsWhere = new Vector<DBUtil.Field>();
            vfieldsWhere.add(new DBUtil.Field("DKEY", (Object)configId));
            rs = sysdb.execQueryPrepareStatement("CSNSCONFIG", (Vector)vfields, (Vector)vfieldsWhere);
            final NSparams ns = new NSparams();
            NSparams.NSparam nsParam = null;
            if (rs != null && rs.next()) {
                final String name = rs.getString("CONFIG_NAME");
                final String value = rs.getString("CONFIG_VALUE");
                final NSparams nSparams = ns;
                nSparams.getClass();
                nsParam = nSparams.new NSparam(configId, name, value);
            }
            final Element eltChange = new Element("Change");
            eltChange.addContent((Content)this.hdsNodeToRootJdom(rootNode, nsParam, "ChangeList"));
            CFAPI.addElement(eltChange, "HasNext", 0);
            CFAPI.addElement(eltChange, "HasPrevious", 0);
            CFAPI.addElement(eltChange, "NextPageRequest", 0);
            CFAPI.addElement(eltChange, "PreviousPageRequest", 0);
            CFAPI.addElement(eltChange, "NextPageInfo", "");
            CFAPI.addElement(eltChange, "TotalItemCount", 0);
            final Element eltResult = new Element("Result");
            eltResult.addContent((Content)eltChange);
            (this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success)).addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
        finally {
            hdsNode.closeNodeCnx(rootNode);
            DBUtil.close(sysdb);
            DBUtil.close(hdsdb);
        }
    }
    
    protected void cmd_getpublickey() {
        final Element eltResult = new Element("Result");
        (this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success)).addContent((Content)eltResult);
    }
    
    protected void cmd_searchitems() {
        try {
            final Vector<String> vItemType = this.getMandatoryParam("ItemType");
            final Vector<String> vFolderID = this.getMandatoryParam("folderID");
            final Vector<String> vSearchKey = this.getMandatoryParam("SearchKey");
            final Vector<String> vListID = this.getMandatoryParam("listID");
            final Long rootID = Long.valueOf(vListID.firstElement());
            final Long folderID = Long.valueOf(vFolderID.firstElement());
            final String searchKey = vSearchKey.firstElement();
            final String itemType = vItemType.firstElement();
            final Vector<CFDocAttr> vDocs = new Vector<CFDocAttr>();
            final Vector<CFFolderAttr> vFolders = new Vector<CFFolderAttr>();
            if (itemType.equalsIgnoreCase("File")) {
                vDocs.addAll(this.getDocuments(folderID, searchKey, true, rootID, false));
            }
            else if (itemType.equalsIgnoreCase("Folder")) {
                vFolders.addAll(this.getFolders(folderID, searchKey, true, false));
            }
            else {
                vDocs.addAll(this.getDocuments(folderID, searchKey, true, rootID, false));
                vFolders.addAll(this.getFolders(folderID, searchKey, true, false));
            }
            final Element eltFiles = new Element("Files");
            final Element eltFolders = new Element("Folders");
            final HashMap<String, Element> hmFields = new HashMap<String, Element>();
            for (final CFFolderAttr fld : vFolders) {
                eltFolders.addContent((Content)fld.toESNetJDOM());
            }
            if (vFolders.size() > 0) {
                final CFFolderAttr fld2 = vFolders.get(0);
                if (fld2.getHmFields() != null) {
                    hmFields.putAll(fld2.getHmFields());
                }
            }
            for (final CFDocAttr doc : vDocs) {
                eltFiles.addContent((Content)doc.toESNetJDOM());
            }
            if (vDocs.size() > 0) {
                final CFDocAttr doc2 = vDocs.get(0);
                if (doc2.getHmFields() != null) {
                    hmFields.putAll(doc2.getHmFields());
                }
            }
            final Element eltChange = new Element("Change");
            final Element eltFields = new Element("Fields");
            final Set<String> set = hmFields.keySet();
            final Iterator<String> it = set.iterator();
            for (int i = 0; i < set.size(); ++i) {
                final String key = it.next();
                final Element eltField = hmFields.get(key);
                eltField.detach();
                eltFields.addContent((Content)eltField);
            }
            eltChange.addContent((Content)eltFields);
            eltChange.addContent((Content)eltFiles);
            eltChange.addContent((Content)eltFolders);
            CFAPI.addElement(eltChange, "HasNext", 0);
            CFAPI.addElement(eltChange, "HasPrevious", 0);
            CFAPI.addElement(eltChange, "NextPageRequest", 0);
            CFAPI.addElement(eltChange, "PreviousPageRequest", 0);
            CFAPI.addElement(eltChange, "NextPageInfo", "");
            CFAPI.addElement(eltChange, "TotalItemCount", 0);
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, "");
            final Element eltResult = new Element("Result");
            eltResult.addContent((Content)eltChange);
            this.eltReturnFm.addContent((Content)eltResult);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_deleteallitems() {
        try {
            final Vector<String> vListID = this.getMandatoryParam("listID");
            final ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
            final Long parentID = Long.valueOf(vListID.firstElement());
            final ESAFolders.node nParent = objFolders.getNode((long)parentID, -1L, 1L);
            final Vector<ESAFolders.element> vRecords = (Vector<ESAFolders.element>)nParent.getChildrenElements();
            final Vector<ESAFolders.node> vFolders = (Vector<ESAFolders.node>)nParent.getChildrenNodes();
            for (final ESAFolders.node node : vFolders) {
                objFolders.deleteNode(node.getId());
            }
            for (final ESAFolders.element element : vRecords) {
                final String objURI = ESDB.toURI(element.getDBName(), element.getTBName(), String.valueOf(element.getRcdId()));
                final ESDB objESDB = (ESDB)URISolver.resolve(objURI);
                final ESPRF prfURI = (ESPRF)URISolver.resolve(element.getPRFURI());
                final prfProfileHDSAPI prf = new prfProfileHDSAPI("HDS", prfURI.getPart(4));
                final hdsObject obj = new hdsObject(element.getDBName(), objESDB, (hdsObject)null, prf);
                obj.deleteObject();
            }
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_doinput() throws Exception {
        String uploadedFile = this.getuploadedZipFile(this.params);
        if (FilenameUtils.getExtension(uploadedFile).equalsIgnoreCase("zip")) {
            final String sUploadPath = this.params.getUploadPath();
            if (uploadedFile.toLowerCase().startsWith(sUploadPath.toLowerCase())) {
                uploadedFile = uploadedFile.substring(sUploadPath.length() + 1);
            }
            else {
                uploadedFile = uploadedFile.replaceAll("\\\\", "\\\\\\\\");
            }
            final boolean usePrf = this.service.getNsParams().getNSparamForCurrentUser().PrfParam.UsePrf;
            final String url = "action=showTemplate&Template=apps/esnet/templates/namespace/doInput.htm&isProcessXML=true&usePrf=" + usePrf + "&zipFile=" + uploadedFile;
            this.sendOpenWindow("ChooseYourInput", 800, 600, url);
            return;
        }
        throw new Exception("Files should be Zipped");
    }
    
    protected void cmd_showtemplate() {
        this.setOk("ok");
    }
    
    protected void cmd_dorecordman() throws Exception {
        final Vector<File> vFiles = this.getuploadedFiles(this.params);
        String extension = "";
        boolean bNoRecordMng = false;
        if (vFiles != null) {
            for (final File file : vFiles) {
                final String fileName = file.getName();
                extension = FilenameUtils.getExtension(fileName);
                final RecordManager rm = RecordManager.getRecordManager(clsStaticData.dPortalDBName, extension, "RECORDAUTOSET");
                final ESDocParams docParams = new ESDocParams(file);
                if (rm != null) {
                    final ESDocRecordAPI esdocRecord = new ESDocRecordAPI(rm.getDBName(), rm.getDBTable(), file);
                    esdocRecord.attachDoc(docParams);
                }
                else {
                    clsStaticData.tra.error((Object)("No recordManager was found for the following extension : " + extension));
                    bNoRecordMng = true;
                }
                if (bNoRecordMng) {
                    this.processError("Error uploading file " + file.getName() + " \n\r No recordManager was found for the extension : " + extension);
                }
                else {
                    this.setOk("File " + file.getName() + " uploaded successfully");
                }
            }
        }
    }
    
    protected void cmd_docapture() throws Exception {
        final Vector<DefJob> vectJobs = this.getNSJobs();
        if (vectJobs.size() == 0) {
            this.processError("The server does not contains any jobs for NameSpace!\n\r Please contact your Administrator.");
        }
        else if (vectJobs.size() == 1) {
            String zipFilepath = "";
            final String zipFile = (String) htMetaData.get("ZipFile");
            final Boolean isZip = zipFile.equalsIgnoreCase("true");
            if (!isZip) {
                throw new Exception("Files should be Zipped");
            }
            zipFilepath = this.getuploadedZipFile(this.params);
            zipFilepath = zipFilepath.replaceAll("\\\\", "\\\\\\\\");
            this.startJob(vectJobs.get(0), zipFilepath);
            this.setOk("Job Executed Successfully");
        }
        else {
            String zipFilepath = this.getuploadedZipFile(this.params);
            zipFilepath = zipFilepath.replaceAll("\\\\", "\\\\\\\\");
            this.sendOpenWindow("ChooseYourJob", 400, 300, "action=listJobs&isProcessXML=true&zipFile=" + zipFilepath + "&Template=apps/esnet/templates/namespace/capture/jobList.htm");
        }
    }
    
    protected void cmd_getmappedmetadata() throws Exception {
        final String dbName = this.getParamS("DBName", "");
        final String tableName = this.getParamS("TableName", "");
        final String sUploadPath = this.params.getUploadPath();
        String zipFilepath = this.getParamS("zipFile", "");
        if (!zipFilepath.toLowerCase().startsWith(sUploadPath.toLowerCase())) {
            zipFilepath = sUploadPath + File.separator + zipFilepath;
        }
        final File[] uploadedFile = CFAPI.getzipFiles(zipFilepath, true, false);
        final TableDesc tdesc = new TableDesc(dbName, tableName);
        RecordSetter recordSetter = null;
        Hashtable<String, Object> htFields = null;
        for (final File fileobj : uploadedFile) {
            recordSetter = RecordSetterFactory.getRecordSetter(tdesc, fileobj);
            recordSetter.init(tdesc);
            if (recordSetter.getHmParams() != null) {
                htFields = new Hashtable<String, Object>();
                recordSetter.update((Hashtable)htFields);
            }
        }
        final HashtableParams hsParam = new HashtableParams();
        if (htFields != null) {
            final Enumeration<String> enumKeys = htFields.keys();
            while (enumKeys.hasMoreElements()) {
                final String key = enumKeys.nextElement();
                final String value = (String) htFields.get(key);
                hsParam.put(key, value);
            }
        }
        tdesc.fillFMRoot(this.params, hsParam, "insert");
        this.isFmProcess = true;
    }
    
    protected void cmd_getsystemfolders() throws Exception {
//        final String sReplace = this.service.getESnetReplaceChar();
//        final Vector<NSparams.NSparam.NSesnetParam.DropFolder> vectdropFolder = this.service.getNsParams().getNSparamForUser(CurrentESSession.getUserCode()).EsnetParam.DropFolders;
//        final Element eltChange = new Element("Change");
//        for (final NSparams.NSparam.NSesnetParam.DropFolder dropFolder : vectdropFolder) {
//            eltChange.addContent((Content)this.addDropFolder(dropFolder.name, dropFolder.action, sReplace));
//        }
//        this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, "");
//        final Element eltResult = new Element("Result");
//        eltResult.addContent((Content)eltChange);
//        this.eltReturnFm.addContent((Content)eltResult);
    }
    
    protected void cmd_listexists() {
        DBUtil hdsdb = null;
        DBUtil sysdb = null;
        hdsNode node = null;
        try {
            final Vector<String> vItemID = this.getMandatoryParam("listID");
            final Long nodeID = Long.valueOf(vItemID.firstElement());
            hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
            sysdb = new DBUtil();
            node = new hdsNode((long)nodeID, sysdb, hdsdb, CurrentESSession.getUserCode());
            final Boolean bExists = node.SystAttr().NodeID() != -1L;
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), bExists, "");
        }
        catch (Exception e) {
            this.processError(e);
        }
        finally {
            DBUtil.close(hdsdb);
            DBUtil.close(sysdb);
            hdsNode.closeNodeCnx(node);
        }
    }
    
    private void sendOpenWindow(final String title, final int width, final int height, String url) {
        final Element eltChange = new Element("Change");
        CFAPI.addElement(eltChange, "Status", "redirect");
        if (Template.isCSRFVerify()) {
            url = url + "&CSRFId=" + CurrentESSession.getCSRFId();
        }
        CFAPI.addElement(eltChange, "Url", url);
        CFAPI.addElement(eltChange, "Title", title);
        CFAPI.addElement(eltChange, "Width", width);
        CFAPI.addElement(eltChange, "Height", height);
        this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, "");
        final Element eltResult = new Element("Result");
        eltResult.addContent((Content)eltChange);
        this.eltReturnFm.addContent((Content)eltResult);
    }
    
    protected void cmd_listjobs() throws DTSException {
        final Vector<DefJob> vectJobs = this.getNSJobs();
        for (final DefJob defJob : vectJobs) {
            this.eltReturnFm.addContent((Content)defJob.toJDOM());
        }
    }
    
    private void setOk(final String msg) {
        this.error = "";
        final Element eltChange = new Element("Change");
        CFAPI.addElement(eltChange, "Status", msg);
        this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
        final Element eltResult = new Element("Result");
        eltResult.addContent((Content)eltChange);
        this.eltReturnFm.addContent((Content)eltResult);
    }
    
    protected void cmd_discardcheckout() {
        this.cmd_checkinfile();
    }
    
    protected void cmd_insertdocument() throws Exception {
        final String dbname = this.getParamS("DBName", "");
        final String tablename = this.getParamS("TableName", "");
        final String sPrfUri = this.getParamS("PrfURI", "");
        String xmlFields = "";
        if (this.hsParam.get((Object)"methodName") != null && this.hsParam.get((Object)"methodName").equals("XMLValue")) {
            xmlFields = (String)this.hsParam.get((Object)"Data");
        }
        String zipFilepath = this.getParamS("zipFile", "");
        final String sUploadPath = this.params.getUploadPath();
        if (!zipFilepath.toLowerCase().startsWith(sUploadPath.toLowerCase())) {
            zipFilepath = sUploadPath + File.separator + zipFilepath;
        }
        final boolean checkUnicity = this.getParamB("checkUnicity", "false");
        this.uploadNewDocument(dbname, tablename, sPrfUri, xmlFields, zipFilepath, checkUnicity);
    }
    
    protected void cmd_startjob() throws Exception {
        final String jobname = this.getParamS("JobName", "");
        final String ZipFile = this.getParamS("zipFile", "");
        this.startJob(jobname, ZipFile);
    }
    
    protected void cmd_getbrowseurl() throws Exception {
        final Vector<String> vItemID = this.getMandatoryParam("ItemID");
        final Vector<String> vItemType = this.getMandatoryParam("ItemType");
        final String itemType = vItemType.firstElement();
        final String itemID = vItemID.firstElement();
        String url = clsStaticData.getCoreParamString("core-contexturl", "");
        if (itemType.equalsIgnoreCase("File")) {
            final PermalinkAPI perma = new PermalinkAPI(PermalinkEncoderBase64.class.getCanonicalName());
            final String permalink = perma.encode(itemID).getPermalink();
            url = url + "/" + permalink;
        }
        else if (itemType.equalsIgnoreCase("Folder") || itemType.equalsIgnoreCase("List")) {
            url = url + "/ShowPage?Template=apps/hds/prf/templates/FolderFrameTree.htm&NodeLst=True&UseFM=yes&Manage=yes&ServiceName=HDS&NodeID=" + itemID;
            if (Template.isCSRFVerify()) {
                url = url + "&CSRFId=" + CurrentESSession.getCSRFId();
            }
        }
        else if (itemType.equalsIgnoreCase("Web")) {
            url += "/ShowPage?Template=frmMainClassic&UseFM=yes";
            if (Template.isCSRFVerify()) {
                url = url + "&CSRFId=" + CurrentESSession.getCSRFId();
            }
        }
        this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
        final Element eltResult = new Element("Result");
        final Element eltString = new Element("string");
        eltString.setText(url);
        eltResult.addContent((Content)eltString);
        this.eltReturnFm.addContent((Content)eltResult);
    }
    
    protected void cmd_redirectto() throws Exception {
        final Vector<String> vParams = this.getMandatoryParam("Parameters");
        final String[] sParams = vParams.firstElement().split(";");
        String sURL = clsStaticData.getCoreParamString("core-contexturl", "") + "/";
        Url url = null;
        final Hashtable<String, String> htParams = new Hashtable<String, String>();
        for (final String param : sParams) {
            final String[] sValues = param.split("=");
            htParams.put(sValues[0].toLowerCase(), sValues[1]);
        }
        final String urlType = htParams.get("type");
        if (urlType.equalsIgnoreCase("editproperties")) {
            final ESPRF prf = (ESPRF)URISolver.resolve((String)htParams.get("mid"));
            final prfProfileAPI prfapi = new prfProfileAPI(prf);
            final String context = "R.UPDATE_TLB.ADDON=ShowPage?Template=${sd.hdsPrfPath}/templates/addons/addon_tlb.htm;R.ProfileURI=" + prf.toString() + ";R.ProfileContext=HDS,Tree;R.SERVICENAME=HDS;R.Target=ObjShow";
            final String dbname = prfapi.profile().getProfileDBName();
            final String view = prfapi.profile().getProfileDBTable();
            final String Code = prf.getPart(5);
            url = new Url("cf-MetadataEdit");
            url.setParameter("Code", Code);
            url.setParameter("DBName", dbname);
            url.setParameter("TableName", view);
            url.setParameter("ContextParams", context);
            url.setParameter("AllowDisplayDoc", "false");
            url.setParameter("isProcessXML", "true");
            sURL += url.toString();
            if (Template.isCSRFVerify()) {
                sURL = sURL + "&CSRFId=" + CurrentESSession.getCSRFId();
            }
        }
        else if (urlType.equalsIgnoreCase("upload")) {
            final Vector<String> vMappingsCollection = this.getMandatoryParam("mappings");
            final String mappingsCollection = vMappingsCollection.firstElement();
            final String mid = htParams.get("mid");
            final String parentURI = htParams.get("parentfolder");
            HDS parentHDS = null;
            if (!parentURI.equals("")) {
                parentHDS = (HDS)URISolver.resolve(parentURI);
            }
            final long lNodeId = Long.valueOf(parentHDS.getPart(5));
            final String defprfuri = this.getDefaultDocumentTypeForANode(lNodeId);
            url = new Url("cf-ShowDropHds");
            url.setParameter("parentID", lNodeId);
            url.setParameter("zipFile", "");
            url.setParameter("defaultPRF", defprfuri);
            url.setParameter("recordURI", mid);
            url.setParameter("isProcessXML", "true");
            url.setUrlValue(url.toString() + "&mappingsCollection=" + mappingsCollection.replace("&", "[u0026]"));
            sURL += url.toString();
            if (Template.isCSRFVerify()) {
                sURL = sURL + "&CSRFId=" + CurrentESSession.getCSRFId();
            }
        }
        else if (urlType.equalsIgnoreCase("viewproperties")) {
            final ESPRF prf = (ESPRF)URISolver.resolve((String)htParams.get("mid"));
            final prfProfileAPI prfapi = new prfProfileAPI(prf);
            final String context = "R.VIEW_TLB.ADDON=ShowPage?Template=apps/esnet/templates/addons/addon_hideRecordTlb.htm;R.ProfileURI=" + prf.toString() + ";R.ProfileContext=HDS,Tree;R.SERVICENAME=HDS;R.Target=ObjShow";
            final String dbname = prfapi.profile().getProfileDBName();
            final String view = prfapi.profile().getProfileDBTable();
            final String Code = prf.getPart(5);
            url = new Url("cf-MetadataView");
            url.setParameter("Code", Code);
            url.setParameter("DBName", dbname);
            url.setParameter("TableName", view);
            url.setParameter("ContextParams", context);
            url.setParameter("AllowDisplayDoc", "false");
            url.setParameter("isProcessXML", "true");
            sURL += url.toString();
            if (Template.isCSRFVerify()) {
                sURL = sURL + "&CSRFId=" + CurrentESSession.getCSRFId();
            }
        }
        this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), true, cfParams.success);
        final Element eltResult = new Element("Result");
        final Element eltRedirectParams = new Element("RedirectParams");
        final Element eltUrl = new Element("Url".toUpperCase());
        eltUrl.setText(sURL);
        final Element eltSessionId = new Element("JSESSIONID");
        eltSessionId.setText(CurrentESSession.getEncryptedId());
        eltRedirectParams.addContent((Content)eltUrl);
        eltRedirectParams.addContent((Content)eltSessionId);
        eltResult.addContent((Content)eltRedirectParams);
        this.eltReturnFm.addContent((Content)eltResult);
    }
    
    protected void cmd_updaterecord() throws Exception {
        final String snewPrf = this.getParamS("PrfURI", "");
        String xmlFields = "";
        if (this.hsParam.get((Object)"methodName") != null && this.hsParam.get((Object)"methodName").equals("XMLValue")) {
            xmlFields = (String)this.hsParam.get((Object)"Data");
        }
        final String parentId = this.getParamS("id", "");
        final String recordURI = this.getParamS("recordURI", "");
        final boolean checkUnicity = this.getParamB("checkUnicity", "false");
        final String[] arr$;
        final String[] sRecordURIS = arr$ = recordURI.split(",");
        for (final String uri : arr$) {
            final ESPRF oldPrfURI = (ESPRF)URISolver.resolve(uri);
            final ESPRF newPrefURI = (ESPRF)URISolver.resolve(snewPrf);
            final long lBegin = System.currentTimeMillis();
            final prfProfileAPI oldprf = new prfProfileAPI(oldPrfURI);
            final prfProfileAPI newPrf = new prfProfileAPI(newPrefURI);
            this.isProcessXML = true;
            TableDesc tdesc = null;
            if (oldPrfURI.getPart(4).equalsIgnoreCase(newPrefURI.getPart(4))) {
                tdesc = new TableDesc(oldprf.profile().getProfileDBName(), oldprf.profile().getProfileDBTable());
                final String context = "HDS,esnetTree";
                final Hashtable<String, Object> htmetadata = this.getMetadataFromXml(xmlFields, tdesc, true);
                htmetadata.put("#ukvalue#", oldPrfURI.getPart(5));
                final ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
                final ModifyFcts modify = new ModifyFcts((ArrayList)arrerr);
                final Vector<Hashtable<String, Object>> vRecord = new Vector<Hashtable<String, Object>>();
                vRecord.add(htmetadata);
                String recordkey = null;
                try {
                    recordkey = modify.modifyOneTable(oldprf, context, oldprf.profile().getProfileDBName(), oldprf.profile().getProfileDBTable(), true, "", (Vector)vRecord, checkUnicity)[1];
                    modify.commitDBUtilPool();
                    final long lEnd = System.currentTimeMillis();
                    modify.doJobOnCommit(lEnd - lBegin);
                }
                catch (Exception e) {
                    modify.rollBackDBUtilPool();
                    throw e;
                }
                finally {
                    if (modify != null) {
                        try {
                            modify.close();
                        }
                        catch (Exception e2) {
                            e2.printStackTrace();
                        }
                    }
                }
                if (recordkey == null) {
                    throw new Exception("record was not inserted");
                }
            }
            else {
                tdesc = new TableDesc(newPrf.profile().getProfileDBName(), newPrf.profile().getProfileDBTable());
                final Long lParentId = Long.valueOf(parentId);
                final ESDocAPI[] arr$2;
                final ESDocAPI[] docs = arr$2 = ESDocAPI.fromRecord(oldPrfURI.getPart(3), oldprf.profile().getProfileDBTable(), oldPrfURI.getPart(5), "DOCUMENT.READ");
                for (final ESDocAPI esDocAPI : arr$2) {
                    final Hashtable<String, Object> htmetadata2 = this.getMetadataFromXml(xmlFields, tdesc, false);
                    final GETDOCS docURI = (GETDOCS)URISolver.resolve(esDocAPI.getFileName(3));
                    this.changeDocumentRecord(newPrefURI, esDocAPI.getDocName(), lParentId, htmetadata2, docURI, false);
                }
                final prfProfileHDSAPI prfHDS = new prfProfileHDSAPI("hds", oldPrfURI.getPart(4));
                final String objURI = ESDB.toURI(oldprf.profile().getProfileDBName(), oldprf.profile().getProfileDBTable(), oldPrfURI.getPart(5));
                final ESDB objESDB = (ESDB)URISolver.resolve(objURI);
                final hdsObject obj = new hdsObject(oldprf.profile().getProfileDBName(), objESDB, (hdsObject)null, prfHDS);
                obj.deleteObject();
            }
        }
    }
    
    protected void cmd_checkitemexistsbyid() {
        DBUtil hdsdb = null;
        DBUtil sysdb = null;
        hdsNode node = null;
        try {
            final Vector<String> vItemID = this.getMandatoryParam("ItemID");
            final String itemID = vItemID.firstElement();
            boolean bExists = false;
            final ESURI uri = URISolver.resolve(itemID);
            if (uri instanceof GETDOCS) {
                final ESDocAPI doc = new ESDocAPI(itemID);
                bExists = doc.getDoc().exists();
            }
            else if (MiscTool.isInteger(itemID)) {
                hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
                sysdb = new DBUtil();
                node = new hdsNode((long)Long.valueOf(itemID), sysdb, hdsdb, CurrentESSession.getUserCode());
                bExists = (node.SystAttr().NodeID() != -1L);
            }
            this.eltReturnFm = this.responseToJDOM(this.sCmd, this.formatUTC(this.beginDate), bExists, "");
        }
        catch (Exception e) {
            this.processError(e);
        }
    }
    
    protected void cmd_getmappedfields() throws Exception {
        String dbName = getParamS("DBName", "");
        String tableName = getParamS("TableName", "");
        String mappingsCollection = getParamS("mappingsCollection", "");
        TableDesc tdesc = new TableDesc(dbName, tableName);
        HashtableParams hsParam = new HashtableParams();
//        if (mappingsCollection != null && !mappingsCollection.isEmpty()) {
//            clsJDOM mappingsJdom = new clsJDOM(mappingsCollection.replace("&", "[u0026]"));
//            Element eltMappingsCollection = mappingsJdom.getRootElement();
//            Iterator<Element> itContentTypes = eltMappingsCollection.getChildren().iterator();
//            while (itContentTypes.hasNext()) {
//                Element eltContentType = itContentTypes.next();
//                String contentTypeID = eltContentType.getChildText("Id");
//                prfProfileAPI prfapi = new prfProfileAPI(Long.valueOf(contentTypeID));
//                if (prfapi.prfDBName().equalsIgnoreCase(dbName) && prfapi.profile().getProfileDBTable().equalsIgnoreCase(tableName)) {
//                    Iterator<Element> itMappings = eltContentType.getChildren("mappingValue").iterator();
//                    while (itMappings.hasNext()) {
//                        Element eltMapping = itMappings.next();
//                        String fieldID = eltMapping.getChildText(xmlTags.fieldID);
//                        String[] sFields = fieldID.split("\\.");
//                        String fieldId = sFields[2];
//                        String Control = tdesc.getFieldProp(fieldId, "control");
//                        String fieldValue = eltMapping.getChildText(xmlTags.value).replace("[u0026]",
//                                                                                           "&");
//                        if (Control != null && Control.toLowerCase().startsWith("date") && !fieldValue.equals("")) {
//                            Long ticks = Long.parseLong(fieldValue);
//                            Date d = getDateFromTicks(ticks);
//                            fieldValue = tdesc.getVisibleDateFormat(fieldId).format(d);
//                        }
//
//                        hsParam.put(fieldId, decodeUTF8(fieldValue));
//                    }
//
//                }
//            }
//        }
        tdesc.fillFMRoot(params, hsParam, "insert");
        this.isFmProcess = true;
    }
    
    private enum version
    {
        MinorVersion("MIN"), 
        MajorVersion("MAJ"), 
        Overwrite("REPLACE"), 
        UpdateVersion("MDF"), 
        AutoVersion("Auto"), 
        Default(CFDispatcher.defaultVersioning);
        
        String versionType;
        
        private version(final String type) {
            this.versionType = type;
        }
        
        public String getVersionType() {
            return this.versionType;
        }
    }
    
    public static final class cfParams
    {
        public static final String success;
        public static final String failure;
        public static final String successDesc;
        public static final String failureDesc;
        public static final String successDescCheckin;
        public static final String failureDescCheckout;
        public static final String successDescCheckout;
        public static final String True;
        public static final String False;
        public static final String folderCreated;
        public static final String folderNotCreated;
        public static final String downloadFile = "downloadfilebytesbychunks";
        public static final String requestType = "requesttype";
        public static final String actionRequest = "actionrequest";
        public static final String metadataFields = "metadatafields";
        public static final String uploadFiles = "uploadfiles";
        public static final String downloadFiles = "downloadfiles";
        public static final String action = "action";
        public static final String fileURLorID = "FileURLorID";
        public static final String versionId = "VersionId";
        public static final String listNames = "listNames";
        public static final String pattern = "pattern";
        public static final String fileID = "fileID";
        public static final String listID = "listID";
        public static final String recursive = "recursive";
        public static final String folderURI = "FolderURI";
        public static final String contentType = "ContentType";
        public static final String contentTypeID = "ContentTypeId";
        public static final String ListId = "ListId";
        public static final String folderConfigId = "FolderConfigId";
        public static final String tokenString = "tokenString";
        public static final String listTitle = "listTitle";
        public static final String folderID = "folderID";
        public static final String fileName = "fileName";
        public static final String metadata = "metadata";
        public static final String listIDs = "listIDs";
        public static final String ItemID = "ItemID";
        public static final String versionID = "VersionID";
        public static final String actionName = "ActionName";
        public static final String delete = "Delete";
        public static final String deleteAll = "Delete All";
        public static final String restore = "Restore";
        public static final String mId = "mID";
        public static final String parentItemId = "parentItemId";
        public static final String parentID = "parentID";
        public static final String methodName = "MethodName";
        public static final String GetEmailContentType = "GetEmailContentType";
        public static final String pathURL = "pathURL";
        public static final String folderName = "folderName";
        public static final String listGuid = "ListGuid";
        public static final String currentID = "currentID";
        public static final String numberItems = "NumberItems";
        public static final String itemType = "ItemType";
        public static final String actionType = "actionType";
        public static final String itemName = "itemName";
        public static final String isFolder = "IsFolder";
        public static final String searchKey = "SearchKey";
        public static final String file = "File";
        public static final String folder = "Folder";
        public static final String previous = "previous";
        public static final String itemURL = "ItemURL";
        public static final String itemGUID = "ItemGuid";
        public static final String docID = "DocID";
        public static final String Metadata = "Metadata";
        public static final String checkInOverwrite = "CheckInOverwrite";
        public static final String list = "List";
        public static final String web = "Web";
        public static final String versioningType = "VersioningType";
        public static final String checkinComments = "CheckinComments";
        public static final String getVersioningType = "GetVersioningType";
        public static final String Parameters = "Parameters";
        public static final String mappingsCollection = "mappings";
        public static final String parentId = "ParentId";
        
        static {
            success = CFDispatcher.dico.translate("Success", CFDispatcher.lang);
            failure = CFDispatcher.dico.translate("Failure", CFDispatcher.lang);
            successDesc = CFDispatcher.dico.translate("DeleteItem", CFDispatcher.lang);
            failureDesc = CFDispatcher.dico.translate("ItemNotFound", CFDispatcher.lang);
            successDescCheckin = CFDispatcher.dico.translate("CheckInFile", CFDispatcher.lang);
            failureDescCheckout = CFDispatcher.dico.translate("FileCheckedOutBy", CFDispatcher.lang);
            successDescCheckout = CFDispatcher.dico.translate("FileCheckOutSuccess", CFDispatcher.lang);
            True = CFDispatcher.dico.translate("True", CFDispatcher.lang);
            False = CFDispatcher.dico.translate("False", CFDispatcher.lang);
            folderCreated = CFDispatcher.dico.translate("FolderCreatedSuccessfully", CFDispatcher.lang);
            folderNotCreated = CFDispatcher.dico.translate("FolderWasNotCreated", CFDispatcher.lang);
        }
    }
}
