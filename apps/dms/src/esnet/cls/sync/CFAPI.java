package esnet.cls.sync;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.time.DateFormatUtils;
import org.jdom.Document;
import org.jdom.Element;

import com.aspose.email.License;
import com.aspose.email.MailMessage;
import com.aspose.email.MailMessageLoadOptions;
import com.aspose.email.MailMessageSaveType;
import com.aspose.email.MessageFormat;

import es.cls.aspose.AsposeLicence;
import es.cls.bam.bamTools;
import es.cls.bam.actions.BamActionsSecurity;
import es.cls.core.clsMessage;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.ModifyFcts;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL.field;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.mappings.DocumentTypePrivilegeDbo;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ESDocRevision;
import es.cls.doc.ESDocRevision.AuthorizedExtensions;
import es.cls.dts.DTSException;
import es.cls.dts.dtu.impl.DTUNameSpace;
import es.cls.dts.job.JobManager;
import es.cls.dts.job.def.DefJob;
import es.cls.dts.job.store.JobStore;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsTools;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.pool.TmpFile;
import es.cls.prf.prfFactory;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfProfileServiceAPI;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.cls.uri.driver.GETDOCS;
import es.cls.uri.driver.HDS;
import es.face.hds.ESAFolders;
import es.face.hds.ESAFolders.element;
import es.face.hds.ESAFolders.node;
import es.face.record.ESARecord;
import esnet.cls.ESNETService;
import esnet.cls.namespace.NSparams;
import esnet.cls.namespace.NSparams.NSparam;
import esnet.cls.sync.CFDispatcher.cfParams;
import esnet.cls.sync.XmlElements.xmlFieldTags;
import esnet.cls.sync.XmlElements.xmlTags;
import esnet.cls.sync.log.HDSJournal;
import esnet.cls.sync.objects.CFDoc;
import esnet.cls.sync.objects.CFDocAttr;
import esnet.cls.sync.objects.CFFolderAttr;
import esnet.cls.sync.objects.CFNode;
import esnet.cls.sync.objects.CFPageInfo;
import hdsext.hdsNodeRightExt;

/**
 * <br/>
 * $Revision: 1.34.2.1 $ <br/>
 * $Date: 2016/04/08 12:44:46 $
 */

public class CFAPI {
    private static License AsposeLicense = null;

    private ESNETService   service;

    /**
     * common response for all actions
     * 
     * @param actionName
     * @param startTime
     * @param success
     * @param description
     * @return <XMP> <ActionResponse
     *         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
     *         xmlns:xsd="http://www.w3.org/2001/XMLSchema">
     *         <ActionName>DeleteItem</ActionName>
     *         <StartTime>2012-08-09T11:24:28.1872082Z</StartTime>
     *         <EndTime>2012-08-09T11:24:28.3592254Z</EndTime>
     *         <Success>true</Success> <Description>Item deleted
     *         successfully.</Description> </ActionResponse> </XMP>
     * 
     */
    public Element responseToJDOM(
                                  String actionName,
                                  String startTime,
                                  boolean success,
                                  String description) {

        Element eltResponse = new Element(XmlElements.xmlTags.actionResponse);

        addElement(eltResponse, XmlElements.xmlTags.actionName, actionName);
        addElement(eltResponse, XmlElements.xmlTags.startTime, startTime);
        addElement(eltResponse, XmlElements.xmlTags.endTime, formatUTC(new Date()));
        addElement(eltResponse, XmlElements.xmlTags.success, String.valueOf(success));
        addElement(eltResponse, XmlElements.xmlTags.description, description);

        return eltResponse;
    }

    /**
     * returns the root Element
     *
     * @param node
     * @param rootElementName
     * @return <XMP> <rootElementName>
     *         <Id>32</Id>
     *         <Type />
     *         <Name>F</Name>
     *         <Label>F</Label>
     *         <InternalName>F</InternalName>
     *         <Url>hds:///dPortal/NODE/32</Url>
     *         <CanEdit>true</CanEdit>
     *         <CanDelete>true</CanDelete>
     *         <CanAddDocs>true</CanAddDocs>
     *         <CanAddFolders>true</CanAddFolders>
     *         <Version>-1</Version>
     *         <VersioningType>AskForVersion</VersioningType>
     *         <FolderConfigID>1</FolderConfigID>
     *         <ForceCheckOut>false</ForceCheckOut>
     *         <isApplicationList>false</isApplicationList>
     *         <EnableContentTypes>true</EnableContentTypes>
     *         <DefaultViewUrl />
     *         <WebFullUrl />
     *         </rootElementName> </XMP>
     *
     * @throws Exception
     */
    public Element hdsNodeToRootJdom(hdsNode node, NSparam nsParam, String rootElementName)
                                                                                           throws Exception {
        ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
        Long nodeID = node.SystAttr().NodeID();
        Element changeList = new Element(rootElementName);
        if (nodeID != -1) {
            node currentnode = objFolders.getNode(nodeID, -1, 1);
            addElement(changeList, XmlElements.xmlTags.ID, nodeID);
            addElement(changeList, XmlElements.xmlChangeListTags.listType, "");
            String name = "";// node.SystAttr().Name();
            if (currentnode != null) {
                name = currentnode.getLabel();
            }
            addElement(changeList, XmlElements.xmlTags.Name, name);
            addElement(changeList, XmlElements.xmlTags.Label, name);
            addElement(changeList, XmlElements.xmlTags.internalName, name);
            addElement(changeList,
                       XmlElements.xmlTags.Url,
                       HDS.toURI(hdsTools.getHDSService().getHdsDBName(), true, nodeID));
            addElement(changeList, XmlElements.xmlTags.Edit, node.Rights().Write());
            addElement(changeList, XmlElements.xmlTags.Delete, node.Rights().Delete());
            addElement(changeList, XmlElements.xmlTags.folderCanAddDocs, node.Rights().Write()/*"true"*/);
            addElement(changeList, XmlElements.xmlTags.folderCanAddFolder, node.Rights().Write()/*"false"*/);
            addElement(changeList, XmlElements.xmlChangeListTags.listVersion, -1);
            service = (ESNETService) clsStaticData.getService(serviceList.STR_ESNET);
            String version = "AskForVersion";
            String configID = "";
            if (nsParam != null) {
                Boolean isauto = nsParam.IhmParam.isAuto();
                if (isauto) {
                    version = "AutoVersion";
                }
                configID = nsParam.configId;
            }
            addElement(changeList, XmlElements.xmlTags.versioningType, version);
            addElement(changeList, XmlElements.xmlTags.folderConfigId, configID);
            addElement(changeList, XmlElements.xmlChangeListTags.listForceCheckOut, "false");
            addElement(changeList, XmlElements.xmlTags.isApplicationList, "false");
            addElement(changeList, XmlElements.xmlChangeListTags.listenableContentTypes, "true");
            addElement(changeList, XmlElements.xmlChangeListTags.listdefaultViewUrl, "");
            addElement(changeList, XmlElements.xmlChangeListTags.listwebFullUrl, "");
            String prfId = "";
            if (node.get().getAttr().DfltAssocType() != -1) {
                prfProfileAPI prfAPI = getProfile(node.get().getAttr().DfltAssocType());
                prfId = String.valueOf(prfAPI.profile().getProfileId());
            }
            addElement(changeList, XmlElements.xmlTags.dfltDocContentType, prfId);
        }
        else {
            throw new Exception("List was deleted");
        }
        return changeList;
    }

    /**
     *
     * @param root
     * @param tagName
     * @param value
     */

    public static void addElement(Element root, String tagName, Object value) {
        Element e = new Element(tagName);
        if (value != null) {
            e.setText(value.toString());

        }
        root.addContent(e);
    }

    /**
     *
     * @param date
     * @return date as string
     */
    public String formatUTC(Date date) {

        return DateFormatUtils.formatUTC(date, DateFormatUtils.ISO_DATETIME_FORMAT.getPattern());

    }

    /**
     * returns the version Element
     *
     * @param revision
     * @return <XMP>
     *
     *         <Version>
     *         <ID>416</ID>
     *         <CheckInComment />
     *         <Created>2013-11-04T15:35:10</Created>
     *         <CreatedBy>cf</CreatedBy>
     *         <IsCurrentVersion>true</IsCurrentVersion>
     *         <Size>4</Size>
     *         <ItemGuid>getdocs:///DocMapCSDOCS.dPortal/416</ItemGuid>
     *         <Url>F/1 - Copy (2).txt</Url>
     *         <VersionLabel>1.0.0</VersionLabel>
     *         <ContentType>ESMAIL</ContentType>
     *         <CanDelete>false</CanDelete>
     *         <CanRestore>false</CanRestore>
     *         <Properties>
     *         <VersionProperty>
     *         <Key>Destinataire (Copie cachée)</Key>
     *         <Value />
     *         </VersionProperty>
     *         <VersionProperty>
     *         <Key>Date d'envoi</Key>
     *         <Value>04/11/2013</Value>
     *         </VersionProperty>
     *         <VersionProperty>
     *         <Key>Contenu</Key>
     *         <Value>cc</Value>
     *         </VersionProperty>
     *         .....
     *         </Properties>
     *         </Version>
     *
     *         </XMP>
     * @throws Exception
     */
    public Element versionToJDOM(ESDocRevision revision) throws Exception {

        Element eltVersion = new Element(XmlElements.xmlVersion.version);
        addElement(eltVersion, XmlElements.xmlVersion.versionID, revision.getId());
        addElement(eltVersion, XmlElements.xmlVersion.versionComment, revision.getDescription());

        addElement(eltVersion,
                   XmlElements.xmlVersion.versionCreationDate,
                   formatUTC(revision.getCreationDate()));

        addElement(eltVersion, XmlElements.xmlVersion.versionCreatedBy, revision.getUser());
        addElement(eltVersion, XmlElements.xmlVersion.versionIsCurrent, revision.isLatest());
        addElement(eltVersion, XmlElements.xmlVersion.versionSize, revision.getFileSize());
        addElement(eltVersion,
                   XmlElements.xmlVersion.itemGuiID,
                   revision.getFileName(ESDoc.FILENAMETYPE_GETDOCS));
        Vector<String> vItemURL = CFDispatcher.htParams.get(cfParams.itemURL.toLowerCase());

        addElement(eltVersion, XmlElements.xmlVersion.versionUrl, vItemURL.firstElement());

        addElement(eltVersion, XmlElements.xmlVersion.versionLabel, revision.getVersion());

        addElement(eltVersion,
                   XmlElements.xmlVersion.versionContentType,
                   revision.getProfile().profile().getProfileCode());
        addElement(eltVersion, "CanDelete", false);
        addElement(eltVersion, "CanRestore", false);

        String uri = ESDB.toURI(revision.getRecord());
        ESARecord rec = new ESARecord(uri);
        HashMap<String, field> fields = rec.getFields(true);
        TableDesc tb = new TableDesc(rec.dbname(), rec.tablename());
        Set<String> set = fields.keySet();
        Iterator<String> it = set.iterator();
        Element ret = null;
        Element eltProperties = new Element(XmlElements.xmlVersion.versionProperties);
        Element eltProperty = null;
        String fieldLabel = null;
        String fieldValue = null;
        for (int i = 0; i < set.size(); i++) {

            String key = it.next();
            field fld = fields.get(key);

            ret = fld.jdom(true);
            eltProperty = new Element(XmlElements.xmlVersion.versionProperty);
            if (ret.getChildText("FieldLabel") != null) {
                fieldLabel = ret.getChildText("FieldLabel");
            }

            if (ret.getChildText("FieldValue") != null) {
                fieldValue = ret.getChildText("FieldValue");
            }
            String pkName = tb.getUKField();
            String fieldName = ret.getChildText("FieldName");
            if (fieldName != null && !pkName.equalsIgnoreCase(fieldName)) {
                addElement(eltProperty, XmlElements.xmlVersion.versionKey, fieldLabel);
                addElement(eltProperty, XmlElements.xmlVersion.versionValue, fieldValue);
                eltProperties.addContent(eltProperty);
            }

        }

        eltVersion.addContent(eltProperties);

        return eltVersion;
    }

