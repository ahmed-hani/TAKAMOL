package es.cls.ais;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Properties;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.servlet.ServletContext;
import javax.servlet.ServletRegistration;
import javax.servlet.ServletRegistration.Dynamic;

import es.cls.aspose.AsposeLicence;
import es.cls.core.clsStaticData;
import es.cls.core.deploy.ExportManager.ExportSolParams;
import es.cls.core.security.right.RightRefineConfiguration;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;

/**
 * <br/>$Revision: 1.1 $
 * <br/>$Date: 2017/06/21 08:12:07 $
 */
public class AisService extends ServiceImpl implements Service {
    /** Fundamental rights list not complete */
    public static final String           AISERR_RIGHTS_LIST    = "AISErrRightsList";
    private String                       dbName;
    private boolean                      mode;
    private boolean                      exclusiveMode;
    private AisCache                     cachePicture;
    /**
     * parameter added by jean
     */
    private Hashtable<String, Class<?>>  _annotClass;
    private Hashtable<String, Class<?>>  _typeClass;
    static public final String           AISERR_DOC_CLASS_TYPES         = "AISErrDocClassTypes";
    static public final String           AISERR_DOC_CLASS_TYPES_ERROR   = "AISErrDocClassTypesError";
    static public final String           AISERR_ANNOT_CLASS_TYPES       = "AISErrAnnotClassTypes";
    static public final String           AISERR_ANNOT_CLASS_TYPES_ERROR = "AISErrAnnotClassTypesError";
    
    

    public AisService() {
        super(ServiceManager.serviceList.STR_AIS);
        dbName = this.getParamValue(AisParams.CSPARAM_AIS_SECURITY_DB, clsStaticData.dPortalDBName);
        mode = false;
        exclusiveMode = new Boolean( getParamValue(AisParams.CSPARAM_AIS_SECURITY_EXCLUSIF, "false")).booleanValue();
        long maxWeight = Long.parseLong(getParamValue(AisParams.CSPARAM_AIS_MAXWEIGHT, "0"));
        int  maxTime = new Integer( getParamValue(AisParams.CSPARAM_AIS_MAXTIME, "60")).intValue();
        cachePicture = new AisCache(maxTime, maxWeight);

        setRightManager(new aisRight( dbName, ServiceManager.serviceList.STR_AIS, mode, exclusiveMode));
    }

    public Hashtable<String, Class<?>> getTypeClass() {
        return _typeClass;
    }

    public Hashtable<String, Class<?>> getAnnotClass() {
        return _annotClass;
    }
	


	public Hashtable<String, Class<?>> get_typeClass() {
		return _typeClass;
	}



	public void set_typeClass(Hashtable<String, Class<?>> _typeClass) {
		this._typeClass = _typeClass;
	}


	

	public static String getAiserrRightsList() {
		return AISERR_RIGHTS_LIST;
	}



	public static String getAiserrDocClassTypes() {
		return AISERR_DOC_CLASS_TYPES;
	}


	public static String getAiserrDocClassTypesError() {
		return AISERR_DOC_CLASS_TYPES_ERROR;
	}



	public String getAisDBName() {
        return dbName;
    }

    public boolean getAisMode() {
        return mode;
    }

