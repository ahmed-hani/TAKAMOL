package es.srv.hds;

import java.io.File;
import java.io.IOException;
import java.lang.Thread.State;
import java.util.Vector;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jdom.CDATA;
import org.jdom.Document;
import org.jdom.Element;

import es.cls.core.HashtableParams;
import es.cls.core.clsMessage;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.deploy.DeployManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.hds.hdsNodeRight;
import es.cls.hds.hdsNodeRight.infoRightsNode;
import es.cls.hds.hdsObjectRight.infoRightsObject;
import es.cls.hds.hdsObject;
import es.cls.hds.hdsObjectRight;
import es.cls.hds.hdsParams;
import es.cls.hds.hdsRulesObj;
import es.cls.hds.hdsTools;
import es.cls.hds.HdsTrVw;
import es.cls.hds.cleaner.HDSCleanerRootMode;
import es.cls.hds.cleaner.HDSCleanerThread;
import es.cls.hds.diag.hdsDiagAPI;
import es.cls.hds.migrations.hdsMigration0;
import es.cls.hds.migrations.hdsMigration1;
import es.cls.hds.migrations.hdsMigration2;
import es.cls.hds.migrations.hdsMigration3;
import es.cls.hds.migrations.hdsMigration4;
import es.cls.hds.prf.prfMngProfileHDS;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.hds.stds.DeployHds;
import es.cls.hds.stds.hdsClean;
import es.cls.hds.stds.hdsExpStds;
import es.cls.hds.stds.hdsExport;
import es.cls.hds.stds.hdsImport;
import es.cls.hds.stds.hdsInitStds;
import es.cls.hds.stds.hdsMngCfgs;
import es.cls.hds.stds.hdsProject;
import es.cls.hds.stds.hdsSPL;
import es.cls.prf.prfFactory;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfTools;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.cls.uri.driver.HDS;
import es.srv.core.ESServlet;

/**
 * HDS tools Servlet
 */
public class HDSUtilities extends ESServlet {
    /**
     * <br/>$Revision: 1.90 $
     * <br/>$Date: 2015/08/05 13:15:42 $
     */
    /**
     * Obtain a String parameter
     * @param htParams hash parameters
     * @param sParamName Parameter name
     * @param sDefaultValue Default value
     * @return parameter value
     */
    private String getParam(
                            HashtableParams htParams,
                            String sParamName,
                            String sDefaultValue) {
        String sReturn = null;
        if (htParams != null) {
            sReturn = htParams.getString(sParamName);
        }
        if (sReturn == null /*|| sReturn.equals("")*/) {
            sReturn = sDefaultValue;
        }
        return sReturn;
    }