    public boolean getCanShowFile(element element,long lNodeId){
    	boolean showFile = false;
    	String hdsId,createdByDept, userCreate = "";
		try 
		{
			DBUtil dbUtil = new DBUtil(DMSService.DBName);
			hdsNodeRightExt nodeRight = new hdsNodeRightExt(dbUtil, null);
			
			//department list conditions
	        hdsId = element.getLinkId()+"";
	        HdsDataListDbObject hdsObject = new HdsDataListDbObject(hdsId);
	        createdByDept = hdsObject.getStringAttribute("CREATED_BY_DEPT","");
	        userCreate = hdsObject.getStringAttribute("USERCREAT","");
	        if(!nodeRight.getArrayRights(String.valueOf(lNodeId), false)[9])
	   	 	{
	        	if(createdByDept.equals("") || createdByDept.equals(CurrentESSession.getAttribute("dmsUserDIDepartmentId")+"")) 
	        		showFile = true;
	        	else
	        		showFile = false;
	   		 
	        	if ( showFile && (!nodeRight.getArrayRights(String.valueOf(lNodeId), false)[8])) 
	        	{
	        		if(userCreate.equals(CurrentESSession.getUserCode()))
	        			showFile = true;
	        		else
	        			showFile = false;
	        	}
	   	 	}
	        else
	        {
	        	showFile = true;
	        }
	        nodeRight.close();
			dbUtil.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
    	return showFile;
    }
    
    /**
     * returns the docs under the node having lNodeId
     *
     * @param lNodeId
     * @param numOfItems
     *            -1 to get all items
     * @return Vector<CFDocAttr>
     * @throws Exception
     */
    public CFPageInfo getNodeFiles(long lNodeId, long numOfItems, Long rootID) throws Exception 
    {
        Vector<String> vCurrentID = CFDispatcher.htParams.get(cfParams.currentID.toLowerCase());
        String currentID = vCurrentID.firstElement();
        CFPageInfo pageInfo = null;
        String dbname = hdsTools.getHDSService().getHdsDBName();
        ESAFolders objFolders = new ESAFolders(dbname);
        if (lNodeId == -1) {
            throw new CFException(CFException.ERR_INVALID_ARG, new Object[] { lNodeId, "Node ID" });
        }
        else 
        {
            node currentnode = objFolders.getNode(lNodeId, -1, 1);
            // adding documents
            Vector<element> childrenElement = currentnode.getChildrenElements();
            Vector<element> childrenElement1 = new Vector();
            boolean showFile = false;
            
            for (Iterator<element> iterator = childrenElement.iterator(); iterator.hasNext();) {
                element element = iterator.next();
                showFile = getCanShowFile(element,lNodeId);
                
                if(showFile){
                	childrenElement1.add(element);
                }
            }
            pageInfo = getNextDocs(currentID, childrenElement1, numOfItems, rootID);
        }
        return pageInfo;
    }

    private CFPageInfo getNextDocs(
                                   String currentID,
                                   Vector<element> childrenElement,
                                   long numOfItems,
                                   Long rootID) throws Exception {
        Vector<CFDocAttr> vhdsObjectAttr = new Vector<CFDocAttr>();
        boolean bAdd = numOfItems == -1;
        int counter = 0;
        String prevPos = null;
        String nextPos = null;
        boolean hasNext = true;
        boolean hasPrev = true;
        int totalItems = 0;
        Vector<CFNode> vNodes = new Vector<CFNode>();

        // get all records and their documents
        for (int j = 0; j < childrenElement.size(); j++) {
            element elt = childrenElement.get(j);
            ESDocAPI docs[] = ESDocAPI.fromRecord(elt.getDBName(),
                                                  elt.getTBName(),
                                                  String.valueOf(elt.getRcdId()),
                                                  ESDocAPI.RIGHT_VIEW);

            for (ESDocAPI doc : docs) {
                CFNode node = new CFNode(elt, doc);
                vNodes.add(node);
                totalItems++;
            }

        }
        for (int i = 0; i < vNodes.size(); i++) {
            CFNode cfNode = vNodes.get(i);

            String docURI = cfNode.getsDocURI();
            // get next position
            // if i reach the last item
            if (counter == numOfItems) {
                nextPos = docURI;
                break;
            }

            if (i == totalItems - 1) {
                hasNext = false;
            }

            if (currentID.equals("") || docURI.equalsIgnoreCase(currentID) || bAdd) {
                bAdd = true;
                // numofitems==-1 to get all items or to get numofitems of

                if (numOfItems == -1 || (numOfItems != -1 && counter < numOfItems)) {
                    vhdsObjectAttr.add(new CFDocAttr(
                            cfNode.getDocURI(),
                            cfNode.getPrfURI(),
                            rootID,
                            false));
                    counter++;

                }

            }

        }
        // first time there is no previous
        if (currentID.equals("")) {
            hasPrev = false;
        }
        // if there is no documents ,next is disabled
        if (totalItems == 0) {
            hasNext = false;
        }

        // previous position
        prevPos = currentID;
        CFPageInfo pageInfo = new CFPageInfo(
                prevPos,
                nextPos,
                hasNext,
                hasPrev,
                null,
                vhdsObjectAttr,
                totalItems);

        return pageInfo;
    }

    /**
     * returns the docs under a the node have lNodeId
     *
     * @param lNodeId
     * @param bSendHiddenFields
     * @return Vector<CFDocAttr>
     * @throws Exception
     */
    public Vector<CFDocAttr> getNodeFiles(long lNodeId, Long rootID, Boolean bSendHiddenFields) throws Exception 
    {
        Vector<CFDocAttr> vhdsObjectAttr = new Vector<CFDocAttr>();
        String dbname = hdsTools.getHDSService().getHdsDBName();
        ESAFolders objFolders = new ESAFolders(dbname);
        Element eltReturn = new Element("FOLDER");
        eltReturn.setAttribute("ID", String.valueOf(lNodeId));
		boolean showFile = false;

        if (lNodeId == -1) {
            throw new CFException(CFException.ERR_INVALID_ARG, new Object[] { lNodeId, "Node ID" });
        }
        else 
        {
            node currentnode = objFolders.getNode(lNodeId, -1, 1);
            // adding documents
            Vector<element> childrenElement = currentnode.getChildrenElements();
            for (Iterator<element> iterator = childrenElement.iterator(); iterator.hasNext();) {
                element element = iterator.next();
                
                showFile = getCanShowFile(element,lNodeId);
                
                if(showFile){
	                ESDocAPI docs[] = ESDocAPI.fromRecord(element.getDBName(), element.getTBName(), String.valueOf(element.getRcdId()), ESDocAPI.RIGHT_VIEW);
	                
	                for (int i = 0; i < docs.length; i++) {
	                    String prf = element.getPRFURI().concat(String.valueOf(element.getRcdId()));
	                    ESPRF recURI = (ESPRF) URISolver.resolve(prf);
	                    GETDOCS docURI = (GETDOCS) URISolver.resolve(docs[i].getFileName(ESDoc.FILENAMETYPE_GETDOCS));
	                    vhdsObjectAttr.add(new CFDocAttr(docURI, recURI, rootID, bSendHiddenFields));
	                }
            	}
            }
        }
        return vhdsObjectAttr;
    }

    /**
     * gets the folders under the node having lNodeId
     *
     * @param lNodeId
     * @param bSendHiddenFields
     * @return Vector<CFFolderAttr>
     * @throws Exception
     */
    public Vector<CFFolderAttr> getNodeFolders(long lNodeId, boolean bSendHiddenFields)
                                                                                       throws Exception {
        Vector<CFFolderAttr> vhdsFolderAttr = new Vector<CFFolderAttr>();
        ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
        node currentnode = objFolders.getNode(lNodeId, -1, 1);
        String rightClause = hdsTools.getNodeClauseRightDI(CurrentESSession.getUserCode(),null);
        // adding folders in the requested folder
        Vector<node> childrenNodes = currentnode.getChildrenNodes();
        for (Iterator<node> iterator = childrenNodes.iterator(); iterator.hasNext();) {
            node n = iterator.next();

            hdsNode hdsnode = new hdsNode(
                    n.getId(),
                    hdsTools.getHDSService().getHdsDBName(),
                    CurrentESSession.getUserCode(),
                    rightClause);

            vhdsFolderAttr.add(new CFFolderAttr(n, hdsnode, bSendHiddenFields));
            hdsNode.closeNodeCnx(hdsnode);
        }
        return vhdsFolderAttr;
    }

    /**
     *
     * @param prfURI
     *            the profile URI
     * @param sObjectName
     *            the object name
     * @param hdsfolderId
     *            the folder id
     * @param htSourceFields
     *            <FIELDS> <FIELD> <NAME>TFOLD_NAME</NAME> <VALUE>123</VALUE>
     *            </FIELD> ... </FIELDS>
     * @param file
     *            file to be uploaded
     * @return CFDoc object of the uploaded doc
     * @throws Exception
     */

    public CFDoc uploadNewDocumentTOHDS(
                                        ESPRF prfURI,
                                        String sObjectName,
                                        long hdsfolderId,
                                        Hashtable<String, Object> htSourceFields,
                                        File file) throws Exception {

        long lBegin = System.currentTimeMillis();
        String context = null;

        prfProfileAPI prfapi = new prfProfileAPI(prfURI);

        context = "HDS,Tree";

        TableDesc tdesc = new TableDesc(
                prfapi.profile().getProfileDBName(),
                prfapi.profile().getProfileDBTable());

        Hashtable<String, Object> htmetadata = null;
        Vector<ESDocParams> vESDocParams = new Vector<ESDocParams>();
        htmetadata = getMetadataFromHT(htSourceFields, tdesc, true);

        service = (ESNETService) clsStaticData.getService(serviceList.STR_ESNET);
        String filePath = file.getPath();
        NSparam param = service.getNsParams().getNSparamForCurrentUser();
        String fileExt = FilenameUtils.getExtension(file.getPath());
        boolean isAuthorized = AuthorizedExtensions.isAuthorized(fileExt, true);
        if (!isAuthorized) {
            if (file.exists() && file.isFile()) {
                file.delete();
            }
            clsStaticData.tra.error(file.getPath());
            ESException ese = new ESException("ExtensionNotAllowed", new String[] { file.getName(),
                    fileExt });
            bamTools.logActionSecurity(BamActionsSecurity.SEC_FILEFORMAT,
                                       "uploadNewDocumentTOHDS",
                                       file.getName(),
                                       ese.getMessage());
            throw ese;
        }

        if (fileExt.equalsIgnoreCase("msg") && param.MailParam.msgToEml) {
            if (AsposeLicense == null) {
                AsposeLicense = AsposeLicence.loadEmailLicense();
            }
            MailMessageLoadOptions options = new MailMessageLoadOptions();
            options.setMessageFormat(MessageFormat.getMsg());
            MailMessage message = MailMessage.load(file.getPath(), options);
            int idx = file.getPath().lastIndexOf(".msg");
            if (idx > 0) {
                filePath = file.getPath().substring(0, idx);
                filePath += ".eml";
            }
            File emlFile = new File(filePath);
            FileOutputStream fout = new FileOutputStream(emlFile);
            message.save(fout, MailMessageSaveType.getEmlFormat());
            fout.flush();
            fout.close();
            file.delete();
            sObjectName = emlFile.getName();
        }
        ESDocParams docParams = new ESDocParams(filePath);
        docParams.setUser(CurrentESSession.getUserCode());
        docParams.setShuntGroup("CF");
        docParams.setShuntURI(ESDB.toURI(tdesc.getDBName(), tdesc.getDBTable(), ""));
        docParams.setProfile(prfapi);
        docParams.setDocName(sObjectName);
        vESDocParams.add(docParams);

        ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
        ModifyFcts modify = new ModifyFcts(arrerr);
        Vector<Hashtable<String, Object>> vRecord = new Vector<Hashtable<String, Object>>();
        vRecord.add(htmetadata);

        String recordkey = null;
        try {

            recordkey = modify.modifyOneTable(prfapi,
                                              context,
                                              prfapi.profile().getProfileDBName(),
                                              prfapi.profile().getProfileDBTable(),
                                              true,
                                              null,
                                              vRecord)[1];
            modify.commitDBUtilPool();
            long lEnd = System.currentTimeMillis();
            modify.doJobOnCommit(lEnd - lBegin);
        }
        catch (Exception e) {
            modify.rollBackDBUtilPool();
            throw e;
        }
        finally {
            try {
                modify.close();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (recordkey == null || recordkey.equalsIgnoreCase("")) {
            throw new Exception("record was not inserted");
        }

        ESDocRecordAPI esdocrec = new ESDocRecordAPI(
                prfapi.profile().getProfileDBName(),
                prfapi.profile().getProfileDBTable(),
                recordkey);

        String hdsdbname = hdsTools.getHDSService().getHdsDBName();
        ESAFolders objFolders = new ESAFolders(hdsdbname);
        String sObjectURI = ESDB.toURI(esdocrec);
        objFolders.addObject(sObjectName, hdsfolderId, sObjectURI);
        ESDocAPI[] docAPI = esdocrec.attachDocsAPI(vESDocParams);

        GETDOCS docURI = (GETDOCS) URISolver.resolve(docAPI[0].getFileName(ESDoc.FILENAMETYPE_GETDOCS));
        
        //update hdsdatalst default di department
        SqlTool.execute(hdsdbname, "update HDSDATALST set CREATED_BY_DEPT = " + CurrentESSession.getAttribute("dmsUserDIDepartmentId")
        			+" where NODE_ID = "+ hdsfolderId +" and OBJ_DKEY = " + recordkey);
        
        return new CFDoc(docURI, prfURI, recordkey, false);

    }

    /**
     * change document's record
     * 
     * @param prfURI
     *            the profile URI
     * @param sObjectName
     *            the object name
     * @param hdsfolderId
     *            the folder id
     * @param htSourceFields
     *            <FIELDS> <FIELD> <NAME>TFOLD_NAME</NAME> <VALUE>123</VALUE>
     *            </FIELD> ... </FIELDS>
     * @param docUri
     *            document's getdocs
     * @return CFDoc object of the uploaded doc
     * @throws Exception
     */

    public CFDoc changeDocumentRecord(
                                      ESPRF prfURI,
                                      String sObjectName,
                                      long hdsfolderId,
                                      Hashtable<String, Object> htSourceFields,
                                      GETDOCS docUri,
                                      Boolean bWithTicks) throws Exception {

        long lBegin = System.currentTimeMillis();
        String context = null;

        prfProfileAPI prfapi = new prfProfileAPI(prfURI);

        context = "HDS,Tree";
        if (bWithTicks) {
            context = "HDS,esnetTree";
        }

        TableDesc tdesc = new TableDesc(
                prfapi.profile().getProfileDBName(),
                prfapi.profile().getProfileDBTable());

        Hashtable<String, Object> htmetadata = null;
        htmetadata = getMetadataFromHT(htSourceFields, tdesc, bWithTicks);
        ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
        ModifyFcts modify = new ModifyFcts(arrerr);
        Vector<Hashtable<String, Object>> vRecord = new Vector<Hashtable<String, Object>>();
        vRecord.add(htmetadata);

        String recordkey = null;
        try {

            recordkey = modify.modifyOneTable(prfapi,
                                              context,
                                              prfapi.profile().getProfileDBName(),
                                              prfapi.profile().getProfileDBTable(),
                                              true,
                                              null,
                                              vRecord)[1];
            modify.commitDBUtilPool();
            long lEnd = System.currentTimeMillis();
            modify.doJobOnCommit(lEnd - lBegin);
        }
        catch (Exception e) {
            modify.rollBackDBUtilPool();
            throw e;
        }
        finally {
            try {
                modify.close();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (recordkey == null || recordkey.equalsIgnoreCase("")) {
            throw new Exception("record was not inserted");
        }

        ESDocRecord esdocrec = new ESDocRecord(
                prfapi.profile().getProfileDBName(),
                prfapi.profile().getProfileDBTable(),
                recordkey);

        String hdsdbname = hdsTools.getHDSService().getHdsDBName();
        ESAFolders objFolders = new ESAFolders(hdsdbname);
        String sObjectURI = ESDB.toURI(esdocrec);
        objFolders.addObject(sObjectName, hdsfolderId, sObjectURI);
        ESDoc oldDoc = new ESDoc(docUri.toString());
        oldDoc.changeRecord(esdocrec);

        return new CFDoc(docUri, prfURI, recordkey, false);

    }

    /**
     *
     * @param htSourcefields
     * @param tdesc
     * @return Hashtable<String, Object>
     * @throws Exception
     */
    public Hashtable<String, Object> getMetadataFromHT(
                                                       Hashtable<String, Object> htSourcefields,
                                                       TableDesc tdesc,
                                                       Boolean bWithTicks) throws Exception {
        Hashtable<String, Object> htDestFields = new Hashtable<String, Object>();

        Enumeration<String> en = htSourcefields.keys();
        while (en.hasMoreElements()) {

            String name = en.nextElement();
            Object value = htSourcefields.get(name);

            String Control = tdesc.getFieldProp(name, "control");
            if (Control != null && Control.toLowerCase().startsWith("date") && !value.equals("")) {
                Date d = null;
                if (bWithTicks) {
                    Long ticks = Long.parseLong((String) value);
                    d = getDateFromTicks(ticks);
                    clsStaticData.dfCF.format(d);
                }
                else {
                    d = tdesc.getInternalDateFormat(name).parse(value.toString());
                }
                String type = tdesc.getFieldProp(name, "type");
                if (type.equalsIgnoreCase("String")) {
                    value = tdesc.getInternalDateFormat(name).format(d);
                }
                else {
                    value = d;
                }
            }
            if (!name.equalsIgnoreCase("DateFormat")) {
                htDestFields.put(tdesc.getTableName() + "." + name, value);
            }
        }
        return htDestFields;
    }

    /**
     * convert ticks into Date
     *
     * @param ticks
     * @return Date
     */
    public Date getDateFromTicks(long ticks) {

        long TICKS_AT_EPOCH = 621355968000000000L;
        long TICKS_PER_MILLISECOND = 10000;
        Date date = new Date((ticks - TICKS_AT_EPOCH) / TICKS_PER_MILLISECOND);
        return date;

    }

    /**
     * convert Date into ticks
     *
     * @param d
     *            date
     *
     * @return long ticks
     */
    public long getTicksFromDate(Date d) {
        long TICKS_AT_EPOCH = 621355968000000000L;
        long TICKS_PER_MILLISECOND = 10000;
        long time = d.getTime();
        return time * TICKS_PER_MILLISECOND + TICKS_AT_EPOCH;
    }

    /**
     * gets the CFPageInfo containing folders under the node having lNodeId
     *
     * @param lNodeId
     * @param numOfItems
     *            (-1 to get all items)
     * @return CFPageInfo
     * @throws Exception
     */
    public CFPageInfo getNodeFolders(long lNodeId, long numOfItems) throws Exception {

        ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
        node currentnode = objFolders.getNode(lNodeId, -1, 1);

        Vector<String> vCurrentID = CFDispatcher.htParams.get(cfParams.currentID.toLowerCase());
        Vector<String> vNextOrPrev = CFDispatcher.htParams.get(cfParams.actionType.toLowerCase());
        // adding folders in the requested folder
        Vector<node> childrenNodes = currentnode.getChildrenNodes();
        String currentID = vCurrentID.firstElement();
        String nextOrPrev = vNextOrPrev.firstElement();
        CFPageInfo pageInfo = null;

        if (nextOrPrev.equalsIgnoreCase(cfParams.previous)) {
            pageInfo = getPrevFolders(currentID, childrenNodes, numOfItems);

        }
        // case previous
        else {
            pageInfo = getNextFolders(currentID, childrenNodes, numOfItems);
        }
        return pageInfo;
    }

    private CFPageInfo getNextFolders(String currentID, Vector<node> childrenNodes, long numOfItems)
                                                                                                    throws Exception {
        boolean bAdd = numOfItems == -1;
        int counter = 0;
        String prevPos = null;
        String nextPos = null;
        boolean hasNext = true;
        boolean hasPrev = true;
        int totalItems = 0;
        Vector<CFFolderAttr> vhdsFolderAttr = new Vector<CFFolderAttr>();
        String rightClause = hdsTools.getNodeClauseRight(CurrentESSession.getUserCode());

        totalItems = childrenNodes.size();
        for (int i = 0; i < childrenNodes.size(); i++) {

            node n = childrenNodes.get(i);
            String fldURI = HDS.toURI(hdsTools.getHDSService().getHdsDBName(), n);
            hdsNode hdsnode = new hdsNode(
                    n.getId(),
                    hdsTools.getHDSService().getHdsDBName(),
                    CurrentESSession.getUserCode(),
                    rightClause);

            if (i == totalItems - 1) {

                hasNext = false;
            }

            // get next position
            // if i reach the last item
            if (counter == numOfItems) {
                nextPos = fldURI;

                break;
            }
            // currentid=0 if its the first time getting the items
            if (currentID.equals("") || fldURI.equalsIgnoreCase(currentID) || bAdd) {
                bAdd = true;
                // numofitems==-1 to get all items or to get numofitems of
                // CFFolderAttr
                if (numOfItems == -1 || (numOfItems != -1 && counter < numOfItems)) {
                    vhdsFolderAttr.add(new CFFolderAttr(n, hdsnode, false));
                    counter++;

                }

            }

            hdsNode.closeNodeCnx(hdsnode);

        }

        // first time there is no previous
        if (currentID.equals("")) {
            hasPrev = false;
        }
        // if there is no folders ,next is disabled
        if (totalItems == 0) {
            hasNext = false;
        }

        // previous position
        prevPos = currentID;
        CFPageInfo pageInfo = new CFPageInfo(
                prevPos,
                nextPos,
                hasNext,
                hasPrev,
                vhdsFolderAttr,
                null,
                totalItems);
        return pageInfo;

    }

    private CFPageInfo getPrevFolders(String currentID, Vector<node> childrenNodes, long numOfItems)
                                                                                                    throws Exception {
        int counter = 0;
        String prevPos = null;
        String nextPos = null;
        boolean hasNext = true;
        boolean hasPrev = true;
        int totalItems = 0;
        Vector<CFFolderAttr> vhdsFolderAttr = new Vector<CFFolderAttr>();
        String rightClause = hdsTools.getNodeClauseRight(CurrentESSession.getUserCode());

        totalItems = childrenNodes.size();
        for (int i = childrenNodes.size(); i >= 0; i--) {
            node n = childrenNodes.get(i);
            String fldURI = HDS.toURI(hdsTools.getHDSService().getHdsDBName(), n);
            hdsNode hdsnode = new hdsNode(
                    n.getId(),
                    hdsTools.getHDSService().getHdsDBName(),
                    CurrentESSession.getUserCode(),
                    rightClause);
            // start from this object

            if (counter > 0 && counter <= numOfItems) {
                counter++;
                vhdsFolderAttr.add(new CFFolderAttr(n, hdsnode, false));

            }
            if (fldURI.equalsIgnoreCase(currentID)) {
                counter = 1;

            }

            // get prev position
            // if i reach the last item
            if (counter > numOfItems) {
                String prevfldURI = HDS.toURI(hdsTools.getHDSService().getHdsDBName(), n);

                prevPos = prevfldURI;

                if (i == 0) {

                    hasPrev = false;
                }
                break;
            }

            hdsNode.closeNodeCnx(hdsnode);

        }

        // reverse order of folders
        Collections.reverse(vhdsFolderAttr);
        // next position is always the currentID
        nextPos = currentID;
        CFPageInfo pageInfo = new CFPageInfo(
                prevPos,
                nextPos,
                hasNext,
                hasPrev,
                vhdsFolderAttr,
                null,
                totalItems);
        return pageInfo;

    }

    /**
     * returns docs under folderID ,if recursive=true also return the docs under
     * sub-folders having a matching pattern
     *
     * @param folderID
     * @param pattern
     *            pattern to match the doc's name
     * @param recursive
     *            boolean
     * @param rootID
     * @param bSendHiddenFields
     * @return Vector<CFDocAttr>
     * @throws Exception
     */
    public Vector<CFDocAttr> getDocuments(
                                          Long folderID,
                                          String pattern,
                                          Boolean recursive,
                                          Long rootID,
                                          Boolean bSendHiddenFields) throws Exception {

        Vector<CFDocAttr> vRet = new Vector<CFDocAttr>();
        Vector<CFDocAttr> vhdsObjectAttr = getNodeFiles(folderID, rootID, bSendHiddenFields);
        Vector<CFFolderAttr> vhdsFolderAttr = getNodeFolders(folderID, bSendHiddenFields);
        for (CFDocAttr obj : vhdsObjectAttr) {
            String objName = obj.getName().toLowerCase();
            if (pattern == null || pattern.equals("*") || objName.indexOf(pattern.toLowerCase()) > -1) {
                if (!vRet.contains(obj)) {
                    vRet.add(obj);

                }
            }

        }
        if (recursive) {
            for (CFFolderAttr cfFolderAttr : vhdsFolderAttr) {
                vRet.addAll(getDocuments(cfFolderAttr.getID(),
                                         pattern,
                                         recursive,
                                         rootID,
                                         bSendHiddenFields));
            }

        }
        return vRet;
    }

    /**
     * returns folders under folderID ,if recursive=true also return the docs
     * under sub-folders
     *
     *
     * @param folderID
     * @param recursive
     * @param bSendHiddenFields
     * @return Vector<CFFolderAttr>
     * @throws Exception
     */
    public Vector<CFFolderAttr> getFolders(
                                           Long folderID,
                                           Boolean recursive,
                                           Boolean bSendHiddenFields) throws Exception {
        return getFolders(folderID, null, recursive, bSendHiddenFields);
    }

    /**
     * returns folders under folderID ,if recursive=true also return the folders
     * under sub-folders having a matching pattern
     *
     * @param id
     * @param pattern
     * @param recursive
     * @param bSendHiddenFields
     * @return CFFolderAttr
     * @throws Exception
     */
    public Vector<CFFolderAttr> getFolders(
                                           Long id,
                                           String pattern,
                                           Boolean recursive,
                                           Boolean bSendHiddenFields) throws Exception {

        Vector<CFFolderAttr> vRet = new Vector<CFFolderAttr>();
        Vector<CFFolderAttr> vhdsFolderAttr = getNodeFolders(id, bSendHiddenFields);
        for (CFFolderAttr fld : vhdsFolderAttr) {
            if (pattern == null || pattern.equals("*") || fld.getName().indexOf(pattern) > -1) {
                if (!vRet.contains(fld)) {
                    vRet.add(fld);

                }

            }
            if (recursive) {
                vRet.addAll(getFolders(fld.getID(), pattern, recursive, bSendHiddenFields));
            }
        }

        return vRet;

    }

    /**
     * used to getItems with paging returns the documents under the folders sent
     * in vHdsFolder
     *
     * @param vHdsFolder
     *            contains CFFolderAttr objects
     * @param rootID
     * @returnVector<CFDocAttr>
     * @throws Exception
     */

    public Vector<CFDocAttr> getFoldersDocuments(Vector<CFFolderAttr> vHdsFolder, Long rootID)
                                                                                              throws Exception {
        return getFoldersDocuments(vHdsFolder, null, rootID);
    }

    /**
     * used to getItems with paging returns the documents under the folders sent
     * in vHdsFolder with a macthing pattern
     *
     * @param vHdsFolder
     *            contains CFFolderAttr objects
     * @param pattern
     * @param rootID
     * @return Vector<CFDocAttr>
     * @throws Exception
     */
    public Vector<CFDocAttr> getFoldersDocuments(
                                                 Vector<CFFolderAttr> vHdsFolder,
                                                 String pattern,
                                                 Long rootID) throws Exception {
        Vector<CFDocAttr> vHdsObjects = new Vector<CFDocAttr>();

        if (vHdsFolder.size() > 0) {
            for (CFFolderAttr fld : vHdsFolder) {

                CFPageInfo pageInfo = getNodeFiles(fld.getID(), -1, rootID);
                Vector<CFDocAttr> vhdsObjectatt = pageInfo.getvFiles();
                for (CFDocAttr hdsObject : vhdsObjectatt)
                    if (pattern == null || pattern.equals("*") || hdsObject.getName().indexOf(pattern) > -1) {

                        vHdsObjects.add(hdsObject);
                    }
            }
        }

        return vHdsObjects;

    }

    /**
     * used to get all items without paging returns the documents under the
     * folders sent in vHdsFolder with a macthing pattern
     *
     * @param vHdsFolder
     *            contains CFFolderAttr objects
     * @param pattern
     * @param rootID
     * @param bSendHiddenFields
     * @return Vector<CFDocAttr>
     * @throws Exception
     */
    public Vector<CFDocAttr> getFoldersDocs(
                                            Vector<CFFolderAttr> vHdsFolder,
                                            String pattern,
                                            Long rootID,
                                            Boolean bSendHiddenFields) throws Exception {
        Vector<CFDocAttr> vHdsObjects = new Vector<CFDocAttr>();

        if (vHdsFolder.size() > 0) {
            for (CFFolderAttr fld : vHdsFolder) {

                Vector<CFDocAttr> vhdsObjectatt = getNodeFiles(fld.getID(),
                                                               rootID,
                                                               bSendHiddenFields);
                for (CFDocAttr hdsObject : vhdsObjectatt)
                    if (pattern == null || pattern.equals("*") || hdsObject.getName().indexOf(pattern) > -1) {

                        vHdsObjects.add(hdsObject);
                    }
            }
        }

        return vHdsObjects;

    }

    /**
     * returns the ContentType Element
     *
     * @param prf
     *
     * @return <XMP> <ContentType>
     *         <Id>9</Id>
     *         <Name>ESMAIL</Name>
     *         <Description>ESMAIL</Description>
     *         <Hidden>false</Hidden>
     *         <Group>HDSProfiles</Group>
     *         <ParentId>-1</ParentId>
     *         <ReadOnly>false</ReadOnly>
     *         <Type>File</Type>
     *         <FieldIDs>dPortal.MAILTABLE.TMAIL_SUBJECT:false|dPortal.MAILTABLE.TMAIL_BODY:false|
     *         dPortal.MAILTABLE.TMAIL_TO:false|dPortal.MAILTABLE.TMAIL_FOLDER:false|
     *         dPortal.MAILTABLE
     *         .TMAIL_RECEIVEDDATE:false|dPortal.MAILTABLE.TMAIL_DKEY:false|dPortal
     *         .MAILTABLE.TMAIL_FROM
     *         :false|dPortal.MAILTABLE.TMAIL_SENTDATE:false|dPortal.MAILTABLE.TMAIL_CC:false|
     *         dPortal.MAILTABLE.TMAIL_BCC:false
     *         </FieldIDs>
     *         </ContentType> </XMP>
     * @throws Exception
     */
    public Element getProfiles(prfProfileServiceAPI prf) throws Exception {

        prfProfileAPI prfapi = new prfProfileAPI(
                hdsTools.getHDSService().getHdsDBName(),
                prf.getProfile().profile().getProfileCode());
        Element eltContentType = new Element(XmlElements.xmlTags.contentType);
        addElement(eltContentType, XmlElements.xmlTags.ID, prfapi.profile().getProfileId());
        addElement(eltContentType,
                   XmlElements.xmlTags.Name,
                   clsStaticData.transKeyWord(prfapi.profile().getProfileLabel(),
                                              CurrentESSession.getPreferedUserLanguage()));
        addElement(eltContentType,
                   XmlElements.xmlTags.description,
                   prfapi.profile().getProfileLabel());

        addElement(eltContentType, XmlElements.xmlFieldTags.fieldHidden, "false");
        addElement(eltContentType, XmlElements.xmlTags.group, "HDSProfiles");
        addElement(eltContentType, XmlElements.xmlTags.parentId, -1);
        addElement(eltContentType, XmlElements.xmlFieldTags.fieldReadOnly, "false");

        String prfType = "File";
        if (!prf.profileService().getPrfServType().equalsIgnoreCase("hdsdata")) {
            prfType = "Folder";
        }
        addElement(eltContentType, XmlElements.xmlFieldTags.type, prfType);
        String prftable = prfapi.profile().getProfileDBTable();

        String fieldID = "", fieldIDs = "";
        if (!prftable.equals("")) {

            TableDesc tb = new TableDesc(hdsTools.getHDSService().getHdsDBName(), prftable);
            Hashtable<String, Hashtable<String, String>> fields = tb.getFields();
            Set<String> set = fields.keySet();
            Iterator<String> it = set.iterator();
            for (int i = 0; i < set.size(); i++) {
                String key = it.next();
                Hashtable<String, String> secondht = fields.get(key);
                fieldID = tb.getDBName().concat(".").concat(tb.getTableName()).concat(".").concat(secondht.get("name").toString());
                String mandatory = String.valueOf(secondht.get("mandatory").equalsIgnoreCase("checked"));
                fieldIDs = fieldIDs.concat(fieldID.concat(":").concat(mandatory));
                if (i < set.size() - 1) {
                    fieldIDs = fieldIDs.concat("|");
                }

            }
        }

        addElement(eltContentType, XmlElements.xmlFieldTags.fieldIDs, fieldIDs);

        return eltContentType;
    }

    /**
     * gets fields of profile
     * 
     * @param prf
     * @return HashMap<String, Element>
     * @throws Exception
     */
    public HashMap<String, Element> getFieldsOfPrf(prfProfileServiceAPI prf) throws Exception {
        prfProfileAPI prfapi = new prfProfileAPI(
                hdsTools.getHDSService().getHdsDBName(),
                prf.getProfile().profile().getProfileCode());
        String prftable = prfapi.profile().getProfileDBTable();

        String fieldID = "", fieldIDs = "";
        HashMap<String, Element> hmField = new HashMap<String, Element>();
        if (!prftable.equals("")) {

            TableDesc tb = new TableDesc(hdsTools.getHDSService().getHdsDBName(), prftable);
            Hashtable<String, Hashtable<String, String>> fields = tb.getFields();
            Set<String> set = fields.keySet();
            Iterator<String> it = set.iterator();
            // Enumeration<?> enumObj = fields.elements();
            for (int i = 0; i < set.size(); i++) {
                String key = it.next();
                Element eltField = new Element(XmlElements.xmlFieldTags.field);
                Hashtable<String, String> secondht = fields.get(key);

                String Control = tb.getFieldProp(secondht.get("name").toString(), "control");
                String type = secondht.get("type");
                // if the field has a date control i should set its type to
                // "DateTimeType" so the Client
                // side can parse it

                if (Control != null && Control.toLowerCase().startsWith("date")) {

                    type = "DateTimeType";
                }
                fieldID = tb.getDBName().concat(".").concat(tb.getTableName()).concat(".").concat(secondht.get("name").toString());
                addElement(eltField, XmlElements.xmlTags.ID, fieldID);
                addElement(eltField, XmlElements.xmlTags.Name, secondht.get("name").toString());
                addElement(eltField,
                           XmlElements.xmlTags.Label,
                           clsStaticData.transKeyWord(secondht.get("desc").toString(),
                                                      CurrentESSession.getPreferedUserLanguage()));
                addElement(eltField,
                           XmlElements.xmlFieldTags.fieldRequired,
                           secondht.get("mandatory").equalsIgnoreCase("checked"));
                addElement(eltField,
                           XmlElements.xmlFieldTags.fieldReadOnly,
                           !secondht.get("insert").equalsIgnoreCase("checked"));
                addElement(eltField, XmlElements.xmlFieldTags.fieldType, type);
                addElement(eltField,
                           XmlElements.xmlFieldTags.fieldHidden,
                           !secondht.get("show").equalsIgnoreCase("checked"));
                addElement(eltField, XmlElements.xmlFieldTags.showInDisplayForm, true);
                addElement(eltField, XmlElements.xmlFieldTags.showInEditForm, true);
                addElement(eltField, XmlElements.xmlFieldTags.maxLength, secondht.get("sqlSize"));
                addElement(eltField,
                           XmlElements.xmlFieldTags.fieldDisplayName,
                           clsStaticData.transKeyWord(secondht.get("desc").toString(),
                                                      CurrentESSession.getPreferedUserLanguage()));
                addElement(eltField, XmlElements.xmlFieldTags.fieldGroup, "");
                addElement(eltField, XmlElements.xmlFieldTags.minimumValue, 0);
                addElement(eltField, XmlElements.xmlFieldTags.maximumValue, 0);
                addElement(eltField, XmlElements.xmlFieldTags.numberOfDecimalPlaces, 0);
                addElement(eltField, XmlElements.xmlFieldTags.showAsPercentage, false);
                addElement(eltField, XmlElements.xmlFieldTags.allowMultipleValues, false);
                addElement(eltField, XmlElements.xmlFieldTags.allowGroups, false);
                String mandatory = String.valueOf(secondht.get("mandatory").equalsIgnoreCase("checked"));
                fieldIDs = fieldIDs.concat(fieldID.concat(":").concat(mandatory));
                if (i < set.size() - 1) {
                    fieldIDs = fieldIDs.concat("|");
                }
                hmField.put(fieldID, eltField);

            }
        }

        return hmField;
    }

    /**
     * gets the changes under the rooturi and after the date sDate
     *
     * @param hdsdb
     * @param rootUri
     *            (HDS uri)
     * @param sDate
     * @param isFolder
     *            (boolean)
     * @return Vector<HDSJournal>
     * @throws Exception
     */
    public Vector<HDSJournal> getJournalsByToken(
                                                 DBUtil hdsdb,
                                                 String rootUri,
                                                 String sDate,
                                                 Boolean isFolder) throws Exception {
        Vector<HDSJournal> vJournals = new Vector<HDSJournal>();

        // prepare the query
        Vector<DBUtil.Field> vFields = new Vector<DBUtil.Field>();
        Vector<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
        Vector<DBUtil.Field> vFieldsOrderBY = new Vector<DBUtil.Field>();

        ResultSet rs = null;

        try {

            vFields.add(new DBUtil.Field(hdsTools.T_HDSJOURNAL.ITEM_URI));
            vFields.add(new DBUtil.Field(hdsTools.T_HDSJOURNAL.ITEM_RECORD));
            vFields.add(new DBUtil.Field(hdsTools.T_HDSJOURNAL.UPDATE_TIME));
            vFields.add(new DBUtil.Field(hdsTools.T_HDSJOURNAL.PARENT_URI));
            vFields.add(new DBUtil.Field(hdsTools.T_HDSJOURNAL.ACTION));
            vFields.add(new DBUtil.Field(hdsTools.T_HDSJOURNAL.ITEM_TYPE));
            vFields.add(new DBUtil.Field(hdsTools.T_HDSJOURNAL.ROOT_FOLDER_URI));

            vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSJOURNAL.ROOT_FOLDER_URI, rootUri));
            // case of folder only offline not whole list
            if (isFolder) {
                vFieldsWhere.clear();
                vFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSJOURNAL.PARENT_URI, rootUri));
            }
            if (sDate != null && sDate.length() > 0) {

                vFieldsWhere.add(new DBUtil.Field(
                        hdsTools.T_HDSJOURNAL.UPDATE_TIME,
                        DBUtil.CMPOP_GREATEREQUAL,
                        sDate));
                vFieldsOrderBY.add(new DBUtil.Field(hdsTools.T_HDSJOURNAL.DKEY));
            }
            rs = hdsdb.execQueryPrepareStatement(hdsTools.T_HDSJOURNAL.TableName,
                                                 vFields,
                                                 vFieldsWhere,
                                                 vFieldsOrderBY,
                                                 true);
            // prepare the journal
            while (rs != null && rs.next()) {

                String item_uri = rs.getString(hdsTools.T_HDSJOURNAL.ITEM_URI);
                String item_id = rs.getString(hdsTools.T_HDSJOURNAL.ITEM_RECORD);
                String update_time = rs.getString(hdsTools.T_HDSJOURNAL.UPDATE_TIME);
                String parent_uri = rs.getString(hdsTools.T_HDSJOURNAL.PARENT_URI);
                String action = rs.getString(hdsTools.T_HDSJOURNAL.ACTION);
                String item_type = rs.getString(hdsTools.T_HDSJOURNAL.ITEM_TYPE);
                String root_folder_uri = rs.getString(hdsTools.T_HDSJOURNAL.ROOT_FOLDER_URI);

                HDSJournal hdsJournal = new HDSJournal(
                        item_uri,
                        item_id,
                        update_time,
                        parent_uri,
                        action,
                        item_type,
                        root_folder_uri);
                if (action.equalsIgnoreCase("DELETE")) {

                    boolean bADD = false;

                    for (int i = 0; i < vJournals.size(); i++) {

                        HDSJournal hdsJourn = vJournals.get(i);
                        if (hdsJourn.getsItemURI().equalsIgnoreCase(item_uri)) {
                            String hdsaction = hdsJourn.getAction();
                            // object if updated and deleted remove updated
                            if (hdsaction.equalsIgnoreCase("UPDATE") && parent_uri.equalsIgnoreCase(hdsJourn.getParenturi())) {
                                vJournals.remove(i);

                            }
                            // object if added and deleted remove added
                            else if (hdsaction.equalsIgnoreCase("ADD") && parent_uri.equalsIgnoreCase(hdsJourn.getParenturi())) {
                                vJournals.remove(i);
                                bADD = true;
                            }

                            i--;
                        }
                    }
                    // object if added and updated only add updated
                    if (!bADD) {
                        vJournals.add(hdsJournal);
                    }
                }
                else {
                    vJournals.add(hdsJournal);
                }
            }

        }
        finally {

            DBUtil.closeRS(rs);
        }

        return vJournals;
    }

    /**
     * gets the specified doc (itemURI) having the record (recordURI) and the
     * parentFolder(parentID)
     *
     * @param itemURI
     *            GETDOCS
     * @param recordURI
     *            ESDB
     * @param eltChange
     * @param rootID
     *            <Change>
     *            <Fields>
     *            <Field>
     *            <Name>TMAIL_RECEIVEDDATE</Name>
     *            <Id>dPortal.MAILTABLE.TMAIL_RECEIVEDDATE</Id>
     *            <Required>false</Required>
     *            <Hidden>false</Hidden>
     *            <Type>String</Type>
     *            <ReadOnly>true</ReadOnly>
     *            <Label>Date de réception</Label>
     *            <DisplayName>Date de réception</DisplayName>
     *            <Group />
     *            <ShowInDisplayForm>true</ShowInDisplayForm>
     *            <ShowInEditForm>true</ShowInEditForm>
     *            </Field>
     *            <Field>
     *            <Name>TMAIL_SUBJECT</Name>
     *            <Id>dPortal.MAILTABLE.TMAIL_SUBJECT</Id>
     *            <Required>false</Required>
     *            <Hidden>false</Hidden>
     *            <Type>String</Type>
     *            <ReadOnly>true</ReadOnly>
     *            <Label>Subject</Label>
     *            <DisplayName>Subject</DisplayName>
     *            <Group />
     *            <ShowInDisplayForm>true</ShowInDisplayForm>
     *            <ShowInEditForm>true</ShowInEditForm>
     *            </Field>
     *            <Field>
     *            <Name>TMAIL_TO</Name>
     *            <Id>dPortal.MAILTABLE.TMAIL_TO</Id>
     *            <Required>false</Required>
     *            <Hidden>false</Hidden>
     *            <Type>String</Type>
     *            <ReadOnly>true</ReadOnly>
     *            <Label>Recipient</Label>
     *            <DisplayName>Recipient</DisplayName>
     *            <Group />
     *            <ShowInDisplayForm>true</ShowInDisplayForm>
     *            <ShowInEditForm>true</ShowInEditForm>
     *            </Field>
     *            <Field>
     *            <Name>TMAIL_SENTDATE</Name>
     *            <Id>dPortal.MAILTABLE.TMAIL_SENTDATE</Id>
     *            <Required>false</Required>
     *            <Hidden>false</Hidden>
     *            <Type>String</Type>
     *            <ReadOnly>true</ReadOnly>
     *            <Label>Date d'envoi</Label>
     *            <DisplayName>Date d'envoi</DisplayName>
     *            <Group />
     *            <ShowInDisplayForm>true</ShowInDisplayForm>
     *            <ShowInEditForm>true</ShowInEditForm>
     *            </Field>
     *            <Field>
     *            <Name>TMAIL_BCC</Name>
     *            <Id>dPortal.MAILTABLE.TMAIL_BCC</Id>
     *            <Required />
     *            <Hidden>true</Hidden>
     *            <Type>String</Type>
     *            <ReadOnly />
     *            <Label>Destinataire (Copie cachée)</Label>
     *            <DisplayName>Destinataire (Copie cachée)</DisplayName>
     *            <Group />
     *            <ShowInDisplayForm>true</ShowInDisplayForm>
     *            <ShowInEditForm>true</ShowInEditForm>
     *            </Field>
     *            <Field>
     *            <Name>TMAIL_BODY</Name>
     *            <Id>dPortal.MAILTABLE.TMAIL_BODY</Id>
     *            <Required>false</Required>
     *            <Hidden>false</Hidden>
     *            <Type>String</Type>
     *            <ReadOnly>true</ReadOnly>
     *            <Label>Contenu</Label>
     *            <DisplayName>Contenu</DisplayName>
     *            <Group />
     *            <ShowInDisplayForm>true</ShowInDisplayForm>
     *            <ShowInEditForm>true</ShowInEditForm>
     *            </Field>
     *            <Field>
     *            <Name>TMAIL_DKEY</Name>
     *            <Id>dPortal.MAILTABLE.TMAIL_DKEY</Id>
     *            <Required />
     *            <Hidden>true</Hidden>
     *            <Type>Numeric</Type>
     *            <ReadOnly />
     *            <Label>Identifiant</Label>
     *            <DisplayName>Identifiant</DisplayName>
     *            <Group />
     *            <ShowInDisplayForm>true</ShowInDisplayForm>
     *            <ShowInEditForm>true</ShowInEditForm>
     *            </Field>
     *            <Field>
     *            <Name>TMAIL_CC</Name>
     *            <Id>dPortal.MAILTABLE.TMAIL_CC</Id>
     *            <Required>false</Required>
     *            <Hidden>false</Hidden>
     *            <Type>String</Type>
     *            <ReadOnly>true</ReadOnly>
     *            <Label>Destinataire (Copie)</Label>
     *            <DisplayName>Destinataire (Copie)</DisplayName>
     *            <Group />
     *            <ShowInDisplayForm>true</ShowInDisplayForm>
     *            <ShowInEditForm>true</ShowInEditForm>
     *            </Field>
     *            <Field>
     *            <Name>TMAIL_FROM</Name>
     *            <Id>dPortal.MAILTABLE.TMAIL_FROM</Id>
     *            <Required>false</Required>
     *            <Hidden>false</Hidden>
     *            <Type>String</Type>
     *            <ReadOnly>true</ReadOnly>
     *            <Label>Provenance</Label>
     *            <DisplayName>Provenance</DisplayName>
     *            <Group />
     *            <ShowInDisplayForm>true</ShowInDisplayForm>
     *            <ShowInEditForm>true</ShowInEditForm>
     *            </Field>
     *            <Field>
     *            <Name>TMAIL_FOLDER</Name>
     *            <Id>dPortal.MAILTABLE.TMAIL_FOLDER</Id>
     *            <Required>false</Required>
     *            <Hidden>false</Hidden>
     *            <Type>String</Type>
     *            <ReadOnly>true</ReadOnly>
     *            <Label>Dossier Origine</Label>
     *            <DisplayName>Dossier Origine</DisplayName>
     *            <Group />
     *            <ShowInDisplayForm>true</ShowInDisplayForm>
     *            <ShowInEditForm>true</ShowInEditForm>
     *            </Field>
     *            </Fields>
     *            <Files>
     *            <File>
     *            <Name>firstdoc.docx</Name>
     *            <Label>firstdoc-322</Label>
     *            <Url>Online/firstdoc.docx</Url>
     *            <ParentID>226</ParentID>
     *            <LastModified>20131120075613</LastModified>
     *            <CanEdit>true</CanEdit>
     *            <CanDelete>true</CanDelete>
     *            <ContentTypeId>9</ContentTypeId>
     *            <ContentTypeName>ESMAIL</ContentTypeName>
     *            <FieldValues>dPortal.MAILTABLE.TMAIL_BCC:|dPortal.MAILTABLE.TMAIL_DKEY:143|dPortal
     *            .MAILTABLE.TMAIL_SENTDATE:|dPortal.MAILTABLE.TMAIL_BODY:|dPortal.MAILTABLE.
     *            TMAIL_TO
     *            :|dPortal.MAILTABLE.TMAIL_RECEIVEDDATE:|dPortal.MAILTABLE.TMAIL_SUBJECT:|dPortal
     *            .MAILTABLE
     *            .TMAIL_CC:|dPortal.MAILTABLE.TMAIL_FROM:|dPortal.MAILTABLE.TMAIL_FOLDER:<
     *            /FieldValues>
     *            <Mid>esprf:///dPortal/ESMAIL/143</Mid>
     *            <Id>getdocs:///DocMapCSDOCS.dPortal/322</Id>
     *            <Size>12556</Size>
     *            <IsCheckedOut>false</IsCheckedOut>
     *            <CheckedOutByUserName />
     *            <CanViewMetadata>true</CanViewMetadata>
     *            <CanEditMetadata>true</CanEditMetadata>
     *            <ParentFolderUrl>hds:///dPortal/NODE/226</ParentFolderUrl>
     *            <CanDiscardCheckOut>false</CanDiscardCheckOut>
     *            <LinkUrl>http://yha-lap:8080/es/Permalink/ZG9jL2RQb3J0YWwvRG9jTWFwQ1NET0NTLzMyMg==
     *            </LinkUrl>
     *            </File>
     *            </Files>
     *            </Change> </XMP>
     *
     *
     * @throws Exception
     */

    public Element processGetDocs(
                                  ESURI itemURI,
                                  String recordURI,
                                  Element eltChange,
                                  Long rootID,
                                  Long parentId) throws Exception {
        ESDoc doc = new ESDoc(itemURI.toString());
        // get latest version of doc always
        String latestURI = doc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS);
        GETDOCS getdocsURI = (GETDOCS) URISolver.resolve(latestURI);
        ESPRF prf = (ESPRF) URISolver.resolve(recordURI);

        ESAFolders fld = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
        String recID = prf.getPart(ESPRF.PART_PRFLISTID);
        prfProfileAPI prfAPI = new prfProfileAPI(prf);
        String tableName = prfAPI.profile().getProfileDBTable();
        String dbName = prf.getPart(ESPRF.PART_PRFDBNAME);
        String esdb = ESDB.toURI(dbName, tableName, recID);
        element elt[] = fld.getParentsNodes(esdb, prf.toString());
        // check if esprf exists or not
        if (elt.length <= 0) {
            // invalid esprf get all files under folder
            node currentnode = fld.getNode(parentId, -1, 1);

            // adding documents
            Vector<element> childrenElement = currentnode.getChildrenElements();
            for (element element : childrenElement) {
                ESDocAPI docs[] = ESDocAPI.fromRecord(element.getDBName(),
                                                      element.getTBName(),
                                                      String.valueOf(element.getRcdId()),
                                                      ESDocAPI.RIGHT_VIEW);
                for (ESDocAPI esDocAPI : docs) {
                    String docUri = esDocAPI.getFileName(ESDoc.FILENAMETYPE_GETDOCS).toString();
                    if (docUri.equalsIgnoreCase(getdocsURI.toString())) {
                        // we found the item
                        prf = (ESPRF) URISolver.resolve(element.getPRFURI().concat(String.valueOf(element.getRcdId())));
                        break;
                    }
                }
            }

        }
        CFDocAttr docAttr = new CFDocAttr(getdocsURI, prf, rootID, true);
        HashMap<String, Element> hmFields = new HashMap<String, Element>();

        Element eltFiles = new Element(xmlTags.files);
        eltFiles.addContent(docAttr.toESNetJDOM());

        if (docAttr.getHmFields() != null) {
            hmFields.putAll(docAttr.getHmFields());
        }
        Element eltFields = new Element(xmlFieldTags.fields);
        Set<String> set = hmFields.keySet();
        Iterator<String> it = set.iterator();
        for (int i = 0; i < set.size(); i++) {
            String key = it.next();
            Element eltField = hmFields.get(key);
            eltField.detach();
            eltFields.addContent(eltField);

        }
        eltChange.addContent(eltFields);
        eltChange.addContent(eltFiles);

        return eltChange;

    }