    public boolean getAisExclusiveMode() {
        return exclusiveMode;
    }
    public int getRenderingEngineResolution() {
        int dpi = ((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamIntValue(AisParams.CSPARAM_RENDERINGENGINERESOLUTION, 100);
        if (dpi < 72) {
            dpi = 72;
        }
        if (dpi > 300) {
            dpi = 300;
        }
        return dpi;
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#isDeployed()
     */
    public boolean isDeployed() {
        return true;
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#check()
     */
    public boolean check() {
        return existFundamentalRight();
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#start()
     */
    public boolean start() 
    {
      
    	try {
			AsposeLicence.loadPdfLicense();
			AsposeLicence.loadWordLicense();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        if (!ImageIO.getImageReadersBySuffix("tiff").hasNext()) {
            clsStaticData.tra.warn("*** No reader for tiff files, looking for one");
            ImageIO.scanForPlugins();
            if (!ImageIO.getImageReadersBySuffix("tiff").hasNext()) {
                clsStaticData.tra.warn("*** No reader for tiff files even after scanning classpath");
            }
        }
        return true;
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#stop()
     */
    public boolean stop() {
        return true;
    }

    public Vector<String> getFundamentalRightList() {
        Vector<String> vFundamentalRightList;

        vFundamentalRightList = new Vector<String>();

        vFundamentalRightList.add("GLOBALRIGHT.URI.OSS");
        vFundamentalRightList.add("GLOBALRIGHT.URI.HTTP");
        vFundamentalRightList.add("GLOBALRIGHT.URI.FILE");
        vFundamentalRightList.add("GLOBALRIGHT.URI.SPL");
        vFundamentalRightList.add("GLOBALRIGHT.URI.GETDOCS");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.VISUMODE.DIRECT");
//        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.VISUMODE.APPLETZOOM");
//        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.VISUMODE.APPLETSPAN");
//        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.VISUMODE.AISVIEWER");
//        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.VISUMODE.MAXIMVIEWER");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.VISUMODE.UNIVERSALVIEWER");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.VISUMODE.DI");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.VISUMODE.SAVE");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.ROTATION");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.SCALING");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.SCALINGAUTO");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.MIRROR.HORIZONTAL");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.MIRROR.VERTICAL");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.FORMAT.JPEG");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.FORMAT.TIFF");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.FORMAT.PNG");
        vFundamentalRightList.add("GLOBALRIGHT.VISUALISATION.FORMAT.PDF");
        vFundamentalRightList.add("GLOBALRIGHT.RIGHT");
        vFundamentalRightList.add("GLOBALRIGHT.PERMALINK");
        vFundamentalRightList.add("GLOBALRIGHT.MERGE");
        vFundamentalRightList.add("GLOBALRIGHT.ZIP");
        vFundamentalRightList.add("GLOBALRIGHT.PRINT");
        vFundamentalRightList.add("GLOBALRIGHT.HIDEZONE");

        vFundamentalRightList.add("VIEWER.ANNOTATE");

        vFundamentalRightList.add("DOCUMENT.READ");
        vFundamentalRightList.add("DOCUMENT.WRITE");
        vFundamentalRightList.add("DOCUMENT.DELETE");
        vFundamentalRightList.add("DOCUMENT.ISREF");

        return vFundamentalRightList;
    }

    private boolean existFundamentalRight() {
        boolean bExistAll;
        Vector<String> vFundamentalRightList;
        Vector<String> vfullDefineActionList;

        vfullDefineActionList = getFullDefineActionList();
        vFundamentalRightList = getFundamentalRightList();

        if (vfullDefineActionList.equals(vFundamentalRightList)) {
            bExistAll = true;
        }
        else {
            setError(AISERR_RIGHTS_LIST, new Object[] {});
            bExistAll = false;
        }

        return bExistAll;
    }

    public AisCache getAisCache() {
        return cachePicture;
    }

    /**
     * Check the validity of parameters needed by the service. One may check the right configuration
     * and ressources needed by the service here. A CheckInfo class is used for input to tell if the
     * service is initializing, and for output to associate error messages to parameters (for admin
     * template).
     * 
     * @param checkinfo
     *            Class used to pass information between the manger and the service.
     * @return true is the service is ok enough to be start
     */
    public boolean checkParams(ServiceImpl.CheckInfo checkinfo) {
        // TODO Verify parameters values which could result in EverSuite disfunctions
    	boolean ok = true;
        
        // initialiser le paramètre des classes par type
        String strTypesClasses = getParamValue(AisParams.CSPARAM_DOCCLASSTYPES,"");
        _typeClass = new Hashtable<String, Class<?>>( 5 );
        Properties prop = new Properties();
        try {
            prop.load( new ByteArrayInputStream( strTypesClasses.getBytes() ) );
            Enumeration<Object> enumeration = prop.keys();
            while (enumeration.hasMoreElements()) {
                
                String type = enumeration.nextElement().toString();
                String className = prop.getProperty( type );
                try {
                    Class<?> cls = Class.forName( className );
                    _typeClass.put( type, cls );
                    clsStaticData.tra.info( "Requester class name for type '" + type + "' is '" + className + "'" );
                }
                catch (ClassNotFoundException e) {
                    String errmsg = setError( AISERR_DOC_CLASS_TYPES, new Object[]{className} );
                    checkinfo.setParamErrorMsg(AisParams.CSPARAM_DOCCLASSTYPES, AISERR_DOC_CLASS_TYPES, errmsg );
                    clsStaticData.tra.error( "*** " + getServiceName() + " - " + errmsg, e );
                    ok = false;
                }
            }
        }
        catch (IOException e) {
            String errmsg = setError( AISERR_DOC_CLASS_TYPES_ERROR, new Object[]{e.getMessage()} );
            checkinfo.setParamErrorMsg(AisParams.CSPARAM_DOCCLASSTYPES, AISERR_DOC_CLASS_TYPES_ERROR, errmsg );
            clsStaticData.tra.error( "*** " + getServiceName() + " - " + errmsg, e );
        }
        
        // initialiser le paramètre des classes par type
        String strannotTypeClass = getParamValue(AisParams.CSPARAM_ANNOTCLASSTYPES,"");
        _annotClass = new Hashtable<String, Class<?>>( 5 );
        Properties propAnnot = new Properties();
        try {
            propAnnot.load( new ByteArrayInputStream( strannotTypeClass.getBytes() ) );
            Enumeration<Object> enumeration = propAnnot.keys();
            while (enumeration.hasMoreElements()) {
                
                String type = enumeration.nextElement().toString();
                String className = propAnnot.getProperty( type );
                try {
                    Class<?> cls = Class.forName( className );
                    _annotClass.put( type, cls );
                    clsStaticData.tra.info( "Requester class name for type '" + type + "' is '" + className + "'" );
                }
                catch (ClassNotFoundException e) {
                    String errmsg = setError( AISERR_ANNOT_CLASS_TYPES, new Object[]{className} );
                    checkinfo.setParamErrorMsg(AisParams.CSPARAM_ANNOTCLASSTYPES, AISERR_ANNOT_CLASS_TYPES, errmsg );
                    clsStaticData.tra.error( "*** " + getServiceName() + " - " + errmsg, e );
                    ok = false;
                }
            }
        }
        catch (IOException e) {
            String errmsg = setError( AISERR_ANNOT_CLASS_TYPES_ERROR, new Object[]{e.getMessage()} );
            checkinfo.setParamErrorMsg(AisParams.CSPARAM_ANNOTCLASSTYPES, AISERR_ANNOT_CLASS_TYPES_ERROR, errmsg );
            clsStaticData.tra.error( "*** " + getServiceName() + " - " + errmsg, e );
        }
        return ok;
    }


    
    public static AisService getInstance() {
        return (AisService) clsStaticData._serviceManager.getService( ServiceManager.serviceList.STR_AIS );
    }
    public RightRefineConfiguration getRightRefineConfiguration() {
        RightRefineConfiguration conf = new RightRefineConfiguration(this);
        conf.setSuppidLabel("ES-AIS Configuration");
        conf.hideSuppId();
        return conf;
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

    public void exportSpecifiq(String strDir, ExportSolParams expSolParams) {
        //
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
    @Override
    public void handleServletContext(ServletContext servletContext) {
        if (gwtExist()) {
            clsStaticData.tra.debug("servlet-name : AisServlet / servlet-class : " + es.gwt.server.ais.AisServiceImpl.class.getName());
            Dynamic dynSerlvetAisServlet = servletContext.addServlet("AisServlet", es.gwt.server.ais.AisServiceImpl.class.getName());
            dynSerlvetAisServlet.addMapping("/gwt/ais/aismanager");
            
            boolean bIhmServlet = false;
            for (ServletRegistration sr : servletContext.getServletRegistrations().values()) {
                if (sr.getMappings().contains("/gwt/ihm/ihmmanager")) {
                    bIhmServlet = true;
                    break;
                }
            }
            if (!bIhmServlet) {
                clsStaticData.tra.debug("servlet-name : IhmServlet / servlet-class : " + es.gwt.server.ihm.IhmServiceImpl.class.getName());
                Dynamic dynSerlvetIhmServlet = servletContext.addServlet("IhmServlet", es.gwt.server.ihm.IhmServiceImpl.class.getName());
                dynSerlvetIhmServlet.addMapping("/gwt/ihm/ihmmanager");
            }
        }
    }
}
