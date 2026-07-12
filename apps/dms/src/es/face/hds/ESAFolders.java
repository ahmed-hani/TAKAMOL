package es.face.hds;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import org.jdom.CDATA;
import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESACommons;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.search.sql.ESASQL.field;
import es.cls.core.session.CurrentESSession;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsParams;
import es.cls.hds.hdsTools;
import es.cls.hds.HdsTrVw;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.prf.prfFactory;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfTools;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.face.record.ESARecord;

/**
 * <br/>$Revision$
 * <br/>$Date$
 */
public class ESAFolders extends ESACommons {
    public static final class FoldersTags {
        public static final String _CSTPath        = "PATH";
    }

    public static final class JDOMLabels {
        public static final class Tree {
            public static final class Node {
                public static final String _cstNODE     = "NODE";
                public static final String _cstLABEL    = "LABEL";
                public static final String _cstNAME     = "NAME";
                public static final String _cstNODETYPE = "NODETYPE";
                public static final String _cstNODEID   = "NODEID";
                public static final String _cstPRFURI   = "PRFURI";
                public static final String _cstCOLOR    = "COLOR";

                public static final String _cstDeploy   = "deploy";
                public static final String _cstAlone    = "alone";
                public static final String _cstLast     = "last";
                public static final String _cstChildren = "children";
                public static final String _cstExplor   = "explor";
            }
            public static final class Element {
                public static final String _cstELEMENT  = "ELEMENT";
                public static final String _cstLINKID   = "LINKID";
                public static final String _cstNAME     = "NAME";
                public static final String _cstLABEL    = "LABEL";
                public static final String _cstUKVALUE  = "UKVALUE";
                public static final String _cstDBNAME   = "DBNAME";
                public static final String _cstTBNAME   = "TBNAME";
                public static final String _cstURI      = "URI";
                public static final String _cstPRFURI   = "PRFURI";
                public static final String _cstCOLOR    = "COLOR";
            }
        }
    }
    public class node {
        private boolean _bDeploy;
        private boolean _bExplor;
        private node    _parent;
        private String  _sLabel;
        private String  _sName;
        private long    _lId;
        private prfProfileHDSAPI _objPrfHds;
        private String _sPRFURI;
        private String _sColor;

        private long             _lTotalChildren;
        private Vector<node>     _vectNodes;
        private Vector<element>  _vectElements;

        public node(node parent,
                       String sName,
                       long lNodeId,
                       prfProfileHDSAPI profileNode) {
            if (parent != null) {
                this._bDeploy      = false;
            } else {
                this._bDeploy      = true;
            }
            this._bExplor      = false;
            this._parent       = parent;
            this._sName        = sName;
            this._sLabel       = translate(sName);
            this._lId          = lNodeId;
            this._vectNodes = new Vector<node>();
            this._vectElements = new Vector<element>();
            this._lTotalChildren = 0;
            if (profileNode != null) {
                this._objPrfHds = profileNode;
                this._sColor    = this._objPrfHds.getColor();
                try {
                    this._sPRFURI   = this._objPrfHds.getProfile().toURI().toString();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                this._objPrfHds = null;
                this._sPRFURI   = "";
                this._sColor    = "";
            }
        }

        /** set total count of children */
        private void setTotalChildren(long lTotal) {
            this._lTotalChildren = lTotal;
        }

        /** @return get total count of children */
        public long getTotalChildren() {
            return this._lTotalChildren;
        }

        /** @return get node label (translated) */
        public String getLabel()  { return this._sLabel; }

        /** @return get node name (not translated) */
        public String getName()   { return this._sName;  }

        /** @return get node id */
        public long   getId()     { return this._lId;    }

        /** @return get profile URI */
        public String getPRFURI() { return this._sPRFURI; }

        /** @return get color */
        public String getColor()  { return this._sColor; }

        /** @return get parent */
        public node getParent()   { return this._parent; }

        /** set parent node */
        protected void setParent(node nodeParent) {
            this._parent = nodeParent;
        }
        /**
         * @return the _vectNodes
         */
        public Vector<node> getChildrenNodes() {
            return _vectNodes;
        }
        public Vector<element> getChildrenElements() {
            return _vectElements;
        }
        /** set to explor */
        protected void setToExplor() { this._bExplor = true; }
        /** parent node is to deploy */
        protected void setParentToDeploy() {
            if (this._parent != null) {
                this._parent.setToDeploy();
            }
        }
        /** node is to deploy */
        protected void setToDeploy() {
            this._bDeploy = true;
        }
        /**
         * add node child
         * @param objNodeChild node child
         */
        protected void addNodeChild(node objNodeChild) {
            if (!this._vectNodes.contains(objNodeChild)) {
                this._vectNodes.add(objNodeChild);
            }
        }
        /**
         * add element child
         * @param objElementChild element child
         */
        protected void addElementChild(element objElementChild) {
            this._vectElements.add(objElementChild);
        }
        /** get JDOM description of node
         * @return JDOM description 
         */
        public Element toJDOM() {
            Element eltReturn = new Element(JDOMLabels.Tree.Node._cstNODE);
            eltReturn.setAttribute(JDOMLabels.Tree.Node._cstDeploy,
                                   String.valueOf(this._bDeploy));
            eltReturn.setAttribute(JDOMLabels.Tree.Node._cstExplor,
                                   String.valueOf(this._bExplor));
            Element eltLabel, eltName, eltId, eltPrfUri, eltcolor;

            eltLabel  = new Element(JDOMLabels.Tree.Node._cstLABEL);
            eltName   = new Element(JDOMLabels.Tree.Node._cstNAME);
            eltId     = new Element(JDOMLabels.Tree.Node._cstNODEID);
            eltPrfUri = new Element(JDOMLabels.Tree.Node._cstPRFURI);
            eltcolor  = new Element(JDOMLabels.Tree.Node._cstCOLOR);

            eltLabel.addContent(new CDATA(this.getLabel()));
            eltName.addContent(new CDATA(this.getName()));
            eltId.addContent(new CDATA(String.valueOf(this.getId())));
            eltPrfUri.addContent(new CDATA(this.getPRFURI()));
            eltcolor.addContent(new CDATA(this.getColor()));

            eltReturn.addContent(eltLabel);
            eltReturn.addContent(eltName);
            eltReturn.addContent(eltId);
            eltReturn.addContent(eltPrfUri);
            eltReturn.addContent(eltcolor);

            long lMaxChildren = this.getTotalChildren();
            eltReturn.setAttribute(JDOMLabels.Tree.Node._cstChildren, String.valueOf(lMaxChildren));

            int iCount = 0;
            boolean bAlone = (lMaxChildren > 1) ? false : true;
            node objNodeChild;
            Element eltNode;
            for (int i = 0; i < this._vectNodes.size(); i++) {
                iCount++;
                objNodeChild = this._vectNodes.get(i);
                eltNode = objNodeChild.toJDOM();
                eltNode.setAttribute(JDOMLabels.Tree.Node._cstAlone, String.valueOf(bAlone));
                if (iCount == lMaxChildren) {
                    eltNode.setAttribute(JDOMLabels.Tree.Node._cstLast, String.valueOf(true));
                } else {
                    eltNode.setAttribute(JDOMLabels.Tree.Node._cstLast, String.valueOf(false));
                }
                eltReturn.addContent(eltNode);
            }

            element objElementChild;
            Element eltElement;
            for (int i = 0; i < this._vectElements.size(); i++) {
                iCount++;
                objElementChild = this._vectElements.get(i);
                eltElement = objElementChild.toJDOM();
                eltElement.setAttribute(JDOMLabels.Tree.Node._cstAlone, String.valueOf(bAlone));
                if (iCount == lMaxChildren) {
                    eltElement.setAttribute(JDOMLabels.Tree.Node._cstLast, String.valueOf(true));
                } else {
                    eltElement.setAttribute(JDOMLabels.Tree.Node._cstLast, String.valueOf(false));
                }
                eltReturn.addContent(eltElement);
            }
            return eltReturn;
        }
    }
    public class element {
        private node   _parent;
        private long   _lLinkId;
        private String _sName;
        private String _sLabel;
        private long   _lRcdId;
        private prfProfileHDSAPI _objPrfHds;
        private String _sDBName;
        private String _sTBName;
        private String _sURI;
        private String _sPRFURI;
        private String _sColor;