    /**
     *
     * @param folderId
     * @param eltChange
     * @return <XMP> <Change>
     *         <Fields>
     *         <Field>
     *         <Name>TMAIL_RECEIVEDDATE</Name>
     *         <Id>dPortal.MAILTABLE.TMAIL_RECEIVEDDATE</Id>
     *         <Required>false</Required>
     *         <Hidden>false</Hidden>
     *         <Type>String</Type>
     *         <ReadOnly>true</ReadOnly>
     *         <Label>Date de réception</Label>
     *         <DisplayName>Date de réception</DisplayName>
     *         <Group />
     *         <ShowInDisplayForm>true</ShowInDisplayForm>
     *         <ShowInEditForm>true</ShowInEditForm>
     *         </Field>
     *         <Field>
     *         <Name>TMAIL_SUBJECT</Name>
     *         <Id>dPortal.MAILTABLE.TMAIL_SUBJECT</Id>
     *         <Required>false</Required>
     *         <Hidden>false</Hidden>
     *         <Type>String</Type>
     *         <ReadOnly>true</ReadOnly>
     *         <Label>Subject</Label>
     *         <DisplayName>Subject</DisplayName>
     *         <Group />
     *         <ShowInDisplayForm>true</ShowInDisplayForm>
     *         <ShowInEditForm>true</ShowInEditForm>
     *         </Field>
     *         <Field>
     *         <Name>TMAIL_TO</Name>
     *         <Id>dPortal.MAILTABLE.TMAIL_TO</Id>
     *         <Required>false</Required>
     *         <Hidden>false</Hidden>
     *         <Type>String</Type>
     *         <ReadOnly>true</ReadOnly>
     *         <Label>Recipient</Label>
     *         <DisplayName>Recipient</DisplayName>
     *         <Group />
     *         <ShowInDisplayForm>true</ShowInDisplayForm>
     *         <ShowInEditForm>true</ShowInEditForm>
     *         </Field>
     *         <Field>
     *         <Name>TMAIL_SENTDATE</Name>
     *         <Id>dPortal.MAILTABLE.TMAIL_SENTDATE</Id>
     *         <Required>false</Required>
     *         <Hidden>false</Hidden>
     *         <Type>String</Type>
     *         <ReadOnly>true</ReadOnly>
     *         <Label>Date d'envoi</Label>
     *         <DisplayName>Date d'envoi</DisplayName>
     *         <Group />
     *         <ShowInDisplayForm>true</ShowInDisplayForm>
     *         <ShowInEditForm>true</ShowInEditForm>
     *         </Field>
     *         <Field>
     *         <Name>TMAIL_BCC</Name>
     *         <Id>dPortal.MAILTABLE.TMAIL_BCC</Id>
     *         <Required />
     *         <Hidden>true</Hidden>
     *         <Type>String</Type>
     *         <ReadOnly />
     *         <Label>Destinataire (Copie cachée)</Label>
     *         <DisplayName>Destinataire (Copie cachée)</DisplayName>
     *         <Group />
     *         <ShowInDisplayForm>true</ShowInDisplayForm>
     *         <ShowInEditForm>true</ShowInEditForm>
     *         </Field>
     *         <Field>
     *         <Name>TMAIL_BODY</Name>
     *         <Id>dPortal.MAILTABLE.TMAIL_BODY</Id>
     *         <Required>false</Required>
     *         <Hidden>false</Hidden>
     *         <Type>String</Type>
     *         <ReadOnly>true</ReadOnly>
     *         <Label>Contenu</Label>
     *         <DisplayName>Contenu</DisplayName>
     *         <Group />
     *         <ShowInDisplayForm>true</ShowInDisplayForm>
     *         <ShowInEditForm>true</ShowInEditForm>
     *         </Field>
     *         <Field>
     *         <Name>TMAIL_DKEY</Name>
     *         <Id>dPortal.MAILTABLE.TMAIL_DKEY</Id>
     *         <Required />
     *         <Hidden>true</Hidden>
     *         <Type>Numeric</Type>
     *         <ReadOnly />
     *         <Label>Identifiant</Label>
     *         <DisplayName>Identifiant</DisplayName>
     *         <Group />
     *         <ShowInDisplayForm>true</ShowInDisplayForm>
     *         <ShowInEditForm>true</ShowInEditForm>
     *         </Field>
     *         <Field>
     *         <Name>TMAIL_CC</Name>
     *         <Id>dPortal.MAILTABLE.TMAIL_CC</Id>
     *         <Required>false</Required>
     *         <Hidden>false</Hidden>
     *         <Type>String</Type>
     *         <ReadOnly>true</ReadOnly>
     *         <Label>Destinataire (Copie)</Label>
     *         <DisplayName>Destinataire (Copie)</DisplayName>
     *         <Group />
     *         <ShowInDisplayForm>true</ShowInDisplayForm>
     *         <ShowInEditForm>true</ShowInEditForm>
     *         </Field>
     *         <Field>
     *         <Name>TMAIL_FROM</Name>
     *         <Id>dPortal.MAILTABLE.TMAIL_FROM</Id>
     *         <Required>false</Required>
     *         <Hidden>false</Hidden>
     *         <Type>String</Type>
     *         <ReadOnly>true</ReadOnly>
     *         <Label>Provenance</Label>
     *         <DisplayName>Provenance</DisplayName>
     *         <Group />
     *         <ShowInDisplayForm>true</ShowInDisplayForm>
     *         <ShowInEditForm>true</ShowInEditForm>
     *         </Field>
     *         <Field>
     *         <Name>TMAIL_FOLDER</Name>
     *         <Id>dPortal.MAILTABLE.TMAIL_FOLDER</Id>
     *         <Required>false</Required>
     *         <Hidden>false</Hidden>
     *         <Type>String</Type>
     *         <ReadOnly>true</ReadOnly>
     *         <Label>Dossier Origine</Label>
     *         <DisplayName>Dossier Origine</DisplayName>
     *         <Group />
     *         <ShowInDisplayForm>true</ShowInDisplayForm>
     *         <ShowInEditForm>true</ShowInEditForm>
     *         </Field>
     *         </Fields>
     *         <Folders>
     *         <Folder>
     *         <Name>test</Name>
     *         <Label>test</Label>
     *         <Url>hds:///dPortal/NODE/403</Url>
     *         <ParentID>32</ParentID>
     *         <LastModified />
     *         <CanEdit>true</CanEdit>
     *         <CanDelete>true</CanDelete>
     *         <ContentTypeId />
     *         <ContentTypeName />
     *         <Fields />
     *         <Mid />
     *         <Id>403</Id>
     *         <Type>data</Type>
     *         <CanAddFolders>true</CanAddFolders>
     *         <CanAddDocs>true</CanAddDocs>
     *         <DropAction>doDropHDS</DropAction>
     *         <ParentFolderUrl>hds:///dPortal/NODE/32</ParentFolderUrl>
     *         </Folder>
     *         </Folders>
     *         </Change></XMP>
     *
     * @throws Exception
     */
    public Element processHdsFolder(String folderId, Element eltChange) throws Exception {
        hdsNode folder = null;
        DBUtil hdsdb = null, sysdb = null;

        try {
            hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
            sysdb = new DBUtil();

            Long folderID = Long.valueOf(folderId);
            folder = new hdsNode(folderID, sysdb, hdsdb, CurrentESSession.getUserCode());

            ESAFolders fls = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
            node n = fls.getNode(folder.SystAttr().NodeID(), -1, 1);
            CFFolderAttr hdsFolder = new CFFolderAttr(n, folder, true);

            HashMap<String, Element> hmFields = new HashMap<String, Element>();
            Element eltFolders = new Element(xmlTags.folders);
            eltFolders.addContent(hdsFolder.toESNetJDOM());

            if (hdsFolder.getHmFields() != null) {
                hmFields.putAll(hdsFolder.getHmFields());
            }
            Element eltFields = new Element(xmlFieldTags.fields);
            Set<String> set = hmFields.keySet();
            Iterator<String> it = set.iterator();
            for (int i = 0; i < set.size(); i++) {
                String key = it.next();
                Element eltField = hmFields.get(key);
                eltField.detach();
                eltFields.addContent(eltField);

            }
            eltChange.addContent(eltFields);
            eltChange.addContent(eltFolders);

        }

        finally {
            hdsNode.closeNodeCnx(folder);
            DBUtil.close(sysdb);
            DBUtil.close(hdsdb);
        }
        return eltChange;

    }

