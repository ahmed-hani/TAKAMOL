package es.cls.services;

import java.util.HashMap;
import java.util.Vector;

import org.jdom.Element;

import es.cls.bam.actions.bamActions;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.container.ParamContainer;
import es.cls.core.db.DBUtil;
import es.cls.core.deploy.ExportManager.ExportSolParams;
import es.cls.core.security.right.GenericRightManager;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceImpl;
import es.cls.core.session.CurrentESSession;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.bam.BamActionsCTSC;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.CTSAuditActionTypes;
import es.cls.ctsc.objects.CTSAuditOperations;
import es.cls.mmsc.objects.MMSConfig;

/**
 * CTS service's manager
 * 
 * @author jgo
 * @version $Revision: 1.1 $
 */
public class MMSCService extends ServiceImpl implements Service{

    public final static java.lang.String CTSCService_csRevision      = "$Revision: 1.1 $";

    public final static java.lang.String CTSCService_csDate          = "$Date: 2017/05/24 12:53:33 $";

    static public final String           PARAM_CTSTEMPLATESPATH     = "ctsTemplatesPath";

    static public final String           PARAM_CTSSCRIPTSPATH       = "ctsScriptsPath";

    /** The parameter ctsTemplatesPath is missing */
    static public final String           CTSERR_NOPARAMTEMPLATEPATH = "CTSErrNoParamTemplatePath";

    /** The parameter ctsScriptsPath is not defined */
    static public final String           CTSERR_NOPARAMSCRIPTPATH   = "CTSErrNoParamScriptPath";

    /** Table missing:{0} */
    static public final String           CTSERR_TABLEMISSING        = "CTSErrTableMissing";

    static public final String           SERVICE_NAME_MMSC        = "mmsc";
    
    
	    /**
	     * JMS - Audit Trail on all coresspondence and user actions.
	     */
    	HashMap<String, Object> actionTypesHmList = new HashMap<String, Object>();
    	
    	HashMap<String, Object> operationsHmList = new HashMap<String, Object>();

 
    	
	/**
     * param strServiceName
     */
    
    public final static class ParamNames {
		public final static String CTSCDBNAME = "CTSEXTDBNAME";
		public final static String MMSCTREE   = "MMSEXTREE";
		public final static String CTSREPORTSCONFIG = "CTSREPORTSCONFIG";
        public final static String PARAMNAME_WORKINGDAYS = "WORKINGDAYS";
	}
	
	/*public CTSCService() {
		super(ServiceManager.serviceList.STR_CTSC);
		setRightManager(new GenericRightManager(clsStaticData.dPortalDBName, ServiceManager.serviceList.STR_CTSC, true));
	}*/
    
