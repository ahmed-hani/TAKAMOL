package esnet.cls.sync.objects;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import org.jdom.Element;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.Template;
import es.cls.core.tools.SqlTool;
import es.cls.core.url.PermalinkAPI;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.doc.ESDocAPI;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsObjectRight;
import es.cls.hds.hdsTools;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.prf.prfFactory;
import es.cls.prf.prfProfileAPI;
import es.cls.uri.ESURI;
import es.cls.uri.ESURIException;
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
import esnet.cls.sync.XmlElements.xmlTags;
import esnet.cls.sync.log.HDSEventLogger;
/**
 * <br/>$Revision: 1.12 $
 * <br/>$Date: 2016/01/08 15:19:56 $
 */

public class CFDocAttr extends CFAttr {

    private String  Size;

    private Boolean checkedOut;

    private String  checkedOutBy;

    private Boolean canViewMetaData;

    private Boolean canEditMetaData;

    private String  parentFolderUrl;

    private Boolean canDiscardCheckOut;

    private String  linkUrl;

    public CFDocAttr(GETDOCS docURI, ESPRF record, Long rootID,Boolean bSendHiddenFields) {
        try {
            String param = clsStaticData.getServiceParamValue(serviceList.STR_ESNET, "DIDocNameFormat", "${DocName}");
            ESAFolders fld = new ESAFolders(hdsTools.getHDSService().getHdsDBName());

            String recID = record.getPart(ESPRF.PART_PRFLISTID);
            prfProfileAPI prfAPI = new prfProfileAPI(record);
            String tableName = prfAPI.profile().getProfileDBTable();
            String dbName = record.getPart(ESPRF.PART_PRFDBNAME);
            String esdb = ESDB.toURI(dbName, tableName, recID);

            element elt[] = fld.getParentsNodes(esdb, record.toString());
            element parentNode = null;
            if (elt.length > 0) {
                parentNode = elt[0];

                ESDocAPI doc = new ESDocAPI(docURI.toString());

                String sReplace = ((ESNETService) (clsStaticData.getService(serviceList.STR_ESNET))).getESnetReplaceChar();
                HashtableParams htparams = new HashtableParams();

                htparams.put("HdsNodeLabel", parentNode.getLabel());
                htparams.put("DocName", doc.getLatestRevision().getDocBaseName());
                htparams.put("Rank", String.valueOf(doc.getLatestRevision().getRank()));
                htparams.put("DocId", String.valueOf(doc.getLatestRevision().getId()));
                htparams.put("Version", doc.getLatestRevision().getVersion().toString());
                Template t = new Template(htparams);
                String docname = t.fillESVariables(param);
                strURI = doc.getURI();//
                mid = record.toString();
                name = doc.getLatestRevision().getDocName();//
                label = toWindowPath(docname, sReplace);
                parent = String.valueOf(parentNode.getParent().getId());
                dateModified = clsStaticData.dfCF.format(doc.getLatestRevision().getCreationDate());
                Size = String.valueOf(doc.getLatestRevision().getFileSize());
                checkedOut = doc.getLatestRevision().isLocked();
                checkedOutBy = doc.getLatestRevision().getLockId();
                String lockedby = doc.getLatestRevision().getLockUser();
                lockedby = lockedby == null ? "" : lockedby;
                boolean canedit = !doc.getLatestRevision().isLocked();
                if (clsStaticData.isAdmin(CurrentESSession.getUserCode()) || lockedby.equals(CurrentESSession.getUserCode())) {
                    canedit = true;
                }
                canEdit = canedit;
//                canDelete = doc.getRight(ESDocAPI.RIGHT_DELETE);
                String nodeId = SqlTool.selectOneString("DMS", "select NODE_ID from HDSDATALST where OBJ_TABLENAME = '"+ prfAPI.profile().getProfileCode()
                			+"' and OBJ_DBNAME = '"+ dbName +"' and OBJ_DKEY = " + recID );
                String rightClause = hdsTools.getNodeClauseRight(CurrentESSession.getUserCode());
                hdsNode hdsnode = new hdsNode(Integer.parseInt(nodeId), hdsTools.getHDSService().getHdsDBName(), CurrentESSession.getUserCode(), rightClause);
                hdsNode.closeNodeCnx(hdsnode);
                canDelete = hdsnode.Rights().Delete();
                
                canDiscardCheckOut = CurrentESSession.getUserCode().equalsIgnoreCase("admin");
                if (clsStaticData.isAdmin(CurrentESSession.getUserCode()) || lockedby.equals(CurrentESSession.getUserCode())) {
                    canDiscardCheckOut = true;
                }
                hdsObjectRight hdsObjRight = new hdsObjectRight( hdsTools.getHDSService().getHdsDBName());

                prfProfileHDSAPI objHDSProfile = getHDSProfile(record);
                List<DBUtil.Field> lFieldsWhere = new ArrayList<DBUtil.Field>();
                boolean[] bRights = hdsObjRight.getRights(objHDSProfile.prfDBName(), objHDSProfile.profileService().getPrfServProfileCode(), recID, CurrentESSession.getUserCode(), hdsTools.getObjectClauseRight(CurrentESSession.getUserCode(),lFieldsWhere),lFieldsWhere);

                canViewMetaData = bRights[hdsObjectRight.infoRightsObject._cstNumRead];
                canEditMetaData = bRights[hdsObjectRight.infoRightsObject._cstNumWrite];
                contentTypeId = String.valueOf(objHDSProfile.getProfile().profile().getProfileId());
                contentTypeName = clsStaticData.transKeyWord(objHDSProfile.getProfile().profile().getProfileLabel(), CurrentESSession.getPreferedUserLanguage());
                parentFolderUrl = HDS.toURI(hdsTools.getHDSService().getHdsDBName(), true, parentNode.getParent().getId());
                rec = new ESARecord(esdb);
                url = getPathFromRoot(true, rootID);
                PermalinkAPI url = new PermalinkAPI(es.cls.core.url.PermalinkEncoderBase64.class.getCanonicalName());
                String permalink = url.encode(strURI).getPermalink();
                linkUrl = clsStaticData.getCoreParamString(clsStaticData.SDPARAM_CORE_CONTEXTURL, "") + "/" + permalink;
                sendHiddenFields=bSendHiddenFields;

                if (rec != null) {
                    getFields();
                }
            }
            else {
                throw new Exception("Object was not found on server : " + record.toString());
            }
        }

        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
    }