    /**
     * Process the HTTP Post request<br/><br/>
     * @param  request  The http request object
     * @param  response The http response object<br/><br/>
     *
     * <i>
     * This Servlet is the entry point of HDS tools API.<br/>
     * All methods return a XML String description.<br/>
     * The root element name is <b>"HDSDOM"</b>.<br/>
     * <b>"redirect"</b> parameter is available.<br/><br/>
     * </i>
     * Switch <b>"HDSService"</b> parameter :<br>
     * All "[ ... ]" parameters are not mandatories parameters.<br>
     *
     * <ol><b>HDSRights</b>&nbsp;Service&nbsp;<i>(Manage rights service)</i><br>
     *   <ul>
     *     <li><b>Command=SetRights</b>&nbsp;<i>Update rights</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Type</u>&nbsp;<i>"Node" or "Object"</i>&nbsp;(Default : no default)</li>
     *         <li><u>[ RecordDBName ] deprecated</u>&nbsp;<i>Database name. Used with <b>Type=Object</b></i>&nbsp;(Default : HDSDBName parameter)</li>
     *         <li><u>[ RecordTableName ] deprecated</u>&nbsp;<i>Table name. Used with <b>Type=Object</b></i>&nbsp;(Default : no default)</li>
     *         <li><u>[ ObjectPrfURI ]</u>&nbsp;<i>Profile URI. Used with <b>Type=Object</b></i>&nbsp;(Default : no default)</li>
     *         <li><u>RecordDkey</u>&nbsp;<i>Node identifier (<b>Type=Node</b>) or element identifier (<b>Type=Object</b>)</i>&nbsp;(Default : no default)</li>
     *         <li><u>ProfilesRights</u>&nbsp;<i>Get or compare with reference node rights (<b>Type=Node</b>) or profile rights (<b>Type=Object</b>)</i>&nbsp;(Default : false)</li>
     *         <li><u>XmlRights</u>&nbsp;<i>Xml String.</i>&nbsp;(Default : no default)<br><br>
     *         &nbsp;<b>Type=Node</b>
     *         <XMP>
     *           <XmlRights>
     *             <ActorRight>
     *               <ActorType>0 (User) or 1 (Role)</ActorType>
     *               <ActorName></ActorName> or <ActorId></ActorId>
     *               [ <Removed>yes or no</Removed> ]
     *               <Rights>
     *                 <R_READ>yes or no</R_READ>
     *                 <R_WRITE>yes or no</R_WRITE>
     *                 <R_MOVE>yes or no</R_MOVE>
     *                 <R_COPY>yes or no</R_COPY>
     *                 <R_DEL>yes or no</R_DEL>
     *                 <R_LINK>yes or no</R_LINK>
     *                 <R_LINKOBJ>yes or no</R_LINKOBJ>
     *                 <R_RIGHTS>yes or no</R_RIGHTS>
     *              </Rights>
     *             <ActorRight>
     *             ...
     *           </XmlRights>
     *         </XMP>
     *         &nbsp;<b>Type=Object</b>
     *         <XMP>
     *           <XmlRights>
     *             <ActorRight>
     *               <ActorType>0 (User) or 1 (Role)</ActorType>
     *               <ActorName></ActorName> or <ActorId></ActorId>
     *               [ <Removed>yes or no</Removed> ]
     *               <Rights>
     *                 <R_READ>yes or no</R_READ>
     *                 <R_WRITE>yes or no</R_WRITE>
     *                 <R_MOVE>yes or no</R_MOVE>
     *                 <R_COPY>yes or no</R_COPY>
     *                 <R_DEL>yes or no</R_DEL>
     *                 <R_RIGHTS>yes or no</R_RIGHTS>
     *              </Rights>
     *             <ActorRight>
     *             ...
     *           </XmlRights>
     *         </XMP>
     *         </li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=GetRights</b>&nbsp;<i>Obtain rights description</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Type</u>&nbsp;<i>"Node" or "Object"</i>&nbsp;(Default : no default)</li>
     *         <li><u>[ RecordDBName ] deprecated</u>&nbsp;<i>Database name. Used with <b>Type=Object</b></i>&nbsp;(Default : HDSDBName parameter)</li>
     *         <li><u>[ RecordTableName ] deprecated</u>&nbsp;<i>Table name. Used with <b>Type=Object</b></i>&nbsp;(Default : no default)</li>
     *         <li><u>[ ObjectPrfURI ]</u>&nbsp;<i>Profile URI. Used with <b>Type=Object</b></i>&nbsp;(Default : no default)</li>
     *         <li><u>RecordDkey</u>&nbsp;<i>Node identifier (<b>Type=Node</b>) or element identifier (<b>Type=Object</b>)</i>&nbsp;(Default : no default)</li>
     *         <li><u>ProfilesRights</u>&nbsp;<i>Get or compare with reference node rights (<b>Type=Node</b>) or profile rights (<b>Type=Object</b>)</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=SetRightsVerifParams</b>&nbsp;<i>Update element rights. Verify if "SetFullRightElt" HDS system paramter is "yes". Else nothing is done.</i></li>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Type</u>&nbsp;<i><b>Object</b></i>&nbsp;(Default : no default)</li>
     *         <li><u>RecordDBName deprecated</u>&nbsp;<i>Database name.</i>&nbsp;(Default : HDSDBName parameter)</li>
     *         <li><u>RecordTableName deprecated</u>&nbsp;<i>Table name.</i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjectPrfURI</u>&nbsp;<i>Profile URI. Used with <b>Type=Object</b></i>&nbsp;(Default : no default)</li>
     *         <li><u>RecordDkey</u>&nbsp;<i>Element identifier</i>&nbsp;(Default : no default)</li>
     *         <li><u>ProfilesRights</u>&nbsp;<i>Get with profile rights</i>&nbsp;(Default : false)</li>
     *         <li><u>XmlRights</u>&nbsp;<i>Xml String.</i>&nbsp;(Default : no default)
     *         <XMP>
     *          <XmlRights>
     *            <ActorRight>
     *              <ActorType>0 (User) or 1 (Role)</ActorType>
     *              <ActorName></ActorName> or <ActorId></ActorId>
     *              [ <Removed>yes or no</Removed> ]
     *              <Rights>
     *                <R_READ>yes or no</R_READ>
     *                <R_WRITE>yes or no</R_WRITE>
     *                <R_MOVE>yes or no</R_MOVE>
     *                <R_COPY>yes or no</R_COPY>
     *                <R_DEL>yes or no</R_DEL>
     *                <R_RIGHTS>yes or no</R_RIGHTS>
     *              </Rights>
     *            <ActorRight>
     *            ...
     *          </XmlRights>
     *         </XMP>
     *         </li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     * <ol><b>HDSMigration</b>&nbsp;Service&nbsp;<i>(Manage migration service)</i><br>
     *   <ul>
     *     <li><b>Version=0</b>&nbsp;<i>SQL Initialization</i>
     *       <ul>
     *         <li><b>Command=CreateTables</b>&nbsp;<i>All HDS SQL table creation and default initialization</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><u>Erase</u>&nbsp;<i>Drop table before create table</i>&nbsp;(Default : false)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *         <li><b>Command=CreateTable</b>&nbsp;<i>HDS SQL table creation and default initialization</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><u>TableName</u>&nbsp;<i>HDS Table name to create (HDSDATALST, HDSDATATYPE, HDSNODE, HDSNODELST, HDSSTAT, HDSNODERIGHT, HDSOBJECTRIGHT, HDSRULESOBJ)</i><br>(Default : no default)</li>
     *             <li><u>Erase</u>&nbsp;<i>Drop table before create table</i>&nbsp;(Default : false)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *         <li><b>Command=CreateIndexes</b>&nbsp;<i>All HDS SQL indexes creation</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><u>Erase</u>&nbsp;<i>Drop index before create index</i>&nbsp;(Default : false)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *         <li><b>Command=CreateIndex</b>&nbsp;<i>HDS SQL index creation</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><u>TableName</u>&nbsp;<i>HDS Table name to create (HDSDATALST, HDSNODE, HDSNODELST, HDSNODERIGHT, HDSOBJECTRIGHT)</i><br>(Default : no default)</li>
     *             <li><u>Erase</u>&nbsp;<i>Drop index before create index</i>&nbsp;(Default : false)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *       </ul>
     *     </li>
     *     <li><b>Version=1</b>&nbsp;<i>v3.6 to v3.7 migration</i>
     *       <ul>
     *         <li><b>Command=Migration</b>&nbsp;<i>HDS data migration (CSPERM to HDSNODERIGHT and HDSOBJECTRIGHT)</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><u>[ TableName ]</u>&nbsp;<i>Table name to treat. HDSNODE and all SQL tables in HDSDATATYPE.OBJ_TABLENAME</i>&nbsp;(Default : no default)</li>
     *             <li><u>[ Where ]</u>&nbsp;<i>SQL WHERE clause. Used to limit number of data to treat</i>&nbsp;(Default : no default)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *         <li><b>Command=CreateTables</b>&nbsp;<i>HDS rights SQL tables creation (HDSNODERIGHT, HDSOBJECTRIGHT)</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><u>Erase</u>&nbsp;<i>Drop table before create table</i>&nbsp;(Default : false)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *       </ul>
     *     </li>
     *     <li><b>Version=2</b>&nbsp;<i>v3.7 to v3.8 migration</i>
     *       <ul>
     *         <li><b>Command=Migration</b>&nbsp;<i>Alter HDSSTAT SQL table (MySQL compatibility)</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *         <li><b>Command=Forms</b>&nbsp;<i>Add SQL tables (used in HDS profiles) in CSTABLEFORMS</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *         <li><b>Command=MigrFolder</b>&nbsp;<i>Alter HDSNODE SQL table to manage rights from reference node</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *         <li><b>Command=DeclFolder</b>&nbsp;<i>Default HDSNODE declaration in EverSuite (CSTABLES)</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *         <li><b>Command=RightsNodeRef</b>&nbsp;<i>Update HDSNODE.NODEREFID from HDSNODE.SKELETON to have dynamic rights on nodes</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><u>NodeId</u>&nbsp;<i>Skeleton Node Identifier</i>&nbsp;(Default : no default)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *       </ul>
     *     </li>
     *     <li><b>Version=3</b>&nbsp;<i>v3.8 to v4 migration</i>
     *       <ul>
     *         <li><b>Command=UpdProfiles</b>&nbsp;<i>Alter HDSDATATYPE SQL Table. Add INFO1 field to manage nodes icons colors</i>
     *           <ul>
     *             <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *             <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *           </ul>
     *         </li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     * <ol><b>HDSParams</b>&nbsp;Service&nbsp;<i>(Manage HDS system parameters service)</i><br>
     *   <ul>
     *     <li><b>Command=getParams</b>&nbsp;<i>Get HDS system parameters (by HDS Database)</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=setParams</b>&nbsp;<i>Set HDS system parameters (by HDS Database)</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>XmlParams</u>&nbsp;<i>XMl String.</i>&nbsp;(Default : no default)</li>
     *         <XMP>
     *         <APIParams>
     *           <EltRef>esdb:///DBName/TableName/</EltRef>
     *           <AdminUsrCode>usercode</AdminUsrCode>
     *           <DcLk>yes or no</DcLk>
     *           <DefaultRight>yes or no</DefaultRight>
     *           <IncRight>yes or no</IncRight>
     *           <SetFullRight>yes or no</SetFullRight>
     *           <SetFullRightElt>yes or no</SetFullRightElt>
     *           <RightNodeRef>yes or no</RightNodeRef>
     *           <DupliqElts>yes or no</DupliqElts>
     *           <DupliqEltsDocs>yes or no</DupliqEltsDocs>
     *           <ModeRulesRefNode>0 or 1 or 2 or 3</ModeRulesRefNode>
     *         </APIParams>
     *         </XMP>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     * <ol><b>HDSRules</b>&nbsp;Service&nbsp;<i>(Manage rules service)</i><br>
     *   <ul>
     *     <li><b>Command=addObjRule</b>&nbsp;<i>description</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>RuleName</u>&nbsp;<i>Rule name</i>&nbsp;(Default : no default)</li>
     *         <li><u>SQLRule</u>&nbsp;<i>SQL Query (Where Clause or [QUERY]SELECT ....</i>&nbsp;(Default : no default)</li>
     *         <li><u>NodeName</u>&nbsp;<i>Path from target node to new node (last is node name)</i>&nbsp;(Default : no default)</li>
     *         <li><u>Path</u>&nbsp;<i>Path in new node (SubPath=...EltName=)</i>&nbsp;(Default : no default)</li>
     *         <li><u>NodeSkel</u>&nbsp;<i>Reference node identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>NodeDest</u>&nbsp;<i>Target node identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>ObjDBName</u>&nbsp;<i>Database name of element (must be the same than HDSDBName)</i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjTableName</u>&nbsp;<i>Table name of element</i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjDataType</u>&nbsp;<i>Profile identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>ObjPattern</u>&nbsp;<i>Pattern identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>RuleMode</u>&nbsp;<i>Free value (Insert, Update and DocMask exist)</i>&nbsp;(Default : no default)</li>
     *         <li><u>AisRef</u>&nbsp;<i>Reference document URI (AIS)</i>&nbsp;(Default : no default)</li>
     *         <li><u>TruncPath</u>&nbsp;<i>Path is truncate (0 or 1)</i>&nbsp;(Default : no default)</li>
     *         <li><u>SepPath</u>&nbsp;<i>/, \, -</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=dispObjRule</b>&nbsp;<i>description</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>RuleId</u>&nbsp;<i>rule identifier</i>&nbsp;(Default : -1)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=modifObjRule</b>&nbsp;<i>description</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>RuleId</u>&nbsp;<i>rule identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>RuleName</u>&nbsp;<i>Rule name</i>&nbsp;(Default : no default)</li>
     *         <li><u>SQLRule</u>&nbsp;<i>SQL Query (Where Clause or [QUERY]SELECT ....</i>&nbsp;(Default : no default)</li>
     *         <li><u>NodeName</u>&nbsp;<i>Path from target node to new node (last is node name)</i>&nbsp;(Default : no default)</li>
     *         <li><u>Path</u>&nbsp;<i>Path in new node (SubPath=...EltName=)</i>&nbsp;(Default : no default)</li>
     *         <li><u>NodeSkel</u>&nbsp;<i>Reference node identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>NodeDest</u>&nbsp;<i>Target node identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>ObjDBName</u>&nbsp;<i>Database name of element (must be the same than HDSDBName)</i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjTableName</u>&nbsp;<i>Table name of element</i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjDataType</u>&nbsp;<i>Profile identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>ObjPattern</u>&nbsp;<i>Pattern identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>RuleMode</u>&nbsp;<i>Free value (Insert, Update and DocMask exist)</i>&nbsp;(Default : no default)</li>
     *         <li><u>AisRef</u>&nbsp;<i>Reference document URI (AIS)</i>&nbsp;(Default : no default)</li>
     *         <li><u>TruncPath</u>&nbsp;<i>Path is truncate (0 or 1)</i>&nbsp;(Default : no default)</li>
     *         <li><u>SepPath</u>&nbsp;<i>/, \, -</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=deleteObjRule</b>&nbsp;<i>description</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>RuleId</u>&nbsp;<i>rule identifier</i>&nbsp;(Default : -1)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=ListObjRule</b>&nbsp;<i>List rules by Table name and profile</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>ObjTableName</u>&nbsp;<i>Table name of element</i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjDataType</u>&nbsp;<i>Profile identifier</i>&nbsp;(Default : no default)</li>
     *         <li><u>param</u>&nbsp;<i>description</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=putObj</b>&nbsp;<i>description</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>ObjDBName</u>&nbsp;<i>Database name</i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjTableName</u>&nbsp;<i>Table name</i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjectId</u>&nbsp;<i>Element identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>ObjDataType</u>&nbsp;<i>Profile identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>RuleMode</u>&nbsp;<i>Free value (Insert, Update and DocMask exist)</i>&nbsp;(Default : no default)</li>
     *         <li><u>DetachObj</u>&nbsp;<i>Detach from tree before classification</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=putQryObj</b>&nbsp;<i>description</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>ObjDBName</u>&nbsp;<i>Database name</i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjTableName</u>&nbsp;<i>Table name</i>&nbsp;(Default : no default)</li>
     *         <li><u>Query</u>&nbsp;<i>SQL Query to get a list of records identifiers</i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjDataType</u>&nbsp;<i>Profile identifier</i>&nbsp;(Default : -1)</li>
     *         <li><u>RuleMode</u>&nbsp;<i>Free value (Insert, Update and DocMask exist)</i>&nbsp;(Default : no default)</li>
     *         <li><u>DetachObj</u>&nbsp;<i>Detach from tree before classification</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     * <ol><b>HDSStd</b>&nbsp;Service&nbsp;<i>(Manage initailization, import and export of HDS data)</i><br>
     *   <ul>
     *     <li><b>Command=ImpCfg</b>&nbsp;<i>description</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>XmlCfgPath</u>&nbsp;<i>Path to an XML description of Application, roles, users, SQL tables, menus to initialize a HDS application</i>&nbsp;(Default : no default)</li>
     *         <li><u>XmlTreeCfgPath</u>&nbsp;<i>Path to an XML description of Rules, Profiles, Tree and rights</i>&nbsp;(Default : no default)</li>
     *         <li><u>TagsInit</u>&nbsp;<i>Tags list of data to be initialized : HDSDB (SQL Tables and HDS data), APPLICATION (Application), ROLES (roles), MENUS (Menus), USERS (Users)</i>&nbsp;(Default : All)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=ExpCfg</b>&nbsp;<i>description</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>AppName</u>&nbsp;<i>Application name</i>&nbsp;(Default : no default)</li>
     *         <li><u>HdsPath</u>&nbsp;<i>HDS tree path (from Root). Full tree from this path will be export</i>&nbsp;(Default : no default)</li>
     *         <li><u>TagsInit</u>&nbsp;<i>Tags list of data to be exported : HDSDB (SQL Tables), ROLES (roles), MENUS (Menus), USERS (Users), NODES (nodes), RULES (rules), OBJECTSTYPES (profiles)</i>&nbsp;(Default : no default)</li>
     *         <li><u>XmlTargetPath</u>&nbsp;<i>description</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=Import</b>&nbsp;<i>Files,or files and tree import</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *           <ul>Switch :
     *             <li><b>ImportTree=true</b>&nbsp;<i>HDS tree is created from directory</i>&nbsp;(Default : true)
     *               <ul>
     *                 <li><u>DirPath</u>&nbsp;<i>Source directory path</i>&nbsp;(Default : no default)</li>
     *                 <li><u>HdsPath</u>&nbsp;<i>Target path in HDS tree</i>&nbsp;(Default : no default)</li>
     *                 <li><u>XmlCfg</u>&nbsp;<i>description</i>&nbsp;(Default : no default)</li>
     *               </ul>
     *             </li>
     *             <li><b>ImportTree=false</b>&nbsp;<i>HDS tree is created from HDS rules (only files we be imported).</i>&nbsp;(Default : true)
     *               <ul>
     *                 <li><u>DirPath</u>&nbsp;<i>Source directory path</i>&nbsp;(Default : no default)</li>
     *                 <li><u>XmlCfg</u>&nbsp;<i>Xml String. Mapping :</i>
     *                 <XMP>
     *                   <Eqs>
     *                     <Eq>
     *                       <Ext>File extension</Ext>
     *                       <Attr>File attributes extension</Attr>
     *                       <Right>File rights extension</Right>
     *                       <Profile>Profile name (profile used to create the element)</Profile>
     *                     </Eq>
     *                     ...
     *                   </Eqs>
     *                 </XMP>
     *                 (Default : no default)
     *                 </li>
     *               </ul>
     *             </li>
     *           </ul>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=Export</b>&nbsp;<i>Export HDS tree and elements in a directory</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>DirPath</u>&nbsp;<i>target directory path</i>&nbsp;(Default : no default)</li>
     *         <li><u>HdsPath</u>&nbsp;<i>Source path in HDS tree</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=InitSPL</b>&nbsp;<i>SPL DOCUMENTS table declaration (Profile and Rules)</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>SplBases</u>&nbsp;<i>Spl bases list (Separated by '/')</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=ImportSPL</b>&nbsp;<i>SPL elements classification</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>SplBase</u>&nbsp;<i>Sp base name</i>&nbsp;(Default : no default)</li>
     *         <li><u>SpoolId</u>&nbsp;<i>Spool identifier</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=Clean</b>&nbsp;<i>Remove data or drop Tables</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Drop</u>&nbsp;<i>Drop tables if true</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     * <ol><b>HDSTools</b>&nbsp;Service&nbsp;<i>(Differents tools)</i><br>
     *   <ul>
     *     <li><b>Command=TablesLstIdx</b>&nbsp;<i>Get indexes types of HDS tables</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>HdsIdx</u>&nbsp;<i>Only hds type index</i>&nbsp;(Default : true)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     *
     * <ol><b>HDSDiag</b>&nbsp;Service&nbsp;<i>(HDS diagnostic)</i><br>
     *   <ul>
     *     <li><b>Command=All</b>&nbsp;<i>All of the following commands</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Repair</u>&nbsp;<i>Do attach or rename or share or remove</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=OrphansNodes</b>&nbsp;<i>Find orphans nodes</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Attach</u>&nbsp;<i>Attach them to a Diag/OrphanNodes node</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=NoRightNodes</b>&nbsp;<i>Find no right nodes</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Share</u>&nbsp;<i>Share them in a Diag/NoRightsNodes node</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=NoNameNodes</b>&nbsp;<i>Finf no name nodes</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Rename</u>&nbsp;<i>Rename them and share then in Diag/NoNameNodes node</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=BadRefNodes</b>&nbsp;<i>Find nodes with a bad NodeRefId field</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Share</u>&nbsp;<i>share then in Diag/InvalidRefNodes node</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=VerifyProfiles</b>&nbsp;<i>Verify HDS profiles</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=InvalidChildrenElts</b>&nbsp;<i>Find non-existents identifiers elements in HDSDATALST</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Remove</u>&nbsp;<i>Remove them</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=InvalidRightsOnNodes</b>&nbsp;<i>Find rights on non-existents nodes</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Remove</u>&nbsp;<i>Remove them</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=InvalidRightsOnElts</b>&nbsp;<i>Find rights on non-existents elements</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Remove</u>&nbsp;<i>Remove them</i>&nbsp;(Default : false)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=VerifyRules</b>&nbsp;<i>Verifu HDS rules</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=VerifySQLTables</b>&nbsp;<i>Verify HDS Structure Tables</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     * <ol><b>HDSMngCfgs</b>&nbsp;Service&nbsp;<i>(Manage HDS configurations)</i><br>
     *   <ul>
     *     <li><b>Command=GetCfgs</b>&nbsp;<i>Get HDS system parameters (by HDS Database)</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=ExpCfg</b>&nbsp;<i>Export HDS configuratrion in impexp directory (exp SQL tables, ES views, init HDS, data from HDS folders)</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>AppName</u>&nbsp;<i>Aplication name to export Tables, Roles, Users, ....</i>&nbsp;(Default : no default)</li>
     *         <li><u>InitialFolders</u>&nbsp;<i>HDS folder path to export XML configuration</i>&nbsp;(Default : no default)</li>
     *         <li><u>DataFolders</u>&nbsp;<i>HDS folder path to export data</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=AddCfg</b>&nbsp;
     *       <i>
     *         </br>Same than ExpCfg, but export in /apps/hds/conf directory
     *         </br>And add configuration in list (XML file)
     *       </i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Label</u>&nbsp;<i>Configuration label</i>&nbsp;(Default : no default)</li>
     *         <li><u>Description</u>&nbsp;<i>Configuration description</i>&nbsp;(Default : no default)</li>
     *         <li><u>AppName</u>&nbsp;<i>Aplication name to export Tables, Roles, Users, ....</i>&nbsp;(Default : no default)</li>
     *         <li><u>InitialFolders</u>&nbsp;<i>HDS folder path to export XML configuration</i>&nbsp;(Default : no default)</li>
     *         <li><u>DataFolders</u>&nbsp;<i>HDS folder path to export data</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=ImportCfg</b>&nbsp;<i>Load HDS configuration (init SQL tables, ES views, init HDS, load data from system directory)</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Label</u>&nbsp;<i>Configuration Label to load</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     * <ol><b>HDSPRF</b>&nbsp;Service&nbsp;<i>(HDS and PRF Service)</i><br>
     *   <ul>
     *     <li><b>Command=GetColors</b>&nbsp;<i>Get Icons Colors</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>PRFDBName</u>&nbsp;<i>PRF Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     * <ol><b>HDSProject</b>&nbsp;Service&nbsp;<i>(Clean and Reload projects)</i><br>
     *   <ul>
     *     <li><b>Command=Clean</b>&nbsp;<i>Remove nodes and sub nodes</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>NodePath</u>&nbsp;<i>Path node to remove sub children</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=AddXmlList</b>&nbsp;<i>Add object to list for future treatment</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>XmlList</u>&nbsp;<i>List of DBName, TableName, Profiles an dFilters</i>&nbsp;(Default : no default)
     *          <br><xmp>
     *          <Lots>
     *            <Lot>
     *              <DBName></DBName>
     *              <TableName></TableName>
     *              <ProfileURI></ProfileURI>
     *              <Filter></Filter>
     *              <FieldName></FieldName>
     *            </Lot>
     *            ...
     *          </Lots>
     *          </xmp>
     *         </li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=AddToList</b>&nbsp;<i>Add object to list for future treatment</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>DBName</u>&nbsp;<i>Object DBName</i>&nbsp;(Default : no default)</li>
     *         <li><u>TableName</u>&nbsp;<i>Object TableName</i>&nbsp;(Default : no default)</li>
     *         <li><u>Filter</u>&nbsp;<i>SQL Where (MyField = 'MyValue' and MyDkey < 100)</i>&nbsp;(Default : no default)</li>
     *         <li><u>ProfileURI</u>&nbsp;<i>Object Profile (Profile mode)</i>&nbsp;(Default : no default)</li>
     *         <li><u>LabelFieldName</u>&nbsp;<i>Field name to give label in tree</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=ExecFromList</b>&nbsp;<i>put objects in tree from list</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>MaxObjects</u>&nbsp;<i>Max number of objects to put in tree</i>&nbsp;(Default : 10000)</li>
     *         <li><u>RuleMode</u>&nbsp;<i>Rule Mode (null, Insert,Update, ...)</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=ExecFullFromList</b>&nbsp;<i>put all objects in tree from list (Batch)</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>Step</u>&nbsp;<i>Put Objects step by step</i>&nbsp;(Default : 5000)</li>
     *         <li><u>RuleMode</u>&nbsp;<i>Rule Mode (null, Insert,Update, ...)</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=PutObjects</b>&nbsp;<i>put object in tree from SQL query (Objects in error are add to list)</i>
     *       <ul>
     *         <li><u>HDSDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>DBName</u>&nbsp;<i>Object DBName</i>&nbsp;(Default : no default)</li>
     *         <li><u>TableName</u>&nbsp;<i>Object TableName</i>&nbsp;(Default : no default)</li>
     *         <li><u>Filter</u>&nbsp;<i>SQL Where (MyField = 'MyValue' and MyDkey < 100)</i>&nbsp;(Default : no default)</li>
     *         <li><u>ProfileURI</u>&nbsp;<i>Object Profile (Profile mode)</i>&nbsp;(Default : no default)</li>
     *         <li><u>LabelFieldName</u>&nbsp;<i>Field name to give label in tree</i>&nbsp;(Default : no default)</li>
     *         <li><u>Step</u>&nbsp;<i>Put Objects step by step</i>&nbsp;(Default : 10000)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     * <ol><b>HDSALLViews</b>&nbsp;<i>get DBTable view based on view mode (VIEW or UPDATE) and the right on table </i><br/>
     *  <ul>
     *
     *              <li><u>Return</u>&nbsp;
     *                  <i>
     *                    <XMP>
     *                      <VIEWS>
     *                          <View>
     *                             <DBName></DBName>
     *                             <DBTable></DBTable>
     *                             <TBName></TBName>
     *                             <Description></Description>
     *                             <TBDescr></TBDescr>
     *                             <PRFDescr></PRFDescr>
     *                             <ProfileURI></ProfileURI>
     *                             <ServiceName></ServiceName>
     *                             <Category><Category>
     *                          </View>
     *                          ...
     *                      </VIEWS>
     *                    </XMP>
     *                  </i>
     *              </li>
     *          </ul>
     *</ol>
     * <ol><b>HDSData</b>&nbsp;Service&nbsp;<i>(Clean and Reload projects)</i><br>
     *   <ul>
     *     <li><b>Command=rightsObject</b>&nbsp;<i>Obtain rihts on a element</i>
     *       <ul>
     *         <li><u>DefaultDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>ObjectURI</u>&nbsp;<i>Element URI. </i>&nbsp;(Default : no default)</li>
     *         <li><u>ObjectPrfURI</u>&nbsp;<i>ESPRF URI Profile for object</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *     <li><b>Command=dupplicateDoc</b>&nbsp;<i>Duplicate associated documents from record to another record</i>
     *       <ul>
     *         <li><u>DefaultDBName</u>&nbsp;<i>HDS Database name</i>&nbsp;(Default : dPortal)</li>
     *         <li><u>ObjectURI</u>&nbsp;<i>ESDB URI target for documents duplication</i>&nbsp;(Default : no default)</li>
     *         <li><u>DocFromURI</u>&nbsp;<i>ESDB URI source documents</i>&nbsp;(Default : no default)</li>
     *         <li><u>DocFromPrfURI</u>&nbsp;<i>ESPRF URI Profile for source object documents</i>&nbsp;(Default : no default)</li>
     *         <li><u>NodeID</u>&nbsp;<i>Node identifier</i>&nbsp;(Default : no default)</li>
     *         <li><b><u>Return</u></b>&nbsp;<i>XML String description</i></li>
     *       </ul>
     *     </li>
     *   </ul>
     * </ol>
     */
   public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        clsParams params = null;
        try {
            params = new clsParams(request, response, getServletContext());
            // - CheckTemplate doit etre appelee a chaque fois que la servlet a besoin d'afficher
            //   des donnees en utilisant un template
            // - InitParams permet de lire les parametres (de "request" ou blocs de
            //   parametres dans les templates)
            // - CheckParams verifier la presence et les droits d'acces sur les sources de donnees
            if (params.checkTemplate() && params.initParams() && params.checkParams()) {
                HashtableParams htParams = params.getVector().firstElement();
                String sService          = getParam(htParams, "HDSService"   , "");
                String sCommand          = getParam(htParams, "Command"      , "");
                String sHdsDBName        = getParam(htParams, "HDSDBName"    , clsStaticData.dPortalDBName);

                if (!sService.equals("")) {
                    if (!sCommand.equals("")) {
                        boolean bProcessXML = true;
                        Element eltReturnFm = null;
                        if (sService.equalsIgnoreCase("HDSRights")) {
                            eltReturnFm = doRightsService(htParams,sCommand,sHdsDBName);
                        } else if (sService.equalsIgnoreCase("HDSMigration")) {
                            if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), new hdsParams(sHdsDBName))) {
                                eltReturnFm = doMigrationService(htParams,sCommand,params,sHdsDBName);
                            }
                            else {
                                bProcessXML = false;
                                htParams.remove("redirect");
                                showMessage(params, "YouMustBeHdsAdmin", clsMessage.ERR_MESSAGE);
                            }
                        } else if (sService.equalsIgnoreCase("HDSHelp")) {
                            eltReturnFm = doHelpService(sCommand);
                        } else if (sService.equalsIgnoreCase("HDSParams")) {
                            if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), new hdsParams(sHdsDBName))) {
                                eltReturnFm = doParamsService(htParams,sCommand,sHdsDBName);
                            }
                            else {
                                bProcessXML = false;
                                htParams.remove("redirect");
                                showMessage(params, "YouMustBeHdsAdmin", clsMessage.ERR_MESSAGE);
                            }
                        } else if (sService.equalsIgnoreCase("HDSRules")) {
                            if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), new hdsParams(sHdsDBName))) {
                                eltReturnFm = doMngRulesObj(htParams,sCommand,sHdsDBName);
                            }
                            else {
                                bProcessXML = false;
                                htParams.remove("redirect");
                                showMessage(params, "YouMustBeHdsAdmin", clsMessage.ERR_MESSAGE);
                            }
                        } else if (sService.equalsIgnoreCase("HDSStd")) {
                            if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), new hdsParams(sHdsDBName))) {
                                eltReturnFm = doInitStd(htParams,sCommand,sHdsDBName);
                            }
                            else {
                                bProcessXML = false;
                                htParams.remove("redirect");
                                showMessage(params, "YouMustBeHdsAdmin", clsMessage.ERR_MESSAGE);
                            }
                        } else if (sService.equalsIgnoreCase("HDSMngCfgs")) {
                            if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), new hdsParams(sHdsDBName))) {
                                eltReturnFm = doMngCfgs(htParams,sCommand,sHdsDBName);
                            }
                            else {
                                bProcessXML = false;
                                htParams.remove("redirect");
                                showMessage(params, "YouMustBeHdsAdmin", clsMessage.ERR_MESSAGE);
                            }
                        } else if (sService.equalsIgnoreCase("HDSDiag")) {
                            if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), new hdsParams(sHdsDBName))) {
                                eltReturnFm = doDiag(htParams,sCommand,sHdsDBName);
                            }
                            else {
                                bProcessXML = false;
                                htParams.remove("redirect");
                                showMessage(params, "YouMustBeHdsAdmin", clsMessage.ERR_MESSAGE);
                            }
                        } else if (sService.equalsIgnoreCase("HDSCleaner")) {
                            if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), new hdsParams(sHdsDBName))) {
                                eltReturnFm = doCleaner(htParams,sCommand);
                            }
                            else {
                                bProcessXML = false;
                                htParams.remove("redirect");
                                showMessage(params, "YouMustBeHdsAdmin", clsMessage.ERR_MESSAGE);
                            }
                        } else if (sService.equalsIgnoreCase("HDSTools")) {
                            if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), new hdsParams(sHdsDBName))) {
                                eltReturnFm = doTools(htParams,sCommand);
                            }
                            else {
                                bProcessXML = false;
                                htParams.remove("redirect");
                                showMessage(params, "YouMustBeHdsAdmin", clsMessage.ERR_MESSAGE);
                            }
                        } else if (sService.equalsIgnoreCase("HDSPRF")) {
                            eltReturnFm = doPrf(htParams,sCommand);
                        } else if (sService.equalsIgnoreCase("HDSProject")) {
                            if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), new hdsParams(sHdsDBName))) {
                                eltReturnFm = doProject(htParams,sCommand,params,sHdsDBName);
                            }
                            else {
                                bProcessXML = false;
                                htParams.remove("redirect");
                                showMessage(params, "YouMustBeHdsAdmin", clsMessage.ERR_MESSAGE);
                            }
                        } else if (sService.equalsIgnoreCase("HDSURI")) {
                            eltReturnFm = doURI(htParams,sCommand);
                        } else if (sService.equalsIgnoreCase("HDSALLViews")) {
                            eltReturnFm = doALLViews(htParams);
                        } else if (sService.equalsIgnoreCase("HDSData")) {
                            eltReturnFm = doHDSData(htParams,sCommand, params);
                        } else if (sService.equalsIgnoreCase("HDSDeploy")) {
                            bProcessXML = false;
                            if (hdsTools.isHdsAdmin(CurrentESSession.getUserCode(), new hdsParams(sHdsDBName))) {
                                doDeploy(request, response, params);
                            } else {
                                htParams.remove("redirect");
                                showMessage(params, "YouMustBeHdsAdmin", clsMessage.ERR_MESSAGE);
                            }
                        }
                        if (!getParam(htParams,"redirect", "").equals("")) {
                            doRedirect(params);
                        } else {
                            if (bProcessXML) {
                                if (eltReturnFm != null) {
                                    Document    dRoot  = null;
                                    dRoot = new Document(eltReturnFm);
                                    processXML(params,dRoot,"HDSDOM");
                                } else {
                                    showMessage (params, "Failed command", new String [] {sCommand}, clsMessage.ERR_MESSAGE);
                                }
                            }
                        }
                    } else {
                        showMessage(params, "MustSupplyService", clsMessage.ERR_MESSAGE);
                    }
                } else {
                    showMessage(params, "MustSupplyService", clsMessage.ERR_MESSAGE);
                }
            }
        } catch (Exception e) {
            showMessage(params, e);
        } finally {
            clsParams.close(params);
        }
    }

   /**
    * get DBTable view based on view mode (VIEW or UPDATE ...) and the right on table
    * @param htParam
    * @return
    * <XMP>
    *
    * <VIEWS>
    *   <View>
    *      <DBName></DBName>
    *      <DBTable></DBTable>
    *      <TBName></TBName>
    *      <Description></Description>
    *      <TBDescr></TBDescr>
    *      <PRFDescr></PRFDescr>
    *      <ProfileURI></ProfileURI>
    *      <ServiceName></ServiceName>
    *      <Category><Category>
    *    </View>
    *   ...
    * </VIEWS>
    * </XMP>
    */
    private Element doALLViews(HashtableParams htParam) {
        String FormType = htParam.getString("FormType");
        if(FormType == null || FormType.length() == 0){
            FormType = "VIEW";
        }
        String ObjectPrfURI = htParam.getString("ObjectPrfURI");
        String str[] = ObjectPrfURI.split("/");
        prfProfileAPI objProfile = null;
        String DBName = null;
        String TBName = null;
        try {
            objProfile = new prfProfileAPI(str[str.length -1]);
            DBName = objProfile.profile().getProfileDBName();
            TBName = objProfile.profile().getProfileDBTable();
        } catch (Exception e) {
            e.printStackTrace();
        }


        if( DBName == null ||  DBName.length() == 0 ){
            DBName = htParam.getString("DBName");
        }
        if( TBName == null ||  TBName.length() == 0 ){
            TBName = htParam.getString("TBName");
        }
        Element Views = ESATools.getESViews( DBName, TBName, FormType, "ihm");

         if( Views.getChildren().size() > 1){
             return Views;
         }else{
             return new Element("VIEWS");
         }

    }


    private void doDeploy(HttpServletRequest request, HttpServletResponse response, clsParams params) {
        try {
            String sFileConfDir = "./deploy/deploy_hdsSol.xml";
            File file = new File(clsStaticData.getServerPath(sFileConfDir));
            if (file.exists()) {
                DeployManager dm = new DeployManager(file, false);
                if (!dm.isdeployed()) {
                    File tplFile = dm.getDeployTemplate();
                    Template template = new Template(request, response);
                    template.load(tplFile);

                    params.setTemplate(template);
                    Element configuration = dm.getConfiguration();
                    Element eltfilepath = new Element("filepath");
                    eltfilepath.setText(sFileConfDir);
                    configuration.addContent(eltfilepath);
                    template.xmlToFreeMarker(configuration, configuration.getName(), params.getFMRoot());
                    template.processByFM(params.getFMRoot(), params.getPrintWriter());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
   /**
    * Standard initialization
    * Initialize or import HDS data from XML description
    * Export HDS configuration in XML description
    * @param htParams hash parameters
    * @param sCommand ImpCfg / ExpCfg / Import / Export / InitSPL / ImportSPL
    * @param sHdsDBName HDS Database Name
    * @return JDOM Element (configuration description)
    */
    private Element doInitStd(HashtableParams htParams, String sCommand, String sHdsDBName) {
        Element eltReturn = null;
        if (sCommand.equalsIgnoreCase("ImpCfg")) {
            String sXmlCfgPath,sXmlCfgTreePath,sTagsList;
            hdsInitStds objHdsInit;
            sXmlCfgPath = hdsTools.getRelativePath(getParam(htParams,"XmlCfgPath",""));
            sXmlCfgTreePath = hdsTools.getRelativePath(getParam(htParams,"XmlTreeCfgPath",""));
            sTagsList = getParam(htParams,"TagsInit","");

            objHdsInit = new hdsInitStds(sHdsDBName,sXmlCfgPath,sXmlCfgTreePath);
            eltReturn = objHdsInit.initHDS(sTagsList);
            objHdsInit.close();
        } else if (sCommand.equalsIgnoreCase("ExpCfg")) {
            String sXmlTargetPath,sTagsList,sAppName,sHdsPath;
            hdsExpStds objHdsExpCfg;
            sXmlTargetPath = hdsTools.getRelativePath(getParam(htParams,"XmlTargetPath",""));
            hdsTools.createPath(sXmlTargetPath);
            sTagsList = getParam(htParams,"TagsInit","");
            sAppName = getParam(htParams,"AppName","");
            sHdsPath = getParam(htParams,"HdsPath","");
            objHdsExpCfg = new hdsExpStds(sHdsDBName);
            objHdsExpCfg.exportCfg(sAppName,sHdsPath,sTagsList,sXmlTargetPath);
            eltReturn = objHdsExpCfg.getEltRes();
            objHdsExpCfg.close();
        } else if (sCommand.equalsIgnoreCase("Import")) {
            String sDirPath,sHdsPath,sXmlCfg,sXmlMapping;
            boolean bImportTree,bErase;
            hdsImport impObj;
            //long lNodeId;

            sDirPath = hdsTools.getRelativePath(getParam(htParams,"DirPath",""));
            sHdsPath = getParam(htParams,"HdsPath","");
            sXmlCfg = getParam(htParams,"XmlCfg","");
            sXmlMapping = getParam(htParams,"XmlMapping","");
            bImportTree = getParam(htParams,"ImportTree","true").equalsIgnoreCase("true");
            bErase = getParam(htParams,"Erase","false").equalsIgnoreCase("true");

            impObj = new hdsImport(sHdsDBName);
            if (sXmlMapping != null && sXmlMapping.length() > 0){
                impObj.setEqAttr(sXmlMapping);
            }
            impObj.setErase(bErase);
            if (bImportTree) {
                /*lNodeId = */impObj.importDir(sHdsPath,sDirPath,sXmlCfg);
            } else {
                impObj.importFiles(sDirPath, sXmlCfg);
            }
            eltReturn = impObj.getEltRes();
            impObj.close();
        } else if (sCommand.equalsIgnoreCase("Export")) {
            String sDirPath,sHdsPath;
            hdsExport expObj;

            sDirPath = hdsTools.getRelativePath(getParam(htParams,"DirPath",""));
            hdsTools.createPath(sDirPath);
            sHdsPath = getParam(htParams,"HdsPath","");

            expObj = new hdsExport(sHdsDBName);
            expObj.exportNode(sHdsPath,sDirPath);
            eltReturn = expObj.getEltRes();
            expObj.close();
        }
        else if (sCommand.equalsIgnoreCase("ExportZipToRcd")) {
            String sDirPath, sHdsPath;
            hdsExport expObj;

            sDirPath = hdsTools.getRelativePath(getParam(htParams, "DirPath", ""));
            hdsTools.createPath(sDirPath);
            sHdsPath = getParam(htParams, "HdsPath", "");

            String sTbURI = getParam(htParams, "TableURI", "");
            String sURI = getParam(htParams, "URI", sTbURI);
            String sProfileURI = getParam(htParams, "ProfileURI", "");
            String sFieldsList = getParam(htParams, "FieldsList", "");
            String sZipName = getParam(htParams, "ZipName", "");
            boolean bPdf = getParam(htParams, "MergePDF", String.valueOf(false)).equals(String.valueOf(true));

            expObj = new hdsExport(sHdsDBName);
            if (sHdsPath.length() == 0) {
                long lNodeId = Long.parseLong(getParam(htParams, "NodeId", ""));
                expObj.exportNodeZip(lNodeId,
                                     sDirPath,
                                     sURI,
                                     sProfileURI,
                                     sZipName,
                                     sFieldsList,
                                     htParams,
                                     bPdf);
            }
            else {
                expObj.exportNodeZip(sHdsPath,
                                     sDirPath,
                                     sURI,
                                     sProfileURI,
                                     sZipName,
                                     sFieldsList,
                                     htParams,
                                     bPdf);
            }
            eltReturn = expObj.getEltRes();
            expObj.close();
        } else if (sCommand.equalsIgnoreCase("InitSPL")) {
            String sSplBasesNames;
            hdsSPL splObj;

            sSplBasesNames = getParam(htParams,"SplBases","");
            splObj = new hdsSPL(sHdsDBName);

            splObj.initCfg(sSplBasesNames);
            eltReturn = splObj.getEltRes();
            splObj.close();
        } else if (sCommand.equalsIgnoreCase("ImportSPL")) {
            String sSplBaseName,sSpoolId;
            hdsSPL splObj;

            sSplBaseName = getParam(htParams,"SplBase","");
            sSpoolId = getParam(htParams,"SpoolId","");

            splObj = new hdsSPL(sHdsDBName);
            if (sSplBaseName.equals("")) {
                splObj.importSpools();
            } else {
                splObj.importSpool(sSplBaseName,sSpoolId);
            }
            eltReturn = splObj.getEltRes();
            splObj.close();
        } else if (sCommand.equalsIgnoreCase("Clean")) {
            boolean bDrop = getParam(htParams,"Drop","false").equalsIgnoreCase("true");
            hdsClean objClean;
            objClean = new hdsClean(sHdsDBName);
            if (bDrop) {
                eltReturn = objClean.dropTables();
            } else {
                eltReturn = objClean.cleanTables();
            }
        }
        return eltReturn;
    }
    /**
     * Standard initialization
     * Initialize or import HDS data from XML description
     * Export HDS configuration in XML description
     * @param htParams hash parameters
     * @param sCommand AddCfg / ExpCfg / GetCfgs / ImportCfg
     * @param sHdsDBName HDS Database Name
     * @return JDOM Element (configuration description)
     */
    private Element doMngCfgs(HashtableParams htParams, String sCommand, String sHdsDBName) {
         Element eltReturn = null;
         hdsMngCfgs objMngCfgs;
         objMngCfgs = new hdsMngCfgs();
         if (sCommand.equalsIgnoreCase("GetCfgs")) {
             eltReturn = objMngCfgs.getHdsCfgs();
         } else if (sCommand.equalsIgnoreCase("AddCfg")) {
             String sCfgLabel = getParam(htParams,"Label","");
             String sDescription = getParam(htParams,"Description","");
             String sAppName = getParam(htParams,"AppName","");
             String sInitialFolders = getParam(htParams,"InitialFolders","");
             String sDataFolders = getParam(htParams,"DataFolders","");
             eltReturn = objMngCfgs.addHdsCfg(sCfgLabel,sDescription,sHdsDBName,sAppName,sInitialFolders,sDataFolders);
         } else if (sCommand.equalsIgnoreCase("ExpCfg")) {
             String sAppName = getParam(htParams,"AppName","");
             String sInitialFolders = getParam(htParams,"InitialFolders","");
             String sDataFolders = getParam(htParams,"DataFolders","");
             eltReturn = objMngCfgs.expHdsCfg(sHdsDBName,sAppName,sInitialFolders,sDataFolders);
         } else if (sCommand.equalsIgnoreCase("ImportCfg")) {
             String sCfgLabel = getParam(htParams,"Label","");
             eltReturn = objMngCfgs.importCfg(sHdsDBName,sCfgLabel);
         } else if (sCommand.equalsIgnoreCase("deployService")) {
             String sConfDir = getParam(htParams,"ConfDir","./app/hds/service");
             DeployHds objDeploy = new DeployHds(sConfDir,hdsTools.getHDSService().getServiceName());
             boolean bRet = objDeploy.deployServiceCfgs();
             eltReturn = new Element("HDSMngCfgs");
             eltReturn.addContent(formatRes("deployService",bRet));
         } else if (sCommand.equalsIgnoreCase("exportService")) {
             String sConfDir = getParam(htParams,"ConfDir","./app/hds");
             DeployHds objDeploy = new DeployHds(sConfDir,hdsTools.getHDSService().getServiceName());
             boolean bRet = objDeploy.exportServiceCfgs();
             eltReturn = new Element("HDSMngCfgs");
             eltReturn.addContent(formatRes("deployService",bRet));
         }
         return eltReturn;
     }
     /**
      * Use PRF Service
      * @param htParams hash parameters
      * @param sCommand See Javadoc
      * @return JDOM Element
      */
    private Element doPrf(HashtableParams htParams, String sCommand) {
         Element eltReturn = null;
         if (sCommand.equalsIgnoreCase("GetColors")) {
             String sPrfDBName = getParam(htParams,"PRFDBName",prfTools.getPRFService().getPrfDBName());
             try {
                 prfMngProfileHDS objMngProfileHDS = (prfMngProfileHDS)prfFactory.getMngProfileServiceInstance(sPrfDBName,hdsTools.getHDSService().getServiceName());
                 eltReturn = objMngProfileHDS.getIdColor();
             } catch (Exception e) {
                e.printStackTrace();
            }

         }
         return eltReturn;
     }
     /**
      * Format To JDOM an Exception
      * <XMP>
      *   <ERROR><![CDATA[]]></ERROR>
      * </XMP>
      * @param e Exception to format
      * @return JDOM Element
      */
     private Element formatException(Exception e) {
         Element eltReturn;
         CDATA dataException;
         eltReturn = new Element("ERROR");
         dataException = new CDATA(e.getMessage());
         eltReturn.addContent(dataException);
         return eltReturn;
     }
     /**
      * Format info command
      * <XMP>
      *   <Info>
      *     <Command><![CDATA[]]></Command>
      *     <Return><![CDATA[]]></Return>
      *   </Info>
      * </XMP>
      * @param sCommand Command value
      * @param sResValue return of command
      * @return JDOM Element
      */
     private Element formatRes(String sCommand, boolean bOk) {
         Element eltReturn,eltCmd,eltRes;
         CDATA dataCmd,dataRes;
         eltReturn = new Element("Info");
         eltCmd = new Element("Command");
         eltRes = new Element("Return");
         dataCmd = new CDATA(sCommand);
         dataRes = new CDATA(bOk?"true":"false");
         eltCmd.addContent(dataCmd);
         eltRes.addContent(dataRes);
         eltReturn.addContent(eltCmd);
         eltReturn.addContent(eltRes);
         return eltReturn;
     }

    private Element doURI(HashtableParams htParams, String sCommand) {
         Element eltReturn = new Element("HDSURI");
         if (sCommand.equalsIgnoreCase("canAccess")) {
             String sURI = getParam(htParams,"URI","");
             try {
                 ESURI uri = URISolver.resolve(sURI);
                 if (sURI.startsWith(HDS.SCHEME_PART)) {
                     HDS hdsUri = (HDS)uri;
                     hdsUri.isValidPath();
                 } else {
                     uri.isValid();
                 }
                 eltReturn.addContent(formatRes(sCommand,true));
             } catch (Exception e) {
                 eltReturn.addContent(formatRes(sCommand,false));
                 eltReturn.addContent(formatException(e));
                 e.printStackTrace();
             }
         }
         return eltReturn;
     }

    private Element doHDSData(HashtableParams htParams, String sCommand, clsParams params) {
         Element eltReturn = hdsTools.eltReturn(hdsTools.infoReturn._lError,null);
         try {
             if (sCommand.equalsIgnoreCase("dupplicateDoc")) {
                 String sObjectURI     = getParam(htParams,"ObjectURI","");
                 String sDocFromURI    = getParam(htParams,"DocFromURI","");
                 String sDocFromPrfURI = getParam(htParams,"DocFromPrfURI","");
                 String sNodeID        = getParam(htParams,"NodeID","-1");
                 String  sHdsDBName    = getParam(htParams,"DefaultDBName",clsStaticData.dPortalDBName);
                 hdsObject objHdsObject  = null;

                 prfProfileHDSAPI objPrfHds = null;
                 ESPRF uriPrf = new ESPRF(sDocFromPrfURI);
                 objPrfHds = (prfProfileHDSAPI)prfFactory.getProfileServiceAPIInstance(uriPrf.getPart(ESPRF.PART_PRFDBNAME),
                                                                                       hdsTools.getHDSService().getServiceName(),
                                                                                       uriPrf.getPart(ESPRF.PART_PRFCODE));
                 if (objPrfHds.isInsertPerm()) {
                     // Gerer les droits de l'objet en fonction de son pere
                     // Dans ce cas on cherche un element de reference pour les droits
                     String sEltRefURI;
                     prfProfileHDSAPI objPrfRefHds;
                     long lNodeId;
                     sEltRefURI = null;
                     objPrfRefHds = null;
                     lNodeId = -1;
                     if (sNodeID != null && sNodeID.length() > 0) {
                         lNodeId = Long.parseLong(sNodeID);
                         try {
                            Vector<Object> vectRefInfos;
                             HdsTrVw treeView = new HdsTrVw(CurrentESSession.getUserCode(),sHdsDBName);
                             treeView.setParams(params);
                             vectRefInfos = treeView.getEltRefInfos(lNodeId);
                             if (vectRefInfos != null) {
                                 sEltRefURI = (String)vectRefInfos.get(0);
                                 objPrfRefHds = (prfProfileHDSAPI)vectRefInfos.get(3);
                             }
                             treeView.close();
                         }
                         catch (Exception e) {
                             e.printStackTrace();
                         }
                     }
                     hdsObject objHdsRefObject = null;
                     if (objPrfRefHds != null && sEltRefURI != null) {
                         objHdsRefObject = new hdsObject(sHdsDBName,(ESDB)URISolver.resolve(sEltRefURI),null,objPrfRefHds);
                     }
    
                     objHdsObject = new hdsObject(sHdsDBName,(ESDB)URISolver.resolve(sDocFromURI),objHdsRefObject,objPrfHds);
                     objHdsObject.dupliqDocs(sObjectURI);
                 } else {
                     clsStaticData.tra.error(ESATools.translate("NoRightToInsert"));
                 }
                 eltReturn = hdsTools.eltReturn(hdsTools.infoReturn._lOk,null);
             } else if (sCommand.equalsIgnoreCase("rightsObject")) {
                 String sObjectURI    = getParam(htParams,"ObjectURI","");
                 String sObjectPrfURI = getParam(htParams,"ObjectPrfURI","");
                 String  sHdsDBName   = getParam(htParams,"DefaultDBName",clsStaticData.dPortalDBName);
                 prfProfileHDSAPI objPrfHds = null;
                 ESPRF uriPrf = new ESPRF(sObjectPrfURI);
                 objPrfHds = (prfProfileHDSAPI)prfFactory.getProfileServiceAPIInstance(uriPrf.getPart(ESPRF.PART_PRFDBNAME),
                                                                                       hdsTools.getHDSService().getServiceName(),
                                                                                       uriPrf.getPart(ESPRF.PART_PRFCODE));
                 hdsObject objHdsObject  = null;
                 objHdsObject = new hdsObject(sHdsDBName,(ESDB)URISolver.resolve(sObjectURI),null,objPrfHds);
                 eltReturn = objHdsObject.getRights();
             }
         }catch (Exception e) {
             eltReturn = hdsTools.eltReturn(hdsTools.infoReturn._lOk,e.getMessage());
             e.printStackTrace();
         }
         return eltReturn;
     }

    private Element doProject(
                              HashtableParams htParams,
                              String sCommand,
                              clsParams params,
                              String sHdsDBName) {
         Element eltReturn = null;
         Element eltCommand, eltRes;

         eltReturn = new Element("hdsProject");
         eltCommand = new Element("Command");
         eltRes = new Element("Return");
         eltCommand.setText(sCommand);

         hdsProject objHdsProject;
         objHdsProject = new hdsProject(sHdsDBName);
         if (sCommand.equalsIgnoreCase("Clean")) {
             String sNodePath = getParam(htParams,"NodePath","");
             boolean bPutObjectsInList = getParam(htParams,"PutObjectsInList",String.valueOf(false)).equals(String.valueOf(true));
             if (!sNodePath.equals("")) {
                 eltRes.addContent(String.valueOf(objHdsProject.cleanProject(sNodePath,bPutObjectsInList)));
             }
         } else if (sCommand.equalsIgnoreCase("AddXmlList")) {
             String sXmlList = getParam(htParams,"XmlList","");
             long lRes;
             lRes = objHdsProject.addObjectsToLst(params,sXmlList);
             eltRes.setText(String.valueOf(lRes));
         } else if (sCommand.equalsIgnoreCase("AddToList")) {
             String sDBName = getParam(htParams,"DBName",clsStaticData.dPortalDBName);
             String sTableName = getParam(htParams,"TableName","");
             String sFilter = getParam(htParams,"Filter","");
             String sProfileURI = getParam(htParams,"ProfileURI","");
             String sFieldName_Label = getParam(htParams,"LabelFieldName","");
             int iRes;
             iRes = objHdsProject.addObjectsToLst(params,sDBName,sTableName,sFilter,sProfileURI,sFieldName_Label);
             eltRes.setText(String.valueOf(iRes));
         } else if (sCommand.equalsIgnoreCase("ExecFromList")) {
             String sRuleMode = getParam(htParams,"RuleMode","");
             String sMaxObjects = getParam(htParams,"MaxObjects","10000");
             int iMaxObjects;
             try {
                 iMaxObjects = Integer.parseInt(sMaxObjects);
             } catch (Exception e) {
                e.printStackTrace();
                iMaxObjects = 10000;
             }
             int iRes;
             iRes = objHdsProject.putObjects(iMaxObjects,sRuleMode,true);
             eltRes.setText(String.valueOf(iRes));
         } else if (sCommand.equalsIgnoreCase("ExecFullFromList")) {
             String sRuleMode = getParam(htParams,"RuleMode","");
             String sStep = getParam(htParams,"Step","5000");
             int iStep;
             try {
                 iStep = Integer.parseInt(sStep);
             } catch (Exception e) {
                e.printStackTrace();
                iStep = 10000;
             }
             long lRes;
             lRes = objHdsProject.putObjects(sRuleMode,iStep,true);
             eltRes.setText(String.valueOf(lRes));
         } else if (sCommand.equalsIgnoreCase("PutObjects")) {
             String sDBName = getParam(htParams,"DBName",clsStaticData.dPortalDBName);
             String sTableName = getParam(htParams,"TableName","");
             String sFilter = getParam(htParams,"Filter","");
             String sProfileURI = getParam(htParams,"ProfileURI","");
             String sFieldName_Label = getParam(htParams,"LabelFieldName","");
             String sRuleMode = getParam(htParams,"RuleMode","");
             String sStep = getParam(htParams,"Step","10000");
             int iStep;
             long lRes;
             try {
                 iStep = Integer.parseInt(sStep);
             } catch (Exception e) {
                e.printStackTrace();
                iStep = 10000;
             }
             lRes = objHdsProject.putObjects(params,sDBName,sTableName,sFilter,sProfileURI,sFieldName_Label,sRuleMode,iStep);
             eltRes.setText(String.valueOf(lRes));
         }
         eltReturn.addContent(eltCommand);
         eltReturn.addContent(eltRes);
         return eltReturn;
     }

    /**
     * Manage rights o nodes and elements
     * @param htParams hash parameters
     * @param sCommand Set or get Rights
     * @param sHdsDBName HDS databse Name
     * @return JDOM Element
     */
    private Element doRightsService(
                                    HashtableParams htParams,
                                    String sCommand,
                                    String sHdsDBName) {
        Element eltReturn = null;
        String sXmlRights,sDKey,sTableName,sDBName,sType,sObjectPrfURI;
        boolean bGetProfilesRights;

        sXmlRights = getParam(htParams,"XmlRights","");
        sDBName = getParam(htParams,"RecordDBName",sHdsDBName);
        sTableName = getParam(htParams,"RecordTableName","");
        sDKey = getParam(htParams,"RecordDkey","");
        sType = getParam(htParams,"Type","");
        sObjectPrfURI = getParam(htParams,"ObjectPrfURI","");
        bGetProfilesRights = getParam(htParams,"ProfilesRights","false").equalsIgnoreCase("true");
        if (sType.equalsIgnoreCase("Node")) {
            hdsNodeRight nodeRight;
            DBUtil dbHds;
            dbHds = null;
            try {
                dbHds = new DBUtil(sHdsDBName);
                nodeRight = new hdsNodeRight(dbHds,null);
                if (sCommand.equalsIgnoreCase("SetRights")) {
                    boolean[] rights = nodeRight.getArrayRights(sDKey, bGetProfilesRights);
                    if (rights[infoRightsNode._cstNumRights]) {
                        eltReturn = nodeRight.setRights(sDKey,sXmlRights,bGetProfilesRights);
                    }
                    else {
                        eltReturn = nodeRight.getDisconnectedRights();
                    }
                }
                else if (sCommand.equalsIgnoreCase("GetRights")) {
                    boolean[] rights = nodeRight.getArrayRights(sDKey, bGetProfilesRights);
                    if (rights[infoRightsNode._cstNumRights]) {
                        eltReturn = nodeRight.getRights(sDKey,bGetProfilesRights);
                    }
                    else {
                        eltReturn = nodeRight.getDisconnectedRights();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                DBUtil.close(dbHds);
            }
        } else if (sType.equalsIgnoreCase("Object")) {
            String sPart1,sPart2;
            sPart1 = sDBName;
            sPart2 = sTableName;
            try {
                ESPRF uriPrf = new ESPRF(sObjectPrfURI);
                sPart1 = uriPrf.getPart(ESPRF.PART_PRFDBNAME);
                sPart2 = uriPrf.getPart(ESPRF.PART_PRFCODE);
            } catch (Exception e) {
                e.printStackTrace();
            }
            hdsObjectRight objectRight;
            objectRight = new hdsObjectRight(sHdsDBName);
            if (sCommand.equalsIgnoreCase("SetRights")) {
                boolean[] rights = objectRight.getArrayRights(sPart1, sPart2, sDKey, bGetProfilesRights);
                if (rights[infoRightsObject._cstNumRights]) {
                    eltReturn = objectRight.setRights(sPart1, sPart2, sDKey, sXmlRights, bGetProfilesRights);
                }
                else {
                    eltReturn = objectRight.getDisconnectedRights();
                }
            } else if (sCommand.equalsIgnoreCase("SetRightsVerifParams")) {
                boolean[] rights = objectRight.getArrayRights(sPart1, sPart2, sDKey, bGetProfilesRights);
                if (rights[infoRightsObject._cstNumRights]) {
                    eltReturn = objectRight.setRightsVerifParams(sPart1, sPart2, sDKey, sXmlRights, bGetProfilesRights);
                }
                else {
                    eltReturn = objectRight.getDisconnectedRights();
                }
            } else if (sCommand.equalsIgnoreCase("GetRights")) {
                boolean[] rights = objectRight.getArrayRights(sPart1, sPart2, sDKey, bGetProfilesRights);
                if (rights[infoRightsObject._cstNumRights]) {
                    eltReturn = objectRight.getRights(sPart1, sPart2, sDKey, bGetProfilesRights);
                }
                else {
                    eltReturn = objectRight.getDisconnectedRights();
                }
            }
        }
        return eltReturn;
    }
    /**
     * Manage difference betwenn HDS version
     * @param htParams hash parameters
     * @param sCommand All migration commands
     * @param params Servlet Parameters
     * @param sHdsDBName HDS Database Name
     * @return JDOM Element
     */
    private Element doMigrationService(
                                       HashtableParams htParams,
                                       String sCommand,
                                       clsParams params,
                                       String sHdsDBName) {
        Element eltReturn = null;
        String sNumMigr;

        sNumMigr = getParam(htParams,"Version","0");
        if (sNumMigr.equals("0")) {
            hdsMigration0 hdsCreateTables;
            hdsCreateTables = new hdsMigration0(sHdsDBName);
            if (sCommand.equalsIgnoreCase("CreateTables")) {
                boolean bErase = getParam(htParams,"Erase","false").equalsIgnoreCase("true");
                hdsCreateTables.createTables(bErase);
            }
            else if (sCommand.equalsIgnoreCase("CreateTable")) {
                String sTableName = getParam(htParams,"TableName","");
                boolean bErase = getParam(htParams,"Erase","false").equalsIgnoreCase("true");
                hdsCreateTables.createTable(sTableName,bErase);
            }
            else if (sCommand.equalsIgnoreCase("CreateIndexes")) {
                boolean bErase = getParam(htParams,"Erase","false").equalsIgnoreCase("true");
                hdsCreateTables.createIndexes(bErase);
            }
            else if (sCommand.equalsIgnoreCase("CreateIndex")) {
                String sTableName = getParam(htParams,"TableName","");
                boolean bErase = getParam(htParams,"Erase","false").equalsIgnoreCase("true");
                hdsCreateTables.createIndex(sTableName,bErase);
            }
            eltReturn = hdsCreateTables.getResElement();
            hdsCreateTables.close();
        } else if (sNumMigr.equals("1")) {
            String sTableName,sWhere;
            hdsMigration1 rightMigration;

            rightMigration = new hdsMigration1(sHdsDBName);
            if (sCommand.equalsIgnoreCase("Migration")) {
                sTableName = getParam(htParams,"TableName","");
                sWhere = getParam(htParams,"Where","");
                rightMigration.runMigration(sTableName,sWhere);
            }
            else if (sCommand.equalsIgnoreCase("CreateTables")) {
                boolean bErase = getParam(htParams,"Erase","false").equalsIgnoreCase("true");
                rightMigration.createRightTables(bErase);
            }
            eltReturn = rightMigration.getResElement();
            rightMigration.close();
        } else if (sNumMigr.equals("2")) {
            hdsMigration2 migr2;

            migr2 = new hdsMigration2(sHdsDBName);
            if (sCommand.equalsIgnoreCase("Migration")) {
                migr2.modifiyHDSStat();
            } else if (sCommand.equalsIgnoreCase("Forms")) {
                migr2.updProfilesTableForms();
            } else if (sCommand.equalsIgnoreCase("DeclFolder")) {
                migr2.declHDSNODE();
            } else if (sCommand.equalsIgnoreCase("MigrFolder")) {
                migr2.modifiyHDSNode();
            } else if (sCommand.equalsIgnoreCase("RightsNodeRef")) {
                String sNodeId = getParam(htParams,"NodeId","");
                if (sNodeId.equals("")) {
                    migr2.rightNodeRefMigration();
                } else {
                    migr2.rightNodeRefMigration(sNodeId);
                }
            }
            eltReturn = migr2.getResElement();
            migr2.close();
        } else if (sNumMigr.equals("3")) {
            hdsMigration3 migr3;

            migr3 = new hdsMigration3(sHdsDBName);
            if (sCommand.equalsIgnoreCase("UpdProfiles")) {
                migr3.modifiyHDSDataType();
            } else if (sCommand.equalsIgnoreCase("")) {
            }
            eltReturn = migr3.getResElement();
            migr3.close();
        } else if (sNumMigr.equals("4")) {
            hdsMigration4 migr4;

            migr4 = new hdsMigration4(sHdsDBName,params);
            if (sCommand.equalsIgnoreCase("CheckPrfMigr")) {
                migr4.checkPrfMigration();
            } else if (sCommand.equalsIgnoreCase("createPrf")) {
                migr4.createProfiles();
            } else if (sCommand.equalsIgnoreCase("migrMenus")) {
                migr4.migrMenus();
            } else if (sCommand.equalsIgnoreCase("migrDatas")) {
                String sProfileCode  = getParam(htParams,"ProfileCode","");
                String sStep         = getParam(htParams,"Step","100000");
                boolean bCheckRes    = getParam(htParams,"CheckRes","true").equalsIgnoreCase("true");
                long lStep;
                try {
                    lStep = Long.parseLong(sStep);
                } catch (Exception e) {
                    e.printStackTrace();
                    lStep = 100000;
                }
                migr4.migrDatas(sProfileCode,lStep,bCheckRes);
            } else if (sCommand.equalsIgnoreCase("DoPrfMigr")) {
                boolean bDataLst     = getParam(htParams,"DataLst","false").equalsIgnoreCase("true");
                boolean bObjectRight = getParam(htParams,"ObjectRight","false").equalsIgnoreCase("true");
                boolean bObjRules    = getParam(htParams,"ObjRules","false").equalsIgnoreCase("true");
                boolean bNodesType   = getParam(htParams,"NodesType","false").equalsIgnoreCase("true");
                boolean bNodesAssoc  = getParam(htParams,"NodesAssoc","false").equalsIgnoreCase("true");
                String sProfileCode  = getParam(htParams,"ProfileCode","");
                boolean bCheckRes    = getParam(htParams,"CheckRes","true").equalsIgnoreCase("true");
                migr4.doPrfMigration(sProfileCode,
                                     bDataLst,
                                     bObjectRight,
                                     bObjRules,
                                     bNodesType,
                                     bNodesAssoc,
                                     bCheckRes);


            }
            eltReturn = migr4.getResElement();
            migr4.close();
        }
        return eltReturn;
    }
    private Element doHelpService(String sCommand) {
        Element eltReturn = null;
        if (sCommand != null) {

        }
        return eltReturn;
    }
    /**
     * Manage HDS rules
     * @param htParams hash parameters
     * @param sCommand Get, add, update, put, ...
     * @param sHdsDBName HDS Database Name
     * @return JDOM Element
     */
    private Element doMngRulesObj(
                                  HashtableParams htParams,
                                  String sCommand,
                                  String sHdsDBName) {
        Element eltReturn = null;
        String sRuleDkey,sSqlRule,sNodeName,sNodeSkel,sNodeDest,sPath,sTruncPath;
        String sSepPath,sDBName,sTableName,sDataType,sObjDkey,sRuleName,sObjName;
        String sMode,sAisRef,sQry,sPattern;

        sRuleDkey = getParam(htParams,"RuleId","-1");
        sRuleName = getParam(htParams,"RuleName",null);
        sObjDkey = getParam(htParams,"ObjectId","-1");
        sSqlRule = getParam(htParams,"SQLRule",null);
        sQry = getParam(htParams,"Query",null);
        sNodeName = getParam(htParams,"NodeName",null);
        sNodeSkel = getParam(htParams,"NodeSkel","-1");
        sNodeDest = getParam(htParams,"NodeDest","-1");
        sPath = getParam(htParams,"Path",null);
        sSepPath = getParam(htParams,"SepPath",null);
        sDBName = getParam(htParams,"ObjDBName",null);
        sTableName = getParam(htParams,"ObjTableName",null);
        sDataType = getParam(htParams,"ObjDataType","-1");
        sTruncPath = getParam(htParams,"TruncPath",null);
        sMode = getParam(htParams,"RuleMode",null);
        sAisRef = getParam(htParams,"AisRef",null);
        sObjName = getParam(htParams,"ObjLabel",null);
        sPattern = getParam(htParams,"ObjPattern","-1");
        boolean bDetachObj = getParam(htParams,"DetachObj","false").equalsIgnoreCase("true");

        hdsRulesObj ruleObj;
        ruleObj = new hdsRulesObj(sHdsDBName);
        if (sCommand.equalsIgnoreCase("addObjRule")) {
            eltReturn = ruleObj.addRule(sRuleName,
                                        sSqlRule,
                                        sPath,
                                        sSepPath,
                                        sTruncPath,
                                        sNodeName,
                                        sNodeSkel,
                                        sNodeDest,
                                        sDBName,
                                        sTableName,
                                        sDataType,
                                        sMode,
                                        sAisRef,
                                        sPattern);
        } else if (sCommand.equalsIgnoreCase("dispObjRule")) {
            eltReturn = ruleObj.dispRule(Long.parseLong(sRuleDkey));
        } else if (sCommand.equalsIgnoreCase("modifObjRule")) {
            eltReturn = ruleObj.modifRule(Long.parseLong(sRuleDkey),
                                        sRuleName,
                                        sSqlRule,
                                        sPath,
                                        sSepPath,
                                        sTruncPath,
                                        sNodeName,
                                        sNodeSkel,
                                        sNodeDest,
                                        sDBName,
                                        sTableName,
                                        sDataType,
                                        sMode,
                                        sAisRef,
                                        sPattern);
        } else if (sCommand.equalsIgnoreCase("deleteObjRule")) {
            eltReturn = ruleObj.deleteRule(Long.parseLong(sRuleDkey));
        } else if (sCommand.equalsIgnoreCase("ListObjRule")) {
            sDataType = getParam(htParams,"ObjDataType",null);
            eltReturn = ruleObj.listRules(sTableName,sDataType);
        } else if (sCommand.equalsIgnoreCase("applyMask")) {
        } else if (sCommand.equalsIgnoreCase("putObj")) {
            boolean bDone;
            bDone = false;
            String sObjPrfURI = getParam(htParams,"ObjectPrfURI",null);
            if (sObjPrfURI != null && !sObjPrfURI.equals("")) {
                try {
                    ESPRF uriPrf = new ESPRF(sObjPrfURI);
                    prfProfileHDSAPI objHDsProfile = (prfProfileHDSAPI)prfFactory.getProfileServiceAPIInstance(uriPrf.getPart(ESPRF.PART_PRFDBNAME),hdsTools.getHDSService().getServiceName(),uriPrf.getPart(ESPRF.PART_PRFCODE));
                    eltReturn = ruleObj.putObject(sDBName,
                                                  sTableName,
                                                  sObjDkey,
                                                  objHDsProfile,
                                                  sMode,
                                                  bDetachObj,
                                                  sObjName);
                    bDone = true;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if (!bDone) {
                eltReturn = ruleObj.putObject(sDBName,
                                              sTableName,
                                              sObjDkey,
                                              Long.parseLong(sDataType),
                                              sMode,
                                              bDetachObj,
                                              sObjName);
            }
        } else if (sCommand.equalsIgnoreCase("putQryObj")) {
            eltReturn = ruleObj.putObjects(sDBName,
                                        sTableName,
                                        sQry,
                                        Long.parseLong(sDataType),
                                        sMode,
                                        bDetachObj);
        }
        ruleObj.close();
        return eltReturn;
    }
    /**
     * Manage system parameters
     * @param htParams hash parameters
     * @param sCommand get and set
     * @param sHdsDBName HDS Database name
     * @return JDOM ELement
     */
    private Element doParamsService(
                                    HashtableParams htParams,
                                    String sCommand,
                                    String sHdsDBName) {
        Element eltReturn = null;
        hdsParams apiParams = new hdsParams(sHdsDBName);
        if (sCommand.equalsIgnoreCase("setParams")) {
            String sXmlParams;
            sXmlParams = getParam(htParams,"XmlParams","");
            apiParams.setHDSDataBaseParameters(sXmlParams);
            eltReturn = apiParams.getHDSDataBaseParameters();
        }
        else if (sCommand.equalsIgnoreCase("getParams")) {
            eltReturn = apiParams.getHDSDataBaseParameters();
        }
        return eltReturn;
    }
    /**
     * differents tools
     * @param htParams hash parameters
     * @param sCommand Command=TablesLstIdx
     * @return JDOM Element
     */
    private Element doCleaner(HashtableParams htParams, String sCommand) {
        Element eltReturn = null;
        if (sCommand.equalsIgnoreCase("getFolderTypes")) {
            String prfDBName = prfTools.getPRFService().getPrfDBName();
            try {
                eltReturn = HDSCleanerRootMode.getFoldersType(prfDBName);

            } catch (ESException e) {
                e.printStackTrace();
            }
        } else if (sCommand.equalsIgnoreCase("status")) {
            eltReturn = new Element("result");
            HDSCleanerThread thread = HDSCleanerThread.currentJobThread();
            String status = "U";
            String dateStart = "";
            String dateEnd="";
            String count="";
            String mode = "N";
            String type = "N";
            if (thread == null) {
                status = "N";
            } else {
                mode= thread.isInteractiveMode() ? "I" : "B";
                type= thread.isRootType() ? "R" : "L";
                dateStart =  thread.getDateStarted().toString();
                if (thread.getState() == State.WAITING) {
                    status = "P";
                } else if (thread.getState() == State.RUNNABLE) {
                    status = "R";
                } else if (thread.getState() == State.TERMINATED) {
                    status = "T";
                    dateEnd=  thread.getDateEnded().toString();
                }                
                count+=thread.getCurrentFoldersCount();
            
            }

            eltReturn.setAttribute("status", status);
            eltReturn.setAttribute("mode", mode);
            eltReturn.setAttribute("type", type);
            eltReturn.setAttribute("start", dateStart);
            eltReturn.setAttribute("end", dateEnd);
            eltReturn.setAttribute("count", count);
        } else if (sCommand.equalsIgnoreCase("start")) {
            eltReturn = new Element("result");
            try {
                String hdsDBName = getParam(htParams, "hdsDBName", hdsTools.getHDSService().getHdsDBName());
                String prfid = getParam(htParams, "prfid", "-1");
                String type = getParam(htParams, "type", "-1");               
                String mode = getParam(htParams, "mode", "-1");
                if (mode == null) {
                    throw new Exception("ModeIsRequired");
                }
             
                int imode = Integer.parseInt(mode);              
                int iType = Integer.parseInt(type);
                int pid =-1;
                if (iType == HDSCleanerThread.TYPE_ROOT) {
                    pid = Integer.parseInt(prfid);
                    if (pid == -1) {
                        throw new Exception("TypeIsRequiredInRootMode");
                    }
                }
                HDSCleanerThread thread = HDSCleanerThread.currentJobThread();
                if (thread == null || thread.getState() == State.TERMINATED) {

                    thread = new HDSCleanerThread(hdsDBName, iType, imode, pid);
                    thread.start();
                } else {
                    throw new Exception("CleanerIsAlreadyStarted");

                }
                eltReturn.setText("ok");
            } catch (Exception e) {
                e.printStackTrace();
                eltReturn.setText(e.getMessage());
            }
        } else if (sCommand.equalsIgnoreCase("stop")) {
            eltReturn = new Element("result");
            try {
                HDSCleanerThread thread = HDSCleanerThread.currentJobThread();
                if (thread == null || thread.getState() == State.TERMINATED) {
                    throw new Exception("CleanerIsAlreadyStopped");
                } else {
                    thread.cancel();
                    while(thread.isAlive()){
                        Thread.sleep(1000);
                    }
                }
                eltReturn.setText("ok");
            } catch (Exception e) {
                e.printStackTrace();
                eltReturn.setText(e.getMessage());
            }
        } else if (sCommand.equalsIgnoreCase("reset")) {
            eltReturn = new Element("result");
            try {

                HDSCleanerThread.reset();
                eltReturn.setText("ok");
            } catch (Exception e) {
                e.printStackTrace();
                eltReturn.setText(e.getMessage());
            }
        } else if (sCommand.equalsIgnoreCase("refresh")) {
            String start = getParam(htParams, "start", "0");
            String limit = getParam(htParams, "limit", "100");
            int s = Integer.parseInt(start);
            int l = Integer.parseInt(limit);
            int page = s / l;
            HDSCleanerThread thread = HDSCleanerThread.currentJobThread();
            if (thread != null && (thread.getState() == State.RUNNABLE || thread.getState() == State.TERMINATED)) {
                eltReturn = thread.getCurrentFolders(page, l);
            }else{
                eltReturn= new Element("result");
            }

        } else if (sCommand.equalsIgnoreCase("Delete")) {
            String ids = getParam(htParams, "ids", "");
            HDSCleanerThread thread = HDSCleanerThread.currentJobThread();
            if (thread != null) {
                try {
                    eltReturn = thread.deleteFolders(ids);
                } catch (Exception e) {
                   
                    e.printStackTrace();
                    eltReturn = new Element("result");
                    eltReturn.setText(e.getMessage());
                }
            }

        } 
        return eltReturn;
    }
    /**
     * differents tools
     * @param htParams hash parameters
     * @param sCommand Command=TablesLstIdx
     * @return JDOM Element
     */
    private Element doTools(HashtableParams htParams, String sCommand) {
        Element eltReturn = null;
        if (sCommand.equalsIgnoreCase("TablesLstIdx")) {
            boolean bHdsIdx = getParam(htParams,"HdsIdx","true").equalsIgnoreCase("true");
            eltReturn = prfMngProfileHDS.getHdsTablesIdx(bHdsIdx);
        }
        return eltReturn;
    }
    /**
     * Diagnostic of HDS data
     * @param htParams hash parameters
     * @param sCommand Diagnostics commands
     * @param sHdsDBName HDS Database Name
     * @return JDOM Element
     */
    private Element doDiag(HashtableParams htParams, String sCommand, String sHdsDBName) {
        Element eltReturn = null;
        try {
            hdsDiagAPI apiDiag = new hdsDiagAPI(sHdsDBName);
            boolean bAttach = getParam(htParams,"Attach","false").equalsIgnoreCase("true");
            boolean bRename = getParam(htParams,"Rename","false").equalsIgnoreCase("true");
            boolean bShare = getParam(htParams,"Share","false").equalsIgnoreCase("true");
            boolean bRepair = getParam(htParams,"Repair","false").equalsIgnoreCase("true");
            boolean bRemove = getParam(htParams,"Remove","false").equalsIgnoreCase("true");
            if (sCommand.equalsIgnoreCase("All")) {
                eltReturn = apiDiag.repair(bRepair);
            } else if (sCommand.equalsIgnoreCase("OrphansNodes")) {
                eltReturn = apiDiag.orphansNodes(bAttach);
            } else if (sCommand.equalsIgnoreCase("NoRightNodes")) {
                eltReturn = apiDiag.noRightNodes(bShare);
            } else if (sCommand.equalsIgnoreCase("NoNameNodes")) {
                eltReturn = apiDiag.noNameNodes(bRename);
            } else if (sCommand.equalsIgnoreCase("BadRefNodes")) {
                eltReturn = apiDiag.invalidRefNodes(bShare);
            } else if (sCommand.equalsIgnoreCase("VerifyProfiles")) {
                eltReturn = apiDiag.verifyProfiles();
            } else if (sCommand.equalsIgnoreCase("InvalidChildrenElts")) {
                eltReturn = apiDiag.invalidChildrenElts(bRemove);
            } else if (sCommand.equalsIgnoreCase("InvalidRightsOnNodes")) {
                eltReturn = apiDiag.invalidRightsOnNodes(bRemove);
            } else if (sCommand.equalsIgnoreCase("InvalidRightsOnElts")) {
                eltReturn = apiDiag.invalidRightsOnElts(bRemove);
            } else if (sCommand.equalsIgnoreCase("VerifyRules")) {
                eltReturn = apiDiag.verifyRules();
            } else if (sCommand.equalsIgnoreCase("VerifySQLTables")) {
                eltReturn = apiDiag.verifyTables();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return eltReturn;
    }

}