    public MMSCService()  {
        super(SERVICE_NAME_MMSC);
        //Thread.currentThread().setContextClassLoader(Service.class.getClassLoader());
        
        setRightManager(new GenericRightManager(
                clsStaticData.dPortalDBName,
                SERVICE_NAME_MMSC,
                false));
        
        
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#isDeployed()
     */
    public boolean isDeployed() {
        return deploy();
    }

    /**
     * Checks if the service is OK
     * 
     * @return true if the service is OK, false otherwise
     */
    public boolean check() {
        boolean bOK = false;

        // Check tables
        if (this.checkTables()) {
            bOK = true;
        }

        return bOK;
    }

    /**
     * Checks if the parameters passed to the service are correct
     * 
     * @param checkinfo
     *            the informations returned by the ckecking
     * @return true if the parameters are fine
     */
    public boolean checkParams(CheckInfo checkinfo) {
        boolean bRet = true;
        ParamContainer.Param ppParam = null;

        clsStaticData.tra.debug("ES-CTS: Checking parameters ....");

        ppParam = this.getParam(PARAM_CTSTEMPLATESPATH);
        if (ppParam == null) {
            String errmsg = setError(CTSERR_NOPARAMTEMPLATEPATH, new Object[] {});
            checkinfo.setParamErrorMsg(PARAM_CTSTEMPLATESPATH, CTSERR_NOPARAMTEMPLATEPATH, errmsg);
            clsStaticData.tra.error(errmsg);
            bRet = false;
        }
        ppParam = this.getParam(PARAM_CTSSCRIPTSPATH);
        if (ppParam == null) {
            String errmsg = setError(CTSERR_NOPARAMSCRIPTPATH, new Object[] {});
            checkinfo.setParamErrorMsg(PARAM_CTSSCRIPTSPATH, CTSERR_NOPARAMSCRIPTPATH, errmsg);
            clsStaticData.tra.error(errmsg);
            bRet = false;
        }
        clsStaticData.tra.debug("ES-CTSC: Parameters check " + (bRet ? "done" : "failed"));

        return bRet;
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#start()
     */
    public boolean start() {
    	/**
    	 * JMS -  - Audit Trail on all coresspondence and user actions.
    	 * Get All CTSAuditActionTypes and CTSAuditOperationTypes
    	 */
        CTSObjectsFactory<CTSAuditActionTypes> ctsAuditActionTypesList = new CTSObjectsFactory<>(CTSAuditActionTypes.class, "CTS" , CTSAuditActionTypes.Table.TableName);
        
        CTSObjectsFactory<CTSAuditOperations> ctsAuditOperationsList = new CTSObjectsFactory<>(CTSAuditOperations.class, "CTS", CTSAuditOperations.Table.TableName);
		try
		{
			 ObjectList<CTSAuditActionTypes>  actionTypesList = ctsAuditActionTypesList.listAll();
			 
			 ObjectList<CTSAuditOperations>  auditOperationsList = ctsAuditOperationsList.listAll();
			
			for(int i=0;i<actionTypesList.size();i++)
	        {
	        	actionTypesHmList.put(actionTypesList.get(i).getStringAttribute(CTSAuditActionTypes.Table.DKEY, ""), actionTypesList.get(i));
	        }
	        
			for(int i=0;i<auditOperationsList.size();i++)
	        {
				operationsHmList.put(auditOperationsList.get(i).getStringAttribute(CTSAuditOperations.Table.OPERATION, ""), auditOperationsList.get(i));
	        }
			
			/**
	    	 * JMS -  - Audit Trail on all coresspondence and user actions
	    	 */	
			
		} catch (Exception e)
		{
			e.printStackTrace();
			return false;
		}
        
        //get All CTSAuditActionTypes and CTSAuditOperationTypes
        return true;
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#stop()
     */
    public boolean stop() {
        return true;
    }

    /**
     * Checks if the tables are present and correct
     * 
     * @return true if the tables are fine
     */
    public boolean checkTables() {
        boolean bRet = true;
        DBUtil dbSys = null;
        Vector<String> vTables = null;
        boolean bLing = false;
        boolean bCats = false;
        boolean bRefs = false;
        boolean bTemp = false;
        int iTbls = 4;

        clsStaticData.tra.debug("ES-CTSC: Checking tables ....");

        try {
            dbSys = new DBUtil();
            vTables = dbSys.getDBTableList();
            if (vTables != null) {
                int iNb = vTables.size();
                for (int i = 0; i < iNb && iTbls > 0; i++) {
                    String sTbl = vTables.get(i);
                    if (!bLing && sTbl.equalsIgnoreCase("CSLINGANALYZER")) {
                        bLing = true;
                        iTbls--;
                    }
                    if (!bCats && sTbl.equalsIgnoreCase("CSCTSREFTYPE")) {
                        bCats = true;
                        iTbls--;
                    }
                    if (!bRefs && sTbl.equalsIgnoreCase("CSCTSREF")) {
                        bRefs = true;
                        iTbls--;
                    }
                    if (!bTemp && sTbl.equalsIgnoreCase("CSCTSCAT")) {
                        bTemp = true;
                        iTbls--;
                    }
                }
            }

            if (iTbls > 0) {
                String missing_tables = "";

                if (!bLing) {
                    missing_tables += " CSLINGANALYZER";
                }
                if (!bCats) {
                    missing_tables += " CSCTSREFTYPE";
                }
                if (!bRefs) {
                    missing_tables += " CSCTSREF";
                }
                if (!bTemp) {
                    missing_tables += " CSCTSCAT";
                }

                String errmsg = setError(CTSERR_TABLEMISSING, new Object[] { missing_tables });
                clsStaticData.tra.error(errmsg);
                bRet = false;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            DBUtil.close(dbSys);
        }
        clsStaticData.tra.debug("ES-CTSC: Tables check " + (bRet ? "done" : "failed"));

        return bRet;
    }

    public boolean deploy() {
        boolean bRet = true;

        // deploying parameters
        deployParam("ctsTemplatesPath", "apps/mmsc/templates");
        deployParam("ctsScriptsPath", "apps/mmsc/scripts");

        // deploying tables

        return bRet;
    }

    private void deployParam(String sName, String sValue) {
        ParamContainer.Param ppParam = null;

        ppParam = this.getParam(sName);
        if (ppParam == null) {
            // does not exist, add parameter as default
            clsStaticData.tra.warn("ES-CTSC parameter \"" + sName + "\" missing: using default \"" + sValue + "\" (should be in file \"apps/mmsc/conf/param.xml\").");
            clsStaticData.setParamString(sName, sValue);
        }
    }

    /**
     * To initialize the table descriptions of the service by their properties:
     * 
     * Property indexer type : it is optional
     * 
     * To set the property : for the property indexer type : use 'TABLEPROP_INDEXER_TYPE' defined in
     * the interface Service for the possibles values : those defined in the interface
     * TableIndexer(TableIndexer.INDEX_HDS_TYPE ...) If a table hasn't the property
     * TABLEPROP_INDEXER_TYPE, this table perhaps indexed with all the types of existing indexers.
     * If the parameter indexType is initialized, then the table will be indexed only with this type
     * of indexer.
     */
    public void setTableListProperties() {
        // TODO Initialiser les propriétés pour les tables appartenant au service
        //
        // Pour chaque table appartenant au service :
        // Créer les instances voulues de property (type d'indexeur ...) avec le nom et la valeur de
        // la propriété
        // Initialiser la liste des propriétés avec setTableProperties(nom de base, nom de table,
        // liste des propriétés)

        // vProperties = new Vector();
        // property = new Property(Service.SERVICEPROP_INDEXER_TYPE ,
        // Integer.toString(TableIndexer.INDEX_HDS_TYPE));
        // vProperties.add(property);
        // setTableProperties("nom de la base", "T_FOLDER", vProperties);
        // ENDTODO
    }

    /**
     * Deploy specific Service configuration
     * 
     * @param strDir
     *            Dir configuration (can be : ./apps/<b><i>ServiceName</i></b>/service)
     */
    public void deploySpecifiq(String strDir) {
        // TODO specific deploy service configuration
    }

    public void exportSpecifiq(String strDir, ExportSolParams expSolParams) {
        // TODO Auto-generated method stub
    }
    
    public String getDBName() {
    	return clsStaticData.getServiceParamValue(MMSCService.SERVICE_NAME_MMSC, "CTSEXTDBNAME", "CTS");

	}
	
	public Element getTreeStructure(HashtableParams params,String usercode) throws Exception {
		return MMSConfig.getConfigurationForAuser(params, usercode).toJdom();
	}
	

	public Element getVipTreeStructure(HashtableParams params,String usercode) throws Exception {
		return MMSConfig.getConfigurationForAuserVip(params, usercode).toJdom();
	}
	
	public String getReportCode(String reportName) {
		String reportCode = reportName;
		try {

			Element ctsReportsConfiguration = getParamJDOMValue(ParamNames.CTSREPORTSCONFIG);
			if (ctsReportsConfiguration != null && ctsReportsConfiguration.getChildren().size() > 0) {
				Element eltReport = ctsReportsConfiguration.getChild(reportName);
				if (eltReport != null) {
					String result = eltReport.getChildText(CurrentESSession.getPreferedUserLanguage());
					if (result != null && result.length() > 0) {
						reportCode = result;
					}
				}
			}
		} catch (Exception e) {
			clsStaticData.tra.error("could not load configuration of the report " + reportName + ". check Parameter " + ParamNames.CTSREPORTSCONFIG + " in CTSCService");
		}
		return reportCode;
	}
	
	@Override
	public bamActions getBamActionInstance(String sAction) throws Exception {
		return new BamActionsCTSC(sAction,getServiceName());
	}

	public HashMap<String, Object> getActionTypesHmList() {
		return actionTypesHmList;
	}

	public void setActionTypesHmList(HashMap<String, Object> actionTypesHmList) {
		this.actionTypesHmList = actionTypesHmList;
	}

	public HashMap<String, Object> getOperationsHmList() {
		return operationsHmList;
	}

	public void setOperationsHmList(HashMap<String, Object> operationsHmList) {
		this.operationsHmList = operationsHmList;
	}
	

}