        public element (node parent,
                        long lLinkId,
                        String sName,
                        prfProfileHDSAPI objPrfHds,
                        long lRcdId) {
            this._parent    = parent;
            this._sName     = sName;
            this._lLinkId   = lLinkId;
            this._sLabel    = translate(sName);
            this._lRcdId    = lRcdId;
            this._objPrfHds = objPrfHds;
            this._sDBName   = objPrfHds.getProfile().profile().getProfileDBName();
            this._sTBName   = objPrfHds.profileService().getPrfServTbName();
            this._sURI      = ESDB.toURI(this._sDBName,
                                         this._sTBName,
                                         String.valueOf(lRcdId));
            this._sColor    = this._objPrfHds.getColor();
            try {
                this._sPRFURI = this._objPrfHds.getProfile().toURI().toString();
            } catch (Exception e) {
                e.printStackTrace();
                this._sPRFURI = ESPRF.toURI(this._objPrfHds.getProfile().prfDBName(),
                                            this._objPrfHds.getProfile().profile().getProfileCode(),
                                            null);
            }
        }
        /** @return get element name (not translated) */
        public String getName()   { return this._sName;   }
        /** @return get element link identifier */
        public long getLinkId()   { return this._lLinkId;   }
        /** @return get element label (translate) */
        public String getLabel()  { return this._sLabel;  }
        /** @return get record unique key value */
        public long   getRcdId()  { return this._lRcdId;  }
        /** @return get record db name */
        public String getDBName() { return this._sDBName; }
        /** @return get record table name */
        public String getTBName() { return this._sTBName; }
        /** @return get record ESDB URI */
        public String getURI()    { return this._sURI;    }
        /** @return get profile URI */
        public String getPRFURI() { return this._sPRFURI; }
        /** @return get color */
        public String getColor()  { return this._sColor;  }
        /** @return get parent */
        public node getParent()   { return this._parent; }
        /** parent node is to deploy */
        protected void setParentToDeploy() {
            if (this._parent != null) {
                this._parent.setToDeploy();
            }
        }
        /** @return get JDOM description of element */
        public Element toJDOM () {
            Element eltReturn = new Element(JDOMLabels.Tree.Element._cstELEMENT);
            Element eltLinkId,eltName,eltLabel,eltUkValue,eltDBname,eltTBName,eltURI,eltPRFURI,eltColor;
            eltLinkId  = new Element(JDOMLabels.Tree.Element._cstLINKID);
            eltName    = new Element(JDOMLabels.Tree.Element._cstNAME);
            eltLabel   = new Element(JDOMLabels.Tree.Element._cstLABEL);
            eltUkValue = new Element(JDOMLabels.Tree.Element._cstUKVALUE);
            eltDBname  = new Element(JDOMLabels.Tree.Element._cstDBNAME);
            eltTBName  = new Element(JDOMLabels.Tree.Element._cstTBNAME);
            eltURI     = new Element(JDOMLabels.Tree.Element._cstURI);
            eltPRFURI  = new Element(JDOMLabels.Tree.Element._cstPRFURI);
            eltColor   = new Element(JDOMLabels.Tree.Element._cstCOLOR);

            eltLinkId.addContent(new CDATA(String.valueOf(this.getLinkId())));
            eltName.addContent(new CDATA(this.getName()));
            eltLabel.addContent(new CDATA(this.getLabel()));
            eltUkValue.addContent(new CDATA(String.valueOf(this.getRcdId())));
            eltDBname.addContent(new CDATA(this.getDBName()));
            eltTBName.addContent(new CDATA(this.getTBName()));
            eltURI.addContent(new CDATA(this.getURI()));
            eltPRFURI.addContent(new CDATA(this.getPRFURI()));
            eltColor.addContent(new CDATA(this.getColor()));

            eltReturn.addContent(eltLinkId);
            eltReturn.addContent(eltName);
            eltReturn.addContent(eltLabel);
            eltReturn.addContent(eltUkValue);
            eltReturn.addContent(eltDBname);
            eltReturn.addContent(eltTBName);
            eltReturn.addContent(eltURI);
            eltReturn.addContent(eltPRFURI);
            eltReturn.addContent(eltColor);
            return eltReturn;
        }
    }

    /** HDS db name */
    private String _sHdsDBName;
    /** HDS parameters manager */
    private hdsParams _hdsParamsObj;
    /** Nodes Profiles */
    private HashMap<Object, prfProfileHDSAPI> _hshNodesProfiles;
    /** Elements Profiles */
    private HashMap<Object, prfProfileHDSAPI> _hshElementsProfiles;
    /**  */
    private String  _sNodeClauseRight;
    private List<DBUtil.Field> vNodeFieldsWhere;
    /**  */
    private String  _sElementClauseRight;
    private List<DBUtil.Field> vEltFieldsWhere;
    /** User code */
    private String  _sUserCode;
    /** Root node identifier */
    private long    _lRootID;
    /** node cache */
    private HashMap<String, node>             _hsh_nodes;

    public ESAFolders(String sHdsDBName) {
        super();
        if (sHdsDBName == null || sHdsDBName.length() == 0) {
            _sHdsDBName = hdsTools.getHDSService().getHdsDBName();
        } else {
            _sHdsDBName = sHdsDBName;
        }
        this._hdsParamsObj        = new hdsParams(this._sHdsDBName);
        this._hshNodesProfiles = new HashMap<Object, prfProfileHDSAPI>();
        this._hshElementsProfiles = new HashMap<Object, prfProfileHDSAPI>();
        this._hsh_nodes = new HashMap<String, node>();
        this._sNodeClauseRight    = null;
        this._sElementClauseRight = null;
        this.vNodeFieldsWhere = new Vector<DBUtil.Field>();
        this.vEltFieldsWhere = new Vector<DBUtil.Field>();
        this._sUserCode           = CurrentESSession.getUserCode();
        this._lRootID             = -1;
    }
    /**
     * get User Code
     * @return User code
     */
    protected String getUserCode() { return this._sUserCode; }
    /**
     * get HDS Database name
     * @return Database name
     */
    protected String getHDSDBName() { return this._sHdsDBName; }
    /**
     * get HDS Root node identifier
     * @return identifier
     */
    public long getRootID() {
        if (this._lRootID == -1) {
            this._lRootID = hdsTools.getRootId(getHDSDBName());
        }
        return this._lRootID;
    }
    protected String getNodeClauseRight() {
        return getNodeClauseRight(new Vector<DBUtil.Field>());
    }

    protected String getNodeClauseRight(List<DBUtil.Field> vFieldsWhere) {
        if (this._sNodeClauseRight == null) {
            this._sNodeClauseRight = hdsTools.getNodeClauseRightDI(getUserCode(), this.vNodeFieldsWhere);
        }
        if (vFieldsWhere.isEmpty()) {
            vFieldsWhere.addAll(this.vNodeFieldsWhere);
        }
        return this._sNodeClauseRight;
    }

    /**
     * @deprecated use same function with a list as an argument
     * @param vFieldsWhere
     * @return
     */
    protected String getNodeClauseRight(Vector<DBUtil.Field> vFieldsWhere) {
        if (this._sNodeClauseRight == null) {
            this._sNodeClauseRight = hdsTools.getNodeClauseRightDI(getUserCode(), this.vNodeFieldsWhere);
        }
        if (vFieldsWhere.isEmpty()) {
            vFieldsWhere.addAll(this.vNodeFieldsWhere);
        }
        return this._sNodeClauseRight;
    }

    protected String getElementClauseRight(List<DBUtil.Field> vFieldsWhere) {
        if (this._sElementClauseRight == null) {
            this._sElementClauseRight = hdsTools.getObjectClauseRightDI(getUserCode(), this.vEltFieldsWhere);
        }
        if (vFieldsWhere.isEmpty()) {
            vFieldsWhere.addAll(this.vEltFieldsWhere);
        }
        return this._sElementClauseRight;
    }