    /**
     *
     * @param parentNode
     *            parent folder
     * @param fldName
     *            folder name
     * @return boolean if folders exists under parentNode or not
     */
    public boolean checkFldExists(node parentNode, String fldName) {
        boolean bExists = false;
        Vector<node> childrenNodes = parentNode.getChildrenNodes();
        for (int i = 0; i < childrenNodes.size(); i++) {
            node n = childrenNodes.get(i);

            if (n.getLabel().equalsIgnoreCase(fldName)) {
                bExists = true;
                break;

            }
        }

        return bExists;
    }

    /**
     * gets the files sent in the request
     *
     * @param params
     * @return Vector<File>
     * @throws Exception
     */
    public Vector<File> getuploadedFiles(clsParams params) throws Exception {
        Enumeration<String> enumUploadedFileNames = params.getUploadedFileNames();
        Vector<File> vFiles = new Vector<File>();
        if (!enumUploadedFileNames.hasMoreElements()) {
            throw new Exception("no uploaded file Found!");
        }
        while (enumUploadedFileNames.hasMoreElements()) {
            String sFileName = enumUploadedFileNames.nextElement();
            File file = new File(sFileName);
            vFiles.add(file);
        }

        return vFiles;
    }

    /**
     * return fields in a hashtable
     *
     * @param prf
     * @return Hashtable<String, Object> containing <Fieldname,Fieldvalue>
     * @throws Exception
     */
    public Hashtable<String, Object> getFields(prfProfileAPI prf) throws Exception {
        Hashtable<String, Object> fields = new Hashtable<String, Object>();
        TableDesc tdesc = new TableDesc(
                prf.profile().getProfileDBName(),
                prf.profile().getProfileDBTable());
        Hashtable<String, Hashtable<String, String>> newTablefields = tdesc.getFields();
        String ukField = tdesc.getUKField();
        Iterator<String> sentFields = CFDispatcher.htMetaData.keySet().iterator();
        // adding common fields values
        while (sentFields.hasNext()) {
            String sentField = sentFields.next();
            if (newTablefields.containsKey(sentField) && !sentField.equalsIgnoreCase(ukField)) {
                String fieldValue = (String) CFDispatcher.htMetaData.get(sentField.toUpperCase());
                if (fieldValue != null) {
                    fields.put(sentField, fieldValue);
                }
            }
        }

        return fields;
    }

