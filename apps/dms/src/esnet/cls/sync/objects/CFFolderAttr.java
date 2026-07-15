package esnet.cls.sync.objects;

import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsTools;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.prf.prfFactory;
import es.cls.prf.prfProfileAPI;
import es.cls.uri.ESURI;
import es.cls.uri.ESURIException;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESPRF;
import es.cls.uri.driver.HDS;
import es.face.hds.ESAFolders.node;
import es.face.record.ESARecord;
import esnet.cls.ESNETService;
import esnet.cls.sync.CFAPI;
import esnet.cls.sync.XmlElements;

public class CFFolderAttr extends CFAttr {

    private String  type;

    private String  dropAction;

    private Boolean canAddFolders;

    private Boolean canAddDocs;

    private String  parentFolderUrl;
    
    private String  defaultDocumentContentType;

    public CFFolderAttr(node folder, hdsNode hdsnode,Boolean bShowHiddenFields) throws Exception {
        ESNETService service = (ESNETService) clsStaticData.getService(serviceList.STR_ESNET);
        String sReplace = service.getESnetReplaceChar();
        strURI = HDS.toURI(hdsTools.getHDSService().getHdsDBName(), folder);
        name = hdsnode.get().getAttr().Name();//folder.getLabel();
        label = ESATools.toWindowLabel(hdsnode.get().getAttr().Name()/*folder.getLabel()*/, null, sReplace, -1);
        url = HDS.toURI(hdsTools.getHDSService().getHdsDBName(), folder);
        parent = String.valueOf(hdsnode.SystAttr().FatherID());
        type = "data";
        dateModified = "";
        dropAction = "doDropHDS";
        canEdit = hdsnode.Rights().writeBit() == 1;
        canDelete = hdsnode.Rights().deleteBit() == 1;
        canAddFolders = hdsnode.Rights().lkNodeBit() == 1;
        canAddDocs = hdsnode.Rights().lkObjectBit() == 1;
        parentFolderUrl = HDS.toURI(hdsTools.getHDSService().getHdsDBName(), true, hdsnode.SystAttr().FatherID());
        sendHiddenFields=bShowHiddenFields;
        long dflDocumentContentType=hdsnode.get().getAttr().DfltAssocType();
        defaultDocumentContentType="";
        if(dflDocumentContentType!=-1){
            CFAPI api = new CFAPI();
            prfProfileAPI prfAPI = api.getProfile(dflDocumentContentType);
            defaultDocumentContentType=String.valueOf(prfAPI.profile().getProfileId()) ;
        }
        long nodetype = hdsnode.get().getAttr().NodeType();
        if (nodetype != -1) {
            prfProfileHDSAPI objHDSProfile = (prfProfileHDSAPI) prfFactory.getProfileServiceAPIInstance(nodetype,
                                                                                                        hdsTools.getHDSService().getServiceName());
            String prfdbname = objHDSProfile.getProfile().profile().getProfileDBName();
            String prfCode = objHDSProfile.getProfile().profile().getProfileCode();

            String uri = hdsnode.get().getAttr().DataURI();
            if (!uri.equals("")) {
                rec = new ESARecord(uri, ESPRF.toURI(prfdbname, prfCode, ""));
                mid = ESPRF.toURI(prfdbname, prfCode, rec.code());
                contentTypeId = String.valueOf(objHDSProfile.getProfile().profile().getProfileId());
                contentTypeName = clsStaticData.transKeyWord(objHDSProfile.getProfile().profile().getProfileLabel(), CurrentESSession.getPreferedUserLanguage());
            }
        }
        else {
            rec = null;
            mid = null;
        }
        hdsNode.closeNodeCnx(hdsnode);
        if (rec != null) {
            getFields();
        }

    }

    public String getDropAction() {
        return dropAction;
    }

    public Boolean getCanAddFolders() {
        return canAddFolders;
    }

    public Boolean getCanAddDocs() {
        return canAddDocs;
    }
    
    public Boolean getCanDelete() {
    	return canDelete;
    }
    
    public Boolean getCanEditRight() {
    	return canEdit;
    }

    public String getType() {
        return type;
    }

    public ESURI getESURI() throws ESURIException {
        return URISolver.resolve(strURI);
    }

    public Long getID() throws NumberFormatException, ESURIException {
        return new Long(getESURI().getPart(HDS.PART_CODE));
    }

    public String getMid() {
        return mid;
    }

    public String getParentFolderURL() {
        return parentFolderUrl;
    }
    public String getDefaultDocumentContentType() {
        return defaultDocumentContentType;
   }
    public Element toESNetJDOM() throws Exception {
        Element eltFolder = super.toESNetJDOM(XmlElements.xmlTags.folder);
        addElement(eltFolder, XmlElements.xmlTags.Mid, getMid());
        addElement(eltFolder, XmlElements.xmlTags.ID, getID());
        addElement(eltFolder, XmlElements.xmlTags.Type, getType());
        addElement(eltFolder, XmlElements.xmlTags.folderCanAddFolder, getCanAddFolders()/*false*/);
        addElement(eltFolder, XmlElements.xmlTags.folderCanAddDocs, getCanAddDocs());
        addElement(eltFolder, XmlElements.xmlTags.folderDropAction, getDropAction());
        addElement(eltFolder, XmlElements.xmlTags.parentFolderURl, getParentFolderURL());
        addElement(eltFolder, XmlElements.xmlTags.dfltDocContentType, getDefaultDocumentContentType());
        addElement(eltFolder, XmlElements.xmlTags.deletedItems, getCanDelete());
        addElement(eltFolder, XmlElements.xmlTags.Delete, getCanDelete());
        addElement(eltFolder, XmlElements.xmlTags.Edit, getCanEdit());
        addElement(eltFolder, XmlElements.xmlTags.fileEditMetaData, getCanEdit());
        return eltFolder;
    }

    public class SystemFolder {
        public String sAction;

        public String sName;

        public SystemFolder(Element eltDropFolder) {
            sAction = eltDropFolder.getAttributeValue("action");
            sName = eltDropFolder.getText();
        }
        
        @Override
        public int hashCode() {
        	//
        	return super.hashCode();
        }
        /*
         * (non-Javadoc)
         * @see java.lang.Object#equals(java.lang.Object)
         */
        @Override
        public boolean equals(Object obj) {
            boolean bret = false;
            if (obj instanceof SystemFolder) {
                SystemFolder comDrop = (SystemFolder) obj;
                bret = (sName.equals(comDrop.sName) && sAction.equals(comDrop.sAction));
            }
            return bret;
        }
        /**
         * 
         * @return jdom element
         */
        public Element toESNetJDOM() {
            ESNETService service = (ESNETService) clsStaticData.getService(serviceList.STR_ESNET);
            String sReplace = service.getESnetReplaceChar();
            Element eltSystemFolder = new Element("SystemFolder");
            addElement(eltSystemFolder, "action", sAction);
            addElement(eltSystemFolder, "name", ESATools.toWindowLabel(sName, null, sReplace, -1));
            return eltSystemFolder;
        }

    }
}