    /**
     * get JDOM node tree
     * @param lNodeId root node identifier
     * @param lMaxCount max children
     * @param lMaxLevel max deep level
     * @return JDOM Element
     *   <XMP>
     *     <root>
     *       <information>
     *         <command>Node</command>
     *         <arguments>
     *           <argument>
     *             <name>MaxLevel</name>
     *             <value>5</value>
     *           </argument>
     *           <argument>
     *             <name>MaxCount</name>
     *             <value>100</value>
     *           </argument>
     *           <argument>
     *             <name>NodeId</name>
     *             <value>70</value>
     *           </argument>
     *         </arguments>
     *         <return>true</return>
     *         <message/>
     *       </information>
     *       <NODE deploy="true/false" explor="true/false" children="...">
     *         <LABEL></LABEL>
     *         <NAME></NAME>
     *         <NODEID></NODEID>
     *         <PRFURI></PRFURI>
     *         <COLOR/>
     *         <NODE deploy="true/false" explor="true/false" children="..." alone="true/false" last="true/false">
     *           <LABEL></LABEL>
     *           <NAME></NAME>
     *           <NODEID></NODEID>
     *           <PRFURI/>
     *           <COLOR/>
     *         </NODE>
     *         <ELEMENT alone="true/false" last="true/false">
     *           <LINKID></LINKID>
     *           <NAME></NAME>
     *           <LABEL></LABEL>
     *           <UKVALUE></UKVALUE>
     *           <DBNAME></DBNAME>
     *           <TBNAME></TBNAME>
     *           <URI></URI>
     *           <PRFURI></PRFURI>
     *           <COLOR/>
     *         </ELEMENT>
     *         ...
     *       </NODE>
     *     </root>
     *   </XMP>
     * @see es.test.hds.HdsFacesTest#notestNodeTree()
     */
    public Element JDOMNode(long lNodeId, long lMaxCount, long lMaxLevel) {
        Element eltReturn  = getRoot();
        HashMap<String, String> hshmParams = new HashMap<String, String>();
        hshmParams.put("HdsDBName", this._sHdsDBName);
        hshmParams.put("NodeId",    String.valueOf(lNodeId));
        hshmParams.put("MaxCount",  String.valueOf(lMaxCount));
        hshmParams.put("MaxLevel",  String.valueOf(lMaxLevel));

        node objNode = getNode(lNodeId, lMaxCount,lMaxLevel);
        if (objNode != null) {
            eltReturn.addContent(objNode.toJDOM());
            eltReturn.addContent(formatRes("Node",hshmParams,true,null,""));
        } else {
            eltReturn.addContent(formatRes("Node",hshmParams,false,null,""));
        }
        return eltReturn;
    }
    /**
     * get node tree
     * @param lNodeIdArg root node identifier
     * @param lMaxCount max number of nodes or elements
     * @param lMaxLevel max deep level
     * @return node tree
     */
    public node getNode(long lNodeIdArg, long lMaxCount, long lMaxLevel) {
        return getNode(lNodeIdArg, lMaxCount, lMaxLevel, null);
    }