    /**
     * remove the window path special characters \/:*"<>|
     *
     * @param path
     * @param sReplace
     * @return String label
     */
    public String toWindowPath(String path, String sReplace) {
        return ESATools.toWindowLabel(path, null, sReplace, -1);
    }

    /**
     * @param parentNode
     *            parent folder
     * @param sDocName
     *            document name
     * @return boolean if document exists under parentNode or not
     * @throws Exception
     */
    public boolean checkDocExists(node parentNode, String sDocName) throws Exception {
        boolean bExists = false;
        sDocName = FilenameUtils.removeExtension(sDocName);
        Vector<element> vChildrenElements = parentNode.getChildrenElements();
        recordloop: for (int i = 0; i < vChildrenElements.size(); i++) {

            element elt = vChildrenElements.get(i);
            ESDocAPI docs[] = ESDocAPI.fromRecord(elt.getDBName(),
                                                  elt.getTBName(),
                                                  String.valueOf(elt.getRcdId()),
                                                  ESDocAPI.RIGHT_VIEW);
            for (int j = 0; j < docs.length; j++) {
                String docName = docs[j].getLatestRevision().getDocBaseName();
                if (docName.equalsIgnoreCase(sDocName)) {
                    bExists = true;
                    break recordloop;
                }
            }

        }

        return bExists;
    }