    /**
     * remove the window path special characters \/:*"<>|
     *
     * @param path
     * @param sReplace
     * @return
     */
    private String toWindowPath(String path, String sReplace) {
        return ESATools.toWindowLabel(path, null, sReplace, -1);
    }

    private prfProfileHDSAPI getHDSProfile(ESPRF prfUri) throws Exception {

        return (prfProfileHDSAPI) prfFactory.getProfileServiceAPIInstance(prfUri.getPart(ESPRF.PART_PRFDBNAME),
                                                                          hdsTools.getHDSService().getServiceName(),
                                                                          prfUri.getPart(ESPRF.PART_PRFCODE));
    }

    public String getSize() {
        return Size;
    }

    public Boolean getCheckedOut() {
        return checkedOut;
    }

    public String getCheckedOutBy() {
        return checkedOutBy;
    }

    public Boolean getCanViewMetaData() {
        return canViewMetaData;
    }

    public Boolean getCanEditMetaData() {
        return canEditMetaData;
    }
    
    public Boolean getCanDelete() {
    	return canDelete;
    }

    public ESURI getESURI() throws ESURIException {
        return URISolver.resolve(strURI);
    }

    public String getID() throws ESURIException {
        return getESURI().toString();
    }

    public String getMid() {
        return mid;
    }

    public String getParentFolderURL() {
        return parentFolderUrl;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public Boolean getCanDiscardCheckOut() {
        return canDiscardCheckOut;
    }

    public Element toESNetJDOM() throws Exception {
        Element eltFile = super.toESNetJDOM(xmlTags.file);
        addElement(eltFile, xmlTags.Mid, getMid());
        addElement(eltFile, xmlTags.ID, getID());
        addElement(eltFile, xmlTags.fileSize, getSize());
        addElement(eltFile, xmlTags.fileCheckedOut, getCheckedOut());
        addElement(eltFile, xmlTags.fileCheckedOutBy, getCheckedOutBy());
        addElement(eltFile, xmlTags.fileViewMetaData, getCanViewMetaData());
        addElement(eltFile, xmlTags.fileEditMetaData, getCanEditMetaData());
        addElement(eltFile, xmlTags.parentFolderURl, getParentFolderURL());
        addElement(eltFile, xmlTags.canDiscardCheckOut, getCanDiscardCheckOut());
        addElement(eltFile, xmlTags.linkUrl, getLinkUrl());
        addElement(eltFile, xmlTags.deletedItems, getCanDelete());
        addElement(eltFile, xmlTags.delFile, getCanDelete());
        addElement(eltFile, xmlTags.delFolder, getCanDelete());
        addElement(eltFile, xmlTags.Delete, getCanDelete());
        addElement(eltFile, xmlTags.folderCanAddFolder, false);
        return eltFile;
    }

    /**
     * return the doc path from specific folder having rootID as ID
     *
     * @param bTranslate
     * @param rootID
     * @return path
     * @throws Exception
     */
    public String getPathFromRoot(boolean bTranslate, Long rootID) throws Exception {
        String sReturn = "";
        String sSep = "";
        ESPRF recordURI = (ESPRF) (URISolver.resolve(mid));
        DBUtil prfdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
        Long parentId = HDSEventLogger.getInstance().getFatherID(recordURI, prfdb);
        if (parentId != -1) {
            ResultSet rs = null;
            try {
                String sSQL = "SELECT " + hdsTools.T_HDSNODE.FATHER_ID + ", " + hdsTools.T_HDSNODE.NAME + " FROM " + hdsTools.T_HDSNODE.TableName + " WHERE " + hdsTools.T_HDSNODE.DKEY + " = ?";
                List<DBUtil.Field> lFieldsWhere = new ArrayList<DBUtil.Field>();
                lFieldsWhere.add(new DBUtil.Field(hdsTools.T_HDSNODE.DKEY,parentId,java.sql.Types.NUMERIC));
                rs= prfdb.execQueryPrepareStatement(hdsTools.T_HDSNODE.TableName,sSQL, lFieldsWhere);
                if (rs != null && rs.next()) {
                    parentId = rs.getLong(hdsTools.T_HDSNODE.FATHER_ID);
                    if (bTranslate) {
                        sReturn = ESATools.translate(rs.getString(hdsTools.T_HDSNODE.NAME)) + sSep + sReturn;
                    }
                    else {
                        sReturn = rs.getString(hdsTools.T_HDSNODE.NAME) + sSep + sReturn;
                    }
                    sSep = "/";
                }
                DBUtil.closeRS(rs);

            }
            catch (Exception e) {
                e.printStackTrace();
            }
            finally {
                DBUtil.closeRS(rs);
                DBUtil.close(prfdb);
            }
        }
        ESAFolders fld = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
        node nParent = fld.getNode(rootID, -1, 1);
        String rootName = ESATools.translate(nParent.getLabel());
        int idx = sReturn.lastIndexOf(rootName);
        sReturn = sReturn + "/" + name;
        if (idx < 0) {
            sReturn = rootName + "/" + sReturn;
        }
        return sReturn;
    }

}