    /**
     * get node from cache
     * @param parent parent node
     * @param sName node name
     * @param lNodeId node identifier
     * @param profileNode node profile
     * @return node
     */
    protected node getnode(node parent,
                           String sName,
                           long lNodeId,
                           prfProfileHDSAPI profileNode,
                           boolean bUseCache) {
        node nodeReturn;
        String sKey = String.valueOf(lNodeId);
        if (bUseCache && this._hsh_nodes.containsKey(sKey)) {
            nodeReturn = this._hsh_nodes.get(sKey);
        } else {
            nodeReturn = new node(parent,sName,lNodeId,profileNode);
            if (bUseCache) {
                this._hsh_nodes.put(sKey,nodeReturn);
            }
        }
        return nodeReturn;
    }
    /**
     * get profile node
     * @param lNodeType node type identifier
     * @return profile
     */
    protected prfProfileHDSAPI getNodeProfile(long lNodeType) {
        String sKey = String.valueOf(lNodeType);
        prfProfileHDSAPI prfReturn = null;
        if (this._hshNodesProfiles.containsKey(sKey)) {
            prfReturn = this._hshNodesProfiles.get(sKey);
        } else {
            if (lNodeType != -1) {
                try {
                    prfReturn = (prfProfileHDSAPI)
                    prfFactory.getProfileServiceAPIInstance(lNodeType,
                                                            hdsTools.getHDSService().getServiceName());
                    this._hshNodesProfiles.put(sKey,prfReturn);
                    this._hshNodesProfiles.put(prfReturn.getProfile().toURI(),prfReturn);
                } catch (Exception e) {
                    e.printStackTrace();
                    this._hshNodesProfiles.put(sKey,null);
                }
            } else {
                this._hshNodesProfiles.put(sKey,null);
            }
        }
        return prfReturn;
    }
    /**
     * get profile node
     * @param esprfNodeType Node type URI profile
     * @return Hds profile
     */
    protected prfProfileHDSAPI getNodeProfile(ESPRF esprfNodeType) {
        prfProfileHDSAPI prfReturn = null;
        if (esprfNodeType != null) {
            if (this._hshNodesProfiles.containsKey(esprfNodeType)) {
                prfReturn = this._hshNodesProfiles.get(esprfNodeType);
            } else {
                try {
                    prfReturn = (prfProfileHDSAPI)
                    prfFactory.getProfileServiceAPIInstance(esprfNodeType.getPart(ESPRF.PART_PRFDBNAME),
                                                            hdsTools.getHDSService().getServiceName(),
                                                            esprfNodeType.getPart(ESPRF.PART_PRFCODE));
                    String sKey = String.valueOf(prfReturn.profileService().getId());
                    this._hshNodesProfiles.put(sKey,prfReturn);
                    this._hshNodesProfiles.put(esprfNodeType,prfReturn);
                } catch (Exception e) {
                    e.printStackTrace();
                    this._hshNodesProfiles.put(esprfNodeType,null);
                }
            }
        }
        return prfReturn;
    }
    /**
     * get profile element
     * @param sSysPrfDBName system profile DBname
     * @param sPrfCode Profile code
     * @return profile
     */
    protected prfProfileHDSAPI getElementProfile(String sSysPrfDBName,
                                                 String sPrfCode) {
        String sKey = super.connMgrId+"."+sSysPrfDBName+"."+sPrfCode;
        prfProfileHDSAPI prfReturn = null;
        if (this._hshElementsProfiles.containsKey(sKey)) {
            prfReturn = this._hshElementsProfiles.get(sKey);
        } else {
            try {
                prfReturn = (prfProfileHDSAPI)
                prfFactory.getProfileServiceAPIInstance(sSysPrfDBName,
                                                        hdsTools.getHDSService().getServiceName(),
                                                        sPrfCode);
                this._hshElementsProfiles.put(sKey,prfReturn);
            } catch (Exception e) {
                e.printStackTrace();
                this._hshElementsProfiles.put(sKey,null);
            }
        }
        return prfReturn;
    }
    /**
     * get JDOM node path
     * @param lNodeId node identifier
     * @return JDOM Element
     *  <XMP>
     *    <root>
     *      <information>
     *        <command>NodePath</command>
     *        <arguments>
     *          <argument>
     *            <name>NodeId</name>
     *            <value>70</value>
     *          </argument>
     *        </arguments>
     *        <return>true</return>
     *        <message/>
     *      </information>
     *      <PATH>
     *        <NODE deploy="true/false" explor="true/false" children="1">
     *          <LABEL>Racine</LABEL>
     *          <NAME>Root</NAME>
     *          <NODEID>0</NODEID>
     *          <PRFURI/>
     *          <COLOR/>
     *          <NODE deploy="true/false" explor="true/false" children="1" alone="true/false" last="true/false">
     *            <LABEL>Projets</LABEL>
     *            <NAME>Projets</NAME>
     *            <NODEID>1</NODEID>
     *            <PRFURI/>
     *            <COLOR/>
     *            <NODE deploy="true/false" explor="true/false" children="1" alone="true/false" last="true/false">
     *              <LABEL></LABEL>
     *              <NAME></NAME>
     *              <NODEID></NODEID>
     *              <PRFURI/>
     *              <COLOR/>
     *              <NODE deploy="true/false" explor="true/false" children="1" alone="true/false" last="true/false">
     *                <LABEL></LABEL>
     *                <NAME></NAME>
     *                <NODEID></NODEID>
     *                <PRFURI></PRFURI>
     *                <COLOR/>
     *                <NODE deploy="true/false" explor="true/false" children="0" alone="true/false" last="true/false">
     *                  <LABEL></LABEL>
     *                  <NAME></NAME>
     *                  <NODEID></NODEID>
     *                  <PRFURI></PRFURI>
     *                  <COLOR/>
     *                </NODE>
     *              </NODE>
     *            </NODE>
     *          </NODE>
     *        </NODE>
     *      </PATH>
     *    </root>
     *  </XMP>
     * @see es.test.hds.HdsFacesTest#notestNodePathFromRoot()
     */
    public Element JDOMNodePath(long lNodeId) {
        Element eltReturn  = getRoot();
        Element eltPath  = new Element(FoldersTags._CSTPath);
        HashMap<String, String> hshmParams = new HashMap<String, String>();
        hshmParams.put("HdsDBName", this._sHdsDBName);
        hshmParams.put("NodeId",    String.valueOf(lNodeId));

        node objNode = getNodePath(lNodeId);
        if (objNode != null) {
            eltPath.addContent(objNode.toJDOM());
            eltReturn.addContent(eltPath);
            eltReturn.addContent(formatRes("NodePath",hshmParams,true,null,""));
        } else {
            eltReturn.addContent(formatRes("NodePath",hshmParams,false,null,""));
        }
        return eltReturn;
    }
    /**
     * get node path
     * @param lNodeId node identifier
     * @return node path
     */
    public node getNodePath(long lNodeId) {
        return getNodePath(lNodeId,false,null,false);
    }
    /**
     * get node path
     * @param lNodeId node identifier
     * @param bLookForNodeType look for a node type
     * @param objProfileNode Node profile or null
     * @param bCache Use cache
     * @return parent node
     */
    protected node getNodePath(long lNodeId,
                               boolean bLookForNodeType,
                               prfProfileHDSAPI objProfileNode,
                               boolean bCache) {
        node objNode = null;
        node nodeReturn = null;
        objNode = getNodePathRec(lNodeId,bLookForNodeType,objProfileNode,bCache);
        if (objNode != null) {
            nodeReturn = objNode;
            while (nodeReturn.getParent() != null) {
                nodeReturn = nodeReturn.getParent();
            }
        }
        return nodeReturn;
    }
    /**
     * get node tree
     * @param lNodeIdArg root node identifier
     * @param lMaxCount max number of nodes or elements
     * @param lMaxLevel max deep level
     * @param sObjectURIToMark Element URI (esdb:///)
     * @return node tree
     */
    protected node getNode(long lNodeIdArg, long lMaxCount, long lMaxLevel, String sObjectURIToMark) {
        node objNode = null;
        DBUtil dbHds = null;
        hdsNode node = null;

        long lNodeId = lNodeIdArg;
        if (lNodeId == -1) {
            lNodeId = getRootID();
        }
        boolean bDfltRight           = _hdsParamsObj.getDefaultRight(getUserCode());//true;//
        String sNodeFieldNameSort    = hdsTools.T_HDSNODE.TableName
                                     + "."
                                     + hdsTools.T_HDSNODE.NAME;
        String sElementFieldNameSort = hdsTools.T_HDSDATALST.TableName
                                     + "."
                                     + hdsTools.T_HDSDATALST.NAME;
        int    iBegRights            = hdsTools.getSQLQryNodesChildrenRightsIndice(this._hdsParamsObj);//10
        boolean bRightUnion          = _hdsParamsObj.getIncRight();//true
        try {
            dbHds = new DBUtil(getHDSDBName());
            Vector<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
            node = new hdsNode(lNodeId,getHDSDBName(),getUserCode(),getNodeClauseRight(vFieldsWhere));
            if (node._bIsLoad && node.Rights().Read()) {
                objNode = getnode(null,
                                  node.SystAttr().Name(),
                                  node.SystAttr().NodeID(),
                                  getNodeProfile(node.SystAttr().NodeType()),
                                  true);
                hdsNode.closeNodeCnx(node);
                objNode.setToDeploy();
                getNodeChildrenRec(dbHds,
                                   objNode,
                                   bDfltRight,
                                   bRightUnion,
                                   sNodeFieldNameSort,
                                   sElementFieldNameSort,
                                   iBegRights,
                                   lMaxCount,
                                   lMaxLevel,
                                   sObjectURIToMark,
                                   vFieldsWhere);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            hdsNode.closeNodeCnx(node);
            DBUtil.close(dbHds);
        }
        return objNode;
    }
    /**
     * get children
     * @param dbHds db HDs cnx
     * @param objNodeParent node parent
     * @param bDfltRight default right value
     * @param bRightUnion
     * @param sNodeFieldNameSort Node field name sort
     * @param sElementFieldNameSort Element field name sort
     * @param iBegRights indice of first right field
     * @param lMaxCount max number of nodes or elements
     * @param lMaxLevel max deep level
     * @param sObjectURIToMark Element URI (esdb:///)
     * @return max number of nodes or elements
     */
    protected long getNodeChildrenRec(DBUtil dbHds,
                                      node objNodeParent,
                                      boolean bDfltRight,
                                      boolean bRightUnion,
                                      String sNodeFieldNameSort,
                                      String sElementFieldNameSort,
                                      int iBegRights,
                                      long lMaxCount,
                                      long lMaxLevel,
                                      String sObjectURIToMark,
                                      Vector<DBUtil.Field> vFieldsWhere) {

        long lReturn = 0;
        if (lMaxLevel > 0 ) {
            lMaxLevel--;
            lReturn = getChildrenNodes(dbHds,
                                       objNodeParent,
                                       bDfltRight,
                                       bRightUnion,
                                       sNodeFieldNameSort,
                                       iBegRights,
                                       lMaxCount,
                                       vFieldsWhere);
            lReturn = getChildrenElements(dbHds,
                                          objNodeParent,
                                          bDfltRight,
                                          sElementFieldNameSort,
                                          bRightUnion,
                                          lReturn,
                                          sObjectURIToMark);
            objNodeParent.setTotalChildren(objNodeParent._vectNodes.size() + objNodeParent._vectElements.size());
            node objNodeBcl;
            for (int i = 0; i < objNodeParent._vectNodes.size();i++) {
                objNodeBcl = objNodeParent._vectNodes.get(i);
                getNodeChildrenRec(dbHds,
                                   objNodeBcl,
                                   bDfltRight,
                                   bRightUnion,
                                   sNodeFieldNameSort,
                                   sElementFieldNameSort,
                                   iBegRights,
                                   lReturn,
                                   lMaxLevel,
                                   sObjectURIToMark,
                                   vFieldsWhere);
            }
        } else {
            // get children count
            long lCount = getChildrenNodesCount(dbHds,
                                                objNodeParent,
                                                bDfltRight,
                                                sNodeFieldNameSort,
                                                vFieldsWhere);
            lCount += getChildrenElementsCount(dbHds,
                                               objNodeParent,
                                               bDfltRight,
                                               sElementFieldNameSort,
                                               vFieldsWhere);
            objNodeParent.setTotalChildren(lCount);
            objNodeParent.setToExplor();
        }
        return lReturn;
    }
    protected long getChildrenElementsCount(
			            DBUtil dbHds,
			            node objNodeParent,
			            boolean bDfltRight,
			            String sFieldNameSort,
			            List<DBUtil.Field> lFieldsWhere) {
		long lReturn = 0;
		
		ResultSet rs = null;
		List<DBUtil.Field> lFieldsNewWhere = new ArrayList<DBUtil.Field>();
		String sSql = hdsTools.getSQLQryElementsChildren(objNodeParent.getId(),
		                         bDfltRight,
		                         true,
		                         sFieldNameSort,
		                         null,
		                         getElementClauseRight(lFieldsWhere),
		                         lFieldsNewWhere);
		lFieldsNewWhere.addAll(lFieldsWhere);
		try {
		rs = dbHds.execQueryPrepareStatement(hdsTools.T_HDSDATALST.TableName, sSql, lFieldsNewWhere,ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
		if (rs != null && rs.last()) {
		lReturn = rs.getRow();
		}
		}
		catch (Exception e) {
		e.printStackTrace();
		}
		finally {
		DBUtil.closeRS(rs);
		}
		return lReturn;
	}
    /**
     * @deprecated use same function with List as an argument instead of vectors
     * @param dbHds
     * @param objNodeParent
     * @param bDfltRight
     * @param sFieldNameSort
     * @param vFieldsWhere
     * @return
     */
    protected long getChildrenElementsCount(
                                            DBUtil dbHds,
                                            node objNodeParent,
                                            boolean bDfltRight,
                                            String sFieldNameSort,
                                            Vector<DBUtil.Field> vFieldsWhere) {
        long lReturn = 0;

        ResultSet rs = null;
        Vector<DBUtil.Field> vFieldsNewWhere = new Vector<DBUtil.Field>();
        String sSql = hdsTools.getSQLQryElementsChildren(objNodeParent.getId(),
                                                         bDfltRight,
                                                         true,
                                                         sFieldNameSort,
                                                         null,
                                                         getElementClauseRight(vFieldsWhere),
                                                         vFieldsNewWhere);
        vFieldsNewWhere.addAll(vFieldsWhere);
        try {
            rs = dbHds.execQueryPrepareStatement(hdsTools.T_HDSDATALST.TableName, sSql, vFieldsNewWhere,ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            if (rs != null && rs.last()) {
                lReturn = rs.getRow();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.closeRS(rs);
        }
        return lReturn;
    }

    /**
     * get children elements
     * @param dbHds db HDS cnx
     * @param objNodeParent node parent
     * @param bDfltRight  default right value
     * @param sFieldNameSort  field name sort
     * @param bRightUnion
     * @param lMaxCount  max number of nodes or elements
     * @param sElementURIToMark Element URI (esdb:///)
     * @return  max number of nodes or elements
     */
    protected long getChildrenElements(DBUtil dbHds,
                                       node objNodeParent,
                                       boolean bDfltRight,
                                       String sFieldNameSort,
                                       boolean bRightUnion,
                                       long lMaxCount,
                                       String sElementURIToMark) {
        long lReturn = lMaxCount;
        List<DBUtil.Field> lFieldsWhere = new ArrayList<DBUtil.Field>();
        List<DBUtil.Field> lFieldsNewWhere = new ArrayList<DBUtil.Field>();
        ResultSet rs = null;
        String sSql = hdsTools.getSQLQryElementsChildren(objNodeParent.getId(),
                                                         bDfltRight,
                                                         true,
                                                         sFieldNameSort,
                                                         null,
                                                         getElementClauseRight(lFieldsWhere),
                                                         lFieldsNewWhere);
        lFieldsNewWhere.addAll(lFieldsWhere);
        try {
            rs = dbHds.execQueryPrepareStatement(hdsTools.T_HDSDATALST.TableName, sSql, lFieldsNewWhere);
            if (rs != null) {
                String sLinkName, sDBName, sCode;
                element objElement;
                long lLinkID, lLinkIDOld, lCountDkey, lRead, lRcdId;
                boolean bRead;
                lLinkID = -1;
                lLinkIDOld = -1;
                while (rs.next() && (lReturn == -1 || --lReturn > 0)) {
                    lLinkID = rs.getLong(hdsTools.T_HDSDATALST.DKEY);
                    int iBegRights = hdsTools.getSQLQryElementsChildrenRightsIndice();
                    if (lLinkID != lLinkIDOld) {
                        lLinkIDOld = lLinkID;
                        sLinkName  = rs.getString(hdsTools.T_HDSDATALST.NAME);
                        lCountDkey = rs.getLong("DKEYCOUNT");
                        lRcdId     = rs.getLong(hdsTools.T_HDSDATALST.OBJ_DKEY);
                        sDBName    = rs.getString(hdsTools.T_HDSDATALST.SRVPRFDB);
                        sCode      = rs.getString(hdsTools.T_HDSDATALST.PRFCODE );
                        lRead = rs.getLong(iBegRights);
                        if (bRightUnion) {
                            bRead = (lRead > 0 ? true : false);
                        } else {
                            bRead = (lRead == lCountDkey ? true : false);
                        }
                        if (bRead) {
                            prfProfileHDSAPI objPrfHds = getElementProfile(sDBName,sCode);
                            if (hdsTools.verifFilteredRcd(dbHds,sDBName, objPrfHds.getProfileServiceTBName(), String.valueOf(lRcdId), null, null)) {
                                objElement = new element(objNodeParent,
                                                         lLinkID,
                                                         sLinkName,
                                                         objPrfHds,
                                                         lRcdId);
                                objNodeParent.addElementChild(objElement);
                                if (sElementURIToMark != null && objElement.getURI().equals(sElementURIToMark)) {
                                    setParentsToDeploy(objElement);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rs);
        }
        return lReturn;
    }
    /**
     * get element's fathers and set them to deploy
     * @param objElement element
     */
    protected void setParentsToDeploy(element objElement) {
        node objNodeParent = objElement.getParent();
        while (objNodeParent != null) {
            objNodeParent.setToDeploy();
            objNodeParent = objNodeParent.getParent();
        }
    }

    protected long getChildrenNodesCount(
                                         DBUtil dbHds,
                                         node objNodeParent,
                                         boolean bDfltRight,
                                         String sFieldNameSort,
                                         Vector<DBUtil.Field> vFieldsWhere) {
        long lReturn = 0;
        ResultSet rs = null;
        Vector<DBUtil.Field> vFieldsNewWhere = new Vector<DBUtil.Field>();
        String sSql = hdsTools.getSQLQryNodesChildren(this._hdsParamsObj,
                                                      objNodeParent.getId(),
                                                      false,
                                                      bDfltRight,
                                                      true,
                                                      sFieldNameSort,
                                                      getNodeClauseRight(vFieldsWhere),
                                                      vFieldsNewWhere);
        vFieldsNewWhere.addAll(vFieldsWhere);
        try {
            rs = dbHds.execQueryPrepareStatement(hdsTools.T_HDSNODE.TableName, sSql, vFieldsNewWhere,ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            if (rs != null && rs.last()) {
                lReturn = rs.getRow();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.closeRS(rs);
        }
        return lReturn;
    }

    /**
     * get children nodes
     * @param dbHds db HDS cnx
     * @param objNodeParent node parent
     * @param bDfltRight default right value
     * @param bRightUnion
     * @param sFieldNameSort field name sort
     * @param iBegRights indice of first right field
     * @param lMaxCount max number of nodes or elements
     * @return max number of nodes or elements
     */
    protected long getChildrenNodes(DBUtil dbHds,
    		node objNodeParent,
    		boolean bDfltRight,
    		boolean bRightUnion,
    		String sFieldNameSort,
    		int iBegRights,
    		long lMaxCount,
    		List<DBUtil.Field> lFieldsWhere) {
    	long lReturn = lMaxCount;
    	ResultSet rs = null;
    	List<DBUtil.Field> LFieldsNewWhere = new ArrayList<DBUtil.Field>();
    	String sSql = hdsTools.getSQLQryNodesChildren(this._hdsParamsObj,
    			objNodeParent.getId(),
    			false,
    			bDfltRight,
    			true,
    			sFieldNameSort,
    			getNodeClauseRight(lFieldsWhere),
    			LFieldsNewWhere);
    	LFieldsNewWhere.addAll(lFieldsWhere);
    	try {
    		rs = dbHds.execQueryPrepareStatement(hdsTools.T_HDSNODE.TableName, sSql, LFieldsNewWhere);
    		if (rs != null) {
    			node objNode = null;
    			long lCountDkey, lRead;
    			long lNodeID, lNodeIDOld, lNodeType;
    			boolean bRead;
    			String sNodeName;
    			
    			lNodeID = -1;
    			lNodeIDOld = -1;
    			while (rs.next() && (lReturn == -1 || --lReturn > 0)) {
    				lCountDkey = rs.getLong(1);
    				if (lCountDkey > 0 || lCountDkey == -1) {
    					lNodeID = rs.getLong(hdsTools.T_HDSNODE.DKEY);
    					if (lNodeIDOld != lNodeID) {
    						lNodeIDOld = lNodeID;
    						lRead      = rs.getLong(iBegRights);
    						sNodeName  = rs.getString(hdsTools.T_HDSNODE.NAME);
    						lNodeType  = rs.getLong(hdsTools.T_HDSNODE.NODE_TYPE);
    						if (bRightUnion) {
    							bRead = (lRead > 0 ? true : false);
    						} else {
    							bRead = (lRead == lCountDkey ? true : false);
    						}
    						if (bRead) {
    							objNode = getnode(objNodeParent,
    									sNodeName,
    									lNodeID,
    									getNodeProfile(lNodeType),
    									true);
    							objNodeParent.addNodeChild(objNode);
    						}
    					}
    				}
    			}
    		}
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally {
    		DBUtil.closeRS(rs);
    	}
    	return lReturn;
    }
    /**
     * get children nodes
     * @param dbHds db HDS cnx
     * @param objNodeParent node parent
     * @param bDfltRight default right value
     * @param bRightUnion
     * @param sFieldNameSort field name sort
     * @param iBegRights indice of first right field
     * @param lMaxCount max number of nodes or elements
     * @deprecated use the same method with a List as an argument instead of a Vector
     * @return max number of nodes or elements
     */
    protected long getChildrenNodes(DBUtil dbHds,
                                    node objNodeParent,
                                    boolean bDfltRight,
                                    boolean bRightUnion,
                                    String sFieldNameSort,
                                    int iBegRights,
                                    long lMaxCount,
                                    Vector<DBUtil.Field> vFieldsWhere) {
        long lReturn = lMaxCount;
        ResultSet rs = null;
        Vector<DBUtil.Field> vFieldsNewWhere = new Vector<DBUtil.Field>();
        String sSql = hdsTools.getSQLQryNodesChildren(this._hdsParamsObj,
                                                      objNodeParent.getId(),
                                                      false,
                                                      bDfltRight,
                                                      true,
                                                      sFieldNameSort,
                                                      getNodeClauseRight(vFieldsWhere),
                                                      vFieldsNewWhere);
        vFieldsNewWhere.addAll(vFieldsWhere);
        try {
            rs = dbHds.execQueryPrepareStatement(hdsTools.T_HDSNODE.TableName, sSql, vFieldsNewWhere);
            if (rs != null) {
                node objNode = null;
                long lCountDkey, lRead;
                long lNodeID, lNodeIDOld, lNodeType;
                boolean bRead;
                String sNodeName;

                lNodeID = -1;
                lNodeIDOld = -1;
                while (rs.next() && (lReturn == -1 || --lReturn > 0)) {
                    lCountDkey = rs.getLong(1);
                    if (lCountDkey > 0 || lCountDkey == -1) {
                        lNodeID = rs.getLong(hdsTools.T_HDSNODE.DKEY);
                        if (lNodeIDOld != lNodeID) {
                            lNodeIDOld = lNodeID;
                            lRead      = rs.getLong(iBegRights);
                            sNodeName  = rs.getString(hdsTools.T_HDSNODE.NAME);
                            lNodeType  = rs.getLong(hdsTools.T_HDSNODE.NODE_TYPE);
                            if (bRightUnion) {
                                bRead = (lRead > 0 ? true : false);
                            } else {
                                bRead = (lRead == lCountDkey ? true : false);
                            }
                            if (bRead) {
                                objNode = getnode(objNodeParent,
                                                  sNodeName,
                                                  lNodeID,
                                                  getNodeProfile(lNodeType),
                                                  true);
                                objNodeParent.addNodeChild(objNode);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rs);
        }
        return lReturn;
    }
    /**
     * get node path
     * @param lNodeId node identifier
     * @param bLookForNodeType look for a node type
     * @param objProfileNode Node profile or null
     * @param bCache Use cache
     * @return parent node
     */
    protected node getNodePathRec(long lNodeId,
                                  boolean bLookForNodeType,
                                  prfProfileHDSAPI objProfileNode,
                                  boolean bCache) {
        node nodeReturn = null;
        hdsNode node = null;
        boolean bContinue = true;
        if (lNodeId != -1 && lNodeId != getRootID()) {
            long lParentId = -1;
            try {
                node = new hdsNode(lNodeId,
                                   getHDSDBName(),
                                   this._sUserCode,
                                   getNodeClauseRight());
                if (node._bIsLoad && node.Rights().Read()) {
                    nodeReturn = getnode(null,
                                         node.SystAttr().Name(),
                                         node.SystAttr().NodeID(),
                                         getNodeProfile(node.SystAttr().NodeType()),
                                         bCache);
                    lParentId = node.get().getAttr().FatherID();
                    // look for a node type
                    if (bLookForNodeType) {
                        // if a specifif node type
                        if (objProfileNode != null) {
                            // verify noed type
                            if (objProfileNode.profileService().getId() == node.SystAttr().NodeType()) {
                                bContinue = false;
                            }
                        } else {
                            // if no specific node type, all are valids
                            if (node.SystAttr().NodeType() != -1) {
                                bContinue = false;

                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                hdsNode.closeNodeCnx(node);
            }
            if (bContinue) {
                node nodeParent = getNodePathRec(lParentId,bLookForNodeType,objProfileNode,bCache);
                nodeReturn.setParent(nodeParent);
                nodeParent.addNodeChild(nodeReturn);
            }
        } else {
            try {
                node = new hdsNode(getRootID(),
                                   getHDSDBName(),
                                   this._sUserCode,
                                   getNodeClauseRight());
                nodeReturn = getnode(null,
                                     node.SystAttr().Name(),
                                     node.SystAttr().NodeID(),
                                     getNodeProfile(node.SystAttr().NodeType()),
                                     bCache);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                hdsNode.closeNodeCnx(node);
            }
        }
        return nodeReturn;
    }
    /**
     * get object in deployed tree
     * @param sObjectURI esdb element URI
     * @param sObjectPrfURI Element profile URI
     * @param sPrfURIParentNode Node Root profile URI
     * @return JDOM description
     *   <XMP>
     *     <root>
     *       <information>
     *         <command>objectInTree</command>
     *         <arguments>
     *           <argument>
     *             <name>ObjectURI</name>
     *             <value></value>
     *           </argument>
     *           <argument>
     *             <name>ObjectPrfURI</name>
     *             <value></value>
     *           </argument>
     *           <argument>
     *             <name>PrfURIParentNode</name>
     *             <value></value>
     *           </argument>
     *         </arguments>
     *         <return>true</return>
     *         <message/>
     *       </information>
     *       <NODE deploy="true/false" explor="true/false" children="...">
     *         <LABEL></LABEL>
     *         <NAME></NAME>
     *         <NODEID></NODEID>
     *         <PRFURI></PRFURI>
     *         <COLOR/>
     *         <NODE deploy="true/false" explor="true/false" children="..." alone="true/false" last="true/false">
     *         <LABEL></LABEL>
     *         <NAME></NAME>
     *         <NODEID></NODEID>
     *         <PRFURI/>
     *         <COLOR/>
     *         <NODE deploy="true/false" explor="true/false" children="..." alone="true/false" last="true/false">
     *           <LABEL></LABEL>
     *           <NAME></NAME>
     *           <NODEID></NODEID>
     *           <PRFURI/>
     *           <COLOR/>
     *           <ELEMENT alone="true/false" last="true/false">
     *             <LINKID></LINKID>
     *             <NAME></NAME>
     *             <LABEL></LABEL>
     *             <UKVALUE></UKVALUE>
     *             <DBNAME></DBNAME>
     *             <TBNAME></TBNAME>
     *             <URI></URI>
     *             <PRFURI></PRFURI>
     *             <COLOR/>
     *           </ELEMENT>
     *           ...
     *         </NODE>
     *         ...
     *       </NODE>
     *     </root>
     *   </XMP>
     * @see es.test.hds.HdsFacesTest#notestDisplayObjectIntTree()
     */
    public Element JDOMObjectInTree(String sObjectURI, String sObjectPrfURI, String sPrfURIParentNode) {
        Element eltReturn  = getRoot();
        HashMap<String, String> hshmParams = new HashMap<String, String>();
        hshmParams.put("HdsDBName",        this._sHdsDBName);
        hshmParams.put("ObjectURI",        sObjectURI);
        hshmParams.put("ObjectPrfURI",     sObjectPrfURI);
        hshmParams.put("PrfURIParentNode", sPrfURIParentNode);
        try {
            node objNode = getElementInTree(sObjectURI, sObjectPrfURI, sPrfURIParentNode);
            if (objNode != null) {
                eltReturn.addContent(objNode.toJDOM());
                eltReturn.addContent(formatRes("ObjectInTree",hshmParams,true,null,""));
            } else {
                eltReturn.addContent(formatRes("ObjectInTree",hshmParams,false,null,""));
            }
        } catch (Exception e) {
            e.printStackTrace();
            eltReturn.addContent(formatRes("ObjectInTree",hshmParams,false,e,""));
        }
        return eltReturn;
    }
    /**
     * get element in deployed tree
     * @param sElementURI esdb element URI
     * @param sPrfURIElement Element profile URI
     * @param sPrfURIParentNode Node Root profile URI
     * @return node tree
     * @throws Exception
     */
    public node getElementInTree(String sElementURI, String sPrfURIElement, String sPrfURIParentNode) throws Exception {
        ESDB esdbElementURI = (ESDB) URISolver.resolve(sElementURI);
        ESPRF esprfElement  = new ESPRF(sPrfURIElement);
        ESPRF esprfNode     = null;
        if (sPrfURIParentNode != null && sPrfURIParentNode.length() > 0) {
            esprfNode     = new ESPRF(sPrfURIParentNode);
        }
        node nodeReturn = getElementInTree(esdbElementURI, esprfElement, esprfNode);
        return nodeReturn;
    }
    /**
     * get element in deployed tree
     * @param esdbElementURI esdb element URI
     * @param esprfElement Element profile URI
     * @param esprfNode Node Root profile URI
     * @return node tree
     */
    protected node getElementInTree(ESDB esdbElementURI, ESPRF esprfElement, ESPRF esprfNode) {
        node nodeReturn = null;
        Vector<Long> vectParentsNodes = getParentsNodes(esdbElementURI, esprfElement);
        node objNodeBcl;
        long lNodeId;
        for (int i = 0; i < vectParentsNodes.size(); i++) {
            lNodeId = (vectParentsNodes.get(i)).longValue();
            objNodeBcl = getNodePath(lNodeId,true,getNodeProfile(esprfNode),true);
            if (objNodeBcl.getId() != getRootID()) {
                // parent node is not root, so it has a node type
                // get deployed node to element
                node objNodeDeployed = getNode(objNodeBcl.getId(),-1,100,esdbElementURI.toString());
                // get path from root to this node
                getNodePathRec(objNodeDeployed.getId(),false,null,true);

                objNodeBcl = objNodeDeployed;
            }
            // get first parent root
            if (nodeReturn == null) {
                while (objNodeBcl.getParent() != null) {
                    objNodeBcl = objNodeBcl.getParent();
                }
                nodeReturn = objNodeBcl;
            }
        }
        return nodeReturn;
    }

    /**
     * sql Query to get element's parents nodes
     * @return SQL Query
     */
    protected String getQuery_ElementParentId() {
        String sSQL;
        sSQL = "SELECT "
            + hdsTools.T_HDSDATALST.NODE_ID
            + " FROM "
            + hdsTools.T_HDSDATALST.TableName
            + " WHERE "
            + "("
            + hdsTools.T_HDSDATALST.SRVPRFDB
            + " = ?" 
            + " AND "
            + hdsTools.T_HDSDATALST.PRFCODE
            + " = ?" 
            + " AND "
            + hdsTools.T_HDSDATALST.OBJ_DKEY
            + " = ?"
            + ")"
            + " ORDER BY "
            + hdsTools.T_HDSDATALST.NODE_ID
            + " ASC";
        return sSQL;
    }
    /**
     * get element parents nodes
     * @param esdbElementURI esdb element URI
     * @param esprfElement Element profile URI
     * @return nodes identifier
     */
    protected Vector<Long> getParentsNodes(ESDB esdbElementURI, ESPRF esprfElement) {
        Vector<Long> vectReturn = new Vector<Long>();
        DBUtil dbHds = null;
        ResultSet rs = null;
        String sQuery = getQuery_ElementParentId();
        try {
            dbHds = new DBUtil(getHDSDBName());

            List<DBUtil.Field> lFields = new ArrayList<DBUtil.Field>();
            lFields.add(new Field(hdsTools.T_HDSDATALST.SRVPRFDB, esprfElement.getPart(ESPRF.PART_PRFDBNAME)));
            lFields.add(new Field(hdsTools.T_HDSDATALST.PRFCODE, esprfElement.getPart(ESPRF.PART_PRFCODE)));
            lFields.add(new Field(hdsTools.T_HDSDATALST.OBJ_DKEY, Long.valueOf(esdbElementURI.getPart(ESDB.PART_CODE)), java.sql.Types.NUMERIC));
            
            rs = dbHds.execQueryPrepareStatement(hdsTools.T_HDSDATALST.TableName, sQuery, lFields);
            if (rs != null) {
                while (rs.next()) {
                    vectReturn.add(new Long(rs.getLong(hdsTools.T_HDSDATALST.NODE_ID)));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbHds);
        }
        return vectReturn;
    }
    /**
     * get Node Identifier from Folder Path
     * @param sFolderPath Folder Path
     * @return -1 or Node Id
     */
    public long getNodeFromPath(String sFolderPath) {
        long lReturn = getRootID();
        HdsTrVw objhdsTrvVw = new HdsTrVw(getUserCode(),getHDSDBName());
        lReturn = objhdsTrvVw.getNodeIdFromPath(getRootID(), sFolderPath, "/", false);
        objhdsTrvVw.close();
        return lReturn;
    }
    /**
     * add new folder
     * @param sFolderName Folder name
     * @param lParentId Parent folder identifier
     * @return node instance or null
     */
    public node addNode(String sFolderName, long lParentId) {
        node nodeReturn = null;
        hdsNode objHdsNodeParent = null;
        try {
            objHdsNodeParent = new hdsNode(lParentId,getHDSDBName(),getUserCode(),null);
            node nodeParent = null;
//            long lNewNodeId = objHdsNodeParent.addChildNodeLck(sFolderName, -1, -1, "", hdsNode.skeletonValues.getNormalNode(), "-1");
            long lNewNodeId = 0;
            if (lNewNodeId != hdsTools.infoReturn._lError) {
                nodeReturn = getnode(nodeParent,
                                     sFolderName,
                                     lNewNodeId,
                                     null,
                                     false);
            }
            objHdsNodeParent.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (objHdsNodeParent != null) {
                objHdsNodeParent.close();
            }
        }
        return nodeReturn;
    }
    /**
     * set full rights on folder
     * @param lNodeId Folder identifier
     * @param sActorName Actor name
     * @param lActorType Actor type
     * @return true / false
     */
    public boolean setFullRights(long lNodeId,String sActorName, long lActorType) {
        boolean bReturn = false;
        HdsTrVw objhdsTrvVw = new HdsTrVw(getUserCode(),getHDSDBName());
        if (sActorName == null || sActorName.length() == 0) {
            sActorName = this._sUserCode;
            lActorType = hdsTools.ActorRight.lActorUser;
        }
        bReturn = objhdsTrvVw.setFulRightsNode(lNodeId, sActorName, lActorType);
        objhdsTrvVw.close();
        return bReturn;
    }
    /**
     * modify folder name
     * @param lNodeId folder identifier
     * @param sNewFolderName New folder name
     * @return node instance (verify node name) or null if unexpected error
     */
    public boolean renameNode(long lNodeId, String sNewFolderName) {
        boolean bReturn = false;
        hdsNode objHdsNode = null;
        try {
            objHdsNode = new hdsNode(lNodeId,getHDSDBName(),getUserCode(),null);
            if (objHdsNode.updateNode(sNewFolderName, null, null, null, null, null) == hdsTools.infoReturn._lOk) {
                bReturn = true;
            }
            objHdsNode.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (objHdsNode != null) {
                objHdsNode.close();
            }
        }
        return bReturn;
    }
    /**
     * move folder
     * @param lNodeId Folder identifier
     * @param lNewParentId New Parent identifier
     * @return true / false
     */
    public boolean moveNode(long lNodeId, long lNewParentId) {
        boolean bReturn = false;
        HdsTrVw objhdsTrvVw = new HdsTrVw(getUserCode(),getHDSDBName());
        bReturn = objhdsTrvVw.moveFolder(lNodeId, lNewParentId)==hdsTools.infoReturn._lOk;
        objhdsTrvVw.close();
        return bReturn;
    }
    /**
     * delete folder and sub folders
     * @param lNodeId Folder identifier
     * @return true / false
     */
    public boolean deleteNode(long lNodeId) {
        boolean bReturn = false;
        HdsTrVw objhdsTrvVw = new HdsTrVw(getUserCode(),getHDSDBName());
//        bReturn = objhdsTrvVw.deleteFolder(lNodeId)==hdsTools.infoReturn._lOk;
        objhdsTrvVw.close();
        return bReturn;
    }
    /**
     * add object to folder
     * @param sObjectName object's Label
     * @param lParentId folder parent identifier
     * @param sObjectURI object uri
     * @return element description or null
     */
    public element addObject(String sObjectName, long lParentId, String sObjectURI) {
        return addObject(sObjectName, lParentId, sObjectURI, null);
    }
    /**
     * add object to folder
     * @param sObjectName object's Label
     * @param lParentId folder parent identifier
     * @param sObjectURI object uri
     * @param sProfileURI profile uri (if null profile will be retrieve)
     * @return element description or null
     */
    public element addObject(String sObjectName, long lParentId, String sObjectURI, String sProfileURI) {
        element elementReturn = null;
        HdsTrVw objhdsTrvVw = new HdsTrVw(getUserCode(),getHDSDBName());
        try {
            prfProfileAPI objPrf = null;
            ESDB esdbUri = (ESDB)URISolver.resolve(sObjectURI);
            if (sProfileURI == null || sProfileURI.length() == 0) {
                objPrf = prfTools.getProfile(prfTools.verifyPRFDBName(null), esdbUri);
                sProfileURI = objPrf.toURI().toString();
            } else {
                objPrf = new prfProfileAPI(new ESPRF(sProfileURI));
            }
            if (objPrf != null) {
                if (sObjectName == null||sObjectName.length()==0) {
                    sObjectName = getLabelDefaultValue(esdbUri);
                }
                long lLinkId=objhdsTrvVw.addObjToNode(lParentId, sObjectURI, sProfileURI, sObjectName, false);
                if (lLinkId > hdsTools.infoReturn._lError) {
                    prfProfileHDSAPI objHdsPrf = (prfProfileHDSAPI)prfFactory.getProfileServiceAPIInstance(prfTools.verifyPRFDBName(null), hdsTools.getHDSService().getServiceName(), objPrf);
                    long lObjectId = parseLong(esdbUri.getPart(ESDB.PART_CODE), -1);
                    elementReturn = new element(null,lLinkId,sObjectName,objHdsPrf,lObjectId);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        objhdsTrvVw.close();
        return elementReturn;
    }
    /**
     * get the default value for the object label.
     * Actually it's the first value of the not null min field. if all min fields are null, it's the ukfield value
     *  
     * @param sObjectURI the object uri
     * @return String the default value
     * @throws Exception
     */
    private String getLabelDefaultValue(ESDB sObjectURI ) throws Exception{
        String bReturn = null;

        String DBName = sObjectURI.getPart(ESDB.PART_DBNAME);
        String TBName = sObjectURI.getPart(ESDB.PART_TABLENAME);
        String code = sObjectURI.getPart(ESDB.PART_CODE);
        ESARecord rec = new ESARecord(sObjectURI.toString());
        HashMap<String, field> htvalues = rec.getFields(true);

        TableDesc desc = new TableDesc(DBName, TBName);
        String strMinFields = desc.getIdentFields();

        String minfields[] = strMinFields.split(",");
        for (int i = 0; i < minfields.length; i++) {
            if (htvalues.containsKey(minfields[i])) {
                bReturn = htvalues.get(minfields[i]).fieldValue();
                if (bReturn != null && bReturn.length() > 0) {
                    break;
                }
            }
        }

        if (bReturn == null || bReturn.length() == 0) {
            bReturn = code;
        }
        return bReturn;
    }
    /**
     * rename object label
     * @param lParentId Parent folder identifier
     * @param lLinkId object/folder link id
     * @param sNewObjectName new object label
     * @return true / false
     */
    public boolean renameObject(long lParentId, long lLinkId, String sNewObjectName) {
        boolean bReturn = false;
        HdsTrVw objhdsTrvVw = new HdsTrVw(getUserCode(),getHDSDBName());
        bReturn = (objhdsTrvVw.renameObjectLink(lParentId, lLinkId, sNewObjectName)==hdsTools.infoReturn._lOk);
        objhdsTrvVw.close();
        return bReturn;
    }
    /**
     * move object from folder to new folder
     * @param lLinkId object/folder link id
     * @param lOldParentId origin folder identifier
     * @param lNewParentId target folder identifier
     * @return true / false
     */
    public boolean moveObject(long lLinkId, long lOldParentId, long lNewParentId) {
        boolean bReturn = false;
        HdsTrVw objhdsTrvVw = new HdsTrVw(getUserCode(),getHDSDBName());
        bReturn = (objhdsTrvVw.moveObject(lOldParentId, lNewParentId, lLinkId, -1)==hdsTools.infoReturn._lOk);
        objhdsTrvVw.close();
        return bReturn;
    }
    /**
     * detach object from tree
     * @param lLinkId object/folder link id
     * @param lNodeId folder identifier
     * @return true / false
     */
    public boolean detachObject(long lLinkId,long lNodeId) {
        return detachObject(lLinkId, lNodeId, null, null);
    }
    /**
     *  detach object from tree
     * @param lLinkId lLinkId object/folder link id
     * @param lNodeId folder identifier
     * @param objectURI object URI
     * @param prfURI  profile URI
     * @return true / false
     */
    public boolean detachObject(long lLinkId,long lNodeId,String objectURI,String prfURI) {
        boolean bReturn = false;
        HdsTrVw objhdsTrvVw = new HdsTrVw(getUserCode(),getHDSDBName());
//        bReturn = (objhdsTrvVw.detachObject(lNodeId, lLinkId, objectURI, prfURI)==hdsTools.infoReturn._lOk);
        objhdsTrvVw.close();
        return bReturn;
    }
    /**
     * 
     * @param sElementURI
     * @param sPrfURIElement
     * @return element array (LinkId and ParentId)<br/>
     *         each element have same id, but linkid and paraentid are differents
     */
    public element[] getParentsNodes(String sElementURI, String sPrfURIElement) {
        Vector<element> vectElements = new Vector<element>();

        ResultSet rs = null;
        DBUtil dbHds, dbSys;

        dbHds = null;
        dbSys = null;
        try {
            String sPart1, sPart2;
            ESDB uriElt = (ESDB) URISolver.resolve(sElementURI);
            ESPRF uriPrf = new ESPRF(sPrfURIElement);
            sPart1 = uriPrf.getPart(ESPRF.PART_PRFDBNAME);
            sPart2 = uriPrf.getPart(ESPRF.PART_PRFCODE);
            dbHds = new DBUtil(this._sHdsDBName);
            dbSys = new DBUtil(clsStaticData.dPortalDBName);

            StringBuffer sSQL = new StringBuffer(ESASQL.SQLSyntax.CST_SELECT);
            sSQL.append(" ");
            sSQL.append(hdsTools.T_HDSDATALST.DKEY);
            sSQL.append(", ");
            sSQL.append(hdsTools.T_HDSDATALST.NODE_ID);
            sSQL.append(", ");
            sSQL.append(hdsTools.T_HDSDATALST.NAME);
            sSQL.append(", ");
            sSQL.append(hdsTools.T_HDSDATALST.NUMORDER);
            sSQL.append(" ");
            sSQL.append(ESASQL.SQLSyntax.CST_FROM);
            sSQL.append(" ");
            sSQL.append(hdsTools.T_HDSDATALST.TableName);
            sSQL.append(" ");
            sSQL.append(ESASQL.SQLSyntax.CST_WHERE);
            sSQL.append(" (");
            sSQL.append(hdsTools.T_HDSDATALST.SRVPRFDB);
            sSQL.append(" = ? ");
            sSQL.append(ESASQL.SQLSyntax.CST_AND);
            sSQL.append(" ");
            sSQL.append(hdsTools.T_HDSDATALST.PRFCODE);
            sSQL.append(" = ? ");
            sSQL.append(ESASQL.SQLSyntax.CST_AND);
            sSQL.append(" ");
            sSQL.append(hdsTools.T_HDSDATALST.OBJ_DKEY);
            sSQL.append(" = ? ");
            sSQL.append(")");
            sSQL.append(" ");
            sSQL.append(ESASQL.SQLSyntax.CST_ORDERBY);
            sSQL.append(" ");
            sSQL.append(hdsTools.T_HDSDATALST.NUMORDER);
            sSQL.append(" ");
            sSQL.append(ESASQL.SQLSyntax.CST_ASC);

            clsStaticData.tra.debug("getParentsNodes query : " + sSQL.toString());

            List<DBUtil.Field> lFields = new ArrayList<DBUtil.Field>();
            lFields.add(new Field(hdsTools.T_HDSDATALST.SRVPRFDB, sPart1));
            lFields.add(new Field(hdsTools.T_HDSDATALST.PRFCODE, sPart2));
            lFields.add(new Field(hdsTools.T_HDSDATALST.OBJ_DKEY, Long.valueOf(uriElt.getPart(ESDB.PART_CODE)), java.sql.Types.NUMERIC));
            
            rs = dbHds.execQueryPrepareStatement(hdsTools.T_HDSDATALST.TableName, sSQL.toString(),lFields);
            
            if (rs != null) {
                while (rs.next()) {
                    hdsNode node = new hdsNode(rs.getLong(hdsTools.T_HDSDATALST.NODE_ID),getHDSDBName(),getUserCode(),getNodeClauseRight());
                    if (node._bIsLoad && node.Rights().Read()) {
                        node parent = getnode(null,
                                          node.SystAttr().Name(),
                                          node.SystAttr().NodeID(),
                                          getNodeProfile(node.SystAttr().NodeType()),
                                          true);
                        element elt = new element(parent,
                                                  rs.getLong(hdsTools.T_HDSDATALST.DKEY),
                                                  rs.getString(hdsTools.T_HDSDATALST.NAME),
                                getElementProfile(uriPrf.getPart(ESPRF.PART_PRFDBNAME),
                                                  uriPrf.getPart(ESPRF.PART_PRFCODE)),
                                Long.parseLong(uriElt.getPart(ESDB.PART_CODE)));
                        vectElements.add(elt);
                    }
                    hdsNode.closeNodeCnx(node);
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbHds);
            DBUtil.close(dbSys);
        }

        return vectElements.toArray(new element[vectElements.size()]);
    }

    /**
     * move object from folder to new folder
     * 
     * @param sElementURI
     *            esdb element URI
     * @param sPrfURIElement
     *            Element profile URI
     * @param lNewParentId
     *            target folder identifier
     * @return true / false
     */
    public boolean moveObject(String sElementURI, String sPrfURIElement, long lNewParentId) {
        boolean bReturn = false;
        element[] arrayElements = getParentsNodes(sElementURI, sPrfURIElement);
        HdsTrVw objhdsTrvVw = new HdsTrVw(getUserCode(), getHDSDBName());
        for (int i = 0; i < arrayElements.length; i++) {
            bReturn = (objhdsTrvVw.moveObject(arrayElements[i].getParent().getId(),
                                              lNewParentId,
                                              arrayElements[i].getLinkId(),
                                              -1) == hdsTools.infoReturn._lOk) && bReturn;
        }
        objhdsTrvVw.close();
        return bReturn;
    }

    /**
     * detach object from tree
     * 
     * @param sElementURI
     *            esdb element URI
     * @param sPrfURIElement
     *            Element profile URI
     * @return true / false
     */
    public boolean detachObject(String sElementURI, String sPrfURIElement) {
        boolean bReturn = false;
        element[] arrayElements = getParentsNodes(sElementURI, sPrfURIElement);
        HdsTrVw objhdsTrvVw = new HdsTrVw(getUserCode(), getHDSDBName());
        for (int i = 0; i < arrayElements.length; i++) {
//            bReturn = (objhdsTrvVw.detachObject(arrayElements[i].getParent().getId(),
//                                                arrayElements[i].getLinkId(),
//                                                null,
//                                                null) == hdsTools.infoReturn._lOk) && bReturn;
        }
        objhdsTrvVw.close();
        return bReturn;
    }
}