    /**
     *
     * @return vector of job definition used in DI. in other words, it return all the jobs which
     *         start with the DTUNameSpace
     * @throws DTSException
     */
    public Vector<DefJob> getNSJobs() throws DTSException {
        Vector<DefJob> vectJob = new Vector<DefJob>();
        JobStore js = JobStore.getInstance();
        DefJob[] arr = js.definitionGetAll();
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].getStep(0).getDTU().getClassName().equals(DTUNameSpace.class.getName())) {
                vectJob.add(arr[i]);
            }
        }
        return vectJob;
    }

    /**
     * get the uploaded zip file from the params
     *
     * @param params
     *            the clsParams
     * @return the full path of the uploaded zip file
     * @throws Exception
     */
    public String getuploadedZipFile(clsParams params) throws Exception {
        Enumeration<String> enumUploadedFileNames = params.getUploadedFileNames();
        if (!enumUploadedFileNames.hasMoreElements()) {
            throw new Exception("no uploaded file Found!");
        }
        String sFileName = enumUploadedFileNames.nextElement();
        File fullPath = new File(sFileName);

        return fullPath.getPath();
    }

    /**
     *
     * @param path
     *            the path of the zip file
     * @param recursive
     *            true to search in subfolders
     * @return array of files found in the zip
     * @throws Exception
     */
    public static File[] getzipFiles(String path, boolean recursive) throws Exception {
        return getzipFiles(path, recursive, true);
    }

    /**
     *
     * @param path
     *            the path of the zip file
     * @param recursive
     *            true to search in subfolders
     * @param deleteSrcFile
     * @return array of files found in the zip
     * @throws Exception
     */
    public static File[] getzipFiles(String path, boolean recursive, boolean deleteSrcFile)
                                                                                           throws Exception {
        File fpath = new File(path);

        TmpFile tmp = TmpFile.createNew("ESNET", "", true, true);

        UnzipFileTo(fpath, tmp.getFileObject());
        if (deleteSrcFile) {
            fpath.delete();
        }
        File folder = tmp.getFileObject();
        File[] files = folder.listFiles();

        if (recursive) {
            Vector<File> vFiles = new Vector<File>();
            for (int i = 0; i < files.length; i++) {
                addFiles(vFiles, files[i]);
            }
            files = vFiles.toArray(new File[vFiles.size()]);
        }

        return files;
    }

    /**
     * add files from folder, and if a zip is found, add also it's files
     *
     * @param vecFiles
     *            the vector to add file
     * @param file
     *            the File to search within
     * @throws Exception
     */
    public static void addFiles(Vector<File> vecFiles, File file) throws Exception {

        if (file.isDirectory()) {
            File[] files = file.listFiles();
            for (int i = 0; i < files.length; i++) {
                addFiles(vecFiles, files[i]);
            }
        }
        else {
            if (file.getPath().toLowerCase().endsWith(".zip")) {
                TmpFile tmp = TmpFile.createNew("ESNET", "", true, true);
                UnzipFileTo(file, tmp.getFileObject());
                file.delete();
                File[] files = tmp.getFileObject().listFiles();
                for (int i = 0; i < files.length; i++) {
                    addFiles(vecFiles, files[i]);
                }
            }
            else {
                vecFiles.add(file);
            }
        }
    }

    public static File UnzipFileTo(File zipFile, File folderDest) throws IOException {
        Charset c = guessZipEntryCharset(zipFile);
        return UnzipFileToForCharset(zipFile, folderDest, c);
    }

    public static Charset guessZipEntryCharset(File zipFile) throws IOException {
        String[] charsetPossibles = stringToTabString(clsStaticData.getParamString("ZipEntryCharset", "UTF-8,CP437"), ",");
        return guessZipEntryCharset(zipFile, charsetPossibles);
    }

    private static Charset guessZipEntryCharset(File zipFile, String... possible) throws IOException {
        for (String pos : possible) {
            Charset c = Charset.forName(pos);
            try {
                ZipGetFileListForCharset(zipFile, c);
                // no exception, first is assumed good
                return c;
            }
            catch (Exception t) {
                if (t instanceof FileNotFoundException) {
                    throw (FileNotFoundException)t;
                }
                // nothing to do : read failed
            }
        }
        // all possible throw exception
        throw new IOException(clsMessage.buildMessageString("UnknownCharset", new String[] {zipFile.getAbsolutePath()}));
    }

    public static String[] ZipGetFileListForCharset(File zipFile, Charset c) throws IOException {
        Vector<String> filesName = new Vector<String>();
        InputStream in = null;
        ZipInputStream zin = null;
        try {
            in = new BufferedInputStream(new FileInputStream(zipFile));
            zin = new ZipInputStream(in, c);
            ZipEntry ei;
            while ((ei = zin.getNextEntry()) != null) {
                String name = ei.getName();
                if (!ei.isDirectory()) {
                    filesName.add(name);
                }
            }
        }
        catch (IOException e) {
            throw e;
        }
        finally {
            if (zin != null) {
                zin.close();
                zin = null;
            }
            if (in != null) {
                in.close();
                in = null;
            }
        }

        return filesName.toArray(new String[filesName.size()]);
    }

    public static String[] stringToTabString(String keys, String delim) {
        String[] ret = null;
        String[] tmp = null;
        if ((keys != null) && (delim != null)) {
            StringTokenizer stk = new StringTokenizer(keys, delim);
            int cnt = stk.countTokens();

            if (cnt > 0) {
                tmp = new String[cnt];
                int i = 0;
                while (stk.hasMoreTokens()) {
                    String key = stk.nextToken();
                    key = key.trim();
                    if (key.length() > 0) {
                        tmp[i] = key;
                        i++;
                    }
                }
                if (i > 0) {
                    if (i < cnt) {
                        ret = new String[i];
                        for (int j = 0; j < i; j++) {
                            ret[j] = tmp[j];
                        }
                    }
                    else {
                        ret = tmp;
                    }
                }
            }
        }

        return ret;
    }

    private static File UnzipFileToForCharset(File zipFile, File folderDest, Charset c)
                                                                                       throws IOException {
        InputStream in = null;
        ZipInputStream zin = null;
        ZipEntry ei;
        // creating unzip folder in temp
        if (folderDest.exists() && folderDest.isDirectory()) {
            try {
                in = new BufferedInputStream(new FileInputStream(zipFile));
                zin = new ZipInputStream(in, c);
                while ((ei = zin.getNextEntry()) != null) {
                    String name = folderDest.getCanonicalPath() + "/" + ei.getName();
                    byte b[] = new byte[2048];
                    File fout = new File(name);
                    String fname = fout.getName();
                    if (!FilenameUtils.getExtension(fname).equalsIgnoreCase("")) {
                        name = folderDest.getCanonicalPath() + "/" + fname;
                        fout = new File(name);

                        FileOutputStream zout = null;
                        try {
                            zout = new FileOutputStream(fout);
                            int len = 0;
                            while ((len = zin.read(b)) != -1) {
                                zout.write(b, 0, len);
                            }
                        }
                        finally {
                            if (zout != null) {
                                zout.close();
                            }
                        }
                    }
                }
            }
            finally {
                if (zin != null) {
                    zin.close();
                }
                if (in != null) {
                    in.close();
                }
            }
        }

        return folderDest;
    }

    /**
     * start a capture job, and pass the zip file as input uri
     *
     * @param job
     *            the job definition
     * @param zipFilepath
     *            the path of the input zip file
     * @throws Exception
     */
    public void startJob(DefJob job, String zipFilepath) throws Exception {

        JobManager jm = JobManager.getInstance();
        File zipFile = new File(zipFilepath);
        if (jm.canSchedule()) {

            job.getStep(0).getInput().setURI(zipFile.getParent());
            String outuri = job.getStep(0).getOutput().getURI();
            if (outuri == null || outuri.length() == 0) {
                outuri = TmpFile.getTempDirPath() + File.separatorChar + "NameSpace" + File.separatorChar + "dragged-${JobID}";
                job.getStep(0).getOutput().setURI(outuri);
            }
            jm.submitJob(job, null);
            jm.scheduleJobs();
            clsStaticData.tra.debug("**** Running Job name " + job.getName() + ". output uri is: " + outuri);
        }
        else {
            throw new Exception("Cannot Run Job: MAX Job is running");
        }
    }

    /**
     * start a capture job, and pass the zip file as input uri
     *
     * @param jobName
     *            the name of the job to start
     * @param zipFilepath
     *            the path of the input zip file
     * @throws Exception
     */
    public void startJob(String jobName, String zipFilepath) throws Exception {

        if (jobName != null && jobName.length() > 0 && zipFilepath != null && zipFilepath.length() > 0) {

            JobStore js = JobStore.getInstance();
            DefJob[] defs = js.definitionGet(jobName);
            if (defs.length > 0) {
                DefJob job = defs[0];

                startJob(job, zipFilepath);
            }
            else {
                throw new Exception("The Job " + jobName + " does not Exist in ES-Capture Job List");
            }
        }
        else {
            throw new Exception("The Job Name cannot be Empty ");
        }

    }

    /**
     *
     * @param name
     *            dropfolder name
     * @param action
     *            (doCapture /doInput/....)
     * @param sReplace
     * @return <XMP>
     *         <SystemFolder action="doCapture" name="doCapture" UploadWithZip="true" /></XMP>
     */
    public Element addDropFolder(String name, String action, String sReplace) {
        Element eltSystemFolder = new Element("SystemFolder");
        eltSystemFolder.setAttribute("action", action);
        eltSystemFolder.setAttribute("name", toWindowPath(name, sReplace));
        Boolean bUploadWithZip = true;
        if (action.equalsIgnoreCase("doRecordMan")) {
            bUploadWithZip = false;
        }
        eltSystemFolder.setAttribute("UploadWithZip", bUploadWithZip.toString());
        return eltSystemFolder;
    }

    /**
     *
     *
     * @param dbname
     *            the DBName
     * @param tablename
     *            the tableName
     * @param sPrfUri
     *            the profile URI
     * @param xmlFields
     *            the XML of the fields
     *            <XMP>
     *            <FIELDS>
     *            <FIELD>
     *            <NAME>TFOLD_NAME</NAME>
     *            <VALUE>123</VALUE>
     *            </FIELD>
     *            ...
     *            </FIELDS>
     *            </XMP>
     * @param zipFilepath
     *            the path of the zip file that contains the documents
     * @paramm checkUnicity
     *         if true check for unique fields and their values before submitting
     * @throws Exception
     */
    public void uploadNewDocument(
                                  String dbname,
                                  String tablename,
                                  String sPrfUri,
                                  String xmlFields,
                                  String zipFilepath,
                                  boolean checkUnicity) throws Exception {
        uploadNewDocument(CurrentESSession.getUserCode(),
                          dbname,
                          tablename,
                          sPrfUri,
                          xmlFields,
                          zipFilepath,
                          checkUnicity);
    }

    /**
     *
     * @param usercode
     *            the userCode
     * @param dbname
     *            the DBName
     * @param tablename
     *            the tableName
     * @param sPrfUri
     *            the profile URI
     * @param xmlFields
     *            the XML of the fields
     *            <XMP>
     *            <FIELDS>
     *            <FIELD>
     *            <NAME>TFOLD_NAME</NAME>
     *            <VALUE>123</VALUE>
     *            </FIELD>
     *            ...
     *            </FIELDS>
     *            </XMP>
     * @param zipFilepath
     *            the path of the zip file that contains the documents
     * @paramm checkUnicity
     *         if true check for unique fields and their values before submitting
     * @throws Exception
     */
    public void uploadNewDocument(
                                  String usercode,
                                  String dbname,
                                  String tablename,
                                  String sPrfUri,
                                  String xmlFields,
                                  String zipFilepath,
                                  boolean checkUnicity) throws Exception {
        long lBegin = System.currentTimeMillis();

        String context = null;
        ESNETService service = (ESNETService) clsStaticData.getService(serviceList.STR_ESNET);
        NSparams nsparam = service.getNsParams();
        prfProfileAPI prfapi = null;
        if (sPrfUri != null && sPrfUri.length() > 0) {
            ESPRF prfURI = new ESPRF(sPrfUri);
            prfapi = new prfProfileAPI(prfURI);
            if (nsparam.getNSparamForUser(usercode).CfsParam.CSFauto.contains(sPrfUri)) {

                context = "CFS,CreateDemandManually,Priority=,Type=";
            }
        }

        TableDesc tdesc = new TableDesc(dbname, tablename);

        File[] files = getzipFiles(zipFilepath, true, false);
        for (int i = 0; i < files.length; i++) {
            String extension = FilenameUtils.getExtension(files[i].getName());
            boolean isAuthorized = AuthorizedExtensions.isAuthorized(extension, true);
            if (!isAuthorized) {
                if (files[i].exists() && files[i].isFile()) {
                    files[i].delete();
                }
                clsStaticData.tra.error(files[i].getPath());
                ESException ese = new ESException("ExtensionNotAllowed", new String[] {
                        files[i].getName(), extension });
                bamTools.logActionSecurity(BamActionsSecurity.SEC_FILEFORMAT,
                                           "uploadNewDocument",
                                           files[i].getName(),
                                           ese.getMessage());
                throw ese;
            }
        }
        Hashtable<String, Object> htmetadata = null;
        htmetadata = getMetadataFromXml(xmlFields, tdesc, true);
        String filePath = null;

        ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
        ModifyFcts modify = new ModifyFcts(arrerr);
        Vector<Hashtable<String, Object>> record = new Vector<Hashtable<String, Object>>();
        record.add(htmetadata);
        String recordkey = null;

        try {

            recordkey = modify.modifyOneTable(prfapi,
                                              context,
                                              dbname,
                                              tablename,
                                              true,
                                              null,
                                              record,
                                              checkUnicity)[1];
            modify.commitDBUtilPool();
            File zipFile = new File(zipFilepath);
            zipFile.delete();
            // attach documents
            ESDocRecord esdocrec = new ESDocRecord(dbname, tablename, recordkey);
            for (int i = 0; i < files.length; i++) {
                File file = files[i];
                service = (ESNETService) clsStaticData.getService(serviceList.STR_ESNET);
                filePath = file.getPath();
                NSparam param = service.getNsParams().getNSparamForCurrentUser();
                String fileExt = FilenameUtils.getExtension(file.getPath());
                if (fileExt.equalsIgnoreCase("msg") && param.MailParam.msgToEml) {
                    if (AsposeLicense == null) {
                        AsposeLicense = AsposeLicence.loadEmailLicense();
                    }
                    MailMessageLoadOptions options = new MailMessageLoadOptions();
                    options.setMessageFormat(MessageFormat.getMsg());
                    MailMessage message = MailMessage.load(file.getPath(), options);
                    int idx = file.getPath().lastIndexOf(".msg");
                    if (idx > 0) {
                        filePath = file.getPath().substring(0, idx);
                        filePath += ".eml";
                    }
                    File emlFile = new File(filePath);
                    FileOutputStream fout = new FileOutputStream(emlFile);
                    message.save(fout, MailMessageSaveType.getEmlFormat());
                    fout.flush();
                    fout.close();
                    file.delete();
                }
                ESDocParams docParams = new ESDocParams(filePath);
                docParams.setShuntGroup("EDI");
                docParams.setShuntURI(ESDB.toURI(tdesc.getDBName(), tdesc.getDBTable(), ""));
                try {
                    esdocrec.attachDoc(docParams);
                }
                catch (Exception e) {
                    clsStaticData.tra.error("Failed to attach file" + file.getName() + " for the following reason : " + e.getMessage(),e);
                }
            }

            long lEnd = System.currentTimeMillis();
            // PRF and trigger
            modify.doJobOnCommit(lEnd - lBegin);
        }
        catch (Exception e) {
            modify.rollBackDBUtilPool();
            throw e;
        }
        finally {
            try {
                modify.close();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (recordkey == null) {
            throw new Exception("record was not inserted");
        }

    }

    /**
     * Load the XML into a hashTable
     *
     * @param xmlFields
     *            the xml from genInsert
     * @param tdesc
     *            the table Description of the fields table
     *            boolean if the xml is loaded to template or from template(just to format the
     *            dates)
     * @param bAddTable
     *            to add tablename on field name or not
     * 
     * @return HashTable for the fields
     * @throws Exception
     */
    public Hashtable<String, Object> getMetadataFromXml(
                                                        String xmlFields,
                                                        TableDesc tdesc,
                                                        Boolean bAddTable) throws Exception {

        Hashtable<String, Object> htFields = new Hashtable<String, Object>();
        String _pFieldstag = "FIELDS";
        String _pFieldtag = "FIELD";
        String _pNametag = "NAME";
        String _pValuetag = "VALUE";
        Document doc = new clsJDOM(xmlFields).getDocument();
        Element rootElement = doc.getRootElement();
        Element elFields = rootElement.getChild(_pFieldstag);
        if (elFields != null) {
            List<Element> field = elFields.getChildren(_pFieldtag);
            for (int i = 0; i < field.size(); i++) {
                Element myField = field.get(i);
                String name = myField.getChildText(_pNametag);
                Object value = myField.getChildText(_pValuetag);
                String Control = tdesc.getFieldProp(name, "control");
                if (Control != null && Control.toLowerCase().startsWith("date")) {

                    Date d = tdesc.getVisibleDateFormat(name).parse(value.toString());
                    String type = tdesc.getFieldProp(name, "type");
                    if (type.equalsIgnoreCase("String")) {
                        value = tdesc.getInternalDateFormat(name).format(d);
                    }
                    else {
                        value = d;
                    }
                }
                if (bAddTable) {
                    htFields.put(tdesc.getTableName() + "." + name, value);
                }
                else {
                    htFields.put(name, value);
                }

            }
        }
        return htFields;
    }

    public String getDefaultDocumentTypeForANode(long nodeid) {
        String uri = "";
        hdsNode node = null;
        try {
            node = new hdsNode(
                    nodeid,
                    hdsTools.getHDSService().getHdsDBName(),
                    CurrentESSession.getUserCode(),
                    hdsTools.getNodeClauseRight(CurrentESSession.getUserCode()));
            long nodetype = node.get().getAttr().DfltAssocType();
            if (nodetype != -1) {
                prfProfileHDSAPI objHDSProfile = (prfProfileHDSAPI) prfFactory.getProfileServiceAPIInstance(nodetype,
                                                                                                            hdsTools.getHDSService().getServiceName());
                uri = objHDSProfile.getProfile().toURI().toString();
            }
        }
        catch (Exception e) {

            e.printStackTrace();
        }
        finally {
            hdsNode.closeNodeCnx(node);
        }
        return uri;

    }

    /**
     * get profile of profile id related to hds service
     * 
     * @param serviceProfile
     *            id
     * @return profile
     * @throws Exception
     */

    public prfProfileAPI getProfile(long serviceProfile) throws Exception {
        return prfFactory.getProfileServiceAPIInstance(serviceProfile,
                                                       ServiceManager.serviceList.STR_HDS).getProfile();
    }

}
